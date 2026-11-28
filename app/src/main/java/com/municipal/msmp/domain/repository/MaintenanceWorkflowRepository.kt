package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.CompletionChecklistItem
import com.municipal.msmp.domain.model.CompletionSubmissionInput
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.HoldReason
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.OperationalNotificationRecord
import com.municipal.msmp.domain.model.ReassignmentReason
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.TechnicianProfileSummary
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkNoteCategory
import com.municipal.msmp.domain.model.WorkflowActionResult
import kotlinx.coroutines.flow.Flow

/**
 * Operational Module 2 workflow repository handling Administrative intake/triage,
 * Department & Technician assignment, Technician field execution, and Supervisor verification.
 */
interface MaintenanceWorkflowRepository {

    fun observeAllOperationalRequests(): Flow<List<OperationalMaintenanceRequestDetail>>

    fun observeOperationalRequestById(requestId: Long): Flow<OperationalMaintenanceRequestDetail?>

    fun observeTechnicianAssignedRequests(technicianUserId: Long): Flow<List<OperationalMaintenanceRequestDetail>>

    fun observeActiveDepartments(): Flow<List<DepartmentSummary>>

    suspend fun getActiveDepartments(): List<DepartmentSummary>

    fun observeTechnicians(): Flow<List<TechnicianProfileSummary>>

    fun observeCompletionChecklist(): Flow<List<CompletionChecklistItem>>

    fun observeOperationalNotifications(userId: Long): Flow<List<OperationalNotificationRecord>>

    suspend fun markNotificationRead(notificationId: Long, userId: Long)

    suspend fun markAllNotificationsRead(userId: Long)

    suspend fun reviewRequest(
        requestId: Long,
        adminUserId: Long,
        decision: ReviewDecision,
        citizenFacingExplanation: String?,
        internalNotes: String?,
        duplicateOfRequestId: Long? = null
    ): WorkflowActionResult

    suspend fun assignOrUpdatePriority(
        requestId: Long,
        adminUserId: Long,
        newPriority: MaintenancePriority,
        reason: String,
        slaDeadlineEpochMillis: Long? = null
    ): WorkflowActionResult

    suspend fun assignOrUpdateDepartment(
        requestId: Long,
        adminUserId: Long,
        departmentId: Long,
        reason: String
    ): WorkflowActionResult

    suspend fun assignTechnician(
        requestId: Long,
        actorUserId: Long,
        technicianUserId: Long,
        assignmentNotes: String?
    ): WorkflowActionResult

    suspend fun updateTechnicianProfile(
        actorUserId: Long,
        technicianUserId: Long,
        departmentId: Long?,
        employmentStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        skillCategoryIds: List<Long>
    ): WorkflowActionResult

    suspend fun acknowledgeAssignment(
        requestId: Long,
        technicianUserId: Long
    ): WorkflowActionResult

    suspend fun startWork(
        requestId: Long,
        technicianUserId: Long
    ): WorkflowActionResult

    suspend fun recordProgressUpdate(
        requestId: Long,
        technicianUserId: Long,
        progressDescription: String,
        workStatus: MaintenanceRequestStatus,
        percentageCompleted: Int,
        isCitizenVisible: Boolean = true,
        duringWorkPhotos: List<StagedPhotoDraft> = emptyList()
    ): WorkflowActionResult

    suspend fun placeJobOnHold(
        requestId: Long,
        technicianUserId: Long,
        holdReason: HoldReason,
        explanation: String
    ): WorkflowActionResult

    suspend fun requestReassignment(
        requestId: Long,
        technicianUserId: Long,
        reasonCategory: ReassignmentReason,
        explanation: String
    ): WorkflowActionResult

    suspend fun addWorkNote(
        requestId: Long,
        technicianUserId: Long,
        category: WorkNoteCategory,
        noteText: String
    ): WorkflowActionResult

    suspend fun logMaterialUsed(
        requestId: Long,
        technicianUserId: Long,
        materialDescription: String,
        quantity: Double,
        unitOfMeasurement: String,
        notes: String?,
        inventoryItemCode: String? = null
    ): WorkflowActionResult

    suspend fun uploadEvidencePhotos(
        requestId: Long,
        technicianUserId: Long,
        evidenceType: EvidenceType,
        photos: List<StagedPhotoDraft>
    ): WorkflowActionResult

    suspend fun submitCompletion(
        input: CompletionSubmissionInput
    ): WorkflowActionResult

    suspend fun verifyCompletion(
        requestId: Long,
        verificationId: Long,
        supervisorUserId: Long,
        decision: VerificationDecision,
        comments: String?
    ): WorkflowActionResult
}
