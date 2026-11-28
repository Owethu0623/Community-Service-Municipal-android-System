package com.municipal.msmp.presentation.screens.maintenance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.repository.MaintenanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MaintenanceCategoriesUiState(
    val isLoading: Boolean = true,
    val categories: List<MaintenanceCategory> = emptyList(),
    val errorMessage: String? = null
)

class MaintenanceCategoriesViewModel(
    private val maintenanceRepository: MaintenanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MaintenanceCategoriesUiState())
    val uiState: StateFlow<MaintenanceCategoriesUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            maintenanceRepository.observeActiveCategories()
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load maintenance categories."
                        )
                    }
                }
                .collect { categories ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            categories = categories,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    companion object {
        fun provideFactory(
            maintenanceRepository: MaintenanceRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MaintenanceCategoriesViewModel(maintenanceRepository) as T
            }
        }
    }
}
