package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Canonical employee profile record optionally linked 1-to-1 with [UserEntity] and assigned to a
 * [DepartmentEntity]. Reused across Maintenance dispatch (Module 2) and Employee Administration (Module 5).
 */
@Entity(
    tableName = "employee_profiles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["supervisor_employee_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["userId"], unique = true),
        Index(value = ["employee_number"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["supervisor_employee_id"]),
        Index(value = ["job_title_id"])
    ]
)
data class EmployeeProfileEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "employeeProfileId")
    val employeeProfileId: Long = 0L,

    @ColumnInfo(name = "userId")
    val userId: Long? = null,

    @ColumnInfo(name = "employee_number")
    val employeeNumber: String,

    @ColumnInfo(name = "first_name", defaultValue = "")
    val firstName: String = "",

    @ColumnInfo(name = "last_name", defaultValue = "")
    val lastName: String = "",

    @ColumnInfo(name = "full_name", defaultValue = "")
    val fullName: String = "",

    @ColumnInfo(name = "email", defaultValue = "")
    val email: String = "",

    @ColumnInfo(name = "phone_number", defaultValue = "")
    val phoneNumber: String = "",

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "job_title_id")
    val jobTitleId: Long? = null,

    @ColumnInfo(name = "job_title")
    val jobTitle: String,

    @ColumnInfo(name = "employment_type", defaultValue = "FULL_TIME")
    val employmentType: String = "FULL_TIME",

    @ColumnInfo(name = "start_date_epoch_day", defaultValue = "0")
    val startDateEpochDay: Long = 0L,

    @ColumnInfo(name = "employment_status", defaultValue = "ACTIVE")
    val employmentStatus: String = "ACTIVE",

    @ColumnInfo(name = "supervisor_employee_id")
    val supervisorEmployeeId: Long? = null,

    @ColumnInfo(name = "work_location", defaultValue = "")
    val workLocation: String = "",

    @ColumnInfo(name = "is_field_available", defaultValue = "1")
    val isFieldAvailable: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
