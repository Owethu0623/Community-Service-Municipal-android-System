package com.municipal.msmp.domain.model

import java.util.Locale

enum class AuditActionType(val code: String, val displayLabel: String) {
    LOGIN_SUCCESS("LOGIN_SUCCESS", "Login Success"),
    LOGIN_FAILED("LOGIN_FAILED", "Login Failed"),
    ACCOUNT_LOCKED("ACCOUNT_LOCKED", "Account Locked"),
    ACCOUNT_REGISTERED("ACCOUNT_REGISTERED", "Account Registered"),
    ACCOUNT_STATUS_CHANGED("ACCOUNT_STATUS_CHANGED", "Account Status Changed"),
    PASSWORD_RESET_INITIATED("PASSWORD_RESET_INITIATED", "Password Reset Initiated"),
    PASSWORD_RESET_COMPLETED("PASSWORD_RESET_COMPLETED", "Password Reset Completed"),
    ROLE_ASSIGNED("ROLE_ASSIGNED", "Role Assigned"),
    ROLE_REVOKED("ROLE_REVOKED", "Role Revoked"),
    PRIMARY_ROLE_CHANGED("PRIMARY_ROLE_CHANGED", "Primary Role Changed"),
    ROLE_ESCALATION_BLOCKED("ROLE_ESCALATION_BLOCKED", "Privilege Escalation Blocked"),
    RECORD_CREATED("RECORD_CREATED", "Record Created"),
    RECORD_UPDATED("RECORD_UPDATED", "Record Updated"),
    APPROVAL_DECISION("APPROVAL_DECISION", "Approval Decision"),
    REJECTION_DECISION("REJECTION_DECISION", "Rejection Decision"),
    PAYMENT_VERIFIED("PAYMENT_VERIFIED", "Payment Verified"),
    PAYMENT_REJECTED("PAYMENT_REJECTED", "Payment Rejected"),
    BOOKING_CONFIRMED("BOOKING_CONFIRMED", "Booking Confirmed"),
    BOOKING_APPROVED("BOOKING_APPROVED", "Booking Approved"),
    BOOKING_REJECTED("BOOKING_REJECTED", "Booking Rejected"),
    PROCUREMENT_DECISION("PROCUREMENT_DECISION", "Procurement Decision"),
    COMPLIANCE_DECISION("COMPLIANCE_DECISION", "Compliance Decision"),
    DOCUMENT_UPLOADED("DOCUMENT_UPLOADED", "Document Uploaded"),
    DOCUMENT_ACCESS_CHANGED("DOCUMENT_ACCESS_CHANGED", "Document Access Changed"),
    DOCUMENT_ACCESS_DENIED("DOCUMENT_ACCESS_DENIED", "Document Access Denied"),
    SYSTEM_CONFIG_UPDATED("SYSTEM_CONFIG_UPDATED", "System Configuration Updated"),
    DEPARTMENT_CONFIG_UPDATED("DEPARTMENT_CONFIG_UPDATED", "Department Configuration Updated"),
    ROLE_PERMISSION_UPDATED("ROLE_PERMISSION_UPDATED", "Role Permission Updated"),
    SECURITY_EVENT_REVIEWED("SECURITY_EVENT_REVIEWED", "Security Event Reviewed"),
    BACKUP_EXPORTED("BACKUP_EXPORTED", "Sanitized Local Backup Exported");

    companion object {
        fun fromCode(code: String): AuditActionType? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }

        fun labelFor(code: String): String =
            fromCode(code)?.displayLabel ?: code.replace('_', ' ').lowercase(Locale.US)
                .replaceFirstChar { it.titlecase(Locale.US) }
    }
}

