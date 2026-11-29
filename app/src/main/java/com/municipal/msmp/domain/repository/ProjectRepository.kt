package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AddProjectActivityInput
import com.municipal.msmp.domain.model.AddProjectAssignmentInput
import com.municipal.msmp.domain.model.AddProjectMilestoneInput
import com.municipal.msmp.domain.model.AddProjectPhaseInput
import com.municipal.msmp.domain.model.MunicipalProjectDetail
import com.municipal.msmp.domain.model.MunicipalProjectSummary
import com.municipal.msmp.domain.model.ProjectActionResult
import com.municipal.msmp.domain.model.ProjectActivityStatus
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectDashboardSummary
import com.municipal.msmp.domain.model.ProjectDepartmentOption
import com.municipal.msmp.domain.model.ProjectFinancialPortfolioSummary
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectPhaseStatus
import com.municipal.msmp.domain.model.ProjectRiskStatus
import com.municipal.msmp.domain.model.ProjectSuburbOption
import com.municipal.msmp.domain.model.ProjectUserOption
import com.municipal.msmp.domain.model.ProjectWardOption
import com.municipal.msmp.domain.model.PublicMunicipalProjectRecord
import com.municipal.msmp.domain.model.RecordProjectExpenditureInput
import com.municipal.msmp.domain.model.RecordProjectProgressInput
import com.municipal.msmp.domain.model.SaveProjectBudgetInput
import com.municipal.msmp.domain.model.SaveProjectInput
import com.municipal.msmp.domain.model.SaveProjectRiskInput
import com.municipal.msmp.domain.model.StagedProjectAttachmentInput
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {

    suspend fun ensureSeeded()

    fun observeDashboardSummary(): Flow<ProjectDashboardSummary>

    fun observeAllProjects(): Flow<List<MunicipalProjectSummary>>

    fun observeProjectDetail(projectId: Long): Flow<MunicipalProjectDetail?>

    fun observeFinancialPortfolio(): Flow<ProjectFinancialPortfolioSummary>

    fun observePublishedCitizenProjects(): Flow<List<PublicMunicipalProjectRecord>>

    suspend fun getFormReferenceOptions(): ProjectFormReferenceOptions

    suspend fun saveProject(actorUserId: Long, input: SaveProjectInput): ProjectActionResult

    suspend fun addPhase(actorUserId: Long, input: AddProjectPhaseInput): ProjectActionResult

    suspend fun updatePhaseStatus(
        actorUserId: Long,
        phaseId: Long,
        status: ProjectPhaseStatus
    ): ProjectActionResult

    suspend fun addActivity(actorUserId: Long, input: AddProjectActivityInput): ProjectActionResult

    suspend fun updateActivityStatus(
        actorUserId: Long,
        activityId: Long,
        status: ProjectActivityStatus
    ): ProjectActionResult

    suspend fun addMilestone(actorUserId: Long, input: AddProjectMilestoneInput): ProjectActionResult

    suspend fun updateMilestoneStatus(
        actorUserId: Long,
        milestoneId: Long,
        status: ProjectMilestoneStatus,
        verificationNotes: String?
    ): ProjectActionResult

    suspend fun recordProgressUpdate(
        actorUserId: Long,
        input: RecordProjectProgressInput
    ): ProjectActionResult

    suspend fun saveRisk(actorUserId: Long, input: SaveProjectRiskInput): ProjectActionResult

    suspend fun updateRiskStatus(
        actorUserId: Long,
        riskId: Long,
        status: ProjectRiskStatus,
        correctiveAction: String?
    ): ProjectActionResult

    suspend fun saveProjectBudget(actorUserId: Long, input: SaveProjectBudgetInput): ProjectActionResult

    suspend fun recordExpenditure(
        actorUserId: Long,
        input: RecordProjectExpenditureInput
    ): ProjectActionResult

    suspend fun addProjectAttachment(
        actorUserId: Long,
        projectId: Long,
        attachment: StagedProjectAttachmentInput
    ): ProjectActionResult

    suspend fun assignTeamMember(
        actorUserId: Long,
        input: AddProjectAssignmentInput
    ): ProjectActionResult

    suspend fun deactivateTeamAssignment(
        actorUserId: Long,
        assignmentId: Long
    ): ProjectActionResult
}

data class ProjectFormReferenceOptions(
    val departments: List<ProjectDepartmentOption> = emptyList(),
    val staffUsers: List<ProjectUserOption> = emptyList(),
    val wards: List<ProjectWardOption> = emptyList(),
    val suburbs: List<ProjectSuburbOption> = emptyList()
)
