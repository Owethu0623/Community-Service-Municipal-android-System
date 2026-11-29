package com.municipal.msmp.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FacilityAvailabilityStatus(
    val code: String,
    val displayName: String,
    val allowsBooking: Boolean
) {
    AVAILABLE("AVAILABLE", "Available", true),
    LIMITED("LIMITED", "Limited Availability", true),
    MAINTENANCE("MAINTENANCE", "Under Maintenance", false),
    CLOSED("CLOSED", "Temporarily Closed", false);

    companion object {
        fun fromCode(code: String): FacilityAvailabilityStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UNAVAILABLE_FALLBACK

        private val UNAVAILABLE_FALLBACK = CLOSED
    }
}

enum class ClosureType(val code: String, val displayName: String) {
    MAINTENANCE("MAINTENANCE", "Scheduled Maintenance"),
    OFFICIAL_CLOSURE("OFFICIAL_CLOSURE", "Official Municipal Closure");

    companion object {
        fun fromCode(code: String): ClosureType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OFFICIAL_CLOSURE
    }
}

enum class RateType(val code: String, val displayName: String) {
    HOURLY("HOURLY", "Hourly Rate"),
    HALF_DAY("HALF_DAY", "Half-Day Rate"),
    FULL_DAY("FULL_DAY", "Full-Day Rate"),
    DEPOSIT("DEPOSIT", "Security Deposit");

    companion object {
        fun fromCode(code: String): RateType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HOURLY
    }
}

/**
 * Application review workflow status (strictly separate from [BookingPaymentStatus] and [BookingConfirmationStatus]).
 */
