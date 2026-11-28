package com.municipal.msmp.presentation.screens.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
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

data class TechnicianManagementUiState(
    val isLoading: Boolean = true,
    val technicians: List<TechnicianProfileSummary> = emptyList(),
    val departments: List<DepartmentSummary> = emptyList(),
    val categories: List<MaintenanceCategory> = emptyList(),
    val pendingReassignments: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val selectedCategoryFilterId: Long? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class TechnicianManagementViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val maintenanceRepository: MaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TechnicianManagementUiState())
    val uiState: StateFlow<TechnicianManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeTechnicians(),
                workflowRepository.observeActiveDepartments(),
                maintenanceRepository.observeActiveCategories(),
                workflowRepository.observeAllOperationalRequests()
            ) { technicians, departments, categories, requests ->
                val reassignments = requests.filter { it.hasPendingReassignmentRequest }
                _uiState.value.copy(
                    isLoading = false,
                    technicians = technicians,
                    departments = departments,
                    categories = categories,
                    pendingReassignments = reassignments
                )
            }.collect { updated ->
                _uiState.value = updated
            }
        }
    }

    fun onCategoryFilterSelected(categoryId: Long?) {
        _uiState.update { it.copy(selectedCategoryFilterId = categoryId) }
    }

    fun updateTechnicianOperationalProfile(
        technicianUserId: Long,
        departmentId: Long?,
        employmentStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        skillCategoryIds: List<Long>
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.updateTechnicianProfile(
                actorUserId = actorId,
                technicianUserId = technicianUserId,
                departmentId = departmentId,
                employmentStatus = employmentStatus,
                isFieldAvailable = isFieldAvailable,
                skillCategoryIds = skillCategoryIds
            )
        }
    }

    fun reassignRequestToTechnician(
        requestId: Long,
        newTechnicianUserId: Long,
        notes: String
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.assignTechnician(
                requestId = requestId,
                actorUserId = actorId,
                technicianUserId = newTechnicianUserId,
                assignmentNotes = notes
            )
        }
    }

    private fun executeAction(block: suspend () -> WorkflowActionResult) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            when (val res = block()) {
                is WorkflowActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is WorkflowActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            workflowRepository: MaintenanceWorkflowRepository,
            maintenanceRepository: MaintenanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TechnicianManagementViewModel(
                    workflowRepository,
                    maintenanceRepository,
                    sessionManager
                ) as T
        }
    }
}
