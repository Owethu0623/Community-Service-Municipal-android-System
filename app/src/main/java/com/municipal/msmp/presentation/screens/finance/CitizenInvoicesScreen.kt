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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun CitizenInvoicesScreen(
    viewModel: CitizenInvoicesViewModel,
    onNavigateBack: () -> Unit,
    onInvoiceSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "My Municipal Invoices",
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

                uiState.errorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Unable to Load Invoices",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard { CircularProgressIndicator() }
                    }

                    uiState.invoices.isEmpty() -> {
                        MsmpCard {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ReceiptLong,
                                title = "No Municipal Invoices Yet",
                                message = "When a municipal invoice is issued for your facility booking or service account, it will appear here so you can review balances and upload proof of payment.",
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = "Invoices (${uiState.invoices.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        uiState.invoices.forEach { invoice ->
                            InvoiceSummaryCard(
                                invoice = invoice,
                                onClick = { onInvoiceSelected(invoice.invoiceId) }
                            )
                        }
                    }
                }

                if (uiState.refunds.isNotEmpty()) {
                    Text(
                        text = "My Refund Requests (${uiState.refunds.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    uiState.refunds.forEach { refund ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = refund.refundReference,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    RefundStatusBadge(status = refund.status)
                                }
                                FinanceDetailRow("Amount", formatCurrencyCents(refund.amountCents), valueColor = NavyPrimary)
                                FinanceDetailRow("Invoice", refund.invoiceNumber)
                                FinanceDetailRow("Payment Ref", refund.paymentReference)
                                Text("Reason: ${refund.reason}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                refund.reviewNotes?.let {
                                    FinanceDetailRow("Finance Notes", it)
                                }
                                refund.processingReference?.let { procRef ->
                                    FinanceDetailRow(
                                        "Simulated Refund Ref",
                                        "$procRef (Local prototype — no bank transfer)",
                                        valueColor = SuccessGreen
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
