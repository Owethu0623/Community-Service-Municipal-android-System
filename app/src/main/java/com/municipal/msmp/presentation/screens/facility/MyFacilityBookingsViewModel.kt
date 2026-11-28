package com.municipal.msmp.presentation.screens.facility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MyFacilityBookingsUiState(
    val isLoading: Boolean = true,
    val allBookings: List<FacilityBookingDetail> = emptyList(),
    val filteredBookings: List<FacilityBookingDetail> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: BookingApplicationStatus? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MyFacilityBookingsViewModel(
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyFacilityBookingsUiState())
    val uiState: StateFlow<MyFacilityBookingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                sessionManager.currentUser
                    .flatMapLatest { user ->
                        if (user == null) flowOf(emptyList())
                        else repository.observeCitizenBookings(user.userId)
                    }
                    .collect { bookings ->
                        _uiState.update { current ->
                            val next = current.copy(
                                isLoading = false,
                                allBookings = bookings,
                                errorMessage = null
                            )
                            next.copy(filteredBookings = applyFilters(next))
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load your facility bookings."
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { current ->
            val next = current.copy(searchQuery = query)
            next.copy(filteredBookings = applyFilters(next))
        }
    }

    fun selectStatusFilter(status: BookingApplicationStatus?) {
        _uiState.update { current ->
            val next = current.copy(selectedStatus = status)
            next.copy(filteredBookings = applyFilters(next))
        }
    }

    private fun applyFilters(state: MyFacilityBookingsUiState): List<FacilityBookingDetail> {
        val q = state.searchQuery.trim().lowercase()
        return state.allBookings.filter { booking ->
            val matchesStatus = state.selectedStatus == null ||
                booking.applicationStatus == state.selectedStatus
            val matchesQuery = q.isEmpty() ||
                booking.bookingReference.lowercase().contains(q) ||
                booking.facilityNameSnapshot.lowercase().contains(q) ||
                booking.eventType.lowercase().contains(q)
            matchesStatus && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyFacilityBookingsViewModel(repository, sessionManager) as T
            }
        }
    }
}
