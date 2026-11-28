package com.municipal.msmp.presentation.screens.placeholder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

/**
 * Reusable role-specific dashboard placeholder screen for modules scheduled in upcoming batches.
 * Displays the authenticated user summary, links to Account Profile, and handles clean Logout.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    subtitle: String,
    moduleSummary: String,
    plannedItems: List<String>,
    onNavigateBack: (() -> Unit)? = null,
    onOpenProfile: (() -> Unit)? = null,
    onOpenNotifications: (() -> Unit)? = null,
    onOpenDocuments: (() -> Unit)? = null,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    authenticatedUser: AuthenticatedUser? = null
) {
    Scaffold(
        topBar = {
            MsmpTopBar(
                title = title,
                onNavigateBack = onNavigateBack,
                actions = {
                    if (authenticatedUser != null && onOpenNotifications != null) {
                        IconButton(onClick = onOpenNotifications) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notification Centre"
                            )
                        }
                    }
                    if (authenticatedUser != null && onOpenDocuments != null) {
                        IconButton(onClick = onOpenDocuments) {
                            Icon(
                                imageVector = Icons.Outlined.FolderOpen,
                                contentDescription = "Document Centre"
                            )
                        }
                    }
                    if (authenticatedUser != null && onOpenProfile != null) {
                        IconButton(onClick = onOpenProfile) {
                            Icon(
                                imageVector = Icons.Outlined.AccountCircle,
                                contentDescription = "Account profile"
                            )
                        }
                    }
                    if (authenticatedUser != null && onPrimaryAction != null) {
                        IconButton(onClick = onPrimaryAction) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.Logout,
                                contentDescription = "Sign out"
                            )
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Construction,
                    title = "Role Workspace Placeholder — Scheduled for Upcoming Batch",
                    message = "You have been routed to the role-specific $title. Operational domain workflows for this role will be implemented in subsequent batches.",
                    containerColor = WarningContainer,
                    contentColor = WarningAmber
                )

                if (authenticatedUser != null) {
                    MsmpCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = AccentBlueSurface
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PersonOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = authenticatedUser.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = authenticatedUser.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }

                        HorizontalDivider(color = DividerLight)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Assigned Role",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = authenticatedUser.primaryRole.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (onOpenProfile != null) {
                            MsmpOutlinedButton(
                                text = "View & Edit Account Profile",
                                onClick = onOpenProfile
                            )
                        }
                    }
                }

                MsmpCard {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = moduleSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    if (plannedItems.isNotEmpty()) {
                        HorizontalDivider(color = DividerLight)
                        Text(
                            text = "Planned Role Capabilities",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            plannedItems.forEach { item ->
                                Text(
                                    text = "• $item",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                if (primaryActionLabel != null && onPrimaryAction != null) {
                    MsmpPrimaryButton(
                        text = primaryActionLabel,
                        onClick = onPrimaryAction
                    )
                }

                if (secondaryActionLabel != null && onSecondaryAction != null) {
                    MsmpOutlinedButton(
                        text = secondaryActionLabel,
                        onClick = onSecondaryAction
                    )
                }
            }
        }
    }
}
