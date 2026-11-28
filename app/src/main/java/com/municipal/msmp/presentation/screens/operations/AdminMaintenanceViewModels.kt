package com.municipal.msmp.presentation.screens.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AdminMaintenanceDashboardStats
import com.municipal.msmp.domain.model.AdminRequestFilter
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.TechnicianProfileSummary
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.MaintenanceRepository
import com.municipal.msmp.domain.repository.MaintenanceWorkflowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdminMaintenanceDashboardUiState(
    val adminName: String = "",
    val isLoading: Boolean = true,
    val stats: AdminMaintenanceDashboardStats = AdminMaintenanceDashboardStats(),
    val urgentOrOverdueRequests: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val intakeQueue: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val activeTechnicianCount: Int = 0,
    val pendingReassignmentsCount: Int = 0
)

class AdminMaintenanceDashboardViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminMaintenanceDashboardUiState(
            adminName = sessionManager.currentUser.value?.fullName ?: "Municipal Administrator"
        )
    )
    val uiState: StateFlow<AdminMaintenanceDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeAllOperationalRequests(),
                workflowRepository.observeTechnicians()
            ) { requests, technicians ->
                val now = System.currentTimeMillis()
                val stats = AdminMaintenanceDashboardStats(
                    totalRequests = requests.size,
                    newlySubmitted = requests.count { it.status == MaintenanceRequestStatus.SUBMITTED },
                    awaitingReview = requests.count {
                        it.status == MaintenanceRequestStatus.SUBMITTED ||
                            it.status == MaintenanceRequestStatus.UNDER_REVIEW ||
                            it.status == MaintenanceRequestStatus.INFORMATION_REQUIRED
                    },
                    approved = requests.count {
                        it.status == MaintenanceRequestStatus.APPROVED ||
                            it.status == MaintenanceRequestStatus.PLANNING
                    },
                    assigned = requests.count {
                        it.status == MaintenanceRequestStatus.ASSIGNED ||
                            it.status == MaintenanceRequestStatus.ACKNOWLEDGED
                    },
                    inProgress = requests.count {
                        it.status == MaintenanceRequestStatus.IN_PROGRESS ||
                            it.status == MaintenanceRequestStatus.RETURNED_FOR_REWORK
                    },
                    onHold = requests.count { it.status == MaintenanceRequestStatus.ON_HOLD },
                    awaitingVerification = requests.count {
                        it.status == MaintenanceRequestStatus.COMPLETION_SUBMITTED ||
                            it.status == MaintenanceRequestStatus.VERIFICATION_REQUIRED
                    },
                    completed = requests.count { it.status == MaintenanceRequestStatus.COMPLETED },
                    overdue = requests.count { it.isOverdue(now) }
                )

                val intake = requests.filter {
                    it.status == MaintenanceRequestStatus.SUBMITTED ||
                        it.status == MaintenanceRequestStatus.UNDER_REVIEW ||
                        it.status == MaintenanceRequestStatus.INFORMATION_REQUIRED ||
                        it.status == MaintenanceRequestStatus.APPROVED
                }.take(6)

                val urgent = requests.filter {
                    !it.status.isTerminal &&
                        (it.isOverdue(now) || it.priority == MaintenancePriority.URGENT)
                }.take(5)

                AdminMaintenanceDashboardUiState(
                    adminName = sessionManager.currentUser.value?.fullName ?: "Municipal Administrator",
                    isLoading = false,
                    stats = stats,
                    urgentOrOverdueRequests = urgent,
                    intakeQueue = intake,
                    activeTechnicianCount = technicians.count { it.isEligibleForAssignment },
                    pendingReassignmentsCount = requests.count { it.hasPendingReassignmentRequest }
                )
            }.collect { updated ->
                _uiState.value = updated
            }
        }
    }

    companion object {
        fun provideFactory(
            workflowRepository: MaintenanceWorkflowRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AdminMaintenanceDashboardViewModel(workflowRepository, sessionManager) as T
        }
    }
}

