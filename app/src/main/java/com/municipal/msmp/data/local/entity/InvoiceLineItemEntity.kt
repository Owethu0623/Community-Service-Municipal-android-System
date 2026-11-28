package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoice_line_items",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["invoiceId"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["invoice_id"])
    ]
)
data class InvoiceLineItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "lineItemId")
    val lineItemId: Long = 0L,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "item_type", defaultValue = "BASE_FEE")
    val itemType: String = "BASE_FEE",

    @ColumnInfo(name = "quantity", defaultValue = "1")
    val quantity: Int = 1,

    @ColumnInfo(name = "unit_price_cents", defaultValue = "0")
    val unitPriceCents: Long = 0L,

    @ColumnInfo(name = "line_total_cents", defaultValue = "0")
    val lineTotalCents: Long = 0L,

    @ColumnInfo(name = "display_order", defaultValue = "0")
    val displayOrder: Int = 0
)
