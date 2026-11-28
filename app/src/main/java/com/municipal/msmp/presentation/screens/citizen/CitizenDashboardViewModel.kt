package com.municipal.msmp.presentation.screens.citizen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AnnouncementCategory
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.domain.model.PublicAnnouncement
import com.municipal.msmp.domain.model.extractCitizenInitials
import com.municipal.msmp.domain.repository.CitizenDashboardRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class CitizenDashboardViewModel(
    private val citizenDashboardRepository: CitizenDashboardRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CitizenDashboardUiState(
            currentDateLabel = formatCurrentDate(),
            rememberSignInEnabled = citizenDashboardRepository.isRememberSignInEnabled()
        )
    )
    val uiState: StateFlow<CitizenDashboardUiState> = _uiState.asStateFlow()

    private var snapshotCollectionJob: Job? = null

    init {
        observeActiveCitizenSession()
    }

    private fun observeActiveCitizenSession() {
        viewModelScope.launch {
            sessionManager.currentUser.collect { sessionUser ->
                if (sessionUser == null) {
                    snapshotCollectionJob?.cancel()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "No active citizen session found. Please sign in again."
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            citizenDisplayName = sessionUser.fullName.ifBlank { sessionUser.email },
                            citizenFirstName = sessionUser.firstName.ifBlank {
                                sessionUser.fullName.substringBefore(' ', "Citizen")
                            },
                            citizenEmail = sessionUser.email,
                            citizenInitials = extractCitizenInitials(
                                firstName = sessionUser.firstName,
                                lastName = sessionUser.lastName,
                                fullName = sessionUser.fullName
                            ),
                            accountStatusLabel = sessionUser.accountStatus.displayName,
                            currentDateLabel = formatCurrentDate(),
                            rememberSignInEnabled = citizenDashboardRepository.isRememberSignInEnabled(),
                            errorMessage = null
                        )
                    }
                    subscribeToDashboardSnapshot(sessionUser.userId)
                }
            }
        }
    }

    private fun subscribeToDashboardSnapshot(userId: Long) {
        snapshotCollectionJob?.cancel()
        snapshotCollectionJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            citizenDashboardRepository.observeDashboardSnapshot(userId)
                .catch { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Unable to load dashboard records."
                        )
                    }
                }
                .collect { snapshot ->
                    val activeSession = sessionManager.currentUser.value
                    val resolvedCitizen = activeSession ?: snapshot.citizen
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = null,
                            citizenDisplayName = resolvedCitizen?.fullName ?: state.citizenDisplayName,
                            citizenFirstName = resolvedCitizen?.firstName ?: state.citizenFirstName,
                            citizenEmail = resolvedCitizen?.email ?: state.citizenEmail,
                            citizenInitials = if (resolvedCitizen != null) {
                                extractCitizenInitials(
                                    firstName = resolvedCitizen.firstName,
                                    lastName = resolvedCitizen.lastName,
                                    fullName = resolvedCitizen.fullName
                                )
                            } else {
                                state.citizenInitials
                            },
                            accountStatusLabel = resolvedCitizen?.accountStatus?.displayName
                                ?: state.accountStatusLabel,
                            stats = snapshot.stats,
                            shortcuts = snapshot.shortcuts,
                            recentActivity = snapshot.recentActivity,
                            announcements = snapshot.announcements,
                            notifications = snapshot.notifications,
                            unreadNotificationCount = snapshot.unreadNotificationCount
                        )
                    }
                }
        }
    }

    fun refresh() {
        val userId = sessionManager.currentUser.value?.userId ?: return
        subscribeToDashboardSnapshot(userId)
    }

    fun selectTab(tab: CitizenPortalTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectActivityFilter(type: CitizenActivityType?) {
        _uiState.update { it.copy(selectedActivityFilter = type) }
    }

    fun selectAnnouncementCategory(category: AnnouncementCategory?) {
        _uiState.update { it.copy(selectedAnnouncementCategory = category) }
    }

    fun toggleUnreadNotificationsFilter(unreadOnly: Boolean) {
        _uiState.update { it.copy(showUnreadNotificationsOnly = unreadOnly) }
    }

    fun onActivitySelected(item: CitizenActivityItem) {
        _uiState.update { it.copy(selectedActivityForDetail = item) }
    }

    fun dismissActivityDetail() {
        _uiState.update { it.copy(selectedActivityForDetail = null) }
    }

    fun onAnnouncementSelected(announcement: PublicAnnouncement) {
        _uiState.update { it.copy(selectedAnnouncementForDetail = announcement) }
    }

    fun dismissAnnouncementDetail() {
        _uiState.update { it.copy(selectedAnnouncementForDetail = null) }
    }

    fun onNotificationClicked(notification: CitizenNotificationItem) {
        if (!notification.isRead) {
            viewModelScope.launch {
                citizenDashboardRepository.markNotificationAsRead(notification.id)
            }
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            citizenDashboardRepository.markAllNotificationsAsRead()
        }
    }

    fun updateRememberSignInPreference(enabled: Boolean) {
        val current = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            citizenDashboardRepository.updateRememberSignInPreference(
                enabled = enabled,
                email = current.email,
                sessionToken = if (enabled) current.sessionToken else null
            )
            _uiState.update { it.copy(rememberSignInEnabled = enabled) }
        }
    }

    private fun formatCurrentDate(): String =
        DateFormat.getDateInstance(DateFormat.FULL).format(Date())

    companion object {
        fun provideFactory(
            citizenDashboardRepository: CitizenDashboardRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CitizenDashboardViewModel(
                    citizenDashboardRepository = citizenDashboardRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
