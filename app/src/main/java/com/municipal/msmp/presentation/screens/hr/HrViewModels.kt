package com.municipal.msmp.presentation.screens.hr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ConvertCandidateToEmployeeInput
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.ExtendAppointmentOfferInput
import com.municipal.msmp.domain.model.HiringRecommendation
import com.municipal.msmp.domain.model.HrDashboardSummary
import com.municipal.msmp.domain.model.InterviewMode
import com.municipal.msmp.domain.model.InterviewRecord
import com.municipal.msmp.domain.model.JobApplicationDetail
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.RecordInterviewEvaluationInput
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.ScheduleInterviewInput
import com.municipal.msmp.domain.model.ShortlistDecision
import com.municipal.msmp.domain.model.ShortlistDecisionInput
import com.municipal.msmp.domain.model.UpsertJobVacancyInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
import com.municipal.msmp.domain.model.formatCentsAsPlainRandsInput
import com.municipal.msmp.domain.model.parseRandsAmountToCents
import com.municipal.msmp.domain.repository.EmployeeDepartmentRepository
import com.municipal.msmp.domain.repository.RecruitmentRepository
import java.time.LocalDate
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private fun AuthenticatedUser?.isActiveHrOfficer(): Boolean =
    this != null && accountStatus == AccountStatus.ACTIVE && hasRole(UserRoleType.HR_OFFICER)

private const val HR_ACCESS_DENIED_MESSAGE =
    "Access denied: this workspace is restricted to active HR_OFFICER accounts."

