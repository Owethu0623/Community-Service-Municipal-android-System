package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_reorder_levels",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["updated_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["item_id"], unique = true),
        Index(value = ["updated_by_user_id"])
    ]
)
data class StockReorderLevelEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "reorderLevelId")
    val reorderLevelId: Long = 0L,

    @ColumnInfo(name = "item_id")
    val itemId: Long,

    @ColumnInfo(name = "minimum_level", defaultValue = "0")
    val minimumLevel: Double = 0.0,

    @ColumnInfo(name = "reorder_point")
    val reorderPoint: Double,

    @ColumnInfo(name = "target_max_level")
    val targetMaxLevel: Double,

    @ColumnInfo(name = "recommended_reorder_qty")
    val recommendedReorderQty: Double,

    @ColumnInfo(name = "lead_time_days", defaultValue = "7")
    val leadTimeDays: Int = 7,

    @ColumnInfo(name = "auto_flag_for_procurement", defaultValue = "1")
    val autoFlagForProcurement: Boolean = true,

    @ColumnInfo(name = "updated_by_user_id")
    val updatedByUserId: Long? = null,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
