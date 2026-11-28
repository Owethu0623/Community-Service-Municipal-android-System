package com.municipal.msmp.presentation.screens.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.MaintenanceRequestDetail
import com.municipal.msmp.domain.model.MaintenanceRequestFilter
import com.municipal.msmp.domain.repository.MaintenanceRepository
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyMaintenanceRequestsUiState(
    val isLoading: Boolean = true,
    val allRequests: List<MaintenanceRequestDetail> = emptyList(),
    val filteredRequests: List<MaintenanceRequestDetail> = emptyList(),
    val selectedFilter: MaintenanceRequestFilter = MaintenanceRequestFilter.ALL,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class MyMaintenanceRequestsViewModel(
    private val maintenanceRepository: MaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyMaintenanceRequestsUiState())
    val uiState: StateFlow<MyMaintenanceRequestsUiState> = _uiState.asStateFlow()

    private var observationJob: Job? = null

    init {
        observeActiveCitizenSession()
    }

    private fun observeActiveCitizenSession() {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                observationJob?.cancel()
                if (user == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allRequests = emptyList(),
                            filteredRequests = emptyList(),
                            errorMessage = "Please sign in as a citizen to view your maintenance requests."
                        )
                    }
                } else {
                    subscribeToRequests(user.userId)
                }
            }
        }
    }

    private fun subscribeToRequests(citizenUserId: Long) {
        observationJob?.cancel()
        observationJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            maintenanceRepository.observeCitizenRequests(citizenUserId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load maintenance requests."
                        )
                    }
                }
                .collect { requests ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            allRequests = requests,
                            filteredRequests = applyFilters(
                                requests = requests,
                                filter = state.selectedFilter,
                                query = state.searchQuery
                            ),
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun selectFilter(filter: MaintenanceRequestFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredRequests = applyFilters(
                    requests = state.allRequests,
                    filter = filter,
                    query = state.searchQuery
                )
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { state ->
            state.copy(
                searchQuery = query,
                filteredRequests = applyFilters(
                    requests = state.allRequests,
                    filter = state.selectedFilter,
                    query = query
                )
            )
        }
    }

    fun countForFilter(filter: MaintenanceRequestFilter): Int {
        val list = _uiState.value.allRequests
        return if (filter == MaintenanceRequestFilter.ALL) {
            list.size
        } else {
            list.count { it.status.filterBucket == filter }
        }
    }

    companion object {
        fun applyFilters(
            requests: List<MaintenanceRequestDetail>,
            filter: MaintenanceRequestFilter,
            query: String
        ): List<MaintenanceRequestDetail> {
            val cleanQuery = query.trim().lowercase(Locale.US)
            return requests.filter { item ->
                val matchesFilter = filter == MaintenanceRequestFilter.ALL ||
                    item.status.filterBucket == filter
                val matchesSearch = cleanQuery.isEmpty() ||
                    item.requestReference.lowercase(Locale.US).contains(cleanQuery) ||
                    item.title.lowercase(Locale.US).contains(cleanQuery)
                matchesFilter && matchesSearch
            }
        }

        fun provideFactory(
            maintenanceRepository: MaintenanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyMaintenanceRequestsViewModel(
                    maintenanceRepository = maintenanceRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
