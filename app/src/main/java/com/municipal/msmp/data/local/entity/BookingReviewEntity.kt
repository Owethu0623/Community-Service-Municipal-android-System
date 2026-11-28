package com.municipal.msmp.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "booking_reviews",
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
            childColumns = ["reviewed_by_user_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["booking_id"]),
        Index(value = ["reviewed_by_user_id"])
    ]
)
data class BookingReviewEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "reviewId")
    val reviewId: Long = 0L,

    @ColumnInfo(name = "booking_id")
    val bookingId: Long,

    @ColumnInfo(name = "reviewed_by_user_id")
    val reviewedByUserId: Long,

    @ColumnInfo(name = "review_decision")
    val reviewDecision: String,

    @ColumnInfo(name = "citizen_feedback")
    val citizenFeedback: String? = null,

    @ColumnInfo(name = "internal_comments")
    val internalComments: String? = null,

    @ColumnInfo(name = "reviewed_at_epoch_millis")
    val reviewedAtEpochMillis: Long
)
