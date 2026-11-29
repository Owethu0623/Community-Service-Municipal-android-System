package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "complaint_assignments",
    foreignKeys = [
        ForeignKey(
            entity = ComplaintEntity::class,
            parentColumns = ["complaintId"],
            childColumns = ["complaint_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_officer_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assigned_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["complaint_id"]),
        Index(value = ["department_id"]),
        Index(value = ["assigned_officer_user_id"]),
        Index(value = ["assigned_by_user_id"])
    ]
)
data class ComplaintAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assignmentId")
    val assignmentId: Long = 0L,

    @ColumnInfo(name = "complaint_id")
    val complaintId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "assigned_officer_user_id")
    val assignedOfficerUserId: Long? = null,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long,

    @ColumnInfo(name = "assignment_reason")
    val assignmentReason: String,

    @ColumnInfo(name = "is_current", defaultValue = "1")
    val isCurrent: Boolean = true,

    @ColumnInfo(name = "assigned_at_epoch_millis")
    val assignedAtEpochMillis: Long
)
