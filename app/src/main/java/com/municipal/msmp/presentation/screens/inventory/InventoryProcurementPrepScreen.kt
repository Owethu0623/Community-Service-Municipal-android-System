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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryProcurementPrepScreen(
    viewModel: InventoryProcurementPrepViewModel,
    onNavigateBack: () -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    onCreateProcurementRequest: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Procurement Preparation & Reorder Alerts",
                onNavigateBack = onNavigateBack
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
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Batch 16 Procurement Handoff Readiness (No Auto-PO)",
                    message = "This screen highlights low-stock and out-of-stock municipal stores items with recommended replenishment quantities and preferred supplier quotes for Batch 16 Procurement. Purchase orders are NOT automatically generated.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Procurement preparation reports are restricted to Stores, Procurement, Finance, Audit, and Management roles.",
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
                            KpiMetric("Alert Items", s.totalAlertItems, WarningContainer, WarningAmber),
                            KpiMetric("Out of Stock", s.outOfStockCount, ErrorContainer, ErrorRed),
                            KpiMetric("Low Stock", s.lowStockCount, WarningContainer, WarningAmber)
                        )
                    )

                    MsmpCard {
                        Text(
                            text = "Estimated Total Replenishment Cost",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = InventoryPolicy.formatCurrencyCents(s.totalEstimatedReplenishmentCostCents),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Calculated across ${s.totalAlertItems} flagged store item(s) using target max levels and linked supplier quotes.",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }

                    if (s.recommendations.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No items currently require replenishment. All active stock balances exceed configured reorder points.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        s.recommendations.forEach { rec ->
                            MsmpCard(modifier = Modifier.clickable { onOpenItemDetail(rec.itemId) }) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${rec.itemCode} · ${rec.itemName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "${rec.categoryName} · ${rec.departmentName} · ${rec.storageLocationName}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    ReorderSeverityBadge(rec.severity)
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    InventoryTagChip(
                                        label = "On Hand: ${InventoryPolicy.formatQuantity(rec.currentQuantityOnHand, rec.unitOfMeasurement)}",
                                        backgroundColor = ErrorContainer,
                                        textColor = ErrorRed
                                    )
                                    InventoryTagChip(
                                        label = "Reorder <= ${InventoryPolicy.formatQuantity(rec.reorderPoint, rec.unitOfMeasurement)}",
                                        backgroundColor = WarningContainer,
                                        textColor = WarningAmber
                                    )
                                    InventoryTagChip(
                                        label = "Target Max: ${InventoryPolicy.formatQuantity(rec.targetMaxLevel, rec.unitOfMeasurement)}",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }

                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Recommended Order: ${InventoryPolicy.formatQuantity(rec.recommendedOrderQuantity, rec.unitOfMeasurement)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = InventoryPolicy.formatCurrencyCents(rec.estimatedReplenishmentCostCents),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                }

                                Text(
                                    text = if (rec.preferredSupplierName != null) {
                                        "Preferred Supplier: ${rec.preferredSupplierName} (${rec.preferredSupplierCode ?: "N/A"}) · ${rec.preferredSupplierPhone ?: "No phone"} · Lead Time: ${rec.leadTimeDays}d"
                                    } else {
                                        "No preferred supplier linked · Est. Lead Time: ${rec.leadTimeDays}d"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Handoff Status: ${rec.batch16HandoffStatus} · Auto-Flagged: ${if (rec.autoFlaggedForProcurement) "Yes" else "Manual Review"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                MsmpOutlinedButton(
                                    text = "Raise Procurement Request (Batch 16)",
                                    onClick = { onCreateProcurementRequest(rec.itemId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
