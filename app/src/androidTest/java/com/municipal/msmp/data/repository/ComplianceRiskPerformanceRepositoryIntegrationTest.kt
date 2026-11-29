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
import com.municipal.msmp.domain.model.ComplianceEvidenceStatus
import com.municipal.msmp.domain.model.ComplianceRequirementStatus
import com.municipal.msmp.domain.model.ComplianceReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceStatus
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReportingFrequency
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskRating
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskScoringMethod
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.ComplianceMutationResult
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
class ComplianceRiskPerformanceRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var repository: ComplianceRiskPerformanceRepositoryImpl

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
        repository = ComplianceRiskPerformanceRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration15To16_preservesExistingDataAndCreatesAll11Batch17Tables() {
        val dbName = "msmp_migration_15_16_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(15) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Nolitha Khumalo', 'Nolitha', 'Khumalo', 'nolitha.comp@msmp.gov', '0825551234', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'GOVERNANCE', 'Governance & Compliance', 'Municipal Oversight', 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_15_16.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("nolitha.comp@msmp.gov", c.getString(0))
        }
        db.query("SELECT `department_code` FROM `departments` WHERE `departmentId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("GOVERNANCE", c.getString(0))
        }

        val expectedTables = listOf(
            "compliance_requirements",
            "compliance_evidence",
            "compliance_reviews",
            "risks",
            "risk_mitigations",
            "risk_reviews",
            "corrective_actions",
            "performance_indicators",
            "performance_targets",
            "performance_results",
            "performance_evidence"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_15_16", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun complianceRegistrationEvidenceReviewAndOverdueDetection_enforcesNonAutoCompliantAndSeparationOfDuties() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Sibusiso", "Ndlovu", "sbu.comp@citizen.org", "0821002001", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val officerA = (authRepository.provisionLocalDemoAccount(
            "Thandiwe", "Mokoena", "thandiwe.comp@msmp.gov", "0117001001", "CompPass1!",
            UserRoleType.COMPLIANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val officerB = (authRepository.provisionLocalDemoAccount(
            "Dumisani", "Dube", "dumisani.mgr@msmp.gov", "0117001002", "MgrPass1!",
            UserRoleType.DEPARTMENT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Lwazi", "Zondo", "lwazi.tech@msmp.gov", "0117001003", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val depts = repository.observeDepartmentOptions().first()
        val deptId = depts.first().departmentId
        val pastDueEpoch = LocalDate.now().minusDays(4).toEpochDay()

        // Citizen and Technician cannot register compliance obligations
        assertTrue(
            repository.saveComplianceRequirement(
                null, "Unauthorized", "Desc", "MFMA s62", "FINANCE", deptId, null, pastDueEpoch, "Audit PDF", citizen
            ) is ComplianceMutationResult.Failure
        )
        assertTrue(
            repository.saveComplianceRequirement(
                null, "Unauthorized Tech", "Desc", "MFMA s62", "FINANCE", deptId, null, pastDueEpoch, "Audit PDF", technician
            ) is ComplianceMutationResult.Failure
        )

        // Officer A registers an already past-due requirement -> starts OPEN and overdue
        val reqId = (repository.saveComplianceRequirement(
            editRequirementId = null,
            title = "Annual Water Quality Microbiological Test",
            description = "SANS 241 drinking water laboratory compliance submission.",
            policyReference = "WSA SANS 241 §4.2",
            category = "ENVIRONMENTAL",
            responsibleDepartmentId = deptId,
            responsibleUserId = technician.userId,
            dueDateEpochDay = pastDueEpoch,
            evidenceRequirements = "Signed SANS 241 laboratory certificate",
            actor = officerA
        ) as ComplianceMutationResult.Success).data

        var detail = repository.observeComplianceRequirementDetail(reqId).first()!!
        assertEquals(ComplianceRequirementStatus.OPEN, detail.summary.status)
        assertTrue(detail.summary.isOverdue)

        // Officer A uploads evidence -> MUST move to PENDING_REVIEW, NOT COMPLIANT!
        val evidenceId = (repository.submitComplianceEvidence(
            requirementId = reqId,
            title = "SANS 241 Lab Certificate Q2",
            description = "Lab report attached for independent verification.",
            fileName = "sans241_q2.pdf",
            relativeStoragePath = "compliance_evidence/sans241_q2.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 4096L,
            actor = officerA
        ) as ComplianceMutationResult.Success).data

        detail = repository.observeComplianceRequirementDetail(reqId).first()!!
        assertEquals(ComplianceRequirementStatus.PENDING_REVIEW, detail.summary.status)
        assertEquals(1, detail.evidenceList.size)
        assertEquals(ComplianceEvidenceStatus.PENDING_REVIEW, detail.evidenceList.first().evidenceStatus)

        // Officer A tries to self-approve own uploaded evidence -> MUST FAIL
        val selfReview = repository.reviewComplianceRequirement(
            requirementId = reqId,
            evidenceId = evidenceId,
            decision = ComplianceReviewDecision.APPROVED_COMPLIANT,
            reviewNotes = "Attempt self-approval",
            actor = officerA
        )
        assertTrue(selfReview is ComplianceMutationResult.Failure)

        // Independent Officer B reviews and approves evidence -> COMPLIANT, no longer overdue, history preserved
        val independentReview = repository.reviewComplianceRequirement(
            requirementId = reqId,
            evidenceId = evidenceId,
            decision = ComplianceReviewDecision.APPROVED_COMPLIANT,
            reviewNotes = "Verified accreditation number and test parameters.",
            actor = officerB
        )
        assertTrue(independentReview is ComplianceMutationResult.Success)

        detail = repository.observeComplianceRequirementDetail(reqId).first()!!
        assertEquals(ComplianceRequirementStatus.COMPLIANT, detail.summary.status)
        assertFalse(detail.summary.isOverdue)
        assertEquals(ComplianceEvidenceStatus.ACCEPTED, detail.evidenceList.first().evidenceStatus)
        assertEquals(1, detail.reviews.size)
        assertEquals(ComplianceRequirementStatus.PENDING_REVIEW, detail.reviews.first().previousStatus)
        assertEquals(ComplianceRequirementStatus.COMPLIANT, detail.reviews.first().resultingStatus)
    }

    @Test
    fun riskScoringAndCorrectiveActionsAndPerformanceCalculations_workEndToEndWithReports() = runBlocking {
        val officerA = (authRepository.provisionLocalDemoAccount(
            "Mandla", "Nkosi", "mandla.comp@msmp.gov", "0117002001", "CompPass1!",
            UserRoleType.COMPLIANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val officerB = (authRepository.provisionLocalDemoAccount(
            "Ayanda", "Mthembu", "ayanda.mgr@msmp.gov", "0117002002", "MgrPass1!",
            UserRoleType.DEPARTMENT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Kgomotso", "Tau", "kgomotso.tech@msmp.gov", "0117002003", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val deptId = repository.observeDepartmentOptions().first().first().departmentId

        // 1. Register Risk under default 5x5 Multiplicative (L=4 * I=5 = 20 -> CRITICAL)
        val riskId = (repository.saveRisk(
            editRiskId = null,
            title = "Substation Switchgear Failure Risk",
            description = "Aging 11kV circuit breakers in Ward 4 substation.",
            category = "INFRASTRUCTURE",
            likelihood = 4,
            impact = 5,
            responsibleDepartmentId = deptId,
            ownerUserId = officerA.userId,
            mitigationSummary = "Thermal imaging & scheduled breaker replacement",
            reviewDateEpochDay = LocalDate.now().minusDays(1).toEpochDay(),
            status = RiskStatus.OPEN,
            actor = officerA
        ) as ComplianceMutationResult.Success).data

        var riskDetail = repository.observeRiskDetail(riskId).first()!!
        assertEquals(20, riskDetail.summary.scoreValue)
        assertEquals(RiskRating.CRITICAL, riskDetail.summary.rating)
        assertTrue(riskDetail.summary.isReviewOverdue)
        assertTrue(riskDetail.summary.calculationExplanation.contains("L(4) × I(5) = 20/25"))

        // Add mitigation + reconfigure scoring model to Weighted Sum (L*2 + I*3) and recalculate open risks
        assertTrue(
            repository.addOrUpdateRiskMitigation(
                riskId = riskId,
                editMitigationId = null,
                controlTitle = "Infrared Thermography Inspection",
                actionPlan = "Inspect feeder panels weekly",
                ownerUserId = technician.userId,
                targetDateEpochDay = LocalDate.now().plusDays(14).toEpochDay(),
                mitigationStatus = RiskMitigationStatus.IN_PROGRESS,
                effectivenessNote = "Initial scan scheduled",
                actor = officerA
            ) is ComplianceMutationResult.Success
        )

        val weightedCfg = RiskScoringConfig(
            method = RiskScoringMethod.WEIGHTED_SUM_5X5,
            likelihoodWeight = 2,
            impactWeight = 3,
            mediumThreshold = 12,
            highThreshold = 17,
            criticalThreshold = 21
        )
        assertTrue(repository.updateRiskScoringConfig(weightedCfg, recalculateOpenRisks = true, actor = officerA) is ComplianceMutationResult.Success)
        // L=4, I=5 -> 4*2 + 5*3 = 23 (>=21 CRITICAL)
        riskDetail = repository.observeRiskDetail(riskId).first()!!
        assertEquals(RiskScoringMethod.WEIGHTED_SUM_5X5, riskDetail.summary.scoringMethod)
        assertEquals(23, riskDetail.summary.scoreValue)

        // Periodic risk review reduces likelihood to 2, impact to 4 -> 2*2 + 4*3 = 16 (MEDIUM) and moves review date ahead
        assertTrue(
            repository.recordRiskReview(
                riskId = riskId,
                assessedLikelihood = 2,
                assessedImpact = 4,
                resultingStatus = RiskStatus.MITIGATING,
                reviewNotes = "Breaker trip coils replaced; residual likelihood reduced.",
                nextReviewDateEpochDay = LocalDate.now().plusDays(30).toEpochDay(),
                actor = officerB
            ) is ComplianceMutationResult.Success
        )
        riskDetail = repository.observeRiskDetail(riskId).first()!!
        assertEquals(16, riskDetail.summary.scoreValue)
        assertEquals(RiskRating.MEDIUM, riskDetail.summary.rating)
        assertEquals(RiskStatus.MITIGATING, riskDetail.summary.status)
        assertFalse(riskDetail.summary.isReviewOverdue)
        assertEquals(1, riskDetail.reviews.size)

        // 2. Corrective Action lifecycle with history + non-self-closure
        val actionId = (repository.createCorrectiveAction(
            complianceRequirementId = null,
            riskId = riskId,
            title = "Install Surge Arresters on Ward 4 Feeder",
            description = "Fit new surge protection and record commissioning test.",
            responsibleDepartmentId = deptId,
            assignedEmployeeUserId = officerA.userId,
            dueDateEpochDay = LocalDate.now().plusDays(7).toEpochDay(),
            actor = officerB
        ) as ComplianceMutationResult.Success).data

        assertTrue(
            repository.updateCorrectiveActionProgress(
                actionId = actionId,
                progressPercentage = 60,
                progressNotes = "Arresters mounted on bay 1 and 2.",
                newStatus = CorrectiveActionStatus.IN_PROGRESS,
                actor = technician
            ) is ComplianceMutationResult.Success
        )

        assertTrue(
            repository.submitCorrectiveActionEvidence(
                actionId = actionId,
                evidenceTitle = "Commissioning Test Certificate",
                fileName = "commissioning_ward4.pdf",
                relativeStoragePath = "compliance_evidence/commissioning_ward4.pdf",
                mimeType = "application/pdf",
                fileSizeBytes = 3072L,
                notes = "All bays tested within spec.",
                actor = officerA
            ) is ComplianceMutationResult.Success
        )

        // Uploader (officerA) cannot verify & close own corrective action evidence
        val selfCloseAttempt = repository.reviewAndCloseCorrectiveAction(
            actionId = actionId,
            decision = CorrectiveActionReviewDecision.APPROVED_FOR_CLOSURE,
            reviewAndClosureNotes = "Trying to close own evidence",
            actor = officerA
        )
        assertTrue(selfCloseAttempt is ComplianceMutationResult.Failure)

        // Independent reviewer (officerB) verifies and closes
        assertTrue(
            repository.reviewAndCloseCorrectiveAction(
                actionId = actionId,
                decision = CorrectiveActionReviewDecision.APPROVED_FOR_CLOSURE,
                reviewAndClosureNotes = "Independently verified against test logs.",
                actor = officerB
            ) is ComplianceMutationResult.Success
        )
        val closedAction = repository.observeCorrectiveActions().first().first { it.actionId == actionId }
        assertEquals(CorrectiveActionStatus.VERIFIED_CLOSED, closedAction.status)
        assertEquals(100, closedAction.progressPercentage)
        assertTrue(closedAction.historyEntries.size >= 4)

        // 3. Performance Management: Target + ACTUAL_VERIFIED / ESTIMATED / DEMONSTRATION + Evidence + Reports
        val indicatorId = (repository.createPerformanceIndicator(
            title = "Substation Fault Restoration Within SLA",
            description = "Percentage of high-voltage faults restored inside 4 hours.",
            category = "INFRASTRUCTURE",
            responsibleDepartmentId = deptId,
            ownerUserId = officerA.userId,
            unitOfMeasurement = "%",
            direction = IndicatorDirection.HIGHER_IS_BETTER,
            reportingFrequency = ReportingFrequency.QUARTERLY,
            actor = officerA
        ) as ComplianceMutationResult.Success).data

        assertTrue(
            repository.setPerformanceTarget(
                indicatorId = indicatorId,
                reportingPeriod = "2026-Q3",
                targetValue = 90.0,
                warningThresholdValue = 80.0,
                periodStartEpochDay = LocalDate.now().minusDays(30).toEpochDay(),
                periodEndEpochDay = LocalDate.now().plusDays(60).toEpochDay(),
                targetRationale = "Approved IDP Energy KPI",
                actor = officerA
            ) is ComplianceMutationResult.Success
        )

        val resultId = (repository.recordPerformanceResult(
            indicatorId = indicatorId,
            reportingPeriod = "2026-Q3",
            actualValue = 85.0,
            dataClassification = PerformanceDataClassification.ESTIMATED,
            calculationNote = "Provisional estimate pending final control-room export.",
            actor = officerB
        ) as ComplianceMutationResult.Success).data

        assertTrue(
            repository.attachPerformanceEvidence(
                resultId = resultId,
                title = "Control Room Provisional Log",
                description = "Exported outage sheet",
                fileName = "outage_log_q3.pdf",
                relativeStoragePath = "performance_evidence/outage_log_q3.pdf",
                mimeType = "application/pdf",
                fileSizeBytes = 1500L,
                actor = officerB
            ) is ComplianceMutationResult.Success
        )

        val indDetail = repository.observePerformanceIndicatorDetail(indicatorId).first()!!
        assertNotNull(indDetail.summary.latestTarget)
        assertEquals(PerformanceStatus.AT_RISK, indDetail.summary.latestResult?.performanceStatus)
        assertEquals(PerformanceDataClassification.ESTIMATED, indDetail.summary.latestResult?.dataClassification)
        assertEquals(1, indDetail.results.first().evidenceList.size)

        val reports = repository.observeComplianceReports().first()
        assertTrue(reports.totalRequirements > 0)
        assertTrue(reports.departmentPerformanceReports.isNotEmpty())
        assertTrue(reports.estimatedCount >= 1)
        assertTrue(reports.closedCorrectiveActions.any { it.actionId == actionId })
    }
}
