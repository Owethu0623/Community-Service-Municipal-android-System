package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.ApplicantEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.ApplicantQualificationEntity
import com.municipal.msmp.data.local.entity.ApplicantSkillEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.InterviewEntity
import com.municipal.msmp.data.local.entity.InterviewEvaluationEntity
import com.municipal.msmp.data.local.entity.JobApplicationEntity
import com.municipal.msmp.data.local.entity.JobVacancyEntity
import com.municipal.msmp.data.local.entity.RecruitmentDocumentEntity
import com.municipal.msmp.data.local.entity.RecruitmentStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ShortlistingEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.relation.JobApplicationWithDetails
import com.municipal.msmp.data.local.relation.JobVacancyWithDetails
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.ApplicantEmploymentHistory
import com.municipal.msmp.domain.model.ApplicantQualification
import com.municipal.msmp.domain.model.ApplicantSkill
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.HrDashboardSummary
import com.municipal.msmp.domain.model.InterviewEvaluationRecord
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.InterviewRecord
import com.municipal.msmp.domain.model.InterviewStatus
import com.municipal.msmp.domain.model.JobApplicationDetail
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.RecruitmentDocument
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.RecruitmentStatusHistoryItem
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.ShortlistingRecord
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.formatApplicationReference
import com.municipal.msmp.domain.model.formatVacancyReference
import com.municipal.msmp.domain.repository.RecruitmentRepository
import java.time.LocalDate
import java.util.Calendar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RecruitmentRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : RecruitmentRepository {

    override fun observeDepartments(): Flow<List<DepartmentSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.departmentDao().observeActiveDepartments()
                .map { items -> items.map { it.toSummary() } }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePublishedVacancies(): Flow<List<JobVacancy>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.jobVacancyDao().observePublishedVacancies()
                .map { items -> items.map { it.toDomain(includeUndisclosedSalary = false) } }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePublicVacancyById(vacancyId: Long): Flow<JobVacancy?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.jobVacancyDao().observeVacancyWithDetailsById(vacancyId)
                .map { item ->
                    if (item == null || VacancyStatus.fromCode(item.vacancy.vacancyStatus) != VacancyStatus.PUBLISHED) {
                        null
                    } else {
                        item.toDomain(includeUndisclosedSalary = false)
                    }
                }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllVacanciesForHr(hrUserId: Long): Flow<List<JobVacancy>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            database.jobVacancyDao().observeAllVacancies()
                .map { items -> items.map { it.toDomain(includeUndisclosedSalary = true) } }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeHrVacancyById(vacancyId: Long, hrUserId: Long): Flow<JobVacancy?> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(null)
            return@flow
        }
        emitAll(
            database.jobVacancyDao().observeVacancyWithDetailsById(vacancyId)
                .map { it?.toDomain(includeUndisclosedSalary = true) }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeApplicantApplications(applicantUserId: Long): Flow<List<JobApplicationDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.jobApplicationDao().observeApplicationsForApplicant(applicantUserId)
                .map { items -> items.map { it.toDomain(isHrView = false) } }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeApplicantApplicationDetail(
        applicationId: Long,
        applicantUserId: Long
    ): Flow<JobApplicationDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.jobApplicationDao().observeApplicationWithDetailsById(applicationId)
                .map { relation ->
                    if (relation == null || relation.application.applicantUserId != applicantUserId) {
                        null
                    } else {
                        relation.toDomain(isHrView = false)
                    }
                }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun submitOrSaveApplication(
        applicantUserId: Long,
        input: SubmitJobApplicationInput
    ): JobApplicationSubmissionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val userWithRoles = database.userDao().getUserWithRolesById(applicantUserId)
            ?: return@withContext JobApplicationSubmissionResult.AccessDenied("Authenticated user account not found.")
        val accountStatus = AccountStatus.fromCode(userWithRoles.user.accountStatus)
        if (!userWithRoles.user.isActive || accountStatus != AccountStatus.ACTIVE) {
            return@withContext JobApplicationSubmissionResult.AccessDenied(
                "Only active municipal accounts may apply for vacancies."
            )
        }

        val vacancyWithDetails = database.jobVacancyDao().getVacancyWithDetailsById(input.vacancyId)
            ?: return@withContext JobApplicationSubmissionResult.ValidationError("Selected vacancy could not be found.")
        val vacancy = vacancyWithDetails.vacancy
        val vacancyStatus = VacancyStatus.fromCode(vacancy.vacancyStatus)
        val todayEpochDay = LocalDate.now().toEpochDay()

        if (!input.saveAsDraft) {
            if (vacancyStatus != VacancyStatus.PUBLISHED) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Applications can only be submitted to published vacancies."
                )
            }
            if (todayEpochDay < vacancy.openingDateEpochDay || todayEpochDay > vacancy.closingDateEpochDay) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "This vacancy is outside its active application window."
                )
            }
        } else if (vacancyStatus == VacancyStatus.ARCHIVED) {
            return@withContext JobApplicationSubmissionResult.ValidationError(
                "Archived vacancies cannot accept draft applications."
            )
        }

        val cleanName = input.applicantFullName.trim()
        val cleanEmail = input.emailAddress.trim()
        val cleanPhone = input.phoneNumber.trim()
        val cleanNationalId = input.nationalIdNumber?.trim()?.takeIf { it.isNotEmpty() }
        val cleanAddress = input.residentialAddress.trim()
        val cleanMotivation = input.motivationSummary.trim()

        if (cleanName.length < 2) {
            return@withContext JobApplicationSubmissionResult.ValidationError("Applicant full name is required.")
        }
        if (!ValidationUtils.isValidEmail(cleanEmail)) {
            return@withContext JobApplicationSubmissionResult.ValidationError("Enter a valid email address.")
        }
        if (!ValidationUtils.isValidPhoneNumber(cleanPhone)) {
            return@withContext JobApplicationSubmissionResult.ValidationError("Enter a valid contact phone number.")
        }
        if (cleanNationalId != null && !ValidationUtils.isValidOptionalNationalId(cleanNationalId)) {
            return@withContext JobApplicationSubmissionResult.ValidationError(
                "National ID number must be 6–20 alphanumeric characters."
            )
        }

        if (!input.saveAsDraft) {
            if (cleanAddress.length < 5) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Residential address must be at least 5 characters."
                )
            }
            ValidationUtils.validateMotivationSummary(cleanMotivation)?.let { err ->
                return@withContext JobApplicationSubmissionResult.ValidationError(err)
            }
        }

        for (qual in input.qualifications) {
            if (qual.qualificationTitle.isBlank() || qual.institutionName.isBlank()) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Each qualification entry must include both qualification title and institution."
                )
            }
        }
        for (emp in input.employmentHistory) {
            if (emp.employerName.isBlank() || emp.jobTitle.isBlank()) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Each employment history entry must include employer name and job title."
                )
            }
        }
        for (skill in input.skills) {
            if (skill.skillName.isBlank()) {
                return@withContext JobApplicationSubmissionResult.ValidationError("Skill name cannot be blank.")
            }
        }
        for (doc in input.stagedDocuments) {
            if (!AttachmentStorageManager.isValidRecruitmentDocumentMetadata(doc.mimeType, doc.fileSizeBytes)) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Document \"${doc.fileName}\" exceeds the 10 MB limit or uses an unsupported format."
                )
            }
        }

        val existingDraft = input.draftApplicationId?.let {
            database.jobApplicationDao().getApplicationWithDetailsById(it)
        }
        if (input.draftApplicationId != null) {
            if (existingDraft == null || existingDraft.application.applicantUserId != applicantUserId) {
                return@withContext JobApplicationSubmissionResult.AccessDenied(
                    "You can only edit your own draft application."
                )
            }
            val draftStatus = JobApplicationStatus.fromCode(existingDraft.application.applicationStatus)
            if (draftStatus != JobApplicationStatus.DRAFT) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Only draft applications can be edited in the application form."
                )
            }
        }

        if (!input.saveAsDraft) {
            val priorApps = database.jobApplicationDao().getApplicationsByVacancyAndUser(
                vacancyId = vacancy.vacancyId,
                applicantUserId = applicantUserId
            )
            val blockingApp = priorApps.firstOrNull { app ->
                app.applicationId != existingDraft?.application?.applicationId &&
                    JobApplicationStatus.fromCode(app.applicationStatus) != JobApplicationStatus.WITHDRAWN &&
                    !app.allowResubmission
            }
            if (blockingApp != null) {
                return@withContext JobApplicationSubmissionResult.DuplicateApplication(
                    existingReference = blockingApp.applicationReference,
                    message = "You have already applied for ${vacancy.vacancyReference} (${blockingApp.applicationReference}). Resubmission requires HR authorisation."
                )
            }

            val totalDocsCount = input.stagedDocuments.size + (existingDraft?.documents?.size ?: 0)
            val hasCvDoc = input.stagedDocuments.any { it.documentType == RecruitmentDocumentType.CV } ||
                (existingDraft?.documents?.any {
                    RecruitmentDocumentType.fromCode(it.documentType) == RecruitmentDocumentType.CV
                } == true)
            if (totalDocsCount == 0 || !hasCvDoc) {
                return@withContext JobApplicationSubmissionResult.ValidationError(
                    "Please attach at least your Curriculum Vitae (CV) before submitting."
                )
            }
        }

        val now = System.currentTimeMillis()
        val year = Calendar.getInstance().get(Calendar.YEAR)
        val targetStatus = if (input.saveAsDraft) JobApplicationStatus.DRAFT else JobApplicationStatus.SUBMITTED

        val applicationId = database.withTransaction {
            val dao = database.jobApplicationDao()
            val resolvedAppId: Long
            val resolvedRef: String
            if (existingDraft != null) {
                resolvedAppId = existingDraft.application.applicationId
                resolvedRef = existingDraft.application.applicationReference
                dao.updateApplication(
                    existingDraft.application.copy(
                        applicantFullName = cleanName,
                        emailAddress = cleanEmail,
                        phoneNumber = cleanPhone,
                        nationalIdNumber = cleanNationalId,
                        residentialAddress = cleanAddress,
                        motivationSummary = cleanMotivation,
                        applicationStatus = targetStatus.code,
                        submittedAtEpochMillis = if (input.saveAsDraft) null else now,
                        updatedAtEpochMillis = now
                    )
                )
                dao.deleteQualificationsForApplication(resolvedAppId)
                dao.deleteEmploymentHistoryForApplication(resolvedAppId)
                dao.deleteSkillsForApplication(resolvedAppId)
            } else {
                val nextSeq = (dao.getMaxApplicationId() ?: 0L) + 1L
                resolvedRef = formatApplicationReference(year, nextSeq)
                resolvedAppId = dao.insertApplication(
                    JobApplicationEntity(
                        applicationReference = resolvedRef,
                        vacancyId = vacancy.vacancyId,
                        vacancyReferenceSnapshot = vacancy.vacancyReference,
                        vacancyTitleSnapshot = vacancy.title,
                        departmentNameSnapshot = vacancy.departmentNameSnapshot,
                        applicantUserId = applicantUserId,
                        applicantFullName = cleanName,
                        emailAddress = cleanEmail,
                        phoneNumber = cleanPhone,
                        nationalIdNumber = cleanNationalId,
                        residentialAddress = cleanAddress,
                        motivationSummary = cleanMotivation,
                        applicationStatus = targetStatus.code,
                        allowResubmission = false,
                        internalHrNotes = null,
                        applicantFeedback = null,
                        submittedAtEpochMillis = if (input.saveAsDraft) null else now,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            }

            if (input.qualifications.isNotEmpty()) {
                dao.insertQualifications(
                    input.qualifications.map { q ->
                        ApplicantQualificationEntity(
                            applicationId = resolvedAppId,
                            qualificationTitle = q.qualificationTitle.trim(),
                            institutionName = q.institutionName.trim(),
                            nqfOrLevel = q.nqfOrLevel.trim().ifBlank { "Unspecified" },
                            completionYear = q.completionYear.trim().ifBlank { "In Progress" },
                            isCompleted = q.isCompleted
                        )
                    }
                )
            }

            if (input.employmentHistory.isNotEmpty()) {
                dao.insertEmploymentHistory(
                    input.employmentHistory.map { e ->
                        ApplicantEmploymentHistoryEntity(
                            applicationId = resolvedAppId,
                            employerName = e.employerName.trim(),
                            jobTitle = e.jobTitle.trim(),
                            startDateLabel = e.startDateLabel.trim().ifBlank { "Not specified" },
                            endDateLabel = if (e.isCurrentRole) "Present" else e.endDateLabel.trim().ifBlank { "Not specified" },
                            isCurrentRole = e.isCurrentRole,
                            keyDuties = e.keyDuties.trim()
                        )
                    }
                )
            }

            if (input.skills.isNotEmpty()) {
                dao.insertSkills(
                    input.skills.map { s ->
                        ApplicantSkillEntity(
                            applicationId = resolvedAppId,
                            skillName = s.skillName.trim(),
                            proficiencyLevel = s.proficiencyLevel.trim().ifBlank { "INTERMEDIATE" },
                            yearsExperience = s.yearsExperience.coerceAtLeast(0)
                        )
                    }
                )
            }

            if (input.stagedDocuments.isNotEmpty()) {
                dao.insertDocuments(
                    input.stagedDocuments.map { doc ->
                        RecruitmentDocumentEntity(
                            applicationId = resolvedAppId,
                            uploadedByUserId = applicantUserId,
                            documentType = doc.documentType.code,
                            fileName = doc.fileName,
                            relativeStoragePath = doc.relativeStoragePath,
                            mimeType = doc.mimeType,
                            fileSizeBytes = doc.fileSizeBytes,
                            notes = doc.notes?.trim()?.takeIf { it.isNotEmpty() },
                            uploadedAtEpochMillis = now
                        )
                    }
                )
            }

            dao.insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = resolvedAppId,
                    previousStatus = existingDraft?.application?.applicationStatus,
                    newStatus = targetStatus.code,
                    changedByUserId = applicantUserId,
                    changeReason = if (input.saveAsDraft) {
                        "Application saved locally as draft."
                    } else {
                        "Application submitted to Municipal Human Resources ($resolvedRef)."
                    },
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )

            if (!input.saveAsDraft) {
                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = applicantUserId,
                        eventType = "JOB_APPLICATION_SUBMITTED",
                        summary = "Submitted job application $resolvedRef for ${vacancy.title}.",
                        createdAtEpochMillis = now
                    )
                )
            }

            resolvedAppId
        }

        val saved = database.jobApplicationDao().getApplicationWithDetailsById(applicationId)
            ?.toDomain(isHrView = false)
            ?: return@withContext JobApplicationSubmissionResult.ValidationError("Unable to reload saved application.")

        JobApplicationSubmissionResult.Success(saved)
    }

    override suspend fun uploadDocumentForApplicant(
        applicationId: Long,
        applicantUserId: Long,
        document: StagedRecruitmentDocumentDraft
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        val application = database.jobApplicationDao().getApplicationById(applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Job application not found.")
        if (application.applicantUserId != applicantUserId) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only the application owner may attach supporting documents."
            )
        }
        val status = JobApplicationStatus.fromCode(application.applicationStatus)
        if (!status.allowsApplicantDocumentUpload) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Documents cannot be uploaded while the application status is ${status.displayName}."
            )
        }
        if (!AttachmentStorageManager.isValidRecruitmentDocumentMetadata(document.mimeType, document.fileSizeBytes)) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Invalid document format or exceeds 10 MB limit."
            )
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.jobApplicationDao().insertDocument(
                RecruitmentDocumentEntity(
                    applicationId = applicationId,
                    uploadedByUserId = applicantUserId,
                    documentType = document.documentType.code,
                    fileName = document.fileName,
                    relativeStoragePath = document.relativeStoragePath,
                    mimeType = document.mimeType,
                    fileSizeBytes = document.fileSizeBytes,
                    notes = document.notes?.trim()?.takeIf { it.isNotEmpty() },
                    uploadedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().updateApplication(
                application.copy(updatedAtEpochMillis = now)
            )
        }
        RecruitmentActionResult.Success("Attached \"${document.fileName}\" to ${application.applicationReference}.")
    }

    override suspend fun deleteDraftDocument(
        documentId: Long,
        applicantUserId: Long
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        val doc = database.jobApplicationDao().getDocumentById(documentId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Document record not found.")
        val application = database.jobApplicationDao().getApplicationById(doc.applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Associated application not found.")
        if (application.applicantUserId != applicantUserId) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "You can only remove documents from your own application."
            )
        }
        val status = JobApplicationStatus.fromCode(application.applicationStatus)
        if (status != JobApplicationStatus.DRAFT) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Documents can only be removed from draft applications prior to submission."
            )
        }
        database.jobApplicationDao().deleteDocumentById(documentId)
        attachmentStorageManager.deleteManagedFile(doc.relativeStoragePath)
        RecruitmentActionResult.Success("Removed \"${doc.fileName}\".")
    }

    override suspend fun withdrawApplication(
        applicationId: Long,
        applicantUserId: Long,
        reason: String
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        val application = database.jobApplicationDao().getApplicationById(applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Job application not found.")
        if (application.applicantUserId != applicantUserId) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "You can only withdraw your own job application."
            )
        }
        val currentStatus = JobApplicationStatus.fromCode(application.applicationStatus)
        if (!currentStatus.allowsWithdrawal) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Applications in status ${currentStatus.displayName} cannot be withdrawn."
            )
        }
        val cleanReason = reason.trim().ifBlank { "Withdrawn by applicant." }
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.jobApplicationDao().updateApplication(
                application.copy(
                    applicationStatus = JobApplicationStatus.WITHDRAWN.code,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = applicationId,
                    previousStatus = currentStatus.code,
                    newStatus = JobApplicationStatus.WITHDRAWN.code,
                    changedByUserId = applicantUserId,
                    changeReason = cleanReason,
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success("Application ${application.applicationReference} withdrawn.")
    }

    override fun observeHrDashboardSummary(hrUserId: Long): Flow<HrDashboardSummary> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(HrDashboardSummary())
            return@flow
        }
        emitAll(
            combine(
                database.jobVacancyDao().observeAllVacancies(),
                database.jobApplicationDao().observeAllApplications(),
                database.interviewDao().observeAllInterviews()
            ) { vacancies, applications, interviews ->
                HrDashboardSummary(
                    publishedVacanciesCount = vacancies.count {
                        VacancyStatus.fromCode(it.vacancy.vacancyStatus) == VacancyStatus.PUBLISHED
                    },
                    draftVacanciesCount = vacancies.count {
                        VacancyStatus.fromCode(it.vacancy.vacancyStatus) == VacancyStatus.DRAFT
                    },
                    closedVacanciesCount = vacancies.count {
                        VacancyStatus.fromCode(it.vacancy.vacancyStatus) == VacancyStatus.CLOSED
                    },
                    totalApplicationsCount = applications.size,
                    pendingReviewCount = applications.count {
                        val s = JobApplicationStatus.fromCode(it.application.applicationStatus)
                        s == JobApplicationStatus.SUBMITTED || s == JobApplicationStatus.UNDER_REVIEW
                    },
                    shortlistedCount = applications.count {
                        JobApplicationStatus.fromCode(it.application.applicationStatus) == JobApplicationStatus.SHORTLISTED
                    },
                    scheduledInterviewsCount = interviews.count {
                        InterviewStatus.fromCode(it.interviewStatus) == InterviewStatus.SCHEDULED
                    },
                    selectedCount = applications.count {
                        JobApplicationStatus.fromCode(it.application.applicationStatus) == JobApplicationStatus.SELECTED
                    }
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllApplicationsForHr(hrUserId: Long): Flow<List<JobApplicationDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            database.jobApplicationDao().observeAllApplications()
                .map { items -> items.map { it.toDomain(isHrView = true) } }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeHrApplicationDetail(
        applicationId: Long,
        hrUserId: Long
    ): Flow<JobApplicationDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(null)
            return@flow
        }
        emitAll(
            database.jobApplicationDao().observeApplicationWithDetailsById(applicationId)
                .map { it?.toDomain(isHrView = true) }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllInterviewsForHr(hrUserId: Long): Flow<List<InterviewRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(
            database.interviewDao().observeAllInterviews()
                .map { list -> list.map { it.toDomain(includeInternalNotes = true) } }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun upsertVacancy(
        hrUserId: Long,
        input: UpsertJobVacancyInput
    ): VacancyActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext VacancyActionResult.AccessDenied(
                "Only authorised HR Officers may create or edit municipal job vacancies."
            )
        }

        val cleanTitle = input.title.trim()
        val cleanDesc = input.description.trim()
        val cleanResp = input.responsibilities.trim()
        val cleanQuals = input.requiredQualifications.trim()
        val cleanExp = input.experienceRequirements.trim()
        val cleanDocs = input.requiredDocumentsSummary.trim()

        ValidationUtils.validateVacancyTitle(cleanTitle)?.let {
            return@withContext VacancyActionResult.ValidationError(it)
        }
        ValidationUtils.validateVacancyDescription(cleanDesc)?.let {
            return@withContext VacancyActionResult.ValidationError(it)
        }
        if (cleanResp.length < 10) {
            return@withContext VacancyActionResult.ValidationError("Key responsibilities must be at least 10 characters.")
        }
        if (cleanQuals.length < 5) {
            return@withContext VacancyActionResult.ValidationError("Required qualifications are required.")
        }
        if (cleanExp.length < 5) {
            return@withContext VacancyActionResult.ValidationError("Experience requirements are required.")
        }
        if (cleanDocs.length < 5) {
            return@withContext VacancyActionResult.ValidationError("Required documents summary is required.")
        }
        ValidationUtils.validateVacancyDates(input.openingDateEpochDay, input.closingDateEpochDay)?.let {
            return@withContext VacancyActionResult.ValidationError(it)
        }
        ValidationUtils.validateSalaryRange(input.salaryMinCents, input.salaryMaxCents)?.let {
            return@withContext VacancyActionResult.ValidationError(it)
        }

        val department = database.departmentDao().getDepartmentById(input.departmentId)
            ?: return@withContext VacancyActionResult.ValidationError("Selected municipal department was not found.")

        val now = System.currentTimeMillis()
        val year = Calendar.getInstance().get(Calendar.YEAR)

        val savedId = database.withTransaction {
            val dao = database.jobVacancyDao()
            if (input.vacancyId != null) {
                val existing = dao.getVacancyById(input.vacancyId)
                    ?: return@withTransaction -1L
                val existingStatus = VacancyStatus.fromCode(existing.vacancyStatus)
                val targetStatus = if (input.publishImmediately && existingStatus == VacancyStatus.DRAFT) {
                    VacancyStatus.PUBLISHED
                } else {
                    existingStatus
                }
                dao.updateVacancy(
                    existing.copy(
                        title = cleanTitle,
                        departmentId = department.departmentId,
                        departmentNameSnapshot = department.name,
                        description = cleanDesc,
                        responsibilities = cleanResp,
                        requiredQualifications = cleanQuals,
                        experienceRequirements = cleanExp,
                        employmentType = input.employmentType.code,
                        salaryMinCents = input.salaryMinCents,
                        salaryMaxCents = input.salaryMaxCents,
                        isSalaryDisclosed = input.isSalaryDisclosed,
                        openingDateEpochDay = input.openingDateEpochDay,
                        closingDateEpochDay = input.closingDateEpochDay,
                        requiredDocumentsSummary = cleanDocs,
                        vacancyStatus = targetStatus.code,
                        publishedAtEpochMillis = if (targetStatus == VacancyStatus.PUBLISHED && existing.publishedAtEpochMillis == null) now else existing.publishedAtEpochMillis,
                        updatedAtEpochMillis = now
                    )
                )
                existing.vacancyId
            } else {
                val nextSeq = (dao.getMaxVacancyId() ?: 0L) + 1L
                val ref = formatVacancyReference(year, nextSeq)
                val targetStatus = if (input.publishImmediately) VacancyStatus.PUBLISHED else VacancyStatus.DRAFT
                dao.insertVacancy(
                    JobVacancyEntity(
                        vacancyReference = ref,
                        title = cleanTitle,
                        departmentId = department.departmentId,
                        departmentNameSnapshot = department.name,
                        description = cleanDesc,
                        responsibilities = cleanResp,
                        requiredQualifications = cleanQuals,
                        experienceRequirements = cleanExp,
                        employmentType = input.employmentType.code,
                        salaryMinCents = input.salaryMinCents,
                        salaryMaxCents = input.salaryMaxCents,
                        isSalaryDisclosed = input.isSalaryDisclosed,
                        openingDateEpochDay = input.openingDateEpochDay,
                        closingDateEpochDay = input.closingDateEpochDay,
                        requiredDocumentsSummary = cleanDocs,
                        vacancyStatus = targetStatus.code,
                        isDemonstrationData = false,
                        createdByUserId = hrUserId,
                        publishedAtEpochMillis = if (targetStatus == VacancyStatus.PUBLISHED) now else null,
                        closedAtEpochMillis = null,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            }
        }

        if (savedId <= 0L) {
            return@withContext VacancyActionResult.ValidationError("Vacancy record could not be located.")
        }
        val loaded = database.jobVacancyDao().getVacancyWithDetailsById(savedId)
            ?.toDomain(includeUndisclosedSalary = true)
            ?: return@withContext VacancyActionResult.ValidationError("Failed to reload vacancy.")
        VacancyActionResult.Success(loaded)
    }

    override suspend fun transitionVacancyStatus(
        hrUserId: Long,
        vacancyId: Long,
        targetStatus: VacancyStatus
    ): VacancyActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext VacancyActionResult.AccessDenied(
                "Only authorised HR Officers may publish, close, or archive vacancies."
            )
        }
        val existing = database.jobVacancyDao().getVacancyById(vacancyId)
            ?: return@withContext VacancyActionResult.ValidationError("Vacancy not found.")
        val currentStatus = VacancyStatus.fromCode(existing.vacancyStatus)
        if (currentStatus == targetStatus) {
            val domain = database.jobVacancyDao().getVacancyWithDetailsById(vacancyId)!!
                .toDomain(includeUndisclosedSalary = true)
            return@withContext VacancyActionResult.Success(domain)
        }

        val validTransition = when (currentStatus) {
            VacancyStatus.DRAFT -> targetStatus == VacancyStatus.PUBLISHED || targetStatus == VacancyStatus.ARCHIVED
            VacancyStatus.PUBLISHED -> targetStatus == VacancyStatus.CLOSED || targetStatus == VacancyStatus.ARCHIVED
            VacancyStatus.CLOSED -> targetStatus == VacancyStatus.PUBLISHED || targetStatus == VacancyStatus.ARCHIVED
            VacancyStatus.ARCHIVED -> false
        }
        if (!validTransition) {
            return@withContext VacancyActionResult.ValidationError(
                "Cannot transition vacancy from ${currentStatus.displayName} to ${targetStatus.displayName}."
            )
        }

        val now = System.currentTimeMillis()
        database.jobVacancyDao().updateVacancy(
            existing.copy(
                vacancyStatus = targetStatus.code,
                publishedAtEpochMillis = if (targetStatus == VacancyStatus.PUBLISHED) {
                    existing.publishedAtEpochMillis ?: now
                } else {
                    existing.publishedAtEpochMillis
                },
                closedAtEpochMillis = if (targetStatus == VacancyStatus.CLOSED || targetStatus == VacancyStatus.ARCHIVED) {
                    now
                } else {
                    null
                },
                updatedAtEpochMillis = now
            )
        )
        val loaded = database.jobVacancyDao().getVacancyWithDetailsById(vacancyId)!!
            .toDomain(includeUndisclosedSalary = true)
        VacancyActionResult.Success(loaded)
    }

    override suspend fun markApplicationUnderReview(
        hrUserId: Long,
        applicationId: Long,
        internalHrNotes: String?,
        applicantFeedback: String?
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may review job applications."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val current = JobApplicationStatus.fromCode(app.applicationStatus)
        if (current == JobApplicationStatus.DRAFT || current.isTerminal) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Applications in status ${current.displayName} cannot be moved to Under Review."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.jobApplicationDao().updateApplication(
                app.copy(
                    applicationStatus = JobApplicationStatus.UNDER_REVIEW.code,
                    internalHrNotes = internalHrNotes?.trim()?.takeIf { it.isNotEmpty() } ?: app.internalHrNotes,
                    applicantFeedback = applicantFeedback?.trim()?.takeIf { it.isNotEmpty() } ?: app.applicantFeedback,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = applicationId,
                    previousStatus = current.code,
                    newStatus = JobApplicationStatus.UNDER_REVIEW.code,
                    changedByUserId = hrUserId,
                    changeReason = applicantFeedback?.trim()?.takeIf { it.isNotEmpty() }
                        ?: "Application moved to Under Review by Human Resources.",
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success("${app.applicationReference} marked Under Review.")
    }

    override suspend fun updateInternalHrNotes(
        hrUserId: Long,
        applicationId: Long,
        internalHrNotes: String
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may edit internal HR notes."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val now = System.currentTimeMillis()
        database.jobApplicationDao().updateApplication(
            app.copy(
                internalHrNotes = internalHrNotes.trim().takeIf { it.isNotEmpty() },
                updatedAtEpochMillis = now
            )
        )
        RecruitmentActionResult.Success("Internal HR notes saved privately (not visible to candidate).")
    }

    override suspend fun setResubmissionAllowed(
        hrUserId: Long,
        applicationId: Long,
        allowResubmission: Boolean,
        reason: String
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may permit or revoke resubmission."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val cleanReason = reason.trim().ifBlank {
            if (allowResubmission) "HR enabled candidate resubmission for this vacancy."
            else "HR disabled candidate resubmission."
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.jobApplicationDao().updateApplication(
                app.copy(
                    allowResubmission = allowResubmission,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = applicationId,
                    previousStatus = app.applicationStatus,
                    newStatus = app.applicationStatus,
                    changedByUserId = hrUserId,
                    changeReason = cleanReason,
                    isApplicantVisible = false,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success(
            if (allowResubmission) "Resubmission enabled for ${app.applicantFullName}."
            else "Resubmission disabled."
        )
    }

    override suspend fun recordShortlistingDecision(
        hrUserId: Long,
        input: ShortlistDecisionInput
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may shortlist candidates."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(input.applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val currentStatus = JobApplicationStatus.fromCode(app.applicationStatus)
        if (currentStatus == JobApplicationStatus.DRAFT ||
            currentStatus == JobApplicationStatus.WITHDRAWN ||
            currentStatus == JobApplicationStatus.SELECTED
        ) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Cannot record shortlisting decision for status ${currentStatus.displayName}."
            )
        }
        ValidationUtils.validateDecisionNotes(input.internalRationale, "Shortlisting rationale")?.let {
            return@withContext RecruitmentActionResult.ValidationError(it)
        }
        if (input.screeningScore != null && input.screeningScore !in 0..100) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Screening score must be between 0 and 100."
            )
        }

        val nextStatus = when (input.decision) {
            ShortlistDecision.SHORTLISTED -> JobApplicationStatus.SHORTLISTED
            ShortlistDecision.HOLD_FOR_REVIEW -> JobApplicationStatus.UNDER_REVIEW
            ShortlistDecision.NOT_SHORTLISTED -> JobApplicationStatus.UNSUCCESSFUL
        }
        val publicReason = input.applicantFeedback?.trim()?.takeIf { it.isNotEmpty() } ?: when (input.decision) {
            ShortlistDecision.SHORTLISTED -> "Candidate shortlisted for interview consideration."
            ShortlistDecision.HOLD_FOR_REVIEW -> "Application retained under HR screening review."
            ShortlistDecision.NOT_SHORTLISTED -> "Application was not shortlisted for the next stage."
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.jobApplicationDao().insertShortlisting(
                ShortlistingEntity(
                    applicationId = app.applicationId,
                    reviewedByUserId = hrUserId,
                    shortlistDecision = input.decision.code,
                    screeningScore = input.screeningScore,
                    internalRationale = input.internalRationale.trim(),
                    reviewedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().updateApplication(
                app.copy(
                    applicationStatus = nextStatus.code,
                    applicantFeedback = input.applicantFeedback?.trim()?.takeIf { it.isNotEmpty() } ?: app.applicantFeedback,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = app.applicationId,
                    previousStatus = currentStatus.code,
                    newStatus = nextStatus.code,
                    changedByUserId = hrUserId,
                    changeReason = publicReason,
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success(
            "Shortlisting decision (${input.decision.displayName}) recorded for ${app.applicationReference}."
        )
    }

    override suspend fun scheduleInterview(
        hrUserId: Long,
        input: ScheduleInterviewInput
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may schedule candidate interviews."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(input.applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val currentStatus = JobApplicationStatus.fromCode(app.applicationStatus)
        if (currentStatus == JobApplicationStatus.DRAFT ||
            currentStatus == JobApplicationStatus.WITHDRAWN ||
            currentStatus == JobApplicationStatus.UNSUCCESSFUL ||
            currentStatus == JobApplicationStatus.SELECTED
        ) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Cannot schedule an interview when application status is ${currentStatus.displayName}."
            )
        }
        if (input.interviewDateEpochDay < LocalDate.now().toEpochDay()) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Interview date cannot be in the past."
            )
        }
        if (input.startTimeMinutes < 0 || input.endTimeMinutes > 1440 || input.startTimeMinutes >= input.endTimeMinutes) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Interview end time must be after start time within the day."
            )
        }
        if (input.locationOrLink.trim().length < 3) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Interview venue or meeting link is required."
            )
        }
        if (input.panelMembersSummary.trim().length < 3) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Panel member names or titles are required."
            )
        }

        val existingInterviews = database.interviewDao().getInterviewsForApplication(app.applicationId)
        val nextRound = existingInterviews.size + 1
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.interviewDao().insertInterview(
                InterviewEntity(
                    applicationId = app.applicationId,
                    scheduledByUserId = hrUserId,
                    interviewRound = nextRound,
                    interviewDateEpochDay = input.interviewDateEpochDay,
                    startTimeMinutes = input.startTimeMinutes,
                    endTimeMinutes = input.endTimeMinutes,
                    interviewMode = input.mode.code,
                    locationOrLink = input.locationOrLink.trim(),
                    panelMembersSummary = input.panelMembersSummary.trim(),
                    interviewStatus = InterviewStatus.SCHEDULED.code,
                    applicantInstructions = input.applicantInstructions?.trim()?.takeIf { it.isNotEmpty() },
                    internalPrepNotes = input.internalPrepNotes?.trim()?.takeIf { it.isNotEmpty() },
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().updateApplication(
                app.copy(
                    applicationStatus = JobApplicationStatus.INTERVIEW_SCHEDULED.code,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = app.applicationId,
                    previousStatus = currentStatus.code,
                    newStatus = JobApplicationStatus.INTERVIEW_SCHEDULED.code,
                    changedByUserId = hrUserId,
                    changeReason = "Interview Round $nextRound scheduled (${input.mode.displayName}).",
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success("Interview Round $nextRound scheduled for ${app.applicationReference}.")
    }

    override suspend fun recordInterviewEvaluationAndOutcome(
        hrUserId: Long,
        input: RecordInterviewEvaluationInput
    ): RecruitmentActionResult = withContext(Dispatchers.IO) {
        if (!hasHrOfficerRole(hrUserId)) {
            return@withContext RecruitmentActionResult.AccessDenied(
                "Only authorised HR Officers may record interview evaluations and hiring outcomes."
            )
        }
        val app = database.jobApplicationDao().getApplicationById(input.applicationId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Application not found.")
        val interview = database.interviewDao().getInterviewById(input.interviewId)
            ?: return@withContext RecruitmentActionResult.ValidationError("Interview record not found.")
        if (interview.applicationId != app.applicationId) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Interview record does not belong to the selected application."
            )
        }

        ValidationUtils.validateEvaluationScore(input.technicalScore, "Technical")?.let {
            return@withContext RecruitmentActionResult.ValidationError(it)
        }
        ValidationUtils.validateEvaluationScore(input.communicationScore, "Communication")?.let {
            return@withContext RecruitmentActionResult.ValidationError(it)
        }
        ValidationUtils.validateEvaluationScore(input.overallScore, "Overall")?.let {
            return@withContext RecruitmentActionResult.ValidationError(it)
        }
        ValidationUtils.validateDecisionNotes(input.evaluationNotes, "Evaluation notes")?.let {
            return@withContext RecruitmentActionResult.ValidationError(it)
        }

        val allowedOutcomes = setOf(
            JobApplicationStatus.INTERVIEWED,
            JobApplicationStatus.SELECTED,
            JobApplicationStatus.UNSUCCESSFUL
        )
        if (input.finalOutcomeStatus !in allowedOutcomes) {
            return@withContext RecruitmentActionResult.ValidationError(
                "Outcome status must be Interviewed, Selected, or Unsuccessful."
            )
        }

        val previousStatus = app.applicationStatus
        val publicStatusMessage = input.applicantFeedback?.trim()?.takeIf { it.isNotEmpty() }
            ?: when (input.finalOutcomeStatus) {
                JobApplicationStatus.SELECTED ->
                    "Candidate selected for appointment following interview panel review."
                JobApplicationStatus.UNSUCCESSFUL ->
                    "Interview completed; application was unsuccessful for this post."
                else ->
                    "Interview completed and outcome review in progress."
            }
        val now = System.currentTimeMillis()
        database.withTransaction {
            database.interviewDao().insertEvaluation(
                InterviewEvaluationEntity(
                    interviewId = interview.interviewId,
                    applicationId = app.applicationId,
                    evaluatorUserId = hrUserId,
                    technicalScore = input.technicalScore,
                    communicationScore = input.communicationScore,
                    overallScore = input.overallScore,
                    recommendation = input.recommendation.code,
                    evaluationNotes = input.evaluationNotes.trim(),
                    recordedDecision = input.finalOutcomeStatus.code,
                    evaluatedAtEpochMillis = now
                )
            )
            database.interviewDao().updateInterview(
                interview.copy(
                    interviewStatus = InterviewStatus.COMPLETED.code,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().updateApplication(
                app.copy(
                    applicationStatus = input.finalOutcomeStatus.code,
                    applicantFeedback = input.applicantFeedback?.trim()?.takeIf { it.isNotEmpty() }
                        ?: app.applicantFeedback,
                    updatedAtEpochMillis = now
                )
            )
            database.jobApplicationDao().insertStatusHistory(
                RecruitmentStatusHistoryEntity(
                    applicationId = app.applicationId,
                    previousStatus = previousStatus,
                    newStatus = input.finalOutcomeStatus.code,
                    changedByUserId = hrUserId,
                    changeReason = publicStatusMessage,
                    isApplicantVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
        RecruitmentActionResult.Success(
            "Evaluation and outcome (${input.finalOutcomeStatus.displayName}) recorded for ${app.applicationReference}."
        )
    }

    private suspend fun hasHrOfficerRole(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive ||
            AccountStatus.fromCode(userWithRoles.user.accountStatus) != AccountStatus.ACTIVE
        ) {
            return false
        }
        return userWithRoles.roles.any {
            UserRoleType.fromCode(it.roleCode) == UserRoleType.HR_OFFICER
        }
    }

    private fun DepartmentEntity.toSummary(): DepartmentSummary = DepartmentSummary(
        departmentId = departmentId,
        departmentCode = departmentCode,
        name = name,
        description = description
    )

    private fun JobVacancyWithDetails.toDomain(includeUndisclosedSalary: Boolean): JobVacancy =
        vacancy.toDomain(
            resolvedDepartmentName = department?.name ?: vacancy.departmentNameSnapshot,
            includeUndisclosedSalary = includeUndisclosedSalary
        )

    private fun JobVacancyEntity.toDomain(
        resolvedDepartmentName: String = departmentNameSnapshot,
        includeUndisclosedSalary: Boolean
    ): JobVacancy {
        val exposeSalary = includeUndisclosedSalary || isSalaryDisclosed
        return JobVacancy(
            vacancyId = vacancyId,
            vacancyReference = vacancyReference,
            title = title,
            departmentId = departmentId,
            departmentName = resolvedDepartmentName,
            description = description,
            responsibilities = responsibilities,
            requiredQualifications = requiredQualifications,
            experienceRequirements = experienceRequirements,
            employmentType = EmploymentType.fromCode(employmentType),
            salaryMinCents = if (exposeSalary) salaryMinCents else null,
            salaryMaxCents = if (exposeSalary) salaryMaxCents else null,
            isSalaryDisclosed = isSalaryDisclosed,
            openingDateEpochDay = openingDateEpochDay,
            closingDateEpochDay = closingDateEpochDay,
            requiredDocumentsSummary = requiredDocumentsSummary,
            status = VacancyStatus.fromCode(vacancyStatus),
            isDemonstrationData = isDemonstrationData,
            createdByUserId = createdByUserId,
            publishedAtEpochMillis = publishedAtEpochMillis,
            closedAtEpochMillis = closedAtEpochMillis,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = updatedAtEpochMillis
        )
    }

    private fun InterviewEntity.toDomain(includeInternalNotes: Boolean): InterviewRecord =
        InterviewRecord(
            interviewId = interviewId,
            applicationId = applicationId,
            scheduledByUserId = scheduledByUserId,
            interviewRound = interviewRound,
            interviewDateEpochDay = interviewDateEpochDay,
            startTimeMinutes = startTimeMinutes,
            endTimeMinutes = endTimeMinutes,
            mode = InterviewMode.fromCode(interviewMode),
            locationOrLink = locationOrLink,
            panelMembersSummary = panelMembersSummary,
            status = InterviewStatus.fromCode(interviewStatus),
            applicantInstructions = applicantInstructions,
            internalPrepNotes = if (includeInternalNotes) internalPrepNotes else null,
            createdAtEpochMillis = createdAtEpochMillis,
            updatedAtEpochMillis = updatedAtEpochMillis
        )

    private fun JobApplicationWithDetails.toDomain(isHrView: Boolean): JobApplicationDetail {
        return JobApplicationDetail(
            applicationId = application.applicationId,
            applicationReference = application.applicationReference,
            vacancyId = application.vacancyId,
            vacancyReference = application.vacancyReferenceSnapshot,
            vacancyTitle = application.vacancyTitleSnapshot,
            departmentName = application.departmentNameSnapshot,
            applicantUserId = application.applicantUserId,
            applicantFullName = application.applicantFullName,
            emailAddress = application.emailAddress,
            phoneNumber = application.phoneNumber,
            nationalIdNumber = application.nationalIdNumber,
            residentialAddress = application.residentialAddress,
            motivationSummary = application.motivationSummary,
            status = JobApplicationStatus.fromCode(application.applicationStatus),
            allowResubmission = application.allowResubmission,
            internalHrNotes = if (isHrView) application.internalHrNotes else null,
            applicantFeedback = application.applicantFeedback,
            submittedAtEpochMillis = application.submittedAtEpochMillis,
            createdAtEpochMillis = application.createdAtEpochMillis,
            updatedAtEpochMillis = application.updatedAtEpochMillis,
            vacancy = vacancy?.toDomain(includeUndisclosedSalary = isHrView),
            qualifications = qualifications.map {
                ApplicantQualification(
                    qualificationId = it.qualificationId,
                    qualificationTitle = it.qualificationTitle,
                    institutionName = it.institutionName,
                    nqfOrLevel = it.nqfOrLevel,
                    completionYear = it.completionYear,
                    isCompleted = it.isCompleted
                )
            },
            employmentHistory = employmentHistory.map {
                ApplicantEmploymentHistory(
                    employmentHistoryId = it.employmentHistoryId,
                    employerName = it.employerName,
                    jobTitle = it.jobTitle,
                    startDateLabel = it.startDateLabel,
                    endDateLabel = it.endDateLabel,
                    isCurrentRole = it.isCurrentRole,
                    keyDuties = it.keyDuties
                )
            },
            skills = skills.map {
                ApplicantSkill(
                    skillId = it.skillId,
                    skillName = it.skillName,
                    proficiencyLevel = it.proficiencyLevel,
                    yearsExperience = it.yearsExperience
                )
            },
            documents = documents.sortedByDescending { it.uploadedAtEpochMillis }.map {
                RecruitmentDocument(
                    documentId = it.documentId,
                    applicationId = it.applicationId,
                    uploadedByUserId = it.uploadedByUserId,
                    documentType = RecruitmentDocumentType.fromCode(it.documentType),
                    fileName = it.fileName,
                    relativeStoragePath = it.relativeStoragePath,
                    mimeType = it.mimeType,
                    fileSizeBytes = it.fileSizeBytes,
                    notes = it.notes,
                    uploadedAtEpochMillis = it.uploadedAtEpochMillis
                )
            },
            shortlistings = if (isHrView) {
                shortlistings.sortedByDescending { it.reviewedAtEpochMillis }.map {
                    ShortlistingRecord(
                        shortlistingId = it.shortlistingId,
                        applicationId = it.applicationId,
                        reviewedByUserId = it.reviewedByUserId,
                        decision = ShortlistDecision.fromCode(it.shortlistDecision),
                        screeningScore = it.screeningScore,
                        internalRationale = it.internalRationale,
                        reviewedAtEpochMillis = it.reviewedAtEpochMillis
                    )
                }
            } else {
                emptyList()
            },
            interviews = interviews.sortedByDescending { it.interviewRound }
                .map { it.toDomain(includeInternalNotes = isHrView) },
            evaluations = if (isHrView) {
                evaluations.sortedByDescending { it.evaluatedAtEpochMillis }.map {
                    InterviewEvaluationRecord(
                        evaluationId = it.evaluationId,
                        interviewId = it.interviewId,
                        applicationId = it.applicationId,
                        evaluatorUserId = it.evaluatorUserId,
                        technicalScore = it.technicalScore,
                        communicationScore = it.communicationScore,
                        overallScore = it.overallScore,
                        recommendation = HiringRecommendation.fromCode(it.recommendation),
                        evaluationNotes = it.evaluationNotes,
                        recordedDecision = it.recordedDecision?.let { code ->
                            JobApplicationStatus.fromCode(code)
                        },
                        evaluatedAtEpochMillis = it.evaluatedAtEpochMillis
                    )
                }
            } else {
                emptyList()
            },
            statusHistory = statusHistory
                .filter { isHrView || it.isApplicantVisible }
                .sortedByDescending { it.changedAtEpochMillis }
                .map {
                    RecruitmentStatusHistoryItem(
                        historyId = it.historyId,
                        applicationId = it.applicationId,
                        previousStatus = it.previousStatus?.let { prev ->
                            JobApplicationStatus.fromCode(prev)
                        },
                        newStatus = JobApplicationStatus.fromCode(it.newStatus),
                        changedByUserId = it.changedByUserId,
                        changeReason = it.changeReason,
                        isApplicantVisible = it.isApplicantVisible,
                        changedAtEpochMillis = it.changedAtEpochMillis
                    )
                }
        )
    }
}
