package com.municipal.msmp.presentation.screens.complaints

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.domain.model.AppealActionResult
import com.municipal.msmp.domain.model.AppealDetail
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.AppealSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplaintActionResult
import com.municipal.msmp.domain.model.ComplaintAppealPolicy
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.ComplaintCategoryItem
import com.municipal.msmp.domain.model.ComplaintDetail
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.ComplaintSummary
import com.municipal.msmp.domain.model.ConsultationStance
import com.municipal.msmp.domain.model.CreateConsultationInput
import com.municipal.msmp.domain.model.EligibleAppealTarget
import com.municipal.msmp.domain.model.LocalEvidenceDraft
import com.municipal.msmp.domain.model.ParticipationActionResult
import com.municipal.msmp.domain.model.ParticipationType
import com.municipal.msmp.domain.model.PublicAnnouncementRecord
import com.municipal.msmp.domain.model.PublicConsultationDetail
import com.municipal.msmp.domain.model.SubmitAppealInput
import com.municipal.msmp.domain.model.SubmitComplaintInput
import com.municipal.msmp.domain.model.SubmitConsultationResponseInput
import com.municipal.msmp.domain.repository.ComplaintsAppealsRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PortalTab(val label: String) {
    COMPLAINTS("My Complaints"),
    APPEALS("My Appeals")
}

data class ComplaintsPortalUiState(
    val isLoading: Boolean = true,
    val selectedTab: PortalTab = PortalTab.COMPLAINTS,
    val selectedStatusFilter: ComplaintStatus? = null,
    val complaints: List<ComplaintSummary> = emptyList(),
    val appeals: List<AppealSummary> = emptyList(),
    val canAccessOfficerQueue: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplaintsPortalViewModel(
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintsPortalUiState())
    val uiState: StateFlow<ComplaintsPortalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null) {
                    flowOf(Triple(emptyList<ComplaintSummary>(), emptyList<AppealSummary>(), false))
                } else {
                    combine(
                        repository.observeCitizenComplaints(user.userId),
                        repository.observeUserAppeals(user.userId)
                    ) { complaints, appeals ->
                        Triple(complaints, appeals, ComplaintAppealPolicy.canManageComplaints(user))
                    }
                }
            }.collect { (complaints, appeals, isOfficer) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        complaints = complaints,
                        appeals = appeals,
                        canAccessOfficerQueue = isOfficer
                    )
                }
            }
        }
    }

    fun selectTab(tab: PortalTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectStatusFilter(status: ComplaintStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    companion object {
        fun provideFactory(
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplaintsPortalViewModel(repository, sessionManager) as T
        }
    }
}

data class SubmitComplaintUiState(
    val isLoadingCategories: Boolean = true,
    val categories: List<ComplaintCategoryItem> = emptyList(),
    val selectedCategory: ComplaintCategoryCode = ComplaintCategoryCode.MUNICIPAL_SERVICE,
    val title: String = "",
    val description: String = "",
    val relatedReference: String = "",
    val locationDescription: String = "",
    val municipalWard: String = "",
    val attachments: List<LocalEvidenceDraft> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submittedComplaintId: Long? = null
)

class SubmitComplaintViewModel(
    private val repository: ComplaintsAppealsRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitComplaintUiState())
    val uiState: StateFlow<SubmitComplaintUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeCategories().collect { categories ->
                _uiState.update { state ->
                    state.copy(
                        isLoadingCategories = false,
                        categories = categories
                    )
                }
            }
        }
    }

    fun selectCategory(categoryCode: ComplaintCategoryCode) {
        _uiState.update { it.copy(selectedCategory = categoryCode, errorMessage = null) }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onRelatedReferenceChange(value: String) {
        _uiState.update { it.copy(relatedReference = value, errorMessage = null) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(locationDescription = value, errorMessage = null) }
    }

    fun onWardChange(value: String) {
        _uiState.update { it.copy(municipalWard = value, errorMessage = null) }
    }

    fun attachDocumentUri(uri: Uri) {
        if (_uiState.value.attachments.size >= AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST) {
            _uiState.update {
                it.copy(errorMessage = "Maximum ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} evidence files allowed.")
            }
            return
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedComplaintEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    val draft = LocalEvidenceDraft(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _uiState.update {
                        it.copy(
                            attachments = it.attachments + draft,
                            errorMessage = null
                        )
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun removeAttachment(relativeStoragePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            attachmentStorageManager.deleteManagedFile(relativeStoragePath)
        }
        _uiState.update { state ->
            state.copy(attachments = state.attachments.filterNot { it.relativeStoragePath == relativeStoragePath })
        }
    }

    fun submit() {
        val user = sessionManager.currentUser.value ?: run {
            _uiState.update { it.copy(errorMessage = "Please sign in again to submit a complaint.") }
            return
        }
        val state = _uiState.value
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val result = repository.submitComplaint(
                actingUser = user,
                input = SubmitComplaintInput(
                    categoryCode = state.selectedCategory,
                    title = state.title,
                    description = state.description,
                    relatedReference = state.relatedReference.ifBlank { null },
                    locationDescription = state.locationDescription,
                    municipalWard = state.municipalWard.ifBlank { null },
                    attachments = state.attachments
                )
            )
            when (result) {
                is ComplaintActionResult.Success -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, submittedComplaintId = result.complaintId)
                    }
                }
                is ComplaintActionResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is ComplaintActionResult.AccessDenied -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is ComplaintActionResult.NotFound -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplaintsAppealsRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SubmitComplaintViewModel(repository, attachmentStorageManager, sessionManager) as T
        }
    }
}

