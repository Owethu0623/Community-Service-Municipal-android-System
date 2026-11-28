package com.municipal.msmp.domain.model

import java.util.Locale

enum class NotificationCategory(
    val code: String,
    val displayName: String,
    val description: String
) {
    MAINTENANCE(
        code = "MAINTENANCE",
        displayName = "Maintenance",
        description = "Service request submissions, status updates, and resolution notices."
    ),
    ASSIGNMENTS(
        code = "ASSIGNMENTS",
        displayName = "Assignments",
        description = "Field technician dispatches, reassignments, and workload notices."
    ),
    VERIFICATION(
        code = "VERIFICATION",
        displayName = "Verification",
        description = "Supervisor work verification, rework requests, and payment proof reviews."
    ),
    BOOKINGS(
        code = "BOOKINGS",
        displayName = "Bookings",
        description = "Facility reservation assessments, holds, cancellations, and confirmations."
    ),
    INVOICES(
        code = "INVOICES",
        displayName = "Invoices",
        description = "Issued municipal invoices, due date reminders, and cancellations."
    ),
    PAYMENTS(
        code = "PAYMENTS",
        displayName = "Payments",
        description = "Recorded payments, verification outcomes, and refund updates."
    ),
    RECRUITMENT(
        code = "RECRUITMENT",
        displayName = "Recruitment",
        description = "Municipal job applications, shortlisting, interviews, and hiring decisions."
    ),
    COMPLAINTS(
        code = "COMPLAINTS",
        displayName = "Complaints",
        description = "Citizen complaints, escalations, and administrative appeal notices."
    ),
    PROCUREMENT(
        code = "PROCUREMENT",
        displayName = "Procurement",
        description = "Tender milestones, purchase order approvals, and supplier compliance."
    ),
    PROJECTS(
        code = "PROJECTS",
        displayName = "Projects",
        description = "Municipal capital project milestones and ward infrastructure notices."
    ),
    COMPLIANCE(
        code = "COMPLIANCE",
        displayName = "Compliance",
        description = "Statutory compliance alerts, risk flags, and audit governance notices."
    );

    companion object {
        fun fromCode(code: String): NotificationCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MAINTENANCE
    }
}

enum class NotificationPriority(val code: String, val displayName: String) {
    NORMAL("NORMAL", "Normal"),
    IMPORTANT("IMPORTANT", "Important"),
    URGENT("URGENT", "Urgent");

    companion object {
        fun fromCode(code: String): NotificationPriority =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NORMAL
    }
}

