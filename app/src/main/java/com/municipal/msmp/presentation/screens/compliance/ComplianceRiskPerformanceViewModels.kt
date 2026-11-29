package com.municipal.msmp.presentation.screens.compliance

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplianceDashboardSummary
import com.municipal.msmp.domain.model.ComplianceDepartmentOption
import com.municipal.msmp.domain.model.ComplianceEmployeeOption
import com.municipal.msmp.domain.model.ComplianceReportsBundle
import com.municipal.msmp.domain.model.ComplianceRequirementDetailRecord
import com.municipal.msmp.domain.model.ComplianceRequirementStatus
import com.municipal.msmp.domain.model.ComplianceRequirementSummary
import com.municipal.msmp.domain.model.ComplianceReviewDecision
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.CorrectiveActionReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.CorrectiveActionSummary
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceIndicatorDetailRecord
import com.municipal.msmp.domain.model.PerformanceIndicatorSummary
import com.municipal.msmp.domain.model.ReportingFrequency
import com.municipal.msmp.domain.model.RiskDetailRecord
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskRating
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskScoringMethod
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.domain.model.RiskSummary
import com.municipal.msmp.domain.repository.ComplianceMutationResult
import com.municipal.msmp.domain.repository.ComplianceRiskPerformanceRepository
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

data class ComplianceDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val summary: ComplianceDashboardSummary = ComplianceDashboardSummary(),
    val outstandingRequirements: List<ComplianceRequirementSummary> = emptyList(),
    val urgentRisks: List<RiskSummary> = emptyList(),
    val activeCorrectiveActions: List<CorrectiveActionSummary> = emptyList(),
    val activeScoringConfig: RiskScoringConfig = RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5)
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplianceDashboardViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplianceDashboardUiState())
    val uiState: StateFlow<ComplianceDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(
                        ComplianceDashboardUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        repository.observeDashboardSummary(user),
                        repository.observeComplianceRequirements(),
                        repository.observeRisks(),
                        repository.observeCorrectiveActions(),
                        repository.riskScoringConfig
                    ) { summary, requirements, risks, actions, config ->
                        ComplianceDashboardUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            summary = summary,
                            outstandingRequirements = requirements
                                .filter { !it.status.isClosedOrSatisfied }
                                .sortedWith(compareByDescending<ComplianceRequirementSummary> { it.isOverdue }.thenBy { it.dueDateEpochDay })
                                .take(5),
                            urgentRisks = risks
                                .filter { it.status.isActiveOpenRisk }
                                .sortedByDescending { it.scoreValue }
                                .take(5),
                            activeCorrectiveActions = actions
                                .filter { !it.status.isClosed }
                                .sortedWith(compareByDescending<CorrectiveActionSummary> { it.isOverdue }.thenBy { it.dueDateEpochDay })
                                .take(5),
                            activeScoringConfig = config
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplianceDashboardViewModel(repository, sessionManager) as T
        }
    }
}

enum class ComplianceFilterMode(val label: String) {
    ALL("All"),
    OUTSTANDING("Outstanding"),
    OVERDUE("Overdue"),
    PENDING_REVIEW("Pending Review"),
    COMPLIANT("Compliant")
}

