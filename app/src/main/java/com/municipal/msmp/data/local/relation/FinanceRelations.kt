package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.FinancialTransactionEntity
import com.municipal.msmp.data.local.entity.InvoiceCreditNoteEntity
import com.municipal.msmp.data.local.entity.InvoiceEntity
import com.municipal.msmp.data.local.entity.InvoiceLineItemEntity
import com.municipal.msmp.data.local.entity.PaymentEntity
import com.municipal.msmp.data.local.entity.PaymentProofEntity
import com.municipal.msmp.data.local.entity.PaymentVerificationEntity
import com.municipal.msmp.data.local.entity.RefundRequestEntity

data class PaymentWithDetails(
    @Embedded
    val payment: PaymentEntity,

    @Relation(
        parentColumn = "paymentId",
        entityColumn = "payment_id"
    )
    val proofs: List<PaymentProofEntity>,

    @Relation(
        parentColumn = "paymentId",
        entityColumn = "payment_id"
    )
    val verifications: List<PaymentVerificationEntity>,

    @Relation(
        parentColumn = "paymentId",
        entityColumn = "payment_id"
    )
    val refundRequests: List<RefundRequestEntity>,

    @Relation(
        parentColumn = "invoice_id",
        entityColumn = "invoiceId"
    )
    val invoice: InvoiceEntity?
)

data class InvoiceWithDetails(
    @Embedded
    val invoice: InvoiceEntity,

    @Relation(
        parentColumn = "invoiceId",
        entityColumn = "invoice_id"
    )
    val lineItems: List<InvoiceLineItemEntity>,

    @Relation(
        entity = PaymentEntity::class,
        parentColumn = "invoiceId",
        entityColumn = "invoice_id"
    )
    val payments: List<PaymentWithDetails>,

    @Relation(
        parentColumn = "invoiceId",
        entityColumn = "invoice_id"
    )
    val refundRequests: List<RefundRequestEntity>,

    @Relation(
        parentColumn = "invoiceId",
        entityColumn = "invoice_id"
    )
    val transactions: List<FinancialTransactionEntity>,

    @Relation(
        parentColumn = "invoiceId",
        entityColumn = "invoice_id"
    )
    val creditNotes: List<InvoiceCreditNoteEntity>
)

data class RefundRequestWithDetails(
    @Embedded
    val refundRequest: RefundRequestEntity,

    @Relation(
        parentColumn = "payment_id",
        entityColumn = "paymentId"
    )
    val payment: PaymentEntity?,

    @Relation(
        parentColumn = "invoice_id",
        entityColumn = "invoiceId"
    )
    val invoice: InvoiceEntity?
)
