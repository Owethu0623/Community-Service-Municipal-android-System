package com.municipal.msmp.presentation.screens.gis

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.core.location.DeviceLocationHelper
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetMaintenanceType
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.domain.model.InspectionType
import com.municipal.msmp.domain.model.LinkableMaintenanceRequestItem
import com.municipal.msmp.domain.model.MunicipalAssetDetail
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AssetDetailScreen(
    viewModel: AssetDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenEditAsset: (Long) -> Unit,
    onOpenMaintenanceRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showInspectionDialog by remember { mutableStateOf(false) }
    var showDamageDialog by remember { mutableStateOf(false) }
    var showMaintenanceDialog by remember { mutableStateOf(false) }

    val detail = uiState.detail

    if (showInspectionDialog && detail != null) {
        RecordInspectionDialog(
            initialCondition = detail.conditionRating,
            initialStatus = detail.operationalStatus,
            onDismiss = { showInspectionDialog = false },
            onSubmit = { type, cond, status, damaged, findings, action, lat, lon ->
                showInspectionDialog = false
                viewModel.submitInspection(
                    inspectionType = type,
                    recordedCondition = cond,
                    recordedStatus = status,
                    damageReported = damaged,
                    findingsSummary = findings,
                    recommendedAction = action,
                    latitude = lat,
                    longitude = lon
                )
            }
        )
    }

    if (showDamageDialog && detail != null) {
        ReportDamageDialog(
            onDismiss = { showDamageDialog = false },
            onSubmit = { severity, status, summary, action, lat, lon ->
                showDamageDialog = false
                viewModel.submitDamageReport(
                    severityCondition = severity,
                    newStatus = status,
                    damageSummary = summary,
                    recommendedAction = action,
                    latitude = lat,
                    longitude = lon
                )
            }
        )
    }

    if (showMaintenanceDialog && detail != null) {
        RecordMaintenanceDialog(
            linkableRequests = uiState.linkableRequests,
            onDismiss = { showMaintenanceDialog = false },
            onSubmit = { linkedReqId, mType, summary, notes, costText, cond, status ->
                showMaintenanceDialog = false
                viewModel.submitMaintenanceRecord(
                    linkedRequestId = linkedReqId,
                    maintenanceType = mType,
                    workSummary = summary,
                    workPerformedNotes = notes,
                    costRandsText = costText,
                    updatedCondition = cond,
                    updatedOperationalStatus = status
                )
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.assetNumber ?: "Asset Detail",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (detail != null && uiState.canManageAssets) {
                        IconButton(onClick = { onOpenEditAsset(detail.assetId) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Asset")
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
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Asset Record Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Rejected",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading asset detail & lifecycle history...")
                        }
                    }
                    return@Column
                }

                if (detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Asset Not Found",
                        message = "The requested municipal asset record could not be loaded from local Room storage.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                    return@Column
                }

                if (detail.isDamaged || detail.conditionRating.isDamagedOrCritical) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ReportProblem,
                        title = "Damaged / Critical Condition Alert",
                        message = detail.damageSummary ?: "This asset is flagged with condition ${detail.conditionRating.displayName} (${detail.operationalStatus.displayName}).",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                AssetHeaderCard(detail = detail)

                AssetLocationCard(detail = detail)

                if (uiState.canInspectOrReportDamage || uiState.canRecordOrLinkMaintenance || uiState.canManageAssets) {
                    MsmpCard {
                        Text(
                            text = "Asset Operations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (uiState.canInspectOrReportDamage) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MsmpPrimaryButton(
                                    text = "Record Inspection",
                                    onClick = {
                                        viewModel.clearMessages()
                                        showInspectionDialog = true
                                    },
                                    enabled = !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f)
                                )
                                MsmpOutlinedButton(
                                    text = "Report Damage",
                                    onClick = {
                                        viewModel.clearMessages()
                                        showDamageDialog = true
                                    },
                                    enabled = !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        if (uiState.canRecordOrLinkMaintenance) {
                            MsmpOutlinedButton(
                                text = "Record Maintenance / Link Existing Request",
                                onClick = {
                                    viewModel.clearMessages()
                                    showMaintenanceDialog = true
                                },
                                enabled = !uiState.isSubmitting
                            )
                        }
                        if (uiState.canManageAssets) {
                            MsmpOutlinedButton(
                                text = "Edit Asset Register Details & Location",
                                onClick = { onOpenEditAsset(detail.assetId) }
                            )
                        }
                    }
                }

                // Inspection History
                MsmpCard {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = NavyPrimary)
                        Text(
                            text = "Inspections (${detail.inspections.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                    }
                    if (detail.inspections.isEmpty()) {
                        Text(
                            text = "No inspections recorded yet for this asset.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        detail.inspections.forEachIndexed { index, ins ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = ins.inspectionType.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    AssetConditionChip(condition = ins.recordedCondition)
                                }
                                Text(
                                    text = "Inspector: ${ins.inspectorName} · ${formatGisTimestamp(ins.inspectedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = ins.findingsSummary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                ins.recommendedAction?.let { rec ->
                                    Text(
                                        text = "Recommended action: $rec",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NavyPrimary
                                    )
                                }
                                val insCoords = GisAssetPolicy.formatCoordinates(
                                    ins.latitudeAtInspection,
                                    ins.longitudeAtInspection
                                )
                                if (insCoords != null) {
                                    Text(
                                        text = "Inspection GPS: $insCoords",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen
                                    )
                                }
                            }
                        }
                    }
                }

                // Maintenance & Linked Request History
                MsmpCard {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.Build, contentDescription = null, tint = NavyPrimary)
                        Text(
                            text = "Maintenance & Linked Requests (${detail.maintenanceHistory.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                    }
                    if (detail.maintenanceHistory.isEmpty()) {
                        Text(
                            text = "No maintenance history or linked requests recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        detail.maintenanceHistory.forEachIndexed { index, maint ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = maint.workSummary,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    GisTagChip(
                                        label = maint.maintenanceType.displayName,
                                        backgroundColor = AccentBlueSurface,
                                        textColor = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "Recorded by ${maint.recordedByName} · ${formatGisTimestamp(maint.performedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = maint.workPerformedNotes,
                                    style = MaterialTheme.typography.bodySmall
                                )
                                maint.costCents?.let { cents ->
                                    Text(
                                        text = "Recorded cost: ${formatCurrencyCents(cents)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary
                                    )
                                }
                                if (maint.linkedMaintenanceRequestId != null) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onOpenMaintenanceRequestDetail(maint.linkedMaintenanceRequestId)
                                            },
                                        shape = MaterialTheme.shapes.small,
                                        color = AccentBlueSurface
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                text = "Linked Request: ${maint.linkedMaintenanceRequestRef ?: "#${maint.linkedMaintenanceRequestId}"} (${maint.linkedMaintenanceRequestStatus?.displayName ?: "Linked"})",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = NavyPrimary
                                            )
                                            maint.linkedMaintenanceRequestTitle?.let { reqTitle ->
                                                Text(
                                                    text = "$reqTitle — Tap to open maintenance request",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Condition Audit Trail
                MsmpCard {
                    Text(
                        text = "Condition & Status Audit Trail (${detail.conditionHistory.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    detail.conditionHistory.forEachIndexed { index, ch ->
                        if (index > 0) HorizontalDivider(color = DividerLight)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = buildString {
                                    if (ch.previousCondition != null) {
                                        append("${ch.previousCondition.displayName} → ")
                                    }
                                    append(ch.newCondition.displayName)
                                    append(" · ")
                                    if (ch.previousOperationalStatus != null) {
                                        append("${ch.previousOperationalStatus.displayName} → ")
                                    }
                                    append(ch.newOperationalStatus.displayName)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            Text(
                                text = "${ch.reason} (${ch.changeSource})",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "By ${ch.changedByName} · ${formatGisTimestamp(ch.changedAtEpochMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssetHeaderCard(detail: MunicipalAssetDetail) {
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = detail.assetNumber,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssetConditionChip(condition = detail.conditionRating)
                AssetOperationalStatusChip(status = detail.operationalStatus)
                if (detail.isDemonstrationData) {
                    GisTagChip(
                        label = "Demo",
                        backgroundColor = SurfaceVariantGrey,
                        textColor = TextSecondary
                    )
                }
            }
        }

        Text(
            text = detail.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = detail.description,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        HorizontalDivider(color = DividerLight)

        DetailKeyValueRow("Category", detail.category.displayName)
        DetailKeyValueRow("Responsible Dept", detail.responsibleDepartmentName)
        DetailKeyValueRow("Linked Facility", detail.linkedFacilityName ?: "Standalone / Network Asset")
        DetailKeyValueRow("Acquisition / Install", formatEpochDay(detail.acquisitionOrInstallDateEpochDay))
        detail.estimatedUsefulLifeYears?.let { years ->
            DetailKeyValueRow("Useful Life", "$years years")
        }
        detail.lastInspectionAtEpochMillis?.let { ts ->
            DetailKeyValueRow("Last Inspected", formatGisTimestamp(ts))
        }
    }
}

@Composable
private fun AssetLocationCard(detail: MunicipalAssetDetail) {
    val loc = detail.location
    val coords = GisAssetPolicy.formatCoordinates(loc.latitude, loc.longitude)
    MsmpCard {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = NavyPrimary)
            Text(
                text = "Asset Location & GIS Reference",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
        }
        DetailKeyValueRow("Municipal Ward", loc.wardName)
        DetailKeyValueRow("Suburb / Area", loc.suburbName)
        DetailKeyValueRow("Street Address", loc.streetAddress)
        loc.landmark?.let { DetailKeyValueRow("Landmark", it) }
        DetailKeyValueRow("Site Description", loc.locationDescription)
        loc.gisParcelCode?.let { DetailKeyValueRow("GIS Parcel Code", it) }
        DetailKeyValueRow(
            "GPS Coordinates",
            if (coords != null) "$coords (${loc.locationSource.displayName})" else "Not captured (manual location)"
        )
    }
}

@Composable
private fun DetailKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.6f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecordInspectionDialog(
    initialCondition: AssetConditionRating,
    initialStatus: AssetOperationalStatus,
    onDismiss: () -> Unit,
    onSubmit: (
        InspectionType,
        AssetConditionRating,
        AssetOperationalStatus,
        Boolean,
        String,
        String?,
        Double?,
        Double?
    ) -> Unit
) {
    val context = LocalContext.current
    var type by remember { mutableStateOf(InspectionType.ROUTINE) }
    var condition by remember { mutableStateOf(initialCondition) }
    var status by remember { mutableStateOf(initialStatus) }
    var damageReported by remember { mutableStateOf(initialCondition.isDamagedOrCritical) }
    var findings by remember { mutableStateOf("") }
    var recommendedAction by remember { mutableStateOf("") }
    var gpsLat by remember { mutableStateOf<Double?>(null) }
    var gpsLon by remember { mutableStateOf<Double?>(null) }
    var gpsNote by remember { mutableStateOf<String?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val loc = DeviceLocationHelper.readBestLastKnownLocation(context)
            if (loc != null) {
                gpsLat = loc.latitude
                gpsLon = loc.longitude
                gpsNote = "GPS attached: ${GisAssetPolicy.formatCoordinates(loc.latitude, loc.longitude)}"
            } else {
                gpsNote = "No cached GPS fix available; continuing without GPS."
            }
        } else {
            gpsNote = "Permission declined; continuing without GPS."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Asset Inspection") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                localError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }
                Text("Inspection Type", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InspectionType.entries.forEach { item ->
                        FilterChip(
                            selected = type == item,
                            onClick = { type = item },
                            label = { Text(item.displayName) }
                        )
                    }
                }
                Text("Observed Condition", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssetConditionRating.entries.forEach { item ->
                        FilterChip(
                            selected = condition == item,
                            onClick = {
                                condition = item
                                if (item.isDamagedOrCritical) damageReported = true
                            },
                            label = { Text(item.displayName) }
                        )
                    }
                }
                Text("Operational Status", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssetOperationalStatus.entries.forEach { item ->
                        FilterChip(
                            selected = status == item,
                            onClick = { status = item },
                            label = { Text(item.displayName) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Flag Damage Found", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = damageReported, onCheckedChange = { damageReported = it })
                }
                OutlinedTextField(
                    value = findings,
                    onValueChange = { findings = it; localError = null },
                    label = { Text("Inspection Findings *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = recommendedAction,
                    onValueChange = { recommendedAction = it },
                    label = { Text("Recommended Action (Optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(
                    onClick = {
                        if (DeviceLocationHelper.hasLocationPermission(context)) {
                            val loc = DeviceLocationHelper.readBestLastKnownLocation(context)
                            if (loc != null) {
                                gpsLat = loc.latitude
                                gpsLon = loc.longitude
                                gpsNote = "GPS attached: ${GisAssetPolicy.formatCoordinates(loc.latitude, loc.longitude)}"
                            } else {
                                gpsNote = "No cached GPS fix available; continuing without GPS."
                            }
                        } else {
                            launcher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                ) {
                    Icon(Icons.Outlined.MyLocation, contentDescription = null)
                    Text(" Attach Optional Inspection GPS")
                }
                gpsNote?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = TextSecondary) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (findings.trim().length < 5) {
                        localError = "Enter inspection findings (minimum 5 characters)."
                    } else {
                        onSubmit(type, condition, status, damageReported, findings, recommendedAction, gpsLat, gpsLon)
                    }
                }
            ) {
                Text("Save Inspection")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReportDamageDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        AssetConditionRating,
        AssetOperationalStatus,
        String,
        String?,
        Double?,
        Double?
    ) -> Unit
) {
    var severity by remember { mutableStateOf(AssetConditionRating.DAMAGED) }
    var status by remember { mutableStateOf(AssetOperationalStatus.MAINTENANCE_REQUIRED) }
    var summary by remember { mutableStateOf("") }
    var action by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report Asset Damage") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                localError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }
                Text("Damage Severity", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AssetConditionRating.POOR,
                        AssetConditionRating.CRITICAL,
                        AssetConditionRating.DAMAGED
                    ).forEach { rating ->
                        FilterChip(
                            selected = severity == rating,
                            onClick = { severity = rating },
                            label = { Text(rating.displayName) }
                        )
                    }
                }
                Text("Updated Operational Status", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        AssetOperationalStatus.MAINTENANCE_REQUIRED,
                        AssetOperationalStatus.OUT_OF_SERVICE,
                        AssetOperationalStatus.UNDER_REPAIR
                    ).forEach { opStatus ->
                        FilterChip(
                            selected = status == opStatus,
                            onClick = { status = opStatus },
                            label = { Text(opStatus.displayName) }
                        )
                    }
                }
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it; localError = null },
                    label = { Text("Damage Description *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = action,
                    onValueChange = { action = it },
                    label = { Text("Immediate Mitigation / Action (Optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (summary.trim().length < 5) {
                        localError = "Enter a damage summary (minimum 5 characters)."
                    } else {
                        onSubmit(severity, status, summary, action, null, null)
                    }
                }
            ) {
                Text("Submit Damage Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun RecordMaintenanceDialog(
    linkableRequests: List<LinkableMaintenanceRequestItem>,
    onDismiss: () -> Unit,
    onSubmit: (
        Long?,
        AssetMaintenanceType,
        String,
        String,
        String,
        AssetConditionRating?,
        AssetOperationalStatus?
    ) -> Unit
) {
    var selectedRequest by remember { mutableStateOf<LinkableMaintenanceRequestItem?>(null) }
    var requestMenuExpanded by remember { mutableStateOf(false) }
    var maintenanceType by remember { mutableStateOf(AssetMaintenanceType.CORRECTIVE) }
    var workSummary by remember { mutableStateOf("") }
    var workNotes by remember { mutableStateOf("") }
    var costRands by remember { mutableStateOf("") }
    var markRepaired by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record / Link Asset Maintenance") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                localError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = ErrorRed)
                }

                ExposedDropdownMenuBox(
                    expanded = requestMenuExpanded,
                    onExpandedChange = { requestMenuExpanded = !requestMenuExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedRequest?.let { "${it.requestReference} — ${it.title}" }
                            ?: "No linked request (direct asset log)",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Link Existing Maintenance Request") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = requestMenuExpanded)
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = requestMenuExpanded,
                        onDismissRequest = { requestMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("None (direct asset maintenance record)") },
                            onClick = {
                                selectedRequest = null
                                requestMenuExpanded = false
                            }
                        )
                        linkableRequests.forEach { req ->
                            DropdownMenuItem(
                                enabled = !req.alreadyLinkedToAsset,
                                text = {
                                    Text(
                                        if (req.alreadyLinkedToAsset) {
                                            "${req.requestReference} — Already linked"
                                        } else {
                                            "${req.requestReference} · ${req.title} (${req.wardName})"
                                        }
                                    )
                                },
                                onClick = {
                                    selectedRequest = req
                                    if (workSummary.isBlank()) {
                                        workSummary = "Linked ${req.requestReference}: ${req.title}"
                                    }
                                    requestMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Text("Maintenance Type", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssetMaintenanceType.entries.forEach { item ->
                        FilterChip(
                            selected = maintenanceType == item,
                            onClick = { maintenanceType = item },
                            label = { Text(item.displayName) }
                        )
                    }
                }

                OutlinedTextField(
                    value = workSummary,
                    onValueChange = { workSummary = it; localError = null },
                    label = { Text("Work Summary *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = workNotes,
                    onValueChange = { workNotes = it; localError = null },
                    label = { Text("Work Performed / Notes *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = costRands,
                    onValueChange = { costRands = it; localError = null },
                    label = { Text("Recorded Cost (ZAR, optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Restore status to Good / Operational", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = markRepaired, onCheckedChange = { markRepaired = it })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    when {
                        workSummary.trim().length < 3 ->
                            localError = "Enter a work summary (minimum 3 characters)."
                        workNotes.trim().length < 5 ->
                            localError = "Enter work performed notes (minimum 5 characters)."
                        else -> onSubmit(
                            selectedRequest?.requestId,
                            maintenanceType,
                            workSummary,
                            workNotes,
                            costRands,
                            if (markRepaired) AssetConditionRating.GOOD else null,
                            if (markRepaired) AssetOperationalStatus.OPERATIONAL else null
                        )
                    }
                }
            ) {
                Text("Save Record")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
