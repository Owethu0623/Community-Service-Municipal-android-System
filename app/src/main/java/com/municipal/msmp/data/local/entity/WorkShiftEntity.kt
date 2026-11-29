package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "work_shifts",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["supervisor_user_id"],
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
        Index(value = ["shift_code"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["supervisor_user_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["shift_date_epoch_day"]),
        Index(value = ["shift_status"])
    ]
)
data class WorkShiftEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "shiftId")
    val shiftId: Long = 0L,

    @ColumnInfo(name = "shift_code")
    val shiftCode: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "location_name")
    val locationName: String,

    @ColumnInfo(name = "shift_date_epoch_day")
    val shiftDateEpochDay: Long,

    @ColumnInfo(name = "start_minutes_of_day")
    val startMinutesOfDay: Int,

    @ColumnInfo(name = "end_minutes_of_day")
    val endMinutesOfDay: Int,

    @ColumnInfo(name = "shift_status", defaultValue = "SCHEDULED")
    val shiftStatus: String = "SCHEDULED",

    @ColumnInfo(name = "supervisor_user_id")
    val supervisorUserId: Long? = null,

    @ColumnInfo(name = "notes", defaultValue = "")
    val notes: String = "",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
