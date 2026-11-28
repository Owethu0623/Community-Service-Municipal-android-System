package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.municipal.msmp.domain.model.AdminRequestFilter
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpTextButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun AdminRequestManagementScreen(
    viewModel: AdminRequestManagementViewModel,
    onNavigateBack: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Maintenance Request Queue",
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
                MsmpCard {
                    MsmpTextField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChanged,
                        label = "Search Requests",
                        placeholder = "Reference (MSR-...), title, citizen name, or suburb",
                        leadingIcon = Icons.Outlined.Search
                    )

                    Text(
                        text = "Status Bucket",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminRequestFilter.entries.forEach { filter ->
                            FilterChip(
                                selected = uiState.selectedStatusFilter == filter,
                                onClick = { viewModel.onStatusFilterSelected(filter) },
                                label = { Text(filter.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    Text(
                        text = "Priority",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedPriority == null,
                            onClick = { viewModel.onPrioritySelected(null) },
                            label = { Text("All Priorities") }
                        )
                        MaintenancePriority.entries.forEach { priority ->
                            FilterChip(
                                selected = uiState.selectedPriority == priority,
                                onClick = { viewModel.onPrioritySelected(priority) },
                                label = { Text(priority.displayName) }
                            )
                        }
                    }

                    if (uiState.categories.isNotEmpty()) {
                        Text(
                            text = "Category",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                    if (uiState.departments.isNotEmpty()) {
                        Text(
                            text = "Department",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedDepartmentId == null,
                                onClick = { viewModel.onDepartmentSelected(null) },
                                label = { Text("All Departments") }
                            )
                            uiState.departments.forEach { dept ->
                                FilterChip(
                                    selected = uiState.selectedDepartmentId == dept.departmentId,
                                    onClick = { viewModel.onDepartmentSelected(dept.departmentId) },
                                    label = { Text(dept.name) }
                                )
                            }
                        }
                    }

                    if (uiState.availableWards.isNotEmpty()) {
                        Text(
                            text = "Municipal Ward",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedWard == null,
                                onClick = { viewModel.onWardSelected(null) },
                                label = { Text("All Wards") }
                            )
                            uiState.availableWards.forEach { ward ->
                                FilterChip(
                                    selected = uiState.selectedWard == ward,
                                    onClick = { viewModel.onWardSelected(ward) },
                                    label = { Text(ward) }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Showing ${uiState.filteredRequests.size} of ${uiState.allRequests.size} requests",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextSecondary
                        )
                        MsmpTextButton(
                            text = "Reset Filters",
                            onClick = viewModel::clearAllFilters
                        )
                    }
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading maintenance requests...")
                        }
                    }
                } else if (uiState.filteredRequests.isEmpty()) {
                    OperationalSectionEmptyNotice(
                        message = "No maintenance requests match the active search or filter selection."
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.filteredRequests.forEach { request ->
                            OperationalRequestCard(
                                request = request,
                                onClick = { onOpenRequestDetail(request.requestId) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
