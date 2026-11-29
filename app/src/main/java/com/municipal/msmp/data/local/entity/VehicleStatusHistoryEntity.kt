package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicle_status_history",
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
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["vehicle_id"]),
        Index(value = ["changed_by_user_id"]),
        Index(value = ["changed_at_epoch_millis"])
    ]
)
data class VehicleStatusHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "statusHistoryId")
    val statusHistoryId: Long = 0L,

    @ColumnInfo(name = "vehicle_id")
    val vehicleId: Long,

    @ColumnInfo(name = "previous_status")
    val previousStatus: String? = null,

    @ColumnInfo(name = "new_status")
    val newStatus: String,

    @ColumnInfo(name = "previous_condition")
    val previousCondition: String? = null,

    @ColumnInfo(name = "new_condition")
    val newCondition: String,

    @ColumnInfo(name = "mileage_at_change_km")
    val mileageAtChangeKm: Long,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long? = null,

    @ColumnInfo(name = "change_source")
    val changeSource: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
