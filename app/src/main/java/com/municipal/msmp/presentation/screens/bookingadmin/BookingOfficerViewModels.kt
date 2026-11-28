package com.municipal.msmp.presentation.screens.bookingadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingAvailabilityHold
import com.municipal.msmp.domain.model.BookingChangeDecision
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingDashboardStats
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.BookingStatusHistoryItem
import com.municipal.msmp.domain.model.ClosureType
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityBookingActionResult
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.domain.model.FacilityCategory
import com.municipal.msmp.domain.model.FacilityDayAvailability
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.FacilityOperatingHours
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.RateType
import com.municipal.msmp.domain.model.UpsertFacilityInput
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import com.municipal.msmp.domain.repository.FinanceRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 1. Dashboard ViewModel
data class BookingOfficerDashboardUiState(
    val isLoading: Boolean = true,
    val officerName: String = "Booking Officer",
    val stats: BookingDashboardStats = BookingDashboardStats(),
    val recentQueue: List<FacilityBookingDetail> = emptyList(),
    val pendingChangeRequestsCount: Int = 0,
    val activeHoldsCount: Int = 0,
    val activeFacilitiesCount: Int = 0,
    val errorMessage: String? = null
)

class BookingOfficerDashboardViewModel(
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingOfficerDashboardUiState())
    val uiState: StateFlow<BookingOfficerDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    sessionManager.currentUser,
                    repository.observeAllBookingsOperational(),
                    repository.observeFacilities(includeInactive = true),
                    repository.observeActiveHolds()
                ) { user, bookings, facilities, holds ->
                    val today = LocalDate.now().toEpochDay()
                    val nonDraft = bookings.filter { it.applicationStatus != BookingApplicationStatus.DRAFT }
                    val stats = BookingDashboardStats(
                        totalApplications = nonDraft.size,
                        pendingApplications = nonDraft.count {
                            it.applicationStatus == BookingApplicationStatus.SUBMITTED ||
                                it.applicationStatus == BookingApplicationStatus.INFORMATION_REQUIRED
                        },
                        underReviewApplications = nonDraft.count {
                            it.applicationStatus == BookingApplicationStatus.UNDER_REVIEW
                        },
                        approvedApplications = nonDraft.count {
                            it.applicationStatus == BookingApplicationStatus.APPROVED
                        },
                        rejectedApplications = nonDraft.count {
                            it.applicationStatus == BookingApplicationStatus.REJECTED
                        },
                        upcomingConfirmedBookings = nonDraft.count {
                            it.confirmationStatus == BookingConfirmationStatus.CONFIRMED &&
                                it.bookingDateEpochDay >= today
                        }
                    )
                    val pendingChanges = bookings.sumOf { b ->
                        b.changeRequests.count { it.reviewDecision == BookingChangeDecision.PENDING }
                    }
                    val queue = nonDraft.filter {
                        !it.applicationStatus.isTerminal ||
                            it.changeRequests.any { c -> c.reviewDecision == BookingChangeDecision.PENDING }
                    }.take(8)
                    BookingOfficerDashboardUiState(
                        isLoading = false,
                        officerName = user?.fullName ?: "Booking Officer",
                        stats = stats,
                        recentQueue = queue,
                        pendingChangeRequestsCount = pendingChanges,
                        activeHoldsCount = holds.size,
                        activeFacilitiesCount = facilities.count { it.isActive }
                    )
                }.collect { next -> _uiState.value = next }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load booking dashboard."
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookingOfficerDashboardViewModel(repository, sessionManager) as T
            }
        }
    }
}

// 2. Application Queue & Filter ViewModel
data class BookingApplicationManagementUiState(
    val isLoading: Boolean = true,
    val allBookings: List<FacilityBookingDetail> = emptyList(),
    val filteredBookings: List<FacilityBookingDetail> = emptyList(),
    val facilities: List<FacilityDetail> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: BookingApplicationStatus? = null,
    val selectedFacilityId: Long? = null,
    val upcomingOnly: Boolean = false,
    val errorMessage: String? = null
)

