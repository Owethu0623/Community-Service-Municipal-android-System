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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun CitizenAccountSettingsScreen(
    viewModel: CitizenDashboardViewModel,
    onNavigateBack: () -> Unit,
    onOpenForgotPasswordRecovery: () -> Unit,
    onSignOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Account Settings",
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
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard {
                    Text(
                        text = "Session & Sign-In Preferences",
                        style = MaterialTheme.typography.titleLarge
                    )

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
                                text = "Remember Signed-In Session",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Keeps your email and local session token active across app restarts on this device.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Switch(
                            checked = uiState.rememberSignInEnabled,
                            onCheckedChange = viewModel::updateRememberSignInPreference,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = NavyPrimary
                            )
                        )
                    }

                    HorizontalDivider(color = DividerLight)

                    Text(
                        text = "Account Status: ${uiState.accountStatusLabel.ifBlank { "Active" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Signed-in Email: ${uiState.citizenEmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                MsmpCard {
                    Text(
                        text = "Local Security & Recovery",
                        style = MaterialTheme.typography.titleLarge
                    )
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Lock,
                        title = "Local Demonstration Security",
                        message = "Credentials are stored locally as salted PBKDF2-SHA256 hashes in Room SQLite. Production municipal SSO and MFA will replace this demonstration provider in a later phase.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )
                    MsmpOutlinedButton(
                        text = "Update Password (Recovery Flow)",
                        onClick = onOpenForgotPasswordRecovery
                    )
                }

                MsmpPrimaryButton(
                    text = "Sign Out of MSMP",
                    onClick = onSignOut
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
