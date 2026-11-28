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
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.DocumentAccessLevel
import com.municipal.msmp.domain.model.DocumentActionResult
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.DocumentConfidentialityLevel
import com.municipal.msmp.domain.model.GrantDocumentAccessInput
import com.municipal.msmp.domain.model.NotificationActionResult
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.PublishNotificationInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.UploadDocumentInput
import com.municipal.msmp.domain.model.UploadDocumentVersionInput
import com.municipal.msmp.domain.model.UserRoleType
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
class NotificationDocumentRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var notificationRepository: NotificationRepositoryImpl
    private lateinit var documentRepository: DocumentRepositoryImpl
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private val createdFiles = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        attachmentStorageManager = AttachmentStorageManager(context)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        notificationRepository = NotificationRepositoryImpl(
            database = database,
            seeder = seeder
        )
        documentRepository = DocumentRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    @After
    fun tearDown() {
        createdFiles.forEach { attachmentStorageManager.deleteManagedFile(it) }
        database.close()
    }

    private fun createManagedDummyFile(fileName: String, content: String = "MSMP sample document bytes"): String {
        val relativePath = "${AttachmentStorageManager.DOCUMENT_CENTRE_DIRECTORY_NAME}/$fileName"
        val target: File = attachmentStorageManager.resolveManagedFile(relativePath)
            ?: error("Could not resolve managed file path for $relativePath")
        target.parentFile?.mkdirs()
        target.writeText(content)
        createdFiles += relativePath
        return relativePath
    }

    @Test
    fun migration8To9_preservesExistingDataAndCreatesBatch10Tables() {
        val dbName = "msmp_migration_8_9_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(8) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Sipho Nkosi', 'Sipho', 'Nkosi', 'sipho@citizen.org', '0821112222', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_8_9.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("sipho@citizen.org", c.getString(0))
        }

        val expectedTables = listOf(
            "notifications",
            "notification_preferences",
            "notification_read_states",
            "document_categories",
            "documents",
            "document_versions",
            "document_access_controls"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_8_9", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun notifications_enforceOwnershipUnreadCountsPreferencesAndAllElevenCategories(): Unit = runBlocking {
        val citizenA = (authRepository.registerCitizen(
            "Ayanda", "Zulu", "ayanda@citizen.org", "0821234567", null, "StrongPass1!"
        ) as RegistrationResult.Success).user
        val citizenB = (authRepository.registerCitizen(
            "Bongani", "Mthembu", "bongani@citizen.org", "0827654321", null, "StrongPass2!"
        ) as RegistrationResult.Success).user

        notificationRepository.ensureUserNotificationBaseline(citizenA.userId)
        notificationRepository.ensureUserNotificationBaseline(citizenB.userId)

        val baselineUnreadA = notificationRepository.observeUnreadCount(citizenA.userId).first()
        assertTrue(baselineUnreadA > 0)

        // Publish across all 11 required categories to citizenA
        val publishedIds = NotificationCategory.entries.map { category ->
            val res = notificationRepository.publishNotification(
                PublishNotificationInput(
                    recipientUserId = citizenA.userId,
                    category = category,
                    title = "${category.displayName} Alert",
                    message = "Local device notice for ${category.code}",
                    priority = NotificationPriority.NORMAL
                )
            ) as NotificationActionResult.Success
            res.notificationId!!
        }

        val listA = notificationRepository.observeNotificationsForUser(citizenA.userId).first()
        val categoriesPresent = listA.map { it.category }.toSet()
        assertEquals(NotificationCategory.entries.toSet(), categoriesPresent)

        val updatedUnreadA = notificationRepository.observeUnreadCount(citizenA.userId).first()
        assertEquals(baselineUnreadA + 11, updatedUnreadA)

        // Ownership enforcement: citizenB cannot inspect or mark citizenA's notification read
        val targetNotifId = publishedIds.first()
        assertNull(notificationRepository.getNotificationDetail(targetNotifId, citizenB.userId))
        val crossMarkAttempt = notificationRepository.markNotificationAsRead(targetNotifId, citizenB.userId)
        assertTrue(crossMarkAttempt is NotificationActionResult.AccessDenied)

        // Owner marks single notification read -> unread decrements by 1
        assertTrue(
            notificationRepository.markNotificationAsRead(targetNotifId, citizenA.userId) is NotificationActionResult.Success
        )
        assertEquals(updatedUnreadA - 1, notificationRepository.observeUnreadCount(citizenA.userId).first())

        // Preferences: disable INVOICES alerts -> new INVOICES alert skipped
        assertTrue(
            notificationRepository.updatePreference(
                actingUserId = citizenA.userId,
                category = NotificationCategory.INVOICES,
                inAppEnabled = false,
                digestSummaryEnabled = false,
                urgentOnly = false
            ) is NotificationActionResult.Success
        )
        val skippedInvoiceRes = notificationRepository.publishNotification(
            PublishNotificationInput(
                recipientUserId = citizenA.userId,
                category = NotificationCategory.INVOICES,
                title = "Skipped Invoice",
                message = "Should be suppressed by preference"
            )
        ) as NotificationActionResult.Success
        assertNull(skippedInvoiceRes.notificationId)

        // Preferences: urgentOnly for MAINTENANCE skips NORMAL and delivers URGENT
        assertTrue(
            notificationRepository.updatePreference(
                actingUserId = citizenA.userId,
                category = NotificationCategory.MAINTENANCE,
                inAppEnabled = true,
                digestSummaryEnabled = false,
                urgentOnly = true
            ) is NotificationActionResult.Success
        )
        val skippedNormal = notificationRepository.publishNotification(
            PublishNotificationInput(
                recipientUserId = citizenA.userId,
                category = NotificationCategory.MAINTENANCE,
                title = "Routine Maintenance",
                message = "Normal priority skipped",
                priority = NotificationPriority.NORMAL
            )
        ) as NotificationActionResult.Success
        assertNull(skippedNormal.notificationId)

        val deliveredUrgent = notificationRepository.publishNotification(
            PublishNotificationInput(
                recipientUserId = citizenA.userId,
                category = NotificationCategory.MAINTENANCE,
                title = "Emergency Pipe Burst",
                message = "Urgent alert delivered",
                priority = NotificationPriority.URGENT
            )
        ) as NotificationActionResult.Success
        assertNotNull(deliveredUrgent.notificationId)

        // Mark all read clears unread count to 0 for citizenA without affecting citizenB
        val unreadBBefore = notificationRepository.observeUnreadCount(citizenB.userId).first()
        assertTrue(unreadBBefore > 0)
        assertTrue(
            notificationRepository.markAllNotificationsAsRead(citizenA.userId) is NotificationActionResult.Success
        )
        assertEquals(0, notificationRepository.observeUnreadCount(citizenA.userId).first())
        assertEquals(unreadBBefore, notificationRepository.observeUnreadCount(citizenB.userId).first())
    }

    @Test
    fun documents_enforceValidationStorageRetrievalVersioningAndRbac(): Unit = runBlocking {
        val citizen1 = (authRepository.registerCitizen(
            "Thandi", "Dube", "thandi@citizen.org", "0831110001", null, "StrongPass1!"
        ) as RegistrationResult.Success).user
        val citizen2 = (authRepository.registerCitizen(
            "Vusi", "Khumalo", "vusi@citizen.org", "0831110002", null, "StrongPass2!"
        ) as RegistrationResult.Success).user
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Noluthando", "Mahlangu", "hr.officer@msmp.gov", "0113334441", "HrPass1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val bookingOfficer = (authRepository.provisionLocalDemoAccount(
            "Dumisani", "Ndlovu", "booking.officer@msmp.gov", "0113334442", "BookPass1!",
            UserRoleType.BOOKING_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val adminOfficer = (authRepository.provisionLocalDemoAccount(
            "Palesa", "Radebe", "admin.officer@msmp.gov", "0113334443", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        // Categories seed all 10 required categories
        val categories = documentRepository.observeCategories().first()
        assertEquals(10, categories.size)
        assertEquals(DocumentCategoryCode.entries.toSet(), categories.map { it.categoryCode }.toSet())

        val validPath1 = createManagedDummyFile("test_id_v1.pdf", "Certified ID document content")
        val validPath2 = createManagedDummyFile("test_id_v2.pdf", "Updated certified ID document content")

        // Validation: reject unsupported MIME and oversized metadata
        val badMimeResult = documentRepository.uploadNewDocument(
            actingUser = citizen1,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.IDENTITY,
                title = "Bad File",
                description = "Executable blocked",
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                fileName = "script.exe",
                relativeStoragePath = validPath1,
                mimeType = "application/x-msdownload",
                fileSizeBytes = 1024L
            )
        )
        assertTrue(badMimeResult is DocumentActionResult.ValidationError)

        val oversizedResult = documentRepository.uploadNewDocument(
            actingUser = citizen1,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.IDENTITY,
                title = "Too Large",
                description = "Over 10MB",
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                fileName = "huge.pdf",
                relativeStoragePath = validPath1,
                mimeType = "application/pdf",
                fileSizeBytes = AttachmentStorageManager.MAX_DOCUMENT_CENTRE_SIZE_BYTES + 10L
            )
        )
        assertTrue(oversizedResult is DocumentActionResult.ValidationError)

        // RBAC: Citizen blocked from staff-only CONTRACTS category or INTERNAL_STAFF confidentiality
        val staffCategoryAttempt = documentRepository.uploadNewDocument(
            actingUser = citizen1,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.CONTRACTS,
                title = "Municipal Contract",
                description = "Not allowed for citizen",
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                fileName = "contract.pdf",
                relativeStoragePath = validPath1,
                mimeType = "application/pdf",
                fileSizeBytes = 256L
            )
        )
        assertTrue(staffCategoryAttempt is DocumentActionResult.AccessDenied)

        // Valid upload by citizen1 (CONFIDENTIAL_OWNER_ONLY)
        val uploadSuccess = documentRepository.uploadNewDocument(
            actingUser = citizen1,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.IDENTITY,
                title = "National ID Copy",
                description = "Certified green ID copy for municipal records",
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                fileName = "test_id_v1.pdf",
                relativeStoragePath = validPath1,
                mimeType = "application/pdf",
                fileSizeBytes = 29L
            )
        ) as DocumentActionResult.Success
        val docId = uploadSuccess.documentId!!

        // Owner retrieves metadata + physical file exists inside managed storage
        val ownerView = documentRepository.getAccessibleDocumentDetail(docId, citizen1)
        assertNotNull(ownerView)
        assertEquals(1, ownerView!!.currentVersionNumber)
        val resolvedFile = attachmentStorageManager.resolveManagedFile(ownerView.latestVersion!!.relativeStoragePath)
        assertNotNull(resolvedFile)
        assertTrue(resolvedFile!!.exists())

        // Confidentiality isolation: citizen2, hrOfficer, and adminOfficer cannot view without grant
        assertNull(documentRepository.getAccessibleDocumentDetail(docId, citizen2))
        assertNull(documentRepository.getAccessibleDocumentDetail(docId, hrOfficer))
        assertNull(documentRepository.getAccessibleDocumentDetail(docId, adminOfficer))
        assertFalse(
            documentRepository.observeAccessibleDocuments(citizen2).first().any { it.documentId == docId }
        )

        // Owner grants VIEW access to HR Officer -> HR Officer can view, cannot upload version
        assertTrue(
            documentRepository.grantAccess(
                actingUser = citizen1,
                input = GrantDocumentAccessInput(
                    documentId = docId,
                    granteeUserEmailOrNull = hrOfficer.email,
                    accessLevel = DocumentAccessLevel.VIEW,
                    notes = "Identity verification check"
                )
            ) is DocumentActionResult.Success
        )
        val hrView = documentRepository.getAccessibleDocumentDetail(docId, hrOfficer)
        assertNotNull(hrView)
        assertFalse(hrView!!.canCurrentUserUploadVersion)

        val blockedVersionByViewGrantee = documentRepository.uploadDocumentVersion(
            actingUser = hrOfficer,
            input = UploadDocumentVersionInput(
                documentId = docId,
                fileName = "test_id_v2.pdf",
                relativeStoragePath = validPath2,
                mimeType = "application/pdf",
                fileSizeBytes = 37L
            )
        )
        assertTrue(blockedVersionByViewGrantee is DocumentActionResult.AccessDenied)

        // Owner uploads version 2 -> version increments to 2
        val ownerV2 = documentRepository.uploadDocumentVersion(
            actingUser = citizen1,
            input = UploadDocumentVersionInput(
                documentId = docId,
                fileName = "test_id_v2.pdf",
                relativeStoragePath = validPath2,
                mimeType = "application/pdf",
                fileSizeBytes = 37L,
                changeNotes = "Clearer scan"
            )
        )
        assertTrue(ownerV2 is DocumentActionResult.Success)
        val updatedOwnerView = documentRepository.getAccessibleDocumentDetail(docId, citizen1)!!
        assertEquals(2, updatedOwnerView.currentVersionNumber)
        assertEquals(2, updatedOwnerView.versions.size)

        // Owner revokes HR Officer access -> HR Officer blocked again
        val grantId = updatedOwnerView.activeAccessGrants.first().accessId
        assertTrue(
            documentRepository.revokeAccess(citizen1, docId, grantId) is DocumentActionResult.Success
        )
        assertNull(documentRepository.getAccessibleDocumentDetail(docId, hrOfficer))

        // Role-restricted RECRUITMENT doc uploaded by citizen1 -> HR Officer sees it, Booking Officer does not
        val recruitmentPath = createManagedDummyFile("cv_thandi.pdf", "CV PDF bytes")
        val recDoc = documentRepository.uploadNewDocument(
            actingUser = citizen1,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.RECRUITMENT,
                title = "Applicant CV",
                description = "Municipal clerk application CV",
                confidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
                fileName = "cv_thandi.pdf",
                relativeStoragePath = recruitmentPath,
                mimeType = "application/pdf",
                fileSizeBytes = 12L
            )
        ) as DocumentActionResult.Success
        assertNotNull(documentRepository.getAccessibleDocumentDetail(recDoc.documentId!!, hrOfficer))
        assertNull(documentRepository.getAccessibleDocumentDetail(recDoc.documentId!!, bookingOfficer))
    }
}
