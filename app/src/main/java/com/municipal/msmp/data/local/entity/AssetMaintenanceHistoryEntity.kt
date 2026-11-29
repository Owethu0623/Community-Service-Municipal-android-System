package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "asset_maintenance_history",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalAssetEntity::class,
            parentColumns = ["assetId"],
            childColumns = ["asset_id"],
            onDelete = ForeignKey.CASCADE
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
        Index(value = ["asset_id"]),
        Index(value = ["linked_maintenance_request_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["performed_at_epoch_millis"])
    ]
)
data class AssetMaintenanceHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "maintenanceHistoryId")
    val maintenanceHistoryId: Long = 0L,

    @ColumnInfo(name = "asset_id")
    val assetId: Long,

    @ColumnInfo(name = "linked_maintenance_request_id")
    val linkedMaintenanceRequestId: Long? = null,

    @ColumnInfo(name = "maintenance_type", defaultValue = "CORRECTIVE")
    val maintenanceType: String = "CORRECTIVE",

    @ColumnInfo(name = "work_summary")
    val workSummary: String,

    @ColumnInfo(name = "work_performed_notes")
    val workPerformedNotes: String,

    @ColumnInfo(name = "cost_cents")
    val costCents: Long? = null,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "performed_at_epoch_millis")
    val performedAtEpochMillis: Long,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
