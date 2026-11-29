package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = VehicleDriverEntity::class,
            parentColumns = ["driverId"],
            childColumns = ["assigned_driver_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["fleet_number"], unique = true),
        Index(value = ["registration_number"], unique = true),
        Index(value = ["department_id"]),
        Index(value = ["assigned_driver_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["operational_status"]),
        Index(value = ["condition_rating"]),
        Index(value = ["licence_expiry_epoch_day"]),
        Index(value = ["insurance_expiry_epoch_day"]),
        Index(value = ["next_service_due_date_epoch_day"])
    ]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "vehicleId")
    val vehicleId: Long = 0L,

    @ColumnInfo(name = "fleet_number")
    val fleetNumber: String,

    @ColumnInfo(name = "registration_number")
    val registrationNumber: String,

    @ColumnInfo(name = "vehicle_type")
    val vehicleType: String,

    @ColumnInfo(name = "make")
    val make: String,

    @ColumnInfo(name = "model")
    val model: String,

    @ColumnInfo(name = "model_year")
    val modelYear: Int,

    @ColumnInfo(name = "vin_number")
    val vinNumber: String? = null,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "assigned_driver_id")
    val assignedDriverId: Long? = null,

    @ColumnInfo(name = "current_mileage_km", defaultValue = "0")
    val currentMileageKm: Long = 0L,

    @ColumnInfo(name = "fuel_type")
    val fuelType: String,

    @ColumnInfo(name = "tank_capacity_litres")
    val tankCapacityLitres: Double? = null,

    @ColumnInfo(name = "licence_expiry_epoch_day")
    val licenceExpiryEpochDay: Long,

    @ColumnInfo(name = "insurance_expiry_epoch_day")
    val insuranceExpiryEpochDay: Long,

    @ColumnInfo(name = "roadworthy_expiry_epoch_day")
    val roadworthyExpiryEpochDay: Long? = null,

    @ColumnInfo(name = "service_interval_km", defaultValue = "15000")
    val serviceIntervalKm: Long = 15_000L,

    @ColumnInfo(name = "service_interval_days", defaultValue = "180")
    val serviceIntervalDays: Int = 180,

    @ColumnInfo(name = "last_service_date_epoch_day")
    val lastServiceDateEpochDay: Long? = null,

    @ColumnInfo(name = "last_service_mileage_km")
    val lastServiceMileageKm: Long? = null,

    @ColumnInfo(name = "next_service_due_date_epoch_day")
    val nextServiceDueDateEpochDay: Long? = null,

    @ColumnInfo(name = "next_service_due_mileage_km")
    val nextServiceDueMileageKm: Long? = null,

    @ColumnInfo(name = "condition_rating", defaultValue = "GOOD")
    val conditionRating: String = "GOOD",

    @ColumnInfo(name = "operational_status", defaultValue = "AVAILABLE")
    val operationalStatus: String = "AVAILABLE",

    @ColumnInfo(name = "home_depot", defaultValue = "Civic Fleet Depot")
    val homeDepot: String = "Civic Fleet Depot",

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
