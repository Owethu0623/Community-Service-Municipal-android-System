package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ComplianceRiskPerformanceModelsTest {

    @Test
    fun rbacAndSeparationOfDuties_enforcesGovernanceControls() {
        val citizenRoles = listOf(UserRoleType.CITIZEN.roleCode)
        val technicianRoles = listOf(UserRoleType.TECHNICIAN.roleCode)
        val complianceRoles = listOf(UserRoleType.COMPLIANCE_OFFICER.roleCode)
        val auditorRoles = listOf(UserRoleType.AUDITOR.roleCode)

        assertFalse(ComplianceRiskPerformancePolicy.canAccessModule(citizenRoles))
        assertTrue(ComplianceRiskPerformancePolicy.canAccessModule(technicianRoles))
        assertTrue(ComplianceRiskPerformancePolicy.canAccessModule(complianceRoles))
        assertTrue(ComplianceRiskPerformancePolicy.canAccessModule(auditorRoles))

        // Technicians can upload evidence and update corrective action progress, but cannot manage registers
        assertTrue(ComplianceRiskPerformancePolicy.canUploadComplianceEvidence(technicianRoles))
        assertTrue(ComplianceRiskPerformancePolicy.canUpdateCorrectiveActionProgress(technicianRoles))
        assertFalse(ComplianceRiskPerformancePolicy.canManageComplianceRegister(technicianRoles))
        assertFalse(ComplianceRiskPerformancePolicy.canManageRiskRegister(technicianRoles))
        assertFalse(ComplianceRiskPerformancePolicy.canConfigureRiskScoring(technicianRoles))

        // Auditors have oversight read access, not register mutation rights
        assertFalse(ComplianceRiskPerformancePolicy.canManageComplianceRegister(auditorRoles))
        assertFalse(ComplianceRiskPerformancePolicy.canManageRiskRegister(auditorRoles))

        // Self-review is strictly blocked even for a Compliance Officer
        assertTrue(ComplianceRiskPerformancePolicy.isSelfReviewProhibited(actorUserId = 10L, evidenceUploaderUserId = 10L))
        assertFalse(ComplianceRiskPerformancePolicy.canReviewComplianceEvidence(complianceRoles, reviewerUserId = 10L, evidenceUploadedByUserId = 10L))
        assertTrue(ComplianceRiskPerformancePolicy.canReviewComplianceEvidence(complianceRoles, reviewerUserId = 11L, evidenceUploadedByUserId = 10L))

        assertFalse(ComplianceRiskPerformancePolicy.canVerifyAndCloseCorrectiveAction(complianceRoles, reviewerUserId = 10L, evidenceUploadedByUserId = 10L))
        assertTrue(ComplianceRiskPerformancePolicy.canVerifyAndCloseCorrectiveAction(complianceRoles, reviewerUserId = 12L, evidenceUploadedByUserId = 10L))
    }

    @Test
    fun overdueDetection_flagsOnlyNonClosedPastDueItems() {
        val today = LocalDate.of(2026, 6, 15).toEpochDay()

        assertTrue(ComplianceRiskPerformancePolicy.isComplianceOverdue(ComplianceRequirementStatus.OPEN, today - 1, today))
        assertTrue(ComplianceRiskPerformancePolicy.isComplianceOverdue(ComplianceRequirementStatus.PENDING_REVIEW, today - 2, today))
        assertFalse(ComplianceRiskPerformancePolicy.isComplianceOverdue(ComplianceRequirementStatus.COMPLIANT, today - 5, today))
        assertFalse(ComplianceRiskPerformancePolicy.isComplianceOverdue(ComplianceRequirementStatus.EXEMPT, today - 5, today))
        assertFalse(ComplianceRiskPerformancePolicy.isComplianceOverdue(ComplianceRequirementStatus.OPEN, today, today))

        assertTrue(ComplianceRiskPerformancePolicy.isComplianceDueSoon(ComplianceRequirementStatus.OPEN, today + 5, today))
        assertFalse(ComplianceRiskPerformancePolicy.isComplianceDueSoon(ComplianceRequirementStatus.COMPLIANT, today + 5, today))

        assertTrue(ComplianceRiskPerformancePolicy.isCorrectiveActionOverdue(CorrectiveActionStatus.IN_PROGRESS, today - 1, today))
        assertFalse(ComplianceRiskPerformancePolicy.isCorrectiveActionOverdue(CorrectiveActionStatus.VERIFIED_CLOSED, today - 10, today))

        assertTrue(ComplianceRiskPerformancePolicy.isRiskReviewOverdue(RiskStatus.OPEN, today - 1, today))
        assertFalse(ComplianceRiskPerformancePolicy.isRiskReviewOverdue(RiskStatus.CLOSED, today - 10, today))
    }

    @Test
    fun riskScoringConfig_validatesAndComputesExplicitExplainableScores() {
        val multiplicative = RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5)
        assertNull(multiplicative.validationError())

        val multCrit = ComplianceRiskPerformancePolicy.calculateRiskScore(5, 4, multiplicative)
        assertEquals(20, multCrit.scoreValue)
        assertEquals(25, multCrit.maxPossibleScore)
        assertEquals(RiskRating.CRITICAL, multCrit.rating)
        assertTrue(multCrit.explanation.contains("L(5) × I(4) = 20/25"))

        val multLow = ComplianceRiskPerformancePolicy.calculateRiskScore(2, 2, multiplicative)
        assertEquals(4, multLow.scoreValue)
        assertEquals(RiskRating.LOW, multLow.rating)

        val weighted = RiskScoringConfig.defaultFor(RiskScoringMethod.WEIGHTED_SUM_5X5)
        assertNull(weighted.validationError())
        val weightedHigh = ComplianceRiskPerformancePolicy.calculateRiskScore(4, 3, weighted)
        // 4*2 + 3*3 = 8 + 9 = 17 -> HIGH (>=17, <21)
        assertEquals(17, weightedHigh.scoreValue)
        assertEquals(25, weightedHigh.maxPossibleScore)
        assertEquals(RiskRating.HIGH, weightedHigh.rating)
        assertTrue(weightedHigh.explanation.contains("L(4)×2 + I(3)×3 = 17/25"))

        val invalidConfig = RiskScoringConfig(
            method = RiskScoringMethod.WEIGHTED_SUM_5X5,
            likelihoodWeight = 2,
            impactWeight = 2,
            mediumThreshold = 10,
            highThreshold = 10,
            criticalThreshold = 15
        )
        assertNotNull(invalidConfig.validationError())
    }

    @Test
    fun performanceEvaluation_handlesHigherBetterLowerBetterAndNoTarget() {
        val higherExceeded = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = 98.0,
            targetValue = 90.0,
            warningThresholdValue = 80.0,
            direction = IndicatorDirection.HIGHER_IS_BETTER,
            unitOfMeasurement = "%"
        )
        assertEquals(PerformanceStatus.EXCEEDED, higherExceeded.status)
        assertEquals(8.0, higherExceeded.varianceFromTarget!!, 0.01)
        assertEquals(108.9, higherExceeded.attainmentPercentage!!, 0.1)

        val higherAtRisk = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = 84.0,
            targetValue = 90.0,
            warningThresholdValue = 80.0,
            direction = IndicatorDirection.HIGHER_IS_BETTER,
            unitOfMeasurement = "%"
        )
        assertEquals(PerformanceStatus.AT_RISK, higherAtRisk.status)

        val lowerOnTrack = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = 23.0,
            targetValue = 24.0,
            warningThresholdValue = 36.0,
            direction = IndicatorDirection.LOWER_IS_BETTER,
            unitOfMeasurement = "hours"
        )
        assertEquals(PerformanceStatus.ON_TRACK, lowerOnTrack.status)
        assertEquals(-1.0, lowerOnTrack.varianceFromTarget!!, 0.01)

        val lowerOffTrack = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = 42.0,
            targetValue = 24.0,
            warningThresholdValue = 36.0,
            direction = IndicatorDirection.LOWER_IS_BETTER,
            unitOfMeasurement = "hours"
        )
        assertEquals(PerformanceStatus.OFF_TRACK, lowerOffTrack.status)

        val noTarget = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = 75.0,
            targetValue = null,
            warningThresholdValue = null,
            direction = IndicatorDirection.HIGHER_IS_BETTER,
            unitOfMeasurement = "%"
        )
        assertEquals(PerformanceStatus.NO_TARGET, noTarget.status)
        assertNull(noTarget.varianceFromTarget)
    }
}
