package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.MunicipalProjectEntity
import com.municipal.msmp.data.local.entity.ProjectActivityEntity
import com.municipal.msmp.data.local.entity.ProjectAssignmentEntity
import com.municipal.msmp.data.local.entity.ProjectAttachmentEntity
import com.municipal.msmp.data.local.entity.ProjectBudgetEntity
import com.municipal.msmp.data.local.entity.ProjectExpenditureEntity
import com.municipal.msmp.data.local.entity.ProjectMilestoneEntity
import com.municipal.msmp.data.local.entity.ProjectPhaseEntity
import com.municipal.msmp.data.local.entity.ProjectProgressUpdateEntity
import com.municipal.msmp.data.local.entity.ProjectRiskEntity
import com.municipal.msmp.data.local.relation.MunicipalProjectWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    // Projects
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProjectStrict(project: MunicipalProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProjectIgnore(project: MunicipalProjectEntity): Long

    @Update
    suspend fun updateProject(project: MunicipalProjectEntity): Int

    @Query("SELECT COUNT(*) FROM municipal_projects")
    suspend fun countProjects(): Int

    @Query("SELECT MAX(projectId) FROM municipal_projects")
    suspend fun getMaxProjectId(): Long?

    @Query("SELECT * FROM municipal_projects WHERE projectId = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: Long): MunicipalProjectEntity?

    @Query("SELECT * FROM municipal_projects WHERE LOWER(project_reference) = LOWER(:reference) LIMIT 1")
    suspend fun getProjectByReference(reference: String): MunicipalProjectEntity?

    @Transaction
    @Query("SELECT * FROM municipal_projects ORDER BY updated_at_epoch_millis DESC, projectId DESC")
    fun observeAllProjectsWithDetails(): Flow<List<MunicipalProjectWithDetails>>

    @Transaction
    @Query(
        "SELECT * FROM municipal_projects WHERE is_published_to_citizens = 1 ORDER BY updated_at_epoch_millis DESC, projectId DESC"
    )
    fun observePublishedProjectsWithDetails(): Flow<List<MunicipalProjectWithDetails>>

    @Transaction
    @Query("SELECT * FROM municipal_projects WHERE projectId = :projectId LIMIT 1")
    fun observeProjectWithDetailsById(projectId: Long): Flow<MunicipalProjectWithDetails?>

    @Transaction
    @Query("SELECT * FROM municipal_projects WHERE projectId = :projectId LIMIT 1")
    suspend fun getProjectWithDetailsById(projectId: Long): MunicipalProjectWithDetails?

    // Phases
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPhaseStrict(phase: ProjectPhaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPhaseIgnore(phase: ProjectPhaseEntity): Long

    @Update
    suspend fun updatePhase(phase: ProjectPhaseEntity): Int

    @Query("SELECT * FROM project_phases WHERE phaseId = :phaseId LIMIT 1")
    suspend fun getPhaseById(phaseId: Long): ProjectPhaseEntity?

    @Query("SELECT * FROM project_phases WHERE project_id = :projectId ORDER BY phase_order ASC, phaseId ASC")
    suspend fun getPhasesForProject(projectId: Long): List<ProjectPhaseEntity>

    // Activities
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertActivityStrict(activity: ProjectActivityEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertActivityIgnore(activity: ProjectActivityEntity): Long

    @Update
    suspend fun updateActivity(activity: ProjectActivityEntity): Int

    @Query("SELECT * FROM project_activities WHERE activityId = :activityId LIMIT 1")
    suspend fun getActivityById(activityId: Long): ProjectActivityEntity?

    @Query("SELECT * FROM project_activities WHERE project_id = :projectId ORDER BY start_date_epoch_day ASC, activityId ASC")
    suspend fun getActivitiesForProject(projectId: Long): List<ProjectActivityEntity>

    // Milestones
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMilestoneStrict(milestone: ProjectMilestoneEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMilestoneIgnore(milestone: ProjectMilestoneEntity): Long

    @Update
    suspend fun updateMilestone(milestone: ProjectMilestoneEntity): Int

    @Query("SELECT * FROM project_milestones WHERE milestoneId = :milestoneId LIMIT 1")
    suspend fun getMilestoneById(milestoneId: Long): ProjectMilestoneEntity?

    @Query("SELECT * FROM project_milestones WHERE project_id = :projectId ORDER BY target_date_epoch_day ASC, milestoneId ASC")
    suspend fun getMilestonesForProject(projectId: Long): List<ProjectMilestoneEntity>

    // Progress Updates
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProgressUpdateStrict(update: ProjectProgressUpdateEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressUpdateIgnore(update: ProjectProgressUpdateEntity): Long

    @Query("SELECT * FROM project_progress_updates WHERE project_id = :projectId ORDER BY recorded_at_epoch_millis DESC, updateId DESC")
    suspend fun getProgressUpdatesForProject(projectId: Long): List<ProjectProgressUpdateEntity>

    // Risks
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRiskStrict(risk: ProjectRiskEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRiskIgnore(risk: ProjectRiskEntity): Long

    @Update
    suspend fun updateRisk(risk: ProjectRiskEntity): Int

    @Query("SELECT * FROM project_risks WHERE riskId = :riskId LIMIT 1")
    suspend fun getRiskById(riskId: Long): ProjectRiskEntity?

    // Budgets
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBudgetStrict(budget: ProjectBudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBudgetIgnore(budget: ProjectBudgetEntity): Long

    @Update
    suspend fun updateBudget(budget: ProjectBudgetEntity): Int

    @Query("SELECT * FROM project_budgets WHERE budgetId = :budgetId LIMIT 1")
    suspend fun getBudgetById(budgetId: Long): ProjectBudgetEntity?

    @Query("SELECT * FROM project_budgets WHERE project_id = :projectId ORDER BY updated_at_epoch_millis DESC, budgetId DESC")
    suspend fun getBudgetsForProject(projectId: Long): List<ProjectBudgetEntity>

    // Expenditures
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertExpenditureStrict(expenditure: ProjectExpenditureEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertExpenditureIgnore(expenditure: ProjectExpenditureEntity): Long

    @Query("SELECT * FROM project_expenditures WHERE LOWER(expenditure_reference) = LOWER(:reference) LIMIT 1")
    suspend fun getExpenditureByReference(reference: String): ProjectExpenditureEntity?

    @Query("SELECT MAX(expenditureId) FROM project_expenditures")
    suspend fun getMaxExpenditureId(): Long?

    @Query("SELECT * FROM project_expenditures WHERE project_id = :projectId ORDER BY incurred_epoch_day DESC, expenditureId DESC")
    suspend fun getExpendituresForProject(projectId: Long): List<ProjectExpenditureEntity>

    // Attachments
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttachmentStrict(attachment: ProjectAttachmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAttachmentIgnore(attachment: ProjectAttachmentEntity): Long

    @Query("SELECT * FROM project_attachments WHERE project_id = :projectId ORDER BY uploaded_at_epoch_millis DESC, attachmentId DESC")
    suspend fun getAttachmentsForProject(projectId: Long): List<ProjectAttachmentEntity>

    // Assignments
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssignmentStrict(assignment: ProjectAssignmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssignmentIgnore(assignment: ProjectAssignmentEntity): Long

    @Update
    suspend fun updateAssignment(assignment: ProjectAssignmentEntity): Int

    @Query("SELECT * FROM project_assignments WHERE project_id = :projectId AND is_active = 1")
    suspend fun getActiveAssignmentsForProject(projectId: Long): List<ProjectAssignmentEntity>
}
