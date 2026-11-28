package com.municipal.msmp.presentation.screens.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.MaintenanceActionResult
import com.municipal.msmp.domain.model.MaintenanceRequestDetail
import com.municipal.msmp.domain.repository.MaintenanceRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MaintenanceRequestDetailUiState(
    val isLoading: Boolean = true,
    val detail: MaintenanceRequestDetail? = null,
    val followUpCommentText: String = "",
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val errorMessage: String? = null
)

class MaintenanceRequestDetailViewModel(
    private val requestId: Long,
    private val maintenanceRepository: MaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaintenanceRequestDetailUiState())
    val uiState: StateFlow<MaintenanceRequestDetailUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        observeDetail()
    }

    private fun observeDetail() {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                observationJob?.cancel()
                if (user == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = null,
                            errorMessage = "Please sign in as the citizen who owns this request."
                        )
                    }
                } else {
                    subscribeToDetail(user.userId)
                }
            }
        }
    }

    private fun subscribeToDetail(citizenUserId: Long) {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            maintenanceRepository.observeCitizenRequestDetail(
                requestId = requestId,
                citizenUserId = citizenUserId
            )
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load request details."
                        )
                    }
                }
                .collect { detail ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = detail,
                            errorMessage = if (detail == null) {
                                "This maintenance request could not be found for your citizen account."
                            } else {
                                null
                            }
                        )
                    }
                }
        }
    }

    fun onFollowUpCommentChanged(value: String) {
        _uiState.update {
            it.copy(followUpCommentText = value, actionErrorMessage = null, actionSuccessMessage = null)
        }
    }

    fun submitFollowUpComment() {
        val user = sessionManager.currentUser.value ?: return
        val comment = _uiState.value.followUpCommentText
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null)
            }
            when (
                val result = maintenanceRepository.addCitizenFollowUpComment(
                    requestId = requestId,
                    citizenUserId = user.userId,
                    commentText = comment
                )
            ) {
                is MaintenanceActionResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        followUpCommentText = "",
                        actionSuccessMessage = result.message
                    )
                }

                is MaintenanceActionResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionErrorMessage = result.message
                    )
                }
            }
        }
    }

    fun cancelOrRequestCancellation(reason: String) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null)
            }
            when (
                val result = maintenanceRepository.cancelOrRequestCancellation(
                    requestId = requestId,
                    citizenUserId = user.userId,
                    reason = reason
                )
            ) {
                is MaintenanceActionResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionSuccessMessage = result.message
                    )
                }

                is MaintenanceActionResult.Failure -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        actionErrorMessage = result.message
                    )
                }
            }
        }
    }

    fun clearActionMessages() {
        _uiState.update { it.copy(actionSuccessMessage = null, actionErrorMessage = null) }
    }

    companion object {
        fun provideFactory(
            requestId: Long,
            maintenanceRepository: MaintenanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MaintenanceRequestDetailViewModel(
                    requestId = requestId,
                    maintenanceRepository = maintenanceRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
