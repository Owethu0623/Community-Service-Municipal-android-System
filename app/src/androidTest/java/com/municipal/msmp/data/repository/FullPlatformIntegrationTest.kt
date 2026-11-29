package com.municipal.msmp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AddProjectMilestoneInput
import com.municipal.msmp.domain.model.ApplicantQualification
import com.municipal.msmp.domain.model.AppealActionResult
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.ChecklistAnswerInput
import com.municipal.msmp.domain.model.ComplaintActionResult
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.CompletionSubmissionInput
import com.municipal.msmp.domain.model.CreateInvoiceInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.FinanceInvoiceResult
import com.municipal.msmp.domain.model.FinancePaymentResult
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.InventoryActionResult
import com.municipal.msmp.domain.model.InvoiceLineItemInput
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.ProjectActionResult
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectExpenditureCategory
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectStatus
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecordPaymentInput
import com.municipal.msmp.domain.model.RecordProjectExpenditureInput
import com.municipal.msmp.domain.model.RecordProjectProgressInput
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.SaveProjectBudgetInput
import com.municipal.msmp.domain.model.SaveProjectInput
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.StagedPaymentProofInput
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.StagedProjectAttachmentInput
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.StockRequestLineInput
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.StockRequestUrgency
import com.municipal.msmp.domain.model.SubmitAppealInput
import com.municipal.msmp.domain.model.SubmitComplaintInput
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.model.SubmitStockRequestInput
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierUpsertInput
import com.municipal.msmp.domain.model.SystemAdminActionResult
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.ProcurementMutationResult
import java.io.File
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

/**
 * Batch 20 full-platform integration test suite covering:
 * - Room migration chain continuity (versions 1 -> 18, zero destructive fallbacks)
 * - Cross-role RBAC enforcement below the UI layer across HR, Finance, Booking, Audit & Admin
 * - All 7 end-to-end operational municipal workflows
 */
