package com.municipal.msmp.presentation.screens.facility

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.FacilityDayAvailability
import com.municipal.msmp.domain.model.TimeSlotAvailability
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FacilityAvailabilityCalendarUiState(
    val isLoading: Boolean = true,
    val selectedDateEpochDay: Long = LocalDate.now().toEpochDay(),
    val selectableDates: List<Long> = (0L..29L).map { LocalDate.now().plusDays(it).toEpochDay() },
    val dayAvailability: FacilityDayAvailability? = null,
    val selectedStartMinutes: Int? = null,
    val selectedEndMinutes: Int? = null,
    val selectionNotice: String? = null,
    val errorMessage: String? = null
) {
    val hasValidSelection: Boolean
        get() = selectedStartMinutes != null &&
            selectedEndMinutes != null &&
            selectedEndMinutes > selectedStartMinutes &&
            dayAvailability?.isDayBlocked == false
}

class FacilityAvailabilityCalendarViewModel(
    private val facilityId: Long,
    private val repository: FacilityBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityAvailabilityCalendarUiState())
    val uiState: StateFlow<FacilityAvailabilityCalendarUiState> = _uiState.asStateFlow()

    init {
        loadDayAvailability(LocalDate.now().toEpochDay())
    }

    fun selectDate(epochDay: Long) {
        _uiState.update {
            it.copy(
                selectedDateEpochDay = epochDay,
                selectedStartMinutes = null,
                selectedEndMinutes = null,
                selectionNotice = null
            )
        }
        loadDayAvailability(epochDay)
    }

    fun refresh() {
        loadDayAvailability(_uiState.value.selectedDateEpochDay)
    }

    fun onSlotClicked(slot: TimeSlotAvailability) {
        if (!slot.isBookable) {
            _uiState.update {
                it.copy(
                    selectionNotice = "${slot.label} is unavailable (${slot.status.displayName}). Choose an open green slot."
                )
            }
            return
        }

        val current = _uiState.value
        val slots = current.dayAvailability?.slots.orEmpty()
        val curStart = current.selectedStartMinutes
        val curEnd = current.selectedEndMinutes

        if (curStart == null || curEnd == null) {
            _uiState.update {
                it.copy(
                    selectedStartMinutes = slot.startMinutes,
                    selectedEndMinutes = slot.endMinutes,
                    selectionNotice = null
                )
            }
            return
        }

        // Clicking an already single-selected slot deselects it.
        if (curStart == slot.startMinutes && curEnd == slot.endMinutes) {
            _uiState.update {
                it.copy(
                    selectedStartMinutes = null,
                    selectedEndMinutes = null,
                    selectionNotice = null
                )
            }
            return
        }

        val rangeStart = minOf(curStart, slot.startMinutes)
        val rangeEnd = maxOf(curEnd, slot.endMinutes)
        val rangeSlots = slots.filter { it.startMinutes >= rangeStart && it.endMinutes <= rangeEnd }
        val allBookable = rangeSlots.isNotEmpty() && rangeSlots.all { it.isBookable }

        if (allBookable) {
            _uiState.update {
                it.copy(
                    selectedStartMinutes = rangeStart,
                    selectedEndMinutes = rangeEnd,
                    selectionNotice = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    selectedStartMinutes = slot.startMinutes,
                    selectedEndMinutes = slot.endMinutes,
                    selectionNotice = "Range reset because intermediate slots are unavailable. Selected ${slot.label}."
                )
            }
        }
    }

    fun clearSelection() {
        _uiState.update {
            it.copy(
                selectedStartMinutes = null,
                selectedEndMinutes = null,
                selectionNotice = null
            )
        }
    }

    private fun loadDayAvailability(epochDay: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val availability = repository.getFacilityDayAvailability(facilityId, epochDay)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        dayAvailability = availability,
                        errorMessage = if (availability == null) "Facility not found." else null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to check facility availability."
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
                return FacilityAvailabilityCalendarViewModel(facilityId, repository) as T
            }
        }
    }
}
