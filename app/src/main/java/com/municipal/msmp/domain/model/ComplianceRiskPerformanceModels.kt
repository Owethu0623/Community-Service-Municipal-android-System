package com.municipal.msmp.domain.model

import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

enum class ComplianceRequirementStatus(val code: String, val displayLabel: String) {
    OPEN("OPEN", "Open"),
    PENDING_REVIEW("PENDING_REVIEW", "Pending Review"),
    COMPLIANT("COMPLIANT", "Compliant"),
    NON_COMPLIANT("NON_COMPLIANT", "Non-Compliant"),
    EXEMPT("EXEMPT", "Exempt");

    val isClosedOrSatisfied: Boolean
        get() = this == COMPLIANT || this == EXEMPT

    companion object {
        fun fromCode(code: String?): ComplianceRequirementStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class ComplianceEvidenceStatus(val code: String, val displayLabel: String) {
    PENDING_REVIEW("PENDING_REVIEW", "Pending Independent Review"),
    ACCEPTED("ACCEPTED", "Accepted"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String?): ComplianceEvidenceStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING_REVIEW
    }
}

enum class ComplianceReviewDecision(val code: String, val displayLabel: String) {
    APPROVED_COMPLIANT("APPROVED_COMPLIANT", "Approve Evidence & Mark Compliant"),
    REJECTED_EVIDENCE("REJECTED_EVIDENCE", "Reject Evidence"),
    MARKED_NON_COMPLIANT("MARKED_NON_COMPLIANT", "Mark Non-Compliant"),
    REQUEST_MORE_EVIDENCE("REQUEST_MORE_EVIDENCE", "Request Additional Evidence"),
    EXEMPTED("EXEMPTED", "Grant Formal Exemption");

    companion object {
        fun fromCode(code: String?): ComplianceReviewDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVED_COMPLIANT
    }
}

enum class RiskScoringMethod(val code: String, val displayLabel: String, val formulaSummary: String) {
    MULTIPLICATIVE_5X5(
        code = "MULTIPLICATIVE_5X5",
        displayLabel = "5×5 Multiplicative Matrix (L × I)",
        formulaSummary = "Score = Likelihood (1–5) × Impact (1–5), max 25"
    ),
    WEIGHTED_SUM_5X5(
        code = "WEIGHTED_SUM_5X5",
        displayLabel = "Weighted Sum Model (L×wL + I×wI)",
        formulaSummary = "Score = (Likelihood × wL) + (Impact × wI)"
    );

    companion object {
        fun fromCode(code: String?): RiskScoringMethod =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MULTIPLICATIVE_5X5
    }
}

enum class RiskRating(val code: String, val displayLabel: String) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High"),
    CRITICAL("CRITICAL", "Critical");

    companion object {
        fun fromCode(code: String?): RiskRating =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MEDIUM
    }
}

enum class RiskStatus(val code: String, val displayLabel: String) {
    OPEN("OPEN", "Open"),
    MITIGATING("MITIGATING", "Mitigating Controls Active"),
    MONITORED("MONITORED", "Monitored"),
    ACCEPTED("ACCEPTED", "Accepted"),
    CLOSED("CLOSED", "Closed");

    val isActiveOpenRisk: Boolean
        get() = this != CLOSED

