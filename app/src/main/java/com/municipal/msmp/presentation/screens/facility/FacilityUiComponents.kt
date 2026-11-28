package com.municipal.msmp.presentation.screens.facility

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.presentation.theme.AccentBlue
import com.municipal.msmp.presentation.theme.AccentBlueSoft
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
import java.util.Locale

fun iconForFacilityCategory(iconKey: String): ImageVector = when (iconKey.uppercase(Locale.US)) {
    "HALL", "HALL_INTERIOR" -> Icons.Outlined.Apartment
    "SPORTS", "SPORTS_INTERIOR" -> Icons.Outlined.SportsSoccer
    "RECREATION", "RECREATION_INTERIOR" -> Icons.Outlined.Park
    "CENTRE", "CENTRE_INTERIOR" -> Icons.Outlined.Groups
    "EVENT", "EVENT_INTERIOR" -> Icons.Outlined.Celebration
    "MEETING", "MEETING_INTERIOR" -> Icons.Outlined.MeetingRoom
    else -> Icons.Outlined.Apartment
}

@Composable
fun FacilityAvailabilityBadge(
    status: FacilityAvailabilityStatus,
    isActive: Boolean = true,
    modifier: Modifier = Modifier
) {
    val (container, content, label) = when {
        !isActive -> Triple(SurfaceVariantGrey, TextSecondary, "Inactive")
        status == FacilityAvailabilityStatus.AVAILABLE -> Triple(SuccessContainer, SuccessGreen, status.displayName)
        status == FacilityAvailabilityStatus.LIMITED -> Triple(WarningContainer, WarningAmber, status.displayName)
        else -> Triple(ErrorContainer, ErrorRed, status.displayName)
    }
    StatusTagSurface(label = label, containerColor = container, contentColor = content, modifier = modifier)
}

@Composable
fun BookingApplicationStatusBadge(
    status: BookingApplicationStatus,
    modifier: Modifier = Modifier
) {
    val (container, content) = when (status) {
        BookingApplicationStatus.DRAFT -> SurfaceVariantGrey to TextSecondary
        BookingApplicationStatus.SUBMITTED -> AccentBlueSurface to NavyPrimary
        BookingApplicationStatus.UNDER_REVIEW -> AccentBlueSoft to NavyPrimary
        BookingApplicationStatus.INFORMATION_REQUIRED -> WarningContainer to WarningAmber
        BookingApplicationStatus.APPROVED -> SuccessContainer to SuccessGreen
        BookingApplicationStatus.REJECTED -> ErrorContainer to ErrorRed
        BookingApplicationStatus.CANCELLED,
        BookingApplicationStatus.EXPIRED -> SurfaceVariantGrey to TextMuted
    }
    StatusTagSurface(label = status.displayName, containerColor = container, contentColor = content, modifier = modifier)
}

@Composable
fun BookingPaymentStatusBadge(
    status: BookingPaymentStatus,
    modifier: Modifier = Modifier
) {
    val (container, content) = when (status) {
        BookingPaymentStatus.NOT_INVOICED -> SurfaceVariantGrey to TextSecondary
        BookingPaymentStatus.INVOICE_PENDING,
        BookingPaymentStatus.INVOICE_ISSUED_DEMO,
        BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED -> WarningContainer to WarningAmber
        BookingPaymentStatus.PAYMENT_VERIFIED_DEMO -> SuccessContainer to SuccessGreen
        BookingPaymentStatus.REFUND_PENDING_FINANCE -> AccentBlueSurface to AccentBlue
    }
    StatusTagSurface(label = status.displayName, containerColor = container, contentColor = content, modifier = modifier)
}

@Composable
fun BookingConfirmationStatusBadge(
    status: BookingConfirmationStatus,
    modifier: Modifier = Modifier
) {
    val (container, content) = when (status) {
        BookingConfirmationStatus.NOT_CONFIRMED -> SurfaceVariantGrey to TextSecondary
        BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION -> WarningContainer to WarningAmber
        BookingConfirmationStatus.CONFIRMED -> SuccessContainer to SuccessGreen
        BookingConfirmationStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    StatusTagSurface(label = status.displayName, containerColor = container, contentColor = content, modifier = modifier)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingThreeStatusRow(
    applicationStatus: BookingApplicationStatus,
    paymentStatus: BookingPaymentStatus,
    confirmationStatus: BookingConfirmationStatus,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Application",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            BookingApplicationStatusBadge(status = applicationStatus)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Payment",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            BookingPaymentStatusBadge(status = paymentStatus)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Confirmation",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            BookingConfirmationStatusBadge(status = confirmationStatus)
        }
    }
}

@Composable
fun StatusTagSurface(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun FacilityBannerArtwork(
    placeholderKey: String,
    title: String,
    caption: String,
    isDemonstrationData: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = AccentBlueSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(AccentBlueSoft, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconForFacilityCategory(placeholderKey),
                    contentDescription = title,
                    tint = NavyPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isDemonstrationData) "$title · Demo Image" else title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
