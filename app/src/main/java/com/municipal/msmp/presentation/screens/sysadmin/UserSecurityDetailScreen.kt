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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserSecurityDetailScreen(
    viewModel: UserSecurityDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var pendingStatusChange by remember { mutableStateOf<AccountStatus?>(null) }
    var showPasswordResetDialog by remember { mutableStateOf(false) }
    var showAssignRoleDialog by remember { mutableStateOf(false) }
    var pendingRevokeRole by remember { mutableStateOf<UserRoleType?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "User Security & History",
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

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.actionIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                        title = if (uiState.actionIsError) "Policy / Action Notice" else "Security Action Recorded",
                        message = msg,
                        containerColor = if (uiState.actionIsError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.actionIsError) ErrorRed else SuccessGreen
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Only active System Administrators may inspect or update user security records.",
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
                } else if (uiState.detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Account Not Found",
                        message = "The requested user account record could not be loaded.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val detail = uiState.detail!!
                    val user = detail.summary

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SysAdminTagChip("Active Sessions: ${detail.activeSessionsCount}")
                            SysAdminTagChip("Failed Logins: ${user.failedLoginAttempts}")
                            detail.departmentName?.let { dept ->
                                SysAdminTagChip("Dept: $dept", AccentBlueSurface, NavyPrimary)
                            }
                            SysAdminTagChip("Last Login: ${formatSysAdminTimestamp(user.lastLoginAtEpochMillis)}")
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Account Lifecycle & Credential Controls",
                            subtitle = "Suspending, locking, or deactivating an account immediately revokes active sessions and blocks sign-in."
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AccountStatus.entries.forEach { targetStatus ->
                                FilterChip(
                                    selected = user.accountStatus == targetStatus,
                                    enabled = !uiState.isSubmitting && user.accountStatus != targetStatus,
                                    onClick = { pendingStatusChange = targetStatus },
                                    label = { Text("Set ${targetStatus.displayName}") }
                                )
                            }
                        }
                        MsmpOutlinedButton(
                            text = "Initiate Local Password Reset Workflow",
                            enabled = !uiState.isSubmitting,
                            onClick = { showPasswordResetDialog = true }
                        )
                        Text(
                            text = "Demo Prototype Note: Local credential resets re-hash the replacement demo password with PBKDF2-SHA256, revoke all active sessions, and never store or redisplay plaintext passwords.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Assigned Municipal Roles",
                            subtitle = "Assign or revoke roles with mandatory audit justification. Citizens cannot self-grant roles."
                        )
                        if (user.roles.isEmpty()) {
                            Text(
                                text = "No roles currently assigned.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            user.roles.forEachIndexed { index, role ->
                                if (index > 0) HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (role == user.primaryRole) {
                                                "${role.displayName} (Primary)"
                                            } else {
                                                role.displayName
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = role.description,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (user.roles.size > 1) {
                                        TextButton(
                                            enabled = !uiState.isSubmitting,
                                            onClick = { pendingRevokeRole = role }
                                        ) {
                                            Text("Revoke", color = ErrorRed)
                                        }
                                    }
                                }
                            }
                        }
                        MsmpPrimaryButton(
                            text = "Assign Role to Account",
                            enabled = !uiState.isSubmitting,
                            onClick = { showAssignRoleDialog = true }
                        )
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Role Change History (${detail.roleHistory.size})",
                            subtitle = "Append-only record of role assignments, revocations, and primary role updates"
                        )
                        if (detail.roleHistory.isEmpty()) {
                            Text("No role change history recorded.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.roleHistory.forEachIndexed { idx, item ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${item.changeAction} · ${item.roleDisplayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${item.reason} (by ${item.changedByName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = formatSysAdminTimestamp(item.changedAtEpochMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Account Status History (${detail.statusHistory.size})",
                            subtitle = "Append-only record of account activation, suspension, lockouts, and deactivation"
                        )
                        if (detail.statusHistory.isEmpty()) {
                            Text("No status changes recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.statusHistory.forEachIndexed { idx, item ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${item.previousStatus.displayName} → ${item.newStatus.displayName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${item.reason} (by ${item.changedByName})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = formatSysAdminTimestamp(item.changedAtEpochMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Recent Login Attempts (${detail.recentLoginAttempts.size})",
                            subtitle = "Authentication outcomes recorded for security review"
                        )
                        if (detail.recentLoginAttempts.isEmpty()) {
                            Text("No login attempts recorded for this email.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.recentLoginAttempts.forEachIndexed { idx, attempt ->
                                if (idx > 0) HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (attempt.wasSuccessful) "Successful Sign-In" else "Failed Sign-In",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        attempt.failureReason?.let {
                                            Text(it, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                                        }
                                        Text(
                                            text = formatSysAdminTimestamp(attempt.attemptedAtEpochMillis),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    SysAdminTagChip(
                                        label = if (attempt.wasSuccessful) "OK" else "FAILED",
                                        backgroundColor = if (attempt.wasSuccessful) SuccessContainer else ErrorContainer,
                                        textColor = if (attempt.wasSuccessful) SuccessGreen else ErrorRed
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Account Lifecycle Events (${detail.accountHistory.size})",
                            subtitle = "Registration, credential reset, and profile audit history"
                        )
                        if (detail.accountHistory.isEmpty()) {
                            Text("No lifecycle events recorded.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.accountHistory.forEachIndexed { idx, ev ->
                                if (idx > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = ev.eventType,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = ev.summary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = formatSysAdminTimestamp(ev.createdAtEpochMillis),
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

    pendingStatusChange?.let { targetStatus ->
        SysAdminActionReasonDialog(
            title = "Change Status to ${targetStatus.displayName}",
            description = if (targetStatus == AccountStatus.ACTIVE) {
                "Reactivating this account clears failed-login locks and permits sign-in."
            } else {
                "Setting status to ${targetStatus.displayName} immediately invalidates all active sessions for this user."
            },
            confirmLabel = "Apply Status",
            onDismiss = { pendingStatusChange = null },
            onConfirm = { reason ->
                viewModel.updateAccountStatus(targetStatus, reason)
                pendingStatusChange = null
            }
        )
    }

    pendingRevokeRole?.let { targetRole ->
        SysAdminActionReasonDialog(
            title = "Revoke ${targetRole.displayName} Role",
            description = "Confirm removal of ${targetRole.displayName} (${targetRole.roleCode}) from this account. This action is recorded in the immutable audit log.",
            confirmLabel = "Revoke Role",
            onDismiss = { pendingRevokeRole = null },
            onConfirm = { reason ->
                viewModel.revokeRole(targetRole, reason)
                pendingRevokeRole = null
            }
        )
    }

    if (showPasswordResetDialog) {
        SecureResetWorkflowDialog(
            onDismiss = { showPasswordResetDialog = false },
            onConfirm = { tempPass, reason ->
                viewModel.initiateSecurePasswordReset(tempPass, reason)
                showPasswordResetDialog = false
            }
        )
    }

    if (showAssignRoleDialog) {
        AssignRoleDialog(
            existingRoles = uiState.detail?.summary?.roles.orEmpty(),
            onDismiss = { showAssignRoleDialog = false },
            onConfirm = { role, setAsPrimary, reason ->
                viewModel.assignRole(role, setAsPrimary, reason)
                showAssignRoleDialog = false
            }
        )
    }
}

@Composable
private fun SecureResetWorkflowDialog(
    onDismiss: () -> Unit,
    onConfirm: (temporaryDemoPassword: String, reason: String) -> Unit
) {
    var tempPassword by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Local Credential Reset Workflow") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Local Demo Reset: Enter a strong temporary replacement credential (8+ characters with letters and digits). It will be hashed with PBKDF2-SHA256, active sessions will be invalidated, and plaintext will not be stored or logged.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                SysAdminInputField(
                    value = tempPassword,
                    onValueChange = {
                        tempPassword = it
                        error = null
                    },
                    label = "Temporary Replacement Password",
                    isPassword = true,
                    keyboardType = KeyboardType.Password
                )
                SysAdminInputField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        error = null
                    },
                    label = "Audit Reason (min 5 chars)",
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
                    val trimmedReason = reason.trim()
                    when {
                        tempPassword.length < 8 ->
                            error = "Temporary password must be at least 8 characters."
                        trimmedReason.length < 5 ->
                            error = "Provide an audit reason of at least 5 characters."
                        else -> onConfirm(tempPassword, trimmedReason)
                    }
                }
            ) {
                Text("Rotate Credential")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun AssignRoleDialog(
    existingRoles: List<UserRoleType>,
    onDismiss: () -> Unit,
    onConfirm: (role: UserRoleType, setAsPrimary: Boolean, reason: String) -> Unit
) {
    var selectedRole by remember {
        mutableStateOf(
            UserRoleType.entries.firstOrNull { it !in existingRoles } ?: UserRoleType.TECHNICIAN
        )
    }
    var setAsPrimary by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Municipal Role") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select a role to assign across the 16 MSMP roles:",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightConstraintForDialog()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    UserRoleType.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = {
                                Text(
                                    if (role in existingRoles) {
                                        "${role.displayName} (Assigned)"
                                    } else {
                                        role.displayName
                                    }
                                )
                            }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = setAsPrimary,
                        onCheckedChange = { setAsPrimary = it }
                    )
                    Text("Set as primary login dashboard role", style = MaterialTheme.typography.bodySmall)
                }
                SysAdminInputField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        error = null
                    },
                    label = "Assignment Reason (min 5 chars)",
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
                    val trimmed = reason.trim()
                    if (trimmed.length < 5) {
                        error = "Provide an audit reason of at least 5 characters."
                    } else {
                        onConfirm(selectedRole, setAsPrimary, trimmed)
                    }
                }
            ) {
                Text("Assign Role")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

private fun Modifier.heightConstraintForDialog(): Modifier =
    this.heightIn(max = 200.dp).padding(vertical = 2.dp)
