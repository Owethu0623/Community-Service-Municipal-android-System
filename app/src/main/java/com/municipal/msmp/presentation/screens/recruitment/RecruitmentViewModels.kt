package com.municipal.msmp.presentation.screens.recruitment

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.ApplicantEmploymentHistory
import com.municipal.msmp.domain.model.ApplicantQualification
import com.municipal.msmp.domain.model.ApplicantSkill
import com.municipal.msmp.domain.model.CandidateLicence
import com.municipal.msmp.domain.model.CandidateProfile
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.InterviewCandidateResponseStatus
import com.municipal.msmp.domain.model.JobApplicationDetail
import com.municipal.msmp.domain.model.JobApplicationStatus
import com.municipal.msmp.domain.model.JobApplicationSubmissionResult
import com.municipal.msmp.domain.model.JobVacancy
import com.municipal.msmp.domain.model.MsmpAccessControl
import com.municipal.msmp.domain.model.RecruitmentActionResult
import com.municipal.msmp.domain.model.RecruitmentDocument
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.domain.model.SaveCandidateProfileInput
import com.municipal.msmp.domain.model.StagedRecruitmentDocumentDraft
import com.municipal.msmp.domain.model.SubmitJobApplicationInput
import com.municipal.msmp.domain.model.UserNotificationDetail
import com.municipal.msmp.domain.model.VacancyEligibilityResult
import com.municipal.msmp.domain.model.evaluateVacancyEligibility
import com.municipal.msmp.domain.repository.NotificationRepository
import com.municipal.msmp.domain.repository.RecruitmentRepository
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext

data class VacancyDirectoryUiState(
    val isLoading: Boolean = true,
    val departments: List<DepartmentSummary> = emptyList(),
    val vacancies: List<JobVacancy> = emptyList(),
    val searchQuery: String = "",
    val selectedDepartmentId: Long? = null,
    val selectedEmploymentType: EmploymentType? = null,
    val openOnlyFilter: Boolean = true,
    val errorMessage: String? = null
) {
    val filteredVacancies: List<JobVacancy>
        get() {
            val today = LocalDate.now().toEpochDay()
            val query = searchQuery.trim().lowercase()
            return vacancies.filter { vacancy ->
                val matchesDept = selectedDepartmentId == null || vacancy.departmentId == selectedDepartmentId
                val matchesType = selectedEmploymentType == null || vacancy.employmentType == selectedEmploymentType
                val matchesOpen = !openOnlyFilter || vacancy.isOpenForApplications(today)
                val matchesQuery = query.isEmpty() ||
                    vacancy.title.lowercase().contains(query) ||
                    vacancy.vacancyReference.lowercase().contains(query) ||
                    vacancy.departmentName.lowercase().contains(query) ||
                    vacancy.description.lowercase().contains(query)
                matchesDept && matchesType && matchesOpen && matchesQuery
            }
        }
}

