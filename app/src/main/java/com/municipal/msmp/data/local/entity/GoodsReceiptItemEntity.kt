package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goods_receipt_items",
    foreignKeys = [
        ForeignKey(
            entity = GoodsReceiptEntity::class,
            parentColumns = ["goodsReceiptId"],
            childColumns = ["goods_receipt_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PurchaseOrderItemEntity::class,
            parentColumns = ["poItemId"],
            childColumns = ["purchase_order_item_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["inventory_item_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["goods_receipt_id"]),
        Index(value = ["purchase_order_item_id"]),
        Index(value = ["inventory_item_id"])
    ]
)
data class GoodsReceiptItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "goodsReceiptItemId")
    val goodsReceiptItemId: Long = 0L,

    @ColumnInfo(name = "goods_receipt_id")
    val goodsReceiptId: Long,

    @ColumnInfo(name = "purchase_order_item_id")
    val purchaseOrderItemId: Long,

    @ColumnInfo(name = "inventory_item_id")
    val inventoryItemId: Long? = null,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "received_quantity")
    val receivedQuantity: Double,

    @ColumnInfo(name = "accepted_quantity")
    val acceptedQuantity: Double,

    @ColumnInfo(name = "damaged_quantity")
    val damagedQuantity: Double,

    @ColumnInfo(name = "missing_quantity")
    val missingQuantity: Double,

    @ColumnInfo(name = "unit_cost_cents")
    val unitCostCents: Long,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
