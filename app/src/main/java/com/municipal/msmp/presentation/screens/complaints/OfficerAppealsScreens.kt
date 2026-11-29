package com.municipal.msmp.presentation.screens.complaints

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.ComplaintAppealPolicy
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.DividerLight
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
fun OfficerAppealsQueueScreen(
    viewModel: OfficerAppealsQueueViewModel,
    onNavigateBack: () -> Unit,
    onOpenAppealReview: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Appeals Review Queue",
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
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LocalComplaintsStorageNotice()

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading municipal appeals queue...")
                            }
                        }
                    }

                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Restricted Review Queue",
                            message = "Only Administrators, Compliance Officers, Department Managers, and Auditors may inspect the appeals queue.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatusFilter == null,
                                onClick = { viewModel.selectStatusFilter(null) },
                                label = { Text("All (${uiState.appeals.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                            AppealStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = uiState.selectedStatusFilter == status,
                                    onClick = { viewModel.selectStatusFilter(status) },
                                    label = { Text(status.displayName) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NavyPrimary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }

                        val filtered = if (uiState.selectedStatusFilter == null) {
                            uiState.appeals
                        } else {
                            uiState.appeals.filter { it.currentStatus == uiState.selectedStatusFilter }
                        }

                        if (filtered.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No appeals in this filter",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Formal appeals lodged against municipal decisions will appear here for independent review.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            filtered.forEach { appeal ->
                                MsmpCard(
                                    modifier = Modifier.clickable { onOpenAppealReview(appeal.appealId) }
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = appeal.appealReference,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        AppealStatusChip(status = appeal.currentStatus)
                                    }
                                    Text(
                                        text = "${appeal.sourceModule.displayName} · ${appeal.sourceReference}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Appellant: ${appeal.appellantDisplayName} · Original Decision: ${appeal.originalDecision}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Updated ${formatBatch11Timestamp(appeal.updatedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OfficerAppealReviewScreen(
    viewModel: OfficerAppealReviewViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var selectedStatus by rememberSaveable { mutableStateOf<AppealStatus?>(null) }
    var decisionOutcome by rememberSaveable { mutableStateOf("") }
    var decisionReason by rememberSaveable { mutableStateOf("") }
    var remedialInstructions by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Appeal Adjudication",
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
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                        title = if (uiState.isError) "Decision Rejected" else "Appeal Decision Recorded",
                        message = msg,
                        containerColor = if (uiState.isError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.isError) ErrorRed else SuccessGreen
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading appeal adjudication file...")
                            }
                        }
                    }

                    uiState.detail == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Appeal Unavailable",
                            message = "This appeal could not be loaded or is restricted.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val detail = uiState.detail!!
                        val summary = detail.summary
                        val validNextStatuses = AppealStatus.entries.filter {
                            ComplaintAppealPolicy.isValidAppealTransition(summary.currentStatus, it)
                        }
                        if (selectedStatus !in validNextStatuses) {
                            selectedStatus = validNextStatuses.firstOrNull()
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = summary.appealReference,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                AppealStatusChip(status = summary.currentStatus)
                            }
                            Text(
                                text = "Appellant: ${summary.appellantDisplayName} · ${summary.sourceModule.displayName} (${summary.sourceReference})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Original Decision: ${summary.originalDecision}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = detail.originalDecisionSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = "Appeal Reason: ${detail.appealReason}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Requested Outcome: ${detail.requestedOutcome}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyPrimary
                            )
                        }

                        if (detail.evidence.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Appeal Evidence (${detail.evidence.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                detail.evidence.forEach { ev ->
                                    EvidenceFileRow(
                                        fileName = ev.fileName,
                                        mimeType = ev.mimeType,
                                        fileSizeBytes = ev.fileSizeBytes
                                    )
                                }
                            }
                        }

                        if (!detail.canReviewAppeal) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Gavel,
                                title = "Separation of Duties / Read-Only View",
                                message = "You cannot adjudicate this appeal (either you are the appellant or your active role is read-only for appeals).",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        } else if (validNextStatuses.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Record Appeal Review / Determination",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    validNextStatuses.forEach { status ->
                                        FilterChip(
                                            selected = selectedStatus == status,
                                            onClick = { selectedStatus = status },
                                            label = { Text(status.displayName) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                                MsmpTextField(
                                    value = decisionOutcome,
                                    onValueChange = { decisionOutcome = it },
                                    label = "Decision Outcome Heading",
                                    placeholder = "e.g., Appeal Upheld — Fee Adjustment Approved",
                                    leadingIcon = null
                                )
                                OutlinedTextField(
                                    value = decisionReason,
                                    onValueChange = { decisionReason = it },
                                    label = { Text("Formal Adjudication Reason") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 3
                                )
                                MsmpTextField(
                                    value = remedialInstructions,
                                    onValueChange = { remedialInstructions = it },
                                    label = "Remedial Instructions (Optional)",
                                    leadingIcon = null
                                )
                                MsmpPrimaryButton(
                                    text = "Record Appeal Decision",
                                    enabled = selectedStatus != null,
                                    isLoading = uiState.isProcessing,
                                    onClick = {
                                        selectedStatus?.let { targetStatus ->
                                            viewModel.recordDecisionStep(
                                                newStatus = targetStatus,
                                                outcome = decisionOutcome,
                                                reason = decisionReason,
                                                remedialInstructions = remedialInstructions
                                            )
                                            decisionOutcome = ""
                                            decisionReason = ""
                                            remedialInstructions = ""
                                        }
                                    }
                                )
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Appeal Decision History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.decisions.forEach { step ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${step.newStatus.displayName} · ${step.decisionOutcome}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    Text(text = step.decisionReason, style = MaterialTheme.typography.bodySmall)
                                    step.remedialInstructions?.let { rem ->
                                        Text(
                                            text = "Remedial Instructions: $rem",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SuccessGreen
                                        )
                                    }
                                    Text(
                                        text = "${step.reviewerName} · ${formatBatch11Timestamp(step.decidedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                HorizontalDivider(color = DividerLight)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
