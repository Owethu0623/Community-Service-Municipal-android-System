package com.municipal.msmp.presentation.screens.projects

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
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
import com.municipal.msmp.domain.model.ProjectPolicy
import com.municipal.msmp.domain.model.ProjectRegisterFilter
import com.municipal.msmp.domain.model.ProjectRiskStatus
import com.municipal.msmp.domain.model.ProjectStatus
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
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProjectsDashboardUiState(
    val isLoading: Boolean = true,
    val officerName: String = "Project Manager",
    val summary: ProjectDashboardSummary = ProjectDashboardSummary(),
    val attentionProjects: List<MunicipalProjectSummary> = emptyList(),
    val recentProjects: List<MunicipalProjectSummary> = emptyList(),
    val hasAccess: Boolean = true,
    val canManageRegister: Boolean = false,
    val canViewFinancials: Boolean = false
)

class ProjectsDashboardViewModel(
    private val repository: ProjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectsDashboardUiState())
    val uiState: StateFlow<ProjectsDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                sessionManager.currentUser,
                repository.observeDashboardSummary(),
                repository.observeAllProjects()
            ) { user, summary, projects ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                ProjectsDashboardUiState(
                    isLoading = false,
                    officerName = user?.fullName ?: "Project Manager",
                    summary = summary,
                    attentionProjects = projects.filter { it.needsAttention }.take(6),
                    recentProjects = projects.take(6),
                    hasAccess = user != null && ProjectPolicy.canViewProjects(roles),
                    canManageRegister = ProjectPolicy.canManageRegisterAndPlanning(roles),
                    canViewFinancials = ProjectPolicy.canViewInternalFinancials(roles)
                )
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: ProjectRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProjectsDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class ProjectRegisterUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedFilter: ProjectRegisterFilter = ProjectRegisterFilter.ALL,
    val allProjects: List<MunicipalProjectSummary> = emptyList(),
    val filteredProjects: List<MunicipalProjectSummary> = emptyList(),
    val hasAccess: Boolean = true,
    val canManageRegister: Boolean = false
)

class ProjectRegisterViewModel(
    private val repository: ProjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectRegisterUiState())
    val uiState: StateFlow<ProjectRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                sessionManager.currentUser,
                repository.observeAllProjects()
            ) { user, projects ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                roles to projects
            }.collect { (roles, projects) ->
                _uiState.update { cur ->
                    val next = cur.copy(
                        isLoading = false,
                        allProjects = projects,
                        hasAccess = ProjectPolicy.canViewProjects(roles),
                        canManageRegister = ProjectPolicy.canManageRegisterAndPlanning(roles)
                    )
                    next.copy(filteredProjects = applyFilters(next))
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { cur ->
            val next = cur.copy(searchQuery = query)
            next.copy(filteredProjects = applyFilters(next))
        }
    }

    fun onFilterSelected(filter: ProjectRegisterFilter) {
        _uiState.update { cur ->
            val next = cur.copy(selectedFilter = filter)
            next.copy(filteredProjects = applyFilters(next))
        }
    }

    private fun applyFilters(state: ProjectRegisterUiState): List<MunicipalProjectSummary> {
        val q = state.searchQuery.trim().lowercase()
        return state.allProjects.filter { p ->
            val matchesFilter = when (state.selectedFilter) {
                ProjectRegisterFilter.ALL -> true
                ProjectRegisterFilter.PLANNED -> p.status == ProjectStatus.PLANNED
                ProjectRegisterFilter.ACTIVE -> p.status == ProjectStatus.ACTIVE
                ProjectRegisterFilter.DELAYED -> p.isEffectivelyDelayed
                ProjectRegisterFilter.NEEDS_ATTENTION -> p.needsAttention
                ProjectRegisterFilter.COMPLETED -> p.status == ProjectStatus.COMPLETED
            }
            val matchesQuery = q.isEmpty() ||
                p.projectReference.lowercase().contains(q) ||
                p.title.lowercase().contains(q) ||
                p.departmentName.lowercase().contains(q) ||
                p.locationSummary.lowercase().contains(q) ||
                p.projectManagerName.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            repository: ProjectRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProjectRegisterViewModel(repository, sessionManager) as T
        }
    }
}

