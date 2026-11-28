package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Audit trail for maintenance request priority changes (managed in future admin/supervisor batches).
 */
@Entity(
    tableName = "request_priority_history",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["changed_by_user_id"])
    ]
)
data class RequestPriorityHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "priorityHistoryId")
    val priorityHistoryId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "previous_priority")
    val previousPriority: String?,

    @ColumnInfo(name = "new_priority")
    val newPriority: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long,

    @ColumnInfo(name = "change_reason")
    val changeReason: String,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
