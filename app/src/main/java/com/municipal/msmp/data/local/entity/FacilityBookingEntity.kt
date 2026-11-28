package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Core facility booking application entity.
 *
 * Keeps [applicationStatus], [paymentStatus], and [confirmationStatus] strictly separate,
 * preserves historical facility snapshots at submission time, and keeps internal [bookingId]
 * separate from human-readable [bookingReference] (e.g. FB-2026-00001).
 */
@Entity(
    tableName = "facility_bookings",
    foreignKeys = [
        ForeignKey(
            entity = FacilityEntity::class,
            parentColumns = ["facilityId"],
            childColumns = ["facility_id"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["citizen_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["booking_reference"], unique = true),
        Index(value = ["facility_id"]),
        Index(value = ["citizen_user_id"]),
        Index(value = ["booking_date_epoch_day"]),
        Index(value = ["application_status"]),
        Index(value = ["confirmation_status"])
    ]
)
data class FacilityBookingEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookingId")
    val bookingId: Long = 0L,

    @ColumnInfo(name = "booking_reference")
    val bookingReference: String,

    @ColumnInfo(name = "facility_id")
    val facilityId: Long,

    @ColumnInfo(name = "facility_name_snapshot")
    val facilityNameSnapshot: String,

    @ColumnInfo(name = "facility_address_snapshot")
    val facilityAddressSnapshot: String,

    @ColumnInfo(name = "rate_summary_snapshot")
    val rateSummarySnapshot: String,

    @ColumnInfo(name = "estimated_fee_cents", defaultValue = "0")
    val estimatedFeeCents: Long = 0L,

    @ColumnInfo(name = "citizen_user_id")
    val citizenUserId: Long,

    @ColumnInfo(name = "applicant_name")
    val applicantName: String,

    @ColumnInfo(name = "contact_number")
    val contactNumber: String,

    @ColumnInfo(name = "email_address")
    val emailAddress: String,

    @ColumnInfo(name = "booking_date_epoch_day")
    val bookingDateEpochDay: Long,

    @ColumnInfo(name = "start_time_minutes")
    val startTimeMinutes: Int,

    @ColumnInfo(name = "end_time_minutes")
    val endTimeMinutes: Int,

    @ColumnInfo(name = "event_type")
    val eventType: String,

    @ColumnInfo(name = "event_description")
    val eventDescription: String,

    @ColumnInfo(name = "estimated_attendees")
    val estimatedAttendees: Int,

    @ColumnInfo(name = "additional_requirements")
    val additionalRequirements: String? = null,

    @ColumnInfo(name = "special_arrangements")
    val specialArrangements: String? = null,

    @ColumnInfo(name = "application_status", defaultValue = "SUBMITTED")
    val applicationStatus: String = "SUBMITTED",

    @ColumnInfo(name = "payment_status", defaultValue = "NOT_INVOICED")
    val paymentStatus: String = "NOT_INVOICED",

    @ColumnInfo(name = "confirmation_status", defaultValue = "NOT_CONFIRMED")
    val confirmationStatus: String = "NOT_CONFIRMED",

    @ColumnInfo(name = "invoice_reference_demo")
    val invoiceReferenceDemo: String? = null,

    @ColumnInfo(name = "invoice_issued_at_epoch_millis")
    val invoiceIssuedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "payment_verified_by_finance_demo", defaultValue = "0")
    val paymentVerifiedByFinanceDemo: Boolean = false,

    @ColumnInfo(name = "officer_feedback")
    val officerFeedback: String? = null,

    @ColumnInfo(name = "submitted_at_epoch_millis")
    val submittedAtEpochMillis: Long? = null,

    @ColumnInfo(name = "created_at_epoch_millis")
    val createdAtEpochMillis: Long,

    @ColumnInfo(name = "updated_at_epoch_millis")
    val updatedAtEpochMillis: Long
)
