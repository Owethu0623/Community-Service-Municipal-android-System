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
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.ProfileUpdateResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.UserRoleType
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IdentityAndAuthIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authPreferences: AuthPreferences
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var identityRepository: IdentityRepositoryImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val seeder = DatabaseSeeder(database)
        authPreferences = AuthPreferences(context)
        authPreferences.clearActiveSessionToken()
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        identityRepository = IdentityRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun citizenRegistration_duplicateRejection_login_profileUpdate_and_logout() = runBlocking {
        val regResult = authRepository.registerCitizen(
            firstName = "Lerato",
            lastName = "Dlamini",
            email = "lerato@example.com",
            phoneNumber = "+27 82 555 0100",
            nationalIdNumber = "9001015009087",
            password = "CitizenTestPassword1",
            confirmPassword = "CitizenTestPassword1"
        )
        assertTrue(regResult is RegistrationResult.Success)
        val registered = (regResult as RegistrationResult.Success).user
        assertEquals(UserRoleType.CITIZEN, registered.primaryRole)

        val duplicate = authRepository.registerCitizen(
            firstName = "Lerato",
            lastName = "Dlamini",
            email = "LERATO@example.com",
            phoneNumber = "+27 82 555 0100",
            nationalIdNumber = "",
            password = "CitizenTestPassword1",
            confirmPassword = "CitizenTestPassword1"
        )
        assertTrue(duplicate is RegistrationResult.EmailAlreadyExists)

        val wrongPassword = authRepository.authenticate(
            email = "lerato@example.com",
            password = "WrongPassword1",
            rememberMe = true
        )
        assertTrue(wrongPassword is AuthResult.InvalidCredentials)

        val loginSuccess = authRepository.authenticate(
            email = "lerato@example.com",
            password = "CitizenTestPassword1",
            rememberMe = true
        )
        assertTrue(loginSuccess is AuthResult.Success)
        val signedIn = (loginSuccess as AuthResult.Success).user
        assertEquals(UserRoleType.CITIZEN, signedIn.primaryRole)
        assertNotNull(signedIn.sessionToken)

        val restored = authRepository.restoreRememberedSession()
        assertNotNull(restored)
        assertEquals("lerato@example.com", restored?.email)

        val profileUpdate = identityRepository.updateOwnProfile(
            userId = signedIn.userId,
            firstName = "Lerato",
            lastName = "Mahlangu",
            phoneNumber = "+27 82 555 0199",
            nationalIdNumber = "9001015009087"
        )
        assertTrue(profileUpdate is ProfileUpdateResult.Success)
        assertEquals("Lerato Mahlangu", (profileUpdate as ProfileUpdateResult.Success).user.fullName)
        assertEquals(UserRoleType.CITIZEN, profileUpdate.user.primaryRole)
        assertEquals(AccountStatus.ACTIVE, profileUpdate.user.accountStatus)

        authRepository.logout(signedIn.sessionToken)
        assertNull(authRepository.restoreRememberedSession())
    }

    @Test
    fun suspendedAccount_isRejected_andAuthorizedRoleLogsIn() = runBlocking {
        authRepository.provisionLocalDemoAccount(
            firstName = "Sipho",
            lastName = "Nkosi",
            email = "suspended@municipality.gov",
            phoneNumber = "0821112222",
            password = "SuspendedPass1",
            roleType = UserRoleType.FINANCE_OFFICER,
            accountStatus = AccountStatus.SUSPENDED
        )

        val suspendedAuth = authRepository.authenticate(
            email = "suspended@municipality.gov",
            password = "SuspendedPass1",
            rememberMe = false
        )
        assertTrue(suspendedAuth is AuthResult.AccountSuspended)

        authRepository.provisionLocalDemoAccount(
            firstName = "Nomsa",
            lastName = "Khumalo",
            email = "finance@municipality.gov",
            phoneNumber = "0823334444",
            password = "FinancePass1",
            roleType = UserRoleType.FINANCE_OFFICER,
            accountStatus = AccountStatus.ACTIVE
        )

        val activeAuth = authRepository.authenticate(
            email = "finance@municipality.gov",
            password = "FinancePass1",
            rememberMe = false
        )
        assertTrue(activeAuth is AuthResult.Success)
        assertEquals(UserRoleType.FINANCE_OFFICER, (activeAuth as AuthResult.Success).user.primaryRole)
    }

    @Test
    fun migration1To2_preservesExistingUserAndRoleData() = runBlocking {
        val dbName = "msmp_migration_test.db"
        context.deleteDatabase(dbName)

        // Create a v1 schema manually and seed a v1 user + role row
        val openHelper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `users` (
                                `userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                                `email` TEXT NOT NULL,
                                `full_name` TEXT NOT NULL,
                                `password_hash` TEXT NOT NULL,
                                `is_active` INTEGER NOT NULL,
                                `created_at_epoch_millis` INTEGER NOT NULL,
                                `updated_at_epoch_millis` INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_email` ON `users` (`email`)")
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
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_roles_roleCode` ON `roles` (`roleCode`)")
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
                        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_permissions_permissionCode` ON `permissions` (`permissionCode`)")
                        db.execSQL(
                            """
                            CREATE TABLE IF NOT EXISTS `user_roles` (
                                `userId` INTEGER NOT NULL,
                                `roleId` INTEGER NOT NULL,
                                `is_primary` INTEGER NOT NULL,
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
                            "INSERT INTO `roles` (`roleId`, `roleCode`, `role_name`, `description`) VALUES (1, 'CITIZEN', 'Citizen', 'Public portal')"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `email`, `full_name`, `password_hash`, `is_active`, `created_at_epoch_millis`, `updated_at_epoch_millis`) VALUES (1, 'legacy@example.com', 'Legacy Citizen', 'pbkdf2_sha256\$65536\$c2FsdA==\$aGFzaA==', 1, 1700000000000, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `user_roles` (`userId`, `roleId`, `is_primary`, `assigned_at_epoch_millis`) VALUES (1, 1, 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        openHelper.writableDatabase.close()

        val migratedDb = Room.databaseBuilder(context, MsmpDatabase::class.java, dbName)
            .addMigrations(MsmpDatabaseMigrations.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()

        val migratedUser = migratedDb.userDao().getUserWithRolesByEmail("legacy@example.com")
        assertNotNull(migratedUser)
        assertEquals("Legacy Citizen", migratedUser?.user?.fullName)
        assertEquals("ACTIVE", migratedUser?.user?.accountStatus)
        assertEquals("CITIZEN", migratedUser?.roles?.firstOrNull()?.roleCode)

        DatabaseSeeder(migratedDb).seedFoundationIfNeeded()
        assertEquals(16, migratedDb.roleDao().getRoleCount())

        migratedDb.close()
        context.deleteDatabase(dbName)
    }
}