data class RegisterOrEditProjectUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val existingProject: MunicipalProjectDetail? = null,
    val departments: List<ProjectDepartmentOption> = emptyList(),
    val staffUsers: List<ProjectUserOption> = emptyList(),
    val wards: List<ProjectWardOption> = emptyList(),
    val suburbs: List<ProjectSuburbOption> = emptyList(),
    val canManageRegister: Boolean = false,
    val canPublishToCitizens: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class RegisterOrEditProjectViewModel(
    private val projectId: Long?,
    private val repository: ProjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegisterOrEditProjectUiState(isEditing = projectId != null && projectId > 0L)
    )
    val uiState: StateFlow<RegisterOrEditProjectUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val options = repository.getFormReferenceOptions()
            val existing = if (projectId != null && projectId > 0L) {
                repository.observeProjectDetail(projectId).firstOrNull()
            } else {
                null
            }
            val roles = sessionManager.currentUser.value?.roles
                ?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    existingProject = existing,
                    departments = options.departments,
                    staffUsers = options.staffUsers,
                    wards = options.wards,
                    suburbs = options.suburbs,
                    canManageRegister = ProjectPolicy.canManageRegisterAndPlanning(roles),
                    canPublishToCitizens = ProjectPolicy.canPublishToCitizens(roles)
                )
            }
        }
    }

    fun saveProject(input: SaveProjectInput, onSaved: (Long) -> Unit) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repository.saveProject(actorId, input)) {
                is ProjectActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSaved(res.recordId)
                }
                is ProjectActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            projectId: Long?,
            repository: ProjectRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RegisterOrEditProjectViewModel(projectId, repository, sessionManager) as T
        }
    }
}

