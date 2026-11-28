package com.municipal.msmp.presentation.screens.facility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.FacilityCategory
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FacilityDirectoryUiState(
    val isLoading: Boolean = true,
    val categories: List<FacilityCategory> = emptyList(),
    val allFacilities: List<FacilityDetail> = emptyList(),
    val filteredFacilities: List<FacilityDetail> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val selectedLocationFilter: String = "ALL",
    val availableOnly: Boolean = false,
    val availableLocations: List<String> = emptyList(),
    val errorMessage: String? = null
)

class FacilityDirectoryViewModel(
    private val repository: FacilityBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityDirectoryUiState())
    val uiState: StateFlow<FacilityDirectoryUiState> = _uiState.asStateFlow()

    init {
        observeDirectory()
    }

    private fun observeDirectory() {
        viewModelScope.launch {
            try {
                combine(
                    repository.observeFacilityCategories(includeInactive = false),
                    repository.observeFacilities(includeInactive = false)
                ) { categories, facilities ->
                    categories to facilities
                }.collect { (categories, facilities) ->
                    val locations = facilities
                        .mapNotNull { it.municipalWard?.takeIf { w -> w.isNotBlank() } ?: it.suburbOrArea }
                        .distinct()
                        .sorted()
                    _uiState.update { current ->
                        val next = current.copy(
                            isLoading = false,
                            categories = categories,
                            allFacilities = facilities,
                            availableLocations = locations,
                            errorMessage = null
                        )
                        next.copy(filteredFacilities = applyFilters(next))
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load municipal facilities."
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            val next = current.copy(searchQuery = query)
            next.copy(filteredFacilities = applyFilters(next))
        }
    }

    fun selectCategory(categoryId: Long?) {
        _uiState.update { current ->
            val next = current.copy(selectedCategoryId = categoryId)
            next.copy(filteredFacilities = applyFilters(next))
        }
    }

    fun selectLocation(location: String) {
        _uiState.update { current ->
            val next = current.copy(selectedLocationFilter = location)
            next.copy(filteredFacilities = applyFilters(next))
        }
    }

    fun toggleAvailableOnly() {
        _uiState.update { current ->
            val next = current.copy(availableOnly = !current.availableOnly)
            next.copy(filteredFacilities = applyFilters(next))
        }
    }

    private fun applyFilters(state: FacilityDirectoryUiState): List<FacilityDetail> {
        val q = state.searchQuery.trim().lowercase()
        return state.allFacilities.filter { facility ->
            val matchesCategory = state.selectedCategoryId == null ||
                facility.category.categoryId == state.selectedCategoryId
            val matchesAvailability = !state.availableOnly || facility.canAcceptNewBookings
            val matchesLocation = state.selectedLocationFilter == "ALL" ||
                facility.municipalWard.equals(state.selectedLocationFilter, ignoreCase = true) ||
                facility.suburbOrArea.equals(state.selectedLocationFilter, ignoreCase = true)
            val matchesSearch = q.isEmpty() ||
                facility.name.lowercase().contains(q) ||
                facility.description.lowercase().contains(q) ||
                facility.physicalAddress.lowercase().contains(q) ||
                facility.suburbOrArea.lowercase().contains(q) ||
                (facility.municipalWard?.lowercase()?.contains(q) == true) ||
                facility.featuresSummary.lowercase().contains(q) ||
                facility.category.name.lowercase().contains(q)
            matchesCategory && matchesAvailability && matchesLocation && matchesSearch
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityDirectoryViewModel(repository) as T
            }
        }
    }
}
