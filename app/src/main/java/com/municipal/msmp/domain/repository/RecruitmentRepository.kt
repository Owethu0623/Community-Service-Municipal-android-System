package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.CandidateProfile
import com.municipal.msmp.domain.model.ConvertCandidateToEmployeeInput
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.ExtendAppointmentOfferInput
import com.municipal.msmp.domain.model.HrDashboardSummary
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.InterviewRecord
import com.municipal.msmp.domain.model.JobApplicationDetail
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.SaveCandidateProfileInput
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
import kotlinx.coroutines.flow.Flow

interface RecruitmentRepository {

    fun observeDepartments(): Flow<List<DepartmentSummary>>

    // Public / Applicant vacancy directory (PUBLISHED only, undisclosed salary redacted)
    fun observePublishedVacancies(): Flow<List<JobVacancy>>

    fun observePublicVacancyById(vacancyId: Long): Flow<JobVacancy?>

    // HR Officer vacancy directory (all statuses, full salary visibility)
    fun observeAllVacanciesForHr(hrUserId: Long): Flow<List<JobVacancy>>

    fun observeHrVacancyById(vacancyId: Long, hrUserId: Long): Flow<JobVacancy?>

    // Candidate Profile & Applicant portal (strictly scoped by userId; private HR notes/evaluations stripped)
    fun observeCandidateProfile(userId: Long): Flow<CandidateProfile?>

    suspend fun saveCandidateProfile(
        userId: Long,
        input: SaveCandidateProfileInput
    ): RecruitmentActionResult

    fun observeApplicantApplications(applicantUserId: Long): Flow<List<JobApplicationDetail>>

    fun observeApplicantApplicationDetail(
        applicationId: Long,
        applicantUserId: Long
    ): Flow<JobApplicationDetail?>

    suspend fun submitOrSaveApplication(
        applicantUserId: Long,
        input: SubmitJobApplicationInput
    ): JobApplicationSubmissionResult

    suspend fun uploadDocumentForApplicant(
        applicationId: Long,
        applicantUserId: Long,
        document: StagedRecruitmentDocumentDraft
    ): RecruitmentActionResult

    suspend fun deleteDraftDocument(
        documentId: Long,
        applicantUserId: Long
    ): RecruitmentActionResult

    suspend fun withdrawApplication(
        applicationId: Long,
        applicantUserId: Long,
        reason: String
    ): RecruitmentActionResult

    suspend fun respondToInterviewInvitation(
        interviewId: Long,
        applicantUserId: Long,
        responseStatus: InterviewCandidateResponseStatus,
        notes: String?
    ): RecruitmentActionResult

    suspend fun respondToAppointmentOffer(
        applicationId: Long,
        applicantUserId: Long,
        accept: Boolean,
        notes: String?
    ): RecruitmentActionResult

    // HR Officer workspace (role-enforced inside repository business logic)
    fun observeHrDashboardSummary(hrUserId: Long): Flow<HrDashboardSummary>

    fun observeAllApplicationsForHr(hrUserId: Long): Flow<List<JobApplicationDetail>>

    fun observeHrApplicationDetail(
        applicationId: Long,
        hrUserId: Long
    ): Flow<JobApplicationDetail?>

    fun observeAllInterviewsForHr(hrUserId: Long): Flow<List<InterviewRecord>>

    suspend fun upsertVacancy(
        hrUserId: Long,
        input: UpsertJobVacancyInput
    ): VacancyActionResult

    suspend fun transitionVacancyStatus(
        hrUserId: Long,
        vacancyId: Long,
        targetStatus: VacancyStatus
    ): VacancyActionResult

    suspend fun markApplicationUnderReview(
        hrUserId: Long,
        applicationId: Long,
        internalHrNotes: String?,
        applicantFeedback: String?
    ): RecruitmentActionResult

    suspend fun updateInternalHrNotes(
        hrUserId: Long,
        applicationId: Long,
        internalHrNotes: String
    ): RecruitmentActionResult

    suspend fun setResubmissionAllowed(
        hrUserId: Long,
        applicationId: Long,
        allowResubmission: Boolean,
        reason: String
    ): RecruitmentActionResult

    suspend fun recordShortlistingDecision(
        hrUserId: Long,
        input: ShortlistDecisionInput
    ): RecruitmentActionResult

    suspend fun scheduleInterview(
        hrUserId: Long,
        input: ScheduleInterviewInput
    ): RecruitmentActionResult

    suspend fun recordInterviewEvaluationAndOutcome(
        hrUserId: Long,
        input: RecordInterviewEvaluationInput
    ): RecruitmentActionResult

    suspend fun requestApplicationCorrection(
        hrUserId: Long,
        applicationId: Long,
        reason: String
    ): RecruitmentActionResult

    suspend fun extendAppointmentOffer(
        hrUserId: Long,
        input: ExtendAppointmentOfferInput
    ): RecruitmentActionResult

    suspend fun convertSelectedCandidateToEmployee(
        hrUserId: Long,
        input: ConvertCandidateToEmployeeInput
    ): RecruitmentActionResult
}
