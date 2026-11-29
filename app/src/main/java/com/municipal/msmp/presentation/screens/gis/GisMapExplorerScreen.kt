package com.municipal.msmp.presentation.screens.gis

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.WarningAmber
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
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.domain.model.MapLayerType
import com.municipal.msmp.domain.model.MapLocationItem
import com.municipal.msmp.domain.model.MapPinEntityType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GisMapExplorerScreen(
    viewModel: GisMapExplorerViewModel,
    onNavigateBack: () -> Unit,
    onOpenAssetRegister: () -> Unit,
    onOpenGisReports: () -> Unit,
    onOpenAssetDetail: (Long) -> Unit,
    onOpenFacilityDetail: (Long) -> Unit,
    onOpenMaintenanceRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var wardDropdownExpanded by remember { mutableStateOf(false) }
    var suburbDropdownExpanded by remember { mutableStateOf(false) }
    var citizenAssetHint by remember { mutableStateOf<String?>(null) }

    val captureDeviceGps: () -> Unit = {
        val loc = DeviceLocationHelper.readBestLastKnownLocation(context)
        if (loc != null) {
            viewModel.onDeviceCoordinatesCaptured(loc.latitude, loc.longitude)
        } else {
            viewModel.onDeviceLocationUnavailable(
                "GPS permission granted, but no cached device fix is available yet. Manual ward, suburb, and street filters remain active."
            )
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            captureDeviceGps()
        } else {
            viewModel.onDeviceLocationUnavailable(
                "Location permission was declined. GPS is optional — use ward, suburb, and street search filters instead."
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal GIS & Infrastructure Map",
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
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Map,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "GIS Location & Infrastructure Directory",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "Module 10 · Explore mapped municipal assets, roads, water/electricity infrastructure, waste sites, facilities, and maintenance locations stored in Room.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                // Honest Map SDK integration placeholder — never displays fake live map tiles
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Map,
                    title = uiState.sdkStatus.statusTitle,
                    message = "${uiState.sdkStatus.statusMessage}\n\n${uiState.sdkStatus.prototypeDisclosure}",
                    containerColor = WarningContainer,
                    contentColor = WarningAmber
                )

                if (uiState.canAccessAssetRegister || uiState.canViewReports) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.canAccessAssetRegister) {
                            MsmpPrimaryButton(
                                text = "Asset Register",
                                onClick = onOpenAssetRegister,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (uiState.canViewReports) {
                            MsmpOutlinedButton(
                                text = "GIS & Asset Reports",
                                onClick = onOpenGisReports,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                MsmpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.MyLocation, contentDescription = null, tint = NavyPrimary)
                            Text(
                                text = "Optional Device GPS Reference",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        if (uiState.deviceLatitude != null) {
                            TextButton(onClick = viewModel::clearDeviceCoordinates) {
                                Text("Clear")
                            }
                        }
                    }

                    Text(
                        text = "GPS permission is optional. Capture a current device coordinate reference if available, or filter sites manually by ward, suburb, street, or parcel.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    uiState.deviceLocationMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = NavyPrimary
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Use Current Device GPS (Optional)",
                        onClick = {
                            if (DeviceLocationHelper.hasLocationPermission(context)) {
                                captureDeviceGps()
                            } else {
                                permissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                }

                citizenAssetHint?.let { hint ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Inventory2,
                        title = "Public Infrastructure Summary",
                        message = hint,
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading stored municipal locations...")
                        }
                    }
                } else {
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Matching Sites", uiState.filteredLocations.size, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Total Indexed", uiState.allLocations.size),
                            KpiMetric("GPS / Coords", uiState.coordinatesCapturedCount, SuccessContainer, SuccessGreen),
                            KpiMetric(
                                "Need Attention",
                                uiState.filteredLocations.count { it.isAttentionNeeded },
                                WarningContainer,
                                WarningAmber
                            )
                        )
                    )

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Map Layer & Location Filters",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            TextButton(onClick = viewModel::clearFilters) {
                                Text("Reset")
                            }
                        }

                        MsmpTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::onSearchQueryChange,
                            label = "Search site, reference, street, landmark, or parcel",
                            placeholder = "e.g. Ward 1, Substation, Streetlight, Main Rd",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Text(
                            text = "Infrastructure & Service Layers",
                            style = MaterialTheme.typography.labelLarge,
                            color = NavyPrimary
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MapLayerType.entries
                                .filter { layer ->
                                    layer != MapLayerType.MAINTENANCE_REQUESTS || uiState.canViewMaintenancePins
                                }
                                .forEach { layer ->
                                    FilterChip(
                                        selected = uiState.selectedLayer == layer,
                                        onClick = { viewModel.selectLayer(layer) },
                                        label = { Text(layer.displayName) }
                                    )
                                }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = wardDropdownExpanded,
                                onExpandedChange = { wardDropdownExpanded = !wardDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = uiState.selectedWardName ?: "All Wards",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Ward") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = wardDropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = wardDropdownExpanded,
                                    onDismissRequest = { wardDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Wards") },
                                        onClick = {
                                            viewModel.selectWard(null)
                                            wardDropdownExpanded = false
                                        }
                                    )
                                    uiState.wards.forEach { ward ->
                                        DropdownMenuItem(
                                            text = { Text(ward.wardName) },
                                            onClick = {
                                                viewModel.selectWard(ward.wardName)
                                                wardDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = suburbDropdownExpanded,
                                onExpandedChange = { suburbDropdownExpanded = !suburbDropdownExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = uiState.selectedSuburbName ?: "All Suburbs",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Suburb") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = suburbDropdownExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = suburbDropdownExpanded,
                                    onDismissRequest = { suburbDropdownExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Suburbs") },
                                        onClick = {
                                            viewModel.selectSuburb(null)
                                            suburbDropdownExpanded = false
                                        }
                                    )
                                    uiState.availableSuburbsForSelectedWard.forEach { suburb ->
                                        DropdownMenuItem(
                                            text = { Text("${suburb.suburbName} (${suburb.wardName})") },
                                            onClick = {
                                                viewModel.selectSuburb(suburb.suburbName)
                                                suburbDropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.attentionNeededOnly,
                                onClick = viewModel::toggleAttentionOnly,
                                label = { Text("Attention / Damaged / Open Only") }
                            )
                        }
                    }

                    if (uiState.filteredLocations.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No matching municipal sites found",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Try adjusting the selected map layer, ward, suburb, or search filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.filteredLocations.forEach { pin ->
                            MapLocationPinCard(
                                item = pin,
                                onClick = {
                                    when (pin.entityType) {
                                        MapPinEntityType.ASSET -> {
                                            if (uiState.canAccessAssetRegister) {
                                                onOpenAssetDetail(pin.entityId)
                                            } else {
                                                citizenAssetHint = "${pin.title} (${pin.referenceCode}) · ${pin.wardName}, ${pin.suburbName}, ${pin.streetAddress}. Status: ${pin.statusLabel}. Full internal asset maintenance records are restricted to municipal staff."
                                            }
                                        }
                                        MapPinEntityType.FACILITY -> {
                                            onOpenFacilityDetail(pin.entityId)
                                        }
                                        MapPinEntityType.MAINTENANCE_REQUEST -> {
                                            if (uiState.canAccessAssetRegister) {
                                                onOpenMaintenanceRequestDetail(pin.entityId)
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MapLocationPinCard(
    item: MapLocationItem,
    onClick: () -> Unit
) {
    val coordsLabel = GisAssetPolicy.formatCoordinates(item.latitude, item.longitude)
    MsmpCard(
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.referenceCode,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MapPinTypeChip(entityType = item.entityType)
                if (item.isDemonstrationData) {
                    GisTagChip(
                        label = "Demo",
                        backgroundColor = SurfaceVariantGrey,
                        textColor = TextSecondary
                    )
                }
            }
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${item.categoryLabel} · Layer: ${item.mapLayer.displayName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        HorizontalDivider(color = DividerLight)

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = NavyPrimary
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${item.wardName} · ${item.suburbName}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = item.streetAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                item.landmark?.let { lm ->
                    Text(
                        text = "Landmark: $lm",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Text(
                    text = if (coordsLabel != null) {
                        "Coordinates: $coordsLabel (${item.locationSource.displayName})"
                    } else {
                        "Coordinates: Not captured (manual address only)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (coordsLabel != null) SuccessGreen else TextMuted
                )
                item.gisParcelCode?.let { parcel ->
                    Text(
                        text = "GIS Parcel: $parcel",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GisTagChip(
                label = "Status: ${item.statusLabel}",
                backgroundColor = if (item.isAttentionNeeded) WarningContainer else AccentBlueSurface,
                textColor = if (item.isAttentionNeeded) WarningAmber else NavyPrimary
            )
            item.conditionOrUrgencyLabel?.let { cond ->
                GisTagChip(
                    label = cond,
                    backgroundColor = if (item.isAttentionNeeded) ErrorContainer else SurfaceVariantGrey,
                    textColor = if (item.isAttentionNeeded) ErrorRed else TextSecondary
                )
            }
        }
    }
}
