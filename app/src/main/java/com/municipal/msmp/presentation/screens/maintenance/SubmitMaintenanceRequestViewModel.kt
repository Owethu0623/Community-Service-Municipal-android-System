package com.municipal.msmp.presentation.screens.maintenance

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.EditMaintenanceRequestInput
import com.municipal.msmp.domain.model.MaintenanceActionResult
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.repository.MaintenanceRepository
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class RequestWizardStep {
    FORM,
    REVIEW,
    CONFIRMED
}

data class SubmitMaintenanceRequestUiState(
    val isLoadingInitial: Boolean = true,
    val isEditMode: Boolean = false,
    val editRequestId: Long? = null,
    val existingReference: String? = null,
    val wizardStep: RequestWizardStep = RequestWizardStep.FORM,
    val categories: List<MaintenanceCategory> = emptyList(),
    val selectedCategoryId: Long? = null,
    val title: String = "",
    val description: String = "",
    val streetName: String = "",
    val suburbOrArea: String = "",
    val locationDescription: String = "",
    val municipalWard: String = "",
    val additionalInstructions: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationSource: String = "MANUAL",
    val deviceLocationMessage: String? = null,
    val photos: List<StagedPhotoDraft> = emptyList(),
    val isCopyingPhotos: Boolean = false,
    val photoFeedbackMessage: String? = null,
    val titleError: String? = null,
    val descriptionError: String? = null,
    val streetNameError: String? = null,
    val suburbError: String? = null,
    val locationDescriptionError: String? = null,
    val categoryError: String? = null,
    val submitErrorMessage: String? = null,
    val isSubmitting: Boolean = false,
    val confirmedRequestId: Long? = null,
    val confirmedReference: String? = null,
    val confirmationNotice: String? = null
)

