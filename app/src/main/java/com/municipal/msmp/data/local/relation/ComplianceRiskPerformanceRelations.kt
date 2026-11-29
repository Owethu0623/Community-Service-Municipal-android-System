package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.ComplianceEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplianceRequirementEntity
import com.municipal.msmp.data.local.entity.ComplianceReviewEntity
import com.municipal.msmp.data.local.entity.CorrectiveActionEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.PerformanceEvidenceEntity
import com.municipal.msmp.data.local.entity.PerformanceIndicatorEntity
import com.municipal.msmp.data.local.entity.PerformanceResultEntity
import com.municipal.msmp.data.local.entity.PerformanceTargetEntity
import com.municipal.msmp.data.local.entity.RiskEntity
import com.municipal.msmp.data.local.entity.RiskMitigationEntity
import com.municipal.msmp.data.local.entity.RiskReviewEntity
import com.municipal.msmp.data.local.entity.UserEntity

data class ComplianceRequirementWithDetailsRelation(
    @Embedded val requirement: ComplianceRequirementEntity,
    @Relation(
        parentColumn = "responsible_department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "responsible_user_id",
        entityColumn = "userId"
    )
    val responsibleUser: UserEntity?,
    @Relation(
        parentColumn = "requirementId",
        entityColumn = "requirement_id"
    )
    val evidenceList: List<ComplianceEvidenceEntity>,
    @Relation(
        parentColumn = "requirementId",
        entityColumn = "requirement_id"
    )
    val reviews: List<ComplianceReviewEntity>,
    @Relation(
        parentColumn = "requirementId",
        entityColumn = "compliance_requirement_id"
    )
    val correctiveActions: List<CorrectiveActionEntity>
)

data class RiskWithDetailsRelation(
    @Embedded val risk: RiskEntity,
    @Relation(
        parentColumn = "responsible_department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "owner_user_id",
        entityColumn = "userId"
    )
    val ownerUser: UserEntity?,
    @Relation(
        parentColumn = "riskId",
        entityColumn = "risk_id"
    )
    val mitigations: List<RiskMitigationEntity>,
    @Relation(
        parentColumn = "riskId",
        entityColumn = "risk_id"
    )
    val reviews: List<RiskReviewEntity>,
    @Relation(
        parentColumn = "riskId",
        entityColumn = "risk_id"
    )
    val correctiveActions: List<CorrectiveActionEntity>
)

data class CorrectiveActionWithDetailsRelation(
    @Embedded val action: CorrectiveActionEntity,
    @Relation(
        parentColumn = "responsible_department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "assigned_employee_user_id",
        entityColumn = "userId"
    )
    val assignedEmployee: UserEntity?,
    @Relation(
        parentColumn = "compliance_requirement_id",
        entityColumn = "requirementId"
    )
    val linkedRequirement: ComplianceRequirementEntity?,
    @Relation(
        parentColumn = "risk_id",
        entityColumn = "riskId"
    )
    val linkedRisk: RiskEntity?
)

data class PerformanceResultWithEvidenceRelation(
    @Embedded val result: PerformanceResultEntity,
    @Relation(
        parentColumn = "resultId",
        entityColumn = "result_id"
    )
    val evidenceList: List<PerformanceEvidenceEntity>
)

data class PerformanceIndicatorWithDetailsRelation(
    @Embedded val indicator: PerformanceIndicatorEntity,
    @Relation(
        parentColumn = "responsible_department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "owner_user_id",
        entityColumn = "userId"
    )
    val ownerUser: UserEntity?,
    @Relation(
        parentColumn = "indicatorId",
        entityColumn = "indicator_id"
    )
    val targets: List<PerformanceTargetEntity>,
    @Relation(
        entity = PerformanceResultEntity::class,
        parentColumn = "indicatorId",
        entityColumn = "indicator_id"
    )
    val results: List<PerformanceResultWithEvidenceRelation>
)
