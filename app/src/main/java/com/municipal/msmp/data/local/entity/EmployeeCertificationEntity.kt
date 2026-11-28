package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Professional certifications, trade licences, and safety accreditations held by an employee.
 */
@Entity(
    tableName = "employee_certifications",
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
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["employee_profile_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["certification_status"])
    ]
)
data class EmployeeCertificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "certificationId")
    val certificationId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long,

    @ColumnInfo(name = "certification_name")
    val certificationName: String,

    @ColumnInfo(name = "issuing_authority")
    val issuingAuthority: String,

    @ColumnInfo(name = "certificate_number")
    val certificateNumber: String? = null,

    @ColumnInfo(name = "issued_date_epoch_day")
    val issuedDateEpochDay: Long? = null,

    @ColumnInfo(name = "expiry_date_epoch_day")
    val expiryDateEpochDay: Long? = null,

    @ColumnInfo(name = "certification_status", defaultValue = "ACTIVE")
    val certificationStatus: String = "ACTIVE",

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
