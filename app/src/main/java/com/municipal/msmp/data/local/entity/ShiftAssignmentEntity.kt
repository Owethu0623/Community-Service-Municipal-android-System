package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "shift_assignments",
    foreignKeys = [
        ForeignKey(
            entity = WorkShiftEntity::class,
            parentColumns = ["shiftId"],
            childColumns = ["shift_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["employee_user_id"],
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
        Index(value = ["shift_id"]),
        Index(value = ["employee_user_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["assignment_status"])
    ]
)
data class ShiftAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "shiftAssignmentId")
    val shiftAssignmentId: Long = 0L,

    @ColumnInfo(name = "shift_id")
    val shiftId: Long,

    @ColumnInfo(name = "employee_user_id")
    val employeeUserId: Long,

    @ColumnInfo(name = "assigned_role_label", defaultValue = "CREW_MEMBER")
    val assignedRoleLabel: String = "CREW_MEMBER",

    @ColumnInfo(name = "assignment_status", defaultValue = "SCHEDULED")
    val assignmentStatus: String = "SCHEDULED",

    @ColumnInfo(name = "acknowledged_at_epoch_millis")
    val acknowledgedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "notes", defaultValue = "")
    val notes: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long,

    @ColumnInfo(name = "assigned_at_epoch_millis")
    val assignedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
