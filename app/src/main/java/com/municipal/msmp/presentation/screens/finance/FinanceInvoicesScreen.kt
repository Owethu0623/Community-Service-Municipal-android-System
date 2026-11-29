package com.municipal.msmp.presentation.screens.finance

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun FinanceInvoicesScreen(
    viewModel: FinanceInvoicesViewModel,
    onNavigateBack: () -> Unit,
    onCreateInvoice: (Long?) -> Unit,
    onInvoiceSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Invoices",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (uiState.canMutateFinance) {
                        IconButton(onClick = { onCreateInvoice(null) }) {
                            Icon(Icons.Outlined.Add, contentDescription = "Create invoice")
                        }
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
                            message = "Municipal invoice registers are restricted to active Finance Officers and read-only Auditors.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }
                    else -> {
                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircleOutline,
                                title = "Invoice Action Complete",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Unable to Complete Action",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (uiState.canMutateFinance) {
                            MsmpPrimaryButton(
                                text = "Create New Invoice / Draft",
                                onClick = { onCreateInvoice(null) }
                            )

                            if (uiState.approvedBookingsAwaitingInvoice.isNotEmpty()) {
                                MsmpCard {
                                    Text(
                                        text = "Generate Invoice from Approved Booking",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                    uiState.approvedBookingsAwaitingInvoice.forEach { (bookingId, label) ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            MsmpOutlinedButton(
                                                text = "Issue",
                                                enabled = !uiState.isSubmittingAction,
                                                onClick = { viewModel.generateInvoiceForBooking(bookingId) },
                                                modifier = Modifier.weight(0.55f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            label = "Search Invoices",
                            placeholder = "Invoice #, customer name, or booking ref...",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatusFilter == null,
                                onClick = { viewModel.onStatusFilterSelected(null) },
                                label = { Text("All (${uiState.allInvoices.size})") }
                            )
                            InvoiceStatus.entries.forEach { status ->
                                FilterChip(
                                    selected = uiState.selectedStatusFilter == status,
                                    onClick = { viewModel.onStatusFilterSelected(status) },
                                    label = { Text(status.displayName) }
                                )
                            }
                        }

                        if (uiState.filteredInvoices.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.ReceiptLong,
                                    title = "No Matching Invoices",
                                    message = "No invoices match your selected filter or search criteria.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            uiState.filteredInvoices.forEach { invoice ->
                                InvoiceSummaryCard(
                                    invoice = invoice,
                                    onClick = { onInvoiceSelected(invoice.invoiceId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
