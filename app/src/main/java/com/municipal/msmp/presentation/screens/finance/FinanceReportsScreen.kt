package com.municipal.msmp.presentation.screens.finance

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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import java.time.LocalDate

@Composable
fun FinanceReportsScreen(
    viewModel: FinanceReportsViewModel,
    onNavigateBack: () -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit,
    onOpenPaymentDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val today = LocalDate.now().toEpochDay()
    val daysSpan = (uiState.toEpochDay - uiState.fromEpochDay).coerceAtLeast(0L)

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Finance Reports",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = viewModel::loadReport) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh report")
                    }
                }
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
            val isWide = maxWidth >= 600.dp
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
                            message = uiState.errorMessage ?: "Financial reports are restricted to active Finance Officers and read-only Auditors.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Assessment, contentDescription = null, tint = NavyPrimary)
                                Text(
                                    text = "Date Range Filter",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = "Reporting Period: ${formatEpochDay(uiState.fromEpochDay)} to ${formatEpochDay(uiState.toEpochDay)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = uiState.fromEpochDay == today && uiState.toEpochDay == today,
                                    onClick = { viewModel.applyRangePresetDays(0L) },
                                    label = { Text("Today") }
                                )
                                FilterChip(
                                    selected = daysSpan == 7L,
                                    onClick = { viewModel.applyRangePresetDays(7L) },
                                    label = { Text("Last 7 Days") }
                                )
                                FilterChip(
                                    selected = daysSpan == 30L,
                                    onClick = { viewModel.applyRangePresetDays(30L) },
                                    label = { Text("Last 30 Days") }
                                )
                                FilterChip(
                                    selected = uiState.fromEpochDay == LocalDate.now().withDayOfYear(1).toEpochDay(),
                                    onClick = viewModel::applyYearToDate,
                                    label = { Text("Year to Date") }
                                )
                            }
                        }

                        uiState.errorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Report Unavailable",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (uiState.report != null) {
                        val rep = uiState.report!!
                        val cards = listOf(
                            Triple("Invoiced in Period", formatCurrencyCents(rep.invoicedTotalCents), "${rep.invoicedCount} invoice(s)"),
                            Triple("Verified Revenue", formatCurrencyCents(rep.verifiedRevenueCents), "${rep.verifiedPaymentsCount} verified payment(s)"),
                            Triple("Processed Refunds (Sim.)", formatCurrencyCents(rep.processedRefundsTotalCents), "${rep.processedRefundsCount} refund(s)"),
                            Triple("Net Revenue (Sim.)", formatCurrencyCents(rep.netRevenueAfterRefundsCents), "${rep.pendingVerificationPaymentsCount} awaiting verify"),
                            Triple("Outstanding Snapshot", formatCurrencyCents(rep.outstandingTotalCents), "${rep.outstandingInvoicesCount} open invoice(s)"),
                            Triple("Overdue Snapshot", formatCurrencyCents(rep.overdueTotalCents), "${rep.overdueInvoicesCount} overdue invoice(s)")
                        )
                        val cols = if (isWide) 3 else 2
                        cards.chunked(cols).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { (label, valText, sub) ->
                                    FinanceStatCard(
                                        label = label,
                                        value = valText,
                                        subtitle = sub,
                                        accentColor = when (label) {
                                            "Overdue Snapshot" -> if (rep.overdueInvoicesCount > 0) ErrorRed else SuccessGreen
                                            "Outstanding Snapshot" -> if (rep.outstandingInvoicesCount > 0) WarningAmber else SuccessGreen
                                            "Verified Revenue", "Net Revenue (Sim.)" -> SuccessGreen
                                            else -> NavyPrimary
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cols - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Invoices in Period
                        MsmpCard {
                            Text(
                                text = "Invoices in Period (${rep.invoicesInPeriod.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (rep.invoicesInPeriod.isEmpty()) {
                                Text("No invoices issued in this date range.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                rep.invoicesInPeriod.forEach { invoice ->
                                    InvoiceSummaryCard(
                                        invoice = invoice,
                                        onClick = { onOpenInvoiceDetail(invoice.invoiceId) }
                                    )
                                }
                            }
                        }

                        // Payments in Period
                        MsmpCard {
                            Text(
                                text = "Payments in Period (${rep.paymentsInPeriod.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (rep.paymentsInPeriod.isEmpty()) {
                                Text("No payments recorded in this date range.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                rep.paymentsInPeriod.forEach { payment ->
                                    PaymentSummaryCard(
                                        payment = payment,
                                        onClick = { onOpenPaymentDetail(payment.paymentId) }
                                    )
                                }
                            }
                        }

                        // Refunds in Period
                        MsmpCard {
                            Text(
                                text = "Refunds in Period (${rep.refundsInPeriod.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (rep.refundsInPeriod.isEmpty()) {
                                Text("No refunds recorded in this date range.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            } else {
                                rep.refundsInPeriod.forEach { refund ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface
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
                                            Text(
                                                text = "Invoice ${refund.invoiceNumber} · Payment ${refund.paymentReference}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            refund.processingReference?.let { procRef ->
                                                Text(
                                                    text = "Simulated Ref: $procRef",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SuccessGreen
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

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
