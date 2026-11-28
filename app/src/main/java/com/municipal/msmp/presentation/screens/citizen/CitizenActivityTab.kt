package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.CitizenActivityItem
import com.municipal.msmp.domain.model.CitizenActivityType
import com.municipal.msmp.domain.model.CitizenServiceShortcutId
import com.municipal.msmp.presentation.components.CitizenActivityRowCard
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CitizenActivityTab(
    uiState: CitizenDashboardUiState,
    onSelectFilter: (CitizenActivityType?) -> Unit,
    onActivityClick: (CitizenActivityItem) -> Unit,
    onNavigateToShortcut: (CitizenServiceShortcutId) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredActivity = if (uiState.selectedActivityFilter == null) {
        uiState.recentActivity
    } else {
        uiState.recentActivity.filter { it.type == uiState.selectedActivityFilter }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "My Activity",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Stored account and security records from Room SQLite, plus readiness status for upcoming municipal service modules.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = uiState.selectedActivityFilter == null,
                    onClick = { onSelectFilter(null) },
                    label = { Text("All (${uiState.recentActivity.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                CitizenActivityType.entries.forEach { type ->
                    FilterChip(
                        selected = uiState.selectedActivityFilter == type,
                        onClick = { onSelectFilter(type) },
                        label = { Text(type.displayName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            if (filteredActivity.isEmpty()) {
                val emptyMessage = when (uiState.selectedActivityFilter) {
                    CitizenActivityType.SERVICE_REQUEST ->
                        "No maintenance requests recorded yet. Submit a municipal maintenance problem to track its progress here."
                    CitizenActivityType.FACILITY_BOOKING ->
                        "No facility bookings recorded yet. Reserve a community hall or sports ground from the Facility Directory."
                    CitizenActivityType.JOB_APPLICATION ->
                        "No municipal job applications submitted yet. Browse open vacancies to apply."
                    CitizenActivityType.COMPLAINT ->
                        "No complaints or appeals filed yet. Citizen complaints and appeals will arrive in Module 9."
                    else ->
                        "No stored activity items match this filter yet."
                }
                MsmpCard {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.History,
                        title = "Empty Activity State",
                        message = emptyMessage,
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )
                    when (uiState.selectedActivityFilter) {
                        CitizenActivityType.SERVICE_REQUEST -> MsmpOutlinedButton(
                            text = "Report a Maintenance Problem",
                            onClick = { onNavigateToShortcut(CitizenServiceShortcutId.REPORT_MAINTENANCE) }
                        )
                        CitizenActivityType.FACILITY_BOOKING -> MsmpOutlinedButton(
                            text = "Browse Municipal Facilities",
                            onClick = { onNavigateToShortcut(CitizenServiceShortcutId.BOOK_FACILITY) }
                        )
                        CitizenActivityType.JOB_APPLICATION -> MsmpOutlinedButton(
                            text = "Browse Municipal Vacancies",
                            onClick = { onNavigateToShortcut(CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB) }
                        )
                        CitizenActivityType.COMPLAINT -> MsmpOutlinedButton(
                            text = "Open Complaints Placeholder",
                            onClick = { onNavigateToShortcut(CitizenServiceShortcutId.SUBMIT_COMPLAINT) }
                        )
                        else -> Unit
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    filteredActivity.forEach { item ->
                        CitizenActivityRowCard(
                            item = item,
                            onClick = { onActivityClick(item) }
                        )
                    }
                }
            }

            MsmpNoticeBanner(
                icon = Icons.Outlined.Info,
                title = "Module Integration Note",
                message = "Account registrations, profile updates, sign-ins, security events, maintenance requests, facility bookings, and job applications shown above are live records from Room tables. Additional modules will merge automatically as implemented.",
                containerColor = AccentBlueSurface,
                contentColor = NavyPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
