package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Historical field progress update recorded by a technician for an assignment.
 */
@Entity(
    tableName = "maintenance_updates",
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
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["updated_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["updated_by_user_id"])
    ]
)
data class MaintenanceUpdateEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "updateId")
    val updateId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "updated_by_user_id")
    val updatedByUserId: Long,

    @ColumnInfo(name = "progress_description")
    val progressDescription: String,

    @ColumnInfo(name = "work_status")
    val workStatus: String,

    @ColumnInfo(name = "percentage_completed", defaultValue = "0")
    val percentageCompleted: Int = 0,

    @ColumnInfo(name = "is_citizen_visible", defaultValue = "0")
    val isCitizenVisible: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
