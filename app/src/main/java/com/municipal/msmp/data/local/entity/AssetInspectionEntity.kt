package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "asset_inspections",
    foreignKeys = [
        ForeignKey(
            entity = MunicipalAssetEntity::class,
            parentColumns = ["assetId"],
            childColumns = ["asset_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["inspector_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["asset_id"]),
        Index(value = ["inspector_user_id"]),
        Index(value = ["inspected_at_epoch_millis"])
    ]
)
data class AssetInspectionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "inspectionId")
    val inspectionId: Long = 0L,

    @ColumnInfo(name = "asset_id")
    val assetId: Long,

    @ColumnInfo(name = "inspector_user_id")
    val inspectorUserId: Long,

    @ColumnInfo(name = "inspection_type", defaultValue = "ROUTINE")
    val inspectionType: String = "ROUTINE",

    @ColumnInfo(name = "recorded_condition")
    val recordedCondition: String,

    @ColumnInfo(name = "recorded_operational_status")
    val recordedOperationalStatus: String,

    @ColumnInfo(name = "damage_reported", defaultValue = "0")
    val damageReported: Boolean = false,

    @ColumnInfo(name = "findings_summary")
    val findingsSummary: String,

    @ColumnInfo(name = "recommended_action")
    val recommendedAction: String? = null,

    @ColumnInfo(name = "latitude_at_inspection")
    val latitudeAtInspection: Double? = null,

    @ColumnInfo(name = "longitude_at_inspection")
    val longitudeAtInspection: Double? = null,

    @ColumnInfo(name = "inspected_at_epoch_millis")
    val inspectedAtEpochMillis: Long
)
