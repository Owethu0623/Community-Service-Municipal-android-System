package com.municipal.msmp.presentation.screens.facility

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.BookingSlotStatus
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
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
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FacilityAvailabilityCalendarScreen(
    viewModel: FacilityAvailabilityCalendarViewModel,
    onNavigateBack: () -> Unit,
    onProceedToBooking: (facilityId: Long, dateEpochDay: Long, startMinutes: Int, endMinutes: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Availability Calendar",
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
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val availability = uiState.dayAvailability

                if (availability != null) {
                    MsmpCard {
                        Text(
                            text = availability.facility.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "${availability.facility.category.name} · Capacity ${availability.facility.capacity}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Date Selector Strip
                MsmpCard {
                    Text(
                        text = "Select Booking Date (Next 30 Days)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val dayNameFmt = DateTimeFormatter.ofPattern("EEE", Locale.US)
                        val dayNumFmt = DateTimeFormatter.ofPattern("dd MMM", Locale.US)
                        uiState.selectableDates.forEach { epochDay ->
                            val date = LocalDate.ofEpochDay(epochDay)
                            val isSelected = uiState.selectedDateEpochDay == epochDay
                            Surface(
                                modifier = Modifier
                                    .width(84.dp)
                                    .clickable { viewModel.selectDate(epochDay) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (isSelected) NavyPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) NavyPrimary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = date.format(dayNameFmt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else TextMuted
                                    )
                                    Text(
                                        text = date.format(dayNumFmt),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else NavyPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Availability Error",
                        message = uiState.errorMessage!!,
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
                            Text("Checking time slots and closures...")
                        }
                    }
                } else if (availability != null) {
                    // Operating hours & closure status for selected day
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatEpochDay(availability.dateEpochDay),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = availability.operatingHoursForDay?.let { "Hours: ${it.formattedHours}" }
                                    ?: "No operating schedule",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (availability.operatingHoursForDay?.isClosed == true) ErrorRed else NavyPrimary
                            )
                        }

                        if (!availability.facility.canAcceptNewBookings) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Block,
                                title = "Facility Not Accepting Bookings",
                                message = "Current status: ${availability.facility.availabilityStatus.displayName}.",
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        } else if (availability.activeClosuresForDay.isNotEmpty()) {
                            availability.activeClosuresForDay.forEach { closure ->
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.WarningAmber,
                                    title = "${closure.closureType.displayName}: ${closure.title}",
                                    message = closure.reason,
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                            }
                        } else if (availability.operatingHoursForDay?.isClosed == true) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Block,
                                title = "Facility Closed on Selected Day",
                                message = "This venue does not operate on ${availability.operatingHoursForDay.dayLabel}s.",
                                containerColor = SurfaceVariantGrey,
                                contentColor = TextSecondary
                            )
                        } else {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Tap Hourly Slots to Select Duration",
                                message = "Select one green slot or tap a second green slot to select a continuous multi-hour range. Confirmed bookings, pending applications, and officer holds are blocked automatically.",
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                        }
                    }

                    // Legend
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusTagSurface("Available", SuccessContainer, SuccessGreen)
                        StatusTagSurface("Confirmed Booking", ErrorContainer, ErrorRed)
                        StatusTagSurface("Pending Application", WarningContainer, WarningAmber)
                        StatusTagSurface("Temporary Hold", AccentBlueSurface, NavyPrimary)
                        StatusTagSurface("Closed / Outside Hours", SurfaceVariantGrey, TextMuted)
                    }

                    uiState.selectionNotice?.let { notice ->
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CalendarMonth,
                            title = "Selection Notice",
                            message = notice,
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    // Time Slots Grid
                    MsmpCard {
                        Text(
                            text = "Hourly Time Slots",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            availability.slots.forEach { slot ->
                                val isSelected = uiState.selectedStartMinutes != null &&
                                    uiState.selectedEndMinutes != null &&
                                    slot.startMinutes >= uiState.selectedStartMinutes!! &&
                                    slot.endMinutes <= uiState.selectedEndMinutes!!

                                val (bgColor, textColor, borderColor) = when {
                                    isSelected -> Triple(NavyPrimary, MaterialTheme.colorScheme.onPrimary, NavyPrimary)
                                    slot.status == BookingSlotStatus.AVAILABLE ->
                                        Triple(SuccessContainer, SuccessGreen, SuccessGreen)
                                    slot.status == BookingSlotStatus.CONFIRMED_BOOKING ->
                                        Triple(ErrorContainer, ErrorRed, ErrorRed)
                                    slot.status == BookingSlotStatus.PENDING_APPLICATION ->
                                        Triple(WarningContainer, WarningAmber, WarningAmber)
                                    slot.status == BookingSlotStatus.TEMP_HOLD ->
                                        Triple(AccentBlueSurface, NavyPrimary, NavyPrimary)
                                    else ->
                                        Triple(SurfaceVariantGrey, TextMuted, MaterialTheme.colorScheme.outlineVariant)
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.onSlotClicked(slot) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = bgColor,
                                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = slot.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor
                                        )
                                        Text(
                                            text = if (isSelected) "Selected" else slot.status.displayName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.selectedStartMinutes != null && uiState.selectedEndMinutes != null) {
                        MsmpCard(containerColor = AccentBlueSurface, borderColor = NavyPrimary) {
                            Text(
                                text = "Selected Slot: ${formatEpochDay(uiState.selectedDateEpochDay)} · " +
                                    "${formatTimeMinutes(uiState.selectedStartMinutes!!)} – ${formatTimeMinutes(uiState.selectedEndMinutes!!)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MsmpOutlinedButton(
                                    text = "Clear",
                                    onClick = viewModel::clearSelection,
                                    modifier = Modifier.weight(1f)
                                )
                                MsmpPrimaryButton(
                                    text = "Apply for Booking",
                                    enabled = uiState.hasValidSelection,
                                    onClick = {
                                        onProceedToBooking(
                                            availability.facility.facilityId,
                                            uiState.selectedDateEpochDay,
                                            uiState.selectedStartMinutes!!,
                                            uiState.selectedEndMinutes!!
                                        )
                                    },
                                    modifier = Modifier.weight(2f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
