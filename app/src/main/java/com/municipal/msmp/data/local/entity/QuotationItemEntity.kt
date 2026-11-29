package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quotation_items",
    foreignKeys = [
        ForeignKey(
            entity = SupplierQuotationEntity::class,
            parentColumns = ["quotationId"],
            childColumns = ["quotation_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProcurementRequestItemEntity::class,
            parentColumns = ["requestItemId"],
            childColumns = ["request_item_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["quotation_id"]),
        Index(value = ["request_item_id"])
    ]
)
data class QuotationItemEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "quotationItemId")
    val quotationItemId: Long = 0L,

    @ColumnInfo(name = "quotation_id")
    val quotationId: Long,

    @ColumnInfo(name = "request_item_id")
    val requestItemId: Long? = null,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "quantity")
    val quantity: Double,

    @ColumnInfo(name = "unit_price_cents")
    val unitPriceCents: Long,

    @ColumnInfo(name = "line_total_cents")
    val lineTotalCents: Long,

    @ColumnInfo(name = "notes")
    val notes: String? = null
)
