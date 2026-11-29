package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ComplaintsAppealsModelsTest {

    private fun testUser(
        userId: Long,
        role: UserRoleType,
        accountStatus: AccountStatus = AccountStatus.ACTIVE
    ): AuthenticatedUser = AuthenticatedUser(
        userId = userId,
        email = "user$userId@msmp.local",
        firstName = "Test",
        lastName = "User$userId",
        fullName = "Test User$userId",
        phoneNumber = "082000000$userId",
        nationalIdNumber = null,
        accountStatus = accountStatus,
        roles = listOf(role),
        primaryRole = role,
        createdAtEpochMillis = 1_700_000_000_000L
    )

    @Test
    fun enums_coverAllRequiredCategoriesStatusesAndParticipationTypes() {
        assertEquals(7, ComplaintCategoryCode.entries.size)
        assertEquals(
            setOf(
                "SUBMITTED",
                "ACKNOWLEDGED",
                "UNDER_REVIEW",
                "INFORMATION_REQUIRED",
                "ESCALATED",
                "RESOLVED",
                "REJECTED",
                "CLOSED"
            ),
            ComplaintStatus.entries.map { it.code }.toSet()
        )
        assertEquals(
            setOf(
                "SUBMITTED",
                "UNDER_REVIEW",
                "ADDITIONAL_INFO_REQUESTED",
                "UPHELD",
                "DISMISSED",
                "CLOSED"
            ),
            AppealStatus.entries.map { it.code }.toSet()
        )
        assertEquals(
            setOf("CONSULTATION", "MEETING", "SURVEY", "FEEDBACK", "PROPOSAL"),
            ParticipationType.entries.map { it.code }.toSet()
        )
    }

    @Test
    fun rbacPolicy_enforcesCitizenIsolationAuditorReadOnlyAndNoSelfAppealReview() {
        val citizen1 = testUser(1L, UserRoleType.CITIZEN)
        val citizen2 = testUser(2L, UserRoleType.CITIZEN)
        val admin = testUser(3L, UserRoleType.ADMINISTRATOR)
        val compliance = testUser(4L, UserRoleType.COMPLIANCE_OFFICER)
        val auditor = testUser(5L, UserRoleType.AUDITOR)
        val suspendedAdmin = testUser(6L, UserRoleType.ADMINISTRATOR, AccountStatus.SUSPENDED)

        assertTrue(ComplaintAppealPolicy.canSubmitComplaints(citizen1))
        assertFalse(ComplaintAppealPolicy.canSubmitComplaints(suspendedAdmin))

        // Citizens cannot manage complaints or inspect internal investigations
        assertFalse(ComplaintAppealPolicy.canManageComplaints(citizen1))
        assertFalse(ComplaintAppealPolicy.canViewInternalInvestigations(citizen1))

        // Citizen ownership isolation
        assertTrue(ComplaintAppealPolicy.canViewComplaint(citizen1, citizenUserId = 1L))
        assertFalse(ComplaintAppealPolicy.canViewComplaint(citizen2, citizenUserId = 1L))
        assertTrue(ComplaintAppealPolicy.canViewComplaint(auditor, citizenUserId = 1L))

        // Auditor can inspect internal investigations & appeals, but cannot decide appeals or manage complaints
        assertTrue(ComplaintAppealPolicy.canViewInternalInvestigations(auditor))
        assertFalse(ComplaintAppealPolicy.canManageComplaints(auditor))
        assertFalse(ComplaintAppealPolicy.canDecideAppeal(auditor, appellantUserId = 1L))

        // Separation of duties: compliance officer cannot decide their own appeal
        assertFalse(ComplaintAppealPolicy.canDecideAppeal(compliance, appellantUserId = compliance.userId))
        assertTrue(ComplaintAppealPolicy.canDecideAppeal(admin, appellantUserId = compliance.userId))
    }

    @Test
    fun transitionsAndParticipationRules_enforceTerminalClosureWindowAndPiiPrivacy() {
        assertTrue(
            ComplaintAppealPolicy.isValidComplaintTransition(
                ComplaintStatus.SUBMITTED,
                ComplaintStatus.ACKNOWLEDGED
            )
        )
        assertTrue(
            ComplaintAppealPolicy.isValidComplaintTransition(
                ComplaintStatus.RESOLVED,
                ComplaintStatus.CLOSED
            )
        )
        assertFalse(
            ComplaintAppealPolicy.isValidComplaintTransition(
                ComplaintStatus.CLOSED,
                ComplaintStatus.UNDER_REVIEW
            )
        )

        assertTrue(
            ComplaintAppealPolicy.isValidAppealTransition(
                AppealStatus.SUBMITTED,
                AppealStatus.UNDER_REVIEW
            )
        )
        assertFalse(
            ComplaintAppealPolicy.isValidAppealTransition(
                AppealStatus.CLOSED,
                AppealStatus.UPHELD
            )
        )

        assertTrue(
            ComplaintAppealPolicy.isConsultationAcceptingResponses(
                status = ConsultationStatus.OPEN,
                allowCitizenResponses = true,
                todayEpochDay = 20_500L,
                opensAtEpochDay = 20_490L,
                closesAtEpochDay = 20_520L
            )
        )
        assertFalse(
            ComplaintAppealPolicy.isConsultationAcceptingResponses(
                status = ConsultationStatus.CLOSED,
                allowCitizenResponses = true,
                todayEpochDay = 20_500L,
                opensAtEpochDay = 20_490L,
                closesAtEpochDay = 20_520L
            )
        )
        assertFalse(
            ComplaintAppealPolicy.isConsultationAcceptingResponses(
                status = ConsultationStatus.OPEN,
                allowCitizenResponses = true,
                todayEpochDay = 20_550L,
                opensAtEpochDay = 20_490L,
                closesAtEpochDay = 20_520L
            )
        )

        assertEquals("Your Submission", ComplaintAppealPolicy.sanitizeConsultationResponseLabel(true))
        assertEquals("Verified Resident", ComplaintAppealPolicy.sanitizeConsultationResponseLabel(false))
    }
}