class BookingApplicationManagementViewModel(
    private val repository: FacilityBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingApplicationManagementUiState())
    val uiState: StateFlow<BookingApplicationManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    repository.observeAllBookingsOperational(),
                    repository.observeFacilities(includeInactive = true)
                ) { bookings, facilities ->
                    bookings.filter { it.applicationStatus != BookingApplicationStatus.DRAFT } to facilities
                }.collect { (bookings, facilities) ->
                    _uiState.update { current ->
                        val next = current.copy(
                            isLoading = false,
                            allBookings = bookings,
                            facilities = facilities,
                            errorMessage = null
                        )
                        next.copy(filteredBookings = applyFilters(next))
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load booking applications."
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { cur -> cur.copy(searchQuery = query).let { it.copy(filteredBookings = applyFilters(it)) } }
    }

    fun selectStatus(status: BookingApplicationStatus?) {
        _uiState.update { cur -> cur.copy(selectedStatus = status).let { it.copy(filteredBookings = applyFilters(it)) } }
    }

    fun selectFacility(facilityId: Long?) {
        _uiState.update { cur -> cur.copy(selectedFacilityId = facilityId).let { it.copy(filteredBookings = applyFilters(it)) } }
    }

    fun toggleUpcomingOnly() {
        _uiState.update { cur -> cur.copy(upcomingOnly = !cur.upcomingOnly).let { it.copy(filteredBookings = applyFilters(it)) } }
    }

    private fun applyFilters(state: BookingApplicationManagementUiState): List<FacilityBookingDetail> {
        val q = state.searchQuery.trim().lowercase()
        val today = LocalDate.now().toEpochDay()
        return state.allBookings.filter { b ->
            val matchesStatus = state.selectedStatus == null || b.applicationStatus == state.selectedStatus
            val matchesFacility = state.selectedFacilityId == null || b.facilityId == state.selectedFacilityId
            val matchesUpcoming = !state.upcomingOnly || b.bookingDateEpochDay >= today
            val matchesSearch = q.isEmpty() ||
                b.bookingReference.lowercase().contains(q) ||
                b.applicantName.lowercase().contains(q) ||
                b.facilityNameSnapshot.lowercase().contains(q) ||
                b.eventType.lowercase().contains(q)
            matchesStatus && matchesFacility && matchesUpcoming && matchesSearch
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookingApplicationManagementViewModel(repository) as T
            }
        }
    }
}

// 3. Application Review ViewModel
data class BookingApplicationReviewUiState(
    val isLoading: Boolean = true,
    val booking: FacilityBookingDetail? = null,
    val linkedInvoice: InvoiceDetail? = null,
    val facilityDayAvailability: FacilityDayAvailability? = null,
    val citizenFeedbackInput: String = "",
    val internalCommentInput: String = "",
    val holdReasonInput: String = "",
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val loadErrorMessage: String? = null
)

class BookingApplicationReviewViewModel(
    private val bookingId: Long,
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager,
    private val financeRepository: FinanceRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingApplicationReviewUiState())
    val uiState: StateFlow<BookingApplicationReviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val invoiceFlow = financeRepository?.observeLatestInvoiceForBooking(bookingId)
                    ?: kotlinx.coroutines.flow.flowOf(null)
                combine(
                    repository.observeOperationalBookingDetail(bookingId),
                    invoiceFlow
                ) { booking, linkedInvoice -> booking to linkedInvoice }
                    .collect { (booking, linkedInvoice) ->
                        val availability = booking?.let {
                            repository.getFacilityDayAvailability(it.facilityId, it.bookingDateEpochDay)
                        }
                        _uiState.update { current ->
                            current.copy(
                                isLoading = false,
                                booking = booking,
                                linkedInvoice = linkedInvoice,
                                facilityDayAvailability = availability,
                                loadErrorMessage = if (booking == null) "Booking application not found." else null
                            )
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadErrorMessage = exception.message ?: "Unable to load application for review."
                    )
                }
            }
        }
    }

    fun onCitizenFeedbackChanged(value: String) = _uiState.update { it.copy(citizenFeedbackInput = value) }
    fun onInternalCommentChanged(value: String) = _uiState.update { it.copy(internalCommentInput = value) }
    fun onHoldReasonChanged(value: String) = _uiState.update { it.copy(holdReasonInput = value) }

    fun submitReview(decision: BookingReviewDecision) {
        val officer = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            val result = repository.reviewBookingApplication(
                bookingId = bookingId,
                officerUserId = officer.userId,
                decision = decision,
                citizenFeedback = state.citizenFeedbackInput,
                internalComments = state.internalCommentInput
            )
            handleResult(result)
            if (result is FacilityBookingActionResult.Success) {
                _uiState.update { it.copy(citizenFeedbackInput = "", internalCommentInput = "") }
            }
        }
    }

    fun placeHoldForBookingSlot() {
        val officer = sessionManager.currentUser.value ?: return
        val booking = _uiState.value.booking ?: return
        val reason = _uiState.value.holdReasonInput
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            val result = repository.placeTemporaryAvailabilityHold(
                facilityId = booking.facilityId,
                bookingId = booking.bookingId,
                officerUserId = officer.userId,
                dateEpochDay = booking.bookingDateEpochDay,
                startMinutes = booking.startTimeMinutes,
                endMinutes = booking.endTimeMinutes,
                reason = reason
            )
            handleResult(result)
            if (result is FacilityBookingActionResult.Success) {
                _uiState.update { it.copy(holdReasonInput = "") }
            }
        }
    }

    fun releaseHold(holdId: Long) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            handleResult(repository.releaseAvailabilityHold(holdId, officer.userId))
        }
    }

    fun reviewChangeRequest(cancellationId: Long, decision: BookingChangeDecision, notes: String?) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            handleResult(
                repository.reviewChangeOrCancellationRequest(
                    cancellationId = cancellationId,
                    officerUserId = officer.userId,
                    decision = decision,
                    decisionNotes = notes
                )
            )
        }
    }

    fun requestDemoInvoice() {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            handleResult(repository.requestDemoInvoice(bookingId, officer.userId))
        }
    }

    private fun handleResult(result: FacilityBookingActionResult) {
        when (result) {
            is FacilityBookingActionResult.Success -> _uiState.update {
                it.copy(isSubmittingAction = false, actionSuccessMessage = result.message)
            }
            is FacilityBookingActionResult.Failure -> _uiState.update {
                it.copy(isSubmittingAction = false, actionErrorMessage = result.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            bookingId: Long,
            repository: FacilityBookingRepository,
            sessionManager: SessionManager,
            financeRepository: FinanceRepository? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookingApplicationReviewViewModel(
                    bookingId,
                    repository,
                    sessionManager,
                    financeRepository
                ) as T
            }
        }
    }
}

