package com.municipal.msmp.presentation.screens.finance

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
fun FinancePaymentDetailScreen(
    viewModel: FinancePaymentDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val payment = uiState.payment
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    var showRefundDialog by remember { mutableStateOf(false) }
    var refundAmountInput by remember(payment?.paymentId) {
        mutableStateOf(
            payment?.let { formatCentsAsDecimalInput(it.amountCents) } ?: ""
        )
    }
    var refundReasonInput by remember { mutableStateOf("") }

    if (showRefundDialog && payment != null) {
        AlertDialog(
            onDismissRequest = { showRefundDialog = false },
            title = { Text("Request Refund (Simulated)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Link refund to verified payment ${payment.paymentReference} (${payment.formattedAmount}). No real bank payout occurs in this local prototype.",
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
                        placeholder = "e.g. Overpayment credit or cancelled booking refund"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.requestRefund(refundAmountInput, refundReasonInput)
                        refundReasonInput = ""
                        showRefundDialog = false
                    }
                ) {
                    Text("Submit Refund Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRefundDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = payment?.paymentReference ?: "Payment Verification",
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
                        MsmpCard { CircularProgressIndicator() }
                    }

                    !uiState.hasAccess -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Access Denied",
                            message = uiState.loadErrorMessage ?: "Finance or Audit authorization is required to inspect this payment.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    payment == null || uiState.loadErrorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Payment Unavailable",
                            message = uiState.loadErrorMessage ?: "Unable to load payment record.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircleOutline,
                                title = "Verification Decision Saved",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Verification / Policy Error",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Payment Overview
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = payment.paymentReference,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                PaymentVerificationBadge(status = payment.verificationStatus)
                            }
                            FinanceDetailRow("Payment Amount", payment.formattedAmount, valueColor = NavyPrimary)
                            FinanceDetailRow("Method", payment.paymentMethod.displayName)
                            FinanceDetailRow("Payment Date", formatEpochDay(payment.paymentDateEpochDay))
                            FinanceDetailRow("Invoice", payment.invoiceNumber ?: "#${payment.invoiceId}")
                            payment.bookingId?.let {
                                FinanceDetailRow("Linked Facility Booking", "#$it")
                            }
                            if (payment.isUnderpayment) {
                                FinanceStatusChip("Underpayment / Partial Payment", WarningContainer, WarningAmber)
                            }
                            if (payment.isOverpayment) {
                                FinanceStatusChip(
                                    "Overpayment Credit (+${formatCurrencyCents(payment.overpaymentCents)})",
                                    AccentBlueSurface,
                                    NavyPrimary
                                )
                            }
                            payment.notes?.takeIf { it.isNotBlank() }?.let {
                                FinanceDetailRow("Notes", it)
                            }
                            MsmpOutlinedButton(
                                text = "Open Invoice ${payment.invoiceNumber ?: ""}",
                                onClick = { onOpenInvoiceDetail(payment.invoiceId) }
                            )
                        }

                        // Attached Proof Documents
                        MsmpCard {
                            Text(
                                text = "Payment Proof Documents (${payment.proofs.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Lock,
                                title = "Proof Upload != Confirmation",
                                message = "Uploaded proof documents are unverified supporting evidence until an authorised Finance Officer explicitly verifies this payment.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                            if (payment.proofs.isEmpty()) {
                                Text(
                                    text = "No proof document attached.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                payment.proofs.forEach { proof ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = proof.fileName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "${proof.mimeType} · ${formatFileSizeReadable(proof.fileSizeBytes)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Text(
                                                text = "Stored in managed prototype storage: ${proof.relativeStoragePath}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                            Text(
                                                text = "Uploaded: ${dateFormat.format(Date(proof.uploadedAtEpochMillis))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Finance Officer Verification Action Panel
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.VerifiedUser, contentDescription = null, tint = NavyPrimary)
                                Text(
                                    text = "Finance Officer Verification",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }

                            if (!uiState.isFinanceOfficer) {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Lock,
                                    title = "Finance Officer Authorization Required",
                                    message = "Only Finance Officers can verify or reject payments. Citizens and Booking Officers are blocked in repository business logic.",
                                    containerColor = ErrorContainer,
                                    contentColor = ErrorRed
                                )
                            } else if (payment.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION) {
                                FinanceMultilineField(
                                    value = uiState.reasonInput,
                                    onValueChange = viewModel::onReasonChanged,
                                    label = "Verification / Rejection Reason *",
                                    placeholder = "e.g. Bank statement EFT reference confirmed, or proof unclear / amount mismatch..."
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Verify Payment",
                                        isLoading = uiState.isSubmittingAction,
                                        onClick = { viewModel.submitDecision(PaymentVerificationStatus.VERIFIED) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { viewModel.submitDecision(PaymentVerificationStatus.REJECTED) },
                                        enabled = !uiState.isSubmittingAction,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp),
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(1.2.dp, ErrorRed),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                                    ) {
                                        Text("Reject Payment")
                                    }
                                }
                            } else {
                                Text(
                                    text = "Current state: ${payment.verificationStatus.displayName}.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                if (payment.verificationStatus == PaymentVerificationStatus.VERIFIED) {
                                    MsmpOutlinedButton(
                                        text = "Request Refund for Verified Payment",
                                        enabled = !uiState.isSubmittingAction,
                                        onClick = { showRefundDialog = true }
                                    )
                                }
                            }
                        }

                        // Verification Audit History
                        if (payment.verifications.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Verification History (${payment.verifications.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                payment.verifications.forEach { ver ->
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
                                                PaymentVerificationBadge(status = ver.decision)
                                                Text(
                                                    text = dateFormat.format(Date(ver.verifiedAtEpochMillis)),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMuted
                                                )
                                            }
                                            Text(ver.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
