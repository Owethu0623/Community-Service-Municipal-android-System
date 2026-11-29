package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "stock_supplier_links",
    foreignKeys = [
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["itemId"],
            childColumns = ["item_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["item_id"]),
        Index(value = ["supplier_code"])
    ]
)
data class StockSupplierLinkEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "supplierLinkId")
    val supplierLinkId: Long = 0L,

    @ColumnInfo(name = "item_id")
    val itemId: Long,

    @ColumnInfo(name = "supplier_code")
    val supplierCode: String,

    @ColumnInfo(name = "supplier_name")
    val supplierName: String,

    @ColumnInfo(name = "supplier_sku")
    val supplierSku: String? = null,

    @ColumnInfo(name = "contact_phone")
    val contactPhone: String,

    @ColumnInfo(name = "contact_email")
    val contactEmail: String? = null,

    @ColumnInfo(name = "quoted_unit_cost_cents")
    val quotedUnitCostCents: Long,

    @ColumnInfo(name = "lead_time_days", defaultValue = "7")
    val leadTimeDays: Int = 7,

    @ColumnInfo(name = "is_preferred", defaultValue = "1")
    val isPreferred: Boolean = true,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
