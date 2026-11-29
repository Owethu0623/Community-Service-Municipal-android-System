package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "field_task_assignments",
    foreignKeys = [
        ForeignKey(
            entity = FieldTaskEntity::class,
            parentColumns = ["taskId"],
            childColumns = ["task_id"],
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
        Index(value = ["task_id"]),
        Index(value = ["employee_user_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["is_active"])
    ]
)
data class FieldTaskAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "taskAssignmentId")
    val taskAssignmentId: Long = 0L,

    @ColumnInfo(name = "task_id")
    val taskId: Long,

    @ColumnInfo(name = "employee_user_id")
    val employeeUserId: Long,

    @ColumnInfo(name = "team_name", defaultValue = "")
    val teamName: String = "",

    @ColumnInfo(name = "assignment_role", defaultValue = "LEAD")
    val assignmentRole: String = "LEAD",

    @ColumnInfo(name = "assignment_status", defaultValue = "ACTIVE")
    val assignmentStatus: String = "ACTIVE",

    @ColumnInfo(name = "acknowledged_at_epoch_millis")
    val acknowledgedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "reassignment_reason")
    val reassignmentReason: String? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long,

    @ColumnInfo(name = "assigned_at_epoch_millis")
    val assignedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
