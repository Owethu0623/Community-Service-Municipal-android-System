package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "workforce_availability",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["employee_user_id"],
            onDelete = ForeignKey.RESTRICT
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
            childColumns = ["approved_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["employee_user_id"]),
        Index(value = ["department_id"]),
        Index(value = ["approved_by_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["approval_status"]),
        Index(value = ["start_date_epoch_day"]),
        Index(value = ["end_date_epoch_day"])
    ]
)
data class WorkforceAvailabilityEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "availabilityId")
    val availabilityId: Long = 0L,

    @ColumnInfo(name = "employee_user_id")
    val employeeUserId: Long,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "start_date_epoch_day")
    val startDateEpochDay: Long,

    @ColumnInfo(name = "end_date_epoch_day")
    val endDateEpochDay: Long,

    @ColumnInfo(name = "availability_type")
    val availabilityType: String,

    @ColumnInfo(name = "approval_status", defaultValue = "PENDING")
    val approvalStatus: String = "PENDING",

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "approved_by_user_id")
    val approvedByUserId: Long? = null,

    @ColumnInfo(name = "approved_at_epoch_millis")
    val approvedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
