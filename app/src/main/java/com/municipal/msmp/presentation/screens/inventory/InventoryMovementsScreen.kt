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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryMovementsScreen(
    viewModel: InventoryMovementsViewModel,
    onNavigateBack: () -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showRecordDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Stock Movements Ledger",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canRecordMovements && uiState.items.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showRecordDialog = true },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Post Stock Movement")
                }
            }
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
                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Movement Recorded",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionError?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Movement Blocked",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Stock movement history is restricted to active municipal staff.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    MsmpTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChanged,
                        label = "Search by reference, item code, reason, or employee",
                        leadingIcon = Icons.Outlined.Search
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedTypeFilter == null,
                            onClick = { viewModel.onTypeFilterSelected(null) },
                            label = { Text("All Movements") }
                        )
                        StockMovementType.entries.forEach { type ->
                            FilterChip(
                                selected = uiState.selectedTypeFilter == type,
                                onClick = { viewModel.onTypeFilterSelected(type) },
                                label = { Text(type.displayName) }
                            )
                        }
                    }

                    if (uiState.isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (uiState.filteredMovements.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No stock movements match the current filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.filteredMovements.forEach { mov ->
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
                                    text = "${mov.itemName} · Qty: ${InventoryPolicy.formatQuantity(mov.quantity, mov.unitOfMeasurement)} (Balance: ${mov.quantityBefore} -> ${mov.quantityAfter})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (mov.sourceLocationName != null || mov.destinationLocationName != null) {
                                    Text(
                                        text = "Locations: ${mov.sourceLocationName ?: "External"} -> ${mov.destinationLocationName ?: "Issued Out"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (mov.linkedMaintenanceReference != null) {
                                    Text(
                                        text = "Maintenance Request: ${mov.linkedMaintenanceReference}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "Reason: ${mov.reason}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                mov.notes?.takeIf { it.isNotBlank() }?.let { note ->
                                    Text(
                                        text = "Notes: $note",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                Text(
                                    text = "Responsible: ${mov.responsibleEmployeeName} · Movement Date: ${formatInventoryEpochDay(mov.movementDateEpochDay)} · Logged: ${formatInventoryTimestamp(mov.recordedAtEpochMillis)}",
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

    if (showRecordDialog) {
        RecordStockMovementDialog(
            items = uiState.items,
            preselectedItemId = null,
            locations = uiState.locations,
            maintenanceRequests = uiState.maintenanceRequests,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showRecordDialog = false },
            onSubmit = { input ->
                viewModel.recordMovement(input) { showRecordDialog = false }
            }
        )
    }
}
