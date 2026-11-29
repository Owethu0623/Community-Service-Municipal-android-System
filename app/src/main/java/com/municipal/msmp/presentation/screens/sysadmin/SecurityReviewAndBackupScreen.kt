package com.municipal.msmp.presentation.screens.sysadmin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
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
fun SecurityReviewAndBackupScreen(
    viewModel: SecurityReviewAndBackupViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val saveBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { targetUri ->
        val backup = uiState.backupExport
        if (targetUri == null || backup == null) return@rememberLauncherForActivityResult
        try {
            context.contentResolver.openOutputStream(targetUri)?.use { stream ->
                stream.write(backup.jsonContent.toByteArray(Charsets.UTF_8))
                stream.flush()
            } ?: error("Unable to open output stream for selected file.")
            viewModel.recordSafSaveResult(
                success = true,
                detail = "Sanitized local backup saved to device location (${backup.suggestedFileName})."
            )
        } catch (ex: Exception) {
            viewModel.recordSafSaveResult(
                success = false,
                detail = "Could not write backup file: ${ex.message ?: "Unknown storage error"}."
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Security Review & Backup",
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
                        title = if (uiState.actionIsError) "Security / Export Notice" else "Completed",
                        message = msg,
                        containerColor = if (uiState.actionIsError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.actionIsError) ErrorRed else SuccessGreen
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Security posture checks require an active System Administrator or Auditor account.",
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
                    uiState.securityReview?.let { review ->
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric(
                                    label = "Verified Controls",
                                    count = review.verifiedCount,
                                    containerColor = SuccessContainer,
                                    contentColor = SuccessGreen
                                ),
                                KpiMetric(
                                    label = "Prototype Limitations",
                                    count = review.limitationCount,
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                ),
                                KpiMetric(
                                    label = "Attention Required",
                                    count = review.attentionCount,
                                    containerColor = if (review.attentionCount > 0) ErrorContainer else SuccessContainer,
                                    contentColor = if (review.attentionCount > 0) ErrorRed else SuccessGreen
                                )
                            )
                        )

                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Local Prototype Security Scope",
                            message = review.prototypeLimitationsNotice,
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SysAdminSectionHeader(
                                    title = "Security Control Verification",
                                    subtitle = "Live check across password hashing, manifest backup flags, private storage, RBAC, and audit trails"
                                )
                            }
                            MsmpOutlinedButton(
                                text = "Re-Run Security Posture Check",
                                onClick = viewModel::refreshSecurityReview
                            )
                            review.checks.forEachIndexed { index, check ->
                                if (index > 0) HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = check.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = check.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        SysAdminControlStatusBadge(check.status)
                                    }
                                    Text(
                                        text = check.details,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Sanitized Local Backup Export",
                            subtitle = "Generates a safe JSON snapshot of operational metadata while stripping password hashes, active session tokens, and sensitive secret fields."
                        )
                        if (!uiState.canExportBackup) {
                            Text(
                                text = "Read-only Auditor access: backup export generation is restricted to active System Administrators.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            MsmpPrimaryButton(
                                text = "Generate Sanitized Local Backup Snapshot",
                                isLoading = uiState.isGeneratingBackup,
                                onClick = viewModel::generateSanitizedBackup
                            )
                        }

                        uiState.backupExport?.let { backup ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Sanitized Snapshot Ready (${backup.suggestedFileName})",
                                message = backup.prototypeNotice,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                            Text(
                                text = "Excluded Sensitive Fields:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                backup.excludedSensitiveFields.forEach { field ->
                                    SysAdminTagChip(field, ErrorContainer, ErrorRed)
                                }
                            }
                            Text(
                                text = "Exported Record Counts:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                backup.recordCounts.forEach { (key, count) ->
                                    SysAdminTagChip("$key: $count", SuccessContainer, SuccessGreen)
                                }
                            }
                            MsmpOutlinedButton(
                                text = "Save JSON File via Device Storage",
                                onClick = { saveBackupLauncher.launch(backup.suggestedFileName) }
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = SurfaceVariantGrey
                            ) {
                                Text(
                                    text = backup.jsonContent.take(2500) +
                                        if (backup.jsonContent.length > 2500) "\n... (truncated preview; full payload saved on export)" else "",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