enum class SecurityEventType(val code: String, val displayLabel: String) {
    FAILED_LOGIN("FAILED_LOGIN", "Failed Login"),
    ACCOUNT_LOCKOUT("ACCOUNT_LOCKOUT", "Account Lockout"),
    PRIVILEGE_ESCALATION_BLOCKED("PRIVILEGE_ESCALATION_BLOCKED", "Privilege Escalation Blocked"),
    UNAUTHORIZED_ACCESS_ATTEMPT("UNAUTHORIZED_ACCESS_ATTEMPT", "Unauthorized Access Attempt"),
    DOCUMENT_ACCESS_DENIED("DOCUMENT_ACCESS_DENIED", "Document Access Denied"),
    PASSWORD_RESET_INITIATED("PASSWORD_RESET_INITIATED", "Password Reset Initiated"),
    ACCOUNT_DEACTIVATED("ACCOUNT_DEACTIVATED", "Account Deactivated"),
    ACCOUNT_SUSPENDED("ACCOUNT_SUSPENDED", "Account Suspended"),
    SESSION_REVOKED("SESSION_REVOKED", "Sessions Revoked"),
    BACKUP_EXPORTED("BACKUP_EXPORTED", "Local Backup Exported");

    companion object {
        fun fromCode(code: String): SecurityEventType? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }

        fun labelFor(code: String): String =
            fromCode(code)?.displayLabel ?: code.replace('_', ' ')
    }
}

