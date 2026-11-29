package com.municipal.msmp.presentation.screens.sysadmin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditLogSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DepartmentConfigItem
import com.municipal.msmp.domain.model.ManagedUserDetail
import com.municipal.msmp.domain.model.ManagedUserSummary
import com.municipal.msmp.domain.model.MsmpAccessControl
import com.municipal.msmp.domain.model.RolePermissionMatrixItem
import com.municipal.msmp.domain.model.SafeBackupExportResult
import com.municipal.msmp.domain.model.SecurityEventSummary
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecurityReviewSummary
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.SystemAdminActionResult
import com.municipal.msmp.domain.model.SystemAdminDashboardSummary
import com.municipal.msmp.domain.model.SystemSettingCategory
import com.municipal.msmp.domain.model.SystemSettingItem
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.SystemAdminRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun <T> SystemAdminActionResult<T>.errorText(): String = when (this) {
    is SystemAdminActionResult.AccessDenied -> message
    is SystemAdminActionResult.ValidationError -> message
    is SystemAdminActionResult.NotFound -> message
    is SystemAdminActionResult.Failure -> message
    is SystemAdminActionResult.Success -> message
}

data class SystemAdminDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val summary: SystemAdminDashboardSummary? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class SystemAdminDashboardViewModel(
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SystemAdminDashboardUiState())
    val uiState: StateFlow<SystemAdminDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val allowed = MsmpAccessControl.canViewSystemAdminDashboard(user)
                if (!allowed || user == null) {
                    flowOf(
                        SystemAdminDashboardUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user,
                            summary = null
                        )
                    )
                } else {
                    repository.observeDashboardSummary(user).combine(flowOf(user)) { summary, actor ->
                        SystemAdminDashboardUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = actor,
                            summary = summary
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SystemAdminDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class UserManagementUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val searchQuery: String = "",
    val statusFilter: AccountStatus? = null,
    val roleFilter: UserRoleType? = null,
    val allUsers: List<ManagedUserSummary> = emptyList(),
    val filteredUsers: List<ManagedUserSummary> = emptyList(),
    val actionMessage: String? = null,
    val actionIsError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class UserManagementViewModel(
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val searchFlow = MutableStateFlow("")
    private val statusFilterFlow = MutableStateFlow<AccountStatus?>(null)
    private val roleFilterFlow = MutableStateFlow<UserRoleType?>(null)
    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    private val _uiState = MutableStateFlow(UserManagementUiState())
    val uiState: StateFlow<UserManagementUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val allowed = MsmpAccessControl.canManageUsers(user)
                if (!allowed || user == null) {
                    flowOf(
                        UserManagementUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        repository.observeManagedUsers(user),
                        searchFlow,
                        statusFilterFlow,
                        roleFilterFlow,
                        feedbackFlow
                    ) { users, query, statusFilter, roleFilter, feedback ->
                        val q = query.trim().lowercase()
                        val filtered = users.filter { item ->
                            val matchesQuery = q.isEmpty() ||
                                item.fullName.lowercase().contains(q) ||
                                item.email.lowercase().contains(q) ||
                                item.phoneNumber.lowercase().contains(q)
                            val matchesStatus = statusFilter == null || item.accountStatus == statusFilter
                            val matchesRole = roleFilter == null || item.roles.contains(roleFilter)
                            matchesQuery && matchesStatus && matchesRole
                        }
                        UserManagementUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            searchQuery = query,
                            statusFilter = statusFilter,
                            roleFilter = roleFilter,
                            allUsers = users,
                            filteredUsers = filtered,
                            actionMessage = feedback.first,
                            actionIsError = feedback.second
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        searchFlow.value = query
    }

    fun selectStatusFilter(status: AccountStatus?) {
        statusFilterFlow.value = status
    }

    fun selectRoleFilter(role: UserRoleType?) {
        roleFilterFlow.value = role
    }

    fun clearMessage() {
        feedbackFlow.value = null to false
    }

    companion object {
        fun provideFactory(
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                UserManagementViewModel(repository, sessionManager) as T
        }
    }
}

data class UserSecurityDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val detail: ManagedUserDetail? = null,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionIsError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class UserSecurityDetailViewModel(
    private val targetUserId: Long,
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val submittingFlow = MutableStateFlow(false)
    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    private val _uiState = MutableStateFlow(UserSecurityDetailUiState())
    val uiState: StateFlow<UserSecurityDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val allowed = MsmpAccessControl.canManageUsers(user)
                if (!allowed || user == null) {
                    flowOf(
                        UserSecurityDetailUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        repository.observeManagedUserDetail(user, targetUserId),
                        submittingFlow,
                        feedbackFlow
                    ) { detail, isSubmitting, feedback ->
                        UserSecurityDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            detail = detail,
                            isSubmitting = isSubmitting,
                            actionMessage = feedback.first,
                            actionIsError = feedback.second
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateAccountStatus(newStatus: AccountStatus, reason: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            submittingFlow.value = true
            when (val res = repository.updateUserAccountStatus(actor, targetUserId, newStatus, reason)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
            submittingFlow.value = false
        }
    }

    fun initiateSecurePasswordReset(temporaryDemoPassword: String, reason: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            submittingFlow.value = true
            when (
                val res = repository.initiateSecurePasswordReset(
                    actor = actor,
                    targetUserId = targetUserId,
                    reason = reason,
                    temporaryDemoPassword = temporaryDemoPassword
                )
            ) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
            submittingFlow.value = false
        }
    }

    fun assignRole(role: UserRoleType, setAsPrimary: Boolean, reason: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            submittingFlow.value = true
            when (val res = repository.assignRoleToUser(actor, targetUserId, role, setAsPrimary, reason)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
            submittingFlow.value = false
        }
    }

    fun revokeRole(role: UserRoleType, reason: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            submittingFlow.value = true
            when (val res = repository.revokeRoleFromUser(actor, targetUserId, role, reason)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
            submittingFlow.value = false
        }
    }

    fun clearMessage() {
        feedbackFlow.value = null to false
    }

    companion object {
        fun provideFactory(
            targetUserId: Long,
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                UserSecurityDetailViewModel(targetUserId, repository, sessionManager) as T
        }
    }
}

enum class AuditAndSecurityTab(val label: String) {
    AUDIT_LOGS("Audit Trail"),
    SECURITY_EVENTS("Security Events"),
    RBAC_MATRIX("Role Permissions")
}

data class AuditAndSecurityLogUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canEditRbac: Boolean = false,
    val canReviewEvents: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val selectedTab: AuditAndSecurityTab = AuditAndSecurityTab.AUDIT_LOGS,
    val searchQuery: String = "",
    val selectedModuleFilter: String = "ALL",
    val selectedSeverityFilter: SecuritySeverity? = null,
    val selectedResolutionFilter: SecurityResolutionStatus? = null,
    val selectedRbacRole: UserRoleType = UserRoleType.SYSTEM_ADMINISTRATOR,
    val availableModules: List<String> = emptyList(),
    val filteredAuditLogs: List<AuditLogSummary> = emptyList(),
    val filteredSecurityEvents: List<SecurityEventSummary> = emptyList(),
    val rolePermissionsForSelectedRole: List<RolePermissionMatrixItem> = emptyList(),
    val actionMessage: String? = null,
    val actionIsError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class AuditAndSecurityLogViewModel(
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val tabFlow = MutableStateFlow(AuditAndSecurityTab.AUDIT_LOGS)
    private val searchFlow = MutableStateFlow("")
    private val moduleFilterFlow = MutableStateFlow("ALL")
    private val severityFilterFlow = MutableStateFlow<SecuritySeverity?>(null)
    private val resolutionFilterFlow = MutableStateFlow<SecurityResolutionStatus?>(null)
    private val rbacRoleFlow = MutableStateFlow(UserRoleType.SYSTEM_ADMINISTRATOR)
    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    private val _uiState = MutableStateFlow(AuditAndSecurityLogUiState())
    val uiState: StateFlow<AuditAndSecurityLogUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val allowed = MsmpAccessControl.canViewAuditAndSecurityLogs(user)
                if (!allowed || user == null) {
                    flowOf(
                        AuditAndSecurityLogUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        combine(
                            repository.observeAuditLogs(user),
                            repository.observeSecurityEvents(user),
                            repository.observeRolePermissions(user)
                        ) { audits, events, matrix -> Triple(audits, events, matrix) },
                        combine(
                            tabFlow,
                            searchFlow,
                            moduleFilterFlow,
                            severityFilterFlow,
                            resolutionFilterFlow
                        ) { tab, query, moduleFilter, severityFilter, resolutionFilter ->
                            FilterTuple(tab, query, moduleFilter, severityFilter, resolutionFilter)
                        },
                        rbacRoleFlow,
                        feedbackFlow
                    ) { data, filters, selectedRole, feedback ->
                        val (audits, events, matrix) = data
                        val q = filters.searchQuery.trim().lowercase()
                        val modules = (audits.map { it.moduleCode } + events.map { it.moduleCode })
                            .distinct()
                            .sorted()
                        val filteredAudits = audits.filter { item ->
                            val matchesModule = filters.moduleFilter == "ALL" ||
                                item.moduleCode == filters.moduleFilter
                            val matchesQuery = q.isEmpty() ||
                                item.actorName.lowercase().contains(q) ||
                                item.actorEmail.lowercase().contains(q) ||
                                item.recordReference.lowercase().contains(q) ||
                                item.summary.lowercase().contains(q) ||
                                item.actionLabel.lowercase().contains(q)
                            matchesModule && matchesQuery
                        }
                        val filteredEvents = events.filter { item ->
                            val matchesModule = filters.moduleFilter == "ALL" ||
                                item.moduleCode == filters.moduleFilter
                            val matchesSeverity = filters.severityFilter == null ||
                                item.severity == filters.severityFilter
                            val matchesResolution = filters.resolutionFilter == null ||
                                item.resolutionStatus == filters.resolutionFilter
                            val matchesQuery = q.isEmpty() ||
                                item.actorIdentifier.lowercase().contains(q) ||
                                item.recordReference.lowercase().contains(q) ||
                                item.description.lowercase().contains(q) ||
                                item.eventLabel.lowercase().contains(q)
                            matchesModule && matchesSeverity && matchesResolution && matchesQuery
                        }
                        AuditAndSecurityLogUiState(
                            isLoading = false,
                            hasAccess = true,
                            canEditRbac = MsmpAccessControl.canManageRoles(user),
                            canReviewEvents = MsmpAccessControl.canReviewSecurityEvents(user),
                            actor = user,
                            selectedTab = filters.tab,
                            searchQuery = filters.searchQuery,
                            selectedModuleFilter = filters.moduleFilter,
                            selectedSeverityFilter = filters.severityFilter,
                            selectedResolutionFilter = filters.resolutionFilter,
                            selectedRbacRole = selectedRole,
                            availableModules = modules,
                            filteredAuditLogs = filteredAudits,
                            filteredSecurityEvents = filteredEvents,
                            rolePermissionsForSelectedRole = matrix.filter { it.role == selectedRole },
                            actionMessage = feedback.first,
                            actionIsError = feedback.second
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun selectTab(tab: AuditAndSecurityTab) {
        tabFlow.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchFlow.value = query
    }

    fun selectModuleFilter(moduleCode: String) {
        moduleFilterFlow.value = moduleCode
    }

    fun selectSeverityFilter(severity: SecuritySeverity?) {
        severityFilterFlow.value = severity
    }

    fun selectResolutionFilter(status: SecurityResolutionStatus?) {
        resolutionFilterFlow.value = status
    }

    fun selectRbacRole(role: UserRoleType) {
        rbacRoleFlow.value = role
    }

    fun reviewSecurityEvent(
        securityEventId: Long,
        newStatus: SecurityResolutionStatus,
        notes: String
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            when (val res = repository.reviewSecurityEvent(actor, securityEventId, newStatus, notes)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
        }
    }

    fun updateRolePermission(
        role: UserRoleType,
        permissionCode: String,
        isGranted: Boolean
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            when (val res = repository.updateRolePermission(actor, role, permissionCode, isGranted)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
        }
    }

    fun verifyAuditImmutability(auditLogId: Long) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            val res = repository.rejectAuditMutationAttempt(
                actor = actor,
                auditLogId = auditLogId,
                attemptedAction = "UI_EDIT_VERIFICATION"
            )
            feedbackFlow.value = res.errorText() to true
        }
    }

    fun clearMessage() {
        feedbackFlow.value = null to false
    }

    private data class FilterTuple(
        val tab: AuditAndSecurityTab,
        val searchQuery: String,
        val moduleFilter: String,
        val severityFilter: SecuritySeverity?,
        val resolutionFilter: SecurityResolutionStatus?
    )

    companion object {
        fun provideFactory(
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AuditAndSecurityLogViewModel(repository, sessionManager) as T
        }
    }
}

data class SystemConfigurationUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val selectedCategory: SystemSettingCategory? = null,
    val showDepartmentsTab: Boolean = false,
    val settings: List<SystemSettingItem> = emptyList(),
    val departments: List<DepartmentConfigItem> = emptyList(),
    val actionMessage: String? = null,
    val actionIsError: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SystemConfigurationViewModel(
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val categoryFlow = MutableStateFlow<SystemSettingCategory?>(null)
    private val showDeptsFlow = MutableStateFlow(false)
    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    private val _uiState = MutableStateFlow(SystemConfigurationUiState())
    val uiState: StateFlow<SystemConfigurationUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.flatMapLatest { user ->
                val allowed = MsmpAccessControl.canManageSystemConfiguration(user)
                if (!allowed || user == null) {
                    flowOf(
                        SystemConfigurationUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    combine(
                        repository.observeSystemSettings(user),
                        repository.observeDepartmentsForConfig(user),
                        categoryFlow,
                        showDeptsFlow,
                        feedbackFlow
                    ) { settings, departments, selectedCategory, showDepts, feedback ->
                        val visibleSettings = if (selectedCategory == null) {
                            settings
                        } else {
                            settings.filter { it.category == selectedCategory }
                        }
                        SystemConfigurationUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = user,
                            selectedCategory = selectedCategory,
                            showDepartmentsTab = showDepts,
                            settings = visibleSettings,
                            departments = departments,
                            actionMessage = feedback.first,
                            actionIsError = feedback.second
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun selectSettingsCategory(category: SystemSettingCategory?) {
        showDeptsFlow.value = false
        categoryFlow.value = category
    }

    fun openDepartmentsSection() {
        showDeptsFlow.value = true
    }

    fun updateSetting(settingKey: String, newValue: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            when (val res = repository.updateSystemSetting(actor, settingKey, newValue)) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
        }
    }

    fun saveDepartment(
        departmentId: Long?,
        departmentCode: String,
        name: String,
        description: String,
        officeLocation: String,
        contactEmail: String,
        isActive: Boolean
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            when (
                val res = repository.saveDepartmentConfig(
                    actor = actor,
                    departmentId = departmentId,
                    departmentCode = departmentCode,
                    name = name,
                    description = description,
                    officeLocation = officeLocation,
                    contactEmail = contactEmail,
                    isActive = isActive
                )
            ) {
                is SystemAdminActionResult.Success -> feedbackFlow.value = res.message to false
                else -> feedbackFlow.value = res.errorText() to true
            }
        }
    }

    fun clearMessage() {
        feedbackFlow.value = null to false
    }

    companion object {
        fun provideFactory(
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SystemConfigurationViewModel(repository, sessionManager) as T
        }
    }
}

data class SecurityReviewAndBackupUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canExportBackup: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val securityReview: SecurityReviewSummary? = null,
    val backupExport: SafeBackupExportResult? = null,
    val isGeneratingBackup: Boolean = false,
    val actionMessage: String? = null,
    val actionIsError: Boolean = false
)

class SecurityReviewAndBackupViewModel(
    private val repository: SystemAdminRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityReviewAndBackupUiState())
    val uiState: StateFlow<SecurityReviewAndBackupUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                val allowed = MsmpAccessControl.canReviewSecurityEvents(user)
                if (!allowed || user == null) {
                    _uiState.value = SecurityReviewAndBackupUiState(
                        isLoading = false,
                        hasAccess = false,
                        canExportBackup = false,
                        actor = user
                    )
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            hasAccess = true,
                            canExportBackup = MsmpAccessControl.canExportSystemBackup(user),
                            actor = user
                        )
                    }
                    loadSecurityReview(user)
                }
            }
        }
    }

    fun refreshSecurityReview() {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            loadSecurityReview(actor)
        }
    }

    private suspend fun loadSecurityReview(actor: AuthenticatedUser) {
        when (val res = repository.runSecurityReview(actor)) {
            is SystemAdminActionResult.Success -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        securityReview = res.data
                    )
                }
            }
            else -> {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        actionMessage = res.errorText(),
                        actionIsError = true
                    )
                }
            }
        }
    }

    fun generateSanitizedBackup() {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingBackup = true) }
            when (val res = repository.buildSanitizedLocalBackupExport(actor)) {
                is SystemAdminActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingBackup = false,
                            backupExport = res.data,
                            actionMessage = res.message,
                            actionIsError = false
                        )
                    }
                }
                else -> {
                    _uiState.update {
                        it.copy(
                            isGeneratingBackup = false,
                            actionMessage = res.errorText(),
                            actionIsError = true
                        )
                    }
                }
            }
        }
    }

    fun recordSafSaveResult(success: Boolean, detail: String) {
        _uiState.update {
            it.copy(
                actionMessage = detail,
                actionIsError = !success
            )
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(actionMessage = null) }
    }

    companion object {
        fun provideFactory(
            repository: SystemAdminRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                SecurityReviewAndBackupViewModel(repository, sessionManager) as T
        }
    }
}
