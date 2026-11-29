package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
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
import com.municipal.msmp.data.local.relation.UserWithRoles
import com.municipal.msmp.domain.model.AddProjectActivityInput
import com.municipal.msmp.domain.model.AddProjectAssignmentInput
import com.municipal.msmp.domain.model.AddProjectMilestoneInput
import com.municipal.msmp.domain.model.AddProjectPhaseInput
import com.municipal.msmp.domain.model.MunicipalProjectDetail
import com.municipal.msmp.domain.model.MunicipalProjectSummary
import com.municipal.msmp.domain.model.ProjectActionResult
import com.municipal.msmp.domain.model.ProjectActivityRecord
import com.municipal.msmp.domain.model.ProjectActivityStatus
import com.municipal.msmp.domain.model.ProjectAssignmentRecord
import com.municipal.msmp.domain.model.ProjectAttachmentCategory
import com.municipal.msmp.domain.model.ProjectAttachmentRecord
import com.municipal.msmp.domain.model.ProjectBudgetRecord
import com.municipal.msmp.domain.model.ProjectDashboardSummary
import com.municipal.msmp.domain.model.ProjectDepartmentOption
import com.municipal.msmp.domain.model.ProjectExpenditureCategory
import com.municipal.msmp.domain.model.ProjectExpenditureRecord
import com.municipal.msmp.domain.model.ProjectFinancialPortfolioSummary
import com.municipal.msmp.domain.model.ProjectMilestoneRecord
import com.municipal.msmp.domain.model.ProjectMilestoneStatus
import com.municipal.msmp.domain.model.ProjectPhaseRecord
import com.municipal.msmp.domain.model.ProjectPhaseStatus
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.domain.model.ProjectProgressUpdateRecord
import com.municipal.msmp.domain.model.ProjectRiskLikelihood
import com.municipal.msmp.domain.model.ProjectRiskRecord
import com.municipal.msmp.domain.model.ProjectRiskSeverity
import com.municipal.msmp.domain.model.ProjectRiskStatus
import com.municipal.msmp.domain.model.ProjectStatus
import com.municipal.msmp.domain.model.ProjectSuburbOption
import com.municipal.msmp.domain.model.ProjectTeamRole
import com.municipal.msmp.domain.model.ProjectUserOption
import com.municipal.msmp.domain.model.ProjectWardOption
import com.municipal.msmp.domain.model.PublicMunicipalProjectRecord
import com.municipal.msmp.domain.model.PublicProjectAttachmentItem
import com.municipal.msmp.domain.model.PublicProjectMilestoneItem
import com.municipal.msmp.domain.model.PublicProjectUpdateItem
import com.municipal.msmp.domain.model.RecordProjectExpenditureInput
import com.municipal.msmp.domain.model.RecordProjectProgressInput
import com.municipal.msmp.domain.model.SaveProjectBudgetInput
import com.municipal.msmp.domain.model.SaveProjectInput
import com.municipal.msmp.domain.model.SaveProjectRiskInput
import com.municipal.msmp.domain.model.StagedProjectAttachmentInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.ProjectFormReferenceOptions
import com.municipal.msmp.domain.repository.ProjectRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class ProjectRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : ProjectRepository {

    private val projectDao = database.projectDao()
    private val financeDao = database.financeDao()
    private val userDao = database.userDao()

    override suspend fun ensureSeeded() {
        seeder.seedFoundationIfNeeded()
    }

    override fun observeDashboardSummary(): Flow<ProjectDashboardSummary> =
        combine(
            projectDao.observeAllProjectsWithDetails(),
            userDao.observeAllUsersWithRoles()
        ) { projectsWithDetails, users ->
            val today = LocalDate.now().toEpochDay()
            val usersById = users.associateBy { it.user.userId }
            val summaries = projectsWithDetails.map { it.toSummary(today, usersById) }

            val planned = summaries.count { it.status == ProjectStatus.PLANNED }
            val active = summaries.count { it.status == ProjectStatus.ACTIVE }
            val completed = summaries.count { it.status == ProjectStatus.COMPLETED }
            val onHold = summaries.count { it.status == ProjectStatus.ON_HOLD }
            val delayed = summaries.count { it.isEffectivelyDelayed }
            val attention = summaries.count { it.needsAttention }
            val published = summaries.count { it.isPublishedToCitizens }

            val totalApproved = summaries.sumOf { it.budgetSummary.approvedBudgetCents }
            val totalAllocated = summaries.sumOf { it.budgetSummary.allocatedBudgetCents }
            val totalSpent = summaries.sumOf { it.budgetSummary.recordedExpenditureCents }
            val totalRemaining = totalApproved - totalSpent
            val highCriticalRisks = summaries.sumOf { it.highOrCriticalRisksCount }

            ProjectDashboardSummary(
                totalProjects = summaries.size,
                plannedProjects = planned,
                activeProjects = active,
                completedProjects = completed,
                delayedProjects = delayed,
                onHoldProjects = onHold,
                projectsNeedingAttention = attention,
                publishedCitizenProjects = published,
                totalApprovedBudgetCents = totalApproved,
                totalAllocatedBudgetCents = totalAllocated,
                totalRecordedExpenditureCents = totalSpent,
                totalRemainingBudgetCents = totalRemaining,
                openHighCriticalRisksCount = highCriticalRisks
            )
        }.flowOn(Dispatchers.IO)

    override fun observeAllProjects(): Flow<List<MunicipalProjectSummary>> =
        combine(
            projectDao.observeAllProjectsWithDetails(),
            userDao.observeAllUsersWithRoles()
        ) { projectsWithDetails, users ->
            val today = LocalDate.now().toEpochDay()
            val usersById = users.associateBy { it.user.userId }
            projectsWithDetails.map { it.toSummary(today, usersById) }
        }.flowOn(Dispatchers.IO)

    override fun observeProjectDetail(projectId: Long): Flow<MunicipalProjectDetail?> =
        combine(
            projectDao.observeProjectWithDetailsById(projectId),
            userDao.observeAllUsersWithRoles()
        ) { projectWithDetails, users ->
            if (projectWithDetails == null) {
                null
            } else {
                val today = LocalDate.now().toEpochDay()
                val usersById = users.associateBy { it.user.userId }
                projectWithDetails.toDetail(today, usersById)
            }
        }.flowOn(Dispatchers.IO)

    override fun observeFinancialPortfolio(): Flow<ProjectFinancialPortfolioSummary> =
        combine(
            projectDao.observeAllProjectsWithDetails(),
            userDao.observeAllUsersWithRoles(),
            financeDao.observeRecentAuditLogs(limit = 1000)
        ) { projectsWithDetails, users, auditLogs ->
            val today = LocalDate.now().toEpochDay()
            val usersById = users.associateBy { it.user.userId }
            val summaries = projectsWithDetails.map { it.toSummary(today, usersById) }
            val allExpenditures = projectsWithDetails.flatMap { detail ->
                detail.expenditures
                    .sortedWith(compareByDescending<ProjectExpenditureEntity> { it.incurredEpochDay }.thenByDescending { it.expenditureId })
                    .map { exp ->
                        exp.toRecord(
                            projectReference = detail.project.projectReference,
                            projectTitle = detail.project.title,
                            usersById = usersById
                        )
                    }
            }.sortedWith(compareByDescending<ProjectExpenditureRecord> { it.incurredEpochDay }.thenByDescending { it.expenditureId })

            val projectAuditCount = auditLogs.count { it.entityType == AUDIT_ENTITY_PROJECT_EXPENDITURE }
            val totalApproved = summaries.sumOf { it.budgetSummary.approvedBudgetCents }
            val totalAllocated = summaries.sumOf { it.budgetSummary.allocatedBudgetCents }
            val totalSpent = summaries.sumOf { it.budgetSummary.recordedExpenditureCents }

            ProjectFinancialPortfolioSummary(
                projects = summaries,
                allExpenditures = allExpenditures,
                batch9FinanceAuditCount = projectAuditCount,
                totalApprovedBudgetCents = totalApproved,
                totalAllocatedBudgetCents = totalAllocated,
                totalRecordedExpenditureCents = totalSpent,
                totalRemainingBudgetCents = totalApproved - totalSpent
            )
        }.flowOn(Dispatchers.IO)

    override fun observePublishedCitizenProjects(): Flow<List<PublicMunicipalProjectRecord>> =
        projectDao.observePublishedProjectsWithDetails()
            .combine(userDao.observeAllUsersWithRoles()) { projectsWithDetails, _ ->
                val today = LocalDate.now().toEpochDay()
                projectsWithDetails
                    .filter { it.project.isPublishedToCitizens }
                    .map { detail -> detail.toSanitizedCitizenRecord(today) }
            }
            .flowOn(Dispatchers.IO)

    override suspend fun getFormReferenceOptions(): ProjectFormReferenceOptions =
        withContext(Dispatchers.IO) {
            val departments = database.departmentDao().getActiveDepartments().map {
                ProjectDepartmentOption(
                    departmentId = it.departmentId,
                    departmentCode = it.departmentCode,
                    name = it.name
                )
            }
            val staffUsers = userDao.getAllUsersWithRoles()
                .filter { user ->
                    user.user.isActive && user.roles.any { role ->
                        val rt = UserRoleType.fromCode(role.roleCode)
                        rt != null && rt.isEmployeeRole && rt != UserRoleType.SYSTEM_ADMINISTRATOR
                    }
                }
                .map { user ->
                    val primary = user.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
                        .firstOrNull { it.isEmployeeRole }
                        ?: UserRoleType.TECHNICIAN
                    ProjectUserOption(
                        userId = user.user.userId,
                        fullName = user.user.fullName,
                        email = user.user.email,
                        primaryRoleCode = primary.roleCode
                    )
                }
                .sortedBy { it.fullName }

            val wards = database.gisAssetDao().getActiveWards().map {
                ProjectWardOption(
                    wardId = it.wardId,
                    wardCode = it.wardCode,
                    wardName = it.wardName
                )
            }
            val suburbs = database.gisAssetDao().getActiveSuburbsWithWard().map {
                ProjectSuburbOption(
                    suburbId = it.suburb.suburbId,
                    wardId = it.suburb.wardId,
                    suburbName = it.suburb.suburbName
                )
            }

            ProjectFormReferenceOptions(
                departments = departments,
                staffUsers = staffUsers,
                wards = wards,
                suburbs = suburbs
            )
        }

    override suspend fun saveProject(
        actorUserId: Long,
        input: SaveProjectInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        val roles = actor.activeRoleTypes()
        if (!ProjectPolicy.canManageRegisterAndPlanning(roles)) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Department Managers, or Administrators may register or edit projects.")
        }

        val reference = input.projectReference.trim().uppercase(Locale.US)
        val title = input.title.trim()
        val description = input.description.trim()
        val objectives = input.objectives.trim()
        val location = input.locationSummary.trim()

        if (reference.length < 3) {
            return@withContext ProjectActionResult.Failure("Unique project reference must be at least 3 characters.")
        }
        if (title.length < 3) {
            return@withContext ProjectActionResult.Failure("Project title is required.")
        }
        if (description.length < 5) {
            return@withContext ProjectActionResult.Failure("Project description must be at least 5 characters.")
        }
        if (objectives.isBlank()) {
            return@withContext ProjectActionResult.Failure("Project objectives are required.")
        }
        if (location.isBlank()) {
            return@withContext ProjectActionResult.Failure("Project location summary is required.")
        }
        if (input.plannedCompletionEpochDay < input.startDateEpochDay) {
            return@withContext ProjectActionResult.Failure("Planned completion date cannot precede project start date.")
        }
        if (input.approvedBudgetCents < 0L || input.allocatedBudgetCents < 0L) {
            return@withContext ProjectActionResult.Failure("Budget figures cannot be negative.")
        }
        if (input.allocatedBudgetCents > input.approvedBudgetCents) {
            return@withContext ProjectActionResult.Failure("Allocated budget cannot exceed the approved budget.")
        }

        val department = database.departmentDao().getById(input.departmentId)
            ?: return@withContext ProjectActionResult.Failure("Selected municipal department was not found.")
        if (!department.isActive) {
            return@withContext ProjectActionResult.Failure("Selected department is inactive.")
        }

        val manager = userDao.getUserWithRolesById(input.projectManagerUserId)
            ?: return@withContext ProjectActionResult.Failure("Assigned Project Manager account was not found.")
        if (!manager.user.isActive || manager.roles.none { UserRoleType.fromCode(it.roleCode)?.isEmployeeRole == true }) {
            return@withContext ProjectActionResult.Failure("Project Manager must be an active municipal staff member.")
        }

        val existingByRef = projectDao.getProjectByReference(reference)
        if (existingByRef != null && existingByRef.projectId != input.projectId) {
            return@withContext ProjectActionResult.Failure("Project reference \"$reference\" is already registered.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            if (input.projectId == null) {
                val progressDefault = if (input.status == ProjectStatus.COMPLETED) 100 else 0
                val actualCompletion = if (input.status == ProjectStatus.COMPLETED) {
                    input.actualCompletionEpochDay ?: LocalDate.now().toEpochDay()
                } else {
                    input.actualCompletionEpochDay
                }
                val newId = projectDao.insertProjectStrict(
                    MunicipalProjectEntity(
                        projectReference = reference,
                        title = title,
                        description = description,
                        objectives = objectives,
                        departmentId = input.departmentId,
                        projectManagerUserId = input.projectManagerUserId,
                        locationSummary = location,
                        wardId = input.wardId,
                        suburbId = input.suburbId,
                        startDateEpochDay = input.startDateEpochDay,
                        plannedCompletionEpochDay = input.plannedCompletionEpochDay,
                        actualCompletionEpochDay = actualCompletion,
                        approvedBudgetCents = input.approvedBudgetCents,
                        allocatedBudgetCents = input.allocatedBudgetCents,
                        status = input.status.code,
                        progressPercentage = progressDefault,
                        isPublishedToCitizens = input.isPublishedToCitizens,
                        publicSummary = input.publicSummary?.trim()?.takeIf { it.isNotBlank() },
                        publicLocationLabel = input.publicLocationLabel?.trim()?.takeIf { it.isNotBlank() },
                        isDemonstrationData = false,
                        createdByUserId = actorUserId,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                projectDao.insertAssignmentStrict(
                    ProjectAssignmentEntity(
                        projectId = newId,
                        employeeUserId = input.projectManagerUserId,
                        projectRole = ProjectTeamRole.PROJECT_MANAGER.code,
                        responsibilities = "Designated Project Manager responsible for schedule, milestones, and governance.",
                        isActive = true,
                        assignedByUserId = actorUserId,
                        assignedEpochDay = LocalDate.now().toEpochDay(),
                        createdAtEpochMillis = now
                    )
                )
                ProjectActionResult.Success(
                    message = "Project $reference registered successfully.",
                    recordId = newId
                )
            } else {
                val existing = projectDao.getProjectById(input.projectId)
                    ?: return@withTransaction ProjectActionResult.Failure("Project not found.")

                val expenditures = projectDao.getExpendituresForProject(existing.projectId)
                val spent = expenditures.sumOf { it.amountCents }
                if (input.approvedBudgetCents < spent) {
                    return@withTransaction ProjectActionResult.Failure(
                        "Approved budget cannot be lowered below recorded expenditure (${ProjectPolicy.formatCurrencyCents(spent)})."
                    )
                }

                if (input.isPublishedToCitizens != existing.isPublishedToCitizens &&
                    !ProjectPolicy.canPublishToCitizens(roles)
                ) {
                    return@withTransaction ProjectActionResult.Failure("User lacks permission to change citizen portal publication.")
                }

                val updatedStatus = input.status
                val updatedProgress = if (updatedStatus == ProjectStatus.COMPLETED && existing.progressPercentage < 100) {
                    100
                } else {
                    existing.progressPercentage
                }
                val updatedActualCompletion = if (updatedStatus == ProjectStatus.COMPLETED) {
                    input.actualCompletionEpochDay ?: existing.actualCompletionEpochDay ?: LocalDate.now().toEpochDay()
                } else {
                    input.actualCompletionEpochDay
                }

                projectDao.updateProject(
                    existing.copy(
                        projectReference = reference,
                        title = title,
                        description = description,
                        objectives = objectives,
                        departmentId = input.departmentId,
                        projectManagerUserId = input.projectManagerUserId,
                        locationSummary = location,
                        wardId = input.wardId,
                        suburbId = input.suburbId,
                        startDateEpochDay = input.startDateEpochDay,
                        plannedCompletionEpochDay = input.plannedCompletionEpochDay,
                        actualCompletionEpochDay = updatedActualCompletion,
                        approvedBudgetCents = input.approvedBudgetCents,
                        allocatedBudgetCents = input.allocatedBudgetCents,
                        status = updatedStatus.code,
                        progressPercentage = updatedProgress,
                        isPublishedToCitizens = input.isPublishedToCitizens,
                        publicSummary = input.publicSummary?.trim()?.takeIf { it.isNotBlank() },
                        publicLocationLabel = input.publicLocationLabel?.trim()?.takeIf { it.isNotBlank() },
                        updatedAtEpochMillis = now
                    )
                )
                ProjectActionResult.Success(
                    message = "Project $reference updated.",
                    recordId = existing.projectId
                )
            }
        }
    }

    override suspend fun addPhase(
        actorUserId: Long,
        input: AddProjectPhaseInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Department Managers, or Administrators may add project phases.")
        }

        val name = input.phaseName.trim()
        val objectives = input.objectives.trim()
        val deliverables = input.deliverables.trim()
        if (input.phaseOrder <= 0) {
            return@withContext ProjectActionResult.Failure("Phase order must be 1 or greater.")
        }
        if (name.length < 3 || objectives.isBlank() || deliverables.isBlank()) {
            return@withContext ProjectActionResult.Failure("Phase name, objectives, and deliverables are required.")
        }
        if (input.plannedEndEpochDay < input.startDateEpochDay) {
            return@withContext ProjectActionResult.Failure("Phase planned end date cannot precede start date.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val now = System.currentTimeMillis()
        database.withTransaction {
            val phaseId = projectDao.insertPhaseStrict(
                ProjectPhaseEntity(
                    projectId = project.projectId,
                    phaseOrder = input.phaseOrder,
                    phaseName = name,
                    objectives = objectives,
                    deliverables = deliverables,
                    startDateEpochDay = input.startDateEpochDay,
                    plannedEndEpochDay = input.plannedEndEpochDay,
                    status = ProjectPhaseStatus.PLANNED.code,
                    dependencyNote = input.dependencyNote?.trim()?.takeIf { it.isNotBlank() },
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Phase \"$name\" added.", phaseId)
        }
    }

    override suspend fun updatePhaseStatus(
        actorUserId: Long,
        phaseId: Long,
        status: ProjectPhaseStatus
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to update phase status.")
        }

        val phase = projectDao.getPhaseById(phaseId)
            ?: return@withContext ProjectActionResult.Failure("Project phase not found.")
        val project = projectDao.getProjectById(phase.projectId)
            ?: return@withContext ProjectActionResult.Failure("Parent project not found.")

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            projectDao.updatePhase(
                phase.copy(
                    status = status.code,
                    actualEndEpochDay = if (status == ProjectPhaseStatus.COMPLETED) today else null,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Phase \"${phase.phaseName}\" marked ${status.displayName}.", phaseId)
        }
    }

    override suspend fun addActivity(
        actorUserId: Long,
        input: AddProjectActivityInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Department Managers, or Administrators may plan activities.")
        }

        val code = input.activityCode.trim().uppercase(Locale.US)
        val title = input.title.trim()
        val deliverable = input.deliverable.trim()
        if (code.isBlank() || title.length < 3 || deliverable.isBlank()) {
            return@withContext ProjectActionResult.Failure("Activity code, title, and deliverable are required.")
        }
        if (input.dueDateEpochDay < input.startDateEpochDay) {
            return@withContext ProjectActionResult.Failure("Activity due date cannot precede start date.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")
        val phase = projectDao.getPhaseById(input.phaseId)
            ?: return@withContext ProjectActionResult.Failure("Selected project phase was not found.")
        if (phase.projectId != project.projectId) {
            return@withContext ProjectActionResult.Failure("Selected phase does not belong to this project.")
        }

        if (input.dependsOnActivityId != null) {
            val predecessor = projectDao.getActivityById(input.dependsOnActivityId)
                ?: return@withContext ProjectActionResult.Failure("Prerequisite activity was not found.")
            if (predecessor.projectId != project.projectId) {
                return@withContext ProjectActionResult.Failure("Activity dependency must belong to the same project.")
            }
            if (input.startDateEpochDay < predecessor.startDateEpochDay) {
                return@withContext ProjectActionResult.Failure("Dependent activity cannot start before its prerequisite starts.")
            }
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            val actId = projectDao.insertActivityStrict(
                ProjectActivityEntity(
                    projectId = project.projectId,
                    phaseId = phase.phaseId,
                    activityCode = code,
                    title = title,
                    deliverable = deliverable,
                    responsibleUserId = input.responsibleUserId,
                    dependsOnActivityId = input.dependsOnActivityId,
                    startDateEpochDay = input.startDateEpochDay,
                    dueDateEpochDay = input.dueDateEpochDay,
                    status = ProjectActivityStatus.PLANNED.code,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Activity $code planned.", actId)
        }
    }

    override suspend fun updateActivityStatus(
        actorUserId: Long,
        activityId: Long,
        status: ProjectActivityStatus
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canRecordProgress(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to update activity status.")
        }

        val activity = projectDao.getActivityById(activityId)
            ?: return@withContext ProjectActionResult.Failure("Activity not found.")

        // Enforce prerequisite dependency completion before starting or completing dependent activity
        if ((status == ProjectActivityStatus.IN_PROGRESS || status == ProjectActivityStatus.COMPLETED) &&
            activity.dependsOnActivityId != null
        ) {
            val prerequisite = projectDao.getActivityById(activity.dependsOnActivityId)
            if (prerequisite != null &&
                ProjectActivityStatus.fromCode(prerequisite.status) != ProjectActivityStatus.COMPLETED
            ) {
                return@withContext ProjectActionResult.Failure(
                    "Cannot mark ${activity.activityCode} ${status.displayName} before prerequisite ${prerequisite.activityCode} (${prerequisite.title}) is Completed."
                )
            }
        }

        val project = projectDao.getProjectById(activity.projectId)
            ?: return@withContext ProjectActionResult.Failure("Parent project not found.")

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            projectDao.updateActivity(
                activity.copy(
                    status = status.code,
                    completedDateEpochDay = if (status == ProjectActivityStatus.COMPLETED) today else null,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Activity ${activity.activityCode} updated to ${status.displayName}.", activityId)
        }
    }

    override suspend fun addMilestone(
        actorUserId: Long,
        input: AddProjectMilestoneInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Department Managers, or Administrators may define milestones.")
        }

        val title = input.title.trim()
        val deliverable = input.deliverable.trim()
        if (title.length < 3 || deliverable.isBlank()) {
            return@withContext ProjectActionResult.Failure("Milestone title and deliverable are required.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        if (input.phaseId != null) {
            val phase = projectDao.getPhaseById(input.phaseId)
            if (phase == null || phase.projectId != project.projectId) {
                return@withContext ProjectActionResult.Failure("Selected phase does not belong to this project.")
            }
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            val milestoneId = projectDao.insertMilestoneStrict(
                ProjectMilestoneEntity(
                    projectId = project.projectId,
                    phaseId = input.phaseId,
                    title = title,
                    deliverable = deliverable,
                    targetDateEpochDay = input.targetDateEpochDay,
                    responsibleUserId = input.responsibleUserId,
                    status = ProjectMilestoneStatus.PENDING.code,
                    isPublicVisible = input.isPublicVisible,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Milestone \"$title\" added.", milestoneId)
        }
    }

    override suspend fun updateMilestoneStatus(
        actorUserId: Long,
        milestoneId: Long,
        status: ProjectMilestoneStatus,
        verificationNotes: String?
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canRecordProgress(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to update milestone status.")
        }

        val milestone = projectDao.getMilestoneById(milestoneId)
            ?: return@withContext ProjectActionResult.Failure("Milestone not found.")
        val project = projectDao.getProjectById(milestone.projectId)
            ?: return@withContext ProjectActionResult.Failure("Parent project not found.")

        val notes = verificationNotes?.trim()?.takeIf { it.isNotBlank() }
        if (status == ProjectMilestoneStatus.MISSED && notes == null) {
            return@withContext ProjectActionResult.Failure("Please provide an explanation when marking a milestone Missed.")
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            projectDao.updateMilestone(
                milestone.copy(
                    status = status.code,
                    completedDateEpochDay = if (status == ProjectMilestoneStatus.ACHIEVED) today else null,
                    verificationNotes = notes ?: milestone.verificationNotes,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Milestone \"${milestone.title}\" updated to ${status.displayName}.", milestoneId)
        }
    }

    override suspend fun recordProgressUpdate(
        actorUserId: Long,
        input: RecordProjectProgressInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canRecordProgress(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only authorised project engineers, supervisors, or managers may record progress updates.")
        }

        if (input.newProgressPercentage !in 0..100) {
            return@withContext ProjectActionResult.Failure("Progress percentage must be between 0% and 100%.")
        }
        if (input.delayDaysReported < 0) {
            return@withContext ProjectActionResult.Failure("Reported delay days cannot be negative.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val previousProgress = project.progressPercentage
        val summary = input.summary.trim()
        val challenges = input.challengesOrDelays?.trim()?.takeIf { it.isNotBlank() }
        val corrective = input.correctiveAction?.trim()?.takeIf { it.isNotBlank() }

        if (summary.length < 5) {
            return@withContext ProjectActionResult.Failure("Please enter a progress update explanation (at least 5 characters).")
        }
        if (input.newProgressPercentage < previousProgress && !input.allowBackwardCorrection) {
            return@withContext ProjectActionResult.Failure(
                "Progress cannot drop below $previousProgress% without explicitly confirming a schedule correction."
            )
        }

        // Validate staged attachments up front
        for (att in input.stagedAttachments) {
            if (att.fileName.isBlank() || att.relativeStoragePath.isBlank()) {
                return@withContext ProjectActionResult.Failure("Attached evidence file metadata is incomplete.")
            }
            if (!AttachmentStorageManager.isValidProjectAttachmentMetadata(att.mimeType, att.fileSizeBytes)) {
                return@withContext ProjectActionResult.Failure(
                    "Invalid attachment \"${att.fileName}\" — allowed formats are JPG, PNG, WEBP, PDF, or TXT up to 10 MB."
                )
            }
        }

        val existingAttachments = projectDao.getAttachmentsForProject(project.projectId)
        val validLinkedEvidence = input.linkedExistingEvidenceIds.filter { id ->
            existingAttachments.any { it.attachmentId == id }
        }
        val hasEvidence = input.stagedAttachments.isNotEmpty() || validLinkedEvidence.isNotEmpty()

        val isSignificant = ProjectPolicy.isSignificantProgressUpdate(
            previousProgress = previousProgress,
            newProgress = input.newProgressPercentage,
            delayDaysReported = input.delayDaysReported,
            markAsDelayed = input.markAsDelayed,
            markAsCompleted = input.markAsCompleted
        )

        if (isSignificant) {
            if (summary.length < 15) {
                return@withContext ProjectActionResult.Failure(
                    "Significant progress updates (>= 15% change, delay, or completion) require a detailed explanation of at least 15 characters."
                )
            }
            if (!hasEvidence) {
                return@withContext ProjectActionResult.Failure(
                    "Significant progress updates (>= 15% change, delay, or completion) require an attached site photograph or evidence document."
                )
            }
        }

        if ((input.delayDaysReported > 0 || input.markAsDelayed) &&
            (challenges == null || corrective == null)
        ) {
            return@withContext ProjectActionResult.Failure(
                "Delay updates require both challenges/delay cause and a corrective action plan."
            )
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        val nextStatus = when {
            input.markAsDelayed -> ProjectStatus.DELAYED.code
            input.markAsCompleted || input.newProgressPercentage == 100 -> ProjectStatus.COMPLETED.code
            project.status == ProjectStatus.PLANNED.code && input.newProgressPercentage > 0 -> ProjectStatus.ACTIVE.code
            else -> project.status
        }
        val nextActualCompletion = if (nextStatus == ProjectStatus.COMPLETED.code) {
            project.actualCompletionEpochDay ?: today
        } else {
            project.actualCompletionEpochDay
        }

        database.withTransaction {
            val updateId = projectDao.insertProgressUpdateStrict(
                ProjectProgressUpdateEntity(
                    projectId = project.projectId,
                    recordedByUserId = actorUserId,
                    previousProgressPercentage = previousProgress,
                    newProgressPercentage = input.newProgressPercentage,
                    summary = summary,
                    challengesOrDelays = challenges,
                    correctiveAction = corrective,
                    delayDaysReported = input.delayDaysReported,
                    isSignificantUpdate = isSignificant,
                    hasEvidenceAttached = hasEvidence,
                    isPublicVisible = input.isPublicVisible,
                    recordedAtEpochMillis = now
                )
            )
            input.stagedAttachments.forEach { att ->
                val effectiveConfidential = att.isConfidential ||
                    att.attachmentCategory == ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL
                val effectivePublic = att.isPublicVisible && !effectiveConfidential
                projectDao.insertAttachmentStrict(
                    ProjectAttachmentEntity(
                        projectId = project.projectId,
                        progressUpdateId = updateId,
                        attachmentCategory = att.attachmentCategory.code,
                        title = att.title.trim().ifBlank { att.fileName },
                        fileName = att.fileName.trim(),
                        relativeStoragePath = att.relativeStoragePath.trim(),
                        mimeType = att.mimeType.trim(),
                        fileSizeBytes = att.fileSizeBytes,
                        isConfidential = effectiveConfidential,
                        isPublicVisible = effectivePublic,
                        uploadedByUserId = actorUserId,
                        uploadedAtEpochMillis = now
                    )
                )
            }
            projectDao.updateProject(
                project.copy(
                    progressPercentage = input.newProgressPercentage,
                    status = nextStatus,
                    actualCompletionEpochDay = nextActualCompletion,
                    updatedAtEpochMillis = now
                )
            )
            ProjectActionResult.Success(
                message = "Progress updated to ${input.newProgressPercentage}% for ${project.projectReference}.",
                recordId = updateId
            )
        }
    }

    override suspend fun saveRisk(
        actorUserId: Long,
        input: SaveProjectRiskInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canMonitorAndManageRisks(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Compliance Officers, Department Managers, or Administrators may log or edit project risks.")
        }

        val title = input.title.trim()
        val description = input.description.trim()
        val mitigation = input.mitigationPlan.trim()
        if (title.length < 3 || description.length < 5 || mitigation.length < 5) {
            return@withContext ProjectActionResult.Failure("Risk title, description, and mitigation plan are required.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            if (input.riskId == null) {
                val riskId = projectDao.insertRiskStrict(
                    ProjectRiskEntity(
                        projectId = project.projectId,
                        title = title,
                        description = description,
                        severity = input.severity.code,
                        likelihood = input.likelihood.code,
                        mitigationPlan = mitigation,
                        correctiveAction = input.correctiveAction?.trim()?.takeIf { it.isNotBlank() },
                        ownerUserId = input.ownerUserId ?: actorUserId,
                        status = input.status.code,
                        identifiedEpochDay = today,
                        resolvedEpochDay = if (input.status == ProjectRiskStatus.CLOSED) today else null,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
                ProjectActionResult.Success("Risk \"$title\" recorded.", riskId)
            } else {
                val existing = projectDao.getRiskById(input.riskId)
                    ?: return@withTransaction ProjectActionResult.Failure("Risk record not found.")
                projectDao.updateRisk(
                    existing.copy(
                        title = title,
                        description = description,
                        severity = input.severity.code,
                        likelihood = input.likelihood.code,
                        mitigationPlan = mitigation,
                        correctiveAction = input.correctiveAction?.trim()?.takeIf { it.isNotBlank() },
                        ownerUserId = input.ownerUserId ?: existing.ownerUserId,
                        status = input.status.code,
                        resolvedEpochDay = if (input.status == ProjectRiskStatus.CLOSED) {
                            existing.resolvedEpochDay ?: today
                        } else {
                            null
                        },
                        updatedAtEpochMillis = now
                    )
                )
                projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
                ProjectActionResult.Success("Risk \"$title\" updated.", existing.riskId)
            }
        }
    }

    override suspend fun updateRiskStatus(
        actorUserId: Long,
        riskId: Long,
        status: ProjectRiskStatus,
        correctiveAction: String?
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canMonitorAndManageRisks(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to update risk status or corrective actions.")
        }

        val risk = projectDao.getRiskById(riskId)
            ?: return@withContext ProjectActionResult.Failure("Risk record not found.")
        val project = projectDao.getProjectById(risk.projectId)
            ?: return@withContext ProjectActionResult.Failure("Parent project not found.")

        val actionText = correctiveAction?.trim()?.takeIf { it.isNotBlank() }
        if ((status == ProjectRiskStatus.MITIGATING || status == ProjectRiskStatus.CLOSED) &&
            actionText == null && risk.correctiveAction.isNullOrBlank()
        ) {
            return@withContext ProjectActionResult.Failure("Please record the corrective action taken before marking the risk ${status.displayName}.")
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            projectDao.updateRisk(
                risk.copy(
                    status = status.code,
                    correctiveAction = actionText ?: risk.correctiveAction,
                    resolvedEpochDay = if (status == ProjectRiskStatus.CLOSED) today else null,
                    updatedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Risk \"${risk.title}\" updated to ${status.displayName}.", riskId)
        }
    }

    override suspend fun saveProjectBudget(
        actorUserId: Long,
        input: SaveProjectBudgetInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageFinancials(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Finance Officers, Project Managers, Department Managers, or Administrators may configure project budgets.")
        }

        val fiscalYear = input.fiscalYear.trim()
        val fundingSource = input.fundingSource.trim()
        val costCentre = input.costCentreCode.trim().uppercase(Locale.US)
        if (fiscalYear.isBlank() || fundingSource.isBlank() || costCentre.isBlank()) {
            return@withContext ProjectActionResult.Failure("Fiscal year, funding source, and cost centre code are required.")
        }
        if (input.approvedAmountCents <= 0L || input.allocatedAmountCents < 0L) {
            return@withContext ProjectActionResult.Failure("Approved budget must be positive and allocated amount cannot be negative.")
        }
        if (input.allocatedAmountCents > input.approvedAmountCents) {
            return@withContext ProjectActionResult.Failure("Allocated budget cannot exceed approved budget.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val now = System.currentTimeMillis()
        database.withTransaction {
            val budgetId = projectDao.insertBudgetStrict(
                ProjectBudgetEntity(
                    projectId = project.projectId,
                    fiscalYear = fiscalYear,
                    fundingSource = fundingSource,
                    costCentreCode = costCentre,
                    approvedAmountCents = input.approvedAmountCents,
                    allocatedAmountCents = input.allocatedAmountCents,
                    notes = input.notes?.trim()?.takeIf { it.isNotBlank() },
                    approvedByUserId = actorUserId,
                    approvedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            val allBudgets = projectDao.getBudgetsForProject(project.projectId)
            val totalApproved = allBudgets.sumOf { it.approvedAmountCents }
            val totalAllocated = allBudgets.sumOf { it.allocatedAmountCents }

            val spent = projectDao.getExpendituresForProject(project.projectId).sumOf { it.amountCents }
            if (totalApproved < spent) {
                throw IllegalArgumentException(
                    "Total approved budget cannot be lower than recorded expenditure (${ProjectPolicy.formatCurrencyCents(spent)})."
                )
            }

            projectDao.updateProject(
                project.copy(
                    approvedBudgetCents = totalApproved,
                    allocatedBudgetCents = totalAllocated,
                    updatedAtEpochMillis = now
                )
            )

            financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = AUDIT_ENTITY_PROJECT_BUDGET,
                    entityId = project.projectId,
                    action = "SAVE_PROJECT_BUDGET",
                    actorUserId = actorUserId,
                    actorRoleCode = actor.primaryRoleCode(),
                    summary = "Recorded budget line ($costCentre / $fiscalYear) for ${project.projectReference}: Approved ${ProjectPolicy.formatCurrencyCents(input.approvedAmountCents)}, Allocated ${ProjectPolicy.formatCurrencyCents(input.allocatedAmountCents)}",
                    details = "Funding source: $fundingSource",
                    createdAtEpochMillis = now
                )
            )

            ProjectActionResult.Success("Project budget allocation saved for ${project.projectReference}.", budgetId)
        }
    }

    override suspend fun recordExpenditure(
        actorUserId: Long,
        input: RecordProjectExpenditureInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageFinancials(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Finance Officers, Project Managers, Department Managers, or Administrators may record project expenditures.")
        }

        val description = input.description.trim()
        val vendor = input.vendorOrPayee.trim()
        if (input.amountCents <= 0L) {
            return@withContext ProjectActionResult.Failure("Expenditure amount must be greater than zero.")
        }
        if (description.length < 4 || vendor.isBlank()) {
            return@withContext ProjectActionResult.Failure("Expenditure description and vendor/payee are required.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val now = System.currentTimeMillis()
        database.withTransaction {
            val reference = input.expenditureReference?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotBlank() }
                ?: generateUniqueExpenditureReference()

            if (projectDao.getExpenditureByReference(reference) != null) {
                return@withTransaction ProjectActionResult.Failure(
                    "Duplicate expenditure reference \"$reference\" blocked to prevent double-counting."
                )
            }

            if (input.budgetId != null) {
                val budget = projectDao.getBudgetById(input.budgetId)
                if (budget == null || budget.projectId != project.projectId) {
                    return@withTransaction ProjectActionResult.Failure("Selected budget line does not belong to this project.")
                }
            }

            val existingExpenditures = projectDao.getExpendituresForProject(project.projectId)
            val alreadySpent = existingExpenditures.sumOf { it.amountCents }
            val projectedSpent = alreadySpent + input.amountCents

            if (projectedSpent > project.approvedBudgetCents) {
                return@withTransaction ProjectActionResult.Failure(
                    "Expenditure of ${ProjectPolicy.formatCurrencyCents(input.amountCents)} would exceed approved project budget (${ProjectPolicy.formatCurrencyCents(project.approvedBudgetCents)})."
                )
            }
            if (project.allocatedBudgetCents > 0L && projectedSpent > project.allocatedBudgetCents) {
                return@withTransaction ProjectActionResult.Failure(
                    "Expenditure of ${ProjectPolicy.formatCurrencyCents(input.amountCents)} exceeds currently allocated budget (${ProjectPolicy.formatCurrencyCents(project.allocatedBudgetCents)})."
                )
            }

            // Record traceable Batch 9 FinanceAuditEntity WITHOUT inserting a synthetic citizen Invoice/FinancialTransaction.
            val auditId = financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = AUDIT_ENTITY_PROJECT_EXPENDITURE,
                    entityId = project.projectId,
                    action = "RECORD_PROJECT_EXPENDITURE",
                    actorUserId = actorUserId,
                    actorRoleCode = actor.primaryRoleCode(),
                    summary = "Recorded $reference (${ProjectPolicy.formatCurrencyCents(input.amountCents)}) on ${project.projectReference}",
                    details = "${input.category.displayName} · Vendor: $vendor · $description",
                    createdAtEpochMillis = now
                )
            )
            val linkedRef = "FIN-AUD-$auditId"

            val expId = projectDao.insertExpenditureStrict(
                ProjectExpenditureEntity(
                    projectId = project.projectId,
                    budgetId = input.budgetId,
                    expenditureReference = reference,
                    category = input.category.code,
                    description = description,
                    vendorOrPayee = vendor,
                    amountCents = input.amountCents,
                    incurredEpochDay = input.incurredEpochDay,
                    recordedByUserId = actorUserId,
                    financeAuditId = auditId,
                    linkedFinanceReference = linkedRef,
                    approvalNotes = input.approvalNotes?.trim()?.takeIf { it.isNotBlank() },
                    recordedAtEpochMillis = now
                )
            )

            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success(
                message = "Expenditure $reference recorded and linked to Batch 9 Finance Audit ($linkedRef).",
                recordId = expId
            )
        }
    }

    override suspend fun addProjectAttachment(
        actorUserId: Long,
        projectId: Long,
        attachment: StagedProjectAttachmentInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canRecordProgress(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to upload project documents or photographs.")
        }

        if (attachment.fileName.isBlank() || attachment.relativeStoragePath.isBlank()) {
            return@withContext ProjectActionResult.Failure("Selected file path is missing.")
        }
        if (!AttachmentStorageManager.isValidProjectAttachmentMetadata(attachment.mimeType, attachment.fileSizeBytes)) {
            return@withContext ProjectActionResult.Failure(
                "Invalid project file format or size exceeding 10 MB limit."
            )
        }

        val project = projectDao.getProjectById(projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")

        val effectiveConfidential = attachment.isConfidential ||
            attachment.attachmentCategory == ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL
        val effectivePublic = attachment.isPublicVisible && !effectiveConfidential
        val now = System.currentTimeMillis()

        database.withTransaction {
            val attId = projectDao.insertAttachmentStrict(
                ProjectAttachmentEntity(
                    projectId = project.projectId,
                    attachmentCategory = attachment.attachmentCategory.code,
                    title = attachment.title.trim().ifBlank { attachment.fileName },
                    fileName = attachment.fileName.trim(),
                    relativeStoragePath = attachment.relativeStoragePath.trim(),
                    mimeType = attachment.mimeType.trim(),
                    fileSizeBytes = attachment.fileSizeBytes,
                    isConfidential = effectiveConfidential,
                    isPublicVisible = effectivePublic,
                    uploadedByUserId = actorUserId,
                    uploadedAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("Attached \"${attachment.fileName}\".", attId)
        }
    }

    override suspend fun assignTeamMember(
        actorUserId: Long,
        input: AddProjectAssignmentInput
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("Only Project Managers, Department Managers, or Administrators may assign project team members.")
        }

        val responsibilities = input.responsibilities.trim()
        if (responsibilities.isBlank()) {
            return@withContext ProjectActionResult.Failure("Please specify the team member's responsibilities.")
        }

        val project = projectDao.getProjectById(input.projectId)
            ?: return@withContext ProjectActionResult.Failure("Project not found.")
        val staff = userDao.getUserWithRolesById(input.employeeUserId)
            ?: return@withContext ProjectActionResult.Failure("Selected employee account was not found.")
        if (!staff.user.isActive || staff.roles.none { UserRoleType.fromCode(it.roleCode)?.isEmployeeRole == true }) {
            return@withContext ProjectActionResult.Failure("Assigned team member must be an active municipal staff account.")
        }

        val activeAssignments = projectDao.getActiveAssignmentsForProject(project.projectId)
        if (activeAssignments.any { it.employeeUserId == input.employeeUserId }) {
            return@withContext ProjectActionResult.Failure("${staff.user.fullName} is already actively assigned to this project.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            val id = projectDao.insertAssignmentStrict(
                ProjectAssignmentEntity(
                    projectId = project.projectId,
                    employeeUserId = input.employeeUserId,
                    projectRole = input.projectRole.code,
                    responsibilities = responsibilities,
                    isActive = true,
                    assignedByUserId = actorUserId,
                    assignedEpochDay = LocalDate.now().toEpochDay(),
                    createdAtEpochMillis = now
                )
            )
            projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            ProjectActionResult.Success("${staff.user.fullName} assigned as ${input.projectRole.displayName}.", id)
        }
    }

    override suspend fun deactivateTeamAssignment(
        actorUserId: Long,
        assignmentId: Long
    ): ProjectActionResult = withContext(Dispatchers.IO) {
        val actor = resolveActiveActor(actorUserId)
            ?: return@withContext ProjectActionResult.Failure("Authorised active municipal staff account required.")
        if (!ProjectPolicy.canManageRegisterAndPlanning(actor.activeRoleTypes())) {
            return@withContext ProjectActionResult.Failure("User lacks permission to update team assignments.")
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        database.withTransaction {
            val allProjects = projectDao.getProjectWithDetailsById(0L)
            // Find assignment directly via project scan if needed
            var target: ProjectAssignmentEntity? = null
            for (proj in listAllProjectIds()) {
                val found = projectDao.getActiveAssignmentsForProject(proj).firstOrNull { it.assignmentId == assignmentId }
                if (found != null) {
                    target = found
                    break
                }
            }
            if (target == null) {
                return@withTransaction ProjectActionResult.Failure("Active team assignment not found.")
            }
            projectDao.updateAssignment(
                target.copy(
                    isActive = false,
                    endedEpochDay = today
                )
            )
            projectDao.getProjectById(target.projectId)?.let { project ->
                projectDao.updateProject(project.copy(updatedAtEpochMillis = now))
            }
            ProjectActionResult.Success("Team assignment ended.", assignmentId)
        }
    }

    private suspend fun listAllProjectIds(): List<Long> {
        val maxId = projectDao.getMaxProjectId() ?: return emptyList()
        val ids = mutableListOf<Long>()
        for (id in 1L..maxId) {
            if (projectDao.getProjectById(id) != null) ids += id
        }
        return ids
    }

    private suspend fun generateUniqueExpenditureReference(): String {
        var seq = (projectDao.getMaxExpenditureId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "PRJ-EXP-%05d", seq)
            if (projectDao.getExpenditureByReference(candidate) == null) {
                return candidate
            }
            seq += 1L
        }
    }

    private suspend fun resolveActiveActor(userId: Long): UserWithRoles? {
        val user = userDao.getUserWithRolesById(userId) ?: return null
        return if (user.user.isActive) user else null
    }

    private fun UserWithRoles.activeRoleTypes(): Set<UserRoleType> =
        roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }.toSet()

    private fun UserWithRoles.primaryRoleCode(): String =
        roles.firstOrNull()?.roleCode ?: UserRoleType.PROJECT_MANAGER.roleCode

    private fun MunicipalProjectWithDetails.toSummary(
        todayEpochDay: Long,
        usersById: Map<Long, UserWithRoles>
    ): MunicipalProjectSummary {
        val statusEnum = ProjectStatus.fromCode(project.status)
        val milestoneModels = milestones.map { m ->
            val mStatus = ProjectMilestoneStatus.fromCode(m.status)
            val overdue = ProjectPolicy.isMilestoneOverdue(mStatus, m.targetDateEpochDay, todayEpochDay)
            mStatus to overdue
        }
        val achievedMilestones = milestoneModels.count { it.first == ProjectMilestoneStatus.ACHIEVED }
        val overdueMilestones = milestoneModels.count { it.second }

        val latestDelayDays = progressUpdates
            .maxByOrNull { it.recordedAtEpochMillis }
            ?.delayDaysReported ?: 0

        val (isDelayed, delayReason) = ProjectPolicy.detectDelay(
            status = statusEnum,
            plannedCompletionEpochDay = project.plannedCompletionEpochDay,
            todayEpochDay = todayEpochDay,
            overdueMilestonesCount = overdueMilestones,
            latestDelayDaysReported = latestDelayDays
        )

        val openRisks = risks.filter { ProjectRiskStatus.fromCode(it.status) != ProjectRiskStatus.CLOSED }
        val highCriticalRisks = openRisks.count {
            val sev = ProjectRiskSeverity.fromCode(it.severity)
            sev == ProjectRiskSeverity.HIGH || sev == ProjectRiskSeverity.CRITICAL
        }
        val escalatedRisks = openRisks.count { ProjectRiskStatus.fromCode(it.status) == ProjectRiskStatus.ESCALATED }

        val budgetCalc = ProjectPolicy.calculateBudget(
            approvedBudgetCents = project.approvedBudgetCents,
            allocatedBudgetCents = project.allocatedBudgetCents,
            recordedExpendituresCents = expenditures.map { it.amountCents }
        )

        val attentionReasons = mutableListOf<String>()
        if (isDelayed && delayReason != null) {
            attentionReasons += delayReason
        }
        if (highCriticalRisks > 0) {
            attentionReasons += "$highCriticalRisks open high/critical risk(s)"
        }
        if (escalatedRisks > 0) {
            attentionReasons += "$escalatedRisks escalated risk(s)"
        }
        if (budgetCalc.utilizationPercent >= 90 && statusEnum != ProjectStatus.COMPLETED) {
            attentionReasons += "Budget utilization ${budgetCalc.utilizationPercent}%"
        }
        if (budgetCalc.isOverExpended) {
            attentionReasons += "Over approved budget"
        }

        return MunicipalProjectSummary(
            projectId = project.projectId,
            projectReference = project.projectReference,
            title = project.title,
            description = project.description,
            objectives = project.objectives,
            departmentId = project.departmentId,
            departmentName = department?.name ?: "Department #${project.departmentId}",
            projectManagerUserId = project.projectManagerUserId,
            projectManagerName = projectManager?.fullName
                ?: usersById[project.projectManagerUserId]?.user?.fullName
                ?: "Project Manager",
            locationSummary = project.locationSummary,
            wardId = project.wardId,
            wardName = ward?.wardName,
            suburbId = project.suburbId,
            suburbName = suburb?.suburbName,
            startDateEpochDay = project.startDateEpochDay,
            plannedCompletionEpochDay = project.plannedCompletionEpochDay,
            actualCompletionEpochDay = project.actualCompletionEpochDay,
            status = statusEnum,
            isEffectivelyDelayed = isDelayed,
            delayReasonSummary = delayReason,
            needsAttention = attentionReasons.isNotEmpty(),
            attentionReasons = attentionReasons,
            progressPercentage = project.progressPercentage.coerceIn(0, 100),
            budgetSummary = budgetCalc,
            openRisksCount = openRisks.size,
            highOrCriticalRisksCount = highCriticalRisks,
            totalMilestonesCount = milestones.size,
            achievedMilestonesCount = achievedMilestones,
            missedOrOverdueMilestonesCount = overdueMilestones,
            isPublishedToCitizens = project.isPublishedToCitizens,
            isDemonstrationData = project.isDemonstrationData,
            updatedAtEpochMillis = project.updatedAtEpochMillis
        )
    }

    private fun MunicipalProjectWithDetails.toDetail(
        todayEpochDay: Long,
        usersById: Map<Long, UserWithRoles>
    ): MunicipalProjectDetail {
        val summary = toSummary(todayEpochDay, usersById)
        val phasesById = phases.associateBy { it.phaseId }
        val activitiesById = activities.associateBy { it.activityId }

        val phaseRecords = phases
            .sortedWith(compareBy<ProjectPhaseEntity> { it.phaseOrder }.thenBy { it.phaseId })
            .map { ph ->
                ProjectPhaseRecord(
                    phaseId = ph.phaseId,
                    projectId = ph.projectId,
                    phaseOrder = ph.phaseOrder,
                    phaseName = ph.phaseName,
                    objectives = ph.objectives,
                    deliverables = ph.deliverables,
                    startDateEpochDay = ph.startDateEpochDay,
                    plannedEndEpochDay = ph.plannedEndEpochDay,
                    actualEndEpochDay = ph.actualEndEpochDay,
                    status = ProjectPhaseStatus.fromCode(ph.status),
                    dependencyNote = ph.dependencyNote
                )
            }

        val activityRecords = activities
            .sortedWith(compareBy<ProjectActivityEntity> { it.startDateEpochDay }.thenBy { it.activityId })
            .map { act ->
                val dep = act.dependsOnActivityId?.let { activitiesById[it] }
                ProjectActivityRecord(
                    activityId = act.activityId,
                    projectId = act.projectId,
                    phaseId = act.phaseId,
                    phaseName = phasesById[act.phaseId]?.phaseName ?: "Phase #${act.phaseId}",
                    activityCode = act.activityCode,
                    title = act.title,
                    deliverable = act.deliverable,
                    responsibleUserId = act.responsibleUserId,
                    responsibleName = act.responsibleUserId?.let { usersById[it]?.user?.fullName } ?: "Unassigned",
                    dependsOnActivityId = act.dependsOnActivityId,
                    dependsOnActivityLabel = dep?.let { "${it.activityCode} · ${it.title}" },
                    startDateEpochDay = act.startDateEpochDay,
                    dueDateEpochDay = act.dueDateEpochDay,
                    completedDateEpochDay = act.completedDateEpochDay,
                    status = ProjectActivityStatus.fromCode(act.status)
                )
            }

        val milestoneRecords = milestones
            .sortedWith(compareBy<ProjectMilestoneEntity> { it.targetDateEpochDay }.thenBy { it.milestoneId })
            .map { ms ->
                val msStatus = ProjectMilestoneStatus.fromCode(ms.status)
                ProjectMilestoneRecord(
                    milestoneId = ms.milestoneId,
                    projectId = ms.projectId,
                    phaseId = ms.phaseId,
                    phaseName = ms.phaseId?.let { phasesById[it]?.phaseName },
                    title = ms.title,
                    deliverable = ms.deliverable,
                    targetDateEpochDay = ms.targetDateEpochDay,
                    completedDateEpochDay = ms.completedDateEpochDay,
                    responsibleUserId = ms.responsibleUserId,
                    responsibleName = ms.responsibleUserId?.let { usersById[it]?.user?.fullName } ?: "Project Team",
                    status = msStatus,
                    isOverdue = ProjectPolicy.isMilestoneOverdue(msStatus, ms.targetDateEpochDay, todayEpochDay),
                    isPublicVisible = ms.isPublicVisible,
                    verificationNotes = ms.verificationNotes
                )
            }

        val updateRecords = progressUpdates
            .sortedByDescending { it.recordedAtEpochMillis }
            .map { up ->
                ProjectProgressUpdateRecord(
                    updateId = up.updateId,
                    projectId = up.projectId,
                    recordedByUserId = up.recordedByUserId,
                    recordedByName = usersById[up.recordedByUserId]?.user?.fullName ?: "Municipal Staff",
                    previousProgressPercentage = up.previousProgressPercentage,
                    newProgressPercentage = up.newProgressPercentage,
                    summary = up.summary,
                    challengesOrDelays = up.challengesOrDelays,
                    correctiveAction = up.correctiveAction,
                    delayDaysReported = up.delayDaysReported,
                    isSignificantUpdate = up.isSignificantUpdate,
                    hasEvidenceAttached = up.hasEvidenceAttached,
                    isPublicVisible = up.isPublicVisible,
                    recordedAtEpochMillis = up.recordedAtEpochMillis
                )
            }

        val riskRecords = risks
            .sortedWith(compareByDescending<ProjectRiskEntity> { it.updatedAtEpochMillis }.thenByDescending { it.riskId })
            .map { rk ->
                ProjectRiskRecord(
                    riskId = rk.riskId,
                    projectId = rk.projectId,
                    title = rk.title,
                    description = rk.description,
                    severity = ProjectRiskSeverity.fromCode(rk.severity),
                    likelihood = ProjectRiskLikelihood.fromCode(rk.likelihood),
                    mitigationPlan = rk.mitigationPlan,
                    correctiveAction = rk.correctiveAction,
                    ownerUserId = rk.ownerUserId,
                    ownerName = rk.ownerUserId?.let { usersById[it]?.user?.fullName } ?: "Project Manager",
                    status = ProjectRiskStatus.fromCode(rk.status),
                    identifiedEpochDay = rk.identifiedEpochDay,
                    resolvedEpochDay = rk.resolvedEpochDay
                )
            }

        val budgetRecords = budgets
            .sortedByDescending { it.updatedAtEpochMillis }
            .map { b ->
                ProjectBudgetRecord(
                    budgetId = b.budgetId,
                    projectId = b.projectId,
                    fiscalYear = b.fiscalYear,
                    fundingSource = b.fundingSource,
                    costCentreCode = b.costCentreCode,
                    approvedAmountCents = b.approvedAmountCents,
                    allocatedAmountCents = b.allocatedAmountCents,
                    notes = b.notes,
                    approvedByName = b.approvedByUserId?.let { usersById[it]?.user?.fullName },
                    approvedAtEpochMillis = b.approvedAtEpochMillis,
                    updatedAtEpochMillis = b.updatedAtEpochMillis
                )
            }

        val expenditureRecords = expenditures
            .sortedWith(compareByDescending<ProjectExpenditureEntity> { it.incurredEpochDay }.thenByDescending { it.expenditureId })
            .map { exp ->
                exp.toRecord(
                    projectReference = project.projectReference,
                    projectTitle = project.title,
                    usersById = usersById
                )
            }

        val attachmentRecords = attachments
            .sortedByDescending { it.uploadedAtEpochMillis }
            .map { att ->
                ProjectAttachmentRecord(
                    attachmentId = att.attachmentId,
                    projectId = att.projectId,
                    progressUpdateId = att.progressUpdateId,
                    attachmentCategory = ProjectAttachmentCategory.fromCode(att.attachmentCategory),
                    title = att.title,
                    fileName = att.fileName,
                    relativeStoragePath = att.relativeStoragePath,
                    mimeType = att.mimeType,
                    fileSizeBytes = att.fileSizeBytes,
                    isConfidential = att.isConfidential,
                    isPublicVisible = att.isPublicVisible,
                    uploadedByName = att.uploadedByUserId?.let { usersById[it]?.user?.fullName },
                    uploadedAtEpochMillis = att.uploadedAtEpochMillis
                )
            }

        val assignmentRecords = assignments
            .sortedWith(compareByDescending<ProjectAssignmentEntity> { it.isActive }.thenByDescending { it.assignedEpochDay })
            .map { asg ->
                ProjectAssignmentRecord(
                    assignmentId = asg.assignmentId,
                    projectId = asg.projectId,
                    employeeUserId = asg.employeeUserId,
                    employeeName = usersById[asg.employeeUserId]?.user?.fullName ?: "Staff #${asg.employeeUserId}",
                    projectRole = ProjectTeamRole.fromCode(asg.projectRole),
                    responsibilities = asg.responsibilities,
                    isActive = asg.isActive,
                    assignedEpochDay = asg.assignedEpochDay,
                    endedEpochDay = asg.endedEpochDay
                )
            }

        return MunicipalProjectDetail(
            summary = summary,
            publicSummary = project.publicSummary,
            publicLocationLabel = project.publicLocationLabel,
            phases = phaseRecords,
            activities = activityRecords,
            milestones = milestoneRecords,
            progressUpdates = updateRecords,
            risks = riskRecords,
            budgets = budgetRecords,
            expenditures = expenditureRecords,
            attachments = attachmentRecords,
            assignments = assignmentRecords
        )
    }

    private fun ProjectExpenditureEntity.toRecord(
        projectReference: String,
        projectTitle: String,
        usersById: Map<Long, UserWithRoles>
    ): ProjectExpenditureRecord = ProjectExpenditureRecord(
        expenditureId = expenditureId,
        projectId = projectId,
        projectReference = projectReference,
        projectTitle = projectTitle,
        budgetId = budgetId,
        expenditureReference = expenditureReference,
        category = ProjectExpenditureCategory.fromCode(category),
        description = description,
        vendorOrPayee = vendorOrPayee,
        amountCents = amountCents,
        incurredEpochDay = incurredEpochDay,
        recordedByUserId = recordedByUserId,
        recordedByName = usersById[recordedByUserId]?.user?.fullName ?: "Finance Staff",
        financeAuditId = financeAuditId,
        linkedFinanceReference = linkedFinanceReference,
        approvalNotes = approvalNotes,
        recordedAtEpochMillis = recordedAtEpochMillis
    )

    private fun MunicipalProjectWithDetails.toSanitizedCitizenRecord(
        todayEpochDay: Long
    ): PublicMunicipalProjectRecord {
        val statusEnum = ProjectStatus.fromCode(project.status)
        val overdueMilestones = milestones.count { ms ->
            ProjectPolicy.isMilestoneOverdue(
                ProjectMilestoneStatus.fromCode(ms.status),
                ms.targetDateEpochDay,
                todayEpochDay
            )
        }
        val latestDelayDays = progressUpdates.maxByOrNull { it.recordedAtEpochMillis }?.delayDaysReported ?: 0
        val (isDelayed, _) = ProjectPolicy.detectDelay(
            status = statusEnum,
            plannedCompletionEpochDay = project.plannedCompletionEpochDay,
            todayEpochDay = todayEpochDay,
            overdueMilestonesCount = overdueMilestones,
            latestDelayDaysReported = latestDelayDays
        )

        val publicMilestones = milestones
            .filter { it.isPublicVisible }
            .sortedBy { it.targetDateEpochDay }
            .map { ms ->
                PublicProjectMilestoneItem(
                    title = ms.title,
                    deliverable = ms.deliverable,
                    targetDateEpochDay = ms.targetDateEpochDay,
                    completedDateEpochDay = ms.completedDateEpochDay,
                    status = ProjectMilestoneStatus.fromCode(ms.status)
                )
            }

        val publicUpdates = progressUpdates
            .filter { it.isPublicVisible }
            .sortedByDescending { it.recordedAtEpochMillis }
            .map { up ->
                PublicProjectUpdateItem(
                    progressPercentage = up.newProgressPercentage,
                    summary = up.summary,
                    recordedAtEpochMillis = up.recordedAtEpochMillis
                )
            }

        // Strict safeguard: hide confidential documents, contracts, or non-public attachments
        val publicAttachments = attachments
            .filter { att ->
                val cat = ProjectAttachmentCategory.fromCode(att.attachmentCategory)
                !att.isConfidential &&
                    att.isPublicVisible &&
                    cat != ProjectAttachmentCategory.CONTRACT_CONFIDENTIAL
            }
            .sortedByDescending { it.uploadedAtEpochMillis }
            .map { att ->
                PublicProjectAttachmentItem(
                    attachmentId = att.attachmentId,
                    title = att.title,
                    fileName = att.fileName,
                    relativeStoragePath = att.relativeStoragePath,
                    mimeType = att.mimeType,
                    attachmentCategory = ProjectAttachmentCategory.fromCode(att.attachmentCategory),
                    uploadedAtEpochMillis = att.uploadedAtEpochMillis
                )
            }

        return PublicMunicipalProjectRecord(
            projectId = project.projectId,
            projectReference = project.projectReference,
            title = project.title,
            publicDescription = project.publicSummary?.takeIf { it.isNotBlank() } ?: project.description,
            departmentName = department?.name ?: "Municipal Department",
            publicLocation = project.publicLocationLabel?.takeIf { it.isNotBlank() } ?: project.locationSummary,
            wardName = ward?.wardName,
            suburbName = suburb?.suburbName,
            status = statusEnum,
            isDelayed = isDelayed,
            progressPercentage = project.progressPercentage.coerceIn(0, 100),
            plannedCompletionEpochDay = project.plannedCompletionEpochDay,
            actualCompletionEpochDay = project.actualCompletionEpochDay,
            publicMilestones = publicMilestones,
            publicUpdates = publicUpdates,
            publicAttachments = publicAttachments,
            isDemonstrationData = project.isDemonstrationData,
            updatedAtEpochMillis = project.updatedAtEpochMillis
        )
    }

    private companion object {
        const val AUDIT_ENTITY_PROJECT_EXPENDITURE = "PROJECT_EXPENDITURE"
        const val AUDIT_ENTITY_PROJECT_BUDGET = "PROJECT_BUDGET"
    }
}
