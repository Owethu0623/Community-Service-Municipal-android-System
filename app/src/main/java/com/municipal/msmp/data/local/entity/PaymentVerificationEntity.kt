package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_verifications",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["paymentId"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["invoiceId"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["verified_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["payment_id"]),
        Index(value = ["invoice_id"]),
        Index(value = ["verified_by_user_id"])
    ]
)
data class PaymentVerificationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "verificationId")
    val verificationId: Long = 0L,

    @ColumnInfo(name = "payment_id")
    val paymentId: Long,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "verified_by_user_id")
    val verifiedByUserId: Long,

    @ColumnInfo(name = "decision")
    val decision: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "verified_at_epoch_millis")
    val verifiedAtEpochMillis: Long
)