class VacancyDirectoryViewModel(
    private val repository: RecruitmentRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedDepartmentId = MutableStateFlow<Long?>(null)
    private val selectedEmploymentType = MutableStateFlow<EmploymentType?>(null)
    private val openOnlyFilter = MutableStateFlow(true)

    val uiState: StateFlow<VacancyDirectoryUiState> = combine(
        repository.observeDepartments(),
        repository.observePublishedVacancies(),
        searchQuery,
        selectedDepartmentId,
        selectedEmploymentType
    ) { depts, vacancies, query, deptId, empType ->
        VacancyDirectoryUiState(
            isLoading = false,
            departments = depts,
            vacancies = vacancies,
            searchQuery = query,
            selectedDepartmentId = deptId,
            selectedEmploymentType = empType
        )
    }.combine(openOnlyFilter) { state, openOnly ->
        state.copy(openOnlyFilter = openOnly)
    }.catch { err ->
        emit(
            VacancyDirectoryUiState(
                isLoading = false,
                errorMessage = err.message ?: "Unable to load municipal vacancies."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VacancyDirectoryUiState(isLoading = true)
    )

    fun updateSearchQuery(value: String) {
        searchQuery.value = value
    }

    fun selectDepartment(departmentId: Long?) {
        selectedDepartmentId.value = departmentId
    }

    fun selectEmploymentType(type: EmploymentType?) {
        selectedEmploymentType.value = type
    }

    fun toggleOpenOnly() {
        openOnlyFilter.value = !openOnlyFilter.value
    }

    companion object {
        fun provideFactory(repository: RecruitmentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return VacancyDirectoryViewModel(repository) as T
                }
            }
    }
}

data class VacancyDetailUiState(
    val isLoading: Boolean = true,
    val vacancy: JobVacancy? = null,
    val eligibility: VacancyEligibilityResult? = null,
    val resumableDraftId: Long? = null,
    val isCorrectionResubmission: Boolean = false,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class VacancyDetailViewModel(
    vacancyId: Long,
    repository: RecruitmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val profileFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else repository.observeCandidateProfile(user.userId)
    }

    private val applicationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeApplicantApplications(user.userId)
    }

    val uiState: StateFlow<VacancyDetailUiState> = combine(
        repository.observePublicVacancyById(vacancyId),
        sessionManager.currentUser,
        profileFlow,
        applicationsFlow
    ) { vacancy, user, profile, myApps ->
        if (vacancy == null) {
            VacancyDetailUiState(
                isLoading = false,
                vacancy = null,
                eligibility = null,
                errorMessage = "Vacancy not found or no longer published."
            )
        } else {
            val matchingApps = myApps.filter { it.vacancyId == vacancy.vacancyId }
            val correctionApp = matchingApps.firstOrNull {
                it.correctionRequested && it.allowResubmission && !it.status.isTerminal
            }
            val draftApp = matchingApps.firstOrNull { it.status == JobApplicationStatus.DRAFT }
            val resumable = correctionApp ?: draftApp
            VacancyDetailUiState(
                isLoading = false,
                vacancy = vacancy,
                eligibility = evaluateVacancyEligibility(
                    vacancy = vacancy,
                    user = user,
                    profile = profile,
                    existingApplicationsForVacancy = matchingApps
                ),
                resumableDraftId = resumable?.applicationId,
                isCorrectionResubmission = correctionApp != null
            )
        }
    }
        .catch { err ->
            emit(
                VacancyDetailUiState(
                    isLoading = false,
                    errorMessage = err.message ?: "Unable to load vacancy details."
                )
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = VacancyDetailUiState(isLoading = true)
        )

    companion object {
        fun provideFactory(
            vacancyId: Long,
            repository: RecruitmentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return VacancyDetailViewModel(vacancyId, repository, sessionManager) as T
            }
        }
    }
}

data class ApplyForJobUiState(
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val vacancy: JobVacancy? = null,
    val draftApplicationId: Long? = null,
    val isCorrectionMode: Boolean = false,
    val correctionRequestReason: String? = null,
    val preFilledFromProfile: Boolean = false,
    val existingDocuments: List<RecruitmentDocument> = emptyList(),
    val existingDocumentsCount: Int = 0,
    val applicantFullName: String = "",
    val emailAddress: String = "",
    val phoneNumber: String = "",
    val nationalIdNumber: String = "",
    val residentialAddress: String = "",
    val motivationSummary: String = "",
    val qualifications: List<ApplicantQualification> = emptyList(),
    val employmentHistory: List<ApplicantEmploymentHistory> = emptyList(),
    val skills: List<ApplicantSkill> = emptyList(),
    val stagedDocuments: List<StagedRecruitmentDocumentDraft> = emptyList(),
    val selectedDocumentType: RecruitmentDocumentType = RecruitmentDocumentType.CV,
    val accessDeniedMessage: String? = null,
    val errorMessage: String? = null,
    val duplicateReference: String? = null,
    val successApplicationId: Long? = null,
    val successReference: String? = null,
    val savedAsDraft: Boolean = false
)

