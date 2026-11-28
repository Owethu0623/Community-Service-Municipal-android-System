package com.municipal.msmp.presentation.screens.hr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmploymentType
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
import com.municipal.msmp.domain.model.VacancyActionResult
import com.municipal.msmp.domain.model.VacancyStatus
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

data class HrDashboardUiState(
    val isLoading: Boolean = true,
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
        if (user == null) flowOf(HrDashboardSummary()) else repository.observeHrDashboardSummary(user.userId)
    }
    private val applicationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user.userId)
    }
    private val interviewsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeAllInterviewsForHr(user.userId)
    }

    val uiState: StateFlow<HrDashboardUiState> = combine(
        sessionManager.currentUser,
        summaryFlow,
        applicationsFlow,
        interviewsFlow
    ) { user, summary, apps, interviews ->
        HrDashboardUiState(
            isLoading = false,
            officerName = user?.fullName ?: "HR Officer",
            summary = summary,
            recentApplications = apps.take(5),
            upcomingInterviews = interviews.take(5)
        )
    }.catch { err ->
        emit(
            HrDashboardUiState(
                isLoading = false,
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
        if (user == null) flowOf(emptyList()) else repository.observeAllVacanciesForHr(user.userId)
    }

    val uiState: StateFlow<HrVacancyManagementUiState> = combine(
        vacanciesFlow,
        searchQuery,
        selectedStatus,
        banner,
        error
    ) { list, query, status, bannerMsg, errMsg ->
        HrVacancyManagementUiState(
            isLoading = false,
            vacancies = list,
            searchQuery = query,
            selectedStatus = status,
            bannerMessage = bannerMsg,
            errorMessage = errMsg
        )
    }.catch { err ->
        emit(
            HrVacancyManagementUiState(
                isLoading = false,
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
        val hrUserId = sessionManager.currentUser.value?.userId ?: return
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
            val userId = sessionManager.currentUser.value?.userId
            val depts = repository.observeDepartments().first()
            val existing = if (vacancyId != null && userId != null) {
                repository.observeHrVacancyById(vacancyId, userId).first()
            } else {
                null
            }
            _uiState.update {
                it.copy(
                    isLoading = false,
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
                    salaryMinRands = existing?.salaryMinCents?.let { c -> (c / 100L).toString() }.orEmpty(),
                    salaryMaxRands = existing?.salaryMaxCents?.let { c -> (c / 100L).toString() }.orEmpty(),
                    isSalaryDisclosed = existing?.isSalaryDisclosed ?: true,
                    openingDateIso = existing?.openingDateEpochDay?.let { d -> LocalDate.ofEpochDay(d).toString() }
                        ?: LocalDate.now().toString(),
                    closingDateIso = existing?.closingDateEpochDay?.let { d -> LocalDate.ofEpochDay(d).toString() }
                        ?: LocalDate.now().plusDays(21).toString(),
                    requiredDocumentsSummary = existing?.requiredDocumentsSummary
                        ?: "Updated CV, Motivation Letter, Certified Qualification Certificate, Copy of ID"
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
        val hrUserId = sessionManager.currentUser.value?.userId
        if (hrUserId == null) {
            _uiState.update { it.copy(errorMessage = "Please sign in as an HR Officer.") }
            return
        }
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
        val minCents = state.salaryMinRands.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()?.times(100L)
        val maxCents = state.salaryMaxRands.trim().takeIf { it.isNotEmpty() }?.toLongOrNull()?.times(100L)
        if ((state.salaryMinRands.isNotBlank() && minCents == null) ||
            (state.salaryMaxRands.isNotBlank() && maxCents == null)
        ) {
            _uiState.update { it.copy(errorMessage = "Salary fields must be whole numbers in ZAR.") }
            return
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
        if (user == null) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user.userId)
    }
    private val vacanciesFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeAllVacanciesForHr(user.userId)
    }

    val uiState: StateFlow<HrApplicantManagementUiState> = combine(
        applicationsFlow,
        vacanciesFlow,
        searchQuery,
        selectedVacancyId,
        selectedStatus
    ) { apps, vacancies, query, vacancyId, status ->
        HrApplicantManagementUiState(
            isLoading = false,
            applications = apps,
            vacancies = vacancies,
            searchQuery = query,
            selectedVacancyId = vacancyId,
            selectedStatus = status
        )
    }.catch { err ->
        emit(
            HrApplicantManagementUiState(
                isLoading = false,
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
    val isBusy: Boolean = false,
    val application: JobApplicationDetail? = null,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class HrApplicationReviewViewModel(
    private val applicationId: Long,
    private val repository: RecruitmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val busy = MutableStateFlow(false)
    private val banner = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    private val detailFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else repository.observeHrApplicationDetail(applicationId, user.userId)
    }

    val uiState: StateFlow<HrApplicationReviewUiState> = combine(
        detailFlow,
        busy,
        banner,
        error
    ) { app, isBusy, bannerMsg, errMsg ->
        HrApplicationReviewUiState(
            isLoading = false,
            isBusy = isBusy,
            application = app,
            bannerMessage = bannerMsg,
            errorMessage = errMsg ?: if (app == null) "Application not found or access restricted to authorised HR Officers." else null
        )
    }.catch { err ->
        emit(
            HrApplicationReviewUiState(
                isLoading = false,
                errorMessage = err.message ?: "Unable to load application."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrApplicationReviewUiState(isLoading = true)
    )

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

    private fun executeHrAction(block: suspend (Long) -> RecruitmentActionResult) {
        val hrUserId = sessionManager.currentUser.value?.userId ?: return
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
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HrApplicationReviewViewModel(applicationId, repository, sessionManager) as T
            }
        }
    }
}

data class HrInterviewScheduleUiState(
    val isLoading: Boolean = true,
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
        if (user == null) flowOf(emptyList()) else repository.observeAllInterviewsForHr(user.userId)
    }
    private val appsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeAllApplicationsForHr(user.userId)
    }

    val uiState: StateFlow<HrInterviewScheduleUiState> = combine(
        interviewsFlow,
        appsFlow
    ) { interviews, apps ->
        HrInterviewScheduleUiState(
            isLoading = false,
            interviews = interviews,
            applicationsById = apps.associateBy { it.applicationId }
        )
    }.catch { err ->
        emit(
            HrInterviewScheduleUiState(
                isLoading = false,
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
