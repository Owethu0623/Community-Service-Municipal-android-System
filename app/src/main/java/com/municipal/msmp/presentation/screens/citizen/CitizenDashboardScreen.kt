package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.domain.model.CitizenServiceShortcutId
import com.municipal.msmp.domain.model.PublicAnnouncement
import com.municipal.msmp.presentation.components.CitizenInitialsAvatar
import com.municipal.msmp.presentation.screens.profile.ProfileScreen
import com.municipal.msmp.presentation.screens.profile.ProfileViewModel
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.NavyPrimaryContainer
import com.municipal.msmp.presentation.theme.SurfaceWhite
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitizenDashboardScreen(
    viewModel: CitizenDashboardViewModel,
    profileViewModel: ProfileViewModel,
    onNavigateToShortcut: (CitizenServiceShortcutId) -> Unit,
    onOpenMaintenanceRequestDetail: (Long) -> Unit,
    onOpenFacilityBookingDetail: (Long) -> Unit = {},
    onOpenJobApplicationDetail: (Long) -> Unit = {},
    onOpenComplaintDetail: (Long) -> Unit = {},
    onOpenAppealDetail: (Long) -> Unit = {},
    onOpenPublicParticipation: () -> Unit = {},
    onOpenGisMap: () -> Unit = {},
    onOpenAnnouncements: () -> Unit,
    onOpenAccountSettings: () -> Unit,
    onOpenInvoices: () -> Unit = {},
    onOpenNotificationCentre: () -> Unit = {},
    onOpenNotificationPreferences: () -> Unit = {},
    onOpenDocumentCentre: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.selectedActivityForDetail?.let { item ->
        ActivityDetailDialog(
            item = item,
            onDismiss = viewModel::dismissActivityDetail,
            onNavigateToTarget = {
                viewModel.dismissActivityDetail()
                when (item.type) {
                    CitizenActivityType.ACCOUNT -> viewModel.selectTab(CitizenPortalTab.PROFILE)
                    CitizenActivityType.SECURITY -> onOpenAccountSettings()
                    CitizenActivityType.SERVICE_REQUEST -> {
                        val targetId = item.maintenanceRequestId
                        if (targetId != null) {
                            onOpenMaintenanceRequestDetail(targetId)
                        } else {
                            onNavigateToShortcut(CitizenServiceShortcutId.TRACK_SERVICE_REQUEST)
                        }
                    }
                    CitizenActivityType.FACILITY_BOOKING -> {
                        val bookingId = item.facilityBookingId
                        if (bookingId != null) {
                            onOpenFacilityBookingDetail(bookingId)
                        } else {
                            onNavigateToShortcut(CitizenServiceShortcutId.BOOK_FACILITY)
                        }
                    }
                    CitizenActivityType.JOB_APPLICATION -> {
                        val appId = item.jobApplicationId
                        if (appId != null) {
                            onOpenJobApplicationDetail(appId)
                        } else {
                            onNavigateToShortcut(CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB)
                        }
                    }
                    CitizenActivityType.COMPLAINT -> {
                        val appealId = item.appealId
                        val complaintId = item.complaintId
                        when {
                            appealId != null -> onOpenAppealDetail(appealId)
                            complaintId != null -> onOpenComplaintDetail(complaintId)
                            else -> onNavigateToShortcut(CitizenServiceShortcutId.SUBMIT_COMPLAINT)
                        }
                    }
                }
            }
        )
    }

    uiState.selectedAnnouncementForDetail?.let { announcement ->
        AnnouncementDetailDialog(
            announcement = announcement,
            onDismiss = viewModel::dismissAnnouncementDetail,
            onViewAll = {
                viewModel.dismissAnnouncementDetail()
                onOpenAnnouncements()
            }
        )
    }

    val topBarTitle = when (uiState.selectedTab) {
        CitizenPortalTab.HOME -> "Citizen Dashboard"
        CitizenPortalTab.SERVICES -> "Municipal Services"
        CitizenPortalTab.ACTIVITY -> "My Activity"
        CitizenPortalTab.NOTIFICATIONS -> "Notifications"
        CitizenPortalTab.PROFILE -> "Citizen Profile"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    Row(
                        modifier = Modifier.padding(start = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CitizenInitialsAvatar(
                            initials = uiState.citizenInitials,
                            size = 36.dp,
                            containerColor = NavyPrimaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            onClick = { viewModel.selectTab(CitizenPortalTab.PROFILE) }
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDocumentCentre) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Open Document Centre"
                        )
                    }
                    IconButton(onClick = { viewModel.selectTab(CitizenPortalTab.NOTIFICATIONS) }) {
                        if (uiState.unreadNotificationCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge {
                                        Text(uiState.unreadNotificationCount.toString())
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Open notifications"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Open notifications"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite
            ) {
                CitizenPortalTab.entries.forEach { tab ->
                    val selected = uiState.selectedTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { viewModel.selectTab(tab) },
                        icon = {
                            val iconVector = when (tab) {
                                CitizenPortalTab.HOME ->
                                    if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                CitizenPortalTab.SERVICES ->
                                    if (selected) Icons.Filled.GridView else Icons.Outlined.GridView
                                CitizenPortalTab.ACTIVITY ->
                                    Icons.AutoMirrored.Outlined.ListAlt
                                CitizenPortalTab.NOTIFICATIONS ->
                                    if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
                                CitizenPortalTab.PROFILE ->
                                    if (selected) Icons.Filled.Person else Icons.Outlined.Person
                            }
                            if (tab == CitizenPortalTab.NOTIFICATIONS && uiState.unreadNotificationCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge {
                                            Text(uiState.unreadNotificationCount.toString())
                                        }
                                    }
                                ) {
                                    Icon(imageVector = iconVector, contentDescription = tab.label)
                                }
                            } else {
                                Icon(imageVector = iconVector, contentDescription = tab.label)
                            }
                        },
                        label = {
                            Text(
                                text = tab.label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NavyPrimary,
                            selectedTextColor = NavyPrimary,
                            indicatorColor = AccentBlueSoft,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.selectedTab) {
                CitizenPortalTab.HOME -> CitizenHomeTab(
                    uiState = uiState,
                    onAvatarClick = { viewModel.selectTab(CitizenPortalTab.PROFILE) },
                    onRetryLoad = viewModel::refresh,
                    onShortcutClick = { shortcut -> handleShortcutSelection(shortcut, onNavigateToShortcut, onOpenAnnouncements) },
                    onViewAllServices = { viewModel.selectTab(CitizenPortalTab.SERVICES) },
                    onActivityClick = viewModel::onActivitySelected,
                    onViewAllActivity = { viewModel.selectTab(CitizenPortalTab.ACTIVITY) },
                    onAnnouncementClick = viewModel::onAnnouncementSelected,
                    onViewAllAnnouncements = onOpenAnnouncements,
                    onNotificationClick = viewModel::onNotificationClicked,
                    onViewAllNotifications = { viewModel.selectTab(CitizenPortalTab.NOTIFICATIONS) }
                )

                CitizenPortalTab.SERVICES -> CitizenServicesTab(
                    shortcuts = uiState.shortcuts,
                    onShortcutClick = { shortcut -> handleShortcutSelection(shortcut, onNavigateToShortcut, onOpenAnnouncements) },
                    onOpenInvoices = onOpenInvoices,
                    onOpenPublicParticipation = onOpenPublicParticipation,
                    onOpenGisMap = onOpenGisMap
                )

                CitizenPortalTab.ACTIVITY -> CitizenActivityTab(
                    uiState = uiState,
                    onSelectFilter = viewModel::selectActivityFilter,
                    onActivityClick = viewModel::onActivitySelected,
                    onNavigateToShortcut = onNavigateToShortcut
                )

                CitizenPortalTab.NOTIFICATIONS -> CitizenNotificationsTab(
                    uiState = uiState,
                    onToggleUnreadFilter = viewModel::toggleUnreadNotificationsFilter,
                    onNotificationClick = viewModel::onNotificationClicked,
                    onMarkAllRead = viewModel::markAllNotificationsRead,
                    onOpenAnnouncements = onOpenAnnouncements,
                    onOpenFullNotificationCentre = onOpenNotificationCentre,
                    onOpenNotificationPreferences = onOpenNotificationPreferences
                )

                CitizenPortalTab.PROFILE -> ProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateBack = { viewModel.selectTab(CitizenPortalTab.HOME) },
                    showTopBar = false,
                    onOpenAccountSettings = onOpenAccountSettings,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

private fun handleShortcutSelection(
    shortcut: CitizenServiceShortcut,
    onNavigateToShortcut: (CitizenServiceShortcutId) -> Unit,
    onOpenAnnouncements: () -> Unit
) {
    if (shortcut.id == CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS) {
        onOpenAnnouncements()
    } else {
        onNavigateToShortcut(shortcut.id)
    }
}

@Composable
private fun ActivityDetailDialog(
    item: CitizenActivityItem,
    onDismiss: () -> Unit,
    onNavigateToTarget: () -> Unit
) {
    val formattedDate = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(item.timestampEpochMillis))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${item.type.displayName} · Status: ${item.statusLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = NavyPrimary
                )
                Text(
                    text = "Recorded: $formattedDate",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = item.summary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },
        confirmButton = {
            if (item.hasDetailAction && item.detailActionLabel != null) {
                TextButton(onClick = onNavigateToTarget) {
                    Text(item.detailActionLabel)
                }
            } else {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        },
        dismissButton = {
            if (item.hasDetailAction && item.detailActionLabel != null) {
                TextButton(onClick = onDismiss) {
                    Text("Close")
                }
            }
        }
    )
}

@Composable
private fun AnnouncementDetailDialog(
    announcement: PublicAnnouncement,
    onDismiss: () -> Unit,
    onViewAll: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "${announcement.category.displayName} · ${announcement.publishedDateLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
                Text(
                    text = announcement.fullBody,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Source: ${announcement.departmentSource} (Local Demonstration Notice)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onViewAll) {
                Text("All Announcements")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}
