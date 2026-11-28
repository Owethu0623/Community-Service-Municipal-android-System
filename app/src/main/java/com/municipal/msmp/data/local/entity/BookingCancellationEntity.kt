package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_cancellations",
    foreignKeys = [
        ForeignKey(
            entity = FacilityBookingEntity::class,
            parentColumns = ["bookingId"],
            childColumns = ["booking_id"],
            onDelete = ForeignKey.CASCADE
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
            childColumns = ["officer_user_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["booking_id"]),
        Index(value = ["requested_by_user_id"]),
        Index(value = ["officer_user_id"])
    ]
)
data class BookingCancellationEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "cancellationId")
    val cancellationId: Long = 0L,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long,

    @ColumnInfo(name = "requested_by_user_id")
    val requestedByUserId: Long,

    @ColumnInfo(name = "request_type")
    val requestType: String,

    @ColumnInfo(name = "reason")
    val reason: String,

    @ColumnInfo(name = "previous_date_epoch_day")
    val previousDateEpochDay: Long,

    @ColumnInfo(name = "previous_start_time_minutes")
    val previousStartTimeMinutes: Int,

    @ColumnInfo(name = "previous_end_time_minutes")
    val previousEndTimeMinutes: Int,

    @ColumnInfo(name = "requested_date_epoch_day")
    val requestedDateEpochDay: Long? = null,

    @ColumnInfo(name = "requested_start_time_minutes")
    val requestedStartTimeMinutes: Int? = null,

    @ColumnInfo(name = "requested_end_time_minutes")
    val requestedEndTimeMinutes: Int? = null,

    @ColumnInfo(name = "review_decision", defaultValue = "PENDING")
    val reviewDecision: String = "PENDING",

    @ColumnInfo(name = "refund_status_label", defaultValue = "NONE")
    val refundStatusLabel: String = "NONE",

    @ColumnInfo(name = "officer_user_id")
    val officerUserId: Long? = null,

    @ColumnInfo(name = "decision_notes")
    val decisionNotes: String? = null,

    @ColumnInfo(name = "requested_at_epoch_millis")
    val requestedAtEpochMillis: Long,

    @ColumnInfo(name = "decision_at_epoch_millis")
    val decisionAtEpochMillis: Long? = null
)
