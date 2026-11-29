package com.municipal.msmp.domain.model

import com.municipal.msmp.core.util.ValidationUtils
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecruitmentModelsTest {

    @Test
    fun salaryParsingAndFormatting_handlesExactDecimalCentsWithoutFloatingPoint() {
        assertEquals(420_000_00L, parseRandsAmountToCents("420000"))
        assertEquals(420_000_50L, parseRandsAmountToCents("420,000.50"))
        assertEquals(125_000_05L, parseRandsAmountToCents("125 000.05"))
        assertNull(parseRandsAmountToCents(""))
        assertNull(parseRandsAmountToCents("abc"))
        assertNull(parseRandsAmountToCents("100.123"))

        assertEquals("420000", formatCentsAsPlainRandsInput(420_000_00L))
        assertEquals("420000.50", formatCentsAsPlainRandsInput(420_000_50L))
        assertEquals("", formatCentsAsPlainRandsInput(null))
    }

    @Test
    fun vacancyWindowAndEligibility_enforcesOpenWindowAndDuplicateChecks() {
        val today = LocalDate.of(2026, 6, 15).toEpochDay()
        assertTrue(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, today - 5L, today + 5L, today))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.DRAFT, today - 5L, today + 5L, today))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.CLOSED, today - 5L, today + 5L, today))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, today - 10L, today - 1L, today))

        val vacancy = JobVacancy(
            vacancyId = 1L,
            vacancyReference = "VAC-2026-00001",
            title = "Water Quality Technician",
            departmentId = 2L,
            departmentName = "Water & Sanitation",
            description = "Inspect municipal water quality and plant dosing compliance.",
            responsibilities = "Collect samples and submit lab compliance logs.",
            requiredQualifications = "National Diploma in Analytical Chemistry and valid driver licence",
            experienceRequirements = "2 years laboratory or municipal water operations",
            employmentType = EmploymentType.FULL_TIME,
            salaryMinCents = 300_000_00L,
            salaryMaxCents = 380_000_00L,
            isSalaryDisclosed = true,
            openingDateEpochDay = today - 2L,
            closingDateEpochDay = today + 10L,
            requiredDocumentsSummary = "CV, ID Copy, Qualification",
            status = VacancyStatus.PUBLISHED,
            isDemonstrationData = false,
            publishedAtEpochMillis = 1_700_000_000_000L,
            createdAtEpochMillis = 1_700_000_000_000L,
            updatedAtEpochMillis = 1_700_000_000_000L
        )
        val user = AuthenticatedUser(
            userId = 50L,
            email = "candidate@msmp.org",
            firstName = "Thandi",
            lastName = "Molefe",
            fullName = "Thandi Molefe",
            phoneNumber = "0821112222",
            nationalIdNumber = "9501015009087",
            accountStatus = AccountStatus.ACTIVE,
            roles = listOf(UserRoleType.CANDIDATE),
            primaryRole = UserRoleType.CANDIDATE,
            createdAtEpochMillis = 1_700_000_000_000L
        )

        val eligible = evaluateVacancyEligibility(vacancy, user, null, emptyList(), today)
        assertTrue(eligible.isEligibleToApply)

        val citizen = user.copy(
            userId = 51L,
            roles = listOf(UserRoleType.CITIZEN),
            primaryRole = UserRoleType.CITIZEN
        )
        assertTrue(evaluateVacancyEligibility(vacancy, citizen, null, emptyList(), today).isEligibleToApply)

        val financeUser = user.copy(
            userId = 52L,
            roles = listOf(UserRoleType.FINANCE_OFFICER),
            primaryRole = UserRoleType.FINANCE_OFFICER
        )
        assertFalse(evaluateVacancyEligibility(vacancy, financeUser, null, emptyList(), today).isEligibleToApply)

        val suspendedUser = user.copy(accountStatus = AccountStatus.SUSPENDED)
        assertFalse(evaluateVacancyEligibility(vacancy, suspendedUser, null, emptyList(), today).isEligibleToApply)

        val profileWithExpiredLicence = CandidateProfile(
            userId = user.userId,
            fullName = user.fullName,
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            phoneNumber = user.phoneNumber,
            residentialAddress = "12 Civic Road, Ward 1",
            licences = listOf(
                CandidateLicence(
                    licenceName = "Code B Licence",
                    issuingAuthority = "Department of Transport",
                    expiryDateEpochDay = today - 1L,
                    isActive = true
                )
            )
        )
        val expiredResult = evaluateVacancyEligibility(vacancy, user, profileWithExpiredLicence, emptyList(), today)
        assertTrue(expiredResult.isEligibleToApply)
        assertFalse(expiredResult.checks.first { it.label == "Required licence noted in vacancy" }.passed)

        val profileWithValidLicence = profileWithExpiredLicence.copy(
            licences = listOf(
                CandidateLicence(
                    licenceName = "Code B Licence",
                    issuingAuthority = "Department of Transport",
                    expiryDateEpochDay = today + 30L,
                    isActive = true
                )
            )
        )
        val validResult = evaluateVacancyEligibility(vacancy, user, profileWithValidLicence, emptyList(), today)
        assertTrue(validResult.isEligibleToApply)
        assertTrue(validResult.checks.first { it.label == "Required licence noted in vacancy" }.passed)

        val baseDetail = JobApplicationDetail(
            applicationId = 100L,
            applicationReference = "APP-2026-00001",
            vacancyId = vacancy.vacancyId,
            vacancyReference = vacancy.vacancyReference,
            vacancyTitle = vacancy.title,
            departmentName = vacancy.departmentName,
            applicantUserId = user.userId,
            applicantFullName = user.fullName,
            emailAddress = user.email,
            phoneNumber = user.phoneNumber,
            nationalIdNumber = user.nationalIdNumber,
            residentialAddress = "12 Civic Road",
            motivationSummary = "Experienced technician",
            status = JobApplicationStatus.DRAFT,
            allowResubmission = false,
            internalHrNotes = null,
            applicantFeedback = null,
            submittedAtEpochMillis = null,
            createdAtEpochMillis = 1_700_000_000_000L,
            updatedAtEpochMillis = 1_700_000_000_000L,
            vacancy = vacancy,
            qualifications = emptyList(),
            employmentHistory = emptyList(),
            skills = emptyList(),
            documents = emptyList(),
            shortlistings = emptyList(),
            interviews = emptyList(),
            evaluations = emptyList(),
            statusHistory = emptyList()
        )
        assertTrue(evaluateVacancyEligibility(vacancy, user, profileWithValidLicence, listOf(baseDetail), today).isEligibleToApply)
        assertTrue(
            evaluateVacancyEligibility(
                vacancy,
                user,
                profileWithValidLicence,
                listOf(baseDetail.copy(status = JobApplicationStatus.WITHDRAWN)),
                today
            ).isEligibleToApply
        )
        assertFalse(
            evaluateVacancyEligibility(
                vacancy,
                user,
                profileWithValidLicence,
                listOf(baseDetail.copy(status = JobApplicationStatus.SUBMITTED)),
                today
            ).isEligibleToApply
        )
        assertTrue(
            evaluateVacancyEligibility(
                vacancy,
                user,
                profileWithValidLicence,
                listOf(baseDetail.copy(status = JobApplicationStatus.UNDER_REVIEW, correctionRequested = true, allowResubmission = true)),
                today
            ).isEligibleToApply
        )
    }

    @Test
    fun recruitmentValidationHelpers_rejectInvalidTitlesDatesSalariesAndScores() {
        assertNull(ValidationUtils.validateVacancyTitle("HR Coordinator"))
        assertNotNull(ValidationUtils.validateVacancyTitle("HR"))

        assertNull(ValidationUtils.validateVacancyDates(100L, 120L))
        assertNotNull(ValidationUtils.validateVacancyDates(120L, 100L))

        assertNull(ValidationUtils.validateSalaryRange(300_000_00L, 450_000_00L))
        assertNotNull(ValidationUtils.validateSalaryRange(-100L, 450_000_00L))
        assertNotNull(ValidationUtils.validateSalaryRange(500_000_00L, 450_000_00L))

        assertNull(ValidationUtils.validateEvaluationScore(85, "Technical"))
        assertNotNull(ValidationUtils.validateEvaluationScore(-1, "Technical"))
        assertNotNull(ValidationUtils.validateEvaluationScore(101, "Technical"))

        assertNull(ValidationUtils.validateDecisionNotes("Strong panel score", "Evaluation"))
        assertNotNull(ValidationUtils.validateDecisionNotes("Ok", "Evaluation"))

        assertTrue(JobApplicationStatus.SELECTED.isTerminal)
        assertTrue(JobApplicationStatus.UNSUCCESSFUL.isTerminal)
        assertTrue(JobApplicationStatus.WITHDRAWN.isTerminal)
        assertFalse(JobApplicationStatus.INTERVIEW_SCHEDULED.isTerminal)
    }
}
