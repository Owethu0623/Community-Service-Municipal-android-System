package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.CitizenProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.LoginAttemptEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity
import com.municipal.msmp.data.local.entity.UserSessionEntity
import com.municipal.msmp.data.local.relation.UserWithRoles
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.PasswordResetResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.AuthRepository
import java.time.LocalDate
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

/**
 * Local demonstration authentication repository backed by Room SQLite and salted PBKDF2 hashing.
 *
 * Separation notice:
 * This implementation exists strictly for local Batch 2 demonstration. Local password storage
 * does NOT constitute shared municipal production authentication. A future shared authentication
 * service (federated SSO, server-side MFA, and central identity directory) can replace this class
 * behind [AuthRepository] without rewriting ViewModels or Compose screens.
 */
class LocalDemoAuthRepository(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val passwordHasher: PasswordHasher,
    private val authPreferences: AuthPreferences
) : AuthRepository {

    override val isDemonstrationMode: Boolean = true

    override suspend fun registerCitizen(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        nationalIdNumber: String,
        password: String,
        confirmPassword: String
    ): RegistrationResult = withContext(Dispatchers.IO) {
        val trimmedFirst = firstName.trim()
        val trimmedLast = lastName.trim()
        val normalizedEmail = email.trim().lowercase()
        val trimmedPhone = phoneNumber.trim()
        val trimmedNationalId = nationalIdNumber.trim()

        if (trimmedFirst.length < 2) {
            return@withContext RegistrationResult.ValidationError("First name must be at least 2 characters.")
        }
        if (trimmedLast.length < 2) {
            return@withContext RegistrationResult.ValidationError("Last name must be at least 2 characters.")
        }
        if (!ValidationUtils.isValidEmail(normalizedEmail)) {
            return@withContext RegistrationResult.ValidationError("Enter a valid email address.")
        }
        if (!ValidationUtils.isValidPhoneNumber(trimmedPhone)) {
            return@withContext RegistrationResult.ValidationError("Enter a valid phone number.")
        }
        if (!ValidationUtils.isValidOptionalNationalId(trimmedNationalId)) {
            return@withContext RegistrationResult.ValidationError(
                "National ID must be 6–20 alphanumeric characters if provided."
            )
        }
        val passwordError = ValidationUtils.validatePassword(password)
        if (passwordError != null) {
            return@withContext RegistrationResult.ValidationError(passwordError)
        }
        if (password != confirmPassword) {
            return@withContext RegistrationResult.ValidationError("Password confirmation does not match.")
        }

        try {
            seeder.seedFoundationIfNeeded()

            val existing = database.userDao().getUserByEmail(normalizedEmail)
            if (existing != null) {
                return@withContext RegistrationResult.EmailAlreadyExists
            }

            // Public self-registration strictly assigns CITIZEN only; elevated roles cannot be requested.
            val citizenRole = database.roleDao().getRoleByCode(UserRoleType.CITIZEN.roleCode)
                ?: return@withContext RegistrationResult.Error("Citizen role definition is unavailable.")

            val now = System.currentTimeMillis()
            val fullName = "$trimmedFirst $trimmedLast"
            val passwordHash = passwordHasher.hashPassword(password.toCharArray())

            val createdUserId = database.withTransaction {
                val userId = database.userDao().insertUser(
                    UserEntity(
                        email = normalizedEmail,
                        fullName = fullName,
                        passwordHash = passwordHash,
                        isActive = true,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now,
                        firstName = trimmedFirst,
                        lastName = trimmedLast,
                        phoneNumber = trimmedPhone,
                        accountStatus = AccountStatus.ACTIVE.code,
                        failedLoginAttempts = 0,
                        lockedUntilEpochMillis = null,
                        lastLoginAtEpochMillis = null
                    )
                )

                database.userRoleDao().assignRole(
                    UserRoleEntity(
                        userId = userId,
                        roleId = citizenRole.roleId,
                        isPrimary = true,
                        assignedAtEpochMillis = now
                    )
                )

                database.citizenProfileDao().upsertProfile(
                    CitizenProfileEntity(
                        userId = userId,
                        nationalIdNumber = trimmedNationalId.ifEmpty { null },
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )

                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = userId,
                        eventType = "REGISTERED",
                        summary = "Public Citizen account registered via local demonstration flow.",
                        createdAtEpochMillis = now
                    )
                )

                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = userId,
                    actionType = AuditActionType.ACCOUNT_REGISTERED,
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "USER-$normalizedEmail",
                    summary = "Citizen account $normalizedEmail registered locally.",
                    details = "Public self-registration assigned CITIZEN role only.",
                    targetUserId = userId,
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )

                userId
            }

            RegistrationResult.Success(
                AuthenticatedUser(
                    userId = createdUserId,
                    email = normalizedEmail,
                    firstName = trimmedFirst,
                    lastName = trimmedLast,
                    fullName = fullName,
                    phoneNumber = trimmedPhone,
                    nationalIdNumber = trimmedNationalId.ifEmpty { null },
                    accountStatus = AccountStatus.ACTIVE,
                    roles = listOf(UserRoleType.CITIZEN),
                    primaryRole = UserRoleType.CITIZEN,
                    createdAtEpochMillis = now,
                    sessionToken = null,
                    isDemonstrationSession = true
                )
            )
        } catch (exception: Exception) {
            RegistrationResult.Error(exception.message ?: "Unable to complete registration.")
        }
    }

    override suspend fun authenticate(
        email: String,
        password: String,
        rememberMe: Boolean
    ): AuthResult = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase()
        if (!ValidationUtils.isValidEmail(normalizedEmail) || password.isEmpty()) {
            return@withContext AuthResult.InvalidCredentials()
        }

        try {
            seeder.seedFoundationIfNeeded()
            val now = System.currentTimeMillis()

            val userWithRoles = database.userDao().getUserWithRolesByEmail(normalizedEmail)
            if (userWithRoles == null) {
                database.loginAttemptDao().insertAttempt(
                    LoginAttemptEntity(
                        email = normalizedEmail,
                        userId = null,
                        wasSuccessful = false,
                        failureReason = "UNKNOWN_ACCOUNT",
                        attemptedAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = SecurityEventType.FAILED_LOGIN,
                    severity = SecuritySeverity.LOW,
                    actorUserId = null,
                    actorIdentifier = normalizedEmail,
                    actorRoleCode = "UNAUTHENTICATED",
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "LOGIN-$normalizedEmail",
                    description = "Failed sign-in attempt for unknown local email $normalizedEmail.",
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )
                return@withContext AuthResult.InvalidCredentials()
            }

            val user = userWithRoles.user
            val status = AccountStatus.fromCode(user.accountStatus)

            // Reject suspended or deactivated accounts before credential session creation.
            if (status == AccountStatus.SUSPENDED || (!user.isActive && status == AccountStatus.ACTIVE)) {
                recordAttempt(normalizedEmail, user.userId, false, "ACCOUNT_SUSPENDED", now)
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                    severity = SecuritySeverity.MEDIUM,
                    actorUserId = user.userId,
                    actorIdentifier = normalizedEmail,
                    actorRoleCode = userWithRoles.roles.firstOrNull()?.roleCode ?: "UNKNOWN",
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "LOGIN-$normalizedEmail",
                    description = "Sign-in blocked because account $normalizedEmail is SUSPENDED.",
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )
                return@withContext AuthResult.AccountSuspended
            }
            if (status == AccountStatus.DEACTIVATED) {
                recordAttempt(normalizedEmail, user.userId, false, "ACCOUNT_DEACTIVATED", now)
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                    severity = SecuritySeverity.MEDIUM,
                    actorUserId = user.userId,
                    actorIdentifier = normalizedEmail,
                    actorRoleCode = userWithRoles.roles.firstOrNull()?.roleCode ?: "UNKNOWN",
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "LOGIN-$normalizedEmail",
                    description = "Sign-in blocked because account $normalizedEmail is DEACTIVATED.",
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )
                return@withContext AuthResult.AccountDeactivated
            }
            if (status == AccountStatus.LOCKED) {
                val lockedUntil = user.lockedUntilEpochMillis
                if (lockedUntil == null || lockedUntil > now) {
                    recordAttempt(normalizedEmail, user.userId, false, "ACCOUNT_LOCKED", now)
                    AuditSecurityLogger.recordSecurityEvent(
                        database = database,
                        eventType = SecurityEventType.ACCOUNT_LOCKOUT,
                        severity = SecuritySeverity.MEDIUM,
                        actorUserId = user.userId,
                        actorIdentifier = normalizedEmail,
                        actorRoleCode = userWithRoles.roles.firstOrNull()?.roleCode ?: "UNKNOWN",
                        moduleCode = MODULE_IDENTITY,
                        recordReference = "LOGIN-$normalizedEmail",
                        description = "Sign-in blocked while account $normalizedEmail is LOCKED.",
                        isDemonstrationData = true,
                        timestampEpochMillis = now
                    )
                    return@withContext AuthResult.AccountLocked(lockedUntil)
                }
            }

            val passwordMatches = passwordHasher.verifyPassword(
                password = password.toCharArray(),
                storedHash = user.passwordHash
            )

            if (!passwordMatches) {
                val updatedAttempts = user.failedLoginAttempts + 1
                val shouldLock = updatedAttempts >= MAX_FAILED_LOGIN_ATTEMPTS
                val newStatus = if (shouldLock) AccountStatus.LOCKED.code else AccountStatus.ACTIVE.code
                val lockUntil = if (shouldLock) now + LOCKOUT_DURATION_MILLIS else null

                database.withTransaction {
                    database.userDao().updateFailedLoginState(
                        userId = user.userId,
                        failedAttempts = updatedAttempts,
                        accountStatus = newStatus,
                        isActive = !shouldLock,
                        lockedUntilEpochMillis = lockUntil,
                        updatedAtEpochMillis = now
                    )
                    database.loginAttemptDao().insertAttempt(
                        LoginAttemptEntity(
                            email = normalizedEmail,
                            userId = user.userId,
                            wasSuccessful = false,
                            failureReason = if (shouldLock) "LOCKED_AFTER_FAILURES" else "INVALID_PASSWORD",
                            attemptedAtEpochMillis = now
                        )
                    )
                    if (shouldLock) {
                        database.userAccountHistoryDao().insertHistory(
                            UserAccountHistoryEntity(
                                userId = user.userId,
                                eventType = "ACCOUNT_LOCKED",
                                summary = "Account temporarily locked after $MAX_FAILED_LOGIN_ATTEMPTS failed sign-in attempts.",
                                createdAtEpochMillis = now
                            )
                        )
                    }
                    AuditSecurityLogger.recordAuditByActorId(
                        database = database,
                        actorUserId = user.userId,
                        actionType = if (shouldLock) AuditActionType.ACCOUNT_LOCKED else AuditActionType.LOGIN_FAILED,
                        moduleCode = MODULE_IDENTITY,
                        recordReference = "LOGIN-$normalizedEmail",
                        summary = if (shouldLock) {
                            "Account $normalizedEmail locked after $updatedAttempts failed attempts."
                        } else {
                            "Failed sign-in attempt #$updatedAttempts for $normalizedEmail."
                        },
                        details = "Local demonstration credential verification failed.",
                        targetUserId = user.userId,
                        isDemonstrationData = true,
                        timestampEpochMillis = now
                    )
                    AuditSecurityLogger.recordSecurityEvent(
                        database = database,
                        eventType = if (shouldLock) SecurityEventType.ACCOUNT_LOCKOUT else SecurityEventType.FAILED_LOGIN,
                        severity = if (shouldLock) SecuritySeverity.HIGH else SecuritySeverity.LOW,
                        actorUserId = user.userId,
                        actorIdentifier = normalizedEmail,
                        actorRoleCode = userWithRoles.roles.firstOrNull()?.roleCode ?: "UNKNOWN",
                        moduleCode = MODULE_IDENTITY,
                        recordReference = "LOGIN-$normalizedEmail",
                        description = if (shouldLock) {
                            "Account $normalizedEmail locked after $MAX_FAILED_LOGIN_ATTEMPTS consecutive failed attempts."
                        } else {
                            "Invalid password entered for $normalizedEmail (attempt $updatedAttempts of $MAX_FAILED_LOGIN_ATTEMPTS)."
                        },
                        isDemonstrationData = true,
                        timestampEpochMillis = now
                    )
                }

                return@withContext if (shouldLock) {
                    AuthResult.AccountLocked(lockUntil)
                } else {
                    AuthResult.InvalidCredentials(
                        remainingAttempts = (MAX_FAILED_LOGIN_ATTEMPTS - updatedAttempts).coerceAtLeast(0)
                    )
                }
            }

            val mappedRoles = userWithRoles.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
            val primaryRole = mappedRoles.firstOrNull()
                ?: return@withContext AuthResult.Error("No valid municipal role is assigned to this account.")

            val sessionToken = UUID.randomUUID().toString()

            database.withTransaction {
                database.userDao().recordSuccessfulLogin(userId = user.userId, loginAtEpochMillis = now)
                database.userSessionDao().deactivateAllSessionsForUser(userId = user.userId, endedAtEpochMillis = now)
                database.userSessionDao().insertSession(
                    UserSessionEntity(
                        userId = user.userId,
                        sessionToken = sessionToken,
                        isActive = true,
                        rememberSession = rememberMe,
                        startedAtEpochMillis = now,
                        endedAtEpochMillis = null
                    )
                )
                database.loginAttemptDao().insertAttempt(
                    LoginAttemptEntity(
                        email = normalizedEmail,
                        userId = user.userId,
                        wasSuccessful = true,
                        failureReason = null,
                        attemptedAtEpochMillis = now
                    )
                )
                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = user.userId,
                        eventType = "SIGNED_IN",
                        summary = "Signed in to ${primaryRole.displayName} portal via local demonstration.",
                        createdAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = user.userId,
                    actionType = AuditActionType.LOGIN_SUCCESS,
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "LOGIN-$normalizedEmail",
                    summary = "Signed in as ${primaryRole.displayName} ($normalizedEmail).",
                    details = "Local demonstration session started (rememberMe=$rememberMe).",
                    targetUserId = user.userId,
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )
            }

            authPreferences.saveRememberMe(
                enabled = rememberMe,
                email = normalizedEmail,
                sessionToken = if (rememberMe) sessionToken else null
            )

            AuthResult.Success(
                userWithRoles.toAuthenticatedUser(
                    sessionToken = sessionToken,
                    overrideStatus = AccountStatus.ACTIVE
                )
            )
        } catch (exception: Exception) {
            AuthResult.Error(exception.message ?: "Unable to complete local authentication.")
        }
    }

    override suspend fun restoreRememberedSession(): AuthenticatedUser? = withContext(Dispatchers.IO) {
        val token = authPreferences.getRememberedSessionToken() ?: return@withContext null
        val session = database.userSessionDao().getActiveSessionByToken(token)
        if (session == null || !session.rememberSession || !session.isActive) {
            authPreferences.clearActiveSessionToken()
            return@withContext null
        }

        val userWithRoles = database.userDao().getUserWithRolesById(session.userId)
        val status = userWithRoles?.user?.let { AccountStatus.fromCode(it.accountStatus) }
        if (userWithRoles == null || !userWithRoles.user.isActive || status != AccountStatus.ACTIVE) {
            database.userSessionDao().deactivateSession(token, System.currentTimeMillis())
            authPreferences.clearActiveSessionToken()
            return@withContext null
        }

        val mappedRoles = userWithRoles.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
        if (mappedRoles.isEmpty()) {
            return@withContext null
        }

        userWithRoles.toAuthenticatedUser(sessionToken = token, overrideStatus = status)
    }

    override suspend fun logout(sessionToken: String?) {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val tokenToClose = sessionToken ?: authPreferences.getRememberedSessionToken()
            if (!tokenToClose.isNullOrBlank()) {
                database.userSessionDao().deactivateSession(
                    sessionToken = tokenToClose,
                    endedAtEpochMillis = now
                )
            }
            authPreferences.clearActiveSessionToken()
        }
    }

    override suspend fun verifyAccountForDemoPasswordReset(email: String): PasswordResetResult =
        withContext(Dispatchers.IO) {
            val normalizedEmail = email.trim().lowercase()
            if (!ValidationUtils.isValidEmail(normalizedEmail)) {
                return@withContext PasswordResetResult.ValidationError("Enter a valid email address.")
            }

            val user = database.userDao().getUserByEmail(normalizedEmail)
                ?: return@withContext PasswordResetResult.AccountNotFound

            val status = AccountStatus.fromCode(user.accountStatus)
            if (status == AccountStatus.DEACTIVATED) {
                return@withContext PasswordResetResult.AccountUnavailable(
                    "Deactivated accounts cannot reset passwords locally. Contact system administration."
                )
            }
            if (status == AccountStatus.SUSPENDED) {
                return@withContext PasswordResetResult.AccountUnavailable(
                    "Suspended accounts cannot reset passwords locally. Contact system administration."
                )
            }

            PasswordResetResult.Verified
        }

    override suspend fun completeDemoPasswordReset(
        email: String,
        newPassword: String,
        confirmPassword: String
    ): PasswordResetResult = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase()
        val passwordError = ValidationUtils.validatePassword(newPassword)
        if (passwordError != null) {
            return@withContext PasswordResetResult.ValidationError(passwordError)
        }
        if (newPassword != confirmPassword) {
            return@withContext PasswordResetResult.ValidationError("Password confirmation does not match.")
        }

        val user = database.userDao().getUserByEmail(normalizedEmail)
            ?: return@withContext PasswordResetResult.AccountNotFound

        val status = AccountStatus.fromCode(user.accountStatus)
        if (status == AccountStatus.DEACTIVATED || status == AccountStatus.SUSPENDED) {
            return@withContext PasswordResetResult.AccountUnavailable(
                "This account status (${status.displayName}) does not permit local password reset."
            )
        }

        val now = System.currentTimeMillis()
        val newHash = passwordHasher.hashPassword(newPassword.toCharArray())

        database.withTransaction {
            database.userDao().updatePasswordAndResetLockout(
                userId = user.userId,
                passwordHash = newHash,
                accountStatus = AccountStatus.ACTIVE.code,
                isActive = true,
                updatedAtEpochMillis = now
            )
            database.userSessionDao().deactivateAllSessionsForUser(
                userId = user.userId,
                endedAtEpochMillis = now
            )
            database.userAccountHistoryDao().insertHistory(
                UserAccountHistoryEntity(
                    userId = user.userId,
                    eventType = "PASSWORD_RESET_DEMO",
                    summary = "Password updated through local demonstration recovery flow.",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = user.userId,
                actionType = AuditActionType.PASSWORD_RESET_COMPLETED,
                moduleCode = MODULE_IDENTITY,
                recordReference = "USER-$normalizedEmail",
                summary = "Local demonstration password reset completed for $normalizedEmail.",
                details = "All previous sessions invalidated and PBKDF2 hash rotated.",
                targetUserId = user.userId,
                isDemonstrationData = true,
                timestampEpochMillis = now
            )
        }

        PasswordResetResult.Completed
    }

    override suspend fun provisionLocalDemoAccount(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        password: String,
        roleType: UserRoleType,
        accountStatus: AccountStatus,
        departmentCode: String?,
        skillCategoryCodes: List<String>
    ): DemoProvisionResult = withContext(Dispatchers.IO) {
        val trimmedFirst = firstName.trim()
        val trimmedLast = lastName.trim()
        val normalizedEmail = email.trim().lowercase()
        val trimmedPhone = phoneNumber.trim()

        if (trimmedFirst.length < 2) {
            return@withContext DemoProvisionResult.ValidationError("First name must be at least 2 characters.")
        }
        if (trimmedLast.length < 2) {
            return@withContext DemoProvisionResult.ValidationError("Last name must be at least 2 characters.")
        }
        if (!ValidationUtils.isValidEmail(normalizedEmail)) {
            return@withContext DemoProvisionResult.ValidationError("Enter a valid municipal or personal email address.")
        }
        if (!ValidationUtils.isValidPhoneNumber(trimmedPhone)) {
            return@withContext DemoProvisionResult.ValidationError("Enter a valid phone number.")
        }
        val passwordError = ValidationUtils.validatePassword(password)
        if (passwordError != null) {
            return@withContext DemoProvisionResult.ValidationError(passwordError)
        }

        try {
            seeder.seedFoundationIfNeeded()

            val existing = database.userDao().getUserByEmail(normalizedEmail)
            if (existing != null) {
                return@withContext DemoProvisionResult.EmailAlreadyExists
            }

            val roleEntity = database.roleDao().getRoleByCode(roleType.roleCode)
                ?: return@withContext DemoProvisionResult.Error("Required role ${roleType.roleCode} is unavailable.")

            val now = System.currentTimeMillis()
            val fullName = "$trimmedFirst $trimmedLast"
            val passwordHash = passwordHasher.hashPassword(password.toCharArray())
            val isActive = accountStatus == AccountStatus.ACTIVE
            val targetDept = departmentCode?.let { database.departmentDao().getDepartmentByCode(it) }
                ?: database.departmentDao().getActiveDepartments().firstOrNull()
            val categories = database.maintenanceCategoryDao().getActiveCategories()

            val createdUserId = database.withTransaction {
                val userId = database.userDao().insertUser(
                    UserEntity(
                        email = normalizedEmail,
                        fullName = fullName,
                        passwordHash = passwordHash,
                        isActive = isActive,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now,
                        firstName = trimmedFirst,
                        lastName = trimmedLast,
                        phoneNumber = trimmedPhone,
                        accountStatus = accountStatus.code,
                        failedLoginAttempts = 0,
                        lockedUntilEpochMillis = null,
                        lastLoginAtEpochMillis = null
                    )
                )
                database.userRoleDao().assignRole(
                    UserRoleEntity(
                        userId = userId,
                        roleId = roleEntity.roleId,
                        isPrimary = true,
                        assignedAtEpochMillis = now
                    )
                )
                if (roleType == UserRoleType.CITIZEN) {
                    database.citizenProfileDao().upsertProfile(
                        CitizenProfileEntity(
                            userId = userId,
                            nationalIdNumber = null,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                }
                if (roleType.isEmployeeRole) {
                    val nextEmpSeq = (database.employeeProfileDao().getMaxProfileId() ?: 0L) + 1L
                    val profileId = database.employeeProfileDao().insertProfile(
                        EmployeeProfileEntity(
                            userId = userId,
                            employeeNumber = String.format(Locale.US, "EMP-%04d", nextEmpSeq),
                            firstName = trimmedFirst,
                            lastName = trimmedLast,
                            fullName = fullName,
                            email = normalizedEmail,
                            phoneNumber = trimmedPhone,
                            departmentId = targetDept?.departmentId,
                            jobTitle = roleType.displayName,
                            employmentType = "FULL_TIME",
                            startDateEpochDay = LocalDate.now().toEpochDay(),
                            employmentStatus = if (isActive) "ACTIVE" else "INACTIVE",
                            workLocation = targetDept?.officeLocation?.ifBlank { "Municipal Operations" } ?: "Municipal Operations",
                            isFieldAvailable = isActive,
                            isDemonstrationData = true,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                    if (profileId > 0L && roleType == UserRoleType.TECHNICIAN) {
                        val resolvedCategories = if (skillCategoryCodes.isNotEmpty()) {
                            categories.filter { cat -> skillCategoryCodes.any { it.equals(cat.categoryCode, ignoreCase = true) } }
                        } else {
                            defaultCategoriesForDepartment(targetDept?.departmentCode, categories)
                        }
                        if (resolvedCategories.isNotEmpty()) {
                            database.employeeSkillDao().insertSkills(
                                resolvedCategories.map { cat ->
                                    EmployeeSkillEntity(
                                        employeeProfileId = profileId,
                                        skillCode = "SKILL_${cat.categoryCode}",
                                        skillName = "${cat.name} Specialist",
                                        categoryId = cat.categoryId,
                                        proficiencyLevel = "SENIOR",
                                        verifiedAtEpochMillis = now
                                    )
                                }
                            )
                        }
                    }
                }
                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = userId,
                        eventType = "DEMO_PROVISIONED",
                        summary = "Local demonstration account created with role ${roleType.roleCode} and status ${accountStatus.code}.",
                        createdAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = userId,
                    actionType = AuditActionType.ACCOUNT_REGISTERED,
                    moduleCode = MODULE_IDENTITY,
                    recordReference = "USER-$normalizedEmail",
                    summary = "Local demonstration account provisioned ($normalizedEmail, role ${roleType.roleCode}).",
                    details = "Account status=${accountStatus.code}. Provisioned locally for single-device demonstration.",
                    targetUserId = userId,
                    isDemonstrationData = true,
                    timestampEpochMillis = now
                )
                userId
            }

            DemoProvisionResult.Success(
                AuthenticatedUser(
                    userId = createdUserId,
                    email = normalizedEmail,
                    firstName = trimmedFirst,
                    lastName = trimmedLast,
                    fullName = fullName,
                    phoneNumber = trimmedPhone,
                    nationalIdNumber = null,
                    accountStatus = accountStatus,
                    roles = listOf(roleType),
                    primaryRole = roleType,
                    createdAtEpochMillis = now,
                    sessionToken = null,
                    isDemonstrationSession = true
                )
            )
        } catch (exception: Exception) {
            DemoProvisionResult.Error(exception.message ?: "Unable to save local demonstration account.")
        }
    }

    override fun isRememberMeEnabled(): Boolean = authPreferences.isRememberMeEnabled()

    override fun getRememberedEmail(): String = authPreferences.getRememberedEmail()

    override fun observeLocalAccountCount(): Flow<Int> = database.userDao().observeUserCount()

    private suspend fun recordAttempt(
        email: String,
        userId: Long?,
        wasSuccessful: Boolean,
        failureReason: String?,
        attemptedAtEpochMillis: Long
    ) {
        database.loginAttemptDao().insertAttempt(
            LoginAttemptEntity(
                email = email,
                userId = userId,
                wasSuccessful = wasSuccessful,
                failureReason = failureReason,
                attemptedAtEpochMillis = attemptedAtEpochMillis
            )
        )
    }

    private fun UserWithRoles.toAuthenticatedUser(
        sessionToken: String?,
        overrideStatus: AccountStatus
    ): AuthenticatedUser {
        val mappedRoles = roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
        val primaryRole = mappedRoles.first()
        val derivedFirst = user.firstName.ifBlank {
            user.fullName.substringBefore(' ', user.fullName)
        }
        val derivedLast = user.lastName.ifBlank {
            user.fullName.substringAfter(' ', "")
        }

        return AuthenticatedUser(
            userId = user.userId,
            email = user.email,
            firstName = derivedFirst,
            lastName = derivedLast,
            fullName = user.fullName,
            phoneNumber = user.phoneNumber,
            nationalIdNumber = citizenProfile?.nationalIdNumber,
            accountStatus = overrideStatus,
            roles = mappedRoles,
            primaryRole = primaryRole,
            createdAtEpochMillis = user.createdAtEpochMillis,
            sessionToken = sessionToken,
            isDemonstrationSession = true
        )
    }

    private fun defaultCategoriesForDepartment(
        departmentCode: String?,
        categories: List<com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity>
    ): List<com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity> {
        val targetCodes = when (departmentCode) {
            "ROADS_TRANSPORT" -> setOf("ROAD_MAINTENANCE", "OTHER_MUNICIPAL_SERVICES")
            "WATER_SANITATION" -> setOf("WATER_SERVICES", "SEWERAGE")
            "ELECTRICITY" -> setOf("ELECTRICITY")
            "WASTE_MANAGEMENT" -> setOf("WASTE_MANAGEMENT")
            "PUBLIC_FACILITIES" -> setOf("PUBLIC_FACILITIES", "OTHER_MUNICIPAL_SERVICES")
            else -> setOf("ROAD_MAINTENANCE")
        }
        return categories.filter { it.categoryCode in targetCodes }
    }

    companion object {
        const val MAX_FAILED_LOGIN_ATTEMPTS = 5
        const val LOCKOUT_DURATION_MILLIS = 5 * 60 * 1000L
        private const val MODULE_IDENTITY = "MOD_01_IDENTITY"
    }
}