data class ProjectDetailUiState(
    val isLoading: Boolean = true,
    val detail: MunicipalProjectDetail? = null,
    val staffUsers: List<ProjectUserOption> = emptyList(),
    val stagedProgressAttachments: List<StagedProjectAttachmentInput> = emptyList(),
    val canManageRegisterAndPlanning: Boolean = false,
    val canRecordProgress: Boolean = false,
    val canMonitorRisks: Boolean = false,
    val canManageFinancials: Boolean = false,
    val canViewFinancials: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class ProjectDetailViewModel(
    private val projectId: Long,
    private val repository: ProjectRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectDetailUiState())
    val uiState: StateFlow<ProjectDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val options = repository.getFormReferenceOptions()
            _uiState.update { it.copy(staffUsers = options.staffUsers) }

            combine(
                sessionManager.currentUser,
                repository.observeProjectDetail(projectId)
            ) { user, detail ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                roles to detail
            }.collect { (roles, detail) ->
                _uiState.update { cur ->
                    cur.copy(
                        isLoading = false,
                        detail = detail,
                        canManageRegisterAndPlanning = ProjectPolicy.canManageRegisterAndPlanning(roles),
                        canRecordProgress = ProjectPolicy.canRecordProgress(roles),
                        canMonitorRisks = ProjectPolicy.canMonitorAndManageRisks(roles),
                        canManageFinancials = ProjectPolicy.canManageFinancials(roles),
                        canViewFinancials = ProjectPolicy.canViewInternalFinancials(roles)
                    )
                }
            }
        }
    }

    fun stagePickedEvidenceForProgress(uri: Uri) {
        viewModelScope.launch {
            when (val res = attachmentStorageManager.copyPickedProjectAttachmentToManagedStorage(uri)) {
                is StoredAttachmentResult.Success -> {
                    val cat = if (res.mimeType.startsWith("image/")) {
                        ProjectAttachmentCategory.SITE_PHOTO
                    } else {
                        ProjectAttachmentCategory.PROGRESS_EVIDENCE
                    }
                    val staged = StagedProjectAttachmentInput(
                        attachmentCategory = cat,
                        title = res.fileName,
                        fileName = res.fileName,
                        relativeStoragePath = res.relativeStoragePath,
                        mimeType = res.mimeType,
                        fileSizeBytes = res.fileSizeBytes,
                        isConfidential = false,
                        isPublicVisible = true
                    )
                    _uiState.update {
                        it.copy(
                            stagedProgressAttachments = it.stagedProgressAttachments + staged,
                            actionErrorMessage = null
                        )
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(actionErrorMessage = res.message) }
                }
            }
        }
    }

    fun removeStagedAttachment(index: Int) {
        _uiState.update { cur ->
            val removed = cur.stagedProgressAttachments.getOrNull(index)
            if (removed != null) {
                attachmentStorageManager.deleteManagedFile(removed.relativeStoragePath)
            }
            cur.copy(
                stagedProgressAttachments = cur.stagedProgressAttachments.filterIndexed { i, _ -> i != index }
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionSuccessMessage = null, actionErrorMessage = null) }
    }

    fun addPhase(input: AddProjectPhaseInput, onSuccess: () -> Unit) = performAction(onSuccess) { actorId ->
        repository.addPhase(actorId, input)
    }

    fun updatePhaseStatus(phaseId: Long, status: ProjectPhaseStatus) = performAction({}) { actorId ->
        repository.updatePhaseStatus(actorId, phaseId, status)
    }

    fun addActivity(input: AddProjectActivityInput, onSuccess: () -> Unit) = performAction(onSuccess) { actorId ->
        repository.addActivity(actorId, input)
    }

    fun updateActivityStatus(activityId: Long, status: ProjectActivityStatus) = performAction({}) { actorId ->
        repository.updateActivityStatus(actorId, activityId, status)
    }

    fun addMilestone(input: AddProjectMilestoneInput, onSuccess: () -> Unit) = performAction(onSuccess) { actorId ->
        repository.addMilestone(actorId, input)
    }

    fun updateMilestoneStatus(
        milestoneId: Long,
        status: ProjectMilestoneStatus,
        notes: String?
    ) = performAction({}) { actorId ->
        repository.updateMilestoneStatus(actorId, milestoneId, status, notes)
    }

    fun recordProgressUpdate(input: RecordProjectProgressInput, onSuccess: () -> Unit) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = repository.recordProgressUpdate(actorId, input)) {
                is ProjectActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            stagedProgressAttachments = emptyList(),
                            actionSuccessMessage = res.message
                        )
                    }
                    onSuccess()
                }
                is ProjectActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = res.message) }
                }
            }
        }
    }

    fun saveRisk(input: SaveProjectRiskInput, onSuccess: () -> Unit) = performAction(onSuccess) { actorId ->
        repository.saveRisk(actorId, input)
    }

    fun updateRiskStatus(riskId: Long, status: ProjectRiskStatus, correctiveAction: String?) =
        performAction({}) { actorId ->
            repository.updateRiskStatus(actorId, riskId, status, correctiveAction)
        }

    fun saveBudget(input: SaveProjectBudgetInput, onSuccess: () -> Unit) = performAction(onSuccess) { actorId ->
        repository.saveProjectBudget(actorId, input)
    }

    fun recordExpenditure(input: RecordProjectExpenditureInput, onSuccess: () -> Unit) =
        performAction(onSuccess) { actorId ->
            repository.recordExpenditure(actorId, input)
        }

    fun uploadDirectAttachment(
        uri: Uri,
        category: ProjectAttachmentCategory,
        title: String,
        isConfidential: Boolean,
        isPublicVisible: Boolean
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val copied = attachmentStorageManager.copyPickedProjectAttachmentToManagedStorage(uri)) {
                is StoredAttachmentResult.Success -> {
                    val staged = StagedProjectAttachmentInput(
                        attachmentCategory = category,
                        title = title.ifBlank { copied.fileName },
                        fileName = copied.fileName,
                        relativeStoragePath = copied.relativeStoragePath,
                        mimeType = copied.mimeType,
                        fileSizeBytes = copied.fileSizeBytes,
                        isConfidential = isConfidential,
                        isPublicVisible = isPublicVisible
                    )
                    when (val res = repository.addProjectAttachment(actorId, projectId, staged)) {
                        is ProjectActionResult.Success -> {
                            _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = res.message) }
                        }
                        is ProjectActionResult.Failure -> {
                            attachmentStorageManager.deleteManagedFile(copied.relativeStoragePath)
                            _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = res.message) }
                        }
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = copied.message) }
                }
            }
        }
    }

    fun assignTeamMember(input: AddProjectAssignmentInput, onSuccess: () -> Unit) =
        performAction(onSuccess) { actorId ->
            repository.assignTeamMember(actorId, input)
        }

    fun deactivateTeamAssignment(assignmentId: Long) = performAction({}) { actorId ->
        repository.deactivateTeamAssignment(actorId, assignmentId)
    }

    private fun performAction(
        onSuccess: () -> Unit,
        block: suspend (Long) -> ProjectActionResult
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = block(actorId)) {
                is ProjectActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = res.message) }
                    onSuccess()
                }
                is ProjectActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            projectId: Long,
            repository: ProjectRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProjectDetailViewModel(projectId, repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class ProjectFinancialsUiState(
    val isLoading: Boolean = true,
    val portfolio: ProjectFinancialPortfolioSummary = ProjectFinancialPortfolioSummary(),
    val hasAccess: Boolean = true,
    val canManageFinancials: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class ProjectFinancialsViewModel(
    private val repository: ProjectRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProjectFinancialsUiState())
    val uiState: StateFlow<ProjectFinancialsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                sessionManager.currentUser,
                repository.observeFinancialPortfolio()
            ) { user, portfolio ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                roles to portfolio
            }.collect { (roles, portfolio) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        portfolio = portfolio,
                        hasAccess = ProjectPolicy.canViewInternalFinancials(roles),
                        canManageFinancials = ProjectPolicy.canManageFinancials(roles)
                    )
                }
            }
        }
    }

    fun recordExpenditure(input: RecordProjectExpenditureInput, onSuccess: () -> Unit) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = repository.recordExpenditure(actorId, input)) {
                is ProjectActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = res.message) }
                    onSuccess()
                }
                is ProjectActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ProjectRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProjectFinancialsViewModel(repository, sessionManager) as T
        }
    }
}

