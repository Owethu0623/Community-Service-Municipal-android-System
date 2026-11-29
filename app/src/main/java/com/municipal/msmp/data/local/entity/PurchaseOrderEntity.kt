package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "purchase_orders",
    foreignKeys = [
        ForeignKey(
            entity = ProcurementRequestEntity::class,
            parentColumns = ["procurementRequestId"],
            childColumns = ["procurement_request_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SupplierEntity::class,
            parentColumns = ["supplierId"],
            childColumns = ["supplier_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = SupplierQuotationEntity::class,
            parentColumns = ["quotationId"],
            childColumns = ["selected_quotation_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = DepartmentEntity::class,
            parentColumns = ["departmentId"],
            childColumns = ["department_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["authorised_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = FinanceAuditEntity::class,
            parentColumns = ["auditId"],
            childColumns = ["finance_audit_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["finance_prepared_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["po_number"], unique = true),
        Index(value = ["procurement_request_id"]),
        Index(value = ["supplier_id"]),
        Index(value = ["selected_quotation_id"]),
        Index(value = ["department_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["authorised_by_user_id"]),
        Index(value = ["po_status"]),
        Index(value = ["finance_handoff_status"]),
        Index(value = ["finance_audit_id"]),
        Index(value = ["finance_prepared_by_user_id"])
    ]
)
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "purchaseOrderId")
    val purchaseOrderId: Long = 0L,

    @ColumnInfo(name = "po_number")
    val poNumber: String,

    @ColumnInfo(name = "procurement_request_id")
    val procurementRequestId: Long,

    @ColumnInfo(name = "supplier_id")
    val supplierId: Long,

    @ColumnInfo(name = "selected_quotation_id")
    val selectedQuotationId: Long? = null,

    @ColumnInfo(name = "department_id")
    val departmentId: Long,

    @ColumnInfo(name = "order_date_epoch_day")
    val orderDateEpochDay: Long,

    @ColumnInfo(name = "expected_delivery_epoch_day")
    val expectedDeliveryEpochDay: Long,

    @ColumnInfo(name = "total_amount_cents")
    val totalAmountCents: Long,

    @ColumnInfo(name = "po_status", defaultValue = "DRAFT_PENDING_APPROVAL")
    val poStatus: String = "DRAFT_PENDING_APPROVAL",

    @ColumnInfo(name = "delivery_address")
    val deliveryAddress: String,

    @ColumnInfo(name = "payment_terms")
    val paymentTerms: String = "30 Days from Verified Statement",

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "authorised_by_user_id")
    val authorisedByUserId: Long? = null,

    @ColumnInfo(name = "authorised_at_epoch_millis")
    val authorisedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "supplier_invoice_number")
    val supplierInvoiceNumber: String? = null,

    @ColumnInfo(name = "supplier_invoice_amount_cents")
    val supplierInvoiceAmountCents: Long? = null,

    @ColumnInfo(name = "finance_handoff_status", defaultValue = "NOT_READY")
    val financeHandoffStatus: String = "NOT_READY",

    @ColumnInfo(name = "finance_audit_id")
    val financeAuditId: Long? = null,

    @ColumnInfo(name = "finance_prepared_by_user_id")
    val financePreparedByUserId: Long? = null,

    @ColumnInfo(name = "finance_prepared_at_epoch_millis")
    val financePreparedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "finance_notes")
    val financeNotes: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
