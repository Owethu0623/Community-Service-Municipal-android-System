package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "employee_attendance",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["employee_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = WorkShiftEntity::class,
            parentColumns = ["shiftId"],
            childColumns = ["shift_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["employee_user_id"]),
        Index(value = ["shift_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["attendance_date_epoch_day"]),
        Index(value = ["attendance_status"])
    ]
)
data class EmployeeAttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "attendanceId")
    val attendanceId: Long = 0L,

    @ColumnInfo(name = "employee_user_id")
    val employeeUserId: Long,

    @ColumnInfo(name = "shift_id")
    val shiftId: Long? = null,

    @ColumnInfo(name = "attendance_date_epoch_day")
    val attendanceDateEpochDay: Long,

    @ColumnInfo(name = "clock_in_epoch_millis")
    val clockInEpochMillis: Long? = null,

    @ColumnInfo(name = "clock_out_epoch_millis")
    val clockOutEpochMillis: Long? = null,

    @ColumnInfo(name = "attendance_status")
    val attendanceStatus: String,

    @ColumnInfo(name = "reason_note", defaultValue = "")
    val reasonNote: String = "",

    @ColumnInfo(name = "is_local_prototype_record", defaultValue = "1")
    val isLocalPrototypeRecord: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
