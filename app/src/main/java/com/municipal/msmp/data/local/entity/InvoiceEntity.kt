package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoices",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["citizen_user_id"],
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
            childColumns = ["created_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["issued_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["cancelled_by_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["invoice_number"], unique = true),
        Index(value = ["citizen_user_id"]),
        Index(value = ["booking_id"]),
        Index(value = ["created_by_user_id"]),
        Index(value = ["issued_by_user_id"]),
        Index(value = ["cancelled_by_user_id"]),
        Index(value = ["status"]),
        Index(value = ["due_date_epoch_day"])
    ]
)
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "invoiceId")
    val invoiceId: Long = 0L,

    @ColumnInfo(name = "invoice_number")
    val invoiceNumber: String,

    @ColumnInfo(name = "citizen_user_id")
    val citizenUserId: Long,

    @ColumnInfo(name = "customer_name_snapshot")
    val customerNameSnapshot: String,

    @ColumnInfo(name = "customer_email_snapshot")
    val customerEmailSnapshot: String,

    @ColumnInfo(name = "customer_phone_snapshot")
    val customerPhoneSnapshot: String,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long? = null,

    @ColumnInfo(name = "service_type", defaultValue = "FACILITY_BOOKING")
    val serviceType: String = "FACILITY_BOOKING",

    @ColumnInfo(name = "service_reference")
    val serviceReference: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "notes")
    val notes: String? = null,

    @ColumnInfo(name = "issue_date_epoch_day")
    val issueDateEpochDay: Long,

    @ColumnInfo(name = "due_date_epoch_day")
    val dueDateEpochDay: Long,

    @ColumnInfo(name = "subtotal_cents", defaultValue = "0")
    val subtotalCents: Long = 0L,

    @ColumnInfo(name = "charges_cents", defaultValue = "0")
    val chargesCents: Long = 0L,

    @ColumnInfo(name = "total_cents", defaultValue = "0")
    val totalCents: Long = 0L,

    @ColumnInfo(name = "paid_verified_cents", defaultValue = "0")
    val paidVerifiedCents: Long = 0L,

    @ColumnInfo(name = "overpayment_cents", defaultValue = "0")
    val overpaymentCents: Long = 0L,

    @ColumnInfo(name = "outstanding_balance_cents", defaultValue = "0")
    val outstandingBalanceCents: Long = 0L,

    @ColumnInfo(name = "currency_code", defaultValue = "ZAR")
    val currencyCode: String = "ZAR",

    @ColumnInfo(name = "status", defaultValue = "DRAFT")
    val status: String = "DRAFT",

    @ColumnInfo(name = "cancellation_reason")
    val cancellationReason: String? = null,

    @ColumnInfo(name = "cancelled_by_user_id")
    val cancelledByUserId: Long? = null,

    @ColumnInfo(name = "cancelled_at_epoch_millis")
    val cancelledAtEpochMillis: Long? = null,

    @ColumnInfo(name = "issued_by_user_id")
    val issuedByUserId: Long? = null,

    @ColumnInfo(name = "issued_at_epoch_millis")
    val issuedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_by_user_id")
    val createdByUserId: Long,

    @ColumnInfo(name = "is_demonstration_data", defaultValue = "0")
    val isDemonstrationData: Boolean = false,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