class ApplyForJobViewModel(
    private val vacancyId: Long,
    private val draftApplicationId: Long?,
    private val repository: RecruitmentRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApplyForJobUiState(isLoading = true, draftApplicationId = draftApplicationId))
    val uiState: StateFlow<ApplyForJobUiState> = _uiState.asStateFlow()

    init {
        loadInitialState()
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null || !MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        accessDeniedMessage = "Only active Candidate or Citizen accounts can create or submit job applications."
                    )
                }
                return@launch
            }
            val vacancy = repository.observePublicVacancyById(vacancyId).first()
            val draft = if (draftApplicationId != null) {
                repository.observeApplicantApplicationDetail(draftApplicationId, user.userId).first()
            } else {
                null
            }
            val savedProfile = if (draft == null) {
                repository.observeCandidateProfile(user.userId).first()
            } else {
                null
            }

            if (vacancy == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "This vacancy is no longer available for applications."
                    )
                }
                return@launch
            }

            val profilePreFilled = draft == null && savedProfile != null && (
                savedProfile.residentialAddress.isNotBlank() ||
                    savedProfile.qualifications.isNotEmpty() ||
                    savedProfile.employmentHistory.isNotEmpty() ||
                    savedProfile.skills.isNotEmpty()
                )
            val draftDocs = draft?.documents ?: emptyList()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    vacancy = vacancy,
                    draftApplicationId = draft?.applicationId ?: draftApplicationId,
                    isCorrectionMode = draft?.let { d -> d.correctionRequested && d.allowResubmission } ?: false,
                    correctionRequestReason = draft?.correctionRequestReason,
                    preFilledFromProfile = profilePreFilled,
                    existingDocuments = draftDocs,
                    existingDocumentsCount = draftDocs.size,
                    applicantFullName = draft?.applicantFullName ?: savedProfile?.fullName ?: user.fullName,
                    emailAddress = draft?.emailAddress ?: savedProfile?.email ?: user.email,
                    phoneNumber = draft?.phoneNumber ?: savedProfile?.phoneNumber ?: user.phoneNumber,
                    nationalIdNumber = draft?.nationalIdNumber ?: savedProfile?.nationalIdNumber ?: user.nationalIdNumber.orEmpty(),
                    residentialAddress = draft?.residentialAddress ?: savedProfile?.residentialAddress.orEmpty(),
                    motivationSummary = draft?.motivationSummary ?: savedProfile?.professionalSummary.orEmpty(),
                    qualifications = draft?.qualifications ?: savedProfile?.qualifications ?: emptyList(),
                    employmentHistory = draft?.employmentHistory ?: savedProfile?.employmentHistory ?: emptyList(),
                    skills = draft?.skills ?: savedProfile?.skills ?: emptyList()
                )
            }
        }
    }

    fun updateApplicantFullName(v: String) = _uiState.update { it.copy(applicantFullName = v, errorMessage = null) }
    fun updateEmailAddress(v: String) = _uiState.update { it.copy(emailAddress = v, errorMessage = null) }
    fun updatePhoneNumber(v: String) = _uiState.update { it.copy(phoneNumber = v, errorMessage = null) }
    fun updateNationalIdNumber(v: String) = _uiState.update { it.copy(nationalIdNumber = v, errorMessage = null) }
    fun updateResidentialAddress(v: String) = _uiState.update { it.copy(residentialAddress = v, errorMessage = null) }
    fun updateMotivationSummary(v: String) = _uiState.update { it.copy(motivationSummary = v, errorMessage = null) }
    fun selectDocumentType(type: RecruitmentDocumentType) = _uiState.update { it.copy(selectedDocumentType = type) }

    fun addQualification(item: ApplicantQualification) {
        if (item.qualificationTitle.isBlank() || item.institutionName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter qualification title and institution.") }
            return
        }
        _uiState.update {
            it.copy(qualifications = it.qualifications + item, errorMessage = null)
        }
    }

    fun removeQualification(index: Int) {
        _uiState.update { state ->
            state.copy(qualifications = state.qualifications.filterIndexed { idx, _ -> idx != index })
        }
    }

    fun addEmploymentHistory(item: ApplicantEmploymentHistory) {
        if (item.employerName.isBlank() || item.jobTitle.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter employer name and job title.") }
            return
        }
        _uiState.update {
            it.copy(employmentHistory = it.employmentHistory + item, errorMessage = null)
        }
    }

    fun removeEmploymentHistory(index: Int) {
        _uiState.update { state ->
            state.copy(employmentHistory = state.employmentHistory.filterIndexed { idx, _ -> idx != index })
        }
    }

    fun addSkill(item: ApplicantSkill) {
        if (item.skillName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Enter a skill name.") }
            return
        }
        _uiState.update {
            it.copy(skills = it.skills + item, errorMessage = null)
        }
    }

    fun removeSkill(index: Int) {
        _uiState.update { state ->
            state.copy(skills = state.skills.filterIndexed { idx, _ -> idx != index })
        }
    }

    fun onDocumentPicked(uri: Uri) {
        val docType = _uiState.value.selectedDocumentType
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedRecruitmentDocumentToManagedStorage(uri)
            }
            when (result) {
                is StoredAttachmentResult.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            stagedDocuments = state.stagedDocuments + StagedRecruitmentDocumentDraft(
                                documentType = docType,
                                fileName = result.fileName,
                                relativeStoragePath = result.relativeStoragePath,
                                mimeType = result.mimeType,
                                fileSizeBytes = result.fileSizeBytes
                            ),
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

    fun removeStagedDocument(index: Int) {
        val target = _uiState.value.stagedDocuments.getOrNull(index) ?: return
        viewModelScope.launch(Dispatchers.IO) {
            attachmentStorageManager.deleteManagedFile(target.relativeStoragePath)
        }
        _uiState.update { state ->
            state.copy(stagedDocuments = state.stagedDocuments.filterIndexed { idx, _ -> idx != index })
        }
    }

    fun deleteExistingDraftDocument(documentId: Long) {
        val user = sessionManager.currentUser.value ?: return
        if (!MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            _uiState.update { it.copy(errorMessage = "Active Candidate or Citizen permission required.") }
            return
        }
        viewModelScope.launch {
            when (val result = repository.deleteDraftDocument(documentId, user.userId)) {
                is RecruitmentActionResult.Success -> {
                    _uiState.update { state ->
                        val updated = state.existingDocuments.filterNot { it.documentId == documentId }
                        state.copy(
                            existingDocuments = updated,
                            existingDocumentsCount = updated.size,
                            errorMessage = null
                        )
                    }
                }
                is RecruitmentActionResult.ValidationError ->
                    _uiState.update { it.copy(errorMessage = result.message) }
                is RecruitmentActionResult.AccessDenied ->
                    _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun submit(saveAsDraft: Boolean) {
        val user = sessionManager.currentUser.value
        if (user == null || !MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            _uiState.update { it.copy(errorMessage = "Please sign in with an active Candidate or Citizen account to submit an application.") }
            return
        }
        val userId = user.userId
        val state = _uiState.value
        _uiState.update { it.copy(isSubmitting = true, errorMessage = null, duplicateReference = null) }
        viewModelScope.launch {
            val result = repository.submitOrSaveApplication(
                applicantUserId = userId,
                input = SubmitJobApplicationInput(
                    draftApplicationId = state.draftApplicationId,
                    vacancyId = vacancyId,
                    applicantFullName = state.applicantFullName,
                    emailAddress = state.emailAddress,
                    phoneNumber = state.phoneNumber,
                    nationalIdNumber = state.nationalIdNumber.takeIf { it.isNotBlank() },
                    residentialAddress = state.residentialAddress,
                    motivationSummary = state.motivationSummary,
                    qualifications = state.qualifications,
                    employmentHistory = state.employmentHistory,
                    skills = state.skills,
                    stagedDocuments = state.stagedDocuments,
                    saveAsDraft = saveAsDraft
                )
            )
            when (result) {
                is JobApplicationSubmissionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            successApplicationId = result.application.applicationId,
                            successReference = result.application.applicationReference,
                            savedAsDraft = saveAsDraft
                        )
                    }
                }
                is JobApplicationSubmissionResult.DuplicateApplication -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            duplicateReference = result.existingReference,
                            errorMessage = result.message
                        )
                    }
                }
                is JobApplicationSubmissionResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
                is JobApplicationSubmissionResult.AccessDenied -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            vacancyId: Long,
            draftApplicationId: Long?,
            repository: RecruitmentRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ApplyForJobViewModel(
                    vacancyId = vacancyId,
                    draftApplicationId = draftApplicationId,
                    repository = repository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class MyJobApplicationsUiState(
    val isLoading: Boolean = true,
    val applications: List<JobApplicationDetail> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: JobApplicationStatus? = null,
    val errorMessage: String? = null
) {
    val filteredApplications: List<JobApplicationDetail>
        get() {
            val q = searchQuery.trim().lowercase()
            return applications.filter { app ->
                val matchesStatus = selectedStatus == null || app.status == selectedStatus
                val matchesQuery = q.isEmpty() ||
                    app.applicationReference.lowercase().contains(q) ||
                    app.vacancyTitle.lowercase().contains(q) ||
                    app.vacancyReference.lowercase().contains(q) ||
                    app.departmentName.lowercase().contains(q)
                matchesStatus && matchesQuery
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MyJobApplicationsViewModel(
    repository: RecruitmentRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedStatus = MutableStateFlow<JobApplicationStatus?>(null)

    private val applicationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeApplicantApplications(user.userId)
    }

    val uiState: StateFlow<MyJobApplicationsUiState> = combine(
        applicationsFlow,
        searchQuery,
        selectedStatus
    ) { apps, query, status ->
        MyJobApplicationsUiState(
            isLoading = false,
            applications = apps,
            searchQuery = query,
            selectedStatus = status
        )
    }.catch { err ->
        emit(
            MyJobApplicationsUiState(
                isLoading = false,
                errorMessage = err.message ?: "Unable to load your job applications."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MyJobApplicationsUiState(isLoading = true)
    )

    fun updateSearchQuery(value: String) {
        searchQuery.value = value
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
                return MyJobApplicationsViewModel(repository, sessionManager) as T
            }
        }
    }
}

data class JobApplicationDetailUiState(
    val isLoading: Boolean = true,
    val application: JobApplicationDetail? = null,
    val isBusy: Boolean = false,
    val statusBanner: String? = null,
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class JobApplicationDetailViewModel(
    private val applicationId: Long,
    private val repository: RecruitmentRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val busy = MutableStateFlow(false)
    private val banner = MutableStateFlow<String?>(null)
    private val error = MutableStateFlow<String?>(null)

    private val applicationFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null) {
            flowOf(null)
        } else {
            repository.observeApplicantApplicationDetail(applicationId, user.userId)
        }
    }

    val uiState: StateFlow<JobApplicationDetailUiState> = combine(
        applicationFlow,
        busy,
        banner,
        error
    ) { app, isBusy, bannerMsg, errMsg ->
        JobApplicationDetailUiState(
            isLoading = false,
            application = app,
            isBusy = isBusy,
            statusBanner = bannerMsg,
            errorMessage = errMsg ?: if (app == null) "Application not found or belongs to another account." else null
        )
    }.catch { err ->
        emit(
            JobApplicationDetailUiState(
                isLoading = false,
                errorMessage = err.message ?: "Unable to load application."
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JobApplicationDetailUiState(isLoading = true)
    )

    fun uploadAdditionalDocument(uri: Uri, documentType: RecruitmentDocumentType) {
        val userId = sessionManager.currentUser.value?.userId ?: return
        busy.value = true
        error.value = null
        banner.value = null
        viewModelScope.launch {
            val stored = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedRecruitmentDocumentToManagedStorage(uri)
            }
            when (stored) {
                is StoredAttachmentResult.Success -> {
                    when (val result = repository.uploadDocumentForApplicant(
                        applicationId = applicationId,
                        applicantUserId = userId,
                        document = StagedRecruitmentDocumentDraft(
                            documentType = documentType,
                            fileName = stored.fileName,
                            relativeStoragePath = stored.relativeStoragePath,
                            mimeType = stored.mimeType,
                            fileSizeBytes = stored.fileSizeBytes
                        )
                    )) {
                        is RecruitmentActionResult.Success -> banner.value = result.message
                        is RecruitmentActionResult.ValidationError -> error.value = result.message
                        is RecruitmentActionResult.AccessDenied -> error.value = result.message
                    }
                }
                is StoredAttachmentResult.ValidationError -> {
                    error.value = stored.message
                }
            }
            busy.value = false
        }
    }

    fun deleteDraftDocument(documentId: Long) {
        val user = sessionManager.currentUser.value ?: return
        if (!MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            error.value = "Only active Candidate or Citizen owners may remove draft documents."
            return
        }
        busy.value = true
        error.value = null
        banner.value = null
        viewModelScope.launch {
            when (val result = repository.deleteDraftDocument(documentId, user.userId)) {
                is RecruitmentActionResult.Success -> banner.value = result.message
                is RecruitmentActionResult.ValidationError -> error.value = result.message
                is RecruitmentActionResult.AccessDenied -> error.value = result.message
            }
            busy.value = false
        }
    }

    fun withdrawApplication(reason: String) {
        val user = sessionManager.currentUser.value ?: return
        if (!MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            error.value = "Only active Candidate or Citizen owners may withdraw applications."
            return
        }
        busy.value = true
        error.value = null
        banner.value = null
        viewModelScope.launch {
            when (val result = repository.withdrawApplication(applicationId, user.userId, reason)) {
                is RecruitmentActionResult.Success -> banner.value = result.message
                is RecruitmentActionResult.ValidationError -> error.value = result.message
                is RecruitmentActionResult.AccessDenied -> error.value = result.message
            }
            busy.value = false
        }
    }

    fun respondToInterviewInvitation(
        interviewId: Long,
        responseStatus: InterviewCandidateResponseStatus,
        notes: String?
    ) {
        val user = sessionManager.currentUser.value ?: return
        if (!MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            error.value = "Only active Candidate or Citizen owners may respond to interviews."
            return
        }
        busy.value = true
        error.value = null
        banner.value = null
        viewModelScope.launch {
            when (val result = repository.respondToInterviewInvitation(interviewId, user.userId, responseStatus, notes)) {
                is RecruitmentActionResult.Success -> banner.value = result.message
                is RecruitmentActionResult.ValidationError -> error.value = result.message
                is RecruitmentActionResult.AccessDenied -> error.value = result.message
            }
            busy.value = false
        }
    }

    fun respondToAppointmentOffer(accept: Boolean, notes: String?) {
        val user = sessionManager.currentUser.value ?: return
        if (!MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
            error.value = "Only active Candidate or Citizen owners may respond to appointment offers."
            return
        }
        busy.value = true
        error.value = null
        banner.value = null
        viewModelScope.launch {
            when (val result = repository.respondToAppointmentOffer(applicationId, user.userId, accept, notes)) {
                is RecruitmentActionResult.Success -> banner.value = result.message
                is RecruitmentActionResult.ValidationError -> error.value = result.message
                is RecruitmentActionResult.AccessDenied -> error.value = result.message
            }
            busy.value = false
        }
    }

    companion object {
        fun provideFactory(
            applicationId: Long,
            repository: RecruitmentRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return JobApplicationDetailViewModel(
                    applicationId = applicationId,
                    repository = repository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class CandidatePortalUiState(
    val candidateProfile: CandidateProfile? = null,
    val unreadNotificationsCount: Int = 0,
    val recentNotifications: List<UserNotificationDetail> = emptyList(),
    val accessDeniedMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CandidatePortalViewModel(
    recruitmentRepository: RecruitmentRepository,
    notificationRepository: NotificationRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val profileFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null || !MsmpAccessControl.hasPermission(user, "DASHBOARD_CANDIDATE_VIEW")) {
            flowOf(null)
        } else {
            recruitmentRepository.observeCandidateProfile(user.userId)
        }
    }
    private val unreadFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null || !MsmpAccessControl.hasPermission(user, "DASHBOARD_CANDIDATE_VIEW")) {
            flowOf(0)
        } else {
            notificationRepository.observeUnreadCount(user.userId)
        }
    }
    private val notificationsFlow = sessionManager.currentUser.flatMapLatest { user ->
        if (user == null || !MsmpAccessControl.hasPermission(user, "DASHBOARD_CANDIDATE_VIEW")) {
            flowOf(emptyList())
        } else {
            notificationRepository.observeNotificationsForUser(user.userId)
        }
    }

    val uiState: StateFlow<CandidatePortalUiState> = combine(
        sessionManager.currentUser,
        profileFlow,
        unreadFlow,
        notificationsFlow
    ) { user, profile, unread, notifications ->
        val deniedMsg = if (user == null || !MsmpAccessControl.hasPermission(user, "DASHBOARD_CANDIDATE_VIEW")) {
            "Candidate workspace requires an active Candidate account."
        } else {
            null
        }
        CandidatePortalUiState(
            candidateProfile = profile,
            unreadNotificationsCount = unread,
            recentNotifications = notifications.take(3),
            accessDeniedMessage = deniedMsg
        )
    }.catch {
        emit(CandidatePortalUiState())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CandidatePortalUiState()
    )

    companion object {
        fun provideFactory(
            recruitmentRepository: RecruitmentRepository,
            notificationRepository: NotificationRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CandidatePortalViewModel(
                    recruitmentRepository = recruitmentRepository,
                    notificationRepository = notificationRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class CandidateProfileUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val accessDeniedMessage: String? = null,
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phoneNumber: String = "",
    val nationalIdNumber: String = "",
    val residentialAddress: String = "",
    val preferredCityOrWard: String = "",
    val professionalSummary: String = "",
    val highestQualificationSummary: String = "",
    val yearsExperienceText: String = "0",
    val qualifications: List<ApplicantQualification> = emptyList(),
    val employmentHistory: List<ApplicantEmploymentHistory> = emptyList(),
    val skills: List<ApplicantSkill> = emptyList(),
    val licences: List<CandidateLicence> = emptyList(),
    val statusMessage: String? = null,
    val errorMessage: String? = null
)

class CandidateProfileViewModel(
    private val repository: RecruitmentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CandidateProfileUiState(isLoading = true))
    val uiState: StateFlow<CandidateProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null || !MsmpAccessControl.hasPermission(user, "HR_APPLICATION_SUBMIT")) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        accessDeniedMessage = "Only active Candidate or Citizen accounts may manage a candidate profile."
                    )
                }
                return@launch
            }
            val saved = repository.observeCandidateProfile(user.userId).first()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    email = saved?.email ?: user.email,
                    firstName = saved?.firstName ?: user.firstName,
                    lastName = saved?.lastName ?: user.lastName,
                    phoneNumber = saved?.phoneNumber ?: user.phoneNumber,
                    nationalIdNumber = saved?.nationalIdNumber ?: user.nationalIdNumber.orEmpty(),
                    residentialAddress = saved?.residentialAddress.orEmpty(),
                    preferredCityOrWard = saved?.preferredCityOrWard.orEmpty(),
                    professionalSummary = saved?.professionalSummary.orEmpty(),
                    highestQualificationSummary = saved?.highestQualificationSummary.orEmpty(),
                    yearsExperienceText = (saved?.yearsExperienceTotal ?: 0).toString(),
                    qualifications = saved?.qualifications ?: emptyList(),
                    employmentHistory = saved?.employmentHistory ?: emptyList(),
                    skills = saved?.skills ?: emptyList(),
                    licences = saved?.licences ?: emptyList()
                )
            }
        }
    }

    fun updateFirstName(v: String) = _uiState.update { it.copy(firstName = v, errorMessage = null, statusMessage = null) }
    fun updateLastName(v: String) = _uiState.update { it.copy(lastName = v, errorMessage = null, statusMessage = null) }
    fun updatePhoneNumber(v: String) = _uiState.update { it.copy(phoneNumber = v, errorMessage = null, statusMessage = null) }
    fun updateNationalIdNumber(v: String) = _uiState.update { it.copy(nationalIdNumber = v, errorMessage = null, statusMessage = null) }
    fun updateResidentialAddress(v: String) = _uiState.update { it.copy(residentialAddress = v, errorMessage = null, statusMessage = null) }
    fun updatePreferredCityOrWard(v: String) = _uiState.update { it.copy(preferredCityOrWard = v, errorMessage = null, statusMessage = null) }
    fun updateHighestQualificationSummary(v: String) = _uiState.update { it.copy(highestQualificationSummary = v, errorMessage = null, statusMessage = null) }
    fun updateYearsExperience(v: String) = _uiState.update { it.copy(yearsExperienceText = v, errorMessage = null, statusMessage = null) }
    fun updateProfessionalSummary(v: String) = _uiState.update { it.copy(professionalSummary = v, errorMessage = null, statusMessage = null) }

    fun addQualification(item: ApplicantQualification) =
        _uiState.update { it.copy(qualifications = it.qualifications + item, statusMessage = null, errorMessage = null) }

    fun removeQualification(index: Int) =
        _uiState.update { it.copy(qualifications = it.qualifications.filterIndexed { i, _ -> i != index }, statusMessage = null) }

    fun addEmploymentHistory(item: ApplicantEmploymentHistory) =
        _uiState.update { it.copy(employmentHistory = it.employmentHistory + item, statusMessage = null, errorMessage = null) }

    fun removeEmploymentHistory(index: Int) =
        _uiState.update { it.copy(employmentHistory = it.employmentHistory.filterIndexed { i, _ -> i != index }, statusMessage = null) }

    fun addSkill(item: ApplicantSkill) =
        _uiState.update { it.copy(skills = it.skills + item, statusMessage = null, errorMessage = null) }

    fun removeSkill(index: Int) =
        _uiState.update { it.copy(skills = it.skills.filterIndexed { i, _ -> i != index }, statusMessage = null) }

    fun addLicence(item: CandidateLicence) =
        _uiState.update { it.copy(licences = it.licences + item, statusMessage = null, errorMessage = null) }

    fun removeLicence(index: Int) =
        _uiState.update { it.copy(licences = it.licences.filterIndexed { i, _ -> i != index }, statusMessage = null) }

    fun saveProfile() {
        val userId = sessionManager.currentUser.value?.userId ?: return
        val s = _uiState.value
        val years = s.yearsExperienceText.trim().toIntOrNull()
        if (years == null || years < 0) {
            _uiState.update { it.copy(errorMessage = "Total years of experience must be a valid non-negative number.") }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null, statusMessage = null) }
        viewModelScope.launch {
            val result = repository.saveCandidateProfile(
                userId = userId,
                input = SaveCandidateProfileInput(
                    firstName = s.firstName,
                    lastName = s.lastName,
                    phoneNumber = s.phoneNumber,
                    nationalIdNumber = s.nationalIdNumber.takeIf { it.isNotBlank() },
                    residentialAddress = s.residentialAddress,
                    preferredCityOrWard = s.preferredCityOrWard,
                    professionalSummary = s.professionalSummary,
                    highestQualificationSummary = s.highestQualificationSummary,
                    yearsExperienceTotal = years,
                    qualifications = s.qualifications,
                    employmentHistory = s.employmentHistory,
                    skills = s.skills,
                    licences = s.licences
                )
            )
            when (result) {
                is RecruitmentActionResult.Success ->
                    _uiState.update { it.copy(isSaving = false, statusMessage = result.message) }
                is RecruitmentActionResult.ValidationError ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
                is RecruitmentActionResult.AccessDenied ->
                    _uiState.update { it.copy(isSaving = false, errorMessage = result.message) }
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
                return CandidateProfileViewModel(repository, sessionManager) as T
            }
        }
    }
}
