package com.municipal.msmp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AddProjectActivityInput
import com.municipal.msmp.domain.model.AddProjectMilestoneInput
import com.municipal.msmp.domain.model.AddProjectPhaseInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.ProjectActionResult
import com.municipal.msmp.domain.model.ProjectActivityStatus
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectExpenditureCategory
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectRiskLikelihood
import com.municipal.msmp.domain.model.ProjectRiskSeverity
import com.municipal.msmp.domain.model.ProjectStatus
import com.municipal.msmp.domain.model.RecordProjectExpenditureInput
import com.municipal.msmp.domain.model.RecordProjectProgressInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.SaveProjectBudgetInput
import com.municipal.msmp.domain.model.SaveProjectInput
import com.municipal.msmp.domain.model.SaveProjectRiskInput
import com.municipal.msmp.domain.model.StagedProjectAttachmentInput
import com.municipal.msmp.domain.model.UserRoleType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ProjectRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var projectRepository: ProjectRepositoryImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        projectRepository = ProjectRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration13To14_preservesExistingDataAndCreatesAllBatch15Tables() {
        val dbName = "msmp_migration_13_14_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(13) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `municipal_wards` (`wardId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ward_code` TEXT NOT NULL, `ward_name` TEXT NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `municipal_suburbs` (`suburbId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `ward_id` INTEGER NOT NULL, `suburb_name` TEXT NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `finance_audit_logs` (`auditId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `entity_type` TEXT NOT NULL, `entity_id` INTEGER NOT NULL, `action_type` TEXT NOT NULL, `performed_by_user_id` INTEGER NOT NULL, `reference_number` TEXT NOT NULL, `summary` TEXT NOT NULL, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Lindiwe Khumalo', 'Lindiwe', 'Khumalo', 'lindiwe@msmp.gov', '0825551100', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'WATER_SANITATION', 'Water & Sanitation', 'Bulk water infrastructure', 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_13_14.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("lindiwe@msmp.gov", c.getString(0))
        }
        db.query("SELECT `department_code` FROM `departments` WHERE `departmentId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("WATER_SANITATION", c.getString(0))
        }

        val expectedTables = listOf(
            "municipal_projects",
            "project_phases",
            "project_activities",
            "project_milestones",
            "project_progress_updates",
            "project_risks",
            "project_budgets",
            "project_expenditures",
            "project_attachments",
            "project_assignments"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_13_14", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun projectCreationPlanningMilestonesAndProgressValidation_enforcePermissionsAndEvidence() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Nomvula", "Mokoena", "nomvula.proj@citizen.org", "0821002003", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val projectManager = (authRepository.provisionLocalDemoAccount(
            "Sipho", "Nkosi", "pm.proj@msmp.gov", "0115001001", "PmPass1!",
            UserRoleType.PROJECT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Tshepo", "Molefe", "tech.proj@msmp.gov", "0115001002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        projectRepository.ensureSeeded()
        val options = projectRepository.getFormReferenceOptions()
        assertTrue(options.departments.isNotEmpty())
        val deptId = options.departments.first().departmentId
        val today = LocalDate.now().toEpochDay()

        // RBAC: Citizen and Technician cannot register new projects
        val citizenCreate = projectRepository.saveProject(
            citizen.userId,
            SaveProjectInput(
                projectReference = "PRJ-CIT-01",
                title = "Unauthorized Project",
                description = "Should fail due to citizen role",
                objectives = "None",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Ward 1",
                startDateEpochDay = today,
                plannedCompletionEpochDay = today + 60,
                approvedBudgetCents = 100_000_00L,
                allocatedBudgetCents = 50_000_00L,
                status = ProjectStatus.PLANNED
            )
        )
        assertTrue(citizenCreate is ProjectActionResult.Failure)

        val techCreate = projectRepository.saveProject(
            technician.userId,
            SaveProjectInput(
                projectReference = "PRJ-TEC-01",
                title = "Unauthorized Tech Project",
                description = "Should fail due to technician role",
                objectives = "None",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Ward 1",
                startDateEpochDay = today,
                plannedCompletionEpochDay = today + 60,
                approvedBudgetCents = 100_000_00L,
                allocatedBudgetCents = 50_000_00L,
                status = ProjectStatus.PLANNED
            )
        )
        assertTrue(techCreate is ProjectActionResult.Failure)

        // Valid Project Manager creates project
        val created = projectRepository.saveProject(
            projectManager.userId,
            SaveProjectInput(
                projectReference = "PRJ-TEST-2026-01",
                title = "Solar High-Mast Lighting Corridor",
                description = "Install 32 solar high-mast streetlights along Main Reef pedestrian corridor.",
                objectives = "Improve night visibility and pedestrian safety across Ward 4 and Ward 5.",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Main Reef Corridor, Sector B",
                wardId = options.wards.firstOrNull()?.wardId,
                startDateEpochDay = today - 10,
                plannedCompletionEpochDay = today + 90,
                approvedBudgetCents = 450_000_00L,
                allocatedBudgetCents = 200_000_00L,
                status = ProjectStatus.ACTIVE,
                isPublishedToCitizens = true,
                publicSummary = "Installing 32 solar high-mast lights for safer evening commuting.",
                publicLocationLabel = "Main Reef Corridor"
            )
        )
        assertTrue(created is ProjectActionResult.Success)
        val projectId = (created as ProjectActionResult.Success).recordId

        // Duplicate projectReference is blocked
        val duplicateRef = projectRepository.saveProject(
            projectManager.userId,
            SaveProjectInput(
                projectReference = "prj-test-2026-01",
                title = "Duplicate Reference Attempt",
                description = "Duplicate check",
                objectives = "Check uniqueness",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Ward 1",
                startDateEpochDay = today,
                plannedCompletionEpochDay = today + 30,
                approvedBudgetCents = 50_000_00L,
                allocatedBudgetCents = 25_000_00L,
                status = ProjectStatus.PLANNED
            )
        )
        assertTrue(duplicateRef is ProjectActionResult.Failure)

        // Add Phase + Dependent Activities + Milestone
        val phaseRes = projectRepository.addPhase(
            projectManager.userId,
            AddProjectPhaseInput(
                projectId = projectId,
                phaseOrder = 1,
                phaseName = "Foundations & Plinth Casting",
                objectives = "Cast concrete bases",
                deliverables = "32 cured concrete footings",
                startDateEpochDay = today - 8,
                plannedEndEpochDay = today + 20
            )
        ) as ProjectActionResult.Success

        val act1Res = projectRepository.addActivity(
            projectManager.userId,
            AddProjectActivityInput(
                projectId = projectId,
                phaseId = phaseRes.recordId,
                activityCode = "ACT-01",
                title = "Excavate Plinth Pits",
                deliverable = "Completed pit excavations",
                responsibleUserId = technician.userId,
                dependsOnActivityId = null,
                startDateEpochDay = today - 8,
                dueDateEpochDay = today + 5
            )
        ) as ProjectActionResult.Success

        val act2Res = projectRepository.addActivity(
            projectManager.userId,
            AddProjectActivityInput(
                projectId = projectId,
                phaseId = phaseRes.recordId,
                activityCode = "ACT-02",
                title = "Erect High-Mast Poles",
                deliverable = "Bolted steel masts on cured bases",
                responsibleUserId = technician.userId,
                dependsOnActivityId = act1Res.recordId,
                startDateEpochDay = today + 6,
                dueDateEpochDay = today + 20
            )
        ) as ProjectActionResult.Success

        // Dependency check: cannot complete ACT-02 while prerequisite ACT-01 is incomplete
        val blockedCompletion = projectRepository.updateActivityStatus(
            technician.userId, act2Res.recordId, ProjectActivityStatus.COMPLETED
        )
        assertTrue(blockedCompletion is ProjectActionResult.Failure)

        assertTrue(
            projectRepository.updateActivityStatus(
                technician.userId, act1Res.recordId, ProjectActivityStatus.COMPLETED
            ) is ProjectActionResult.Success
        )
        assertTrue(
            projectRepository.updateActivityStatus(
                technician.userId, act2Res.recordId, ProjectActivityStatus.COMPLETED
            ) is ProjectActionResult.Success
        )

        // Add and verify overdue vs achieved milestone
        val msRes = projectRepository.addMilestone(
            projectManager.userId,
            AddProjectMilestoneInput(
                projectId = projectId,
                phaseId = phaseRes.recordId,
                title = "Phase 1 Foundation Sign-off",
                deliverable = "Engineering cube-test pass certificate",
                targetDateEpochDay = today - 2,
                responsibleUserId = projectManager.userId,
                isPublicVisible = true
            )
        ) as ProjectActionResult.Success

        // Delay detection triggered because milestone is overdue against today
        val detailWithOverdueMs = projectRepository.observeProjectDetail(projectId).first()!!
        assertTrue(detailWithOverdueMs.summary.isEffectivelyDelayed)
        assertTrue(detailWithOverdueMs.summary.needsAttention)
        assertEquals(1, detailWithOverdueMs.summary.missedOrOverdueMilestonesCount)

        // Achieving milestone resolves overdue flag
        assertTrue(
            projectRepository.updateMilestoneStatus(
                projectManager.userId,
                msRes.recordId,
                ProjectMilestoneStatus.ACHIEVED,
                "Lab concrete strength passed 30MPa"
            ) is ProjectActionResult.Success
        )
        val detailAfterMs = projectRepository.observeProjectDetail(projectId).first()!!
        assertFalse(detailAfterMs.summary.isEffectivelyDelayed)
        assertEquals(1, detailAfterMs.summary.achievedMilestonesCount)

        // Progress validation: significant jump (>= 15%) WITHOUT attached evidence is rejected
        val significantWithoutEvidence = projectRepository.recordProgressUpdate(
            technician.userId,
            RecordProjectProgressInput(
                projectId = projectId,
                newProgressPercentage = 25,
                summary = "Erected first batch of masts along Sector B roadway",
                stagedAttachments = emptyList()
            )
        )
        assertTrue(significantWithoutEvidence is ProjectActionResult.Failure)
        assertEquals(0, projectRepository.observeProjectDetail(projectId).first()!!.summary.progressPercentage)

        // Progress update with site evidence succeeds and attaches evidence atomically
        val validSignificantProgress = projectRepository.recordProgressUpdate(
            technician.userId,
            RecordProjectProgressInput(
                projectId = projectId,
                newProgressPercentage = 25,
                summary = "Completed 8 solar mast erections and signed off concrete footings with site engineer.",
                isPublicVisible = true,
                stagedAttachments = listOf(
                    StagedProjectAttachmentInput(
                        attachmentCategory = ProjectAttachmentCategory.SITE_PHOTO,
                        title = "Sector B Solar Masts Erected",
                        fileName = "mast_sector_b.jpg",
                        relativeStoragePath = "project_attachments/mast_sector_b.jpg",
                        mimeType = "image/jpeg",
                        fileSizeBytes = 128_000L,
                        isConfidential = false,
                        isPublicVisible = true
                    )
                )
            )
        )
        assertTrue(validSignificantProgress is ProjectActionResult.Success)
        val afterProgress = projectRepository.observeProjectDetail(projectId).first()!!
        assertEquals(25, afterProgress.summary.progressPercentage)
        assertEquals(1, afterProgress.progressUpdates.size)
        assertEquals(1, afterProgress.attachments.size)
        assertTrue(afterProgress.progressUpdates.first().hasEvidenceAttached)

        // Delay flag update requires challenges and corrective action
        val missingDelayJustification = projectRepository.recordProgressUpdate(
            projectManager.userId,
            RecordProjectProgressInput(
                projectId = projectId,
                newProgressPercentage = 25,
                summary = "Contractor crane maintenance caused stoppage.",
                delayDaysReported = 5,
                markAsDelayed = true,
                challengesOrDelays = null,
                correctiveAction = null,
                stagedAttachments = listOf(
                    StagedProjectAttachmentInput(
                        attachmentCategory = ProjectAttachmentCategory.RISK_EVIDENCE,
                        title = "Delay Notice",
                        fileName = "delay_notice.pdf",
                        relativeStoragePath = "project_attachments/delay_notice.pdf",
                        mimeType = "application/pdf",
                        fileSizeBytes = 64_000L
                    )
                )
            )
        )
        assertTrue(missingDelayJustification is ProjectActionResult.Failure)
    }

    @Test
    fun financialsBatch9AuditIntegrationAndCitizenVisibilitySanitization_enforceStrictBoundaries() = runBlocking {
        val projectManager = (authRepository.provisionLocalDemoAccount(
            "Mandla", "Dlamini", "pm.fin@msmp.gov", "0115002001", "PmPass1!",
            UserRoleType.PROJECT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "Zinhle", "Ndlovu", "fin.proj@msmp.gov", "0115002002", "FinPass1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Kabelo", "Maseko", "tech.fin@msmp.gov", "0115002003", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        projectRepository.ensureSeeded()
        val deptId = projectRepository.getFormReferenceOptions().departments.first().departmentId
        val today = LocalDate.now().toEpochDay()

        val projectId = (projectRepository.saveProject(
            projectManager.userId,
            SaveProjectInput(
                projectReference = "PRJ-FIN-2026-09",
                title = "Stormwater Culvert Upgrade",
                description = "Replace undersized stormwater box culverts at Riverview Crossing.",
                objectives = "Eliminate seasonal flood inundation on commuter bridge.",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Riverview Crossing",
                startDateEpochDay = today - 20,
                plannedCompletionEpochDay = today + 120,
                approvedBudgetCents = 800_000_00L,
                allocatedBudgetCents = 400_000_00L,
                status = ProjectStatus.ACTIVE,
                isPublishedToCitizens = true,
                publicSummary = "Upgrading Riverview Crossing stormwater drainage to reduce flooding.",
                publicLocationLabel = "Riverview Crossing"
            )
        ) as ProjectActionResult.Success).recordId

        // Verify initial budget calculation: approved != expenditure (recorded spent is 0)
        val initialDetail = projectRepository.observeProjectDetail(projectId).first()!!
        assertEquals(800_000_00L, initialDetail.summary.budgetSummary.approvedBudgetCents)
        assertEquals(400_000_00L, initialDetail.summary.budgetSummary.allocatedBudgetCents)
        assertEquals(0L, initialDetail.summary.budgetSummary.recordedExpenditureCents)
        assertEquals(800_000_00L, initialDetail.summary.budgetSummary.remainingApprovedBudgetCents)

        // Add budget line
        val budgetRes = projectRepository.saveProjectBudget(
            financeOfficer.userId,
            SaveProjectBudgetInput(
                projectId = projectId,
                fiscalYear = "2025/2026",
                fundingSource = "MIG Stormwater Grant",
                costCentreCode = "CC-STRM-404",
                approvedAmountCents = 800_000_00L,
                allocatedAmountCents = 500_000_00L,
                notes = "Adjusted mid-year treasury allocation"
            )
        ) as ProjectActionResult.Success

        // Record actual expenditure -> creates 1 finance_audit_logs entry & 0 duplicate financial_transactions
        val txCountBefore = database.financialTransactionDao().observeAll().first().size
        val invoiceCountBefore = database.invoiceDao().observeAll().first().size
        val auditCountBefore = database.financeAuditDao().countByEntityType("PROJECT_EXPENDITURE")

        val spendRes = projectRepository.recordExpenditure(
            financeOfficer.userId,
            RecordProjectExpenditureInput(
                projectId = projectId,
                budgetId = budgetRes.recordId,
                expenditureReference = "EXP-TEST-9001",
                category = ProjectExpenditureCategory.CONTRACTOR_CLAIM,
                description = "Precast culvert units delivery & placement Certificate #1",
                vendorOrPayee = "Highveld Civil Works (Pty) Ltd",
                amountCents = 180_000_00L,
                approvalNotes = "Verified against QS measurement certificate"
            )
        )
        assertTrue(spendRes is ProjectActionResult.Success)

        // Technician cannot record financial expenditure
        val techSpend = projectRepository.recordExpenditure(
            technician.userId,
            RecordProjectExpenditureInput(
                projectId = projectId,
                category = ProjectExpenditureCategory.MATERIALS,
                description = "Unauthorized spend",
                vendorOrPayee = "Fake Vendor",
                amountCents = 10_000L
            )
        )
        assertTrue(techSpend is ProjectActionResult.Failure)

        // Duplicate expenditure reference blocked
        val dupSpend = projectRepository.recordExpenditure(
            financeOfficer.userId,
            RecordProjectExpenditureInput(
                projectId = projectId,
                expenditureReference = "exp-test-9001",
                category = ProjectExpenditureCategory.CONTRACTOR_CLAIM,
                description = "Duplicate claim",
                vendorOrPayee = "Highveld Civil Works (Pty) Ltd",
                amountCents = 180_000_00L
            )
        )
        assertTrue(dupSpend is ProjectActionResult.Failure)

        val detailAfterSpend = projectRepository.observeProjectDetail(projectId).first()!!
        assertEquals(180_000_00L, detailAfterSpend.summary.budgetSummary.recordedExpenditureCents)
        assertEquals(620_000_00L, detailAfterSpend.summary.budgetSummary.remainingApprovedBudgetCents)
        assertEquals(320_000_00L, detailAfterSpend.summary.budgetSummary.remainingAllocatedBudgetCents)
        assertNotNull(detailAfterSpend.expenditures.first().financeAuditId)

        // Confirm Batch 9 finance audit increased by 1 while invoices & payment transactions did not duplicate
        assertEquals(auditCountBefore + 1, database.financeAuditDao().countByEntityType("PROJECT_EXPENDITURE"))
        assertEquals(txCountBefore, database.financialTransactionDao().observeAll().first().size)
        assertEquals(invoiceCountBefore, database.invoiceDao().observeAll().first().size)

        // Add confidential tender contract + public photo + internal risk
        assertTrue(
            projectRepository.addProjectAttachment(
                projectManager.userId,
                projectId,
                StagedProjectAttachmentInput(
                    attachmentCategory = ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL,
                    title = "Signed Confidential Tender Pricing Schedule",
                    fileName = "secret_contract_pricing.pdf",
                    relativeStoragePath = "project_attachments/secret_contract_pricing.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 210_000L,
                    isConfidential = true,
                    isPublicVisible = true // Repository must strip public visibility for confidential category
                )
            ) is ProjectActionResult.Success
        )
        assertTrue(
            projectRepository.addProjectAttachment(
                projectManager.userId,
                projectId,
                StagedProjectAttachmentInput(
                    attachmentCategory = ProjectAttachmentCategory.SITE_PHOTO,
                    title = "Culvert Excavation Progress Photo",
                    fileName = "culvert_site.jpg",
                    relativeStoragePath = "project_attachments/culvert_site.jpg",
                    mimeType = "image/jpeg",
                    fileSizeBytes = 92_000L,
                    isConfidential = false,
                    isPublicVisible = true
                )
            ) is ProjectActionResult.Success
        )
        assertTrue(
            projectRepository.saveRisk(
                projectManager.userId,
                SaveProjectRiskInput(
                    projectId = projectId,
                    title = "Confidential Utility Relocation Dispute",
                    description = "Internal commercial negotiation with private fibre carrier",
                    severity = ProjectRiskSeverity.HIGH,
                    likelihood = ProjectRiskLikelihood.MEDIUM,
                    mitigationPlan = "Legal & engineering SLA review"
                )
            ) is ProjectActionResult.Success
        )

        // Citizen projection MUST expose public fields & public photo ONLY, hiding confidential contracts
        val citizenList = projectRepository.observePublishedCitizenProjects().first()
        val publicProj = citizenList.firstOrNull { it.projectId == projectId }
        assertNotNull(publicProj)
        assertEquals("Riverview Crossing", publicProj!!.publicLocation)
        assertEquals(1, publicProj.publicAttachments.size)
        assertEquals("Culvert Excavation Progress Photo", publicProj.publicAttachments.first().title)
        assertFalse(publicProj.publicAttachments.any { it.fileName == "secret_contract_pricing.pdf" })
    }
}