data class ComplaintDetailUiState(
    val isLoading: Boolean = true,
    val detail: ComplaintDetail? = null,
    val replyText: String = "",
    val replyAttachments: List<LocalEvidenceDraft> = emptyList(),
    val isSubmittingReply: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplaintDetailViewModel(
    private val complaintId: Long,
    private val repository: ComplaintsAppealsRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplaintDetailUiState())
    val uiState: StateFlow<ComplaintDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null) flowOf(null) else repository.observeComplaintDetail(complaintId, user)
            }.collect { detail ->
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            }
        }
    }

    fun onReplyTextChange(value: String) {
        _uiState.update { it.copy(replyText = value, feedbackMessage = null, isError = false) }
    }

    fun attachReplyDocument(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedComplaintEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    val draft = LocalEvidenceDraft(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _uiState.update {
                        it.copy(
                            replyAttachments = it.replyAttachments + draft,
                            feedbackMessage = null,
                            isError = false
                        )
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(feedbackMessage = result.message, isError = true) }
                }
            }
        }
    }

    fun removeReplyAttachment(relativeStoragePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            attachmentStorageManager.deleteManagedFile(relativeStoragePath)
        }
        _uiState.update { state ->
            state.copy(replyAttachments = state.replyAttachments.filterNot { it.relativeStoragePath == relativeStoragePath })
        }
    }

    fun submitReply() {
        val user = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        _uiState.update { it.copy(isSubmittingReply = true, feedbackMessage = null, isError = false) }
        viewModelScope.launch {
            val result = repository.submitCitizenComplaintReply(
                actingUser = user,
                complaintId = complaintId,
                replyText = state.replyText,
                attachments = state.replyAttachments
            )
            when (result) {
                is ComplaintActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingReply = false,
                            replyText = "",
                            replyAttachments = emptyList(),
                            feedbackMessage = result.message,
                            isError = false
                        )
                    }
                }
                is ComplaintActionResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmittingReply = false, feedbackMessage = result.message, isError = true) }
                }
                is ComplaintActionResult.AccessDenied -> {
                    _uiState.update { it.copy(isSubmittingReply = false, feedbackMessage = result.message, isError = true) }
                }
                is ComplaintActionResult.NotFound -> {
                    _uiState.update { it.copy(isSubmittingReply = false, feedbackMessage = result.message, isError = true) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            complaintId: Long,
            repository: ComplaintsAppealsRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplaintDetailViewModel(complaintId, repository, attachmentStorageManager, sessionManager) as T
        }
    }
}

