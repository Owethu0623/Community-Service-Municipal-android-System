package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Formal Credit Note / Reversal ledger record against an issued invoice.
 * Preserves immutable invoice and payment history rather than deleting records.
 */
@Entity(
    tableName = "invoice_credit_notes",
    foreignKeys = [
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["invoiceId"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["credit_note_number"], unique = true),
        Index(value = ["invoice_id"]),
        Index(value = ["created_by_user_id"])
    ]
)
data class InvoiceCreditNoteEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "creditNoteId")
    val creditNoteId: Long = 0L,

    @ColumnInfo(name = "credit_note_number")
    val creditNoteNumber: String,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "is_full_reversal", defaultValue = "0")
    val isFullReversal: Boolean = false,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long
)