// 4. Facility Administration ViewModel
data class FacilityManagementUiState(
    val isLoading: Boolean = true,
    val facilities: List<FacilityDetail> = emptyList(),
    val categories: List<FacilityCategory> = emptyList(),
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class FacilityManagementViewModel(
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityManagementUiState())
    val uiState: StateFlow<FacilityManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    repository.observeFacilities(includeInactive = true),
                    repository.observeFacilityCategories(includeInactive = true)
                ) { facilities, categories -> facilities to categories }
                    .collect { (facilities, categories) ->
                        _uiState.update {
                            it.copy(isLoading = false, facilities = facilities, categories = categories)
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, actionErrorMessage = exception.message ?: "Unable to load facilities.")
                }
            }
        }
    }

    fun upsertFacility(input: UpsertFacilityInput) {
        val user = sessionManager.currentUser.value ?: return
        runAction { repository.upsertFacility(user.userId, input) }
    }

    fun setFacilityStatus(facilityId: Long, isActive: Boolean, availability: FacilityAvailabilityStatus) {
        val user = sessionManager.currentUser.value ?: return
        runAction { repository.setFacilityActiveAndAvailability(user.userId, facilityId, isActive, availability) }
    }

    fun upsertCategory(categoryId: Long?, code: String, name: String, description: String) {
        val user = sessionManager.currentUser.value ?: return
        runAction { repository.upsertFacilityCategory(user.userId, categoryId, code, name, description) }
    }

    fun addRate(facilityId: Long, rateName: String, rateType: RateType, amountCents: Long, notes: String?) {
        val user = sessionManager.currentUser.value ?: return
        runAction {
            repository.addOrUpdateFacilityRate(
                actingUserId = user.userId,
                facilityId = facilityId,
                rateId = null,
                rateName = rateName,
                rateType = rateType,
                amountCents = amountCents,
                notes = notes
            )
        }
    }

    fun deactivateRate(rateId: Long) {
        val user = sessionManager.currentUser.value ?: return
        runAction { repository.deactivateFacilityRate(user.userId, rateId) }
    }

    fun addRequirement(
        facilityId: Long,
        title: String,
        description: String,
        isMandatory: Boolean,
        requiresDoc: Boolean
    ) {
        val user = sessionManager.currentUser.value ?: return
        runAction {
            repository.addOrUpdateBookingRequirement(
                actingUserId = user.userId,
                facilityId = facilityId,
                requirementId = null,
                title = title,
                description = description,
                isMandatory = isMandatory,
                requiresDocumentUpload = requiresDoc
            )
        }
    }

    fun deactivateRequirement(requirementId: Long) {
        val user = sessionManager.currentUser.value ?: return
        runAction { repository.deactivateBookingRequirement(user.userId, requirementId) }
    }

    private fun runAction(block: suspend () -> FacilityBookingActionResult) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val result = block()) {
                is FacilityBookingActionResult.Success ->
                    _uiState.update { it.copy(isSubmittingAction = false, actionSuccessMessage = result.message) }
                is FacilityBookingActionResult.Failure ->
                    _uiState.update { it.copy(isSubmittingAction = false, actionErrorMessage = result.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityManagementViewModel(repository, sessionManager) as T
            }
        }
    }
}

