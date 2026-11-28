package com.municipal.msmp.presentation.screens.documents

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.DocumentAccessLevel
import com.municipal.msmp.domain.model.DocumentActionResult
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.DocumentCategorySummary
import com.municipal.msmp.domain.model.DocumentConfidentialityLevel
import com.municipal.msmp.domain.model.GrantDocumentAccessInput
import com.municipal.msmp.domain.model.LinkedModuleAttachmentItem
import com.municipal.msmp.domain.model.ManagedDocumentDetail
import com.municipal.msmp.domain.model.UploadDocumentInput
import com.municipal.msmp.domain.model.UploadDocumentVersionInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.DocumentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class DocumentCentreSection(val label: String) {
    MANAGED_DOCUMENTS("Managed Vault"),
    LINKED_ATTACHMENTS("Module Attachments")
}

data class DocumentCentreUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userFullName: String = "",
    val primaryRoleLabel: String = "",
    val isStaffUser: Boolean = false,
    val categories: List<DocumentCategorySummary> = emptyList(),
    val documents: List<ManagedDocumentDetail> = emptyList(),
    val linkedAttachments: List<LinkedModuleAttachmentItem> = emptyList(),
    val selectedSection: DocumentCentreSection = DocumentCentreSection.MANAGED_DOCUMENTS,
    val selectedCategory: DocumentCategoryCode? = null,
    val searchQuery: String = ""
) {
    val filteredDocuments: List<ManagedDocumentDetail>
        get() = documents.filter { doc ->
            val matchesCat = selectedCategory == null || doc.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                doc.title.contains(q, ignoreCase = true) ||
                doc.documentReference.contains(q, ignoreCase = true) ||
                doc.description.contains(q, ignoreCase = true) ||
                (doc.latestVersion?.fileName?.contains(q, ignoreCase = true) == true)
            matchesCat && matchesQuery
        }

    val filteredLinkedAttachments: List<LinkedModuleAttachmentItem>
        get() = linkedAttachments.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.documentLabel.contains(q, ignoreCase = true) ||
                item.fileName.contains(q, ignoreCase = true) ||
                item.sourceReference.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
}

class DocumentCentreViewModel(
    private val documentRepository: DocumentRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentCentreUiState())
    val uiState: StateFlow<DocumentCentreUiState> = _uiState.asStateFlow()

    private var collectionJob: Job? = null

    init {
        observeUser()
    }

    private fun observeUser() {
        viewModelScope.launch {
            sessionManager.currentUser.collect { user ->
                collectionJob?.cancel()
                if (user == null) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Please sign in to access the Document Centre."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = null,
                            userFullName = user.fullName,
                            primaryRoleLabel = user.primaryRole.displayName,
                            isStaffUser = user.roles.any { role -> role.isEmployeeRole }
                        )
                    }
                    subscribeToDocuments(user)
                }
            }
        }
    }

    private fun subscribeToDocuments(user: com.municipal.msmp.domain.model.AuthenticatedUser) {
        collectionJob = viewModelScope.launch {
            val linked = runCatching {
                documentRepository.getAccessibleLinkedModuleAttachments(user)
            }.getOrDefault(emptyList())

            combine(
                documentRepository.observeCategories(),
                documentRepository.observeAccessibleDocuments(user)
            ) { cats, docs ->
                cats to docs
            }.catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load Document Centre."
                    )
                }
            }.collect { (cats, docs) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        categories = cats,
                        documents = docs,
                        linkedAttachments = linked
                    )
                }
            }
        }
    }

    fun refresh() {
        val user = sessionManager.currentUser.value ?: return
        collectionJob?.cancel()
        subscribeToDocuments(user)
    }

    fun selectSection(section: DocumentCentreSection) {
        _uiState.update { it.copy(selectedSection = section) }
    }

    fun selectCategory(category: DocumentCategoryCode?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    companion object {
        fun provideFactory(
            documentRepository: DocumentRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DocumentCentreViewModel(documentRepository, sessionManager) as T
            }
        }
    }
}