data class PublicProjectsUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val allProjects: List<PublicMunicipalProjectRecord> = emptyList(),
    val filteredProjects: List<PublicMunicipalProjectRecord> = emptyList()
)

class PublicProjectsViewModel(
    private val repository: ProjectRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicProjectsUiState())
    val uiState: StateFlow<PublicProjectsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.observePublishedCitizenProjects().collect { projects ->
                _uiState.update { cur ->
                    val next = cur.copy(isLoading = false, allProjects = projects)
                    next.copy(filteredProjects = filter(next))
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { cur ->
            val next = cur.copy(searchQuery = query)
            next.copy(filteredProjects = filter(next))
        }
    }

    private fun filter(state: PublicProjectsUiState): List<PublicMunicipalProjectRecord> {
        val q = state.searchQuery.trim().lowercase()
        if (q.isEmpty()) return state.allProjects
        return state.allProjects.filter { p ->
            p.projectReference.lowercase().contains(q) ||
                p.title.lowercase().contains(q) ||
                p.publicDescription.lowercase().contains(q) ||
                p.publicLocation.lowercase().contains(q) ||
                p.departmentName.lowercase().contains(q) ||
                (p.wardName?.lowercase()?.contains(q) == true)
        }
    }

    companion object {
        fun provideFactory(
            repository: ProjectRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PublicProjectsViewModel(repository) as T
        }
    }
}
