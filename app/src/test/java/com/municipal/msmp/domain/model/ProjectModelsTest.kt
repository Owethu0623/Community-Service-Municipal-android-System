package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectModelsTest {

    @Test
    fun projectPolicy_enforcesRoleAccessBoundaries() {
        assertTrue(ProjectPolicy.canViewProjects(setOf(UserRoleType.PROJECT_MANAGER)))
        assertTrue(ProjectPolicy.canViewProjects(setOf(UserRoleType.FINANCE_OFFICER)))
        assertTrue(ProjectPolicy.canViewProjects(setOf(UserRoleType.TECHNICIAN)))
        assertFalse(ProjectPolicy.canViewProjects(setOf(UserRoleType.CITIZEN)))
        assertFalse(ProjectPolicy.canViewProjects(setOf(UserRoleType.CANDIDATE)))
        assertFalse(ProjectPolicy.canViewProjects(setOf(UserRoleType.SYSTEM_ADMINISTRATOR)))

        assertTrue(ProjectPolicy.canManageRegisterAndPlanning(setOf(UserRoleType.PROJECT_MANAGER)))
        assertTrue(ProjectPolicy.canManageRegisterAndPlanning(setOf(UserRoleType.ADMINISTRATOR)))
        assertTrue(ProjectPolicy.canManageRegisterAndPlanning(setOf(UserRoleType.DEPARTMENT_MANAGER)))
        assertFalse(ProjectPolicy.canManageRegisterAndPlanning(setOf(UserRoleType.TECHNICIAN)))
        assertFalse(ProjectPolicy.canManageRegisterAndPlanning(setOf(UserRoleType.FINANCE_OFFICER)))

        assertTrue(ProjectPolicy.canRecordProgress(setOf(UserRoleType.TECHNICIAN)))
        assertTrue(ProjectPolicy.canRecordProgress(setOf(UserRoleType.SUPERVISOR)))
        assertTrue(ProjectPolicy.canRecordProgress(setOf(UserRoleType.PROJECT_MANAGER)))
        assertFalse(ProjectPolicy.canRecordProgress(setOf(UserRoleType.CITIZEN)))

        assertTrue(ProjectPolicy.canMonitorAndManageRisks(setOf(UserRoleType.COMPLIANCE_OFFICER)))
        assertFalse(ProjectPolicy.canMonitorAndManageRisks(setOf(UserRoleType.TECHNICIAN)))

        assertTrue(ProjectPolicy.canManageFinancials(setOf(UserRoleType.FINANCE_OFFICER)))
        assertTrue(ProjectPolicy.canManageFinancials(setOf(UserRoleType.PROJECT_MANAGER)))
        assertFalse(ProjectPolicy.canManageFinancials(setOf(UserRoleType.TECHNICIAN)))

        assertTrue(ProjectPolicy.canViewInternalFinancials(setOf(UserRoleType.AUDITOR)))
        assertFalse(ProjectPolicy.canViewInternalFinancials(setOf(UserRoleType.TECHNICIAN)))
    }

    @Test
    fun calculateBudget_separatesApprovedAllocatedExpenditureAndRemaining() {
        val calc = ProjectPolicy.calculateBudget(
            approvedBudgetCents = 100_000_00L,
            allocatedBudgetCents = 60_000_00L,
            recordedExpendituresCents = listOf(15_000_00L, 10_000_00L, -500L)
        )
        assertEquals(100_000_00L, calc.approvedBudgetCents)
        assertEquals(60_000_00L, calc.allocatedBudgetCents)
        assertEquals(25_000_00L, calc.recordedExpenditureCents)
        assertEquals(75_000_00L, calc.remainingApprovedBudgetCents)
        assertEquals(35_000_00L, calc.remainingAllocatedBudgetCents)
        assertEquals(25, calc.utilizationPercent)
        assertFalse(calc.isOverAllocated)
        assertFalse(calc.isOverExpended)
    }

    @Test
    fun calculateBudget_flagsOverAllocatedAndOverExpendedCorrectly() {
        val over = ProjectPolicy.calculateBudget(
            approvedBudgetCents = 50_000L,
            allocatedBudgetCents = 55_000L,
            recordedExpendituresCents = listOf(60_000L)
        )
        assertTrue(over.isOverAllocated)
        assertTrue(over.isOverExpended)
        assertEquals(-10_000L, over.remainingApprovedBudgetCents)
        assertEquals(-5_000L, over.remainingAllocatedBudgetCents)
        assertEquals(120, over.utilizationPercent)
    }

    @Test
    fun detectDelayAndMilestoneOverdue_classifyScheduleCorrectly() {
        assertTrue(
            ProjectPolicy.isMilestoneOverdue(
                status = ProjectMilestoneStatus.PENDING,
                targetDateEpochDay = 20_000L,
                todayEpochDay = 20_005L
            )
        )
        assertFalse(
            ProjectPolicy.isMilestoneOverdue(
                status = ProjectMilestoneStatus.ACHIEVED,
                targetDateEpochDay = 20_000L,
                todayEpochDay = 20_005L
            )
        )

        val (delayed, reason) = ProjectPolicy.detectDelay(
            status = ProjectStatus.ACTIVE,
            plannedCompletionEpochDay = 20_000L,
            todayEpochDay = 20_004L,
            overdueMilestonesCount = 2,
            latestDelayDaysReported = 6
        )
        assertTrue(delayed)
        assertNotNull(reason)
        assertTrue(reason!!.contains("4d past planned completion"))
        assertTrue(reason.contains("2 overdue milestone(s)"))

        val (completedDelayed, completedReason) = ProjectPolicy.detectDelay(
            status = ProjectStatus.COMPLETED,
            plannedCompletionEpochDay = 20_000L,
            todayEpochDay = 20_010L,
            overdueMilestonesCount = 1,
            latestDelayDaysReported = 5
        )
        assertFalse(completedDelayed)
        assertNull(completedReason)
    }

    @Test
    fun isSignificantProgressUpdate_flagsLargeJumpsDelaysAndCompletion() {
        assertFalse(
            ProjectPolicy.isSignificantProgressUpdate(
                previousProgress = 20,
                newProgress = 30,
                delayDaysReported = 0,
                markAsDelayed = false,
                markAsCompleted = false
            )
        )
        assertTrue(
            ProjectPolicy.isSignificantProgressUpdate(
                previousProgress = 20,
                newProgress = 35,
                delayDaysReported = 0,
                markAsDelayed = false,
                markAsCompleted = false
            )
        )
        assertTrue(
            ProjectPolicy.isSignificantProgressUpdate(
                previousProgress = 20,
                newProgress = 22,
                delayDaysReported = 3,
                markAsDelayed = false,
                markAsCompleted = false
            )
        )
        assertTrue(
            ProjectPolicy.isSignificantProgressUpdate(
                previousProgress = 90,
                newProgress = 100,
                delayDaysReported = 0,
                markAsDelayed = false,
                markAsCompleted = true
            )
        )
    }

    @Test
    fun parseCurrencyAndDateHelpers_handleValidAndInvalidInputs() {
        assertEquals(250_000L, ProjectPolicy.parseCurrencyRandsToCents("2,500.00"))
        assertNull(ProjectPolicy.parseCurrencyRandsToCents("-100"))
        assertNull(ProjectPolicy.parseCurrencyRandsToCents("abc"))
        assertNotNull(ProjectPolicy.parseIsoDateEpochDay("2026-06-15"))
        assertNull(ProjectPolicy.parseIsoDateEpochDay("15/06/2026"))
    }
}
