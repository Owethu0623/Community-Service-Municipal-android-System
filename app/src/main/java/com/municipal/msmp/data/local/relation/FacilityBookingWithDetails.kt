package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.BookingAvailabilityHoldEntity
import com.municipal.msmp.data.local.entity.BookingCancellationEntity
import com.municipal.msmp.data.local.entity.BookingDocumentEntity
import com.municipal.msmp.data.local.entity.BookingRequirementResponseEntity
import com.municipal.msmp.data.local.entity.BookingReviewEntity
import com.municipal.msmp.data.local.entity.BookingStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FacilityBookingEntity

data class FacilityBookingWithDetails(
    @Embedded
    val booking: FacilityBookingEntity,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val documents: List<BookingDocumentEntity>,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val statusHistory: List<BookingStatusHistoryEntity>,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val reviews: List<BookingReviewEntity>,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val requirementResponses: List<BookingRequirementResponseEntity>,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val holds: List<BookingAvailabilityHoldEntity>,

    @Relation(
        parentColumn = "bookingId",
        entityColumn = "booking_id"
    )
    val cancellations: List<BookingCancellationEntity>
)