data class SubmitAppealUiState(
    val isLoading: Boolean = true,
    val eligibleTargets: List<EligibleAppealTarget> = emptyList(),
    val selectedTarget: EligibleAppealTarget? = null,
    val appealReason: String = "",
    val requestedOutcome: String = "",
    val evidence: List<LocalEvidenceDraft> = emptyList(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submittedAppealId: Long? = null
)

class SubmitAppealViewModel(
    private val preselectedSourceModule: AppealSourceModule?,
    private val preselectedSourceId: Long?,
    private val repository: ComplaintsAppealsRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SubmitAppealUiState())
    val uiState: StateFlow<SubmitAppealUiState> = _uiState.asStateFlow()

    init {
        loadTargets()
    }

    fun loadTargets() {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val targets = repository.getEligibleAppealTargets(user)
            val preselected = if (preselectedSourceModule != null && preselectedSourceId != null) {
                targets.firstOrNull {
                    it.sourceModule == preselectedSourceModule && it.sourceRecordId == preselectedSourceId && !it.hasActiveAppeal
                }
            } else {
                targets.firstOrNull { !it.hasActiveAppeal }
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    eligibleTargets = targets,
                    selectedTarget = preselected
                )
            }
        }
    }

    fun selectTarget(target: EligibleAppealTarget) {
        _uiState.update { it.copy(selectedTarget = target, errorMessage = null) }
    }

    fun onReasonChange(value: String) {
        _uiState.update { it.copy(appealReason = value, errorMessage = null) }
    }

    fun onRequestedOutcomeChange(value: String) {
        _uiState.update { it.copy(requestedOutcome = value, errorMessage = null) }
    }

    fun attachEvidenceUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedAppealEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    val draft = LocalEvidenceDraft(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _uiState.update {
                        it.copy(evidence = it.evidence + draft, errorMessage = null)
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun removeEvidence(relativeStoragePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            attachmentStorageManager.deleteManagedFile(relativeStoragePath)
        }
        _uiState.update { state ->
            state.copy(evidence = state.evidence.filterNot { it.relativeStoragePath == relativeStoragePath })
        }
    }

    fun submit() {
        val user = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        val target = state.selectedTarget ?: run {
            _uiState.update { it.copy(errorMessage = "Please select an eligible municipal decision to appeal.") }
            return
        }
        if (target.hasActiveAppeal) {
            _uiState.update { it.copy(errorMessage = "This decision already has an active appeal.") }
            return
        }
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

        viewModelScope.launch {
            val result = repository.submitAppeal(
                actingUser = user,
                input = SubmitAppealInput(
                    sourceModule = target.sourceModule,
                    sourceRecordId = target.sourceRecordId,
                    appealReason = state.appealReason,
                    requestedOutcome = state.requestedOutcome,
                    evidence = state.evidence
                )
            )
            when (result) {
                is AppealActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, submittedAppealId = result.appealId) }
                }
                is AppealActionResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is AppealActionResult.AccessDenied -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is AppealActionResult.NotFound -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            sourceModule: AppealSourceModule? = null,
            sourceRecordId: Long? = null,
            repository: ComplaintsAppealsRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SubmitAppealViewModel(sourceModule, sourceRecordId, repository, attachmentStorageManager, sessionManager) as T
        }
    }
}

data class AppealDetailUiState(
    val isLoading: Boolean = true,
    val detail: AppealDetail? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AppealDetailViewModel(
    private val appealId: Long,
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppealDetailUiState())
    val uiState: StateFlow<AppealDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null) flowOf(null) else repository.observeAppealDetail(appealId, user)
            }.collect { detail ->
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            }
        }
    }

    companion object {
        fun provideFactory(
            appealId: Long,
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AppealDetailViewModel(appealId, repository, sessionManager) as T
        }
    }
}

// --- Officer Complaints & Appeals ViewModels ---

data class OfficerComplaintsQueueUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val complaints: List<ComplaintSummary> = emptyList(),
    val selectedStatusFilter: ComplaintStatus? = null,
    val escalatedOnly: Boolean = false,
    val searchQuery: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
