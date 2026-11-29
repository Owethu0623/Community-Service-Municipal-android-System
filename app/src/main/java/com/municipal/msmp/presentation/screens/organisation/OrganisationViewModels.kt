package com.municipal.msmp.presentation.screens.organisation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AddEmployeeCertificationInput
import com.municipal.msmp.domain.model.AddEmployeeQualificationInput
import com.municipal.msmp.domain.model.AddEmployeeSkillInput
import com.municipal.msmp.domain.model.AssignReportingRelationshipInput
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeDetailRecord
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.EmployeeTransferRecord
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.JobTitleRecord
import com.municipal.msmp.domain.model.LinkableUserAccountSummary
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.OrganisationActionResult
import com.municipal.msmp.domain.model.OrganisationHierarchyNode
import com.municipal.msmp.domain.model.OrganisationOverviewSummary
import com.municipal.msmp.domain.model.RecordTransferOrPromotionInput
import com.municipal.msmp.domain.model.ReportingRelationshipType
import com.municipal.msmp.domain.model.UpsertDepartmentInput
import com.municipal.msmp.domain.model.UpsertEmployeeInput
import com.municipal.msmp.domain.model.UpsertJobTitleInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.EmployeeDepartmentRepository
import com.municipal.msmp.domain.repository.MaintenanceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private val DEPARTMENT_ADMIN_ROLES = setOf(
    UserRoleType.ADMINISTRATOR,
    UserRoleType.SYSTEM_ADMINISTRATOR
)

private val EMPLOYEE_ADMIN_ROLES = setOf(
    UserRoleType.HR_OFFICER,
    UserRoleType.ADMINISTRATOR,
    UserRoleType.SYSTEM_ADMINISTRATOR
)

private val HR_RECORD_VIEW_ROLES = setOf(
    UserRoleType.HR_OFFICER,
    UserRoleType.ADMINISTRATOR,
    UserRoleType.SYSTEM_ADMINISTRATOR,
    UserRoleType.DEPARTMENT_MANAGER,
    UserRoleType.AUDITOR
)

private val DEPARTMENT_DASHBOARD_ROLES = setOf(
    UserRoleType.DEPARTMENT_MANAGER,
    UserRoleType.ADMINISTRATOR,
    UserRoleType.SYSTEM_ADMINISTRATOR,
    UserRoleType.HR_OFFICER,
    UserRoleType.AUDITOR
)

private fun AuthenticatedUser?.isActiveSession(): Boolean =
    this != null && accountStatus == AccountStatus.ACTIVE

private fun AuthenticatedUser?.canManageDepartments(): Boolean {
    if (!isActiveSession()) return false
    return DEPARTMENT_ADMIN_ROLES.any { this!!.hasRole(it) }
}

private fun AuthenticatedUser?.canManageEmployees(): Boolean {
    if (!isActiveSession()) return false
    return EMPLOYEE_ADMIN_ROLES.any { this!!.hasRole(it) }
}

private fun AuthenticatedUser?.canViewOrgStructure(): Boolean {
    if (!isActiveSession()) return false
    return this!!.roles.any { it.isEmployeeRole } || primaryRole.isEmployeeRole
}

private fun AuthenticatedUser?.canViewHrDirectory(): Boolean {
    if (!isActiveSession()) return false
    return HR_RECORD_VIEW_ROLES.any { this!!.hasRole(it) }
}

private fun AuthenticatedUser?.canViewDepartmentDashboard(): Boolean {
    if (!isActiveSession()) return false
    return DEPARTMENT_DASHBOARD_ROLES.any { this!!.hasRole(it) }
}

enum class DepartmentActiveFilter(val label: String) {
    ALL("All Units"),
    ACTIVE("Active Only"),
    INACTIVE("Inactive Only")
}

enum class AccountLinkFilter(val label: String) {
    ALL("All Profiles"),
    LINKED_ONLY("Linked Accounts"),
    UNLINKED_ONLY("Unlinked HR Profiles")
}

