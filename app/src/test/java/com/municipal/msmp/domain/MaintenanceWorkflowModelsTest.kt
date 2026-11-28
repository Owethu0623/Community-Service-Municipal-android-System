package com.municipal.msmp.domain

import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSkillSummary
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.RequestLocation
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.TechnicianProfileSummary
import com.municipal.msmp.domain.model.VerificationDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MaintenanceWorkflowModelsTest {

    @Test
    fun enumLookups_resolveCodesCaseInsensitively() {
        assertEquals(ReviewDecision.MARK_DUPLICATE, ReviewDecision.fromCode("mark_duplicate"))
        assertEquals(EvidenceType.AFTER_WORK, EvidenceType.fromCode("after_work"))
        assertEquals(VerificationDecision.RETURN_FOR_REWORK, VerificationDecision.fromCode("RETURN_FOR_REWORK"))
        assertEquals(EmployeeEmploymentStatus.ON_LEAVE, EmployeeEmploymentStatus.fromCode("on_leave"))
    }

    @Test
    fun technicianProfile_eligibilityAndSkillMatchingWorkCorrectly() {
        val activeTech = TechnicianProfileSummary(
            userId = 10L,
            employeeProfileId = 1L,
            employeeNumber = "EMP-0001",
            fullName = "Thabo Mokoena",
            email = "thabo@municipality.gov",
            phoneNumber = "0115550101",
            departmentId = 1L,
            departmentName = "Roads and Transport",
            jobTitle = "Technician",
            employmentStatus = EmployeeEmploymentStatus.ACTIVE,
            isActiveAccount = true,
            isFieldAvailable = true,
            skills = listOf(
                EmployeeSkillSummary(1L, "ROAD_MAINTENANCE", "Road Maintenance", 1L, "CERTIFIED")
            ),
            activeWorkloadCount = 2
        )

        assertTrue(activeTech.isEligibleForAssignment)
        assertTrue(activeTech.matchesCategory(1L))
        assertFalse(activeTech.matchesCategory(2L))

        val inactiveTech = activeTech.copy(employmentStatus = EmployeeEmploymentStatus.INACTIVE)
        assertFalse(inactiveTech.isEligibleForAssignment)
    }

    @Test
    fun overdueCheck_flagsOnlyNonTerminalRequestsPastSlaDeadline() {
        val now = 2_000_000L
        val base = OperationalMaintenanceRequestDetail(
            requestId = 1L,
            requestReference = "MSR-2026-00001",
            citizenUserId = 1L,
            citizenFullName = "Jane Citizen",
            citizenEmail = "jane@citizen.org",
            citizenPhoneNumber = "0821234567",
            category = MaintenanceCategory(1L, "ROAD_MAINTENANCE", "Road Maintenance", "", "", "ROAD", 1, true),
            title = "Pothole",
            description = "Deep pothole near intersection",
            status = MaintenanceRequestStatus.IN_PROGRESS,
            priority = MaintenancePriority.HIGH,
            assignedDepartmentId = 1L,
            assignedDepartmentName = "Roads and Transport",
            assignedTechnicianUserId = 10L,
            assignedTechnicianPublicLabel = "Municipal Field Technician (EMP-0001)",
            slaDeadlineEpochMillis = 1_500_000L,
            duplicateOfRequestId = null,
            location = RequestLocation("Corner", "Main St", "Central", "Ward 1", null, null, null, "MANUAL", null),
            citizenAttachments = emptyList(),
            statusHistory = emptyList(),
            priorityHistory = emptyList(),
            comments = emptyList(),
            reviews = emptyList(),
            assignments = emptyList(),
            updates = emptyList(),
            workNotes = emptyList(),
            materials = emptyList(),
            evidence = emptyList(),
            checklistResponses = emptyList(),
            verifications = emptyList(),
            reassignmentRequests = emptyList(),
            submittedAtEpochMillis = 1_000_000L,
            updatedAtEpochMillis = 1_000_000L,
            closedAtEpochMillis = null
        )

        assertTrue(base.isOverdue(now))
        assertFalse(base.copy(slaDeadlineEpochMillis = null).isOverdue(now))
        assertFalse(base.copy(status = MaintenanceRequestStatus.COMPLETED).isOverdue(now))
    }
}
