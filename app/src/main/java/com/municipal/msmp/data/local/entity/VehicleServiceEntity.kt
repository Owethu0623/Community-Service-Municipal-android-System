package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_services",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["vehicleId"],
            childColumns = ["vehicle_id"],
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
        Index(value = ["vehicle_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["service_date_epoch_day"]),
        Index(value = ["next_service_date_epoch_day"])
    ]
)
data class VehicleServiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "serviceId")
    val serviceId: Long = 0L,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "service_type", defaultValue = "SCHEDULED_MINOR")
    val serviceType: String = "SCHEDULED_MINOR",

    @ColumnInfo(name = "service_date_epoch_day")
    val serviceDateEpochDay: Long,

    @ColumnInfo(name = "service_mileage_km")
    val serviceMileageKm: Long,

    @ColumnInfo(name = "provider_name")
    val providerName: String,

    @ColumnInfo(name = "cost_cents", defaultValue = "0")
    val costCents: Long = 0L,

    @ColumnInfo(name = "downtime_days", defaultValue = "0")
    val downtimeDays: Int = 0,

    @ColumnInfo(name = "next_service_date_epoch_day")
    val nextServiceDateEpochDay: Long,

    @ColumnInfo(name = "next_service_mileage_km")
    val nextServiceMileageKm: Long,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
