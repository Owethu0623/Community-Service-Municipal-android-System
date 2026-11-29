package com.municipal.msmp.presentation.screens.workforce

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.AvailabilityType
import com.municipal.msmp.domain.model.EmployeeAttendanceRecord
import com.municipal.msmp.domain.model.FieldTaskCategory
import com.municipal.msmp.domain.model.FieldTaskDetailRecord
import com.municipal.msmp.domain.model.FieldTaskEvidenceType
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.FieldTaskStatus
import com.municipal.msmp.domain.model.FieldTaskSummary
import com.municipal.msmp.domain.model.IntegratedMaintenanceJobItem
import com.municipal.msmp.domain.model.ShiftCrewRole
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.model.WorkShiftSummary
import com.municipal.msmp.domain.model.WorkforceAvailabilityRecord
import com.municipal.msmp.domain.model.WorkforceDashboardSummary
import com.municipal.msmp.domain.model.WorkforceDepartmentOption
import com.municipal.msmp.domain.model.WorkforceEmployeeOption
import com.municipal.msmp.domain.model.WorkforceSchedulingPolicy
import com.municipal.msmp.domain.repository.WorkforceMutationResult
import com.municipal.msmp.domain.repository.WorkforceSchedulingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class WorkforceDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val canManageShifts: Boolean = false,
    val canSuperviseFieldWork: Boolean = false,
    val summary: WorkforceDashboardSummary = WorkforceDashboardSummary(
        employeesOnDutyCount = 0,
        scheduledShiftsTodayCount = 0,
        activeShiftsCount = 0,
        unassignedFieldTasksCount = 0,
        unassignedMaintenanceJobsCount = 0,
        activeFieldTasksCount = 0,
        activeMaintenanceJobsCount = 0,
        overdueActivitiesCount = 0,
        awaitingSupervisionCount = 0,
        completedActivitiesCount = 0,
        pendingAbsenceApprovalsCount = 0,
        onDutyEmployees = emptyList(),
        upcomingShifts = emptyList(),
        unassignedWork = emptyList(),
        overdueTasks = emptyList(),
        awaitingVerificationTasks = emptyList(),
        integratedMaintenanceJobs = emptyList()
    )
)

