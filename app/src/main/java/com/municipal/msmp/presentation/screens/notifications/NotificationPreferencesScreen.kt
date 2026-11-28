package com.municipal.msmp.presentation.screens.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun NotificationPreferencesScreen(
    viewModel: NotificationPreferencesViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Notification Preferences",
                onNavigateBack = onNavigateBack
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
                    .widthIn(max = 860.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Per-User Local Alert Preferences",
                    message = "Configure which event categories deliver local in-app alerts to your Room inbox on this device. No cross-device push notifications are sent.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Preference Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                uiState.statusMessage?.let { status ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Preference Saved",
                        message = status,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Loading notification preferences...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    uiState.preferences.forEach { pref ->
                        MsmpCard {
                            Text(
                                text = pref.category.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = pref.category.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            HorizontalDivider(color = DividerLight)

                            PreferenceToggleRow(
                                label = "In-App Inbox Alerts",
                                subtitle = "Store local alerts for ${pref.category.displayName} events.",
                                checked = pref.inAppEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.updateCategoryPreference(
                                        category = pref.category,
                                        inAppEnabled = enabled,
                                        digestSummaryEnabled = pref.digestSummaryEnabled,
                                        urgentOnly = pref.urgentOnly
                                    )
                                }
                            )

                            PreferenceToggleRow(
                                label = "Urgent Alerts Only",
                                subtitle = "Suppress routine notices and deliver only urgent events.",
                                checked = pref.urgentOnly,
                                enabled = pref.inAppEnabled,
                                onCheckedChange = { urgentOnly ->
                                    viewModel.updateCategoryPreference(
                                        category = pref.category,
                                        inAppEnabled = pref.inAppEnabled,
                                        digestSummaryEnabled = pref.digestSummaryEnabled,
                                        urgentOnly = urgentOnly
                                    )
                                }
                            )

                            PreferenceToggleRow(
                                label = "Include in Local Digest Summary",
                                subtitle = "Flag category for periodic local summary review.",
                                checked = pref.digestSummaryEnabled,
                                enabled = pref.inAppEnabled,
                                onCheckedChange = { digest ->
                                    viewModel.updateCategoryPreference(
                                        category = pref.category,
                                        inAppEnabled = pref.inAppEnabled,
                                        digestSummaryEnabled = digest,
                                        urgentOnly = pref.urgentOnly
                                    )
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    label: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled
        )
    }
}
