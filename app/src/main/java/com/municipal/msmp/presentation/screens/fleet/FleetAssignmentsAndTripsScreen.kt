package com.municipal.msmp.presentation.screens.fleet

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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.AssignmentStatus
import com.municipal.msmp.domain.model.DriverStatus
import com.municipal.msmp.domain.model.FleetMaintenanceRequestOption
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.RecordTripInput
import com.municipal.msmp.domain.model.ReturnVehicleInput
import com.municipal.msmp.domain.model.VehicleAssignmentItem
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleDriverItem
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleSummary
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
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
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FleetAssignmentsAndTripsScreen(
    viewModel: FleetAssignmentsAndTripsViewModel,
    onNavigateBack: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAssignDialog by remember { mutableStateOf(false) }
    var returnTarget by remember { mutableStateOf<VehicleAssignmentItem?>(null) }
    var showTripDialog by remember { mutableStateOf(false) }
    var showRegisterDriverDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Assignments, Trips & Drivers",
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
                LocalFleetPrototypeNotice()

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Recorded",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionError?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Conflict Blocked",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.canManageAssignments) {
                        MsmpPrimaryButton(
                            text = "Assign Vehicle",
                            onClick = { showAssignDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (uiState.canLogTrips) {
                        MsmpOutlinedButton(
                            text = "Log Trip",
                            onClick = { showTripDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                if (uiState.canManageAssignments) {
                    MsmpOutlinedButton(
                        text = "Register Driver",
                        onClick = { showRegisterDriverDialog = true }
                    )
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Assignments (${uiState.assignments.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Trips (${uiState.trips.size})") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text("Drivers (${uiState.drivers.size})") }
                    )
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
                } else {
                    when (selectedTab) {
                        0 -> {
                            if (uiState.assignments.isEmpty()) {
                                MsmpCard {
                                    Text("No vehicle assignments recorded.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            } else {
                                uiState.assignments.forEach { asg ->
                                    MsmpCard(
                                        modifier = Modifier.clickable { onOpenVehicleDetail(asg.vehicleId) }
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${asg.fleetNumber} · ${asg.driverName}",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AssignmentStatusBadge(asg.assignmentStatus)
                                        }
                                        Text(
                                            text = "${asg.assignmentReference} · ${asg.vehicleDisplayName} · ${asg.departmentName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextMuted
                                        )
                                        Text(asg.purpose, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            text = "Start: ${asg.startMileageKm} km" +
                                                (asg.endMileageKm?.let { " · End: $it km" } ?: "") +
                                                " · ${formatFleetTimestamp(asg.assignedAtEpochMillis)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                        if (asg.assignmentStatus == AssignmentStatus.ACTIVE && uiState.canManageAssignments) {
                                            MsmpOutlinedButton(
                                                text = "Record Vehicle Return",
                                                onClick = { returnTarget = asg }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (uiState.trips.isEmpty()) {
                                MsmpCard {
                                    Text("No trips recorded yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            } else {
                                uiState.trips.forEach { trp ->
                                    MsmpCard(
                                        modifier = Modifier.clickable { onOpenVehicleDetail(trp.vehicleId) }
                                    ) {
                                        Text(
                                            text = "${trp.tripReference} · ${trp.fleetNumber} (${trp.registrationNumber})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "${trp.originLocation} -> ${trp.destinationLocation}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${trp.purpose} · Driver: ${trp.driverName}" +
                                                (trp.linkedMaintenanceRequestRef?.let { " · Request: $it" } ?: ""),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Odometer ${trp.startMileageKm} km -> ${trp.endMileageKm ?: "-"} km (${trp.distanceKm ?: 0} km)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        2 -> {
                            if (uiState.drivers.isEmpty()) {
                                MsmpCard {
                                    Text("No municipal drivers registered yet.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            } else {
                                uiState.drivers.forEach { drv ->
                                    MsmpCard {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${drv.fullName} (${drv.driverCode})",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary,
                                                modifier = Modifier.weight(1f)
                                            )
                                            FleetTagChip(
                                                label = if (drv.hasActiveAssignment) "Assigned" else drv.driverStatus.displayName,
                                                backgroundColor = if (drv.hasActiveAssignment) AccentBlueSurface else SuccessContainer,
                                                textColor = if (drv.hasActiveAssignment) NavyPrimary else SuccessGreen
                                            )
                                        }
                                        Text(
                                            text = "Licence: ${drv.licenceNumber} (Code ${drv.licenceCode}) · Phone: ${drv.phoneNumber}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            FleetTagChip(
                                                label = "Licence Exp ${formatEpochDay(drv.licenceExpiryEpochDay)}",
                                                backgroundColor = when {
                                                    drv.isLicenceExpired -> ErrorContainer
                                                    drv.isLicenceExpiringSoon -> WarningContainer
                                                    else -> AccentBlueSurface
                                                },
                                                textColor = when {
                                                    drv.isLicenceExpired -> ErrorRed
                                                    drv.isLicenceExpiringSoon -> WarningAmber
                                                    else -> NavyPrimary
                                                }
                                            )
                                            drv.departmentName?.let { dName ->
                                                FleetTagChip(dName, AccentBlueSurface, NavyPrimary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAssignDialog) {
        FleetScreenAssignDialog(
            vehicles = uiState.vehicles,
            drivers = uiState.drivers,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showAssignDialog = false },
            onSubmit = { input ->
                viewModel.assignVehicle(input) { showAssignDialog = false }
            }
        )
    }

    returnTarget?.let { target ->
        val vehicleMileage = uiState.vehicles.firstOrNull { it.vehicleId == target.vehicleId }?.currentMileageKm
            ?: target.startMileageKm
        FleetScreenReturnDialog(
            assignment = target,
            currentMileageKm = vehicleMileage,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { returnTarget = null },
            onSubmit = { input ->
                viewModel.returnVehicle(input) { returnTarget = null }
            }
        )
    }

    if (showTripDialog) {
        FleetScreenLogTripDialog(
            vehicles = uiState.vehicles,
            drivers = uiState.drivers,
            maintenanceRequests = uiState.maintenanceRequests,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showTripDialog = false },
            onSubmit = { input ->
                viewModel.recordTrip(input) { showTripDialog = false }
            }
        )
    }

    if (showRegisterDriverDialog) {
        RegisterDriverDialog(
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showRegisterDriverDialog = false },
            onSubmit = { input ->
                viewModel.registerDriver(input) { showRegisterDriverDialog = false }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FleetScreenAssignDialog(
    vehicles: List<VehicleSummary>,
    drivers: List<VehicleDriverItem>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AssignVehicleInput) -> Unit
) {
    val selectableVehicles = vehicles.filter { it.operationalStatus != VehicleOperationalStatus.DECOMMISSIONED }
    var selectedVehicle by remember {
        mutableStateOf(selectableVehicles.firstOrNull { it.operationalStatus == VehicleOperationalStatus.AVAILABLE } ?: selectableVehicles.firstOrNull())
    }
    var selectedDriver by remember { mutableStateOf(drivers.firstOrNull { !it.hasActiveAssignment && !it.isLicenceExpired } ?: drivers.firstOrNull()) }
    var purpose by remember { mutableStateOf("") }
    var startMileage by remember(selectedVehicle) { mutableStateOf(selectedVehicle?.currentMileageKm?.toString().orEmpty()) }
    var expectedReturnDate by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var vExpanded by remember { mutableStateOf(false) }
    var dExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Municipal Vehicle", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ExposedDropdownMenuBox(expanded = vExpanded, onExpandedChange = { vExpanded = it }) {
                    OutlinedTextField(
                        value = selectedVehicle?.let { "${it.fleetNumber} (${it.operationalStatus.displayName})" } ?: "Select Vehicle",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vehicle") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = vExpanded, onDismissRequest = { vExpanded = false }) {
                        selectableVehicles.forEach { v ->
                            DropdownMenuItem(
                                text = { Text("${v.fleetNumber} · ${v.make} ${v.model} [${v.operationalStatus.displayName}]") },
                                onClick = {
                                    selectedVehicle = v
                                    startMileage = v.currentMileageKm.toString()
                                    vExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = dExpanded, onExpandedChange = { dExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDriver?.let {
                            "${it.fullName} (${it.licenceCode})" + if (it.hasActiveAssignment) " [Busy]" else ""
                        } ?: "Select Driver",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Driver") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = dExpanded, onDismissRequest = { dExpanded = false }) {
                        drivers.forEach { d ->
                            DropdownMenuItem(
                                text = { Text("${d.fullName} · ${d.licenceCode}" + if (d.hasActiveAssignment) " (Active)" else "") },
                                onClick = {
                                    selectedDriver = d
                                    dExpanded = false
                                }
                            )
                        }
                    }
                }
                MsmpTextField(value = purpose, onValueChange = { purpose = it }, label = "Purpose", leadingIcon = null)
                MsmpTextField(value = startMileage, onValueChange = { startMileage = it }, label = "Start Mileage (km)", leadingIcon = null, keyboardType = KeyboardType.Number)
                MsmpTextField(value = expectedReturnDate, onValueChange = { expectedReturnDate = it }, label = "Expected Return (YYYY-MM-DD)", leadingIcon = null)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting && selectedVehicle != null && selectedDriver != null,
                onClick = {
                    val v = selectedVehicle ?: return@TextButton
                    val d = selectedDriver ?: return@TextButton
                    val sKm = startMileage.trim().toLongOrNull()
                    if (sKm == null) {
                        localError = "Enter a valid numeric starting odometer."
                        return@TextButton
                    }
                    val expDay = if (expectedReturnDate.isBlank()) null else {
                        FleetPolicy.parseIsoDateEpochDay(expectedReturnDate) ?: run {
                            localError = "Enter return date as YYYY-MM-DD or leave blank."
                            return@TextButton
                        }
                    }
                    onSubmit(
                        AssignVehicleInput(
                            vehicleId = v.vehicleId,
                            driverId = d.driverId,
                            departmentId = v.departmentId,
                            purpose = purpose,
                            expectedReturnEpochDay = expDay,
                            startMileageKm = sKm
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Assigning..." else "Assign")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FleetScreenReturnDialog(
    assignment: VehicleAssignmentItem,
    currentMileageKm: Long,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ReturnVehicleInput) -> Unit
) {
    var endMileage by remember { mutableStateOf(maxOf(assignment.startMileageKm, currentMileageKm).toString()) }
    var condition by remember { mutableStateOf(VehicleConditionRating.GOOD) }
    var notes by remember { mutableStateOf("") }
    var sendToMaint by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Return ${assignment.fleetNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                Text("Start Mileage: ${assignment.startMileageKm} km", style = MaterialTheme.typography.bodySmall)
                MsmpTextField(value = endMileage, onValueChange = { endMileage = it }, label = "End Mileage (km)", leadingIcon = null, keyboardType = KeyboardType.Number)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleConditionRating.entries.forEach { c ->
                        FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c.displayName) })
                    }
                }
                MsmpTextField(value = notes, onValueChange = { notes = it }, label = "Return Notes (Optional)", leadingIcon = null)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sendToMaint, onCheckedChange = { sendToMaint = it })
                    Text("Move directly to In Maintenance", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val eKm = endMileage.trim().toLongOrNull()
                    if (eKm == null) {
                        localError = "Enter a valid numeric ending odometer."
                        return@TextButton
                    }
                    onSubmit(
                        ReturnVehicleInput(
                            assignmentId = assignment.assignmentId,
                            endMileageKm = eKm,
                            conditionRating = condition,
                            returnConditionNotes = notes,
                            sendToMaintenance = sendToMaint
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Confirm Return")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FleetScreenLogTripDialog(
    vehicles: List<VehicleSummary>,
    drivers: List<VehicleDriverItem>,
    maintenanceRequests: List<FleetMaintenanceRequestOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordTripInput) -> Unit
) {
    var selectedVehicle by remember { mutableStateOf(vehicles.firstOrNull()) }
    var selectedDriver by remember { mutableStateOf(drivers.firstOrNull()) }
    var selectedRequest by remember { mutableStateOf<FleetMaintenanceRequestOption?>(null) }
    var purpose by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf("Civic Fleet Depot") }
    var destination by remember { mutableStateOf("") }
    var startKm by remember(selectedVehicle) { mutableStateOf(selectedVehicle?.currentMileageKm?.toString().orEmpty()) }
    var endKm by remember(selectedVehicle) { mutableStateOf(selectedVehicle?.let { (it.currentMileageKm + 15L).toString() }.orEmpty()) }
    var vExpanded by remember { mutableStateOf(false) }
    var dExpanded by remember { mutableStateOf(false) }
    var rExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Fleet Trip", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ExposedDropdownMenuBox(expanded = vExpanded, onExpandedChange = { vExpanded = it }) {
                    OutlinedTextField(
                        value = selectedVehicle?.let { "${it.fleetNumber} · ${it.registrationNumber}" } ?: "Select Vehicle",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vehicle") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = vExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = vExpanded, onDismissRequest = { vExpanded = false }) {
                        vehicles.forEach { v ->
                            DropdownMenuItem(
                                text = { Text("${v.fleetNumber} · ${v.make} ${v.model}") },
                                onClick = {
                                    selectedVehicle = v
                                    startKm = v.currentMileageKm.toString()
                                    endKm = (v.currentMileageKm + 15L).toString()
                                    v.assignedDriverId?.let { adId ->
                                        drivers.firstOrNull { it.driverId == adId }?.let { selectedDriver = it }
                                    }
                                    vExpanded = false
                                }
                            )
                        }
                    }
                }
                ExposedDropdownMenuBox(expanded = dExpanded, onExpandedChange = { dExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDriver?.fullName ?: "Select Driver",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Driver") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = dExpanded, onDismissRequest = { dExpanded = false }) {
                        drivers.forEach { d ->
                            DropdownMenuItem(
                                text = { Text("${d.fullName} (${d.driverCode})") },
                                onClick = {
                                    selectedDriver = d
                                    dExpanded = false
                                }
                            )
                        }
                    }
                }
                if (maintenanceRequests.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = rExpanded, onExpandedChange = { rExpanded = it }) {
                        OutlinedTextField(
                            value = selectedRequest?.requestReference ?: "No Linked Request",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Maintenance Request (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = rExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = rExpanded, onDismissRequest = { rExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("None") },
                                onClick = {
                                    selectedRequest = null
                                    rExpanded = false
                                }
                            )
                            maintenanceRequests.forEach { req ->
                                DropdownMenuItem(
                                    text = { Text("${req.requestReference} · ${req.title}") },
                                    onClick = {
                                        selectedRequest = req
                                        if (purpose.isBlank()) purpose = req.title
                                        rExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                MsmpTextField(value = purpose, onValueChange = { purpose = it }, label = "Purpose", leadingIcon = null)
                MsmpTextField(value = origin, onValueChange = { origin = it }, label = "Origin", leadingIcon = null)
                MsmpTextField(value = destination, onValueChange = { destination = it }, label = "Destination", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = startKm, onValueChange = { startKm = it }, label = "Start km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    MsmpTextField(value = endKm, onValueChange = { endKm = it }, label = "End km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting && selectedVehicle != null,
                onClick = {
                    val v = selectedVehicle ?: return@TextButton
                    val s = startKm.trim().toLongOrNull()
                    val e = endKm.trim().toLongOrNull()
                    if (s == null || e == null) {
                        localError = "Enter valid numeric start and end odometer readings."
                        return@TextButton
                    }
                    onSubmit(
                        RecordTripInput(
                            vehicleId = v.vehicleId,
                            driverId = selectedDriver?.driverId,
                            linkedMaintenanceRequestId = selectedRequest?.requestId,
                            purpose = purpose,
                            originLocation = origin,
                            destinationLocation = destination,
                            startMileageKm = s,
                            endMileageKm = e
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Log Trip")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
