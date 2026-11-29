package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.MunicipalProjectEntity
import com.municipal.msmp.data.local.entity.MunicipalSuburbEntity
import com.municipal.msmp.data.local.entity.MunicipalWardEntity
import com.municipal.msmp.data.local.entity.ProjectActivityEntity
import com.municipal.msmp.data.local.entity.ProjectAssignmentEntity
import com.municipal.msmp.data.local.entity.ProjectAttachmentEntity
import com.municipal.msmp.data.local.entity.ProjectBudgetEntity
import com.municipal.msmp.data.local.entity.ProjectExpenditureEntity
import com.municipal.msmp.data.local.entity.ProjectMilestoneEntity
import com.municipal.msmp.data.local.entity.ProjectPhaseEntity
import com.municipal.msmp.data.local.entity.ProjectProgressUpdateEntity
import com.municipal.msmp.data.local.entity.ProjectRiskEntity
import com.municipal.msmp.data.local.entity.UserEntity

data class MunicipalProjectWithDetails(
    @Embedded val project: MunicipalProjectEntity,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,

    @Relation(
        parentColumn = "project_manager_user_id",
        entityColumn = "userId"
    )
    val projectManager: UserEntity?,

    @Relation(
        parentColumn = "ward_id",
        entityColumn = "wardId"
    )
    val ward: MunicipalWardEntity?,

    @Relation(
        parentColumn = "suburb_id",
        entityColumn = "suburbId"
    )
    val suburb: MunicipalSuburbEntity?,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val phases: List<ProjectPhaseEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val activities: List<ProjectActivityEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val milestones: List<ProjectMilestoneEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val progressUpdates: List<ProjectProgressUpdateEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val risks: List<ProjectRiskEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val budgets: List<ProjectBudgetEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val expenditures: List<ProjectExpenditureEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val attachments: List<ProjectAttachmentEntity>,

    @Relation(
        parentColumn = "projectId",
        entityColumn = "project_id"
    )
    val assignments: List<ProjectAssignmentEntity>
)
