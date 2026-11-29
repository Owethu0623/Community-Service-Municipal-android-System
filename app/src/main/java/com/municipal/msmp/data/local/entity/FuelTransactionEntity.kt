package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "fuel_transactions",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["vehicleId"],
            childColumns = ["vehicle_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = VehicleDriverEntity::class,
            parentColumns = ["driverId"],
            childColumns = ["driver_id"],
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
        Index(value = ["vehicle_id"]),
        Index(value = ["driver_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["transaction_date_epoch_day"]),
        Index(value = ["odometer_mileage_km"])
    ]
)
data class FuelTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "fuelTransactionId")
    val fuelTransactionId: Long = 0L,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "driver_id")
    val driverId: Long? = null,

    @ColumnInfo(name = "receipt_reference")
    val receiptReference: String,

    @ColumnInfo(name = "fuel_type")
    val fuelType: String,

    @ColumnInfo(name = "quantity_litres")
    val quantityLitres: Double,

    @ColumnInfo(name = "cost_cents")
    val costCents: Long,

    @ColumnInfo(name = "odometer_mileage_km")
    val odometerMileageKm: Long,

    @ColumnInfo(name = "station_name")
    val stationName: String,

    @ColumnInfo(name = "transaction_date_epoch_day")
    val transactionDateEpochDay: Long,

    @ColumnInfo(name = "is_full_tank", defaultValue = "1")
    val isFullTank: Boolean = true,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
