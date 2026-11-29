package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplianceDashboardSummary
import com.municipal.msmp.domain.model.ComplianceDepartmentOption
import com.municipal.msmp.domain.model.ComplianceEmployeeOption
import com.municipal.msmp.domain.model.ComplianceReportsBundle
import com.municipal.msmp.domain.model.ComplianceRequirementDetailRecord
import com.municipal.msmp.domain.model.ComplianceRequirementStatus
import com.municipal.msmp.domain.model.ComplianceRequirementSummary
import com.municipal.msmp.domain.model.ComplianceReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.CorrectiveActionSummary
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceIndicatorDetailRecord
import com.municipal.msmp.domain.model.PerformanceIndicatorSummary
import com.municipal.msmp.domain.model.ReportingFrequency
import com.municipal.msmp.domain.model.RiskDetailRecord
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.domain.model.RiskSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

sealed interface ComplianceMutationResult<out T> {
    data class Success<T>(val data: T, val message: String) : ComplianceMutationResult<T>
    data class Failure(val message: String) : ComplianceMutationResult<Nothing>
}

interface ComplianceRiskPerformanceRepository {
    val riskScoringConfig: StateFlow<RiskScoringConfig>

    fun observeDashboardSummary(actor: AuthenticatedUser?): Flow<ComplianceDashboardSummary>
    fun observeComplianceRequirements(): Flow<List<ComplianceRequirementSummary>>
    fun observeComplianceRequirementDetail(requirementId: Long): Flow<ComplianceRequirementDetailRecord?>
    fun observeRisks(): Flow<List<RiskSummary>>
    fun observeRiskDetail(riskId: Long): Flow<RiskDetailRecord?>
    fun observeCorrectiveActions(): Flow<List<CorrectiveActionSummary>>
    fun observePerformanceIndicators(): Flow<List<PerformanceIndicatorSummary>>
    fun observePerformanceIndicatorDetail(indicatorId: Long): Flow<PerformanceIndicatorDetailRecord?>
    fun observeComplianceReports(): Flow<ComplianceReportsBundle>
    fun observeDepartmentOptions(): Flow<List<ComplianceDepartmentOption>>
    fun observeEmployeeOptions(): Flow<List<ComplianceEmployeeOption>>

    suspend fun saveComplianceRequirement(
        editRequirementId: Long?,
        title: String,
        description: String,
        policyReference: String,
        category: String,
        responsibleDepartmentId: Long,
        responsibleUserId: Long?,
        dueDateEpochDay: Long,
        evidenceRequirements: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun submitComplianceEvidence(
        requirementId: Long,
        title: String,
        description: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun reviewComplianceRequirement(
        requirementId: Long,
        evidenceId: Long?,
        decision: ComplianceReviewDecision,
        reviewNotes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun updateRiskScoringConfig(
        newConfig: RiskScoringConfig,
        recalculateOpenRisks: Boolean,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Int>

    suspend fun saveRisk(
        editRiskId: Long?,
        title: String,
        description: String,
        category: String,
        likelihood: Int,
        impact: Int,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        mitigationSummary: String,
        reviewDateEpochDay: Long,
        status: RiskStatus,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun addOrUpdateRiskMitigation(
        riskId: Long,
        editMitigationId: Long?,
        controlTitle: String,
        actionPlan: String,
        ownerUserId: Long?,
        targetDateEpochDay: Long,
        mitigationStatus: RiskMitigationStatus,
        effectivenessNote: String?,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun recordRiskReview(
        riskId: Long,
        assessedLikelihood: Int,
        assessedImpact: Int,
        resultingStatus: RiskStatus,
        reviewNotes: String,
        nextReviewDateEpochDay: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun createCorrectiveAction(
        complianceRequirementId: Long?,
        riskId: Long?,
        title: String,
        description: String,
        responsibleDepartmentId: Long,
        assignedEmployeeUserId: Long?,
        dueDateEpochDay: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun updateCorrectiveActionProgress(
        actionId: Long,
        progressPercentage: Int,
        progressNotes: String,
        newStatus: CorrectiveActionStatus?,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit>

    suspend fun submitCorrectiveActionEvidence(
        actionId: Long,
        evidenceTitle: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        notes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit>

    suspend fun reviewAndCloseCorrectiveAction(
        actionId: Long,
        decision: CorrectiveActionReviewDecision,
        reviewAndClosureNotes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit>

    suspend fun createPerformanceIndicator(
        title: String,
        description: String,
        category: String,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        unitOfMeasurement: String,
        direction: IndicatorDirection,
        reportingFrequency: ReportingFrequency,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun setPerformanceTarget(
        indicatorId: Long,
        reportingPeriod: String,
        targetValue: Double,
        warningThresholdValue: Double,
        periodStartEpochDay: Long,
        periodEndEpochDay: Long,
        targetRationale: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun recordPerformanceResult(
        indicatorId: Long,
        reportingPeriod: String,
        actualValue: Double,
        dataClassification: PerformanceDataClassification,
        calculationNote: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>

    suspend fun attachPerformanceEvidence(
        resultId: Long,
        title: String,
        description: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long>
}
