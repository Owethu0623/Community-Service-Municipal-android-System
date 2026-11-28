package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceEvidenceEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestAttachmentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.RequestLocationEntity
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity

/**
 * Room relational aggregate for loading a maintenance request with its category,
 * current location, photograph attachments, status timeline, priority history, and comments.
 */
data class MaintenanceRequestWithDetails(
    @Embedded
    val request: MaintenanceRequestEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: MaintenanceCategoryEntity,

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
    val evidence: List<MaintenanceEvidenceEntity> = emptyList()
)
