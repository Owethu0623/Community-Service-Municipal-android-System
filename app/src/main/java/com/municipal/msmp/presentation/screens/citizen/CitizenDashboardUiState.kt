package com.municipal.msmp.presentation.screens.citizen

import com.municipal.msmp.domain.model.AnnouncementCategory
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.domain.model.CitizenStatMetric
import com.municipal.msmp.domain.model.PublicAnnouncement

enum class CitizenPortalTab(val label: String) {
    HOME("Home"),
    SERVICES("Services"),
    ACTIVITY("My Activity"),
    NOTIFICATIONS("Notifications"),
    PROFILE("Profile")
}

data class CitizenDashboardUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val selectedTab: CitizenPortalTab = CitizenPortalTab.HOME,
    val citizenDisplayName: String = "",
    val citizenFirstName: String = "",
    val citizenEmail: String = "",
    val citizenInitials: String = "CT",
    val currentDateLabel: String = "",
    val accountStatusLabel: String = "",
    val stats: List<CitizenStatMetric> = emptyList(),
    val shortcuts: List<CitizenServiceShortcut> = emptyList(),
    val recentActivity: List<CitizenActivityItem> = emptyList(),
    val selectedActivityFilter: CitizenActivityType? = null,
    val announcements: List<PublicAnnouncement> = emptyList(),
    val selectedAnnouncementCategory: AnnouncementCategory? = null,
    val notifications: List<CitizenNotificationItem> = emptyList(),
    val showUnreadNotificationsOnly: Boolean = false,
    val unreadNotificationCount: Int = 0,
    val selectedActivityForDetail: CitizenActivityItem? = null,
    val selectedAnnouncementForDetail: PublicAnnouncement? = null,
    val rememberSignInEnabled: Boolean = false
)