enum class SecuritySeverity(val code: String, val displayLabel: String) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High"),
    CRITICAL("CRITICAL", "Critical");

    companion object {
        fun fromCode(code: String): SecuritySeverity =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

enum class SecurityResolutionStatus(val code: String, val displayLabel: String) {
    OPEN("OPEN", "Open"),
    ACKNOWLEDGED("ACKNOWLEDGED", "Acknowledged"),
    RESOLVED("RESOLVED", "Resolved");

    companion object {
        fun fromCode(code: String): SecurityResolutionStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class SystemSettingCategory(val code: String, val displayLabel: String) {
    MUNICIPAL_DETAILS("MUNICIPAL_DETAILS", "Municipal Details"),
    DEPARTMENTS("DEPARTMENTS", "Departments & Org"),
    NOTIFICATIONS("NOTIFICATIONS", "Notifications"),
    REFERENCE_NUMBERING("REFERENCE_NUMBERING", "Reference Numbering"),
    DOCUMENT_TYPES("DOCUMENT_TYPES", "Document Types & Limits"),
    DEMO_DATA("DEMO_DATA", "Demo-Data Controls"),
    SECURITY_POLICY("SECURITY_POLICY", "Security Policy");

    companion object {
        fun fromCode(code: String): SystemSettingCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MUNICIPAL_DETAILS
    }
}

enum class SystemSettingValueType(val code: String) {
    TEXT("TEXT"),
    INTEGER("INTEGER"),
    BOOLEAN("BOOLEAN"),
    CSV("CSV");

    companion object {
        fun fromCode(code: String): SystemSettingValueType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: TEXT
    }
}

enum class SecurityControlStatus(val displayLabel: String) {
    VERIFIED("Verified"),
    PROTOTYPE_LIMITATION("Prototype Limitation"),
    ATTENTION_REQUIRED("Attention Required")
}

object SystemAdminPermissionCodes {
    const val IDENTITY_SELF_VIEW = "IDENTITY_SELF_VIEW"
    const val IDENTITY_ADMIN_MANAGE = "IDENTITY_ADMIN_MANAGE"
    const val SYSTEM_SECURITY_CONFIG = "SYSTEM_SECURITY_CONFIG"
    const val DASHBOARD_SYSTEM_ADMIN_VIEW = "DASHBOARD_SYSTEM_ADMIN_VIEW"
    const val DASHBOARD_AUDIT_VIEW = "DASHBOARD_AUDIT_VIEW"
    const val SYS_ADMIN_USERS_MANAGE = "SYS_ADMIN_USERS_MANAGE"
    const val SYS_ADMIN_ROLES_MANAGE = "SYS_ADMIN_ROLES_MANAGE"
    const val SYS_ADMIN_CONFIG_MANAGE = "SYS_ADMIN_CONFIG_MANAGE"
    const val SYS_ADMIN_AUDIT_VIEW = "SYS_ADMIN_AUDIT_VIEW"
    const val SYS_ADMIN_SECURITY_REVIEW = "SYS_ADMIN_SECURITY_REVIEW"
    const val SYS_ADMIN_BACKUP_EXPORT = "SYS_ADMIN_BACKUP_EXPORT"
}

/**
 * Centralised Role-Based Access Control (RBAC) policy across all 16 MSMP municipal roles.
 *
 * Security design rules:
 * - Citizens and Candidates can NEVER receive or self-grant employee or privileged roles.
 * - [UserRoleType.SYSTEM_ADMINISTRATOR] manages platform accounts, roles, security, config, and
 *   sanitized local backups, and is excluded from financial/procurement/compliance business approvals.
 * - [UserRoleType.AUDITOR] receives read-only audit, security event review, and reporting visibility
 *   without account mutation or operational approval authority.
 * - Inactive, suspended, locked, or deactivated accounts are denied privileged operations even if
 *   their role list contains privileged roles.
 */
object MsmpAccessControl {

    val PRIVILEGED_STAFF_ROLES: Set<UserRoleType> = UserRoleType.entries
        .filter { it.isEmployeeRole }
        .toSet()

    fun defaultPermissionCodesForRole(role: UserRoleType): Set<String> = when (role) {
        UserRoleType.CITIZEN -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_CITIZEN_VIEW",
            "FACILITY_BOOKING_APPLY",
            "HR_APPLICATION_SUBMIT",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE",
            "COMPLAINT_SUBMIT",
            "APPEAL_SUBMIT",
            "PUBLIC_PARTICIPATION_RESPOND"
        )
        UserRoleType.CANDIDATE -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_CANDIDATE_VIEW",
            "HR_APPLICATION_SUBMIT",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE"
        )
        UserRoleType.TECHNICIAN -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_TECHNICIAN_VIEW",
            "MAINTENANCE_TECH_EXECUTE",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "ASSET_INSPECT",
            "ASSET_DAMAGE_REPORT",
            "ASSET_MAINTENANCE_LINK",
            "FLEET_MAINTENANCE_MANAGE",
            "FLEET_FUEL_MANAGE",
            "INVENTORY_VIEW",
            "INVENTORY_STOCK_REQUEST_SUBMIT",
            "PROJECT_PROGRESS_RECORD",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "WORKFORCE_ATTENDANCE_RECORD",
            "FIELD_WORK_EXECUTE"
        )
        UserRoleType.SUPERVISOR -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_SUPERVISOR_VIEW",
            "MAINTENANCE_TECHNICIAN_ASSIGN",
            "MAINTENANCE_SUPERVISOR_VERIFY",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE",
            "ASSET_INSPECT",
            "ASSET_DAMAGE_REPORT",
            "ASSET_MAINTENANCE_LINK",
            "GIS_REPORTS_VIEW",
            "FLEET_ASSIGNMENTS_MANAGE",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_STOCK_REQUEST_SUBMIT",
            "INVENTORY_STOCK_REQUEST_APPROVE",
            "PROJECT_PROGRESS_RECORD",
            "PROCUREMENT_REQUEST_SUBMIT",
            "PROCUREMENT_GOODS_RECEIPT",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "WORKFORCE_SCHEDULE_MANAGE",
            "WORKFORCE_ATTENDANCE_RECORD",
            "FIELD_TASK_DISPATCH",
            "FIELD_WORK_SUPERVISE"
        )
        UserRoleType.ADMINISTRATOR -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_ADMIN_VIEW",
            "MAINTENANCE_ADMIN_REVIEW",
            "MAINTENANCE_PRIORITY_MANAGE",
            "MAINTENANCE_DEPARTMENT_ASSIGN",
            "MAINTENANCE_TECHNICIAN_ASSIGN",
            "FACILITY_BOOKING_REVIEW",
            "FACILITY_ADMIN_MANAGE",
            "ORG_DEPARTMENT_MANAGE",
            "ORG_EMPLOYEE_MANAGE",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE",
            "COMPLAINT_REVIEW_MANAGE",
            "APPEAL_DECIDE",
            "PUBLIC_PARTICIPATION_MANAGE",
            "ASSET_REGISTER_MANAGE",
            "ASSET_INSPECT",
            "ASSET_DAMAGE_REPORT",
            "ASSET_MAINTENANCE_LINK",
            "GIS_REPORTS_VIEW",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_REGISTER_MANAGE",
            "INVENTORY_MOVEMENTS_MANAGE",
            "INVENTORY_STOCK_REQUEST_APPROVE",
            "INVENTORY_STOCK_ISSUE",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROJECT_REGISTER_MANAGE",
            "PROJECT_RISK_MONITOR",
            "PROJECT_FINANCE_MANAGE",
            "PROCUREMENT_SUPPLIER_MANAGE",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "PROCUREMENT_GOODS_RECEIPT",
            "COMPLIANCE_REGISTER_MANAGE",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "RISK_REGISTER_MANAGE",
            "CORRECTIVE_ACTION_GOVERNANCE",
            "PERFORMANCE_KPI_MANAGE",
            "WORKFORCE_SCHEDULE_MANAGE",
            "WORKFORCE_ATTENDANCE_RECORD",
            "FIELD_TASK_DISPATCH"
        )
        UserRoleType.HR_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_HR_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "WORKFORCE_SCHEDULE_MANAGE",
            "WORKFORCE_ATTENDANCE_RECORD"
        )
        UserRoleType.FINANCE_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_FINANCE_VIEW",
            "FINANCE_PAYMENT_VERIFY_HOOK",
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_PAYMENT_RECORD",
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_REFUND_MANAGE",
            "FINANCE_REPORTS_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROJECT_FINANCE_MANAGE",
            "PROCUREMENT_SENSITIVE_VIEW",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "PROCUREMENT_FINANCE_HANDOFF",
            "COMPLIANCE_EVIDENCE_UPLOAD"
        )
        UserRoleType.BOOKING_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_BOOKING_VIEW",
            "FACILITY_BOOKING_REVIEW",
            "FACILITY_ADMIN_MANAGE",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "COMPLIANCE_EVIDENCE_UPLOAD"
        )
        UserRoleType.PROCUREMENT_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_PROCUREMENT_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "INVENTORY_VIEW",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROCUREMENT_SUPPLIER_MANAGE",
            "PROCUREMENT_SENSITIVE_VIEW",
            "PROCUREMENT_REQUEST_SUBMIT",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "PROCUREMENT_GOODS_RECEIPT",
            "PROCUREMENT_FINANCE_HANDOFF",
            "COMPLIANCE_EVIDENCE_UPLOAD"
        )
        UserRoleType.PROJECT_MANAGER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_PROJECTS_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "ASSET_MAINTENANCE_LINK",
            "GIS_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_STOCK_REQUEST_SUBMIT",
            "PROJECT_REGISTER_MANAGE",
            "PROJECT_PROGRESS_RECORD",
            "PROJECT_RISK_MONITOR",
            "PROJECT_FINANCE_MANAGE",
            "PROCUREMENT_REQUEST_SUBMIT",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "FIELD_TASK_DISPATCH"
        )
        UserRoleType.COMPLIANCE_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_COMPLIANCE_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "COMPLAINT_REVIEW_MANAGE",
            "APPEAL_DECIDE",
            "PUBLIC_PARTICIPATION_MANAGE",
            "GIS_REPORTS_VIEW",
            "FLEET_REPORTS_VIEW",
            "PROJECT_RISK_MONITOR",
            "PROCUREMENT_SENSITIVE_VIEW",
            "COMPLIANCE_REGISTER_MANAGE",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "RISK_REGISTER_MANAGE",
            "CORRECTIVE_ACTION_GOVERNANCE",
            "PERFORMANCE_KPI_MANAGE"
        )
        UserRoleType.AUDITOR -> setOf(
            "IDENTITY_SELF_VIEW",
            SystemAdminPermissionCodes.DASHBOARD_AUDIT_VIEW,
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "FINANCE_REPORTS_VIEW",
            "GIS_REPORTS_VIEW",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROCUREMENT_SENSITIVE_VIEW",
            SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_SECURITY_REVIEW
        )
        UserRoleType.DEPARTMENT_MANAGER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_DEPARTMENT_VIEW",
            "MAINTENANCE_TECHNICIAN_ASSIGN",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "APPEAL_DECIDE",
            "ASSET_REGISTER_MANAGE",
            "ASSET_INSPECT",
            "ASSET_DAMAGE_REPORT",
            "GIS_REPORTS_VIEW",
            "FLEET_REGISTER_MANAGE",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_REGISTER_MANAGE",
            "INVENTORY_STOCK_REQUEST_APPROVE",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROJECT_REGISTER_MANAGE",
            "PROJECT_RISK_MONITOR",
            "PROJECT_FINANCE_MANAGE",
            "PROCUREMENT_SUPPLIER_MANAGE",
            "PROCUREMENT_SENSITIVE_VIEW",
            "PROCUREMENT_REQUEST_SUBMIT",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "COMPLIANCE_REGISTER_MANAGE",
            "COMPLIANCE_EVIDENCE_UPLOAD",
            "RISK_REGISTER_MANAGE",
            "CORRECTIVE_ACTION_GOVERNANCE",
            "PERFORMANCE_KPI_MANAGE",
            "WORKFORCE_SCHEDULE_MANAGE",
            "WORKFORCE_ATTENDANCE_RECORD",
            "FIELD_TASK_DISPATCH",
            "FIELD_WORK_SUPERVISE"
        )
        UserRoleType.FLEET_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_FLEET_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "FLEET_REGISTER_MANAGE",
            "FLEET_ASSIGNMENTS_MANAGE",
            "FLEET_MAINTENANCE_MANAGE",
            "FLEET_FUEL_MANAGE",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "INVENTORY_STOCK_REQUEST_SUBMIT",
            "PROCUREMENT_REQUEST_SUBMIT",
            "COMPLIANCE_EVIDENCE_UPLOAD"
        )
        UserRoleType.STORES_OFFICER -> setOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_STORES_VIEW",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "INVENTORY_VIEW",
            "INVENTORY_REGISTER_MANAGE",
            "INVENTORY_MOVEMENTS_MANAGE",
            "INVENTORY_STOCK_ISSUE",
            "INVENTORY_PROCUREMENT_PREP_VIEW",
            "PROCUREMENT_REQUEST_SUBMIT",
            "PROCUREMENT_GOODS_RECEIPT",
            "COMPLIANCE_EVIDENCE_UPLOAD"
        )
        UserRoleType.SYSTEM_ADMINISTRATOR -> setOf(
            "IDENTITY_SELF_VIEW",
            "IDENTITY_ADMIN_MANAGE",
            SystemAdminPermissionCodes.SYSTEM_SECURITY_CONFIG,
            SystemAdminPermissionCodes.DASHBOARD_SYSTEM_ADMIN_VIEW,
            "ORG_DEPARTMENT_MANAGE",
            "ORG_HIERARCHY_VIEW",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_CONFIG_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_SECURITY_REVIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_BACKUP_EXPORT
        )
    }

    fun hasPermission(
        actor: AuthenticatedUser?,
        permissionCode: String,
        persistedGrantedCodes: Set<String>? = null
    ): Boolean {
        if (actor == null || actor.accountStatus != AccountStatus.ACTIVE) return false
        val allowedByRoles = actor.roles
            .flatMap { defaultPermissionCodesForRole(it) }
            .toSet()
        if (!allowedByRoles.contains(permissionCode)) {
            return false
        }
        return persistedGrantedCodes?.contains(permissionCode) ?: true
    }

    fun canViewSystemAdminDashboard(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun canManageUsers(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun canManageRoles(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun canInitiatePasswordReset(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun canManageSystemConfiguration(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun canViewAuditAndSecurityLogs(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            (actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR) || actor.hasRole(UserRoleType.AUDITOR))

    fun canReviewSecurityEvents(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            (actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR) || actor.hasRole(UserRoleType.AUDITOR))

    fun canExportSystemBackup(actor: AuthenticatedUser?): Boolean =
        actor != null &&
            actor.accountStatus == AccountStatus.ACTIVE &&
            actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)

    fun validateRoleAssignment(
        actor: AuthenticatedUser?,
        targetUserId: Long,
        roleToAssign: UserRoleType
    ): String? {
        if (actor == null || actor.accountStatus != AccountStatus.ACTIVE) {
            return "An active authenticated administrator session is required."
        }
        if (!actor.hasRole(UserRoleType.SYSTEM_ADMINISTRATOR)) {
            return if (actor.userId == targetUserId) {
                "Security policy violation: users cannot grant themselves employee or privileged roles (${roleToAssign.displayName})."
            } else {
                "Access denied: only active System Administrators can assign or revoke municipal roles."
            }
        }
        if (actor.userId == targetUserId) {
            return "Separation of duties: administrators cannot self-assign additional roles (${roleToAssign.displayName}) to their own account."
        }
        return null
    }

    fun validateStatusChange(
        actor: AuthenticatedUser?,
        targetUserId: Long,
        newStatus: AccountStatus,
        reason: String
    ): String? {
        if (!canManageUsers(actor)) {
            return "Access denied: only active System Administrators may change account status."
        }
        if (actor?.userId == targetUserId && newStatus != AccountStatus.ACTIVE) {
            return "Cannot deactivate, suspend, or lock your own active System Administrator session."
        }
        if (reason.trim().length < 5) {
            return "Provide a clear audit reason of at least 5 characters."
        }
        return null
    }

    fun validateSettingUpdate(
        valueType: SystemSettingValueType,
        settingKey: String,
        newValue: String
    ): String? {
        val clean = newValue.trim()
        if (clean.isEmpty()) return "Setting value cannot be blank."
        return when (valueType) {
            SystemSettingValueType.BOOLEAN -> {
                if (clean != "true" && clean != "false") {
                    "Boolean setting must be 'true' or 'false'."
                } else null
            }
            SystemSettingValueType.INTEGER -> {
                val parsed = clean.toIntOrNull()
                    ?: return "Setting must be a valid whole number."
                when {
                    settingKey == "DOCUMENT_MAX_FILE_SIZE_MB" && parsed !in 1..50 ->
                        "Maximum document size must be between 1 MB and 50 MB."
                    settingKey == "AUTH_MAX_FAILED_ATTEMPTS" && parsed !in 3..10 ->
                        "Failed login threshold must be between 3 and 10 attempts."
                    settingKey == "AUTH_LOCKOUT_MINUTES" && parsed !in 1..120 ->
                        "Account lockout duration must be between 1 and 120 minutes."
                    parsed < 0 -> "Setting value cannot be negative."
                    else -> null
                }
            }
            SystemSettingValueType.CSV -> {
                val tokens = clean.split(',').map { it.trim().lowercase(Locale.US) }.filter { it.isNotEmpty() }
                if (tokens.isEmpty()) {
                    "Specify at least one comma-separated allowed value."
                } else if (tokens.any { !Regex("^[a-z0-9]{2,12}$").matches(it) }) {
                    "Comma-separated entries may only contain 2–12 letters or digits."
                } else null
            }
            SystemSettingValueType.TEXT -> {
                if (clean.length > 240) "Text setting cannot exceed 240 characters." else null
            }
        }
    }
}

data class RoleCountSummary(
    val role: UserRoleType,
    val userCount: Int
)

data class AuditLogSummary(
    val auditLogId: Long,
    val actorUserId: Long?,
    val actorName: String,
    val actorEmail: String,
    val actorRoleCode: String,
    val actionType: String,
    val actionLabel: String,
    val moduleCode: String,
    val recordReference: String,
    val targetUserId: Long?,
    val summary: String,
    val details: String,
    val isImmutableRecord: Boolean,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

data class SecurityEventSummary(
    val securityEventId: Long,
    val eventType: String,
    val eventLabel: String,
    val severity: SecuritySeverity,
    val actorUserId: Long?,
    val actorIdentifier: String,
    val actorRoleCode: String,
    val moduleCode: String,
    val recordReference: String,
    val description: String,
    val resolutionStatus: SecurityResolutionStatus,
    val reviewedByUserId: Long?,
    val reviewNotes: String?,
    val reviewedAtEpochMillis: Long?,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

data class UserRoleHistoryItem(
    val roleHistoryId: Long,
    val userId: Long,
    val roleCode: String,
    val roleDisplayName: String,
    val changeAction: String,
    val reason: String,
    val changedByName: String,
    val isDemonstrationData: Boolean,
    val changedAtEpochMillis: Long
)

data class AccountStatusHistoryItem(
    val statusHistoryId: Long,
    val userId: Long,
    val previousStatus: AccountStatus,
    val newStatus: AccountStatus,
    val previousIsActive: Boolean,
    val newIsActive: Boolean,
    val reason: String,
    val changedByName: String,
    val isDemonstrationData: Boolean,
    val changedAtEpochMillis: Long
)

data class AccountLifecycleEventItem(
    val historyId: Long,
    val eventType: String,
    val summary: String,
    val createdAtEpochMillis: Long
)

data class LoginAttemptItem(
    val attemptId: Long,
    val email: String,
    val wasSuccessful: Boolean,
    val failureReason: String?,
    val attemptedAtEpochMillis: Long
)

data class ManagedUserSummary(
    val userId: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val accountStatus: AccountStatus,
    val isActive: Boolean,
    val failedLoginAttempts: Int,
    val lockedUntilEpochMillis: Long?,
    val lastLoginAtEpochMillis: Long?,
    val roles: List<UserRoleType>,
    val primaryRole: UserRoleType,
    val createdAtEpochMillis: Long
)

data class ManagedUserDetail(
    val summary: ManagedUserSummary,
    val activeSessionsCount: Int,
    val departmentName: String?,
    val roleHistory: List<UserRoleHistoryItem>,
    val statusHistory: List<AccountStatusHistoryItem>,
    val accountHistory: List<AccountLifecycleEventItem>,
    val recentLoginAttempts: List<LoginAttemptItem>
)

data class RolePermissionMatrixItem(
    val role: UserRoleType,
    val permissionId: Long,
    val permissionCode: String,
    val permissionName: String,
    val moduleCode: String,
    val isGranted: Boolean
)

data class SystemSettingItem(
    val settingId: Long,
    val settingKey: String,
    val category: SystemSettingCategory,
    val label: String,
    val value: String,
    val valueType: SystemSettingValueType,
    val description: String,
    val isSensitive: Boolean,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class DepartmentConfigItem(
    val departmentId: Long,
    val departmentCode: String,
    val name: String,
    val description: String,
    val officeLocation: String,
    val contactEmail: String,
    val isActive: Boolean,
    val isDemonstrationData: Boolean
)

data class SystemAdminDashboardSummary(
    val totalUsers: Int,
    val activeUsers: Int,
    val inactiveOrDisabledUsers: Int,
    val suspendedUsers: Int,
    val lockedUsers: Int,
    val deactivatedUsers: Int,
    val activeSessionsCount: Int,
    val totalRolesCount: Int,
    val totalDepartmentsCount: Int,
    val activeDepartmentsCount: Int,
    val totalAuditLogsCount: Int,
    val openSecurityEventsCount: Int,
    val highOrCriticalEventsCount: Int,
    val roleCounts: List<RoleCountSummary>,
    val recentAuditLogs: List<AuditLogSummary>,
    val recentSecurityEvents: List<SecurityEventSummary>
)

data class SecurityControlCheck(
    val id: String,
    val category: String,
    val title: String,
    val status: SecurityControlStatus,
    val details: String
)

data class SecurityReviewSummary(
    val verifiedCount: Int,
    val limitationCount: Int,
    val attentionCount: Int,
    val checks: List<SecurityControlCheck>,
    val prototypeLimitationsNotice: String
)

data class SafeBackupExportResult(
    val suggestedFileName: String,
    val jsonContent: String,
    val excludedSensitiveFields: List<String>,
    val recordCounts: Map<String, Int>,
    val exportedAtEpochMillis: Long,
    val prototypeNotice: String
)

sealed class SystemAdminActionResult<out T> {
    data class Success<T>(val data: T, val message: String) : SystemAdminActionResult<T>()
    data class AccessDenied(val message: String) : SystemAdminActionResult<Nothing>()
    data class ValidationError(val message: String) : SystemAdminActionResult<Nothing>()
    data class NotFound(val message: String) : SystemAdminActionResult<Nothing>()
    data class Failure(val message: String) : SystemAdminActionResult<Nothing>()
}
