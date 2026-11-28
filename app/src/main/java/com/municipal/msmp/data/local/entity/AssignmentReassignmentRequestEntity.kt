package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Technician-initiated reassignment request requiring supervisor review before reassignment.
 */
@Entity(
    tableName = "assignment_reassignment_requests",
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
            childColumns = ["requested_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["assignment_id"]),
        Index(value = ["requested_by_user_id"]),
        Index(value = ["reviewed_by_user_id"])
    ]
)
data class AssignmentReassignmentRequestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "reassignmentRequestId")
    val reassignmentRequestId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long,

    @ColumnInfo(name = "requested_by_user_id")
    val requestedByUserId: Long,

    @ColumnInfo(name = "reason_category")
    val reasonCategory: String,

    @ColumnInfo(name = "explanation")
    val explanation: String,

    @ColumnInfo(name = "request_status", defaultValue = "PENDING")
    val requestStatus: String = "PENDING",

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long? = null,

    @ColumnInfo(name = "review_notes")
    val reviewNotes: String? = null,

    @ColumnInfo(name = "requested_at_epoch_millis")
    val requestedAtEpochMillis: Long,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long? = null
)
