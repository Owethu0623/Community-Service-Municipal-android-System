package com.municipal.msmp.presentation.screens.sysadmin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserManagementScreen(
    viewModel: UserManagementViewModel,
    onOpenUserDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "User & Role Management",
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
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SystemAdminPrototypeBanner()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Only active System Administrators may inspect and manage municipal accounts and roles.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Search & Filter Accounts",
                            subtitle = "Showing ${uiState.filteredUsers.size} of ${uiState.allUsers.size} local accounts. Tap any user to manage status, resets, roles, and history."
                        )
                        SysAdminInputField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            label = "Search by name, email, or phone"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.statusFilter == null,
                                onClick = { viewModel.selectStatusFilter(null) },
                                label = { Text("All Statuses") }
                            )
                            AccountStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = uiState.statusFilter == status,
                                    onClick = { viewModel.selectStatusFilter(status) },
                                    label = { Text(status.displayName) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.roleFilter == null,
                                onClick = { viewModel.selectRoleFilter(null) },
                                label = { Text("All Roles") }
                            )
                            UserRoleType.entries.forEach { role ->
                                FilterChip(
                                    selected = uiState.roleFilter == role,
                                    onClick = { viewModel.selectRoleFilter(role) },
                                    label = { Text(role.displayName) }
                                )
                            }
                        }
                    }

                    if (uiState.filteredUsers.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No accounts match the active search or filter criteria.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.filteredUsers.forEach { user ->
                            MsmpCard(
                                modifier = Modifier.clickable { onOpenUserDetail(user.userId) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = user.fullName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${user.email} · ${user.phoneNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    SysAdminAccountStatusBadge(user.accountStatus)
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    user.roles.forEach { role ->
                                        val isPrimary = role == user.primaryRole
                                        SysAdminTagChip(
                                            label = if (isPrimary) "${role.displayName} (Primary)" else role.displayName,
                                            backgroundColor = if (isPrimary) AccentBlueSurface else MaterialTheme.colorScheme.surfaceVariant,
                                            textColor = if (isPrimary) NavyPrimary else TextSecondary
                                        )
                                    }
                                    if (user.failedLoginAttempts > 0) {
                                        SysAdminTagChip(
                                            label = "Failed Logins: ${user.failedLoginAttempts}",
                                            backgroundColor = WarningContainer,
                                            textColor = WarningAmber
                                        )
                                    }
                                }
                                Text(
                                    text = "Last login: ${formatSysAdminTimestamp(user.lastLoginAtEpochMillis)} · Registered: ${formatSysAdminDate(user.createdAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
