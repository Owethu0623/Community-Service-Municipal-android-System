package com.municipal.msmp.presentation.screens.inventory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AddSupplierLinkInput
import com.municipal.msmp.domain.model.InventoryActionResult
import com.municipal.msmp.domain.model.InventoryCategoryOption
import com.municipal.msmp.domain.model.InventoryDashboardSummary
import com.municipal.msmp.domain.model.InventoryDepartmentOption
import com.municipal.msmp.domain.model.InventoryItemDetail
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.InventoryLocationOption
import com.municipal.msmp.domain.model.InventoryMaintenanceRefOption
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.InventoryProcurementPrepSummary
import com.municipal.msmp.domain.model.InventoryStockFilter
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.SaveInventoryItemInput
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockMovementRecord
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.StockRequestRecord
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.SubmitStockRequestInput
import com.municipal.msmp.domain.model.UpdateReorderLevelInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.InventoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class InventoryQuad<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

data class InventoryDashboardUiState(
    val isLoading: Boolean = true,
    val officerName: String = "Stores Officer",
    val summary: InventoryDashboardSummary = InventoryDashboardSummary(),
    val recentMovements: List<StockMovementRecord> = emptyList(),
    val pendingRequests: List<StockRequestRecord> = emptyList(),
    val alertItems: List<InventoryItemSummary> = emptyList(),
    val hasAccess: Boolean = true,
    val canManageRegister: Boolean = false,
    val canRecordMovements: Boolean = false,
    val canSubmitStockRequests: Boolean = false,
    val canViewProcurementPrep: Boolean = false
)

class InventoryDashboardViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryDashboardUiState())
    val uiState: StateFlow<InventoryDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeDashboardSummary(),
                repository.observeAllMovements(),
                repository.observeAllStockRequests(),
                repository.observeAllItems()
            ) { user, summary, movements, requests, items ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                val alerts = items.filter {
                    it.status == InventoryItemStatus.OUT_OF_STOCK || it.status == InventoryItemStatus.LOW_STOCK
                }.sortedBy { it.quantityOnHand }
                InventoryDashboardUiState(
                    isLoading = false,
                    officerName = user?.fullName ?: "Stores Officer",
                    summary = summary,
                    recentMovements = movements.take(6),
                    pendingRequests = requests.filter { it.status.isPendingAction }.take(6),
                    alertItems = alerts.take(6),
                    hasAccess = user != null && InventoryPolicy.canViewInventory(roles),
                    canManageRegister = InventoryPolicy.canManageInventoryRegister(roles),
                    canRecordMovements = InventoryPolicy.canRecordStockMovements(roles),
                    canSubmitStockRequests = InventoryPolicy.canSubmitStockRequest(roles),
                    canViewProcurementPrep = InventoryPolicy.canViewProcurementPreparation(roles)
                )
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class InventoryRegisterUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedFilter: InventoryStockFilter = InventoryStockFilter.ALL,
    val selectedCategoryId: Long? = null,
    val categories: List<InventoryCategoryOption> = emptyList(),
    val allItems: List<InventoryItemSummary> = emptyList(),
    val filteredItems: List<InventoryItemSummary> = emptyList(),
    val hasAccess: Boolean = true,
    val canManageRegister: Boolean = false
)

class InventoryRegisterViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryRegisterUiState())
    val uiState: StateFlow<InventoryRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeAllItems(),
                repository.observeActiveCategories()
            ) { user, items, categories ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                Triple(roles, items, categories)
            }.collect { (roles, items, categories) ->
                _uiState.update { cur ->
                    val next = cur.copy(
                        isLoading = false,
                        allItems = items,
                        categories = categories,
                        hasAccess = InventoryPolicy.canViewInventory(roles),
                        canManageRegister = InventoryPolicy.canManageInventoryRegister(roles)
                    )
                    next.copy(filteredItems = applyFilters(next))
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { cur ->
            val next = cur.copy(searchQuery = query)
            next.copy(filteredItems = applyFilters(next))
        }
    }

    fun onFilterSelected(filter: InventoryStockFilter) {
        _uiState.update { cur ->
            val next = cur.copy(selectedFilter = filter)
            next.copy(filteredItems = applyFilters(next))
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        _uiState.update { cur ->
            val next = cur.copy(selectedCategoryId = categoryId)
            next.copy(filteredItems = applyFilters(next))
        }
    }

    private fun applyFilters(state: InventoryRegisterUiState): List<InventoryItemSummary> {
        val q = state.searchQuery.trim().lowercase()
        return state.allItems.filter { item ->
            val matchesStatus = when (state.selectedFilter) {
                InventoryStockFilter.ALL -> true
                InventoryStockFilter.IN_STOCK -> item.status == InventoryItemStatus.ACTIVE
                InventoryStockFilter.LOW_STOCK -> item.status == InventoryItemStatus.LOW_STOCK
                InventoryStockFilter.OUT_OF_STOCK -> item.status == InventoryItemStatus.OUT_OF_STOCK
                InventoryStockFilter.DISCONTINUED -> item.status == InventoryItemStatus.DISCONTINUED
            }
            val matchesCat = state.selectedCategoryId == null || item.categoryId == state.selectedCategoryId
            val matchesQuery = q.isEmpty() ||
                item.itemCode.lowercase().contains(q) ||
                item.name.lowercase().contains(q) ||
                item.description.lowercase().contains(q) ||
                item.storageLocationName.lowercase().contains(q) ||
                item.departmentName.lowercase().contains(q)
            matchesStatus && matchesCat && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryRegisterViewModel(repository, sessionManager) as T
        }
    }
}

data class RegisterOrEditInventoryItemUiState(
    val isLoading: Boolean = true,
    val isEditing: Boolean = false,
    val existingItem: InventoryItemDetail? = null,
    val categories: List<InventoryCategoryOption> = emptyList(),
    val locations: List<InventoryLocationOption> = emptyList(),
    val departments: List<InventoryDepartmentOption> = emptyList(),
    val canManageRegister: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class RegisterOrEditInventoryItemViewModel(
    private val itemId: Long?,
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegisterOrEditInventoryItemUiState(isEditing = itemId != null && itemId > 0L)
    )
    val uiState: StateFlow<RegisterOrEditInventoryItemUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val (depts, _, _) = repository.getFormReferenceOptions()
            val cats = repository.observeActiveCategories().firstOrNull().orEmpty()
            val locs = repository.observeActiveLocations().firstOrNull().orEmpty()
            val existing = if (itemId != null && itemId > 0L) {
                repository.observeItemDetail(itemId).firstOrNull()
            } else {
                null
            }
            val roles = sessionManager.currentUser.value?.roles
                ?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    existingItem = existing,
                    categories = cats,
                    locations = locs,
                    departments = depts,
                    canManageRegister = InventoryPolicy.canManageInventoryRegister(roles)
                )
            }
        }
    }

    fun saveItem(input: SaveInventoryItemInput, onSaved: (Long) -> Unit) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            when (val res = repository.saveInventoryItem(actorId, input)) {
                is InventoryActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSaved(res.recordId)
                }
                is InventoryActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            itemId: Long?,
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RegisterOrEditInventoryItemViewModel(itemId, repository, sessionManager) as T
        }
    }
}