enum class BookingApplicationStatus(
    val code: String,
    val displayName: String,
    val description: String,
    val blocksAvailability: Boolean,
    val isTerminal: Boolean,
    val allowsCitizenDocumentUpload: Boolean,
    val allowsCitizenCancellationOrChange: Boolean
) {
    DRAFT(
        code = "DRAFT",
        displayName = "Draft",
        description = "Saved locally and not yet submitted for municipal review.",
        blocksAvailability = false,
        isTerminal = false,
        allowsCitizenDocumentUpload = true,
        allowsCitizenCancellationOrChange = false
    ),
    SUBMITTED(
        code = "SUBMITTED",
        displayName = "Submitted",
        description = "Application logged and awaiting initial Booking Officer review.",
        blocksAvailability = true,
        isTerminal = false,
        allowsCitizenDocumentUpload = true,
        allowsCitizenCancellationOrChange = true
    ),
    UNDER_REVIEW(
        code = "UNDER_REVIEW",
        displayName = "Under Review",
        description = "A Booking Officer is actively assessing availability, capacity, and requirements.",
        blocksAvailability = true,
        isTerminal = false,
        allowsCitizenDocumentUpload = true,
        allowsCitizenCancellationOrChange = true
    ),
    INFORMATION_REQUIRED(
        code = "INFORMATION_REQUIRED",
        displayName = "Information Required",
        description = "Additional supporting documents or event details have been requested.",
        blocksAvailability = true,
        isTerminal = false,
        allowsCitizenDocumentUpload = true,
        allowsCitizenCancellationOrChange = true
    ),
    APPROVED(
        code = "APPROVED",
        displayName = "Approved",
        description = "Application approved by Booking Officer. Subject to Finance billing/verification before confirmation.",
        blocksAvailability = true,
        isTerminal = false,
        allowsCitizenDocumentUpload = true,
        allowsCitizenCancellationOrChange = true
    ),
    REJECTED(
        code = "REJECTED",
        displayName = "Rejected",
        description = "Application was not approved. Review officer feedback for details.",
        blocksAvailability = false,
        isTerminal = true,
        allowsCitizenDocumentUpload = false,
        allowsCitizenCancellationOrChange = false
    ),
    CANCELLED(
        code = "CANCELLED",
        displayName = "Cancelled",
        description = "Booking application or reservation has been cancelled.",
        blocksAvailability = false,
        isTerminal = true,
        allowsCitizenDocumentUpload = false,
        allowsCitizenCancellationOrChange = false
    ),
    EXPIRED(
        code = "EXPIRED",
        displayName = "Expired",
        description = "Booking application expired before required steps were completed.",
        blocksAvailability = false,
        isTerminal = true,
        allowsCitizenDocumentUpload = false,
        allowsCitizenCancellationOrChange = false
    );

    companion object {
        fun fromCode(code: String): BookingApplicationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

/**
 * Financial status prepared for Batch 9 Finance module integration.
 * Booking Officers cannot mark payments as verified.
 */
enum class BookingPaymentStatus(
    val code: String,
    val displayName: String,
    val citizenLabel: String
) {
    NOT_INVOICED("NOT_INVOICED", "Not Invoiced", "Not yet invoiced"),
    INVOICE_PENDING("INVOICE_PENDING", "Invoice Pending", "Invoice pending (Finance workflow)"),
    INVOICE_ISSUED_DEMO("INVOICE_ISSUED_DEMO", "Invoice Issued (Demo)", "Invoice issued (demo) · Awaiting payment"),
    PROOF_UPLOADED_UNVERIFIED(
        "PROOF_UPLOADED_UNVERIFIED",
        "Payment Awaiting Verification",
        "Proof uploaded · Payment awaiting Finance verification"
    ),
    PAYMENT_VERIFIED_DEMO(
        "PAYMENT_VERIFIED_DEMO",
        "Payment Verified (Demo Only)",
        "Payment verified (demo only)"
    ),
    REFUND_PENDING_FINANCE(
        "REFUND_PENDING_FINANCE",
        "Pending Finance Review (Demo)",
        "Refund pending Finance review (demo)"
    );

    companion object {
        fun fromCode(code: String): BookingPaymentStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NOT_INVOICED
    }
}

/**
 * Reservation confirmation status (separate from application review and payment).
 */
enum class BookingConfirmationStatus(
    val code: String,
    val displayName: String
) {
    NOT_CONFIRMED("NOT_CONFIRMED", "Not Confirmed"),
    AWAITING_PAYMENT_VERIFICATION("AWAITING_PAYMENT_VERIFICATION", "Booking Awaiting Confirmation"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String): BookingConfirmationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NOT_CONFIRMED
    }
}

enum class BookingDocumentType(val code: String, val displayName: String) {
    SUPPORTING_DOCUMENT("SUPPORTING_DOCUMENT", "Supporting Document"),
    PERMIT_APPLICATION("PERMIT_APPLICATION", "Permit / Event Plan"),
    PROOF_OF_PAYMENT_UNVERIFIED("PROOF_OF_PAYMENT_UNVERIFIED", "Proof of Payment (Unverified)"),
    ADDITIONAL_INFO("ADDITIONAL_INFO", "Requested Additional Info");

    companion object {
        fun fromCode(code: String): BookingDocumentType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUPPORTING_DOCUMENT
    }
}

enum class BookingReviewDecision(val code: String, val displayName: String) {
    UNDER_REVIEW("UNDER_REVIEW", "Mark Under Review"),
    INFORMATION_REQUIRED("INFORMATION_REQUIRED", "Request Additional Information"),
    APPROVED("APPROVED", "Approve Application"),
    REJECTED("REJECTED", "Reject Application"),
    INTERNAL_COMMENT("INTERNAL_COMMENT", "Internal Review Comment");

    companion object {
        fun fromCode(code: String): BookingReviewDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: UNDER_REVIEW
    }
}

enum class BookingChangeRequestType(val code: String, val displayName: String) {
    CANCELLATION("CANCELLATION", "Cancellation Request"),
    DATE_TIME_CHANGE("DATE_TIME_CHANGE", "Date / Time Change Request");

    companion object {
        fun fromCode(code: String): BookingChangeRequestType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CANCELLATION
    }
}

enum class BookingChangeDecision(val code: String, val displayName: String) {
    PENDING("PENDING", "Pending Officer Review"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String): BookingChangeDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING
    }
}

enum class BookingSlotStatus(val displayName: String) {
    AVAILABLE("Available"),
    CONFIRMED_BOOKING("Booked (Confirmed)"),
    PENDING_APPLICATION("Pending Application"),
    TEMP_HOLD("Temporary Hold"),
    CLOSED_OR_MAINTENANCE("Closed / Maintenance"),
    OUTSIDE_HOURS("Outside Operating Hours")
}

data class FacilityCategory(
    val categoryId: Long,
    val categoryCode: String,
    val name: String,
    val description: String,
    val iconKey: String,
    val displayOrder: Int,
    val isActive: Boolean,
    val isDemonstrationData: Boolean
)

data class FacilityImage(
    val imageId: Long,
    val imageTitle: String,
    val imageCaption: String,
    val relativeStoragePath: String?,
    val placeholderKey: String,
    val displayOrder: Int,
    val isDemonstrationData: Boolean
)

data class FacilityOperatingHours(
    val operatingHoursId: Long,
    val dayOfWeek: Int,
    val isClosed: Boolean,
    val openTimeMinutes: Int,
    val closeTimeMinutes: Int
) {
    val dayLabel: String
        get() = DayOfWeek.of(dayOfWeek.coerceIn(1, 7)).name
            .lowercase(Locale.US)
            .replaceFirstChar { it.titlecase(Locale.US) }

    val formattedHours: String
        get() = if (isClosed) {
            "Closed"
        } else {
            "${formatTimeMinutes(openTimeMinutes)} – ${formatTimeMinutes(closeTimeMinutes)}"
        }
}

