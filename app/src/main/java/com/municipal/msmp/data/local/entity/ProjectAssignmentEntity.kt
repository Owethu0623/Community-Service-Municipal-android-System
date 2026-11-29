package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "project_assignments",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["project_id"],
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
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["project_id"]),
        Index(value = ["employee_user_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["is_active"])
    ]
)
data class ProjectAssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "assignmentId")
    val assignmentId: Long = 0L,

    @ColumnInfo(name = "project_id")
    val projectId: Long,

    @ColumnInfo(name = "employee_user_id")
    val employeeUserId: Long,

    @ColumnInfo(name = "project_role")
    val projectRole: String,

    @ColumnInfo(name = "responsibilities")
    val responsibilities: String,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long? = null,

    @ColumnInfo(name = "assigned_epoch_day")
    val assignedEpochDay: Long,

    @ColumnInfo(name = "ended_epoch_day")
    val endedEpochDay: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
