package com.municipal.msmp.domain.model

enum class ComplaintCategoryCode(
    val code: String,
    val displayName: String,
    val description: String,
    val defaultDepartmentCode: String,
    val displayOrder: Int
) {
    MUNICIPAL_SERVICE(
        code = "MUNICIPAL_SERVICE",
        displayName = "Municipal Service",
        description = "Complaints regarding water, electricity, refuse, roads, or civic service standards.",
        defaultDepartmentCode = "INFRASTRUCTURE",
        displayOrder = 1
    ),
    STAFF_CONDUCT(
        code = "STAFF_CONDUCT",
        displayName = "Staff Conduct",
        description = "Concerns about municipal employee professionalism, responsiveness, or ethics.",
        defaultDepartmentCode = "ADMINISTRATION",
        displayOrder = 2
    ),
    SERVICE_DELAY(
        code = "SERVICE_DELAY",
        displayName = "Service Delay",
        description = "Complaints regarding overdue service delivery, missed appointments, or turnaround delays.",
        defaultDepartmentCode = "ADMINISTRATION",
        displayOrder = 3
    ),
    UNRESOLVED_REQUEST(
        code = "UNRESOLVED_REQUEST",
        displayName = "Unresolved Request",
        description = "Escalation of a previously logged request or ticket that remains unresolved or closed prematurely.",
        defaultDepartmentCode = "INFRASTRUCTURE",
        displayOrder = 4
    ),
    BILLING_DISPUTE(
        code = "BILLING_DISPUTE",
        displayName = "Billing Dispute",
        description = "Disputes involving municipal invoices, facility fees, payment verification, or refund delays.",
        defaultDepartmentCode = "FINANCE",
        displayOrder = 5
    ),
    PUBLIC_FACILITY(
        code = "PUBLIC_FACILITY",
        displayName = "Public Facility",
        description = "Complaints about municipal halls, sports grounds, parks, or booking administration.",
        defaultDepartmentCode = "COMMUNITY_SERVICES",
        displayOrder = 6
    ),
    OTHER_MATTER(
        code = "OTHER_MATTER",
        displayName = "Other Matter",
        description = "Other governance, compliance, or municipal accountability complaints.",
        defaultDepartmentCode = "ADMINISTRATION",
        displayOrder = 7
    );

    companion object {
        fun fromCode(code: String): ComplaintCategoryCode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER_MATTER
    }
}

