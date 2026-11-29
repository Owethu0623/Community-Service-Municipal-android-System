package com.municipal.msmp.presentation.screens.fleet

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.CompleteVehicleMaintenanceInput
import com.municipal.msmp.domain.model.DriverStatus
import com.municipal.msmp.domain.model.FleetMaintenanceRequestOption
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.RecordFuelTransactionInput
import com.municipal.msmp.domain.model.RecordTripInput
import com.municipal.msmp.domain.model.RecordVehicleMaintenanceInput
import com.municipal.msmp.domain.model.RecordVehicleServiceInput
import com.municipal.msmp.domain.model.ReturnVehicleInput
import com.municipal.msmp.domain.model.UpdateVehicleStatusInput
import com.municipal.msmp.domain.model.VehicleAssignmentItem
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleDetail
import com.municipal.msmp.domain.model.VehicleDocumentType
import com.municipal.msmp.domain.model.VehicleDriverItem
import com.municipal.msmp.domain.model.VehicleMaintenanceItem
import com.municipal.msmp.domain.model.VehicleMaintenanceStatus
import com.municipal.msmp.domain.model.VehicleMaintenanceType
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleServiceType
import com.municipal.msmp.domain.model.formatCurrencyCents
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
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleDetailScreen(
    viewModel: VehicleDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenEditVehicle: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAssignDialog by remember { mutableStateOf(false) }
    var returnTarget by remember { mutableStateOf<VehicleAssignmentItem?>(null) }
    var showTripDialog by remember { mutableStateOf(false) }
    var showServiceDialog by remember { mutableStateOf(false) }
    var showMaintenanceDialog by remember { mutableStateOf(false) }
    var completeMaintTarget by remember { mutableStateOf<VehicleMaintenanceItem?>(null) }
    var showFuelDialog by remember { mutableStateOf(false) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var pendingPickedDocUri by remember { mutableStateOf<Uri?>(null) }

    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingPickedDocUri = uri
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = uiState.detail?.summary?.fleetNumber ?: "Vehicle Detail",
                onNavigateBack = onNavigateBack,
                actions = {
                    val vId = uiState.detail?.summary?.vehicleId
                    if (vId != null && uiState.canManageVehicles) {
                        IconButton(onClick = { onOpenEditVehicle(vId) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Vehicle")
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
                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Fleet Record Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionError?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Access Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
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
                } else if (uiState.detail == null) {
                    MsmpCard {
                        Text(
                            text = "Vehicle record could not be found.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ErrorRed
                        )
                    }
                } else {
                    val detail = uiState.detail!!
                    val s = detail.summary

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.fleetNumber} · ${s.registrationNumber}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${s.make} ${s.model} (${s.modelYear}) · ${s.vehicleType.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextSecondary
                                )
                            }
                            if (s.isDemonstrationData) {
                                FleetTagChip("DEMO", AccentBlueSurface, NavyPrimary)
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            VehicleStatusBadge(s.operationalStatus)
                            VehicleConditionBadge(s.conditionRating)
                            FleetTagChip("${s.currentMileageKm} km", AccentBlueSurface, NavyPrimary)
                            FleetTagChip(s.fuelType.displayName, AccentBlueSurface, NavyPrimary)
                            if (s.isServiceOverdue) {
                                FleetTagChip("Service Overdue", ErrorContainer, ErrorRed)
                            }
                        }

                        Text("Department: ${s.departmentName} · Depot: ${s.homeDepot}", style = MaterialTheme.typography.bodySmall)
                        detail.vinNumber?.let { vin ->
                            Text("VIN / Chassis: $vin", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        s.assignedDriverName?.let { drv ->
                            Text("Current Driver: $drv", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = NavyPrimary)
                        }
                        Text(
                            text = "Licence Expiry: ${formatEpochDay(s.licenceExpiryEpochDay)} · Insurance Expiry: ${formatEpochDay(s.insuranceExpiryEpochDay)}" +
                                (s.roadworthyExpiryEpochDay?.let { " · Roadworthy: ${formatEpochDay(it)}" } ?: ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (s.isLicenceExpiringSoonOrExpired || s.isInsuranceExpiringSoonOrExpired) ErrorRed else TextSecondary
                        )
                        Text(
                            text = buildString {
                                append("Service Interval: ${detail.serviceIntervalKm} km / ${detail.serviceIntervalDays} days")
                                s.nextServiceDueDateEpochDay?.let { append(" · Next Due Date: ${formatEpochDay(it)}") }
                                s.nextServiceDueMileageKm?.let { append(" · Next Due km: $it km") }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (s.isServiceOverdue) ErrorRed else TextSecondary
                        )
                        Text(
                            text = "Total Maintenance & Service Spend: ${formatCurrencyCents(detail.totalMaintenanceAndServiceCostCents)} · Total Downtime: ${detail.totalDowntimeDays} day(s)",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )
                        detail.notes?.let { n ->
                            Text(text = n, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }

                    // Operational action bar
                    MsmpCard {
                        Text(
                            text = "Fleet Actions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.canManageAssignments) {
                            if (detail.activeAssignment != null) {
                                MsmpPrimaryButton(
                                    text = "Return Assigned Vehicle (${detail.activeAssignment.assignmentReference})",
                                    onClick = { returnTarget = detail.activeAssignment }
                                )
                            } else if (s.operationalStatus == VehicleOperationalStatus.AVAILABLE) {
                                MsmpPrimaryButton(
                                    text = "Assign Vehicle to Driver",
                                    onClick = { showAssignDialog = true }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.canLogTripsAndFuel) {
                                MsmpOutlinedButton(
                                    text = "Log Trip",
                                    onClick = { showTripDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                                MsmpOutlinedButton(
                                    text = "Log Fuel",
                                    onClick = { showFuelDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.canManageMaintenance) {
                                MsmpOutlinedButton(
                                    text = "Record Service",
                                    onClick = { showServiceDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                                MsmpOutlinedButton(
                                    text = "Log Repair",
                                    onClick = { showMaintenanceDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (uiState.canManageVehicles || uiState.canManageMaintenance) {
                                MsmpOutlinedButton(
                                    text = "Attach Document",
                                    onClick = {
                                        docPickerLauncher.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (uiState.canManageVehicles && detail.activeAssignment == null) {
                                MsmpOutlinedButton(
                                    text = "Update Status",
                                    onClick = { showStatusDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Fuel consumption card with explicit insufficient-data reporting
                    MsmpCard {
                        val fc = detail.fuelConsumptionSummary
                        Text(
                            text = "Fuel Usage & Consumption Summary",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Total Recorded Fuel", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    text = "${FleetPolicy.formatLitres(fc.totalLitres)} (${fc.transactionCount} fill(s))",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total Fuel Spend", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                Text(
                                    text = formatCurrencyCents(fc.totalCostCents),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (fc.hasSufficientData) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FleetTagChip(
                                    label = FleetPolicy.formatConsumptionRate(fc.litresPer100Km),
                                    backgroundColor = SuccessContainer,
                                    textColor = SuccessGreen
                                )
                                fc.costPerKmCents?.let { cpk ->
                                    FleetTagChip(
                                        label = "${formatCurrencyCents(cpk)} / km",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }
                                fc.coveredDistanceKm?.let { dist ->
                                    FleetTagChip(
                                        label = "$dist km tracked",
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }
                            }
                        } else {
                            FleetTagChip(
                                label = "Insufficient Data for L/100km",
                                backgroundColor = WarningContainer,
                                textColor = WarningAmber
                            )
                        }
                        Text(
                            text = fc.statusExplanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    // Assignments
                    MsmpCard {
                        Text(
                            text = "Assignments (${detail.assignments.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.assignments.isEmpty()) {
                            Text("No vehicle assignments recorded.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.assignments.forEach { asg ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${asg.assignmentReference} · ${asg.driverName}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        AssignmentStatusBadge(asg.assignmentStatus)
                                    }
                                    Text(asg.purpose, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(
                                        text = "Start: ${asg.startMileageKm} km" +
                                            (asg.endMileageKm?.let { " · End: $it km" } ?: " · Active") +
                                            " · Assigned ${formatFleetTimestamp(asg.assignedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Trips
                    MsmpCard {
                        Text(
                            text = "Trip Log (${detail.trips.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.trips.isEmpty()) {
                            Text("No trips recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.trips.forEach { trp ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${trp.tripReference} · ${trp.originLocation} -> ${trp.destinationLocation}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${trp.purpose} · Driver: ${trp.driverName}" +
                                            (trp.linkedMaintenanceRequestRef?.let { " · Request: $it" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "${trp.startMileageKm} km -> ${trp.endMileageKm ?: "-"} km (${trp.distanceKm ?: 0} km)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Scheduled Servicing
                    MsmpCard {
                        Text(
                            text = "Service History (${detail.serviceRecords.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.serviceRecords.isEmpty()) {
                            Text("No servicing records logged.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.serviceRecords.forEach { svc ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${svc.serviceType.displayName} · ${formatEpochDay(svc.serviceDateEpochDay)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${svc.providerName} · ${svc.serviceMileageKm} km · ${formatCurrencyCents(svc.costCents)} · Downtime ${svc.downtimeDays}d",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                    Text(
                                        text = "Next service due ${formatEpochDay(svc.nextServiceDateEpochDay)} or ${svc.nextServiceMileageKm} km",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Maintenance / Repairs
                    MsmpCard {
                        Text(
                            text = "Repairs & Workshop Maintenance (${detail.maintenanceRecords.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.maintenanceRecords.isEmpty()) {
                            Text("No workshop repairs recorded.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.maintenanceRecords.forEach { m ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${m.maintenanceType.displayName} · ${m.issueSummary}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        VehicleMaintenanceStatusBadge(m.maintenanceStatus)
                                    }
                                    Text(m.workPerformed, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Text(
                                        text = "${m.providerName} · ${formatCurrencyCents(m.costCents)} · Downtime ${m.downtimeDays}d · Started ${formatEpochDay(m.startedDateEpochDay)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    if (m.maintenanceStatus == VehicleMaintenanceStatus.IN_PROGRESS && uiState.canManageMaintenance) {
                                        MsmpOutlinedButton(
                                            text = "Complete Workshop Repair",
                                            onClick = { completeMaintTarget = m }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Fuel Transactions
                    MsmpCard {
                        Text(
                            text = "Fuel Log Entries (${detail.fuelTransactions.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.fuelTransactions.isEmpty()) {
                            Text("No fuel receipts recorded.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.fuelTransactions.forEach { f ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${f.receiptReference} · ${FleetPolicy.formatLitres(f.quantityLitres)} · ${formatCurrencyCents(f.costCents)}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${f.stationName} · Odometer ${f.odometerMileageKm} km · ${formatEpochDay(f.transactionDateEpochDay)}" +
                                            (f.driverName?.let { " · $it" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Vehicle Documents
                    MsmpCard {
                        Text(
                            text = "Vehicle Documents (${detail.documents.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (detail.documents.isEmpty()) {
                            Text("No documents attached to this vehicle.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.documents.forEach { doc ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${doc.title} (${doc.documentType.displayName})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${doc.fileName} · ${doc.fileSizeBytes / 1024} KB" +
                                            (doc.expiryDateEpochDay?.let { " · Expires ${formatEpochDay(it)}" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    // Status Audit History
                    MsmpCard {
                        Text(
                            text = "Status & Condition Audit Trail (${detail.statusHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        detail.statusHistory.forEach { h ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${h.newStatus.displayName} (${h.newCondition.displayName}) · ${h.mileageAtChangeKm} km",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(h.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(
                                    text = "${h.changeSource} · ${h.changedByName} · ${formatFleetTimestamp(h.changedAtEpochMillis)}",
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

    val currentDetail = uiState.detail
    if (showAssignDialog && currentDetail != null) {
        AssignVehicleDialog(
            detail = currentDetail,
            drivers = uiState.drivers,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showAssignDialog = false },
            onSubmit = { input ->
                viewModel.assignVehicle(input) { showAssignDialog = false }
            }
        )
    }
    returnTarget?.let { target ->
        ReturnVehicleDialog(
            assignment = target,
            currentMileageKm = currentDetail?.summary?.currentMileageKm ?: target.startMileageKm,
            currentCondition = currentDetail?.summary?.conditionRating ?: VehicleConditionRating.GOOD,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { returnTarget = null },
            onSubmit = { input ->
                viewModel.returnVehicle(input) { returnTarget = null }
            }
        )
    }
    if (showTripDialog && currentDetail != null) {
        LogTripDialog(
            detail = currentDetail,
            drivers = uiState.drivers,
            maintenanceRequests = uiState.maintenanceRequests,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showTripDialog = false },
            onSubmit = { input ->
                viewModel.recordTrip(input) { showTripDialog = false }
            }
        )
    }
    if (showServiceDialog && currentDetail != null) {
        RecordServiceDialog(
            detail = currentDetail,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showServiceDialog = false },
            onSubmit = { input ->
                viewModel.recordService(input) { showServiceDialog = false }
            }
        )
    }
    if (showMaintenanceDialog && currentDetail != null) {
        RecordMaintenanceDialog(
            detail = currentDetail,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showMaintenanceDialog = false },
            onSubmit = { input ->
                viewModel.recordMaintenance(input) { showMaintenanceDialog = false }
            }
        )
    }
    completeMaintTarget?.let { maint ->
        CompleteMaintenanceDialog(
            maintenance = maint,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { completeMaintTarget = null },
            onSubmit = { input ->
                viewModel.completeMaintenance(input) { completeMaintTarget = null }
            }
        )
    }
    if (showFuelDialog && currentDetail != null) {
        RecordFuelDialog(
            detail = currentDetail,
            drivers = uiState.drivers,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showFuelDialog = false },
            onSubmit = { input ->
                viewModel.recordFuelTransaction(input) { showFuelDialog = false }
            }
        )
    }
    if (showStatusDialog && currentDetail != null) {
        UpdateStatusDialog(
            detail = currentDetail,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showStatusDialog = false },
            onSubmit = { input ->
                viewModel.updateVehicleStatus(input) { showStatusDialog = false }
            }
        )
    }
    pendingPickedDocUri?.let { uri ->
        AttachVehicleDocumentDialog(
            isSubmitting = uiState.isSubmitting,
            onDismiss = { pendingPickedDocUri = null },
            onSubmit = { docType, title, expiryDay ->
                viewModel.attachDocumentFromUri(uri, docType, title, expiryDay) {
                    pendingPickedDocUri = null
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AssignVehicleDialog(
    detail: VehicleDetail,
    drivers: List<VehicleDriverItem>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AssignVehicleInput) -> Unit
) {
    val eligibleDrivers = drivers.filter { it.driverStatus == DriverStatus.ACTIVE && !it.isLicenceExpired }
    var selectedDriver by remember { mutableStateOf(eligibleDrivers.firstOrNull()) }
    var purpose by remember { mutableStateOf("") }
    var startMileage by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var expectedReturnDate by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var expanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign ${detail.summary.fleetNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                if (eligibleDrivers.isEmpty()) {
                    Text(
                        "No active drivers with valid licences available.",
                        color = ErrorRed,
                        style = MaterialTheme.typography.bodySmall
                    )
                } else {
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                        OutlinedTextField(
                            value = selectedDriver?.let {
                                "${it.fullName} (${it.licenceCode})" + if (it.hasActiveAssignment) " [Busy]" else ""
                            } ?: "Select Driver",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Driver") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                            eligibleDrivers.forEach { d ->
                                DropdownMenuItem(
                                    text = {
                                        Text("${d.fullName} · ${d.licenceCode}" + if (d.hasActiveAssignment) " (Active Assignment)" else "")
                                    },
                                    onClick = {
                                        selectedDriver = d
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                MsmpTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = "Trip / Operational Purpose",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = startMileage,
                    onValueChange = { startMileage = it },
                    label = "Starting Odometer (km)",
                    leadingIcon = null,
                    keyboardType = KeyboardType.Number
                )
                MsmpTextField(
                    value = expectedReturnDate,
                    onValueChange = { expectedReturnDate = it },
                    label = "Expected Return (Optional YYYY-MM-DD)",
                    leadingIcon = null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting && selectedDriver != null,
                onClick = {
                    val drv = selectedDriver ?: return@TextButton
                    val startKm = startMileage.trim().toLongOrNull()
                    if (startKm == null) {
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
                            vehicleId = detail.summary.vehicleId,
                            driverId = drv.driverId,
                            departmentId = detail.summary.departmentId,
                            purpose = purpose,
                            expectedReturnEpochDay = expDay,
                            startMileageKm = startKm
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Assigning..." else "Confirm Assignment")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReturnVehicleDialog(
    assignment: VehicleAssignmentItem,
    currentMileageKm: Long,
    currentCondition: VehicleConditionRating,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (ReturnVehicleInput) -> Unit
) {
    var endMileage by remember { mutableStateOf(maxOf(assignment.startMileageKm, currentMileageKm).toString()) }
    var condition by remember { mutableStateOf(currentCondition) }
    var notes by remember { mutableStateOf("") }
    var sendToMaint by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Return ${assignment.fleetNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                Text("Start odometer: ${assignment.startMileageKm} km", style = MaterialTheme.typography.bodySmall)
                MsmpTextField(
                    value = endMileage,
                    onValueChange = { endMileage = it },
                    label = "Ending Odometer (km)",
                    leadingIcon = null,
                    keyboardType = KeyboardType.Number
                )
                Text("Return Condition", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleConditionRating.entries.forEach { cond ->
                        FilterChip(
                            selected = condition == cond,
                            onClick = { condition = cond },
                            label = { Text(cond.displayName) }
                        )
                    }
                }
                MsmpTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = "Return Inspection Notes (Optional)",
                    leadingIcon = null
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = sendToMaint, onCheckedChange = { sendToMaint = it })
                    Text("Send vehicle directly to In Maintenance", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val endKm = endMileage.trim().toLongOrNull()
                    if (endKm == null) {
                        localError = "Enter a valid numeric ending odometer."
                        return@TextButton
                    }
                    onSubmit(
                        ReturnVehicleInput(
                            assignmentId = assignment.assignmentId,
                            endMileageKm = endKm,
                            conditionRating = condition,
                            returnConditionNotes = notes,
                            sendToMaintenance = sendToMaint
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Returning..." else "Record Return")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LogTripDialog(
    detail: VehicleDetail,
    drivers: List<VehicleDriverItem>,
    maintenanceRequests: List<FleetMaintenanceRequestOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordTripInput) -> Unit
) {
    var selectedDriver by remember {
        mutableStateOf(
            drivers.firstOrNull { it.driverId == detail.summary.assignedDriverId } ?: drivers.firstOrNull()
        )
    }
    var selectedRequest by remember { mutableStateOf<FleetMaintenanceRequestOption?>(null) }
    var purpose by remember { mutableStateOf("") }
    var origin by remember { mutableStateOf(detail.summary.homeDepot) }
    var destination by remember { mutableStateOf("") }
    var startMileage by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var endMileage by remember { mutableStateOf((detail.summary.currentMileageKm + 10L).toString()) }
    var driverExpanded by remember { mutableStateOf(false) }
    var reqExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Fleet Trip", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                ExposedDropdownMenuBox(expanded = driverExpanded, onExpandedChange = { driverExpanded = it }) {
                    OutlinedTextField(
                        value = selectedDriver?.fullName ?: "Select Driver",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Driver") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = driverExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = driverExpanded, onDismissRequest = { driverExpanded = false }) {
                        drivers.filter { it.driverStatus == DriverStatus.ACTIVE }.forEach { d ->
                            DropdownMenuItem(
                                text = { Text("${d.fullName} (${d.driverCode})") },
                                onClick = {
                                    selectedDriver = d
                                    driverExpanded = false
                                }
                            )
                        }
                    }
                }
                if (maintenanceRequests.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = reqExpanded, onExpandedChange = { reqExpanded = it }) {
                        OutlinedTextField(
                            value = selectedRequest?.let { "${it.requestReference} · ${it.title}" } ?: "No Linked Request",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link Maintenance Request (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = reqExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(expanded = reqExpanded, onDismissRequest = { reqExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("None") },
                                onClick = {
                                    selectedRequest = null
                                    reqExpanded = false
                                }
                            )
                            maintenanceRequests.forEach { req ->
                                DropdownMenuItem(
                                    text = { Text("${req.requestReference} · ${req.title}") },
                                    onClick = {
                                        selectedRequest = req
                                        if (purpose.isBlank()) purpose = req.title
                                        reqExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                MsmpTextField(value = purpose, onValueChange = { purpose = it }, label = "Trip Purpose", leadingIcon = null)
                MsmpTextField(value = origin, onValueChange = { origin = it }, label = "Origin", leadingIcon = null)
                MsmpTextField(value = destination, onValueChange = { destination = it }, label = "Destination", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(
                        value = startMileage,
                        onValueChange = { startMileage = it },
                        label = "Start km",
                        leadingIcon = null,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    MsmpTextField(
                        value = endMileage,
                        onValueChange = { endMileage = it },
                        label = "End km",
                        leadingIcon = null,
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val sKm = startMileage.trim().toLongOrNull()
                    val eKm = endMileage.trim().toLongOrNull()
                    if (sKm == null || eKm == null) {
                        localError = "Enter valid numeric start and end odometer readings."
                        return@TextButton
                    }
                    onSubmit(
                        RecordTripInput(
                            vehicleId = detail.summary.vehicleId,
                            driverId = selectedDriver?.driverId,
                            assignmentId = detail.activeAssignment?.assignmentId,
                            linkedMaintenanceRequestId = selectedRequest?.requestId,
                            purpose = purpose,
                            originLocation = origin,
                            destinationLocation = destination,
                            startMileageKm = sKm,
                            endMileageKm = eKm
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Trip")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordServiceDialog(
    detail: VehicleDetail,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordVehicleServiceInput) -> Unit
) {
    val today = LocalDate.now()
    var serviceType by remember { mutableStateOf(VehicleServiceType.SCHEDULED_MINOR) }
    var serviceDate by remember { mutableStateOf(today.toString()) }
    var serviceMileage by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var provider by remember { mutableStateOf("Municipal Central Workshop") }
    var costRands by remember { mutableStateOf("2500.00") }
    var downtime by remember { mutableStateOf("1") }
    var nextServiceDate by remember { mutableStateOf(today.plusDays(detail.serviceIntervalDays.toLong()).toString()) }
    var nextServiceMileage by remember { mutableStateOf((detail.summary.currentMileageKm + detail.serviceIntervalKm).toString()) }
    var notes by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Scheduled Service", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleServiceType.entries.forEach { st ->
                        FilterChip(
                            selected = serviceType == st,
                            onClick = { serviceType = st },
                            label = { Text(st.displayName) }
                        )
                    }
                }
                MsmpTextField(value = provider, onValueChange = { provider = it }, label = "Workshop / Provider", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = serviceDate, onValueChange = { serviceDate = it }, label = "Service Date", leadingIcon = null, modifier = Modifier.weight(1f))
                    MsmpTextField(value = serviceMileage, onValueChange = { serviceMileage = it }, label = "Mileage km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = costRands, onValueChange = { costRands = it }, label = "Cost (R)", leadingIcon = null, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    MsmpTextField(value = downtime, onValueChange = { downtime = it }, label = "Downtime (d)", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = nextServiceDate, onValueChange = { nextServiceDate = it }, label = "Next Due Date", leadingIcon = null, modifier = Modifier.weight(1f))
                    MsmpTextField(value = nextServiceMileage, onValueChange = { nextServiceMileage = it }, label = "Next Due km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
                MsmpTextField(value = notes, onValueChange = { notes = it }, label = "Service Notes (Optional)", leadingIcon = null)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val sDay = FleetPolicy.parseIsoDateEpochDay(serviceDate)
                    val nDay = FleetPolicy.parseIsoDateEpochDay(nextServiceDate)
                    val sKm = serviceMileage.trim().toLongOrNull()
                    val nKm = nextServiceMileage.trim().toLongOrNull()
                    val cost = costRands.trim().toDoubleOrNull()?.times(100.0)?.roundToLong()
                    val down = downtime.trim().toIntOrNull()
                    if (sDay == null || nDay == null || sKm == null || nKm == null || cost == null || down == null) {
                        localError = "Check dates (YYYY-MM-DD) and numeric mileage, cost, and downtime values."
                        return@TextButton
                    }
                    onSubmit(
                        RecordVehicleServiceInput(
                            vehicleId = detail.summary.vehicleId,
                            serviceType = serviceType,
                            serviceDateEpochDay = sDay,
                            serviceMileageKm = sKm,
                            providerName = provider,
                            costCents = cost,
                            downtimeDays = down,
                            nextServiceDateEpochDay = nDay,
                            nextServiceMileageKm = nKm,
                            notes = notes
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Service")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordMaintenanceDialog(
    detail: VehicleDetail,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordVehicleMaintenanceInput) -> Unit
) {
    var mType by remember { mutableStateOf(VehicleMaintenanceType.CORRECTIVE_REPAIR) }
    var issue by remember { mutableStateOf("") }
    var work by remember { mutableStateOf("") }
    var provider by remember { mutableStateOf("Municipal Central Workshop") }
    var costRands by remember { mutableStateOf("0.00") }
    var odometer by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var startDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var downtime by remember { mutableStateOf("1") }
    var markInMaintenance by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Workshop Repair", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleMaintenanceType.entries.take(4).forEach { t ->
                        FilterChip(selected = mType == t, onClick = { mType = t }, label = { Text(t.displayName) })
                    }
                }
                MsmpTextField(value = issue, onValueChange = { issue = it }, label = "Fault / Issue Summary", leadingIcon = null)
                MsmpTextField(value = work, onValueChange = { work = it }, label = "Initial Diagnosis / Work", leadingIcon = null)
                MsmpTextField(value = provider, onValueChange = { provider = it }, label = "Workshop / Provider", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = costRands, onValueChange = { costRands = it }, label = "Cost (R)", leadingIcon = null, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    MsmpTextField(value = downtime, onValueChange = { downtime = it }, label = "Downtime (d)", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = odometer, onValueChange = { odometer = it }, label = "Odometer km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    MsmpTextField(value = startDate, onValueChange = { startDate = it }, label = "Start Date", leadingIcon = null, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = markInMaintenance, onCheckedChange = { markInMaintenance = it })
                    Text("Set vehicle status to In Maintenance", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val sDay = FleetPolicy.parseIsoDateEpochDay(startDate)
                    val odo = odometer.trim().toLongOrNull()
                    val cost = costRands.trim().toDoubleOrNull()?.times(100.0)?.roundToLong()
                    val down = downtime.trim().toIntOrNull()
                    if (sDay == null || odo == null || cost == null || down == null) {
                        localError = "Enter valid start date (YYYY-MM-DD), odometer, cost, and downtime."
                        return@TextButton
                    }
                    onSubmit(
                        RecordVehicleMaintenanceInput(
                            vehicleId = detail.summary.vehicleId,
                            maintenanceType = mType,
                            issueSummary = issue,
                            workPerformed = work,
                            providerName = provider,
                            costCents = cost,
                            odometerMileageKm = odo,
                            startedDateEpochDay = sDay,
                            completedDateEpochDay = if (markInMaintenance) null else sDay,
                            downtimeDays = down,
                            markVehicleInMaintenance = markInMaintenance
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Log Repair")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CompleteMaintenanceDialog(
    maintenance: VehicleMaintenanceItem,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (CompleteVehicleMaintenanceInput) -> Unit
) {
    var work by remember { mutableStateOf(maintenance.workPerformed) }
    var costRands by remember { mutableStateOf(String.format("%.2f", maintenance.costCents / 100.0)) }
    var completedDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var downtime by remember { mutableStateOf(maintenance.downtimeDays.toString()) }
    var condition by remember { mutableStateOf(VehicleConditionRating.GOOD) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Complete Workshop Repair", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                MsmpTextField(value = work, onValueChange = { work = it }, label = "Completed Work Summary", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = costRands, onValueChange = { costRands = it }, label = "Final Cost (R)", leadingIcon = null, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    MsmpTextField(value = downtime, onValueChange = { downtime = it }, label = "Downtime (d)", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                }
                MsmpTextField(value = completedDate, onValueChange = { completedDate = it }, label = "Completion Date (YYYY-MM-DD)", leadingIcon = null)
                Text("Post-Repair Condition", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleConditionRating.entries.forEach { cond ->
                        FilterChip(selected = condition == cond, onClick = { condition = cond }, label = { Text(cond.displayName) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val cDay = FleetPolicy.parseIsoDateEpochDay(completedDate)
                    val cost = costRands.trim().toDoubleOrNull()?.times(100.0)?.roundToLong()
                    val down = downtime.trim().toIntOrNull()
                    if (cDay == null || cost == null || down == null) {
                        localError = "Enter valid completion date, cost, and downtime."
                        return@TextButton
                    }
                    onSubmit(
                        CompleteVehicleMaintenanceInput(
                            maintenanceId = maintenance.maintenanceId,
                            workPerformed = work,
                            finalCostCents = cost,
                            completedDateEpochDay = cDay,
                            downtimeDays = down,
                            updatedCondition = condition
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Completing..." else "Complete & Return to Available")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun RecordFuelDialog(
    detail: VehicleDetail,
    drivers: List<VehicleDriverItem>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordFuelTransactionInput) -> Unit
) {
    var receipt by remember { mutableStateOf("") }
    var station by remember { mutableStateOf("Civic Municipal Depot Pump A") }
    var litres by remember { mutableStateOf("") }
    var costRands by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var txDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var isFullTank by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Fuel Entry · ${detail.summary.fleetNumber}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                MsmpTextField(value = receipt, onValueChange = { receipt = it }, label = "Receipt / Slip Reference", leadingIcon = null)
                MsmpTextField(value = station, onValueChange = { station = it }, label = "Fuel Station / Depot Pump", leadingIcon = null)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = litres, onValueChange = { litres = it }, label = "Litres (L)", leadingIcon = null, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                    MsmpTextField(value = costRands, onValueChange = { costRands = it }, label = "Cost (R)", leadingIcon = null, keyboardType = KeyboardType.Decimal, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(value = odometer, onValueChange = { odometer = it }, label = "Odometer km", leadingIcon = null, keyboardType = KeyboardType.Number, modifier = Modifier.weight(1f))
                    MsmpTextField(value = txDate, onValueChange = { txDate = it }, label = "Date (YYYY-MM-DD)", leadingIcon = null, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFullTank, onCheckedChange = { isFullTank = it })
                    Text("Full tank fill", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val qty = litres.trim().toDoubleOrNull()
                    val cost = costRands.trim().toDoubleOrNull()?.times(100.0)?.roundToLong()
                    val odo = odometer.trim().toLongOrNull()
                    val day = FleetPolicy.parseIsoDateEpochDay(txDate)
                    if (qty == null || cost == null || odo == null || day == null) {
                        localError = "Enter valid numeric litres, cost, odometer, and date (YYYY-MM-DD)."
                        return@TextButton
                    }
                    onSubmit(
                        RecordFuelTransactionInput(
                            vehicleId = detail.summary.vehicleId,
                            driverId = detail.summary.assignedDriverId ?: drivers.firstOrNull()?.driverId,
                            receiptReference = receipt,
                            fuelType = if (detail.summary.fuelType == FuelType.NONE) FuelType.DIESEL else detail.summary.fuelType,
                            quantityLitres = qty,
                            costCents = cost,
                            odometerMileageKm = odo,
                            stationName = station,
                            transactionDateEpochDay = day,
                            isFullTank = isFullTank
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Save Fuel Entry")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateStatusDialog(
    detail: VehicleDetail,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (UpdateVehicleStatusInput) -> Unit
) {
    var status by remember { mutableStateOf(detail.summary.operationalStatus) }
    var condition by remember { mutableStateOf(detail.summary.conditionRating) }
    var mileage by remember { mutableStateOf(detail.summary.currentMileageKm.toString()) }
    var reason by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Vehicle Status", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                Text("Operational Status", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleOperationalStatus.entries
                        .filter { it != VehicleOperationalStatus.ASSIGNED }
                        .forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.displayName) })
                        }
                }
                Text("Condition", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleConditionRating.entries.forEach { c ->
                        FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c.displayName) })
                    }
                }
                MsmpTextField(value = mileage, onValueChange = { mileage = it }, label = "Current Odometer (km)", leadingIcon = null, keyboardType = KeyboardType.Number)
                MsmpTextField(value = reason, onValueChange = { reason = it }, label = "Status Change Reason", leadingIcon = null)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val km = mileage.trim().toLongOrNull()
                    if (km == null) {
                        localError = "Enter a valid numeric odometer reading."
                        return@TextButton
                    }
                    onSubmit(
                        UpdateVehicleStatusInput(
                            vehicleId = detail.summary.vehicleId,
                            newStatus = status,
                            newCondition = condition,
                            mileageAtChangeKm = km,
                            reason = reason
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Updating..." else "Save Status")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AttachVehicleDocumentDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (VehicleDocumentType, String, Long?) -> Unit
) {
    var docType by remember { mutableStateOf(VehicleDocumentType.LICENCE_DISC) }
    var title by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Attach Vehicle Document", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VehicleDocumentType.entries.take(6).forEach { dt ->
                        FilterChip(selected = docType == dt, onClick = { docType = dt }, label = { Text(dt.displayName) })
                    }
                }
                MsmpTextField(value = title, onValueChange = { title = it }, label = "Document Title", leadingIcon = null)
                MsmpTextField(value = expiry, onValueChange = { expiry = it }, label = "Expiry Date (Optional YYYY-MM-DD)", leadingIcon = null)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val expDay = if (expiry.isBlank()) null else {
                        FleetPolicy.parseIsoDateEpochDay(expiry) ?: run {
                            localError = "Enter expiry date as YYYY-MM-DD or leave blank."
                            return@TextButton
                        }
                    }
                    onSubmit(docType, title, expDay)
                }
            ) {
                Text(if (isSubmitting) "Attaching..." else "Save Document")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