data class DepartmentDirectoryUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = true,
    val canManageDepartments: Boolean = false,
    val departments: List<DepartmentDirectoryItem> = emptyList(),
    val employees: List<EmployeeSummaryRecord> = emptyList(),
    val searchQuery: String = "",
    val activeFilter: DepartmentActiveFilter = DepartmentActiveFilter.ALL,
    val isSubmitting: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredDepartments: List<DepartmentDirectoryItem>
        get() {
            val q = searchQuery.trim().lowercase()
            return departments.filter { dept ->
                val matchesStatus = when (activeFilter) {
                    DepartmentActiveFilter.ALL -> true
                    DepartmentActiveFilter.ACTIVE -> dept.isActive
                    DepartmentActiveFilter.INACTIVE -> !dept.isActive
                }
                val matchesQuery = q.isEmpty() ||
                    dept.name.lowercase().contains(q) ||
                    dept.departmentCode.lowercase().contains(q) ||
                    dept.description.lowercase().contains(q) ||
                    (dept.headEmployeeName?.lowercase()?.contains(q) == true) ||
                    dept.officeLocation.lowercase().contains(q)
                matchesStatus && matchesQuery
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class DepartmentDirectoryViewModel(
    private val repository: EmployeeDepartmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val activeFilter = MutableStateFlow(DepartmentActiveFilter.ALL)
    private val isSubmitting = MutableStateFlow(false)
    private val bannerMessage = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val dataFlow = sessionManager.currentUser.flatMapLatest { user ->
        combine(
            repository.observeDepartmentsForActor(user),
            repository.observeEmployeesForActor(user),
            flowOf(user)
        ) { departments, employees, actor ->
            Triple(departments, employees, actor)
        }
    }

    private val controlFlow = combine(
        searchQuery,
        activeFilter,
        isSubmitting,
        bannerMessage,
        errorMessage
    ) { query, filter, submitting, banner, err ->
        DepartmentControlState(query, filter, submitting, banner, err)
    }

    val uiState: StateFlow<DepartmentDirectoryUiState> = combine(
        dataFlow,
        controlFlow
    ) { (departments, employees, user), controls ->
        DepartmentDirectoryUiState(
            isLoading = false,
            hasAccess = user.canViewOrgStructure(),
            canManageDepartments = user.canManageDepartments(),
            departments = departments,
            employees = employees,
            searchQuery = controls.query,
            activeFilter = controls.filter,
            isSubmitting = controls.submitting,
            bannerMessage = controls.banner,
            errorMessage = controls.error
        )
    }.catch { err ->
        emit(
            DepartmentDirectoryUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load municipal departments."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DepartmentDirectoryUiState(isLoading = true)
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun updateActiveFilter(filter: DepartmentActiveFilter) {
        activeFilter.value = filter
    }

    fun clearMessages() {
        bannerMessage.value = null
        errorMessage.value = null
    }

    fun saveDepartment(input: UpsertDepartmentInput) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            isSubmitting.value = true
            clearMessages()
            when (val result = repository.createOrUpdateDepartment(actorId, input)) {
                is OrganisationActionResult.Success -> bannerMessage.value = result.message
                is OrganisationActionResult.Failure -> errorMessage.value = result.message
            }
            isSubmitting.value = false
        }
    }

    fun toggleDepartmentActive(departmentId: Long, targetActive: Boolean) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            isSubmitting.value = true
            clearMessages()
            when (val result = repository.setDepartmentActiveStatus(actorId, departmentId, targetActive)) {
                is OrganisationActionResult.Success -> bannerMessage.value = result.message
                is OrganisationActionResult.Failure -> errorMessage.value = result.message
            }
            isSubmitting.value = false
        }
    }

    private data class DepartmentControlState(
        val query: String,
        val filter: DepartmentActiveFilter,
        val submitting: Boolean,
        val banner: String?,
        val error: String?
    )

    companion object {
        fun provideFactory(
            repository: EmployeeDepartmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DepartmentDirectoryViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class EmployeeDirectoryUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = true,
    val canManageEmployees: Boolean = false,
    val employees: List<EmployeeSummaryRecord> = emptyList(),
    val departments: List<DepartmentDirectoryItem> = emptyList(),
    val jobTitles: List<JobTitleRecord> = emptyList(),
    val linkableAccounts: List<LinkableUserAccountSummary> = emptyList(),
    val searchQuery: String = "",
    val selectedDepartmentId: Long? = null,
    val selectedStatus: EmployeeEmploymentStatus? = null,
    val selectedEmploymentType: EmploymentType? = null,
    val linkFilter: AccountLinkFilter = AccountLinkFilter.ALL,
    val isSubmitting: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredEmployees: List<EmployeeSummaryRecord>
        get() {
            val q = searchQuery.trim().lowercase()
            return employees.filter { emp ->
                val matchesDept = selectedDepartmentId == null || emp.departmentId == selectedDepartmentId
                val matchesStatus = selectedStatus == null || emp.employmentStatus == selectedStatus
                val matchesType = selectedEmploymentType == null || emp.employmentType == selectedEmploymentType
                val matchesLink = when (linkFilter) {
                    AccountLinkFilter.ALL -> true
                    AccountLinkFilter.LINKED_ONLY -> emp.userId != null
                    AccountLinkFilter.UNLINKED_ONLY -> emp.userId == null
                }
                val matchesQuery = q.isEmpty() ||
                    emp.employeeNumber.lowercase().contains(q) ||
                    emp.fullName.lowercase().contains(q) ||
                    emp.jobTitle.lowercase().contains(q) ||
                    (emp.departmentName?.lowercase()?.contains(q) == true) ||
                    emp.workLocation.lowercase().contains(q) ||
                    emp.skills.any { it.skillName.lowercase().contains(q) }
                matchesDept && matchesStatus && matchesType && matchesLink && matchesQuery
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class EmployeeDirectoryViewModel(
    private val repository: EmployeeDepartmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedDepartmentId = MutableStateFlow<Long?>(null)
    private val selectedStatus = MutableStateFlow<EmployeeEmploymentStatus?>(null)
    private val selectedEmploymentType = MutableStateFlow<EmploymentType?>(null)
    private val linkFilter = MutableStateFlow(AccountLinkFilter.ALL)
    private val isSubmitting = MutableStateFlow(false)
    private val bannerMessage = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val catalogFlow = sessionManager.currentUser.flatMapLatest { user ->
        combine(
            repository.observeEmployeesForActor(user),
            repository.observeDepartmentsForActor(user),
            repository.observeJobTitlesForActor(user),
            repository.observeLinkableUserAccountsForActor(user),
            flowOf(user)
        ) { employees, departments, jobTitles, linkables, actor ->
            CatalogSnapshot(employees, departments, jobTitles, linkables, actor)
        }
    }

    private val filterFlow = combine(
        searchQuery,
        selectedDepartmentId,
        selectedStatus,
        selectedEmploymentType,
        linkFilter
    ) { query, deptId, status, empType, link ->
        FilterSnapshot(query, deptId, status, empType, link)
    }

    private val feedbackFlow = combine(
        isSubmitting,
        bannerMessage,
        errorMessage
    ) { submitting, banner, error ->
        Triple(submitting, banner, error)
    }

    val uiState: StateFlow<EmployeeDirectoryUiState> = combine(
        catalogFlow,
        filterFlow,
        feedbackFlow
    ) { catalog, filters, (submitting, banner, error) ->
        EmployeeDirectoryUiState(
            isLoading = false,
            hasAccess = catalog.user.canViewHrDirectory(),
            canManageEmployees = catalog.user.canManageEmployees(),
            employees = catalog.employees,
            departments = catalog.departments,
            jobTitles = catalog.jobTitles,
            linkableAccounts = catalog.linkables,
            searchQuery = filters.query,
            selectedDepartmentId = filters.deptId,
            selectedStatus = filters.status,
            selectedEmploymentType = filters.empType,
            linkFilter = filters.link,
            isSubmitting = submitting,
            bannerMessage = banner,
            errorMessage = error
        )
    }.catch { err ->
        emit(
            EmployeeDirectoryUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load municipal employee directory."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EmployeeDirectoryUiState(isLoading = true)
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectDepartment(departmentId: Long?) {
        selectedDepartmentId.value = departmentId
    }

    fun selectStatus(status: EmployeeEmploymentStatus?) {
        selectedStatus.value = status
    }

    fun selectEmploymentType(type: EmploymentType?) {
        selectedEmploymentType.value = type
    }

    fun selectLinkFilter(filter: AccountLinkFilter) {
        linkFilter.value = filter
    }

    fun clearMessages() {
        bannerMessage.value = null
        errorMessage.value = null
    }

    fun registerOrUpdateEmployee(input: UpsertEmployeeInput) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            isSubmitting.value = true
            clearMessages()
            when (val result = repository.registerOrUpdateEmployee(actorId, input)) {
                is OrganisationActionResult.Success -> bannerMessage.value = result.message
                is OrganisationActionResult.Failure -> errorMessage.value = result.message
            }
            isSubmitting.value = false
        }
    }

    fun saveJobTitle(input: UpsertJobTitleInput) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            isSubmitting.value = true
            clearMessages()
            when (val result = repository.upsertJobTitle(actorId, input)) {
                is OrganisationActionResult.Success -> bannerMessage.value = result.message
                is OrganisationActionResult.Failure -> errorMessage.value = result.message
            }
            isSubmitting.value = false
        }
    }

    private data class CatalogSnapshot(
        val employees: List<EmployeeSummaryRecord>,
        val departments: List<DepartmentDirectoryItem>,
        val jobTitles: List<JobTitleRecord>,
        val linkables: List<LinkableUserAccountSummary>,
        val user: AuthenticatedUser?
    )

    private data class FilterSnapshot(
        val query: String,
        val deptId: Long?,
        val status: EmployeeEmploymentStatus?,
        val empType: EmploymentType?,
        val link: AccountLinkFilter
    )

    companion object {
        fun provideFactory(
            repository: EmployeeDepartmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EmployeeDirectoryViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class EmployeeDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = true,
    val canManageEmployees: Boolean = false,
    val detail: EmployeeDetailRecord? = null,
    val departments: List<DepartmentDirectoryItem> = emptyList(),
    val allEmployees: List<EmployeeSummaryRecord> = emptyList(),
    val jobTitles: List<JobTitleRecord> = emptyList(),
    val linkableAccounts: List<LinkableUserAccountSummary> = emptyList(),
    val maintenanceCategories: List<MaintenanceCategory> = emptyList(),
    val isSubmitting: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class EmployeeDetailViewModel(
    private val employeeProfileId: Long,
    private val repository: EmployeeDepartmentRepository,
    maintenanceRepository: MaintenanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val isSubmitting = MutableStateFlow(false)
    private val bannerMessage = MutableStateFlow<String?>(null)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val referenceFlow = sessionManager.currentUser.flatMapLatest { user ->
        combine(
            repository.observeEmployeeDetailForActor(user, employeeProfileId),
            repository.observeDepartmentsForActor(user),
            repository.observeEmployeesForActor(user),
            repository.observeJobTitlesForActor(user),
            repository.observeLinkableUserAccountsForActor(user),
            flowOf(user)
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            DetailRefs(
                detail = values[0] as EmployeeDetailRecord?,
                departments = values[1] as List<DepartmentDirectoryItem>,
                employees = values[2] as List<EmployeeSummaryRecord>,
                jobTitles = values[3] as List<JobTitleRecord>,
                linkables = values[4] as List<LinkableUserAccountSummary>,
                user = values[5] as AuthenticatedUser?
            )
        }
    }

    val uiState: StateFlow<EmployeeDetailUiState> = combine(
        referenceFlow,
        maintenanceRepository.observeActiveCategories(),
        isSubmitting,
        combine(bannerMessage, errorMessage) { banner, err -> banner to err }
    ) { refs, categories, submitting, (banner, err) ->
        val user = refs.user
        val hasAccess = user.isActiveSession() &&
            (user.canViewHrDirectory() || refs.detail?.summary?.userId == user?.userId)
        EmployeeDetailUiState(
            isLoading = false,
            hasAccess = hasAccess,
            canManageEmployees = user.canManageEmployees(),
            detail = refs.detail,
            departments = refs.departments,
            allEmployees = refs.employees,
            jobTitles = refs.jobTitles,
            linkableAccounts = refs.linkables,
            maintenanceCategories = categories,
            isSubmitting = submitting,
            bannerMessage = banner,
            errorMessage = err
        )
    }.catch { err ->
        emit(
            EmployeeDetailUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load employee profile."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = EmployeeDetailUiState(isLoading = true)
    )

    fun clearMessages() {
        bannerMessage.value = null
        errorMessage.value = null
    }

    fun updateEmployeeProfile(input: UpsertEmployeeInput) {
        executeAction { actorId -> repository.registerOrUpdateEmployee(actorId, input) }
    }

    fun updateEmployeeStatus(
        newStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        reason: String
    ) {
        executeAction { actorId ->
            repository.updateEmployeeStatus(
                actorUserId = actorId,
                employeeProfileId = employeeProfileId,
                newStatus = newStatus,
                isFieldAvailable = isFieldAvailable,
                reason = reason
            )
        }
    }

    fun recordTransferOrPromotion(input: RecordTransferOrPromotionInput) {
        executeAction { actorId -> repository.recordTransferOrPromotion(actorId, input) }
    }

    fun assignSupervisor(
        supervisorEmployeeProfileId: Long,
        relationshipType: ReportingRelationshipType,
        effectiveDateEpochDay: Long,
        notes: String?
    ) {
        val currentDeptId = uiState.value.detail?.summary?.departmentId
        executeAction { actorId ->
            repository.assignSupervisor(
                actorUserId = actorId,
                input = AssignReportingRelationshipInput(
                    employeeProfileId = employeeProfileId,
                    supervisorEmployeeProfileId = supervisorEmployeeProfileId,
                    departmentId = currentDeptId,
                    relationshipType = relationshipType,
                    effectiveDateEpochDay = effectiveDateEpochDay,
                    notes = notes
                )
            )
        }
    }

    fun linkUserAccount(targetUserId: Long?) {
        executeAction { actorId ->
            repository.linkEmployeeToUserAccount(
                actorUserId = actorId,
                employeeProfileId = employeeProfileId,
                targetUserId = targetUserId
            )
        }
    }

    fun addSkill(input: AddEmployeeSkillInput) {
        executeAction { actorId -> repository.addEmployeeSkill(actorId, input) }
    }

    fun removeSkill(employeeSkillId: Long) {
        executeAction { actorId -> repository.removeEmployeeSkill(actorId, employeeSkillId) }
    }

    fun addQualification(input: AddEmployeeQualificationInput) {
        executeAction { actorId -> repository.addEmployeeQualification(actorId, input) }
    }

    fun removeQualification(qualificationId: Long) {
        executeAction { actorId -> repository.removeEmployeeQualification(actorId, qualificationId) }
    }

    fun addCertification(input: AddEmployeeCertificationInput) {
        executeAction { actorId -> repository.addEmployeeCertification(actorId, input) }
    }

    fun removeCertification(certificationId: Long) {
        executeAction { actorId -> repository.removeEmployeeCertification(actorId, certificationId) }
    }

    private fun executeAction(block: suspend (Long) -> OrganisationActionResult) {
        val actorId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            isSubmitting.value = true
            clearMessages()
            when (val result = block(actorId)) {
                is OrganisationActionResult.Success -> bannerMessage.value = result.message
                is OrganisationActionResult.Failure -> errorMessage.value = result.message
            }
            isSubmitting.value = false
        }
    }

    private data class DetailRefs(
        val detail: EmployeeDetailRecord?,
        val departments: List<DepartmentDirectoryItem>,
        val employees: List<EmployeeSummaryRecord>,
        val jobTitles: List<JobTitleRecord>,
        val linkables: List<LinkableUserAccountSummary>,
        val user: AuthenticatedUser?
    )

    companion object {
        fun provideFactory(
            employeeProfileId: Long,
            repository: EmployeeDepartmentRepository,
            maintenanceRepository: MaintenanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EmployeeDetailViewModel(
                    employeeProfileId = employeeProfileId,
                    repository = repository,
                    maintenanceRepository = maintenanceRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class OrganisationHierarchyUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = true,
    val canViewHrTransfers: Boolean = false,
    val overview: OrganisationOverviewSummary = OrganisationOverviewSummary(),
    val nodes: List<OrganisationHierarchyNode> = emptyList(),
    val transfers: List<EmployeeTransferRecord> = emptyList(),
    val searchQuery: String = "",
    val showTransfersFeed: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredNodes: List<OrganisationHierarchyNode>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return nodes
            return nodes.filter { node ->
                node.department.name.lowercase().contains(q) ||
                    node.department.departmentCode.lowercase().contains(q) ||
                    (node.manager?.fullName?.lowercase()?.contains(q) == true) ||
                    node.members.any {
                        it.fullName.lowercase().contains(q) ||
                            it.employeeNumber.lowercase().contains(q) ||
                            it.jobTitle.lowercase().contains(q)
                    }
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class OrganisationHierarchyViewModel(
    repository: EmployeeDepartmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val showTransfersFeed = MutableStateFlow(false)

    private val hierarchyDataFlow = sessionManager.currentUser.flatMapLatest { user ->
        combine(
            repository.observeOverviewSummaryForActor(user),
            repository.observeOrganisationHierarchyForActor(user),
            repository.observeTransfersForActor(user),
            flowOf(user)
        ) { overview, nodes, transfers, actor ->
            HierarchySnapshot(overview, nodes, transfers, actor)
        }
    }

    val uiState: StateFlow<OrganisationHierarchyUiState> = combine(
        hierarchyDataFlow,
        searchQuery,
        showTransfersFeed
    ) { snapshot, query, showTransfers ->
        val canViewHr = snapshot.user.canViewHrDirectory()
        OrganisationHierarchyUiState(
            isLoading = false,
            hasAccess = snapshot.user.canViewOrgStructure(),
            canViewHrTransfers = canViewHr,
            overview = snapshot.overview,
            nodes = snapshot.nodes,
            transfers = snapshot.transfers,
            searchQuery = query,
            showTransfersFeed = canViewHr && showTransfers
        )
    }.catch { err ->
        emit(
            OrganisationHierarchyUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load organisational structure."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = OrganisationHierarchyUiState(isLoading = true)
    )

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun setShowTransfersFeed(show: Boolean) {
        showTransfersFeed.value = show
    }

    private data class HierarchySnapshot(
        val overview: OrganisationOverviewSummary,
        val nodes: List<OrganisationHierarchyNode>,
        val transfers: List<EmployeeTransferRecord>,
        val user: AuthenticatedUser?
    )

    companion object {
        fun provideFactory(
            repository: EmployeeDepartmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return OrganisationHierarchyViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class DepartmentManagerDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = true,
    val canViewHrTransfers: Boolean = false,
    val managerName: String = "Department Manager",
    val canManageEmployees: Boolean = false,
    val canManageDepartments: Boolean = false,
    val overview: OrganisationOverviewSummary = OrganisationOverviewSummary(),
    val departments: List<DepartmentDirectoryItem> = emptyList(),
    val hierarchyNodes: List<OrganisationHierarchyNode> = emptyList(),
    val recentTransfers: List<EmployeeTransferRecord> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class DepartmentManagerDashboardViewModel(
    repository: EmployeeDepartmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    val uiState: StateFlow<DepartmentManagerDashboardUiState> = sessionManager.currentUser
        .flatMapLatest { user ->
            combine(
                flowOf(user),
                repository.observeOverviewSummaryForActor(user),
                repository.observeDepartmentsForActor(user),
                repository.observeOrganisationHierarchyForActor(user),
                repository.observeTransfersForActor(user)
            ) { actor, overview, departments, hierarchy, transfers ->
                DepartmentManagerDashboardUiState(
                    isLoading = false,
                    hasAccess = actor.canViewDepartmentDashboard(),
                    canViewHrTransfers = actor.canViewHrDirectory(),
                    managerName = actor?.fullName ?: "Department Manager",
                    canManageEmployees = actor.canManageEmployees(),
                    canManageDepartments = actor.canManageDepartments(),
                    overview = overview,
                    departments = departments.filter { it.isActive },
                    hierarchyNodes = hierarchy.filter { it.department.isActive },
                    recentTransfers = transfers.take(5)
                )
            }
        }.catch { err ->
            emit(
                DepartmentManagerDashboardUiState(
                    isLoading = false,
                    hasAccess = false,
                    errorMessage = err.message ?: "Unable to load departmental dashboard."
                )
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DepartmentManagerDashboardUiState(isLoading = true)
        )

    companion object {
        fun provideFactory(
            repository: EmployeeDepartmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DepartmentManagerDashboardViewModel(repository, sessionManager) as T
            }
        }
    }
}
