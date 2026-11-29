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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.InventoryStockFilter
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryRegisterScreen(
    viewModel: InventoryRegisterViewModel,
    onNavigateBack: () -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    onOpenAddItem: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Inventory Item Register",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManageRegister) {
                FloatingActionButton(
                    onClick = onOpenAddItem,
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Add Inventory Item")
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
                MsmpTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    label = "Search by item code, name, location, or department",
                    leadingIcon = Icons.Outlined.Search
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InventoryStockFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = uiState.selectedFilter == filter,
                            onClick = { viewModel.onFilterSelected(filter) },
                            label = { Text(filter.displayName) }
                        )
                    }
                }

                if (uiState.categories.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedCategoryId == null,
                            onClick = { viewModel.onCategorySelected(null) },
                            label = { Text("All Categories") }
                        )
                        uiState.categories.forEach { cat ->
                            FilterChip(
                                selected = uiState.selectedCategoryId == cat.categoryId,
                                onClick = { viewModel.onCategorySelected(cat.categoryId) },
                                label = { Text(cat.name) }
                            )
                        }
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
                } else if (uiState.filteredItems.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No inventory items match the selected filter criteria.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    uiState.filteredItems.forEach { item ->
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
                                        text = "${item.categoryName} · ${item.departmentName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                InventoryStatusBadge(item.status)
                            }
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                InventoryTagChip(
                                    label = "Qty: ${InventoryPolicy.formatQuantity(item.quantityOnHand, item.unitOfMeasurement)}",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                                InventoryTagChip(
                                    label = "Reorder <= ${InventoryPolicy.formatQuantity(item.reorderLevel, item.unitOfMeasurement)}",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                                InventoryTagChip(
                                    label = "Unit: ${InventoryPolicy.formatCurrencyCents(item.unitCostCents)}",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                            }
                            Text(
                                text = "Location: ${item.storageLocationName} · Value: ${InventoryPolicy.formatCurrencyCents(item.totalValueCents)}",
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
