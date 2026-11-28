package com.municipal.msmp.presentation.screens.facility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FacilityDetailUiState(
    val isLoading: Boolean = true,
    val facility: FacilityDetail? = null,
    val errorMessage: String? = null
)

class FacilityDetailViewModel(
    private val facilityId: Long,
    private val repository: FacilityBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityDetailUiState())
    val uiState: StateFlow<FacilityDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.observeFacilityById(facilityId).collect { facility ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            facility = facility,
                            errorMessage = if (facility == null) "Facility record could not be found." else null
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load facility details."
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            facilityId: Long,
            repository: FacilityBookingRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityDetailViewModel(facilityId, repository) as T
            }
        }
    }
}
