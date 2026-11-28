package com.municipal.msmp.domain.model

import java.time.LocalDate
import java.util.Locale

enum class VacancyStatus(
    val code: String,
    val displayName: String,
    val description: String
) {
    DRAFT("DRAFT", "Draft", "Prepared by HR and not yet visible to applicants."),
    PUBLISHED("PUBLISHED", "Published", "Open to registered applicants within the active dates."),
    CLOSED("CLOSED", "Closed", "Closed to new applications while reviews continue."),
    ARCHIVED("ARCHIVED", "Archived", "Completed and archived in municipal HR records.");

    companion object {
        fun fromCode(code: String): VacancyStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DRAFT
    }
}

enum class EmploymentType(val code: String, val displayName: String) {
    FULL_TIME("FULL_TIME", "Full-Time Permanent"),
    PART_TIME("PART_TIME", "Part-Time"),
    CONTRACT("CONTRACT", "Fixed-Term Contract"),
    INTERNSHIP("INTERNSHIP", "Internship"),
    TEMPORARY("TEMPORARY", "Temporary");

    companion object {
        fun fromCode(code: String): EmploymentType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: FULL_TIME
    }
}

enum class JobApplicationStatus(
    val code: String,
    val displayName: String,
    val description: String,
    val isTerminal: Boolean,
    val allowsWithdrawal: Boolean,
    val allowsApplicantDocumentUpload: Boolean
) {
    DRAFT(
        code = "DRAFT",
        displayName = "Draft",
        description = "Saved locally on this device and not yet submitted to HR.",
        isTerminal = false,
        allowsWithdrawal = false,
        allowsApplicantDocumentUpload = true
    ),
    SUBMITTED(
        code = "SUBMITTED",
        displayName = "Submitted",
        description = "Application submitted and awaiting initial HR screening.",
        isTerminal = false,
        allowsWithdrawal = true,
        allowsApplicantDocumentUpload = true
    ),
    UNDER_REVIEW(
        code = "UNDER_REVIEW",
        displayName = "Under Review",
        description = "Human Resources is reviewing your qualifications and supporting documents.",
        isTerminal = false,
        allowsWithdrawal = true,
        allowsApplicantDocumentUpload = true
    ),
    SHORTLISTED(
        code = "SHORTLISTED",
        displayName = "Shortlisted",
        description = "You have been shortlisted for interview consideration.",
        isTerminal = false,
        allowsWithdrawal = true,
        allowsApplicantDocumentUpload = false
    ),
    INTERVIEW_SCHEDULED(
        code = "INTERVIEW_SCHEDULED",
        displayName = "Interview Scheduled",
        description = "An interview has been scheduled. Review the date, venue, and instructions below.",
        isTerminal = false,
        allowsWithdrawal = true,
        allowsApplicantDocumentUpload = false
    ),
    INTERVIEWED(
        code = "INTERVIEWED",
        displayName = "Interviewed",
        description = "Interview completed and panel outcome is being finalized.",
        isTerminal = false,
        allowsWithdrawal = false,
        allowsApplicantDocumentUpload = false
    ),
    SELECTED(
        code = "SELECTED",
        displayName = "Selected",
        description = "Recommended and selected for municipal appointment.",
        isTerminal = true,
        allowsWithdrawal = false,
        allowsApplicantDocumentUpload = false
    ),
    UNSUCCESSFUL(
        code = "UNSUCCESSFUL",
        displayName = "Unsuccessful",
        description = "Application was not successful for this recruitment round.",
        isTerminal = true,
        allowsWithdrawal = false,
        allowsApplicantDocumentUpload = false
    ),
    WITHDRAWN(
        code = "WITHDRAWN",
        displayName = "Withdrawn",
        description = "Application withdrawn by applicant.",
        isTerminal = true,
        allowsWithdrawal = false,
        allowsApplicantDocumentUpload = false
    );

    companion object {
        fun fromCode(code: String): JobApplicationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class RecruitmentDocumentType(val code: String, val displayName: String) {
    CV("CV", "Curriculum Vitae (CV)"),
    MOTIVATION_LETTER("MOTIVATION_LETTER", "Motivation Letter"),
    QUALIFICATION_CERTIFICATE("QUALIFICATION_CERTIFICATE", "Qualification Certificate"),
    ID_DOCUMENT("ID_DOCUMENT", "Certified ID Copy"),
    SUPPORTING_DOCUMENT("SUPPORTING_DOCUMENT", "Supporting Document");

    companion object {
        fun fromCode(code: String): RecruitmentDocumentType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUPPORTING_DOCUMENT
    }
}

enum class ShortlistDecision(val code: String, val displayName: String) {
    SHORTLISTED("SHORTLISTED", "Shortlist Candidate"),
    HOLD_FOR_REVIEW("HOLD_FOR_REVIEW", "Hold for Further Review"),
    NOT_SHORTLISTED("NOT_SHORTLISTED", "Not Shortlisted (Unsuccessful)");

    companion object {
        fun fromCode(code: String): ShortlistDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HOLD_FOR_REVIEW
    }
}

enum class InterviewMode(val code: String, val displayName: String) {
    IN_PERSON("IN_PERSON", "In-Person Municipal Office"),
    PANEL_BOARDROOM("PANEL_BOARDROOM", "Municipal Panel Boardroom"),
    VIDEO_CALL("VIDEO_CALL", "Online Video Panel");

    companion object {
        fun fromCode(code: String): InterviewMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PANEL_BOARDROOM
    }
}

enum class InterviewStatus(val code: String, val displayName: String) {
    SCHEDULED("SCHEDULED", "Scheduled"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled"),
    NO_SHOW("NO_SHOW", "No Show");

    companion object {
        fun fromCode(code: String): InterviewStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SCHEDULED
    }
}

enum class HiringRecommendation(val code: String, val displayName: String) {
    RECOMMEND_APPOINTMENT("RECOMMEND_APPOINTMENT", "Recommend for Appointment"),
    RESERVE_LIST("RESERVE_LIST", "Place on Reserve List"),
    DO_NOT_APPOINT("DO_NOT_APPOINT", "Do Not Appoint");

    companion object {
        fun fromCode(code: String): HiringRecommendation =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RESERVE_LIST
    }
}

data class DepartmentSummary(
    val departmentId: Long,
    val departmentCode: String,
    val name: String,
    val description: String
)

data class JobVacancy(
    val vacancyId: Long,
    val vacancyReference: String,
    val title: String,
    val departmentId: Long,
    val departmentName: String,
    val description: String,
    val responsibilities: String,
    val requiredQualifications: String,
    val experienceRequirements: String,
    val employmentType: EmploymentType,
    val salaryMinCents: Long?,
    val salaryMaxCents: Long?,
    val isSalaryDisclosed: Boolean,
    val openingDateEpochDay: Long,
    val closingDateEpochDay: Long,
    val requiredDocumentsSummary: String,
    val status: VacancyStatus,
    val isDemonstrationData: Boolean,
    val createdByUserId: Long?,
    val publishedAtEpochMillis: Long?,
    val closedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
) {
    fun isOpenForApplications(todayEpochDay: Long = LocalDate.now().toEpochDay()): Boolean =
        isVacancyAcceptingApplications(
            status = status,
            openingDateEpochDay = openingDateEpochDay,
            closingDateEpochDay = closingDateEpochDay,
            todayEpochDay = todayEpochDay
        )

    fun salaryDisplayLabel(includeUndisclosedForHr: Boolean = false): String {
        if (!isSalaryDisclosed && !includeUndisclosedForHr) {
            return "Salary disclosed to shortlisted / authorised HR"
        }
        return formatSalaryRangeCents(salaryMinCents, salaryMaxCents)
    }
}

data class ApplicantQualification(
    val qualificationId: Long = 0L,
    val qualificationTitle: String,
    val institutionName: String,
    val nqfOrLevel: String,
    val completionYear: String,
    val isCompleted: Boolean = true
)

data class ApplicantEmploymentHistory(
    val employmentHistoryId: Long = 0L,
    val employerName: String,
    val jobTitle: String,
    val startDateLabel: String,
    val endDateLabel: String,
    val isCurrentRole: Boolean = false,
    val keyDuties: String
)

data class ApplicantSkill(
    val skillId: Long = 0L,
    val skillName: String,
    val proficiencyLevel: String = "INTERMEDIATE",
    val yearsExperience: Int = 0
)

data class StagedRecruitmentDocumentDraft(
    val documentType: RecruitmentDocumentType,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String? = null
)

data class RecruitmentDocument(
    val documentId: Long,
    val applicationId: Long,
    val uploadedByUserId: Long,
    val documentType: RecruitmentDocumentType,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String?,
    val uploadedAtEpochMillis: Long
)

data class ShortlistingRecord(
    val shortlistingId: Long,
    val applicationId: Long,
    val reviewedByUserId: Long,
    val decision: ShortlistDecision,
    val screeningScore: Int?,
    val internalRationale: String,
    val reviewedAtEpochMillis: Long
)

data class InterviewRecord(
    val interviewId: Long,
    val applicationId: Long,
    val scheduledByUserId: Long,
    val interviewRound: Int,
    val interviewDateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val mode: InterviewMode,
    val locationOrLink: String,
    val panelMembersSummary: String,
    val status: InterviewStatus,
    val applicantInstructions: String?,
    val internalPrepNotes: String?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class InterviewEvaluationRecord(
    val evaluationId: Long,
    val interviewId: Long,
    val applicationId: Long,
    val evaluatorUserId: Long,
    val technicalScore: Int,
    val communicationScore: Int,
    val overallScore: Int,
    val recommendation: HiringRecommendation,
    val evaluationNotes: String,
    val recordedDecision: JobApplicationStatus?,
    val evaluatedAtEpochMillis: Long
)

data class RecruitmentStatusHistoryItem(
    val historyId: Long,
    val applicationId: Long,
    val previousStatus: JobApplicationStatus?,
    val newStatus: JobApplicationStatus,
    val changedByUserId: Long,
    val changeReason: String,
    val isApplicantVisible: Boolean,
    val changedAtEpochMillis: Long
)

data class JobApplicationDetail(
    val applicationId: Long,
    val applicationReference: String,
    val vacancyId: Long,
    val vacancyReference: String,
    val vacancyTitle: String,
    val departmentName: String,
    val applicantUserId: Long,
    val applicantFullName: String,
    val emailAddress: String,
    val phoneNumber: String,
    val nationalIdNumber: String?,
    val residentialAddress: String,
    val motivationSummary: String,
    val status: JobApplicationStatus,
    val allowResubmission: Boolean,
    val internalHrNotes: String?,
    val applicantFeedback: String?,
    val submittedAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val vacancy: JobVacancy?,
    val qualifications: List<ApplicantQualification>,
    val employmentHistory: List<ApplicantEmploymentHistory>,
    val skills: List<ApplicantSkill>,
    val documents: List<RecruitmentDocument>,
    val shortlistings: List<ShortlistingRecord>,
    val interviews: List<InterviewRecord>,
    val evaluations: List<InterviewEvaluationRecord>,
    val statusHistory: List<RecruitmentStatusHistoryItem>
)

data class HrDashboardSummary(
    val publishedVacanciesCount: Int = 0,
    val draftVacanciesCount: Int = 0,
    val closedVacanciesCount: Int = 0,
    val totalApplicationsCount: Int = 0,
    val pendingReviewCount: Int = 0,
    val shortlistedCount: Int = 0,
    val scheduledInterviewsCount: Int = 0,
    val selectedCount: Int = 0
)

data class UpsertJobVacancyInput(
    val vacancyId: Long? = null,
    val title: String,
    val departmentId: Long,
    val description: String,
    val responsibilities: String,
    val requiredQualifications: String,
    val experienceRequirements: String,
    val employmentType: EmploymentType,
    val salaryMinCents: Long?,
    val salaryMaxCents: Long?,
    val isSalaryDisclosed: Boolean,
    val openingDateEpochDay: Long,
    val closingDateEpochDay: Long,
    val requiredDocumentsSummary: String,
    val publishImmediately: Boolean = false
)

data class SubmitJobApplicationInput(
    val draftApplicationId: Long? = null,
    val vacancyId: Long,
    val applicantFullName: String,
    val emailAddress: String,
    val phoneNumber: String,
    val nationalIdNumber: String?,
    val residentialAddress: String,
    val motivationSummary: String,
    val qualifications: List<ApplicantQualification>,
    val employmentHistory: List<ApplicantEmploymentHistory>,
    val skills: List<ApplicantSkill>,
    val stagedDocuments: List<StagedRecruitmentDocumentDraft>,
    val saveAsDraft: Boolean = false
)

data class ShortlistDecisionInput(
    val applicationId: Long,
    val decision: ShortlistDecision,
    val screeningScore: Int?,
    val internalRationale: String,
    val applicantFeedback: String? = null
)

data class ScheduleInterviewInput(
    val applicationId: Long,
    val interviewDateEpochDay: Long,
    val startTimeMinutes: Int,
    val endTimeMinutes: Int,
    val mode: InterviewMode,
    val locationOrLink: String,
    val panelMembersSummary: String,
    val applicantInstructions: String? = null,
    val internalPrepNotes: String? = null
)

data class RecordInterviewEvaluationInput(
    val interviewId: Long,
    val applicationId: Long,
    val technicalScore: Int,
    val communicationScore: Int,
    val overallScore: Int,
    val recommendation: HiringRecommendation,
    val evaluationNotes: String,
    val finalOutcomeStatus: JobApplicationStatus,
    val applicantFeedback: String? = null
)

sealed class VacancyActionResult {
    data class Success(val vacancy: JobVacancy) : VacancyActionResult()
    data class ValidationError(val message: String) : VacancyActionResult()
    data class AccessDenied(val message: String) : VacancyActionResult()
}

sealed class JobApplicationSubmissionResult {
    data class Success(val application: JobApplicationDetail) : JobApplicationSubmissionResult()
    data class ValidationError(val message: String) : JobApplicationSubmissionResult()
    data class DuplicateApplication(
        val existingReference: String,
        val message: String
    ) : JobApplicationSubmissionResult()
    data class AccessDenied(val message: String) : JobApplicationSubmissionResult()
}

sealed class RecruitmentActionResult {
    data class Success(val message: String) : RecruitmentActionResult()
    data class ValidationError(val message: String) : RecruitmentActionResult()
    data class AccessDenied(val message: String) : RecruitmentActionResult()
}

fun formatVacancyReference(year: Int, sequence: Long): String =
    String.format(Locale.US, "VAC-%04d-%05d", year, sequence)

fun formatApplicationReference(year: Int, sequence: Long): String =
    String.format(Locale.US, "APP-%04d-%05d", year, sequence)

fun formatSalaryRangeCents(minCents: Long?, maxCents: Long?): String {
    fun formatRands(cents: Long): String {
        val rands = cents / 100.0
        return String.format(Locale.US, "R %,.0f / yr", rands)
    }
    return when {
        minCents != null && maxCents != null -> "${formatRands(minCents)} – ${formatRands(maxCents)}"
        minCents != null -> "From ${formatRands(minCents)}"
        maxCents != null -> "Up to ${formatRands(maxCents)}"
        else -> "Remuneration band to be confirmed"
    }
}

fun isVacancyAcceptingApplications(
    status: VacancyStatus,
    openingDateEpochDay: Long,
    closingDateEpochDay: Long,
    todayEpochDay: Long = LocalDate.now().toEpochDay()
): Boolean {
    if (status != VacancyStatus.PUBLISHED) return false
    return todayEpochDay in openingDateEpochDay..closingDateEpochDay
}