data class UserNotificationDetail(
    val notificationId: Long,
    val recipientUserId: Long,
    val category: NotificationCategory,
    val title: String,
    val message: String,
    val priority: NotificationPriority,
    val isRead: Boolean,
    val readAtEpochMillis: Long?,
    val isArchived: Boolean,
    val relatedEntityType: String?,
    val relatedEntityId: Long?,
    val actionLabel: String?,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

data class NotificationPreferenceItem(
    val category: NotificationCategory,
    val inAppEnabled: Boolean,
    val digestSummaryEnabled: Boolean,
    val urgentOnly: Boolean,
    val updatedAtEpochMillis: Long
)

data class PublishNotificationInput(
    val recipientUserId: Long,
    val category: NotificationCategory,
    val title: String,
    val message: String,
    val priority: NotificationPriority = NotificationPriority.NORMAL,
    val relatedEntityType: String? = null,
    val relatedEntityId: Long? = null,
    val actionLabel: String? = null,
    val isDemonstrationData: Boolean = false,
    val bypassUserPreference: Boolean = false
)

sealed class NotificationActionResult {
    data class Success(val message: String, val notificationId: Long? = null) : NotificationActionResult()
    data class AccessDenied(val message: String) : NotificationActionResult()
    data class NotFound(val message: String) : NotificationActionResult()
    data class ValidationError(val message: String) : NotificationActionResult()
}

enum class DocumentCategoryCode(
    val code: String,
    val displayName: String,
    val description: String,
    val defaultConfidentiality: DocumentConfidentialityLevel,
    val allowedStaffRoles: Set<UserRoleType>,
    val citizenUploadAllowed: Boolean,
    val displayOrder: Int
) {
    IDENTITY(
        code = "IDENTITY",
        displayName = "Identity",
        description = "National IDs, proof of residence, and verified applicant identity documents.",
        defaultConfidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
        allowedStaffRoles = setOf(UserRoleType.HR_OFFICER),
        citizenUploadAllowed = true,
        displayOrder = 1
    ),
    RECRUITMENT(
        code = "RECRUITMENT",
        displayName = "Recruitment",
        description = "CVs, academic qualifications, interview packs, and appointment records.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(UserRoleType.HR_OFFICER),
        citizenUploadAllowed = true,
        displayOrder = 2
    ),
    CONTRACTS(
        code = "CONTRACTS",
        displayName = "Contracts",
        description = "Municipal service agreements, SLAs, leases, and employment contracts.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.ADMINISTRATOR,
            UserRoleType.FINANCE_OFFICER,
            UserRoleType.PROCUREMENT_OFFICER,
            UserRoleType.DEPARTMENT_MANAGER,
            UserRoleType.COMPLIANCE_OFFICER,
            UserRoleType.AUDITOR
        ),
        citizenUploadAllowed = false,
        displayOrder = 3
    ),
    INVOICES(
        code = "INVOICES",
        displayName = "Invoices",
        description = "Municipal billing statements, tax invoices, and credit/debit adjustments.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(UserRoleType.FINANCE_OFFICER, UserRoleType.AUDITOR),
        citizenUploadAllowed = true,
        displayOrder = 4
    ),
    PAYMENT_EVIDENCE(
        code = "PAYMENT_EVIDENCE",
        displayName = "Payment Evidence",
        description = "Bank EFT confirmations, counter deposit slips, and verified payment receipts.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(UserRoleType.FINANCE_OFFICER, UserRoleType.AUDITOR),
        citizenUploadAllowed = true,
        displayOrder = 5
    ),
    MAINTENANCE(
        code = "MAINTENANCE",
        displayName = "Maintenance",
        description = "Field inspection photos, job completion sign-offs, and repair reports.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.ADMINISTRATOR,
            UserRoleType.SUPERVISOR,
            UserRoleType.TECHNICIAN,
            UserRoleType.DEPARTMENT_MANAGER
        ),
        citizenUploadAllowed = true,
        displayOrder = 6
    ),
    BOOKINGS(
        code = "BOOKINGS",
        displayName = "Bookings",
        description = "Community venue permits, event safety plans, and indemnity forms.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.BOOKING_OFFICER,
            UserRoleType.ADMINISTRATOR,
            UserRoleType.FINANCE_OFFICER
        ),
        citizenUploadAllowed = true,
        displayOrder = 7
    ),
    PROCUREMENT(
        code = "PROCUREMENT",
        displayName = "Procurement",
        description = "Tender specifications, bid evaluations, and vendor clearance certificates.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.PROCUREMENT_OFFICER,
            UserRoleType.FINANCE_OFFICER,
            UserRoleType.COMPLIANCE_OFFICER,
            UserRoleType.AUDITOR
        ),
        citizenUploadAllowed = false,
        displayOrder = 8
    ),
    COMPLIANCE(
        code = "COMPLIANCE",
        displayName = "Compliance",
        description = "Statutory returns, risk registers, safety audits, and regulatory filings.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.COMPLIANCE_OFFICER,
            UserRoleType.AUDITOR,
            UserRoleType.ADMINISTRATOR,
            UserRoleType.DEPARTMENT_MANAGER
        ),
        citizenUploadAllowed = false,
        displayOrder = 9
    ),
    PROJECTS(
        code = "PROJECTS",
        displayName = "Projects",
        description = "Capital works drawings, ward project charters, and milestone certificates.",
        defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
        allowedStaffRoles = setOf(
            UserRoleType.PROJECT_MANAGER,
            UserRoleType.DEPARTMENT_MANAGER,
            UserRoleType.ADMINISTRATOR,
            UserRoleType.FINANCE_OFFICER
        ),
        citizenUploadAllowed = false,
        displayOrder = 10
    );

    companion object {
        fun fromCode(code: String): DocumentCategoryCode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: IDENTITY
    }
}

enum class DocumentConfidentialityLevel(
    val code: String,
    val displayName: String,
    val description: String
) {
    CONFIDENTIAL_OWNER_ONLY(
        code = "CONFIDENTIAL_OWNER_ONLY",
        displayName = "Confidential (Owner & Explicit Grants)",
        description = "Strictly visible only to the document owner and explicitly authorized users/roles."
    ),
    ROLE_RESTRICTED(
        code = "ROLE_RESTRICTED",
        displayName = "Role Restricted",
        description = "Visible to the document owner, explicit grantees, and designated staff roles for this category."
    ),
    INTERNAL_STAFF(
        code = "INTERNAL_STAFF",
        displayName = "Internal Municipal Staff",
        description = "Visible to authenticated municipal employees; hidden from citizens and candidates."
    ),
    PUBLIC_MUNICIPAL(
        code = "PUBLIC_MUNICIPAL",
        displayName = "Public Municipal Notice",
        description = "Accessible to all authenticated MSMP users."
    );

    companion object {
        fun fromCode(code: String): DocumentConfidentialityLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CONFIDENTIAL_OWNER_ONLY
    }
}

