package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditLogSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DepartmentConfigItem
import com.municipal.msmp.domain.model.ManagedUserDetail
import com.municipal.msmp.domain.model.ManagedUserSummary
import com.municipal.msmp.domain.model.RolePermissionMatrixItem
import com.municipal.msmp.domain.model.SafeBackupExportResult
import com.municipal.msmp.domain.model.SecurityEventSummary
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecurityReviewSummary
import com.municipal.msmp.domain.model.SystemAdminActionResult
import com.municipal.msmp.domain.model.SystemAdminDashboardSummary
import com.municipal.msmp.domain.model.SystemSettingItem
import com.municipal.msmp.domain.model.UserRoleType
import kotlinx.coroutines.flow.Flow

interface SystemAdminRepository {

    fun observeDashboardSummary(actor: AuthenticatedUser): Flow<SystemAdminDashboardSummary>

    fun observeManagedUsers(actor: AuthenticatedUser): Flow<List<ManagedUserSummary>>

    fun observeManagedUserDetail(actor: AuthenticatedUser, targetUserId: Long): Flow<ManagedUserDetail?>

    fun observeRolePermissions(actor: AuthenticatedUser): Flow<List<RolePermissionMatrixItem>>

    fun observeAuditLogs(actor: AuthenticatedUser): Flow<List<AuditLogSummary>>

    fun observeSecurityEvents(actor: AuthenticatedUser): Flow<List<SecurityEventSummary>>

    fun observeSystemSettings(actor: AuthenticatedUser): Flow<List<SystemSettingItem>>

    fun observeDepartmentsForConfig(actor: AuthenticatedUser): Flow<List<DepartmentConfigItem>>

    suspend fun hasPersistedPermission(actor: AuthenticatedUser, permissionCode: String): Boolean

    suspend fun updateUserAccountStatus(
        actor: AuthenticatedUser,
        targetUserId: Long,
        newStatus: AccountStatus,
        reason: String
    ): SystemAdminActionResult<Unit>

    suspend fun initiateSecurePasswordReset(
        actor: AuthenticatedUser,
        targetUserId: Long,
        reason: String,
        temporaryDemoPassword: String
    ): SystemAdminActionResult<Unit>

    suspend fun assignRoleToUser(
        actor: AuthenticatedUser,
        targetUserId: Long,
        roleType: UserRoleType,
        setAsPrimary: Boolean,
        reason: String
    ): SystemAdminActionResult<Unit>

    suspend fun revokeRoleFromUser(
        actor: AuthenticatedUser,
        targetUserId: Long,
        roleType: UserRoleType,
        reason: String
    ): SystemAdminActionResult<Unit>

    suspend fun updateRolePermission(
        actor: AuthenticatedUser,
        roleType: UserRoleType,
        permissionCode: String,
        isGranted: Boolean
    ): SystemAdminActionResult<Unit>

    suspend fun updateSystemSetting(
        actor: AuthenticatedUser,
        settingKey: String,
        newValue: String
    ): SystemAdminActionResult<Unit>

    suspend fun saveDepartmentConfig(
        actor: AuthenticatedUser,
        departmentId: Long?,
        departmentCode: String,
        name: String,
        description: String,
        officeLocation: String,
        contactEmail: String,
        isActive: Boolean
    ): SystemAdminActionResult<Long>

    suspend fun reviewSecurityEvent(
        actor: AuthenticatedUser,
        securityEventId: Long,
        newStatus: SecurityResolutionStatus,
        reviewNotes: String
    ): SystemAdminActionResult<Unit>

    suspend fun runSecurityReview(actor: AuthenticatedUser): SystemAdminActionResult<SecurityReviewSummary>

    suspend fun buildSanitizedLocalBackupExport(actor: AuthenticatedUser): SystemAdminActionResult<SafeBackupExportResult>

    /**
     * Enforces audit immutability: always rejects edit/delete requests and records a security event.
     */
    suspend fun rejectAuditMutationAttempt(
        actor: AuthenticatedUser,
        auditLogId: Long,
        attemptedAction: String
    ): SystemAdminActionResult<Nothing>
}
