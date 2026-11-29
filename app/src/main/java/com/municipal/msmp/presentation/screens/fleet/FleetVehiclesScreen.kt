package com.municipal.msmp.presentation.screens.fleet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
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
fun FleetVehiclesScreen(
    viewModel: FleetVehiclesViewModel,
    onNavigateBack: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    onOpenRegisterVehicle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Vehicle Register",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManageVehicles) {
                FloatingActionButton(
                    onClick = onOpenRegisterVehicle,
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Register Vehicle")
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
                LocalFleetPrototypeNotice()

                MsmpTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search fleet number, reg, make/model, driver",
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
                        onClick = { viewModel.selectStatus(null) },
                        label = { Text("All Statuses") }
                    )
                    VehicleOperationalStatus.entries.forEach { status ->
                        FilterChip(
                            selected = uiState.selectedStatus == status,
                            onClick = {
                                viewModel.selectStatus(if (uiState.selectedStatus == status) null else status)
                            },
                            label = { Text(status.displayName) }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.attentionOnly,
                        onClick = viewModel::toggleAttentionOnly,
                        label = { Text("Service / Expiry Alerts") }
                    )
                    FilterChip(
                        selected = uiState.selectedFuelType == null,
                        onClick = { viewModel.selectFuelType(null) },
                        label = { Text("All Fuels") }
                    )
                    listOf(FuelType.DIESEL, FuelType.PETROL, FuelType.ELECTRIC, FuelType.HYBRID).forEach { fuel ->
                        FilterChip(
                            selected = uiState.selectedFuelType == fuel,
                            onClick = {
                                viewModel.selectFuelType(if (uiState.selectedFuelType == fuel) null else fuel)
                            },
                            label = { Text(fuel.displayName) }
                        )
                    }
                }

                if (uiState.departments.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedDepartmentId == null,
                            onClick = { viewModel.selectDepartment(null) },
                            label = { Text("All Departments") }
                        )
                        uiState.departments.forEach { dept ->
                            FilterChip(
                                selected = uiState.selectedDepartmentId == dept.departmentId,
                                onClick = {
                                    viewModel.selectDepartment(
                                        if (uiState.selectedDepartmentId == dept.departmentId) null else dept.departmentId
                                    )
                                },
                                label = { Text(dept.name) }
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
                } else if (uiState.filteredVehicles.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No vehicles match your selected filters.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "${uiState.filteredVehicles.size} vehicle(s) shown",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    uiState.filteredVehicles.forEach { vehicle ->
                        MsmpCard(
                            modifier = Modifier.clickable { onOpenVehicleDetail(vehicle.vehicleId) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${vehicle.fleetNumber} · ${vehicle.registrationNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                if (vehicle.isDemonstrationData) {
                                    FleetTagChip(
                                        label = "DEMO",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }
                            }
                            Text(
                                text = "${vehicle.make} ${vehicle.model} (${vehicle.modelYear}) · ${vehicle.vehicleType.displayName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${vehicle.departmentName} · ${vehicle.homeDepot}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = buildString {
                                    append("Odometer: ${vehicle.currentMileageKm} km · Fuel: ${vehicle.fuelType.displayName}")
                                    vehicle.assignedDriverName?.let { append(" · Driver: $it") }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VehicleStatusBadge(vehicle.operationalStatus)
                                VehicleConditionBadge(vehicle.conditionRating)
                                if (vehicle.isServiceOverdue) {
                                    FleetTagChip("Service Overdue", ErrorContainer, ErrorRed)
                                }
                                if (vehicle.isLicenceExpiringSoonOrExpired) {
                                    FleetTagChip(
                                        "Licence ${formatEpochDay(vehicle.licenceExpiryEpochDay)}",
                                        WarningContainer,
                                        WarningAmber
                                    )
                                }
                                if (vehicle.isInsuranceExpiringSoonOrExpired) {
                                    FleetTagChip(
                                        "Insurance ${formatEpochDay(vehicle.insuranceExpiryEpochDay)}",
                                        WarningContainer,
                                        WarningAmber
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
