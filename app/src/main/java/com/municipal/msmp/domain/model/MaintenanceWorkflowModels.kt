package com.municipal.msmp.domain.model

/**
 * Administrative intake review decisions (Batch 5).
 */
enum class ReviewDecision(val code: String, val displayName: String) {
    APPROVE("APPROVE", "Approve Request"),
    REJECT("REJECT", "Reject Request"),
    REQUEST_INFO("REQUEST_INFO", "Request Additional Information"),
    MARK_DUPLICATE("MARK_DUPLICATE", "Link as Duplicate");

    companion object {
        fun fromCode(code: String): ReviewDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVE
    }
}

enum class WorkNoteCategory(val code: String, val displayName: String) {
    WORK_PERFORMED("WORK_PERFORMED", "Work Performed"),
    PROBLEM_ENCOUNTERED("PROBLEM_ENCOUNTERED", "Problem Encountered"),
    TECHNICAL_OBSERVATION("TECHNICAL_OBSERVATION", "Technical Observation"),
    ADDITIONAL_REQUIREMENT("ADDITIONAL_REQUIREMENT", "Additional Requirement"),
    HOLD_REASON("HOLD_REASON", "Hold Reason");

    companion object {
        fun fromCode(code: String): WorkNoteCategory =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: WORK_PERFORMED
    }
}

enum class EvidenceType(val code: String, val displayName: String) {
    BEFORE_WORK("BEFORE_WORK", "Before Work"),
    DURING_WORK("DURING_WORK", "During Work"),
    AFTER_WORK("AFTER_WORK", "After Work");

    companion object {
        fun fromCode(code: String): EvidenceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DURING_WORK
    }
}

enum class HoldReason(val code: String, val displayName: String) {
    AWAITING_PARTS("AWAITING_PARTS", "Awaiting Parts / Materials"),
    ACCESS_RESTRICTED("ACCESS_RESTRICTED", "Site Access Restricted"),
    SAFETY_HAZARD("SAFETY_HAZARD", "Safety Hazard / Isolation Needed"),
    WEATHER_DELAY("WEATHER_DELAY", "Severe Weather Delay"),
    REQUIRES_SPECIALIST("REQUIRES_SPECIALIST", "Specialist Support Needed"),
    OTHER("OTHER", "Other Operational Hold");

