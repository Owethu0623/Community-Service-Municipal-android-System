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
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.DocumentActionResult
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.DocumentConfidentialityLevel
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SystemAdminActionResult
import com.municipal.msmp.domain.model.UploadDocumentInput
import com.municipal.msmp.domain.model.UserRoleType
import java.io.File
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
class SystemAdminRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var seeder: DatabaseSeeder
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var authPreferences: AuthPreferences
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var systemAdminRepository: SystemAdminRepositoryImpl
    private lateinit var documentRepository: DocumentRepositoryImpl
    private val createdFiles = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        seeder = DatabaseSeeder(database)
        passwordHasher = PasswordHasher()
        authPreferences = AuthPreferences(context)
        authPreferences.clearActiveSessionToken()
        attachmentStorageManager = AttachmentStorageManager(context)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = passwordHasher,
            authPreferences = authPreferences
        )
        systemAdminRepository = SystemAdminRepositoryImpl(
            database = database,
            seeder = seeder,
            passwordHasher = passwordHasher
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

    private suspend fun provisionAndSignInStaff(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        role: UserRoleType
    ): AuthenticatedUser {
        val prov = authRepository.provisionLocalDemoAccount(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = "+27 82 555 0101",
            password = password,
            roleType = role,
            accountStatus = AccountStatus.ACTIVE
        )
        assertTrue("Expected demo provisioning success for $email, got $prov", prov is DemoProvisionResult.Success)
        val auth = authRepository.authenticate(email = email, password = password, rememberMe = true)
        assertTrue("Expected login success for $email, got $auth", auth is AuthResult.Success)
        return (auth as AuthResult.Success).user
    }

    private suspend fun registerAndSignInCitizen(
        firstName: String,
        lastName: String,
        email: String,
        password: String
    ): AuthenticatedUser {
        val reg = authRepository.registerCitizen(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = "+27 82 555 0202",
            nationalIdNumber = null,
            password = password,
            confirmPassword = password
        )
        assertTrue("Expected registration success for $email, got $reg", reg is RegistrationResult.Success)
        val auth = authRepository.authenticate(email = email, password = password, rememberMe = true)
        assertTrue("Expected login success for $email, got $auth", auth is AuthResult.Success)
        return (auth as AuthResult.Success).user
    }

    private fun createManagedDummyFile(fileName: String): String {
        val relativePath = "${AttachmentStorageManager.DOCUMENT_CENTRE_DIRECTORY_NAME}/$fileName"
        val target: File = attachmentStorageManager.resolveManagedFile(relativePath)
            ?: error("Could not resolve managed file path for $relativePath")
        target.parentFile?.mkdirs()
        target.writeText("MSMP integration test document content")
        createdFiles += relativePath
        return relativePath
    }

    @Test
    fun deactivateAccount_revokesSessions_blocksSignIn_and_enforcesPermissionCheck() = runBlocking {
        val sysAdmin = provisionAndSignInStaff("Thabo", "Admin", "sysadmin.test@msmp.local", "SysAdminTest1!", UserRoleType.SYSTEM_ADMINISTRATOR)
        val citizen = registerAndSignInCitizen("Sipho", "Citizen", "citizen.test@msmp.local", "CitizenTest1!")
        val technician = provisionAndSignInStaff("Kagiso", "Tech", "tech.test@msmp.local", "TechTest1!", UserRoleType.TECHNICIAN)

        val deniedAttempt = systemAdminRepository.updateUserAccountStatus(
            actor = citizen,
            targetUserId = technician.userId,
            newStatus = AccountStatus.DEACTIVATED,
            reason = "Unauthorised attempt"
        )
        assertTrue(deniedAttempt is SystemAdminActionResult.AccessDenied)

        val deactivateResult = systemAdminRepository.updateUserAccountStatus(
            actor = sysAdmin,
            targetUserId = technician.userId,
            newStatus = AccountStatus.DEACTIVATED,
            reason = "Employee exited municipal service"
        )
        assertTrue(deactivateResult is SystemAdminActionResult.Success)

        val activeSession = database.userSessionDao().getActiveSessionByToken(technician.sessionToken!!)
        assertNull(activeSession)
        assertEquals(0, database.systemAdminDao().countActiveSessionsForUser(technician.userId))
        assertEquals(0, database.systemAdminDao().countInactiveUsersWithActiveSessions())

        val blockedLogin = authRepository.authenticate(
            email = "tech.test@msmp.local",
            password = "TechTest1!",
            rememberMe = false
        )
        assertTrue(blockedLogin is AuthResult.AccountInactive)

        val statusHistory = database.systemAdminDao().getStatusHistoryForUser(technician.userId)
        assertTrue(statusHistory.any { it.newStatus == AccountStatus.DEACTIVATED.code })

        val auditLogs = database.systemAdminDao().getAllAuditLogs()
        assertTrue(auditLogs.any { it.actionType == AuditActionType.ACCOUNT_STATUS_CHANGED.code && it.targetUserId == technician.userId })
    }

    @Test
    fun securePasswordReset_rotatesHash_invalidatesSessions_and_neverExposesPlaintext() = runBlocking {
        val sysAdmin = provisionAndSignInStaff("Thabo", "Admin", "sysadmin.reset@msmp.local", "SysAdminTest1!", UserRoleType.SYSTEM_ADMINISTRATOR)
        val bookingOfficer = provisionAndSignInStaff("Naledi", "Bookings", "booking.reset@msmp.local", "BookingOld1!", UserRoleType.BOOKING_OFFICER)
        val newTempSecret = "RotatedDemoPass99!"

        val resetRes = systemAdminRepository.initiateSecurePasswordReset(
            actor = sysAdmin,
            targetUserId = bookingOfficer.userId,
            reason = "Officer requested supervised password reset",
            temporaryDemoPassword = newTempSecret
        )
        assertTrue(resetRes is SystemAdminActionResult.Success)
        val successMsg = (resetRes as SystemAdminActionResult.Success).message
        assertFalse(successMsg.contains(newTempSecret))

        val oldAttempt = authRepository.authenticate("booking.reset@msmp.local", "BookingOld1!", false)
        assertTrue(oldAttempt is AuthResult.InvalidCredentials)

        val newAttempt = authRepository.authenticate("booking.reset@msmp.local", newTempSecret, false)
        assertTrue(newAttempt is AuthResult.Success)

        val logs = database.systemAdminDao().getAllAuditLogs()
        assertTrue(logs.any { it.actionType == AuditActionType.PASSWORD_RESET_INITIATED.code })
        assertTrue(logs.none { it.summary.contains(newTempSecret) || it.details.contains(newTempSecret) })
    }

    @Test
    fun roleAssignAndRevoke_worksForSysAdmin_and_blocksCitizenSelfPrivilegeEscalation() = runBlocking {
        val sysAdmin = provisionAndSignInStaff("Thabo", "Admin", "sysadmin.roles@msmp.local", "SysAdminTest1!", UserRoleType.SYSTEM_ADMINISTRATOR)
        val citizen = registerAndSignInCitizen("Sipho", "Citizen", "citizen.roles@msmp.local", "CitizenTest1!")
        val hrOfficer = provisionAndSignInStaff("Palesa", "HR", "hr.roles@msmp.local", "HrTestPass1!", UserRoleType.HR_OFFICER)

        val escalation = systemAdminRepository.assignRoleToUser(
            actor = citizen,
            targetUserId = citizen.userId,
            roleType = UserRoleType.SYSTEM_ADMINISTRATOR,
            setAsPrimary = true,
            reason = "Self escalation test"
        )
        assertTrue(escalation is SystemAdminActionResult.AccessDenied)

        val securityEvents = database.systemAdminDao().getAllSecurityEvents()
        assertTrue(
            securityEvents.any {
                it.eventType == SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED.code &&
                    it.actorUserId == citizen.userId
            }
        )

        val assignRes = systemAdminRepository.assignRoleToUser(
            actor = sysAdmin,
            targetUserId = hrOfficer.userId,
            roleType = UserRoleType.SUPERVISOR,
            setAsPrimary = false,
            reason = "Temporary cross-department operational cover"
        )
        assertTrue(assignRes is SystemAdminActionResult.Success)

        val updatedUser = database.userDao().getUserWithRolesById(hrOfficer.userId)
        assertTrue(updatedUser?.roles?.any { it.roleCode == UserRoleType.SUPERVISOR.roleCode } == true)

        val revokeRes = systemAdminRepository.revokeRoleFromUser(
            actor = sysAdmin,
            targetUserId = hrOfficer.userId,
            roleType = UserRoleType.SUPERVISOR,
            reason = "Temporary cover period ended"
        )
        assertTrue(revokeRes is SystemAdminActionResult.Success)

        val roleHistory = database.systemAdminDao().getRoleHistoryForUser(hrOfficer.userId)
        assertTrue(roleHistory.any { it.changeAction == "ASSIGNED" && it.roleCode == UserRoleType.SUPERVISOR.roleCode })
        assertTrue(roleHistory.any { it.changeAction == "REVOKED" && it.roleCode == UserRoleType.SUPERVISOR.roleCode })
    }

    @Test
    fun auditImmutability_and_crossModuleDocumentAccessDenialLogging() = runBlocking {
        val sysAdmin = provisionAndSignInStaff("Thabo", "Admin", "sysadmin.audit@msmp.local", "SysAdminTest1!", UserRoleType.SYSTEM_ADMINISTRATOR)
        val citizen = registerAndSignInCitizen("Sipho", "Citizen", "citizen.audit@msmp.local", "CitizenTest1!")
        val finance = provisionAndSignInStaff("Zanele", "Finance", "finance.audit@msmp.local", "FinanceTest1!", UserRoleType.FINANCE_OFFICER)

        val docPath = createManagedDummyFile("treasury_audit.pdf")
        val uploadRes = documentRepository.uploadNewDocument(
            actingUser = finance,
            input = UploadDocumentInput(
                categoryCode = DocumentCategoryCode.FINANCE,
                title = "Internal Treasury Audit Sheet",
                description = "Restricted finance record",
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                fileName = "treasury_audit.pdf",
                relativeStoragePath = docPath,
                mimeType = "application/pdf",
                fileSizeBytes = 2048L
            )
        )
        assertTrue(uploadRes is DocumentActionResult.Success)
        val restrictedDocId = (uploadRes as DocumentActionResult.Success).documentId!!

        val deniedRead = documentRepository.getAccessibleDocumentDetail(restrictedDocId, citizen)
        assertNull(deniedRead)

        val events = database.systemAdminDao().getAllSecurityEvents()
        assertTrue(
            events.any {
                it.eventType == SecurityEventType.DOCUMENT_ACCESS_DENIED.code &&
                    it.actorUserId == citizen.userId
            }
        )

        val logs = database.systemAdminDao().getAllAuditLogs()
        assertTrue(logs.isNotEmpty())
        val firstLogId = logs.first().auditLogId
        val mutationAttempt = systemAdminRepository.rejectAuditMutationAttempt(
            actor = sysAdmin,
            auditLogId = firstLogId,
            attemptedAction = "MODIFY_SUMMARY"
        )
        assertTrue(mutationAttempt is SystemAdminActionResult.AccessDenied)
    }

    @Test
    fun configurationDepartmentUpdate_and_sanitizedBackupExportExcludeSecrets() = runBlocking {
        val sysAdmin = provisionAndSignInStaff("Thabo", "Admin", "sysadmin.cfg@msmp.local", "SysAdminTest1!", UserRoleType.SYSTEM_ADMINISTRATOR)

        val settingRes = systemAdminRepository.updateSystemSetting(
            actor = sysAdmin,
            settingKey = "MUNICIPAL_NAME",
            newValue = "Metro Civic Governance Authority"
        )
        assertTrue(settingRes is SystemAdminActionResult.Success)
        assertEquals(
            "Metro Civic Governance Authority",
            database.systemAdminDao().getSettingByKey("MUNICIPAL_NAME")?.settingValue
        )

        val deptRes = systemAdminRepository.saveDepartmentConfig(
            actor = sysAdmin,
            departmentId = null,
            departmentCode = "CYBER_SEC",
            name = "Cyber & Digital Governance",
            description = "Manages municipal platform security and records.",
            officeLocation = "Civic Wing B",
            contactEmail = "cyber@msmp.local",
            isActive = true
        )
        assertTrue(deptRes is SystemAdminActionResult.Success)

        val reviewRes = systemAdminRepository.runSecurityReview(sysAdmin)
        assertTrue(reviewRes is SystemAdminActionResult.Success)
        val review = (reviewRes as SystemAdminActionResult.Success).data
        assertEquals(0, review.attentionCount)
        assertTrue(review.checks.any { it.id == "SEC-HASH" && it.status.name == "VERIFIED" })

        val backupRes = systemAdminRepository.buildSanitizedLocalBackupExport(sysAdmin)
        assertTrue(backupRes is SystemAdminActionResult.Success)
        val backup = (backupRes as SystemAdminActionResult.Success).data
        assertTrue(backup.jsonContent.contains("Metro Civic Governance Authority"))
        assertTrue(backup.jsonContent.contains("CYBER_SEC"))
        assertFalse(backup.jsonContent.contains("passwordHash"))
        assertFalse(backup.jsonContent.contains("password_hash"))
        assertFalse(backup.jsonContent.contains("pbkdf2_sha256"))
        assertFalse(backup.jsonContent.contains("sessionToken"))
        assertFalse(backup.jsonContent.contains("session_token"))
    }

    @Test
    fun migration17To18_createsBatch19Tables_and_preservesExistingUsersAndRoles() {
        val dbName = "msmp_migration_17_18_test.db"
        context.deleteDatabase(dbName)

        val openHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(17) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `users` (
                                `userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `email` TEXT NOT NULL,
                                `first_name` TEXT NOT NULL,
                                `last_name` TEXT NOT NULL,
                                `full_name` TEXT NOT NULL,
                                `phone_number` TEXT NOT NULL,
                                `national_id_number` TEXT,
                                `password_hash` TEXT NOT NULL,
                                `account_status` TEXT NOT NULL DEFAULT 'ACTIVE',
                                `failed_login_attempts` INTEGER NOT NULL DEFAULT 0,
                                `locked_until_epoch_millis` INTEGER,
                                `last_login_at_epoch_millis` INTEGER,
                                `is_active` INTEGER NOT NULL,
                                `created_at_epoch_millis` INTEGER NOT NULL,
                                `updated_at_epoch_millis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `roles` (
                                `roleId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `roleCode` TEXT NOT NULL,
                                `role_name` TEXT NOT NULL,
                                `description` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `permissions` (
                                `permissionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `permissionCode` TEXT NOT NULL,
                                `permission_name` TEXT NOT NULL,
                                `module_code` TEXT NOT NULL,
                                `description` TEXT NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `email`, `first_name`, `last_name`, `full_name`, `phone_number`, `password_hash`, `is_active`, `created_at_epoch_millis`, `updated_at_epoch_millis`) VALUES (1, 'preserved@msmp.local', 'Pre', 'Served', 'Pre Served', '+27820001111', 'pbkdf2_sha256\$65536\$c2FsdA==\$aGFzaA==', 1, 1700000000000, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `roles` (`roleId`, `roleCode`, `role_name`, `description`) VALUES (1, 'SYSTEM_ADMINISTRATOR', 'System Administrator', 'Platform admin')"
                        )
                        db.execSQL(
                            "INSERT INTO `permissions` (`permissionId`, `permissionCode`, `permission_name`, `module_code`, `description`) VALUES (1, 'SYS_ADMIN_USERS_MANAGE', 'Manage Users', 'MOD_08_SECURITY', 'Manage user lifecycle')"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = openHelper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_17_18.migrate(db)

        db.query("SELECT email, account_status FROM users WHERE userId = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("preserved@msmp.local", cursor.getString(0))
            assertEquals("ACTIVE", cursor.getString(1))
        }

        val expectedTables = listOf(
            "audit_logs",
            "security_events",
            "role_permissions",
            "user_role_history",
            "account_status_history",
            "system_settings"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { cursor ->
                assertTrue("Missing migrated table $table", cursor.moveToFirst())
            }
        }

        db.execSQL(
            "INSERT INTO `system_settings` (`setting_key`, `setting_category`, `setting_label`, `setting_value`, `value_type`, `description`, `updated_at_epoch_millis`) VALUES ('TEST_KEY', 'SECURITY_POLICY', 'Test Label', '5', 'INTEGER', 'Test description', 1700000000000)"
        )
        db.query("SELECT setting_value FROM system_settings WHERE setting_key='TEST_KEY'").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("5", cursor.getString(0))
        }

        openHelper.close()
        context.deleteDatabase(dbName)
    }
}
