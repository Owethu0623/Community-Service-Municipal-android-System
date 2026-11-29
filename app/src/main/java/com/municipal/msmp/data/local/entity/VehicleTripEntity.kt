package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_trips",
    foreignKeys = [
        ForeignKey(
            entity = VehicleAssignmentEntity::class,
            parentColumns = ["assignmentId"],
            childColumns = ["assignment_id"],
            onDelete = ForeignKey.SET_NULL
        ),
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
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["linked_maintenance_request_id"],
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
        Index(value = ["trip_reference"], unique = true),
        Index(value = ["assignment_id"]),
        Index(value = ["vehicle_id"]),
        Index(value = ["driver_id"]),
        Index(value = ["linked_maintenance_request_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["trip_status"])
    ]
)
data class VehicleTripEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "tripId")
    val tripId: Long = 0L,

    @ColumnInfo(name = "trip_reference")
    val tripReference: String,

    @ColumnInfo(name = "assignment_id")
    val assignmentId: Long? = null,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "driver_id")
    val driverId: Long,

    @ColumnInfo(name = "linked_maintenance_request_id")
    val linkedMaintenanceRequestId: Long? = null,

    @ColumnInfo(name = "purpose")
    val purpose: String,

    @ColumnInfo(name = "origin_location")
    val originLocation: String,

    @ColumnInfo(name = "destination_location")
    val destinationLocation: String,

    @ColumnInfo(name = "started_at_epoch_millis")
    val startedAtEpochMillis: Long,

    @ColumnInfo(name = "ended_at_epoch_millis")
    val endedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "start_mileage_km")
    val startMileageKm: Long,

    @ColumnInfo(name = "end_mileage_km")
    val endMileageKm: Long? = null,

    @ColumnInfo(name = "distance_km")
    val distanceKm: Long? = null,

    @ColumnInfo(name = "trip_status", defaultValue = "COMPLETED")
    val tripStatus: String = "COMPLETED",

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