enum class ComplaintStatus(
    val code: String,
    val displayName: String,
    val isTerminal: Boolean = false,
    val isAppealEligible: Boolean = false
) {
    SUBMITTED("SUBMITTED", "Submitted"),
    ACKNOWLEDGED("ACKNOWLEDGED", "Acknowledged"),
    UNDER_REVIEW("UNDER_REVIEW", "Under Review"),
    INFORMATION_REQUIRED("INFORMATION_REQUIRED", "Information Required"),
    ESCALATED("ESCALATED", "Escalated"),
    RESOLVED("RESOLVED", "Resolved", isTerminal = false, isAppealEligible = true),
    REJECTED("REJECTED", "Rejected", isTerminal = false, isAppealEligible = true),
    CLOSED("CLOSED", "Closed", isTerminal = true, isAppealEligible = true);

    companion object {
        fun fromCode(code: String): ComplaintStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class AppealSourceModule(
    val code: String,
    val displayName: String
) {
    COMPLAINT("COMPLAINT", "Complaint Outcome"),
    MAINTENANCE_REQUEST("MAINTENANCE_REQUEST", "Maintenance Request Decision"),
    FACILITY_BOOKING("FACILITY_BOOKING", "Facility Booking Decision"),
    JOB_APPLICATION("JOB_APPLICATION", "Recruitment Application Decision"),
    FINANCE_PAYMENT("FINANCE_PAYMENT", "Payment Verification Decision"),
    INVOICE("INVOICE", "Invoice / Billing Decision");

    companion object {
        fun fromCode(code: String): AppealSourceModule =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: COMPLAINT
    }
}

enum class AppealStatus(
    val code: String,
    val displayName: String,
    val isTerminal: Boolean = false
) {
    SUBMITTED("SUBMITTED", "Submitted"),
    UNDER_REVIEW("UNDER_REVIEW", "Under Review"),
    ADDITIONAL_INFO_REQUESTED("ADDITIONAL_INFO_REQUESTED", "Additional Info Requested"),
    UPHELD("UPHELD", "Upheld (Appeal Granted)", isTerminal = false),
    DISMISSED("DISMISSED", "Dismissed", isTerminal = false),
    CLOSED("CLOSED", "Closed", isTerminal = true);

    companion object {
        fun fromCode(code: String): AppealStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class ParticipationType(
    val code: String,
    val displayName: String
) {
    CONSULTATION("CONSULTATION", "Public Consultation"),
    MEETING("MEETING", "Public Meeting"),
    SURVEY("SURVEY", "Community Survey"),
    FEEDBACK("FEEDBACK", "Service Feedback"),
    PROPOSAL("PROPOSAL", "Civic Proposal");

    companion object {
        fun fromCode(code: String): ParticipationType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CONSULTATION
    }
}

enum class ConsultationStatus(
    val code: String,
    val displayName: String
) {
    OPEN("OPEN", "Open for Responses"),
    SCHEDULED("SCHEDULED", "Upcoming / Scheduled"),
    CLOSED("CLOSED", "Closed"),
    OUTCOME_PUBLISHED("OUTCOME_PUBLISHED", "Outcome Published");

    companion object {
        fun fromCode(code: String): ConsultationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class ConsultationStance(
    val code: String,
    val displayName: String
) {
    SUPPORT("SUPPORT", "Support"),
    OPPOSE("OPPOSE", "Oppose"),
    CONDITIONAL_SUPPORT("CONDITIONAL_SUPPORT", "Conditional Support"),
    COMMENT("COMMENT", "Comment"),
    PROPOSAL_SUGGESTION("PROPOSAL_SUGGESTION", "Proposal / Suggestion");

    companion object {
        fun fromCode(code: String): ConsultationStance =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: COMMENT
    }
}

data class ComplaintCategoryItem(
    val categoryId: Long,
    val categoryCode: ComplaintCategoryCode,
    val displayName: String,
    val description: String,
    val defaultDepartmentCode: String?
)

data class ComplaintAttachmentItem(
    val attachmentId: Long,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val attachmentStage: String,
    val notes: String?,
    val uploadedAtEpochMillis: Long
)

data class ComplaintAssignmentItem(
    val assignmentId: Long,
    val departmentId: Long,
    val departmentName: String,
    val assignedOfficerUserId: Long?,
    val assignedOfficerName: String?,
    val assignedByUserId: Long,
    val assignedByName: String,
    val assignmentReason: String,
    val isCurrent: Boolean,
    val assignedAtEpochMillis: Long
)

data class ComplaintStatusHistoryItem(
    val statusHistoryId: Long,
    val previousStatus: ComplaintStatus?,
    val newStatus: ComplaintStatus,
    val changedByName: String,
    val reason: String,
    val isCitizenVisible: Boolean,
    val changedAtEpochMillis: Long
)

/**
 * Private internal investigation note — NEVER exposed to citizen views.
 */
data class ComplaintInvestigationItem(
    val investigationId: Long,
    val investigatorUserId: Long,
    val investigatorName: String,
    val findingSummary: String,
    val internalNotes: String,
    val evidenceReviewedSummary: String?,
    val recommendedAction: String?,
    val recordedAtEpochMillis: Long
)

data class ComplaintResolutionItem(
    val resolutionId: Long,
    val resolvedByName: String,
    val outcomeStatus: ComplaintStatus,
    val resolutionSummary: String,
    val reason: String,
    val correctiveAction: String?,
    val isAppealable: Boolean,
    val resolvedAtEpochMillis: Long
)

data class ComplaintSummary(
    val complaintId: Long,
    val complaintReference: String,
    val citizenUserId: Long,
    val citizenDisplayName: String,
    val category: ComplaintCategoryCode,
    val categoryDisplayName: String,
    val title: String,
    val relatedReference: String?,
    val locationDescription: String,
    val municipalWard: String?,
    val currentStatus: ComplaintStatus,
    val assignedDepartmentName: String?,
    val assignedOfficerName: String?,
    val isEscalated: Boolean,
    val isDemonstrationData: Boolean,
    val submittedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class ComplaintDetail(
    val summary: ComplaintSummary,
    val description: String,
    val relatedEntityType: String?,
    val relatedEntityId: Long?,
    val escalationReason: String?,
    val informationRequestPrompt: String?,
    val citizenReplyText: String?,
    val attachments: List<ComplaintAttachmentItem>,
    val assignments: List<ComplaintAssignmentItem>,
    val statusHistory: List<ComplaintStatusHistoryItem>,
    val investigations: List<ComplaintInvestigationItem>,
    val resolution: ComplaintResolutionItem?,
    val canViewInternalNotes: Boolean,
    val canManageComplaint: Boolean,
    val canReplyToInfoRequest: Boolean,
    val canAppeal: Boolean,
    val existingAppealId: Long?
)

data class EligibleAppealTarget(
    val sourceModule: AppealSourceModule,
    val sourceRecordId: Long,
    val sourceReference: String,
    val title: String,
    val originalDecision: String,
    val originalDecisionSummary: String,
    val decisionDateEpochMillis: Long,
    val hasActiveAppeal: Boolean,
    val existingAppealId: Long?
)

data class AppealEvidenceItem(
    val evidenceId: Long,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String?,
    val uploadedAtEpochMillis: Long
)

data class AppealDecisionItem(
    val decisionId: Long,
    val reviewerUserId: Long,
    val reviewerName: String,
    val previousStatus: AppealStatus?,
    val newStatus: AppealStatus,
    val decisionOutcome: String,
    val decisionReason: String,
    val remedialInstructions: String?,
    val decidedAtEpochMillis: Long
)

data class AppealSummary(
    val appealId: Long,
    val appealReference: String,
    val appellantUserId: Long,
    val appellantDisplayName: String,
    val sourceModule: AppealSourceModule,
    val sourceRecordId: Long,
    val sourceReference: String,
    val originalDecision: String,
    val currentStatus: AppealStatus,
    val assignedReviewerName: String?,
    val finalOutcome: String?,
    val isDemonstrationData: Boolean,
    val submittedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class AppealDetail(
    val summary: AppealSummary,
    val originalDecisionSummary: String,
    val appealReason: String,
    val requestedOutcome: String,
    val finalOutcomeReason: String?,
    val evidence: List<AppealEvidenceItem>,
    val decisions: List<AppealDecisionItem>,
    val canReviewAppeal: Boolean
)

data class PublicAnnouncementRecord(
    val announcementId: Long,
    val announcementCode: String,
    val title: String,
    val summary: String,
    val body: String,
    val category: String,
    val departmentName: String,
    val publishedDateLabel: String,
    val isActive: Boolean,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

/**
 * Privacy-safe public representation of a citizen response to a municipal consultation.
 * Intentionally omits respondent user IDs, full names, emails, phone numbers, and ID numbers.
 */
data class ConsultationResponsePublicView(
    val responseId: Long,
    val consultationId: Long,
    val stance: ConsultationStance,
    val subject: String,
    val responseText: String,
    val wardLabel: String?,
    val respondentLabel: String,
    val isOwnResponse: Boolean,
    val isDemonstrationData: Boolean,
    val submittedAtEpochMillis: Long
)

data class PublicConsultationDetail(
    val consultationId: Long,
    val consultationReference: String,
    val participationType: ParticipationType,
    val title: String,
    val summary: String,
    val fullDetails: String,
    val departmentName: String,
    val wardOrScope: String,
    val meetingScheduleLabel: String?,
    val status: ConsultationStatus,
    val allowCitizenResponses: Boolean,
    val isAcceptingResponses: Boolean,
    val opensAtEpochDay: Long,
    val closesAtEpochDay: Long,
    val responseCount: Int,
    val stanceBreakdown: Map<ConsultationStance, Int>,
    val responses: List<ConsultationResponsePublicView>,
    val isDemonstrationData: Boolean
)

data class LocalEvidenceDraft(
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String? = null
)

data class SubmitComplaintInput(
    val categoryCode: ComplaintCategoryCode,
    val title: String,
    val description: String,
    val relatedReference: String? = null,
    val relatedEntityType: String? = null,
    val relatedEntityId: Long? = null,
    val locationDescription: String,
    val municipalWard: String? = null,
    val attachments: List<LocalEvidenceDraft> = emptyList()
)

data class SubmitAppealInput(
    val sourceModule: AppealSourceModule,
    val sourceRecordId: Long,
    val appealReason: String,
    val requestedOutcome: String,
    val evidence: List<LocalEvidenceDraft> = emptyList()
)

data class SubmitConsultationResponseInput(
    val consultationId: Long,
    val stance: ConsultationStance,
    val subject: String,
    val responseText: String,
    val wardLabel: String? = null
)

data class CreateConsultationInput(
    val participationType: ParticipationType,
    val title: String,
    val summary: String,
    val fullDetails: String,
    val departmentName: String,
    val wardOrScope: String,
    val meetingScheduleLabel: String? = null,
    val opensAtEpochDay: Long,
    val closesAtEpochDay: Long,
    val allowCitizenResponses: Boolean = true
)

sealed class ComplaintActionResult {
    data class Success(val complaintId: Long, val message: String) : ComplaintActionResult()
    data class ValidationError(val message: String) : ComplaintActionResult()
    data class AccessDenied(val message: String) : ComplaintActionResult()
    data class NotFound(val message: String) : ComplaintActionResult()
}

sealed class AppealActionResult {
    data class Success(val appealId: Long, val message: String) : AppealActionResult()
    data class ValidationError(val message: String) : AppealActionResult()
    data class AccessDenied(val message: String) : AppealActionResult()
    data class NotFound(val message: String) : AppealActionResult()
}

sealed class ParticipationActionResult {
    data class Success(val recordId: Long, val message: String) : ParticipationActionResult()
    data class ValidationError(val message: String) : ParticipationActionResult()
    data class AccessDenied(val message: String) : ParticipationActionResult()
    data class NotFound(val message: String) : ParticipationActionResult()
}

/**
 * Business-logic RBAC, status transition, appeal eligibility, and privacy guardrails
 * for Batch 11 Complaints, Appeals, and Public Participation.
 */
object ComplaintAppealPolicy {

    val OFFICER_COMPLAINT_ROLES: Set<UserRoleType> = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.BOOKING_OFFICER,
        UserRoleType.HR_OFFICER
    )

    val INTERNAL_INVESTIGATION_VIEW_ROLES: Set<UserRoleType> =
        OFFICER_COMPLAINT_ROLES + setOf(UserRoleType.AUDITOR)

    val APPEAL_REVIEW_ROLES: Set<UserRoleType> = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.DEPARTMENT_MANAGER
    )

    val PUBLIC_PARTICIPATION_ADMIN_ROLES: Set<UserRoleType> = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.DEPARTMENT_MANAGER
    )

    fun canSubmitComplaints(user: AuthenticatedUser): Boolean =
        user.accountStatus == AccountStatus.ACTIVE

    fun canManageComplaints(user: AuthenticatedUser): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            user.roles.any { it in OFFICER_COMPLAINT_ROLES }

    fun canViewInternalInvestigations(user: AuthenticatedUser): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            user.roles.any { it in INTERNAL_INVESTIGATION_VIEW_ROLES }

    fun canViewComplaint(user: AuthenticatedUser, citizenUserId: Long): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            (user.userId == citizenUserId || canViewInternalInvestigations(user))

    fun canViewAppeal(user: AuthenticatedUser, appellantUserId: Long): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            (user.userId == appellantUserId ||
                user.roles.any { it in APPEAL_REVIEW_ROLES || it == UserRoleType.AUDITOR })

    fun canDecideAppeal(user: AuthenticatedUser, appellantUserId: Long): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            user.userId != appellantUserId &&
            user.roles.any { it in APPEAL_REVIEW_ROLES }

    fun canManagePublicParticipation(user: AuthenticatedUser): Boolean =
        user.accountStatus == AccountStatus.ACTIVE &&
            user.roles.any { it in PUBLIC_PARTICIPATION_ADMIN_ROLES }

    fun isComplaintAppealEligible(status: ComplaintStatus): Boolean = status.isAppealEligible

    fun isValidComplaintTransition(
        from: ComplaintStatus,
        to: ComplaintStatus
    ): Boolean {
        if (from == ComplaintStatus.CLOSED) return false
        return when (from) {
            ComplaintStatus.SUBMITTED -> to in setOf(
                ComplaintStatus.ACKNOWLEDGED,
                ComplaintStatus.UNDER_REVIEW,
                ComplaintStatus.INFORMATION_REQUIRED,
                ComplaintStatus.ESCALATED,
                ComplaintStatus.REJECTED
            )
            ComplaintStatus.ACKNOWLEDGED -> to in setOf(
                ComplaintStatus.UNDER_REVIEW,
                ComplaintStatus.INFORMATION_REQUIRED,
                ComplaintStatus.ESCALATED,
                ComplaintStatus.RESOLVED,
                ComplaintStatus.REJECTED
            )
            ComplaintStatus.UNDER_REVIEW -> to in setOf(
                ComplaintStatus.INFORMATION_REQUIRED,
                ComplaintStatus.ESCALATED,
                ComplaintStatus.RESOLVED,
                ComplaintStatus.REJECTED
            )
            ComplaintStatus.INFORMATION_REQUIRED -> to in setOf(
                ComplaintStatus.UNDER_REVIEW,
                ComplaintStatus.ESCALATED,
                ComplaintStatus.RESOLVED,
                ComplaintStatus.REJECTED
            )
            ComplaintStatus.ESCALATED -> to in setOf(
                ComplaintStatus.UNDER_REVIEW,
                ComplaintStatus.INFORMATION_REQUIRED,
                ComplaintStatus.RESOLVED,
                ComplaintStatus.REJECTED
            )
            ComplaintStatus.RESOLVED,
            ComplaintStatus.REJECTED -> to == ComplaintStatus.CLOSED
            ComplaintStatus.CLOSED -> false
        }
    }

    fun isValidAppealTransition(
        from: AppealStatus,
        to: AppealStatus
    ): Boolean {
        if (from == AppealStatus.CLOSED) return false
        return when (from) {
            AppealStatus.SUBMITTED -> to in setOf(
                AppealStatus.UNDER_REVIEW,
                AppealStatus.ADDITIONAL_INFO_REQUESTED,
                AppealStatus.UPHELD,
                AppealStatus.DISMISSED
            )
            AppealStatus.UNDER_REVIEW -> to in setOf(
                AppealStatus.ADDITIONAL_INFO_REQUESTED,
                AppealStatus.UPHELD,
                AppealStatus.DISMISSED
            )
            AppealStatus.ADDITIONAL_INFO_REQUESTED -> to in setOf(
                AppealStatus.UNDER_REVIEW,
                AppealStatus.UPHELD,
                AppealStatus.DISMISSED
            )
            AppealStatus.UPHELD,
            AppealStatus.DISMISSED -> to == AppealStatus.CLOSED
            AppealStatus.CLOSED -> false
        }
    }

    fun isConsultationAcceptingResponses(
        status: ConsultationStatus,
        allowCitizenResponses: Boolean,
        todayEpochDay: Long,
        opensAtEpochDay: Long,
        closesAtEpochDay: Long
    ): Boolean =
        status == ConsultationStatus.OPEN &&
            allowCitizenResponses &&
            todayEpochDay in opensAtEpochDay..closesAtEpochDay

    fun sanitizeConsultationResponseLabel(isOwnResponse: Boolean): String =
        if (isOwnResponse) "Your Submission" else "Verified Resident"
}