data class InventoryItemDetailUiState(
    val isLoading: Boolean = true,
    val detail: InventoryItemDetail? = null,
    val allItems: List<InventoryItemSummary> = emptyList(),
    val locations: List<InventoryLocationOption> = emptyList(),
    val maintenanceRequests: List<InventoryMaintenanceRefOption> = emptyList(),
    val canManageRegister: Boolean = false,
    val canRecordMovements: Boolean = false,
    val canConfigureReorder: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

class InventoryItemDetailViewModel(
    private val itemId: Long,
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryItemDetailUiState())
    val uiState: StateFlow<InventoryItemDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (_, maintReqs, _) = repository.getFormReferenceOptions()
            combine(
                sessionManager.currentUser,
                repository.observeItemDetail(itemId),
                repository.observeAllItems(),
                repository.observeActiveLocations()
            ) { user, detail, allItems, locations ->
                InventoryQuad(user, detail, allItems, locations)
            }.collect { (user, detail, allItems, locations) ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detail = detail,
                        allItems = allItems,
                        locations = locations,
                        maintenanceRequests = maintReqs,
                        canManageRegister = InventoryPolicy.canManageInventoryRegister(roles),
                        canRecordMovements = InventoryPolicy.canRecordStockMovements(roles),
                        canConfigureReorder = InventoryPolicy.canConfigureReorderLevels(roles)
                    )
                }
            }
        }
    }

    fun recordMovement(input: RecordStockMovementInput, onSuccess: () -> Unit = {}) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction(onSuccess) { repository.recordStockMovement(actorId, input) }
    }

    fun updateReorderLevel(input: UpdateReorderLevelInput, onSuccess: () -> Unit = {}) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction(onSuccess) { repository.updateReorderLevel(actorId, input) }
    }

    fun addSupplierLink(input: AddSupplierLinkInput, onSuccess: () -> Unit = {}) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction(onSuccess) { repository.addSupplierLink(actorId, input) }
    }

    private fun executeAction(onSuccess: () -> Unit, block: suspend () -> InventoryActionResult) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = block()) {
                is InventoryActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is InventoryActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            itemId: Long,
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryItemDetailViewModel(itemId, repository, sessionManager) as T
        }
    }
}

data class InventoryMovementsUiState(
    val isLoading: Boolean = true,
    val selectedTypeFilter: StockMovementType? = null,
    val searchQuery: String = "",
    val allMovements: List<StockMovementRecord> = emptyList(),
    val filteredMovements: List<StockMovementRecord> = emptyList(),
    val items: List<InventoryItemSummary> = emptyList(),
    val locations: List<InventoryLocationOption> = emptyList(),
    val maintenanceRequests: List<InventoryMaintenanceRefOption> = emptyList(),
    val hasAccess: Boolean = true,
    val canRecordMovements: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

class InventoryMovementsViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryMovementsUiState())
    val uiState: StateFlow<InventoryMovementsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (_, maintReqs, _) = repository.getFormReferenceOptions()
            combine(
                sessionManager.currentUser,
                repository.observeAllMovements(),
                repository.observeAllItems(),
                repository.observeActiveLocations()
            ) { user, movements, items, locations ->
                InventoryQuad(user, movements, items, locations)
            }.collect { (user, movements, items, locations) ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                _uiState.update { cur ->
                    val next = cur.copy(
                        isLoading = false,
                        allMovements = movements,
                        items = items,
                        locations = locations,
                        maintenanceRequests = maintReqs,
                        hasAccess = InventoryPolicy.canViewInventory(roles),
                        canRecordMovements = InventoryPolicy.canRecordStockMovements(roles)
                    )
                    next.copy(filteredMovements = filterMovements(next))
                }
            }
        }
    }

    fun onTypeFilterSelected(type: StockMovementType?) {
        _uiState.update { cur ->
            val next = cur.copy(selectedTypeFilter = type)
            next.copy(filteredMovements = filterMovements(next))
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { cur ->
            val next = cur.copy(searchQuery = query)
            next.copy(filteredMovements = filterMovements(next))
        }
    }

    fun recordMovement(input: RecordStockMovementInput, onSuccess: () -> Unit = {}) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = repository.recordStockMovement(actorId, input)) {
                is InventoryActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is InventoryActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    private fun filterMovements(state: InventoryMovementsUiState): List<StockMovementRecord> {
        val q = state.searchQuery.trim().lowercase()
        return state.allMovements.filter { mov ->
            val matchesType = state.selectedTypeFilter == null || mov.movementType == state.selectedTypeFilter
            val matchesQuery = q.isEmpty() ||
                mov.movementReference.lowercase().contains(q) ||
                mov.itemCode.lowercase().contains(q) ||
                mov.itemName.lowercase().contains(q) ||
                mov.reason.lowercase().contains(q) ||
                mov.responsibleEmployeeName.lowercase().contains(q)
            matchesType && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryMovementsViewModel(repository, sessionManager) as T
        }
    }
}

