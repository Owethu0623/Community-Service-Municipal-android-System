package com.municipal.msmp.domain.model

import com.municipal.msmp.core.util.ValidationUtils
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmployeeDepartmentModelsTest {

    @Test
    fun transferActionAndCertificationEnums_parseCodesWithSafeFallbacks() {
        assertEquals(TransferActionType.PROMOTION, TransferActionType.fromCode("promotion"))
        assertEquals(TransferActionType.TRANSFER_AND_PROMOTION, TransferActionType.fromCode("TRANSFER_AND_PROMOTION"))
        assertEquals(TransferActionType.TRANSFER, TransferActionType.fromCode("UNKNOWN"))

        assertEquals(CertificationStatus.EXPIRED, CertificationStatus.fromCode("expired"))
        assertEquals(CertificationStatus.PENDING_RENEWAL, CertificationStatus.fromCode("PENDING_RENEWAL"))
        assertEquals(CertificationStatus.ACTIVE, CertificationStatus.fromCode("INVALID"))

        assertEquals(ReportingRelationshipType.ACTING, ReportingRelationshipType.fromCode("acting"))
        assertEquals(ReportingRelationshipType.MATRIX, ReportingRelationshipType.fromCode("MATRIX"))
        assertEquals(ReportingRelationshipType.DIRECT, ReportingRelationshipType.fromCode("OTHER"))

        assertEquals(SkillProficiencyLevel.CERTIFIED, SkillProficiencyLevel.fromCode("certified"))
        assertEquals(SkillProficiencyLevel.MASTER, SkillProficiencyLevel.fromCode("MASTER"))
        assertEquals(SkillProficiencyLevel.INTERMEDIATE, SkillProficiencyLevel.fromCode("UNKNOWN"))
    }

    @Test
    fun employeeEmploymentStatus_supportsBatch8Statuses() {
        assertEquals(EmployeeEmploymentStatus.SUSPENDED, EmployeeEmploymentStatus.fromCode("SUSPENDED"))
        assertEquals(EmployeeEmploymentStatus.SECONDED, EmployeeEmploymentStatus.fromCode("SECONDED"))
        assertEquals(EmployeeEmploymentStatus.TERMINATED, EmployeeEmploymentStatus.fromCode("TERMINATED"))
        assertEquals(EmployeeEmploymentStatus.ON_LEAVE, EmployeeEmploymentStatus.fromCode("ON_LEAVE"))
    }

    @Test
    fun linkableAccountEligibility_rejectsNonStaffRolesAndAllowsStaffRoles() {
        val citizenOnly = LinkableUserAccountSummary(
            userId = 1L,
            email = "citizen@msmp.org",
            fullName = "Citizen User",
            accountStatus = AccountStatus.ACTIVE,
            roles = listOf(UserRoleType.CITIZEN),
            linkedEmployeeProfileId = null,
            linkedEmployeeNumber = null
        )
        assertFalse(citizenOnly.isStaffEligibleForLinking)

        val hrOfficer = LinkableUserAccountSummary(
            userId = 2L,
            email = "hr@msmp.org",
            fullName = "HR Staff",
            accountStatus = AccountStatus.ACTIVE,
            roles = listOf(UserRoleType.HR_OFFICER),
            linkedEmployeeProfileId = null,
            linkedEmployeeNumber = null
        )
        assertTrue(hrOfficer.isStaffEligibleForLinking)
    }

    @Test
    fun batch8ValidationHelpers_enforceFormatAndLengthRules() {
        assertNull(ValidationUtils.validateDepartmentCode("ROADS_TRANSPORT"))
        assertNotNull(ValidationUtils.validateDepartmentCode("x"))
        assertNotNull(ValidationUtils.validateDepartmentCode("INVALID CODE!"))

        assertNull(ValidationUtils.validateDepartmentName("Water and Sanitation"))
        assertNotNull(ValidationUtils.validateDepartmentName("A"))

        assertNull(ValidationUtils.validateEmployeeNumber("EMP-2026-009"))
        assertNotNull(ValidationUtils.validateEmployeeNumber("1"))
        assertNotNull(ValidationUtils.validateEmployeeNumber("EMP WITH SPACES"))

        assertNull(ValidationUtils.validateJobTitle("Senior Artisan"))
        assertNotNull(ValidationUtils.validateJobTitle("X"))

        assertNull(ValidationUtils.validateTransferReason("Approved operational redeployment"))
        assertNotNull(ValidationUtils.validateTransferReason("Ok"))
    }

    @Test
    fun certificationExpiryState_classifiesValidExpiringSoonExpiredAndNoExpiry() {
        val today = LocalDate.of(2026, 6, 1).toEpochDay()
        val base = EmployeeCertificationRecord(
            certificationId = 1L,
            employeeProfileId = 10L,
            certificationName = "Wireman Licence",
            issuingAuthority = "Department of Labour",
            certificateNumber = "WL-100",
            issuedDateEpochDay = today - 365L,
            expiryDateEpochDay = null,
            status = CertificationStatus.ACTIVE,
            recordedAtEpochMillis = 1_700_000_000_000L
        )
        assertEquals(CertificationExpiryState.NO_EXPIRY, base.expiryState(today))
        assertEquals(CertificationExpiryState.VALID, base.copy(expiryDateEpochDay = today + 60L).expiryState(today))
        assertEquals(CertificationExpiryState.EXPIRING_SOON, base.copy(expiryDateEpochDay = today + 15L).expiryState(today))
        assertEquals(CertificationExpiryState.EXPIRED, base.copy(expiryDateEpochDay = today - 1L).expiryState(today))
        assertEquals(CertificationExpiryState.EXPIRED, base.copy(status = CertificationStatus.EXPIRED, expiryDateEpochDay = today + 60L).expiryState(today))
    }
}