class SubmitMaintenanceRequestViewModel(
    private val initialCategoryId: Long?,
    private val editRequestId: Long?,
    private val maintenanceRepository: MaintenanceRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SubmitMaintenanceRequestUiState(
            isEditMode = editRequestId != null,
            editRequestId = editRequestId
        )
    )
    val uiState: StateFlow<SubmitMaintenanceRequestUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingInitial = true, submitErrorMessage = null) }
            val categories = maintenanceRepository.getActiveCategories()
            val currentUser = sessionManager.currentUser.value

            if (editRequestId != null) {
                if (currentUser == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            categories = categories,
                            submitErrorMessage = "Active citizen session required to edit this request."
                        )
                    }
                    return@launch
                }

                val existing = maintenanceRepository.getCitizenRequestDetail(
                    requestId = editRequestId,
                    citizenUserId = currentUser.userId
                )
                if (existing == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            categories = categories,
                            submitErrorMessage = "Request could not be found for the active citizen account."
                        )
                    }
                    return@launch
                }

                if (!existing.canCitizenEdit) {
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            categories = categories,
                            submitErrorMessage = "Requests in ${existing.status.citizenLabel} status can no longer be edited."
                        )
                    }
                    return@launch
                }

                _uiState.update {
                    it.copy(
                        isLoadingInitial = false,
                        isEditMode = true,
                        editRequestId = existing.requestId,
                        existingReference = existing.requestReference,
                        categories = categories,
                        selectedCategoryId = existing.category.categoryId,
                        title = existing.title,
                        description = existing.description,
                        streetName = existing.location.streetName,
                        suburbOrArea = existing.location.suburbOrArea,
                        locationDescription = existing.location.locationDescription,
                        municipalWard = existing.location.municipalWard.orEmpty(),
                        additionalInstructions = existing.location.additionalInstructions.orEmpty(),
                        latitude = existing.location.latitude,
                        longitude = existing.location.longitude,
                        locationSource = existing.location.locationSource,
                        photos = existing.attachments.map { att ->
                            StagedPhotoDraft(
                                localId = "existing_${att.attachmentId}",
                                existingAttachmentId = att.attachmentId,
                                fileName = att.fileName,
                                relativeStoragePath = att.relativeStoragePath,
                                mimeType = att.mimeType,
                                fileSizeBytes = att.fileSizeBytes
                            )
                        }
                    )
                }
            } else {
                val resolvedCategoryId = categories
                    .firstOrNull { it.categoryId == initialCategoryId }
                    ?.categoryId
                    ?: categories.firstOrNull()?.categoryId

                _uiState.update {
                    it.copy(
                        isLoadingInitial = false,
                        categories = categories,
                        selectedCategoryId = resolvedCategoryId
                    )
                }
            }
        }
    }

    fun selectCategory(categoryId: Long) {
        _uiState.update {
            it.copy(selectedCategoryId = categoryId, categoryError = null, submitErrorMessage = null)
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update { it.copy(title = value, titleError = null, submitErrorMessage = null) }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(description = value, descriptionError = null, submitErrorMessage = null) }
    }

    fun onStreetNameChanged(value: String) {
        _uiState.update { it.copy(streetName = value, streetNameError = null, submitErrorMessage = null) }
    }

    fun onSuburbChanged(value: String) {
        _uiState.update { it.copy(suburbOrArea = value, suburbError = null, submitErrorMessage = null) }
    }

    fun onLocationDescriptionChanged(value: String) {
        _uiState.update {
            it.copy(locationDescription = value, locationDescriptionError = null, submitErrorMessage = null)
        }
    }

    fun onMunicipalWardChanged(value: String) {
        _uiState.update { it.copy(municipalWard = value) }
    }

    fun onAdditionalInstructionsChanged(value: String) {
        _uiState.update { it.copy(additionalInstructions = value) }
    }

    fun onDeviceCoordinatesCaptured(latitude: Double, longitude: Double) {
        _uiState.update {
            it.copy(
                latitude = latitude,
                longitude = longitude,
                locationSource = "MANUAL_WITH_GPS",
                deviceLocationMessage = "Device GPS coordinates attached. Manual street details remain primary."
            )
        }
    }

    fun onDeviceLocationUnavailable(message: String) {
        _uiState.update {
            it.copy(deviceLocationMessage = message)
        }
    }

    fun clearDeviceCoordinates() {
        _uiState.update {
            it.copy(
                latitude = null,
                longitude = null,
                locationSource = "MANUAL",
                deviceLocationMessage = "GPS coordinates removed. Manual address entry will be used."
            )
        }
    }

    fun onPhotosPicked(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val currentCount = _uiState.value.photos.size
        val remainingSlots = AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST - currentCount
        if (remainingSlots <= 0) {
            _uiState.update {
                it.copy(
                    photoFeedbackMessage = "Maximum ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} photographs already attached."
                )
            }
            return
        }

        val limitedUris = uris.take(remainingSlots)
        val skippedOverflow = uris.size - limitedUris.size

        viewModelScope.launch {
            _uiState.update { it.copy(isCopyingPhotos = true, photoFeedbackMessage = null) }
            val added = mutableListOf<StagedPhotoDraft>()
            val errors = mutableListOf<String>()

            withContext(Dispatchers.IO) {
                limitedUris.forEach { uri ->
                    when (val result = attachmentStorageManager.copyPickedImageToManagedStorage(uri)) {
                        is StoredAttachmentResult.Success -> {
                            added += StagedPhotoDraft(
                                localId = UUID.randomUUID().toString(),
                                existingAttachmentId = null,
                                fileName = result.fileName,
                                relativeStoragePath = result.relativeStoragePath,
                                mimeType = result.mimeType,
                                fileSizeBytes = result.fileSizeBytes
                            )
                        }

                        is StoredAttachmentResult.ValidationError -> {
                            errors += result.message
                        }
                    }
                }
            }

            if (skippedOverflow > 0) {
                errors += "Only ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} photographs can be attached per request."
            }

            _uiState.update { state ->
                state.copy(
                    isCopyingPhotos = false,
                    photos = state.photos + added,
                    photoFeedbackMessage = errors.firstOrNull()
                )
            }
        }
    }

    fun removePhoto(localId: String) {
        val target = _uiState.value.photos.firstOrNull { it.localId == localId } ?: return
        _uiState.update { state ->
            state.copy(
                photos = state.photos.filterNot { it.localId == localId },
                photoFeedbackMessage = null
            )
        }
        // Only delete newly staged files immediately; existing saved attachments are deleted when saving edit.
        if (target.existingAttachmentId == null) {
            viewModelScope.launch(Dispatchers.IO) {
                attachmentStorageManager.deleteManagedFile(target.relativeStoragePath)
            }
        }
    }

    fun proceedToReview() {
        val state = _uiState.value
        val categoryError = if (state.selectedCategoryId == null) {
            "Please select a maintenance category."
        } else {
            null
        }
        val titleError = ValidationUtils.validateRequestTitle(state.title)
        val descriptionError = ValidationUtils.validateRequestDescription(state.description)
        val streetError = ValidationUtils.validateStreetName(state.streetName)
        val suburbError = ValidationUtils.validateSuburbOrArea(state.suburbOrArea)
        val locationError = ValidationUtils.validateLocationDescription(state.locationDescription)

        if (categoryError != null || titleError != null || descriptionError != null ||
            streetError != null || suburbError != null || locationError != null
        ) {
            _uiState.update {
                it.copy(
                    categoryError = categoryError,
                    titleError = titleError,
                    descriptionError = descriptionError,
                    streetNameError = streetError,
                    suburbError = suburbError,
                    locationDescriptionError = locationError,
                    submitErrorMessage = "Please fix the highlighted fields before reviewing."
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                wizardStep = RequestWizardStep.REVIEW,
                submitErrorMessage = null
            )
        }
    }

    fun backToEditForm() {
        _uiState.update {
            it.copy(
                wizardStep = RequestWizardStep.FORM,
                submitErrorMessage = null
            )
        }
    }

    fun confirmAndSubmit() {
        val state = _uiState.value
        if (state.isSubmitting) return
        val categoryId = state.selectedCategoryId ?: return
        val activeUser = sessionManager.currentUser.value
        if (activeUser == null) {
            _uiState.update {
                it.copy(submitErrorMessage = "Active citizen session expired. Please sign in again.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitErrorMessage = null) }
            if (state.isEditMode && state.editRequestId != null) {
                val result = maintenanceRepository.updateCitizenRequest(
                    EditMaintenanceRequestInput(
                        requestId = state.editRequestId,
                        citizenUserId = activeUser.userId,
                        categoryId = categoryId,
                        title = state.title,
                        description = state.description,
                        locationDescription = state.locationDescription,
                        streetName = state.streetName,
                        suburbOrArea = state.suburbOrArea,
                        municipalWard = state.municipalWard.takeIf { it.isNotBlank() },
                        additionalInstructions = state.additionalInstructions.takeIf { it.isNotBlank() },
                        latitude = state.latitude,
                        longitude = state.longitude,
                        locationSource = state.locationSource,
                        photos = state.photos
                    )
                )
                when (result) {
                    is MaintenanceActionResult.Success -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            wizardStep = RequestWizardStep.CONFIRMED,
                            confirmedRequestId = state.editRequestId,
                            confirmedReference = state.existingReference,
                            confirmationNotice = result.message
                        )
                    }

                    is MaintenanceActionResult.Failure -> _uiState.update {
                        it.copy(isSubmitting = false, submitErrorMessage = result.message)
                    }
                }
            } else {
                val result = maintenanceRepository.submitMaintenanceRequest(
                    SubmitMaintenanceRequestInput(
                        citizenUserId = activeUser.userId,
                        categoryId = categoryId,
                        title = state.title,
                        description = state.description,
                        locationDescription = state.locationDescription,
                        streetName = state.streetName,
                        suburbOrArea = state.suburbOrArea,
                        municipalWard = state.municipalWard.takeIf { it.isNotBlank() },
                        additionalInstructions = state.additionalInstructions.takeIf { it.isNotBlank() },
                        latitude = state.latitude,
                        longitude = state.longitude,
                        locationSource = state.locationSource,
                        photos = state.photos
                    )
                )
                when (result) {
                    is MaintenanceSubmissionResult.Success -> _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            wizardStep = RequestWizardStep.CONFIRMED,
                            confirmedRequestId = result.requestId,
                            confirmedReference = result.requestReference,
                            confirmationNotice = "Your maintenance service request has been recorded in local Room storage and assigned reference ${result.requestReference}."
                        )
                    }

                    is MaintenanceSubmissionResult.Failure -> _uiState.update {
                        it.copy(isSubmitting = false, submitErrorMessage = result.message)
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            initialCategoryId: Long?,
            editRequestId: Long?,
            maintenanceRepository: MaintenanceRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SubmitMaintenanceRequestViewModel(
                    initialCategoryId = initialCategoryId,
                    editRequestId = editRequestId,
                    maintenanceRepository = maintenanceRepository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