data class ComplianceRegisterUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManage: Boolean = false,
    val searchQuery: String = "",
    val filterMode: ComplianceFilterMode = ComplianceFilterMode.ALL,
    val requirements: List<ComplianceRequirementSummary> = emptyList(),
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredRequirements: List<ComplianceRequirementSummary>
        get() {
            val q = searchQuery.trim()
            return requirements.filter { req ->
                val modeMatch = when (filterMode) {
                    ComplianceFilterMode.ALL -> true
                    ComplianceFilterMode.OUTSTANDING -> !req.status.isClosedOrSatisfied
                    ComplianceFilterMode.OVERDUE -> req.isOverdue
                    ComplianceFilterMode.PENDING_REVIEW -> req.status == ComplianceRequirementStatus.PENDING_REVIEW
                    ComplianceFilterMode.COMPLIANT -> req.status == ComplianceRequirementStatus.COMPLIANT
                }
                val queryMatch = q.isBlank() ||
                    req.requirementCode.contains(q, ignoreCase = true) ||
                    req.title.contains(q, ignoreCase = true) ||
                    req.policyReference.contains(q, ignoreCase = true) ||
                    req.responsibleDepartmentName.contains(q, ignoreCase = true)
                modeMatch && queryMatch
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ComplianceRegisterViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _filterMode = MutableStateFlow(ComplianceFilterMode.ALL)
    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(ComplianceRegisterUiState())
    val uiState: StateFlow<ComplianceRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(ComplianceRegisterUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeComplianceRequirements(),
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        _searchQuery,
                        _filterMode,
                        _statusState
                    ) { args ->
                        @Suppress("UNCHECKED_CAST")
                        val reqs = args[0] as List<ComplianceRequirementSummary>
                        @Suppress("UNCHECKED_CAST")
                        val depts = args[1] as List<ComplianceDepartmentOption>
                        @Suppress("UNCHECKED_CAST")
                        val emps = args[2] as List<ComplianceEmployeeOption>
                        val query = args[3] as String
                        val mode = args[4] as ComplianceFilterMode
                        @Suppress("UNCHECKED_CAST")
                        val st = args[5] as Triple<Boolean, String?, String?>
                        ComplianceRegisterUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManage = ComplianceRiskPerformancePolicy.canManageComplianceRegister(user!!.roleCodes),
                            searchQuery = query,
                            filterMode = mode,
                            requirements = reqs,
                            departments = depts,
                            employees = emps,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilterMode(mode: ComplianceFilterMode) {
        _filterMode.value = mode
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun saveRequirement(
        editRequirementId: Long?,
        title: String,
        description: String,
        policyReference: String,
        category: String,
        responsibleDepartmentId: Long,
        responsibleUserId: Long?,
        dueDateEpochDay: Long,
        evidenceRequirements: String,
        onSaved: (Long) -> Unit = {}
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.saveComplianceRequirement(
                    editRequirementId = editRequirementId,
                    title = title,
                    description = description,
                    policyReference = policyReference,
                    category = category,
                    responsibleDepartmentId = responsibleDepartmentId,
                    responsibleUserId = responsibleUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    evidenceRequirements = evidenceRequirements,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _statusState.value = Triple(false, res.message, null)
                    onSaved(res.data)
                }
                is ComplianceMutationResult.Failure -> {
                    _statusState.value = Triple(false, null, res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplianceRegisterViewModel(repository, sessionManager) as T
        }
    }
}

data class ComplianceRequirementDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val detail: ComplianceRequirementDetailRecord? = null,
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val canUploadEvidence: Boolean = false,
    val canReview: Boolean = false,
    val canCreateAction: Boolean = false,
    val pickedAttachment: StoredAttachmentResult.Success? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplianceRequirementDetailViewModel(
    private val requirementId: Long,
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _pickedAttachment = MutableStateFlow<StoredAttachmentResult.Success?>(null)
    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(ComplianceRequirementDetailUiState())
    val uiState: StateFlow<ComplianceRequirementDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(ComplianceRequirementDetailUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeComplianceRequirementDetail(requirementId),
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        _pickedAttachment,
                        _statusState
                    ) { detail, depts, emps, picked, st ->
                        ComplianceRequirementDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            detail = detail,
                            departments = depts,
                            employees = emps,
                            canUploadEvidence = ComplianceRiskPerformancePolicy.canUploadComplianceEvidence(user!!.roleCodes),
                            canReview = ComplianceRiskPerformancePolicy.canManageComplianceRegister(user.roleCodes),
                            canCreateAction = ComplianceRiskPerformancePolicy.canManageCorrectiveActions(user.roleCodes),
                            pickedAttachment = picked,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun attachDocumentFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedComplianceEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _pickedAttachment.value = result
                    _statusState.update { Triple(false, "Attached ${result.fileName} into local storage.", null) }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _statusState.update { Triple(false, null, result.message) }
                }
            }
        }
    }

    fun clearPickedAttachment() {
        _pickedAttachment.value = null
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun submitEvidence(
        title: String,
        description: String,
        useSimulatedLocalPlaceholder: Boolean
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val picked = _pickedAttachment.value
        val fileName: String
        val relativePath: String
        val mimeType: String
        val sizeBytes: Long
        if (picked != null) {
            fileName = picked.fileName
            relativePath = picked.relativeStoragePath
            mimeType = picked.mimeType
            sizeBytes = picked.fileSizeBytes
        } else if (useSimulatedLocalPlaceholder) {
            val stamp = System.currentTimeMillis()
            fileName = "simulated_evidence_$stamp.txt"
            relativePath = "${AttachmentStorageManager.COMPLIANCE_EVIDENCE_DIRECTORY_NAME}/$fileName"
            mimeType = "text/plain"
            sizeBytes = 2048L
        } else {
            _statusState.value = Triple(false, null, "Select an evidence file (or choose the simulated local prototype document option).")
            return
        }

        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.submitComplianceEvidence(
                    requirementId = requirementId,
                    title = title,
                    description = description,
                    fileName = fileName,
                    relativeStoragePath = relativePath,
                    mimeType = mimeType,
                    fileSizeBytes = sizeBytes,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _pickedAttachment.value = null
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> {
                    _statusState.value = Triple(false, null, res.message)
                }
            }
        }
    }

    fun recordReview(
        evidenceId: Long?,
        decision: ComplianceReviewDecision,
        reviewNotes: String
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.reviewComplianceRequirement(
                    requirementId = requirementId,
                    evidenceId = evidenceId,
                    decision = decision,
                    reviewNotes = reviewNotes,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> {
                    _statusState.value = Triple(false, null, res.message)
                }
            }
        }
    }

    fun createLinkedCorrectiveAction(
        title: String,
        description: String,
        responsibleDepartmentId: Long,
        assignedEmployeeUserId: Long?,
        dueDateEpochDay: Long
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.createCorrectiveAction(
                    complianceRequirementId = requirementId,
                    riskId = null,
                    title = title,
                    description = description,
                    responsibleDepartmentId = responsibleDepartmentId,
                    assignedEmployeeUserId = assignedEmployeeUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> {
                    _statusState.value = Triple(false, null, res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            requirementId: Long,
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplianceRequirementDetailViewModel(
                    requirementId = requirementId,
                    repository = repository,
                    sessionManager = sessionManager,
                    attachmentStorageManager = attachmentStorageManager
                ) as T
        }
    }
}

data class RiskRegisterUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageRisks: Boolean = false,
    val canConfigureScoring: Boolean = false,
    val searchQuery: String = "",
    val selectedRating: RiskRating? = null,
    val activeOnly: Boolean = true,
    val scoringConfig: RiskScoringConfig = RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5),
    val risks: List<RiskSummary> = emptyList(),
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredRisks: List<RiskSummary>
        get() {
            val q = searchQuery.trim()
            return risks.filter { r ->
                val activeMatch = !activeOnly || r.status.isActiveOpenRisk
                val ratingMatch = selectedRating == null || r.rating == selectedRating
                val qMatch = q.isBlank() ||
                    r.riskCode.contains(q, ignoreCase = true) ||
                    r.title.contains(q, ignoreCase = true) ||
                    r.category.contains(q, ignoreCase = true) ||
                    r.responsibleDepartmentName.contains(q, ignoreCase = true)
                activeMatch && ratingMatch && qMatch
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class RiskRegisterViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedRating = MutableStateFlow<RiskRating?>(null)
    private val _activeOnly = MutableStateFlow(true)
    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(RiskRegisterUiState())
    val uiState: StateFlow<RiskRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(RiskRegisterUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeRisks(),
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        repository.riskScoringConfig,
                        _searchQuery,
                        _selectedRating,
                        _activeOnly,
                        _statusState
                    ) { args ->
                        @Suppress("UNCHECKED_CAST")
                        val risks = args[0] as List<RiskSummary>
                        @Suppress("UNCHECKED_CAST")
                        val depts = args[1] as List<ComplianceDepartmentOption>
                        @Suppress("UNCHECKED_CAST")
                        val emps = args[2] as List<ComplianceEmployeeOption>
                        val config = args[3] as RiskScoringConfig
                        val query = args[4] as String
                        val rating = args[5] as RiskRating?
                        val activeOnly = args[6] as Boolean
                        @Suppress("UNCHECKED_CAST")
                        val st = args[7] as Triple<Boolean, String?, String?>
                        RiskRegisterUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageRisks = ComplianceRiskPerformancePolicy.canManageRiskRegister(user!!.roleCodes),
                            canConfigureScoring = ComplianceRiskPerformancePolicy.canConfigureRiskScoring(user.roleCodes),
                            searchQuery = query,
                            selectedRating = rating,
                            activeOnly = activeOnly,
                            scoringConfig = config,
                            risks = risks,
                            departments = depts,
                            employees = emps,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedRating(rating: RiskRating?) {
        _selectedRating.value = rating
    }

    fun updateActiveOnly(activeOnly: Boolean) {
        _activeOnly.value = activeOnly
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun updateScoringConfig(config: RiskScoringConfig, recalculateOpenRisks: Boolean) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (val res = repository.updateRiskScoringConfig(config, recalculateOpenRisks, actor)) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun saveRisk(
        title: String,
        description: String,
        category: String,
        likelihood: Int,
        impact: Int,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        mitigationSummary: String,
        reviewDateEpochDay: Long,
        status: RiskStatus
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.saveRisk(
                    editRiskId = null,
                    title = title,
                    description = description,
                    category = category,
                    likelihood = likelihood,
                    impact = impact,
                    responsibleDepartmentId = responsibleDepartmentId,
                    ownerUserId = ownerUserId,
                    mitigationSummary = mitigationSummary,
                    reviewDateEpochDay = reviewDateEpochDay,
                    status = status,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RiskRegisterViewModel(repository, sessionManager) as T
        }
    }
}

data class RiskDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageRisks: Boolean = false,
    val canCreateActions: Boolean = false,
    val scoringConfig: RiskScoringConfig = RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5),
    val detail: RiskDetailRecord? = null,
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class RiskDetailViewModel(
    private val riskId: Long,
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(RiskDetailUiState())
    val uiState: StateFlow<RiskDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(RiskDetailUiState(isLoading = false, hasAccess = false))
                } else {
                    combine(
                        repository.observeRiskDetail(riskId),
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        repository.riskScoringConfig,
                        _statusState
                    ) { detail, depts, emps, config, st ->
                        RiskDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageRisks = ComplianceRiskPerformancePolicy.canManageRiskRegister(user!!.roleCodes),
                            canCreateActions = ComplianceRiskPerformancePolicy.canManageCorrectiveActions(user.roleCodes),
                            scoringConfig = config,
                            detail = detail,
                            departments = depts,
                            employees = emps,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun addMitigation(
        controlTitle: String,
        actionPlan: String,
        ownerUserId: Long?,
        targetDateEpochDay: Long,
        status: RiskMitigationStatus,
        effectivenessNote: String?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.addOrUpdateRiskMitigation(
                    riskId = riskId,
                    editMitigationId = null,
                    controlTitle = controlTitle,
                    actionPlan = actionPlan,
                    ownerUserId = ownerUserId,
                    targetDateEpochDay = targetDateEpochDay,
                    mitigationStatus = status,
                    effectivenessNote = effectivenessNote,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun updateMitigationStatus(
        mitigationId: Long,
        controlTitle: String,
        actionPlan: String,
        ownerUserId: Long?,
        targetDateEpochDay: Long,
        newStatus: RiskMitigationStatus,
        effectivenessNote: String?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.addOrUpdateRiskMitigation(
                    riskId = riskId,
                    editMitigationId = mitigationId,
                    controlTitle = controlTitle,
                    actionPlan = actionPlan,
                    ownerUserId = ownerUserId,
                    targetDateEpochDay = targetDateEpochDay,
                    mitigationStatus = newStatus,
                    effectivenessNote = effectivenessNote,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun recordRiskReview(
        assessedLikelihood: Int,
        assessedImpact: Int,
        resultingStatus: RiskStatus,
        reviewNotes: String,
        nextReviewDateEpochDay: Long
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.recordRiskReview(
                    riskId = riskId,
                    assessedLikelihood = assessedLikelihood,
                    assessedImpact = assessedImpact,
                    resultingStatus = resultingStatus,
                    reviewNotes = reviewNotes,
                    nextReviewDateEpochDay = nextReviewDateEpochDay,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun createLinkedAction(
        title: String,
        description: String,
        responsibleDepartmentId: Long,
        assignedEmployeeUserId: Long?,
        dueDateEpochDay: Long
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.createCorrectiveAction(
                    complianceRequirementId = null,
                    riskId = riskId,
                    title = title,
                    description = description,
                    responsibleDepartmentId = responsibleDepartmentId,
                    assignedEmployeeUserId = assignedEmployeeUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            riskId: Long,
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RiskDetailViewModel(riskId, repository, sessionManager) as T
        }
    }
}

enum class CorrectiveActionFilter(val label: String) {
    ALL("All"),
    OPEN_ACTIVE("Open / Active"),
    OVERDUE("Overdue"),
    AWAITING_REVIEW("Awaiting Review"),
    CLOSED("Verified Closed")
}

data class CorrectiveActionsUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val canCreateActions: Boolean = false,
    val canUpdateProgress: Boolean = false,
    val filter: CorrectiveActionFilter = CorrectiveActionFilter.ALL,
    val actions: List<CorrectiveActionSummary> = emptyList(),
    val requirements: List<ComplianceRequirementSummary> = emptyList(),
    val risks: List<RiskSummary> = emptyList(),
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val pickedEvidence: StoredAttachmentResult.Success? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredActions: List<CorrectiveActionSummary>
        get() = actions.filter { a ->
            when (filter) {
                CorrectiveActionFilter.ALL -> true
                CorrectiveActionFilter.OPEN_ACTIVE -> !a.status.isClosed
                CorrectiveActionFilter.OVERDUE -> a.isOverdue
                CorrectiveActionFilter.AWAITING_REVIEW -> a.status == CorrectiveActionStatus.EVIDENCE_SUBMITTED
                CorrectiveActionFilter.CLOSED -> a.status.isClosed
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CorrectiveActionsViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _filter = MutableStateFlow(CorrectiveActionFilter.ALL)
    private val _pickedEvidence = MutableStateFlow<StoredAttachmentResult.Success?>(null)
    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(CorrectiveActionsUiState())
    val uiState: StateFlow<CorrectiveActionsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(CorrectiveActionsUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeCorrectiveActions(),
                        repository.observeComplianceRequirements(),
                        repository.observeRisks(),
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        _filter,
                        _pickedEvidence,
                        _statusState
                    ) { args ->
                        @Suppress("UNCHECKED_CAST")
                        val actions = args[0] as List<CorrectiveActionSummary>
                        @Suppress("UNCHECKED_CAST")
                        val reqs = args[1] as List<ComplianceRequirementSummary>
                        @Suppress("UNCHECKED_CAST")
                        val risks = args[2] as List<RiskSummary>
                        @Suppress("UNCHECKED_CAST")
                        val depts = args[3] as List<ComplianceDepartmentOption>
                        @Suppress("UNCHECKED_CAST")
                        val emps = args[4] as List<ComplianceEmployeeOption>
                        val filter = args[5] as CorrectiveActionFilter
                        val picked = args[6] as StoredAttachmentResult.Success?
                        @Suppress("UNCHECKED_CAST")
                        val st = args[7] as Triple<Boolean, String?, String?>
                        CorrectiveActionsUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            canCreateActions = ComplianceRiskPerformancePolicy.canManageCorrectiveActions(user!!.roleCodes),
                            canUpdateProgress = ComplianceRiskPerformancePolicy.canUpdateCorrectiveActionProgress(user.roleCodes),
                            filter = filter,
                            actions = actions,
                            requirements = reqs,
                            risks = risks,
                            departments = depts,
                            employees = emps,
                            pickedEvidence = picked,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateFilter(filter: CorrectiveActionFilter) {
        _filter.value = filter
    }

    fun attachEvidenceFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedComplianceEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _pickedEvidence.value = result
                    _statusState.update { Triple(false, "Attached ${result.fileName}.", null) }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _statusState.update { Triple(false, null, result.message) }
                }
            }
        }
    }

    fun clearPickedEvidence() {
        _pickedEvidence.value = null
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun createAction(
        complianceRequirementId: Long?,
        riskId: Long?,
        title: String,
        description: String,
        responsibleDepartmentId: Long,
        assignedEmployeeUserId: Long?,
        dueDateEpochDay: Long
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.createCorrectiveAction(
                    complianceRequirementId = complianceRequirementId,
                    riskId = riskId,
                    title = title,
                    description = description,
                    responsibleDepartmentId = responsibleDepartmentId,
                    assignedEmployeeUserId = assignedEmployeeUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun updateProgress(
        actionId: Long,
        progressPercentage: Int,
        progressNotes: String,
        newStatus: CorrectiveActionStatus?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.updateCorrectiveActionProgress(
                    actionId = actionId,
                    progressPercentage = progressPercentage,
                    progressNotes = progressNotes,
                    newStatus = newStatus,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun submitClosureEvidence(
        actionId: Long,
        evidenceTitle: String,
        notes: String,
        useSimulatedLocalPlaceholder: Boolean
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val picked = _pickedEvidence.value
        val fileName: String
        val relativePath: String
        val mimeType: String
        val sizeBytes: Long
        if (picked != null) {
            fileName = picked.fileName
            relativePath = picked.relativeStoragePath
            mimeType = picked.mimeType
            sizeBytes = picked.fileSizeBytes
        } else if (useSimulatedLocalPlaceholder) {
            val stamp = System.currentTimeMillis()
            fileName = "simulated_cap_evidence_$stamp.txt"
            relativePath = "${AttachmentStorageManager.COMPLIANCE_EVIDENCE_DIRECTORY_NAME}/$fileName"
            mimeType = "text/plain"
            sizeBytes = 2048L
        } else {
            _statusState.value = Triple(false, null, "Select an evidence document or choose the simulated local prototype document option.")
            return
        }

        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.submitCorrectiveActionEvidence(
                    actionId = actionId,
                    evidenceTitle = evidenceTitle,
                    fileName = fileName,
                    relativeStoragePath = relativePath,
                    mimeType = mimeType,
                    fileSizeBytes = sizeBytes,
                    notes = notes,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _pickedEvidence.value = null
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun reviewAndCloseAction(
        actionId: Long,
        decision: CorrectiveActionReviewDecision,
        notes: String
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (val res = repository.reviewAndCloseCorrectiveAction(actionId, decision, notes, actor)) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CorrectiveActionsViewModel(repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class PerformanceManagementUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageFramework: Boolean = false,
    val canRecordResults: Boolean = false,
    val classificationFilter: PerformanceDataClassification? = null,
    val indicators: List<PerformanceIndicatorSummary> = emptyList(),
    val selectedIndicatorId: Long? = null,
    val selectedIndicatorDetail: PerformanceIndicatorDetailRecord? = null,
    val departments: List<ComplianceDepartmentOption> = emptyList(),
    val employees: List<ComplianceEmployeeOption> = emptyList(),
    val pickedEvidence: StoredAttachmentResult.Success? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class PerformanceManagementViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _selectedIndicatorId = MutableStateFlow<Long?>(null)
    private val _classificationFilter = MutableStateFlow<PerformanceDataClassification?>(null)
    private val _pickedEvidence = MutableStateFlow<StoredAttachmentResult.Success?>(null)
    private val _statusState = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(PerformanceManagementUiState())
    val uiState: StateFlow<PerformanceManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(PerformanceManagementUiState(isLoading = false, hasAccess = false))
                } else {
                    val detailFlow = _selectedIndicatorId.flatMapLatest { id ->
                        if (id == null) flowOf(null) else repository.observePerformanceIndicatorDetail(id)
                    }
                    combine(
                        repository.observePerformanceIndicators(),
                        detailFlow,
                        repository.observeDepartmentOptions(),
                        repository.observeEmployeeOptions(),
                        _selectedIndicatorId,
                        _classificationFilter,
                        _pickedEvidence,
                        _statusState
                    ) { args ->
                        @Suppress("UNCHECKED_CAST")
                        val indicators = args[0] as List<PerformanceIndicatorSummary>
                        val detail = args[1] as PerformanceIndicatorDetailRecord?
                        @Suppress("UNCHECKED_CAST")
                        val depts = args[2] as List<ComplianceDepartmentOption>
                        @Suppress("UNCHECKED_CAST")
                        val emps = args[3] as List<ComplianceEmployeeOption>
                        val selId = args[4] as Long?
                        val clsFilter = args[5] as PerformanceDataClassification?
                        val picked = args[6] as StoredAttachmentResult.Success?
                        @Suppress("UNCHECKED_CAST")
                        val st = args[7] as Triple<Boolean, String?, String?>
                        val filteredIndicators = if (clsFilter == null) {
                            indicators
                        } else {
                            indicators.filter { it.latestResult?.dataClassification == clsFilter }
                        }
                        PerformanceManagementUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageFramework = ComplianceRiskPerformancePolicy.canManagePerformanceFramework(user!!.roleCodes),
                            canRecordResults = ComplianceRiskPerformancePolicy.canRecordPerformanceResult(user.roleCodes),
                            classificationFilter = clsFilter,
                            indicators = filteredIndicators,
                            selectedIndicatorId = selId,
                            selectedIndicatorDetail = detail,
                            departments = depts,
                            employees = emps,
                            pickedEvidence = picked,
                            isSubmitting = st.first,
                            feedbackMessage = st.second,
                            errorMessage = st.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun selectIndicator(indicatorId: Long?) {
        _selectedIndicatorId.value = indicatorId
    }

    fun updateClassificationFilter(filter: PerformanceDataClassification?) {
        _classificationFilter.value = filter
    }

    fun attachEvidenceFromUri(uri: Uri) {
        viewModelScope.launch {
            val res = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedPerformanceEvidenceToManagedStorage(uri)
            }
            when (res) {
                is StoredAttachmentResult.Success -> {
                    _pickedEvidence.value = res
                    _statusState.update { Triple(false, "Attached ${res.fileName}.", null) }
                }
                is StoredAttachmentResult.ValidationError -> {
                    _statusState.update { Triple(false, null, res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _statusState.update { Triple(it.first, null, null) }
    }

    fun createIndicator(
        title: String,
        description: String,
        category: String,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        unitOfMeasurement: String,
        direction: IndicatorDirection,
        reportingFrequency: ReportingFrequency
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.createPerformanceIndicator(
                    title = title,
                    description = description,
                    category = category,
                    responsibleDepartmentId = responsibleDepartmentId,
                    ownerUserId = ownerUserId,
                    unitOfMeasurement = unitOfMeasurement,
                    direction = direction,
                    reportingFrequency = reportingFrequency,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _selectedIndicatorId.value = res.data
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun setTarget(
        indicatorId: Long,
        reportingPeriod: String,
        targetValue: Double,
        warningThresholdValue: Double,
        periodStartEpochDay: Long,
        periodEndEpochDay: Long,
        rationale: String
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.setPerformanceTarget(
                    indicatorId = indicatorId,
                    reportingPeriod = reportingPeriod,
                    targetValue = targetValue,
                    warningThresholdValue = warningThresholdValue,
                    periodStartEpochDay = periodStartEpochDay,
                    periodEndEpochDay = periodEndEpochDay,
                    targetRationale = rationale,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun recordResult(
        indicatorId: Long,
        reportingPeriod: String,
        actualValue: Double,
        dataClassification: PerformanceDataClassification,
        calculationNote: String
    ) {
        val actor = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.recordPerformanceResult(
                    indicatorId = indicatorId,
                    reportingPeriod = reportingPeriod,
                    actualValue = actualValue,
                    dataClassification = dataClassification,
                    calculationNote = calculationNote,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> _statusState.value = Triple(false, res.message, null)
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    fun attachEvidenceToResult(
        resultId: Long,
        title: String,
        description: String,
        useSimulatedLocalPlaceholder: Boolean
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val picked = _pickedEvidence.value
        val fileName: String
        val relativePath: String
        val mimeType: String
        val sizeBytes: Long
        if (picked != null) {
            fileName = picked.fileName
            relativePath = picked.relativeStoragePath
            mimeType = picked.mimeType
            sizeBytes = picked.fileSizeBytes
        } else if (useSimulatedLocalPlaceholder) {
            val stamp = System.currentTimeMillis()
            fileName = "simulated_kpi_evidence_$stamp.txt"
            relativePath = "${AttachmentStorageManager.PERFORMANCE_EVIDENCE_DIRECTORY_NAME}/$fileName"
            mimeType = "text/plain"
            sizeBytes = 2048L
        } else {
            _statusState.value = Triple(false, null, "Select a performance evidence file or choose the simulated local prototype document option.")
            return
        }

        viewModelScope.launch {
            _statusState.value = Triple(true, null, null)
            when (
                val res = repository.attachPerformanceEvidence(
                    resultId = resultId,
                    title = title,
                    description = description,
                    fileName = fileName,
                    relativeStoragePath = relativePath,
                    mimeType = mimeType,
                    fileSizeBytes = sizeBytes,
                    actor = actor
                )
            ) {
                is ComplianceMutationResult.Success -> {
                    _pickedEvidence.value = null
                    _statusState.value = Triple(false, res.message, null)
                }
                is ComplianceMutationResult.Failure -> _statusState.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PerformanceManagementViewModel(repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class ComplianceReportsUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val bundle: ComplianceReportsBundle? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ComplianceReportsViewModel(
    private val repository: ComplianceRiskPerformanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ComplianceReportsUiState())
    val uiState: StateFlow<ComplianceReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && ComplianceRiskPerformancePolicy.canAccessModule(user.roleCodes)
                if (!hasAccess) {
                    flowOf(ComplianceReportsUiState(isLoading = false, hasAccess = false))
                } else {
                    repository.observeComplianceReports().combine(flowOf(Unit)) { bundle, _ ->
                        ComplianceReportsUiState(
                            isLoading = false,
                            hasAccess = true,
                            bundle = bundle
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: ComplianceRiskPerformanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ComplianceReportsViewModel(repository, sessionManager) as T
        }
    }
}