data class FacilityClosure(
    val closureId: Long,
    val facilityId: Long,
    val closureType: ClosureType,
    val title: String,
    val reason: String,
    val startDateEpochDay: Long,
    val endDateEpochDay: Long,
    val isActive: Boolean
)

data class FacilityRate(
    val rateId: Long,
    val rateName: String,
    val rateType: RateType,
    val amountCents: Long,
    val currencyCode: String,
    val notes: String?,
    val isActive: Boolean,
    val isDemonstrationData: Boolean
) {
    val formattedAmount: String get() = formatCurrencyCents(amountCents, currencyCode)
}

data class BookingRequirement(
    val requirementId: Long,
    val requirementCode: String,
    val title: String,
    val description: String,
    val isMandatory: Boolean,
    val requiresDocumentUpload: Boolean,
    val displayOrder: Int,
    val isActive: Boolean
)

data class FacilityDetail(
    val facilityId: Long,
    val facilityCode: String,
    val category: FacilityCategory,
    val name: String,
    val description: String,
    val physicalAddress: String,
    val suburbOrArea: String,
    val municipalWard: String?,
    val capacity: Int,
    val features: List<String>,
    val featuresSummary: String,
    val availabilityStatus: FacilityAvailabilityStatus,
    val isActive: Boolean,
    val isDemonstrationData: Boolean,
    val images: List<FacilityImage>,
    val operatingHours: List<FacilityOperatingHours>,
    val activeClosures: List<FacilityClosure>,
    val rates: List<FacilityRate>,
    val requirements: List<BookingRequirement>
) {
    val canAcceptNewBookings: Boolean
        get() = isActive && availabilityStatus.allowsBooking

    val primaryHourlyRateCents: Long
        get() = rates.firstOrNull { it.isActive && it.rateType == RateType.HOURLY }?.amountCents ?: 0L

    val rateSummary: String
        get() = rates.firstOrNull { it.isActive && it.rateType == RateType.HOURLY }
            ?.let { "${it.formattedAmount}/hr (Demo)" }
            ?: "Tariff on application"
}

data class TimeSlotAvailability(
    val startMinutes: Int,
    val endMinutes: Int,
    val status: BookingSlotStatus,
    val label: String
) {
    val isBookable: Boolean get() = status == BookingSlotStatus.AVAILABLE
}

data class FacilityDayAvailability(
    val facility: FacilityDetail,
    val dateEpochDay: Long,
    val isPastDate: Boolean,
    val operatingHoursForDay: FacilityOperatingHours?,
    val activeClosuresForDay: List<FacilityClosure>,
    val activeHoldsForDay: List<BookingAvailabilityHold>,
    val slots: List<TimeSlotAvailability>
) {
    val isDayBlocked: Boolean
        get() = isPastDate ||
            !facility.canAcceptNewBookings ||
            operatingHoursForDay == null ||
            operatingHoursForDay.isClosed ||
            activeClosuresForDay.isNotEmpty()
}

data class BookingDocument(
    val documentId: Long,
    val documentType: BookingDocumentType,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String?,
    val uploadedAtEpochMillis: Long
)

data class BookingStatusHistoryItem(
    val historyId: Long,
    val previousStatus: BookingApplicationStatus?,
    val newStatus: BookingApplicationStatus,
    val changeReason: String,
    val isCitizenVisible: Boolean,
    val changedAtEpochMillis: Long
)

data class BookingReviewItem(
    val reviewId: Long,
    val reviewedByUserId: Long,
    val reviewDecision: BookingReviewDecision,
    val citizenFeedback: String?,
    val internalComments: String?,
    val reviewedAtEpochMillis: Long
)

data class BookingAvailabilityHold(
    val holdId: Long,
    val facilityId: Long,
    val bookingId: Long?,
    val holdDateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val reason: String,
    val isActive: Boolean,
    val expiresAtEpochMillis: Long,
    val createdAtEpochMillis: Long
)

data class BookingCancellationRequest(
    val cancellationId: Long,
    val bookingId: Long,
    val requestType: BookingChangeRequestType,
    val reason: String,
    val previousDateEpochDay: Long,
    val previousStartTimeMinutes: Int,
    val previousEndTimeMinutes: Int,
    val requestedDateEpochDay: Long?,
    val requestedStartTimeMinutes: Int?,
    val requestedEndTimeMinutes: Int?,
    val reviewDecision: BookingChangeDecision,
    val refundStatusLabel: String,
    val officerUserId: Long?,
    val decisionNotes: String?,
    val requestedAtEpochMillis: Long,
    val decisionAtEpochMillis: Long?
)