data class HrDashboardUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val officerName: String = "HR Officer",
    val summary: HrDashboardSummary = HrDashboardSummary(),
    val recentApplications: List<JobApplicationDetail> = emptyList(),
    val upcomingInterviews: List<InterviewRecord> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HrDashboardViewModel(
    repository: RecruitmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val summaryFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(HrDashboardSummary()) else repository.observeHrDashboardSummary(user!!.userId)
    }
    private val applicationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user!!.userId)
    }
    private val interviewsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllInterviewsForHr(user!!.userId)
    }

    val uiState: StateFlow<HrDashboardUiState> = combine(
        sessionManager.currentUser,
        summaryFlow,
        applicationsFlow,
        interviewsFlow
    ) { user, summary, apps, interviews ->
        val allowed = user.isActiveHrOfficer()
        HrDashboardUiState(
            isLoading = false,
            hasAccess = allowed,
            officerName = user?.fullName ?: "HR Officer",
            summary = summary,
            recentApplications = apps.take(5),
            upcomingInterviews = interviews.take(5),
            errorMessage = if (allowed) null else HR_ACCESS_DENIED_MESSAGE
        )
    }.catch { err ->
        emit(
            HrDashboardUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load HR dashboard."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrDashboardUiState(isLoading = true)
    )

    companion object {
        fun provideFactory(
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrDashboardViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class HrVacancyManagementUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val vacancies: List<JobVacancy> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: VacancyStatus? = null,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
) {
    val filteredVacancies: List<JobVacancy>
        get() {
            val q = searchQuery.trim().lowercase()
            return vacancies.filter { v ->
                val matchesStatus = selectedStatus == null || v.status == selectedStatus
                val matchesQuery = q.isEmpty() ||
                    v.title.lowercase().contains(q) ||
                    v.vacancyReference.lowercase().contains(q) ||
                    v.departmentName.lowercase().contains(q)
                matchesStatus && matchesQuery
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HrVacancyManagementViewModel(
    private val repository: RecruitmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedStatus = MutableStateFlow<VacancyStatus?>(null)
    private val banner = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    private val vacanciesFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllVacanciesForHr(user!!.userId)
    }

    val uiState: StateFlow<HrVacancyManagementUiState> = combine(
        sessionManager.currentUser,
        combine(vacanciesFlow, searchQuery, selectedStatus) { list, query, status ->
            Triple(list, query, status)
        },
        banner,
        error
    ) { user, triple, bannerMsg, errMsg ->
        val allowed = user.isActiveHrOfficer()
        HrVacancyManagementUiState(
            isLoading = false,
            hasAccess = allowed,
            vacancies = triple.first,
            searchQuery = triple.second,
            selectedStatus = triple.third,
            bannerMessage = bannerMsg,
            errorMessage = errMsg ?: if (allowed) null else HR_ACCESS_DENIED_MESSAGE
        )
    }.catch { err ->
        emit(
            HrVacancyManagementUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load vacancies."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrVacancyManagementUiState(isLoading = true)
    )

    fun updateSearchQuery(v: String) {
        searchQuery.value = v
    }

    fun selectStatus(status: VacancyStatus?) {
        selectedStatus.value = status
    }

    fun transitionStatus(vacancyId: Long, targetStatus: VacancyStatus) {
        val currentUser = sessionManager.currentUser.value
        if (!currentUser.isActiveHrOfficer()) {
            error.value = HR_ACCESS_DENIED_MESSAGE
            return
        }
        val hrUserId = currentUser!!.userId
        banner.value = null
        error.value = null
        viewModelScope.launch {
            when (val result = repository.transitionVacancyStatus(hrUserId, vacancyId, targetStatus)) {
                is VacancyActionResult.Success ->
                    banner.value = "${result.vacancy.vacancyReference} updated to ${result.vacancy.status.displayName}."
                is VacancyActionResult.ValidationError -> error.value = result.message
                is VacancyActionResult.AccessDenied -> error.value = result.message
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrVacancyManagementViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class HrVacancyEditorUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val isSaving: Boolean = false,
    val editingVacancyId: Long? = null,
    val existingReference: String? = null,
    val currentStatus: VacancyStatus = VacancyStatus.DRAFT,
    val departments: List<DepartmentSummary> = emptyList(),
    val selectedDepartmentId: Long? = null,
    val title: String = "",
    val description: String = "",
    val responsibilities: String = "",
    val requiredQualifications: String = "",
    val experienceRequirements: String = "",
    val employmentType: EmploymentType = EmploymentType.FULL_TIME,
    val salaryMinRands: String = "",
    val salaryMaxRands: String = "",
    val isSalaryDisclosed: Boolean = true,
    val openingDateIso: String = LocalDate.now().toString(),
    val closingDateIso: String = LocalDate.now().plusDays(21).toString(),
    val requiredDocumentsSummary: String = "Updated CV, Motivation Letter, Certified Qualification Certificate, Copy of ID",
    val errorMessage: String? = null,
    val savedVacancy: JobVacancy? = null
)

class HrVacancyEditorViewModel(
    private val vacancyId: Long?,
    private val repository: RecruitmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(HrVacancyEditorUiState(isLoading = true, editingVacancyId = vacancyId))
    val uiState: StateFlow<HrVacancyEditorUiState> = _uiState.asStateFlow()

    init {
        loadInitial()
    }

    private fun loadInitial() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            val allowed = user.isActiveHrOfficer()
            if (!allowed) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        hasAccess = false,
                        errorMessage = HR_ACCESS_DENIED_MESSAGE
                    )
                }
                return@launch
            }
            val depts = repository.observeDepartments().first()
            val existing = if (vacancyId != null && user != null) {
                repository.observeHrVacancyById(vacancyId, user.userId).first()
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    hasAccess = true,
                    departments = depts,
                    selectedDepartmentId = existing?.departmentId ?: depts.firstOrNull()?.departmentId,
                    existingReference = existing?.vacancyReference,
                    currentStatus = existing?.status ?: VacancyStatus.DRAFT,
                    title = existing?.title.orEmpty(),
                    description = existing?.description.orEmpty(),
                    responsibilities = existing?.responsibilities.orEmpty(),
                    requiredQualifications = existing?.requiredQualifications.orEmpty(),
                    experienceRequirements = existing?.experienceRequirements.orEmpty(),
                    employmentType = existing?.employmentType ?: EmploymentType.FULL_TIME,
                    salaryMinRands = formatCentsAsPlainRandsInput(existing?.salaryMinCents),
                    salaryMaxRands = formatCentsAsPlainRandsInput(existing?.salaryMaxCents),
                    isSalaryDisclosed = existing?.isSalaryDisclosed ?: true,
                    openingDateIso = existing?.openingDateEpochDay?.let { d -> LocalDate.ofEpochDay(d).toString() }
                        ?: LocalDate.now().toString(),
                    closingDateIso = existing?.closingDateEpochDay?.let { d -> LocalDate.ofEpochDay(d).toString() }
                        ?: LocalDate.now().plusDays(21).toString(),
                    requiredDocumentsSummary = existing?.requiredDocumentsSummary
                        ?: "Updated CV, Motivation Letter, Certified Qualification Certificate, Copy of ID",
                    errorMessage = if (vacancyId != null && existing == null) {
                        "Requested vacancy could not be located."
                    } else {
                        null
                    }
                )
            }
        }
    }

    fun selectDepartment(id: Long) = _uiState.update { it.copy(selectedDepartmentId = id, errorMessage = null) }
    fun updateTitle(v: String) = _uiState.update { it.copy(title = v, errorMessage = null) }
    fun updateDescription(v: String) = _uiState.update { it.copy(description = v, errorMessage = null) }
    fun updateResponsibilities(v: String) = _uiState.update { it.copy(responsibilities = v, errorMessage = null) }
    fun updateQualifications(v: String) = _uiState.update { it.copy(requiredQualifications = v, errorMessage = null) }
    fun updateExperience(v: String) = _uiState.update { it.copy(experienceRequirements = v, errorMessage = null) }
    fun selectEmploymentType(type: EmploymentType) = _uiState.update { it.copy(employmentType = type) }
    fun updateSalaryMin(v: String) = _uiState.update { it.copy(salaryMinRands = v, errorMessage = null) }
    fun updateSalaryMax(v: String) = _uiState.update { it.copy(salaryMaxRands = v, errorMessage = null) }
    fun setSalaryDisclosed(disclosed: Boolean) = _uiState.update { it.copy(isSalaryDisclosed = disclosed) }
    fun updateOpeningDate(v: String) = _uiState.update { it.copy(openingDateIso = v, errorMessage = null) }
    fun updateClosingDate(v: String) = _uiState.update { it.copy(closingDateIso = v, errorMessage = null) }
    fun updateRequiredDocs(v: String) = _uiState.update { it.copy(requiredDocumentsSummary = v, errorMessage = null) }

    fun saveVacancy(publishImmediately: Boolean) {
        val currentUser = sessionManager.currentUser.value
        if (!currentUser.isActiveHrOfficer()) {
            _uiState.update { it.copy(hasAccess = false, errorMessage = HR_ACCESS_DENIED_MESSAGE) }
            return
        }
        val hrUserId = currentUser!!.userId
        val state = _uiState.value
        val deptId = state.selectedDepartmentId
        if (deptId == null) {
            _uiState.update { it.copy(errorMessage = "Select a municipal department.") }
            return
        }
        val openDay = runCatching { LocalDate.parse(state.openingDateIso.trim()).toEpochDay() }.getOrNull()
        val closeDay = runCatching { LocalDate.parse(state.closingDateIso.trim()).toEpochDay() }.getOrNull()
        if (openDay == null || closeDay == null) {
            _uiState.update { it.copy(errorMessage = "Use YYYY-MM-DD date format for opening and closing dates.") }
            return
        }
        val minCents = if (state.salaryMinRands.isBlank()) {
            null
        } else {
            parseRandsAmountToCents(state.salaryMinRands) ?: run {
                _uiState.update { it.copy(errorMessage = "Minimum salary must be a valid ZAR amount (up to 2 decimal places).") }
                return
            }
        }
        val maxCents = if (state.salaryMaxRands.isBlank()) {
            null
        } else {
            parseRandsAmountToCents(state.salaryMaxRands) ?: run {
                _uiState.update { it.copy(errorMessage = "Maximum salary must be a valid ZAR amount (up to 2 decimal places).") }
                return
            }
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            val result = repository.upsertVacancy(
                hrUserId = hrUserId,
                input = UpsertJobVacancyInput(
                    vacancyId = state.editingVacancyId,
                    title = state.title,
                    departmentId = deptId,
                    description = state.description,
                    responsibilities = state.responsibilities,
                    requiredQualifications = state.requiredQualifications,
                    experienceRequirements = state.experienceRequirements,
                    employmentType = state.employmentType,
                    salaryMinCents = minCents,
                    salaryMaxCents = maxCents,
                    isSalaryDisclosed = state.isSalaryDisclosed,
                    openingDateEpochDay = openDay,
                    closingDateEpochDay = closeDay,
                    requiredDocumentsSummary = state.requiredDocumentsSummary,
                    publishImmediately = publishImmediately
                )
            )
            when (result) {
                is VacancyActionResult.Success ->
                    _uiState.update { it.copy(isSaving = false, savedVacancy = result.vacancy) }
                is VacancyActionResult.ValidationError ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                is VacancyActionResult.AccessDenied ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            vacancyId: Long?,
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrVacancyEditorViewModel(vacancyId, repository, sessionManager) as T
            }
        }
    }
}

data class HrApplicantManagementUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val applications: List<JobApplicationDetail> = emptyList(),
    val vacancies: List<JobVacancy> = emptyList(),
    val searchQuery: String = "",
    val selectedVacancyId: Long? = null,
    val selectedStatus: JobApplicationStatus? = null,
    val errorMessage: String? = null
) {
    val filteredApplications: List<JobApplicationDetail>
        get() {
            val q = searchQuery.trim().lowercase()
            return applications.filter { app ->
                val matchesVacancy = selectedVacancyId == null || app.vacancyId == selectedVacancyId
                val matchesStatus = selectedStatus == null || app.status == selectedStatus
                val matchesQuery = q.isEmpty() ||
                    app.applicationReference.lowercase().contains(q) ||
                    app.applicantFullName.lowercase().contains(q) ||
                    app.emailAddress.lowercase().contains(q) ||
                    app.vacancyTitle.lowercase().contains(q) ||
                    app.vacancyReference.lowercase().contains(q)
                matchesVacancy && matchesStatus && matchesQuery
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class HrApplicantManagementViewModel(
    repository: RecruitmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedVacancyId = MutableStateFlow<Long?>(null)
    private val selectedStatus = MutableStateFlow<JobApplicationStatus?>(null)

    private val applicationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user!!.userId)
    }
    private val vacanciesFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllVacanciesForHr(user!!.userId)
    }

    val uiState: StateFlow<HrApplicantManagementUiState> = combine(
        sessionManager.currentUser,
        applicationsFlow,
        vacanciesFlow,
        combine(searchQuery, selectedVacancyId, selectedStatus) { query, vacancyId, status ->
            Triple(query, vacancyId, status)
        }
    ) { user, apps, vacancies, filters ->
        val allowed = user.isActiveHrOfficer()
        HrApplicantManagementUiState(
            isLoading = false,
            hasAccess = allowed,
            applications = apps,
            vacancies = vacancies,
            searchQuery = filters.first,
            selectedVacancyId = filters.second,
            selectedStatus = filters.third,
            errorMessage = if (allowed) null else HR_ACCESS_DENIED_MESSAGE
        )
    }.catch { err ->
        emit(
            HrApplicantManagementUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load applicant queue."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrApplicantManagementUiState(isLoading = true)
    )

    fun updateSearchQuery(v: String) {
        searchQuery.value = v
    }

    fun selectVacancy(vacancyId: Long?) {
        selectedVacancyId.value = vacancyId
    }

    fun selectStatus(status: JobApplicationStatus?) {
        selectedStatus.value = status
    }

    companion object {
        fun provideFactory(
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrApplicantManagementViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class HrApplicationReviewUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val isBusy: Boolean = false,
    val application: JobApplicationDetail? = null,
    val departments: List<DepartmentSummary> = emptyList(),
    val employees: List<EmployeeSummaryRecord> = emptyList(),
    val bannerMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HrApplicationReviewViewModel(
    private val applicationId: Long,
    private val repository: RecruitmentRepository,
    private val employeeDepartmentRepository: EmployeeDepartmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val busy = MutableStateFlow(false)
    private val banner = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    private val detailFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(null) else repository.observeHrApplicationDetail(applicationId, user!!.userId)
    }

    private val directorySupportFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) {
            flowOf(emptyList<DepartmentSummary>() to emptyList<EmployeeSummaryRecord>())
        } else {
            combine(
                repository.observeDepartments(),
                employeeDepartmentRepository.observeAllEmployees()
            ) { depts, emps -> depts to emps }
        }
    }

    val uiState: StateFlow<HrApplicationReviewUiState> = combine(
        sessionManager.currentUser,
        combine(detailFlow, directorySupportFlow) { app, support ->
            Triple(app, support.first, support.second)
        },
        busy,
        banner,
        error
    ) { user, triple, isBusy, bannerMsg, errMsg ->
        val allowed = user.isActiveHrOfficer()
        val app = triple.first
        HrApplicationReviewUiState(
            isLoading = false,
            hasAccess = allowed,
            isBusy = isBusy,
            application = if (allowed) app else null,
            departments = if (allowed) triple.second else emptyList(),
            employees = if (allowed) triple.third else emptyList(),
            bannerMessage = bannerMsg,
            errorMessage = errMsg ?: when {
                !allowed -> HR_ACCESS_DENIED_MESSAGE
                app == null -> "Application not found or access restricted to authorised HR Officers."
                else -> null
            }
        )
    }.catch { err ->
        emit(
            HrApplicationReviewUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load application."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrApplicationReviewUiState(isLoading = true)
    )

    fun reportValidationError(message: String) {
        banner.value = null
        error.value = message
    }

    fun markUnderReview(internalNotes: String?, publicFeedback: String?) {
        executeHrAction { hrUserId ->
            repository.markApplicationUnderReview(hrUserId, applicationId, internalNotes, publicFeedback)
        }
    }

    fun saveInternalHrNotes(notes: String) {
        executeHrAction { hrUserId ->
            repository.updateInternalHrNotes(hrUserId, applicationId, notes)
        }
    }

    fun requestCorrection(reason: String) {
        executeHrAction { hrUserId ->
            repository.requestApplicationCorrection(hrUserId, applicationId, reason)
        }
    }

    fun toggleResubmission(allow: Boolean, reason: String) {
        executeHrAction { hrUserId ->
            repository.setResubmissionAllowed(hrUserId, applicationId, allow, reason)
        }
    }

    fun submitShortlistDecision(
        decision: ShortlistDecision,
        screeningScore: Int?,
        internalRationale: String,
        applicantFeedback: String?
    ) {
        executeHrAction { hrUserId ->
            repository.recordShortlistingDecision(
                hrUserId = hrUserId,
                input = ShortlistDecisionInput(
                    applicationId = applicationId,
                    decision = decision,
                    screeningScore = screeningScore,
                    internalRationale = internalRationale,
                    applicantFeedback = applicantFeedback
                )
            )
        }
    }

    fun scheduleInterview(
        interviewDateEpochDay: Long,
        startTimeMinutes: Int,
        endTimeMinutes: Int,
        mode: InterviewMode,
        locationOrLink: String,
        panelMembers: String,
        applicantInstructions: String?,
        internalPrepNotes: String?
    ) {
        executeHrAction { hrUserId ->
            repository.scheduleInterview(
                hrUserId = hrUserId,
                input = ScheduleInterviewInput(
                    applicationId = applicationId,
                    interviewDateEpochDay = interviewDateEpochDay,
                    startTimeMinutes = startTimeMinutes,
                    endTimeMinutes = endTimeMinutes,
                    mode = mode,
                    locationOrLink = locationOrLink,
                    panelMembersSummary = panelMembers,
                    applicantInstructions = applicantInstructions,
                    internalPrepNotes = internalPrepNotes
                )
            )
        }
    }

    fun recordEvaluationAndOutcome(
        interviewId: Long,
        technicalScore: Int,
        communicationScore: Int,
        overallScore: Int,
        recommendation: HiringRecommendation,
        evaluationNotes: String,
        finalOutcome: JobApplicationStatus,
        applicantFeedback: String?
    ) {
        executeHrAction { hrUserId ->
            repository.recordInterviewEvaluationAndOutcome(
                hrUserId = hrUserId,
                input = RecordInterviewEvaluationInput(
                    interviewId = interviewId,
                    applicationId = applicationId,
                    technicalScore = technicalScore,
                    communicationScore = communicationScore,
                    overallScore = overallScore,
                    recommendation = recommendation,
                    evaluationNotes = evaluationNotes,
                    finalOutcomeStatus = finalOutcome,
                    applicantFeedback = applicantFeedback
                )
            )
        }
    }

    fun extendOffer(
        offerSalaryCents: Long?,
        offerStartDateEpochDay: Long?,
        offerNotes: String
    ) {
        executeHrAction { hrUserId ->
            repository.extendAppointmentOffer(
                hrUserId = hrUserId,
                input = ExtendAppointmentOfferInput(
                    applicationId = applicationId,
                    offerSalaryCents = offerSalaryCents,
                    offerStartDateEpochDay = offerStartDateEpochDay,
                    offerNotes = offerNotes
                )
            )
        }
    }

    fun convertToEmployee(
        employeeNumber: String,
        departmentId: Long,
        jobTitle: String,
        employmentType: EmploymentType,
        workLocation: String,
        startDateEpochDay: Long,
        supervisorEmployeeId: Long?,
        notes: String
    ) {
        executeHrAction { hrUserId ->
            repository.convertSelectedCandidateToEmployee(
                hrUserId = hrUserId,
                input = ConvertCandidateToEmployeeInput(
                    applicationId = applicationId,
                    employeeNumber = employeeNumber,
                    departmentId = departmentId,
                    jobTitle = jobTitle,
                    employmentType = employmentType,
                    workLocation = workLocation,
                    startDateEpochDay = startDateEpochDay,
                    supervisorEmployeeId = supervisorEmployeeId,
                    notes = notes
                )
            )
        }
    }

    private fun executeHrAction(block: suspend (Long) -> RecruitmentActionResult) {
        val currentUser = sessionManager.currentUser.value
        if (!currentUser.isActiveHrOfficer()) {
            banner.value = null
            error.value = HR_ACCESS_DENIED_MESSAGE
            return
        }
        val hrUserId = currentUser!!.userId
        busy.value = true
        banner.value = null
        error.value = null
        viewModelScope.launch {
            when (val res = block(hrUserId)) {
                is RecruitmentActionResult.Success -> banner.value = res.message
                is RecruitmentActionResult.ValidationError -> error.value = res.message
                is RecruitmentActionResult.AccessDenied -> error.value = res.message
            }
            busy.value = false
        }
    }

    companion object {
        fun provideFactory(
            applicationId: Long,
            repository: RecruitmentRepository,
            employeeDepartmentRepository: EmployeeDepartmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrApplicationReviewViewModel(
                    applicationId = applicationId,
                    repository = repository,
                    employeeDepartmentRepository = employeeDepartmentRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class HrInterviewScheduleUiState(
    val isLoading: Boolean = true,
    val hasAccess: Boolean = false,
    val interviews: List<InterviewRecord> = emptyList(),
    val applicationsById: Map<Long, JobApplicationDetail> = emptyMap(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HrInterviewScheduleViewModel(
    repository: RecruitmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val interviewsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllInterviewsForHr(user!!.userId)
    }
    private val appsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (!user.isActiveHrOfficer()) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user!!.userId)
    }

    val uiState: StateFlow<HrInterviewScheduleUiState> = combine(
        sessionManager.currentUser,
        interviewsFlow,
        appsFlow
    ) { user, interviews, apps ->
        val allowed = user.isActiveHrOfficer()
        HrInterviewScheduleUiState(
            isLoading = false,
            hasAccess = allowed,
            interviews = interviews,
            applicationsById = apps.associateBy { it.applicationId },
            errorMessage = if (allowed) null else HR_ACCESS_DENIED_MESSAGE
        )
    }.catch { err ->
        emit(
            HrInterviewScheduleUiState(
                isLoading = false,
                hasAccess = false,
                errorMessage = err.message ?: "Unable to load interview schedule."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrInterviewScheduleUiState(isLoading = true)
    )

    companion object {
        fun provideFactory(
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrInterviewScheduleViewModel(repository, sessionManager) as T
            }
        }
    }
}