    companion object {
        fun fromCode(code: String?): RiskStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class RiskMitigationStatus(val code: String, val displayLabel: String) {
    PLANNED("PLANNED", "Planned"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    IMPLEMENTED("IMPLEMENTED", "Implemented"),
    VERIFIED("VERIFIED", "Verified");

    companion object {
        fun fromCode(code: String?): RiskMitigationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PLANNED
    }
}

enum class CorrectiveActionStatus(val code: String, val displayLabel: String) {
    OPEN("OPEN", "Open"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    EVIDENCE_SUBMITTED("EVIDENCE_SUBMITTED", "Evidence Submitted (Awaiting Review)"),
    VERIFIED_CLOSED("VERIFIED_CLOSED", "Verified & Closed"),
    REOPENED("REOPENED", "Reopened");

    val isClosed: Boolean
        get() = this == VERIFIED_CLOSED

    companion object {
        fun fromCode(code: String?): CorrectiveActionStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPEN
    }
}

enum class CorrectiveActionReviewDecision(val code: String, val displayLabel: String) {
    APPROVED_FOR_CLOSURE("APPROVED_FOR_CLOSURE", "Approve Evidence & Close Action"),
    REJECTED_INCOMPLETE("REJECTED_INCOMPLETE", "Reject Evidence & Reopen Action");

    companion object {
        fun fromCode(code: String?): CorrectiveActionReviewDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVED_FOR_CLOSURE
    }
}

enum class IndicatorDirection(val code: String, val displayLabel: String) {
    HIGHER_IS_BETTER("HIGHER_IS_BETTER", "Higher is Better (≥ Target)"),
    LOWER_IS_BETTER("LOWER_IS_BETTER", "Lower is Better (≤ Target)");

    companion object {
        fun fromCode(code: String?): IndicatorDirection =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HIGHER_IS_BETTER
    }
}

enum class ReportingFrequency(val code: String, val displayLabel: String) {
    MONTHLY("MONTHLY", "Monthly"),
    QUARTERLY("QUARTERLY", "Quarterly"),
    ANNUAL("ANNUAL", "Annual");

    companion object {
        fun fromCode(code: String?): ReportingFrequency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: QUARTERLY
    }
}

enum class PerformanceDataClassification(val code: String, val displayLabel: String) {
    ACTUAL_VERIFIED("ACTUAL_VERIFIED", "Actual (Verified)"),
    ESTIMATED("ESTIMATED", "Estimated"),
    DEMONSTRATION("DEMONSTRATION", "Demonstration (Sample)");

    companion object {
        fun fromCode(code: String?): PerformanceDataClassification =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTUAL_VERIFIED
    }
}

enum class PerformanceStatus(val code: String, val displayLabel: String) {
    EXCEEDED("EXCEEDED", "Exceeded Target"),
    ON_TRACK("ON_TRACK", "On Track / Target Met"),
    AT_RISK("AT_RISK", "At Risk (Within Warning Band)"),
    OFF_TRACK("OFF_TRACK", "Off Track (Missed Target)"),
    NO_TARGET("NO_TARGET", "No Target Set");

    companion object {
        fun fromCode(code: String?): PerformanceStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ON_TRACK
    }
}

data class RiskScoringConfig(
    val method: RiskScoringMethod = RiskScoringMethod.MULTIPLICATIVE_5X5,
    val likelihoodWeight: Int = 2,
    val impactWeight: Int = 3,
    val mediumThreshold: Int = 6,
    val highThreshold: Int = 12,
    val criticalThreshold: Int = 20
) {
    fun maxPossibleScore(): Int = when (method) {
        RiskScoringMethod.MULTIPLICATIVE_5X5 -> 25
        RiskScoringMethod.WEIGHTED_SUM_5X5 -> (5 * likelihoodWeight) + (5 * impactWeight)
    }

    fun validationError(): String? {
        if (likelihoodWeight !in 1..10 || impactWeight !in 1..10) {
            return "Likelihood and impact weights must each be between 1 and 10."
        }
        if (mediumThreshold < 2 || highThreshold <= mediumThreshold || criticalThreshold <= highThreshold) {
            return "Thresholds must increase strictly: 2 <= Medium < High < Critical."
        }
        if (criticalThreshold > maxPossibleScore()) {
            return "Critical threshold ($criticalThreshold) cannot exceed maximum achievable score (${maxPossibleScore()})."
        }
        return null
    }

    companion object {
        fun defaultFor(method: RiskScoringMethod): RiskScoringConfig = when (method) {
            RiskScoringMethod.MULTIPLICATIVE_5X5 -> RiskScoringConfig(
                method = RiskScoringMethod.MULTIPLICATIVE_5X5,
                likelihoodWeight = 1,
                impactWeight = 1,
                mediumThreshold = 6,
                highThreshold = 12,
                criticalThreshold = 20
            )
            RiskScoringMethod.WEIGHTED_SUM_5X5 -> RiskScoringConfig(
                method = RiskScoringMethod.WEIGHTED_SUM_5X5,
                likelihoodWeight = 2,
                impactWeight = 3,
                mediumThreshold = 12,
                highThreshold = 17,
                criticalThreshold = 21
            )
        }
    }
}

data class RiskScoreCalculation(
    val likelihood: Int,
    val impact: Int,
    val scoringMethod: RiskScoringMethod,
    val scoreValue: Int,
    val maxPossibleScore: Int,
    val rating: RiskRating,
    val explanation: String
)

data class PerformanceEvaluationResult(
    val status: PerformanceStatus,
    val varianceFromTarget: Double?,
    val attainmentPercentage: Double?,
    val explanation: String
)

object ComplianceRiskPerformancePolicy {

    private val GOVERNANCE_ADMIN_ROLES = setOf(
        UserRoleType.COMPLIANCE_OFFICER.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode
    )

    private val OVERSIGHT_AND_AUDIT_ROLES = setOf(
        UserRoleType.AUDITOR.roleCode
    )

    private val CONTRIBUTOR_ROLES = GOVERNANCE_ADMIN_ROLES + setOf(
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.PROJECT_MANAGER.roleCode,
        UserRoleType.FINANCE_OFFICER.roleCode,
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.HR_OFFICER.roleCode,
        UserRoleType.FLEET_OFFICER.roleCode,
        UserRoleType.STORES_OFFICER.roleCode,
        UserRoleType.BOOKING_OFFICER.roleCode,
        UserRoleType.TECHNICIAN.roleCode
    )

    fun canAccessModule(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in CONTRIBUTOR_ROLES || it in OVERSIGHT_AND_AUDIT_ROLES }

    fun canManageComplianceRegister(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOVERNANCE_ADMIN_ROLES }

    fun canUploadComplianceEvidence(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in CONTRIBUTOR_ROLES }

    fun canReviewComplianceEvidence(
        roleCodes: Collection<String>,
        reviewerUserId: Long,
        evidenceUploadedByUserId: Long?
    ): Boolean {
        if (roleCodes.none { it in GOVERNANCE_ADMIN_ROLES }) return false
        if (evidenceUploadedByUserId != null && evidenceUploadedByUserId > 0L && reviewerUserId == evidenceUploadedByUserId) {
            return false
        }
        return true
    }

    fun isSelfReviewProhibited(actorUserId: Long, evidenceUploaderUserId: Long?): Boolean =
        evidenceUploaderUserId != null && evidenceUploaderUserId > 0L && actorUserId == evidenceUploaderUserId

    fun canManageRiskRegister(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOVERNANCE_ADMIN_ROLES }

    fun canConfigureRiskScoring(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOVERNANCE_ADMIN_ROLES }

    fun canManageCorrectiveActions(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOVERNANCE_ADMIN_ROLES }

    fun canUpdateCorrectiveActionProgress(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in CONTRIBUTOR_ROLES }

    fun canVerifyAndCloseCorrectiveAction(
        roleCodes: Collection<String>,
        reviewerUserId: Long,
        evidenceUploadedByUserId: Long?
    ): Boolean {
        if (roleCodes.none { it in GOVERNANCE_ADMIN_ROLES }) return false
        if (evidenceUploadedByUserId != null && evidenceUploadedByUserId > 0L && reviewerUserId == evidenceUploadedByUserId) {
            return false
        }
        return true
    }

    fun canManagePerformanceFramework(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOVERNANCE_ADMIN_ROLES }

    fun canRecordPerformanceResult(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in CONTRIBUTOR_ROLES }

    fun isComplianceOverdue(
        status: ComplianceRequirementStatus,
        dueDateEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean = !status.isClosedOrSatisfied && dueDateEpochDay < todayEpochDay

    fun isComplianceDueSoon(
        status: ComplianceRequirementStatus,
        dueDateEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        windowDays: Long = 14L
    ): Boolean = !status.isClosedOrSatisfied && dueDateEpochDay in todayEpochDay..(todayEpochDay + windowDays)

    fun isCorrectiveActionOverdue(
        status: CorrectiveActionStatus,
        dueDateEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean = !status.isClosed && dueDateEpochDay < todayEpochDay

    fun isRiskReviewOverdue(
        status: RiskStatus,
        reviewDateEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean = status.isActiveOpenRisk && reviewDateEpochDay < todayEpochDay

    fun calculateRiskScore(
        likelihood: Int,
        impact: Int,
        config: RiskScoringConfig
    ): RiskScoreCalculation {
        val safeLikelihood = likelihood.coerceIn(1, 5)
        val safeImpact = impact.coerceIn(1, 5)
        val maxScore = config.maxPossibleScore()
        val score = when (config.method) {
            RiskScoringMethod.MULTIPLICATIVE_5X5 -> safeLikelihood * safeImpact
            RiskScoringMethod.WEIGHTED_SUM_5X5 ->
                (safeLikelihood * config.likelihoodWeight) + (safeImpact * config.impactWeight)
        }
        val rating = when {
            score >= config.criticalThreshold -> RiskRating.CRITICAL
            score >= config.highThreshold -> RiskRating.HIGH
            score >= config.mediumThreshold -> RiskRating.MEDIUM
            else -> RiskRating.LOW
        }
        val formulaText = when (config.method) {
            RiskScoringMethod.MULTIPLICATIVE_5X5 ->
                "L($safeLikelihood) × I($safeImpact) = $score/$maxScore"
            RiskScoringMethod.WEIGHTED_SUM_5X5 ->
                "L($safeLikelihood)×${config.likelihoodWeight} + I($safeImpact)×${config.impactWeight} = $score/$maxScore"
        }
        val bandExplanation = when (rating) {
            RiskRating.CRITICAL -> "≥ ${config.criticalThreshold} (Critical)"
            RiskRating.HIGH -> "${config.highThreshold}–${config.criticalThreshold - 1} (High)"
            RiskRating.MEDIUM -> "${config.mediumThreshold}–${config.highThreshold - 1} (Medium)"
            RiskRating.LOW -> "< ${config.mediumThreshold} (Low)"
        }
        val explanation = "${config.method.displayLabel}: $formulaText -> $bandExplanation " +
            "[Bands: Low <${config.mediumThreshold}, Med ${config.mediumThreshold}-${config.highThreshold - 1}, " +
            "High ${config.highThreshold}-${config.criticalThreshold - 1}, Crit ≥${config.criticalThreshold}]"

        return RiskScoreCalculation(
            likelihood = safeLikelihood,
            impact = safeImpact,
            scoringMethod = config.method,
            scoreValue = score,
            maxPossibleScore = maxScore,
            rating = rating,
            explanation = explanation
        )
    }

    fun evaluatePerformance(
        actualValue: Double,
        targetValue: Double?,
        warningThresholdValue: Double?,
        direction: IndicatorDirection,
        unitOfMeasurement: String
    ): PerformanceEvaluationResult {
        if (targetValue == null) {
            return PerformanceEvaluationResult(
                status = PerformanceStatus.NO_TARGET,
                varianceFromTarget = null,
                attainmentPercentage = null,
                explanation = "No formal target configured for this reporting period (${formatMetricValue(actualValue, unitOfMeasurement)})."
            )
        }
        val warning = warningThresholdValue ?: targetValue
        val variance = actualValue - targetValue
        val attainment = when (direction) {
            IndicatorDirection.HIGHER_IS_BETTER -> when {
                targetValue > 0.0 -> ((actualValue / targetValue) * 1000.0).roundToInt() / 10.0
                targetValue == 0.0 && actualValue >= 0.0 -> 100.0
                else -> null
            }
            IndicatorDirection.LOWER_IS_BETTER -> when {
                actualValue == 0.0 -> 100.0
                actualValue > 0.0 && targetValue >= 0.0 ->
                    (((targetValue / actualValue) * 1000.0).roundToInt() / 10.0).coerceAtMost(200.0)
                else -> null
            }
        }

        val status = when (direction) {
            IndicatorDirection.HIGHER_IS_BETTER -> when {
                actualValue > targetValue * 1.05 -> PerformanceStatus.EXCEEDED
                actualValue >= targetValue -> PerformanceStatus.ON_TRACK
                actualValue >= minOf(warning, targetValue) -> PerformanceStatus.AT_RISK
                else -> PerformanceStatus.OFF_TRACK
            }
            IndicatorDirection.LOWER_IS_BETTER -> when {
                actualValue < targetValue * 0.90 -> PerformanceStatus.EXCEEDED
                actualValue <= targetValue -> PerformanceStatus.ON_TRACK
                actualValue <= maxOf(warning, targetValue) -> PerformanceStatus.AT_RISK
                else -> PerformanceStatus.OFF_TRACK
            }
        }

        val signedVariance = if (variance >= 0) {
            "+${formatNumber(variance)}"
        } else {
            "-${formatNumber(abs(variance))}"
        }
        val explanation = "${direction.displayLabel}: Actual ${formatNumber(actualValue)} vs Target ${formatNumber(targetValue)} " +
            "(Warning ${formatNumber(warning)}, Variance $signedVariance $unitOfMeasurement) -> ${status.displayLabel}"

        return PerformanceEvaluationResult(
            status = status,
            varianceFromTarget = ((variance * 100.0).roundToInt() / 100.0),
            attainmentPercentage = attainment,
            explanation = explanation
        )
    }

    fun formatNumber(value: Double): String {
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    fun formatMetricValue(value: Double, unitOfMeasurement: String): String =
        "${formatNumber(value)} ${unitOfMeasurement.trim()}".trim()
}

data class ComplianceDepartmentOption(
    val departmentId: Long,
    val name: String
)

data class ComplianceEmployeeOption(
    val userId: Long,
    val fullName: String,
    val roleLabel: String
)

data class DepartmentPerformanceSummaryItem(
    val departmentId: Long,
    val departmentName: String,
    val totalRequirements: Int,
    val compliantRequirements: Int,
    val overdueRequirements: Int,
    val openRisksCount: Int,
    val highOrCriticalRisksCount: Int,
    val openCorrectiveActionsCount: Int,
    val overdueCorrectiveActionsCount: Int,
    val indicatorsCount: Int,
    val onTrackOrExceededIndicatorsCount: Int,
    val complianceRatePercent: Int
)

data class ComplianceDashboardSummary(
    val totalRequirements: Int = 0,
    val compliantCount: Int = 0,
    val outstandingRequirementsCount: Int = 0,
    val pendingReviewRequirementsCount: Int = 0,
    val dueSoonRequirementsCount: Int = 0,
    val overdueRequirementsCount: Int = 0,
    val totalRisksCount: Int = 0,
    val openRisksCount: Int = 0,
    val highOrCriticalOpenRisksCount: Int = 0,
    val overdueRiskReviewsCount: Int = 0,
    val openCorrectiveActionsCount: Int = 0,
    val overdueCorrectiveActionsCount: Int = 0,
    val awaitingActionClosureCount: Int = 0,
    val totalIndicatorsCount: Int = 0,
    val onTrackIndicatorsCount: Int = 0,
    val offTrackOrAtRiskIndicatorsCount: Int = 0,
    val demonstrationResultsCount: Int = 0,
    val actualVerifiedResultsCount: Int = 0,
    val estimatedResultsCount: Int = 0,
    val departmentSummaries: List<DepartmentPerformanceSummaryItem> = emptyList()
)

data class ComplianceEvidenceSummary(
    val evidenceId: Long,
    val requirementId: Long,
    val title: String,
    val description: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val evidenceStatus: ComplianceEvidenceStatus,
    val isDemonstrationData: Boolean,
    val uploadedByUserId: Long,
    val uploadedByName: String,
    val uploadedAtEpochMillis: Long
)

data class ComplianceReviewRecord(
    val reviewId: Long,
    val requirementId: Long,
    val evidenceId: Long?,
    val reviewerUserId: Long,
    val reviewerName: String,
    val reviewerRoleCode: String,
    val decision: ComplianceReviewDecision,
    val previousStatus: ComplianceRequirementStatus,
    val resultingStatus: ComplianceRequirementStatus,
    val reviewNotes: String,
    val isDemonstrationData: Boolean,
    val reviewedAtEpochMillis: Long
)

data class ComplianceRequirementSummary(
    val requirementId: Long,
    val requirementCode: String,
    val title: String,
    val description: String,
    val policyReference: String,
    val category: String,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val responsibleUserId: Long?,
    val responsibleEmployeeName: String?,
    val dueDateEpochDay: Long,
    val evidenceRequirements: String,
    val status: ComplianceRequirementStatus,
    val isOverdue: Boolean,
    val isDueSoon: Boolean,
    val evidenceCount: Int,
    val pendingEvidenceCount: Int,
    val reviewsCount: Int,
    val correctiveActionsCount: Int,
    val lastReviewedAtEpochMillis: Long?,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class ComplianceRequirementDetailRecord(
    val summary: ComplianceRequirementSummary,
    val evidenceList: List<ComplianceEvidenceSummary>,
    val reviews: List<ComplianceReviewRecord>,
    val linkedActions: List<CorrectiveActionSummary>
)

data class RiskMitigationRecord(
    val mitigationId: Long,
    val riskId: Long,
    val controlTitle: String,
    val actionPlan: String,
    val ownerUserId: Long?,
    val ownerName: String?,
    val targetDateEpochDay: Long,
    val mitigationStatus: RiskMitigationStatus,
    val effectivenessNote: String?,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class RiskReviewRecord(
    val riskReviewId: Long,
    val riskId: Long,
    val reviewerUserId: Long,
    val reviewerName: String,
    val reviewerRoleCode: String,
    val previousRating: RiskRating,
    val newRating: RiskRating,
    val assessedLikelihood: Int,
    val assessedImpact: Int,
    val assessedScore: Int,
    val scoringMethod: RiskScoringMethod,
    val resultingStatus: RiskStatus,
    val reviewNotes: String,
    val nextReviewDateEpochDay: Long,
    val isDemonstrationData: Boolean,
    val reviewedAtEpochMillis: Long
)

data class RiskSummary(
    val riskId: Long,
    val riskCode: String,
    val title: String,
    val description: String,
    val category: String,
    val likelihood: Int,
    val impact: Int,
    val scoringMethod: RiskScoringMethod,
    val scoreValue: Int,
    val rating: RiskRating,
    val calculationExplanation: String,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val ownerUserId: Long?,
    val ownerName: String?,
    val mitigationSummary: String,
    val reviewDateEpochDay: Long,
    val isReviewOverdue: Boolean,
    val status: RiskStatus,
    val mitigationCount: Int,
    val reviewCount: Int,
    val correctiveActionCount: Int,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class RiskDetailRecord(
    val summary: RiskSummary,
    val mitigations: List<RiskMitigationRecord>,
    val reviews: List<RiskReviewRecord>,
    val linkedActions: List<CorrectiveActionSummary>
)

data class CorrectiveActionSummary(
    val actionId: Long,
    val actionCode: String,
    val complianceRequirementId: Long?,
    val linkedRequirementCode: String?,
    val linkedRequirementTitle: String?,
    val riskId: Long?,
    val linkedRiskCode: String?,
    val linkedRiskTitle: String?,
    val title: String,
    val description: String,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val assignedEmployeeUserId: Long?,
    val assignedEmployeeName: String?,
    val dueDateEpochDay: Long,
    val isOverdue: Boolean,
    val progressPercentage: Int,
    val progressNotes: String,
    val status: CorrectiveActionStatus,
    val evidenceTitle: String?,
    val evidenceFileName: String?,
    val evidenceRelativePath: String?,
    val evidenceMimeType: String?,
    val evidenceSizeBytes: Long?,
    val evidenceUploadedByUserId: Long?,
    val evidenceUploadedByName: String?,
    val evidenceUploadedAtEpochMillis: Long?,
    val evidenceReviewDecision: CorrectiveActionReviewDecision?,
    val evidenceReviewNotes: String?,
    val evidenceReviewedByName: String?,
    val closureNotes: String?,
    val closedByName: String?,
    val closedAtEpochMillis: Long?,
    val historyEntries: List<String>,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class PerformanceEvidenceSummary(
    val evidenceId: Long,
    val resultId: Long,
    val indicatorId: Long,
    val title: String,
    val description: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val isDemonstrationData: Boolean,
    val uploadedByName: String,
    val uploadedAtEpochMillis: Long
)

data class PerformanceTargetSummary(
    val targetId: Long,
    val indicatorId: Long,
    val reportingPeriod: String,
    val targetValue: Double,
    val warningThresholdValue: Double,
    val periodStartEpochDay: Long,
    val periodEndEpochDay: Long,
    val targetRationale: String,
    val isDemonstrationData: Boolean
)

data class PerformanceResultSummary(
    val resultId: Long,
    val indicatorId: Long,
    val targetId: Long?,
    val targetValue: Double?,
    val reportingPeriod: String,
    val actualValue: Double,
    val dataClassification: PerformanceDataClassification,
    val performanceStatus: PerformanceStatus,
    val varianceFromTarget: Double?,
    val attainmentPercentage: Double?,
    val calculationNote: String,
    val isDemonstrationData: Boolean,
    val recordedByName: String,
    val recordedAtEpochMillis: Long,
    val evidenceList: List<PerformanceEvidenceSummary>
)

data class PerformanceIndicatorSummary(
    val indicatorId: Long,
    val indicatorCode: String,
    val title: String,
    val description: String,
    val category: String,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val ownerUserId: Long?,
    val ownerName: String?,
    val unitOfMeasurement: String,
    val direction: IndicatorDirection,
    val reportingFrequency: ReportingFrequency,
    val isActive: Boolean,
    val latestTarget: PerformanceTargetSummary?,
    val latestResult: PerformanceResultSummary?,
    val targetsCount: Int,
    val resultsCount: Int,
    val evidenceCount: Int,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class PerformanceIndicatorDetailRecord(
    val summary: PerformanceIndicatorSummary,
    val targets: List<PerformanceTargetSummary>,
    val results: List<PerformanceResultSummary>
)

data class ComplianceReportsBundle(
    val generatedAtEpochMillis: Long,
    val activeScoringConfig: RiskScoringConfig,
    val totalRequirements: Int,
    val compliantRequirements: Int,
    val pendingReviewRequirements: Int,
    val nonCompliantRequirements: Int,
    val openRequirements: Int,
    val exemptRequirements: Int,
    val overdueRequirements: List<ComplianceRequirementSummary>,
    val upcomingDeadlines: List<ComplianceRequirementSummary>,
    val criticalRisksCount: Int,
    val highRisksCount: Int,
    val mediumRisksCount: Int,
    val lowRisksCount: Int,
    val openRisks: List<RiskSummary>,
    val overdueRiskReviews: List<RiskSummary>,
    val openCorrectiveActions: List<CorrectiveActionSummary>,
    val overdueCorrectiveActions: List<CorrectiveActionSummary>,
    val closedCorrectiveActions: List<CorrectiveActionSummary>,
    val departmentPerformanceReports: List<DepartmentPerformanceSummaryItem>,
    val indicatorsWithLatestResults: List<PerformanceIndicatorSummary>,
    val actualVerifiedCount: Int,
    val estimatedCount: Int,
    val demonstrationCount: Int
)
