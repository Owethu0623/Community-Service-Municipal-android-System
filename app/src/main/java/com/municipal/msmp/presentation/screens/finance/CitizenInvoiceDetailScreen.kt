package com.municipal.msmp.presentation.screens.finance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun CitizenInvoiceDetailScreen(
    viewModel: CitizenInvoiceDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenLinkedBooking: ((Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val invoice = uiState.invoice

    val proofPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        viewModel.attachProofUri(uri)
    }

    var refundTargetPayment by remember { mutableStateOf<PaymentDetail?>(null) }
    var refundAmountInput by remember { mutableStateOf("") }
    var refundReasonInput by remember { mutableStateOf("") }

    refundTargetPayment?.let { targetPayment ->
        AlertDialog(
            onDismissRequest = { refundTargetPayment = null },
            title = { Text("Request Refund (Simulated)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Request a refund linked to verified payment ${targetPayment.paymentReference} (${targetPayment.formattedAmount}). Finance Officer approval is required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    MsmpTextField(
                        value = refundAmountInput,
                        onValueChange = { refundAmountInput = it },
                        label = "Refund Amount (ZAR) *",
                        leadingIcon = null,
                        keyboardType = KeyboardType.Decimal
                    )
                    FinanceMultilineField(
                        value = refundReasonInput,
                        onValueChange = { refundReasonInput = it },
                        label = "Refund Reason *",
                        placeholder = "e.g. Duplicate/overpayment or approved booking cancellation"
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
                    Text("Submit Request")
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
                title = invoice?.invoiceNumber ?: "Invoice Details",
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
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                FinancePrototypeBanner()

                when {
                    uiState.isLoading -> {
                        MsmpCard { CircularProgressIndicator() }
                    }

                    invoice == null || uiState.loadErrorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Invoice Unavailable",
                            message = uiState.loadErrorMessage ?: "Unable to load this invoice.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val effectiveStatus = invoice.effectiveStatus()

                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircleOutline,
                                title = "Payment Proof Logged",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Submission Notice",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Header & Amounts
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
                            FinanceDetailRow("Service", "${invoice.serviceType.displayName} (${invoice.serviceReference})")
                            FinanceDetailRow("Issue Date", formatEpochDay(invoice.issueDateEpochDay))
                            FinanceDetailRow(
                                "Due Date",
                                formatEpochDay(invoice.dueDateEpochDay),
                                valueColor = if (effectiveStatus == InvoiceStatus.OVERDUE) ErrorRed else MaterialTheme.colorScheme.onSurface
                            )
                            FinanceDetailRow("Subtotal", formatCurrencyCents(invoice.subtotalCents))
                            FinanceDetailRow("Charges", formatCurrencyCents(invoice.chargesCents))
                            FinanceDetailRow("Invoice Total", formatCurrencyCents(invoice.totalCents), valueColor = NavyPrimary)
                            if (invoice.creditedTotalCents > 0L) {
                                FinanceDetailRow("Credit Notes", "-${formatCurrencyCents(invoice.creditedTotalCents)}", valueColor = WarningAmber)
                            }
                            FinanceDetailRow("Verified Paid", formatCurrencyCents(invoice.paidVerifiedCents), valueColor = SuccessGreen)
                            if (invoice.overpaymentCents > 0L) {
                                FinanceDetailRow("Overpayment Credit", formatCurrencyCents(invoice.overpaymentCents), valueColor = NavyPrimary)
                            }
                            FinanceDetailRow(
                                "Outstanding Balance",
                                formatCurrencyCents(invoice.outstandingBalanceCents),
                                valueColor = if (invoice.outstandingBalanceCents > 0L) WarningAmber else SuccessGreen
                            )
                            if (invoice.bookingId != null && onOpenLinkedBooking != null) {
                                MsmpOutlinedButton(
                                    text = "View Linked Facility Booking",
                                    onClick = { onOpenLinkedBooking(invoice.bookingId) }
                                )
                            }
                        }

                        // Line Items
                        MsmpCard {
                            Text(
                                text = "Itemized Charges",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            invoice.lineItems.forEach { item ->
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
                                            Text(item.description, style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                                            Text(
                                                text = "Qty ${item.quantity} × ${formatCurrencyCents(item.unitPriceCents)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Text(
                                            text = formatCurrencyCents(item.lineTotalCents),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                    }
                                }
                            }
                        }

                        // Submit Simulated Payment + Proof
                        if (effectiveStatus.allowsPaymentRecording) {
                            MsmpCard {
                                Text(
                                    text = "Submit Payment Proof (Simulated)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Lock,
                                    title = "Verification Required",
                                    message = "Submitting payment details and uploading proof does NOT confirm payment or your facility booking. A Finance Officer must verify your proof first.",
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                                MsmpTextField(
                                    value = uiState.paymentRefInput,
                                    onValueChange = viewModel::onPaymentRefChanged,
                                    label = "Payment Reference *",
                                    placeholder = "e.g. EFT-BANK-90214",
                                    leadingIcon = Icons.Outlined.ReceiptLong
                                )
                                MsmpTextField(
                                    value = uiState.paymentAmountRandsInput,
                                    onValueChange = viewModel::onPaymentAmountChanged,
                                    label = "Amount Paid (ZAR) *",
                                    placeholder = "e.g. 300.00",
                                    leadingIcon = null,
                                    keyboardType = KeyboardType.Decimal
                                )
                                Text(
                                    text = "Payment Method (Cash payments must be recorded by an officer):",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PaymentMethod.entries
                                        .filterNot { it.requiresOfficerForRecording }
                                        .forEach { method ->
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
                                    label = "Notes (Optional)",
                                    placeholder = "Bank name, payer reference, or partial payment note"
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
                                                    text = "Attached Proof: ${uiState.stagedProof!!.fileName}",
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
                                        text = "Select Proof of Payment Document *",
                                        onClick = {
                                            proofPickerLauncher.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                                        }
                                    )
                                }
                                MsmpPrimaryButton(
                                    text = "Submit Simulated Payment Proof",
                                    isLoading = uiState.isSubmittingAction,
                                    onClick = viewModel::submitPaymentProof
                                )
                            }
                        }

                        // Citizen Payment History & Rejection Reasons
                        MsmpCard {
                            Text(
                                text = "Submitted Payments (${invoice.payments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (invoice.payments.isEmpty()) {
                                Text("No payments recorded on this invoice yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                invoice.payments.forEach { payment ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${payment.paymentReference} · ${payment.formattedAmount}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = NavyPrimary
                                                )
                                                PaymentVerificationBadge(status = payment.verificationStatus)
                                            }
                                            Text(
                                                text = "${payment.paymentMethod.displayName} · ${formatEpochDay(payment.paymentDateEpochDay)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            payment.latestVerification?.let { ver ->
                                                Text(
                                                    text = "Finance Decision Note: ${ver.reason}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (ver.decision == PaymentVerificationStatus.REJECTED) ErrorRed else SuccessGreen
                                                )
                                            }
                                            if (payment.verificationStatus == PaymentVerificationStatus.VERIFIED) {
                                                MsmpOutlinedButton(
                                                    text = "Request Refund",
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
                        }

                        if (invoice.creditNotes.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Credit Notes (${invoice.creditNotes.size})",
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
                                            Text(
                                                text = "${cn.creditNoteNumber} · -${formatCurrencyCents(cn.amountCents)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text("Reason: ${cn.reason}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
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