data class InventoryStockRequestsUiState(
    val isLoading: Boolean = true,
    val selectedStatusFilter: StockRequestStatus? = null,
    val allRequests: List<StockRequestRecord> = emptyList(),
    val filteredRequests: List<StockRequestRecord> = emptyList(),
    val items: List<InventoryItemSummary> = emptyList(),
    val departments: List<InventoryDepartmentOption> = emptyList(),
    val maintenanceRequests: List<InventoryMaintenanceRefOption> = emptyList(),
    val currentUserId: Long = -1L,
    val hasAccess: Boolean = true,
    val canSubmitRequest: Boolean = false,
    val canSupervisorReview: Boolean = false,
    val canStoresProcess: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

class InventoryStockRequestsViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryStockRequestsUiState())
    val uiState: StateFlow<InventoryStockRequestsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val (depts, maintReqs, _) = repository.getFormReferenceOptions()
            combine(
                sessionManager.currentUser,
                repository.observeAllStockRequests(),
                repository.observeAllItems()
            ) { user, requests, items ->
                Triple(user, requests, items)
            }.collect { (user, requests, items) ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                _uiState.update { cur ->
                    val next = cur.copy(
                        isLoading = false,
                        allRequests = requests,
                        items = items.filter { it.status != InventoryItemStatus.DISCONTINUED },
                        departments = depts,
                        maintenanceRequests = maintReqs,
                        currentUserId = user?.userId ?: -1L,
                        hasAccess = InventoryPolicy.canViewInventory(roles),
                        canSubmitRequest = InventoryPolicy.canSubmitStockRequest(roles),
                        canSupervisorReview = InventoryPolicy.canSupervisorReviewStockRequest(roles),
                        canStoresProcess = InventoryPolicy.canStoresProcessStockRequest(roles)
                    )
                    next.copy(filteredRequests = filterRequests(next))
                }
            }
        }
    }

    fun onStatusFilterSelected(status: StockRequestStatus?) {
        _uiState.update { cur ->
            val next = cur.copy(selectedStatusFilter = status)
            next.copy(filteredRequests = filterRequests(next))
        }
    }

    fun submitStockRequest(input: SubmitStockRequestInput, onSuccess: () -> Unit = {}) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction(onSuccess) { repository.submitStockRequest(actorId, input) }
    }

    fun reviewAsSupervisor(
        stockRequestId: Long,
        decision: StockApprovalDecision,
        comments: String?
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction { repository.reviewStockRequestAsSupervisor(stockRequestId, actorId, decision, comments) }
    }

    fun processAsStores(
        stockRequestId: Long,
        decision: StockApprovalDecision,
        issueImmediately: Boolean,
        movementRefPrefix: String?,
        comments: String?
    ) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        executeAction {
            repository.processStockRequestAsStores(
                stockRequestId = stockRequestId,
                storesUserId = actorId,
                decision = decision,
                issueImmediately = issueImmediately,
                movementReferencePrefix = movementRefPrefix,
                comments = comments
            )
        }
    }

    private fun executeAction(onSuccess: () -> Unit = {}, block: suspend () -> InventoryActionResult) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = block()) {
                is InventoryActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is InventoryActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    private fun filterRequests(state: InventoryStockRequestsUiState): List<StockRequestRecord> {
        val st = state.selectedStatusFilter ?: return state.allRequests
        return state.allRequests.filter { it.status == st }
    }

    companion object {
        fun provideFactory(
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryStockRequestsViewModel(repository, sessionManager) as T
        }
    }
}

data class InventoryProcurementPrepUiState(
    val isLoading: Boolean = true,
    val summary: InventoryProcurementPrepSummary = InventoryProcurementPrepSummary(),
    val hasAccess: Boolean = true
)

class InventoryProcurementPrepViewModel(
    private val repository: InventoryRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventoryProcurementPrepUiState())
    val uiState: StateFlow<InventoryProcurementPrepUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeProcurementPreparation()
            ) { user, prep ->
                val roles = user?.roles?.mapNotNull { UserRoleType.fromCode(it.roleCode) }?.toSet().orEmpty()
                InventoryProcurementPrepUiState(
                    isLoading = false,
                    summary = prep,
                    hasAccess = InventoryPolicy.canViewProcurementPreparation(roles)
                )
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: InventoryRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                InventoryProcurementPrepViewModel(repository, sessionManager) as T
        }
    }
}
