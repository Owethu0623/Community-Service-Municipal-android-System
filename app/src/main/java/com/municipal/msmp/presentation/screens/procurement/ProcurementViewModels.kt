package com.municipal.msmp.presentation.screens.procurement

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementDashboardSummary
import com.municipal.msmp.domain.model.ProcurementDepartmentOption
import com.municipal.msmp.domain.model.ProcurementInventoryItemOption
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.ProcurementRequestDetailRecord
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementRequestSummary
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.domain.model.PurchaseOrderSummary
import com.municipal.msmp.domain.model.SupplierDetailRecord
import com.municipal.msmp.domain.model.SupplierDocumentType
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierSummary
import com.municipal.msmp.domain.model.SupplierUpsertInput
import com.municipal.msmp.domain.repository.InventoryRepository
import com.municipal.msmp.domain.repository.ProcurementMutationResult
import com.municipal.msmp.domain.repository.ProcurementRepository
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
import java.time.LocalDate

data class ProcurementDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val summary: ProcurementDashboardSummary = ProcurementDashboardSummary(),
    val recentRequests: List<ProcurementRequestSummary> = emptyList(),
    val actionPurchaseOrders: List<PurchaseOrderSummary> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProcurementDashboardViewModel(
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProcurementDashboardUiState())
    val uiState: StateFlow<ProcurementDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(
                        ProcurementDashboardUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        repository.observeDashboardSummary(user),
                        repository.observeProcurementRequests(),
                        repository.observePurchaseOrders()
                    ) { summary, requests, orders ->
                        ProcurementDashboardUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            summary = summary,
                            recentRequests = requests.take(6),
                            actionPurchaseOrders = orders.filter {
                                it.poStatus != PurchaseOrderStatus.CANCELLED &&
                                    (it.poStatus == PurchaseOrderStatus.DRAFT_PENDING_APPROVAL ||
                                        it.poStatus == PurchaseOrderStatus.ORDERED ||
                                        it.poStatus == PurchaseOrderStatus.PARTIALLY_DELIVERED ||
                                        it.financeHandoffStatus == FinanceHandoffStatus.READY_FOR_PREP)
                            }.take(6)
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: ProcurementRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProcurementDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class SupplierDirectoryUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageSuppliers: Boolean = false,
    val canViewSensitive: Boolean = false,
    val searchQuery: String = "",
    val selectedStatus: SupplierStatus? = null,
    val suppliers: List<SupplierSummary> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredSuppliers: List<SupplierSummary>
        get() {
            val q = searchQuery.trim()
            return suppliers.filter { s ->
                val statusMatch = selectedStatus == null || s.status == selectedStatus
                val queryMatch = q.isBlank() ||
                    s.supplierCode.contains(q, ignoreCase = true) ||
                    s.name.contains(q, ignoreCase = true) ||
                    s.category.contains(q, ignoreCase = true) ||
                    s.contactPerson.contains(q, ignoreCase = true)
                statusMatch && queryMatch
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SupplierDirectoryViewModel(
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedStatus = MutableStateFlow<SupplierStatus?>(null)
    private val _mutationState = MutableStateFlow(MutationStatus())

    private val _uiState = MutableStateFlow(SupplierDirectoryUiState())
    val uiState: StateFlow<SupplierDirectoryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess || user == null) {
                    flowOf(SupplierDirectoryUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeSuppliers(user),
                        _searchQuery,
                        _selectedStatus,
                        _mutationState
                    ) { list, query, statusFilter, mut ->
                        SupplierDirectoryUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageSuppliers = ProcurementPolicy.canManageSuppliers(user.roleCodes),
                            canViewSensitive = ProcurementPolicy.canViewSensitiveSupplierInfo(user.roleCodes),
                            searchQuery = query,
                            selectedStatus = statusFilter,
                            suppliers = list,
                            isSubmitting = mut.isSubmitting,
                            feedbackMessage = mut.feedbackMessage,
                            errorMessage = mut.errorMessage
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(status: SupplierStatus?) {
        _selectedStatus.value = status
    }

    fun saveSupplier(input: SupplierUpsertInput, onSuccess: () -> Unit) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (val res = repository.saveSupplier(input, actor)) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun clearFeedback() {
        _mutationState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            repository: ProcurementRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SupplierDirectoryViewModel(repository, sessionManager) as T
        }
    }
}

data class SupplierDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageSuppliers: Boolean = false,
    val detail: SupplierDetailRecord? = null,
    val stagedDocument: StagedProcurementDocument? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class SupplierDetailViewModel(
    private val supplierId: Long,
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _stagedDoc = MutableStateFlow<StagedProcurementDocument?>(null)
    private val _mutationState = MutableStateFlow(MutationStatus())

    private val _uiState = MutableStateFlow(SupplierDetailUiState())
    val uiState: StateFlow<SupplierDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess || user == null) {
                    flowOf(SupplierDetailUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeSupplierDetail(supplierId, user),
                        _stagedDoc,
                        _mutationState
                    ) { detail, staged, mut ->
                        SupplierDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageSuppliers = ProcurementPolicy.canManageSuppliers(user.roleCodes),
                            detail = detail,
                            stagedDocument = staged,
                            isSubmitting = mut.isSubmitting,
                            feedbackMessage = mut.feedbackMessage,
                            errorMessage = mut.errorMessage
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun stagePickedDocument(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedProcurementDocumentToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _stagedDoc.value = StagedProcurementDocument(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _mutationState.update { it.copy(errorMessage = null) }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _mutationState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun clearStagedDocument() {
        _stagedDoc.value = null
    }

    fun updateStatus(newStatus: SupplierStatus, notes: String, onSuccess: () -> Unit) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (val res = repository.updateSupplierStatus(supplierId, newStatus, notes, actor)) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun addDocument(
        docType: SupplierDocumentType,
        title: String,
        expiryEpochDay: Long?,
        isVerified: Boolean,
        isConfidential: Boolean,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val staged = _stagedDoc.value
        if (staged == null) {
            _mutationState.update { it.copy(errorMessage = "Please attach a document file first.") }
            return
        }
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (
                val res = repository.addSupplierDocument(
                    supplierId = supplierId,
                    documentType = docType,
                    title = title,
                    fileName = staged.fileName,
                    relativeStoragePath = staged.relativeStoragePath,
                    mimeType = staged.mimeType,
                    fileSizeBytes = staged.fileSizeBytes,
                    expiryEpochDay = expiryEpochDay,
                    isVerified = isVerified,
                    isConfidential = isConfidential,
                    actor = actor
                )
            ) {
                is ProcurementMutationResult.Success -> {
                    _stagedDoc.value = null
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun clearFeedback() {
        _mutationState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            supplierId: Long,
            repository: ProcurementRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SupplierDetailViewModel(supplierId, repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class ProcurementRequestsUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canSubmitRequest: Boolean = false,
    val searchQuery: String = "",
    val selectedStatus: ProcurementWorkflowStatus? = null,
    val requests: List<ProcurementRequestSummary> = emptyList(),
    val departmentOptions: List<ProcurementDepartmentOption> = emptyList(),
    val inventoryOptions: List<ProcurementInventoryItemOption> = emptyList(),
    val prefillFromReorderItems: List<ProcurementRequestItemInput> = emptyList(),
    val prefillReorderCsv: String? = null,
    val stagedEvidence: StagedProcurementDocument? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredRequests: List<ProcurementRequestSummary>
        get() {
            val q = searchQuery.trim()
            return requests.filter { r ->
                val statusOk = selectedStatus == null || r.workflowStatus == selectedStatus
                val queryOk = q.isBlank() ||
                    r.requestReference.contains(q, ignoreCase = true) ||
                    r.title.contains(q, ignoreCase = true) ||
                    r.departmentName.contains(q, ignoreCase = true) ||
                    r.requesterName.contains(q, ignoreCase = true)
                statusOk && queryOk
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProcurementRequestsViewModel(
    private val fromReorderItemId: Long?,
    private val repository: ProcurementRepository,
    private val inventoryRepository: InventoryRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedStatus = MutableStateFlow<ProcurementWorkflowStatus?>(null)
    private val _stagedEvidence = MutableStateFlow<StagedProcurementDocument?>(null)
    private val _mutationState = MutableStateFlow(MutationStatus())

    private val _uiState = MutableStateFlow(ProcurementRequestsUiState())
    val uiState: StateFlow<ProcurementRequestsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess || user == null) {
                    flowOf(ProcurementRequestsUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeProcurementRequests(),
                        repository.observeDepartmentOptions(),
                        repository.observeInventoryItemOptions(),
                        inventoryRepository.observeProcurementPreparation(),
                        _searchQuery,
                        _selectedStatus,
                        _stagedEvidence,
                        _mutationState
                    ) { array ->
                        @Suppress("UNCHECKED_CAST")
                        val requests = array[0] as List<ProcurementRequestSummary>
                        @Suppress("UNCHECKED_CAST")
                        val depts = array[1] as List<ProcurementDepartmentOption>
                        @Suppress("UNCHECKED_CAST")
                        val invItems = array[2] as List<ProcurementInventoryItemOption>
                        val prepSummary = array[3] as com.municipal.msmp.domain.model.InventoryProcurementPrepSummary
                        val query = array[4] as String
                        val statusFilter = array[5] as ProcurementWorkflowStatus?
                        val staged = array[6] as StagedProcurementDocument?
                        val mut = array[7] as MutationStatus

                        val reorderRecs = if (fromReorderItemId != null && fromReorderItemId > 0L) {
                            prepSummary.recommendations.filter { it.itemId == fromReorderItemId }
                        } else {
                            emptyList()
                        }
                        val prefillItems = reorderRecs.map { rec ->
                            ProcurementRequestItemInput(
                                inventoryItemId = rec.itemId,
                                itemCode = rec.itemCode,
                                description = rec.itemName,
                                unitOfMeasurement = rec.unitOfMeasurement,
                                quantity = rec.recommendedOrderQuantity,
                                estimatedUnitCostCents = rec.unitCostCents,
                                specifications = "Reorder alert replenishment (${rec.severity.displayLabel})"
                            )
                        }

                        ProcurementRequestsUiState(
                            isLoading = false,
                            hasAccess = true,
                            canSubmitRequest = ProcurementPolicy.canSubmitProcurementRequest(user.roleCodes),
                            searchQuery = query,
                            selectedStatus = statusFilter,
                            requests = requests,
                            departmentOptions = depts,
                            inventoryOptions = invItems,
                            prefillFromReorderItems = prefillItems,
                            prefillReorderCsv = reorderRecs.joinToString(",") { it.itemId.toString() }.ifBlank { null },
                            stagedEvidence = staged,
                            isSubmitting = mut.isSubmitting,
                            feedbackMessage = mut.feedbackMessage,
                            errorMessage = mut.errorMessage
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onStatusFilterChange(status: ProcurementWorkflowStatus?) {
        _selectedStatus.value = status
    }

    fun stageEvidenceFile(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedProcurementDocumentToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _stagedEvidence.value = StagedProcurementDocument(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _mutationState.update { it.copy(errorMessage = null) }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _mutationState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun saveRequest(
        departmentId: Long,
        title: String,
        description: String,
        motivation: String,
        requiredDateEpochDay: Long,
        items: List<ProcurementRequestItemInput>,
        linkedReorderCsv: String?,
        evidenceTitle: String?,
        submitImmediately: Boolean,
        onCreated: (Long) -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val staged = _stagedEvidence.value
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (
                val res = repository.saveProcurementRequest(
                    editRequestId = null,
                    departmentId = departmentId,
                    title = title,
                    description = description,
                    motivation = motivation,
                    requiredDateEpochDay = requiredDateEpochDay,
                    items = items,
                    linkedReorderItemIdsCsv = linkedReorderCsv,
                    evidenceTitle = evidenceTitle,
                    evidenceFileName = staged?.fileName,
                    evidenceRelativePath = staged?.relativeStoragePath,
                    evidenceMimeType = staged?.mimeType,
                    evidenceSizeBytes = staged?.fileSizeBytes,
                    submitImmediately = submitImmediately,
                    actor = actor
                )
            ) {
                is ProcurementMutationResult.Success -> {
                    _stagedEvidence.value = null
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onCreated(res.data)
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun clearFeedback() {
        _mutationState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            fromReorderItemId: Long?,
            repository: ProcurementRepository,
            inventoryRepository: InventoryRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProcurementRequestsViewModel(
                    fromReorderItemId,
                    repository,
                    inventoryRepository,
                    sessionManager,
                    attachmentStorageManager
                ) as T
        }
    }
}

data class ProcurementRequestDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val detail: ProcurementRequestDetailRecord? = null,
    val activeSuppliers: List<SupplierSummary> = emptyList(),
    val stagedQuotationFile: StagedProcurementDocument? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ProcurementRequestDetailViewModel(
    private val requestId: Long,
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _stagedQuoteDoc = MutableStateFlow<StagedProcurementDocument?>(null)
    private val _mutationState = MutableStateFlow(MutationStatus())

    private val _uiState = MutableStateFlow(ProcurementRequestDetailUiState())
    val uiState: StateFlow<ProcurementRequestDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess || user == null) {
                    flowOf(ProcurementRequestDetailUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeProcurementRequestDetail(requestId),
                        repository.observeSuppliers(user),
                        _stagedQuoteDoc,
                        _mutationState
                    ) { detail, suppliers, staged, mut ->
                        ProcurementRequestDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            detail = detail,
                            activeSuppliers = suppliers.filter {
                                it.status != SupplierStatus.BLACKLISTED &&
                                    it.status != SupplierStatus.SUSPENDED &&
                                    it.status != SupplierStatus.INACTIVE
                            },
                            stagedQuotationFile = staged,
                            isSubmitting = mut.isSubmitting,
                            feedbackMessage = mut.feedbackMessage,
                            errorMessage = mut.errorMessage
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun stageQuotationDocument(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedProcurementDocumentToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _stagedQuoteDoc.value = StagedProcurementDocument(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                }
                is StoredAttachmentResult.ValidationError -> {
                    _mutationState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun submitDraft() {
        val actor = sessionManager.currentUser.value ?: return
        runMutation { repository.submitDraftRequest(requestId, actor) }
    }

    fun recordApproval(
        stage: ProcurementApprovalStage,
        decision: ApprovalDecision,
        comments: String,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        runMutation(onSuccess) {
            repository.recordRequestApprovalDecision(requestId, stage, decision, comments, actor)
        }
    }

    fun openRfq(notes: String) {
        val actor = sessionManager.currentUser.value ?: return
        runMutation { repository.moveApprovedRequestToRfq(requestId, notes, actor) }
    }

    fun recordQuotation(
        supplierId: Long,
        quotationReference: String,
        deliveryLeadDays: Int,
        validUntilEpochDay: Long,
        warrantyTerms: String?,
        complianceNotes: String?,
        quotedTotalCents: Long,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val staged = _stagedQuoteDoc.value
        runMutation({
            _stagedQuoteDoc.value = null
            onSuccess()
        }) {
            repository.recordSupplierQuotation(
                requestId = requestId,
                supplierId = supplierId,
                quotationReference = quotationReference,
                deliveryLeadDays = deliveryLeadDays,
                validUntilEpochDay = validUntilEpochDay,
                warrantyTerms = warrantyTerms,
                complianceNotes = complianceNotes,
                documentFileName = staged?.fileName,
                relativeStoragePath = staged?.relativeStoragePath,
                mimeType = staged?.mimeType,
                fileSizeBytes = staged?.fileSizeBytes,
                quotedTotalCents = quotedTotalCents,
                actor = actor
            )
        }
    }

    fun evaluateQuotation(
        quotationId: Long,
        priceScore: Int,
        complianceScore: Int,
        technicalQualityScore: Int,
        deliveryScore: Int,
        meetsMandatoryCompliance: Boolean,
        evaluationNotes: String,
        recommendForAward: Boolean,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        runMutation(onSuccess) {
            repository.evaluateQuotation(
                requestId = requestId,
                quotationId = quotationId,
                priceScore = priceScore,
                complianceScore = complianceScore,
                technicalQualityScore = technicalQualityScore,
                deliveryScore = deliveryScore,
                meetsMandatoryCompliance = meetsMandatoryCompliance,
                evaluationNotes = evaluationNotes,
                recommendForAward = recommendForAward,
                actor = actor
            )
        }
    }

    fun awardToQuotation(quotationId: Long, justification: String, onSuccess: () -> Unit) {
        val actor = sessionManager.currentUser.value ?: return
        runMutation(onSuccess) {
            repository.awardRequestToEvaluatedQuotation(requestId, quotationId, justification, actor)
        }
    }

    fun createPurchaseOrder(
        deliveryAddress: String,
        expectedDeliveryEpochDay: Long,
        paymentTerms: String,
        notes: String?,
        onCreated: (Long) -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (
                val res = repository.createPurchaseOrderFromAward(
                    requestId = requestId,
                    deliveryAddress = deliveryAddress,
                    expectedDeliveryEpochDay = expectedDeliveryEpochDay,
                    paymentTerms = paymentTerms,
                    notes = notes,
                    actor = actor
                )
            ) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onCreated(res.data)
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun cancelRequest(reason: String, onSuccess: () -> Unit) {
        val actor = sessionManager.currentUser.value ?: return
        runMutation(onSuccess) { repository.cancelProcurementRequest(requestId, reason, actor) }
    }

    private fun <T> runMutation(
        onSuccess: () -> Unit = {},
        block: suspend () -> ProcurementMutationResult<T>
    ) {
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (val res = block()) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun clearFeedback() {
        _mutationState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            requestId: Long,
            repository: ProcurementRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProcurementRequestDetailViewModel(requestId, repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class PurchaseOrdersUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val selectedStatus: PurchaseOrderStatus? = null,
    val readyForFinanceOnly: Boolean = false,
    val orders: List<PurchaseOrderSummary> = emptyList()
) {
    val filteredOrders: List<PurchaseOrderSummary>
        get() = orders.filter { po ->
            val stOk = selectedStatus == null || po.poStatus == selectedStatus
            val finOk = !readyForFinanceOnly || po.financeHandoffStatus == FinanceHandoffStatus.READY_FOR_PREP
            stOk && finOk
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PurchaseOrdersViewModel(
    private val initialFinanceOnly: Boolean,
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _selectedStatus = MutableStateFlow<PurchaseOrderStatus?>(null)
    private val _readyFinanceOnly = MutableStateFlow(initialFinanceOnly)

    private val _uiState = MutableStateFlow(PurchaseOrdersUiState())
    val uiState: StateFlow<PurchaseOrdersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(PurchaseOrdersUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observePurchaseOrders(),
                        _selectedStatus,
                        _readyFinanceOnly
                    ) { list, statusFilter, finOnly ->
                        PurchaseOrdersUiState(
                            isLoading = false,
                            hasAccess = true,
                            selectedStatus = statusFilter,
                            readyForFinanceOnly = finOnly,
                            orders = list
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun onStatusFilterChange(status: PurchaseOrderStatus?) {
        _selectedStatus.value = status
    }

    fun onReadyForFinanceToggle(only: Boolean) {
        _readyFinanceOnly.value = only
    }

    companion object {
        fun provideFactory(
            initialFinanceOnly: Boolean,
            repository: ProcurementRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PurchaseOrdersViewModel(initialFinanceOnly, repository, sessionManager) as T
        }
    }
}

data class PurchaseOrderDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val order: PurchaseOrderSummary? = null,
    val stagedReceiptEvidence: StagedProcurementDocument? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class PurchaseOrderDetailViewModel(
    private val purchaseOrderId: Long,
    private val repository: ProcurementRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _stagedEvidence = MutableStateFlow<StagedProcurementDocument?>(null)
    private val _mutationState = MutableStateFlow(MutationStatus())

    private val _uiState = MutableStateFlow(PurchaseOrderDetailUiState())
    val uiState: StateFlow<PurchaseOrderDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ProcurementPolicy.canAccessProcurementModule(user.roleCodes)
                if (!hasAccess || user == null) {
                    flowOf(PurchaseOrderDetailUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observePurchaseOrderDetail(purchaseOrderId),
                        _stagedEvidence,
                        _mutationState
                    ) { po, staged, mut ->
                        PurchaseOrderDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            order = po,
                            stagedReceiptEvidence = staged,
                            isSubmitting = mut.isSubmitting,
                            feedbackMessage = mut.feedbackMessage,
                            errorMessage = mut.errorMessage
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun stageReceiptEvidence(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedProcurementDocumentToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _stagedEvidence.value = StagedProcurementDocument(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                }
                is StoredAttachmentResult.ValidationError -> {
                    _mutationState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    fun authorisePurchaseOrder(comments: String, onSuccess: () -> Unit) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (val res = repository.authoriseAndIssuePurchaseOrder(purchaseOrderId, comments, actor)) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun recordGoodsReceipt(
        deliveryNoteReference: String,
        overallCondition: String,
        notes: String,
        lineInputs: List<GoodsReceiptLineInput>,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val staged = _stagedEvidence.value
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (
                val res = repository.recordGoodsReceipt(
                    purchaseOrderId = purchaseOrderId,
                    deliveryNoteReference = deliveryNoteReference,
                    receivedDateEpochDay = LocalDate.now().toEpochDay(),
                    overallCondition = overallCondition,
                    notes = notes,
                    evidenceFileName = staged?.fileName,
                    evidenceRelativePath = staged?.relativeStoragePath,
                    evidenceMimeType = staged?.mimeType,
                    evidenceSizeBytes = staged?.fileSizeBytes,
                    lineInputs = lineInputs,
                    actor = actor
                )
            ) {
                is ProcurementMutationResult.Success -> {
                    _stagedEvidence.value = null
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun prepareForFinance(
        supplierInvoiceNumber: String,
        supplierInvoiceAmountCents: Long,
        financeNotes: String,
        onSuccess: () -> Unit
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _mutationState.value = MutationStatus(isSubmitting = true)
            when (
                val res = repository.preparePurchaseOrderForFinance(
                    purchaseOrderId = purchaseOrderId,
                    supplierInvoiceNumber = supplierInvoiceNumber,
                    supplierInvoiceAmountCents = supplierInvoiceAmountCents,
                    financeNotes = financeNotes,
                    actor = actor
                )
            ) {
                is ProcurementMutationResult.Success -> {
                    _mutationState.value = MutationStatus(feedbackMessage = res.message)
                    onSuccess()
                }
                is ProcurementMutationResult.Failure -> {
                    _mutationState.value = MutationStatus(errorMessage = res.message)
                }
            }
        }
    }

    fun clearFeedback() {
        _mutationState.update { it.copy(feedbackMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            purchaseOrderId: Long,
            repository: ProcurementRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PurchaseOrderDetailViewModel(
                    purchaseOrderId,
                    repository,
                    sessionManager,
                    attachmentStorageManager
                ) as T
        }
    }
}

data class StagedProcurementDocument(
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long
)

private data class MutationStatus(
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)
