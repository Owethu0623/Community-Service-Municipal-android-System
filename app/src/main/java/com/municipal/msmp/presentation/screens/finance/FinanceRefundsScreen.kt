package com.municipal.msmp.presentation.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.RefundRequestDetail
import com.municipal.msmp.domain.model.RefundStatus
import com.municipal.msmp.domain.model.formatCurrencyCents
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
import java.text.DateFormat
import java.util.Date

@Composable
fun FinanceRefundsScreen(
    viewModel: FinanceRefundsViewModel,
    onNavigateBack: () -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    var reviewTarget by remember { mutableStateOf<Pair<RefundRequestDetail, Boolean>?>(null) }
    var reviewNotesInput by remember { mutableStateOf("") }

    var processTarget by remember { mutableStateOf<RefundRequestDetail?>(null) }
    var processNotesInput by remember { mutableStateOf("") }

    reviewTarget?.let { (refund, approve) ->
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text(if (approve) "Approve Refund Request" else "Reject Refund Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "${refund.refundReference} · ${formatCurrencyCents(refund.amountCents)} (Payment ${refund.paymentReference})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FinanceMultilineField(
                        value = reviewNotesInput,
                        onValueChange = { reviewNotesInput = it },
                        label = "Finance Officer Review Notes *",
                        placeholder = if (approve) "Approval rationale & verification check..." else "Reason for declining refund..."
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.reviewRefund(refund.refundRequestId, approve, reviewNotesInput)
                        reviewNotesInput = ""
                        reviewTarget = null
                    }
                ) {
                    Text(
                        text = if (approve) "Approve" else "Reject",
                        color = if (approve) NavyPrimary else ErrorRed
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewTarget = null }) { Text("Cancel") }
            }
        )
    }

    processTarget?.let { refund ->
        AlertDialog(
            onDismissRequest = { processTarget = null },
            title = { Text("Generate Simulated Refund Reference") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Info,
                        title = "Simulated Local Prototype",
                        message = "Recording a processing reference updates local Room records only. No real money transfer or EFT disbursement occurs without a live banking/payment gateway.",
                        containerColor = WarningContainer,
                        contentColor = WarningAmber
                    )
                    FinanceMultilineField(
                        value = processNotesInput,
                        onValueChange = { processNotesInput = it },
                        label = "Processing Notes (Optional)",
                        placeholder = "e.g. Simulated EFT batch reference note"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.processRefund(refund.refundRequestId, processNotesInput.ifBlank { null })
                        processNotesInput = ""
                        processTarget = null
                    }
                ) {
                    Text("Record Simulated Reference")
                }
            },
            dismissButton = {
                TextButton(onClick = { processTarget = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Refunds & Reversals",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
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
                FinancePrototypeBanner()

                when {
                    uiState.isLoading -> {
                        MsmpCard { CircularProgressIndicator() }
                    }
                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Access Denied",
                            message = "Municipal refund records are restricted to active Finance Officers and read-only Auditors.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }
                    else -> {
                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircleOutline,
                                title = "Refund Action Recorded",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Refund Notice",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatus == null,
                                onClick = { viewModel.selectStatusFilter(null) },
                                label = { Text("All (${uiState.allRefunds.size})") }
                            )
                            RefundStatus.entries.forEach { status ->
                                val count = uiState.allRefunds.count { it.status == status }
                                FilterChip(
                                    selected = uiState.selectedStatus == status,
                                    onClick = { viewModel.selectStatusFilter(status) },
                                    label = { Text("${status.displayName} ($count)") }
                                )
                            }
                        }

                        if (uiState.filteredRefunds.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.ReceiptLong,
                                    title = "No Refund Requests",
                                    message = "No refund requests match the selected status filter.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            uiState.filteredRefunds.forEach { refund ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.large,
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = refund.refundReference,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                            RefundStatusBadge(status = refund.status)
                                        }
                                        FinanceDetailRow("Refund Amount", formatCurrencyCents(refund.amountCents), valueColor = NavyPrimary)
                                        FinanceDetailRow("Original Payment", "${refund.paymentReference} (${formatCurrencyCents(refund.originalPaymentAmountCents)})")
                                        FinanceDetailRow("Invoice", refund.invoiceNumber)
                                        FinanceDetailRow("Reason", refund.reason)
                                        FinanceDetailRow("Requested", dateFormat.format(Date(refund.requestedAtEpochMillis)))
                                        refund.reviewNotes?.let { FinanceDetailRow("Review Notes", it) }
                                        refund.processingReference?.let { procRef ->
                                            FinanceDetailRow(
                                                "Simulated Processing Ref",
                                                "$procRef (No live transfer)",
                                                valueColor = SuccessGreen
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            MsmpOutlinedButton(
                                                text = "View Invoice",
                                                onClick = { onOpenInvoiceDetail(refund.invoiceId) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (uiState.canMutateFinance && refund.status == RefundStatus.APPROVED) {
                                                MsmpPrimaryButton(
                                                    text = "Process (Sim.)",
                                                    isLoading = uiState.isSubmittingAction,
                                                    onClick = { processTarget = refund },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                        if (uiState.canMutateFinance && refund.status == RefundStatus.REQUESTED) {
                                            if (refund.requestedByUserId == uiState.currentUserId) {
                                                MsmpNoticeBanner(
                                                    icon = Icons.Outlined.Info,
                                                    title = "Segregation of Duties",
                                                    message = "You submitted this refund request. Another active Finance Officer must approve or reject it.",
                                                    containerColor = WarningContainer,
                                                    contentColor = WarningAmber
                                                )
                                            } else {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    MsmpPrimaryButton(
                                                        text = "Approve",
                                                        isLoading = uiState.isSubmittingAction,
                                                        onClick = { reviewTarget = refund to true },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    MsmpOutlinedButton(
                                                        text = "Reject",
                                                        enabled = !uiState.isSubmittingAction,
                                                        onClick = { reviewTarget = refund to false },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Demonstration prototype: refund workflow records audit history locally without transferring funds.",
                                            style = MaterialTheme.typography.bodySmall,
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
    }
}
