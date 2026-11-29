package com.municipal.msmp.presentation.screens.bookingadmin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.facility.BookingThreeStatusRow
import com.municipal.msmp.presentation.screens.operations.KpiMetric
import com.municipal.msmp.presentation.screens.operations.OperationalKpiGrid
import com.municipal.msmp.presentation.screens.operations.OperationalSectionEmptyNotice
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun BookingOfficerDashboardScreen(
    viewModel: BookingOfficerDashboardViewModel,
    onOpenApplicationManagement: () -> Unit,
    onOpenFacilityManagement: () -> Unit,
    onOpenBookingHistory: () -> Unit,
    onOpenReview: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onSignOut: () -> Unit,
    onOpenGisMap: () -> Unit = {},
    onOpenAssetRegister: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onOpenDocuments: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Booking Officer Portal",
                actions = {
                    IconButton(onClick = onOpenNotifications) {
                        Icon(Icons.Outlined.Notifications, contentDescription = "Notification Centre")
                    }
                    IconButton(onClick = onOpenDocuments) {
                        Icon(Icons.Outlined.FolderOpen, contentDescription = "Document Centre")
                    }
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Outlined.AccountCircle, contentDescription = "Profile")
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Outlined.Logout, contentDescription = "Sign Out")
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
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Welcome, ${uiState.officerName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Module 3 Facility Booking Control · Assess booking applications, manage municipal venues, place availability holds, and review schedule changes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Separation of Duties (Local Prototype)",
                    message = "Booking Officers approve applications and request demo invoices, while payment verification and final booking confirmation remain restricted to the Finance module (Batch 9).",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Dashboard Error",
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
                            Text("Loading booking metrics...")
                        }
                    }
                } else {
                    if (uiState.pendingChangeRequestsCount > 0) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Pending Change / Cancellation Requests",
                            message = "${uiState.pendingChangeRequestsCount} citizen schedule change or cancellation request(s) require officer review.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Facility Booking Overview",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        OperationalKpiGrid(
                            metrics = listOf(
                                KpiMetric("Total Applications", uiState.stats.totalApplications),
                                KpiMetric("Pending Review", uiState.stats.pendingApplications, WarningContainer, WarningAmber),
                                KpiMetric("Under Review", uiState.stats.underReviewApplications, AccentBlueSurface, NavyPrimary),
                                KpiMetric("Approved", uiState.stats.approvedApplications, SuccessContainer, SuccessGreen),
                                KpiMetric("Rejected", uiState.stats.rejectedApplications, ErrorContainer, ErrorRed),
                                KpiMetric("Upcoming Confirmed", uiState.stats.upcomingConfirmedBookings, SuccessContainer, SuccessGreen)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Booking Applications",
                            onClick = onOpenApplicationManagement,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Facilities (${uiState.activeFacilitiesCount})",
                            onClick = onOpenFacilityManagement,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    MsmpOutlinedButton(
                        text = "View Booking Audit History (${uiState.activeHoldsCount} active holds)",
                        onClick = onOpenBookingHistory
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MsmpOutlinedButton(
                            text = "GIS Map Explorer",
                            onClick = onOpenGisMap,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Asset Register",
                            onClick = onOpenAssetRegister,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Application Queue",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Icon(Icons.Outlined.EventNote, contentDescription = null, tint = NavyPrimary)
                        }
                        if (uiState.recentQueue.isEmpty()) {
                            OperationalSectionEmptyNotice(
                                message = "No active booking applications currently require review."
                            )
                        } else {
                            uiState.recentQueue.forEach { booking ->
                                OperationalBookingSummaryCard(
                                    booking = booking,
                                    onClick = { onOpenReview(booking.bookingId) }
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

@Composable
fun OperationalBookingSummaryCard(
    booking: FacilityBookingDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.bookingReference,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = booking.formattedFee,
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary
                )
            }
            Text(
                text = "${booking.facilityNameSnapshot} · ${booking.applicantName}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${booking.eventType} · ${booking.formattedSlot} · ${booking.estimatedAttendees} attendees",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            BookingThreeStatusRow(
                applicationStatus = booking.applicationStatus,
                paymentStatus = booking.paymentStatus,
                confirmationStatus = booking.confirmationStatus
            )
        }
    }
}
