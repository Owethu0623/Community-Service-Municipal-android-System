package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Canonical employee profile record linked 1-to-1 with [UserEntity] and [DepartmentEntity].
 * Reused across Maintenance dispatch (Module 2) and Employee Administration (Module 5).
 */
@Entity(
    tableName = "employee_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["userId"], unique = true),
        Index(value = ["employee_number"], unique = true),
        Index(value = ["department_id"])
    ]
)
data class EmployeeProfileEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employeeProfileId")
    val employeeProfileId: Long = 0L,

    @ColumnInfo(name = "userId")
    val userId: Long,

    @ColumnInfo(name = "employee_number")
    val employeeNumber: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "job_title")
    val jobTitle: String,

    @ColumnInfo(name = "employment_status", defaultValue = "ACTIVE")
    val employmentStatus: String = "ACTIVE",

    @ColumnInfo(name = "is_field_available", defaultValue = "1")
    val isFieldAvailable: Boolean = true,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
