package com.municipal.msmp.presentation.screens.procurement

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSoft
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProcurementDashboardScreen(
    viewModel: ProcurementDashboardViewModel,
    onOpenSuppliers: () -> Unit,
    onOpenRequests: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    onOpenPurchaseOrders: () -> Unit,
    onOpenPurchaseOrderDetail: (Long) -> Unit,
    onOpenInventoryReorderAlerts: () -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: (() -> Unit)? = null,
    onNavigateBack: (() -> Unit)? = null,
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Procurement & Suppliers",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notification Centre")
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = "Document Centre")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profile")
                    }
                    if (onSignOut != null) {
                        IconButton(onClick = onSignOut) {
                            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign Out")
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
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
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = NavyPrimary
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Module 14 · Municipal Supply Chain & Procurement",
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentBlueSoft
                        )
                        Text(
                            text = "Welcome, ${uiState.actor?.fullName ?: "Procurement Officer"}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Manage supplier compliance, departmental requisitions, weighted quotation evaluation, authorised Purchase Orders, Goods Receipts into Batch 14 Stores, and Batch 9 Finance handoffs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AccentBlueSoft
                        )
                    }
                }

                ProcurementPrototypeBanner()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Municipal procurement records are restricted to authorised municipal staff roles.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    val s = uiState.summary
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Active Suppliers", s.activeSuppliers, SuccessContainer, SuccessGreen),
                            KpiMetric("Pending Approvals", s.pendingApprovalCount, WarningContainer, WarningAmber),
                            KpiMetric("RFQ & Evaluation", s.rfqAndEvaluationCount, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Ordered / Partial", s.awardedAndOrderedCount + s.partiallyDeliveredCount, WarningContainer, WarningAmber)
                        )
                    )

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Committed PO Value & Pipeline",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = ProcurementPolicy.formatCurrencyCents(s.committedOrderValueCents),
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                            ProcurementTagChip(
                                label = "${s.purchaseOrdersReadyForFinanceCount} PO(s) Ready for Finance",
                                backgroundColor = if (s.purchaseOrdersReadyForFinanceCount > 0) WarningContainer else SuccessContainer,
                                textColor = if (s.purchaseOrdersReadyForFinanceCount > 0) WarningAmber else SuccessGreen
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProcurementTagChip(label = "Total Requests: ${s.totalRequests}")
                            ProcurementTagChip(label = "Completed: ${s.completedCount}")
                            ProcurementTagChip(label = "Pending Supplier Verify: ${s.pendingVerificationSuppliers}")
                            ProcurementTagChip(label = "Low-Stock Alerts (Batch 14): ${s.lowStockReorderAlertsCount}")
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Procurement Navigation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpPrimaryButton(
                                text = "Requests (${s.totalRequests})",
                                onClick = onOpenRequests,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpPrimaryButton(
                                text = "Suppliers (${s.totalSuppliers})",
                                onClick = onOpenSuppliers,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpOutlinedButton(
                                text = "Purchase Orders & GRN",
                                onClick = onOpenPurchaseOrders,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpOutlinedButton(
                                text = "Reorder Alerts (${s.lowStockReorderAlertsCount})",
                                onClick = onOpenInventoryReorderAlerts,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Active Purchase Orders & Finance Prep",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.actionPurchaseOrders.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No open Purchase Orders require authorisation, receiving, or finance preparation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        } else {
                            uiState.actionPurchaseOrders.forEach { po ->
                                PurchaseOrderCard(
                                    order = po,
                                    onClick = { onOpenPurchaseOrderDetail(po.purchaseOrderId) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Recent Procurement Requests",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.recentRequests.isEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "No procurement requisitions recorded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        } else {
                            uiState.recentRequests.forEach { req ->
                                ProcurementRequestCard(
                                    request = req,
                                    onClick = { onOpenRequestDetail(req.procurementRequestId) }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
