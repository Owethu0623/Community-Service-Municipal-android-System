package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Explicit organisational reporting line between an employee and a supervisor/manager.
 */
@Entity(
    tableName = "reporting_relationships",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["supervisor_employee_profile_id"],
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
            childColumns = ["assigned_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["employee_profile_id"]),
        Index(value = ["supervisor_employee_profile_id"]),
        Index(value = ["department_id"]),
        Index(value = ["assigned_by_user_id"]),
        Index(value = ["is_active"])
    ]
)
data class ReportingRelationshipEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "relationshipId")
    val relationshipId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "supervisor_employee_profile_id")
    val supervisorEmployeeProfileId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "relationship_type", defaultValue = "DIRECT")
    val relationshipType: String = "DIRECT",

    @ColumnInfo(name = "effective_date_epoch_day")
    val effectiveDateEpochDay: Long,

    @ColumnInfo(name = "end_date_epoch_day")
    val endDateEpochDay: Long? = null,

    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,

    @ColumnInfo(name = "assigned_by_user_id")
    val assignedByUserId: Long? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
