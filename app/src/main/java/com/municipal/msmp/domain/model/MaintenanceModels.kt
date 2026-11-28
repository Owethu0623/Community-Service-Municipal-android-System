package com.municipal.msmp.domain.model

/**
 * Complete 16-state workflow lifecycle for Module 2 Municipal Maintenance & Service Requests.
 *
 * Citizen views present [citizenLabel] and [citizenDescription], while future supervisor,
 * administrator, and technician modules transition operational statuses cleanly.
 */
enum class MaintenanceRequestStatus(
    val code: String,
    val citizenLabel: String,
    val citizenDescription: String,
    val filterBucket: MaintenanceRequestFilter,
    val isCitizenEditable: Boolean,
    val isDirectCancelEligible: Boolean,
    val isPostAssignmentCancellationRequestEligible: Boolean,
    val isTerminal: Boolean
) {
    SUBMITTED(
        code = "SUBMITTED",
        citizenLabel = "Submitted",
        citizenDescription = "Your request has been logged and awaits municipal intake review.",
        filterBucket = MaintenanceRequestFilter.SUBMITTED,
        isCitizenEditable = true,
        isDirectCancelEligible = true,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = false
    ),
    UNDER_REVIEW(
        code = "UNDER_REVIEW",
        citizenLabel = "Under Review",
        citizenDescription = "Municipal intake officers are reviewing your report details.",
        filterBucket = MaintenanceRequestFilter.UNDER_REVIEW,
        isCitizenEditable = false,
        isDirectCancelEligible = true,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = false
    ),
    INFORMATION_REQUIRED(
        code = "INFORMATION_REQUIRED",
        citizenLabel = "Information Required",
        citizenDescription = "Additional details or clearer location information is needed from you.",
        filterBucket = MaintenanceRequestFilter.UNDER_REVIEW,
        isCitizenEditable = true,
        isDirectCancelEligible = true,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = false
    ),
    APPROVED(
        code = "APPROVED",
        citizenLabel = "Approved",
        citizenDescription = "Your request has been validated for municipal maintenance action.",
        filterBucket = MaintenanceRequestFilter.UNDER_REVIEW,
        isCitizenEditable = false,
        isDirectCancelEligible = true,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = false
    ),
    REJECTED(
        code = "REJECTED",
        citizenLabel = "Rejected",
        citizenDescription = "The request could not be accepted. Check the status timeline notes for details.",
        filterBucket = MaintenanceRequestFilter.REJECTED,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = true
    ),
    PLANNING(
        code = "PLANNING",
        citizenLabel = "Planning",
        citizenDescription = "Resource scheduling and repair planning are underway.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = true,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = false
    ),
    ASSIGNED(
        code = "ASSIGNED",
        citizenLabel = "Assigned",
        citizenDescription = "A municipal maintenance team or technician has been assigned.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    ACKNOWLEDGED(
        code = "ACKNOWLEDGED",
        citizenLabel = "Acknowledged",
        citizenDescription = "The assigned field technician has acknowledged the work order.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    IN_PROGRESS(
        code = "IN_PROGRESS",
        citizenLabel = "In Progress",
        citizenDescription = "Field maintenance repair work is actively underway.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    ON_HOLD(
        code = "ON_HOLD",
        citizenLabel = "On Hold",
        citizenDescription = "Work is temporarily paused pending parts, access, or coordination.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    COMPLETION_SUBMITTED(
        code = "COMPLETION_SUBMITTED",
        citizenLabel = "Completion Submitted",
        citizenDescription = "Field repair has been submitted and awaits municipal verification.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    VERIFICATION_REQUIRED(
        code = "VERIFICATION_REQUIRED",
        citizenLabel = "Verification Required",
        citizenDescription = "A municipal supervisor is inspecting the completed repair.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    RETURNED_FOR_REWORK(
        code = "RETURNED_FOR_REWORK",
        citizenLabel = "Returned for Rework",
        citizenDescription = "Additional remedial repair work was requested following inspection.",
        filterBucket = MaintenanceRequestFilter.IN_PROGRESS,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = true,
        isTerminal = false
    ),
    COMPLETED(
        code = "COMPLETED",
        citizenLabel = "Completed",
        citizenDescription = "Maintenance repairs are complete and verified.",
        filterBucket = MaintenanceRequestFilter.COMPLETED,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = true
    ),
    CANCELLED(
        code = "CANCELLED",
        citizenLabel = "Cancelled",
        citizenDescription = "This request was cancelled before field dispatch.",
        filterBucket = MaintenanceRequestFilter.CANCELLED,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = true
    ),
    CLOSED(
        code = "CLOSED",
        citizenLabel = "Closed",
        citizenDescription = "Administrative closure has been finalized for this service request.",
        filterBucket = MaintenanceRequestFilter.COMPLETED,
        isCitizenEditable = false,
        isDirectCancelEligible = false,
        isPostAssignmentCancellationRequestEligible = false,
        isTerminal = true
    );

    companion object {
        fun fromCode(code: String): MaintenanceRequestStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

/**
 * Citizen-facing filter buckets on My Maintenance Requests.
 */
enum class MaintenanceRequestFilter(val label: String) {
    ALL("All"),
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under review"),
    IN_PROGRESS("In progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled")
}

enum class MaintenancePriority(val code: String, val displayName: String) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High"),
    URGENT("URGENT", "Urgent");

    companion object {
        fun fromCode(code: String?): MaintenancePriority? =
            code?.let { target -> entries.firstOrNull { it.code.equals(target, ignoreCase = true) } }
    }
}

data class MaintenanceCategory(
    val categoryId: Long,
    val categoryCode: String,
    val name: String,
    val description: String,
    val subTypesSummary: String,
    val iconKey: String,
    val displayOrder: Int,
    val isActive: Boolean
)

data class RequestLocation(
    val locationDescription: String,
    val streetName: String,
    val suburbOrArea: String,
    val municipalWard: String?,
    val additionalInstructions: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: String,
    val gisParcelCode: String?
)

data class MaintenanceAttachment(
    val attachmentId: Long,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val attachmentStage: String,
    val uploadedAtEpochMillis: Long
)

data class RequestStatusHistoryItem(
    val statusHistoryId: Long,
    val previousStatus: MaintenanceRequestStatus?,
    val newStatus: MaintenanceRequestStatus,
    val changeReason: String,
    val changedAtEpochMillis: Long
)

data class MaintenanceRequestComment(
    val commentId: Long,
    val authorUserId: Long,
    val isCitizenAuthor: Boolean,
    val commentText: String,
    val createdAtEpochMillis: Long
)

data class MaintenanceRequestDetail(
    val requestId: Long,
    val requestReference: String,
    val citizenUserId: Long,
    val category: MaintenanceCategory,
    val title: String,
    val description: String,
    val status: MaintenanceRequestStatus,
    val priority: MaintenancePriority?,
    val assignedDepartmentName: String?,
    val assignedTechnicianPublicLabel: String?,
    val location: RequestLocation,
    val attachments: List<MaintenanceAttachment>,
    val statusHistory: List<RequestStatusHistoryItem>,
    val publicComments: List<MaintenanceRequestComment>,
    val submittedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val closedAtEpochMillis: Long?
) {
    val canCitizenEdit: Boolean get() = status.isCitizenEditable
    val canCitizenCancelDirectly: Boolean get() = status.isDirectCancelEligible
    val canCitizenRequestCancellation: Boolean get() = status.isPostAssignmentCancellationRequestEligible
}

data class StagedPhotoDraft(
    val localId: String,
    val existingAttachmentId: Long? = null,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long
)

data class SubmitMaintenanceRequestInput(
    val citizenUserId: Long,
    val categoryId: Long,
    val title: String,
    val description: String,
    val locationDescription: String,
    val streetName: String,
    val suburbOrArea: String,
    val municipalWard: String?,
    val additionalInstructions: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: String,
    val photos: List<StagedPhotoDraft>
)

data class EditMaintenanceRequestInput(
    val requestId: Long,
    val citizenUserId: Long,
    val categoryId: Long,
    val title: String,
    val description: String,
    val locationDescription: String,
    val streetName: String,
    val suburbOrArea: String,
    val municipalWard: String?,
    val additionalInstructions: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: String,
    val photos: List<StagedPhotoDraft>
)

sealed class MaintenanceSubmissionResult {
    data class Success(
        val requestId: Long,
        val requestReference: String
    ) : MaintenanceSubmissionResult()

    data class Failure(val message: String) : MaintenanceSubmissionResult()
}

sealed class MaintenanceActionResult {
    data class Success(val message: String) : MaintenanceActionResult()
    data class Failure(val message: String) : MaintenanceActionResult()
}

object MunicipalWardDirectory {
    val AVAILABLE_WARDS: List<String> = (1..12).map { "Ward $it" }
}
