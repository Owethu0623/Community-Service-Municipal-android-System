package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "purchase_order_items",
    foreignKeys = [
        ForeignKey(
            entity = PurchaseOrderEntity::class,
            parentColumns = ["purchaseOrderId"],
            childColumns = ["purchase_order_id"],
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
        Index(value = ["purchase_order_id"]),
        Index(value = ["inventory_item_id"])
    ]
)
data class PurchaseOrderItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "poItemId")
    val poItemId: Long = 0L,

    @ColumnInfo(name = "purchase_order_id")
    val purchaseOrderId: Long,

    @ColumnInfo(name = "inventory_item_id")
    val inventoryItemId: Long? = null,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "unit_of_measurement")
    val unitOfMeasurement: String,

    @ColumnInfo(name = "ordered_quantity")
    val orderedQuantity: Double,

    @ColumnInfo(name = "received_accepted_quantity", defaultValue = "0")
    val receivedAcceptedQuantity: Double = 0.0,

    @ColumnInfo(name = "damaged_quantity", defaultValue = "0")
    val damagedQuantity: Double = 0.0,

    @ColumnInfo(name = "missing_quantity", defaultValue = "0")
    val missingQuantity: Double = 0.0,

    @ColumnInfo(name = "unit_price_cents")
    val unitPriceCents: Long,

    @ColumnInfo(name = "line_total_cents")
    val lineTotalCents: Long
)
