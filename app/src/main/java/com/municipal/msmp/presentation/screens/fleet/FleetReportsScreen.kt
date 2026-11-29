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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FleetReportsScreen(
    viewModel: FleetReportsViewModel,
    onNavigateBack: () -> Unit,
    onOpenVehicleDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Fleet Reports & Utilisation",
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
                LocalFleetPrototypeNotice()

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.canViewReports || uiState.report == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Fleet reports are restricted to Fleet Officers, Supervisors, Managers, Auditors, Finance, Compliance, and Administrators.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val r = uiState.report!!

                    Text(
                        text = "Fleet Availability & Assignments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    OperationalKpiGrid(
                        metrics = listOf(
                            KpiMetric("Total Fleet", r.totalVehicles, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Available", r.availableVehicles, SuccessContainer, SuccessGreen),
                            KpiMetric("Assigned", r.assignedVehicles, AccentBlueSurface, NavyPrimary),
                            KpiMetric("Maintenance", r.inMaintenanceVehicles, WarningContainer, WarningAmber),
                            KpiMetric("Overdue Service", r.overdueServiceCount, ErrorContainer, ErrorRed),
                            KpiMetric("Trips Logged", r.totalTripsCompleted, AccentBlueSurface, NavyPrimary)
                        )
                    )

                    MsmpCard {
                        Text(
                            text = "Maintenance, Servicing & Fuel Totals",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Scheduled Services Cost: ${formatCurrencyCents(r.totalServiceCostCents)} · Workshop Repairs Cost: ${formatCurrencyCents(r.totalMaintenanceRepairCostCents)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Combined Maintenance & Service Cost: ${formatCurrencyCents(r.totalServiceCostCents + r.totalMaintenanceRepairCostCents)} · Total Downtime: ${r.totalWorkshopDowntimeDays} day(s)",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Fuel Purchased: ${FleetPolicy.formatLitres(r.totalFuelLitres)} across ${r.totalFuelTransactionsCount} log(s) (${formatCurrencyCents(r.totalFuelCostCents)})",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Completed Trip Distance: ${r.totalRecordedTripDistanceKm} km · Active Assignments: ${r.totalActiveAssignments} · Returned: ${r.totalReturnedAssignments}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Vehicles with sufficient fuel data for L/100km: ${r.vehiclesWithSufficientFuelData} of ${r.totalVehicles}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }

                    Text(
                        text = "Department Fleet Utilisation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    r.departmentBreakdown.forEach { dept ->
                        MsmpCard {
                            Text(
                                text = dept.departmentName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Total: ${dept.totalVehicles} · Available: ${dept.availableVehicles} · Assigned: ${dept.assignedVehicles} · Maintenance: ${dept.maintenanceVehicles}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = "Completed Trips: ${dept.totalTripsCount} · Tracked Distance: ${dept.totalTripDistanceKm} km",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                    }

                    Text(
                        text = "Per-Vehicle Utilisation, Costs & Consumption",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    r.vehicleUtilisation.forEach { v ->
                        MsmpCard(
                            modifier = Modifier.clickable { onOpenVehicleDetail(v.vehicleId) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${v.fleetNumber} · ${v.registrationNumber}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                                VehicleStatusBadge(v.operationalStatus)
                            }
                            Text(v.vehicleDisplayName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Text(
                                text = "Odometer: ${v.currentMileageKm} km · Assignments: ${v.assignmentCount} · Trips: ${v.completedTripsCount} (${v.totalTripDistanceKm} km)",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FleetTagChip(
                                    label = "Maint/Svc: ${formatCurrencyCents(v.totalMaintenanceAndServiceCostCents)}",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                                FleetTagChip(
                                    label = "Downtime: ${v.totalDowntimeDays}d",
                                    backgroundColor = AccentBlueSurface,
                                    textColor = NavyPrimary
                                )
                                FleetTagChip(
                                    label = FleetPolicy.formatConsumptionRate(v.fuelConsumption.litresPer100Km),
                                    backgroundColor = if (v.fuelConsumption.hasSufficientData) SuccessContainer else WarningContainer,
                                    textColor = if (v.fuelConsumption.hasSufficientData) SuccessGreen else WarningAmber
                                )
                            }
                        }
                    }

                    Text(
                        text = "Expiring Licences, Insurance, Roadworthy & Overdue Servicing (${r.expiryAlerts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (r.expiryAlerts.isEmpty()) {
                        MsmpCard {
                            Text("No overdue servicing or upcoming expiry alerts.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    } else {
                        r.expiryAlerts.forEach { alert ->
                            MsmpCard(
                                modifier = if (alert.vehicleId != null) {
                                    Modifier.clickable { onOpenVehicleDetail(alert.vehicleId) }
                                } else {
                                    Modifier
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = alert.alertTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (alert.isOverdueOrExpired) ErrorRed else NavyPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FleetTagChip(
                                        label = when {
                                            alert.daysRemaining < 0L -> "${-alert.daysRemaining}d overdue"
                                            alert.daysRemaining == 0L -> "Due today"
                                            else -> "In ${alert.daysRemaining}d"
                                        },
                                        backgroundColor = if (alert.isOverdueOrExpired) ErrorContainer else WarningContainer,
                                        textColor = if (alert.isOverdueOrExpired) ErrorRed else WarningAmber
                                    )
                                }
                                Text(alert.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}