class OfficerComplaintsQueueViewModel(
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerComplaintsQueueUiState())
    val uiState: StateFlow<OfficerComplaintsQueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null || !ComplaintAppealPolicy.canViewInternalInvestigations(user)) {
                    flowOf(Pair(false, emptyList<ComplaintSummary>()))
                } else {
                    repository.observeAllComplaints(user).let { flow ->
                        kotlinx.coroutines.flow.flow {
                            flow.collect { emit(Pair(true, it)) }
                        }
                    }
                }
            }.collect { (hasAccess, list) ->
                _uiState.update {
                    it.copy(isLoading = false, hasAccess = hasAccess, complaints = list)
                }
            }
        }
    }

    fun selectStatusFilter(status: ComplaintStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun toggleEscalatedOnly() {
        _uiState.update { it.copy(escalatedOnly = !it.escalatedOnly) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    companion object {
        fun provideFactory(
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OfficerComplaintsQueueViewModel(repository, sessionManager) as T
        }
    }
}

data class OfficerComplaintReviewUiState(
    val isLoading: Boolean = true,
    val detail: ComplaintDetail? = null,
    val departments: List<DepartmentEntity> = emptyList(),
    val isProcessing: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class OfficerComplaintReviewViewModel(
    private val complaintId: Long,
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerComplaintReviewUiState())
    val uiState: StateFlow<OfficerComplaintReviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null) {
                    flowOf(Pair(null, emptyList<DepartmentEntity>()))
                } else {
                    combine(
                        repository.observeComplaintDetail(complaintId, user),
                        repository.observeActiveDepartments()
                    ) { detail, depts ->
                        Pair(detail, depts)
                    }
                }
            }.collect { (detail, depts) ->
                _uiState.update {
                    it.copy(isLoading = false, detail = detail, departments = depts)
                }
            }
        }
    }

    fun acknowledgeOrReview(notes: String) = executeAction { user ->
        repository.acknowledgeAndReviewComplaint(user, complaintId, notes)
    }

    fun assignDepartment(departmentId: Long, reason: String) = executeAction { user ->
        repository.assignComplaintDepartment(
            actingUser = user,
            complaintId = complaintId,
            departmentId = departmentId,
            officerUserId = user.userId,
            assignmentReason = reason
        )
    }

    fun requestInformation(prompt: String) = executeAction { user ->
        repository.requestComplaintInformation(user, complaintId, prompt)
    }

    fun addInternalInvestigationNote(
        findingSummary: String,
        internalNotes: String,
        evidenceReviewed: String,
        recommendedAction: String
    ) = executeAction { user ->
        repository.addInternalInvestigationNote(
            actingUser = user,
            complaintId = complaintId,
            findingSummary = findingSummary,
            internalNotes = internalNotes,
            evidenceReviewedSummary = evidenceReviewed.ifBlank { null },
            recommendedAction = recommendedAction.ifBlank { null }
        )
    }

    fun escalate(reason: String) = executeAction { user ->
        repository.escalateComplaint(user, complaintId, reason)
    }

    fun resolveOrReject(
        isResolved: Boolean,
        summary: String,
        reason: String,
        correctiveAction: String,
        isAppealable: Boolean
    ) = executeAction { user ->
        repository.resolveOrRejectComplaint(
            actingUser = user,
            complaintId = complaintId,
            isResolved = isResolved,
            resolutionSummary = summary,
            reason = reason,
            correctiveAction = correctiveAction.ifBlank { null },
            isAppealable = isAppealable
        )
    }

    fun closeComplaint(notes: String) = executeAction { user ->
        repository.closeComplaint(user, complaintId, notes)
    }

    private fun executeAction(block: suspend (AuthenticatedUser) -> ComplaintActionResult) {
        val user = sessionManager.currentUser.value ?: return
        _uiState.update { it.copy(isProcessing = true, feedbackMessage = null, isError = false) }
        viewModelScope.launch {
            when (val res = block(user)) {
                is ComplaintActionResult.Success ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = false) }
                is ComplaintActionResult.ValidationError ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
                is ComplaintActionResult.AccessDenied ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
                is ComplaintActionResult.NotFound ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
            }
        }
    }

    companion object {
        fun provideFactory(
            complaintId: Long,
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OfficerComplaintReviewViewModel(complaintId, repository, sessionManager) as T
        }
    }
}

