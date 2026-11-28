package com.municipal.msmp.presentation.screens.operations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.CompletionChecklistItem
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.SupervisorDashboardStats
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.MaintenanceWorkflowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SupervisorDashboardUiState(
    val supervisorName: String = "",
    val isLoading: Boolean = true,
    val stats: SupervisorDashboardStats = SupervisorDashboardStats(),
    val verificationQueue: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val onHoldOrReassignmentQueue: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val activeFieldQueue: List<OperationalMaintenanceRequestDetail> = emptyList()
)

class SupervisorDashboardViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SupervisorDashboardUiState(
            supervisorName = sessionManager.currentUser.value?.fullName ?: "Operations Supervisor"
        )
    )
    val uiState: StateFlow<SupervisorDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            workflowRepository.observeAllOperationalRequests().collect { requests ->
                val stats = SupervisorDashboardStats(
                    totalRequests = requests.size,
                    awaitingReview = requests.count {
                        it.status == MaintenanceRequestStatus.SUBMITTED ||
                            it.status == MaintenanceRequestStatus.UNDER_REVIEW ||
                            it.status == MaintenanceRequestStatus.INFORMATION_REQUIRED
                    },
                    activeTechnicianAssignments = requests.count {
                        it.activeAssignment != null && !it.status.isTerminal
                    },
                    workInProgress = requests.count { it.status == MaintenanceRequestStatus.IN_PROGRESS },
                    jobsOnHold = requests.count { it.status == MaintenanceRequestStatus.ON_HOLD },
                    completionSubmissionsAwaitingVerification = requests.count {
                        it.status == MaintenanceRequestStatus.COMPLETION_SUBMITTED ||
                            it.status == MaintenanceRequestStatus.VERIFICATION_REQUIRED
                    },
                    returnedForRework = requests.count {
                        it.status == MaintenanceRequestStatus.RETURNED_FOR_REWORK
                    },
                    pendingReassignmentRequests = requests.count { it.hasPendingReassignmentRequest }
                )

                val verificationQueue = requests.filter {
                    it.status == MaintenanceRequestStatus.COMPLETION_SUBMITTED ||
                        it.status == MaintenanceRequestStatus.VERIFICATION_REQUIRED
                }
                val attentionQueue = requests.filter {
                    it.status == MaintenanceRequestStatus.ON_HOLD ||
                        it.status == MaintenanceRequestStatus.RETURNED_FOR_REWORK ||
                        it.hasPendingReassignmentRequest
                }
                val activeField = requests.filter {
                    it.status == MaintenanceRequestStatus.ASSIGNED ||
                        it.status == MaintenanceRequestStatus.ACKNOWLEDGED ||
                        it.status == MaintenanceRequestStatus.IN_PROGRESS
                }.take(8)

                _uiState.value = SupervisorDashboardUiState(
                    supervisorName = sessionManager.currentUser.value?.fullName ?: "Operations Supervisor",
                    isLoading = false,
                    stats = stats,
                    verificationQueue = verificationQueue,
                    onHoldOrReassignmentQueue = attentionQueue,
                    activeFieldQueue = activeField
                )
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
                SupervisorDashboardViewModel(workflowRepository, sessionManager) as T
        }
    }
}

data class SupervisorVerificationUiState(
    val isLoading: Boolean = true,
    val currentSupervisorUserId: Long = -1L,
    val detail: OperationalMaintenanceRequestDetail? = null,
    val checklistItems: List<CompletionChecklistItem> = emptyList(),
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
) {
    val isSelfVerificationBlocked: Boolean
        get() {
            val latest = detail?.latestVerification ?: return false
            return currentSupervisorUserId == latest.submittedByUserId ||
                currentSupervisorUserId == detail?.activeAssignment?.technicianUserId
        }
}

class SupervisorVerificationViewModel(
    private val requestId: Long,
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SupervisorVerificationUiState(
            currentSupervisorUserId = sessionManager.currentUser.value?.userId ?: -1L
        )
    )
    val uiState: StateFlow<SupervisorVerificationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeOperationalRequestById(requestId),
                workflowRepository.observeCompletionChecklist()
            ) { detail, checklist ->
                _uiState.value.copy(
                    isLoading = false,
                    currentSupervisorUserId = sessionManager.currentUser.value?.userId ?: -1L,
                    detail = detail,
                    checklistItems = checklist
                )
            }.collect { _uiState.value = it }
        }
    }

    fun submitVerificationDecision(
        decision: VerificationDecision,
        comments: String?
    ) {
        val supervisorId = sessionManager.currentUser.value?.userId ?: return
        val verificationId = _uiState.value.detail?.latestVerification?.verificationId
        if (verificationId == null) {
            _uiState.update {
                it.copy(actionErrorMessage = "No pending completion submission exists to verify.")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            when (
                val result = workflowRepository.verifyCompletion(
                    requestId = requestId,
                    verificationId = verificationId,
                    supervisorUserId = supervisorId,
                    decision = decision,
                    comments = comments
                )
            ) {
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
                SupervisorVerificationViewModel(requestId, workflowRepository, sessionManager) as T
        }
    }
}
