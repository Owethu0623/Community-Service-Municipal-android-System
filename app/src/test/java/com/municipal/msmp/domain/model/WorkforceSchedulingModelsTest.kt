package com.municipal.msmp.domain.model

import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkforceSchedulingModelsTest {

    @Test
    fun rolePermissions_restrictShiftManagementSupervisionAndAccess() {
        assertFalse(WorkforceSchedulingPolicy.canAccessWorkforceModule(UserRoleType.CITIZEN.roleCode))
        assertFalse(WorkforceSchedulingPolicy.canAccessWorkforceModule(UserRoleType.CANDIDATE.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canAccessWorkforceModule(UserRoleType.TECHNICIAN.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canAccessWorkforceModule(UserRoleType.SUPERVISOR.roleCode))

        assertFalse(WorkforceSchedulingPolicy.canManageShiftsAndAbsences(UserRoleType.TECHNICIAN.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageShiftsAndAbsences(UserRoleType.SUPERVISOR.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageShiftsAndAbsences(UserRoleType.DEPARTMENT_MANAGER.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageShiftsAndAbsences(UserRoleType.HR_OFFICER.roleCode))

        assertFalse(WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(UserRoleType.TECHNICIAN.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(UserRoleType.SUPERVISOR.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(UserRoleType.DEPARTMENT_MANAGER.roleCode))
        assertTrue(WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(UserRoleType.ADMINISTRATOR.roleCode))
    }

    @Test
    fun shiftTimeWindowValidation_rejectsInvertedShortOrOutOfRangeTimes() {
        assertFalse(WorkforceSchedulingPolicy.isValidShiftWindow(9 * 60, 8 * 60))
        assertFalse(WorkforceSchedulingPolicy.isValidShiftWindow(8 * 60, 8 * 60 + 20))
        assertFalse(WorkforceSchedulingPolicy.isValidShiftWindow(-10, 120))
        assertFalse(WorkforceSchedulingPolicy.isValidShiftWindow(8 * 60, 25 * 60))

        assertTrue(WorkforceSchedulingPolicy.isValidShiftWindow(8 * 60, 8 * 60 + 30))
        assertTrue(WorkforceSchedulingPolicy.isValidShiftWindow(7 * 60, 16 * 60))
        assertEquals("07:30 – 16:00", formatShiftTimeWindow(7 * 60 + 30, 16 * 60))
    }

    @Test
    fun shiftOverlapDetection_blocksOverlappingActiveShiftsAndAllowsAdjacentOrCancelled() {
        assertTrue(WorkforceSchedulingPolicy.doTimeWindowsOverlap(480, 960, 840, 1200))
        assertFalse(WorkforceSchedulingPolicy.doTimeWindowsOverlap(480, 960, 960, 1320))

        val day = 20500L
        val activeShift = WorkShiftEntity(
            shiftId = 1L,
            shiftCode = "SHF-001",
            title = "Morning Crew",
            departmentId = 1L,
            locationName = "Depot A",
            shiftDateEpochDay = day,
            startMinutesOfDay = 480,
            endMinutesOfDay = 960,
            shiftStatus = WorkShiftStatus.SCHEDULED.code,
            createdByUserId = 1L,
            createdAtEpochMillis = 1000L,
            updatedAtEpochMillis = 1000L
        )
        val cancelledShift = activeShift.copy(
            shiftId = 2L,
            shiftCode = "SHF-002",
            shiftStatus = WorkShiftStatus.CANCELLED.code
        )

        assertNotNull(
            WorkforceSchedulingPolicy.findConflictingShift(day, 900, 1140, listOf(activeShift))
        )
        assertNull(
            WorkforceSchedulingPolicy.findConflictingShift(day, 960, 1200, listOf(activeShift))
        )
        assertNull(
            WorkforceSchedulingPolicy.findConflictingShift(day, 900, 1140, listOf(cancelledShift))
        )
    }

    @Test
    fun approvedAbsenceCheck_blocksOnlyApprovedUnavailableRanges() {
        val day = 20510L
        val approvedLeave = WorkforceAvailabilityEntity(
            availabilityId = 10L,
            employeeUserId = 4L,
            departmentId = 1L,
            startDateEpochDay = day,
            endDateEpochDay = day + 2,
            availabilityType = AvailabilityType.APPROVED_LEAVE.code,
            approvalStatus = AvailabilityApprovalStatus.APPROVED.code,
            reason = "Annual leave",
            createdByUserId = 1L,
            createdAtEpochMillis = 1000L,
            updatedAtEpochMillis = 1000L
        )
        val pendingSick = approvedLeave.copy(
            availabilityId = 11L,
            availabilityType = AvailabilityType.SICK_LEAVE.code,
            approvalStatus = AvailabilityApprovalStatus.PENDING.code
        )
        val standbyApproved = approvedLeave.copy(
            availabilityId = 12L,
            availabilityType = AvailabilityType.AVAILABLE.code,
            approvalStatus = AvailabilityApprovalStatus.APPROVED.code
        )

        assertNotNull(WorkforceSchedulingPolicy.findBlockingAbsence(day + 1, listOf(approvedLeave)))
        assertNull(WorkforceSchedulingPolicy.findBlockingAbsence(day + 3, listOf(approvedLeave)))
        assertNull(WorkforceSchedulingPolicy.findBlockingAbsence(day + 1, listOf(pendingSick, standbyApproved)))
    }

    @Test
    fun attendanceValidation_enforcesChronologyAndReasonNotes() {
        assertNotNull(
            WorkforceSchedulingPolicy.validateAttendanceEntry(
                status = AttendanceStatus.CLOCKED_OUT,
                clockInEpochMillis = 5000L,
                clockOutEpochMillis = 4000L,
                reasonNote = ""
            )
        )
        assertNotNull(
            WorkforceSchedulingPolicy.validateAttendanceEntry(
                status = AttendanceStatus.LATE,
                clockInEpochMillis = 5000L,
                clockOutEpochMillis = null,
                reasonNote = "Late"
            )
        )
        assertNull(
            WorkforceSchedulingPolicy.validateAttendanceEntry(
                status = AttendanceStatus.LATE,
                clockInEpochMillis = 5000L,
                clockOutEpochMillis = null,
                reasonNote = "Traffic delay on N1 bypass"
            )
        )
    }

    @Test
    fun fieldTaskOverdueAndSupervisorNonSelfApproval_areEnforced() {
        val today = 20500L
        assertTrue(WorkforceSchedulingPolicy.isFieldTaskOverdue(FieldTaskStatus.IN_PROGRESS, today - 1, today))
        assertFalse(WorkforceSchedulingPolicy.isFieldTaskOverdue(FieldTaskStatus.APPROVED_COMPLETED, today - 5, today))
        assertFalse(WorkforceSchedulingPolicy.isFieldTaskOverdue(FieldTaskStatus.CANCELLED, today - 5, today))

        assertTrue(FieldTaskStatus.ASSIGNED.isEligibleForReassignment)
        assertTrue(FieldTaskStatus.REWORK_REQUIRED.isEligibleForReassignment)
        assertFalse(FieldTaskStatus.COMPLETION_SUBMITTED.isEligibleForReassignment)
        assertFalse(FieldTaskStatus.APPROVED_COMPLETED.isEligibleForReassignment)

        assertNotNull(
            WorkforceSchedulingPolicy.validateSupervisorApproval(
                supervisorUserId = 10L,
                supervisorRoleCode = UserRoleType.SUPERVISOR.roleCode,
                latestSubmitterUserId = 10L
            )
        )
        assertNotNull(
            WorkforceSchedulingPolicy.validateSupervisorApproval(
                supervisorUserId = 11L,
                supervisorRoleCode = UserRoleType.TECHNICIAN.roleCode,
                latestSubmitterUserId = 10L
            )
        )
        assertNull(
            WorkforceSchedulingPolicy.validateSupervisorApproval(
                supervisorUserId = 11L,
                supervisorRoleCode = UserRoleType.SUPERVISOR.roleCode,
                latestSubmitterUserId = 10L
            )
        )
    }
}
