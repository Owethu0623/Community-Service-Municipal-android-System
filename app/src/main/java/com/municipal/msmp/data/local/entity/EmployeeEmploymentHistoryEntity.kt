package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Immutable municipal employment history timeline tracking appointments, title updates,
 * status changes, transfers, promotions, and account linking events.
 */
@Entity(
    tableName = "employee_employment_history",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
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
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["employee_profile_id"]),
        Index(value = ["department_id"]),
        Index(value = ["recorded_by_user_id"])
    ]
)
data class EmployeeEmploymentHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "historyId")
    val historyId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "event_type")
    val eventType: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "department_name_snapshot")
    val departmentNameSnapshot: String,

    @ColumnInfo(name = "job_title_snapshot")
    val jobTitleSnapshot: String,

    @ColumnInfo(name = "employment_type_snapshot")
    val employmentTypeSnapshot: String,

    @ColumnInfo(name = "employment_status_snapshot")
    val employmentStatusSnapshot: String,

    @ColumnInfo(name = "work_location_snapshot")
    val workLocationSnapshot: String,

    @ColumnInfo(name = "effective_date_epoch_day")
    val effectiveDateEpochDay: Long,

    @ColumnInfo(name = "end_date_epoch_day")
    val endDateEpochDay: Long? = null,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
