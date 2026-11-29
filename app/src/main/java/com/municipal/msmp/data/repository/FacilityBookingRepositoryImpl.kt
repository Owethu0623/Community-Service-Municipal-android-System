package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.BookingAvailabilityHoldEntity
import com.municipal.msmp.data.local.entity.BookingCancellationEntity
import com.municipal.msmp.data.local.entity.BookingDocumentEntity
import com.municipal.msmp.data.local.entity.BookingRequirementEntity
import com.municipal.msmp.data.local.entity.BookingRequirementResponseEntity
import com.municipal.msmp.data.local.entity.BookingReviewEntity
import com.municipal.msmp.data.local.entity.BookingStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FacilityBookingEntity
import com.municipal.msmp.data.local.entity.FacilityCategoryEntity
import com.municipal.msmp.data.local.entity.FacilityClosureEntity
import com.municipal.msmp.data.local.entity.FacilityEntity
import com.municipal.msmp.data.local.entity.FacilityImageEntity
import com.municipal.msmp.data.local.entity.FacilityOperatingHoursEntity
import com.municipal.msmp.data.local.entity.FacilityRateEntity
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.data.local.entity.FinancialTransactionEntity
import com.municipal.msmp.data.local.entity.InvoiceEntity
import com.municipal.msmp.data.local.entity.InvoiceLineItemEntity
import com.municipal.msmp.data.local.entity.PaymentEntity
import com.municipal.msmp.data.local.entity.PaymentProofEntity
import com.municipal.msmp.data.local.entity.PaymentVerificationEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.relation.FacilityBookingWithDetails
import com.municipal.msmp.data.local.relation.FacilityWithDetails
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingAvailabilityHold
import com.municipal.msmp.domain.model.BookingCancellationRequest
import com.municipal.msmp.domain.model.BookingChangeDecision
import com.municipal.msmp.domain.model.BookingChangeRequestType
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingDocument
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.BookingRequirement
import com.municipal.msmp.domain.model.BookingRequirementResponseItem
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingReviewItem
import com.municipal.msmp.domain.model.BookingSlotStatus
import com.municipal.msmp.domain.model.BookingStatusHistoryItem
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.ClosureType
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityBookingActionResult
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.domain.model.FacilityCategory
import com.municipal.msmp.domain.model.FacilityClosure
import com.municipal.msmp.domain.model.FacilityDayAvailability
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.FacilityImage
import com.municipal.msmp.domain.model.FacilityOperatingHours
import com.municipal.msmp.domain.model.FacilityRate
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RateType
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.model.TimeSlotAvailability
import com.municipal.msmp.domain.model.UpsertFacilityInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.domain.model.slotsOverlap
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import java.time.LocalDate
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FacilityBookingRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : FacilityBookingRepository {

    override fun observeFacilityCategories(includeInactive: Boolean): Flow<List<FacilityCategory>> = flow {
        seeder.seedFoundationIfNeeded()
        val source = if (includeInactive) {
            database.facilityCategoryDao().observeAllCategories()
        } else {
            database.facilityCategoryDao().observeActiveCategories()
        }
        emitAll(source.map { list -> list.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    override fun observeFacilities(includeInactive: Boolean): Flow<List<FacilityDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        val source = if (includeInactive) {
            database.facilityDao().observeAllFacilitiesWithDetails()
        } else {
            database.facilityDao().observeActiveFacilitiesWithDetails()
        }
        emitAll(source.map { list -> list.map { it.toDomain() } })
    }.flowOn(Dispatchers.IO)

    override fun observeFacilityById(facilityId: Long): Flow<FacilityDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.facilityDao()
                .observeFacilityWithDetailsById(facilityId)
                .map { it?.toDomain() }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun getFacilityById(facilityId: Long): FacilityDetail? =
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
            database.facilityDao().getFacilityWithDetailsById(facilityId)?.toDomain()
        }

    override suspend fun getFacilityDayAvailability(
        facilityId: Long,
        dateEpochDay: Long
    ): FacilityDayAvailability? = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val facilityWithDetails = database.facilityDao().getFacilityWithDetailsById(facilityId)
            ?: return@withContext null
        val facility = facilityWithDetails.toDomain()
        val now = System.currentTimeMillis()
        val todayEpochDay = LocalDate.now().toEpochDay()
        val isPast = dateEpochDay < todayEpochDay
        val dayOfWeek = LocalDate.ofEpochDay(dateEpochDay).dayOfWeek.value
        val hoursForDay = facility.operatingHours.firstOrNull { it.dayOfWeek == dayOfWeek }
        val activeClosures = database.facilityClosureDao().getActiveClosuresOnDate(facilityId, dateEpochDay)
            .map { it.toDomain() }
        val bookings = database.facilityBookingDao().getActiveBookingsForFacilityOnDate(facilityId, dateEpochDay)
        val holds = database.bookingAvailabilityHoldDao()
            .getActiveHoldsForFacilityOnDate(facilityId, dateEpochDay, now)

        // Build hourly slots across operating hours (or standard 06:00-22:00 window if closed)
        val startHour = (hoursForDay?.openTimeMinutes ?: 480) / 60
        val endHour = ((hoursForDay?.closeTimeMinutes ?: 1200) / 60).coerceAtLeast(startHour + 1)
        val slots = (startHour until endHour).map { hour ->
            val slotStart = hour * 60
            val slotEnd = (hour + 1) * 60
            val label = "${formatTimeMinutes(slotStart)} – ${formatTimeMinutes(slotEnd)}"
            val status = when {
                isPast || !facility.canAcceptNewBookings -> BookingSlotStatus.CLOSED_OR_MAINTENANCE
                activeClosures.isNotEmpty() -> BookingSlotStatus.CLOSED_OR_MAINTENANCE
                hoursForDay == null || hoursForDay.isClosed -> BookingSlotStatus.OUTSIDE_HOURS
                slotStart < hoursForDay.openTimeMinutes || slotEnd > hoursForDay.closeTimeMinutes ->
                    BookingSlotStatus.OUTSIDE_HOURS
                bookings.any {
                    it.confirmationStatus == BookingConfirmationStatus.CONFIRMED.code &&
                        slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, slotStart, slotEnd)
                } -> BookingSlotStatus.CONFIRMED_BOOKING
                bookings.any {
                    slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, slotStart, slotEnd)
                } -> BookingSlotStatus.PENDING_APPLICATION
                holds.any {
                    slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, slotStart, slotEnd)
                } -> BookingSlotStatus.TEMP_HOLD
                else -> BookingSlotStatus.AVAILABLE
            }
            TimeSlotAvailability(
                startMinutes = slotStart,
                endMinutes = slotEnd,
                status = status,
                label = label
            )
        }

        FacilityDayAvailability(
            facility = facility,
            dateEpochDay = dateEpochDay,
            isPastDate = isPast,
            operatingHoursForDay = hoursForDay,
            activeClosuresForDay = activeClosures,
            activeHoldsForDay = holds.map { it.toDomain() },
            slots = slots
        )
    }

    override fun observeCitizenBookings(citizenUserId: Long): Flow<List<FacilityBookingDetail>> =
        database.facilityBookingDao()
            .observeBookingsForCitizen(citizenUserId)
            .map { rows -> rows.map { it.toDomain(includeInternalReviews = false) } }
            .flowOn(Dispatchers.IO)

    override fun observeCitizenBookingDetail(
        bookingId: Long,
        citizenUserId: Long
    ): Flow<FacilityBookingDetail?> =
        database.facilityBookingDao()
            .observeCitizenBookingWithDetailsById(bookingId = bookingId, citizenUserId = citizenUserId)
            .map { it?.toDomain(includeInternalReviews = false) }
            .flowOn(Dispatchers.IO)

    override suspend fun getCitizenBookingDetail(
        bookingId: Long,
        citizenUserId: Long
    ): FacilityBookingDetail? = withContext(Dispatchers.IO) {
        database.facilityBookingDao()
            .getCitizenBookingWithDetailsById(bookingId = bookingId, citizenUserId = citizenUserId)
            ?.toDomain(includeInternalReviews = false)
    }

    override suspend fun submitBookingApplication(
        input: SubmitFacilityBookingInput
    ): BookingSubmissionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()

        val citizen = database.userDao().getUserById(input.citizenUserId)
            ?: return@withContext BookingSubmissionResult.Failure("Citizen account could not be verified.")
        if (!citizen.isActive) {
            return@withContext BookingSubmissionResult.Failure("Only active accounts may apply for bookings.")
        }

        val facilityWithDetails = database.facilityDao().getFacilityWithDetailsById(input.facilityId)
            ?: return@withContext BookingSubmissionResult.Failure("Selected municipal facility was not found.")
        val facility = facilityWithDetails.toDomain()

        if (!facility.canAcceptNewBookings) {
            return@withContext BookingSubmissionResult.Failure(
                "This facility is currently ${facility.availabilityStatus.displayName.lowercase(Locale.US)} and cannot accept bookings."
            )
        }

        if (input.applicantName.trim().length < 2) {
            return@withContext BookingSubmissionResult.Failure("Applicant full name is required.")
        }
        if (!ValidationUtils.isValidPhoneNumber(input.contactNumber)) {
            return@withContext BookingSubmissionResult.Failure("Enter a valid contact phone number.")
        }
        if (!ValidationUtils.isValidEmail(input.emailAddress)) {
            return@withContext BookingSubmissionResult.Failure("Enter a valid email address.")
        }
        ValidationUtils.validateEventType(input.eventType)?.let {
            return@withContext BookingSubmissionResult.Failure(it)
        }
        ValidationUtils.validateEventDescription(input.eventDescription)?.let {
            return@withContext BookingSubmissionResult.Failure(it)
        }
        ValidationUtils.validateEstimatedAttendees(input.estimatedAttendees, facility.capacity)?.let {
            return@withContext BookingSubmissionResult.Failure(it)
        }

        if (!input.saveAsDraft) {
            val slotError = validateSlotAvailability(
                facility = facility,
                dateEpochDay = input.bookingDateEpochDay,
                startMinutes = input.startTimeMinutes,
                endMinutes = input.endTimeMinutes,
                excludeBookingId = input.draftBookingId
            )
            if (slotError != null) {
                return@withContext BookingSubmissionResult.Failure(slotError)
            }

            val mandatoryMissing = facility.requirements
                .filter { it.isActive && it.isMandatory && !input.acknowledgedRequirementIds.contains(it.requirementId) }
            if (mandatoryMissing.isNotEmpty()) {
                return@withContext BookingSubmissionResult.Failure(
                    "Please acknowledge all mandatory facility booking requirements before submitting."
                )
            }
        } else {
            ValidationUtils.validateBookingTimeRange(input.startTimeMinutes, input.endTimeMinutes)?.let {
                return@withContext BookingSubmissionResult.Failure(it)
            }
        }

        input.documents.forEach { doc ->
            if (!AttachmentStorageManager.isValidBookingDocumentMetadata(doc.mimeType, doc.fileSizeBytes)) {
                return@withContext BookingSubmissionResult.Failure(
                    "Document \"${doc.fileName}\" has an unsupported format or exceeds 10 MB."
                )
            }
        }

        val now = System.currentTimeMillis()
        val year = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR)
        val estimatedFeeCents = calculateEstimatedFeeCents(
            facility = facility,
            startMinutes = input.startTimeMinutes,
            endMinutes = input.endTimeMinutes
        )

        val targetStatus = if (input.saveAsDraft) {
            BookingApplicationStatus.DRAFT
        } else {
            BookingApplicationStatus.SUBMITTED
        }

        try {
            val (bookingId, reference) = database.withTransaction {
                val existingDraft = input.draftBookingId?.let { draftId ->
                    database.facilityBookingDao().getCitizenBookingById(draftId, input.citizenUserId)
                }

                if (existingDraft != null &&
                    BookingApplicationStatus.fromCode(existingDraft.applicationStatus) != BookingApplicationStatus.DRAFT &&
                    BookingApplicationStatus.fromCode(existingDraft.applicationStatus) != BookingApplicationStatus.INFORMATION_REQUIRED
                ) {
                    throw IllegalStateException("This application can no longer be edited as a draft.")
                }

                val bookingRef = existingDraft?.bookingReference ?: run {
                    val nextSeq = (database.facilityBookingDao().getMaxBookingId() ?: 0L) + 1L
                    formatBookingReference(year, nextSeq)
                }

                val savedId = if (existingDraft == null) {
                    database.facilityBookingDao().insertBooking(
                        FacilityBookingEntity(
                            bookingReference = bookingRef,
                            facilityId = facility.facilityId,
                            facilityNameSnapshot = facility.name,
                            facilityAddressSnapshot = facility.physicalAddress,
                            rateSummarySnapshot = facility.rateSummary,
                            estimatedFeeCents = estimatedFeeCents,
                            citizenUserId = input.citizenUserId,
                            applicantName = input.applicantName.trim(),
                            contactNumber = input.contactNumber.trim(),
                            emailAddress = input.emailAddress.trim(),
                            bookingDateEpochDay = input.bookingDateEpochDay,
                            startTimeMinutes = input.startTimeMinutes,
                            endTimeMinutes = input.endTimeMinutes,
                            eventType = input.eventType.trim(),
                            eventDescription = input.eventDescription.trim(),
                            estimatedAttendees = input.estimatedAttendees,
                            additionalRequirements = input.additionalRequirements?.trim()?.takeIf { it.isNotEmpty() },
                            specialArrangements = input.specialArrangements?.trim()?.takeIf { it.isNotEmpty() },
                            applicationStatus = targetStatus.code,
                            paymentStatus = BookingPaymentStatus.NOT_INVOICED.code,
                            confirmationStatus = BookingConfirmationStatus.NOT_CONFIRMED.code,
                            submittedAtEpochMillis = if (input.saveAsDraft) null else now,
                            createdAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                } else {
                    database.facilityBookingDao().updateBooking(
                        existingDraft.copy(
                            facilityNameSnapshot = facility.name,
                            facilityAddressSnapshot = facility.physicalAddress,
                            rateSummarySnapshot = facility.rateSummary,
                            estimatedFeeCents = estimatedFeeCents,
                            applicantName = input.applicantName.trim(),
                            contactNumber = input.contactNumber.trim(),
                            emailAddress = input.emailAddress.trim(),
                            bookingDateEpochDay = input.bookingDateEpochDay,
                            startTimeMinutes = input.startTimeMinutes,
                            endTimeMinutes = input.endTimeMinutes,
                            eventType = input.eventType.trim(),
                            eventDescription = input.eventDescription.trim(),
                            estimatedAttendees = input.estimatedAttendees,
                            additionalRequirements = input.additionalRequirements?.trim()?.takeIf { it.isNotEmpty() },
                            specialArrangements = input.specialArrangements?.trim()?.takeIf { it.isNotEmpty() },
                            applicationStatus = targetStatus.code,
                            submittedAtEpochMillis = if (input.saveAsDraft) existingDraft.submittedAtEpochMillis else now,
                            updatedAtEpochMillis = now
                        )
                    )
                    existingDraft.bookingId
                }

                database.facilityBookingDao().deleteRequirementResponsesForBooking(savedId)
                val responses = facility.requirements.filter { it.isActive }.map { req ->
                    BookingRequirementResponseEntity(
                        bookingId = savedId,
                        requirementId = req.requirementId,
                        requirementTitleSnapshot = req.title,
                        isAcknowledged = input.acknowledgedRequirementIds.contains(req.requirementId),
                        respondedAtEpochMillis = now
                    )
                }
                if (responses.isNotEmpty()) {
                    database.facilityBookingDao().insertRequirementResponses(responses)
                }

                input.documents.forEach { doc ->
                    database.facilityBookingDao().insertDocument(
                        BookingDocumentEntity(
                            bookingId = savedId,
                            uploadedByUserId = input.citizenUserId,
                            documentType = doc.documentType.code,
                            fileName = doc.fileName,
                            relativeStoragePath = doc.relativeStoragePath,
                            mimeType = doc.mimeType,
                            fileSizeBytes = doc.fileSizeBytes,
                            notes = doc.notes,
                            uploadedAtEpochMillis = now
                        )
                    )
                }

                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = savedId,
                        previousStatus = existingDraft?.applicationStatus,
                        newStatus = targetStatus.code,
                        changedByUserId = input.citizenUserId,
                        changeReason = if (input.saveAsDraft) {
                            "Booking application saved as draft."
                        } else {
                            "Facility booking application submitted for ${facility.name} (${formatEpochDay(input.bookingDateEpochDay)})."
                        },
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )

                if (!input.saveAsDraft) {
                    database.userAccountHistoryDao().insertHistory(
                        UserAccountHistoryEntity(
                            userId = input.citizenUserId,
                            eventType = "FACILITY_BOOKING_SUBMITTED",
                            summary = "Submitted facility booking $bookingRef for ${facility.name}",
                            createdAtEpochMillis = now
                        )
                    )
                }

                savedId to bookingRef
            }

            BookingSubmissionResult.Success(
                bookingId = bookingId,
                bookingReference = reference,
                isDraft = input.saveAsDraft
            )
        } catch (exception: Exception) {
            BookingSubmissionResult.Failure(
                exception.message ?: "Unable to save facility booking application."
            )
        }
    }

    override suspend fun uploadCitizenDocument(
        bookingId: Long,
        citizenUserId: Long,
        draft: StagedBookingDocumentDraft
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        val booking = database.facilityBookingDao().getCitizenBookingById(bookingId, citizenUserId)
            ?: return@withContext FacilityBookingActionResult.Failure(
                "Booking application not found for active citizen account."
            )

        val appStatus = BookingApplicationStatus.fromCode(booking.applicationStatus)
        if (!appStatus.allowsCitizenDocumentUpload) {
            return@withContext FacilityBookingActionResult.Failure(
                "Documents cannot be uploaded when application status is ${appStatus.displayName}."
            )
        }

        if (!AttachmentStorageManager.isValidBookingDocumentMetadata(draft.mimeType, draft.fileSizeBytes)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Unsupported document format or file exceeds 10 MB."
            )
        }

        if (draft.documentType == BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED) {
            if (appStatus != BookingApplicationStatus.APPROVED) {
                return@withContext FacilityBookingActionResult.Failure(
                    "Proof of payment can only be uploaded after the Booking Officer approves your application."
                )
            }
            if (booking.paymentStatus == BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code) {
                return@withContext FacilityBookingActionResult.Failure(
                    "Payment has already been verified by Finance."
                )
            }
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.facilityBookingDao().insertDocument(
                BookingDocumentEntity(
                    bookingId = bookingId,
                    uploadedByUserId = citizenUserId,
                    documentType = draft.documentType.code,
                    fileName = draft.fileName,
                    relativeStoragePath = draft.relativeStoragePath,
                    mimeType = draft.mimeType,
                    fileSizeBytes = draft.fileSizeBytes,
                    notes = draft.notes,
                    uploadedAtEpochMillis = now
                )
            )

            // CRITICAL RULE: Uploading proof of payment NEVER marks payment as verified or confirms booking!
            if (draft.documentType == BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED) {
                val financeDao = database.financeDao()
                val activeInvoice = financeDao.getActiveInvoiceForBooking(bookingId)
                if (activeInvoice != null && activeInvoice.status != InvoiceStatus.PAID.code) {
                    val paySeq = (financeDao.getMaxPaymentId() ?: 0L) + 1L
                    val payRef = String.format(Locale.US, "PAY-PROOF-%05d", paySeq)
                    val todayEpochDay = LocalDate.now().toEpochDay()
                    val paymentId = financeDao.insertPayment(
                        PaymentEntity(
                            paymentReference = payRef,
                            invoiceId = activeInvoice.invoiceId,
                            bookingId = bookingId,
                            payerUserId = citizenUserId,
                            recordedByUserId = citizenUserId,
                            amountCents = activeInvoice.outstandingBalanceCents.coerceAtLeast(100L),
                            paymentDateEpochDay = todayEpochDay,
                            paymentMethod = PaymentMethod.EFT_BANK_TRANSFER.code,
                            verificationStatus = PaymentVerificationStatus.PENDING_VERIFICATION.code,
                            isUnderpayment = false,
                            isOverpayment = false,
                            overpaymentCents = 0L,
                            notes = "Proof uploaded from Facility Booking detail (${draft.fileName}).",
                            isDemonstrationData = false,
                            recordedAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                    financeDao.insertPaymentProof(
                        PaymentProofEntity(
                            paymentId = paymentId,
                            uploadedByUserId = citizenUserId,
                            fileName = draft.fileName,
                            relativeStoragePath = draft.relativeStoragePath,
                            mimeType = draft.mimeType,
                            fileSizeBytes = draft.fileSizeBytes,
                            notes = draft.notes,
                            uploadedAtEpochMillis = now
                        )
                    )
                    financeDao.insertAuditLog(
                        FinanceAuditEntity(
                            entityType = "PAYMENT",
                            entityId = paymentId,
                            action = "BOOKING_PROOF_UPLOADED_UNVERIFIED",
                            actorUserId = citizenUserId,
                            actorRoleCode = UserRoleType.CITIZEN.roleCode,
                            summary = "Unverified proof $payRef uploaded for ${activeInvoice.invoiceNumber}",
                            details = "File: ${draft.fileName}. Awaiting Finance Officer verification.",
                            createdAtEpochMillis = now
                        )
                    )
                }
                database.facilityBookingDao().updateBooking(
                    booking.copy(
                        paymentStatus = BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code,
                        confirmationStatus = BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code,
                        updatedAtEpochMillis = now
                    )
                )
                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = bookingId,
                        previousStatus = booking.applicationStatus,
                        newStatus = booking.applicationStatus,
                        changedByUserId = citizenUserId,
                        changeReason = "Proof of payment uploaded (${draft.fileName}). Payment remains UNVERIFIED pending Finance Officer verification.",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )
            } else {
                val nextStatus = if (appStatus == BookingApplicationStatus.INFORMATION_REQUIRED) {
                    BookingApplicationStatus.SUBMITTED.code
                } else {
                    booking.applicationStatus
                }
                database.facilityBookingDao().updateBooking(
                    booking.copy(
                        applicationStatus = nextStatus,
                        updatedAtEpochMillis = now
                    )
                )
                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = bookingId,
                        previousStatus = booking.applicationStatus,
                        newStatus = nextStatus,
                        changedByUserId = citizenUserId,
                        changeReason = "Supporting document uploaded by citizen: ${draft.fileName}.",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        FacilityBookingActionResult.Success(
            if (draft.documentType == BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED) {
                "Proof of payment uploaded. Booking remains awaiting Finance verification."
            } else {
                "Supporting document \"${draft.fileName}\" uploaded."
            }
        )
    }

    override suspend fun requestCitizenCancellation(
        bookingId: Long,
        citizenUserId: Long,
        reason: String
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        val trimmed = reason.trim()
        if (trimmed.length < 10) {
            return@withContext FacilityBookingActionResult.Failure(
                "Please provide at least 10 characters explaining your cancellation reason."
            )
        }
        val booking = database.facilityBookingDao().getCitizenBookingById(bookingId, citizenUserId)
            ?: return@withContext FacilityBookingActionResult.Failure("Booking not found.")
        val status = BookingApplicationStatus.fromCode(booking.applicationStatus)
        if (!status.allowsCitizenCancellationOrChange) {
            return@withContext FacilityBookingActionResult.Failure(
                "Cancellation requests are not permitted in ${status.displayName} status."
            )
        }

        val now = System.currentTimeMillis()
        val refundLabel = if (booking.paymentStatus == BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code ||
            booking.paymentStatus == BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code
        ) {
            "PENDING_FINANCE_REVIEW_DEMO"
        } else {
            "NONE"
        }

        database.withTransaction {
            // Early-stage applications (SUBMITTED / INFORMATION_REQUIRED) can cancel immediately;
            // approved/under-review bookings log a formal cancellation request for officer review.
            if (status == BookingApplicationStatus.SUBMITTED || status == BookingApplicationStatus.INFORMATION_REQUIRED) {
                database.bookingCancellationDao().insertCancellationRequest(
                    BookingCancellationEntity(
                        bookingId = bookingId,
                        requestedByUserId = citizenUserId,
                        requestType = BookingChangeRequestType.CANCELLATION.code,
                        reason = trimmed,
                        previousDateEpochDay = booking.bookingDateEpochDay,
                        previousStartTimeMinutes = booking.startTimeMinutes,
                        previousEndTimeMinutes = booking.endTimeMinutes,
                        reviewDecision = BookingChangeDecision.APPROVED.code,
                        refundStatusLabel = refundLabel,
                        decisionNotes = "Cancelled prior to approval.",
                        requestedAtEpochMillis = now,
                        decisionAtEpochMillis = now
                    )
                )
                database.facilityBookingDao().updateBooking(
                    booking.copy(
                        applicationStatus = BookingApplicationStatus.CANCELLED.code,
                        confirmationStatus = BookingConfirmationStatus.CANCELLED.code,
                        updatedAtEpochMillis = now
                    )
                )
                database.bookingAvailabilityHoldDao().releaseHoldsForBooking(bookingId)
                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = bookingId,
                        previousStatus = booking.applicationStatus,
                        newStatus = BookingApplicationStatus.CANCELLED.code,
                        changedByUserId = citizenUserId,
                        changeReason = "Cancelled by citizen: $trimmed",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )
            } else {
                database.bookingCancellationDao().insertCancellationRequest(
                    BookingCancellationEntity(
                        bookingId = bookingId,
                        requestedByUserId = citizenUserId,
                        requestType = BookingChangeRequestType.CANCELLATION.code,
                        reason = trimmed,
                        previousDateEpochDay = booking.bookingDateEpochDay,
                        previousStartTimeMinutes = booking.startTimeMinutes,
                        previousEndTimeMinutes = booking.endTimeMinutes,
                        reviewDecision = BookingChangeDecision.PENDING.code,
                        refundStatusLabel = refundLabel,
                        requestedAtEpochMillis = now
                    )
                )
                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = bookingId,
                        previousStatus = booking.applicationStatus,
                        newStatus = booking.applicationStatus,
                        changedByUserId = citizenUserId,
                        changeReason = "Citizen submitted cancellation request ($refundLabel): $trimmed",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        FacilityBookingActionResult.Success(
            if (status == BookingApplicationStatus.SUBMITTED || status == BookingApplicationStatus.INFORMATION_REQUIRED) {
                "Booking ${booking.bookingReference} has been cancelled."
            } else {
                "Cancellation request logged for Booking Officer review."
            }
        )
    }

    override suspend fun requestCitizenDateTimeChange(
        bookingId: Long,
        citizenUserId: Long,
        newDateEpochDay: Long,
        newStartMinutes: Int,
        newEndMinutes: Int,
        reason: String
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        val trimmed = reason.trim()
        if (trimmed.length < 10) {
            return@withContext FacilityBookingActionResult.Failure(
                "Please provide at least 10 characters explaining the requested date or time change."
            )
        }
        val booking = database.facilityBookingDao().getCitizenBookingById(bookingId, citizenUserId)
            ?: return@withContext FacilityBookingActionResult.Failure("Booking not found.")
        val status = BookingApplicationStatus.fromCode(booking.applicationStatus)
        if (!status.allowsCitizenCancellationOrChange) {
            return@withContext FacilityBookingActionResult.Failure(
                "Date or time changes are not permitted in ${status.displayName} status."
            )
        }
        val facility = database.facilityDao().getFacilityWithDetailsById(booking.facilityId)?.toDomain()
            ?: return@withContext FacilityBookingActionResult.Failure("Facility could not be found.")

        val slotError = validateSlotAvailability(
            facility = facility,
            dateEpochDay = newDateEpochDay,
            startMinutes = newStartMinutes,
            endMinutes = newEndMinutes,
            excludeBookingId = bookingId
        )
        if (slotError != null) {
            return@withContext FacilityBookingActionResult.Failure(slotError)
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.bookingCancellationDao().insertCancellationRequest(
                BookingCancellationEntity(
                    bookingId = bookingId,
                    requestedByUserId = citizenUserId,
                    requestType = BookingChangeRequestType.DATE_TIME_CHANGE.code,
                    reason = trimmed,
                    previousDateEpochDay = booking.bookingDateEpochDay,
                    previousStartTimeMinutes = booking.startTimeMinutes,
                    previousEndTimeMinutes = booking.endTimeMinutes,
                    requestedDateEpochDay = newDateEpochDay,
                    requestedStartTimeMinutes = newStartMinutes,
                    requestedEndTimeMinutes = newEndMinutes,
                    reviewDecision = BookingChangeDecision.PENDING.code,
                    refundStatusLabel = "NONE",
                    requestedAtEpochMillis = now
                )
            )
            database.facilityBookingDao().insertStatusHistory(
                BookingStatusHistoryEntity(
                    bookingId = bookingId,
                    previousStatus = booking.applicationStatus,
                    newStatus = booking.applicationStatus,
                    changedByUserId = citizenUserId,
                    changeReason = "Citizen requested schedule change to ${formatEpochDay(newDateEpochDay)} " +
                        "${formatTimeMinutes(newStartMinutes)}–${formatTimeMinutes(newEndMinutes)}: $trimmed",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        FacilityBookingActionResult.Success("Date/time change request submitted for Booking Officer review.")
    }

    override fun observeAllBookingsOperational(): Flow<List<FacilityBookingDetail>> =
        database.facilityBookingDao()
            .observeAllBookingsWithDetails()
            .map { list -> list.map { it.toDomain(includeInternalReviews = true) } }
            .flowOn(Dispatchers.IO)

    override fun observeOperationalBookingDetail(bookingId: Long): Flow<FacilityBookingDetail?> =
        database.facilityBookingDao()
            .observeBookingWithDetailsById(bookingId)
            .map { it?.toDomain(includeInternalReviews = true) }
            .flowOn(Dispatchers.IO)

    override fun observeActiveHolds(): Flow<List<BookingAvailabilityHold>> =
        database.bookingAvailabilityHoldDao()
            .observeAllActiveHolds(System.currentTimeMillis())
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeRecentBookingHistory(limit: Int): Flow<List<BookingStatusHistoryItem>> =
        database.facilityBookingDao()
            .observeRecentStatusHistory(limit)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override suspend fun reviewBookingApplication(
        bookingId: Long,
        officerUserId: Long,
        decision: BookingReviewDecision,
        citizenFeedback: String?,
        internalComments: String?
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(officerUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only authorized Booking Officers or Administrators may review booking applications."
            )
        }
        val booking = database.facilityBookingDao().getBookingById(bookingId)
            ?: return@withContext FacilityBookingActionResult.Failure("Booking application not found.")
        val currentStatus = BookingApplicationStatus.fromCode(booking.applicationStatus)

        val cleanFeedback = citizenFeedback?.trim()?.takeIf { it.isNotEmpty() }
        val cleanInternal = internalComments?.trim()?.takeIf { it.isNotEmpty() }

        if (decision == BookingReviewDecision.REJECTED) {
            ValidationUtils.validateRejectionReason(cleanFeedback ?: "")?.let {
                return@withContext FacilityBookingActionResult.Failure(it)
            }
        }
        if (decision == BookingReviewDecision.INFORMATION_REQUIRED && (cleanFeedback == null || cleanFeedback.length < 5)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Provide a clear message explaining what additional information is required."
            )
        }

        if (decision == BookingReviewDecision.APPROVED) {
            val facility = database.facilityDao().getFacilityWithDetailsById(booking.facilityId)?.toDomain()
                ?: return@withContext FacilityBookingActionResult.Failure("Facility not found.")
            val conflictError = validateSlotAvailability(
                facility = facility,
                dateEpochDay = booking.bookingDateEpochDay,
                startMinutes = booking.startTimeMinutes,
                endMinutes = booking.endTimeMinutes,
                excludeBookingId = bookingId
            )
            if (conflictError != null) {
                return@withContext FacilityBookingActionResult.Failure(conflictError)
            }
        }

        val now = System.currentTimeMillis()
        val newAppStatus = when (decision) {
            BookingReviewDecision.UNDER_REVIEW -> BookingApplicationStatus.UNDER_REVIEW
            BookingReviewDecision.INFORMATION_REQUIRED -> BookingApplicationStatus.INFORMATION_REQUIRED
            BookingReviewDecision.APPROVED -> BookingApplicationStatus.APPROVED
            BookingReviewDecision.REJECTED -> BookingApplicationStatus.REJECTED
            BookingReviewDecision.INTERNAL_COMMENT -> currentStatus
        }

        val nextPaymentStatus = if (decision == BookingReviewDecision.APPROVED &&
            booking.paymentStatus == BookingPaymentStatus.NOT_INVOICED.code
        ) {
            BookingPaymentStatus.INVOICE_PENDING.code
        } else {
            booking.paymentStatus
        }

        val nextConfirmationStatus = when (decision) {
            BookingReviewDecision.APPROVED -> BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code
            BookingReviewDecision.REJECTED -> BookingConfirmationStatus.CANCELLED.code
            else -> booking.confirmationStatus
        }

        val historyText = when (decision) {
            BookingReviewDecision.UNDER_REVIEW -> "Application marked Under Review by Booking Officer."
            BookingReviewDecision.INFORMATION_REQUIRED -> "Additional information requested: $cleanFeedback"
            BookingReviewDecision.APPROVED ->
                "Application approved by Booking Officer. Invoice pending Finance workflow; confirmation awaits verified payment."
            BookingReviewDecision.REJECTED -> "Application rejected: $cleanFeedback"
            BookingReviewDecision.INTERNAL_COMMENT -> "Internal officer review comment recorded."
        }

        database.withTransaction {
            database.facilityBookingDao().updateBooking(
                booking.copy(
                    applicationStatus = newAppStatus.code,
                    paymentStatus = nextPaymentStatus,
                    confirmationStatus = nextConfirmationStatus,
                    officerFeedback = cleanFeedback ?: booking.officerFeedback,
                    updatedAtEpochMillis = now
                )
            )

            if (decision == BookingReviewDecision.REJECTED) {
                database.bookingAvailabilityHoldDao().releaseHoldsForBooking(bookingId)
            }

            database.facilityBookingDao().insertReview(
                BookingReviewEntity(
                    bookingId = bookingId,
                    reviewedByUserId = officerUserId,
                    reviewDecision = decision.code,
                    citizenFeedback = cleanFeedback,
                    internalComments = cleanInternal,
                    reviewedAtEpochMillis = now
                )
            )

            database.facilityBookingDao().insertStatusHistory(
                BookingStatusHistoryEntity(
                    bookingId = bookingId,
                    previousStatus = currentStatus.code,
                    newStatus = newAppStatus.code,
                    changedByUserId = officerUserId,
                    changeReason = historyText,
                    isCitizenVisible = decision != BookingReviewDecision.INTERNAL_COMMENT,
                    changedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = officerUserId,
                actionType = when (decision) {
                    BookingReviewDecision.APPROVED -> AuditActionType.BOOKING_APPROVED
                    BookingReviewDecision.REJECTED -> AuditActionType.BOOKING_REJECTED
                    else -> AuditActionType.RECORD_UPDATED
                },
                moduleCode = "MOD_03_FACILITY_BOOKING",
                recordReference = booking.bookingReference,
                summary = "Booking ${booking.bookingReference} review: ${decision.displayName}.",
                details = historyText,
                targetUserId = booking.citizenUserId,
                timestampEpochMillis = now
            )
        }

        FacilityBookingActionResult.Success("Review decision saved (${decision.displayName}).")
    }

    override suspend fun placeTemporaryAvailabilityHold(
        facilityId: Long,
        bookingId: Long?,
        officerUserId: Long,
        dateEpochDay: Long,
        startMinutes: Int,
        endMinutes: Int,
        reason: String,
        durationHours: Int
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(officerUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only authorized Booking Officers or Administrators may place availability holds."
            )
        }
        val trimmedReason = reason.trim()
        if (trimmedReason.length < 5) {
            return@withContext FacilityBookingActionResult.Failure(
                "Please enter a reason for the temporary availability hold."
            )
        }
        val facility = database.facilityDao().getFacilityWithDetailsById(facilityId)?.toDomain()
            ?: return@withContext FacilityBookingActionResult.Failure("Facility not found.")

        val slotError = validateSlotAvailability(
            facility = facility,
            dateEpochDay = dateEpochDay,
            startMinutes = startMinutes,
            endMinutes = endMinutes,
            excludeBookingId = bookingId
        )
        if (slotError != null) {
            return@withContext FacilityBookingActionResult.Failure(slotError)
        }

        val now = System.currentTimeMillis()
        val expiresAt = now + (durationHours.coerceIn(1, 168) * 3_600_000L)
        database.bookingAvailabilityHoldDao().insertHold(
            BookingAvailabilityHoldEntity(
                facilityId = facilityId,
                bookingId = bookingId,
                createdByUserId = officerUserId,
                holdDateEpochDay = dateEpochDay,
                startTimeMinutes = startMinutes,
                endTimeMinutes = endMinutes,
                reason = trimmedReason,
                isActive = true,
                expiresAtEpochMillis = expiresAt,
                createdAtEpochMillis = now
            )
        )

        FacilityBookingActionResult.Success(
            "Temporary availability hold placed for ${formatEpochDay(dateEpochDay)} ${formatTimeMinutes(startMinutes)}–${formatTimeMinutes(endMinutes)}."
        )
    }

    override suspend fun releaseAvailabilityHold(
        holdId: Long,
        officerUserId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(officerUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to release hold.")
        }
        database.bookingAvailabilityHoldDao().releaseHold(holdId)
        FacilityBookingActionResult.Success("Temporary availability hold released.")
    }

    override suspend fun reviewChangeOrCancellationRequest(
        cancellationId: Long,
        officerUserId: Long,
        decision: BookingChangeDecision,
        decisionNotes: String?
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(officerUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only authorized Booking Officers or Administrators may review change requests."
            )
        }
        val request = database.bookingCancellationDao().getById(cancellationId)
            ?: return@withContext FacilityBookingActionResult.Failure("Change request not found.")
        if (request.reviewDecision != BookingChangeDecision.PENDING.code) {
            return@withContext FacilityBookingActionResult.Failure("This change request has already been reviewed.")
        }
        val booking = database.facilityBookingDao().getBookingById(request.bookingId)
            ?: return@withContext FacilityBookingActionResult.Failure("Associated booking not found.")

        val now = System.currentTimeMillis()
        val cleanNotes = decisionNotes?.trim()?.takeIf { it.isNotEmpty() }
        val reqType = BookingChangeRequestType.fromCode(request.requestType)

        if (decision == BookingChangeDecision.APPROVED && reqType == BookingChangeRequestType.DATE_TIME_CHANGE) {
            val newDate = request.requestedDateEpochDay
            val newStart = request.requestedStartTimeMinutes
            val newEnd = request.requestedEndTimeMinutes
            if (newDate == null || newStart == null || newEnd == null) {
                return@withContext FacilityBookingActionResult.Failure("Requested schedule details are incomplete.")
            }
            val facility = database.facilityDao().getFacilityWithDetailsById(booking.facilityId)?.toDomain()
                ?: return@withContext FacilityBookingActionResult.Failure("Facility not found.")
            val conflictError = validateSlotAvailability(
                facility = facility,
                dateEpochDay = newDate,
                startMinutes = newStart,
                endMinutes = newEnd,
                excludeBookingId = booking.bookingId
            )
            if (conflictError != null) {
                return@withContext FacilityBookingActionResult.Failure(conflictError)
            }
        }

        database.withTransaction {
            database.bookingCancellationDao().updateCancellationRequest(
                request.copy(
                    reviewDecision = decision.code,
                    officerUserId = officerUserId,
                    decisionNotes = cleanNotes,
                    decisionAtEpochMillis = now
                )
            )

            if (decision == BookingChangeDecision.APPROVED) {
                when (reqType) {
                    BookingChangeRequestType.CANCELLATION -> {
                        val nextPayStatus = if (booking.paymentStatus == BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code ||
                            booking.paymentStatus == BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code
                        ) {
                            BookingPaymentStatus.REFUND_PENDING_FINANCE.code
                        } else {
                            booking.paymentStatus
                        }
                        database.facilityBookingDao().updateBooking(
                            booking.copy(
                                applicationStatus = BookingApplicationStatus.CANCELLED.code,
                                paymentStatus = nextPayStatus,
                                confirmationStatus = BookingConfirmationStatus.CANCELLED.code,
                                officerFeedback = cleanNotes ?: booking.officerFeedback,
                                updatedAtEpochMillis = now
                            )
                        )
                        database.bookingAvailabilityHoldDao().releaseHoldsForBooking(booking.bookingId)
                        database.facilityBookingDao().insertStatusHistory(
                            BookingStatusHistoryEntity(
                                bookingId = booking.bookingId,
                                previousStatus = booking.applicationStatus,
                                newStatus = BookingApplicationStatus.CANCELLED.code,
                                changedByUserId = officerUserId,
                                changeReason = "Cancellation approved by Booking Officer." +
                                    if (nextPayStatus == BookingPaymentStatus.REFUND_PENDING_FINANCE.code) {
                                        " Refund queued as pending Finance review (demo, Batch 9)."
                                    } else {
                                        ""
                                    },
                                isCitizenVisible = true,
                                changedAtEpochMillis = now
                            )
                        )
                    }

                    BookingChangeRequestType.DATE_TIME_CHANGE -> {
                        val newDate = request.requestedDateEpochDay!!
                        val newStart = request.requestedStartTimeMinutes!!
                        val newEnd = request.requestedEndTimeMinutes!!
                        database.facilityBookingDao().updateBooking(
                            booking.copy(
                                bookingDateEpochDay = newDate,
                                startTimeMinutes = newStart,
                                endTimeMinutes = newEnd,
                                officerFeedback = cleanNotes ?: booking.officerFeedback,
                                updatedAtEpochMillis = now
                            )
                        )
                        database.facilityBookingDao().insertStatusHistory(
                            BookingStatusHistoryEntity(
                                bookingId = booking.bookingId,
                                previousStatus = booking.applicationStatus,
                                newStatus = booking.applicationStatus,
                                changedByUserId = officerUserId,
                                changeReason = "Schedule change approved to ${formatEpochDay(newDate)} " +
                                    "${formatTimeMinutes(newStart)}–${formatTimeMinutes(newEnd)}.",
                                isCitizenVisible = true,
                                changedAtEpochMillis = now
                            )
                        )
                    }
                }
            } else {
                database.facilityBookingDao().insertStatusHistory(
                    BookingStatusHistoryEntity(
                        bookingId = booking.bookingId,
                        previousStatus = booking.applicationStatus,
                        newStatus = booking.applicationStatus,
                        changedByUserId = officerUserId,
                        changeReason = "${reqType.displayName} rejected by Booking Officer${cleanNotes?.let { ": $it" } ?: "."}",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        FacilityBookingActionResult.Success("${reqType.displayName} ${decision.displayName.lowercase(Locale.US)}.")
    }

    override suspend fun requestDemoInvoice(
        bookingId: Long,
        officerUserId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(officerUserId) && !hasFinanceOfficerRole(officerUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only authorized Booking Officers, Administrators, or Finance Officers may request a Finance invoice."
            )
        }
        val booking = database.facilityBookingDao().getBookingById(bookingId)
            ?: return@withContext FacilityBookingActionResult.Failure("Booking not found.")
        if (booking.applicationStatus != BookingApplicationStatus.APPROVED.code) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only approved applications can have an invoice issued."
            )
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val financeDao = database.financeDao()
        val existingInvoice = financeDao.getActiveInvoiceForBooking(bookingId)
        var resolvedInvoiceNumber = existingInvoice?.invoiceNumber ?: booking.invoiceReferenceDemo

        database.withTransaction {
            if (existingInvoice == null) {
                val invSeq = (financeDao.getMaxInvoiceId() ?: 0L) + 1L
                val invoiceNumber = String.format(Locale.US, "INV-%04d-%05d", today.year, invSeq)
                val baseFeeCents = booking.estimatedFeeCents.coerceAtLeast(10_000L)
                val invoiceId = financeDao.insertInvoice(
                    InvoiceEntity(
                        invoiceNumber = invoiceNumber,
                        citizenUserId = booking.citizenUserId,
                        customerNameSnapshot = booking.applicantName,
                        customerEmailSnapshot = booking.emailAddress,
                        customerPhoneSnapshot = booking.contactNumber,
                        bookingId = booking.bookingId,
                        serviceType = InvoiceServiceType.FACILITY_BOOKING.code,
                        serviceReference = booking.bookingReference,
                        title = "Facility Hire Invoice · ${booking.facilityNameSnapshot}",
                        notes = "Issued via Batch 6/9 integration for approved booking ${booking.bookingReference}.",
                        issueDateEpochDay = today.toEpochDay(),
                        dueDateEpochDay = today.plusDays(14L).toEpochDay(),
                        subtotalCents = baseFeeCents,
                        chargesCents = 0L,
                        totalCents = baseFeeCents,
                        paidVerifiedCents = 0L,
                        overpaymentCents = 0L,
                        outstandingBalanceCents = baseFeeCents,
                        currencyCode = "ZAR",
                        status = InvoiceStatus.ISSUED.code,
                        issuedByUserId = officerUserId,
                        issuedAtEpochMillis = now,
                        createdByUserId = officerUserId,
                        isDemonstrationData = false,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                financeDao.insertLineItems(
                    listOf(
                        InvoiceLineItemEntity(
                            invoiceId = invoiceId,
                            description = "${booking.facilityNameSnapshot} · ${booking.eventType} (${booking.bookingReference})",
                            itemType = InvoiceLineItemType.BASE_FEE.code,
                            quantity = 1,
                            unitPriceCents = baseFeeCents,
                            lineTotalCents = baseFeeCents,
                            displayOrder = 1
                        )
                    )
                )
                val txnSeq = (financeDao.getMaxTransactionId() ?: 0L) + 1L
                financeDao.insertFinancialTransaction(
                    FinancialTransactionEntity(
                        transactionReference = String.format(Locale.US, "TXN-%04d-%05d", today.year, txnSeq),
                        invoiceId = invoiceId,
                        entryType = "INVOICE_ISSUED",
                        debitCredit = "DEBIT",
                        amountCents = baseFeeCents,
                        description = "Issued booking invoice $invoiceNumber for ${booking.bookingReference}",
                        recordedByUserId = officerUserId,
                        occurredAtEpochDay = today.toEpochDay(),
                        occurredAtEpochMillis = now
                    )
                )
                financeDao.insertAuditLog(
                    FinanceAuditEntity(
                        entityType = "BOOKING_INTEGRATION",
                        entityId = invoiceId,
                        action = "BOOKING_INVOICE_REQUESTED",
                        actorUserId = officerUserId,
                        actorRoleCode = null,
                        summary = "Created & issued Finance invoice $invoiceNumber for booking ${booking.bookingReference}",
                        createdAtEpochMillis = now
                    )
                )
                resolvedInvoiceNumber = invoiceNumber
            }

            val finalRef = resolvedInvoiceNumber ?: "INV-${booking.bookingReference}"
            database.facilityBookingDao().updateBooking(
                booking.copy(
                    paymentStatus = BookingPaymentStatus.INVOICE_ISSUED_DEMO.code,
                    confirmationStatus = BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code,
                    invoiceReferenceDemo = finalRef,
                    invoiceIssuedAtEpochMillis = existingInvoice?.issuedAtEpochMillis ?: now,
                    updatedAtEpochMillis = now
                )
            )
            database.facilityBookingDao().insertStatusHistory(
                BookingStatusHistoryEntity(
                    bookingId = bookingId,
                    previousStatus = booking.applicationStatus,
                    newStatus = booking.applicationStatus,
                    changedByUserId = officerUserId,
                    changeReason = "Invoice $finalRef issued via Finance module. Awaiting payment & Finance Officer verification.",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        FacilityBookingActionResult.Success(
            "Finance invoice $resolvedInvoiceNumber issued. Payment verification remains restricted to Finance."
        )
    }

    override suspend fun financeVerifyPaymentDemo(
        bookingId: Long,
        actingUserId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Payment verification is strictly restricted to the Finance Officer workflow (Batch 9)."
            )
        }
        val booking = database.facilityBookingDao().getBookingById(bookingId)
            ?: return@withContext FacilityBookingActionResult.Failure("Booking not found.")
        if (booking.applicationStatus != BookingApplicationStatus.APPROVED.code) {
            return@withContext FacilityBookingActionResult.Failure(
                "Booking application must be approved before payment verification can confirm it."
            )
        }
        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val financeDao = database.financeDao()

        database.withTransaction {
            val activeInvoice = financeDao.getActiveInvoiceForBooking(bookingId)
            if (activeInvoice != null) {
                val pendingPayments = financeDao.getPaymentsForInvoice(activeInvoice.invoiceId)
                    .filter { it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION.code }

                if (pendingPayments.isNotEmpty()) {
                    pendingPayments.forEach { p ->
                        financeDao.updatePayment(
                            p.copy(
                                verificationStatus = PaymentVerificationStatus.VERIFIED.code,
                                updatedAtEpochMillis = now
                            )
                        )
                        financeDao.insertPaymentVerification(
                            PaymentVerificationEntity(
                                paymentId = p.paymentId,
                                invoiceId = activeInvoice.invoiceId,
                                verifiedByUserId = actingUserId,
                                decision = PaymentVerificationStatus.VERIFIED.code,
                                reason = "Verified by Finance Officer for booking ${booking.bookingReference}.",
                                verifiedAtEpochMillis = now
                            )
                        )
                        val txnSeq = (financeDao.getMaxTransactionId() ?: 0L) + 1L
                        financeDao.insertFinancialTransaction(
                            FinancialTransactionEntity(
                                transactionReference = String.format(Locale.US, "TXN-%04d-%05d", today.year, txnSeq),
                                invoiceId = activeInvoice.invoiceId,
                                paymentId = p.paymentId,
                                entryType = "PAYMENT_VERIFIED",
                                debitCredit = "CREDIT",
                                amountCents = p.amountCents,
                                description = "Verified payment ${p.paymentReference} for ${activeInvoice.invoiceNumber}",
                                recordedByUserId = actingUserId,
                                occurredAtEpochDay = today.toEpochDay(),
                                occurredAtEpochMillis = now
                            )
                        )
                    }
                } else if (activeInvoice.outstandingBalanceCents > 0L) {
                    val paySeq = (financeDao.getMaxPaymentId() ?: 0L) + 1L
                    val payRef = String.format(Locale.US, "PAY-FIN-%05d", paySeq)
                    val paymentId = financeDao.insertPayment(
                        PaymentEntity(
                            paymentReference = payRef,
                            invoiceId = activeInvoice.invoiceId,
                            bookingId = bookingId,
                            payerUserId = booking.citizenUserId,
                            recordedByUserId = actingUserId,
                            amountCents = activeInvoice.outstandingBalanceCents,
                            paymentDateEpochDay = today.toEpochDay(),
                            paymentMethod = PaymentMethod.EFT_BANK_TRANSFER.code,
                            verificationStatus = PaymentVerificationStatus.VERIFIED.code,
                            isUnderpayment = false,
                            isOverpayment = false,
                            overpaymentCents = 0L,
                            notes = "Recorded and verified by Finance Officer (simulated local booking settlement).",
                            isDemonstrationData = false,
                            recordedAtEpochMillis = now,
                            updatedAtEpochMillis = now
                        )
                    )
                    financeDao.insertPaymentVerification(
                        PaymentVerificationEntity(
                            paymentId = paymentId,
                            invoiceId = activeInvoice.invoiceId,
                            verifiedByUserId = actingUserId,
                            decision = PaymentVerificationStatus.VERIFIED.code,
                            reason = "Direct Finance verification for ${booking.bookingReference}.",
                            verifiedAtEpochMillis = now
                        )
                    )
                    val txnSeq = (financeDao.getMaxTransactionId() ?: 0L) + 1L
                    financeDao.insertFinancialTransaction(
                        FinancialTransactionEntity(
                            transactionReference = String.format(Locale.US, "TXN-%04d-%05d", today.year, txnSeq),
                            invoiceId = activeInvoice.invoiceId,
                            paymentId = paymentId,
                            entryType = "PAYMENT_VERIFIED",
                            debitCredit = "CREDIT",
                            amountCents = activeInvoice.outstandingBalanceCents,
                            description = "Verified payment $payRef for ${activeInvoice.invoiceNumber}",
                            recordedByUserId = actingUserId,
                            occurredAtEpochDay = today.toEpochDay(),
                            occurredAtEpochMillis = now
                        )
                    )
                }

                val allPayments = financeDao.getPaymentsForInvoice(activeInvoice.invoiceId)
                val paidVerified = allPayments
                    .filter { it.verificationStatus == PaymentVerificationStatus.VERIFIED.code }
                    .sumOf { it.amountCents }
                val remaining = (activeInvoice.totalCents - paidVerified).coerceAtLeast(0L)
                val overpayment = (paidVerified - activeInvoice.totalCents).coerceAtLeast(0L)
                val newStatus = if (remaining == 0L) InvoiceStatus.PAID else InvoiceStatus.PARTIALLY_PAID
                financeDao.updateInvoice(
                    activeInvoice.copy(
                        paidVerifiedCents = paidVerified,
                        outstandingBalanceCents = remaining,
                        overpaymentCents = overpayment,
                        status = newStatus.code,
                        updatedAtEpochMillis = now
                    )
                )
            }

            database.facilityBookingDao().updateBooking(
                booking.copy(
                    paymentStatus = BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code,
                    confirmationStatus = BookingConfirmationStatus.CONFIRMED.code,
                    paymentVerifiedByFinanceDemo = true,
                    updatedAtEpochMillis = now
                )
            )
            database.bookingAvailabilityHoldDao().releaseHoldsForBooking(bookingId)
            database.facilityBookingDao().insertStatusHistory(
                BookingStatusHistoryEntity(
                    bookingId = bookingId,
                    previousStatus = booking.applicationStatus,
                    newStatus = booking.applicationStatus,
                    changedByUserId = actingUserId,
                    changeReason = "Payment verified (simulated local prototype) by Finance Officer. Facility booking is now CONFIRMED.",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = actingUserId,
                actionType = AuditActionType.BOOKING_CONFIRMED,
                moduleCode = "MOD_03_FACILITY_BOOKING",
                recordReference = booking.bookingReference,
                summary = "Booking ${booking.bookingReference} confirmed after Finance payment verification.",
                details = "Confirmed via Finance Officer verification.",
                targetUserId = booking.citizenUserId,
                timestampEpochMillis = now
            )
        }

        FacilityBookingActionResult.Success("Payment verified (simulated local record) and booking confirmed.")
    }

    override suspend fun upsertFacility(
        actingUserId: Long,
        input: UpsertFacilityInput
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure(
                "Only Booking Officers or Administrators can manage facility details."
            )
        }
        if (input.name.trim().length < 3 || input.physicalAddress.trim().length < 5 || input.capacity <= 0) {
            return@withContext FacilityBookingActionResult.Failure(
                "Provide a valid facility name, physical address, and capacity greater than 0."
            )
        }

        val now = System.currentTimeMillis()
        val cleanCode = input.facilityCode.trim().uppercase(Locale.US)
        if (cleanCode.isEmpty()) {
            return@withContext FacilityBookingActionResult.Failure("Facility code is required.")
        }

        database.withTransaction {
            val existing = input.facilityId?.let { database.facilityDao().getFacilityById(it) }
            if (existing == null) {
                val facilityId = database.facilityDao().insertFacility(
                    FacilityEntity(
                        facilityCode = cleanCode,
                        categoryId = input.categoryId,
                        name = input.name.trim(),
                        description = input.description.trim(),
                        physicalAddress = input.physicalAddress.trim(),
                        suburbOrArea = input.suburbOrArea.trim(),
                        municipalWard = input.municipalWard?.trim()?.takeIf { it.isNotEmpty() },
                        capacity = input.capacity,
                        featuresSummary = input.featuresSummary.trim(),
                        availabilityStatus = input.availabilityStatus.code,
                        isActive = input.isActive,
                        isDemonstrationData = false,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                val defaultHours = (1..7).map { day ->
                    FacilityOperatingHoursEntity(
                        facilityId = facilityId,
                        dayOfWeek = day,
                        isClosed = false,
                        openTimeMinutes = 8 * 60,
                        closeTimeMinutes = 20 * 60,
                        updatedAtEpochMillis = now
                    )
                }
                database.facilityDao().upsertOperatingHours(defaultHours)
                database.facilityDao().insertImages(
                    listOf(
                        FacilityImageEntity(
                            facilityId = facilityId,
                            imageTitle = "${input.name.trim()} Overview",
                            imageCaption = "Municipal facility profile banner.",
                            placeholderKey = "HALL",
                            displayOrder = 1,
                            isDemonstrationData = false,
                            createdAtEpochMillis = now
                        )
                    )
                )
            } else {
                // Historical bookings keep snapshot fields on facility_bookings untouched!
                database.facilityDao().updateFacility(
                    existing.copy(
                        facilityCode = cleanCode,
                        categoryId = input.categoryId,
                        name = input.name.trim(),
                        description = input.description.trim(),
                        physicalAddress = input.physicalAddress.trim(),
                        suburbOrArea = input.suburbOrArea.trim(),
                        municipalWard = input.municipalWard?.trim()?.takeIf { it.isNotEmpty() },
                        capacity = input.capacity,
                        featuresSummary = input.featuresSummary.trim(),
                        availabilityStatus = input.availabilityStatus.code,
                        isActive = input.isActive,
                        updatedAtEpochMillis = now
                    )
                )
            }
        }

        FacilityBookingActionResult.Success("Facility details saved.")
    }

    override suspend fun setFacilityActiveAndAvailability(
        actingUserId: Long,
        facilityId: Long,
        isActive: Boolean,
        availabilityStatus: FacilityAvailabilityStatus
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized facility status change.")
        }
        database.facilityDao().updateFacilityActiveAndAvailability(
            facilityId = facilityId,
            isActive = isActive,
            availabilityStatus = availabilityStatus.code,
            updatedAtEpochMillis = System.currentTimeMillis()
        )
        FacilityBookingActionResult.Success("Facility status updated.")
    }

    override suspend fun updateFacilityOperatingHours(
        actingUserId: Long,
        facilityId: Long,
        hours: List<FacilityOperatingHours>
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to edit operating hours.")
        }
        hours.forEach { entry ->
            if (!entry.isClosed && entry.openTimeMinutes >= entry.closeTimeMinutes) {
                return@withContext FacilityBookingActionResult.Failure(
                    "Opening time must be earlier than closing time for ${entry.dayLabel}."
                )
            }
        }
        val now = System.currentTimeMillis()
        database.facilityDao().upsertOperatingHours(
            hours.map { entry ->
                FacilityOperatingHoursEntity(
                    operatingHoursId = entry.operatingHoursId,
                    facilityId = facilityId,
                    dayOfWeek = entry.dayOfWeek,
                    isClosed = entry.isClosed,
                    openTimeMinutes = entry.openTimeMinutes,
                    closeTimeMinutes = entry.closeTimeMinutes,
                    updatedAtEpochMillis = now
                )
            }
        )
        FacilityBookingActionResult.Success("Operating hours updated.")
    }

    override suspend fun addFacilityClosure(
        actingUserId: Long,
        facilityId: Long,
        closureType: ClosureType,
        title: String,
        reason: String,
        startDateEpochDay: Long,
        endDateEpochDay: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to schedule closures.")
        }
        if (title.trim().length < 3 || reason.trim().length < 5) {
            return@withContext FacilityBookingActionResult.Failure(
                "Provide a closure title and explanation."
            )
        }
        if (endDateEpochDay < startDateEpochDay) {
            return@withContext FacilityBookingActionResult.Failure(
                "Closure end date cannot precede start date."
            )
        }
        database.facilityClosureDao().insertClosure(
            FacilityClosureEntity(
                facilityId = facilityId,
                closureType = closureType.code,
                title = title.trim(),
                reason = reason.trim(),
                startDateEpochDay = startDateEpochDay,
                endDateEpochDay = endDateEpochDay,
                isActive = true,
                createdByUserId = actingUserId,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
        FacilityBookingActionResult.Success("${closureType.displayName} recorded.")
    }

    override suspend fun deactivateFacilityClosure(
        actingUserId: Long,
        closureId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized.")
        }
        database.facilityClosureDao().deactivateClosure(closureId)
        FacilityBookingActionResult.Success("Closure removed.")
    }

    override suspend fun upsertFacilityCategory(
        actingUserId: Long,
        categoryId: Long?,
        categoryCode: String,
        name: String,
        description: String
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to manage categories.")
        }
        if (name.trim().length < 3 || categoryCode.trim().length < 3) {
            return@withContext FacilityBookingActionResult.Failure("Category code and name are required.")
        }
        val now = System.currentTimeMillis()
        val existing = categoryId?.let { database.facilityCategoryDao().getCategoryById(it) }
        if (existing == null) {
            database.facilityCategoryDao().insertCategory(
                FacilityCategoryEntity(
                    categoryCode = categoryCode.trim().uppercase(Locale.US),
                    name = name.trim(),
                    description = description.trim(),
                    iconKey = "HALL",
                    displayOrder = 10,
                    isActive = true,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
        } else {
            database.facilityCategoryDao().updateCategory(
                existing.copy(
                    categoryCode = categoryCode.trim().uppercase(Locale.US),
                    name = name.trim(),
                    description = description.trim()
                )
            )
        }
        FacilityBookingActionResult.Success("Facility category saved.")
    }

    override suspend fun addOrUpdateFacilityRate(
        actingUserId: Long,
        facilityId: Long,
        rateId: Long?,
        rateName: String,
        rateType: RateType,
        amountCents: Long,
        notes: String?
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to update rates.")
        }
        if (rateName.trim().length < 3 || amountCents < 0L) {
            return@withContext FacilityBookingActionResult.Failure("Valid rate name and non-negative amount required.")
        }
        val now = System.currentTimeMillis()
        if (rateId == null) {
            database.facilityDao().insertRate(
                FacilityRateEntity(
                    facilityId = facilityId,
                    rateName = rateName.trim(),
                    rateType = rateType.code,
                    amountCents = amountCents,
                    currencyCode = "ZAR",
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                    isActive = true,
                    isDemonstrationData = false,
                    updatedAtEpochMillis = now
                )
            )
        } else {
            database.facilityDao().updateRate(
                FacilityRateEntity(
                    rateId = rateId,
                    facilityId = facilityId,
                    rateName = rateName.trim(),
                    rateType = rateType.code,
                    amountCents = amountCents,
                    currencyCode = "ZAR",
                    notes = notes?.trim()?.takeIf { it.isNotEmpty() },
                    isActive = true,
                    isDemonstrationData = false,
                    updatedAtEpochMillis = now
                )
            )
        }
        FacilityBookingActionResult.Success("Facility rate saved.")
    }

    override suspend fun deactivateFacilityRate(
        actingUserId: Long,
        rateId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized.")
        }
        database.facilityDao().deactivateRate(rateId, System.currentTimeMillis())
        FacilityBookingActionResult.Success("Rate archived.")
    }

    override suspend fun addOrUpdateBookingRequirement(
        actingUserId: Long,
        facilityId: Long,
        requirementId: Long?,
        title: String,
        description: String,
        isMandatory: Boolean,
        requiresDocumentUpload: Boolean
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized to update requirements.")
        }
        if (title.trim().length < 3 || description.trim().length < 5) {
            return@withContext FacilityBookingActionResult.Failure("Requirement title and description required.")
        }
        val now = System.currentTimeMillis()
        if (requirementId == null) {
            database.facilityDao().insertRequirement(
                BookingRequirementEntity(
                    facilityId = facilityId,
                    requirementCode = "REQ_${now}",
                    title = title.trim(),
                    description = description.trim(),
                    isMandatory = isMandatory,
                    requiresDocumentUpload = requiresDocumentUpload,
                    displayOrder = 10,
                    isActive = true,
                    updatedAtEpochMillis = now
                )
            )
        } else {
            database.facilityDao().updateRequirement(
                BookingRequirementEntity(
                    requirementId = requirementId,
                    facilityId = facilityId,
                    requirementCode = "REQ_$requirementId",
                    title = title.trim(),
                    description = description.trim(),
                    isMandatory = isMandatory,
                    requiresDocumentUpload = requiresDocumentUpload,
                    displayOrder = 10,
                    isActive = true,
                    updatedAtEpochMillis = now
                )
            )
        }
        FacilityBookingActionResult.Success("Booking requirement saved.")
    }

    override suspend fun deactivateBookingRequirement(
        actingUserId: Long,
        requirementId: Long
    ): FacilityBookingActionResult = withContext(Dispatchers.IO) {
        if (!hasBookingOfficerOrAdminRole(actingUserId)) {
            return@withContext FacilityBookingActionResult.Failure("Unauthorized.")
        }
        database.facilityDao().deactivateRequirement(requirementId, System.currentTimeMillis())
        FacilityBookingActionResult.Success("Requirement removed.")
    }

    private suspend fun validateSlotAvailability(
        facility: FacilityDetail,
        dateEpochDay: Long,
        startMinutes: Int,
        endMinutes: Int,
        excludeBookingId: Long?
    ): String? {
        if (!facility.canAcceptNewBookings) {
            return "This facility is currently unavailable for bookings (${facility.availabilityStatus.displayName})."
        }
        val todayEpochDay = LocalDate.now().toEpochDay()
        if (dateEpochDay < todayEpochDay) {
            return "Booking dates in the past are not permitted."
        }
        ValidationUtils.validateBookingTimeRange(startMinutes, endMinutes)?.let { return it }

        val dayOfWeek = LocalDate.ofEpochDay(dateEpochDay).dayOfWeek.value
        val hours = facility.operatingHours.firstOrNull { it.dayOfWeek == dayOfWeek }
        if (hours == null || hours.isClosed) {
            return "The facility is closed on ${LocalDate.ofEpochDay(dateEpochDay).dayOfWeek.name.lowercase(Locale.US).replaceFirstChar { it.titlecase(Locale.US) }}."
        }
        if (startMinutes < hours.openTimeMinutes || endMinutes > hours.closeTimeMinutes) {
            return "Requested times (${formatTimeMinutes(startMinutes)}–${formatTimeMinutes(endMinutes)}) fall outside operating hours (${hours.formattedHours})."
        }

        val closures = database.facilityClosureDao().getActiveClosuresOnDate(facility.facilityId, dateEpochDay)
        if (closures.isNotEmpty()) {
            val firstClosure = closures.first()
            return "Facility unavailable on ${formatEpochDay(dateEpochDay)} due to ${firstClosure.title}."
        }

        val activeBookings = database.facilityBookingDao()
            .getActiveBookingsForFacilityOnDate(facility.facilityId, dateEpochDay)
            .filter { it.bookingId != excludeBookingId }

        val confirmedConflict = activeBookings.firstOrNull {
            it.confirmationStatus == BookingConfirmationStatus.CONFIRMED.code &&
                slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, startMinutes, endMinutes)
        }
        if (confirmedConflict != null) {
            return "Selected time overlaps an already confirmed booking (${formatTimeMinutes(confirmedConflict.startTimeMinutes)}–${formatTimeMinutes(confirmedConflict.endTimeMinutes)})."
        }

        val pendingConflict = activeBookings.firstOrNull {
            slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, startMinutes, endMinutes)
        }
        if (pendingConflict != null) {
            return "Selected time overlaps an active booking application (${pendingConflict.bookingReference})."
        }

        val now = System.currentTimeMillis()
        val holds = database.bookingAvailabilityHoldDao()
            .getActiveHoldsForFacilityOnDate(facility.facilityId, dateEpochDay, now)
            .filter { it.bookingId == null || it.bookingId != excludeBookingId }
        val holdConflict = holds.firstOrNull {
            slotsOverlap(it.startTimeMinutes, it.endTimeMinutes, startMinutes, endMinutes)
        }
        if (holdConflict != null) {
            return "Selected time is temporarily held by a Booking Officer (${holdConflict.reason})."
        }

        return null
    }

    private suspend fun hasBookingOfficerOrAdminRole(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive ||
            AccountStatus.fromCode(userWithRoles.user.accountStatus) != AccountStatus.ACTIVE
        ) {
            return false
        }
        return userWithRoles.roles.any {
            val role = UserRoleType.fromCode(it.roleCode)
            role == UserRoleType.BOOKING_OFFICER ||
                role == UserRoleType.ADMINISTRATOR ||
                role == UserRoleType.DEPARTMENT_MANAGER
        }
    }

    private suspend fun hasFinanceOfficerRole(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive ||
            AccountStatus.fromCode(userWithRoles.user.accountStatus) != AccountStatus.ACTIVE
        ) {
            return false
        }
        return userWithRoles.roles.any {
            UserRoleType.fromCode(it.roleCode) == UserRoleType.FINANCE_OFFICER
        }
    }

    private fun FacilityCategoryEntity.toDomain() = FacilityCategory(
        categoryId = categoryId,
        categoryCode = categoryCode,
        name = name,
        description = description,
        iconKey = iconKey,
        displayOrder = displayOrder,
        isActive = isActive,
        isDemonstrationData = isDemonstrationData
    )

    private fun FacilityClosureEntity.toDomain() = FacilityClosure(
        closureId = closureId,
        facilityId = facilityId,
        closureType = ClosureType.fromCode(closureType),
        title = title,
        reason = reason,
        startDateEpochDay = startDateEpochDay,
        endDateEpochDay = endDateEpochDay,
        isActive = isActive
    )

    private fun BookingAvailabilityHoldEntity.toDomain() = BookingAvailabilityHold(
        holdId = holdId,
        facilityId = facilityId,
        bookingId = bookingId,
        holdDateEpochDay = holdDateEpochDay,
        startTimeMinutes = startTimeMinutes,
        endTimeMinutes = endTimeMinutes,
        reason = reason,
        isActive = isActive,
        expiresAtEpochMillis = expiresAtEpochMillis,
        createdAtEpochMillis = createdAtEpochMillis
    )

    private fun BookingStatusHistoryEntity.toDomain() = BookingStatusHistoryItem(
        historyId = historyId,
        previousStatus = previousStatus?.let { BookingApplicationStatus.fromCode(it) },
        newStatus = BookingApplicationStatus.fromCode(newStatus),
        changeReason = changeReason,
        isCitizenVisible = isCitizenVisible,
        changedAtEpochMillis = changedAtEpochMillis
    )

    private fun FacilityWithDetails.toDomain(): FacilityDetail = FacilityDetail(
        facilityId = facility.facilityId,
        facilityCode = facility.facilityCode,
        category = category.toDomain(),
        name = facility.name,
        description = facility.description,
        physicalAddress = facility.physicalAddress,
        suburbOrArea = facility.suburbOrArea,
        municipalWard = facility.municipalWard,
        capacity = facility.capacity,
        features = facility.featuresSummary.split(',').map { it.trim() }.filter { it.isNotEmpty() },
        featuresSummary = facility.featuresSummary,
        availabilityStatus = FacilityAvailabilityStatus.fromCode(facility.availabilityStatus),
        isActive = facility.isActive,
        isDemonstrationData = facility.isDemonstrationData,
        images = images.sortedBy { it.displayOrder }.map { img ->
            FacilityImage(
                imageId = img.imageId,
                imageTitle = img.imageTitle,
                imageCaption = img.imageCaption,
                relativeStoragePath = img.relativeStoragePath,
                placeholderKey = img.placeholderKey,
                displayOrder = img.displayOrder,
                isDemonstrationData = img.isDemonstrationData
            )
        },
        operatingHours = operatingHours.sortedBy { it.dayOfWeek }.map { h ->
            FacilityOperatingHours(
                operatingHoursId = h.operatingHoursId,
                dayOfWeek = h.dayOfWeek,
                isClosed = h.isClosed,
                openTimeMinutes = h.openTimeMinutes,
                closeTimeMinutes = h.closeTimeMinutes
            )
        },
        activeClosures = closures.filter { it.isActive }.sortedBy { it.startDateEpochDay }.map { it.toDomain() },
        rates = rates.filter { it.isActive }.map { r ->
            FacilityRate(
                rateId = r.rateId,
                rateName = r.rateName,
                rateType = RateType.fromCode(r.rateType),
                amountCents = r.amountCents,
                currencyCode = r.currencyCode,
                notes = r.notes,
                isActive = r.isActive,
                isDemonstrationData = r.isDemonstrationData
            )
        },
        requirements = requirements.filter { it.isActive }.sortedBy { it.displayOrder }.map { req ->
            BookingRequirement(
                requirementId = req.requirementId,
                requirementCode = req.requirementCode,
                title = req.title,
                description = req.description,
                isMandatory = req.isMandatory,
                requiresDocumentUpload = req.requiresDocumentUpload,
                displayOrder = req.displayOrder,
                isActive = req.isActive
            )
        }
    )

    private fun FacilityBookingWithDetails.toDomain(
        includeInternalReviews: Boolean
    ): FacilityBookingDetail {
        val visibleHistory = statusHistory
            .filter { includeInternalReviews || it.isCitizenVisible }
            .sortedBy { it.changedAtEpochMillis }
            .map { it.toDomain() }

        val mappedReviews = reviews
            .sortedByDescending { it.reviewedAtEpochMillis }
            .map { rev ->
                BookingReviewItem(
                    reviewId = rev.reviewId,
                    reviewedByUserId = rev.reviewedByUserId,
                    reviewDecision = BookingReviewDecision.fromCode(rev.reviewDecision),
                    citizenFeedback = rev.citizenFeedback,
                    internalComments = if (includeInternalReviews) rev.internalComments else null,
                    reviewedAtEpochMillis = rev.reviewedAtEpochMillis
                )
            }

        val now = System.currentTimeMillis()
        return FacilityBookingDetail(
            bookingId = booking.bookingId,
            bookingReference = booking.bookingReference,
            facilityId = booking.facilityId,
            facilityNameSnapshot = booking.facilityNameSnapshot,
            facilityAddressSnapshot = booking.facilityAddressSnapshot,
            rateSummarySnapshot = booking.rateSummarySnapshot,
            estimatedFeeCents = booking.estimatedFeeCents,
            citizenUserId = booking.citizenUserId,
            applicantName = booking.applicantName,
            contactNumber = booking.contactNumber,
            emailAddress = booking.emailAddress,
            bookingDateEpochDay = booking.bookingDateEpochDay,
            startTimeMinutes = booking.startTimeMinutes,
            endTimeMinutes = booking.endTimeMinutes,
            eventType = booking.eventType,
            eventDescription = booking.eventDescription,
            estimatedAttendees = booking.estimatedAttendees,
            additionalRequirements = booking.additionalRequirements,
            specialArrangements = booking.specialArrangements,
            applicationStatus = BookingApplicationStatus.fromCode(booking.applicationStatus),
            paymentStatus = BookingPaymentStatus.fromCode(booking.paymentStatus),
            confirmationStatus = BookingConfirmationStatus.fromCode(booking.confirmationStatus),
            invoiceReferenceDemo = booking.invoiceReferenceDemo,
            invoiceIssuedAtEpochMillis = booking.invoiceIssuedAtEpochMillis,
            paymentVerifiedByFinanceDemo = booking.paymentVerifiedByFinanceDemo,
            officerFeedback = booking.officerFeedback,
            submittedAtEpochMillis = booking.submittedAtEpochMillis,
            createdAtEpochMillis = booking.createdAtEpochMillis,
            updatedAtEpochMillis = booking.updatedAtEpochMillis,
            documents = documents.sortedByDescending { it.uploadedAtEpochMillis }.map { doc ->
                BookingDocument(
                    documentId = doc.documentId,
                    documentType = BookingDocumentType.fromCode(doc.documentType),
                    fileName = doc.fileName,
                    relativeStoragePath = doc.relativeStoragePath,
                    mimeType = doc.mimeType,
                    fileSizeBytes = doc.fileSizeBytes,
                    notes = doc.notes,
                    uploadedAtEpochMillis = doc.uploadedAtEpochMillis
                )
            },
            statusHistory = visibleHistory,
            reviews = mappedReviews,
            requirementResponses = requirementResponses.map { resp ->
                BookingRequirementResponseItem(
                    responseId = resp.responseId,
                    requirementId = resp.requirementId,
                    requirementTitle = resp.requirementTitleSnapshot,
                    isAcknowledged = resp.isAcknowledged,
                    applicantNotes = resp.applicantNotes
                )
            },
            activeHolds = holds.filter { it.isActive && it.expiresAtEpochMillis > now }.map { it.toDomain() },
            changeRequests = cancellations.sortedByDescending { it.requestedAtEpochMillis }.map { c ->
                BookingCancellationRequest(
                    cancellationId = c.cancellationId,
                    bookingId = c.bookingId,
                    requestType = BookingChangeRequestType.fromCode(c.requestType),
                    reason = c.reason,
                    previousDateEpochDay = c.previousDateEpochDay,
                    previousStartTimeMinutes = c.previousStartTimeMinutes,
                    previousEndTimeMinutes = c.previousEndTimeMinutes,
                    requestedDateEpochDay = c.requestedDateEpochDay,
                    requestedStartTimeMinutes = c.requestedStartTimeMinutes,
                    requestedEndTimeMinutes = c.requestedEndTimeMinutes,
                    reviewDecision = BookingChangeDecision.fromCode(c.reviewDecision),
                    refundStatusLabel = c.refundStatusLabel,
                    officerUserId = c.officerUserId,
                    decisionNotes = c.decisionNotes,
                    requestedAtEpochMillis = c.requestedAtEpochMillis,
                    decisionAtEpochMillis = c.decisionAtEpochMillis
                )
            }
        )
    }

    companion object {
        fun formatBookingReference(year: Int, sequenceNumber: Long): String {
            return String.format(Locale.US, "FB-%04d-%05d", year, sequenceNumber)
        }

        fun calculateEstimatedFeeCents(
            facility: FacilityDetail,
            startMinutes: Int,
            endMinutes: Int
        ): Long {
            val hours = ((endMinutes - startMinutes).coerceAtLeast(0) + 59) / 60
            val hourly = facility.rates.firstOrNull { it.isActive && it.rateType == RateType.HOURLY }?.amountCents ?: 0L
            val fullDay = facility.rates.firstOrNull { it.isActive && it.rateType == RateType.FULL_DAY }?.amountCents
            val computed = hourly * hours
            return if (fullDay != null && hours >= 8) minOf(computed, fullDay) else computed
        }
    }
}
