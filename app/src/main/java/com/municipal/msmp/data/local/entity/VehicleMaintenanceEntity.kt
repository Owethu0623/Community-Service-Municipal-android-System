package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_maintenance",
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
        Index(value = ["maintenance_status"]),
        Index(value = ["started_date_epoch_day"])
    ]
)
data class VehicleMaintenanceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "maintenanceId")
    val maintenanceId: Long = 0L,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "maintenance_type", defaultValue = "CORRECTIVE_REPAIR")
    val maintenanceType: String = "CORRECTIVE_REPAIR",

    @ColumnInfo(name = "issue_summary")
    val issueSummary: String,

    @ColumnInfo(name = "work_performed")
    val workPerformed: String,

    @ColumnInfo(name = "provider_name")
    val providerName: String,

    @ColumnInfo(name = "cost_cents", defaultValue = "0")
    val costCents: Long = 0L,

    @ColumnInfo(name = "odometer_mileage_km")
    val odometerMileageKm: Long,

    @ColumnInfo(name = "started_date_epoch_day")
    val startedDateEpochDay: Long,

    @ColumnInfo(name = "completed_date_epoch_day")
    val completedDateEpochDay: Long? = null,

    @ColumnInfo(name = "downtime_days", defaultValue = "0")
    val downtimeDays: Int = 0,

    @ColumnInfo(name = "maintenance_status", defaultValue = "COMPLETED")
    val maintenanceStatus: String = "COMPLETED",

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
