package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Operational work notes captured by technicians during field execution.
 */
@Entity(
    tableName = "maintenance_work_notes",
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
            childColumns = ["author_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["author_user_id"])
    ]
)
data class MaintenanceWorkNoteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "workNoteId")
    val workNoteId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "author_user_id")
    val authorUserId: Long,

    @ColumnInfo(name = "note_category")
    val noteCategory: String,

    @ColumnInfo(name = "note_text")
    val noteText: String,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
