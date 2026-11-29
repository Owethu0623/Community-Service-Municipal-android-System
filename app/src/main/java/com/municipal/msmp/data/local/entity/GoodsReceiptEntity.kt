package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "goods_receipts",
    foreignKeys = [
        ForeignKey(
            entity = PurchaseOrderEntity::class,
            parentColumns = ["purchaseOrderId"],
            childColumns = ["purchase_order_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["receiving_officer_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["receipt_reference"], unique = true),
        Index(value = ["purchase_order_id"]),
        Index(value = ["receiving_officer_user_id"]),
        Index(value = ["received_date_epoch_day"])
    ]
)
data class GoodsReceiptEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "goodsReceiptId")
    val goodsReceiptId: Long = 0L,

    @ColumnInfo(name = "receipt_reference")
    val receiptReference: String,

    @ColumnInfo(name = "purchase_order_id")
    val purchaseOrderId: Long,

    @ColumnInfo(name = "receiving_officer_user_id")
    val receivingOfficerUserId: Long,

    @ColumnInfo(name = "received_date_epoch_day")
    val receivedDateEpochDay: Long,

    @ColumnInfo(name = "delivery_note_reference")
    val deliveryNoteReference: String,

    @ColumnInfo(name = "overall_condition")
    val overallCondition: String,

    @ColumnInfo(name = "notes")
    val notes: String,

    @ColumnInfo(name = "evidence_file_name")
    val evidenceFileName: String? = null,

    @ColumnInfo(name = "evidence_relative_path")
    val evidenceRelativePath: String? = null,

    @ColumnInfo(name = "evidence_mime_type")
    val evidenceMimeType: String? = null,

    @ColumnInfo(name = "evidence_size_bytes")
    val evidenceSizeBytes: Long? = null,

    @ColumnInfo(name = "inventory_updated_count", defaultValue = "0")
    val inventoryUpdatedCount: Int = 0,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long
)
