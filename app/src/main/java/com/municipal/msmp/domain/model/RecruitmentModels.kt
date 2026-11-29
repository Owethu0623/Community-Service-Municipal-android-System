package com.municipal.msmp.domain.model

import java.math.BigDecimal
import java.text.NumberFormat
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

enum class InterviewCandidateResponseStatus(val code: String, val displayName: String) {
    PENDING("PENDING", "Awaiting Candidate Response"),
    CONFIRMED("CONFIRMED", "Attendance Confirmed"),
    DECLINED("DECLINED", "Declined"),
    RESCHEDULE_REQUESTED("RESCHEDULE_REQUESTED", "Reschedule Requested");

    companion object {
        fun fromCode(code: String?): InterviewCandidateResponseStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING
    }
}

enum class AppointmentOfferStatus(val code: String, val displayName: String) {
    NONE("NONE", "No Offer Issued"),
    OFFER_EXTENDED("OFFER_EXTENDED", "Formal Offer Extended"),
    OFFER_ACCEPTED("OFFER_ACCEPTED", "Offer Accepted"),
    OFFER_DECLINED("OFFER_DECLINED", "Offer Declined");

    companion object {
        fun fromCode(code: String?): AppointmentOfferStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NONE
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

data class CandidateLicence(
    val licenceId: Long = 0L,
    val licenceName: String,
    val licenceCode: String = "",
    val issuingAuthority: String,
    val licenceNumber: String? = null,
    val issuedDateEpochDay: Long? = null,
    val expiryDateEpochDay: Long? = null,
    val isActive: Boolean = true
)

data class CandidateProfile(
    val candidateProfileId: Long = 0L,
    val userId: Long,
    val fullName: String,
    val firstName: String,
    val lastName: String,
    val email: String,
    val phoneNumber: String,
    val nationalIdNumber: String? = null,
    val residentialAddress: String = "",
    val preferredCityOrWard: String = "",
    val professionalSummary: String = "",
    val highestQualificationSummary: String = "",
    val yearsExperienceTotal: Int = 0,
    val isProfileComplete: Boolean = false,
    val updatedAtEpochMillis: Long = 0L,
    val qualifications: List<ApplicantQualification> = emptyList(),
    val employmentHistory: List<ApplicantEmploymentHistory> = emptyList(),
    val skills: List<ApplicantSkill> = emptyList(),
    val licences: List<CandidateLicence> = emptyList()
)

data class SaveCandidateProfileInput(
    val firstName: String,
    val lastName: String,
    val phoneNumber: String,
    val nationalIdNumber: String?,
    val residentialAddress: String,
    val preferredCityOrWard: String,
    val professionalSummary: String,
    val highestQualificationSummary: String,
    val yearsExperienceTotal: Int,
    val qualifications: List<ApplicantQualification>,
    val employmentHistory: List<ApplicantEmploymentHistory>,
    val skills: List<ApplicantSkill>,
    val licences: List<CandidateLicence>
)

data class VacancyEligibilityCheckItem(
    val label: String,
    val passed: Boolean,
    val detail: String
)

data class VacancyEligibilityResult(
    val isEligibleToApply: Boolean,
    val summaryMessage: String,
    val checks: List<VacancyEligibilityCheckItem>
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
    val candidateResponseStatus: InterviewCandidateResponseStatus = InterviewCandidateResponseStatus.PENDING,
    val candidateResponseNotes: String? = null,
    val candidateRespondedAtEpochMillis: Long? = null,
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
    val correctionRequested: Boolean = false,
    val correctionRequestReason: String? = null,
    val offerStatus: AppointmentOfferStatus = AppointmentOfferStatus.NONE,
    val offerSalaryCents: Long? = null,
    val offerStartDateEpochDay: Long? = null,
    val offerNotes: String? = null,
    val offerIssuedAtEpochMillis: Long? = null,
    val offerRespondedAtEpochMillis: Long? = null,
    val convertedEmployeeProfileId: Long? = null,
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

data class ExtendAppointmentOfferInput(
    val applicationId: Long,
    val offerSalaryCents: Long?,
    val offerStartDateEpochDay: Long?,
    val offerNotes: String
)

data class ConvertCandidateToEmployeeInput(
    val applicationId: Long,
    val employeeNumber: String,
    val departmentId: Long,
    val jobTitle: String,
    val employmentType: EmploymentType,
    val workLocation: String,
    val startDateEpochDay: Long,
    val supervisorEmployeeId: Long? = null,
    val notes: String = ""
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
        val bd = BigDecimal.valueOf(cents, 2)
        val fmt = NumberFormat.getNumberInstance(Locale("en", "ZA")).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return "R ${fmt.format(bd)} / yr"
    }
    return when {
        minCents != null && maxCents != null -> "${formatRands(minCents)} – ${formatRands(maxCents)}"
        minCents != null -> "From ${formatRands(minCents)}"
        maxCents != null -> "Up to ${formatRands(maxCents)}"
        else -> "Remuneration band to be confirmed"
    }
}

fun parseRandsAmountToCents(raw: String): Long? {
    val clean = raw.trim().replace(",", "").replace(" ", "")
    if (clean.isEmpty()) return null
    val bd = clean.toBigDecimalOrNull() ?: return null
    if (bd.scale() > 2) return null
    return runCatching {
        bd.movePointRight(2).longValueExact()
    }.getOrNull()
}

fun formatCentsAsPlainRandsInput(cents: Long?): String {
    if (cents == null) return ""
    val bd = BigDecimal.valueOf(cents, 2)
    return if (cents % 100L == 0L) bd.toBigInteger().toString() else bd.toPlainString()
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

fun evaluateVacancyEligibility(
    vacancy: JobVacancy,
    user: AuthenticatedUser?,
    profile: CandidateProfile?,
    existingApplicationsForVacancy: List<JobApplicationDetail>,
    todayEpochDay: Long = LocalDate.now().toEpochDay()
): VacancyEligibilityResult {
    val checks = mutableListOf<VacancyEligibilityCheckItem>()
    val accountOk = user != null &&
        user.accountStatus == AccountStatus.ACTIVE &&
        MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")
    checks += VacancyEligibilityCheckItem(
        label = "Active municipal applicant account",
        passed = accountOk,
        detail = if (accountOk) "Signed in as ${user!!.fullName} (${user.primaryRole.displayName})."
        else "An active Candidate or Citizen account is required to apply."
    )

    val openOk = vacancy.isOpenForApplications(todayEpochDay)
    checks += VacancyEligibilityCheckItem(
        label = "Vacancy open & within closing date",
        passed = openOk,
        detail = if (openOk) "Vacancy ${vacancy.vacancyReference} is open for submissions."
        else "Status is ${vacancy.status.displayName}; window ${LocalDate.ofEpochDay(vacancy.openingDateEpochDay)} to ${LocalDate.ofEpochDay(vacancy.closingDateEpochDay)}."
    )

    val blockingExisting = existingApplicationsForVacancy.firstOrNull { app ->
        app.status != JobApplicationStatus.DRAFT &&
            app.status != JobApplicationStatus.WITHDRAWN &&
            !app.allowResubmission &&
            !app.correctionRequested
    }
    val noDuplicateOk = blockingExisting == null
    checks += VacancyEligibilityCheckItem(
        label = "No blocking duplicate application",
        passed = noDuplicateOk,
        detail = if (noDuplicateOk) "Eligible to submit or continue draft."
        else "Active application ${blockingExisting!!.applicationReference} (${blockingExisting.status.displayName}) already exists."
    )

    val contactOk = (profile?.phoneNumber?.isNotBlank() == true || user?.phoneNumber?.isNotBlank() == true) &&
        (profile?.residentialAddress?.trim()?.length ?: 0) >= 5
    checks += VacancyEligibilityCheckItem(
        label = "Candidate contact & residential address",
        passed = contactOk,
        detail = if (contactOk) "Saved contact details and residential address ready to pre-fill."
        else "Complete phone number and residential address in your Candidate Profile or application form."
    )

    val reqLower = (vacancy.requiredQualifications + " " + vacancy.description).lowercase(Locale.US)
    val mentionsLicence = reqLower.contains("licence") || reqLower.contains("license")
    val hasLicence = (profile?.licences?.any {
        it.isActive && (it.expiryDateEpochDay == null || it.expiryDateEpochDay >= todayEpochDay)
    } == true)
    if (mentionsLicence) {
        checks += VacancyEligibilityCheckItem(
            label = "Required licence noted in vacancy",
            passed = hasLicence,
            detail = if (hasLicence) "${profile!!.licences.count { it.isActive && (it.expiryDateEpochDay == null || it.expiryDateEpochDay >= todayEpochDay) }} active licence(s) recorded on your profile."
            else "Vacancy mentions a licence requirement — verify you record a valid, unexpired licence on your Candidate Profile."
        )
    }

    val eligible = accountOk && openOk && noDuplicateOk
    val summary = when {
        !accountOk -> "Sign in with an active Candidate or Citizen account to apply."
        !openOk -> "Applications are currently closed for ${vacancy.vacancyReference}."
        !noDuplicateOk -> "An active application (${blockingExisting!!.applicationReference}) already exists for this post."
        !contactOk -> "Eligible to apply — complete your Candidate Profile or fill address details in the form."
        mentionsLicence && !hasLicence -> "Eligible to start — review licence requirement noted on the vacancy."
        else -> "Eligible to apply — Candidate Profile details are ready to pre-fill."
    }
    return VacancyEligibilityResult(
        isEligibleToApply = eligible,
        summaryMessage = summary,
        checks = checks
    )
}