data class AdminRequestManagementUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedStatusFilter: AdminRequestFilter = AdminRequestFilter.ALL,
    val selectedCategoryId: Long? = null,
    val selectedPriority: MaintenancePriority? = null,
    val selectedDepartmentId: Long? = null,
    val selectedWard: String? = null,
    val categories: List<MaintenanceCategory> = emptyList(),
    val departments: List<DepartmentSummary> = emptyList(),
    val availableWards: List<String> = emptyList(),
    val allRequests: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val filteredRequests: List<OperationalMaintenanceRequestDetail> = emptyList()
)

class AdminRequestManagementViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRequestManagementUiState())
    val uiState: StateFlow<AdminRequestManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeAllOperationalRequests(),
                maintenanceRepository.observeActiveCategories(),
                workflowRepository.observeActiveDepartments()
            ) { requests, categories, departments ->
                Triple(requests, categories, departments)
            }.collect { (requests, categories, departments) ->
                val wards = requests
                    .mapNotNull { it.location.municipalWard?.trim()?.takeIf { w -> w.isNotEmpty() } }
                    .distinct()
                    .sorted()
                _uiState.update { current ->
                    val updated = current.copy(
                        isLoading = false,
                        categories = categories,
                        departments = departments,
                        availableWards = wards,
                        allRequests = requests
                    )
                    updated.copy(filteredRequests = applyFilters(updated))
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            val updated = current.copy(searchQuery = query)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun onStatusFilterSelected(filter: AdminRequestFilter) {
        _uiState.update { current ->
            val updated = current.copy(selectedStatusFilter = filter)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        _uiState.update { current ->
            val updated = current.copy(selectedCategoryId = categoryId)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun onPrioritySelected(priority: MaintenancePriority?) {
        _uiState.update { current ->
            val updated = current.copy(selectedPriority = priority)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun onDepartmentSelected(departmentId: Long?) {
        _uiState.update { current ->
            val updated = current.copy(selectedDepartmentId = departmentId)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun onWardSelected(ward: String?) {
        _uiState.update { current ->
            val updated = current.copy(selectedWard = ward)
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    fun clearAllFilters() {
        _uiState.update { current ->
            val updated = current.copy(
                searchQuery = "",
                selectedStatusFilter = AdminRequestFilter.ALL,
                selectedCategoryId = null,
                selectedPriority = null,
                selectedDepartmentId = null,
                selectedWard = null
            )
            updated.copy(filteredRequests = applyFilters(updated))
        }
    }

    private fun applyFilters(state: AdminRequestManagementUiState): List<OperationalMaintenanceRequestDetail> {
        val now = System.currentTimeMillis()
        val query = state.searchQuery.trim().lowercase()
        return state.allRequests.filter { req ->
            val matchesFilter = when (state.selectedStatusFilter) {
                AdminRequestFilter.ALL -> true
                AdminRequestFilter.NEWLY_SUBMITTED -> req.status == MaintenanceRequestStatus.SUBMITTED
                AdminRequestFilter.AWAITING_REVIEW -> req.status in setOf(
                    MaintenanceRequestStatus.SUBMITTED,
                    MaintenanceRequestStatus.UNDER_REVIEW,
                    MaintenanceRequestStatus.INFORMATION_REQUIRED
                )
                AdminRequestFilter.APPROVED -> req.status in setOf(
                    MaintenanceRequestStatus.APPROVED,
                    MaintenanceRequestStatus.PLANNING
                )
                AdminRequestFilter.ASSIGNED -> req.status in setOf(
                    MaintenanceRequestStatus.ASSIGNED,
                    MaintenanceRequestStatus.ACKNOWLEDGED
                )
                AdminRequestFilter.IN_PROGRESS -> req.status in setOf(
                    MaintenanceRequestStatus.IN_PROGRESS,
                    MaintenanceRequestStatus.RETURNED_FOR_REWORK
                )
                AdminRequestFilter.ON_HOLD -> req.status == MaintenanceRequestStatus.ON_HOLD
                AdminRequestFilter.AWAITING_VERIFICATION -> req.status in setOf(
                    MaintenanceRequestStatus.COMPLETION_SUBMITTED,
                    MaintenanceRequestStatus.VERIFICATION_REQUIRED
                )
                AdminRequestFilter.COMPLETED -> req.status == MaintenanceRequestStatus.COMPLETED
                AdminRequestFilter.OVERDUE -> req.isOverdue(now)
                AdminRequestFilter.REJECTED_OR_CANCELLED -> req.status in setOf(
                    MaintenanceRequestStatus.REJECTED,
                    MaintenanceRequestStatus.CANCELLED,
                    MaintenanceRequestStatus.CLOSED
                )
            }
            val matchesCategory = state.selectedCategoryId == null || req.category.categoryId == state.selectedCategoryId
            val matchesPriority = state.selectedPriority == null || req.priority == state.selectedPriority
            val matchesDepartment = state.selectedDepartmentId == null || req.assignedDepartmentId == state.selectedDepartmentId
            val matchesWard = state.selectedWard == null || req.location.municipalWard.equals(state.selectedWard, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                req.requestReference.lowercase().contains(query) ||
                req.title.lowercase().contains(query) ||
                req.citizenFullName.lowercase().contains(query) ||
                req.location.suburbOrArea.lowercase().contains(query)

            matchesFilter && matchesCategory && matchesPriority && matchesDepartment && matchesWard && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            workflowRepository: MaintenanceWorkflowRepository,
            maintenanceRepository: MaintenanceRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AdminRequestManagementViewModel(workflowRepository, maintenanceRepository) as T
        }
    }
}

data class AdminRequestDetailUiState(
    val isLoading: Boolean = true,
    val detail: OperationalMaintenanceRequestDetail? = null,
    val departments: List<DepartmentSummary> = emptyList(),
    val technicians: List<TechnicianProfileSummary> = emptyList(),
    val duplicateCandidates: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class AdminRequestDetailViewModel(
    private val requestId: Long,
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminRequestDetailUiState())
    val uiState: StateFlow<AdminRequestDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeOperationalRequestById(requestId),
                workflowRepository.observeActiveDepartments(),
                workflowRepository.observeTechnicians(),
                workflowRepository.observeAllOperationalRequests()
            ) { detail, departments, technicians, allRequests ->
                val candidates = allRequests.filter {
                    it.requestId != requestId && it.duplicateOfRequestId == null
                }
                _uiState.value.copy(
                    isLoading = false,
                    detail = detail,
                    departments = departments,
                    technicians = technicians,
                    duplicateCandidates = candidates
                )
            }.collect { updated ->
                _uiState.value = updated
            }
        }
    }

    fun submitReview(
        decision: ReviewDecision,
        citizenFacingExplanation: String?,
        internalNotes: String?,
        duplicateOfRequestId: Long? = null
    ) {
        val adminId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.reviewRequest(
                requestId = requestId,
                adminUserId = adminId,
                decision = decision,
                citizenFacingExplanation = citizenFacingExplanation,
                internalNotes = internalNotes,
                duplicateOfRequestId = duplicateOfRequestId
            )
        }
    }

    fun updatePriority(
        newPriority: MaintenancePriority,
        reason: String,
        slaHoursFromNow: Int? = null
    ) {
        val adminId = sessionManager.currentUser.value?.userId ?: return
        val deadline = slaHoursFromNow?.let { hours ->
            System.currentTimeMillis() + hours * 3_600_000L
        }
        executeAction {
            workflowRepository.assignOrUpdatePriority(
                requestId = requestId,
                adminUserId = adminId,
                newPriority = newPriority,
                reason = reason,
                slaDeadlineEpochMillis = deadline
            )
        }
    }

    fun updateDepartment(
        departmentId: Long,
        reason: String
    ) {
        val adminId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.assignOrUpdateDepartment(
                requestId = requestId,
                adminUserId = adminId,
                departmentId = departmentId,
                reason = reason
            )
        }
    }

    fun assignTechnician(
        technicianUserId: Long,
        assignmentNotes: String?
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.assignTechnician(
                requestId = requestId,
                actorUserId = actorId,
                technicianUserId = technicianUserId,
                assignmentNotes = assignmentNotes
            )
        }
    }

    fun clearBanners() {
        _uiState.update { it.copy(actionSuccessMessage = null, actionErrorMessage = null) }
    }

    private fun executeAction(block: suspend () -> WorkflowActionResult) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            when (val result = block()) {
                is WorkflowActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = result.message)
                }
                is WorkflowActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = result.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            requestId: Long,
            workflowRepository: MaintenanceWorkflowRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AdminRequestDetailViewModel(requestId, workflowRepository, sessionManager) as T
        }
    }
}
