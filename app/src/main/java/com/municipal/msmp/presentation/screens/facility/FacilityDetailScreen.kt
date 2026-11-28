package com.municipal.msmp.presentation.screens.facility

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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun FacilityDetailScreen(
    viewModel: FacilityDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenAvailabilityCalendar: (Long) -> Unit,
    onApplyForBooking: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Facility Details",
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
                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading facility information...")
                            }
                        }
                    }

                    uiState.facility == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Facility Unavailable",
                            message = uiState.errorMessage ?: "The selected facility could not be loaded.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val facility = uiState.facility!!

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${facility.category.name} · ${facility.facilityCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                                FacilityAvailabilityBadge(
                                    status = facility.availabilityStatus,
                                    isActive = facility.isActive
                                )
                            }
                            Text(
                                text = facility.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = facility.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            if (facility.isDemonstrationData) {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Info,
                                    title = "Demonstration Facility Record",
                                    message = "Venue details, gallery previews, and tariffs shown here are local demonstration data.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        }

                        if (!facility.canAcceptNewBookings) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Block,
                                title = "Bookings Currently Disabled",
                                message = "This facility is marked ${if (!facility.isActive) "Inactive" else facility.availabilityStatus.displayName} and cannot accept new booking applications.",
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        if (facility.activeClosures.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Maintenance & Closure Notices",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = WarningAmber
                                )
                                facility.activeClosures.forEach { closure ->
                                    MsmpNoticeBanner(
                                        icon = Icons.Outlined.WarningAmber,
                                        title = "${closure.closureType.displayName}: ${closure.title}",
                                        message = "${formatEpochDay(closure.startDateEpochDay)} to ${formatEpochDay(closure.endDateEpochDay)} — ${closure.reason}",
                                        containerColor = WarningContainer,
                                        contentColor = WarningAmber
                                    )
                                }
                            }
                        }

                        // Images
                        if (facility.images.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Facility Images",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                facility.images.forEach { image ->
                                    FacilityBannerArtwork(
                                        placeholderKey = image.placeholderKey,
                                        title = image.imageTitle,
                                        caption = image.imageCaption,
                                        isDemonstrationData = image.isDemonstrationData
                                    )
                                }
                            }
                        }

                        // Location & Capacity & Features
                        MsmpCard {
                            Text(
                                text = "Location, Capacity & Equipment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            DetailLine("Address", facility.physicalAddress)
                            DetailLine(
                                "Suburb & Ward",
                                listOfNotNull(facility.suburbOrArea, facility.municipalWard).joinToString(" · ")
                            )
                            DetailLine("Maximum Capacity", "${facility.capacity} attendees")
                            HorizontalDivider()
                            Text(
                                text = "Available Facilities & Equipment",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            facility.features.forEach { feature ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = SuccessGreen
                                    )
                                    Text(
                                        text = feature,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Operating Hours
                        MsmpCard {
                            Text(
                                text = "Operating Hours",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            facility.operatingHours.forEach { hours ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = hours.dayLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = hours.formattedHours,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (hours.isClosed) ErrorRed else TextSecondary
                                    )
                                }
                            }
                        }

                        // Booking Rates
                        MsmpCard {
                            Text(
                                text = "Booking Rates & Deposits (Demo)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            facility.rates.forEach { rate ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = rate.rateName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = rate.formattedAmount,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                    }
                                    rate.notes?.let {
                                        Text(
                                            text = it,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }

                        // Requirements & Restrictions
                        MsmpCard {
                            Text(
                                text = "Booking Requirements & Restrictions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (facility.requirements.isEmpty()) {
                                Text(
                                    text = "Standard municipal venue conditions apply.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                facility.requirements.forEach { req ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = req.title + if (req.isMandatory) " (Mandatory)" else " (Optional)",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = req.description + if (req.requiresDocumentUpload) " · Supporting document required." else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        MsmpPrimaryButton(
                            text = "Apply for Booking",
                            enabled = facility.canAcceptNewBookings,
                            onClick = { onApplyForBooking(facility.facilityId) }
                        )
                        MsmpOutlinedButton(
                            text = "Check Availability Calendar",
                            onClick = { onOpenAvailabilityCalendar(facility.facilityId) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}