    companion object {
        fun fromCode(code: String): HoldReason =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class ReassignmentReason(val code: String, val displayName: String) {
    MISSING_EQUIPMENT("MISSING_EQUIPMENT", "Specialized Equipment Required"),
    WORKLOAD_CONFLICT("WORKLOAD_CONFLICT", "Workload / Emergency Conflict"),
    WRONG_SPECIALIZATION("WRONG_SPECIALIZATION", "Trade / Category Mismatch"),
    ACCESS_OR_SAFETY_ESCALATION("ACCESS_OR_SAFETY_ESCALATION", "Safety / Crew Size Escalation"),
    OTHER("OTHER", "Other Operational Reason");

    companion object {
        fun fromCode(code: String): ReassignmentReason =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class VerificationDecision(val code: String, val displayName: String) {
    APPROVE_COMPLETION("APPROVE_COMPLETION", "Approve & Mark Completed"),
    RETURN_FOR_REWORK("RETURN_FOR_REWORK", "Return for Rework");

    companion object {
        fun fromCode(code: String): VerificationDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVE_COMPLETION
    }
}

enum class AdminRequestFilter(val label: String) {
    ALL("All"),
    NEWLY_SUBMITTED("Newly Submitted"),
    AWAITING_REVIEW("Awaiting Review"),
    APPROVED("Approved"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    ON_HOLD("On Hold"),
    AWAITING_VERIFICATION("Awaiting Verification"),
    COMPLETED("Completed"),
    OVERDUE("Overdue"),
    REJECTED_OR_CANCELLED("Rejected / Cancelled")
}

enum class TechnicianJobFilter(val label: String) {
    ALL("All Jobs"),
    NEW_ASSIGNMENTS("New assignments"),
    ACKNOWLEDGED_JOBS("Acknowledged jobs"),
    IN_PROGRESS_JOBS("In-progress jobs"),
    ON_HOLD_JOBS("On-hold jobs"),
    COMPLETED_JOBS("Completed jobs")
}

enum class EmployeeEmploymentStatus(val code: String, val displayName: String) {
    ACTIVE("ACTIVE", "Active"),
    ON_LEAVE("ON_LEAVE", "On Leave"),
    SUSPENDED("SUSPENDED", "Suspended"),
    SECONDED("SECONDED", "Seconded"),
    INACTIVE("INACTIVE", "Inactive"),
    TERMINATED("TERMINATED", "Terminated");

    companion object {
        fun fromCode(code: String): EmployeeEmploymentStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: INACTIVE
    }
}

data class AdminMaintenanceDashboardStats(
    val totalRequests: Int = 0,
    val newlySubmitted: Int = 0,
    val awaitingReview: Int = 0,
    val approved: Int = 0,
    val assigned: Int = 0,
    val inProgress: Int = 0,
    val onHold: Int = 0,
    val awaitingVerification: Int = 0,
    val completed: Int = 0,
    val overdue: Int = 0
)

data class TechnicianDashboardStats(
    val totalAssigned: Int = 0,
    val newAssignments: Int = 0,
    val awaitingAcknowledgement: Int = 0,
    val inProgress: Int = 0,
    val onHold: Int = 0,
    val awaitingCompletionSubmission: Int = 0,
    val recentlyCompleted: Int = 0
)

data class SupervisorDashboardStats(
    val totalRequests: Int = 0,
    val awaitingReview: Int = 0,
    val activeTechnicianAssignments: Int = 0,
    val workInProgress: Int = 0,
    val jobsOnHold: Int = 0,
    val completionSubmissionsAwaitingVerification: Int = 0,
    val returnedForRework: Int = 0,
    val pendingReassignmentRequests: Int = 0
)

data class DepartmentSummary(
    val departmentId: Long,
    val departmentCode: String,
    val name: String,
    val description: String,
    val isActive: Boolean
)

data class EmployeeSkillSummary(
    val employeeSkillId: Long,
    val skillCode: String,
    val skillName: String,
    val categoryId: Long?,
    val proficiencyLevel: String
)

data class TechnicianProfileSummary(
    val userId: Long,
    val employeeProfileId: Long,
    val employeeNumber: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val departmentId: Long?,
    val departmentName: String?,
    val jobTitle: String,
    val employmentStatus: EmployeeEmploymentStatus,
    val isActiveAccount: Boolean,
    val isFieldAvailable: Boolean,
    val skills: List<EmployeeSkillSummary>,
    val activeWorkloadCount: Int
) {
    val isEligibleForAssignment: Boolean
        get() = isActiveAccount && employmentStatus == EmployeeEmploymentStatus.ACTIVE

    fun matchesCategory(categoryId: Long): Boolean =
        skills.any { it.categoryId == categoryId }
}

data class RequestReviewRecord(
    val reviewId: Long,
    val maintenanceRequestId: Long,
    val reviewedByUserId: Long,
    val reviewedByName: String,
    val decision: ReviewDecision,
    val citizenFacingExplanation: String?,
    val internalNotes: String?,
    val duplicateOfRequestId: Long?,
    val reviewedAtEpochMillis: Long
)

data class RequestAssignmentRecord(
    val assignmentId: Long,
    val maintenanceRequestId: Long,
    val departmentId: Long?,
    val departmentName: String?,
    val technicianUserId: Long,
    val technicianName: String,
    val technicianEmployeeNumber: String?,
    val assignedByUserId: Long,
    val assignedByName: String,
    val assignmentStatus: String,
    val assignmentNotes: String?,
    val isActiveAssignment: Boolean,
    val assignedAtEpochMillis: Long,
    val acknowledgedAtEpochMillis: Long?,
    val startedAtEpochMillis: Long?,
    val completedSubmittedAtEpochMillis: Long?,
    val endedAtEpochMillis: Long?
)

data class RequestPriorityHistoryItem(
    val priorityHistoryId: Long,
    val previousPriority: MaintenancePriority?,
    val newPriority: MaintenancePriority,
    val changedByUserId: Long,
    val changedByName: String,
    val changeReason: String,
    val changedAtEpochMillis: Long
)

data class MaintenanceUpdateRecord(
    val updateId: Long,
    val assignmentId: Long,
    val updatedByUserId: Long,
    val updatedByName: String,
    val progressDescription: String,
    val workStatus: MaintenanceRequestStatus,
    val percentageCompleted: Int,
    val isCitizenVisible: Boolean,
    val createdAtEpochMillis: Long
)

data class MaintenanceWorkNoteRecord(
    val workNoteId: Long,
    val assignmentId: Long,
    val authorUserId: Long,
    val authorName: String,
    val noteCategory: WorkNoteCategory,
    val noteText: String,
    val createdAtEpochMillis: Long
)

data class MaintenanceMaterialRecord(
    val materialUsageId: Long,
    val assignmentId: Long,
    val recordedByUserId: Long,
    val recordedByName: String,
    val materialDescription: String,
    val quantity: Double,
    val unitOfMeasurement: String,
    val notes: String?,
    val inventoryItemCode: String?,
    val recordedAtEpochMillis: Long
)

data class MaintenanceEvidenceRecord(
    val evidenceId: Long,
    val assignmentId: Long?,
    val uploadedByUserId: Long,
    val uploadedByName: String,
    val evidenceType: EvidenceType,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val isCitizenExposed: Boolean,
    val uploadedAtEpochMillis: Long
)

data class CompletionChecklistItem(
    val checklistItemId: Long,
    val itemCode: String,
    val title: String,
    val description: String,
    val isMandatory: Boolean,
    val displayOrder: Int
)

data class ChecklistResponseRecord(
    val responseId: Long,
    val assignmentId: Long,
    val checklistItemId: Long,
    val checklistTitle: String,
    val submissionRound: Int,
    val isChecked: Boolean,
    val remarks: String?,
    val respondedByUserId: Long,
    val respondedAtEpochMillis: Long
)

data class CompletionVerificationRecord(
    val verificationId: Long,
    val assignmentId: Long,
    val submittedByUserId: Long,
    val submittedByName: String,
    val workCompletedDescription: String,
    val workCompletionDateEpochMillis: Long,
    val outstandingIssues: String?,
    val technicianComments: String?,
    val submittedAtEpochMillis: Long,
    val submissionRound: Int,
    val verificationStatus: String,
    val verifiedByUserId: Long?,
    val verifiedByName: String?,
    val verificationComments: String?,
    val verifiedAtEpochMillis: Long?
)

data class ReassignmentRequestRecord(
    val reassignmentRequestId: Long,
    val assignmentId: Long,
    val requestedByUserId: Long,
    val requestedByName: String,
    val reasonCategory: ReassignmentReason,
    val explanation: String,
    val requestStatus: String,
    val reviewedByUserId: Long?,
    val reviewedByName: String?,
    val reviewNotes: String?,
    val requestedAtEpochMillis: Long,
    val reviewedAtEpochMillis: Long?
)

data class OperationalNotificationRecord(
    val notificationId: Long,
    val recipientUserId: Long,
    val maintenanceRequestId: Long?,
    val title: String,
    val message: String,
    val notificationType: String,
    val isRead: Boolean,
    val createdAtEpochMillis: Long
)

data class OperationalMaintenanceRequestDetail(
    val requestId: Long,
    val requestReference: String,
    val citizenUserId: Long,
    val citizenFullName: String,
    val citizenEmail: String,
    val citizenPhoneNumber: String,
    val category: MaintenanceCategory,
    val title: String,
    val description: String,
    val status: MaintenanceRequestStatus,
    val priority: MaintenancePriority?,
    val assignedDepartmentId: Long?,
    val assignedDepartmentName: String?,
    val assignedTechnicianUserId: Long?,
    val assignedTechnicianPublicLabel: String?,
    val slaDeadlineEpochMillis: Long?,
    val duplicateOfRequestId: Long?,
    val location: RequestLocation,
    val citizenAttachments: List<MaintenanceAttachment>,
    val statusHistory: List<RequestStatusHistoryItem>,
    val priorityHistory: List<RequestPriorityHistoryItem>,
    val comments: List<MaintenanceRequestComment>,
    val reviews: List<RequestReviewRecord>,
    val assignments: List<RequestAssignmentRecord>,
    val updates: List<MaintenanceUpdateRecord>,
    val workNotes: List<MaintenanceWorkNoteRecord>,
    val materials: List<MaintenanceMaterialRecord>,
    val evidence: List<MaintenanceEvidenceRecord>,
    val checklistResponses: List<ChecklistResponseRecord>,
    val verifications: List<CompletionVerificationRecord>,
    val reassignmentRequests: List<ReassignmentRequestRecord>,
    val submittedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val closedAtEpochMillis: Long?
) {
    val activeAssignment: RequestAssignmentRecord?
        get() = assignments.firstOrNull { it.isActiveAssignment }

    val latestVerification: CompletionVerificationRecord?
        get() = verifications.maxWithOrNull(compareBy({ it.submissionRound }, { it.verificationId }))

    val hasPendingReassignmentRequest: Boolean
        get() = reassignmentRequests.any { it.requestStatus.equals("PENDING", ignoreCase = true) }

    fun isOverdue(nowEpochMillis: Long = System.currentTimeMillis()): Boolean {
        val deadline = slaDeadlineEpochMillis ?: return false
        return !status.isTerminal && nowEpochMillis > deadline
    }
}

data class ChecklistAnswerInput(
    val checklistItemId: Long,
    val isChecked: Boolean,
    val remarks: String? = null
)

data class CompletionSubmissionInput(
    val requestId: Long,
    val technicianUserId: Long,
    val workCompletedDescription: String,
    val workCompletionDateEpochMillis: Long,
    val outstandingIssues: String?,
    val technicianComments: String?,
    val checklistAnswers: List<ChecklistAnswerInput>,
    val afterWorkPhotos: List<StagedPhotoDraft>
)

sealed class WorkflowActionResult {
    data class Success(val message: String) : WorkflowActionResult()
    data class Failure(val message: String) : WorkflowActionResult()
}
