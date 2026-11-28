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
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.ChecklistAnswerInput
import com.municipal.msmp.domain.model.CompletionSubmissionInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.HoldReason
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.ReassignmentReason
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkNoteCategory
import com.municipal.msmp.domain.model.WorkflowActionResult
import java.io.File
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

@RunWith(AndroidJUnit4::class)
class MaintenanceWorkflowRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private lateinit var citizenRepo: MaintenanceRepositoryImpl
    private lateinit var workflowRepo: MaintenanceWorkflowRepositoryImpl
    private val createdRelativePaths = mutableListOf<String>()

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
        attachmentStorageManager = AttachmentStorageManager(context)
        citizenRepo = MaintenanceRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
        workflowRepo = MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    @After
    fun tearDown() {
        createdRelativePaths.forEach { attachmentStorageManager.deleteManagedFile(it) }
        createdRelativePaths.clear()
        database.close()
    }

    @Test
    fun migration3To4_preservesCitizenRequestsAndCreatesBatch5OperationalTables() {
        val dbName = "msmp_migration_3_4_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(3) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        MsmpDatabaseMigrations.MIGRATION_1_2.let {
                            db.execSQL("CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `roles` (`roleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `role_code` TEXT NOT NULL, `role_name` TEXT NOT NULL, `description` TEXT NOT NULL)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_roles_role_code` ON `roles` (`role_code`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `permissions` (`permissionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `permission_code` TEXT NOT NULL, `permission_name` TEXT NOT NULL, `module_code` TEXT NOT NULL, `description` TEXT NOT NULL)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_permissions_permission_code` ON `permissions` (`permission_code`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `user_roles` (`userId` INTEGER NOT NULL, `roleId` INTEGER NOT NULL, `assigned_at_epoch_millis` INTEGER NOT NULL, PRIMARY KEY(`userId`, `roleId`), FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`roleId`) REFERENCES `roles`(`roleId`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `citizen_profiles` (`citizenProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `national_id_number` TEXT, `created_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_citizen_profiles_userId` ON `citizen_profiles` (`userId`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `login_attempts` (`attemptId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `email` TEXT NOT NULL, `userId` INTEGER, `was_successful` INTEGER NOT NULL, `failure_reason` TEXT, `attempted_at_epoch_millis` INTEGER NOT NULL)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `user_sessions` (`sessionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `session_token` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `remember_session` INTEGER NOT NULL, `started_at_epoch_millis` INTEGER NOT NULL, `ended_at_epoch_millis` INTEGER)")
                            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_sessions_session_token` ON `user_sessions` (`session_token`)")
                            db.execSQL("CREATE TABLE IF NOT EXISTS `user_account_history` (`historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `event_type` TEXT NOT NULL, `summary` TEXT NOT NULL, `created_at_epoch_millis` INTEGER NOT NULL)")
                        }
                        MsmpDatabaseMigrations.MIGRATION_2_3.migrate(db)
                        db.execSQL("INSERT INTO `users` (`userId`,`full_name`,`first_name`,`last_name`,`email`,`phone_number`,`password_hash`,`is_active`,`account_status`,`failed_login_attempts`,`created_at_epoch_millis`) VALUES (1,'Citizen One','Citizen','One','citizen1@msmp.org','0820001111','hash',1,'ACTIVE',0,1000)")
                        db.execSQL("INSERT INTO `maintenance_categories` (`categoryId`,`category_code`,`name`,`description`,`sub_types_summary`,`icon_key`,`display_order`,`is_active`,`created_at_epoch_millis`) VALUES (1,'ROAD_MAINTENANCE','Road Maintenance','Roads','Potholes','ROAD',1,1,1000)")
                        db.execSQL("INSERT INTO `maintenance_requests` (`requestId`,`request_reference`,`citizen_user_id`,`category_id`,`title`,`description`,`current_status`,`submitted_at_epoch_millis`,`updated_at_epoch_millis`) VALUES (1,'MSR-2026-00001',1,1,'Pothole on Main','Large pothole','SUBMITTED',1000,1000)")
                    }
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()

        val upgraded = Room.databaseBuilder(context, MsmpDatabase::class.java, dbName)
            .addMigrations(*MsmpDatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()
        runBlocking {
            DatabaseSeeder(upgraded).seedFoundationIfNeeded()
            val preserved = upgraded.maintenanceRequestDao().getRequestByReference("MSR-2026-00001")
            assertNotNull(preserved)
            assertEquals("Pothole on Main", preserved?.title)
            val depts = upgraded.departmentDao().getActiveDepartments()
            assertEquals(5, depts.size)
            val checklist = upgraded.maintenanceCompletionChecklistDao().getActiveChecklistItems()
            assertEquals(5, checklist.size)
        }
        upgraded.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun fullEndToEndWorkflow_enforcesRbac_reworkResubmit_andCitizenPrivacy(): Unit = runBlocking {
        // 1. Register citizen & provision staff roles
        val citizenRes = authRepository.registerCitizen(
            "Lindiwe", "Dlamini", "lindiwe@citizen.org", "0821112222", null, "Pass1234!"
        ) as RegistrationResult.Success
        val citizenId = citizenRes.user.userId

        val admin = (authRepository.provisionLocalDemoAccount(
            "Sipho", "Ndlovu", "admin@msmp.gov", "0111111111", "AdminPass12!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE, "ROADS_TRANSPORT"
        ) as DemoProvisionResult.Success).user

        val sysAdmin = (authRepository.provisionLocalDemoAccount(
            "Kevin", "Root", "sysadmin@msmp.gov", "0111111112", "SysPass12!",
            UserRoleType.SYSTEM_ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val tech = (authRepository.provisionLocalDemoAccount(
            "Thabo", "Mokoena", "tech@msmp.gov", "0111111113", "TechPass12!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE, "ROADS_TRANSPORT", listOf("ROAD_MAINTENANCE")
        ) as DemoProvisionResult.Success).user

        val inactiveTech = (authRepository.provisionLocalDemoAccount(
            "Dormant", "Worker", "inactive@msmp.gov", "0111111114", "TechPass12!",
            UserRoleType.TECHNICIAN, AccountStatus.SUSPENDED, "ROADS_TRANSPORT"
        ) as DemoProvisionResult.Success).user

        val supervisor = (authRepository.provisionLocalDemoAccount(
            "Nomsa", "Khumalo", "supervisor@msmp.gov", "0111111115", "SupPass12!",
            UserRoleType.SUPERVISOR, AccountStatus.ACTIVE, "ROADS_TRANSPORT"
        ) as DemoProvisionResult.Success).user

        // 2. Citizen submits primary + duplicate maintenance requests
        val categories = citizenRepo.getActiveCategories()
        val roadCat = categories.first { it.categoryCode == "ROAD_MAINTENANCE" }

        val primarySub = citizenRepo.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizenId,
                categoryId = roadCat.categoryId,
                title = "Deep pothole outside clinic",
                description = "Severe pothole causing vehicles to swerve onto pavement.",
                locationDescription = "Outside ward clinic gate",
                streetName = "14 Civic Way",
                suburbOrArea = "Central",
                municipalWard = "Ward 3",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success

        val dupSub = citizenRepo.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizenId,
                categoryId = roadCat.categoryId,
                title = "Same pothole outside clinic",
                description = "Duplicate report of the pothole outside clinic.",
                locationDescription = "Outside ward clinic gate",
                streetName = "14 Civic Way",
                suburbOrArea = "Central",
                municipalWard = "Ward 3",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success

        // 3. RBAC blocks Citizen & System Admin from operational actions
        assertTrue(
            workflowRepo.reviewRequest(
                primarySub.requestId, citizenId, ReviewDecision.APPROVE, null, null
            ) is WorkflowActionResult.Failure
        )
        assertTrue(
            workflowRepo.reviewRequest(
                primarySub.requestId, sysAdmin.userId, ReviewDecision.APPROVE, null, null
            ) is WorkflowActionResult.Failure
        )

        // 4. Admin rejects duplicate & approves primary request (preserving original)
        val linkDupRes = workflowRepo.reviewRequest(
            requestId = dupSub.requestId,
            adminUserId = admin.userId,
            decision = ReviewDecision.MARK_DUPLICATE,
            citizenFacingExplanation = "Linked to primary ticket.",
            internalNotes = "Internal admin triage note - never expose",
            duplicateOfRequestId = primarySub.requestId
        )
        assertTrue(linkDupRes is WorkflowActionResult.Success)
        val dupOp = workflowRepo.observeOperationalRequestById(dupSub.requestId).first()
        assertEquals(primarySub.requestId, dupOp?.duplicateOfRequestId)
        assertEquals(MaintenanceRequestStatus.CLOSED, dupOp?.status)

        val approveRes = workflowRepo.reviewRequest(
            requestId = primarySub.requestId,
            adminUserId = admin.userId,
            decision = ReviewDecision.APPROVE,
            citizenFacingExplanation = "Validated for crew repair.",
            internalNotes = "Internal triage note: dispatch asphalt team"
        )
        assertTrue(approveRes is WorkflowActionResult.Success)

        // 5. Priority & Department history recorded; citizen blocked from priority change
        assertTrue(
            workflowRepo.assignOrUpdatePriority(
                primarySub.requestId, citizenId, MaintenancePriority.URGENT, "Citizen hack"
            ) is WorkflowActionResult.Failure
        )
        assertTrue(
            workflowRepo.assignOrUpdatePriority(
                primarySub.requestId, admin.userId, MaintenancePriority.HIGH, "Clinic access hazard"
            ) is WorkflowActionResult.Success
        )
        val roadsDept = workflowRepo.getActiveDepartments().first { it.departmentCode == "ROADS_TRANSPORT" }
        assertTrue(
            workflowRepo.assignOrUpdateDepartment(
                primarySub.requestId, admin.userId, roadsDept.departmentId, "Roads repair scope"
            ) is WorkflowActionResult.Success
        )

        // 6. Inactive technician blocked; active technician assigned & notified
        assertTrue(
            workflowRepo.assignTechnician(
                primarySub.requestId, admin.userId, inactiveTech.userId, "Should fail"
            ) is WorkflowActionResult.Failure
        )
        assertTrue(
            workflowRepo.assignTechnician(
                primarySub.requestId, admin.userId, tech.userId, "Bring cold-mix asphalt"
            ) is WorkflowActionResult.Success
        )
        val techNotifs = workflowRepo.observeOperationalNotifications(tech.userId).first()
        assertTrue(techNotifs.any { it.notificationType == "JOB_ASSIGNED" })

        // 7. Technician executes work: acknowledge, start, progress, hold, reassignment req, notes, materials, evidence
        assertTrue(workflowRepo.acknowledgeAssignment(primarySub.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(workflowRepo.startWork(primarySub.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(
            workflowRepo.recordProgressUpdate(
                primarySub.requestId, tech.userId, "Excavating damaged asphalt base",
                MaintenanceRequestStatus.IN_PROGRESS, 45, true
            ) is WorkflowActionResult.Success
        )
        assertTrue(
            workflowRepo.placeJobOnHold(
                primarySub.requestId, tech.userId, HoldReason.AWAITING_PARTS, "Waiting for bitumen tack coat"
            ) is WorkflowActionResult.Success
        )
        assertTrue(
            workflowRepo.requestReassignment(
                primarySub.requestId, tech.userId, ReassignmentReason.MISSING_EQUIPMENT, "Need plate compactor"
            ) is WorkflowActionResult.Success
        )
        // Reassignment request does NOT remove technician assignment
        val afterReassignReq = workflowRepo.observeOperationalRequestById(primarySub.requestId).first()
        assertEquals(tech.userId, afterReassignReq?.activeAssignment?.technicianUserId)
        assertTrue(afterReassignReq?.hasPendingReassignmentRequest == true)

        assertTrue(workflowRepo.startWork(primarySub.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(
            workflowRepo.addWorkNote(
                primarySub.requestId, tech.userId, WorkNoteCategory.WORK_PERFORMED, "Internal tech observation: sub-base damp"
            ) is WorkflowActionResult.Success
        )
        assertTrue(
            workflowRepo.logMaterialUsed(
                primarySub.requestId, tech.userId, "Cold-mix asphalt", 4.0, "bags", "Compacted in two lifts", "MAT-ASP-25"
            ) is WorkflowActionResult.Success
        )

        val beforePhoto = createManagedDummyPhoto("before.jpg")
        val afterPhoto = createManagedDummyPhoto("after.jpg")
        assertTrue(
            workflowRepo.uploadEvidencePhotos(
                primarySub.requestId, tech.userId, EvidenceType.BEFORE_WORK, listOf(beforePhoto)
            ) is WorkflowActionResult.Success
        )

        // 8. Checklist validation blocks incomplete completion submission
        val checklist = workflowRepo.observeCompletionChecklist().first()
        val incompleteAttempt = workflowRepo.submitCompletion(
            CompletionSubmissionInput(
                requestId = primarySub.requestId,
                technicianUserId = tech.userId,
                workCompletedDescription = "Patched pothole cleanly",
                workCompletionDateEpochMillis = System.currentTimeMillis(),
                outstandingIssues = null,
                technicianComments = null,
                checklistAnswers = listOf(ChecklistAnswerInput(checklist.first().checklistItemId, false)),
                afterWorkPhotos = listOf(afterPhoto)
            )
        )
        assertTrue(incompleteAttempt is WorkflowActionResult.Failure)

        // 9. Valid completion submission transitions to COMPLETION_SUBMITTED
        val allChecked = checklist.map { ChecklistAnswerInput(it.checklistItemId, true, "OK") }
        val round1Submit = workflowRepo.submitCompletion(
            CompletionSubmissionInput(
                requestId = primarySub.requestId,
                technicianUserId = tech.userId,
                workCompletedDescription = "Excavated, sealed, and compacted pothole flush with road surface.",
                workCompletionDateEpochMillis = System.currentTimeMillis(),
                outstandingIssues = null,
                technicianComments = "Ready for supervisor inspection.",
                checklistAnswers = allChecked,
                afterWorkPhotos = listOf(afterPhoto)
            )
        )
        assertTrue(round1Submit is WorkflowActionResult.Success)
        val submittedDetail = workflowRepo.observeOperationalRequestById(primarySub.requestId).first()!!
        assertEquals(MaintenanceRequestStatus.COMPLETION_SUBMITTED, submittedDetail.status)
        val round1VerId = submittedDetail.latestVerification!!.verificationId

        // 10. Supervisor cannot verify own work; returns for rework, tech resubmits Round 2, supervisor approves
        val selfVerifyAttempt = workflowRepo.verifyCompletion(
            primarySub.requestId, round1VerId, tech.userId, VerificationDecision.APPROVE_COMPLETION, null
        )
        assertTrue(selfVerifyAttempt is WorkflowActionResult.Failure)

        val reworkRes = workflowRepo.verifyCompletion(
            primarySub.requestId, round1VerId, supervisor.userId, VerificationDecision.RETURN_FOR_REWORK,
            "Edge seal around north kerb needs additional compaction."
        )
        assertTrue(reworkRes is WorkflowActionResult.Success)
        val postReworkNotifs = workflowRepo.observeOperationalNotifications(tech.userId).first()
        assertTrue(postReworkNotifs.any { it.notificationType == "REWORK_RETURNED" })

        assertTrue(workflowRepo.startWork(primarySub.requestId, tech.userId) is WorkflowActionResult.Success)
        val round2Submit = workflowRepo.submitCompletion(
            CompletionSubmissionInput(
                requestId = primarySub.requestId,
                technicianUserId = tech.userId,
                workCompletedDescription = "Re-compacted north kerb edge and applied bitumen seal.",
                workCompletionDateEpochMillis = System.currentTimeMillis(),
                outstandingIssues = null,
                technicianComments = "Rework complete.",
                checklistAnswers = allChecked,
                afterWorkPhotos = emptyList() // Already has AFTER_WORK photo from Round 1
            )
        )
        assertTrue(round2Submit is WorkflowActionResult.Success)
        val afterRound2 = workflowRepo.observeOperationalRequestById(primarySub.requestId).first()!!
        assertEquals(2, afterRound2.verifications.size)
        val round2VerId = afterRound2.latestVerification!!.verificationId

        val finalApprove = workflowRepo.verifyCompletion(
            primarySub.requestId, round2VerId, supervisor.userId, VerificationDecision.APPROVE_COMPLETION,
            "Site inspected and flush. Approved."
        )
        assertTrue(finalApprove is WorkflowActionResult.Success)
        val completedDetail = workflowRepo.observeOperationalRequestById(primarySub.requestId).first()!!
        assertEquals(MaintenanceRequestStatus.COMPLETED, completedDetail.status)

        // 11. Citizen privacy check: citizen NEVER sees internal triage notes, internal tech notes, or unexposed evidence
        val citizenSafe = citizenRepo.getCitizenRequestDetail(primarySub.requestId, citizenId)!!
        assertEquals(MaintenanceRequestStatus.COMPLETED, citizenSafe.status)
        assertTrue(citizenSafe.attachments.isEmpty())
        assertFalse(citizenSafe.publicComments.any { it.commentText.contains("never expose", ignoreCase = true) })
        assertFalse(citizenSafe.publicComments.any { it.commentText.contains("Internal triage note", ignoreCase = true) })
        assertFalse(citizenSafe.statusHistory.any { it.changeReason.contains("sub-base damp") })

        // 12. Technician profile management check
        val updateProfileRes = workflowRepo.updateTechnicianProfile(
            admin.userId, tech.userId, roadsDept.departmentId, EmployeeEmploymentStatus.ON_LEAVE, false, emptyList()
        )
        assertTrue(updateProfileRes is WorkflowActionResult.Success)
    }

    private fun createManagedDummyPhoto(fileName: String): StagedPhotoDraft {
        val dir = File(context.filesDir, AttachmentStorageManager.BASE_DIRECTORY_NAME).apply { mkdirs() }
        val file = File(dir, "test_${System.nanoTime()}_$fileName")
        file.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
        val rel = "${AttachmentStorageManager.BASE_DIRECTORY_NAME}/${file.name}"
        createdRelativePaths += rel
        return StagedPhotoDraft(
            localId = file.name,
            fileName = fileName,
            relativeStoragePath = rel,
            mimeType = "image/jpeg",
            fileSizeBytes = file.length()
        )
    }
}
