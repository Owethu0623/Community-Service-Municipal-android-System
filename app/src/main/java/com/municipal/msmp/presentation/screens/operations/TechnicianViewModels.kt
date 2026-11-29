package com.municipal.msmp.presentation.screens.operations

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.ChecklistAnswerInput
import com.municipal.msmp.domain.model.CompletionChecklistItem
import com.municipal.msmp.domain.model.CompletionSubmissionInput
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.HoldReason
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.OperationalNotificationRecord
import com.municipal.msmp.domain.model.ReassignmentReason
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.TechnicianDashboardStats
import com.municipal.msmp.domain.model.TechnicianJobFilter
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.WorkNoteCategory
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.InventoryRepository
import com.municipal.msmp.domain.repository.MaintenanceWorkflowRepository
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class TechnicianDashboardUiState(
    val technicianName: String = "",
    val isLoading: Boolean = true,
    val stats: TechnicianDashboardStats = TechnicianDashboardStats(),
    val assignedJobsPreview: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val notifications: List<OperationalNotificationRecord> = emptyList()
) {
    val unreadNotificationsCount: Int get() = notifications.count { !it.isRead }
}

class TechnicianDashboardViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val currentUserId: Long
        get() = sessionManager.currentUser.value?.userId ?: -1L

    private val _uiState = MutableStateFlow(
        TechnicianDashboardUiState(
            technicianName = sessionManager.currentUser.value?.fullName ?: "Field Technician"
        )
    )
    val uiState: StateFlow<TechnicianDashboardUiState> = _uiState.asStateFlow()

    init {
        val techId = currentUserId
        if (techId > 0L) {
            viewModelScope.launch {
                combine(
                    workflowRepository.observeTechnicianAssignedRequests(techId),
                    workflowRepository.observeOperationalNotifications(techId)
                ) { jobs, notifications ->
                    val stats = TechnicianDashboardStats(
                        totalAssigned = jobs.size,
                        newAssignments = jobs.count { it.status == MaintenanceRequestStatus.ASSIGNED },
                        awaitingAcknowledgement = jobs.count {
                            it.status == MaintenanceRequestStatus.ASSIGNED ||
                                it.status == MaintenanceRequestStatus.RETURNED_FOR_REWORK
                        },
                        inProgress = jobs.count { it.status == MaintenanceRequestStatus.IN_PROGRESS },
                        onHold = jobs.count { it.status == MaintenanceRequestStatus.ON_HOLD },
                        awaitingCompletionSubmission = jobs.count {
                            it.status in setOf(
                                MaintenanceRequestStatus.ACKNOWLEDGED,
                                MaintenanceRequestStatus.IN_PROGRESS,
                                MaintenanceRequestStatus.RETURNED_FOR_REWORK
                            )
                        },
                        recentlyCompleted = jobs.count {
                            it.status == MaintenanceRequestStatus.COMPLETION_SUBMITTED ||
                                it.status == MaintenanceRequestStatus.COMPLETED
                        }
                    )
                    TechnicianDashboardUiState(
                        technicianName = sessionManager.currentUser.value?.fullName ?: "Field Technician",
                        isLoading = false,
                        stats = stats,
                        assignedJobsPreview = jobs.take(5),
                        notifications = notifications
                    )
                }.collect { _uiState.value = it }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun markNotificationRead(notificationId: Long) {
        val techId = currentUserId
        if (techId <= 0L) return
        viewModelScope.launch {
            workflowRepository.markNotificationRead(notificationId, techId)
        }
    }

    fun markAllNotificationsRead() {
        val techId = currentUserId
        if (techId <= 0L) return
        viewModelScope.launch {
            workflowRepository.markAllNotificationsRead(techId)
        }
    }

    companion object {
        fun provideFactory(
            workflowRepository: MaintenanceWorkflowRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TechnicianDashboardViewModel(workflowRepository, sessionManager) as T
        }
    }
}

data class TechnicianAssignedJobsUiState(
    val isLoading: Boolean = true,
    val selectedFilter: TechnicianJobFilter = TechnicianJobFilter.ALL,
    val searchQuery: String = "",
    val allJobs: List<OperationalMaintenanceRequestDetail> = emptyList(),
    val filteredJobs: List<OperationalMaintenanceRequestDetail> = emptyList()
)

class TechnicianAssignedJobsViewModel(
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TechnicianAssignedJobsUiState())
    val uiState: StateFlow<TechnicianAssignedJobsUiState> = _uiState.asStateFlow()

    init {
        val techId = sessionManager.currentUser.value?.userId ?: -1L
        if (techId > 0L) {
            viewModelScope.launch {
                workflowRepository.observeTechnicianAssignedRequests(techId).collect { jobs ->
                    _uiState.update { current ->
                        val updated = current.copy(isLoading = false, allJobs = jobs)
                        updated.copy(filteredJobs = filterJobs(updated))
                    }
                }
            }
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onFilterSelected(filter: TechnicianJobFilter) {
        _uiState.update { current ->
            val updated = current.copy(selectedFilter = filter)
            updated.copy(filteredJobs = filterJobs(updated))
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            val updated = current.copy(searchQuery = query)
            updated.copy(filteredJobs = filterJobs(updated))
        }
    }

    private fun filterJobs(state: TechnicianAssignedJobsUiState): List<OperationalMaintenanceRequestDetail> {
        val query = state.searchQuery.trim().lowercase()
        return state.allJobs.filter { job ->
            val matchesFilter = when (state.selectedFilter) {
                TechnicianJobFilter.ALL -> true
                TechnicianJobFilter.NEW_ASSIGNMENTS -> job.status == MaintenanceRequestStatus.ASSIGNED
                TechnicianJobFilter.ACKNOWLEDGED_JOBS -> job.status == MaintenanceRequestStatus.ACKNOWLEDGED
                TechnicianJobFilter.IN_PROGRESS_JOBS -> job.status in setOf(
                    MaintenanceRequestStatus.IN_PROGRESS,
                    MaintenanceRequestStatus.RETURNED_FOR_REWORK
                )
                TechnicianJobFilter.ON_HOLD_JOBS -> job.status == MaintenanceRequestStatus.ON_HOLD
                TechnicianJobFilter.COMPLETED_JOBS -> job.status in setOf(
                    MaintenanceRequestStatus.COMPLETION_SUBMITTED,
                    MaintenanceRequestStatus.VERIFICATION_REQUIRED,
                    MaintenanceRequestStatus.COMPLETED
                )
            }
            val matchesQuery = query.isEmpty() ||
                job.requestReference.lowercase().contains(query) ||
                job.title.lowercase().contains(query) ||
                job.location.suburbOrArea.lowercase().contains(query)
            matchesFilter && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            workflowRepository: MaintenanceWorkflowRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TechnicianAssignedJobsViewModel(workflowRepository, sessionManager) as T
        }
    }
}

data class TechnicianJobDetailUiState(
    val isLoading: Boolean = true,
    val detail: OperationalMaintenanceRequestDetail? = null,
    val checklistItems: List<CompletionChecklistItem> = emptyList(),
    val checklistCheckedState: Map<Long, Boolean> = emptyMap(),
    val checklistRemarks: Map<Long, String> = emptyMap(),
    val stagedEvidenceType: EvidenceType = EvidenceType.BEFORE_WORK,
    val stagedEvidencePhotos: List<StagedPhotoDraft> = emptyList(),
    val stagedCompletionPhotos: List<StagedPhotoDraft> = emptyList(),
    val inventoryItems: List<InventoryItemSummary> = emptyList(),
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class TechnicianJobDetailViewModel(
    private val requestId: Long,
    private val workflowRepository: MaintenanceWorkflowRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager,
    private val inventoryRepository: InventoryRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(TechnicianJobDetailUiState())
    val uiState: StateFlow<TechnicianJobDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                workflowRepository.observeOperationalRequestById(requestId),
                workflowRepository.observeCompletionChecklist(),
                inventoryRepository?.observeAllItems() ?: flowOf(emptyList())
            ) { detail, checklist, catalogItems ->
                val currentChecked = _uiState.value.checklistCheckedState.toMutableMap()
                checklist.forEach { item ->
                    if (!currentChecked.containsKey(item.checklistItemId)) {
                        currentChecked[item.checklistItemId] = false
                    }
                }
                _uiState.value.copy(
                    isLoading = false,
                    detail = detail,
                    checklistItems = checklist,
                    checklistCheckedState = currentChecked,
                    inventoryItems = catalogItems.filter { it.status != InventoryItemStatus.DISCONTINUED }
                )
            }.collect { _uiState.value = it }
        }
    }

    fun acknowledgeJob() {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction { workflowRepository.acknowledgeAssignment(requestId, techId) }
    }

    fun startWork() {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction { workflowRepository.startWork(requestId, techId) }
    }

    fun recordProgressUpdate(
        description: String,
        workStatus: MaintenanceRequestStatus,
        percentageCompleted: Int,
        isCitizenVisible: Boolean
    ) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            workflowRepository.recordProgressUpdate(
                requestId = requestId,
                technicianUserId = techId,
                progressDescription = description,
                workStatus = workStatus,
                percentageCompleted = percentageCompleted,
                isCitizenVisible = isCitizenVisible
            )
        }
    }

    fun placeOnHold(reason: HoldReason, explanation: String) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction { workflowRepository.placeJobOnHold(requestId, techId, reason, explanation) }
    }

    fun requestReassignment(reason: ReassignmentReason, explanation: String) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction { workflowRepository.requestReassignment(requestId, techId, reason, explanation) }
    }

    fun addWorkNote(category: WorkNoteCategory, noteText: String) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        executeAction { workflowRepository.addWorkNote(requestId, techId, category, noteText) }
    }

    fun logMaterial(
        description: String,
        quantityText: String,
        unit: String,
        notes: String?,
        inventoryItemCode: String?
    ) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        val quantity = quantityText.trim().toDoubleOrNull()
        if (quantity == null || quantity <= 0.0) {
            _uiState.update {
                it.copy(actionErrorMessage = "Enter a valid positive numeric quantity for materials.")
            }
            return
        }
        executeAction {
            workflowRepository.logMaterialUsed(
                requestId = requestId,
                technicianUserId = techId,
                materialDescription = description,
                quantity = quantity,
                unitOfMeasurement = unit,
                notes = notes,
                inventoryItemCode = inventoryItemCode
            )
        }
    }

    fun onEvidenceTypeSelected(evidenceType: EvidenceType) {
        _uiState.update { it.copy(stagedEvidenceType = evidenceType) }
    }

    fun onEvidencePhotosPicked(uris: List<Uri>, forCompletionReport: Boolean) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val existing = if (forCompletionReport) {
                _uiState.value.stagedCompletionPhotos
            } else {
                _uiState.value.stagedEvidencePhotos
            }
            val remainingSlots = (AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST - existing.size).coerceAtLeast(0)
            if (remainingSlots == 0) {
                _uiState.update {
                    it.copy(actionErrorMessage = "Up to ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} photographs may be staged at once.")
                }
                return@launch
            }
            val additions = mutableListOf<StagedPhotoDraft>()
            var lastError: String? = null
            withContext(Dispatchers.IO) {
                uris.take(remainingSlots).forEach { uri ->
                    when (val copied = attachmentStorageManager.copyPickedImageToManagedStorage(uri)) {
                        is StoredAttachmentResult.Success -> {
                            additions += StagedPhotoDraft(
                                localId = UUID.randomUUID().toString(),
                                fileName = copied.fileName,
                                relativeStoragePath = copied.relativeStoragePath,
                                mimeType = copied.mimeType,
                                fileSizeBytes = copied.fileSizeBytes
                            )
                        }
                        is StoredAttachmentResult.ValidationError -> {
                            lastError = copied.message
                        }
                    }
                }
            }
            _uiState.update { current ->
                if (forCompletionReport) {
                    current.copy(
                        stagedCompletionPhotos = current.stagedCompletionPhotos + additions,
                        actionErrorMessage = lastError
                    )
                } else {
                    current.copy(
                        stagedEvidencePhotos = current.stagedEvidencePhotos + additions,
                        actionErrorMessage = lastError
                    )
                }
            }
        }
    }

    fun removeStagedPhoto(localId: String, forCompletionReport: Boolean) {
        val list = if (forCompletionReport) {
            _uiState.value.stagedCompletionPhotos
        } else {
            _uiState.value.stagedEvidencePhotos
        }
        val target = list.firstOrNull { it.localId == localId }
        if (target != null) {
            viewModelScope.launch(Dispatchers.IO) {
                attachmentStorageManager.deleteManagedFile(target.relativeStoragePath)
            }
        }
        _uiState.update { current ->
            if (forCompletionReport) {
                current.copy(stagedCompletionPhotos = current.stagedCompletionPhotos.filterNot { it.localId == localId })
            } else {
                current.copy(stagedEvidencePhotos = current.stagedEvidencePhotos.filterNot { it.localId == localId })
            }
        }
    }

    fun uploadStagedEvidence() {
        val techId = sessionManager.currentUser.value?.userId ?: return
        val staged = _uiState.value.stagedEvidencePhotos
        val type = _uiState.value.stagedEvidenceType
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            when (val res = workflowRepository.uploadEvidencePhotos(requestId, techId, type, staged)) {
                is WorkflowActionResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        stagedEvidencePhotos = emptyList(),
                        actionSuccessMessage = res.message
                    )
                }
                is WorkflowActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    fun onChecklistToggled(itemId: Long, checked: Boolean) {
        _uiState.update { current ->
            val updated = current.checklistCheckedState.toMutableMap()
            updated[itemId] = checked
            current.copy(checklistCheckedState = updated)
        }
    }

    fun onChecklistRemarkChanged(itemId: Long, remark: String) {
        _uiState.update { current ->
            val updated = current.checklistRemarks.toMutableMap()
            updated[itemId] = remark
            current.copy(checklistRemarks = updated)
        }
    }

    fun submitCompletion(
        workCompletedDescription: String,
        outstandingIssues: String?,
        technicianComments: String?
    ) {
        val techId = sessionManager.currentUser.value?.userId ?: return
        val currentState = _uiState.value
        val answers = currentState.checklistItems.map { item ->
            ChecklistAnswerInput(
                checklistItemId = item.checklistItemId,
                isChecked = currentState.checklistCheckedState[item.checklistItemId] == true,
                remarks = currentState.checklistRemarks[item.checklistItemId]
            )
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            val result = workflowRepository.submitCompletion(
                CompletionSubmissionInput(
                    requestId = requestId,
                    technicianUserId = techId,
                    workCompletedDescription = workCompletedDescription,
                    workCompletionDateEpochMillis = System.currentTimeMillis(),
                    outstandingIssues = outstandingIssues,
                    technicianComments = technicianComments,
                    checklistAnswers = answers,
                    afterWorkPhotos = currentState.stagedCompletionPhotos
                )
            )
            when (result) {
                is WorkflowActionResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        stagedCompletionPhotos = emptyList(),
                        actionSuccessMessage = result.message
                    )
                }
                is WorkflowActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = result.message)
                }
            }
        }
    }

    private fun executeAction(block: suspend () -> WorkflowActionResult) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isSubmittingAction = true, actionSuccessMessage = null, actionErrorMessage = null)
            }
            when (val res = block()) {
                is WorkflowActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is WorkflowActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            requestId: Long,
            workflowRepository: MaintenanceWorkflowRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager,
            inventoryRepository: InventoryRepository? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                TechnicianJobDetailViewModel(
                    requestId = requestId,
                    workflowRepository = workflowRepository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager,
                    inventoryRepository = inventoryRepository
                ) as T
        }
    }
}
