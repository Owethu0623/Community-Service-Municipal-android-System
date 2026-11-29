package com.municipal.msmp.data.local.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.municipal.msmp.data.local.entity.AccountStatusHistoryEntity
import com.municipal.msmp.data.local.entity.AuditLogEntity
import com.municipal.msmp.data.local.entity.LoginAttemptEntity
import com.municipal.msmp.data.local.entity.RolePermissionEntity
import com.municipal.msmp.data.local.entity.SecurityEventEntity
import com.municipal.msmp.data.local.entity.SystemSettingEntity
import com.municipal.msmp.data.local.entity.UserRoleHistoryEntity
import kotlinx.coroutines.flow.Flow

data class RolePermissionJoinTuple(
    @ColumnInfo(name = "roleId")
    val roleId: Long,
    @ColumnInfo(name = "roleCode")
    val roleCode: String,
    @ColumnInfo(name = "role_name")
    val roleName: String,
    @ColumnInfo(name = "permissionId")
    val permissionId: Long,
    @ColumnInfo(name = "permissionCode")
    val permissionCode: String,
    @ColumnInfo(name = "permission_name")
    val permissionName: String,
    @ColumnInfo(name = "module_code")
    val moduleCode: String,
    @ColumnInfo(name = "is_granted")
    val isGranted: Boolean
)

data class RoleUserCountTuple(
    @ColumnInfo(name = "roleCode")
    val roleCode: String,
    @ColumnInfo(name = "role_name")
    val roleName: String,
    @ColumnInfo(name = "user_count")
    val userCount: Int
)

/**
 * Room DAO for Batch 19 System Administration, Security, RBAC, Configuration, and Immutable Audit.
 *
 * Immutability rule: [AuditLogEntity], [UserRoleHistoryEntity], and [AccountStatusHistoryEntity]
 * expose INSERT and SELECT operations only—no @Update or @Delete methods exist for audit/history rows.
 */
@Dao
interface SystemAdminDao {

    // --- Immutable Audit Logs (Insert & Read Only) ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAuditLog(log: AuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAuditLogsIgnore(logs: List<AuditLogEntity>)

    @Query("SELECT * FROM audit_logs ORDER BY created_at_epoch_millis DESC, auditLogId DESC")
    fun observeAllAuditLogs(): Flow<List<AuditLogEntity>>

    @Query("SELECT * FROM audit_logs ORDER BY created_at_epoch_millis DESC, auditLogId DESC LIMIT :limit")
    suspend fun getRecentAuditLogs(limit: Int = 250): List<AuditLogEntity>

    @Query("SELECT * FROM audit_logs ORDER BY created_at_epoch_millis DESC, auditLogId DESC")
    suspend fun getAllAuditLogs(): List<AuditLogEntity>

    @Query("SELECT * FROM audit_logs WHERE actor_user_id = :userId OR target_user_id = :userId ORDER BY created_at_epoch_millis DESC")
    fun observeAuditLogsForUser(userId: Long): Flow<List<AuditLogEntity>>

    @Query("SELECT COUNT(*) FROM audit_logs")
    suspend fun countAuditLogs(): Int

    // --- Security Events ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSecurityEvent(event: SecurityEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSecurityEventsIgnore(events: List<SecurityEventEntity>)

    @Query("SELECT * FROM security_events ORDER BY created_at_epoch_millis DESC, securityEventId DESC")
    fun observeAllSecurityEvents(): Flow<List<SecurityEventEntity>>

    @Query("SELECT * FROM security_events ORDER BY created_at_epoch_millis DESC, securityEventId DESC")
    suspend fun getAllSecurityEvents(): List<SecurityEventEntity>

    @Query("SELECT * FROM security_events WHERE securityEventId = :securityEventId LIMIT 1")
    suspend fun getSecurityEventById(securityEventId: Long): SecurityEventEntity?

    @Query(
        """
        UPDATE security_events
        SET resolution_status = :resolutionStatus,
            reviewed_by_user_id = :reviewedByUserId,
            review_notes = :reviewNotes,
            reviewed_at_epoch_millis = :reviewedAtEpochMillis
        WHERE securityEventId = :securityEventId
        """
    )
    suspend fun updateSecurityEventResolution(
        securityEventId: Long,
        resolutionStatus: String,
        reviewedByUserId: Long,
        reviewNotes: String?,
        reviewedAtEpochMillis: Long
    ): Int

    @Query("SELECT COUNT(*) FROM security_events WHERE resolution_status = 'OPEN'")
    suspend fun countOpenSecurityEvents(): Int

    // --- Role Permissions (Centralised RBAC) ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRolePermissionsIgnore(mappings: List<RolePermissionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRolePermission(mapping: RolePermissionEntity)

    @Query(
        """
        SELECT r.roleId AS roleId,
               r.roleCode AS roleCode,
               r.role_name AS role_name,
               p.permissionId AS permissionId,
               p.permissionCode AS permissionCode,
               p.permission_name AS permission_name,
               p.module_code AS module_code,
               rp.is_granted AS is_granted
        FROM role_permissions rp
        INNER JOIN roles r ON r.roleId = rp.role_id
        INNER JOIN permissions p ON p.permissionId = rp.permission_id
        ORDER BY r.roleId ASC, p.module_code ASC, p.permissionCode ASC
        """
    )
    fun observeRolePermissions(): Flow<List<RolePermissionJoinTuple>>

