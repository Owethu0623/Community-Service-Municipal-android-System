package com.municipal.msmp.presentation.screens.inventory

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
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
fun InventoryDashboardScreen(
    viewModel: InventoryDashboardViewModel,
    onOpenRegister: () -> Unit,
    onOpenAddItem: () -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    onOpenMovements: () -> Unit,
    onOpenStockRequests: () -> Unit,
    onOpenProcurementPrep: () -> Unit,
    onOpenProfile: () -> Unit = {},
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
                title = "Stores & Inventory",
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
                            Icon(Icons.Outlined.Logout, contentDescription = "Sign Out")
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.officerName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 12 Municipal Stores & Resource Management · Track store stock balances, transactional movements, departmental requisitions, field maintenance issues, and Batch 16 reorder readiness.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                LocalInventoryPrototypeNotice()

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Municipal Stores & Inventory is restricted to active municipal staff accounts.",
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
                            KpiMetric("Total Items", s.totalItems, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Available", s.availableItems, SuccessContainer, SuccessGreen),
                            KpiMetric("Low Stock", s.lowStockItems, WarningContainer, WarningAmber),
                            KpiMetric("Out of Stock", s.outOfStockItems, ErrorContainer, ErrorRed),
                            KpiMetric("Pending Requests", s.pendingStockRequestsCount, WarningContainer, WarningAmber),
                            KpiMetric("Movements Logged", s.recentMovementsCount, AccentBlueSurface, NavyPrimary)
                        )
                    )

                    MsmpCard {
                        Text(
                            text = "Municipal Stock Holdings Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Units On Hand: ${InventoryPolicy.formatQuantity(s.totalUnitsOnHand, "units")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Estimated Value: ${InventoryPolicy.formatCurrencyCents(s.totalStockValuationCents)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        if (s.awaitingSupervisorReviewCount > 0 || s.awaitingStoresProcessingCount > 0) {
                            Text(
                                text = "Requests pipeline: ${s.awaitingSupervisorReviewCount} awaiting supervisor review · ${s.awaitingStoresProcessingCount} awaiting stores availability/issue.",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                    }

                    if (s.reorderAlertsCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Low Stock & Out-of-Stock Alerts",
                            message = "${s.reorderAlertsCount} inventory item(s) are at or below reorder threshold (${s.outOfStockItems} out of stock, ${s.lowStockItems} low stock). Review Procurement Preparation for Batch 16 handoff.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Item Register (${s.totalItems})",
                            onClick = onOpenRegister,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Stock Movements (${s.recentMovementsCount})",
                            onClick = onOpenMovements,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "Stock Requests (${s.pendingStockRequestsCount})",
                            onClick = onOpenStockRequests,
                            modifier = Modifier.weight(1f)
                        )
                        if (uiState.canViewProcurementPrep) {
                            MsmpOutlinedButton(
                                text = "Reorder Alerts (${s.reorderAlertsCount})",
                                onClick = onOpenProcurementPrep,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (uiState.canManageRegister) {
                        MsmpOutlinedButton(
                            text = "Add New Inventory Item",
                            onClick = onOpenAddItem
                        )
                    }

                    Text(
                        text = "Low & Out-of-Stock Watchlist",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.alertItems.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "All active items are currently above configured reorder thresholds.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.alertItems.forEach { item ->
                            MsmpCard(modifier = Modifier.clickable { onOpenItemDetail(item.itemId) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${item.itemCode} · ${item.name}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "${item.storageLocationName} · Reorder <= ${InventoryPolicy.formatQuantity(item.reorderLevel, item.unitOfMeasurement)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    InventoryStatusBadge(item.status)
                                }
                                Text(
                                    text = "On hand: ${InventoryPolicy.formatQuantity(item.quantityOnHand, item.unitOfMeasurement)} · Unit Cost: ${InventoryPolicy.formatCurrencyCents(item.unitCostCents)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ErrorRed
                                )
                            }
                        }
                    }

                    Text(
                        text = "Pending Stock Requests",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.pendingRequests.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No stock requests currently awaiting supervisor or stores action.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.pendingRequests.forEach { req ->
                            MsmpCard(modifier = Modifier.clickable { onOpenStockRequests() }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${req.requestReference} · ${req.departmentName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StockRequestStatusBadge(req.status)
                                }
                                Text(
                                    text = "${req.requestedByName} · ${req.purpose}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StockUrgencyBadge(req.urgency)
                                    Text(
                                        text = "${req.items.size} line item(s) · ${formatInventoryTimestamp(req.requestedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "Recent Stock Movements",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.recentMovements.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No stock movements recorded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.recentMovements.forEach { mov ->
                            MsmpCard(modifier = Modifier.clickable { onOpenItemDetail(mov.itemId) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${mov.movementReference} · ${mov.itemCode}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StockMovementTypeBadge(mov.movementType)
                                }
                                Text(
                                    text = "${mov.itemName} · Qty: ${InventoryPolicy.formatQuantity(mov.quantity, mov.unitOfMeasurement)} (${mov.quantityBefore} -> ${mov.quantityAfter})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "${mov.reason} · By ${mov.responsibleEmployeeName} · ${formatInventoryTimestamp(mov.recordedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
