package com.municipal.msmp.presentation.screens.bookingadmin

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
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun BookingApplicationManagementScreen(
    viewModel: BookingApplicationManagementViewModel,
    onNavigateBack: () -> Unit,
    onOpenApplicationReview: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Booking Applications",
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
                MsmpTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search by reference, applicant, or facility",
                    placeholder = "e.g. FB-2026-00001 or Zanele",
                    leadingIcon = Icons.Outlined.Search
                )

                // Status Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedStatus == null,
                        onClick = { viewModel.selectStatus(null) },
                        label = { Text("All (${uiState.allBookings.size})") }
                    )
                    BookingApplicationStatus.entries
                        .filter { it != BookingApplicationStatus.DRAFT }
                        .forEach { status ->
                            val count = uiState.allBookings.count { it.applicationStatus == status }
                            FilterChip(
                                selected = uiState.selectedStatus == status,
                                onClick = { viewModel.selectStatus(status) },
                                label = { Text("${status.displayName} ($count)") }
                            )
                        }
                }

                // Facility + Upcoming Date Filter Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.upcomingOnly,
                        onClick = viewModel::toggleUpcomingOnly,
                        label = { Text("Upcoming Dates Only") }
                    )
                    FilterChip(
                        selected = uiState.selectedFacilityId == null,
                        onClick = { viewModel.selectFacility(null) },
                        label = { Text("All Facilities") }
                    )
                    uiState.facilities.forEach { facility ->
                        FilterChip(
                            selected = uiState.selectedFacilityId == facility.facilityId,
                            onClick = { viewModel.selectFacility(facility.facilityId) },
                            label = { Text(facility.name) }
                        )
                    }
                }

                uiState.errorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Error",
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
                            Text("Loading applications...")
                        }
                    }
                } else if (uiState.filteredBookings.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No Applications Found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "No citizen facility booking applications match the current filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    Text(
                        text = "${uiState.filteredBookings.size} application(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                    uiState.filteredBookings.forEach { booking ->
                        OperationalBookingSummaryCard(
                            booking = booking,
                            onClick = { onOpenApplicationReview(booking.bookingId) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
