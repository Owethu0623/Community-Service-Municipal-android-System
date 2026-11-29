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
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.CreateInvoiceInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.FinanceInvoiceResult
import com.municipal.msmp.domain.model.FinancePaymentResult
import com.municipal.msmp.domain.model.InvoiceLineItemInput
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RecordPaymentInput
import com.municipal.msmp.domain.model.RefundStatus
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.StagedPaymentProofInput
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.model.UserRoleType
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FinanceRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var bookingRepository: FacilityBookingRepositoryImpl
    private lateinit var financeRepository: FinanceRepositoryImpl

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
        financeRepository = FinanceRepositoryImpl(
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
    fun migration7To8_preservesExistingDataAndCreatesBatch9FinanceTables() {
        val dbName = "msmp_migration_7_8_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(7) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `facility_bookings` (`bookingId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `booking_reference` TEXT NOT NULL, `facility_id` INTEGER NOT NULL, `citizen_user_id` INTEGER NOT NULL, `applicant_name` TEXT NOT NULL, `contact_number` TEXT NOT NULL, `email_address` TEXT NOT NULL, `facility_name_snapshot` TEXT NOT NULL, `facility_address_snapshot` TEXT NOT NULL, `booking_date_epoch_day` INTEGER NOT NULL, `start_time_minutes` INTEGER NOT NULL, `end_time_minutes` INTEGER NOT NULL, `event_type` TEXT NOT NULL, `event_description` TEXT NOT NULL, `estimated_attendees` INTEGER NOT NULL, `additional_requirements` TEXT, `special_arrangements` TEXT, `estimated_fee_cents` INTEGER NOT NULL DEFAULT 0, `application_status` TEXT NOT NULL DEFAULT 'SUBMITTED', `payment_status` TEXT NOT NULL DEFAULT 'NOT_REQUIRED', `confirmation_status` TEXT NOT NULL DEFAULT 'NOT_CONFIRMED', `officer_feedback` TEXT, `invoice_reference_demo` TEXT, `invoice_issued_at_epoch_millis` INTEGER, `payment_verified_by_finance_demo` INTEGER NOT NULL DEFAULT 0, `submitted_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Nomsa Dlamini', 'Nomsa', 'Dlamini', 'nomsa@citizen.org', '0821112222', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `facility_bookings` (`bookingId`, `booking_reference`, `facility_id`, `citizen_user_id`, `applicant_name`, `contact_number`, `email_address`, `facility_name_snapshot`, `facility_address_snapshot`, `booking_date_epoch_day`, `start_time_minutes`, `end_time_minutes`, `event_type`, `event_description`, `estimated_attendees`, `estimated_fee_cents`, `application_status`, `payment_status`, `confirmation_status`, `payment_verified_by_finance_demo`, `created_at_epoch_millis`, `updated_at_epoch_millis`) VALUES (5, 'FB-2026-00005', 1, 1, 'Nomsa Dlamini', '0821112222', 'nomsa@citizen.org', 'Civic Hall', '1 Civic Ave', 20600, 540, 720, 'Forum', 'Community meeting', 50, 20000, 'APPROVED', 'NOT_REQUIRED', 'AWAITING_PAYMENT_VERIFICATION', 0, 1700000000000, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_7_8.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("nomsa@citizen.org", c.getString(0))
        }
        db.query("SELECT `booking_reference` FROM `facility_bookings` WHERE `bookingId` = 5").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("FB-2026-00005", c.getString(0))
        }
        val expectedTables = listOf(
            "invoices",
            "invoice_line_items",
            "payments",
            "payment_proofs",
            "payment_verifications",
            "refund_requests",
            "financial_transactions",
            "finance_audit_logs"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_7_8", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun financeModule_coversTotalsDuplicatesRbacUnderOverPaymentsOverdueRefundsReportsAndBookingIntegration(): Unit = runBlocking {
        val citizen1 = (authRepository.registerCitizen(
            "Lindiwe", "Maseko", "lindiwe@citizen.org", "0824445555", null, "StrongPass1!"
        ) as RegistrationResult.Success).user

        val citizen2 = (authRepository.registerCitizen(
            "Kagiso", "Molefe", "kagiso@citizen.org", "0824446666", null, "StrongPass2!"
        ) as RegistrationResult.Success).user

        val bookingOfficer = (authRepository.provisionLocalDemoAccount(
            "Nomfundo", "Sibiya", "booking.officer@msmp.gov", "0112223331", "OfficerPass1!",
            UserRoleType.BOOKING_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "Thabiso", "Ngcobo", "finance.officer@msmp.gov", "0112223332", "FinancePass1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val today = LocalDate.now().toEpochDay()

        // 1. RBAC: Non-Finance users cannot create invoices
        val citizenCreateAttempt = financeRepository.createOrUpdateInvoice(
            actingUserId = citizen1.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen1.userId,
                serviceType = InvoiceServiceType.OTHER_MUNICIPAL_SERVICE,
                serviceReference = "SVC-01",
                title = "Unauthorized Invoice",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 14,
                lineItems = listOf(InvoiceLineItemInput("Fee", InvoiceLineItemType.BASE_FEE, 1, 10_000L)),
                issueImmediately = true
            )
        )
        assertTrue(citizenCreateAttempt is FinanceInvoiceResult.Failure)

        // 2. Draft -> Issue -> Totals -> Multiple Payments (Underpayment + Final Settlement)
        val draftRes = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen1.userId,
                serviceType = InvoiceServiceType.PERMIT_FEE,
                serviceReference = "PERMIT-2026-01",
                title = "Event Safety & Acoustic Permit",
                notes = "Payable within 14 days",
                issueDateEpochDay = today,
                dueDateEpochDay = today + 14,
                lineItems = listOf(
                    InvoiceLineItemInput("Permit Fee", InvoiceLineItemType.BASE_FEE, 2, 15_000L),
                    InvoiceLineItemInput("Inspection", InvoiceLineItemType.EQUIPMENT_FEE, 1, 10_000L)
                ),
                additionalChargesCents = 5_000L,
                issueImmediately = false
            )
        ) as FinanceInvoiceResult.Success

        var inv1 = financeRepository.observeInvoiceDetail(draftRes.invoiceId).first()!!
        assertEquals(InvoiceStatus.DRAFT, inv1.storedStatus)
        assertEquals(40_000L, inv1.subtotalCents)
        assertEquals(5_000L, inv1.chargesCents)
        assertEquals(45_000L, inv1.totalCents)
        assertEquals(45_000L, inv1.outstandingBalanceCents)

        // Cannot record payment on DRAFT invoice
        val draftPayAttempt = financeRepository.recordOfficerPayment(
            actingUserId = financeOfficer.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "EFT-DRAFT-01",
                amountCents = 45_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = null,
                proof = null
            )
        )
        assertTrue(draftPayAttempt is FinancePaymentResult.Failure)

        // Issue draft invoice
        assertTrue(financeRepository.issueDraftInvoice(inv1.invoiceId, financeOfficer.userId) is FinanceActionResult.Success)
        inv1 = financeRepository.observeInvoiceDetail(inv1.invoiceId).first()!!
        assertEquals(InvoiceStatus.ISSUED, inv1.storedStatus)

        // Citizen2 blocked from submitting proof on Citizen1's invoice
        val crossCitizenPay = financeRepository.submitCitizenPaymentWithProof(
            citizenUserId = citizen2.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "EFT-CROSS-01",
                amountCents = 20_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = null,
                proof = StagedPaymentProofInput("pop.pdf", "finance_proofs/pop.pdf", "application/pdf", 1024L)
            )
        )
        assertTrue(crossCitizenPay is FinancePaymentResult.Failure)

        // Citizen1 blocked from recording CASH_COUNTER payment directly
        val citizenCashAttempt = financeRepository.submitCitizenPaymentWithProof(
            citizenUserId = citizen1.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "CASH-CITIZEN-01",
                amountCents = 20_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.CASH_COUNTER,
                notes = null,
                proof = StagedPaymentProofInput("pop.pdf", "finance_proofs/pop.pdf", "application/pdf", 1024L)
            )
        )
        assertTrue(citizenCashAttempt is FinancePaymentResult.Failure)

        // Citizen1 submits partial payment (R200 of R450) with proof -> stays PENDING_VERIFICATION
        val partialCitizenPay = financeRepository.submitCitizenPaymentWithProof(
            citizenUserId = citizen1.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "EFT-PARTIAL-01",
                amountCents = 20_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = "First installment",
                proof = StagedPaymentProofInput("eft1.pdf", "finance_proofs/eft1.pdf", "application/pdf", 2048L)
            )
        ) as FinancePaymentResult.Success

        // Proof submission MUST NOT verify payment or alter balance
        inv1 = financeRepository.observeInvoiceDetail(inv1.invoiceId).first()!!
        assertEquals(0L, inv1.paidVerifiedCents)
        assertEquals(45_000L, inv1.outstandingBalanceCents)
        assertEquals(1, inv1.pendingVerificationPaymentsCount)

        // Duplicate payment reference (case-insensitive) rejected
        val dupRefAttempt = financeRepository.recordOfficerPayment(
            actingUserId = financeOfficer.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "eft-partial-01",
                amountCents = 25_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = null,
                proof = null
            )
        )
        assertTrue(dupRefAttempt is FinancePaymentResult.Failure)

        // RBAC: Citizen and Booking Officer cannot verify payments
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                partialCitizenPay.paymentId,
                citizen1.userId,
                PaymentVerificationStatus.VERIFIED,
                "Citizen trying to self-verify"
            ) is FinanceActionResult.Failure
        )
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                partialCitizenPay.paymentId,
                bookingOfficer.userId,
                PaymentVerificationStatus.VERIFIED,
                "Booking officer trying to verify"
            ) is FinanceActionResult.Failure
        )

        // Finance Officer verifies first partial payment -> PARTIALLY_PAID, R250 remaining
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                partialCitizenPay.paymentId,
                financeOfficer.userId,
                PaymentVerificationStatus.VERIFIED,
                "Confirmed R200 EFT on bank statement"
            ) is FinanceActionResult.Success
        )
        inv1 = financeRepository.observeInvoiceDetail(inv1.invoiceId).first()!!
        assertEquals(InvoiceStatus.PARTIALLY_PAID, inv1.storedStatus)
        assertEquals(20_000L, inv1.paidVerifiedCents)
        assertEquals(25_000L, inv1.outstandingBalanceCents)
        val p1 = financeRepository.observePaymentDetail(partialCitizenPay.paymentId).first()!!
        assertTrue(p1.isUnderpayment)
        assertFalse(p1.isOverpayment)

        // Second payment with overpayment (R300 against R250 remaining -> R50 overpayment)
        val secondPay = financeRepository.recordOfficerPayment(
            actingUserId = financeOfficer.userId,
            input = RecordPaymentInput(
                invoiceId = inv1.invoiceId,
                paymentReference = "CASH-COUNTER-02",
                amountCents = 30_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.CASH_COUNTER,
                notes = "Counter payment",
                proof = null
            )
        ) as FinancePaymentResult.Success
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                secondPay.paymentId,
                financeOfficer.userId,
                PaymentVerificationStatus.VERIFIED,
                "Counter cash receipt verified"
            ) is FinanceActionResult.Success
        )
        inv1 = financeRepository.observeInvoiceDetail(inv1.invoiceId).first()!!
        assertEquals(InvoiceStatus.PAID, inv1.storedStatus)
        assertEquals(50_000L, inv1.paidVerifiedCents)
        assertEquals(0L, inv1.outstandingBalanceCents)
        assertEquals(5_000L, inv1.overpaymentCents)
        val p2 = financeRepository.observePaymentDetail(secondPay.paymentId).first()!!
        assertTrue(p2.isOverpayment)
        assertEquals(5_000L, p2.overpaymentCents)

        // Cancelled invoice guard: cannot cancel invoice with verified payments
        assertTrue(
            financeRepository.cancelInvoice(
                inv1.invoiceId,
                financeOfficer.userId,
                "Attempting cancel after verified payment"
            ) is FinanceActionResult.Failure
        )

        // 3. Refund workflow linked to verified payment + over-refund guard + simulated reference
        assertTrue(
            financeRepository.requestRefund(
                secondPay.paymentId,
                citizen1.userId,
                35_000L, // > R300 paid
                "Requesting more than paid"
            ) is FinanceActionResult.Failure
        )
        assertTrue(
            financeRepository.requestRefund(
                secondPay.paymentId,
                citizen1.userId,
                5_000L,
                "Refunding confirmed R50 overpayment"
            ) is FinanceActionResult.Success
        )
        val refundReq = financeRepository.observeAllRefundRequests().first().first()
        assertEquals(RefundStatus.REQUESTED, refundReq.status)

        // Non-Finance blocked from approving/processing refund
        assertTrue(
            financeRepository.reviewRefundRequest(
                refundReq.refundRequestId,
                bookingOfficer.userId,
                true,
                "Unauthorized approval"
            ) is FinanceActionResult.Failure
        )

        assertTrue(
            financeRepository.reviewRefundRequest(
                refundReq.refundRequestId,
                financeOfficer.userId,
                true,
                "Verified R50 overpayment credit"
            ) is FinanceActionResult.Success
        )
        assertTrue(
            financeRepository.processSimulatedRefund(
                refundReq.refundRequestId,
                financeOfficer.userId,
                "Processed simulated EFT reversal"
            ) is FinanceActionResult.Success
        )
        val processedRefund = financeRepository.observeAllRefundRequests().first()
            .first { it.refundRequestId == refundReq.refundRequestId }
        assertEquals(RefundStatus.PROCESSED_SIMULATED, processedRefund.status)
        assertTrue(processedRefund.processingReference?.startsWith("REF-SIM-") == true)

        // 4. Overdue invoice & Authorized Draft/Issued Cancellation
        val overdueInvRes = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen2.userId,
                serviceType = InvoiceServiceType.MUNICIPAL_HIRE,
                serviceReference = "HIRE-PAST-99",
                title = "Municipal Stage Equipment Hire",
                notes = null,
                issueDateEpochDay = today - 20,
                dueDateEpochDay = today - 5,
                lineItems = listOf(InvoiceLineItemInput("Stage Deck", InvoiceLineItemType.EQUIPMENT_FEE, 1, 15_000L)),
                issueImmediately = true
            )
        ) as FinanceInvoiceResult.Success
        val overdueInv = financeRepository.observeInvoiceDetail(overdueInvRes.invoiceId).first()!!
        assertEquals(InvoiceStatus.OVERDUE, overdueInv.effectiveStatus(today))

        // Cancel a separate issued unpaid invoice
        val cancelTargetRes = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen2.userId,
                serviceType = InvoiceServiceType.OTHER_MUNICIPAL_SERVICE,
                serviceReference = "SVC-CANCEL-01",
                title = "Cancellable Municipal Fee",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 7,
                lineItems = listOf(InvoiceLineItemInput("Admin Fee", InvoiceLineItemType.BASE_FEE, 1, 5_000L)),
                issueImmediately = true
            )
        ) as FinanceInvoiceResult.Success
        assertTrue(
            financeRepository.cancelInvoice(
                cancelTargetRes.invoiceId,
                financeOfficer.userId,
                "Duplicate service request withdrawn by citizen"
            ) is FinanceActionResult.Success
        )
        val cancelledInv = financeRepository.observeInvoiceDetail(cancelTargetRes.invoiceId).first()!!
        assertEquals(InvoiceStatus.CANCELLED, cancelledInv.storedStatus)
        assertEquals(0L, cancelledInv.outstandingBalanceCents)

        // 5. Batch 6 Facility Booking Integration (Approval -> Invoice -> Proof != Confirm -> Finance Verify -> Confirmed)
        val hall = bookingRepository.observeFacilities().first().first { it.facilityCode == "FAC-HALL-001" }
        val reqIds = hall.requirements.filter { it.isMandatory }.map { it.requirementId }.toSet()
        val bookingDate = nextWeekdayEpochDay(DayOfWeek.THURSDAY)
        val submitBooking = bookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen1.userId,
                applicantName = citizen1.fullName,
                contactNumber = citizen1.phoneNumber,
                emailAddress = citizen1.email,
                bookingDateEpochDay = bookingDate,
                startTimeMinutes = 9 * 60,
                endTimeMinutes = 11 * 60,
                eventType = "Civic Finance Workshop",
                eventDescription = "Municipal community workshop on municipal budgets.",
                estimatedAttendees = 40,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = reqIds,
                documents = emptyList()
            )
        ) as BookingSubmissionResult.Success

        bookingRepository.reviewBookingApplication(
            bookingId = submitBooking.bookingId,
            officerUserId = bookingOfficer.userId,
            decision = BookingReviewDecision.APPROVED,
            citizenFeedback = "Approved pending municipal invoice settlement.",
            internalComments = "Hall clear for Thursday"
        )

        // Request/generate Finance invoice via Finance module
        val bookingInvRes = financeRepository.generateInvoiceForApprovedBooking(
            bookingId = submitBooking.bookingId,
            actingUserId = bookingOfficer.userId
        ) as FinanceInvoiceResult.Success

        var bookingDetail = bookingRepository.observeCitizenBookingDetail(submitBooking.bookingId, citizen1.userId).first()!!
        assertEquals(BookingApplicationStatus.APPROVED, bookingDetail.applicationStatus)
        assertEquals(BookingPaymentStatus.INVOICE_ISSUED_DEMO, bookingDetail.paymentStatus)
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, bookingDetail.confirmationStatus)
        assertEquals(bookingInvRes.invoiceNumber, bookingDetail.invoiceReferenceDemo)

        // Citizen uploads proof via Booking hook -> creates PENDING payment in Finance; booking stays NOT confirmed!
        bookingRepository.uploadCitizenDocument(
            bookingId = submitBooking.bookingId,
            citizenUserId = citizen1.userId,
            draft = StagedBookingDocumentDraft(
                localId = "proof-1",
                documentType = BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED,
                fileName = "booking_eft.pdf",
                relativeStoragePath = "booking_docs/booking_eft.pdf",
                mimeType = "application/pdf",
                fileSizeBytes = 1500L
            )
        )
        bookingDetail = bookingRepository.observeCitizenBookingDetail(submitBooking.bookingId, citizen1.userId).first()!!
        assertEquals(BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED, bookingDetail.paymentStatus)
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, bookingDetail.confirmationStatus)

        val bookingInv = financeRepository.observeInvoiceDetail(bookingInvRes.invoiceId).first()!!
        assertEquals(1, bookingInv.payments.size)
        val bookingPayment = bookingInv.payments.first()
        assertEquals(PaymentVerificationStatus.PENDING_VERIFICATION, bookingPayment.verificationStatus)

        // Reject first proof -> booking remains awaiting verification
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                bookingPayment.paymentId,
                financeOfficer.userId,
                PaymentVerificationStatus.REJECTED,
                "Uploaded proof unreadable; please resubmit clear bank receipt"
            ) is FinanceActionResult.Success
        )
        bookingDetail = bookingRepository.observeCitizenBookingDetail(submitBooking.bookingId, citizen1.userId).first()!!
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, bookingDetail.confirmationStatus)

        // Citizen submits valid EFT payment + proof settling full booking invoice
        val validBookingPay = financeRepository.submitCitizenPaymentWithProof(
            citizenUserId = citizen1.userId,
            input = RecordPaymentInput(
                invoiceId = bookingInv.invoiceId,
                paymentReference = "EFT-BOOKING-FULL",
                amountCents = bookingInv.totalCents,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = "Clear EFT receipt",
                proof = StagedPaymentProofInput("clear_eft.pdf", "finance_proofs/clear_eft.pdf", "application/pdf", 2048L)
            )
        ) as FinancePaymentResult.Success

        // Finance Officer verifies -> invoice PAID and booking moves to CONFIRMED
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                validBookingPay.paymentId,
                financeOfficer.userId,
                PaymentVerificationStatus.VERIFIED,
                "Full booking fee verified on statement"
            ) is FinanceActionResult.Success
        )
        bookingDetail = bookingRepository.observeCitizenBookingDetail(submitBooking.bookingId, citizen1.userId).first()!!
        assertEquals(BookingPaymentStatus.PAYMENT_VERIFIED_DEMO, bookingDetail.paymentStatus)
        assertEquals(BookingConfirmationStatus.CONFIRMED, bookingDetail.confirmationStatus)
        assertTrue(bookingDetail.paymentVerifiedByFinanceDemo)

        // 6. Dashboard & Date-Filtered Reports calculated strictly from stored Room rows
        val stats = financeRepository.observeDashboardStats(today).first()
        assertEquals(4, stats.totalInvoices)
        assertEquals(1, stats.overdueInvoices)
        assertEquals(1, stats.cancelledInvoices)
        assertEquals(2, stats.paidInvoices)
        assertEquals(3, stats.verifiedPaymentsCount)
        assertEquals(1, stats.rejectedPaymentsCount)
        assertEquals(5_000L, stats.processedRefundsTotalCents)
        assertEquals(stats.verifiedPaymentsTotalCents - 5_000L, stats.netRecordedRevenueCents)

        // RBAC on reports
        assertNull(financeRepository.generateReport(citizen1.userId, today - 30, today, today))
        val report = financeRepository.generateReport(financeOfficer.userId, today - 30, today, today)
        assertNotNull(report)
        assertEquals(stats.verifiedPaymentsTotalCents, report!!.verifiedRevenueCents)
        assertEquals(5_000L, report.processedRefundsTotalCents)
        assertEquals(stats.verifiedPaymentsTotalCents - 5_000L, report.netRevenueAfterRefundsCents)
        assertEquals(1, report.overdueInvoicesCount)
        assertEquals(15_000L, report.overdueTotalCents)
    }

    @Test
    fun creditNotesRefundSegregationAndAuditorReadOnly_enforcedInRepository(): Unit = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Sipho", "Mokoena", "sipho@citizen.org", "0825551111", null, "StrongPass1!"
        ) as RegistrationResult.Success).user

        val financeOfficer1 = (authRepository.provisionLocalDemoAccount(
            "Amahle", "Khumalo", "finance1@msmp.gov", "0112224441", "FinancePass1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeOfficer2 = (authRepository.provisionLocalDemoAccount(
            "Bongani", "Zulu", "finance2@msmp.gov", "0112224442", "FinancePass2!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val auditor = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Ndlovu", "auditor@msmp.gov", "0112224443", "AuditorPass1!",
            UserRoleType.AUDITOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val today = LocalDate.now().toEpochDay()
        val invRes = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer1.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen.userId,
                serviceType = InvoiceServiceType.PERMIT_FEE,
                serviceReference = "PERMIT-CN-01",
                title = "Event Permit Invoice",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 14,
                lineItems = listOf(InvoiceLineItemInput("Permit", InvoiceLineItemType.BASE_FEE, 1, 30_000L)),
                issueImmediately = true
            )
        ) as FinanceInvoiceResult.Success

        // Auditor has read-only access to reports and invoices, but cannot mutate
        assertNotNull(financeRepository.generateReport(auditor.userId, today - 7, today, today))
        assertTrue(
            financeRepository.createOrUpdateInvoice(
                actingUserId = auditor.userId,
                input = CreateInvoiceInput(
                    citizenUserId = citizen.userId,
                    serviceType = InvoiceServiceType.OTHER_MUNICIPAL_SERVICE,
                    serviceReference = "AUD-DENY-01",
                    title = "Auditor Write Attempt",
                    notes = null,
                    issueDateEpochDay = today,
                    dueDateEpochDay = today + 7,
                    lineItems = listOf(InvoiceLineItemInput("Fee", InvoiceLineItemType.BASE_FEE, 1, 5_000L)),
                    issueImmediately = true
                )
            ) is FinanceInvoiceResult.Failure
        )
        assertTrue(
            financeRepository.issueCreditNoteOrReversal(
                invoiceId = invRes.invoiceId,
                actingUserId = auditor.userId,
                amountCents = 5_000L,
                reason = "Auditor attempting write"
            ) is FinanceActionResult.Failure
        )

        // Over-credit rejected
        assertTrue(
            financeRepository.issueCreditNoteOrReversal(
                invoiceId = invRes.invoiceId,
                actingUserId = financeOfficer1.userId,
                amountCents = 35_000L,
                reason = "Exceeds invoice total"
            ) is FinanceActionResult.Failure
        )

        // Partial credit note preserves original invoice total and lowers outstanding balance
        assertTrue(
            financeRepository.issueCreditNoteOrReversal(
                invoiceId = invRes.invoiceId,
                actingUserId = financeOfficer1.userId,
                amountCents = 10_000L,
                reason = "Approved partial fee adjustment"
            ) is FinanceActionResult.Success
        )
        var inv = financeRepository.observeInvoiceDetail(invRes.invoiceId).first()!!
        assertEquals(30_000L, inv.totalCents)
        assertEquals(10_000L, inv.creditedTotalCents)
        assertEquals(20_000L, inv.outstandingBalanceCents)
        assertEquals(InvoiceStatus.ISSUED, inv.storedStatus)
        assertEquals(1, inv.creditNotes.size)

        // Pay and verify remaining R200
        val payRes = financeRepository.recordOfficerPayment(
            actingUserId = financeOfficer1.userId,
            input = RecordPaymentInput(
                invoiceId = invRes.invoiceId,
                paymentReference = "EFT-CN-PAY-01",
                amountCents = 20_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = null,
                proof = null
            )
        ) as FinancePaymentResult.Success

        assertTrue(
            financeRepository.verifyOrRejectPayment(
                payRes.paymentId,
                financeOfficer1.userId,
                PaymentVerificationStatus.VERIFIED,
                "Settled net balance after partial credit note"
            ) is FinanceActionResult.Success
        )
        inv = financeRepository.observeInvoiceDetail(invRes.invoiceId).first()!!
        assertEquals(InvoiceStatus.PAID, inv.storedStatus)
        assertEquals(0L, inv.outstandingBalanceCents)

        // Finance Officer 1 submits refund request -> cannot self-approve -> Finance Officer 2 approves
        assertTrue(
            financeRepository.requestRefund(
                paymentId = payRes.paymentId,
                actingUserId = financeOfficer1.userId,
                amountCents = 5_000L,
                reason = "Overcharge refund requested by officer 1"
            ) is FinanceActionResult.Success
        )
        val refund = financeRepository.observeAllRefundRequests().first()
            .first { it.paymentId == payRes.paymentId }

        assertTrue(
            financeRepository.reviewRefundRequest(
                refundRequestId = refund.refundRequestId,
                actingUserId = financeOfficer1.userId,
                approve = true,
                reviewNotes = "Attempted self-approval"
            ) is FinanceActionResult.Failure
        )
        assertTrue(
            financeRepository.reviewRefundRequest(
                refundRequestId = refund.refundRequestId,
                actingUserId = financeOfficer2.userId,
                approve = true,
                reviewNotes = "Independent Finance Officer approval"
            ) is FinanceActionResult.Success
        )

        // Full credit note reversal on an unpaid invoice moves it to CANCELLED while preserving ledger
        val unpaidInvRes = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer1.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen.userId,
                serviceType = InvoiceServiceType.MUNICIPAL_HIRE,
                serviceReference = "HIRE-REV-01",
                title = "Reversible Municipal Hire",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 10,
                lineItems = listOf(InvoiceLineItemInput("Hall", InvoiceLineItemType.BASE_FEE, 1, 15_000L)),
                issueImmediately = true
            )
        ) as FinanceInvoiceResult.Success

        assertTrue(
            financeRepository.issueCreditNoteOrReversal(
                invoiceId = unpaidInvRes.invoiceId,
                actingUserId = financeOfficer2.userId,
                amountCents = 15_000L,
                reason = "Full invoice reversal via credit note"
            ) is FinanceActionResult.Success
        )
        val reversedInv = financeRepository.observeInvoiceDetail(unpaidInvRes.invoiceId).first()!!
        assertEquals(InvoiceStatus.CANCELLED, reversedInv.storedStatus)
        assertEquals(15_000L, reversedInv.creditedTotalCents)
        assertEquals(0L, reversedInv.outstandingBalanceCents)
        assertTrue(reversedInv.creditNotes.first().isFullReversal)
    }
}
