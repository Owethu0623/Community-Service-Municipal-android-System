package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Historical technician assignment record for a maintenance request.
 * Preserves previous assignments ([isActiveAssignment] = false) when work is reassigned.
 */
@Entity(
    tableName = "request_assignments",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["maintenance_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["technician_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["maintenance_request_id"]),
        Index(value = ["department_id"]),
        Index(value = ["technician_user_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["is_active_assignment"])
    ]
)
data class RequestAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assignmentId")
    val assignmentId: Long = 0L,

    @ColumnInfo(name = "maintenance_request_id")
    val maintenanceRequestId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "technician_user_id")
    val technicianUserId: Long,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long,

    @ColumnInfo(name = "assignment_status", defaultValue = "ASSIGNED")
    val assignmentStatus: String = "ASSIGNED",

    @ColumnInfo(name = "assignment_notes")
    val assignmentNotes: String? = null,

    @ColumnInfo(name = "is_active_assignment", defaultValue = "1")
    val isActiveAssignment: Boolean = true,

    @ColumnInfo(name = "assigned_at_epoch_millis")
    val assignedAtEpochMillis: Long,

    @ColumnInfo(name = "acknowledged_at_epoch_millis")
    val acknowledgedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "started_at_epoch_millis")
    val startedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "completed_submitted_at_epoch_millis")
    val completedSubmittedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "ended_at_epoch_millis")
    val endedAtEpochMillis: Long? = null
)
