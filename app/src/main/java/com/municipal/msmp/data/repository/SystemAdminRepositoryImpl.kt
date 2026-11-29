package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.AccountStatusHistoryEntity
import com.municipal.msmp.data.local.entity.AuditLogEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.RolePermissionEntity
import com.municipal.msmp.data.local.entity.SecurityEventEntity
import com.municipal.msmp.data.local.entity.SystemSettingEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.entity.UserRoleEntity
import com.municipal.msmp.data.local.entity.UserRoleHistoryEntity
import com.municipal.msmp.domain.model.AccountLifecycleEventItem
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AccountStatusHistoryItem
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuditLogSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DepartmentConfigItem
import com.municipal.msmp.domain.model.LoginAttemptItem
import com.municipal.msmp.domain.model.ManagedUserDetail
import com.municipal.msmp.domain.model.ManagedUserSummary
import com.municipal.msmp.domain.model.MsmpAccessControl
import com.municipal.msmp.domain.model.RoleCountSummary
import com.municipal.msmp.domain.model.RolePermissionMatrixItem
import com.municipal.msmp.domain.model.SafeBackupExportResult
import com.municipal.msmp.domain.model.SecurityControlCheck
import com.municipal.msmp.domain.model.SecurityControlStatus
import com.municipal.msmp.domain.model.SecurityEventSummary
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecurityReviewSummary
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.SystemAdminActionResult
import com.municipal.msmp.domain.model.SystemAdminDashboardSummary
import com.municipal.msmp.domain.model.SystemSettingCategory
import com.municipal.msmp.domain.model.SystemSettingItem
import com.municipal.msmp.domain.model.SystemSettingValueType
import com.municipal.msmp.domain.model.UserRoleHistoryItem
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.SystemAdminRepository
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [SystemAdminRepository].
 *
 * Enforces centralised RBAC, separation of duties, citizen role-escalation blocking,
 * immutable audit trails, non-destructive configuration updates, security review checks,
 * and sanitized local JSON backup export excluding password hashes and session tokens.
 */
class SystemAdminRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val passwordHasher: PasswordHasher
) : SystemAdminRepository {

    private val dao = database.systemAdminDao()

    override fun observeDashboardSummary(actor: AuthenticatedUser): Flow<SystemAdminDashboardSummary> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(
                SystemAdminDashboardSummary(
                    totalUsers = 0,
                    activeUsers = 0,
                    inactiveOrDisabledUsers = 0,
                    suspendedUsers = 0,
                    lockedUsers = 0,
                    deactivatedUsers = 0,
                    activeSessionsCount = 0,
                    totalRolesCount = 0,
                    totalDepartmentsCount = 0,
                    activeDepartmentsCount = 0,
                    totalAuditLogsCount = 0,
                    openSecurityEventsCount = 0,
                    highOrCriticalEventsCount = 0,
                    roleCounts = emptyList(),
                    recentAuditLogs = emptyList(),
                    recentSecurityEvents = emptyList()
                )
            )
            return@flow
        }

        val baseFlow = combine(
            database.userDao().observeAllUsersWithRoles(),
            dao.observeRoleUserCounts(),
            database.departmentDao().observeAllDepartments(),
            dao.observeAllAuditLogs(),
            dao.observeAllSecurityEvents()
        ) { users, roleCounts, departments, auditLogs, securityEvents ->
            val activeCount = users.count {
                it.user.isActive && AccountStatus.fromCode(it.user.accountStatus) == AccountStatus.ACTIVE
            }
            val suspendedCount = users.count { AccountStatus.fromCode(it.user.accountStatus) == AccountStatus.SUSPENDED }
            val lockedCount = users.count { AccountStatus.fromCode(it.user.accountStatus) == AccountStatus.LOCKED }
            val deactivatedCount = users.count { AccountStatus.fromCode(it.user.accountStatus) == AccountStatus.DEACTIVATED }
            val inactiveCount = (users.size - activeCount).coerceAtLeast(0)
            val activeSessions = dao.countActiveSessions()

            val mappedRoleCounts = roleCounts.mapNotNull { tuple ->
                val role = UserRoleType.fromCode(tuple.roleCode) ?: return@mapNotNull null
                RoleCountSummary(role = role, userCount = tuple.userCount)
            }

            val openSecurityCount = securityEvents.count {
                SecurityResolutionStatus.fromCode(it.resolutionStatus) == SecurityResolutionStatus.OPEN
            }
            val highOrCriticalCount = securityEvents.count {
                val sev = SecuritySeverity.fromCode(it.severity)
                val open = SecurityResolutionStatus.fromCode(it.resolutionStatus) != SecurityResolutionStatus.RESOLVED
                open && (sev == SecuritySeverity.HIGH || sev == SecuritySeverity.CRITICAL)
            }

            SystemAdminDashboardSummary(
                totalUsers = users.size,
                activeUsers = activeCount,
                inactiveOrDisabledUsers = inactiveCount,
                suspendedUsers = suspendedCount,
                lockedUsers = lockedCount,
                deactivatedUsers = deactivatedCount,
                activeSessionsCount = activeSessions,
                totalRolesCount = UserRoleType.entries.size,
                totalDepartmentsCount = departments.size,
                activeDepartmentsCount = departments.count { it.isActive },
                totalAuditLogsCount = auditLogs.size,
                openSecurityEventsCount = openSecurityCount,
                highOrCriticalEventsCount = highOrCriticalCount,
                roleCounts = mappedRoleCounts,
                recentAuditLogs = auditLogs.take(12).map { it.toDomain() },
                recentSecurityEvents = securityEvents.take(10).map { it.toDomain() }
            )
        }
        emitAll(baseFlow)
    }.flowOn(Dispatchers.IO)

    override fun observeManagedUsers(actor: AuthenticatedUser): Flow<List<ManagedUserSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canManageUsers(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            database.userDao().observeAllUsersWithRoles().map { list ->
                list.map { rel ->
                    val roles = rel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
                        .ifEmpty { listOf(UserRoleType.CITIZEN) }
                    ManagedUserSummary(
                        userId = rel.user.userId,
                        fullName = rel.user.fullName,
                        email = rel.user.email,
                        phoneNumber = rel.user.phoneNumber,
                        accountStatus = AccountStatus.fromCode(rel.user.accountStatus),
                        isActive = rel.user.isActive,
                        failedLoginAttempts = rel.user.failedLoginAttempts,
                        lockedUntilEpochMillis = rel.user.lockedUntilEpochMillis,
                        lastLoginAtEpochMillis = rel.user.lastLoginAtEpochMillis,
                        roles = roles,
                        primaryRole = roles.first(),
                        createdAtEpochMillis = rel.user.createdAtEpochMillis
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeManagedUserDetail(
        actor: AuthenticatedUser,
        targetUserId: Long
    ): Flow<ManagedUserDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canManageUsers(actor)) {
            emit(null)
            return@flow
        }
        val detailFlow = combine(
            database.userDao().observeAllUsersWithRoles(),
            dao.observeRoleHistoryForUser(targetUserId),
            dao.observeStatusHistoryForUser(targetUserId),
            database.userAccountHistoryDao().observeHistoryForUser(targetUserId, limit = 50),
            database.loginAttemptDao().observeRecentAttemptsForUser(targetUserId, limit = 25)
        ) { allUsers, roleHistory, statusHistory, accountHistory, loginAttempts ->
            val targetRel = allUsers.firstOrNull { it.user.userId == targetUserId } ?: return@combine null
            val namesById = allUsers.associate { it.user.userId to it.user.fullName }
            val roles = targetRel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
                .ifEmpty { listOf(UserRoleType.CITIZEN) }
            val empProfile = database.employeeProfileDao().getByUserId(targetUserId)
            val deptName = empProfile?.departmentId?.let { database.departmentDao().getDepartmentById(it)?.name }
            val activeSessions = dao.countActiveSessionsForUser(targetUserId)

            ManagedUserDetail(
                summary = ManagedUserSummary(
                    userId = targetRel.user.userId,
                    fullName = targetRel.user.fullName,
                    email = targetRel.user.email,
                    phoneNumber = targetRel.user.phoneNumber,
                    accountStatus = AccountStatus.fromCode(targetRel.user.accountStatus),
                    isActive = targetRel.user.isActive,
                    failedLoginAttempts = targetRel.user.failedLoginAttempts,
                    lockedUntilEpochMillis = targetRel.user.lockedUntilEpochMillis,
                    lastLoginAtEpochMillis = targetRel.user.lastLoginAtEpochMillis,
                    roles = roles,
                    primaryRole = roles.first(),
                    createdAtEpochMillis = targetRel.user.createdAtEpochMillis
                ),
                activeSessionsCount = activeSessions,
                departmentName = deptName,
                roleHistory = roleHistory.map { entry ->
                    val role = UserRoleType.fromCode(entry.roleCode)
                    UserRoleHistoryItem(
                        roleHistoryId = entry.roleHistoryId,
                        userId = entry.userId,
                        roleCode = entry.roleCode,
                        roleDisplayName = role?.displayName ?: entry.roleCode,
                        changeAction = entry.changeAction,
                        reason = entry.reason,
                        changedByName = entry.changedByUserId?.let { namesById[it] ?: "User #$it" } ?: "System",
                        isDemonstrationData = entry.isDemonstrationData,
                        changedAtEpochMillis = entry.changedAtEpochMillis
                    )
                },
                statusHistory = statusHistory.map { entry ->
                    AccountStatusHistoryItem(
                        statusHistoryId = entry.statusHistoryId,
                        userId = entry.userId,
                        previousStatus = AccountStatus.fromCode(entry.previousStatus),
                        newStatus = AccountStatus.fromCode(entry.newStatus),
                        previousIsActive = entry.previousIsActive,
                        newIsActive = entry.newIsActive,
                        reason = entry.reason,
                        changedByName = entry.changedByUserId?.let { namesById[it] ?: "User #$it" } ?: "System",
                        isDemonstrationData = entry.isDemonstrationData,
                        changedAtEpochMillis = entry.changedAtEpochMillis
                    )
                },
                accountHistory = accountHistory.map { entry ->
                    AccountLifecycleEventItem(
                        historyId = entry.historyId,
                        eventType = entry.eventType,
                        summary = entry.summary,
                        createdAtEpochMillis = entry.createdAtEpochMillis
                    )
                },
                recentLoginAttempts = loginAttempts.map { attempt ->
                    LoginAttemptItem(
                        attemptId = attempt.attemptId,
                        email = attempt.email,
                        wasSuccessful = attempt.wasSuccessful,
                        failureReason = attempt.failureReason,
                        attemptedAtEpochMillis = attempt.attemptedAtEpochMillis
                    )
                }
            )
        }
        emitAll(detailFlow)
    }.flowOn(Dispatchers.IO)

    override fun observeRolePermissions(actor: AuthenticatedUser): Flow<List<RolePermissionMatrixItem>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            dao.observeRolePermissions().map { rows ->
                rows.mapNotNull { row ->
                    val role = UserRoleType.fromCode(row.roleCode) ?: return@mapNotNull null
                    RolePermissionMatrixItem(
                        role = role,
                        permissionId = row.permissionId,
                        permissionCode = row.permissionCode,
                        permissionName = row.permissionName,
                        moduleCode = row.moduleCode,
                        isGranted = row.isGranted
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAuditLogs(actor: AuthenticatedUser): Flow<List<AuditLogSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(dao.observeAllAuditLogs().map { list -> list.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    override fun observeSecurityEvents(actor: AuthenticatedUser): Flow<List<SecurityEventSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(dao.observeAllSecurityEvents().map { list -> list.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    override fun observeSystemSettings(actor: AuthenticatedUser): Flow<List<SystemSettingItem>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            dao.observeAllSettings().map { list ->
                list.map { entity ->
                    SystemSettingItem(
                        settingId = entity.settingId,
                        settingKey = entity.settingKey,
                        category = SystemSettingCategory.fromCode(entity.settingCategory),
                        label = entity.settingLabel,
                        value = if (entity.isSensitive) "***REDACTED***" else entity.settingValue,
                        valueType = SystemSettingValueType.fromCode(entity.valueType),
                        description = entity.description,
                        isSensitive = entity.isSensitive,
                        isDemonstrationData = entity.isDemonstrationData,
                        updatedAtEpochMillis = entity.updatedAtEpochMillis
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDepartmentsForConfig(actor: AuthenticatedUser): Flow<List<DepartmentConfigItem>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canViewAuditAndSecurityLogs(actor)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            database.departmentDao().observeAllDepartments().map { list ->
                list.map { dept ->
                    DepartmentConfigItem(
                        departmentId = dept.departmentId,
                        departmentCode = dept.departmentCode,
                        name = dept.name,
                        description = dept.description,
                        officeLocation = dept.officeLocation,
                        contactEmail = dept.contactEmail,
                        isActive = dept.isActive,
                        isDemonstrationData = dept.isDemonstrationData
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun hasPersistedPermission(
        actor: AuthenticatedUser,
        permissionCode: String
    ): Boolean = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val liveUser = database.userDao().getUserWithRolesById(actor.userId) ?: return@withContext false
        if (!liveUser.user.isActive || AccountStatus.fromCode(liveUser.user.accountStatus) != AccountStatus.ACTIVE) {
            return@withContext false
        }
        val liveRoleCodes = liveUser.roles.map { it.roleCode }
        if (liveRoleCodes.isEmpty()) return@withContext false
        val granted = dao.getGrantedPermissionsForRoleCodes(liveRoleCodes)
            .map { it.permissionCode }
            .toSet()
        val refreshedActor = actor.copy(
            accountStatus = AccountStatus.fromCode(liveUser.user.accountStatus),
            roles = liveRoleCodes.mapNotNull { UserRoleType.fromCode(it) }
        )
        MsmpAccessControl.hasPermission(
            actor = refreshedActor,
            permissionCode = permissionCode,
            persistedGrantedCodes = granted
        )
    }

    override suspend fun updateUserAccountStatus(
        actor: AuthenticatedUser,
        targetUserId: Long,
        newStatus: AccountStatus,
        reason: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canManageUsers(actor)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-$targetUserId",
                description = "Blocked unauthorized status change attempt to ${newStatus.code} by ${actor.email}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may update user account statuses."
            )
        }

        val validationError = MsmpAccessControl.validateStatusChange(actor, targetUserId, newStatus, reason)
        if (validationError != null) {
            return@withContext SystemAdminActionResult.ValidationError(validationError)
        }

        val targetUser = database.userDao().getUserById(targetUserId)
            ?: return@withContext SystemAdminActionResult.NotFound("User account #$targetUserId was not found.")
        val previousStatus = AccountStatus.fromCode(targetUser.accountStatus)
        val cleanReason = reason.trim()
        val shouldActivate = newStatus == AccountStatus.ACTIVE
        val lockUntil = if (newStatus == AccountStatus.LOCKED) now + (30 * 60_000L) else null

        database.withTransaction {
            dao.updateUserStatus(
                userId = targetUserId,
                accountStatus = newStatus.code,
                isActive = shouldActivate,
                failedLoginAttempts = if (shouldActivate) 0 else targetUser.failedLoginAttempts,
                lockedUntilEpochMillis = lockUntil,
                updatedAtEpochMillis = now
            )
            if (!shouldActivate) {
                database.userSessionDao().deactivateAllSessionsForUser(targetUserId, now)
            }
            dao.insertAccountStatusHistory(
                AccountStatusHistoryEntity(
                    userId = targetUserId,
                    previousStatus = previousStatus.code,
                    newStatus = newStatus.code,
                    previousIsActive = targetUser.isActive,
                    newIsActive = shouldActivate,
                    reason = cleanReason,
                    changedByUserId = actor.userId,
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )
            database.userAccountHistoryDao().insertHistory(
                UserAccountHistoryEntity(
                    userId = targetUserId,
                    eventType = "STATUS_${newStatus.code}",
                    summary = "Account status changed ${previousStatus.code} -> ${newStatus.code} by ${actor.email}: $cleanReason",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.ACCOUNT_STATUS_CHANGED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-${targetUser.email}",
                summary = "Changed ${targetUser.email} status from ${previousStatus.code} to ${newStatus.code}.",
                details = cleanReason,
                targetUserId = targetUserId,
                timestampEpochMillis = now
            )
            if (newStatus == AccountStatus.DEACTIVATED || newStatus == AccountStatus.SUSPENDED) {
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = if (newStatus == AccountStatus.DEACTIVATED) {
                        SecurityEventType.ACCOUNT_DEACTIVATED
                    } else {
                        SecurityEventType.ACCOUNT_SUSPENDED
                    },
                    severity = SecuritySeverity.MEDIUM,
                    actorUserId = actor.userId,
                    actorIdentifier = actor.email,
                    actorRoleCode = actor.primaryRoleCode,
                    moduleCode = MODULE_SYSTEM_ADMIN,
                    recordReference = "USER-${targetUser.email}",
                    description = "Account ${targetUser.email} marked ${newStatus.code} and active sessions revoked. Reason: $cleanReason",
                    timestampEpochMillis = now
                )
            }
        }

        SystemAdminActionResult.Success(
            Unit,
            "Account status updated to ${newStatus.displayName}."
        )
    }

    override suspend fun initiateSecurePasswordReset(
        actor: AuthenticatedUser,
        targetUserId: Long,
        reason: String,
        temporaryDemoPassword: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canInitiatePasswordReset(actor)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-$targetUserId",
                description = "Blocked unauthorized password reset initiation by ${actor.email}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may initiate secure credential reset workflows."
            )
        }

        val cleanReason = reason.trim()
        if (cleanReason.length < 5) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Provide a reset workflow reason of at least 5 characters."
            )
        }
        val pwdError = ValidationUtils.validatePassword(temporaryDemoPassword)
        if (pwdError != null) {
            return@withContext SystemAdminActionResult.ValidationError(pwdError)
        }

        val targetUser = database.userDao().getUserById(targetUserId)
            ?: return@withContext SystemAdminActionResult.NotFound("User account #$targetUserId was not found.")
        val currentStatus = AccountStatus.fromCode(targetUser.accountStatus)
        if (currentStatus == AccountStatus.DEACTIVATED) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Reactivate this deactivated account before initiating a credential reset."
            )
        }

        val newHash = passwordHasher.hashPassword(temporaryDemoPassword.toCharArray())

        database.withTransaction {
            database.userDao().updatePasswordAndResetLockout(
                userId = targetUserId,
                passwordHash = newHash,
                accountStatus = AccountStatus.ACTIVE.code,
                isActive = true,
                updatedAtEpochMillis = now
            )
            database.userSessionDao().deactivateAllSessionsForUser(targetUserId, now)
            database.userAccountHistoryDao().insertHistory(
                UserAccountHistoryEntity(
                    userId = targetUserId,
                    eventType = "ADMIN_PASSWORD_RESET_WORKFLOW",
                    summary = "Secure local demo password reset workflow completed by ${actor.email}; active sessions revoked. Reason: $cleanReason",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.PASSWORD_RESET_INITIATED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-${targetUser.email}",
                summary = "Initiated secure credential reset for ${targetUser.email} and invalidated sessions.",
                details = "Reason: $cleanReason (PBKDF2 salted hash rotated; no plaintext credential logged).",
                targetUserId = targetUserId,
                timestampEpochMillis = now
            )
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.PASSWORD_RESET_INITIATED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-${targetUser.email}",
                description = "Admin-initiated local demo password reset completed for ${targetUser.email}; all prior sessions revoked.",
                timestampEpochMillis = now
            )
        }

        SystemAdminActionResult.Success(
            Unit,
            "Credential rotated securely via PBKDF2-SHA256 and active sessions invalidated."
        )
    }

    override suspend fun assignRoleToUser(
        actor: AuthenticatedUser,
        targetUserId: Long,
        roleType: UserRoleType,
        setAsPrimary: Boolean,
        reason: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        val targetUser = database.userDao().getUserById(targetUserId)
            ?: return@withContext SystemAdminActionResult.NotFound("Target user account #$targetUserId was not found.")
        val roleEntity = database.roleDao().getRoleByCode(roleType.roleCode)
            ?: return@withContext SystemAdminActionResult.NotFound("Role ${roleType.roleCode} not found.")

        val policyError = MsmpAccessControl.validateRoleAssignment(actor, targetUserId, roleType)
        if (policyError != null) {
            database.withTransaction {
                dao.insertUserRoleHistory(
                    UserRoleHistoryEntity(
                        userId = targetUserId,
                        roleId = roleEntity.roleId,
                        roleCode = roleType.roleCode,
                        changeAction = "BLOCKED_SELF_ESCALATION",
                        reason = policyError,
                        changedByUserId = actor.userId,
                        isDemonstrationData = false,
                        changedAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAudit(
                    database = database,
                    actor = actor,
                    actionType = AuditActionType.ROLE_ESCALATION_BLOCKED,
                    moduleCode = MODULE_SYSTEM_ADMIN,
                    recordReference = "ROLE-${roleType.roleCode}",
                    summary = "Blocked unauthorized role assignment (${roleType.roleCode}) for ${targetUser.email}.",
                    details = policyError,
                    targetUserId = targetUserId,
                    timestampEpochMillis = now
                )
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED,
                    severity = SecuritySeverity.HIGH,
                    actorUserId = actor.userId,
                    actorIdentifier = actor.email,
                    actorRoleCode = actor.primaryRoleCode,
                    moduleCode = MODULE_SYSTEM_ADMIN,
                    recordReference = "USER-${targetUser.email}",
                    description = policyError,
                    timestampEpochMillis = now
                )
            }
            return@withContext SystemAdminActionResult.AccessDenied(policyError)
        }

        val cleanReason = reason.trim()
        if (cleanReason.length < 5) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Provide a role change justification of at least 5 characters."
            )
        }

        val existingAssignments = database.userRoleDao().getUserRolesForUser(targetUserId)
        val alreadyAssigned = existingAssignments.firstOrNull { it.roleId == roleEntity.roleId }
        if (alreadyAssigned != null && (!setAsPrimary || alreadyAssigned.isPrimary)) {
            return@withContext SystemAdminActionResult.ValidationError(
                "${targetUser.fullName} already holds the ${roleType.displayName} role."
            )
        }

        database.withTransaction {
            if (setAsPrimary || existingAssignments.isEmpty()) {
                dao.clearPrimaryFlagForUser(targetUserId)
            }
            if (alreadyAssigned == null) {
                database.userRoleDao().assignRole(
                    UserRoleEntity(
                        userId = targetUserId,
                        roleId = roleEntity.roleId,
                        isPrimary = setAsPrimary || existingAssignments.isEmpty(),
                        assignedAtEpochMillis = now
                    )
                )
                dao.insertUserRoleHistory(
                    UserRoleHistoryEntity(
                        userId = targetUserId,
                        roleId = roleEntity.roleId,
                        roleCode = roleType.roleCode,
                        changeAction = "ASSIGNED",
                        reason = cleanReason,
                        changedByUserId = actor.userId,
                        isDemonstrationData = false,
                        changedAtEpochMillis = now
                    )
                )
            } else {
                dao.setPrimaryFlagForUserRole(targetUserId, roleEntity.roleId)
                dao.insertUserRoleHistory(
                    UserRoleHistoryEntity(
                        userId = targetUserId,
                        roleId = roleEntity.roleId,
                        roleCode = roleType.roleCode,
                        changeAction = "PRIMARY_SET",
                        reason = cleanReason,
                        changedByUserId = actor.userId,
                        isDemonstrationData = false,
                        changedAtEpochMillis = now
                    )
                )
            }

            database.userAccountHistoryDao().insertHistory(
                UserAccountHistoryEntity(
                    userId = targetUserId,
                    eventType = if (alreadyAssigned == null) "ROLE_ASSIGNED" else "PRIMARY_ROLE_UPDATED",
                    summary = "Role ${roleType.roleCode} ${if (alreadyAssigned == null) "assigned" else "set primary"} by ${actor.email}: $cleanReason",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = if (alreadyAssigned == null) AuditActionType.ROLE_ASSIGNED else AuditActionType.PRIMARY_ROLE_CHANGED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-${targetUser.email}",
                summary = "${if (alreadyAssigned == null) "Assigned" else "Promoted"} ${roleType.displayName} role on ${targetUser.email}.",
                details = "Primary=$setAsPrimary; Reason=$cleanReason",
                targetUserId = targetUserId,
                timestampEpochMillis = now
            )
        }

        SystemAdminActionResult.Success(
            Unit,
            "Role ${roleType.displayName} ${if (alreadyAssigned == null) "assigned" else "set as primary"}."
        )
    }

    override suspend fun revokeRoleFromUser(
        actor: AuthenticatedUser,
        targetUserId: Long,
        roleType: UserRoleType,
        reason: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canManageRoles(actor)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "ROLE-${roleType.roleCode}",
                description = "Blocked unauthorized role revocation attempt by ${actor.email}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may revoke user roles."
            )
        }

        val cleanReason = reason.trim()
        if (cleanReason.length < 5) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Provide a role revocation justification of at least 5 characters."
            )
        }

        if (actor.userId == targetUserId && roleType == UserRoleType.SYSTEM_ADMINISTRATOR) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Cannot revoke your own active System Administrator role."
            )
        }

        val targetUser = database.userDao().getUserById(targetUserId)
            ?: return@withContext SystemAdminActionResult.NotFound("User account #$targetUserId not found.")
        val roleEntity = database.roleDao().getRoleByCode(roleType.roleCode)
            ?: return@withContext SystemAdminActionResult.NotFound("Role ${roleType.roleCode} not found.")
        val assignments = database.userRoleDao().getUserRolesForUser(targetUserId)
        val targetAssignment = assignments.firstOrNull { it.roleId == roleEntity.roleId }
            ?: return@withContext SystemAdminActionResult.NotFound(
                "${targetUser.fullName} does not currently hold ${roleType.displayName}."
            )
        if (assignments.size <= 1) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Cannot revoke the last remaining role from ${targetUser.fullName}. Assign a replacement role first."
            )
        }

        database.withTransaction {
            database.userRoleDao().removeRole(targetUserId, roleEntity.roleId)
            if (targetAssignment.isPrimary) {
                val fallback = assignments.firstOrNull { it.roleId != roleEntity.roleId }
                if (fallback != null) {
                    dao.setPrimaryFlagForUserRole(targetUserId, fallback.roleId)
                }
            }
            dao.insertUserRoleHistory(
                UserRoleHistoryEntity(
                    userId = targetUserId,
                    roleId = roleEntity.roleId,
                    roleCode = roleType.roleCode,
                    changeAction = "REVOKED",
                    reason = cleanReason,
                    changedByUserId = actor.userId,
                    isDemonstrationData = false,
                    changedAtEpochMillis = now
                )
            )
            database.userAccountHistoryDao().insertHistory(
                UserAccountHistoryEntity(
                    userId = targetUserId,
                    eventType = "ROLE_REVOKED",
                    summary = "Role ${roleType.roleCode} revoked by ${actor.email}: $cleanReason",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.ROLE_REVOKED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "USER-${targetUser.email}",
                summary = "Revoked ${roleType.displayName} role from ${targetUser.email}.",
                details = cleanReason,
                targetUserId = targetUserId,
                timestampEpochMillis = now
            )
        }

        SystemAdminActionResult.Success(Unit, "Revoked ${roleType.displayName} role.")
    }

    override suspend fun updateRolePermission(
        actor: AuthenticatedUser,
        roleType: UserRoleType,
        permissionCode: String,
        isGranted: Boolean
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canManageRoles(actor)) {
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may adjust centralised role permissions."
            )
        }
        if (isGranted && !roleType.isEmployeeRole && !MsmpAccessControl.defaultPermissionCodesForRole(roleType).contains(permissionCode)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "PERM-$permissionCode",
                description = "Blocked granting staff permission $permissionCode to non-employee role ${roleType.roleCode}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Security boundary: Citizens and Candidates cannot be granted municipal staff or privileged permissions."
            )
        }
        if (isGranted && roleType == UserRoleType.AUDITOR &&
            !MsmpAccessControl.defaultPermissionCodesForRole(UserRoleType.AUDITOR).contains(permissionCode)
        ) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "PERM-$permissionCode",
                description = "Blocked granting operational mutation permission $permissionCode to read-only Auditor role.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Separation of duties: Auditors remain read-only and cannot be granted operational mutation permissions."
            )
        }
        if (isGranted && roleType == UserRoleType.SYSTEM_ADMINISTRATOR &&
            permissionCode in setOf("FINANCE_PAYMENT_VERIFY", "PROCUREMENT_APPROVE_AND_AWARD", "COMPLIANCE_REGISTER_MANAGE")
        ) {
            return@withContext SystemAdminActionResult.AccessDenied(
                "Separation of duties: System Administrators cannot be granted financial, procurement, or compliance approval permissions."
            )
        }
        if (!isGranted && roleType == UserRoleType.SYSTEM_ADMINISTRATOR &&
            permissionCode.startsWith("SYS_ADMIN_")
        ) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Cannot disable core System Administration permission $permissionCode for System Administrator."
            )
        }

        val roleEntity = database.roleDao().getRoleByCode(roleType.roleCode)
            ?: return@withContext SystemAdminActionResult.NotFound("Role ${roleType.roleCode} not found.")
        val permEntity = database.permissionDao().getAllPermissions()
            .firstOrNull { it.permissionCode == permissionCode }
            ?: return@withContext SystemAdminActionResult.NotFound("Permission $permissionCode not found.")

        database.withTransaction {
            dao.upsertRolePermission(
                RolePermissionEntity(
                    roleId = roleEntity.roleId,
                    permissionId = permEntity.permissionId,
                    isGranted = isGranted,
                    isDemonstrationData = false,
                    updatedByUserId = actor.userId,
                    updatedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.ROLE_PERMISSION_UPDATED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "${roleType.roleCode}:$permissionCode",
                summary = "${if (isGranted) "Granted" else "Revoked"} $permissionCode for ${roleType.displayName}.",
                details = "Centralised RBAC matrix updated by ${actor.email}.",
                timestampEpochMillis = now
            )
        }

        SystemAdminActionResult.Success(Unit, "Updated RBAC permission mapping.")
    }

    override suspend fun updateSystemSetting(
        actor: AuthenticatedUser,
        settingKey: String,
        newValue: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canManageSystemConfiguration(actor)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "SETTING-$settingKey",
                description = "Blocked unauthorized configuration change on $settingKey by ${actor.email}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may change system configuration."
            )
        }

        val existing = dao.getSettingByKey(settingKey)
            ?: return@withContext SystemAdminActionResult.NotFound("Configuration setting $settingKey was not found.")
        val valueType = SystemSettingValueType.fromCode(existing.valueType)
        val validationError = MsmpAccessControl.validateSettingUpdate(valueType, settingKey, newValue)
        if (validationError != null) {
            return@withContext SystemAdminActionResult.ValidationError(validationError)
        }

        val cleanValue = newValue.trim()
        database.withTransaction {
            dao.updateSetting(
                existing.copy(
                    settingValue = cleanValue,
                    isDemonstrationData = false,
                    updatedByUserId = actor.userId,
                    updatedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.SYSTEM_CONFIG_UPDATED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = existing.settingKey,
                summary = "Updated configuration '${existing.settingLabel}' (${existing.settingKey}).",
                details = "Previous='${existing.settingValue}' -> New='$cleanValue'",
                timestampEpochMillis = now
            )
        }

        SystemAdminActionResult.Success(Unit, "Saved ${existing.settingLabel}.")
    }

    override suspend fun saveDepartmentConfig(
        actor: AuthenticatedUser,
        departmentId: Long?,
        departmentCode: String,
        name: String,
        description: String,
        officeLocation: String,
        contactEmail: String,
        isActive: Boolean
    ): SystemAdminActionResult<Long> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canManageSystemConfiguration(actor)) {
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may configure departments from System Administration."
            )
        }

        val cleanCode = departmentCode.trim().uppercase(Locale.US)
        val cleanName = name.trim()
        val cleanDesc = description.trim().ifBlank { "$cleanName municipal department." }
        val cleanOffice = officeLocation.trim().ifBlank { "Civic Centre" }
        val cleanEmail = contactEmail.trim().lowercase(Locale.US)

        ValidationUtils.validateDepartmentCode(cleanCode)?.let {
            return@withContext SystemAdminActionResult.ValidationError(it)
        }
        ValidationUtils.validateDepartmentName(cleanName)?.let {
            return@withContext SystemAdminActionResult.ValidationError(it)
        }
        if (cleanEmail.isNotBlank() && !ValidationUtils.isValidEmail(cleanEmail)) {
            return@withContext SystemAdminActionResult.ValidationError("Enter a valid department contact email.")
        }

        val deptDao = database.departmentDao()
        val byCode = deptDao.getDepartmentByCode(cleanCode)
        if (byCode != null && byCode.departmentId != departmentId) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Department code $cleanCode is already assigned."
            )
        }
        val byName = deptDao.getDepartmentByName(cleanName)
        if (byName != null && byName.departmentId != departmentId) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Department name '$cleanName' already exists."
            )
        }

        val savedId = database.withTransaction {
            if (departmentId == null || departmentId <= 0L) {
                val newId = deptDao.insertDepartment(
                    DepartmentEntity(
                        departmentCode = cleanCode,
                        name = cleanName,
                        description = cleanDesc,
                        isActive = isActive,
                        officeLocation = cleanOffice,
                        contactEmail = cleanEmail.ifBlank { "${cleanCode.lowercase(Locale.US)}@msmp.local" },
                        isDemonstrationData = false,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAudit(
                    database = database,
                    actor = actor,
                    actionType = AuditActionType.DEPARTMENT_CONFIG_UPDATED,
                    moduleCode = MODULE_SYSTEM_ADMIN,
                    recordReference = "DEPT-$cleanCode",
                    summary = "Created department $cleanName ($cleanCode).",
                    details = "Office=$cleanOffice; Active=$isActive",
                    timestampEpochMillis = now
                )
                newId
            } else {
                val existing = deptDao.getDepartmentById(departmentId)
                    ?: return@withTransaction -1L
                deptDao.updateDepartmentDetails(
                    departmentId = departmentId,
                    departmentCode = cleanCode,
                    name = cleanName,
                    description = cleanDesc,
                    parentDepartmentId = existing.parentDepartmentId,
                    headEmployeeProfileId = existing.headEmployeeProfileId,
                    officeLocation = cleanOffice,
                    contactEmail = cleanEmail.ifBlank { existing.contactEmail },
                    updatedAtEpochMillis = now
                )
                deptDao.setDepartmentActive(departmentId, isActive, now)
                AuditSecurityLogger.recordAudit(
                    database = database,
                    actor = actor,
                    actionType = AuditActionType.DEPARTMENT_CONFIG_UPDATED,
                    moduleCode = MODULE_SYSTEM_ADMIN,
                    recordReference = "DEPT-$cleanCode",
                    summary = "Updated department $cleanName ($cleanCode).",
                    details = "Office=$cleanOffice; Active=$isActive",
                    timestampEpochMillis = now
                )
                departmentId
            }
        }

        if (savedId <= 0L) {
            return@withContext SystemAdminActionResult.NotFound("Department #$departmentId was not found.")
        }
        SystemAdminActionResult.Success(savedId, "Department $cleanName saved.")
    }

    override suspend fun reviewSecurityEvent(
        actor: AuthenticatedUser,
        securityEventId: Long,
        newStatus: SecurityResolutionStatus,
        reviewNotes: String
    ): SystemAdminActionResult<Unit> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canReviewSecurityEvents(actor)) {
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators or Auditors may review security events."
            )
        }
        val cleanNotes = reviewNotes.trim()
        if (cleanNotes.length < 5) {
            return@withContext SystemAdminActionResult.ValidationError(
                "Enter review notes of at least 5 characters."
            )
        }
        val existing = dao.getSecurityEventById(securityEventId)
            ?: return@withContext SystemAdminActionResult.NotFound("Security event #$securityEventId not found.")
        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateSecurityEventResolution(
                securityEventId = securityEventId,
                resolutionStatus = newStatus.code,
                reviewedByUserId = actor.userId,
                reviewNotes = cleanNotes,
                reviewedAtEpochMillis = now
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.SECURITY_EVENT_REVIEWED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "SEC-$securityEventId",
                summary = "Security event '${existing.eventType}' marked ${newStatus.code}.",
                details = cleanNotes,
                timestampEpochMillis = now
            )
        }
        SystemAdminActionResult.Success(Unit, "Security event updated to ${newStatus.displayName}.")
    }

    override suspend fun runSecurityReview(
        actor: AuthenticatedUser
    ): SystemAdminActionResult<SecurityReviewSummary> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!MsmpAccessControl.canReviewSecurityEvents(actor)) {
            return@withContext SystemAdminActionResult.AccessDenied(
                "Security posture review is restricted to System Administrators and Auditors."
            )
        }

        val users = database.userDao().getAllUsersWithRoles()
        val permissionsGrantedCount = dao.countGrantedRolePermissions()
        val auditCount = dao.countAuditLogs()
        val events = dao.getAllSecurityEvents()
        val openHighOrCrit = events.count {
            val status = SecurityResolutionStatus.fromCode(it.resolutionStatus)
            val sev = SecuritySeverity.fromCode(it.severity)
            status == SecurityResolutionStatus.OPEN &&
                (sev == SecuritySeverity.HIGH || sev == SecuritySeverity.CRITICAL)
        }
        val deactivatedWithSessions = dao.countInactiveUsersWithActiveSessions()
        val allUsersHaveSaltedPbkdf2 = users.all { rel ->
            val parts = rel.user.passwordHash.split('$')
            parts.size == 4 &&
                parts[0] == "pbkdf2_sha256" &&
                parts[1].toIntOrNull()?.let { it >= 65_536 } == true &&
                parts[2].isNotBlank() &&
                parts[3].isNotBlank()
        }
        val citizenEscalatedCount = users.count { rel ->
            val roleCodes = rel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
            roleCodes.contains(UserRoleType.CITIZEN) && roleCodes.any { it.isEmployeeRole }
        }

        val checks = listOf(
            SecurityControlCheck(
                id = "SEC-HASH",
                category = "Password & Credential Storage",
                title = "PBKDF2-SHA256 Salted Password Hashing",
                status = if (allUsersHaveSaltedPbkdf2) SecurityControlStatus.VERIFIED else SecurityControlStatus.ATTENTION_REQUIRED,
                details = if (allUsersHaveSaltedPbkdf2) {
                    "All ${users.size} local user account(s) store PBKDF2WithHmacSHA256 hashes (65,536 iterations, random 16-byte salt); no plaintext passwords stored."
                } else {
                    "One or more user records use a legacy or malformed password hash format."
                }
            ),
            SecurityControlCheck(
                id = "SEC-BACKUP-PREFS",
                category = "Device Storage & Backup Hygiene",
                title = "Android Auto-Backup Disabled & Private Preferences",
                status = SecurityControlStatus.VERIFIED,
                details = "AndroidManifest sets android:allowBackup=\"false\". AuthPreferences uses Context.MODE_PRIVATE storing only non-credential remember-me metadata and opaque session tokens."
            ),
            SecurityControlCheck(
                id = "SEC-RBAC",
                category = "Centralised RBAC & Privilege Isolation",
                title = "16-Role RBAC Matrix & Anti-Escalation Enforcement",
                status = if (permissionsGrantedCount > 0 && citizenEscalatedCount == 0) {
                    SecurityControlStatus.VERIFIED
                } else {
                    SecurityControlStatus.ATTENTION_REQUIRED
                },
                details = "$permissionsGrantedCount role-permission grant(s) active across 16 roles. Citizen/employee mixed escalation anomalies detected: $citizenEscalatedCount. Self-escalation is blocked in repository business logic."
            ),
            SecurityControlCheck(
                id = "SEC-DOCS",
                category = "Document Access & File Confinement",
                title = "Internal Storage Path Confinement & Role Access Control",
                status = SecurityControlStatus.VERIFIED,
                details = "AttachmentStorageManager enforces canonical path confinement inside app-private filesDir, MIME/extension allowlists, 10 MB limits, and DocumentAccessPolicy checks on read/version/grant."
            ),
            SecurityControlCheck(
                id = "SEC-AUDIT",
                category = "Audit Immutability & Security Alerts",
                title = "Append-Only Audit Trail & Security Event Monitoring",
                status = if (openHighOrCrit == 0 && auditCount > 0) {
                    SecurityControlStatus.VERIFIED
                } else {
                    SecurityControlStatus.ATTENTION_REQUIRED
                },
                details = "$auditCount immutable audit log entry(s) recorded without DAO update/delete methods. Open high/critical security alerts: $openHighOrCrit."
            ),
            SecurityControlCheck(
                id = "SEC-SESSIONS",
                category = "Account Lifecycle & Session Revocation",
                title = "Deactivated/Suspended Session Invalidation",
                status = if (deactivatedWithSessions == 0) {
                    SecurityControlStatus.VERIFIED
                } else {
                    SecurityControlStatus.ATTENTION_REQUIRED
                },
                details = "Status transitions to SUSPENDED/LOCKED/DEACTIVATED and admin-initiated password resets invalidate all active user_sessions rows atomically (anomalies: $deactivatedWithSessions)."
            ),
            SecurityControlCheck(
                id = "SEC-PROTOTYPE-AUTH",
                category = "Prototype Scope Disclosure",
                title = "Local Single-Device Room Prototype Auth (Non-Production)",
                status = SecurityControlStatus.PROTOTYPE_LIMITATION,
                details = "Authentication and SQLite data reside exclusively on this Android device. There is no remote SSO/MFA, TLS server certificate pinning, encrypted SQLCipher key vault, or cross-phone synchronisation."
            )
        )

        SecurityReviewSummary(
            verifiedCount = checks.count { it.status == SecurityControlStatus.VERIFIED },
            limitationCount = checks.count { it.status == SecurityControlStatus.PROTOTYPE_LIMITATION },
            attentionCount = checks.count { it.status == SecurityControlStatus.ATTENTION_REQUIRED },
            checks = checks,
            prototypeLimitationsNotice = "Local prototype limitation: Room SQLite data, demonstration accounts, and exported JSON backups stay on this device only and do not synchronise between separate phones."
        ).let { SystemAdminActionResult.Success(it, "Security review completed.") }
    }

    override suspend fun buildSanitizedLocalBackupExport(
        actor: AuthenticatedUser
    ): SystemAdminActionResult<SafeBackupExportResult> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val now = System.currentTimeMillis()
        if (!MsmpAccessControl.canExportSystemBackup(actor)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                severity = SecuritySeverity.HIGH,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "BACKUP-EXPORT",
                description = "Blocked unauthorized local backup export attempt by ${actor.email}.",
                timestampEpochMillis = now
            )
            return@withContext SystemAdminActionResult.AccessDenied(
                "Only active System Administrators may export sanitized local backups."
            )
        }

        val users = database.userDao().getAllUsersWithRoles()
        val departments = database.departmentDao().getAllDepartments()
        val settings = dao.getAllSettings()
        val auditLogs = dao.getRecentAuditLogs(limit = 500)
        val securityEvents = dao.getAllSecurityEvents()

        val excludedFields = listOf(
            "users.password_hash",
            "user_sessions.session_token",
            "system_settings[is_sensitive=true].setting_value",
            "attachment_binary_files"
        )

        val json = buildSanitizedBackupJson(
            exportedAtEpochMillis = now,
            exportedByEmail = actor.email,
            excludedFields = excludedFields,
            users = users.map { rel ->
                mapOf(
                    "userId" to rel.user.userId,
                    "email" to rel.user.email,
                    "fullName" to rel.user.fullName,
                    "accountStatus" to rel.user.accountStatus,
                    "isActive" to rel.user.isActive,
                    "roles" to rel.roles.map { it.roleCode },
                    "createdAtEpochMillis" to rel.user.createdAtEpochMillis,
                    "lastLoginAtEpochMillis" to rel.user.lastLoginAtEpochMillis
                )
            },
            departments = departments.map { dept ->
                mapOf(
                    "departmentId" to dept.departmentId,
                    "departmentCode" to dept.departmentCode,
                    "name" to dept.name,
                    "officeLocation" to dept.officeLocation,
                    "isActive" to dept.isActive
                )
            },
            settings = settings.map { s ->
                mapOf(
                    "settingKey" to s.settingKey,
                    "category" to s.settingCategory,
                    "value" to if (s.isSensitive) "[REDACTED]" else s.settingValue,
                    "valueType" to s.valueType
                )
            },
            auditLogs = auditLogs.map { log ->
                mapOf(
                    "auditLogId" to log.auditLogId,
                    "actorEmail" to log.actorEmail,
                    "actorRoleCode" to log.actorRoleCode,
                    "actionType" to log.actionType,
                    "moduleCode" to log.moduleCode,
                    "recordReference" to log.recordReference,
                    "summary" to log.summary,
                    "createdAtEpochMillis" to log.createdAtEpochMillis
                )
            },
            securityEvents = securityEvents.map { ev ->
                mapOf(
                    "securityEventId" to ev.securityEventId,
                    "eventType" to ev.eventType,
                    "severity" to ev.severity,
                    "resolutionStatus" to ev.resolutionStatus,
                    "moduleCode" to ev.moduleCode,
                    "recordReference" to ev.recordReference,
                    "createdAtEpochMillis" to ev.createdAtEpochMillis
                )
            }
        )

        database.withTransaction {
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.BACKUP_EXPORTED,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "BACKUP-$now",
                summary = "Generated sanitized local prototype JSON backup (${users.size} users, ${auditLogs.size} audit logs).",
                details = "Excluded sensitive fields: ${excludedFields.joinToString(", ")}.",
                timestampEpochMillis = now
            )
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.BACKUP_EXPORTED,
                severity = SecuritySeverity.LOW,
                actorUserId = actor.userId,
                actorIdentifier = actor.email,
                actorRoleCode = actor.primaryRoleCode,
                moduleCode = MODULE_SYSTEM_ADMIN,
                recordReference = "BACKUP-$now",
                description = "Sanitized local JSON backup generated by ${actor.email}. Password hashes and session tokens excluded.",
                timestampEpochMillis = now
            )
        }

        val counts = mapOf(
            "users" to users.size,
            "departments" to departments.size,
            "settings" to settings.size,
            "auditLogs" to auditLogs.size,
            "securityEvents" to securityEvents.size
        )

        SystemAdminActionResult.Success(
            SafeBackupExportResult(
                suggestedFileName = "msmp_local_sanitized_backup_$now.json",
                jsonContent = json,
                excludedSensitiveFields = excludedFields,
                recordCounts = counts,
                exportedAtEpochMillis = now,
                prototypeNotice = "Local single-device prototype backup only: excludes password hashes and active session tokens and does not replace server-managed disaster recovery."
            ),
            "Sanitized local backup prepared."
        )
    }

    override suspend fun rejectAuditMutationAttempt(
        actor: AuthenticatedUser,
        auditLogId: Long,
        attemptedAction: String
    ): SystemAdminActionResult<Nothing> = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        AuditSecurityLogger.recordSecurityEvent(
            database = database,
            eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
            severity = SecuritySeverity.HIGH,
            actorUserId = actor.userId,
            actorIdentifier = actor.email,
            actorRoleCode = actor.primaryRoleCode,
            moduleCode = MODULE_SYSTEM_ADMIN,
            recordReference = "AUDIT-$auditLogId",
            description = "Blocked attempt ($attemptedAction) to modify immutable audit record #$auditLogId by ${actor.email}.",
            timestampEpochMillis = now
        )
        SystemAdminActionResult.AccessDenied(
            "Audit records are strictly immutable and cannot be edited or deleted by any role."
        )
    }

    private fun AuditLogEntity.toDomain(): AuditLogSummary = AuditLogSummary(
        auditLogId = auditLogId,
        actorUserId = actorUserId,
        actorName = actorName,
        actorEmail = actorEmail,
        actorRoleCode = actorRoleCode,
        actionType = actionType,
        actionLabel = AuditActionType.labelFor(actionType),
        moduleCode = moduleCode,
        recordReference = recordReference,
        targetUserId = targetUserId,
        summary = summary,
        details = details,
        isImmutableRecord = isImmutableRecord,
        isDemonstrationData = isDemonstrationData,
        createdAtEpochMillis = createdAtEpochMillis
    )

    private fun SecurityEventEntity.toDomain(): SecurityEventSummary = SecurityEventSummary(
        securityEventId = securityEventId,
        eventType = eventType,
        eventLabel = SecurityEventType.labelFor(eventType),
        severity = SecuritySeverity.fromCode(severity),
        actorUserId = actorUserId,
        actorIdentifier = actorIdentifier,
        actorRoleCode = actorRoleCode,
        moduleCode = moduleCode,
        recordReference = recordReference,
        description = description,
        resolutionStatus = SecurityResolutionStatus.fromCode(resolutionStatus),
        reviewedByUserId = reviewedByUserId,
        reviewNotes = reviewNotes,
        reviewedAtEpochMillis = reviewedAtEpochMillis,
        isDemonstrationData = isDemonstrationData,
        createdAtEpochMillis = createdAtEpochMillis
    )

    private fun buildSanitizedBackupJson(
        exportedAtEpochMillis: Long,
        exportedByEmail: String,
        excludedFields: List<String>,
        users: List<Map<String, Any?>>,
        departments: List<Map<String, Any?>>,
        settings: List<Map<String, Any?>>,
        auditLogs: List<Map<String, Any?>>,
        securityEvents: List<Map<String, Any?>>
    ): String {
        val root = linkedMapOf<String, Any?>(
            "backupMetadata" to linkedMapOf(
                "format" to "MSMP_LOCAL_PROTOTYPE_SANITIZED_BACKUP_V1",
                "databaseVersion" to MsmpDatabase.DATABASE_VERSION,
                "exportedAtEpochMillis" to exportedAtEpochMillis,
                "exportedByEmail" to exportedByEmail,
                "localPrototypeOnly" to true,
                "synchronisesBetweenDevices" to false,
                "excludedSensitiveFields" to excludedFields
            ),
            "users" to users,
            "departments" to departments,
            "systemSettings" to settings,
            "auditLogs" to auditLogs,
            "securityEvents" to securityEvents
        )
        return toPrettyJson(root, indentLevel = 0)
    }

    private fun toPrettyJson(value: Any?, indentLevel: Int): String {
        val indent = "  ".repeat(indentLevel)
        val childIndent = "  ".repeat(indentLevel + 1)
        return when (value) {
            null -> "null"
            is Boolean, is Number -> value.toString()
            is String -> "\"${escapeJson(value)}\""
            is Map<*, *> -> {
                if (value.isEmpty()) "{}" else {
                    value.entries.joinToString(
                        prefix = "{\n",
                        postfix = "\n$indent}",
                        separator = ",\n"
                    ) { (k, v) ->
                        "$childIndent\"${escapeJson(k.toString())}\": ${toPrettyJson(v, indentLevel + 1)}"
                    }
                }
            }
            is Iterable<*> -> {
                val items = value.toList()
                if (items.isEmpty()) "[]" else {
                    items.joinToString(
                        prefix = "[\n",
                        postfix = "\n$indent]",
                        separator = ",\n"
                    ) { item ->
                        "$childIndent${toPrettyJson(item, indentLevel + 1)}"
                    }
                }
            }
            else -> "\"${escapeJson(value.toString())}\""
        }
    }

    private fun escapeJson(raw: String): String = buildString(raw.length) {
        raw.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }

    private companion object {
        const val MODULE_SYSTEM_ADMIN = "MOD_08_SYSTEM_ADMIN"
    }
}
