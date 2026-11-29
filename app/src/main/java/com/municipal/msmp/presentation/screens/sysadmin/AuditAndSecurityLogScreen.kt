package com.municipal.msmp.presentation.screens.sysadmin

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.SecurityEventSummary
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuditAndSecurityLogScreen(
    viewModel: AuditAndSecurityLogViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var reviewingEvent by remember { mutableStateOf<SecurityEventSummary?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Audit, Security & RBAC",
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
                    .widthIn(max = 960.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SystemAdminPrototypeBanner()

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.actionIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                        title = if (uiState.actionIsError) "Security Policy Notice" else "Updated",
                        message = msg,
                        containerColor = if (uiState.actionIsError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.actionIsError) ErrorRed else SuccessGreen
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Audit logs and security events are restricted to active System Administrators and Auditors.",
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
                    TabRow(selectedTabIndex = uiState.selectedTab.ordinal) {
                        AuditAndSecurityTab.entries.forEach { tab ->
                            Tab(
                                selected = uiState.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                text = { Text(tab.label) }
                            )
                        }
                    }

                    when (uiState.selectedTab) {
                        AuditAndSecurityTab.AUDIT_LOGS -> {
                            MsmpCard {
                                SysAdminSectionHeader(
                                    title = "Immutable Audit Trail (${uiState.filteredAuditLogs.size})",
                                    subtitle = "Append-only operational and security records. Ordinary users and administrators cannot modify or delete audit entries."
                                )
                                SysAdminInputField(
                                    value = uiState.searchQuery,
                                    onValueChange = viewModel::updateSearchQuery,
                                    label = "Search actor, record reference, action, or summary"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = uiState.selectedModuleFilter == "ALL",
                                        onClick = { viewModel.selectModuleFilter("ALL") },
                                        label = { Text("All Modules") }
                                    )
                                    uiState.availableModules.forEach { mod ->
                                        FilterChip(
                                            selected = uiState.selectedModuleFilter == mod,
                                            onClick = { viewModel.selectModuleFilter(mod) },
                                            label = { Text(mod) }
                                        )
                                    }
                                }
                            }

                            if (uiState.filteredAuditLogs.isEmpty()) {
                                MsmpCard {
                                    Text(
                                        text = "No audit records match the active filter.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            } else {
                                uiState.filteredAuditLogs.forEach { log ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = log.actionLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            SysAdminTagChip("Immutable", AccentBlueSurface, NavyPrimary)
                                        }
                                        Text(
                                            text = log.summary,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (log.details.isNotBlank()) {
                                            Text(
                                                text = log.details,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SysAdminTagChip("${log.moduleCode} · ${log.recordReference}")
                                            SysAdminTagChip("${log.actorName} (${log.actorEmail})")
                                            SysAdminTagChip("Role: ${log.actorRoleCode}")
                                            SysAdminTagChip(formatSysAdminTimestamp(log.createdAtEpochMillis))
                                            if (log.isDemonstrationData) {
                                                SysAdminTagChip("Demo Record", WarningContainer, WarningAmber)
                                            }
                                        }
                                        TextButton(
                                            onClick = { viewModel.verifyAuditImmutability(log.auditLogId) }
                                        ) {
                                            Text("Verify Write-Once Protection")
                                        }
                                    }
                                }
                            }
                        }

                        AuditAndSecurityTab.SECURITY_EVENTS -> {
                            MsmpCard {
                                SysAdminSectionHeader(
                                    title = "Security Events (${uiState.filteredSecurityEvents.size})",
                                    subtitle = "Failed logins, account lockouts, blocked privilege escalations, document access denials, and session revocations."
                                )
                                SysAdminInputField(
                                    value = uiState.searchQuery,
                                    onValueChange = viewModel::updateSearchQuery,
                                    label = "Search security events"
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = uiState.selectedSeverityFilter == null,
                                        onClick = { viewModel.selectSeverityFilter(null) },
                                        label = { Text("All Severities") }
                                    )
                                    SecuritySeverity.entries.forEach { severity ->
                                        FilterChip(
                                            selected = uiState.selectedSeverityFilter == severity,
                                            onClick = { viewModel.selectSeverityFilter(severity) },
                                            label = { Text(severity.displayLabel) }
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
                                        selected = uiState.selectedResolutionFilter == null,
                                        onClick = { viewModel.selectResolutionFilter(null) },
                                        label = { Text("All Statuses") }
                                    )
                                    SecurityResolutionStatus.entries.forEach { status ->
                                        FilterChip(
                                            selected = uiState.selectedResolutionFilter == status,
                                            onClick = { viewModel.selectResolutionFilter(status) },
                                            label = { Text(status.displayLabel) }
                                        )
                                    }
                                }
                            }

                            if (uiState.filteredSecurityEvents.isEmpty()) {
                                MsmpCard {
                                    Text(
                                        text = "No security events match the selected filters.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary
                                    )
                                }
                            } else {
                                uiState.filteredSecurityEvents.forEach { event ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = event.eventLabel,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                SysAdminSeverityBadge(event.severity)
                                                SysAdminResolutionBadge(event.resolutionStatus)
                                            }
                                        }
                                        Text(
                                            text = event.description,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            SysAdminTagChip("${event.moduleCode} · ${event.recordReference}")
                                            SysAdminTagChip("Actor: ${event.actorIdentifier}")
                                            SysAdminTagChip(formatSysAdminTimestamp(event.createdAtEpochMillis))
                                            if (event.isDemonstrationData) {
                                                SysAdminTagChip("Demo Record", WarningContainer, WarningAmber)
                                            }
                                        }
                                        event.reviewNotes?.takeIf { it.isNotBlank() }?.let { notes ->
                                            Text(
                                                text = "Review notes: $notes",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        if (uiState.canReviewEvents) {
                                            TextButton(onClick = { reviewingEvent = event }) {
                                                Text("Review / Update Status")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        AuditAndSecurityTab.RBAC_MATRIX -> {
                            MsmpCard {
                                SysAdminSectionHeader(
                                    title = "Centralised RBAC Permission Matrix",
                                    subtitle = if (uiState.canEditRbac) {
                                        "Inspect and tune persisted permissions per municipal role. Citizens/Candidates remain barred from privileged permissions."
                                    } else {
                                        "Read-only Auditor assurance view of persisted role permissions across all 16 municipal roles."
                                    }
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    UserRoleType.entries.forEach { role ->
                                        FilterChip(
                                            selected = uiState.selectedRbacRole == role,
                                            onClick = { viewModel.selectRbacRole(role) },
                                            label = { Text(role.displayName) }
                                        )
                                    }
                                }
                            }

                            MsmpCard {
                                SysAdminSectionHeader(
                                    title = "${uiState.selectedRbacRole.displayName} (${uiState.selectedRbacRole.roleCode})",
                                    subtitle = uiState.selectedRbacRole.description
                                )
                                if (uiState.rolePermissionsForSelectedRole.isEmpty()) {
                                    Text(
                                        text = "No permissions recorded for this role.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                } else {
                                    uiState.rolePermissionsForSelectedRole.forEachIndexed { idx, perm ->
                                        if (idx > 0) HorizontalDivider()
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = perm.permissionName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                Text(
                                                    text = "${perm.permissionCode} · ${perm.moduleCode}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextMuted
                                                )
                                            }
                                            if (uiState.canEditRbac) {
                                                Switch(
                                                    checked = perm.isGranted,
                                                    onCheckedChange = { checked ->
                                                        viewModel.updateRolePermission(
                                                            role = uiState.selectedRbacRole,
                                                            permissionCode = perm.permissionCode,
                                                            isGranted = checked
                                                        )
                                                    }
                                                )
                                            } else {
                                                SysAdminTagChip(
                                                    label = if (perm.isGranted) "Granted" else "Denied",
                                                    backgroundColor = if (perm.isGranted) SuccessContainer else SurfaceVariantGrey,
                                                    textColor = if (perm.isGranted) SuccessGreen else TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reviewingEvent?.let { event ->
        ReviewSecurityEventDialog(
            event = event,
            onDismiss = { reviewingEvent = null },
            onConfirm = { newStatus, notes ->
                viewModel.reviewSecurityEvent(event.securityEventId, newStatus, notes)
                reviewingEvent = null
            }
        )
    }
}

@Composable
private fun ReviewSecurityEventDialog(
    event: SecurityEventSummary,
    onDismiss: () -> Unit,
    onConfirm: (SecurityResolutionStatus, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf(event.resolutionStatus) }
    var notes by remember { mutableStateOf(event.reviewNotes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Security Event") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "${event.eventLabel} (${event.recordReference})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecurityResolutionStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.displayLabel) }
                        )
                    }
                }
                SysAdminInputField(
                    value = notes,
                    onValueChange = {
                        notes = it
                        error = null
                    },
                    label = "Review Notes (min 5 chars)",
                    singleLine = false,
                    minLines = 2
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = ErrorRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = notes.trim()
                    if (trimmed.length < 5) {
                        error = "Provide review notes of at least 5 characters."
                    } else {
                        onConfirm(selectedStatus, trimmed)
                    }
                }
            ) {
                Text("Save Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
