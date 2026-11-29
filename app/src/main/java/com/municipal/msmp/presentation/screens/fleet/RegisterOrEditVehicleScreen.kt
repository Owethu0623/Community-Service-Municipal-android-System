package com.municipal.msmp.presentation.screens.fleet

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterOrEditVehicleScreen(
    viewModel: RegisterOrEditVehicleViewModel,
    onNavigateBack: () -> Unit,
    onVehicleSaved: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedVehicleId) {
        uiState.savedVehicleId?.let { id ->
            onVehicleSaved(id)
        }
    }

    var deptExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.isEditMode) "Edit Fleet Vehicle" else "Register Fleet Vehicle",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.canManageVehicles) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Permission Required",
                        message = "Only Fleet Officers, Supervisors, Department Managers, or Administrators can register or edit fleet vehicles.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    uiState.errorMessage?.let { err ->
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Validation Error",
                            message = err,
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Vehicle Identification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.fleetNumber,
                                onValueChange = { v -> viewModel.updateField { it.copy(fleetNumber = v) } },
                                label = "Unique Fleet Number",
                                placeholder = "FLT-2026-005",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.registrationNumber,
                                onValueChange = { v -> viewModel.updateField { it.copy(registrationNumber = v) } },
                                label = "Registration Number",
                                placeholder = "MP-TR-510GP",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        ExposedDropdownMenuBox(
                            expanded = typeExpanded,
                            onExpandedChange = { typeExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = uiState.vehicleType.displayName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Vehicle Type") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = typeExpanded,
                                onDismissRequest = { typeExpanded = false }
                            ) {
                                VehicleType.entries.forEach { vt ->
                                    DropdownMenuItem(
                                        text = { Text(vt.displayName) },
                                        onClick = {
                                            viewModel.updateField { it.copy(vehicleType = vt) }
                                            typeExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.make,
                                onValueChange = { v -> viewModel.updateField { it.copy(make = v) } },
                                label = "Make",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.model,
                                onValueChange = { v -> viewModel.updateField { it.copy(model = v) } },
                                label = "Model",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.modelYear,
                                onValueChange = { v -> viewModel.updateField { it.copy(modelYear = v) } },
                                label = "Model Year",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(0.8f)
                            )
                            MsmpTextField(
                                value = uiState.vinNumber,
                                onValueChange = { v -> viewModel.updateField { it.copy(vinNumber = v) } },
                                label = "VIN / Chassis (Optional)",
                                leadingIcon = null,
                                modifier = Modifier.weight(1.2f)
                            )
                        }

                        val selectedDept = uiState.departments.firstOrNull { it.departmentId == uiState.selectedDepartmentId }
                        ExposedDropdownMenuBox(
                            expanded = deptExpanded,
                            onExpandedChange = { deptExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedDept?.name ?: "Select Department",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Assigned Municipal Department") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = deptExpanded,
                                onDismissRequest = { deptExpanded = false }
                            ) {
                                uiState.departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept.name) },
                                        onClick = {
                                            viewModel.updateField { it.copy(selectedDepartmentId = dept.departmentId) }
                                            deptExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        MsmpTextField(
                            value = uiState.homeDepot,
                            onValueChange = { v -> viewModel.updateField { it.copy(homeDepot = v) } },
                            label = "Home Depot / Yard",
                            leadingIcon = null
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Odometer, Fuel & Servicing",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.currentMileageKm,
                                onValueChange = { v -> viewModel.updateField { it.copy(currentMileageKm = v) } },
                                label = "Current Odometer (km)",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.tankCapacityLitres,
                                onValueChange = { v -> viewModel.updateField { it.copy(tankCapacityLitres = v) } },
                                label = "Tank Capacity (L)",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Text("Fuel Type", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FuelType.entries.forEach { ft ->
                                FilterChip(
                                    selected = uiState.fuelType == ft,
                                    onClick = { viewModel.updateField { it.copy(fuelType = ft) } },
                                    label = { Text(ft.displayName) }
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.serviceIntervalKm,
                                onValueChange = { v -> viewModel.updateField { it.copy(serviceIntervalKm = v) } },
                                label = "Service Interval (km)",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.serviceIntervalDays,
                                onValueChange = { v -> viewModel.updateField { it.copy(serviceIntervalDays = v) } },
                                label = "Service Interval (days)",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.nextServiceDueDate,
                                onValueChange = { v -> viewModel.updateField { it.copy(nextServiceDueDate = v) } },
                                label = "Next Service Due (YYYY-MM-DD)",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.nextServiceDueMileageKm,
                                onValueChange = { v -> viewModel.updateField { it.copy(nextServiceDueMileageKm = v) } },
                                label = "Next Service km",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Compliance Expiries, Condition & Status",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = uiState.licenceExpiryDate,
                                onValueChange = { v -> viewModel.updateField { it.copy(licenceExpiryDate = v) } },
                                label = "Licence Expiry (YYYY-MM-DD)",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.insuranceExpiryDate,
                                onValueChange = { v -> viewModel.updateField { it.copy(insuranceExpiryDate = v) } },
                                label = "Insurance Expiry (YYYY-MM-DD)",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpTextField(
                            value = uiState.roadworthyExpiryDate,
                            onValueChange = { v -> viewModel.updateField { it.copy(roadworthyExpiryDate = v) } },
                            label = "Roadworthy / COF Expiry (Optional YYYY-MM-DD)",
                            leadingIcon = null
                        )

                        Text("Condition Rating", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VehicleConditionRating.entries.forEach { cond ->
                                FilterChip(
                                    selected = uiState.conditionRating == cond,
                                    onClick = { viewModel.updateField { it.copy(conditionRating = cond) } },
                                    label = { Text(cond.displayName) }
                                )
                            }
                        }

                        Text("Operational Status", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            VehicleOperationalStatus.entries
                                .filter { it != VehicleOperationalStatus.ASSIGNED || uiState.operationalStatus == VehicleOperationalStatus.ASSIGNED }
                                .forEach { st ->
                                    FilterChip(
                                        selected = uiState.operationalStatus == st,
                                        onClick = { viewModel.updateField { it.copy(operationalStatus = st) } },
                                        label = { Text(st.displayName) }
                                    )
                                }
                        }

                        OutlinedTextField(
                            value = uiState.notes,
                            onValueChange = { v -> viewModel.updateField { it.copy(notes = v) } },
                            label = { Text("Fleet Notes (Optional)") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        if (uiState.isEditMode) {
                            MsmpTextField(
                                value = uiState.updateReason,
                                onValueChange = { v -> viewModel.updateField { it.copy(updateReason = v) } },
                                label = "Update Audit Reason",
                                leadingIcon = null
                            )
                        }

                        MsmpPrimaryButton(
                            text = if (uiState.isEditMode) "Save Vehicle Changes" else "Register Vehicle",
                            onClick = viewModel::saveVehicle,
                            isLoading = uiState.isSubmitting
                        )
                    }
                }
            }
        }
    }
}
