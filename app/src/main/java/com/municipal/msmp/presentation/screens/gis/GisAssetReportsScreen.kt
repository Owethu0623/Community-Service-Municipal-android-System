package com.municipal.msmp.presentation.screens.gis

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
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

@Composable
fun GisAssetReportsScreen(
    viewModel: GisAssetReportsViewModel,
    onNavigateBack: () -> Unit,
    onOpenAssetDetail: (Long) -> Unit,
    onOpenMaintenanceRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "GIS & Asset Management Reports",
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
                LocalGisPrototypeNotice()

                if (!uiState.isLoading && !uiState.canViewReports) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Reports Restricted",
                        message = "GIS and asset analytical reports are restricted to authorised municipal managers, supervisors, auditors, compliance, finance, and fleet roles.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                    return@Column
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Calculating GIS and asset metrics from Room...")
                        }
                    }
                    return@Column
                }

                val report = uiState.report
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Assessment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = "Stored-Record GIS & Asset Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Text(
                        text = "Every figure below is computed directly from persisted Room records for municipal assets, facilities, and maintenance request locations.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                OperationalKpiGrid(
                    metrics = listOf(
                        KpiMetric("Total Assets", report.totalAssets, AccentBlueSurface, NavyPrimary),
                        KpiMetric("Operational", report.operationalAssets, SuccessContainer, SuccessGreen),
                        KpiMetric("Damaged / Critical", report.damagedAssetsCount, ErrorContainer, ErrorRed),
                        KpiMetric("Maint. Required", report.maintenanceRequiredAssetsCount, WarningContainer, WarningAmber),
                        KpiMetric("Open Requests", report.openMaintenanceRequestsCount, WarningContainer, WarningAmber),
                        KpiMetric("Facilities", report.totalFacilitiesCount, AccentBlueSurface, NavyPrimary),
                        KpiMetric("Coords Captured", report.coordinatesCapturedCount, SuccessContainer, SuccessGreen)
                    )
                )

                // Assets by Category
                MsmpCard {
                    Text(
                        text = "Assets by Category",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (report.assetsByCategory.isEmpty()) {
                        Text("No assets registered yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    } else {
                        report.assetsByCategory.forEachIndexed { index, row ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.categoryName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Damaged/Critical: ${row.damagedOrCriticalCount} · Needs Maint: ${row.maintenanceRequiredCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                GisTagChip(
                                    label = "${row.totalCount} assets",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                            }
                        }
                    }
                }

                // Assets by Ward
                MsmpCard {
                    Text(
                        text = "Assets by Municipal Ward",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (report.assetsByWard.isEmpty()) {
                        Text("No ward asset distribution available.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    } else {
                        report.assetsByWard.forEachIndexed { index, row ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = row.wardName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Damaged/Critical: ${row.damagedOrCriticalAssets} · Out of Service: ${row.outOfServiceAssets}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                GisTagChip(
                                    label = "${row.totalAssets} total",
                                    backgroundColor = if (row.damagedOrCriticalAssets > 0) WarningContainer else AccentBlueSurface,
                                    textColor = if (row.damagedOrCriticalAssets > 0) WarningAmber else NavyPrimary
                                )
                            }
                        }
                    }
                }

                // Damaged Assets
                MsmpCard {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ErrorRed)
                        Text(
                            text = "Damaged & Critical Assets (${report.damagedAssets.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ErrorRed
                        )
                    }
                    if (report.damagedAssets.isEmpty()) {
                        Text(
                            text = "No assets currently flagged as damaged or critical.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SuccessGreen
                        )
                    } else {
                        report.damagedAssets.forEachIndexed { index, asset ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenAssetDetail(asset.assetId) },
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${asset.assetNumber} · ${asset.name}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AssetConditionChip(condition = asset.conditionRating)
                                }
                                Text(
                                    text = "${asset.wardName}, ${asset.suburbName} · ${asset.streetAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }

                // Ward filter for Hotspots & Open Requests
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedWardFilter == null,
                        onClick = { viewModel.selectWardFilter(null) },
                        label = { Text("All Wards (Hotspots & Requests)") }
                    )
                    uiState.wards.forEach { ward ->
                        FilterChip(
                            selected = uiState.selectedWardFilter.equals(ward.wardName, ignoreCase = true),
                            onClick = { viewModel.selectWardFilter(ward.wardName) },
                            label = { Text(ward.wardName) }
                        )
                    }
                }

                // Maintenance Hotspots
                MsmpCard {
                    Text(
                        text = "Maintenance & Damage Hotspots",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.filteredHotspots.isEmpty()) {
                        Text(
                            text = "No maintenance hotspots detected for the current ward filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        uiState.filteredHotspots.forEachIndexed { index, spot ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${spot.wardName} · ${spot.suburbName}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Open requests: ${spot.openMaintenanceRequestsCount} · Damaged assets: ${spot.damagedAssetsCount}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                GisTagChip(
                                    label = "Score ${spot.totalHotspotScore}",
                                    backgroundColor = if (spot.totalHotspotScore >= 3) ErrorContainer else WarningContainer,
                                    textColor = if (spot.totalHotspotScore >= 3) ErrorRed else WarningAmber
                                )
                            }
                        }
                    }
                }

                // Open Requests by Location
                MsmpCard {
                    Text(
                        text = "Open Maintenance Requests by Location (${uiState.filteredOpenRequests.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (uiState.filteredOpenRequests.isEmpty()) {
                        Text(
                            text = "No open maintenance requests match the selected ward filter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    } else {
                        uiState.filteredOpenRequests.forEachIndexed { index, req ->
                            if (index > 0) HorizontalDivider(color = DividerLight)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenMaintenanceRequestDetail(req.requestId) },
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${req.requestReference} · ${req.title}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    GisTagChip(
                                        label = req.status.displayName,
                                        backgroundColor = SurfaceVariantGrey,
                                        textColor = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "${req.wardName} · ${req.suburbName} · ${req.streetAddress}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                val coords = GisAssetPolicy.formatCoordinates(req.latitude, req.longitude)
                                if (coords != null) {
                                    Text(
                                        text = "Coordinates: $coords",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
