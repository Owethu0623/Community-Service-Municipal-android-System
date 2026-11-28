package com.municipal.msmp.presentation.screens.facility

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.BookingSubmissionResult
import com.municipal.msmp.domain.model.FacilityDayAvailability
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.model.SubmitFacilityBookingInput
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ApplyFacilityBookingUiState(
    val isLoading: Boolean = true,
    val facility: FacilityDetail? = null,
    val dayAvailability: FacilityDayAvailability? = null,
    val selectableDates: List<Long> = (0L..59L).map { LocalDate.now().plusDays(it).toEpochDay() },
    val draftBookingId: Long? = null,
    val applicantName: String = "",
    val contactNumber: String = "",
    val emailAddress: String = "",
    val bookingDateEpochDay: Long = LocalDate.now().plusDays(1).toEpochDay(),
    val startTimeMinutes: Int = 9 * 60,
    val endTimeMinutes: Int = 12 * 60,
    val eventType: String = "",
    val eventDescription: String = "",
    val estimatedAttendeesInput: String = "",
    val additionalRequirements: String = "",
    val specialArrangements: String = "",
    val acknowledgedRequirementIds: Set<Long> = emptySet(),
    val stagedDocuments: List<StagedBookingDocumentDraft> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val documentNotice: String? = null,
    val submissionSuccess: BookingSubmissionResult.Success? = null
)

