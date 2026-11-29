package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "procurement_request_items",
    foreignKeys = [
        ForeignKey(
            entity = ProcurementRequestEntity::class,
            parentColumns = ["procurementRequestId"],
            childColumns = ["procurement_request_id"],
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
        Index(value = ["procurement_request_id"]),
        Index(value = ["inventory_item_id"])
    ]
)
data class ProcurementRequestItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "requestItemId")
    val requestItemId: Long = 0L,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "inventory_item_id")
    val inventoryItemId: Long? = null,

    @ColumnInfo(name = "item_code")
    val itemCode: String? = null,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "unit_of_measurement")
    val unitOfMeasurement: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "estimated_unit_cost_cents")
    val estimatedUnitCostCents: Long,

    @ColumnInfo(name = "estimated_line_total_cents")
    val estimatedLineTotalCents: Long,

    @ColumnInfo(name = "specifications")
    val specifications: String? = null
)
