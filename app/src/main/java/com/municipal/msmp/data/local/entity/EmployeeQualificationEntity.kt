package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Academic and formal qualifications recorded for a municipal employee.
 */
@Entity(
    tableName = "employee_qualifications",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["verified_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["employee_profile_id"]),
        Index(value = ["verified_by_user_id"])
    ]
)
data class EmployeeQualificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "qualificationId")
    val qualificationId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "qualification_title")
    val qualificationTitle: String,

    @ColumnInfo(name = "institution_name")
    val institutionName: String,

    @ColumnInfo(name = "nqf_or_level")
    val nqfOrLevel: String,

    @ColumnInfo(name = "field_of_study")
    val fieldOfStudy: String,

    @ColumnInfo(name = "completion_year")
    val completionYear: String,

    @ColumnInfo(name = "is_verified", defaultValue = "0")
    val isVerified: Boolean = false,

    @ColumnInfo(name = "verified_by_user_id")
    val verifiedByUserId: Long? = null,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