enum class DocumentAccessLevel(val code: String, val displayName: String) {
    VIEW("VIEW", "View & Download"),
    UPLOAD_VERSION("UPLOAD_VERSION", "View & Upload New Version"),
    MANAGE_ACCESS("MANAGE_ACCESS", "Full Access & Sharing Control");

    companion object {
        fun fromCode(code: String): DocumentAccessLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: VIEW
    }
}

data class DocumentCategorySummary(
    val categoryId: Long,
    val categoryCode: DocumentCategoryCode,
    val displayName: String,
    val description: String,
    val defaultConfidentiality: DocumentConfidentialityLevel,
    val allowedRoles: Set<UserRoleType>,
    val citizenUploadAllowed: Boolean
)

data class DocumentVersionSummary(
    val versionId: Long,
    val versionNumber: Int,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val uploadedByUserId: Long,
    val changeNotes: String?,
    val uploadedAtEpochMillis: Long
)

data class DocumentAccessGrantSummary(
    val accessId: Long,
    val documentId: Long,
    val granteeUserId: Long?,
    val granteeRole: UserRoleType?,
    val accessLevel: DocumentAccessLevel,
    val grantedByUserId: Long,
    val notes: String?,
    val isActive: Boolean,
    val grantedAtEpochMillis: Long
)

