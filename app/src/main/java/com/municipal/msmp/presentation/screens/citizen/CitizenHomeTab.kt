package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.domain.model.PublicAnnouncement
import com.municipal.msmp.presentation.components.CitizenActivityRowCard
import com.municipal.msmp.presentation.components.CitizenInitialsAvatar
import com.municipal.msmp.presentation.components.CitizenServiceShortcutCard
import com.municipal.msmp.presentation.components.CitizenStatCard
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.NotificationPreviewCard
import com.municipal.msmp.presentation.components.PublicAnnouncementCard
import com.municipal.msmp.presentation.components.SectionHeaderRow
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.NavyPrimaryContainer
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun CitizenHomeTab(
    uiState: CitizenDashboardUiState,
    onAvatarClick: () -> Unit,
    onRetryLoad: () -> Unit,
    onShortcutClick: (CitizenServiceShortcut) -> Unit,
    onViewAllServices: () -> Unit,
    onActivityClick: (CitizenActivityItem) -> Unit,
    onViewAllActivity: () -> Unit,
    onAnnouncementClick: (PublicAnnouncement) -> Unit,
    onViewAllAnnouncements: () -> Unit,
    onNotificationClick: (CitizenNotificationItem) -> Unit,
    onViewAllNotifications: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideLayout = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Citizen Welcome Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = NavyPrimary
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = uiState.currentDateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = AccentBlueSoft
                            )
                            Text(
                                text = "Welcome, ${uiState.citizenDisplayName.ifBlank { "Citizen" }}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }

                        CitizenInitialsAvatar(
                            initials = uiState.citizenInitials,
                            size = 46.dp,
                            containerColor = NavyPrimaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            onClick = onAvatarClick
                        )
                    }

                    Text(
                        text = "Access municipal maintenance reporting, facility reservations, public notices, and your registered citizen account from one civic portal.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AccentBlueSoft
                    )
                }
            }

            if (uiState.errorMessage != null) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.ErrorOutline,
                    title = "Dashboard Data Notice",
                    message = uiState.errorMessage,
                    containerColor = ErrorContainer,
                    contentColor = ErrorRed
                )
                MsmpOutlinedButton(
                    text = "Retry Loading Dashboard",
                    onClick = onRetryLoad
                )
            }

            if (uiState.isLoading) {
                MsmpCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Loading citizen records from local Room database...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            // 2. Dashboard Statistics (Room-backed / explicit empty states)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(title = "Service Overview")
                val columns = if (isWideLayout) 4 else 2
                uiState.stats.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { metric ->
                            CitizenStatCard(
                                metric = metric,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 3. Quick Service Access (8 shortcuts)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = "Quick Service Access",
                    actionLabel = "All Services",
                    onActionClick = onViewAllServices
                )

                val shortcutColumns = if (isWideLayout) 3 else 2
                uiState.shortcuts.chunked(shortcutColumns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { shortcut ->
                            CitizenServiceShortcutCard(
                                shortcut = shortcut,
                                onClick = { onShortcutClick(shortcut) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(shortcutColumns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 4. Recent Activity (Room-backed user_account_history + login_attempts)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = "Recent Activity",
                    actionLabel = "My Activity",
                    onActionClick = onViewAllActivity
                )

                if (uiState.recentActivity.isEmpty()) {
                    MsmpCard {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.History,
                            title = "No Municipal Activity Yet",
                            message = "Your recent maintenance requests, facility bookings, complaints, and account events will appear here once recorded.",
                            containerColor = AccentBlueSurface,
                            contentColor = NavyPrimary
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.recentActivity.take(4).forEach { activity ->
                            CitizenActivityRowCard(
                                item = activity,
                                onClick = { onActivityClick(activity) }
                            )
                        }
                    }
                }
            }

            // 5. Public Announcements (clearly labelled local demonstration)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = "Public Announcements",
                    actionLabel = "View All",
                    onActionClick = onViewAllAnnouncements
                )

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Local Demonstration Notices",
                    message = "Sample municipal advisories stored locally for preview. Structured to connect directly to Module 6 in an upcoming batch.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.announcements.take(2).forEach { announcement ->
                        PublicAnnouncementCard(
                            announcement = announcement,
                            onClick = { onAnnouncementClick(announcement) }
                        )
                    }
                }
            }

            // 6. Notification Preview
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeaderRow(
                    title = if (uiState.unreadNotificationCount > 0) {
                        "Notifications (${uiState.unreadNotificationCount} Unread)"
                    } else {
                        "Notifications"
                    },
                    actionLabel = "Open Inbox",
                    onActionClick = onViewAllNotifications
                )

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    uiState.notifications.take(2).forEach { notification ->
                        NotificationPreviewCard(
                            notification = notification,
                            onClick = {
                                onNotificationClick(notification)
                                onViewAllNotifications()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
