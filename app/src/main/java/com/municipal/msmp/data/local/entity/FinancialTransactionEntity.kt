package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "financial_transactions",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["invoiceId"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["paymentId"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = RefundRequestEntity::class,
            parentColumns = ["refundRequestId"],
            childColumns = ["refund_request_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["transaction_reference"], unique = true),
        Index(value = ["invoice_id"]),
        Index(value = ["payment_id"]),
        Index(value = ["refund_request_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["occurred_at_epoch_day"])
    ]
)
data class FinancialTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "transactionId")
    val transactionId: Long = 0L,

    @ColumnInfo(name = "transaction_reference")
    val transactionReference: String,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "payment_id")
    val paymentId: Long? = null,

    @ColumnInfo(name = "refund_request_id")
    val refundRequestId: Long? = null,

    @ColumnInfo(name = "entry_type")
    val entryType: String,

    @ColumnInfo(name = "debit_credit")
    val debitCredit: String,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "occurred_at_epoch_day")
    val occurredAtEpochDay: Long,

    @ColumnInfo(name = "occurred_at_epoch_millis")
    val occurredAtEpochMillis: Long
)
