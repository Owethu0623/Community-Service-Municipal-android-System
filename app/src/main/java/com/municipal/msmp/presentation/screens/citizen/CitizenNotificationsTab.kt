package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.CitizenNotificationItem
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTextButton
import com.municipal.msmp.presentation.components.NotificationPreviewCard
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun CitizenNotificationsTab(
    uiState: CitizenDashboardUiState,
    onToggleUnreadFilter: (Boolean) -> Unit,
    onNotificationClick: (CitizenNotificationItem) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenFullNotificationCentre: () -> Unit = {},
    onOpenNotificationPreferences: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val visibleNotifications = if (uiState.showUnreadNotificationsOnly) {
        uiState.notifications.filter { !it.isRead }
    } else {
        uiState.notifications
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Notifications",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Citizen alerts, municipal advisories, and account notices.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            MsmpNoticeBanner(
                icon = Icons.Outlined.Info,
                title = "Local Room Notification Inbox (Single-Device)",
                message = "Notifications are persisted per user in local Room storage on this device (no cross-device push synchronisation). Open the Full Notification Centre for category filtering, detail view, and preference controls.",
                containerColor = AccentBlueSurface,
                contentColor = NavyPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpOutlinedButton(
                    text = "Open Notification Centre",
                    onClick = onOpenFullNotificationCentre,
                    modifier = Modifier.weight(1f)
                )
                MsmpOutlinedButton(
                    text = "Preferences",
                    onClick = onOpenNotificationPreferences,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !uiState.showUnreadNotificationsOnly,
                        onClick = { onToggleUnreadFilter(false) },
                        label = { Text("All (${uiState.notifications.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    FilterChip(
                        selected = uiState.showUnreadNotificationsOnly,
                        onClick = { onToggleUnreadFilter(true) },
                        label = { Text("Unread (${uiState.unreadNotificationCount})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }

                if (uiState.unreadNotificationCount > 0) {
                    MsmpTextButton(
                        text = "Mark all read",
                        onClick = onMarkAllRead
                    )
                }
            }

            if (visibleNotifications.isEmpty()) {
                MsmpCard {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.NotificationsNone,
                        title = "All Caught Up",
                        message = "No unread notifications remain in your local demonstration inbox.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    visibleNotifications.forEach { item ->
                        NotificationPreviewCard(
                            notification = item,
                            onClick = { onNotificationClick(item) }
                        )
                    }
                }
            }

            MsmpTextButton(
                text = "Browse Full Public Announcements",
                onClick = onOpenAnnouncements
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
