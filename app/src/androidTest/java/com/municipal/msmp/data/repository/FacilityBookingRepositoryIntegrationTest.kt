package com.municipal.msmp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingChangeDecision
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingSlotStatus
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.ClosureType
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityBookingActionResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.model.UpsertFacilityInput
import com.municipal.msmp.domain.model.UserRoleType
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FacilityBookingRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var bookingRepository: FacilityBookingRepositoryImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        bookingRepository = FacilityBookingRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun nextWeekdayEpochDay(targetDay: DayOfWeek): Long {
        var date = LocalDate.now().plusDays(1)
        while (date.dayOfWeek != targetDay) {
            date = date.plusDays(1)
        }
        return date.toEpochDay()
    }

    @Test
    fun migration4To5_preservesExistingDataAndCreatesBatch6Tables() {
        val dbName = "msmp_migration_4_5_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(4) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS users (user_id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, first_name TEXT NOT NULL, last_name TEXT NOT NULL, email TEXT NOT NULL, phone_number TEXT NOT NULL, national_id_number TEXT, home_address TEXT, preferred_language TEXT NOT NULL, password_hash TEXT NOT NULL, password_salt TEXT NOT NULL, account_status TEXT NOT NULL, is_active INTEGER NOT NULL, created_at_epoch_millis INTEGER NOT NULL, updated_at_epoch_millis INTEGER NOT NULL)")
                        db.execSQL("INSERT INTO users (user_id, first_name, last_name, email, phone_number, national_id_number, home_address, preferred_language, password_hash, password_salt, account_status, is_active, created_at_epoch_millis, updated_at_epoch_millis) VALUES (1, 'Preserved', 'Citizen', 'preserved@citizen.org', '0820001111', NULL, NULL, 'en', 'hash', 'salt', 'ACTIVE', 1, 1000, 1000)")
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        helper.writableDatabase.close()
        helper.close()

        val upgraded = Room.databaseBuilder(context, MsmpDatabase::class.java, dbName)
            .addMigrations(*MsmpDatabaseMigrations.ALL_MIGRATIONS)
            .allowMainThreadQueries()
            .build()

        runBlocking {
            val preservedUser = upgraded.userDao().getUserById(1L)
            assertNotNull(preservedUser)
            assertEquals("preserved@citizen.org", preservedUser?.email)

            val seeder = DatabaseSeeder(upgraded)
            seeder.seedFoundationIfNeeded()
            val seededFacilities = upgraded.facilityDao().observeAllFacilitiesWithDetails().first()
            assertTrue(seededFacilities.size >= 6)
        }
        upgraded.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun batch6EndToEnd_coversBrowsingAvailabilitySubmissionConflictsRbacPaymentHookAndSnapshots(): Unit = runBlocking {
        // Provision citizens, Booking Officer, Finance Officer, Administrator
        val citizen1 = (authRepository.registerCitizen(
            "Zanele", "Mkhize", "zanele@citizen.org", "0823334444", null, "StrongPass1!"
        ) as RegistrationResult.Success).user

        val citizen2 = (authRepository.registerCitizen(
            "Bongani", "Zulu", "bongani@citizen.org", "0823335555", null, "StrongPass2!"
        ) as RegistrationResult.Success).user

        val bookingOfficer = (authRepository.provisionLocalDemoAccount(
            "Nomfundo", "Sibiya", "bookings@msmp.gov", "0112223331", "OfficerPass1!",
            UserRoleType.BOOKING_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "Thabiso", "Ngcobo", "finance@msmp.gov", "0112223332", "FinancePass1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val admin = (authRepository.provisionLocalDemoAccount(
            "Sipho", "Ndlovu", "admin@msmp.gov", "0112223333", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        // 1 & 2. Facility browsing & details
        val categories = bookingRepository.observeFacilityCategories().first()
        assertTrue(categories.size >= 6)
        val facilities = bookingRepository.observeFacilities().first()
        assertTrue(facilities.size >= 6)
        val hall = facilities.first { it.facilityCode == "FAC-HALL-001" }
        assertTrue(hall.canAcceptNewBookings)
        assertTrue(hall.requirements.isNotEmpty())
        val requiredIds = hall.requirements.filter { it.isMandatory }.map { it.requirementId }.toSet()

        // Pick a Wednesday far enough ahead to avoid seeded weekend closures
        val wednesdayEpochDay = nextWeekdayEpochDay(DayOfWeek.WEDNESDAY)
        val dayAvail = bookingRepository.getFacilityDayAvailability(hall.facilityId, wednesdayEpochDay)
        assertNotNull(dayAvail)
        assertTrue(dayAvail!!.slots.any { it.status == BookingSlotStatus.AVAILABLE })

        // 7. Past date booking rejected
        val pastRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen1.userId,
                applicantName = citizen1.fullName,
                contactNumber = citizen1.phoneNumber,
                emailAddress = citizen1.email,
                bookingDateEpochDay = LocalDate.now().minusDays(1).toEpochDay(),
                startTimeMinutes = 9 * 60,
                endTimeMinutes = 11 * 60,
                eventType = "Past Date Event",
                eventDescription = "Should fail validation because date is in the past.",
                estimatedAttendees = 50,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(pastRes is BookingSubmissionResult.Failure)

        // 8. Outside operating hours booking rejected (05:00-07:00)
        val outsideHoursRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen1.userId,
                applicantName = citizen1.fullName,
                contactNumber = citizen1.phoneNumber,
                emailAddress = citizen1.email,
                bookingDateEpochDay = wednesdayEpochDay,
                startTimeMinutes = 5 * 60,
                endTimeMinutes = 7 * 60,
                eventType = "Early Morning Event",
                eventDescription = "Attempts to book outside hall operating hours.",
                estimatedAttendees = 40,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(outsideHoursRes is BookingSubmissionResult.Failure)

        // 3. Valid Citizen 1 booking submission -> generates FB-YYYY-NNNNN
        val submitRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen1.userId,
                applicantName = citizen1.fullName,
                contactNumber = citizen1.phoneNumber,
                emailAddress = citizen1.email,
                bookingDateEpochDay = wednesdayEpochDay,
                startTimeMinutes = 10 * 60,
                endTimeMinutes = 13 * 60,
                eventType = "Ward Community Forum",
                eventDescription = "Public ward development workshop and community budget discussion.",
                estimatedAttendees = 120,
                additionalRequirements = "Stage microphone and 100 chairs",
                specialArrangements = "Wheelchair ramp access",
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        ) as BookingSubmissionResult.Success

        assertTrue(Regex("^FB-\\d{4}-\\d{5}$").matches(submitRes.bookingReference))

        // 4. Citizen ownership isolation
        assertEquals(1, bookingRepository.observeCitizenBookings(citizen1.userId).first().size)
        assertEquals(0, bookingRepository.observeCitizenBookings(citizen2.userId).first().size)
        assertNull(bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen2.userId))

        // 5. Overlapping pending application prevented
        val pendingOverlapRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen2.userId,
                applicantName = citizen2.fullName,
                contactNumber = citizen2.phoneNumber,
                emailAddress = citizen2.email,
                bookingDateEpochDay = wednesdayEpochDay,
                startTimeMinutes = 11 * 60,
                endTimeMinutes = 14 * 60,
                eventType = "Overlapping Gathering",
                eventDescription = "Should be blocked because 10:00-13:00 has a pending application.",
                estimatedAttendees = 60,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(pendingOverlapRes is BookingSubmissionResult.Failure)

        // 6. Temporary hold blocks slot until released
        val holdRes = bookingRepository.placeTemporaryAvailabilityHold(
            facilityId = hall.facilityId,
            bookingId = null,
            officerUserId = bookingOfficer.userId,
            dateEpochDay = wednesdayEpochDay,
            startMinutes = 15 * 60,
            endMinutes = 17 * 60,
            reason = "Municipal caretaker inspection hold"
        )
        assertTrue(holdRes is FacilityBookingActionResult.Success)
        val holdBlockedRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen2.userId,
                applicantName = citizen2.fullName,
                contactNumber = citizen2.phoneNumber,
                emailAddress = citizen2.email,
                bookingDateEpochDay = wednesdayEpochDay,
                startTimeMinutes = 15 * 60,
                endTimeMinutes = 16 * 60,
                eventType = "Held Slot Test",
                eventDescription = "Should be blocked by temporary officer hold.",
                estimatedAttendees = 30,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(holdBlockedRes is BookingSubmissionResult.Failure)

        // 10 & 11. Booking Officer review + rejection reason validation + internal comment hidden from citizen
        assertTrue(
            bookingRepository.reviewBookingApplication(
                submitRes.bookingId, bookingOfficer.userId, BookingReviewDecision.REJECTED, "Too short", null
            ) is FacilityBookingActionResult.Failure
        )
        assertTrue(
            bookingRepository.reviewBookingApplication(
                bookingId = submitRes.bookingId,
                officerUserId = bookingOfficer.userId,
                decision = BookingReviewDecision.UNDER_REVIEW,
                citizenFeedback = "Checking acoustics availability.",
                internalComments = "INTERNAL ONLY: Verify generator backup"
            ) is FacilityBookingActionResult.Success
        )
        val citizenViewDuringReview = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(BookingApplicationStatus.UNDER_REVIEW, citizenViewDuringReview.applicationStatus)
        assertTrue(citizenViewDuringReview.reviews.all { it.internalComments == null })

        // Request additional info then citizen uploads supporting doc
        assertTrue(
            bookingRepository.reviewBookingApplication(
                submitRes.bookingId,
                bookingOfficer.userId,
                BookingReviewDecision.INFORMATION_REQUIRED,
                "Please attach event layout plan.",
                null
            ) is FacilityBookingActionResult.Success
        )
        assertTrue(
            bookingRepository.uploadCitizenDocument(
                bookingId = submitRes.bookingId,
                citizenUserId = citizen1.userId,
                draft = StagedBookingDocumentDraft(
                    localId = "d1",
                    documentType = BookingDocumentType.ADDITIONAL_INFO,
                    fileName = "event_plan.pdf",
                    relativeStoragePath = "booking_documents/event_plan.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 2048L
                )
            ) is FacilityBookingActionResult.Success
        )

        // 12 & 13. Officer approves & requests demo invoice; proof upload does NOT verify payment or confirm booking
        assertTrue(
            bookingRepository.reviewBookingApplication(
                submitRes.bookingId,
                bookingOfficer.userId,
                BookingReviewDecision.APPROVED,
                "Approved subject to fee settlement.",
                null
            ) is FacilityBookingActionResult.Success
        )
        assertTrue(bookingRepository.requestDemoInvoice(submitRes.bookingId, bookingOfficer.userId) is FacilityBookingActionResult.Success)

        val approvedDetail = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(BookingApplicationStatus.APPROVED, approvedDetail.applicationStatus)
        assertEquals(BookingPaymentStatus.INVOICE_ISSUED_DEMO, approvedDetail.paymentStatus)
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, approvedDetail.confirmationStatus)

        assertTrue(
            bookingRepository.uploadCitizenDocument(
                bookingId = submitRes.bookingId,
                citizenUserId = citizen1.userId,
                draft = StagedBookingDocumentDraft(
                    localId = "d2",
                    documentType = BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED,
                    fileName = "eft_receipt.pdf",
                    relativeStoragePath = "booking_documents/eft_receipt.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 4096L
                )
            ) is FacilityBookingActionResult.Success
        )

        val afterProofUpload = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED, afterProofUpload.paymentStatus)
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, afterProofUpload.confirmationStatus)
        assertFalse(afterProofUpload.paymentVerifiedByFinanceDemo)

        // Booking Officer & Citizen blocked from verifying payment; Finance Officer succeeds
        assertTrue(bookingRepository.financeVerifyPaymentDemo(submitRes.bookingId, bookingOfficer.userId) is FacilityBookingActionResult.Failure)
        assertTrue(bookingRepository.financeVerifyPaymentDemo(submitRes.bookingId, citizen1.userId) is FacilityBookingActionResult.Failure)
        assertTrue(bookingRepository.financeVerifyPaymentDemo(submitRes.bookingId, financeOfficer.userId) is FacilityBookingActionResult.Success)

        val confirmedBooking = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(BookingPaymentStatus.PAYMENT_VERIFIED_DEMO, confirmedBooking.paymentStatus)
        assertEquals(BookingConfirmationStatus.CONFIRMED, confirmedBooking.confirmationStatus)
        assertTrue(confirmedBooking.paymentVerifiedByFinanceDemo)

        // 5 (confirmed overlap): overlapping confirmed booking is rejected
        val confirmedOverlapRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen2.userId,
                applicantName = citizen2.fullName,
                contactNumber = citizen2.phoneNumber,
                emailAddress = citizen2.email,
                bookingDateEpochDay = wednesdayEpochDay,
                startTimeMinutes = 10 * 60,
                endTimeMinutes = 12 * 60,
                eventType = "Confirmed Overlap Attempt",
                eventDescription = "Must be prevented because booking is CONFIRMED.",
                estimatedAttendees = 40,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(confirmedOverlapRes is BookingSubmissionResult.Failure)

        // 9. Facility closure / maintenance period blocks dates
        val thursdayEpochDay = nextWeekdayEpochDay(DayOfWeek.THURSDAY)
        assertTrue(
            bookingRepository.addFacilityClosure(
                actingUserId = bookingOfficer.userId,
                facilityId = hall.facilityId,
                closureType = ClosureType.MAINTENANCE,
                title = "Roof Truss Maintenance",
                reason = "Structural maintenance inspection",
                startDateEpochDay = thursdayEpochDay,
                endDateEpochDay = thursdayEpochDay
            ) is FacilityBookingActionResult.Success
        )
        val closureBlockedRes = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen2.userId,
                applicantName = citizen2.fullName,
                contactNumber = citizen2.phoneNumber,
                emailAddress = citizen2.email,
                bookingDateEpochDay = thursdayEpochDay,
                startTimeMinutes = 9 * 60,
                endTimeMinutes = 11 * 60,
                eventType = "Blocked Closure Event",
                eventDescription = "Should be blocked during scheduled maintenance.",
                estimatedAttendees = 50,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = requiredIds,
                documents = emptyList()
            )
        )
        assertTrue(closureBlockedRes is BookingSubmissionResult.Failure)

        // 14. Facility admin update preserves historical booking snapshot
        val originalName = hall.name
        assertTrue(
            bookingRepository.upsertFacility(
                actingUserId = admin.userId,
                input = UpsertFacilityInput(
                    facilityId = hall.facilityId,
                    facilityCode = hall.facilityCode,
                    categoryId = hall.category.categoryId,
                    name = "Renamed Civic Hall Complex",
                    description = hall.description,
                    physicalAddress = "99 Updated Civic Boulevard",
                    suburbOrArea = hall.suburbOrArea,
                    municipalWard = hall.municipalWard,
                    capacity = hall.capacity,
                    featuresSummary = hall.featuresSummary,
                    availabilityStatus = FacilityAvailabilityStatus.AVAILABLE,
                    isActive = true
                )
            ) is FacilityBookingActionResult.Success
        )
        val postEditSnapshotBooking = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(originalName, postEditSnapshotBooking.facilityNameSnapshot)
        assertNotEquals("Renamed Civic Hall Complex", postEditSnapshotBooking.facilityNameSnapshot)

        // 15. Cancellation request after verified payment sets refund state to PENDING_FINANCE_REVIEW_DEMO
        assertTrue(
            bookingRepository.requestCitizenCancellation(
                bookingId = submitRes.bookingId,
                citizenUserId = citizen1.userId,
                reason = "Event postponed by neighborhood association committee."
            ) is FacilityBookingActionResult.Success
        )
        val afterCancelReq = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        val pendingCancel = afterCancelReq.changeRequests.first()
        assertEquals("PENDING_FINANCE_REVIEW_DEMO", pendingCancel.refundStatusLabel)
        assertTrue(
            bookingRepository.reviewChangeOrCancellationRequest(
                cancellationId = pendingCancel.cancellationId,
                officerUserId = bookingOfficer.userId,
                decision = BookingChangeDecision.APPROVED,
                decisionNotes = "Forwarded refund review to Finance (Batch 9)."
            ) is FacilityBookingActionResult.Success
        )
        val finalCancelled = bookingRepository.getCitizenBookingDetail(submitRes.bookingId, citizen1.userId)!!
        assertEquals(BookingApplicationStatus.CANCELLED, finalCancelled.applicationStatus)
        assertEquals(BookingPaymentStatus.REFUND_PENDING_FINANCE, finalCancelled.paymentStatus)
        assertEquals(BookingConfirmationStatus.CANCELLED, finalCancelled.confirmationStatus)
    }
}
