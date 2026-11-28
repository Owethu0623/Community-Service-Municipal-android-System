package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Technician responses to completion checklist items per submission round.
 */
@Entity(
    tableName = "maintenance_checklist_responses",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = RequestAssignmentEntity::class,
            parentColumns = ["assignmentId"],
            childColumns = ["assignment_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaintenanceCompletionChecklistEntity::class,
            parentColumns = ["checklistItemId"],
            childColumns = ["checklist_item_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["responded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["checklist_item_id"]),
        Index(value = ["responded_by_user_id"])
    ]
)
data class MaintenanceChecklistResponseEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "responseId")
    val responseId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "checklist_item_id")
    val checklistItemId: Long,

    @ColumnInfo(name = "submission_round", defaultValue = "1")
    val submissionRound: Int = 1,

    @ColumnInfo(name = "is_checked")
    val isChecked: Boolean,

    @ColumnInfo(name = "remarks")
    val remarks: String? = null,

    @ColumnInfo(name = "responded_by_user_id")
    val respondedByUserId: Long,

    @ColumnInfo(name = "responded_at_epoch_millis")
    val respondedAtEpochMillis: Long
)
