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
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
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
}
