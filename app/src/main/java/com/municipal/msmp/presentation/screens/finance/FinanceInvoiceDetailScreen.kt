package com.municipal.msmp.presentation.screens.finance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentDetail
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.formatCentsAsDecimalInput
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.maintenance.formatFileSizeReadable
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
fun FinanceInvoiceDetailScreen(
    viewModel: FinanceInvoiceDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenPaymentDetail: (Long) -> Unit,
    onOpenLinkedBooking: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val invoice = uiState.invoice
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    val proofPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        viewModel.attachProofUri(uri)
    }

    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReasonInput by remember { mutableStateOf("") }

    var showCreditNoteDialog by remember { mutableStateOf(false) }
    var creditNoteAmountInput by remember { mutableStateOf("") }
    var creditNoteReasonInput by remember { mutableStateOf("") }

    var refundTargetPayment by remember { mutableStateOf<PaymentDetail?>(null) }
    var refundAmountInput by remember { mutableStateOf("") }
    var refundReasonInput by remember { mutableStateOf("") }

    if (showCancelDialog && invoice != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Municipal Invoice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter an authorised cancellation reason for ${invoice.invoiceNumber}. Invoices with verified payments cannot be cancelled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FinanceMultilineField(
                        value = cancelReasonInput,
                        onValueChange = { cancelReasonInput = it },
                        label = "Cancellation Reason *",
                        placeholder = "e.g. Booking withdrawn prior to settlement"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelInvoice(cancelReasonInput)
                        cancelReasonInput = ""
                        showCancelDialog = false
                    }
                ) {
                    Text("Confirm Cancel", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Invoice") }
            }
        )
    }

    if (showCreditNoteDialog && invoice != null) {
        val remainingCreditableCents = (invoice.totalCents - invoice.creditedTotalCents).coerceAtLeast(0L)
        AlertDialog(
            onDismissRequest = { showCreditNoteDialog = false },
            title = { Text("Issue Credit Note / Reversal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Credit ${invoice.invoiceNumber} without deleting ledger history. Remaining creditable balance: ${formatCurrencyCents(remainingCreditableCents)}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    MsmpTextField(
                        value = creditNoteAmountInput,
                        onValueChange = { creditNoteAmountInput = it },
                        label = "Credit Note Amount (ZAR) *",
                        placeholder = "e.g. ${formatCentsAsDecimalInput(remainingCreditableCents)}",
                        leadingIcon = null,
                        keyboardType = KeyboardType.Decimal
                    )
                    FinanceMultilineField(
                        value = creditNoteReasonInput,
                        onValueChange = { creditNoteReasonInput = it },
                        label = "Authorised Credit / Reversal Reason *",
                        placeholder = "e.g. Fee waiver, partial adjustment, or full invoice reversal"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.issueCreditNote(creditNoteAmountInput, creditNoteReasonInput)
                        creditNoteAmountInput = ""
                        creditNoteReasonInput = ""
                        showCreditNoteDialog = false
                    }
                ) {
                    Text("Issue Credit Note")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreditNoteDialog = false }) { Text("Cancel") }
            }
        )
    }

    refundTargetPayment?.let { targetPayment ->
        AlertDialog(
            onDismissRequest = { refundTargetPayment = null },
            title = { Text("Request Refund (Simulated)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Linked Payment: ${targetPayment.paymentReference} (${targetPayment.formattedAmount}). Simulated refund requests require Finance approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    MsmpTextField(
                        value = refundAmountInput,
                        onValueChange = { refundAmountInput = it },
                        label = "Refund Amount (ZAR) *",
                        placeholder = "e.g. 150.00",
                        leadingIcon = null,
                        keyboardType = KeyboardType.Decimal
                    )
                    FinanceMultilineField(
                        value = refundReasonInput,
                        onValueChange = { refundReasonInput = it },
                        label = "Refund Reason *",
                        placeholder = "e.g. Approved overpayment or event cancellation refund"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.requestRefund(targetPayment.paymentId, refundAmountInput, refundReasonInput)
                        refundTargetPayment = null
                        refundAmountInput = ""
                        refundReasonInput = ""
                    }
                ) {
                    Text("Submit Refund Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { refundTargetPayment = null }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = invoice?.invoiceNumber ?: "Invoice Detail",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FinancePrototypeBanner()

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading invoice details...")
                            }
                        }
                    }

                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Access Denied",
                            message = uiState.loadErrorMessage ?: "Finance or Audit authorization is required to inspect this invoice.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    invoice == null || uiState.loadErrorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Invoice Unavailable",
                            message = uiState.loadErrorMessage ?: "Unable to load invoice.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val effectiveStatus = invoice.effectiveStatus()

                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircleOutline,
                                title = "Finance Action Recorded",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Validation / Policy Notice",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Invoice Header & Balance Summary
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = invoice.invoiceNumber,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                InvoiceStatusBadge(status = effectiveStatus)
                            }
                            Text(
                                text = invoice.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            FinanceDetailRow("Customer", invoice.customerNameSnapshot)
                            FinanceDetailRow("Customer Email", invoice.customerEmailSnapshot)
                            FinanceDetailRow("Customer Phone", invoice.customerPhoneSnapshot)
                            FinanceDetailRow("Service", "${invoice.serviceType.displayName} (${invoice.serviceReference})")
                            FinanceDetailRow("Issue Date", formatEpochDay(invoice.issueDateEpochDay))
                            FinanceDetailRow(
                                "Due Date",
                                formatEpochDay(invoice.dueDateEpochDay),
                                valueColor = if (effectiveStatus == InvoiceStatus.OVERDUE) ErrorRed else MaterialTheme.colorScheme.onSurface
                            )
                            invoice.notes?.takeIf { it.isNotBlank() }?.let {
                                FinanceDetailRow("Notes", it)
                            }
                            invoice.cancellationReason?.let { reason ->
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Cancel,
                                    title = "Cancelled Invoice",
                                    message = "Reason: $reason",
                                    containerColor = ErrorContainer,
                                    contentColor = ErrorRed
                                )
                            }
                            if (invoice.bookingId != null && onOpenLinkedBooking != null) {
                                MsmpOutlinedButton(
                                    text = "View Linked Booking #${invoice.bookingId}",
                                    onClick = { onOpenLinkedBooking(invoice.bookingId) }
                                )
                            }
                        }

                        // Line Items & Totals Breakdown
                        MsmpCard {
                            Text(
                                text = "Line Items & Charges",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            invoice.lineItems.forEach { line ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    color = AccentBlueSurface
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = line.description,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "${line.itemType.displayName} · Qty ${line.quantity} × ${formatCurrencyCents(line.unitPriceCents)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Text(
                                            text = formatCurrencyCents(line.lineTotalCents),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                    }
                                }
                            }
                            FinanceDetailRow("Subtotal", formatCurrencyCents(invoice.subtotalCents))
                            FinanceDetailRow("Additional Charges", formatCurrencyCents(invoice.chargesCents))
                            FinanceDetailRow("Invoice Total", formatCurrencyCents(invoice.totalCents), valueColor = NavyPrimary)
                            if (invoice.creditedTotalCents > 0L) {
                                FinanceDetailRow("Credit Notes Issued", "-${formatCurrencyCents(invoice.creditedTotalCents)}", valueColor = WarningAmber)
                                FinanceDetailRow(
                                    "Net Collectible Total",
                                    formatCurrencyCents((invoice.totalCents - invoice.creditedTotalCents).coerceAtLeast(0L)),
                                    valueColor = NavyPrimary
                                )
                            }
                            FinanceDetailRow("Verified Payments", formatCurrencyCents(invoice.paidVerifiedCents), valueColor = SuccessGreen)
                            if (invoice.overpaymentCents > 0L) {
                                FinanceDetailRow("Overpayment Credit", formatCurrencyCents(invoice.overpaymentCents), valueColor = NavyPrimary)
                            }
                            FinanceDetailRow(
                                "Outstanding Balance",
                                formatCurrencyCents(invoice.outstandingBalanceCents),
                                valueColor = if (invoice.outstandingBalanceCents > 0L) WarningAmber else SuccessGreen
                            )

                            if (uiState.canMutateFinance && invoice.storedStatus == InvoiceStatus.DRAFT) {
                                MsmpPrimaryButton(
                                    text = "Issue Draft Invoice",
                                    isLoading = uiState.isSubmittingAction,
                                    onClick = viewModel::issueDraftInvoice
                                )
                            }
                            val remainingCreditable = (invoice.totalCents - invoice.creditedTotalCents).coerceAtLeast(0L)
                            if (uiState.canMutateFinance &&
                                invoice.storedStatus != InvoiceStatus.DRAFT &&
                                invoice.storedStatus != InvoiceStatus.CANCELLED &&
                                remainingCreditable > 0L
                            ) {
                                MsmpOutlinedButton(
                                    text = "Issue Credit Note / Reversal",
                                    enabled = !uiState.isSubmittingAction,
                                    onClick = {
                                        creditNoteAmountInput = formatCentsAsDecimalInput(remainingCreditable)
                                        showCreditNoteDialog = true
                                    }
                                )
                            }
                            if (uiState.canMutateFinance && invoice.storedStatus != InvoiceStatus.CANCELLED && invoice.paidVerifiedCents == 0L) {
                                OutlinedButton(
                                    onClick = { showCancelDialog = true },
                                    enabled = !uiState.isSubmittingAction,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(1.2.dp, ErrorRed),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                                ) {
                                    Text("Cancel Invoice (Authorised Reason Required)")
                                }
                            }
                        }

                        // Record Simulated Payment (Separate from Verification)
                        if (uiState.canMutateFinance && effectiveStatus.allowsPaymentRecording) {
                            MsmpCard {
                                Text(
                                    text = "Record Simulated Payment (Officer Entry)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Info,
                                    title = "Separation of Recording & Verification",
                                    message = "Recording a payment stores it as PENDING VERIFICATION. A Finance Officer must still review proof and verify it before the invoice balance is reduced.",
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                                MsmpTextField(
                                    value = uiState.paymentRefInput,
                                    onValueChange = viewModel::onPaymentRefChanged,
                                    label = "Unique Payment Reference *",
                                    placeholder = "e.g. EFT-2026-88412",
                                    leadingIcon = Icons.Outlined.ReceiptLong
                                )
                                MsmpTextField(
                                    value = uiState.paymentAmountRandsInput,
                                    onValueChange = viewModel::onPaymentAmountChanged,
                                    label = "Payment Amount (ZAR) *",
                                    placeholder = "e.g. 500.00",
                                    leadingIcon = null,
                                    keyboardType = KeyboardType.Decimal
                                )
                                Text(
                                    text = "Approved Payment Method:",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PaymentMethod.entries.forEach { method ->
                                        FilterChip(
                                            selected = uiState.paymentMethod == method,
                                            onClick = { viewModel.onPaymentMethodSelected(method) },
                                            label = { Text(method.displayName) }
                                        )
                                    }
                                }
                                FinanceMultilineField(
                                    value = uiState.paymentNotesInput,
                                    onValueChange = viewModel::onPaymentNotesChanged,
                                    label = "Payment / Remittance Notes (Optional)",
                                    placeholder = "Bank ref, counter receipt number, or partial payment notes"
                                )
                                if (uiState.stagedProof != null) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Staged Proof: ${uiState.stagedProof!!.fileName}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NavyPrimary
                                                )
                                                Text(
                                                    text = formatFileSizeReadable(uiState.stagedProof!!.fileSizeBytes),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                            TextButton(onClick = viewModel::clearStagedProof) {
                                                Text("Remove", color = ErrorRed)
                                            }
                                        }
                                    }
                                } else {
                                    MsmpOutlinedButton(
                                        text = "Attach Payment Proof Document (Optional for Cash)",
                                        onClick = {
                                            proofPickerLauncher.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                                        }
                                    )
                                }
                                MsmpPrimaryButton(
                                    text = "Record Simulated Payment (Pending Verification)",
                                    isLoading = uiState.isSubmittingAction,
                                    onClick = viewModel::recordOfficerPayment
                                )
                            }
                        }

                        // Payments List
                        MsmpCard {
                            Text(
                                text = "Recorded Payments (${invoice.payments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (invoice.payments.isEmpty()) {
                                Text(
                                    text = "No payments have been recorded against this invoice yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                invoice.payments.forEach { payment ->
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        PaymentSummaryCard(
                                            payment = payment,
                                            onClick = { onOpenPaymentDetail(payment.paymentId) }
                                        )
                                        if (uiState.canMutateFinance && payment.verificationStatus == PaymentVerificationStatus.VERIFIED) {
                                            MsmpOutlinedButton(
                                                text = "Request Refund on ${payment.paymentReference}",
                                                onClick = {
                                                    refundTargetPayment = payment
                                                    refundAmountInput = formatCentsAsDecimalInput(payment.amountCents)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Credit Notes & Reversals
                        if (invoice.creditNotes.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Credit Notes & Reversals (${invoice.creditNotes.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                invoice.creditNotes.forEach { cn ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = WarningContainer
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${cn.creditNoteNumber} · -${formatCurrencyCents(cn.amountCents)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NavyPrimary
                                                )
                                                FinanceStatusChip(
                                                    label = if (cn.isFullReversal) "Full Reversal" else "Partial Credit",
                                                    containerColor = AccentBlueSurface,
                                                    contentColor = NavyPrimary
                                                )
                                            }
                                            Text("Reason: ${cn.reason}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Text(
                                                text = dateFormat.format(Date(cn.createdAtEpochMillis)),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Linked Refunds
                        if (invoice.refundRequests.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Refund Requests (${invoice.refundRequests.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                invoice.refundRequests.forEach { refund ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${refund.refundReference} · ${formatCurrencyCents(refund.amountCents)}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NavyPrimary
                                                )
                                                RefundStatusBadge(status = refund.status)
                                            }
                                            Text("Reason: ${refund.reason}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            refund.processingReference?.let { procRef ->
                                                Text(
                                                    text = "Simulated Processing Ref: $procRef (No live transfer occurred)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SuccessGreen
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Financial Ledger Entries
                        if (invoice.transactions.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Financial Ledger Entries (${invoice.transactions.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                invoice.transactions.forEach { tx ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${tx.entryType} (${tx.debitCredit})",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = formatCurrencyCents(tx.amountCents),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                        }
                                        Text(
                                            text = "${tx.transactionReference} · ${tx.description}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = dateFormat.format(Date(tx.occurredAtEpochMillis)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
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
