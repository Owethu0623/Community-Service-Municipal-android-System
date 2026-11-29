package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.ComplianceEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplianceRequirementEntity
import com.municipal.msmp.data.local.entity.ComplianceReviewEntity
import com.municipal.msmp.data.local.entity.CorrectiveActionEntity
import com.municipal.msmp.data.local.entity.PerformanceEvidenceEntity
import com.municipal.msmp.data.local.entity.PerformanceIndicatorEntity
import com.municipal.msmp.data.local.entity.PerformanceResultEntity
import com.municipal.msmp.data.local.entity.PerformanceTargetEntity
import com.municipal.msmp.data.local.entity.RiskEntity
import com.municipal.msmp.data.local.entity.RiskMitigationEntity
import com.municipal.msmp.data.local.entity.RiskReviewEntity
import com.municipal.msmp.data.local.relation.ComplianceRequirementWithDetailsRelation
import com.municipal.msmp.data.local.relation.CorrectiveActionWithDetailsRelation
import com.municipal.msmp.data.local.relation.PerformanceIndicatorWithDetailsRelation
import com.municipal.msmp.data.local.relation.RiskWithDetailsRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplianceRiskPerformanceDao {

    // Compliance Register
    @Transaction
    @Query("SELECT * FROM compliance_requirements ORDER BY due_date_epoch_day ASC, requirementId DESC")
    fun observeAllComplianceRequirements(): Flow<List<ComplianceRequirementWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM compliance_requirements WHERE requirementId = :requirementId LIMIT 1")
    fun observeComplianceRequirementById(requirementId: Long): Flow<ComplianceRequirementWithDetailsRelation?>

    @Transaction
    @Query("SELECT * FROM compliance_requirements WHERE requirementId = :requirementId LIMIT 1")
    suspend fun getComplianceRequirementWithDetailsById(requirementId: Long): ComplianceRequirementWithDetailsRelation?

    @Query("SELECT * FROM compliance_requirements WHERE requirementId = :requirementId LIMIT 1")
    suspend fun getComplianceRequirementById(requirementId: Long): ComplianceRequirementEntity?

    @Query("SELECT * FROM compliance_requirements WHERE requirement_code = :code LIMIT 1")
    suspend fun getComplianceRequirementByCode(code: String): ComplianceRequirementEntity?

    @Query("SELECT COUNT(*) FROM compliance_requirements")
    suspend fun getRequirementCount(): Int

    @Query("SELECT MAX(requirementId) FROM compliance_requirements")
    suspend fun getMaxRequirementId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplianceRequirementStrict(entity: ComplianceRequirementEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertComplianceRequirementIgnore(entity: ComplianceRequirementEntity): Long

    @Update
    suspend fun updateComplianceRequirement(entity: ComplianceRequirementEntity)

    // Compliance Evidence & Reviews (preserved history)
    @Query("SELECT * FROM compliance_evidence WHERE evidenceId = :evidenceId LIMIT 1")
    suspend fun getComplianceEvidenceById(evidenceId: Long): ComplianceEvidenceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplianceEvidenceStrict(entity: ComplianceEvidenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertComplianceEvidenceIgnore(entity: ComplianceEvidenceEntity): Long

    @Update
    suspend fun updateComplianceEvidence(entity: ComplianceEvidenceEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplianceReviewStrict(entity: ComplianceReviewEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertComplianceReviewIgnore(entity: ComplianceReviewEntity): Long

    // Risk Register, Mitigations & Reviews
    @Transaction
    @Query("SELECT * FROM risks ORDER BY score_value DESC, review_date_epoch_day ASC, riskId DESC")
    fun observeAllRisks(): Flow<List<RiskWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM risks WHERE riskId = :riskId LIMIT 1")
    fun observeRiskById(riskId: Long): Flow<RiskWithDetailsRelation?>

    @Transaction
    @Query("SELECT * FROM risks WHERE riskId = :riskId LIMIT 1")
    suspend fun getRiskWithDetailsById(riskId: Long): RiskWithDetailsRelation?

    @Query("SELECT * FROM risks WHERE riskId = :riskId LIMIT 1")
    suspend fun getRiskById(riskId: Long): RiskEntity?

    @Query("SELECT * FROM risks WHERE risk_code = :riskCode LIMIT 1")
    suspend fun getRiskByCode(riskCode: String): RiskEntity?

    @Query("SELECT * FROM risks")
    suspend fun getAllRiskEntities(): List<RiskEntity>

    @Query("SELECT MAX(riskId) FROM risks")
    suspend fun getMaxRiskId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRiskStrict(entity: RiskEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRiskIgnore(entity: RiskEntity): Long

    @Update
    suspend fun updateRisk(entity: RiskEntity)

    @Query("SELECT * FROM risk_mitigations WHERE mitigationId = :mitigationId LIMIT 1")
    suspend fun getRiskMitigationById(mitigationId: Long): RiskMitigationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRiskMitigationStrict(entity: RiskMitigationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRiskMitigationIgnore(entity: RiskMitigationEntity): Long

    @Update
    suspend fun updateRiskMitigation(entity: RiskMitigationEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRiskReviewStrict(entity: RiskReviewEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRiskReviewIgnore(entity: RiskReviewEntity): Long

    // Corrective Actions
    @Transaction
    @Query("SELECT * FROM corrective_actions ORDER BY due_date_epoch_day ASC, actionId DESC")
    fun observeAllCorrectiveActions(): Flow<List<CorrectiveActionWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM corrective_actions WHERE actionId = :actionId LIMIT 1")
    suspend fun getCorrectiveActionWithDetailsById(actionId: Long): CorrectiveActionWithDetailsRelation?

    @Query("SELECT * FROM corrective_actions WHERE actionId = :actionId LIMIT 1")
    suspend fun getCorrectiveActionById(actionId: Long): CorrectiveActionEntity?

    @Query("SELECT * FROM corrective_actions WHERE action_code = :actionCode LIMIT 1")
    suspend fun getCorrectiveActionByCode(actionCode: String): CorrectiveActionEntity?

    @Query("SELECT MAX(actionId) FROM corrective_actions")
    suspend fun getMaxActionId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCorrectiveActionStrict(entity: CorrectiveActionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCorrectiveActionIgnore(entity: CorrectiveActionEntity): Long

    @Update
    suspend fun updateCorrectiveAction(entity: CorrectiveActionEntity)

    // Performance Indicators, Targets, Results & Evidence
    @Transaction
    @Query("SELECT * FROM performance_indicators ORDER BY indicator_code ASC, indicatorId DESC")
    fun observeAllPerformanceIndicators(): Flow<List<PerformanceIndicatorWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM performance_indicators WHERE indicatorId = :indicatorId LIMIT 1")
    fun observePerformanceIndicatorById(indicatorId: Long): Flow<PerformanceIndicatorWithDetailsRelation?>

    @Query("SELECT * FROM performance_indicators WHERE indicatorId = :indicatorId LIMIT 1")
    suspend fun getPerformanceIndicatorById(indicatorId: Long): PerformanceIndicatorEntity?

    @Query("SELECT * FROM performance_indicators WHERE indicator_code = :indicatorCode LIMIT 1")
    suspend fun getPerformanceIndicatorByCode(indicatorCode: String): PerformanceIndicatorEntity?

    @Query("SELECT MAX(indicatorId) FROM performance_indicators")
    suspend fun getMaxIndicatorId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPerformanceIndicatorStrict(entity: PerformanceIndicatorEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPerformanceIndicatorIgnore(entity: PerformanceIndicatorEntity): Long

    @Update
    suspend fun updatePerformanceIndicator(entity: PerformanceIndicatorEntity)

    @Query("SELECT * FROM performance_targets WHERE indicator_id = :indicatorId AND reporting_period = :reportingPeriod LIMIT 1")
    suspend fun getTargetForIndicatorAndPeriod(indicatorId: Long, reportingPeriod: String): PerformanceTargetEntity?

    @Query("SELECT * FROM performance_targets WHERE targetId = :targetId LIMIT 1")
    suspend fun getTargetById(targetId: Long): PerformanceTargetEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPerformanceTargetStrict(entity: PerformanceTargetEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPerformanceTargetIgnore(entity: PerformanceTargetEntity): Long

    @Update
    suspend fun updatePerformanceTarget(entity: PerformanceTargetEntity)

    @Query("SELECT * FROM performance_results WHERE resultId = :resultId LIMIT 1")
    suspend fun getPerformanceResultById(resultId: Long): PerformanceResultEntity?

    @Query("SELECT * FROM performance_results WHERE target_id = :targetId")
    suspend fun getResultsForTarget(targetId: Long): List<PerformanceResultEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPerformanceResultStrict(entity: PerformanceResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPerformanceResultIgnore(entity: PerformanceResultEntity): Long

    @Update
    suspend fun updatePerformanceResult(entity: PerformanceResultEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPerformanceEvidenceStrict(entity: PerformanceEvidenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPerformanceEvidenceIgnore(entity: PerformanceEvidenceEntity): Long
}