data class StagedManagedDocumentFile(
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long
)

data class UploadDocumentUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isStaffUser: Boolean = false,
    val availableCategories: List<DocumentCategorySummary> = emptyList(),
    val selectedCategory: DocumentCategoryCode = DocumentCategoryCode.IDENTITY,
    val allowedConfidentialityLevels: List<DocumentConfidentialityLevel> = listOf(
        DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
        DocumentConfidentialityLevel.ROLE_RESTRICTED
    ),
    val selectedConfidentiality: DocumentConfidentialityLevel = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
    val title: String = "",
    val description: String = "",
    val changeNotes: String = "",
    val stagedFile: StagedManagedDocumentFile? = null,
    val errorMessage: String? = null,
    val createdDocumentId: Long? = null
)

class UploadDocumentViewModel(
    initialCategoryCode: DocumentCategoryCode?,
    private val documentRepository: DocumentRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        UploadDocumentUiState(
            selectedCategory = initialCategoryCode ?: DocumentCategoryCode.IDENTITY
        )
    )
    val uiState: StateFlow<UploadDocumentUiState> = _uiState.asStateFlow()

    init {
        loadEligibleCategories()
    }

    private fun loadEligibleCategories() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Please sign in to upload documents."
                    )
                }
                return@launch
            }
            val isStaff = user.roles.any { it.isEmployeeRole }
            val allowedLevels = if (isStaff) {
                DocumentConfidentialityLevel.entries
            } else {
                listOf(
                    DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                    DocumentConfidentialityLevel.ROLE_RESTRICTED
                )
            }

            documentRepository.observeCategories().collect { allCategories ->
                val eligible = if (isStaff) allCategories else allCategories.filter { it.citizenUploadAllowed }
                val currentSelection = eligible.firstOrNull { it.categoryCode == _uiState.value.selectedCategory }
                    ?: eligible.firstOrNull()
                val defaultLevel = currentSelection?.defaultConfidentiality
                    ?.takeIf { allowedLevels.contains(it) }
                    ?: DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isStaffUser = isStaff,
                        availableCategories = eligible,
                        selectedCategory = currentSelection?.categoryCode ?: DocumentCategoryCode.IDENTITY,
                        allowedConfidentialityLevels = allowedLevels,
                        selectedConfidentiality = defaultLevel
                    )
                }
            }
        }
    }

    fun selectCategory(code: DocumentCategoryCode) {
        val cat = _uiState.value.availableCategories.firstOrNull { it.categoryCode == code }
        val allowed = _uiState.value.allowedConfidentialityLevels
        val recommended = cat?.defaultConfidentiality?.takeIf { allowed.contains(it) }
            ?: DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY
        _uiState.update {
            it.copy(
                selectedCategory = code,
                selectedConfidentiality = recommended,
                errorMessage = null
            )
        }
    }

    fun selectConfidentiality(level: DocumentConfidentialityLevel) {
        _uiState.update { it.copy(selectedConfidentiality = level, errorMessage = null) }
    }

    fun updateTitle(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun updateDescription(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun updateChangeNotes(value: String) {
        _uiState.update { it.copy(changeNotes = value) }
    }

    fun attachPickedDocument(uri: Uri) {
        viewModelScope.launch {
            val copyResult = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedDocumentToManagedStorage(uri)
            }
            when (copyResult) {
                is StoredAttachmentResult.Success -> {
                    // Remove previously staged unpersisted file if replaced
                    _uiState.value.stagedFile?.let { previous ->
                        withContext(Dispatchers.IO) {
                            attachmentStorageManager.deleteManagedFile(previous.relativeStoragePath)
                        }
                    }
                    _uiState.update { state ->
                        state.copy(
                            stagedFile = StagedManagedDocumentFile(
                                fileName = copyResult.fileName,
                                relativeStoragePath = copyResult.relativeStoragePath,
                                mimeType = copyResult.mimeType,
                                fileSizeBytes = copyResult.fileSizeBytes
                            ),
                            title = if (state.title.isBlank()) {
                                copyResult.fileName.substringBeforeLast('.')
                            } else {
                                state.title
                            },
                            errorMessage = null
                        )
                    }
                }

                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(errorMessage = copyResult.message) }
                }
            }
        }
    }

    fun submitDocument() {
        val user = sessionManager.currentUser.value ?: return
        val current = _uiState.value
        val file = current.stagedFile
        if (file == null) {
            _uiState.update { it.copy(errorMessage = "Please select a document file (PDF, JPG, PNG, WEBP, or TXT).") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            val result = documentRepository.uploadNewDocument(
                actingUser = user,
                input = UploadDocumentInput(
                    categoryCode = current.selectedCategory,
                    title = current.title,
                    description = current.description,
                    confidentiality = current.selectedConfidentiality,
                    fileName = file.fileName,
                    relativeStoragePath = file.relativeStoragePath,
                    mimeType = file.mimeType,
                    fileSizeBytes = file.fileSizeBytes,
                    changeNotes = current.changeNotes
                )
            )
            when (result) {
                is DocumentActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            createdDocumentId = result.documentId
                        )
                    }
                }

                is DocumentActionResult.AccessDenied -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }

                is DocumentActionResult.NotFound -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }

                is DocumentActionResult.ValidationError -> _uiState.update {
                    it.copy(isSaving = false, errorMessage = result.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            initialCategoryCode: DocumentCategoryCode?,
            documentRepository: DocumentRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UploadDocumentViewModel(
                    initialCategoryCode = initialCategoryCode,
                    documentRepository = documentRepository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}

data class DocumentDetailUiState(
    val isLoading: Boolean = true,
    val isWorking: Boolean = false,
    val document: ManagedDocumentDetail? = null,
    val fileExistsLocally: Boolean = false,
    val textPreviewSnippet: String? = null,
    val versionNotes: String = "",
    val grantEmailInput: String = "",
    val grantRoleSelection: UserRoleType? = null,
    val grantAccessLevel: DocumentAccessLevel = DocumentAccessLevel.VIEW,
    val grantNotes: String = "",
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val isArchivedSuccess: Boolean = false
)

class DocumentDetailViewModel(
    private val documentId: Long,
    private val documentRepository: DocumentRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocumentDetailUiState())
    val uiState: StateFlow<DocumentDetailUiState> = _uiState.asStateFlow()

    init {
        observeDetail()
    }

    private fun observeDetail() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Please sign in to inspect documents."
                    )
                }
                return@launch
            }

            documentRepository.observeAccessibleDocumentDetail(documentId, user)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load document."
                        )
                    }
                }
                .collect { detail ->
                    if (detail == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                document = null,
                                errorMessage = "Document not found or access restricted by confidentiality policy."
                            )
                        }
                    } else {
                        val latest = detail.latestVersion
                        val localInfo = withContext(Dispatchers.IO) {
                            val file = latest?.let { attachmentStorageManager.resolveManagedFile(it.relativeStoragePath) }
                            val exists = file != null && file.exists()
                            val snippet = if (exists && file != null && latest.mimeType == "text/plain") {
                                runCatching { file.readText().take(800) }.getOrNull()
                            } else {
                                null
                            }
                            exists to snippet
                        }
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                document = detail,
                                fileExistsLocally = localInfo.first,
                                textPreviewSnippet = localInfo.second,
                                errorMessage = null
                            )
                        }
                    }
                }
        }
    }

    fun updateVersionNotes(value: String) {
        _uiState.update { it.copy(versionNotes = value) }
    }

    fun updateGrantEmail(value: String) {
        _uiState.update { it.copy(grantEmailInput = value, errorMessage = null) }
    }

    fun selectGrantRole(role: UserRoleType?) {
        _uiState.update { it.copy(grantRoleSelection = role, errorMessage = null) }
    }

    fun selectGrantAccessLevel(level: DocumentAccessLevel) {
        _uiState.update { it.copy(grantAccessLevel = level) }
    }

    fun updateGrantNotes(value: String) {
        _uiState.update { it.copy(grantNotes = value) }
    }

    fun uploadNewVersionFromUri(uri: Uri) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, errorMessage = null, statusMessage = null) }
            val copied = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedDocumentToManagedStorage(uri)
            }
            when (copied) {
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(isWorking = false, errorMessage = copied.message) }
                }

                is StoredAttachmentResult.Success -> {
                    val result = documentRepository.uploadDocumentVersion(
                        actingUser = user,
                        input = UploadDocumentVersionInput(
                            documentId = documentId,
                            fileName = copied.fileName,
                            relativeStoragePath = copied.relativeStoragePath,
                            mimeType = copied.mimeType,
                            fileSizeBytes = copied.fileSizeBytes,
                            changeNotes = _uiState.value.versionNotes
                        )
                    )
                    when (result) {
                        is DocumentActionResult.Success -> _uiState.update {
                            it.copy(
                                isWorking = false,
                                versionNotes = "",
                                statusMessage = result.message
                            )
                        }

                        is DocumentActionResult.AccessDenied -> _uiState.update {
                            it.copy(isWorking = false, errorMessage = result.message)
                        }

                        is DocumentActionResult.NotFound -> _uiState.update {
                            it.copy(isWorking = false, errorMessage = result.message)
                        }

                        is DocumentActionResult.ValidationError -> _uiState.update {
                            it.copy(isWorking = false, errorMessage = result.message)
                        }
                    }
                }
            }
        }
    }

    fun grantAccess() {
        val user = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, errorMessage = null, statusMessage = null) }
            val result = documentRepository.grantAccess(
                actingUser = user,
                input = GrantDocumentAccessInput(
                    documentId = documentId,
                    granteeUserEmailOrNull = state.grantEmailInput.takeIf { it.isNotBlank() },
                    granteeRole = state.grantRoleSelection,
                    accessLevel = state.grantAccessLevel,
                    notes = state.grantNotes
                )
            )
            when (result) {
                is DocumentActionResult.Success -> _uiState.update {
                    it.copy(
                        isWorking = false,
                        grantEmailInput = "",
                        grantRoleSelection = null,
                        grantNotes = "",
                        statusMessage = result.message
                    )
                }

                is DocumentActionResult.AccessDenied -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = result.message)
                }

                is DocumentActionResult.NotFound -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = result.message)
                }

                is DocumentActionResult.ValidationError -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = result.message)
                }
            }
        }
    }

    fun revokeAccess(accessId: Long) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, errorMessage = null, statusMessage = null) }
            when (val res = documentRepository.revokeAccess(user, documentId, accessId)) {
                is DocumentActionResult.Success -> _uiState.update {
                    it.copy(isWorking = false, statusMessage = res.message)
                }

                is DocumentActionResult.AccessDenied -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }

                is DocumentActionResult.NotFound -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }

                is DocumentActionResult.ValidationError -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }
            }
        }
    }

    fun archiveDocument() {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isWorking = true, errorMessage = null, statusMessage = null) }
            when (val res = documentRepository.archiveDocument(user, documentId)) {
                is DocumentActionResult.Success -> _uiState.update {
                    it.copy(isWorking = false, isArchivedSuccess = true, statusMessage = res.message)
                }

                is DocumentActionResult.AccessDenied -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }

                is DocumentActionResult.NotFound -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }

                is DocumentActionResult.ValidationError -> _uiState.update {
                    it.copy(isWorking = false, errorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            documentId: Long,
            documentRepository: DocumentRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return DocumentDetailViewModel(
                    documentId = documentId,
                    documentRepository = documentRepository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