    @Query(
        """
        SELECT r.roleId AS roleId,
               r.roleCode AS roleCode,
               r.role_name AS role_name,
               p.permissionId AS permissionId,
               p.permissionCode AS permissionCode,
               p.permission_name AS permission_name,
               p.module_code AS module_code,
               rp.is_granted AS is_granted
        FROM role_permissions rp
        INNER JOIN roles r ON r.roleId = rp.role_id
        INNER JOIN permissions p ON p.permissionId = rp.permission_id
        WHERE r.roleCode IN (:roleCodes) AND rp.is_granted = 1
        """
    )
    suspend fun getGrantedPermissionsForRoleCodes(roleCodes: List<String>): List<RolePermissionJoinTuple>

    @Query("SELECT COUNT(*) FROM role_permissions WHERE is_granted = 1")
    suspend fun countGrantedRolePermissions(): Int

    // --- User Role History (Insert & Read Only) ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUserRoleHistory(entry: UserRoleHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserRoleHistoryIgnore(entries: List<UserRoleHistoryEntity>)

    @Query("SELECT * FROM user_role_history WHERE user_id = :userId ORDER BY changed_at_epoch_millis DESC, roleHistoryId DESC")
    fun observeRoleHistoryForUser(userId: Long): Flow<List<UserRoleHistoryEntity>>

    @Query("SELECT * FROM user_role_history WHERE user_id = :userId ORDER BY changed_at_epoch_millis DESC, roleHistoryId DESC")
    suspend fun getRoleHistoryForUser(userId: Long): List<UserRoleHistoryEntity>

    @Query("SELECT * FROM user_role_history ORDER BY changed_at_epoch_millis DESC LIMIT :limit")
    suspend fun getRecentRoleHistory(limit: Int = 100): List<UserRoleHistoryEntity>

    // --- Account Status History (Insert & Read Only) ---

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccountStatusHistory(entry: AccountStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAccountStatusHistoryIgnore(entries: List<AccountStatusHistoryEntity>)

    @Query("SELECT * FROM account_status_history WHERE user_id = :userId ORDER BY changed_at_epoch_millis DESC, statusHistoryId DESC")
    fun observeStatusHistoryForUser(userId: Long): Flow<List<AccountStatusHistoryEntity>>

    @Query("SELECT * FROM account_status_history WHERE user_id = :userId ORDER BY changed_at_epoch_millis DESC, statusHistoryId DESC")
    suspend fun getStatusHistoryForUser(userId: Long): List<AccountStatusHistoryEntity>

    @Query("SELECT * FROM account_status_history ORDER BY changed_at_epoch_millis DESC LIMIT :limit")
    suspend fun getRecentStatusHistory(limit: Int = 100): List<AccountStatusHistoryEntity>

    // --- System Settings ---

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSettingsIgnore(settings: List<SystemSettingEntity>)

    @Update
    suspend fun updateSetting(setting: SystemSettingEntity)

    @Query("SELECT * FROM system_settings ORDER BY setting_category ASC, setting_label ASC")
    fun observeAllSettings(): Flow<List<SystemSettingEntity>>

    @Query("SELECT * FROM system_settings ORDER BY setting_category ASC, setting_label ASC")
    suspend fun getAllSettings(): List<SystemSettingEntity>

    @Query("SELECT * FROM system_settings WHERE setting_key = :settingKey LIMIT 1")
    suspend fun getSettingByKey(settingKey: String): SystemSettingEntity?

    // --- Summary & Helper Queries ---

    @Query(
        """
        SELECT r.roleCode AS roleCode,
               r.role_name AS role_name,
               COUNT(DISTINCT ur.userId) AS user_count
        FROM roles r
        LEFT JOIN user_roles ur ON ur.roleId = r.roleId
        GROUP BY r.roleId, r.roleCode, r.role_name
        ORDER BY user_count DESC, r.roleId ASC
        """
    )
    fun observeRoleUserCounts(): Flow<List<RoleUserCountTuple>>

    @Query("SELECT * FROM login_attempts ORDER BY attempted_at_epoch_millis DESC LIMIT :limit")
    fun observeRecentLoginAttempts(limit: Int = 100): Flow<List<LoginAttemptEntity>>

    @Query("SELECT COUNT(*) FROM user_sessions WHERE is_active = 1")
    suspend fun countActiveSessions(): Int

    @Query("SELECT COUNT(*) FROM user_sessions WHERE userId = :userId AND is_active = 1")
    suspend fun countActiveSessionsForUser(userId: Long): Int

    @Query(
        """
        SELECT COUNT(*)
        FROM user_sessions us
        INNER JOIN users u ON u.userId = us.userId
        WHERE us.is_active = 1 AND (u.is_active = 0 OR u.account_status != 'ACTIVE')
        """
    )
    suspend fun countInactiveUsersWithActiveSessions(): Int

    @Query("SELECT COUNT(*) FROM user_roles WHERE userId = :userId")
    suspend fun countRolesForUser(userId: Long): Int

    @Query("UPDATE user_roles SET is_primary = 0 WHERE userId = :userId")
    suspend fun clearPrimaryFlagForUser(userId: Long)

    @Query("UPDATE user_roles SET is_primary = 1 WHERE userId = :userId AND roleId = :roleId")
    suspend fun setPrimaryFlagForUserRole(userId: Long, roleId: Long)

    @Query(
        """
        UPDATE users
        SET account_status = :accountStatus,
            is_active = :isActive,
            failed_login_attempts = :failedLoginAttempts,
            locked_until_epoch_millis = :lockedUntilEpochMillis,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun updateUserStatus(
        userId: Long,
        accountStatus: String,
        isActive: Boolean,
        failedLoginAttempts: Int,
        lockedUntilEpochMillis: Long?,
        updatedAtEpochMillis: Long
    )
}
