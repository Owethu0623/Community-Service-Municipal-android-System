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
import com.municipal.msmp.domain.model.ApplicantEmploymentHistory
import com.municipal.msmp.domain.model.ApplicantQualification
import com.municipal.msmp.domain.model.ApplicantSkill
import com.municipal.msmp.domain.model.AppointmentOfferStatus
import com.municipal.msmp.domain.model.CandidateLicence
import com.municipal.msmp.domain.model.ConvertCandidateToEmployeeInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.ExtendAppointmentOfferInput
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.SaveCandidateProfileInput
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.ProcurementMutationResult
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
class RecruitmentRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var recruitmentRepository: RecruitmentRepositoryImpl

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
        recruitmentRepository = RecruitmentRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = AttachmentStorageManager(context)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration5To6_preservesExistingDataAndCreatesBatch7Tables() {
        val dbName = "msmp_migration_5_6_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(5) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `email` TEXT NOT NULL, `full_name` TEXT NOT NULL, `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `created_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `phone_number` TEXT NOT NULL DEFAULT '', `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `email`, `full_name`, `password_hash`, `is_active`, `created_at_epoch_millis`, `updated_at_epoch_millis`, `first_name`, `last_name`, `phone_number`, `account_status`) VALUES (1, 'preserved5@citizen.org', 'Preserved Citizen', 'hash', 1, 1000, 1000, 'Preserved', 'Citizen', '0820001111', 'ACTIVE')"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'WATER_SANITATION', 'Water & Sanitation', 'Municipal water services', 1, 1000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_5_6.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("preserved5@citizen.org", cursor.getString(0))
        }

        val expectedTables = listOf(
            "job_vacancies",
            "job_applications",
            "applicant_qualifications",
            "applicant_employment_history",
            "applicant_skills",
            "recruitment_documents",
            "shortlistings",
            "interviews",
            "interview_evaluations",
            "recruitment_status_history"
        )
        expectedTables.forEach { tableName ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(tableName)).use { c ->
                assertTrue("Expected table $tableName to be created by MIGRATION_5_6", c.moveToFirst())
            }
        }

        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun batch7EndToEnd_coversVacanciesValidationDuplicatesDocumentsOwnershipShortlistInterviewsAndRbac(): Unit = runBlocking {
        val citizen1 = (authRepository.registerCitizen(
            "Ayanda", "Dlamini", "ayanda@citizen.org", "0824441111", "9201015009087", "StrongPass1!"
        ) as RegistrationResult.Success).user

        val citizen2 = (authRepository.registerCitizen(
            "Kagiso", "Mokoena", "kagiso@citizen.org", "0824442222", null, "StrongPass2!"
        ) as RegistrationResult.Success).user

        val candidateUser = (authRepository.provisionLocalDemoAccount(
            "Naledi", "Sithole", "naledi@candidate.org", "0824443333", "CandidatePass1!",
            UserRoleType.CANDIDATE, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Busisiwe", "Khumalo", "hr@msmp.gov", "0113334444", "HrOfficerPass1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val admin = (authRepository.provisionLocalDemoAccount(
            "Themba", "Ngcobo", "admin7@msmp.gov", "0113335555", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val departments = recruitmentRepository.observeDepartments().first()
        assertTrue(departments.isNotEmpty())
        val waterDept = departments.first { it.departmentCode == "WATER_SANITATION" }

        // 1. Role restriction: non-HR roles cannot create/manage vacancies or read HR data
        val nonHrCreate = recruitmentRepository.upsertVacancy(
            hrUserId = citizen1.userId,
            input = UpsertJobVacancyInput(
                title = "Unauthorized Vacancy",
                departmentId = waterDept.departmentId,
                description = "Should fail because citizen is not HR Officer.",
                responsibilities = "Should fail authorisation check.",
                requiredQualifications = "N/A",
                experienceRequirements = "N/A",
                employmentType = EmploymentType.FULL_TIME,
                salaryMinCents = null,
                salaryMaxCents = null,
                isSalaryDisclosed = true,
                openingDateEpochDay = LocalDate.now().toEpochDay(),
                closingDateEpochDay = LocalDate.now().plusDays(10).toEpochDay(),
                requiredDocumentsSummary = "CV"
            )
        )
        assertTrue(nonHrCreate is VacancyActionResult.AccessDenied)
        assertTrue(recruitmentRepository.observeAllApplicationsForHr(admin.userId).first().isEmpty())
        assertTrue(recruitmentRepository.observeAllVacanciesForHr(citizen1.userId).first().isEmpty())

        // 2. HR creates a DRAFT vacancy with undisclosed salary -> hidden from public directory
        val today = LocalDate.now().toEpochDay()
        val draftRes = recruitmentRepository.upsertVacancy(
            hrUserId = hrOfficer.userId,
            input = UpsertJobVacancyInput(
                title = "Senior Water Treatment Superintendent",
                departmentId = waterDept.departmentId,
                description = "Lead municipal bulk water treatment quality assurance and plant shift supervision.",
                responsibilities = "Oversee plant dosing compliance, audit water quality logs, manage shift supervisors.",
                requiredQualifications = "BTech / BSc Chemical or Civil Engineering",
                experienceRequirements = "5 years municipal water treatment leadership.",
                employmentType = EmploymentType.FULL_TIME,
                salaryMinCents = 48_000_000L,
                salaryMaxCents = 58_000_000L,
                isSalaryDisclosed = false,
                openingDateEpochDay = today,
                closingDateEpochDay = today + 20L,
                requiredDocumentsSummary = "CV, Motivation Letter, Degree Certificate",
                publishImmediately = false
            )
        ) as VacancyActionResult.Success
        assertEquals(VacancyStatus.DRAFT, draftRes.vacancy.status)
        assertTrue(Regex("^VAC-\\d{4}-\\d{5}$").matches(draftRes.vacancy.vacancyReference))
        assertNull(recruitmentRepository.observePublicVacancyById(draftRes.vacancy.vacancyId).first())

        // Cannot submit application to a DRAFT vacancy
        val cvDraftDoc = StagedRecruitmentDocumentDraft(
            documentType = RecruitmentDocumentType.CV,
            fileName = "ayanda_cv.pdf",
            relativeStoragePath = "recruitment_documents/ayanda_cv.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 20480L
        )
        val applyToDraftRes = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = draftRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = "9201015009087",
                residentialAddress = "14 Protea Avenue, Ward 3",
                motivationSummary = "Experienced civil supervisor seeking municipal bulk water leadership role.",
                qualifications = listOf(ApplicantQualification(0L, "BTech Civil", "TUT", "NQF 7", "2018", true)),
                employmentHistory = listOf(ApplicantEmploymentHistory(0L, "Metro Water", "Technician", "2019-01", "2025-12", false, "Plant maintenance")),
                skills = listOf(ApplicantSkill(0L, "Water Quality Compliance", "ADVANCED", 5)),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        )
        assertTrue(applyToDraftRes is JobApplicationSubmissionResult.ValidationError)

        // HR publishes the vacancy -> public sees it, with undisclosed salary masked
        val publishRes = recruitmentRepository.transitionVacancyStatus(
            hrUserId = hrOfficer.userId,
            vacancyId = draftRes.vacancy.vacancyId,
            targetStatus = VacancyStatus.PUBLISHED
        ) as VacancyActionResult.Success
        assertEquals(VacancyStatus.PUBLISHED, publishRes.vacancy.status)
        val publicView = recruitmentRepository.observePublicVacancyById(publishRes.vacancy.vacancyId).first()
        assertNotNull(publicView)
        assertNull(publicView!!.salaryMinCents)
        assertNull(publicView.salaryMaxCents)
        assertEquals("Salary disclosed to shortlisted / authorised HR", publicView.salaryDisplayLabel(false))

        // 3. Application validation: missing CV rejected
        val missingCvRes = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "14 Protea Avenue, Ward 3",
                motivationSummary = "Experienced civil supervisor seeking municipal bulk water leadership role.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = emptyList(),
                saveAsDraft = false
            )
        )
        assertTrue(missingCvRes is JobApplicationSubmissionResult.ValidationError)

        // 4. Draft save then submit -> generates APP-YYYY-NNNNN
        val savedDraft = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = "9201015009087",
                residentialAddress = "14 Protea Avenue",
                motivationSummary = "Drafting motivation...",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = true
            )
        ) as JobApplicationSubmissionResult.Success
        assertEquals(JobApplicationStatus.DRAFT, savedDraft.application.status)

        val submittedApp = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                draftApplicationId = savedDraft.application.applicationId,
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = "9201015009087",
                residentialAddress = "14 Protea Avenue, Ward 3",
                motivationSummary = "Six years supervising municipal water pump stations and treatment dosing quality.",
                qualifications = listOf(ApplicantQualification(0L, "BTech Civil", "TUT", "NQF 7", "2018", true)),
                employmentHistory = listOf(ApplicantEmploymentHistory(0L, "Metro Water", "Senior Operator", "2019-01", "Present", true, "Quality supervision")),
                skills = listOf(ApplicantSkill(0L, "SCADA Telemetry", "ADVANCED", 4)),
                stagedDocuments = emptyList(), // retains CV attached on draft
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success
        assertEquals(JobApplicationStatus.SUBMITTED, submittedApp.application.status)
        assertTrue(Regex("^APP-\\d{4}-\\d{5}$").matches(submittedApp.application.applicationReference))
        assertEquals(1, submittedApp.application.documents.size)

        // 5. Duplicate submission prevention until HR enables resubmission
        val duplicateRes = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "14 Protea Avenue, Ward 3",
                motivationSummary = "Attempting duplicate application without HR authorisation.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        )
        assertTrue(duplicateRes is JobApplicationSubmissionResult.DuplicateApplication)

        // 6. Applicant ownership isolation & document ownership check
        assertEquals(1, recruitmentRepository.observeApplicantApplications(citizen1.userId).first().size)
        assertEquals(0, recruitmentRepository.observeApplicantApplications(citizen2.userId).first().size)
        assertNull(
            recruitmentRepository.observeApplicantApplicationDetail(
                submittedApp.application.applicationId,
                citizen2.userId
            ).first()
        )
        assertTrue(
            recruitmentRepository.uploadDocumentForApplicant(
                applicationId = submittedApp.application.applicationId,
                applicantUserId = citizen2.userId,
                document = StagedRecruitmentDocumentDraft(
                    documentType = RecruitmentDocumentType.ID_DOCUMENT,
                    fileName = "intruder_id.pdf",
                    relativeStoragePath = "recruitment_documents/intruder.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 1024L
                )
            ) is RecruitmentActionResult.AccessDenied
        )
        // Owner can attach supporting document while SUBMITTED
        assertTrue(
            recruitmentRepository.uploadDocumentForApplicant(
                applicationId = submittedApp.application.applicationId,
                applicantUserId = citizen1.userId,
                document = StagedRecruitmentDocumentDraft(
                    documentType = RecruitmentDocumentType.QUALIFICATION_CERTIFICATE,
                    fileName = "degree_cert.pdf",
                    relativeStoragePath = "recruitment_documents/degree_cert.pdf",
                    mimeType = "application/pdf",
                    fileSizeBytes = 4096L
                )
            ) is RecruitmentActionResult.Success
        )

        // 7. HR review, private internal notes, shortlisting, and strict privacy stripping for applicant view
        assertTrue(
            recruitmentRepository.markApplicationUnderReview(
                hrUserId = hrOfficer.userId,
                applicationId = submittedApp.application.applicationId,
                internalHrNotes = "PRIVATE HR NOTE: Verify engineering council registration.",
                applicantFeedback = "Your application is under HR technical screening."
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.recordShortlistingDecision(
                hrUserId = hrOfficer.userId,
                input = ShortlistDecisionInput(
                    applicationId = submittedApp.application.applicationId,
                    decision = ShortlistDecision.SHORTLISTED,
                    screeningScore = 88,
                    internalRationale = "PRIVATE RATIONALE: Strongest water treatment background in cohort.",
                    applicantFeedback = "Congratulations, you have been shortlisted."
                )
            ) is RecruitmentActionResult.Success
        )

        // 8. HR schedules interview with internal prep notes -> hidden from applicant
        val interviewDate = LocalDate.now().plusDays(4).toEpochDay()
        assertTrue(
            recruitmentRepository.scheduleInterview(
                hrUserId = hrOfficer.userId,
                input = ScheduleInterviewInput(
                    applicationId = submittedApp.application.applicationId,
                    interviewDateEpochDay = interviewDate,
                    startTimeMinutes = 9 * 60,
                    endTimeMinutes = 10 * 60,
                    mode = InterviewMode.PANEL_BOARDROOM,
                    locationOrLink = "Civic Centre HR Boardroom 1",
                    panelMembersSummary = "HR Officer & Water Services Director",
                    applicantInstructions = "Bring original degree certificate and ID.",
                    internalPrepNotes = "PRIVATE PREP: Probe SCADA automation experience."
                )
            ) is RecruitmentActionResult.Success
        )

        // Verify applicant sees status, public feedback, and interview logistics, but NEVER internal HR data
        val applicantViewBeforeEval = recruitmentRepository.observeApplicantApplicationDetail(
            submittedApp.application.applicationId,
            citizen1.userId
        ).first()!!
        assertEquals(JobApplicationStatus.INTERVIEW_SCHEDULED, applicantViewBeforeEval.status)
        assertNull(applicantViewBeforeEval.internalHrNotes)
        assertTrue(applicantViewBeforeEval.shortlistings.isEmpty())
        assertTrue(applicantViewBeforeEval.evaluations.isEmpty())
        assertEquals(1, applicantViewBeforeEval.interviews.size)
        assertNull(applicantViewBeforeEval.interviews.first().internalPrepNotes)
        assertEquals(
            "Bring original degree certificate and ID.",
            applicantViewBeforeEval.interviews.first().applicantInstructions
        )

        // Verify HR Officer sees full private notes, shortlisting, and internal interview notes
        val hrViewBeforeEval = recruitmentRepository.observeHrApplicationDetail(
            submittedApp.application.applicationId,
            hrOfficer.userId
        ).first()!!
        assertEquals("PRIVATE HR NOTE: Verify engineering council registration.", hrViewBeforeEval.internalHrNotes)
        assertEquals(1, hrViewBeforeEval.shortlistings.size)
        assertEquals(88, hrViewBeforeEval.shortlistings.first().screeningScore)
        assertEquals("PRIVATE PREP: Probe SCADA automation experience.", hrViewBeforeEval.interviews.first().internalPrepNotes)

        // Non-HR role cannot record interview evaluation
        val interviewId = hrViewBeforeEval.interviews.first().interviewId
        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrUserId = admin.userId,
                input = RecordInterviewEvaluationInput(
                    interviewId = interviewId,
                    applicationId = submittedApp.application.applicationId,
                    technicalScore = 90,
                    communicationScore = 85,
                    overallScore = 88,
                    recommendation = HiringRecommendation.RECOMMEND_APPOINTMENT,
                    evaluationNotes = "Unauthorized evaluation attempt.",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED
                )
            ) is RecruitmentActionResult.AccessDenied
        )

        // HR records evaluation and selects candidate
        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrUserId = hrOfficer.userId,
                input = RecordInterviewEvaluationInput(
                    interviewId = interviewId,
                    applicationId = submittedApp.application.applicationId,
                    technicalScore = 91,
                    communicationScore = 86,
                    overallScore = 89,
                    recommendation = HiringRecommendation.RECOMMEND_APPOINTMENT,
                    evaluationNotes = "PRIVATE PANEL EVALUATION: Top scorer across all technical scenarios.",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED,
                    applicantFeedback = "You have been selected for appointment; formal offer follows."
                )
            ) is RecruitmentActionResult.Success
        )

        val applicantFinalView = recruitmentRepository.observeApplicantApplicationDetail(
            submittedApp.application.applicationId,
            citizen1.userId
        ).first()!!
        assertEquals(JobApplicationStatus.SELECTED, applicantFinalView.status)
        assertTrue(applicantFinalView.evaluations.isEmpty())
        assertEquals(
            "You have been selected for appointment; formal offer follows.",
            applicantFinalView.applicantFeedback
        )

        // 9. Candidate withdrawal & resubmission allowance workflow
        val candidateApp = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidateUser.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = candidateUser.fullName,
                emailAddress = candidateUser.email,
                phoneNumber = candidateUser.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "8 Acacia Street, Ward 5",
                motivationSummary = "Dedicated municipal graduate candidate with treatment plant internship.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success

        // Candidate withdraws -> allowed to submit a fresh application afterwards
        assertTrue(
            recruitmentRepository.withdrawApplication(
                candidateApp.application.applicationId,
                candidateUser.userId,
                "Updating qualification documents."
            ) is RecruitmentActionResult.Success
        )
        val afterWithdrawReapply = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidateUser.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = candidateUser.fullName,
                emailAddress = candidateUser.email,
                phoneNumber = candidateUser.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "8 Acacia Street, Ward 5",
                motivationSummary = "Re-submitting updated municipal application with complete academic records.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success

        // HR authorises resubmission on citizen1's record -> citizen1 can submit again
        assertTrue(
            recruitmentRepository.setResubmissionAllowed(
                hrUserId = hrOfficer.userId,
                applicationId = submittedApp.application.applicationId,
                allowResubmission = true,
                reason = "Requested updated NQF certificate submission."
            ) is RecruitmentActionResult.Success
        )
        // Private resubmission history item must not appear in applicant history
        val historyForApplicant = recruitmentRepository.observeApplicantApplicationDetail(
            submittedApp.application.applicationId,
            citizen1.userId
        ).first()!!.statusHistory
        assertTrue(historyForApplicant.all { it.isApplicantVisible })

        val citizen1Resubmit = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen1.fullName,
                emailAddress = citizen1.email,
                phoneNumber = citizen1.phoneNumber,
                nationalIdNumber = "9201015009087",
                residentialAddress = "14 Protea Avenue, Ward 3",
                motivationSummary = "Updated submission with certified engineering council registration attached.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        )
        assertTrue(citizen1Resubmit is JobApplicationSubmissionResult.Success)

        // 10. HR closes and archives vacancy -> blocks new submissions
        val closedRes = recruitmentRepository.transitionVacancyStatus(
            hrUserId = hrOfficer.userId,
            vacancyId = publishRes.vacancy.vacancyId,
            targetStatus = VacancyStatus.CLOSED
        ) as VacancyActionResult.Success
        assertEquals(VacancyStatus.CLOSED, closedRes.vacancy.status)

        val applyAfterClose = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = citizen2.userId,
            input = SubmitJobApplicationInput(
                vacancyId = publishRes.vacancy.vacancyId,
                applicantFullName = citizen2.fullName,
                emailAddress = citizen2.email,
                phoneNumber = citizen2.phoneNumber,
                nationalIdNumber = null,
                residentialAddress = "22 Marula Road",
                motivationSummary = "Late application after vacancy closing.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDraftDoc),
                saveAsDraft = false
            )
        )
        assertTrue(applyAfterClose is JobApplicationSubmissionResult.ValidationError)

        val archivedRes = recruitmentRepository.transitionVacancyStatus(
            hrUserId = hrOfficer.userId,
            vacancyId = publishRes.vacancy.vacancyId,
            targetStatus = VacancyStatus.ARCHIVED
        ) as VacancyActionResult.Success
        assertEquals(VacancyStatus.ARCHIVED, archivedRes.vacancy.status)

        val hrSummary = recruitmentRepository.observeHrDashboardSummary(hrOfficer.userId).first()
        assertTrue(hrSummary.totalApplicationsCount >= 4)
        assertEquals(1, hrSummary.selectedCount)
        assertTrue(afterWithdrawReapply.application.applicationReference.startsWith("APP-"))
    }

    @Test
    fun hrOfficer_correctionRequestInterviewRsvpOfferAndOnboardingConversion_enforceDuplicatesAndPrivacy(): Unit = runBlocking {
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Mkhize", "hr.onboard@msmp.gov", "0118880001", "HrOnboard1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val candidateA = (authRepository.provisionLocalDemoAccount(
            "Bongani", "Ncube", "bongani@candidate.org", "0828880002", "CandPass1!",
            UserRoleType.CANDIDATE, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val candidateB = (authRepository.provisionLocalDemoAccount(
            "Thabiso", "Radebe", "thabiso@candidate.org", "0828880003", "CandPass2!",
            UserRoleType.CANDIDATE, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val seeder = DatabaseSeeder(database)
        val employeeDeptRepo = EmployeeDepartmentRepositoryImpl(database = database, seeder = seeder)
        val today = LocalDate.now().toEpochDay()
        val waterDept = recruitmentRepository.observeDepartments().first().first { it.departmentCode == "WATER_SANITATION" }

        // Candidate A completes profile with licence to verify transfer upon onboarding
        assertTrue(
            recruitmentRepository.saveCandidateProfile(
                userId = candidateA.userId,
                input = SaveCandidateProfileInput(
                    firstName = "Bongani",
                    lastName = "Ncube",
                    phoneNumber = "0828880002",
                    nationalIdNumber = "9102025009081",
                    residentialAddress = "10 Civic Way",
                    preferredCityOrWard = "Ward 2",
                    professionalSummary = "Certified municipal electrician and water pump technician.",
                    highestQualificationSummary = "National Diploma Electrical Engineering",
                    yearsExperienceTotal = 6,
                    qualifications = listOf(
                        ApplicantQualification(0L, "ND Electrical", "DUT", "NQF 6", "2019", true)
                    ),
                    employmentHistory = emptyList(),
                    skills = listOf(ApplicantSkill(0L, "PLC Pump Controls", "SENIOR", 5)),
                    licences = listOf(
                        CandidateLicence(
                            licenceName = "Wireman Installation Licence",
                            licenceCode = "WIR-A",
                            issuingAuthority = "Department of Labour",
                            licenceNumber = "WL-9941",
                            issuedDateEpochDay = today - 200L,
                            expiryDateEpochDay = today + 300L,
                            isActive = true
                        )
                    )
                )
            ) is RecruitmentActionResult.Success
        )

        val vacancy = (recruitmentRepository.upsertVacancy(
            hrUserId = hrOfficer.userId,
            input = UpsertJobVacancyInput(
                title = "Pump Station Electrical Technician",
                departmentId = waterDept.departmentId,
                description = "Maintain municipal pump station switchgear and telemetry panels.",
                responsibilities = "Test three-phase motors, verify earth leakage, record logs.",
                requiredQualifications = "National Diploma Electrical Engineering",
                experienceRequirements = "3+ years pump station maintenance",
                employmentType = EmploymentType.FULL_TIME,
                salaryMinCents = 380_000_00L,
                salaryMaxCents = 460_000_00L,
                isSalaryDisclosed = true,
                openingDateEpochDay = today,
                closingDateEpochDay = today + 14L,
                requiredDocumentsSummary = "CV, Trade Certificate, ID",
                publishImmediately = true
            )
        ) as VacancyActionResult.Success).vacancy

        val cvDoc = StagedRecruitmentDocumentDraft(
            documentType = RecruitmentDocumentType.CV,
            fileName = "cv.pdf",
            relativeStoragePath = "recruitment_documents/cv_onboard.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 12000L
        )

        val appA = (recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidateA.userId,
            input = SubmitJobApplicationInput(
                vacancyId = vacancy.vacancyId,
                applicantFullName = candidateA.fullName,
                emailAddress = candidateA.email,
                phoneNumber = candidateA.phoneNumber,
                nationalIdNumber = "9102025009081",
                residentialAddress = "10 Civic Way",
                motivationSummary = "Six years maintaining municipal water and pump switchgear.",
                qualifications = listOf(ApplicantQualification(0L, "ND Electrical", "DUT", "NQF 6", "2019", true)),
                employmentHistory = emptyList(),
                skills = listOf(ApplicantSkill(0L, "PLC Pump Controls", "SENIOR", 5)),
                stagedDocuments = listOf(cvDoc),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success).application

        val appB = (recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidateB.userId,
            input = SubmitJobApplicationInput(
                vacancyId = vacancy.vacancyId,
                applicantFullName = candidateB.fullName,
                emailAddress = candidateB.email,
                phoneNumber = candidateB.phoneNumber,
                nationalIdNumber = "9303035009082",
                residentialAddress = "22 Acacia Ave",
                motivationSummary = "Five years working on industrial water pumps and instrumentation.",
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                stagedDocuments = listOf(cvDoc),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success).application

        // HR requests corrections -> unlocks editing -> candidate resubmits cleanly
        assertTrue(
            recruitmentRepository.requestApplicationCorrection(
                hrUserId = hrOfficer.userId,
                applicationId = appA.applicationId,
                reason = "Please upload updated wireman licence scan and full duties."
            ) is RecruitmentActionResult.Success
        )
        val afterCorrectionReq = recruitmentRepository.observeApplicantApplicationDetail(
            appA.applicationId,
            candidateA.userId
        ).first()!!
        assertTrue(afterCorrectionReq.correctionRequested)
        assertTrue(afterCorrectionReq.allowResubmission)

        val resubmittedA = (recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidateA.userId,
            input = SubmitJobApplicationInput(
                draftApplicationId = appA.applicationId,
                vacancyId = vacancy.vacancyId,
                applicantFullName = candidateA.fullName,
                emailAddress = candidateA.email,
                phoneNumber = candidateA.phoneNumber,
                nationalIdNumber = "9102025009081",
                residentialAddress = "10 Civic Way",
                motivationSummary = "Updated motivation with complete municipal pump station maintenance record.",
                qualifications = listOf(ApplicantQualification(0L, "ND Electrical", "DUT", "NQF 6", "2019", true)),
                employmentHistory = emptyList(),
                skills = listOf(ApplicantSkill(0L, "PLC Pump Controls", "SENIOR", 5)),
                stagedDocuments = emptyList(),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success).application
        assertFalse(resubmittedA.correctionRequested)

        // Shortlist, schedule interview, candidate RSVP, evaluate SELECTED
        assertTrue(
            recruitmentRepository.recordShortlistingDecision(
                hrUserId = hrOfficer.userId,
                input = ShortlistDecisionInput(appA.applicationId, ShortlistDecision.SHORTLISTED, 90, "Strong technical fit", "Shortlisted")
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.scheduleInterview(
                hrUserId = hrOfficer.userId,
                input = ScheduleInterviewInput(
                    applicationId = appA.applicationId,
                    interviewDateEpochDay = today + 3L,
                    startTimeMinutes = 9 * 60,
                    endTimeMinutes = 10 * 60,
                    mode = InterviewMode.PANEL_BOARDROOM,
                    locationOrLink = "HR Boardroom 1",
                    panelMembersSummary = "HR Officer & Chief Engineer",
                    applicantInstructions = "Bring ID.",
                    internalPrepNotes = "PRIVATE: Ask about MV switching."
                )
            ) is RecruitmentActionResult.Success
        )
        val scheduledInterview = recruitmentRepository.observeHrApplicationDetail(appA.applicationId, hrOfficer.userId)
            .first()!!.interviews.first()

        assertTrue(
            recruitmentRepository.respondToInterviewInvitation(
                interviewId = scheduledInterview.interviewId,
                applicantUserId = candidateA.userId,
                responseStatus = InterviewCandidateResponseStatus.CONFIRMED,
                notes = "Confirmed attendance."
            ) is RecruitmentActionResult.Success
        )
        val afterRsvp = recruitmentRepository.observeHrApplicationDetail(appA.applicationId, hrOfficer.userId).first()!!
        assertEquals(InterviewCandidateResponseStatus.CONFIRMED, afterRsvp.interviews.first().candidateResponseStatus)

        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrUserId = hrOfficer.userId,
                input = RecordInterviewEvaluationInput(
                    interviewId = scheduledInterview.interviewId,
                    applicationId = appA.applicationId,
                    technicalScore = 92,
                    communicationScore = 88,
                    overallScore = 90,
                    recommendation = HiringRecommendation.RECOMMEND_APPOINTMENT,
                    evaluationNotes = "PRIVATE: Unanimous panel selection.",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED,
                    applicantFeedback = "Selected for appointment."
                )
            ) is RecruitmentActionResult.Success
        )

        // Issue appointment offer -> cannot convert while OFFER_EXTENDED
        assertTrue(
            recruitmentRepository.extendAppointmentOffer(
                hrUserId = hrOfficer.userId,
                input = ExtendAppointmentOfferInput(
                    applicationId = appA.applicationId,
                    offerSalaryCents = 420_000_00L,
                    offerStartDateEpochDay = today + 14L,
                    offerNotes = "Permanent Grade 9 appointment subject to verification."
                )
            ) is RecruitmentActionResult.Success
        )
        val blockedBeforeAccept = recruitmentRepository.convertSelectedCandidateToEmployee(
            hrUserId = hrOfficer.userId,
            input = ConvertCandidateToEmployeeInput(
                applicationId = appA.applicationId,
                employeeNumber = "EMP-2026-501",
                departmentId = waterDept.departmentId,
                jobTitle = "Pump Station Electrical Technician",
                employmentType = EmploymentType.FULL_TIME,
                workLocation = "Water Works Depot",
                startDateEpochDay = today + 14L
            )
        )
        assertTrue(blockedBeforeAccept is RecruitmentActionResult.ValidationError)

        // Candidate accepts offer -> Candidate view shows accepted -> HR converts to Employee Directory
        assertTrue(
            recruitmentRepository.respondToAppointmentOffer(
                applicationId = appA.applicationId,
                applicantUserId = candidateA.userId,
                accept = true,
                notes = "Accepted with thanks."
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.convertSelectedCandidateToEmployee(
                hrUserId = hrOfficer.userId,
                input = ConvertCandidateToEmployeeInput(
                    applicationId = appA.applicationId,
                    employeeNumber = "EMP-2026-501",
                    departmentId = waterDept.departmentId,
                    jobTitle = "Pump Station Electrical Technician",
                    employmentType = EmploymentType.FULL_TIME,
                    workLocation = "Water Works Depot",
                    startDateEpochDay = today + 14L,
                    notes = "Onboarded from recruitment cohort."
                )
            ) is RecruitmentActionResult.Success
        )

        val candidateAfterOnboard = recruitmentRepository.observeApplicantApplicationDetail(appA.applicationId, candidateA.userId).first()!!
        assertEquals(AppointmentOfferStatus.OFFER_ACCEPTED, candidateAfterOnboard.offerStatus)
        assertNotNull(candidateAfterOnboard.convertedEmployeeProfileId)
        assertNull(candidateAfterOnboard.internalHrNotes)
        assertTrue(candidateAfterOnboard.evaluations.isEmpty())

        val onboardedEmployee = employeeDeptRepo.observeEmployeeDetail(candidateAfterOnboard.convertedEmployeeProfileId!!).first()!!
        assertEquals("EMP-2026-501", onboardedEmployee.summary.employeeNumber)
        assertEquals(1, onboardedEmployee.qualifications.size)
        assertEquals(1, onboardedEmployee.skills.size)
        assertEquals(1, onboardedEmployee.certifications.size)
        assertEquals("APPOINTED", onboardedEmployee.employmentHistory.first().eventType)

        // Duplicate employee number must be rejected when converting candidate B
        assertTrue(
            recruitmentRepository.recordShortlistingDecision(
                hrOfficer.userId,
                ShortlistDecisionInput(appB.applicationId, ShortlistDecision.SHORTLISTED, 80, "Shortlisted", null)
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.scheduleInterview(
                hrOfficer.userId,
                ScheduleInterviewInput(
                    applicationId = appB.applicationId,
                    interviewDateEpochDay = today + 4L,
                    startTimeMinutes = 11 * 60,
                    endTimeMinutes = 12 * 60,
                    mode = InterviewMode.VIDEO_CALL,
                    locationOrLink = "Municipal Meet Room",
                    panelMembersSummary = "HR Officer"
                )
            ) is RecruitmentActionResult.Success
        )
        val interviewB = recruitmentRepository.observeHrApplicationDetail(appB.applicationId, hrOfficer.userId).first()!!.interviews.first()
        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrOfficer.userId,
                RecordInterviewEvaluationInput(
                    interviewId = interviewB.interviewId,
                    applicationId = appB.applicationId,
                    technicalScore = 80,
                    communicationScore = 80,
                    overallScore = 80,
                    recommendation = HiringRecommendation.RESERVE_LIST,
                    evaluationNotes = "Selected as secondary.",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED
                )
            ) is RecruitmentActionResult.Success
        )
        val duplicateEmpNoAttempt = recruitmentRepository.convertSelectedCandidateToEmployee(
            hrUserId = hrOfficer.userId,
            input = ConvertCandidateToEmployeeInput(
                applicationId = appB.applicationId,
                employeeNumber = "EMP-2026-501",
                departmentId = waterDept.departmentId,
                jobTitle = "Pump Station Electrical Technician",
                employmentType = EmploymentType.FULL_TIME,
                workLocation = "Water Works Depot",
                startDateEpochDay = today + 14L
            )
        )
        assertTrue(duplicateEmpNoAttempt is RecruitmentActionResult.ValidationError)
    }

    @Test
    fun hrOfficer_isDeniedFinancePaymentVerificationProcurementAwardsAndMaintenanceVerification(): Unit = runBlocking {
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Sipho", "Mahlangu", "hr.guard@msmp.gov", "0118880099", "HrGuard1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val seeder = DatabaseSeeder(database)
        val storage = AttachmentStorageManager(context)
        val financeRepo = FinanceRepositoryImpl(database = database, seeder = seeder)
        val procurementRepo = ProcurementRepositoryImpl(database = database, seeder = seeder)
        val maintenanceWorkflowRepo = MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = storage
        )

        val paymentVerifyResult = financeRepo.verifyOrRejectPayment(
            paymentId = 1L,
            actingUserId = hrOfficer.userId,
            decision = PaymentVerificationStatus.VERIFIED,
            reason = "Unauthorized HR attempt"
        )
        assertTrue(paymentVerifyResult is FinanceActionResult.Failure)

        val procurementAwardResult = procurementRepo.awardRequestToEvaluatedQuotation(
            requestId = 1L,
            quotationId = 1L,
            awardJustification = "Unauthorized HR award attempt",
            actor = hrOfficer
        )
        assertTrue(procurementAwardResult is ProcurementMutationResult.Failure)

        val maintenanceVerifyResult = maintenanceWorkflowRepo.verifyCompletion(
            requestId = 1L,
            verificationId = 1L,
            supervisorUserId = hrOfficer.userId,
            decision = VerificationDecision.APPROVED,
            comments = "Unauthorized HR maintenance verification"
        )
        assertTrue(maintenanceVerifyResult is WorkflowActionResult.Failure)
    }

    @Test
    fun candidateWorkspace_endToEndPermissionsDraftDocsRsvpOfferPrivacyAndNotifications(): Unit = runBlocking {
        val candidate1 = (authRepository.provisionLocalDemoAccount(
            "Lerato", "Mokoena", "lerato.cand@msmp.org", "0827770001", "CandWorkspace1!",
            UserRoleType.CANDIDATE, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val candidate2 = (authRepository.provisionLocalDemoAccount(
            "Kabelo", "Ndlovu", "kabelo.cand@msmp.org", "0827770002", "CandWorkspace2!",
            UserRoleType.CANDIDATE, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val suspendedCandidate = (authRepository.provisionLocalDemoAccount(
            "Suspended", "Candidate", "suspended.cand@msmp.org", "0827770003", "CandWorkspace3!",
            UserRoleType.CANDIDATE, AccountStatus.SUSPENDED
        ) as DemoProvisionResult.Success).user

        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Precious", "Zulu", "hr.candtest@msmp.gov", "0117770004", "HrWorkspace1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "David", "Botha", "finance.candtest@msmp.gov", "0117770005", "FinWorkspace1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val seeder = DatabaseSeeder(database)
        val storage = AttachmentStorageManager(context)
        val notificationRepo = NotificationRepositoryImpl(database = database, seeder = seeder)
        val financeRepo = FinanceRepositoryImpl(database = database, seeder = seeder)
        val procurementRepo = ProcurementRepositoryImpl(database = database, seeder = seeder)
        val maintenanceWorkflowRepo = MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = storage
        )

        val today = LocalDate.now().toEpochDay()
        val dept = recruitmentRepository.observeDepartments().first().first()

        // 1. Non-applicant role and suspended candidate are blocked from candidate profile & application mutations
        val finProfileAttempt = recruitmentRepository.saveCandidateProfile(
            userId = financeOfficer.userId,
            input = SaveCandidateProfileInput(
                firstName = "David",
                lastName = "Botha",
                phoneNumber = "0117770005",
                nationalIdNumber = null,
                residentialAddress = "10 Finance Lane",
                preferredCityOrWard = "Ward 1",
                professionalSummary = "Finance officer",
                highestQualificationSummary = "BCom",
                yearsExperienceTotal = 5,
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                licences = emptyList()
            )
        )
        assertTrue(finProfileAttempt is RecruitmentActionResult.AccessDenied)

        val suspendedProfileAttempt = recruitmentRepository.saveCandidateProfile(
            userId = suspendedCandidate.userId,
            input = SaveCandidateProfileInput(
                firstName = "Suspended",
                lastName = "Candidate",
                phoneNumber = "0827770003",
                nationalIdNumber = null,
                residentialAddress = "11 Suspended Street",
                preferredCityOrWard = "Ward 1",
                professionalSummary = "Suspended",
                highestQualificationSummary = "Matric",
                yearsExperienceTotal = 1,
                qualifications = emptyList(),
                employmentHistory = emptyList(),
                skills = emptyList(),
                licences = emptyList()
            )
        )
        assertTrue(suspendedProfileAttempt is RecruitmentActionResult.AccessDenied)

        // 2. Active candidate saves full profile (qualifications, history, skills, licences)
        val saveProfileResult = recruitmentRepository.saveCandidateProfile(
            userId = candidate1.userId,
            input = SaveCandidateProfileInput(
                firstName = "Lerato",
                lastName = "Mokoena",
                phoneNumber = "0827770001",
                nationalIdNumber = "9405055009083",
                residentialAddress = "45 Jacaranda Close, Ward 4",
                preferredCityOrWard = "Ward 4",
                professionalSummary = "Municipal civil & fleet operations specialist.",
                highestQualificationSummary = "National Diploma Civil Engineering (NQF 6)",
                yearsExperienceTotal = 4,
                qualifications = listOf(ApplicantQualification(0L, "ND Civil Engineering", "TUT", "NQF 6", "2020", true)),
                employmentHistory = listOf(ApplicantEmploymentHistory(0L, "Regional Works", "Junior Inspector", "2021-01", "Present", true, "Site inspections")),
                skills = listOf(ApplicantSkill(0L, "Asset Inspection", "ADVANCED", 4)),
                licences = listOf(
                    CandidateLicence(
                        licenceName = "Code C1 Driver's Licence",
                        licenceCode = "C1",
                        issuingAuthority = "Department of Transport",
                        licenceNumber = "DL-44551",
                        expiryDateEpochDay = today + 365L,
                        isActive = true
                    )
                )
            )
        )
        assertTrue(saveProfileResult is RecruitmentActionResult.Success)
        val loadedProfile = recruitmentRepository.observeCandidateProfile(candidate1.userId).first()!!
        assertTrue(loadedProfile.isProfileComplete)
        assertEquals(1, loadedProfile.qualifications.size)
        assertEquals(1, loadedProfile.employmentHistory.size)
        assertEquals(1, loadedProfile.skills.size)
        assertEquals(1, loadedProfile.licences.size)

        // 3. Published vs Closed vacancy validation + Draft save + Draft document deletion + Submit + Notification
        val closedVacancy = (recruitmentRepository.upsertVacancy(
            hrUserId = hrOfficer.userId,
            input = UpsertJobVacancyInput(
                title = "Closed Municipal Posting",
                departmentId = dept.departmentId,
                description = "Posting that has already closed.",
                responsibilities = "N/A",
                requiredQualifications = "Matric",
                experienceRequirements = "1 year",
                employmentType = EmploymentType.CONTRACT,
                salaryMinCents = null,
                salaryMaxCents = null,
                isSalaryDisclosed = false,
                openingDateEpochDay = today - 20L,
                closingDateEpochDay = today - 2L,
                requiredDocumentsSummary = "CV",
                publishImmediately = true
            )
        ) as VacancyActionResult.Success).vacancy

        val openVacancy = (recruitmentRepository.upsertVacancy(
            hrUserId = hrOfficer.userId,
            input = UpsertJobVacancyInput(
                title = "Municipal Infrastructure Inspector",
                departmentId = dept.departmentId,
                description = "Inspect municipal roads, stormwater, and public facilities.",
                responsibilities = "Conduct compliance inspections and record maintenance findings.",
                requiredQualifications = "National Diploma Civil Engineering and Code C1 Licence",
                experienceRequirements = "3 years municipal inspection experience",
                employmentType = EmploymentType.FULL_TIME,
                salaryMinCents = 320_000_00L,
                salaryMaxCents = 390_000_00L,
                isSalaryDisclosed = true,
                openingDateEpochDay = today - 1L,
                closingDateEpochDay = today + 14L,
                requiredDocumentsSummary = "CV, ID Document, Code C1 Licence",
                publishImmediately = true
            )
        ) as VacancyActionResult.Success).vacancy

        val cvDoc = StagedRecruitmentDocumentDraft(
            documentType = RecruitmentDocumentType.CV,
            fileName = "lerato_cv.pdf",
            relativeStoragePath = "recruitment_documents/lerato_cv.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 15000L
        )
        val extraDoc = StagedRecruitmentDocumentDraft(
            documentType = RecruitmentDocumentType.SUPPORTING_DOCUMENT,
            fileName = "temp_draft_doc.pdf",
            relativeStoragePath = "recruitment_documents/temp_draft_doc.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 5000L
        )

        val closedApplyResult = recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidate1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = closedVacancy.vacancyId,
                applicantFullName = candidate1.fullName,
                emailAddress = candidate1.email,
                phoneNumber = candidate1.phoneNumber,
                nationalIdNumber = "9405055009083",
                residentialAddress = "45 Jacaranda Close, Ward 4",
                motivationSummary = "Applying to a closed vacancy should fail validation.",
                qualifications = loadedProfile.qualifications,
                employmentHistory = loadedProfile.employmentHistory,
                skills = loadedProfile.skills,
                stagedDocuments = listOf(cvDoc),
                saveAsDraft = false
            )
        )
        assertTrue(closedApplyResult is JobApplicationSubmissionResult.ValidationError)

        val draftApp = (recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidate1.userId,
            input = SubmitJobApplicationInput(
                vacancyId = openVacancy.vacancyId,
                applicantFullName = candidate1.fullName,
                emailAddress = candidate1.email,
                phoneNumber = candidate1.phoneNumber,
                nationalIdNumber = "9405055009083",
                residentialAddress = "45 Jacaranda Close, Ward 4",
                motivationSummary = "Draft inspector motivation.",
                qualifications = loadedProfile.qualifications,
                employmentHistory = loadedProfile.employmentHistory,
                skills = loadedProfile.skills,
                stagedDocuments = listOf(cvDoc, extraDoc),
                saveAsDraft = true
            )
        ) as JobApplicationSubmissionResult.Success).application
        assertEquals(JobApplicationStatus.DRAFT, draftApp.status)
        assertEquals(2, draftApp.documents.size)

        // Another candidate cannot delete candidate1's draft document
        val tempDocId = draftApp.documents.first { it.fileName == "temp_draft_doc.pdf" }.documentId
        assertTrue(
            recruitmentRepository.deleteDraftDocument(tempDocId, candidate2.userId) is RecruitmentActionResult.AccessDenied
        )
        // Owner can delete draft document before submission
        assertTrue(
            recruitmentRepository.deleteDraftDocument(tempDocId, candidate1.userId) is RecruitmentActionResult.Success
        )

        val submittedApp = (recruitmentRepository.submitOrSaveApplication(
            applicantUserId = candidate1.userId,
            input = SubmitJobApplicationInput(
                draftApplicationId = draftApp.applicationId,
                vacancyId = openVacancy.vacancyId,
                applicantFullName = candidate1.fullName,
                emailAddress = candidate1.email,
                phoneNumber = candidate1.phoneNumber,
                nationalIdNumber = "9405055009083",
                residentialAddress = "45 Jacaranda Close, Ward 4",
                motivationSummary = "Four years executing municipal civil inspections and road compliance audits.",
                qualifications = loadedProfile.qualifications,
                employmentHistory = loadedProfile.employmentHistory,
                skills = loadedProfile.skills,
                stagedDocuments = emptyList(),
                saveAsDraft = false
            )
        ) as JobApplicationSubmissionResult.Success).application
        assertEquals(JobApplicationStatus.SUBMITTED, submittedApp.status)
        assertEquals(1, submittedApp.documents.size)

        // Cannot delete document once submitted
        val cvDocId = submittedApp.documents.first().documentId
        assertTrue(
            recruitmentRepository.deleteDraftDocument(cvDocId, candidate1.userId) is RecruitmentActionResult.ValidationError
        )

        // Candidate-visible notification is created for submission
        val candidateNotificationsAfterSubmit = notificationRepo.observeNotificationsForUser(candidate1.userId).first()
        assertTrue(candidateNotificationsAfterSubmit.any { it.title.contains(submittedApp.applicationReference) })

        // 4. HR shortlists, schedules interview -> RSVP validation & ownership -> candidate confirms -> HR selects & extends offer -> candidate declines/responds
        assertTrue(
            recruitmentRepository.recordShortlistingDecision(
                hrUserId = hrOfficer.userId,
                input = ShortlistDecisionInput(
                    applicationId = submittedApp.applicationId,
                    decision = ShortlistDecision.SHORTLISTED,
                    screeningScore = 87,
                    internalRationale = "CONFIDENTIAL HR RATIONALE: Highest technical compliance score.",
                    applicantFeedback = "Shortlisted for Municipal Infrastructure Inspector interview."
                )
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.scheduleInterview(
                hrUserId = hrOfficer.userId,
                input = ScheduleInterviewInput(
                    applicationId = submittedApp.applicationId,
                    interviewDateEpochDay = today + 5L,
                    startTimeMinutes = 10 * 60,
                    endTimeMinutes = 11 * 60,
                    mode = InterviewMode.PANEL_BOARDROOM,
                    locationOrLink = "Engineering Boardroom B",
                    panelMembersSummary = "HR Officer & Roads Manager",
                    applicantInstructions = "Bring Code C1 licence and certified ID.",
                    internalPrepNotes = "CONFIDENTIAL PREP: Ask about stormwater culvert standards."
                )
            ) is RecruitmentActionResult.Success
        )

        val candidateInterviewView = recruitmentRepository.observeApplicantApplicationDetail(
            submittedApp.applicationId,
            candidate1.userId
        ).first()!!
        val interviewId = candidateInterviewView.interviews.first().interviewId
        assertNull(candidateInterviewView.internalHrNotes)
        assertTrue(candidateInterviewView.shortlistings.isEmpty())
        assertTrue(candidateInterviewView.evaluations.isEmpty())
        assertNull(candidateInterviewView.interviews.first().internalPrepNotes)
        assertTrue(candidateInterviewView.statusHistory.all { it.isApplicantVisible })

        // Candidate2 cannot RSVP to Candidate1's interview
        assertTrue(
            recruitmentRepository.respondToInterviewInvitation(
                interviewId = interviewId,
                applicantUserId = candidate2.userId,
                responseStatus = InterviewCandidateResponseStatus.CONFIRMED,
                notes = "Unauthorized"
            ) is RecruitmentActionResult.AccessDenied
        )
        // Reschedule without sufficient reason fails validation
        assertTrue(
            recruitmentRepository.respondToInterviewInvitation(
                interviewId = interviewId,
                applicantUserId = candidate1.userId,
                responseStatus = InterviewCandidateResponseStatus.RESCHEDULE_REQUESTED,
                notes = "no"
            ) is RecruitmentActionResult.ValidationError
        )
        // Valid confirm RSVP updates HR view
        assertTrue(
            recruitmentRepository.respondToInterviewInvitation(
                interviewId = interviewId,
                applicantUserId = candidate1.userId,
                responseStatus = InterviewCandidateResponseStatus.CONFIRMED,
                notes = "Attending in person with Code C1 licence."
            ) is RecruitmentActionResult.Success
        )
        val hrSeesRsvp = recruitmentRepository.observeHrApplicationDetail(submittedApp.applicationId, hrOfficer.userId).first()!!
        assertEquals(InterviewCandidateResponseStatus.CONFIRMED, hrSeesRsvp.interviews.first().candidateResponseStatus)

        // HR records evaluation and extends offer -> decline without reason rejected -> decline with reason persists
        assertTrue(
            recruitmentRepository.recordInterviewEvaluationAndOutcome(
                hrUserId = hrOfficer.userId,
                input = RecordInterviewEvaluationInput(
                    interviewId = interviewId,
                    applicationId = submittedApp.applicationId,
                    technicalScore = 88,
                    communicationScore = 84,
                    overallScore = 86,
                    recommendation = HiringRecommendation.RECOMMEND_APPOINTMENT,
                    evaluationNotes = "CONFIDENTIAL EVALUATION: Strong municipal inspection capability.",
                    finalOutcomeStatus = JobApplicationStatus.SELECTED,
                    applicantFeedback = "Selected for Municipal Infrastructure Inspector."
                )
            ) is RecruitmentActionResult.Success
        )
        assertTrue(
            recruitmentRepository.extendAppointmentOffer(
                hrUserId = hrOfficer.userId,
                input = ExtendAppointmentOfferInput(
                    applicationId = submittedApp.applicationId,
                    offerSalaryCents = 360_000_00L,
                    offerStartDateEpochDay = today + 21L,
                    offerNotes = "Permanent municipal post Grade 8."
                )
            ) is RecruitmentActionResult.Success
        )
        // Another candidate cannot respond to offer
        assertTrue(
            recruitmentRepository.respondToAppointmentOffer(
                applicationId = submittedApp.applicationId,
                applicantUserId = candidate2.userId,
                accept = true,
                notes = "Intruder accept"
            ) is RecruitmentActionResult.AccessDenied
        )
        // Declining without reason >= 4 chars rejected
        assertTrue(
            recruitmentRepository.respondToAppointmentOffer(
                applicationId = submittedApp.applicationId,
                applicantUserId = candidate1.userId,
                accept = false,
                notes = "no"
            ) is RecruitmentActionResult.ValidationError
        )
        assertTrue(
            recruitmentRepository.respondToAppointmentOffer(
                applicationId = submittedApp.applicationId,
                applicantUserId = candidate1.userId,
                accept = false,
                notes = "Accepted another municipal engineering post closer to family."
            ) is RecruitmentActionResult.Success
        )
        val afterDeclineHr = recruitmentRepository.observeHrApplicationDetail(submittedApp.applicationId, hrOfficer.userId).first()!!
        assertEquals(AppointmentOfferStatus.OFFER_DECLINED, afterDeclineHr.offerStatus)

        // 5. Cross-role boundary check: CANDIDATE is denied HR, Finance, Procurement, and Maintenance operations
        assertTrue(
            recruitmentRepository.upsertVacancy(
                hrUserId = candidate1.userId,
                input = UpsertJobVacancyInput(
                    title = "Unauthorized Candidate Vacancy",
                    departmentId = dept.departmentId,
                    description = "Should be denied",
                    responsibilities = "Should be denied",
                    requiredQualifications = "N/A",
                    experienceRequirements = "N/A",
                    employmentType = EmploymentType.FULL_TIME,
                    salaryMinCents = null,
                    salaryMaxCents = null,
                    isSalaryDisclosed = true,
                    openingDateEpochDay = today,
                    closingDateEpochDay = today + 5L,
                    requiredDocumentsSummary = "CV"
                )
            ) is VacancyActionResult.AccessDenied
        )
        assertTrue(recruitmentRepository.observeAllApplicationsForHr(candidate1.userId).first().isEmpty())
        assertTrue(
            financeRepo.verifyOrRejectPayment(
                paymentId = 1L,
                actingUserId = candidate1.userId,
                decision = PaymentVerificationStatus.VERIFIED,
                reason = "Unauthorized candidate finance verification"
            ) is FinanceActionResult.Failure
        )
        assertTrue(
            procurementRepo.awardRequestToEvaluatedQuotation(
                requestId = 1L,
                quotationId = 1L,
                awardJustification = "Unauthorized candidate procurement award",
                actor = candidate1
            ) is ProcurementMutationResult.Failure
        )
        assertTrue(
            maintenanceWorkflowRepo.verifyCompletion(
                requestId = 1L,
                verificationId = 1L,
                supervisorUserId = candidate1.userId,
                decision = VerificationDecision.APPROVED,
                comments = "Unauthorized candidate maintenance verification"
            ) is WorkflowActionResult.Failure
        )
    }
}
