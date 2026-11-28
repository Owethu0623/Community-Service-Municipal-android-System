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
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.domain.model.EditMaintenanceRequestInput
import com.municipal.msmp.domain.model.MaintenanceActionResult
import com.municipal.msmp.domain.model.MaintenanceRequestFilter
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.presentation.screens.maintenance.MyMaintenanceRequestsViewModel
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MaintenanceRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authPreferences: AuthPreferences
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private lateinit var maintenanceRepository: MaintenanceRepositoryImpl
    private lateinit var dashboardRepository: CitizenDashboardRepositoryImpl
    private val createdRelativePaths = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        authPreferences = AuthPreferences(context)
        authPreferences.clearActiveSessionToken()
        val seeder = DatabaseSeeder(database)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        attachmentStorageManager = AttachmentStorageManager(context)
        maintenanceRepository = MaintenanceRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
        dashboardRepository = CitizenDashboardRepositoryImpl(
            database = database,
            authPreferences = authPreferences
        )
    }

    @After
    fun tearDown() {
        createdRelativePaths.forEach { attachmentStorageManager.deleteManagedFile(it) }
        createdRelativePaths.clear()
        database.close()
    }

    @Test
    fun migration2To3_preservesExistingUsersAndCreatesModule2Tables() {
        val dbName = "msmp_migration_2_3_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(2) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `users` (
                                `userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `full_name` TEXT NOT NULL,
                                `first_name` TEXT NOT NULL DEFAULT '',
                                `last_name` TEXT NOT NULL DEFAULT '',
                                `email` TEXT NOT NULL,
                                `phone_number` TEXT NOT NULL DEFAULT '',
                                `password_hash` TEXT NOT NULL,
                                `is_active` INTEGER NOT NULL,
                                `account_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                                `failed_login_attempts` INTEGER NOT NULL DEFAULT 0,
                                `locked_until_epoch_millis` INTEGER,
                                `last_login_at_epoch_millis` INTEGER,
                                `created_at_epoch_millis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `roles` (
                                `roleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `role_code` TEXT NOT NULL,
                                `role_name` TEXT NOT NULL,
                                `description` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_roles_role_code` ON `roles` (`role_code`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `permissions` (
                                `permissionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `permission_code` TEXT NOT NULL,
                                `permission_name` TEXT NOT NULL,
                                `module_code` TEXT NOT NULL,
                                `description` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_permissions_permission_code` ON `permissions` (`permission_code`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `user_roles` (
                                `userId` INTEGER NOT NULL,
                                `roleId` INTEGER NOT NULL,
                                `assigned_at_epoch_millis` INTEGER NOT NULL,
                                PRIMARY KEY(`userId`, `roleId`),
                                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE,
                                FOREIGN KEY(`roleId`) REFERENCES `roles`(`roleId`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_roles_userId` ON `user_roles` (`userId`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_roles_roleId` ON `user_roles` (`roleId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `citizen_profiles` (
                                `citizenProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `userId` INTEGER NOT NULL,
                                `national_id_number` TEXT,
                                `created_at_epoch_millis` INTEGER NOT NULL,
                                `updated_at_epoch_millis` INTEGER NOT NULL,
                                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_citizen_profiles_userId` ON `citizen_profiles` (`userId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `login_attempts` (
                                `attemptId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `email` TEXT NOT NULL,
                                `userId` INTEGER,
                                `was_successful` INTEGER NOT NULL,
                                `failure_reason` TEXT,
                                `attempted_at_epoch_millis` INTEGER NOT NULL,
                                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE SET NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_login_attempts_email` ON `login_attempts` (`email`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_login_attempts_userId` ON `login_attempts` (`userId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `user_sessions` (
                                `sessionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `userId` INTEGER NOT NULL,
                                `session_token` TEXT NOT NULL,
                                `is_active` INTEGER NOT NULL,
                                `remember_session` INTEGER NOT NULL,
                                `started_at_epoch_millis` INTEGER NOT NULL,
                                `ended_at_epoch_millis` INTEGER,
                                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_user_sessions_session_token` ON `user_sessions` (`session_token`)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_sessions_userId` ON `user_sessions` (`userId`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `user_account_history` (
                                `historyId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `userId` INTEGER NOT NULL,
                                `event_type` TEXT NOT NULL,
                                `summary` TEXT NOT NULL,
                                `created_at_epoch_millis` INTEGER NOT NULL,
                                FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE INDEX IF NOT EXISTS `index_user_account_history_userId` ON `user_account_history` (`userId`)")

                        db.execSQL(
                            """
                            INSERT INTO `users` (`full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`)
                            VALUES ('Preserved Citizen', 'Preserved', 'Citizen', 'preserved@example.com', '+27 82 111 2222', 'hash', 1, 'ACTIVE', 0, 1700000000000)
                            """.trimIndent()
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, MsmpDatabase::class.java, dbName)
            .addMigrations(*MsmpDatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        runBlocking {
            val preservedUser = migratedDb.userDao().getByEmail("preserved@example.com")
            assertNotNull(preservedUser)
            assertEquals("Preserved Citizen", preservedUser?.fullName)

            val seeder = DatabaseSeeder(migratedDb)
            seeder.seedFoundationIfNeeded()
            assertEquals(7, migratedDb.maintenanceCategoryDao().getCategoryCount())
        }

        migratedDb.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun maintenanceWorkflow_submissionOwnershipEditCancelAndDashboardStats() = runBlocking {
        val citizen1 = registerCitizen("Thabo", "Ndlovu", "thabo@example.com")
        val citizen2 = registerCitizen("Naledi", "Khumalo", "naledi@example.com")

        val categories = maintenanceRepository.getActiveCategories()
        assertEquals(7, categories.size)
        // Idempotent repeat seeding check
        assertEquals(7, maintenanceRepository.getActiveCategories().size)

        val photoPath = createManagedTestPhoto("pothole_evidence.jpg")
        val submitResult = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen1,
                categoryId = categories.first().categoryId,
                title = "Deep pothole near Elm Street crossing",
                description = "Large pothole across the southbound lane causing vehicles to swerve.",
                locationDescription = "Outside erf 19 south kerb",
                streetName = "19 Elm Street",
                suburbOrArea = "Central West",
                municipalWard = "Ward 4",
                additionalInstructions = "Visible from corner traffic lights",
                latitude = -26.2041,
                longitude = 28.0473,
                locationSource = "MANUAL_WITH_GPS",
                photos = listOf(
                    StagedPhotoDraft(
                        localId = "photo1",
                        fileName = "pothole_evidence.jpg",
                        relativeStoragePath = photoPath,
                        mimeType = "image/jpeg",
                        fileSizeBytes = 2048L
                    )
                )
            )
        )
        assertTrue(submitResult is MaintenanceSubmissionResult.Success)
        val success = submitResult as MaintenanceSubmissionResult.Success
        assertTrue(success.requestReference.startsWith("MSR-"))

        // Validation failure check
        val invalidResult = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen1,
                categoryId = categories.first().categoryId,
                title = "Hi",
                description = "Too short",
                locationDescription = "A",
                streetName = "B",
                suburbOrArea = "C",
                municipalWard = null,
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        )
        assertTrue(invalidResult is MaintenanceSubmissionResult.Failure)

        // Ownership isolation check
        assertNull(maintenanceRepository.getCitizenRequestDetail(success.requestId, citizen2))
        val citizen1Detail = maintenanceRepository.getCitizenRequestDetail(success.requestId, citizen1)
        assertNotNull(citizen1Detail)
        assertEquals(MaintenanceRequestStatus.SUBMITTED, citizen1Detail?.status)
        assertEquals(1, citizen1Detail?.attachments?.size)
        assertEquals(1, citizen1Detail?.statusHistory?.size)

        // Internal notes must never be surfaced to citizens
        database.maintenanceRequestCommentDao().insertComment(
            MaintenanceRequestCommentEntity(
                maintenanceRequestId = success.requestId,
                authorUserId = citizen2,
                commentText = "Internal dispatch crew phone number 555-0000",
                commentVisibility = MaintenanceRequestCommentEntity.VISIBILITY_INTERNAL_ADMIN,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
        val afterInternalComment = maintenanceRepository.getCitizenRequestDetail(success.requestId, citizen1)
        assertTrue(afterInternalComment?.publicComments?.isEmpty() == true)

        // Edit eligible request in SUBMITTED status
        val editResult = maintenanceRepository.updateCitizenRequest(
            EditMaintenanceRequestInput(
                requestId = success.requestId,
                citizenUserId = citizen1,
                categoryId = categories[1].categoryId,
                title = "Water leak and pavement erosion at Elm Street",
                description = "Updated report: steady water leak pooling near the kerb and damaging tarmac.",
                locationDescription = "Outside erf 19 south kerb next to hydrant",
                streetName = "19 Elm Street",
                suburbOrArea = "Central West",
                municipalWard = "Ward 4",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = citizen1Detail!!.attachments.map {
                    StagedPhotoDraft(
                        localId = "existing_${it.attachmentId}",
                        existingAttachmentId = it.attachmentId,
                        fileName = it.fileName,
                        relativeStoragePath = it.relativeStoragePath,
                        mimeType = it.mimeType,
                        fileSizeBytes = it.fileSizeBytes
                    )
                }
            )
        )
        assertTrue(editResult is MaintenanceActionResult.Success)

        // Search and filter checks
        val allForCitizen = maintenanceRepository.observeCitizenRequests(citizen1).first()
        val filteredBySubmitted = MyMaintenanceRequestsViewModel.applyFilters(
            requests = allForCitizen,
            filter = MaintenanceRequestFilter.SUBMITTED,
            query = success.requestReference
        )
        assertEquals(1, filteredBySubmitted.size)

        // Verify live dashboard stats reflect 1 total, 1 in progress, 0 completed
        val snapshot = dashboardRepository.observeDashboardSnapshot(citizen1).first()
        assertEquals(1, snapshot.stats.first { it.id == "total_maintenance" }.count)
        assertEquals(1, snapshot.stats.first { it.id == "in_progress_requests" }.count)
        assertEquals(0, snapshot.stats.first { it.id == "completed_requests" }.count)

        // Post-assignment cancellation request should NOT directly change status to CANCELLED
        database.maintenanceRequestDao().updateRequestStatus(
            requestId = success.requestId,
            newStatus = MaintenanceRequestStatus.IN_PROGRESS.code,
            updatedAtEpochMillis = System.currentTimeMillis(),
            closedAtEpochMillis = null
        )
        val cannotEditInProgress = maintenanceRepository.updateCitizenRequest(
            EditMaintenanceRequestInput(
                requestId = success.requestId,
                citizenUserId = citizen1,
                categoryId = categories[1].categoryId,
                title = "Attempt edit while in progress",
                description = "Should be blocked because field work already started.",
                locationDescription = "Outside erf 19",
                streetName = "19 Elm Street",
                suburbOrArea = "Central West",
                municipalWard = null,
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        )
        assertTrue(cannotEditInProgress is MaintenanceActionResult.Failure)

        val postWorkCancelRequest = maintenanceRepository.cancelOrRequestCancellation(
            requestId = success.requestId,
            citizenUserId = citizen1,
            reason = "Emergency contractor already attended temporarily"
        )
        assertTrue(postWorkCancelRequest is MaintenanceActionResult.Success)
        val afterPostWorkCancel = maintenanceRepository.getCitizenRequestDetail(success.requestId, citizen1)
        assertEquals(MaintenanceRequestStatus.IN_PROGRESS, afterPostWorkCancel?.status)
        assertEquals(1, afterPostWorkCancel?.publicComments?.size)

        // Second request cancelled pre-work should transition to CANCELLED and preserve history
        val secondSubmit = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen1,
                categoryId = categories[2].categoryId,
                title = "Streetlight flickering outside park",
                description = "Municipal streetlight pole #18 flickers intermittently every evening.",
                locationDescription = "North park gate entrance",
                streetName = "8 Park Lane",
                suburbOrArea = "Central West",
                municipalWard = "Ward 4",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success

        val directCancel = maintenanceRepository.cancelOrRequestCancellation(
            requestId = secondSubmit.requestId,
            citizenUserId = citizen1,
            reason = "Light bulb replaced during scheduled patrol"
        )
        assertTrue(directCancel is MaintenanceActionResult.Success)
        val cancelledDetail = maintenanceRepository.getCitizenRequestDetail(secondSubmit.requestId, citizen1)
        assertEquals(MaintenanceRequestStatus.CANCELLED, cancelledDetail?.status)
        assertFalse(cancelledDetail?.canCitizenEdit == true)
        assertEquals(2, cancelledDetail?.statusHistory?.size)
    }

    private suspend fun registerCitizen(first: String, last: String, email: String): Long {
        val result = authRepository.registerCitizen(
            firstName = first,
            lastName = last,
            email = email,
            phoneNumber = "+27 83 555 0199",
            nationalIdNumber = "",
            password = "CitizenStrongPassword1",
            confirmPassword = "CitizenStrongPassword1"
        )
        return (result as RegistrationResult.Success).user.userId
    }

    private fun createManagedTestPhoto(fileName: String): String {
        val dir = File(context.filesDir, AttachmentStorageManager.BASE_DIRECTORY_NAME).apply { mkdirs() }
        val file = File(dir, "test_${System.nanoTime()}_$fileName")
        file.writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xD9.toByte()))
        val rel = "${AttachmentStorageManager.BASE_DIRECTORY_NAME}/${file.name}"
        createdRelativePaths += rel
        return rel
    }
}
