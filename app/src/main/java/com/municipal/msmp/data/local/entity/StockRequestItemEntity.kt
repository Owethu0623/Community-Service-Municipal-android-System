package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_request_items",
    foreignKeys = [
        ForeignKey(
            entity = StockRequestEntity::class,
            parentColumns = ["stockRequestId"],
            childColumns = ["stock_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["stock_request_id"]),
        Index(value = ["item_id"])
    ]
)
data class StockRequestItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "requestItemId")
    val requestItemId: Long = 0L,

    @ColumnInfo(name = "stock_request_id")
    val stockRequestId: Long,

    @ColumnInfo(name = "item_id")
    val itemId: Long,

    @ColumnInfo(name = "requested_quantity")
    val requestedQuantity: Double,

    @ColumnInfo(name = "approved_quantity")
    val approvedQuantity: Double? = null,

    @ColumnInfo(name = "issued_quantity", defaultValue = "0")
    val issuedQuantity: Double = 0.0,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