data class OfficerAppealsQueueUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val appeals: List<AppealSummary> = emptyList(),
    val selectedStatusFilter: AppealStatus? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class OfficerAppealsQueueViewModel(
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerAppealsQueueUiState())
    val uiState: StateFlow<OfficerAppealsQueueUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val canView = user != null && user.roles.any {
                    it in ComplaintAppealPolicy.APPEAL_REVIEW_ROLES || it == com.municipal.msmp.domain.model.UserRoleType.AUDITOR
                }
                if (!canView || user == null) {
                    flowOf(Pair(false, emptyList<AppealSummary>()))
                } else {
                    repository.observeAllAppeals(user).let { flow ->
                        kotlinx.coroutines.flow.flow {
                            flow.collect { emit(Pair(true, it)) }
                        }
                    }
                }
            }.collect { (hasAccess, appeals) ->
                _uiState.update { it.copy(isLoading = false, hasAccess = hasAccess, appeals = appeals) }
            }
        }
    }

    fun selectStatusFilter(status: AppealStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    companion object {
        fun provideFactory(
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OfficerAppealsQueueViewModel(repository, sessionManager) as T
        }
    }
}

data class OfficerAppealReviewUiState(
    val isLoading: Boolean = true,
    val detail: AppealDetail? = null,
    val isProcessing: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class OfficerAppealReviewViewModel(
    private val appealId: Long,
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(OfficerAppealReviewUiState())
    val uiState: StateFlow<OfficerAppealReviewUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                if (user == null) flowOf(null) else repository.observeAppealDetail(appealId, user)
            }.collect { detail ->
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            }
        }
    }

    fun recordDecisionStep(
        newStatus: AppealStatus,
        outcome: String,
        reason: String,
        remedialInstructions: String
    ) {
        val user = sessionManager.currentUser.value ?: return
        _uiState.update { it.copy(isProcessing = true, feedbackMessage = null, isError = false) }
        viewModelScope.launch {
            when (val res = repository.recordAppealReviewStep(
                actingUser = user,
                appealId = appealId,
                newStatus = newStatus,
                decisionOutcome = outcome,
                decisionReason = reason,
                remedialInstructions = remedialInstructions.ifBlank { null }
            )) {
                is AppealActionResult.Success ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = false) }
                is AppealActionResult.ValidationError ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
                is AppealActionResult.AccessDenied ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
                is AppealActionResult.NotFound ->
                    _uiState.update { it.copy(isProcessing = false, feedbackMessage = res.message, isError = true) }
            }
        }
    }

    companion object {
        fun provideFactory(
            appealId: Long,
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                OfficerAppealReviewViewModel(appealId, repository, sessionManager) as T
        }
    }
}

// --- Public Participation ViewModels ---

enum class ParticipationSectionTab(val label: String) {
    CONSULTATIONS("Consultations & Proposals"),
    ANNOUNCEMENTS("Public Announcements")
}

