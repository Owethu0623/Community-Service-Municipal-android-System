package com.municipal.msmp.presentation.screens.procurement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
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
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PurchaseOrdersScreen(
    viewModel: PurchaseOrdersViewModel,
    onNavigateBack: () -> Unit,
    onOpenOrderDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Purchase Orders & Goods Receipts",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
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
                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view Purchase Orders.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStatus == null && !uiState.readyForFinanceOnly,
                            onClick = {
                                viewModel.onStatusFilterChange(null)
                                viewModel.onReadyForFinanceToggle(false)
                            },
                            label = { Text("All (${uiState.orders.size})") }
                        )
                        FilterChip(
                            selected = uiState.readyForFinanceOnly,
                            onClick = { viewModel.onReadyForFinanceToggle(!uiState.readyForFinanceOnly) },
                            label = { Text("Ready for Finance Prep") }
                        )
                        PurchaseOrderStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.selectedStatus == st,
                                onClick = {
                                    viewModel.onStatusFilterChange(
                                        if (uiState.selectedStatus == st) null else st
                                    )
                                },
                                label = { Text(st.displayLabel) }
                            )
                        }
                    }

                    val list = uiState.filteredOrders
                    if (list.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No Purchase Orders match the active filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        list.forEach { po ->
                            PurchaseOrderCard(
                                order = po,
                                onClick = { onOpenOrderDetail(po.purchaseOrderId) }
                            )
                        }
                    }
                }
            }
        }
    }
}
