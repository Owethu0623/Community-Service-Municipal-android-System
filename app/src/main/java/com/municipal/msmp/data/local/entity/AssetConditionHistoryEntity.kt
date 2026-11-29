package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "asset_condition_history",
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
            childColumns = ["changed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["asset_id"]),
        Index(value = ["changed_by_user_id"]),
        Index(value = ["changed_at_epoch_millis"])
    ]
)
data class AssetConditionHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "historyId")
    val historyId: Long = 0L,

    @ColumnInfo(name = "asset_id")
    val assetId: Long,

    @ColumnInfo(name = "previous_condition")
    val previousCondition: String? = null,

    @ColumnInfo(name = "new_condition")
    val newCondition: String,

    @ColumnInfo(name = "previous_operational_status")
    val previousOperationalStatus: String? = null,

    @ColumnInfo(name = "new_operational_status")
    val newOperationalStatus: String,

    @ColumnInfo(name = "changed_by_user_id")
    val changedByUserId: Long? = null,

    @ColumnInfo(name = "change_source")
    val changeSource: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "changed_at_epoch_millis")
    val changedAtEpochMillis: Long
)
