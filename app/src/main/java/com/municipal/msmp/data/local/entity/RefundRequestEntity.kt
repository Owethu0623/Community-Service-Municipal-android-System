package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "refund_requests",
    foreignKeys = [
        ForeignKey(
            entity = PaymentEntity::class,
            parentColumns = ["paymentId"],
            childColumns = ["payment_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = InvoiceEntity::class,
            parentColumns = ["invoiceId"],
            childColumns = ["invoice_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["requested_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["refund_reference"], unique = true),
        Index(value = ["payment_id"]),
        Index(value = ["invoice_id"]),
        Index(value = ["booking_id"]),
        Index(value = ["requested_by_user_id"]),
        Index(value = ["reviewed_by_user_id"]),
        Index(value = ["refund_status"])
    ]
)
data class RefundRequestEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "refundRequestId")
    val refundRequestId: Long = 0L,

    @ColumnInfo(name = "refund_reference")
    val refundReference: String,

    @ColumnInfo(name = "payment_id")
    val paymentId: Long,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long? = null,

    @ColumnInfo(name = "requested_by_user_id")
    val requestedByUserId: Long,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "refund_status", defaultValue = "REQUESTED")
    val refundStatus: String = "REQUESTED",

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long? = null,

    @ColumnInfo(name = "review_notes")
    val reviewNotes: String? = null,

    @ColumnInfo(name = "processing_reference")
    val processingReference: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "requested_at_epoch_millis")
    val requestedAtEpochMillis: Long,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "processed_at_epoch_millis")
    val processedAtEpochMillis: Long? = null
)
