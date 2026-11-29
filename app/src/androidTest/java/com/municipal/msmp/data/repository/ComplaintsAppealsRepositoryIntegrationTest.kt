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
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AppealActionResult
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.ComplaintActionResult
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.ConsultationStance
import com.municipal.msmp.domain.model.ConsultationStatus
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.LocalEvidenceDraft
import com.municipal.msmp.domain.model.ParticipationActionResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.SubmitAppealInput
import com.municipal.msmp.domain.model.SubmitComplaintInput
import com.municipal.msmp.domain.model.SubmitConsultationResponseInput
import com.municipal.msmp.domain.model.UserRoleType
import java.io.File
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
class ComplaintsAppealsRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var repository: ComplaintsAppealsRepositoryImpl
    private lateinit var attachmentStorageManager: AttachmentStorageManager
    private val createdFiles = mutableListOf<String>()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        attachmentStorageManager = AttachmentStorageManager(context)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        repository = ComplaintsAppealsRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    @After
    fun tearDown() {
        createdFiles.forEach { attachmentStorageManager.deleteManagedFile(it) }
        database.close()
    }

    private fun createManagedComplaintEvidence(fileName: String): String {
        val relativePath = "${AttachmentStorageManager.COMPLAINT_EVIDENCE_DIRECTORY_NAME}/$fileName"
        val target: File = attachmentStorageManager.resolveManagedFile(relativePath)
            ?: error("Could not resolve managed file path for $relativePath")
        target.parentFile?.mkdirs()
        target.writeText("Sample municipal complaint evidence bytes")
        createdFiles += relativePath
        return relativePath
    }

    private fun createManagedAppealEvidence(fileName: String): String {
        val relativePath = "${AttachmentStorageManager.APPEAL_EVIDENCE_DIRECTORY_NAME}/$fileName"
        val target: File = attachmentStorageManager.resolveManagedFile(relativePath)
            ?: error("Could not resolve managed file path for $relativePath")
        target.parentFile?.mkdirs()
        target.writeText("Sample municipal appeal evidence bytes")
        createdFiles += relativePath
        return relativePath
    }

    @Test
    fun migration9To10_preservesExistingUsersAndCreatesAllBatch11Tables() {
        val dbName = "msmp_migration_9_10_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(9) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Nomsa Dlamini', 'Nomsa', 'Dlamini', 'nomsa@citizen.org', '0829991111', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_9_10.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("nomsa@citizen.org", c.getString(0))
        }

        val expectedTables = listOf(
            "complaint_categories",
            "complaints",
            "complaint_attachments",
            "complaint_assignments",
            "complaint_status_history",
            "complaint_investigations",
            "complaint_resolutions",
            "appeals",
            "appeal_evidence",
            "appeal_decisions",
            "public_announcements",
            "public_consultations",
            "consultation_responses"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_9_10", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun complaintWorkflow_enforcesOwnershipPrivateInvestigationNotesAndLifecycle() = runBlocking {
        val citizenA = (authRepository.registerCitizen(
            "Lindiwe", "Mokoena", "lindiwe@citizen.org", "0821000001", null, "StrongPass1!"
        ) as RegistrationResult.Success).user
        val citizenB = (authRepository.registerCitizen(
            "Kagiso", "Molefe", "kagiso@citizen.org", "0821000002", null, "StrongPass2!"
        ) as RegistrationResult.Success).user
        val adminOfficer = (authRepository.provisionLocalDemoAccount(
            "Thabo", "Sithole", "admin.complaints@msmp.gov", "0115550001", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val evidencePath = createManagedComplaintEvidence("meter_bill.pdf")
        val submitResult = repository.submitComplaint(
            actingUser = citizenA,
            input = SubmitComplaintInput(
                categoryCode = ComplaintCategoryCode.BILLING_DISPUTE,
                title = "Incorrect Municipal Water Billing",
                description = "Charged double tariff for March 2026 billing period despite verified meter reading.",
                relatedReference = "INV-2026-00412",
                locationDescription = "14 Protea Avenue, Ward 3",
                municipalWard = "Ward 3",
                attachments = listOf(
                    LocalEvidenceDraft(
                        fileName = "meter_bill.pdf",
                        relativeStoragePath = evidencePath,
                        mimeType = "application/pdf",
                        fileSizeBytes = 41L
                    )
                )
            )
        ) as ComplaintActionResult.Success

        val complaintId = submitResult.complaintId
        val citizenViewInitial = repository.observeComplaintDetail(complaintId, citizenA).first()!!
        assertTrue(citizenViewInitial.summary.complaintReference.startsWith("CMP-"))
        assertEquals(ComplaintStatus.SUBMITTED, citizenViewInitial.summary.currentStatus)
        assertEquals(1, citizenViewInitial.attachments.size)

        // Ownership isolation: Citizen B cannot view Citizen A's complaint
        assertNull(repository.observeComplaintDetail(complaintId, citizenB).first())
        assertTrue(repository.observeCitizenComplaints(citizenB.userId).first().isEmpty())

        // Officer acknowledges, assigns department, requests info, records PRIVATE note, escalates, resolves, closes
        assertTrue(
            repository.acknowledgeAndReviewComplaint(
                adminOfficer,
                complaintId,
                "Complaint acknowledged by Billing Governance Desk."
            ) is ComplaintActionResult.Success
        )

        val departments = repository.observeActiveDepartments().first()
        assertTrue(departments.isNotEmpty())
        assertTrue(
            repository.assignComplaintDepartment(
                actingUser = adminOfficer,
                complaintId = complaintId,
                departmentId = departments.first().departmentId,
                officerUserId = adminOfficer.userId,
                assignmentReason = "Assigned to Revenue & Billing audit team"
            ) is ComplaintActionResult.Success
        )

        assertTrue(
            repository.requestComplaintInformation(
                adminOfficer,
                complaintId,
                "Please provide photo of current water meter dial."
            ) is ComplaintActionResult.Success
        )
        assertTrue(
            repository.observeComplaintDetail(complaintId, citizenA).first()!!.canReplyToInfoRequest
        )

        val replyPath = createManagedComplaintEvidence("meter_dial.jpg")
        assertTrue(
            repository.submitCitizenComplaintReply(
                actingUser = citizenA,
                complaintId = complaintId,
                replyText = "Attached current meter dial photo showing 00418 kL.",
                attachments = listOf(
                    LocalEvidenceDraft(
                        fileName = "meter_dial.jpg",
                        relativeStoragePath = replyPath,
                        mimeType = "image/jpeg",
                        fileSizeBytes = 41L
                    )
                )
            ) is ComplaintActionResult.Success
        )

        // Record strictly PRIVATE internal investigation note
        val secretInternalText = "INTERNAL AUDIT: Clerk entered wrong multiplier; disciplinary follow-up scheduled."
        assertTrue(
            repository.addInternalInvestigationNote(
                actingUser = adminOfficer,
                complaintId = complaintId,
                findingSummary = "Tariff multiplier misapplied by billing batch",
                internalNotes = secretInternalText,
                evidenceReviewedSummary = "Meter dial photo + March ledger",
                recommendedAction = "Issue credit note and retrain billing clerk"
            ) is ComplaintActionResult.Success
        )

        // Verify Citizen view NEVER exposes internal investigation notes or non-citizen-visible history
        val citizenAfterNote = repository.observeComplaintDetail(complaintId, citizenA).first()!!
        assertFalse(citizenAfterNote.canViewInternalNotes)
        assertTrue(citizenAfterNote.investigations.isEmpty())
        assertTrue(citizenAfterNote.statusHistory.all { it.isCitizenVisible })
        assertFalse(citizenAfterNote.statusHistory.any { it.reason.contains("INTERNAL AUDIT") })

        // Officer view DOES include the private investigation note
        val officerView = repository.observeComplaintDetail(complaintId, adminOfficer).first()!!
        assertTrue(officerView.canViewInternalNotes)
        assertEquals(1, officerView.investigations.size)
        assertEquals(secretInternalText, officerView.investigations.first().internalNotes)

        assertTrue(
            repository.escalateComplaint(
                adminOfficer,
                complaintId,
                "Escalated for senior revenue credit approval."
            ) is ComplaintActionResult.Success
        )
        assertTrue(
            repository.resolveOrRejectComplaint(
                actingUser = adminOfficer,
                complaintId = complaintId,
                isResolved = true,
                resolutionSummary = "Tariff corrected and credit adjustment approved",
                reason = "Meter photo confirmed overcharge on March 2026 statement.",
                correctiveAction = "Credit note R420 applied to next municipal bill.",
                isAppealable = true
            ) is ComplaintActionResult.Success
        )
        val resolvedCitizenView = repository.observeComplaintDetail(complaintId, citizenA).first()!!
        assertEquals(ComplaintStatus.RESOLVED, resolvedCitizenView.summary.currentStatus)
        assertTrue(resolvedCitizenView.canAppeal)

        assertTrue(
            repository.closeComplaint(
                adminOfficer,
                complaintId,
                "Resolution communicated and closed."
            ) is ComplaintActionResult.Success
        )
        val closedCitizenView = repository.observeComplaintDetail(complaintId, citizenA).first()!!
        assertEquals(ComplaintStatus.CLOSED, closedCitizenView.summary.currentStatus)
    }

    @Test
    fun appealsAndPublicParticipation_enforceSelfReviewBlockAndPiiFreeConsultationViews() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Sibusiso", "Ndlovu", "sibusiso@citizen.org", "0822000001", null, "StrongPass1!"
        ) as RegistrationResult.Success).user
        val otherCitizen = (authRepository.registerCitizen(
            "Precious", "Khumalo", "precious@citizen.org", "0822000002", null, "StrongPass2!"
        ) as RegistrationResult.Success).user
        val complianceOfficer = (authRepository.provisionLocalDemoAccount(
            "Mpho", "Tau", "compliance@msmp.gov", "0115550002", "CompPass1!",
            UserRoleType.COMPLIANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val adminReviewer = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Mabuza", "admin.appeals@msmp.gov", "0115550003", "AdminPass2!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        // Compliance officer logs a personal complaint, which gets rejected by Admin -> eligible for appeal
        val cRes = repository.submitComplaint(
            actingUser = complianceOfficer,
            input = SubmitComplaintInput(
                categoryCode = ComplaintCategoryCode.PUBLIC_FACILITY,
                title = "Community Park Gate Locked Early",
                description = "Park gates closed at 16:00 instead of published 18:00 hours.",
                locationDescription = "Ward 2 Central Park"
            )
        ) as ComplaintActionResult.Success
        assertTrue(
            repository.resolveOrRejectComplaint(
                actingUser = adminReviewer,
                complaintId = cRes.complaintId,
                isResolved = false,
                resolutionSummary = "Temporary winter closing hours were posted",
                reason = "Facility notice applied winter schedule.",
                correctiveAction = null,
                isAppealable = true
            ) is ComplaintActionResult.Success
        )

        val eligible = repository.getEligibleAppealTargets(complianceOfficer)
        assertTrue(eligible.any { it.sourceModule == AppealSourceModule.COMPLAINT && it.sourceRecordId == cRes.complaintId })

        val appealEvidencePath = createManagedAppealEvidence("gate_schedule.pdf")
        val appealRes = repository.submitAppeal(
            actingUser = complianceOfficer,
            input = SubmitAppealInput(
                sourceModule = AppealSourceModule.COMPLAINT,
                sourceRecordId = cRes.complaintId,
                appealReason = "Municipal notice board still listed 18:00 closing throughout May.",
                requestedOutcome = "Restore 18:00 closing hours or update all signage.",
                evidence = listOf(
                    LocalEvidenceDraft(
                        fileName = "gate_schedule.pdf",
                        relativeStoragePath = appealEvidencePath,
                        mimeType = "application/pdf",
                        fileSizeBytes = 40L
                    )
                )
            )
        ) as AppealActionResult.Success
        val appealId = appealRes.appealId

        // Duplicate active appeal blocked
        val dupAppeal = repository.submitAppeal(
            actingUser = complianceOfficer,
            input = SubmitAppealInput(
                sourceModule = AppealSourceModule.COMPLAINT,
                sourceRecordId = cRes.complaintId,
                appealReason = "Duplicate filing",
                requestedOutcome = "Duplicate"
            )
        )
        assertTrue(dupAppeal is AppealActionResult.ValidationError)

        // Separation of duties: appellant (even with COMPLIANCE_OFFICER role) CANNOT decide own appeal
        val selfReviewAttempt = repository.recordAppealReviewStep(
            actingUser = complianceOfficer,
            appealId = appealId,
            newStatus = AppealStatus.UPHELD,
            decisionOutcome = "Self-approved",
            decisionReason = "Should fail separation of duties"
        )
        assertTrue(selfReviewAttempt is AppealActionResult.AccessDenied)

        // Independent reviewer upholds and closes appeal
        assertTrue(
            repository.recordAppealReviewStep(
                actingUser = adminReviewer,
                appealId = appealId,
                newStatus = AppealStatus.UNDER_REVIEW,
                decisionOutcome = "Appeal Assigned for Review",
                decisionReason = "Inspecting park signage logs."
            ) is AppealActionResult.Success
        )
        assertTrue(
            repository.recordAppealReviewStep(
                actingUser = adminReviewer,
                appealId = appealId,
                newStatus = AppealStatus.UPHELD,
                decisionOutcome = "Appeal Upheld",
                decisionReason = "Signage remained outdated; 18:00 hours restored.",
                remedialInstructions = "Update park signage within 5 working days."
            ) is AppealActionResult.Success
        )
        val appealDetail = repository.observeAppealDetail(appealId, complianceOfficer).first()!!
        assertEquals(AppealStatus.UPHELD, appealDetail.summary.currentStatus)
        assertEquals(3, appealDetail.decisions.size)

        // Public participation: open consultation accepts response without exposing PII
        val consultations = repository.observeConsultations(citizen).first()
        val openConsultation = consultations.first { it.isAcceptingResponses }
        val closedConsultation = consultations.first { it.status == ConsultationStatus.CLOSED }

        val responseResult = repository.submitConsultationResponse(
            actingUser = citizen,
            input = SubmitConsultationResponseInput(
                consultationId = openConsultation.consultationId,
                stance = ConsultationStance.SUPPORT,
                subject = "Support Evening Library Hours",
                responseText = "Extending weekday hours helps working residents and students.",
                wardLabel = "Ward 5"
            )
        )
        assertTrue(responseResult is ParticipationActionResult.Success)

        // Author sees "Your Submission"; other resident sees "Verified Resident" with zero PII
        val authorView = repository.observeConsultationDetail(openConsultation.consultationId, citizen).first()!!
        val otherView = repository.observeConsultationDetail(openConsultation.consultationId, otherCitizen).first()!!
        assertTrue(authorView.responses.any { it.isOwnResponse && it.respondentLabel == "Your Submission" })
        assertTrue(otherView.responses.none { it.respondentLabel.contains("Sibusiso") || it.respondentLabel.contains("sibusiso@citizen.org") })
        assertTrue(otherView.responses.any { !it.isOwnResponse && it.respondentLabel == "Verified Resident" })

        // Closed consultation rejects new responses
        val closedAttempt = repository.submitConsultationResponse(
            actingUser = citizen,
            input = SubmitConsultationResponseInput(
                consultationId = closedConsultation.consultationId,
                stance = ConsultationStance.COMMENT,
                subject = "Late feedback",
                responseText = "Should be rejected because consultation is closed."
            )
        )
        assertTrue(closedAttempt is ParticipationActionResult.ValidationError)
    }
}