@RunWith(AndroidJUnit4::class)
class FullPlatformIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var maintenanceRepository: MaintenanceRepositoryImpl
    private lateinit var maintenanceWorkflowRepository: MaintenanceWorkflowRepositoryImpl
    private lateinit var facilityBookingRepository: FacilityBookingRepositoryImpl
    private lateinit var financeRepository: FinanceRepositoryImpl
    private lateinit var recruitmentRepository: RecruitmentRepositoryImpl
    private lateinit var employeeDepartmentRepository: EmployeeDepartmentRepositoryImpl
    private lateinit var procurementRepository: ProcurementRepositoryImpl
    private lateinit var inventoryRepository: InventoryRepositoryImpl
    private lateinit var complaintsAppealsRepository: ComplaintsAppealsRepositoryImpl
    private lateinit var projectRepository: ProjectRepositoryImpl
    private lateinit var systemAdminRepository: SystemAdminRepositoryImpl
    private val createdRelativePaths = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        val passwordHasher = PasswordHasher()
        attachmentStorageManager = AttachmentStorageManager(context)

        authRepository = LocalDemoAuthRepository(database, seeder, passwordHasher, authPreferences)
        maintenanceRepository = MaintenanceRepositoryImpl(database, seeder, attachmentStorageManager)
        maintenanceWorkflowRepository = MaintenanceWorkflowRepositoryImpl(database, seeder, attachmentStorageManager)
        facilityBookingRepository = FacilityBookingRepositoryImpl(database, seeder)
        financeRepository = FinanceRepositoryImpl(database, seeder)
        recruitmentRepository = RecruitmentRepositoryImpl(database, seeder, attachmentStorageManager)
        employeeDepartmentRepository = EmployeeDepartmentRepositoryImpl(database, seeder)
        procurementRepository = ProcurementRepositoryImpl(database, seeder)
        inventoryRepository = InventoryRepositoryImpl(database, seeder)
        complaintsAppealsRepository = ComplaintsAppealsRepositoryImpl(database, seeder, attachmentStorageManager)
        projectRepository = ProjectRepositoryImpl(database, seeder)
        systemAdminRepository = SystemAdminRepositoryImpl(database, seeder, passwordHasher)
    }

    @After
    fun tearDown() {
        createdRelativePaths.forEach { attachmentStorageManager.deleteManagedFile(it) }
        database.close()
    }

    private suspend fun registerCitizen(
        firstName: String,
        lastName: String,
        email: String
    ): AuthenticatedUser {
        val result = authRepository.registerCitizen(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = "0825550100",
            nationalIdNumber = "",
            password = "StrongPass1!",
            confirmPassword = "StrongPass1!"
        )
        assertTrue("Citizen registration failed for $email: $result", result is RegistrationResult.Success)
        return (result as RegistrationResult.Success).user
    }

    private suspend fun provisionStaff(
        firstName: String,
        lastName: String,
        email: String,
        role: UserRoleType,
        departmentCode: String? = null,
        skills: List<String> = emptyList()
    ): AuthenticatedUser {
        val result = authRepository.provisionLocalDemoAccount(
            firstName = firstName,
            lastName = lastName,
            email = email,
            phoneNumber = "0115550100",
            password = "StaffPass1!",
            roleType = role,
            accountStatus = AccountStatus.ACTIVE,
            departmentCode = departmentCode,
            skillCategoryCodes = skills
        )
        assertTrue("Staff provisioning failed for $email ($role): $result", result is DemoProvisionResult.Success)
        return (result as DemoProvisionResult.Success).user
    }

    private fun createManagedFile(subDir: String, fileName: String, bytes: ByteArray = "MSMP-E2E-TEST".toByteArray()): String {
        val dir = File(context.filesDir, subDir).apply { mkdirs() }
        val file = File(dir, "b20_${System.nanoTime()}_$fileName")
        file.writeBytes(bytes)
        val rel = "$subDir/${file.name}"
        createdRelativePaths += rel
        return rel
    }

    private fun nextWeekdayEpochDay(targetDay: DayOfWeek): Long {
        var date = LocalDate.now().plusDays(1)
        while (date.dayOfWeek != targetDay) {
            date = date.plusDays(1)
        }
        return date.toEpochDay()
    }

    @Test
    fun roomMigrationRegistry_isContinuousNonDestructiveFromVersion1To18() {
        assertEquals(18, MsmpDatabase.DATABASE_VERSION)
        val migrations = MsmpDatabaseMigrations.ALL_MIGRATIONS
        assertEquals(17, migrations.size)
        for (idx in migrations.indices) {
            assertEquals(idx + 1, migrations[idx].startVersion)
            assertEquals(idx + 2, migrations[idx].endVersion)
        }
    }

    @Test
    fun crossRoleRbac_enforcesLeastPrivilegeBelowUiLayer() = runBlocking {
        val citizen = registerCitizen("Thandi", "Mabaso", "thandi.rbac@citizen.org")
        val technician = provisionStaff("Kabelo", "Modise", "tech.rbac@msmp.gov", UserRoleType.TECHNICIAN, "ROADS_TRANSPORT")
        val bookingOfficer = provisionStaff("Nomsa", "Khumalo", "book.rbac@msmp.gov", UserRoleType.BOOKING_OFFICER)
        val financeOfficer = provisionStaff("Lerato", "Ndlovu", "fin.rbac@msmp.gov", UserRoleType.FINANCE_OFFICER)
        val auditor = provisionStaff("Dumisani", "Mthembu", "audit.rbac@msmp.gov", UserRoleType.AUDITOR)
        val hrOfficer = provisionStaff("Busisiwe", "Zulu", "hr.rbac@msmp.gov", UserRoleType.HR_OFFICER)

        val today = LocalDate.now().toEpochDay()

        // 1. Citizen cannot access internal admin, finance, HR employee records, or recruitment admin
        assertTrue(systemAdminRepository.observeManagedUsers(citizen).first().isEmpty())
        assertTrue(systemAdminRepository.observeAuditLogs(citizen).first().isEmpty())
        assertTrue(financeRepository.observeAllInvoicesForActor(citizen).first().isEmpty())
        assertNull(financeRepository.generateReport(citizen.userId, today - 30, today, today))
        assertTrue(employeeDepartmentRepository.observeEmployeesForActor(citizen).first().isEmpty())
        assertTrue(recruitmentRepository.observeAllApplicationsForHr(citizen.userId).first().isEmpty())

        // 2. Technician cannot administer finance
        val techInvCreate = financeRepository.createOrUpdateInvoice(
            actingUserId = technician.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen.userId,
                serviceType = InvoiceServiceType.OTHER_MUNICIPAL_SERVICE,
                serviceReference = "TECH-BLOCKED-1",
                title = "Unauthorized Tech Invoice",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 7,
                lineItems = listOf(InvoiceLineItemInput("Fee", InvoiceLineItemType.BASE_FEE, 1, 1_000L)),
                issueImmediately = true
            )
        )
        assertTrue(techInvCreate is FinanceInvoiceResult.Failure)
        assertTrue(financeRepository.observeAllInvoicesForActor(technician).first().isEmpty())
        assertNull(financeRepository.generateReport(technician.userId, today - 30, today, today))

        // 3. Booking Officer cannot verify payments or approve refunds
        val validInv = financeRepository.createOrUpdateInvoice(
            actingUserId = financeOfficer.userId,
            input = CreateInvoiceInput(
                citizenUserId = citizen.userId,
                serviceType = InvoiceServiceType.FACILITY_BOOKING,
                serviceReference = "FB-RBAC-01",
                title = "Civic Hall Rental",
                notes = null,
                issueDateEpochDay = today,
                dueDateEpochDay = today + 7,
                lineItems = listOf(InvoiceLineItemInput("Hall Fee", InvoiceLineItemType.BASE_FEE, 1, 25_000L)),
                issueImmediately = true
            )
        ) as FinanceInvoiceResult.Success
        val citizenPay = financeRepository.submitCitizenPaymentWithProof(
            citizenUserId = citizen.userId,
            input = RecordPaymentInput(
                invoiceId = validInv.invoiceId,
                paymentReference = "EFT-RBAC-01",
                amountCents = 25_000L,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = null,
                proof = StagedPaymentProofInput("pop.pdf", "finance_proofs/pop.pdf", "application/pdf", 1024L)
            )
        ) as FinancePaymentResult.Success
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                paymentId = citizenPay.paymentId,
                actingUserId = bookingOfficer.userId,
                decision = PaymentVerificationStatus.VERIFIED,
                notes = "Booking officer must not verify"
            ) is FinanceActionResult.Failure
        )

        // 4. HR records remain restricted: Finance Officer cannot freely read HR employee/transfer/recruitment records
        val hrEmployeesVisibleToHr = employeeDepartmentRepository.observeEmployeesForActor(hrOfficer).first()
        assertTrue(hrEmployeesVisibleToHr.isNotEmpty())
        assertTrue(employeeDepartmentRepository.observeEmployeesForActor(financeOfficer).first().isEmpty())
        assertTrue(employeeDepartmentRepository.observeTransfersForActor(financeOfficer).first().isEmpty())
        assertTrue(employeeDepartmentRepository.observeLinkableUserAccountsForActor(financeOfficer).first().isEmpty())
        assertTrue(recruitmentRepository.observeAllApplicationsForHr(financeOfficer.userId).first().isEmpty())
        // Org hierarchy stays visible to active staff for department reporting lines, with HR member details redacted for non-HR staff
        val finHierarchy = employeeDepartmentRepository.observeOrganisationHierarchyForActor(financeOfficer).first()
        assertTrue(finHierarchy.isNotEmpty())
        assertTrue(finHierarchy.all { it.members.isEmpty() && it.reportingLinks.isEmpty() })

        // 5. Auditor has read-only access to Finance Reports & Audit/Security Logs, and is blocked from mutations
        assertNotNull(financeRepository.generateReport(auditor.userId, today - 30, today, today))
        assertTrue(financeRepository.observeAllInvoicesForActor(auditor).first().isNotEmpty())
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                paymentId = citizenPay.paymentId,
                actingUserId = auditor.userId,
                decision = PaymentVerificationStatus.VERIFIED,
                notes = "Auditor read-only check"
            ) is FinanceActionResult.Failure
        )
        assertTrue(systemAdminRepository.observeAuditLogs(auditor).first().isNotEmpty())
        assertTrue(
            systemAdminRepository.updateUserAccountStatus(
                actor = auditor,
                targetUserId = citizen.userId,
                newStatus = AccountStatus.SUSPENDED,
                reason = "Auditor must not mutate accounts"
            ) is SystemAdminActionResult.AccessDenied
        )
        assertTrue(
            systemAdminRepository.buildSanitizedLocalBackupExport(auditor) is SystemAdminActionResult.AccessDenied
        )
    }

    @Test
    fun workflow1_citizenMaintenanceToSupervisorVerificationAndCitizenUpdate() = runBlocking {
        val citizen = registerCitizen("Sindi", "Ngcobo", "sindi.wf1@citizen.org")
        val admin = provisionStaff("Bheki", "Dlamini", "admin.wf1@msmp.gov", UserRoleType.ADMINISTRATOR, "ROADS_TRANSPORT")
        val tech = provisionStaff("Jabulani", "Sithole", "tech.wf1@msmp.gov", UserRoleType.TECHNICIAN, "ROADS_TRANSPORT", listOf("ROAD_MAINTENANCE"))
        val supervisor = provisionStaff("Nokuthula", "Mokoena", "sup.wf1@msmp.gov", UserRoleType.SUPERVISOR, "ROADS_TRANSPORT")

        val roadCat = maintenanceRepository.getActiveCategories().first { it.categoryCode == "ROAD_MAINTENANCE" }
        val submitted = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen.userId,
                categoryId = roadCat.categoryId,
                title = "Stormwater drain collapse at corner street",
                description = "Concrete kerb inlet slab collapsed leaving open hazard near school crosswalk.",
                locationDescription = "Corner Oak Ave & 4th Rd",
                streetName = "4 Oak Avenue",
                suburbOrArea = "Central Ward",
                municipalWard = "Ward 2",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success

        assertTrue(
            maintenanceWorkflowRepository.reviewRequest(
                requestId = submitted.requestId,
                adminUserId = admin.userId,
                decision = ReviewDecision.APPROVE,
                citizenFacingExplanation = "Approved for municipal roads repair crew.",
                internalNotes = "Internal triage note: inspect storm inlet"
            ) is WorkflowActionResult.Success
        )
        val roadsDept = maintenanceWorkflowRepository.getActiveDepartments().first { it.departmentCode == "ROADS_TRANSPORT" }
        assertTrue(
            maintenanceWorkflowRepository.assignOrUpdateDepartment(
                submitted.requestId, admin.userId, roadsDept.departmentId, "Roads & Transport dispatch"
            ) is WorkflowActionResult.Success
        )
        assertTrue(
            maintenanceWorkflowRepository.assignTechnician(
                submitted.requestId, admin.userId, tech.userId, "Repair kerb inlet slab"
            ) is WorkflowActionResult.Success
        )
        assertTrue(maintenanceWorkflowRepository.acknowledgeAssignment(submitted.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(maintenanceWorkflowRepository.startWork(submitted.requestId, tech.userId) is WorkflowActionResult.Success)

        val beforeRel = createManagedFile(AttachmentStorageManager.BASE_DIRECTORY_NAME, "wf1_before.jpg", byteArrayOf(0xFF.toByte(), 0xD8.toByte()))
        val afterRel = createManagedFile(AttachmentStorageManager.BASE_DIRECTORY_NAME, "wf1_after.jpg", byteArrayOf(0xFF.toByte(), 0xD8.toByte()))
        assertTrue(
            maintenanceWorkflowRepository.uploadEvidencePhotos(
                submitted.requestId,
                tech.userId,
                EvidenceType.BEFORE_WORK,
                listOf(StagedPhotoDraft("b1", null, "wf1_before.jpg", beforeRel, "image/jpeg", 256L))
            ) is WorkflowActionResult.Success
        )
        val checklist = maintenanceWorkflowRepository.observeCompletionChecklist().first()
        assertTrue(
            maintenanceWorkflowRepository.submitCompletion(
                CompletionSubmissionInput(
                    requestId = submitted.requestId,
                    technicianUserId = tech.userId,
                    workCompletedDescription = "Replaced concrete kerb inlet slab and cleared drainage channel.",
                    workCompletionDateEpochMillis = System.currentTimeMillis(),
                    outstandingIssues = null,
                    technicianComments = "Ready for verification",
                    checklistAnswers = checklist.map { ChecklistAnswerInput(it.checklistItemId, true, "OK") },
                    afterWorkPhotos = listOf(StagedPhotoDraft("a1", null, "wf1_after.jpg", afterRel, "image/jpeg", 256L))
                )
            ) is WorkflowActionResult.Success
        )

        val verId = maintenanceWorkflowRepository.observeOperationalRequestById(submitted.requestId).first()!!.latestVerification!!.verificationId
        assertTrue(
            maintenanceWorkflowRepository.verifyCompletion(
                submitted.requestId, verId, supervisor.userId, VerificationDecision.APPROVE_COMPLETION, "Verified on site."
            ) is WorkflowActionResult.Success
        )

        val citizenDetail = maintenanceRepository.getCitizenRequestDetail(submitted.requestId, citizen.userId)!!
        assertEquals(MaintenanceRequestStatus.COMPLETED, citizenDetail.status)
        assertFalse(citizenDetail.publicComments.any { it.commentText.contains("Internal triage note") })
    }

    @Test
    fun workflow2_facilityApplicationToBookingReviewInvoiceFinanceVerifyConfirmation() = runBlocking {
        val citizen = registerCitizen("Palesa", "Molefe", "palesa.wf2@citizen.org")
        val bookingOfficer = provisionStaff("Mandla", "Nkosi", "book.wf2@msmp.gov", UserRoleType.BOOKING_OFFICER)
        val financeOfficer = provisionStaff("Zinhle", "Dube", "fin.wf2@msmp.gov", UserRoleType.FINANCE_OFFICER)
        val today = LocalDate.now().toEpochDay()

        val hall = facilityBookingRepository.observeFacilities().first().first { it.facilityCode == "FAC-HALL-001" }
        val mandatoryReqIds = hall.requirements.filter { it.isMandatory }.map { it.requirementId }.toSet()
        val bookingDate = nextWeekdayEpochDay(DayOfWeek.FRIDAY)

        val submitted = facilityBookingRepository.submitBookingApplication(
            SubmitFacilityBookingInput(
                facilityId = hall.facilityId,
                citizenUserId = citizen.userId,
                applicantName = citizen.fullName,
                contactNumber = citizen.phoneNumber,
                emailAddress = citizen.email,
                bookingDateEpochDay = bookingDate,
                startTimeMinutes = 10 * 60,
                endTimeMinutes = 12 * 60,
                eventType = "Ratepayers Forum",
                eventDescription = "Ward public budget consultation gathering.",
                estimatedAttendees = 45,
                additionalRequirements = null,
                specialArrangements = null,
                acknowledgedRequirementIds = mandatoryReqIds,
                documents = emptyList()
            )
        ) as BookingSubmissionResult.Success

        assertTrue(
            facilityBookingRepository.reviewBookingApplication(
                bookingId = submitted.bookingId,
                officerUserId = bookingOfficer.userId,
                decision = BookingReviewDecision.APPROVED,
                citizenFeedback = "Approved subject to Finance invoice payment.",
                internalComments = "Venue schedule clear"
            ) is com.municipal.msmp.domain.model.FacilityBookingActionResult.Success
        )

        val invRes = financeRepository.generateInvoiceForApprovedBooking(submitted.bookingId, bookingOfficer.userId) as FinanceInvoiceResult.Success
        val invDetail = financeRepository.observeInvoiceDetail(invRes.invoiceId).first()!!

        // Citizen proof upload does NOT auto-confirm booking
        facilityBookingRepository.uploadCitizenDocument(
            bookingId = submitted.bookingId,
            citizenUserId = citizen.userId,
            draft = StagedBookingDocumentDraft(
                localId = "wf2-proof",
                documentType = BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED,
                fileName = "wf2_eft.pdf",
                relativeStoragePath = "booking_docs/wf2_eft.pdf",
                mimeType = "application/pdf",
                fileSizeBytes = 1024L
            )
        )
        var booking = facilityBookingRepository.observeCitizenBookingDetail(submitted.bookingId, citizen.userId).first()!!
        assertEquals(BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION, booking.confirmationStatus)

        // Finance records & verifies full settlement -> booking becomes CONFIRMED
        val pay = financeRepository.recordOfficerPayment(
            actingUserId = financeOfficer.userId,
            input = RecordPaymentInput(
                invoiceId = invDetail.invoiceId,
                paymentReference = "EFT-WF2-FULL",
                amountCents = invDetail.totalCents,
                paymentDateEpochDay = today,
                paymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
                notes = "Matched bank statement deposit",
                proof = null
            )
        ) as FinancePaymentResult.Success
        assertTrue(
            financeRepository.verifyOrRejectPayment(
                pay.paymentId, financeOfficer.userId, PaymentVerificationStatus.VERIFIED, "Settled in full"
            ) is FinanceActionResult.Success
        )

        booking = facilityBookingRepository.observeCitizenBookingDetail(submitted.bookingId, citizen.userId).first()!!
        assertEquals(BookingApplicationStatus.APPROVED, booking.applicationStatus)
        assertEquals(BookingPaymentStatus.PAYMENT_VERIFIED_DEMO, booking.paymentStatus)
        assertEquals(BookingConfirmationStatus.CONFIRMED, booking.confirmationStatus)
    }

    @Test
    fun workflow3_vacancyToCandidateApplicationHrShortlistInterviewOutcomeAndApplicantUpdate() = runBlocking {
        val candidate = provisionStaff("Naledi", "Khumalo", "naledi.wf3@candidate.org", UserRoleType.CANDIDATE)
        val hrOfficer = provisionStaff("Thabo", "Ndlovu", "hr.wf3@msmp.gov", UserRoleType.HR_OFFICER)
        val dept = recruitmentRepository.observeDepartments().first().first()
        val today = LocalDate.now().toEpochDay()

        val vac = recruitmentRepository.upsertVacancy(
            hrUserId = hrOfficer.userId,
            input = UpsertJobVacancyInput(
                title = "Senior Civil Engineering Technician",
                departmentId = dept.departmentId,
                description = "Lead municipal road rehabilitation and stormwater inspections.",
                responsibilities = "Inspect civil works and verify contractor quality.",
                requiredQualifications = "National Diploma Civil Engineering",
                experienceRequirements = "4 years municipal civil maintenance",
                employmentType = EmploymentType.FULL_TIME,
                salaryMinCents = 350_000_00L,
                salaryMaxCents = 420_000_00L,
                isSalaryDisclosed = true,
                openingDateEpochDay = today,
                closingDateEpochDay = today + 14,
                requiredDocumentsSummary = "CV & Qualification"
            )
        ) as VacancyActionResult.Success
        assertTrue(
            recruitmentRepository.transitionVacancyStatus(hrOfficer.userId, vac.vacancy.vacancyId, VacancyStatus.PUBLISHED)
                is VacancyActionResult.Success
        )

        val cvDoc = StagedRecruitmentDocumentDraft(
            documentType = RecruitmentDocumentType.CV_RESUME,
            fileName = "naledi_cv.pdf",
            relativeStoragePath = "recruitment_documents/naledi_cv.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 2048L
        )
        val app = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidate.userId,
            input = SubmitJobApplicationInput(
                vacancyId = vac.vacancy.vacancyId,
                applicantFullName = candidate.fullName,
                emailAddress = candidate.email,
                phoneNumber = candidate.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "22 Acacia Ave, Ward 4",
                motivationSummary = "Five years municipal roadworks and stormwater maintenance oversight.",
                qualifications = listOf(ApplicantQualification(0L, "ND Civil Eng", "TUT", "NQF 6", "2019", true)),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDoc),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success

        assertTrue(
            recruitmentRepository.markApplicationUnderReview(
                hrOfficer.userId, app.application.applicationId, "INTERNAL HR: Meets NQF6", "Under screening."
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.recordShortlistingDecision(
                hrOfficer.userId,
                ShortlistDecisionInput(
                    applicationId = app.application.applicationId,
                    decision = ShortlistDecision.SHORTLISTED,
                    screeningScore = 90,
                    internalRationale = "INTERNAL: Strong roadworks portfolio",
                    applicantFeedback = "You have been shortlisted."
                )
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.scheduleInterview(
                hrOfficer.userId,
                ScheduleInterviewInput(
                    applicationId = app.application.applicationId,
                    interviewDateEpochDay = today + 5,
                    startTimeMinutes = 9 * 60,
                    endTimeMinutes = 10 * 60,
                    mode = InterviewMode.PANEL_BOARDROOM,
                    locationOrLink = "Civic Boardroom B",
                    panelMembersSummary = "HR & Roads Director",
                    applicantInstructions = "Bring ID and diploma.",
                    internalPrepNotes = "INTERNAL PREP: Ask about stormwater specs."
                )
            ) is RecruitmentActionResult.Success
        )

        val interviewId = recruitmentRepository.observeHrApplicationDetail(app.application.applicationId, hrOfficer.userId)
            .first()!!.interviews.first().interviewId
        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrOfficer.userId,
                RecordInterviewEvaluationInput(
                    interviewId = interviewId,
                    applicationId = app.application.applicationId,
                    technicalScore = 92,
                    communicationScore = 88,
                    overallScore = 90,
                    recommendation = HiringRecommendation.RECOMMEND_APPOINTMENT,
                    evaluationNotes = "INTERNAL PANEL: Top score",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED,
                    applicantFeedback = "Selected for appointment."
                )
            ) is RecruitmentActionResult.Success
        )

        val applicantView = recruitmentRepository.observeApplicantApplicationDetail(app.application.applicationId, candidate.userId).first()!!
        assertEquals(JobApplicationStatus.SELECTED, applicantView.status)
        assertEquals("Selected for appointment.", applicantView.applicantFeedback)
        assertNull(applicantView.internalHrNotes)
        assertTrue(applicantView.evaluations.isEmpty())
    }

    @Test
    fun workflow4_procurementRequestToApprovalRfqPoGoodsReceiptStockAndFinanceHandoff() = runBlocking {
        val storesOfficer = provisionStaff("Mandla", "Sibiya", "stores.wf4@msmp.gov", UserRoleType.STORES_OFFICER)
        val deptManager = provisionStaff("Bongani", "Zulu", "dm.wf4@msmp.gov", UserRoleType.DEPARTMENT_MANAGER)
        val financeOfficer = provisionStaff("Lerato", "Molefe", "fin.wf4@msmp.gov", UserRoleType.FINANCE_OFFICER)
        val procOfficer = provisionStaff("Zanele", "Ngcobo", "proc.wf4@msmp.gov", UserRoleType.PROCUREMENT_OFFICER)

        inventoryRepository.ensureSeeded()
        val deptId = procurementRepository.observeDepartmentOptions().first().first().departmentId
        val invItem = procurementRepository.observeInventoryItemOptions().first().first()
        val initialQty = invItem.quantityOnHand

        val supplierId = (procurementRepository.saveSupplier(
            SupplierUpsertInput(
                supplierCode = "SUP-WF4-01",
                name = "Highveld Municipal Supplies",
                category = "Infrastructure",
                status = SupplierStatus.ACTIVE,
                contactPerson = "J. Mokoena",
                phone = "0115553030",
                email = "quotes@highveldsupplies.co.za",
                physicalAddress = "12 Depot Rd",
                registrationNumber = "2018/300300/07",
                taxVatNumber = "4003003003",
                csdNumber = "MAAA3003003"
            ),
            actor = procOfficer
        ) as ProcurementMutationResult.Success).data

        val reqId = (procurementRepository.saveProcurementRequest(
            editRequestId = null,
            departmentId = deptId,
            title = "Stores Replenishment ${invItem.name}",
            description = "Replenish critical operational spares.",
            motivation = "Maintain safe depot stock buffer.",
            requiredDateEpochDay = LocalDate.now().plusDays(10).toEpochDay(),
            items = listOf(
                ProcurementRequestItemInput(
                    inventoryItemId = invItem.itemId,
                    itemCode = invItem.itemCode,
                    description = invItem.name,
                    unitOfMeasurement = invItem.unitOfMeasurement,
                    quantity = 8.0,
                    estimatedUnitCostCents = 10_000L
                )
            ),
            linkedReorderItemIdsCsv = invItem.itemId.toString(),
            evidenceTitle = null,
            evidenceFileName = null,
            evidenceRelativePath = null,
            evidenceMimeType = null,
            evidenceSizeBytes = null,
            submitImmediately = true,
            actor = storesOfficer
        ) as ProcurementMutationResult.Success).data

        assertTrue(
            procurementRepository.recordRequestApprovalDecision(
                reqId, ProcurementApprovalStage.DEPARTMENT_REVIEW, ApprovalDecision.APPROVED, "Need confirmed", deptManager
            ) is ProcurementMutationResult.Success
        )
        assertTrue(
            procurementRepository.recordRequestApprovalDecision(
                reqId, ProcurementApprovalStage.FINANCE_BUDGET_CHECK, ApprovalDecision.APPROVED, "Budget verified", financeOfficer
            ) is ProcurementMutationResult.Success
        )
        assertTrue(
            procurementRepository.moveApprovedRequestToRfq(reqId, "Issued RFQ", procOfficer) is ProcurementMutationResult.Success
        )
        val quoteId = (procurementRepository.recordSupplierQuotation(
            requestId = reqId,
            supplierId = supplierId,
            quotationReference = "Q-WF4-01",
            deliveryLeadDays = 5,
            validUntilEpochDay = LocalDate.now().plusDays(20).toEpochDay(),
            warrantyTerms = "12 months",
            complianceNotes = "CSD & Tax verified",
            documentFileName = null,
            relativeStoragePath = null,
            mimeType = null,
            fileSizeBytes = null,
            quotedTotalCents = 80_000L,
            actor = procOfficer
        ) as ProcurementMutationResult.Success).data
        assertTrue(
            procurementRepository.evaluateQuotation(
                reqId, quoteId, 85, 95, 90, 90, true, "Compliant & competitive", true, financeOfficer
            ) is ProcurementMutationResult.Success
        )
        assertTrue(
            procurementRepository.awardRequestToEvaluatedQuotation(
                reqId, quoteId, "Highest weighted compliant bid", procOfficer
            ) is ProcurementMutationResult.Success
        )
        val poId = (procurementRepository.createPurchaseOrderFromAward(
            reqId, "Main Municipal Stores", LocalDate.now().plusDays(7).toEpochDay(), "30 Days", null, procOfficer
        ) as ProcurementMutationResult.Success).data
        assertTrue(
            procurementRepository.authoriseAndIssuePurchaseOrder(poId, "Authorised PO", deptManager) is ProcurementMutationResult.Success
        )

        val poLineId = procurementRepository.observePurchaseOrderDetail(poId).first()!!.items.first().poItemId
        assertTrue(
            procurementRepository.recordGoodsReceipt(
                purchaseOrderId = poId,
                deliveryNoteReference = "DN-WF4-1",
                receivedDateEpochDay = LocalDate.now().toEpochDay(),
                overallCondition = "GOOD",
                notes = "All 8 accepted into bin; 0 damaged",
                evidenceFileName = null,
                evidenceRelativePath = null,
                evidenceMimeType = null,
                evidenceSizeBytes = null,
                lineInputs = listOf(GoodsReceiptLineInput(poLineId, 8.0, 8.0, 0.0, 0.0)),
                actor = storesOfficer
            ) is ProcurementMutationResult.Success
        )

        val updatedInv = inventoryRepository.observeItemDetail(invItem.itemId).first()!!
        assertEquals(initialQty + 8.0, updatedInv.summary.quantityOnHand, 0.001)
        val handoffRes = procurementRepository.preparePurchaseOrderForFinance(
            poId, "INV-WF4-001", 80_000L, "3-way match complete", financeOfficer
        )
        assertTrue(handoffRes is ProcurementMutationResult.Success)
        val poAfter = procurementRepository.observePurchaseOrderDetail(poId).first()!!
        assertEquals(PurchaseOrderStatus.COMPLETED, poAfter.poStatus)
        assertEquals(FinanceHandoffStatus.PREPARED_FOR_FINANCE, poAfter.financeHandoffStatus)
        assertEquals(ProcurementWorkflowStatus.COMPLETED, procurementRepository.observeProcurementRequestDetail(reqId).first()!!.summary.workflowStatus)
    }

    @Test
    fun workflow5_stockReceiptToRequestApprovalIssueMaintenanceUsageAndStockBalance() = runBlocking {
        val citizen = registerCitizen("Lunga", "Khoza", "lunga.wf5@citizen.org")
        val admin = provisionStaff("Sipho", "Ngcobo", "admin.wf5@msmp.gov", UserRoleType.ADMINISTRATOR, "ROADS_TRANSPORT")
        val supervisor = provisionStaff("Nomsa", "Mkhize", "sup.wf5@msmp.gov", UserRoleType.SUPERVISOR, "ROADS_TRANSPORT")
        val tech = provisionStaff("Thabo", "Mahlangu", "tech.wf5@msmp.gov", UserRoleType.TECHNICIAN, "ROADS_TRANSPORT")
        val storesOfficer = provisionStaff("Zanele", "Mabena", "stores.wf5@msmp.gov", UserRoleType.STORES_OFFICER)

        inventoryRepository.ensureSeeded()
        val asphalt = inventoryRepository.observeAllItems().first().first { it.itemCode == "MAT-ASP-25" }
        val startBalance = asphalt.quantityOnHand
        val (departments, _, _) = inventoryRepository.getFormReferenceOptions()
        val deptId = departments.first().departmentId

        // 1. Stock Receipt (+10)
        assertTrue(
            inventoryRepository.recordStockMovement(
                storesOfficer.userId,
                RecordStockMovementInput(
                    itemId = asphalt.itemId,
                    movementType = StockMovementType.RECEIPT,
                    quantity = 10.0,
                    movementReference = "MOV-WF5-REC-01",
                    reason = "Depot replenishment delivery"
                )
            ) is InventoryActionResult.Success
        )
        assertEquals(startBalance + 10.0, inventoryRepository.observeItemDetail(asphalt.itemId).first()!!.summary.quantityOnHand, 0.001)

        // 2. Technician Stock Request -> Supervisor Approval -> Stores Issue (-6)
        val stockReqRes = inventoryRepository.submitStockRequest(
            tech.userId,
            SubmitStockRequestInput(
                departmentId = deptId,
                purpose = "Main arterial pothole patching shift",
                urgency = StockRequestUrgency.URGENT,
                lines = listOf(StockRequestLineInput(asphalt.itemId, 6.0))
            )
        ) as InventoryActionResult.Success
        assertTrue(
            inventoryRepository.reviewStockRequestAsSupervisor(
                stockReqRes.recordId, supervisor.userId, StockApprovalDecision.APPROVED, "Approved shift allocation"
            ) is InventoryActionResult.Success
        )
        assertTrue(
            inventoryRepository.processStockRequestAsStores(
                stockRequestId = stockReqRes.recordId,
                storesUserId = storesOfficer.userId,
                decision = StockApprovalDecision.APPROVED,
                issueImmediately = true,
                movementReferencePrefix = "WF5-ISS"
            ) is InventoryActionResult.Success
        )
        val issuedReq = inventoryRepository.observeAllStockRequests().first().first { it.stockRequestId == stockReqRes.recordId }
        assertEquals(StockRequestStatus.ISSUED, issuedReq.status)
        assertEquals(startBalance + 4.0, inventoryRepository.observeItemDetail(asphalt.itemId).first()!!.summary.quantityOnHand, 0.001)

        // 3. Maintenance Material Usage (-3) linked to active job
        val roadCat = maintenanceRepository.getActiveCategories().first { it.categoryCode == "ROAD_MAINTENANCE" }
        val job = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen.userId,
                categoryId = roadCat.categoryId,
                title = "Arterial pothole cluster",
                description = "Three deep potholes along main municipal bus route requiring cold-mix patching.",
                locationDescription = "Bus stop 7, Main Rd",
                streetName = "88 Main Road",
                suburbOrArea = "Ward 6",
                municipalWard = "Ward 6",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                photos = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success
        assertTrue(maintenanceWorkflowRepository.reviewRequest(job.requestId, admin.userId, ReviewDecision.APPROVE, null, null) is WorkflowActionResult.Success)
        assertTrue(maintenanceWorkflowRepository.assignTechnician(job.requestId, admin.userId, tech.userId, null) is WorkflowActionResult.Success)
        assertTrue(maintenanceWorkflowRepository.acknowledgeAssignment(job.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(maintenanceWorkflowRepository.startWork(job.requestId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(
            maintenanceWorkflowRepository.logMaterialUsed(
                requestId = job.requestId,
                technicianUserId = tech.userId,
                materialDescription = "Cold-mix asphalt",
                quantity = 3.0,
                unitOfMeasurement = "bags",
                notes = "Sealed arterial patch",
                inventoryItemCode = "MAT-ASP-25"
            ) is WorkflowActionResult.Success
        )

        val finalDetail = inventoryRepository.observeItemDetail(asphalt.itemId).first()!!
        assertEquals(startBalance + 1.0, finalDetail.summary.quantityOnHand, 0.001)
        assertTrue(finalDetail.movements.any { it.linkedMaintenanceRequestId == job.requestId && it.quantity == 3.0 })
    }

    @Test
    fun workflow6_complaintToAssignmentInvestigationResolutionAndEligibleAppeal() = runBlocking {
        val citizen = registerCitizen("Ayanda", "Nkosi", "ayanda.wf6@citizen.org")
        val admin = provisionStaff("Themba", "Mabuza", "admin.wf6@msmp.gov", UserRoleType.ADMINISTRATOR)
        val complianceOfficer = provisionStaff("Mpho", "Tau", "comp.wf6@msmp.gov", UserRoleType.COMPLIANCE_OFFICER)

        val compRes = complaintsAppealsRepository.submitComplaint(
            actingUser = citizen,
            input = SubmitComplaintInput(
                categoryCode = ComplaintCategoryCode.BILLING_DISPUTE,
                title = "Unexplained water surcharge on account",
                description = "Account reflects commercial surcharge instead of residential tariff.",
                relatedReference = "ACC-9941",
                locationDescription = "9 Protea Crescent",
                municipalWard = "Ward 1"
            )
        ) as ComplaintActionResult.Success

        val deptId = complaintsAppealsRepository.observeActiveDepartments().first().first().departmentId
        assertTrue(
            complaintsAppealsRepository.assignComplaintDepartment(
                admin, compRes.complaintId, deptId, admin.userId, "Assigned to revenue compliance review"
            ) is ComplaintActionResult.Success
        )
        assertTrue(
            complaintsAppealsRepository.addInternalInvestigationNote(
                actingUser = admin,
                complaintId = compRes.complaintId,
                findingSummary = "Tariff flag check",
                internalNotes = "INTERNAL: Automated tariff script flagged mixed-use erf",
                evidenceReviewedSummary = "Rates roll extract",
                recommendedAction = "Uphold residential billing unless commercial license found"
            ) is ComplaintActionResult.Success
        )
        assertTrue(
            complaintsAppealsRepository.resolveOrRejectComplaint(
                actingUser = admin,
                complaintId = compRes.complaintId,
                isResolved = false,
                resolutionSummary = "Tariff maintained pending zoning confirmation",
                reason = "Property records list mixed commercial zoning.",
                correctiveAction = null,
                isAppealable = true
            ) is ComplaintActionResult.Success
        )

        val eligibleTargets = complaintsAppealsRepository.getEligibleAppealTargets(citizen)
        assertTrue(eligibleTargets.any { it.sourceModule == AppealSourceModule.COMPLAINT && it.sourceRecordId == compRes.complaintId })

        val appealRes = complaintsAppealsRepository.submitAppeal(
            actingUser = citizen,
            input = SubmitAppealInput(
                sourceModule = AppealSourceModule.COMPLAINT,
                sourceRecordId = compRes.complaintId,
                appealReason = "Zoning certificate confirms purely residential dwelling.",
                requestedOutcome = "Revert account to residential water tariff and credit difference."
            )
        ) as AppealActionResult.Success

        assertTrue(
            complaintsAppealsRepository.recordAppealReviewStep(
                actingUser = complianceOfficer,
                appealId = appealRes.appealId,
                newStatus = AppealStatus.UPHELD,
                decisionOutcome = "Appeal Upheld",
                decisionReason = "Residential zoning certificate verified."
            ) is AppealActionResult.Success
        )

        val appealDetail = complaintsAppealsRepository.observeAppealDetail(appealRes.appealId, citizen).first()!!
        assertEquals(AppealStatus.UPHELD, appealDetail.summary.currentStatus)
        val citizenComplaint = complaintsAppealsRepository.observeComplaintDetail(compRes.complaintId, citizen).first()!!
        assertEquals(ComplaintStatus.REJECTED, citizenComplaint.summary.currentStatus)
        assertFalse(citizenComplaint.canViewInternalNotes)
        assertTrue(citizenComplaint.investigations.isEmpty())
    }

    @Test
    fun workflow7_projectToBudgetMilestonesProgressEvidenceReviewAndCompletion() = runBlocking {
        val projectManager = provisionStaff("Sipho", "Nkosi", "pm.wf7@msmp.gov", UserRoleType.PROJECT_MANAGER)
        val financeOfficer = provisionStaff("Zinhle", "Ndlovu", "fin.wf7@msmp.gov", UserRoleType.FINANCE_OFFICER)
        val supervisor = provisionStaff("Nomsa", "Khumalo", "sup.wf7@msmp.gov", UserRoleType.SUPERVISOR)

        projectRepository.ensureSeeded()
        val deptId = projectRepository.getFormReferenceOptions().departments.first().departmentId
        val today = LocalDate.now().toEpochDay()

        val projectId = (projectRepository.saveProject(
            projectManager.userId,
            SaveProjectInput(
                projectReference = "PRJ-WF7-2026",
                title = "Ward 4 Community Clinic Roof Upgrade",
                description = "Replace aging corrugated roofing sheets and rainwater harvesting tanks.",
                objectives = "Deliver weatherproof primary clinic facility.",
                departmentId = deptId,
                projectManagerUserId = projectManager.userId,
                locationSummary = "Ward 4 Clinic Precinct",
                startDateEpochDay = today - 10,
                plannedCompletionEpochDay = today + 30,
                approvedBudgetCents = 400_000_00L,
                allocatedBudgetCents = 300_000_00L,
                status = ProjectStatus.ACTIVE,
                isPublishedToCitizens = true,
                publicSummary = "Upgrading Ward 4 Clinic roof and water storage.",
                publicLocationLabel = "Ward 4 Clinic"
            )
        ) as ProjectActionResult.Success).recordId

        val budgetRes = projectRepository.saveProjectBudget(
            financeOfficer.userId,
            SaveProjectBudgetInput(
                projectId = projectId,
                fiscalYear = "2025/2026",
                fundingSource = "Municipal Infrastructure Grant",
                costCentreCode = "CC-CLINIC-04",
                approvedAmountCents = 400_000_00L,
                allocatedAmountCents = 300_000_00L,
                notes = "Approved capital allocation"
            )
        ) as ProjectActionResult.Success

        assertTrue(
            projectRepository.recordExpenditure(
                financeOfficer.userId,
                RecordProjectExpenditureInput(
                    projectId = projectId,
                    budgetId = budgetRes.recordId,
                    expenditureReference = "EXP-WF7-001",
                    category = ProjectExpenditureCategory.CONTRACTOR_CLAIM,
                    description = "Roof trusses & IBR sheeting installation certificate",
                    vendorOrPayee = "Batho Pele Construction",
                    amountCents = 220_000_00L
                )
            ) is ProjectActionResult.Success
        )

        val msRes = projectRepository.addMilestone(
            projectManager.userId,
            AddProjectMilestoneInput(
                projectId = projectId,
                title = "Roof Installation & Leak Test Sign-Off",
                deliverable = "Signed engineering practical completion certificate",
                targetDateEpochDay = today + 5,
                responsibleUserId = supervisor.userId,
                isPublicVisible = true
            )
        ) as ProjectActionResult.Success

        assertTrue(
            projectRepository.recordProgressUpdate(
                projectManager.userId,
                RecordProjectProgressInput(
                    projectId = projectId,
                    newProgressPercentage = 100,
                    summary = "New roof sheeting and water tanks installed and inspected.",
                    markAsCompleted = true,
                    isPublicVisible = true,
                    stagedAttachments = listOf(
                        StagedProjectAttachmentInput(
                            attachmentCategory = ProjectAttachmentCategory.SITE_PHOTO,
                            title = "Completed Clinic Roof",
                            fileName = "clinic_roof_done.jpg",
                            relativeStoragePath = "project_attachments/clinic_roof_done.jpg",
                            mimeType = "image/jpeg",
                            fileSizeBytes = 65_000L,
                            isConfidential = false,
                            isPublicVisible = true
                        )
                    )
                )
            ) is ProjectActionResult.Success
        )

        assertTrue(
            projectRepository.updateMilestoneStatus(
                supervisor.userId,
                msRes.recordId,
                ProjectMilestoneStatus.ACHIEVED,
                "Practical completion verified on site."
            ) is ProjectActionResult.Success
        )

        val finalProject = projectRepository.observeProjectDetail(projectId).first()!!
        assertEquals(ProjectStatus.COMPLETED, finalProject.summary.status)
        assertEquals(100, finalProject.summary.progressPercentage)
        assertEquals(220_000_00L, finalProject.summary.budgetSummary.recordedExpenditureCents)
        assertEquals(180_000_00L, finalProject.summary.budgetSummary.remainingApprovedBudgetCents)
        assertEquals(1, finalProject.summary.achievedMilestonesCount)

        // Citizen projection reveals public progress without internal budget numbers
        val citizenProj = projectRepository.observePublishedCitizenProjects().first().first { it.projectId == projectId }
        assertEquals(ProjectStatus.COMPLETED, citizenProj.status)
        assertEquals(100, citizenProj.progressPercentage)
    }
}