data class BookingRequirementResponseItem(
    val responseId: Long,
    val requirementId: Long,
    val requirementTitle: String,
    val isAcknowledged: Boolean,
    val applicantNotes: String?
)

/**
 * Citizen-safe or officer view of a facility booking application.
 * Internal review comments are populated ONLY when requested by authorized operational roles.
 */
data class FacilityBookingDetail(
    val bookingId: Long,
    val bookingReference: String,
    val facilityId: Long,
    val facilityNameSnapshot: String,
    val facilityAddressSnapshot: String,
    val rateSummarySnapshot: String,
    val estimatedFeeCents: Long,
    val citizenUserId: Long,
    val applicantName: String,
    val contactNumber: String,
    val emailAddress: String,
    val bookingDateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val eventType: String,
    val eventDescription: String,
    val estimatedAttendees: Int,
    val additionalRequirements: String?,
    val specialArrangements: String?,
    val applicationStatus: BookingApplicationStatus,
    val paymentStatus: BookingPaymentStatus,
    val confirmationStatus: BookingConfirmationStatus,
    val invoiceReferenceDemo: String?,
    val invoiceIssuedAtEpochMillis: Long?,
    val paymentVerifiedByFinanceDemo: Boolean,
    val officerFeedback: String?,
    val submittedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val documents: List<BookingDocument>,
    val statusHistory: List<BookingStatusHistoryItem>,
    val reviews: List<BookingReviewItem>,
    val requirementResponses: List<BookingRequirementResponseItem>,
    val activeHolds: List<BookingAvailabilityHold>,
    val changeRequests: List<BookingCancellationRequest>
) {
    val formattedFee: String get() = formatCurrencyCents(estimatedFeeCents)
    val formattedSlot: String
        get() = "${formatEpochDay(bookingDateEpochDay)} · ${formatTimeMinutes(startTimeMinutes)} – ${formatTimeMinutes(endTimeMinutes)}"
}

data class BookingDashboardStats(
    val totalApplications: Int = 0,
    val pendingApplications: Int = 0,
    val underReviewApplications: Int = 0,
    val approvedApplications: Int = 0,
    val rejectedApplications: Int = 0,
    val upcomingConfirmedBookings: Int = 0
)

data class StagedBookingDocumentDraft(
    val localId: String,
    val documentType: BookingDocumentType,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String? = null
)

data class SubmitFacilityBookingInput(
    val draftBookingId: Long? = null,
    val facilityId: Long,
    val citizenUserId: Long,
    val applicantName: String,
    val contactNumber: String,
    val emailAddress: String,
    val bookingDateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val eventType: String,
    val eventDescription: String,
    val estimatedAttendees: Int,
    val additionalRequirements: String?,
    val specialArrangements: String?,
    val acknowledgedRequirementIds: Set<Long>,
    val documents: List<StagedBookingDocumentDraft>,
    val saveAsDraft: Boolean = false
)

data class UpsertFacilityInput(
    val facilityId: Long? = null,
    val facilityCode: String,
    val categoryId: Long,
    val name: String,
    val description: String,
    val physicalAddress: String,
    val suburbOrArea: String,
    val municipalWard: String?,
    val capacity: Int,
    val featuresSummary: String,
    val availabilityStatus: FacilityAvailabilityStatus,
    val isActive: Boolean
)

sealed class BookingSubmissionResult {
    data class Success(
        val bookingId: Long,
        val bookingReference: String,
        val isDraft: Boolean
    ) : BookingSubmissionResult()

    data class Failure(val message: String) : BookingSubmissionResult()
}

sealed class FacilityBookingActionResult {
    data class Success(val message: String) : FacilityBookingActionResult()
    data class Failure(val message: String) : FacilityBookingActionResult()
}

fun formatTimeMinutes(minutes: Int): String {
    val clamped = minutes.coerceIn(0, 1440)
    val hrs = clamped / 60
    val mins = clamped % 60
    return String.format(Locale.US, "%02d:%02d", hrs, mins)
}

fun formatEpochDay(epochDay: Long): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return date.format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US))
}

fun formatCurrencyCents(cents: Long, currencyCode: String = "ZAR"): String {
    val symbol = if (currencyCode.equals("ZAR", ignoreCase = true)) "R" else currencyCode
    val sign = if (cents < 0L) "-" else ""
    val absCents = kotlin.math.abs(cents)
    val whole = absCents / 100L
    val rem = absCents % 100L
    return String.format(Locale.US, "%s%s %,d.%02d", sign, symbol, whole, rem)
}

fun slotsOverlap(startA: Int, endA: Int, startB: Int, endB: Int): Boolean {
    return startA < endB && endA > startB
}
