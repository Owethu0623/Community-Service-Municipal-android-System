package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "supplier_quotations",
    foreignKeys = [
        ForeignKey(
            entity = ProcurementRequestEntity::class,
            parentColumns = ["procurementRequestId"],
            childColumns = ["procurement_request_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["supplierId"],
            childColumns = ["supplier_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["procurement_request_id"]),
        Index(value = ["supplier_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["evaluation_status"]),
        Index(value = ["quotation_reference"])
    ]
)
data class SupplierQuotationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "quotationId")
    val quotationId: Long = 0L,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "supplier_id")
    val supplierId: Long,

    @ColumnInfo(name = "quotation_reference")
    val quotationReference: String,

    @ColumnInfo(name = "quoted_total_cents")
    val quotedTotalCents: Long,

    @ColumnInfo(name = "delivery_lead_days")
    val deliveryLeadDays: Int,

    @ColumnInfo(name = "valid_until_epoch_day")
    val validUntilEpochDay: Long,

    @ColumnInfo(name = "warranty_terms")
    val warrantyTerms: String? = null,

    @ColumnInfo(name = "compliance_notes")
    val complianceNotes: String? = null,

    @ColumnInfo(name = "document_file_name")
    val documentFileName: String? = null,

    @ColumnInfo(name = "relative_storage_path")
    val relativeStoragePath: String? = null,

    @ColumnInfo(name = "mime_type")
    val mimeType: String? = null,

    @ColumnInfo(name = "file_size_bytes")
    val fileSizeBytes: Long? = null,

    @ColumnInfo(name = "evaluation_status", defaultValue = "RECEIVED")
    val evaluationStatus: String = "RECEIVED",

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long? = null,

    @ColumnInfo(name = "received_at_epoch_millis")
    val receivedAtEpochMillis: Long
)
