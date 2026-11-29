package com.municipal.msmp.presentation.screens.sysadmin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.SecurityControlStatus
import com.municipal.msmp.domain.model.SecurityResolutionStatus
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.util.Date

@Composable
fun SystemAdminPrototypeBanner(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Prototype · Single-Device Administration & Audit",
        message = "Accounts, RBAC role mappings, immutable audit logs, security events, and system settings persist locally in Room/SQLite on this phone only. Demonstration accounts use seeded PBKDF2-SHA256 hashes; no cloud identity server or multi-device sync is active.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

@Composable
fun SysAdminTagChip(
    label: String,
    backgroundColor: Color = SurfaceVariantGrey,
    textColor: Color = TextSecondary
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SysAdminAccountStatusBadge(status: AccountStatus) {
    val (bg, fg) = when (status) {
        AccountStatus.ACTIVE -> SuccessContainer to SuccessGreen
        AccountStatus.SUSPENDED -> WarningContainer to WarningAmber
        AccountStatus.LOCKED -> ErrorContainer to ErrorRed
        AccountStatus.DEACTIVATED -> SurfaceVariantGrey to TextSecondary
    }
    SysAdminTagChip(label = status.displayName, backgroundColor = bg, textColor = fg)
}

@Composable
fun SysAdminSeverityBadge(severity: SecuritySeverity) {
    val (bg, fg) = when (severity) {
        SecuritySeverity.LOW -> AccentBlueSurface to NavyPrimary
        SecuritySeverity.MEDIUM -> WarningContainer to WarningAmber
        SecuritySeverity.HIGH -> ErrorContainer to ErrorRed
        SecuritySeverity.CRITICAL -> ErrorRed to Color.White
    }
    SysAdminTagChip(label = severity.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun SysAdminResolutionBadge(status: SecurityResolutionStatus) {
    val (bg, fg) = when (status) {
        SecurityResolutionStatus.OPEN -> ErrorContainer to ErrorRed
        SecurityResolutionStatus.ACKNOWLEDGED -> WarningContainer to WarningAmber
        SecurityResolutionStatus.RESOLVED -> SuccessContainer to SuccessGreen
    }
    SysAdminTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun SysAdminControlStatusBadge(status: SecurityControlStatus) {
    val (bg, fg) = when (status) {
        SecurityControlStatus.VERIFIED -> SuccessContainer to SuccessGreen
        SecurityControlStatus.PROTOTYPE_LIMITATION -> WarningContainer to WarningAmber
        SecurityControlStatus.ATTENTION_REQUIRED -> ErrorContainer to ErrorRed
    }
    SysAdminTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun SysAdminInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun SysAdminActionReasonDialog(
    title: String,
    description: String,
    confirmLabel: String,
    initialReason: String = "",
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf(initialReason) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                SysAdminInputField(
                    value = reason,
                    onValueChange = {
                        reason = it
                        localError = null
                    },
                    label = "Audit Reason (minimum 5 characters)",
                    placeholder = "Explain governance or operational reason...",
                    singleLine = false,
                    minLines = 2
                )
                localError?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.labelSmall,
                        color = ErrorRed
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = reason.trim()
                    if (trimmed.length < 5) {
                        localError = "Provide an audit reason of at least 5 characters."
                    } else {
                        onConfirm(trimmed)
                    }
                }
            ) {
                Text(confirmLabel)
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
fun SysAdminSectionHeader(
    title: String,
    subtitle: String? = null
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

fun formatSysAdminTimestamp(epochMillis: Long?): String {
    if (epochMillis == null || epochMillis <= 0L) return "Never"
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))
}

fun formatSysAdminDate(epochMillis: Long?): String {
    if (epochMillis == null || epochMillis <= 0L) return "Unrecorded"
    return DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(epochMillis))
}
