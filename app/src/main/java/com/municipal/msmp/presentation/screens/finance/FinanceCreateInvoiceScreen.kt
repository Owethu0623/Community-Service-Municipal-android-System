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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.ReceiptLong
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.InvoiceLineItemInput
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.calculateInvoiceTotals
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun FinanceCreateInvoiceScreen(
    viewModel: FinanceCreateInvoiceViewModel,
    onNavigateBack: () -> Unit,
    onInvoiceCreated: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val previewTotals = calculateInvoiceTotals(
        lineItems = uiState.lineItems.map {
            InvoiceLineItemInput(
                description = it.description,
                itemType = it.itemType,
                quantity = it.quantityText.toIntOrNull() ?: 0,
                unitPriceCents = parseRandsToCents(it.unitPriceRandsText) ?: 0L
            )
        },
        additionalChargesCents = parseRandsToCents(uiState.additionalChargesRandsText) ?: 0L
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.linkedBookingId != null) "Invoice Booking" else "Create Invoice",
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
                        title = "Validation Error",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard { CircularProgressIndicator() }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "Creating or issuing municipal invoices is restricted to active Finance Officers.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    MsmpCard {
                        Text(
                            text = "1. Customer & Service Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Customer Account:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.customers.forEach { customer ->
                                FilterChip(
                                    selected = uiState.selectedCustomerId == customer.userId,
                                    onClick = { viewModel.selectCustomer(customer.userId) },
                                    label = { Text("${customer.fullName} (${customer.email})") }
                                )
                            }
                        }
                        Text(
                            text = "Service Category:",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InvoiceServiceType.entries.forEach { type ->
                                FilterChip(
                                    selected = uiState.serviceType == type,
                                    onClick = { viewModel.selectServiceType(type) },
                                    label = { Text(type.displayName) }
                                )
                            }
                        }
                        MsmpTextField(
                            value = uiState.serviceReference,
                            onValueChange = viewModel::onServiceReferenceChanged,
                            label = "Booking / Service Reference",
                            placeholder = "e.g. FB-2026-00001 or PERMIT-102",
                            leadingIcon = Icons.Outlined.ReceiptLong
                        )
                        MsmpTextField(
                            value = uiState.title,
                            onValueChange = viewModel::onTitleChanged,
                            label = "Invoice Title",
                            placeholder = "e.g. Community Hall Hire & Setup Fee",
                            leadingIcon = Icons.Outlined.Description
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpTextField(
                                value = uiState.dueInDaysText,
                                onValueChange = viewModel::onDueInDaysChanged,
                                label = "Due In (Days)",
                                placeholder = "14",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.additionalChargesRandsText,
                                onValueChange = viewModel::onAdditionalChargesChanged,
                                label = "Additional Charges (ZAR)",
                                placeholder = "0.00",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FinanceMultilineField(
                            value = uiState.notes,
                            onValueChange = viewModel::onNotesChanged,
                            label = "Invoice Notes (Optional)",
                            placeholder = "Payment instructions or billing notes..."
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "2. Line Items (${uiState.lineItems.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        uiState.lineItems.forEachIndexed { idx, item ->
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Line Item #${idx + 1}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                    if (uiState.lineItems.size > 1) {
                                        IconButton(onClick = { viewModel.removeLineItem(item.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove line item", tint = ErrorRed)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    InvoiceLineItemType.entries.forEach { t ->
                                        FilterChip(
                                            selected = item.itemType == t,
                                            onClick = {
                                                viewModel.updateLineItem(item.id) { it.copy(itemType = t) }
                                            },
                                            label = { Text(t.displayName) }
                                        )
                                    }
                                }
                                MsmpTextField(
                                    value = item.description,
                                    onValueChange = { v ->
                                        viewModel.updateLineItem(item.id) { it.copy(description = v) }
                                    },
                                    label = "Item Description",
                                    placeholder = "e.g. Main Hall Hire (3 hours)",
                                    leadingIcon = null
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MsmpTextField(
                                        value = item.quantityText,
                                        onValueChange = { v ->
                                            viewModel.updateLineItem(item.id) { it.copy(quantityText = v) }
                                        },
                                        label = "Qty",
                                        placeholder = "1",
                                        leadingIcon = null,
                                        keyboardType = KeyboardType.Number,
                                        modifier = Modifier.weight(0.38f)
                                    )
                                    MsmpTextField(
                                        value = item.unitPriceRandsText,
                                        onValueChange = { v ->
                                            viewModel.updateLineItem(item.id) { it.copy(unitPriceRandsText = v) }
                                        },
                                        label = "Unit Price (ZAR)",
                                        placeholder = "250.00",
                                        leadingIcon = null,
                                        keyboardType = KeyboardType.Decimal,
                                        modifier = Modifier.weight(0.62f)
                                    )
                                }
                            }
                        }
                        MsmpOutlinedButton(
                            text = "Add Line Item",
                            onClick = viewModel::addLineItem
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "3. Totals Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        FinanceDetailRow("Subtotal", formatCurrencyCents(previewTotals.subtotalCents))
                        FinanceDetailRow("Additional Charges", formatCurrencyCents(previewTotals.chargesCents))
                        FinanceDetailRow(
                            "Invoice Total",
                            formatCurrencyCents(previewTotals.totalCents),
                            valueColor = NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpOutlinedButton(
                                text = "Save Draft",
                                enabled = !uiState.isSubmitting,
                                onClick = { viewModel.submit(issueImmediately = false, onSuccess = onInvoiceCreated) },
                                modifier = Modifier.weight(1f)
                            )
                            MsmpPrimaryButton(
                                text = "Issue Invoice",
                                isLoading = uiState.isSubmitting,
                                onClick = { viewModel.submit(issueImmediately = true, onSuccess = onInvoiceCreated) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
