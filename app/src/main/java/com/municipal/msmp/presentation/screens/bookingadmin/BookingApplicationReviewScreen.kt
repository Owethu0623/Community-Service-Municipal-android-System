package com.municipal.msmp.presentation.screens.bookingadmin

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingChangeDecision
import com.municipal.msmp.domain.model.BookingReviewDecision
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.facility.BookingApplicationStatusBadge
import com.municipal.msmp.presentation.screens.facility.BookingThreeStatusRow
import com.municipal.msmp.presentation.screens.finance.FinanceMultilineField
import com.municipal.msmp.presentation.screens.maintenance.formatFileSizeReadable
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
import java.text.DateFormat
import java.util.Date

@Composable
fun BookingApplicationReviewScreen(
    viewModel: BookingApplicationReviewViewModel,
    onNavigateBack: () -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val booking = uiState.booking
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
    var changeDecisionNotes by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = booking?.bookingReference ?: "Review Application",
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
                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading booking review record...")
                            }
                        }
                    }

                    booking == null || uiState.loadErrorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Application Unavailable",
                            message = uiState.loadErrorMessage ?: "Unable to load application.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Action Saved",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Validation / Policy Notice",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Header & Separated Statuses
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = booking.bookingReference,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = booking.formattedFee,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = "${booking.facilityNameSnapshot} · ${booking.formattedSlot}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            BookingThreeStatusRow(
                                applicationStatus = booking.applicationStatus,
                                paymentStatus = booking.paymentStatus,
                                confirmationStatus = booking.confirmationStatus
                            )
                        }

                        // Applicant & Event Assessment
                        MsmpCard {
                            Text(
                                text = "Applicant & Event Assessment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            ReviewDetailRow("Applicant", "${booking.applicantName} · ${booking.contactNumber} · ${booking.emailAddress}")
                            ReviewDetailRow("Event Type", booking.eventType)
                            ReviewDetailRow("Estimated Attendees", "${booking.estimatedAttendees}")
                            ReviewDetailRow("Event Description", booking.eventDescription)
                            booking.additionalRequirements?.let { ReviewDetailRow("Additional Requirements", it) }
                            booking.specialArrangements?.let { ReviewDetailRow("Special Arrangements", it) }
                        }

                        // Availability & Closure Snapshot
                        uiState.facilityDayAvailability?.let { avail ->
                            MsmpCard {
                                Text(
                                    text = "Facility Availability Snapshot (${formatEpochDay(avail.dateEpochDay)})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Operating Hours: ${avail.operatingHoursForDay?.formattedHours ?: "Closed"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (avail.activeClosuresForDay.isNotEmpty()) {
                                    MsmpNoticeBanner(
                                        icon = Icons.Outlined.Block,
                                        title = "Closure / Maintenance Active",
                                        message = avail.activeClosuresForDay.joinToString("; ") { it.title },
                                        containerColor = ErrorContainer,
                                        contentColor = ErrorRed
                                    )
                                }
                            }
                        }

                        // Requirement Responses & Documents
                        MsmpCard {
                            Text(
                                text = "Requirements & Uploaded Documents",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (booking.requirementResponses.isEmpty()) {
                                Text("No requirement checklist responses recorded.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            } else {
                                booking.requirementResponses.forEach { resp ->
                                    Text(
                                        text = "${if (resp.isAcknowledged) "[Acknowledged]" else "[Unacknowledged]"} ${resp.requirementTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (resp.isAcknowledged) SuccessGreen else ErrorRed
                                    )
                                }
                            }
                            if (booking.documents.isNotEmpty()) {
                                booking.documents.forEach { doc ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(doc.fileName, style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                                            Text(
                                                "${doc.documentType.displayName} · ${formatFileSizeReadable(doc.fileSizeBytes)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Finance Integration Separation Guard
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, tint = WarningAmber)
                                Text(
                                    text = "Municipal Finance & Invoicing",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = "Payment status: ${booking.paymentStatus.displayName}. Booking Officers cannot mark payments as verified or manually confirm bookings—Finance Officers verify payments.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            val linkedInv = uiState.linkedInvoice
                            if (linkedInv != null) {
                                Text(
                                    text = "Finance Invoice: ${linkedInv.invoiceNumber} · ${linkedInv.effectiveStatus().displayName} · Balance ${formatCurrencyCents(linkedInv.outstandingBalanceCents)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary
                                )
                                MsmpOutlinedButton(
                                    text = "View Finance Invoice (${linkedInv.invoiceNumber})",
                                    onClick = { onOpenInvoiceDetail(linkedInv.invoiceId) }
                                )
                            } else {
                                booking.invoiceReferenceDemo?.let {
                                    Text(
                                        text = "Invoice Reference: $it",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = NavyPrimary
                                    )
                                }
                                if (booking.applicationStatus == BookingApplicationStatus.APPROVED) {
                                    MsmpOutlinedButton(
                                        text = "Generate / Request Finance Invoice",
                                        enabled = !uiState.isSubmittingAction,
                                        onClick = viewModel::requestDemoInvoice
                                    )
                                }
                            }
                        }

                        // Officer Review Decision Form
                        if (!booking.applicationStatus.isTerminal) {
                            MsmpCard {
                                Text(
                                    text = "Booking Officer Review Decision",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                FinanceMultilineField(
                                    value = uiState.citizenFeedbackInput,
                                    onValueChange = viewModel::onCitizenFeedbackChanged,
                                    label = "Feedback Visible to Citizen (Required for Reject / Info Request)",
                                    placeholder = "Provide approval notes, document request, or rejection reason...",
                                    maxLines = 4
                                )
                                FinanceMultilineField(
                                    value = uiState.internalCommentInput,
                                    onValueChange = viewModel::onInternalCommentChanged,
                                    label = "Internal Officer Comments (Hidden from Citizens)",
                                    placeholder = "Internal assessment notes for operational records...",
                                    maxLines = 3
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpOutlinedButton(
                                        text = "Under Review",
                                        enabled = !uiState.isSubmittingAction,
                                        onClick = { viewModel.submitReview(BookingReviewDecision.UNDER_REVIEW) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Request Info",
                                        enabled = !uiState.isSubmittingAction,
                                        onClick = { viewModel.submitReview(BookingReviewDecision.INFORMATION_REQUIRED) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Approve Application",
                                        enabled = !uiState.isSubmittingAction,
                                        onClick = { viewModel.submitReview(BookingReviewDecision.APPROVED) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedButton(
                                        onClick = { viewModel.submitReview(BookingReviewDecision.REJECTED) },
                                        enabled = !uiState.isSubmittingAction,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(52.dp),
                                        shape = MaterialTheme.shapes.medium,
                                        border = BorderStroke(1.2.dp, ErrorRed),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                                    ) {
                                        Text("Reject")
                                    }
                                }
                                MsmpOutlinedButton(
                                    text = "Save Internal Comment Only",
                                    enabled = !uiState.isSubmittingAction && uiState.internalCommentInput.trim().isNotEmpty(),
                                    onClick = { viewModel.submitReview(BookingReviewDecision.INTERNAL_COMMENT) }
                                )
                            }
                        }

                        // Temporary Availability Hold Controls
                        MsmpCard {
                            Text(
                                text = "Temporary Availability Holds (${booking.activeHolds.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            booking.activeHolds.forEach { hold ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    color = AccentBlueSurface
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${formatEpochDay(hold.holdDateEpochDay)} · ${formatTimeMinutes(hold.startTimeMinutes)}–${formatTimeMinutes(hold.endTimeMinutes)}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = hold.reason,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        MsmpOutlinedButton(
                                            text = "Release",
                                            onClick = { viewModel.releaseHold(hold.holdId) },
                                            modifier = Modifier.padding(start = 8.dp)
                                        )
                                    }
                                }
                            }
                            if (!booking.applicationStatus.isTerminal) {
                                MsmpTextField(
                                    value = uiState.holdReasonInput,
                                    onValueChange = viewModel::onHoldReasonChanged,
                                    label = "Temporary Hold Reason (48h hold on booking slot)",
                                    placeholder = "e.g. Pending caretaker site inspection"
                                )
                                MsmpOutlinedButton(
                                    text = "Place 48h Temporary Hold",
                                    enabled = !uiState.isSubmittingAction,
                                    onClick = viewModel::placeHoldForBookingSlot
                                )
                            }
                        }

                        // Pending Change / Cancellation Requests
                        if (booking.changeRequests.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Citizen Change & Cancellation Requests",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                MsmpTextField(
                                    value = changeDecisionNotes,
                                    onValueChange = { changeDecisionNotes = it },
                                    label = "Decision Notes (Optional)"
                                )
                                booking.changeRequests.forEach { req ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "${req.requestType.displayName} · ${req.reviewDecision.displayName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(req.reason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            if (req.refundStatusLabel != "NONE") {
                                                Text(
                                                    text = "Refund State: ${req.refundStatusLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WarningAmber
                                                )
                                            }
                                            if (req.reviewDecision == BookingChangeDecision.PENDING) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    MsmpPrimaryButton(
                                                        text = "Approve Request",
                                                        enabled = !uiState.isSubmittingAction,
                                                        onClick = {
                                                            viewModel.reviewChangeRequest(
                                                                req.cancellationId,
                                                                BookingChangeDecision.APPROVED,
                                                                changeDecisionNotes
                                                            )
                                                        },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    MsmpOutlinedButton(
                                                        text = "Reject Request",
                                                        enabled = !uiState.isSubmittingAction,
                                                        onClick = {
                                                            viewModel.reviewChangeRequest(
                                                                req.cancellationId,
                                                                BookingChangeDecision.REJECTED,
                                                                changeDecisionNotes
                                                            )
                                                        },
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Internal Reviews & Timeline
                        MsmpCard {
                            Text(
                                text = "Operational Review Log & History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            booking.reviews.forEach { rev ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    color = AccentBlueSurface
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "${rev.reviewDecision.displayName} · ${dateFormat.format(Date(rev.reviewedAtEpochMillis))}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NavyPrimary
                                        )
                                        rev.citizenFeedback?.let {
                                            Text("Citizen feedback: $it", style = MaterialTheme.typography.bodySmall)
                                        }
                                        rev.internalComments?.let {
                                            Text("Internal comment: $it", style = MaterialTheme.typography.bodySmall, color = WarningAmber)
                                        }
                                    }
                                }
                            }
                            booking.statusHistory.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    BookingApplicationStatusBadge(status = item.newStatus)
                                    Text(
                                        text = dateFormat.format(Date(item.changedAtEpochMillis)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                Text(item.changeReason, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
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
private fun ReviewDetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}