data class ManagedDocumentDetail(
    val documentId: Long,
    val documentReference: String,
    val ownerUserId: Long,
    val ownerDisplayName: String,
    val category: DocumentCategoryCode,
    val categoryDisplayName: String,
    val title: String,
    val description: String,
    val confidentiality: DocumentConfidentialityLevel,
    val linkedEntityType: String?,
    val linkedEntityId: Long?,
    val currentVersionNumber: Int,
    val latestVersion: DocumentVersionSummary?,
    val versions: List<DocumentVersionSummary>,
    val activeAccessGrants: List<DocumentAccessGrantSummary>,
    val isArchived: Boolean,
    val isDemonstrationData: Boolean,
    val canCurrentUserUploadVersion: Boolean,
    val canCurrentUserManageAccess: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class LinkedModuleAttachmentItem(
    val sourceModule: String,
    val sourceRecordId: Long,
    val sourceReference: String,
    val ownerUserId: Long,
    val category: DocumentCategoryCode,
    val documentLabel: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val uploadedByUserId: Long,
    val uploadedAtEpochMillis: Long
)

data class UploadDocumentInput(
    val categoryCode: DocumentCategoryCode,
    val title: String,
    val description: String,
    val confidentiality: DocumentConfidentialityLevel,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val changeNotes: String? = null,
    val linkedEntityType: String? = null,
    val linkedEntityId: Long? = null
)

data class UploadDocumentVersionInput(
    val documentId: Long,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val changeNotes: String? = null
)

data class GrantDocumentAccessInput(
    val documentId: Long,
    val granteeUserEmailOrNull: String? = null,
    val granteeUserIdOrNull: Long? = null,
    val granteeRole: UserRoleType? = null,
    val accessLevel: DocumentAccessLevel = DocumentAccessLevel.VIEW,
    val notes: String? = null
)

sealed class DocumentActionResult {
    data class Success(val message: String, val documentId: Long? = null) : DocumentActionResult()
    data class AccessDenied(val message: String) : DocumentActionResult()
    data class NotFound(val message: String) : DocumentActionResult()
    data class ValidationError(val message: String) : DocumentActionResult()
}

/**
 * Pure business-logic security policy for Document Centre access control and validation.
 * Enforced inside repository methods regardless of UI state.
 */
object DocumentAccessPolicy {

    fun parseRoleCsv(csv: String): Set<UserRoleType> =
        csv.split(',')
            .mapNotNull { token -> UserRoleType.fromCode(token.trim()) }
            .toSet()

    fun hasExplicitGrant(
        userId: Long,
        userRoles: Set<UserRoleType>,
        activeGrants: List<DocumentAccessGrantSummary>
    ): Boolean {
        val roleCodes = userRoles.map { it.roleCode }.toSet()
        return activeGrants.any { grant ->
            grant.isActive && (
                (grant.granteeUserId != null && grant.granteeUserId == userId) ||
                    (grant.granteeRole != null && roleCodes.contains(grant.granteeRole.roleCode))
                )
        }
    }

    fun canViewDocument(
        actingUser: AuthenticatedUser,
        ownerUserId: Long,
        confidentiality: DocumentConfidentialityLevel,
        categoryAllowedRoles: Set<UserRoleType>,
        activeGrants: List<DocumentAccessGrantSummary>
    ): Boolean {
        if (actingUser.userId == ownerUserId) return true
        val userRoles = actingUser.roles.toSet()
        if (hasExplicitGrant(actingUser.userId, userRoles, activeGrants)) return true

        return when (confidentiality) {
            DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY -> false
            DocumentConfidentialityLevel.ROLE_RESTRICTED ->
                userRoles.any { categoryAllowedRoles.contains(it) }
            DocumentConfidentialityLevel.INTERNAL_STAFF ->
                userRoles.any { it.isEmployeeRole }
            DocumentConfidentialityLevel.PUBLIC_MUNICIPAL -> true
        }
    }

    fun canUploadNewVersion(
        actingUser: AuthenticatedUser,
        ownerUserId: Long,
        activeGrants: List<DocumentAccessGrantSummary>
    ): Boolean {
        if (actingUser.userId == ownerUserId) return true
        val userRoles = actingUser.roles.toSet()
        return activeGrants.any { grant ->
            grant.isActive &&
                (grant.accessLevel == DocumentAccessLevel.UPLOAD_VERSION ||
                    grant.accessLevel == DocumentAccessLevel.MANAGE_ACCESS) &&
                (
                    (grant.granteeUserId != null && grant.granteeUserId == actingUser.userId) ||
                        (grant.granteeRole != null && userRoles.contains(grant.granteeRole))
                    )
        }
    }

    fun canManageAccess(
        actingUser: AuthenticatedUser,
        ownerUserId: Long,
        activeGrants: List<DocumentAccessGrantSummary>
    ): Boolean {
        if (actingUser.userId == ownerUserId) return true
        val userRoles = actingUser.roles.toSet()
        return activeGrants.any { grant ->
            grant.isActive &&
                grant.accessLevel == DocumentAccessLevel.MANAGE_ACCESS &&
                (
                    (grant.granteeUserId != null && grant.granteeUserId == actingUser.userId) ||
                        (grant.granteeRole != null && userRoles.contains(grant.granteeRole))
                    )
        }
    }

    fun validateUploadPermission(
        actingUser: AuthenticatedUser,
        category: DocumentCategorySummary,
        requestedConfidentiality: DocumentConfidentialityLevel
    ): String? {
        val isStaff = actingUser.roles.any { it.isEmployeeRole }
        if (!isStaff) {
            if (!category.citizenUploadAllowed) {
                return "Category \"${category.displayName}\" is restricted to authorized municipal staff."
            }
            if (requestedConfidentiality == DocumentConfidentialityLevel.INTERNAL_STAFF ||
                requestedConfidentiality == DocumentConfidentialityLevel.PUBLIC_MUNICIPAL
            ) {
                return "Citizens and candidates may upload only Owner Confidential or Role Restricted documents."
            }
        }
        return null
    }

    fun canViewLinkedModuleAttachment(
        actingUser: AuthenticatedUser,
        ownerUserId: Long,
        category: DocumentCategoryCode
    ): Boolean {
        if (actingUser.userId == ownerUserId) return true
        val userRoles = actingUser.roles.toSet()
        return when (category) {
            DocumentCategoryCode.RECRUITMENT ->
                userRoles.contains(UserRoleType.HR_OFFICER)
            DocumentCategoryCode.PAYMENT_EVIDENCE,
            DocumentCategoryCode.INVOICES ->
                userRoles.contains(UserRoleType.FINANCE_OFFICER) ||
                    userRoles.contains(UserRoleType.AUDITOR)
            DocumentCategoryCode.BOOKINGS ->
                userRoles.contains(UserRoleType.BOOKING_OFFICER) ||
                    userRoles.contains(UserRoleType.ADMINISTRATOR)
            DocumentCategoryCode.MAINTENANCE ->
                userRoles.any {
                    it == UserRoleType.ADMINISTRATOR ||
                        it == UserRoleType.SUPERVISOR ||
                        it == UserRoleType.TECHNICIAN ||
                        it == UserRoleType.DEPARTMENT_MANAGER
                }
            else -> userRoles.any { category.allowedStaffRoles.contains(it) }
        }
    }
}

fun formatFileSizeReadable(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}