class ApplyFacilityBookingViewModel(
    private val facilityId: Long,
    initialDateEpochDay: Long?,
    initialStartMinutes: Int?,
    initialEndMinutes: Int?,
    private val draftBookingId: Long?,
    private val repository: FacilityBookingRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ApplyFacilityBookingUiState(
            draftBookingId = draftBookingId,
            bookingDateEpochDay = initialDateEpochDay ?: LocalDate.now().plusDays(1).toEpochDay(),
            startTimeMinutes = initialStartMinutes ?: (9 * 60),
            endTimeMinutes = initialEndMinutes ?: (12 * 60)
        )
    )
    val uiState: StateFlow<ApplyFacilityBookingUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                val user = sessionManager.currentUser.value
                val facility = repository.getFacilityById(facilityId)
                val existingDraft = if (draftBookingId != null && user != null) {
                    repository.getCitizenBookingDetail(draftBookingId, user.userId)
                } else {
                    null
                }

                val targetDate = existingDraft?.bookingDateEpochDay ?: _uiState.value.bookingDateEpochDay
                val dayAvail = repository.getFacilityDayAvailability(facilityId, targetDate)

                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        facility = facility,
                        dayAvailability = dayAvail,
                        applicantName = existingDraft?.applicantName ?: user?.fullName.orEmpty(),
                        contactNumber = existingDraft?.contactNumber ?: user?.phoneNumber.orEmpty(),
                        emailAddress = existingDraft?.emailAddress ?: user?.email.orEmpty(),
                        bookingDateEpochDay = targetDate,
                        startTimeMinutes = existingDraft?.startTimeMinutes ?: current.startTimeMinutes,
                        endTimeMinutes = existingDraft?.endTimeMinutes ?: current.endTimeMinutes,
                        eventType = existingDraft?.eventType.orEmpty(),
                        eventDescription = existingDraft?.eventDescription.orEmpty(),
                        estimatedAttendeesInput = existingDraft?.estimatedAttendees?.toString().orEmpty(),
                        additionalRequirements = existingDraft?.additionalRequirements.orEmpty(),
                        specialArrangements = existingDraft?.specialArrangements.orEmpty(),
                        acknowledgedRequirementIds = existingDraft?.requirementResponses
                            ?.filter { it.isAcknowledged }
                            ?.map { it.requirementId }
                            ?.toSet()
                            ?: emptySet(),
                        errorMessage = if (facility == null) "Selected facility was not found." else null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to prepare booking form."
                    )
                }
            }
        }
    }

    fun onApplicantNameChanged(value: String) = _uiState.update { it.copy(applicantName = value, errorMessage = null) }
    fun onContactNumberChanged(value: String) = _uiState.update { it.copy(contactNumber = value, errorMessage = null) }
    fun onEmailChanged(value: String) = _uiState.update { it.copy(emailAddress = value, errorMessage = null) }
    fun onEventTypeChanged(value: String) = _uiState.update { it.copy(eventType = value, errorMessage = null) }
    fun onEventDescriptionChanged(value: String) = _uiState.update { it.copy(eventDescription = value, errorMessage = null) }
    fun onEstimatedAttendeesChanged(value: String) = _uiState.update {
        it.copy(estimatedAttendeesInput = value.filter { ch -> ch.isDigit() }, errorMessage = null)
    }
    fun onAdditionalRequirementsChanged(value: String) = _uiState.update { it.copy(additionalRequirements = value) }
    fun onSpecialArrangementsChanged(value: String) = _uiState.update { it.copy(specialArrangements = value) }

    fun onDateSelected(epochDay: Long) {
        _uiState.update { it.copy(bookingDateEpochDay = epochDay, errorMessage = null) }
        viewModelScope.launch {
            val dayAvail = repository.getFacilityDayAvailability(facilityId, epochDay)
            _uiState.update { it.copy(dayAvailability = dayAvail) }
        }
    }

    fun onStartTimeSelected(startMinutes: Int) {
        _uiState.update { current ->
            val adjustedEnd = if (current.endTimeMinutes <= startMinutes) {
                (startMinutes + 60).coerceAtMost(23 * 60)
            } else {
                current.endTimeMinutes
            }
            current.copy(startTimeMinutes = startMinutes, endTimeMinutes = adjustedEnd, errorMessage = null)
        }
    }

    fun onEndTimeSelected(endMinutes: Int) {
        _uiState.update { it.copy(endTimeMinutes = endMinutes, errorMessage = null) }
    }

    fun toggleRequirement(requirementId: Long) {
        _uiState.update { current ->
            val nextSet = if (current.acknowledgedRequirementIds.contains(requirementId)) {
                current.acknowledgedRequirementIds - requirementId
            } else {
                current.acknowledgedRequirementIds + requirementId
            }
            current.copy(acknowledgedRequirementIds = nextSet, errorMessage = null)
        }
    }

    fun onSupportingDocumentPicked(uri: Uri?, documentType: BookingDocumentType = BookingDocumentType.SUPPORTING_DOCUMENT) {
        if (uri == null) return
        viewModelScope.launch {
            when (val stored = attachmentStorageManager.copyPickedBookingDocumentToManagedStorage(uri)) {
                is StoredAttachmentResult.Success -> {
                    val draft = StagedBookingDocumentDraft(
                        localId = UUID.randomUUID().toString(),
                        documentType = documentType,
                        fileName = stored.fileName,
                        relativeStoragePath = stored.relativeStoragePath,
                        mimeType = stored.mimeType,
                        fileSizeBytes = stored.fileSizeBytes
                    )
                    _uiState.update {
                        it.copy(
                            stagedDocuments = it.stagedDocuments + draft,
                            documentNotice = "Attached \"${stored.fileName}\" into local managed storage."
                        )
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(documentNotice = stored.message) }
                }
            }
        }
    }

    fun removeStagedDocument(localId: String) {
        val target = _uiState.value.stagedDocuments.firstOrNull { it.localId == localId }
        if (target != null) {
            attachmentStorageManager.deleteManagedFile(target.relativeStoragePath)
        }
        _uiState.update {
            it.copy(stagedDocuments = it.stagedDocuments.filterNot { doc -> doc.localId == localId })
        }
    }

    fun saveOrSubmit(saveAsDraft: Boolean) {
        val user = sessionManager.currentUser.value
        if (user == null) {
            _uiState.update { it.copy(errorMessage = "Please sign in as an active citizen to apply.") }
            return
        }
        val state = _uiState.value
        val attendees = state.estimatedAttendeesInput.toIntOrNull() ?: 0

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = repository.submitBookingApplication(
                SubmitFacilityBookingInput(
                    draftBookingId = state.draftBookingId,
                    facilityId = facilityId,
                    citizenUserId = user.userId,
                    applicantName = state.applicantName,
                    contactNumber = state.contactNumber,
                    emailAddress = state.emailAddress,
                    bookingDateEpochDay = state.bookingDateEpochDay,
                    startTimeMinutes = state.startTimeMinutes,
                    endTimeMinutes = state.endTimeMinutes,
                    eventType = state.eventType,
                    eventDescription = state.eventDescription,
                    estimatedAttendees = attendees,
                    additionalRequirements = state.additionalRequirements,
                    specialArrangements = state.specialArrangements,
                    acknowledgedRequirementIds = state.acknowledgedRequirementIds,
                    documents = state.stagedDocuments,
                    saveAsDraft = saveAsDraft
                )
            )
            when (result) {
                is BookingSubmissionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            draftBookingId = result.bookingId,
                            submissionSuccess = result,
                            errorMessage = null
                        )
                    }
                }
                is BookingSubmissionResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            facilityId: Long,
            initialDateEpochDay: Long?,
            initialStartMinutes: Int?,
            initialEndMinutes: Int?,
            draftBookingId: Long?,
            repository: FacilityBookingRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ApplyFacilityBookingViewModel(
                    facilityId = facilityId,
                    initialDateEpochDay = initialDateEpochDay,
                    initialStartMinutes = initialStartMinutes,
                    initialEndMinutes = initialEndMinutes,
                    draftBookingId = draftBookingId,
                    repository = repository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