// 5. Operating Hours ViewModel
data class FacilityOperatingHoursUiState(
    val isLoading: Boolean = true,
    val facility: FacilityDetail? = null,
    val editableHours: List<FacilityOperatingHours> = emptyList(),
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class FacilityOperatingHoursViewModel(
    private val facilityId: Long,
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityOperatingHoursUiState())
    val uiState: StateFlow<FacilityOperatingHoursUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFacilityById(facilityId).collect { facility ->
                _uiState.update { cur ->
                    cur.copy(
                        isLoading = false,
                        facility = facility,
                        editableHours = if (cur.editableHours.isEmpty() && facility != null) {
                            facility.operatingHours
                        } else {
                            cur.editableHours.ifEmpty { facility?.operatingHours.orEmpty() }
                        }
                    )
                }
            }
        }
    }

    fun updateDayHours(dayOfWeek: Int, isClosed: Boolean, openMinutes: Int, closeMinutes: Int) {
        _uiState.update { cur ->
            val updated = cur.editableHours.map { h ->
                if (h.dayOfWeek == dayOfWeek) {
                    h.copy(isClosed = isClosed, openTimeMinutes = openMinutes, closeTimeMinutes = closeMinutes)
                } else {
                    h
                }
            }
            cur.copy(editableHours = updated, actionErrorMessage = null, actionSuccessMessage = null)
        }
    }

    fun saveOperatingHours() {
        val user = sessionManager.currentUser.value ?: return
        val hours = _uiState.value.editableHours
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val result = repository.updateFacilityOperatingHours(user.userId, facilityId, hours)) {
                is FacilityBookingActionResult.Success ->
                    _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = result.message) }
                is FacilityBookingActionResult.Failure ->
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = result.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            facilityId: Long,
            repository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityOperatingHoursViewModel(facilityId, repository, sessionManager) as T
            }
        }
    }
}

// 6. Facility Closures & Maintenance Periods ViewModel
data class FacilityClosuresUiState(
    val isLoading: Boolean = true,
    val facility: FacilityDetail? = null,
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class FacilityClosuresViewModel(
    private val facilityId: Long,
    private val repository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityClosuresUiState())
    val uiState: StateFlow<FacilityClosuresUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeFacilityById(facilityId).collect { facility ->
                _uiState.update { it.copy(isLoading = false, facility = facility) }
            }
        }
    }

    fun addClosure(
        closureType: ClosureType,
        title: String,
        reason: String,
        startEpochDay: Long,
        endEpochDay: Long
    ) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (
                val result = repository.addFacilityClosure(
                    actingUserId = user.userId,
                    facilityId = facilityId,
                    closureType = closureType,
                    title = title,
                    reason = reason,
                    startDateEpochDay = startEpochDay,
                    endDateEpochDay = endEpochDay
                )
            ) {
                is FacilityBookingActionResult.Success ->
                    _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = result.message) }
                is FacilityBookingActionResult.Failure ->
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = result.message) }
            }
        }
    }

    fun deactivateClosure(closureId: Long) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val result = repository.deactivateFacilityClosure(user.userId, closureId)) {
                is FacilityBookingActionResult.Success ->
                    _uiState.update { it.copy(isSubmitting = false, actionSuccessMessage = result.message) }
                is FacilityBookingActionResult.Failure ->
                    _uiState.update { it.copy(isSubmitting = false, actionErrorMessage = result.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            facilityId: Long,
            repository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityClosuresViewModel(facilityId, repository, sessionManager) as T
            }
        }
    }
}

// 7. Booking History & Audit Trail ViewModel
data class BookingHistoryUiState(
    val isLoading: Boolean = true,
    val historyItems: List<BookingStatusHistoryItem> = emptyList(),
    val bookings: List<FacilityBookingDetail> = emptyList(),
    val errorMessage: String? = null
)

class BookingHistoryViewModel(
    private val repository: FacilityBookingRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BookingHistoryUiState())
    val uiState: StateFlow<BookingHistoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    repository.observeRecentBookingHistory(limit = 120),
                    repository.observeAllBookingsOperational()
                ) { history, bookings -> history to bookings }
                    .collect { (history, bookings) ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                historyItems = history,
                                bookings = bookings,
                                errorMessage = null
                            )
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load booking audit history."
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: FacilityBookingRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return BookingHistoryViewModel(repository) as T
            }
        }
    }
}
