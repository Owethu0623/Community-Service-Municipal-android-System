package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [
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
            childColumns = ["payer_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recorded_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["payment_reference"], unique = true),
        Index(value = ["invoice_id"]),
        Index(value = ["booking_id"]),
        Index(value = ["payer_user_id"]),
        Index(value = ["recorded_by_user_id"]),
        Index(value = ["verification_status"]),
        Index(value = ["payment_date_epoch_day"])
    ]
)
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "paymentId")
    val paymentId: Long = 0L,

    @ColumnInfo(name = "payment_reference")
    val paymentReference: String,

    @ColumnInfo(name = "invoice_id")
    val invoiceId: Long,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long? = null,

    @ColumnInfo(name = "payer_user_id")
    val payerUserId: Long,

    @ColumnInfo(name = "recorded_by_user_id")
    val recordedByUserId: Long,

    @ColumnInfo(name = "amount_cents")
    val amountCents: Long,

    @ColumnInfo(name = "payment_date_epoch_day")
    val paymentDateEpochDay: Long,

    @ColumnInfo(name = "payment_method", defaultValue = "EFT_BANK_TRANSFER")
    val paymentMethod: String = "EFT_BANK_TRANSFER",

    @ColumnInfo(name = "verification_status", defaultValue = "PENDING_VERIFICATION")
    val verificationStatus: String = "PENDING_VERIFICATION",

    @ColumnInfo(name = "is_underpayment", defaultValue = "0")
    val isUnderpayment: Boolean = false,

    @ColumnInfo(name = "is_overpayment", defaultValue = "0")
    val isOverpayment: Boolean = false,

    @ColumnInfo(name = "overpayment_cents", defaultValue = "0")
    val overpaymentCents: Long = 0L,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "recorded_at_epoch_millis")
    val recordedAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
