package com.municipal.msmp.presentation.screens.gis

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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.domain.model.MunicipalAssetSummary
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
fun AssetRegisterScreen(
    viewModel: AssetRegisterViewModel,
    onNavigateBack: () -> Unit,
    onOpenMapExplorer: () -> Unit,
    onOpenGisReports: () -> Unit,
    onOpenCreateAsset: () -> Unit,
    onOpenAssetDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var wardExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Asset Register",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = onOpenMapExplorer) {
                        Icon(Icons.Outlined.Map, contentDescription = "GIS Map Explorer")
                    }
                    if (uiState.canViewReports) {
                        IconButton(onClick = onOpenGisReports) {
                            Icon(Icons.Outlined.Assessment, contentDescription = "GIS & Asset Reports")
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
                LocalGisPrototypeNotice()

                if (!uiState.isLoading && !uiState.canAccessRegister) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Staff Asset Register Restricted",
                        message = "The internal Municipal Asset Register is restricted to authorised municipal employees. Citizens can browse public facilities and ward infrastructure in the GIS Map Explorer.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                    MsmpOutlinedButton(
                        text = "Open Public GIS Directory",
                        onClick = onOpenMapExplorer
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
                            Text("Loading municipal asset register...")
                        }
                    }
                } else {
                    val damagedCount = uiState.assets.count {
                        it.isDamaged || it.conditionRating.isDamagedOrCritical
                    }
                    val maintCount = uiState.assets.count {
                        it.operationalStatus.code == "MAINTENANCE_REQUIRED" ||
                            it.operationalStatus.code == "UNDER_REPAIR" ||
                            it.operationalStatus.code == "OUT_OF_SERVICE"
                    }

                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Registered Assets", uiState.assets.size, AccentBlueSurface, NavyPrimary),
                            KpiMetric(
                                "Operational",
                                uiState.assets.count { it.operationalStatus.code == "OPERATIONAL" },
                                SuccessContainer,
                                SuccessGreen
                            ),
                            KpiMetric("Needs Attention", maintCount, WarningContainer, WarningAmber),
                            KpiMetric("Damaged / Critical", damagedCount, ErrorContainer, ErrorRed)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.canManageAssets) {
                            MsmpPrimaryButton(
                                text = "Register Municipal Asset",
                                onClick = onOpenCreateAsset,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpOutlinedButton(
                            text = "GIS Map View",
                            onClick = onOpenMapExplorer,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (uiState.canViewReports) {
                        MsmpOutlinedButton(
                            text = "View GIS & Asset Management Reports",
                            onClick = onOpenGisReports
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Filter Assets (${uiState.filteredAssets.size} shown)",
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
                            label = "Search by asset number, name, department, or street",
                            placeholder = "e.g. AST-DEMO, Substation, Ward 4",
                            leadingIcon = Icons.Outlined.Search
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedCategoryCode == null,
                                onClick = { viewModel.selectCategory(null) },
                                label = { Text("All Categories") }
                            )
                            uiState.categories.forEach { cat ->
                                FilterChip(
                                    selected = uiState.selectedCategoryCode == cat.categoryCode,
                                    onClick = { viewModel.selectCategory(cat.categoryCode) },
                                    label = { Text(cat.displayName) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExposedDropdownMenuBox(
                                expanded = wardExpanded,
                                onExpandedChange = { wardExpanded = !wardExpanded },
                                modifier = Modifier.weight(1f)
                            ) {
                                OutlinedTextField(
                                    value = uiState.selectedWardName ?: "All Wards",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Ward Filter") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = wardExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = wardExpanded,
                                    onDismissRequest = { wardExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("All Wards") },
                                        onClick = {
                                            viewModel.selectWard(null)
                                            wardExpanded = false
                                        }
                                    )
                                    uiState.wards.forEach { ward ->
                                        DropdownMenuItem(
                                            text = { Text(ward.wardName) },
                                            onClick = {
                                                viewModel.selectWard(ward.wardName)
                                                wardExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            FilterChip(
                                selected = uiState.damagedOnly,
                                onClick = viewModel::toggleDamagedOnly,
                                label = { Text("Damaged Only") }
                            )
                        }
                    }

                    if (uiState.filteredAssets.isEmpty()) {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Inventory2, contentDescription = null, tint = NavyPrimary)
                                Column {
                                    Text(
                                        text = "No matching municipal assets",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Clear active filters or register a new municipal asset.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        uiState.filteredAssets.forEach { asset ->
                            MunicipalAssetSummaryCard(
                                asset = asset,
                                onClick = { onOpenAssetDetail(asset.assetId) }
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
private fun MunicipalAssetSummaryCard(
    asset: MunicipalAssetSummary,
    onClick: () -> Unit
) {
    val coordsLabel = GisAssetPolicy.formatCoordinates(asset.latitude, asset.longitude)
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = asset.assetNumber,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = NavyPrimary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssetConditionChip(condition = asset.conditionRating)
                AssetOperationalStatusChip(status = asset.operationalStatus)
                if (asset.isDemonstrationData) {
                    GisTagChip(
                        label = "Demo",
                        backgroundColor = SurfaceVariantGrey,
                        textColor = TextSecondary
                    )
                }
            }
        }

        Text(
            text = asset.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "${asset.category.displayName} · Dept: ${asset.responsibleDepartmentName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        HorizontalDivider(color = DividerLight)

        Text(
            text = "${asset.wardName} · ${asset.suburbName} · ${asset.streetAddress}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = if (coordsLabel != null) {
                "Coordinates: $coordsLabel (${asset.locationSource.displayName})"
            } else {
                "Coordinates: Manual site address only"
            },
            style = MaterialTheme.typography.labelSmall,
            color = if (coordsLabel != null) SuccessGreen else TextMuted
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Inspections: ${asset.inspectionCount}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = "Maintenance records: ${asset.maintenanceCount}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}
