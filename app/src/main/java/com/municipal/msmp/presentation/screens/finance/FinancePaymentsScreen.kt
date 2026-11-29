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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary

@Composable
fun FinancePaymentsScreen(
    viewModel: FinancePaymentsViewModel,
    onNavigateBack: () -> Unit,
    onPaymentSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Payment Verification Queue",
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
                            message = "Municipal payment queues are restricted to active Finance Officers and read-only Auditors.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }
                    else -> {
                        uiState.errorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Unable to Load Payments",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            label = "Search Payments",
                            placeholder = "Payment reference or invoice #...",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedStatus == null,
                                onClick = { viewModel.onStatusSelected(null) },
                                label = { Text("All (${uiState.allPayments.size})") }
                            )
                            PaymentVerificationStatus.entries.forEach { status ->
                                val count = uiState.allPayments.count { it.verificationStatus == status }
                                FilterChip(
                                    selected = uiState.selectedStatus == status,
                                    onClick = { viewModel.onStatusSelected(status) },
                                    label = { Text("${status.displayName} ($count)") }
                                )
                            }
                        }

                        if (uiState.filteredPayments.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Payments,
                                    title = "No Matching Payments",
                                    message = "No payment records match your current verification filter or search query.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            uiState.filteredPayments.forEach { payment ->
                                PaymentSummaryCard(
                                    payment = payment,
                                    onClick = { onPaymentSelected(payment.paymentId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
