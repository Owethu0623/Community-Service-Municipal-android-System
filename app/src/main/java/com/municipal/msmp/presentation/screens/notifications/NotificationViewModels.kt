package com.municipal.msmp.presentation.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.NotificationActionResult
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPreferenceItem
import com.municipal.msmp.domain.model.UserNotificationDetail
import com.municipal.msmp.domain.repository.NotificationRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotificationCentreUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val userFullName: String = "",
    val notifications: List<UserNotificationDetail> = emptyList(),
    val unreadCount: Int = 0,
    val selectedCategory: NotificationCategory? = null,
    val unreadOnly: Boolean = false,
    val searchQuery: String = ""
) {
    val filteredNotifications: List<UserNotificationDetail>
        get() = notifications.filter { item ->
            val matchesCat = selectedCategory == null || item.category == selectedCategory
            val matchesUnread = !unreadOnly || !item.isRead
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.message.contains(q, ignoreCase = true) ||
                item.category.displayName.contains(q, ignoreCase = true)
            matchesCat && matchesUnread && matchesQuery
        }
}

class NotificationCentreViewModel(
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationCentreUiState())
    val uiState: StateFlow<NotificationCentreUiState> = _uiState.asStateFlow()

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
                            errorMessage = "Please sign in to access your Notification Centre."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = true,
                            errorMessage = null,
                            userFullName = user.fullName
                        )
                    }
                    subscribeNotifications(user.userId)
                }
            }
        }
    }

    private fun subscribeNotifications(userId: Long) {
        collectionJob = viewModelScope.launch {
            combine(
                notificationRepository.observeNotificationsForUser(userId),
                notificationRepository.observeUnreadCount(userId)
            ) { items, unread ->
                items to unread
            }.catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load local notifications."
                    )
                }
            }.collect { (items, unread) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        notifications = items,
                        unreadCount = unread
                    )
                }
            }
        }
    }

    fun selectCategory(category: NotificationCategory?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun toggleUnreadOnly(unreadOnly: Boolean) {
        _uiState.update { it.copy(unreadOnly = unreadOnly) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun markAsRead(notificationId: Long) {
        val userId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            when (val result = notificationRepository.markNotificationAsRead(notificationId, userId)) {
                is NotificationActionResult.Success -> _uiState.update { it.copy(statusMessage = null) }
                is NotificationActionResult.AccessDenied -> _uiState.update { it.copy(errorMessage = result.message) }
                is NotificationActionResult.NotFound -> _uiState.update { it.copy(errorMessage = result.message) }
                is NotificationActionResult.ValidationError -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun markAllAsRead() {
        val userId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            when (val result = notificationRepository.markAllNotificationsAsRead(userId)) {
                is NotificationActionResult.Success -> _uiState.update { it.copy(statusMessage = result.message) }
                is NotificationActionResult.AccessDenied -> _uiState.update { it.copy(errorMessage = result.message) }
                is NotificationActionResult.NotFound -> _uiState.update { it.copy(errorMessage = result.message) }
                is NotificationActionResult.ValidationError -> _uiState.update { it.copy(errorMessage = result.message) }
            }
        }
    }

    fun clearStatus() {
        _uiState.update { it.copy(statusMessage = null, errorMessage = null) }
    }

    companion object {
        fun provideFactory(
            notificationRepository: NotificationRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotificationCentreViewModel(notificationRepository, sessionManager) as T
            }
        }
    }
}

data class NotificationDetailUiState(
    val isLoading: Boolean = true,
    val notification: UserNotificationDetail? = null,
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class NotificationDetailViewModel(
    private val notificationId: Long,
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationDetailUiState())
    val uiState: StateFlow<NotificationDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Please sign in to inspect notifications."
                    )
                }
                return@launch
            }

            notificationRepository.observeNotificationDetail(notificationId, user.userId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load notification details."
                        )
                    }
                }
                .collect { detail ->
                    if (detail == null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                notification = null,
                                errorMessage = "Notification not found or access restricted to its owning user."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                notification = detail,
                                errorMessage = null
                            )
                        }
                        if (!detail.isRead) {
                            notificationRepository.markNotificationAsRead(detail.notificationId, user.userId)
                        }
                    }
                }
        }
    }

    fun markAsRead() {
        val userId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            when (val res = notificationRepository.markNotificationAsRead(notificationId, userId)) {
                is NotificationActionResult.Success -> _uiState.update { it.copy(statusMessage = res.message) }
                is NotificationActionResult.AccessDenied -> _uiState.update { it.copy(errorMessage = res.message) }
                is NotificationActionResult.NotFound -> _uiState.update { it.copy(errorMessage = res.message) }
                is NotificationActionResult.ValidationError -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            notificationId: Long,
            notificationRepository: NotificationRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotificationDetailViewModel(notificationId, notificationRepository, sessionManager) as T
            }
        }
    }
}

data class NotificationPreferencesUiState(
    val isLoading: Boolean = true,
    val preferences: List<NotificationPreferenceItem> = emptyList(),
    val errorMessage: String? = null,
    val statusMessage: String? = null
)

class NotificationPreferencesViewModel(
    private val notificationRepository: NotificationRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationPreferencesUiState())
    val uiState: StateFlow<NotificationPreferencesUiState> = _uiState.asStateFlow()

    init {
        observePreferences()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            val user = sessionManager.currentUser.value
            if (user == null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Please sign in to manage notification preferences."
                    )
                }
                return@launch
            }
            notificationRepository.observePreferencesForUser(user.userId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load preferences."
                        )
                    }
                }
                .collect { items ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            preferences = items,
                            errorMessage = null
                        )
                    }
                }
        }
    }

    fun updateCategoryPreference(
        category: NotificationCategory,
        inAppEnabled: Boolean,
        digestSummaryEnabled: Boolean,
        urgentOnly: Boolean
    ) {
        val userId = sessionManager.currentUser.value?.userId ?: return
        viewModelScope.launch {
            when (
                val res = notificationRepository.updatePreference(
                    actingUserId = userId,
                    category = category,
                    inAppEnabled = inAppEnabled,
                    digestSummaryEnabled = digestSummaryEnabled,
                    urgentOnly = urgentOnly
                )
            ) {
                is NotificationActionResult.Success -> _uiState.update { it.copy(statusMessage = res.message, errorMessage = null) }
                is NotificationActionResult.AccessDenied -> _uiState.update { it.copy(errorMessage = res.message) }
                is NotificationActionResult.NotFound -> _uiState.update { it.copy(errorMessage = res.message) }
                is NotificationActionResult.ValidationError -> _uiState.update { it.copy(errorMessage = res.message) }
            }
        }
    }

    companion object {
        fun provideFactory(
            notificationRepository: NotificationRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NotificationPreferencesViewModel(notificationRepository, sessionManager) as T
            }
        }
    }
}
