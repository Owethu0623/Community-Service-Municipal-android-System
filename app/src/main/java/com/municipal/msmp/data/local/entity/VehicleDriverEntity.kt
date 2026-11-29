package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_drivers",
    foreignKeys = [
        ForeignKey(
            entity = EmployeeProfileEntity::class,
            parentColumns = ["employeeProfileId"],
            childColumns = ["employee_profile_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["driver_code"], unique = true),
        Index(value = ["licence_number"], unique = true),
        Index(value = ["employee_profile_id"]),
        Index(value = ["department_id"]),
        Index(value = ["driver_status"]),
        Index(value = ["licence_expiry_epoch_day"])
    ]
)
data class VehicleDriverEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "driverId")
    val driverId: Long = 0L,

    @ColumnInfo(name = "employee_profile_id")
    val employeeProfileId: Long? = null,

    @ColumnInfo(name = "department_id")
    val departmentId: Long? = null,

    @ColumnInfo(name = "driver_code")
    val driverCode: String,

    @ColumnInfo(name = "full_name")
    val fullName: String,

    @ColumnInfo(name = "phone_number")
    val phoneNumber: String,

    @ColumnInfo(name = "licence_number")
    val licenceNumber: String,

    @ColumnInfo(name = "licence_code")
    val licenceCode: String,

    @ColumnInfo(name = "licence_expiry_epoch_day")
    val licenceExpiryEpochDay: Long,

    @ColumnInfo(name = "prdp_expiry_epoch_day")
    val prdpExpiryEpochDay: Long? = null,

    @ColumnInfo(name = "driver_status", defaultValue = "ACTIVE")
    val driverStatus: String = "ACTIVE",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
