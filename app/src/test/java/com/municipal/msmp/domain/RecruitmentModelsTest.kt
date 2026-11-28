package com.municipal.msmp.domain

import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.formatApplicationReference
import com.municipal.msmp.domain.model.formatSalaryRangeCents
import com.municipal.msmp.domain.model.formatVacancyReference
import com.municipal.msmp.domain.model.isVacancyAcceptingApplications
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecruitmentModelsTest {

    @Test
    fun referenceFormatters_followMunicipalHrStandards() {
        assertEquals("VAC-2026-00001", formatVacancyReference(2026, 1L))
        assertEquals("VAC-2026-00123", formatVacancyReference(2026, 123L))
        assertEquals("APP-2026-00007", formatApplicationReference(2026, 7L))
        assertEquals("APP-2026-04200", formatApplicationReference(2026, 4200L))
    }

    @Test
    fun vacancyAcceptingApplications_checksPublishedStatusAndInclusiveDateWindow() {
        assertTrue(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, 100L, 120L, 100L))
        assertTrue(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, 100L, 120L, 110L))
        assertTrue(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, 100L, 120L, 120L))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, 100L, 120L, 99L))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.PUBLISHED, 100L, 120L, 121L))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.DRAFT, 100L, 120L, 110L))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.CLOSED, 100L, 120L, 110L))
        assertFalse(isVacancyAcceptingApplications(VacancyStatus.ARCHIVED, 100L, 120L, 110L))
    }

    @Test
    fun salaryDisplay_masksUndisclosedSalaryForPublicView() {
        val vacancy = JobVacancy(
            vacancyId = 1L,
            vacancyReference = "VAC-2026-00001",
            title = "Water Engineer",
            departmentId = 1L,
            departmentName = "Water & Sanitation",
            description = "Manage municipal reticulation.",
            responsibilities = "Oversee network repairs.",
            requiredQualifications = "BSc Civil Engineering",
            experienceRequirements = "5 years",
            employmentType = EmploymentType.FULL_TIME,
            salaryMinCents = 40_000_000L,
            salaryMaxCents = 50_000_000L,
            isSalaryDisclosed = false,
            openingDateEpochDay = 100L,
            closingDateEpochDay = 120L,
            requiredDocumentsSummary = "CV, ID",
            status = VacancyStatus.PUBLISHED,
            isDemonstrationData = true,
            createdByUserId = null,
            publishedAtEpochMillis = 1000L,
            closedAtEpochMillis = null,
            createdAtEpochMillis = 1000L,
            updatedAtEpochMillis = 1000L
        )
        assertEquals(
            "Salary disclosed to shortlisted / authorised HR",
            vacancy.salaryDisplayLabel(includeUndisclosedForHr = false)
        )
        assertTrue(
            vacancy.salaryDisplayLabel(includeUndisclosedForHr = true).contains("400,000")
        )
        assertEquals("Remuneration band to be confirmed", formatSalaryRangeCents(null, null))
    }

    @Test
    fun validationUtils_enforcesVacancyAndApplicationRules() {
        assertNotNull(ValidationUtils.validateVacancyTitle("HR"))
        assertNull(ValidationUtils.validateVacancyTitle("Senior Municipal Civil Engineer"))

        assertNotNull(ValidationUtils.validateVacancyDescription("Too short"))
        assertNull(ValidationUtils.validateVacancyDescription("Oversee municipal bulk water and sanitation capital projects."))

        assertNotNull(ValidationUtils.validateVacancyDates(200L, 190L))
        assertNull(ValidationUtils.validateVacancyDates(200L, 220L))

        assertNotNull(ValidationUtils.validateSalaryRange(500_000L, 400_000L))
        assertNotNull(ValidationUtils.validateSalaryRange(-1L, 100_000L))
        assertNull(ValidationUtils.validateSalaryRange(200_000L, 350_000L))

        assertNotNull(ValidationUtils.validateMotivationSummary("Too brief."))
        assertNull(ValidationUtils.validateMotivationSummary("I bring six years of municipal civil infrastructure supervision experience."))

        assertNotNull(ValidationUtils.validateEvaluationScore(105, "Technical"))
        assertNotNull(ValidationUtils.validateEvaluationScore(-1, "Overall"))
        assertNull(ValidationUtils.validateEvaluationScore(88, "Communication"))
    }

    @Test
    fun applicationStatusLifecycleFlags_areAccurate() {
        assertTrue(JobApplicationStatus.SUBMITTED.allowsWithdrawal)
        assertTrue(JobApplicationStatus.SHORTLISTED.allowsWithdrawal)
        assertFalse(JobApplicationStatus.SHORTLISTED.allowsApplicantDocumentUpload)
        assertTrue(JobApplicationStatus.UNDER_REVIEW.allowsApplicantDocumentUpload)
        assertTrue(JobApplicationStatus.SELECTED.isTerminal)
        assertTrue(JobApplicationStatus.UNSUCCESSFUL.isTerminal)
        assertTrue(JobApplicationStatus.WITHDRAWN.isTerminal)
    }

    @Test
    fun recruitmentDocumentMetadataValidation_acceptsValidTypesAndRejectsOversizedOrUnsupported() {
        assertTrue(AttachmentStorageManager.isValidRecruitmentDocumentMetadata("application/pdf", 2048L))
        assertTrue(AttachmentStorageManager.isValidRecruitmentDocumentMetadata("image/png", 512_000L))
        assertFalse(AttachmentStorageManager.isValidRecruitmentDocumentMetadata("application/pdf", 0L))
        assertFalse(
            AttachmentStorageManager.isValidRecruitmentDocumentMetadata(
                "application/pdf",
                AttachmentStorageManager.MAX_RECRUITMENT_DOC_SIZE_BYTES + 1L
            )
        )
        assertFalse(AttachmentStorageManager.isValidRecruitmentDocumentMetadata("application/x-msdownload", 1024L))
    }
}