data class PublicParticipationUiState(
    val isLoading: Boolean = true,
    val selectedTab: ParticipationSectionTab = ParticipationSectionTab.CONSULTATIONS,
    val selectedTypeFilter: ParticipationType? = null,
    val consultations: List<PublicConsultationDetail> = emptyList(),
    val announcements: List<PublicAnnouncementRecord> = emptyList(),
    val canPublishNotices: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class PublicParticipationViewModel(
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PublicParticipationUiState())
    val uiState: StateFlow<PublicParticipationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                combine(
                    repository.observeConsultations(user),
                    repository.observePublicAnnouncements()
                ) { consultations, announcements ->
                    Triple(
                        consultations,
                        announcements,
                        user != null && ComplaintAppealPolicy.canManagePublicParticipation(user)
                    )
                }
            }.collect { (consultations, announcements, canManage) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        consultations = consultations,
                        announcements = announcements,
                        canPublishNotices = canManage
                    )
                }
            }
        }
    }

    fun selectTab(tab: ParticipationSectionTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectTypeFilter(type: ParticipationType?) {
        _uiState.update { it.copy(selectedTypeFilter = type) }
    }

    fun publishConsultation(
        type: ParticipationType,
        title: String,
        summary: String,
        fullDetails: String,
        departmentName: String,
        wardOrScope: String,
        meetingScheduleLabel: String,
        durationDays: Long
    ) {
        val user = sessionManager.currentUser.value ?: return
        val today = LocalDate.now().toEpochDay()
        viewModelScope.launch {
            when (val res = repository.createConsultation(
                actingUser = user,
                input = CreateConsultationInput(
                    participationType = type,
                    title = title,
                    summary = summary,
                    fullDetails = fullDetails,
                    departmentName = departmentName,
                    wardOrScope = wardOrScope,
                    meetingScheduleLabel = meetingScheduleLabel.ifBlank { null },
                    opensAtEpochDay = today,
                    closesAtEpochDay = today + durationDays.coerceIn(1L, 180L),
                    allowCitizenResponses = true
                )
            )) {
                is ParticipationActionResult.Success ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = false) }
                is ParticipationActionResult.ValidationError ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.AccessDenied ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.NotFound ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
            }
        }
    }

    fun publishAnnouncement(
        title: String,
        summary: String,
        body: String,
        category: String,
        departmentName: String
    ) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            when (val res = repository.publishAnnouncement(user, title, summary, body, category, departmentName)) {
                is ParticipationActionResult.Success ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = false) }
                is ParticipationActionResult.ValidationError ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.AccessDenied ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.NotFound ->
                    _uiState.update { it.copy(feedbackMessage = res.message, isError = true) }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PublicParticipationViewModel(repository, sessionManager) as T
        }
    }
}

data class ConsultationDetailUiState(
    val isLoading: Boolean = true,
    val detail: PublicConsultationDetail? = null,
    val selectedStance: ConsultationStance = ConsultationStance.COMMENT,
    val subject: String = "",
    val responseText: String = "",
    val wardLabel: String = "",
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val isError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class ConsultationDetailViewModel(
    private val consultationId: Long,
    private val repository: ComplaintsAppealsRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ConsultationDetailUiState())
    val uiState: StateFlow<ConsultationDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                repository.observeConsultationDetail(consultationId, user)
            }.collect { detail ->
                _uiState.update { it.copy(isLoading = false, detail = detail) }
            }
        }
    }

    fun selectStance(stance: ConsultationStance) {
        _uiState.update { it.copy(selectedStance = stance, feedbackMessage = null, isError = false) }
    }

    fun onSubjectChange(value: String) {
        _uiState.update { it.copy(subject = value, feedbackMessage = null, isError = false) }
    }

    fun onResponseTextChange(value: String) {
        _uiState.update { it.copy(responseText = value, feedbackMessage = null, isError = false) }
    }

    fun onWardChange(value: String) {
        _uiState.update { it.copy(wardLabel = value, feedbackMessage = null, isError = false) }
    }

    fun submitResponse() {
        val user = sessionManager.currentUser.value ?: run {
            _uiState.update { it.copy(feedbackMessage = "Please sign in to submit feedback.", isError = true) }
            return
        }
        val state = _uiState.value
        _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null, isError = false) }
        viewModelScope.launch {
            when (val res = repository.submitConsultationResponse(
                actingUser = user,
                input = SubmitConsultationResponseInput(
                    consultationId = consultationId,
                    stance = state.selectedStance,
                    subject = state.subject,
                    responseText = state.responseText,
                    wardLabel = state.wardLabel.ifBlank { null }
                )
            )) {
                is ParticipationActionResult.Success ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            subject = "",
                            responseText = "",
                            wardLabel = "",
                            feedbackMessage = res.message,
                            isError = false
                        )
                    }
                is ParticipationActionResult.ValidationError ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.AccessDenied ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = res.message, isError = true) }
                is ParticipationActionResult.NotFound ->
                    _uiState.update { it.copy(isSubmitting = false, feedbackMessage = res.message, isError = true) }
            }
        }
    }

    companion object {
        fun provideFactory(
            consultationId: Long,
            repository: ComplaintsAppealsRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ConsultationDetailViewModel(consultationId, repository, sessionManager) as T
        }
    }
}