@OptIn(ExperimentalCoroutinesApi::class)
class WorkforceDashboardViewModel(
    private val repository: WorkforceSchedulingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkforceDashboardUiState())
    val uiState: StateFlow<WorkforceDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededFoundation()
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && WorkforceSchedulingPolicy.canAccessWorkforceModule(user.primaryRoleCode)
                if (!hasAccess || user == null) {
                    flowOf(
                        WorkforceDashboardUiState(
                            isLoading = false,
                            hasAccess = false,
                            actor = user
                        )
                    )
                } else {
                    repository.observeDashboardSummary(user.userId, user.primaryRoleCode).combine(
                        flowOf(user)
                    ) { summary, actor ->
                        WorkforceDashboardUiState(
                            isLoading = false,
                            hasAccess = true,
                            actor = actor,
                            canManageShifts = WorkforceSchedulingPolicy.canManageShiftsAndAbsences(actor.primaryRoleCode),
                            canSuperviseFieldWork = WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(actor.primaryRoleCode),
                            summary = summary
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun provideFactory(
            repository: WorkforceSchedulingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                WorkforceDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class ShiftSchedulingUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageShifts: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val shifts: List<WorkShiftSummary> = emptyList(),
    val availability: List<WorkforceAvailabilityRecord> = emptyList(),
    val departments: List<WorkforceDepartmentOption> = emptyList(),
    val employees: List<WorkforceEmployeeOption> = emptyList(),
    val myShiftsOnly: Boolean = false,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val displayedShifts: List<WorkShiftSummary>
        get() = if (!myShiftsOnly || actor == null) {
            shifts
        } else {
            shifts.filter { s ->
                s.supervisorUserId == actor.userId ||
                    s.assignments.any { it.employeeUserId == actor.userId }
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ShiftSchedulingViewModel(
    private val repository: WorkforceSchedulingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _myShiftsOnly = MutableStateFlow(false)
    private val _status = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _lookups = MutableStateFlow<Pair<List<WorkforceDepartmentOption>, List<WorkforceEmployeeOption>>>(
        emptyList<WorkforceDepartmentOption>() to emptyList()
    )
    private val _uiState = MutableStateFlow(ShiftSchedulingUiState())
    val uiState: StateFlow<ShiftSchedulingUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededFoundation()
            _lookups.value = repository.getDepartments() to repository.getWorkforceEmployees()
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && WorkforceSchedulingPolicy.canAccessWorkforceModule(user.primaryRoleCode)
                if (!hasAccess || user == null) {
                    flowOf(ShiftSchedulingUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeAllShifts(),
                        repository.observeAllAvailability(),
                        _lookups,
                        _myShiftsOnly,
                        _status
                    ) { shifts, availability, lookups, myOnly, status ->
                        ShiftSchedulingUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageShifts = WorkforceSchedulingPolicy.canManageShiftsAndAbsences(user.primaryRoleCode),
                            actor = user,
                            shifts = shifts,
                            availability = availability,
                            departments = lookups.first,
                            employees = lookups.second,
                            myShiftsOnly = myOnly,
                            isSubmitting = status.first,
                            feedbackMessage = status.second,
                            errorMessage = status.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun toggleMyShiftsOnly(enabled: Boolean) {
        _myShiftsOnly.value = enabled
    }

    fun clearMessages() {
        _status.value = Triple(false, null, null)
    }

    fun saveShift(
        shiftId: Long?,
        title: String,
        departmentId: Long,
        locationName: String,
        shiftDateEpochDay: Long,
        startMinutesOfDay: Int,
        endMinutesOfDay: Int,
        supervisorUserId: Long?,
        shiftStatus: WorkShiftStatus,
        notes: String
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.createOrUpdateShift(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    shiftId = shiftId,
                    title = title,
                    departmentId = departmentId,
                    locationName = locationName,
                    shiftDateEpochDay = shiftDateEpochDay,
                    startMinutesOfDay = startMinutesOfDay,
                    endMinutesOfDay = endMinutesOfDay,
                    supervisorUserId = supervisorUserId,
                    shiftStatus = shiftStatus,
                    notes = notes
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun assignEmployee(
        shiftId: Long,
        employeeUserId: Long,
        crewRole: ShiftCrewRole,
        notes: String
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.assignEmployeeToShift(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    shiftId = shiftId,
                    employeeUserId = employeeUserId,
                    crewRole = crewRole,
                    notes = notes
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun acknowledgeShiftAssignment(shiftAssignmentId: Long) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (val res = repository.acknowledgeShiftAssignment(actor.userId, shiftAssignmentId)) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun cancelShiftAssignment(shiftAssignmentId: Long) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.cancelShiftAssignment(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    shiftAssignmentId = shiftAssignmentId,
                    reason = "Removed from roster by supervisor"
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: WorkforceSchedulingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ShiftSchedulingViewModel(repository, sessionManager) as T
        }
    }
}

data class AttendanceAndLeaveUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canManageAttendanceAndLeave: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val attendanceRecords: List<EmployeeAttendanceRecord> = emptyList(),
    val availabilityRecords: List<WorkforceAvailabilityRecord> = emptyList(),
    val shifts: List<WorkShiftSummary> = emptyList(),
    val departments: List<WorkforceDepartmentOption> = emptyList(),
    val employees: List<WorkforceEmployeeOption> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class AttendanceAndLeaveViewModel(
    private val repository: WorkforceSchedulingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _status = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _lookups = MutableStateFlow<Pair<List<WorkforceDepartmentOption>, List<WorkforceEmployeeOption>>>(
        emptyList<WorkforceDepartmentOption>() to emptyList()
    )
    private val _uiState = MutableStateFlow(AttendanceAndLeaveUiState())
    val uiState: StateFlow<AttendanceAndLeaveUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededFoundation()
            _lookups.value = repository.getDepartments() to repository.getWorkforceEmployees()
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && WorkforceSchedulingPolicy.canAccessWorkforceModule(user.primaryRoleCode)
                if (!hasAccess || user == null) {
                    flowOf(AttendanceAndLeaveUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeAllAttendance(),
                        repository.observeAllAvailability(),
                        repository.observeAllShifts(),
                        _lookups,
                        _status
                    ) { attendance, availability, shifts, lookups, status ->
                        AttendanceAndLeaveUiState(
                            isLoading = false,
                            hasAccess = true,
                            canManageAttendanceAndLeave = WorkforceSchedulingPolicy.canRecordAttendanceForOthers(user.primaryRoleCode),
                            actor = user,
                            attendanceRecords = attendance,
                            availabilityRecords = availability,
                            shifts = shifts,
                            departments = lookups.first,
                            employees = lookups.second,
                            isSubmitting = status.first,
                            feedbackMessage = status.second,
                            errorMessage = status.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun clearMessages() {
        _status.value = Triple(false, null, null)
    }

    fun performClockInSelf(shiftId: Long?, note: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (val res = repository.clockInSelf(actor.userId, actor.primaryRoleCode, shiftId, note)) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun clockOutSelf(attendanceId: Long, note: String = "") {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (val res = repository.clockOutSelf(actor.userId, actor.primaryRoleCode, attendanceId, note)) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun recordTeamAttendance(
        employeeUserId: Long,
        shiftId: Long?,
        attendanceDateEpochDay: Long,
        status: AttendanceStatus,
        reasonNote: String
    ) {
        val actor = _uiState.value.actor ?: return
        val now = System.currentTimeMillis()
        val clockIn = if (status == AttendanceStatus.CLOCKED_IN ||
            status == AttendanceStatus.PRESENT ||
            status == AttendanceStatus.CLOCKED_OUT ||
            status == AttendanceStatus.LATE
        ) {
            now
        } else {
            null
        }
        val clockOut = if (status == AttendanceStatus.CLOCKED_OUT) now else null
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.recordSupervisorAttendance(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    employeeUserId = employeeUserId,
                    shiftId = shiftId,
                    attendanceDateEpochDay = attendanceDateEpochDay,
                    attendanceStatus = status,
                    clockInEpochMillis = clockIn,
                    clockOutEpochMillis = clockOut,
                    reasonNote = reasonNote
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun submitAbsenceOrAvailability(
        employeeUserId: Long,
        departmentId: Long?,
        startDateEpochDay: Long,
        endDateEpochDay: Long,
        availabilityType: AvailabilityType,
        reason: String,
        autoApproveIfManager: Boolean
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.submitAvailabilityOrAbsence(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    employeeUserId = employeeUserId,
                    departmentId = departmentId,
                    startDateEpochDay = startDateEpochDay,
                    endDateEpochDay = endDateEpochDay,
                    availabilityType = availabilityType,
                    reason = reason,
                    autoApproveIfManager = autoApproveIfManager
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun decideAvailability(availabilityId: Long, decision: AvailabilityApprovalStatus) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.decideAvailabilityRequest(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    availabilityId = availabilityId,
                    decision = decision
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: WorkforceSchedulingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AttendanceAndLeaveViewModel(repository, sessionManager) as T
        }
    }
}

enum class FieldTaskFilterMode(val label: String) {
    ALL("All Tasks"),
    MY_TASKS("My Assigned"),
    UNASSIGNED("Unassigned"),
    ACTIVE("Active"),
    AWAITING_REVIEW("Awaiting Approval"),
    OVERDUE("Overdue"),
    COMPLETED("Completed")
}

data class FieldTasksUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canCreateOrSupervise: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val searchQuery: String = "",
    val filterMode: FieldTaskFilterMode = FieldTaskFilterMode.ALL,
    val tasks: List<FieldTaskSummary> = emptyList(),
    val maintenanceJobs: List<IntegratedMaintenanceJobItem> = emptyList(),
    val departments: List<WorkforceDepartmentOption> = emptyList(),
    val employees: List<WorkforceEmployeeOption> = emptyList(),
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredTasks: List<FieldTaskSummary>
        get() {
            val q = searchQuery.trim()
            val myId = actor?.userId ?: -1L
            return tasks.filter { task ->
                val modeMatch = when (filterMode) {
                    FieldTaskFilterMode.ALL -> true
                    FieldTaskFilterMode.MY_TASKS -> task.activeAssignedUserIds.contains(myId)
                    FieldTaskFilterMode.UNASSIGNED -> task.status == FieldTaskStatus.UNASSIGNED
                    FieldTaskFilterMode.ACTIVE -> task.status.isActiveWork
                    FieldTaskFilterMode.AWAITING_REVIEW -> task.status == FieldTaskStatus.COMPLETION_SUBMITTED
                    FieldTaskFilterMode.OVERDUE -> task.isOverdue
                    FieldTaskFilterMode.COMPLETED -> task.status == FieldTaskStatus.APPROVED_COMPLETED
                }
                val queryMatch = q.isBlank() ||
                    task.taskReference.contains(q, ignoreCase = true) ||
                    task.title.contains(q, ignoreCase = true) ||
                    task.departmentName.contains(q, ignoreCase = true) ||
                    task.locationDescription.contains(q, ignoreCase = true)
                modeMatch && queryMatch
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class FieldTasksViewModel(
    private val repository: WorkforceSchedulingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _search = MutableStateFlow("")
    private val _filter = MutableStateFlow(FieldTaskFilterMode.ALL)
    private val _status = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _lookups = MutableStateFlow<Pair<List<WorkforceDepartmentOption>, List<WorkforceEmployeeOption>>>(
        emptyList<WorkforceDepartmentOption>() to emptyList()
    )
    private val _uiState = MutableStateFlow(FieldTasksUiState())
    val uiState: StateFlow<FieldTasksUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededFoundation()
            _lookups.value = repository.getDepartments() to repository.getWorkforceEmployees()
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && WorkforceSchedulingPolicy.canAccessWorkforceModule(user.primaryRoleCode)
                if (!hasAccess || user == null) {
                    flowOf(FieldTasksUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeAllFieldTasks(),
                        repository.observeIntegratedMaintenanceJobs(),
                        _lookups,
                        combine(_search, _filter, _status) { q, f, s -> Triple(q, f, s) }
                    ) { tasks, maintJobs, lookups, controls ->
                        FieldTasksUiState(
                            isLoading = false,
                            hasAccess = true,
                            canCreateOrSupervise = WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(user.primaryRoleCode),
                            actor = user,
                            searchQuery = controls.first,
                            filterMode = controls.second,
                            tasks = tasks,
                            maintenanceJobs = maintJobs,
                            departments = lookups.first,
                            employees = lookups.second,
                            isSubmitting = controls.third.first,
                            feedbackMessage = controls.third.second,
                            errorMessage = controls.third.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun updateSearchQuery(query: String) {
        _search.value = query
    }

    fun selectFilterMode(mode: FieldTaskFilterMode) {
        _filter.value = mode
    }

    fun clearMessages() {
        _status.value = Triple(false, null, null)
    }

    fun createFieldTask(
        taskReference: String?,
        title: String,
        description: String,
        departmentId: Long,
        locationDescription: String,
        priority: FieldTaskPriority,
        dueDateEpochDay: Long,
        category: FieldTaskCategory,
        requiredTeamLabel: String,
        initialAssigneeUserId: Long?
    ) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.createFieldTask(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskReference = taskReference,
                    title = title,
                    description = description,
                    departmentId = departmentId,
                    locationDescription = locationDescription,
                    latitude = null,
                    longitude = null,
                    priority = priority,
                    dueDateEpochDay = dueDateEpochDay,
                    category = category,
                    requiredTeamLabel = requiredTeamLabel,
                    initialAssigneeUserId = initialAssigneeUserId
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: WorkforceSchedulingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FieldTasksViewModel(repository, sessionManager) as T
        }
    }
}

data class PendingFieldEvidenceAttachment(
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long
)

data class FieldTaskDetailUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val canSupervise: Boolean = false,
    val canOperateTask: Boolean = false,
    val actor: AuthenticatedUser? = null,
    val detail: FieldTaskDetailRecord? = null,
    val employees: List<WorkforceEmployeeOption> = emptyList(),
    val pendingAttachment: PendingFieldEvidenceAttachment? = null,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FieldTaskDetailViewModel(
    private val taskId: Long,
    private val repository: WorkforceSchedulingRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _employees = MutableStateFlow<List<WorkforceEmployeeOption>>(emptyList())
    private val _pendingAttachment = MutableStateFlow<PendingFieldEvidenceAttachment?>(null)
    private val _status = MutableStateFlow(Triple(false, null as String?, null as String?))
    private val _uiState = MutableStateFlow(FieldTaskDetailUiState())
    val uiState: StateFlow<FieldTaskDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeededFoundation()
            _employees.value = repository.getWorkforceEmployees()
            sessionManager.currentUser.flatMapLatest { user ->
                val hasAccess = user != null && WorkforceSchedulingPolicy.canAccessWorkforceModule(user.primaryRoleCode)
                if (!hasAccess || user == null) {
                    flowOf(FieldTaskDetailUiState(isLoading = false, hasAccess = false, actor = user))
                } else {
                    combine(
                        repository.observeFieldTaskDetail(taskId),
                        _employees,
                        _pendingAttachment,
                        _status
                    ) { detail, employees, attachment, status ->
                        val canOperate = detail != null && WorkforceSchedulingPolicy.canEmployeeOperateTask(
                            actorUserId = user.userId,
                            actorRoleCode = user.primaryRoleCode,
                            activeAssignedEmployeeUserIds = detail.summary.activeAssignedUserIds
                        )
                        FieldTaskDetailUiState(
                            isLoading = false,
                            hasAccess = true,
                            canSupervise = WorkforceSchedulingPolicy.canManageAndSuperviseFieldTasks(user.primaryRoleCode),
                            canOperateTask = canOperate,
                            actor = user,
                            detail = detail,
                            employees = employees,
                            pendingAttachment = attachment,
                            isSubmitting = status.first,
                            feedbackMessage = status.second,
                            errorMessage = status.third
                        )
                    }
                }
            }.collect { _uiState.value = it }
        }
    }

    fun attachEvidenceFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedFieldTaskEvidenceToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _pendingAttachment.value = PendingFieldEvidenceAttachment(
                        fileName = result.fileName,
                        relativeStoragePath = result.relativeStoragePath,
                        mimeType = result.mimeType,
                        fileSizeBytes = result.fileSizeBytes
                    )
                    _status.value = Triple(false, "Selected evidence file \"${result.fileName}\".", null)
                }
                is StoredAttachmentResult.ValidationError -> {
                    _status.value = Triple(false, null, result.message)
                }
            }
        }
    }

    fun acknowledgeTask(note: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (val res = repository.acknowledgeFieldTask(actor.userId, actor.primaryRoleCode, taskId, note)) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun startTask(note: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (val res = repository.startFieldTask(actor.userId, actor.primaryRoleCode, taskId, note)) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun recordProgress(progressPercentage: Int, progressNote: String, materialsUsed: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.recordFieldTaskProgress(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    progressPercentage = progressPercentage,
                    progressNote = progressNote,
                    materialsUsedSummary = materialsUsed
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun submitPickedEvidence(evidenceType: FieldTaskEvidenceType, caption: String) {
        val actor = _uiState.value.actor ?: return
        val attachment = _pendingAttachment.value ?: run {
            _status.value = Triple(false, null, "Choose a photograph or field document first, or log a simulated prototype photo.")
            return
        }
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.attachFieldTaskEvidence(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    evidenceType = evidenceType,
                    caption = caption,
                    fileName = attachment.fileName,
                    relativeStoragePath = attachment.relativeStoragePath,
                    mimeType = attachment.mimeType,
                    fileSizeBytes = attachment.fileSizeBytes
                )
            ) {
                is WorkforceMutationResult.Success -> {
                    _pendingAttachment.value = null
                    _status.value = Triple(false, res.message, null)
                }
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun attachSimulatedPrototypePhoto(caption: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.attachFieldTaskEvidence(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    evidenceType = FieldTaskEvidenceType.SIMULATED_SITE_PHOTO,
                    caption = caption,
                    fileName = "simulated_field_photo_${System.currentTimeMillis()}.jpg",
                    relativeStoragePath = "field_task_evidence/simulated_${taskId}.jpg",
                    mimeType = "image/jpeg",
                    fileSizeBytes = 94_200L
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun submitCompletion(completionSummary: String, materialsUsed: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.submitFieldTaskCompletion(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    completionSummary = completionSummary,
                    materialsUsedSummary = materialsUsed
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun reassignTask(employeeUserId: Long, teamName: String, reason: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.assignOrReassignFieldTask(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    employeeUserId = employeeUserId,
                    teamName = teamName,
                    assignmentRole = "LEAD",
                    reason = reason
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun addSupervisorNote(note: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.addSupervisorTaskNote(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    note = note
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    fun reviewCompletion(approveCompletion: Boolean, reviewNotes: String) {
        val actor = _uiState.value.actor ?: return
        viewModelScope.launch {
            _status.value = Triple(true, null, null)
            when (
                val res = repository.reviewFieldTaskCompletion(
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    taskId = taskId,
                    approveCompletion = approveCompletion,
                    reviewNotes = reviewNotes
                )
            ) {
                is WorkforceMutationResult.Success -> _status.value = Triple(false, res.message, null)
                is WorkforceMutationResult.Error -> _status.value = Triple(false, null, res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            taskId: Long,
            repository: WorkforceSchedulingRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FieldTaskDetailViewModel(
                    taskId = taskId,
                    repository = repository,
                    sessionManager = sessionManager,
                    attachmentStorageManager = attachmentStorageManager
                ) as T
        }
    }
}
