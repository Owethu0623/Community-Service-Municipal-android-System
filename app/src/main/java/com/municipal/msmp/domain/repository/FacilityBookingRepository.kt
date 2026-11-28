package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.BookingAvailabilityHold
import com.municipal.msmp.domain.model.BookingChangeDecision
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingRequirement
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingStatusHistoryItem
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.ClosureType
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityBookingActionResult
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.domain.model.FacilityCategory
import com.municipal.msmp.domain.model.FacilityDayAvailability
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.FacilityOperatingHours
import com.municipal.msmp.domain.model.RateType
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.model.UpsertFacilityInput
import kotlinx.coroutines.flow.Flow

interface FacilityBookingRepository {

    // Citizen Directory & Availability
    fun observeFacilityCategories(includeInactive: Boolean = false): Flow<List<FacilityCategory>>
    fun observeFacilities(includeInactive: Boolean = false): Flow<List<FacilityDetail>>
    fun observeFacilityById(facilityId: Long): Flow<FacilityDetail?>
    suspend fun getFacilityById(facilityId: Long): FacilityDetail?
    suspend fun getFacilityDayAvailability(facilityId: Long, dateEpochDay: Long): FacilityDayAvailability?

    // Citizen Bookings (strictly isolated by citizenUserId)
    fun observeCitizenBookings(citizenUserId: Long): Flow<List<FacilityBookingDetail>>
    fun observeCitizenBookingDetail(bookingId: Long, citizenUserId: Long): Flow<FacilityBookingDetail?>
    suspend fun getCitizenBookingDetail(bookingId: Long, citizenUserId: Long): FacilityBookingDetail?
    suspend fun submitBookingApplication(input: SubmitFacilityBookingInput): BookingSubmissionResult

    suspend fun uploadCitizenDocument(
        bookingId: Long,
        citizenUserId: Long,
        draft: StagedBookingDocumentDraft
    ): FacilityBookingActionResult

    suspend fun requestCitizenCancellation(
        bookingId: Long,
        citizenUserId: Long,
        reason: String
    ): FacilityBookingActionResult

    suspend fun requestCitizenDateTimeChange(
        bookingId: Long,
        citizenUserId: Long,
        newDateEpochDay: Long,
        newStartMinutes: Int,
        newEndMinutes: Int,
        reason: String
    ): FacilityBookingActionResult

    // Booking Officer Operations
    fun observeAllBookingsOperational(): Flow<List<FacilityBookingDetail>>
    fun observeOperationalBookingDetail(bookingId: Long): Flow<FacilityBookingDetail?>
    fun observeActiveHolds(): Flow<List<BookingAvailabilityHold>>
    fun observeRecentBookingHistory(limit: Int = 100): Flow<List<BookingStatusHistoryItem>>

    suspend fun reviewBookingApplication(
        bookingId: Long,
        officerUserId: Long,
        decision: BookingReviewDecision,
        citizenFeedback: String?,
        internalComments: String?
    ): FacilityBookingActionResult

    suspend fun placeTemporaryAvailabilityHold(
        facilityId: Long,
        bookingId: Long?,
        officerUserId: Long,
        dateEpochDay: Long,
        startMinutes: Int,
        endMinutes: Int,
        reason: String,
        durationHours: Int = 48
    ): FacilityBookingActionResult

    suspend fun releaseAvailabilityHold(
        holdId: Long,
        officerUserId: Long
    ): FacilityBookingActionResult

    suspend fun reviewChangeOrCancellationRequest(
        cancellationId: Long,
        officerUserId: Long,
        decision: BookingChangeDecision,
        decisionNotes: String?
    ): FacilityBookingActionResult

    // Finance Integration Hook (Batch 9 preparation)
    suspend fun requestDemoInvoice(
        bookingId: Long,
        officerUserId: Long
    ): FacilityBookingActionResult

    suspend fun financeVerifyPaymentDemo(
        bookingId: Long,
        actingUserId: Long
    ): FacilityBookingActionResult

    // Facility Administration (Booking Officer & Administrator)
    suspend fun upsertFacility(
        actingUserId: Long,
        input: UpsertFacilityInput
    ): FacilityBookingActionResult

    suspend fun setFacilityActiveAndAvailability(
        actingUserId: Long,
        facilityId: Long,
        isActive: Boolean,
        availabilityStatus: FacilityAvailabilityStatus
    ): FacilityBookingActionResult

    suspend fun updateFacilityOperatingHours(
        actingUserId: Long,
        facilityId: Long,
        hours: List<FacilityOperatingHours>
    ): FacilityBookingActionResult

    suspend fun addFacilityClosure(
        actingUserId: Long,
        facilityId: Long,
        closureType: ClosureType,
        title: String,
        reason: String,
        startDateEpochDay: Long,
        endDateEpochDay: Long
    ): FacilityBookingActionResult

    suspend fun deactivateFacilityClosure(
        actingUserId: Long,
        closureId: Long
    ): FacilityBookingActionResult

    suspend fun upsertFacilityCategory(
        actingUserId: Long,
        categoryId: Long?,
        categoryCode: String,
        name: String,
        description: String
    ): FacilityBookingActionResult

    suspend fun addOrUpdateFacilityRate(
        actingUserId: Long,
        facilityId: Long,
        rateId: Long?,
        rateName: String,
        rateType: RateType,
        amountCents: Long,
        notes: String?
    ): FacilityBookingActionResult

    suspend fun deactivateFacilityRate(
        actingUserId: Long,
        rateId: Long
    ): FacilityBookingActionResult

    suspend fun addOrUpdateBookingRequirement(
        actingUserId: Long,
        facilityId: Long,
        requirementId: Long?,
        title: String,
        description: String,
        isMandatory: Boolean,
        requiresDocumentUpload: Boolean
    ): FacilityBookingActionResult

    suspend fun deactivateBookingRequirement(
        actingUserId: Long,
        requirementId: Long
    ): FacilityBookingActionResult
}
