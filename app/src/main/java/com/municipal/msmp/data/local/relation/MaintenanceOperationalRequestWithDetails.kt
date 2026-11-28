package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.AssignmentReassignmentRequestEntity
import com.municipal.msmp.data.local.entity.CompletionVerificationEntity
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceChecklistResponseEntity
import com.municipal.msmp.data.local.entity.MaintenanceEvidenceEntity
import com.municipal.msmp.data.local.entity.MaintenanceMaterialEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestAttachmentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.MaintenanceUpdateEntity
import com.municipal.msmp.data.local.entity.MaintenanceWorkNoteEntity
import com.municipal.msmp.data.local.entity.RequestAssignmentEntity
import com.municipal.msmp.data.local.entity.RequestLocationEntity
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity
import com.municipal.msmp.data.local.entity.RequestReviewEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity
import com.municipal.msmp.data.local.entity.UserEntity

/**
 * Full operational Room aggregate used by authorised Administrator, Supervisor, and
 * Technician workflows across Module 2.
 */
data class MaintenanceOperationalRequestWithDetails(
    @Embedded
    val request: MaintenanceRequestEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: MaintenanceCategoryEntity,

    @Relation(
        parentColumn = "citizen_user_id",
        entityColumn = "userId"
    )
    val citizenUser: UserEntity,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val location: RequestLocationEntity?,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val attachments: List<MaintenanceRequestAttachmentEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val statusHistory: List<RequestStatusHistoryEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val priorityHistory: List<RequestPriorityHistoryEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val comments: List<MaintenanceRequestCommentEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val reviews: List<RequestReviewEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val assignments: List<RequestAssignmentEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val updates: List<MaintenanceUpdateEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val workNotes: List<MaintenanceWorkNoteEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val materials: List<MaintenanceMaterialEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val evidence: List<MaintenanceEvidenceEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val checklistResponses: List<MaintenanceChecklistResponseEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val verifications: List<CompletionVerificationEntity>,

    @Relation(
        parentColumn = "requestId",
        entityColumn = "maintenance_request_id"
    )
    val reassignmentRequests: List<AssignmentReassignmentRequestEntity>
)
