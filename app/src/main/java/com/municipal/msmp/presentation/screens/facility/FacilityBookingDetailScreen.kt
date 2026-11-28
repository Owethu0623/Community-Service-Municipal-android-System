package com.municipal.msmp.presentation.screens.facility

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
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
import java.time.LocalDate
import java.util.Date

@Composable
fun FacilityBookingDetailScreen(
    viewModel: FacilityBookingDetailViewModel,
    onNavigateBack: () -> Unit,
    onResumeDraft: (facilityId: Long, bookingId: Long) -> Unit,
    onOpenInvoiceDetail: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val booking = uiState.booking
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    var pendingDocType by remember { mutableStateOf(BookingDocumentType.SUPPORTING_DOCUMENT) }
    val docPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        viewModel.uploadDocument(uri, pendingDocType)
    }

    var showCancelDialog by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }

    var showChangeDialog by remember { mutableStateOf(false) }
    var changeDateEpochDay by remember(booking?.bookingId) {
        mutableLongStateOf(booking?.bookingDateEpochDay ?: LocalDate.now().plusDays(1).toEpochDay())
    }
    var changeStartMinutes by remember(booking?.bookingId) {
        mutableIntStateOf(booking?.startTimeMinutes ?: (9 * 60))
    }
    var changeEndMinutes by remember(booking?.bookingId) {
        mutableIntStateOf(booking?.endTimeMinutes ?: (12 * 60))
    }
    var changeReason by remember { mutableStateOf("") }

    if (showCancelDialog && booking != null) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Request Booking Cancellation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Explain why you are requesting cancellation for ${booking.bookingReference}. If approved after payment/upload, refunds are queued for Finance review (demo).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    OutlinedTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = { Text("Cancellation Reason *") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.requestCancellation(cancelReason)
                        cancelReason = ""
                        showCancelDialog = false
                    }
                ) {
                    Text("Submit Cancellation", color = ErrorRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Keep Booking") }
            }
        )
    }

    if (showChangeDialog && booking != null) {
        var startExpanded by remember { mutableStateOf(false) }
        var endExpanded by remember { mutableStateOf(false) }
        val selectableDates = remember { (0L..45L).map { LocalDate.now().plusDays(it).toEpochDay() } }

        AlertDialog(
            onDismissRequest = { showChangeDialog = false },
            title = { Text("Request Date / Time Change") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Select a new date and slot for ${booking.bookingReference}:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectableDates.forEach { d ->
                            FilterChip(
                                selected = changeDateEpochDay == d,
                                onClick = { changeDateEpochDay = d },
                                label = { Text(formatEpochDay(d)) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { startExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Start: ${formatTimeMinutes(changeStartMinutes)}")
                            }
                            DropdownMenu(expanded = startExpanded, onDismissRequest = { startExpanded = false }) {
                                (6..21).forEach { hr ->
                                    val mins = hr * 60
                                    DropdownMenuItem(
                                        text = { Text(formatTimeMinutes(mins)) },
                                        onClick = {
                                            changeStartMinutes = mins
                                            if (changeEndMinutes <= mins) {
                                                changeEndMinutes = (mins + 60).coerceAtMost(22 * 60)
                                            }
                                            startExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedButton(
                                onClick = { endExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("End: ${formatTimeMinutes(changeEndMinutes)}")
                            }
                            DropdownMenu(expanded = endExpanded, onDismissRequest = { endExpanded = false }) {
                                (7..22).forEach { hr ->
                                    val mins = hr * 60
                                    if (mins > changeStartMinutes) {
                                        DropdownMenuItem(
                                            text = { Text(formatTimeMinutes(mins)) },
                                            onClick = {
                                                changeEndMinutes = mins
                                                endExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = changeReason,
                        onValueChange = { changeReason = it },
                        label = { Text("Reason for Schedule Change *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.requestDateTimeChange(
                            newDateEpochDay = changeDateEpochDay,
                            newStartMinutes = changeStartMinutes,
                            newEndMinutes = changeEndMinutes,
                            reason = changeReason
                        )
                        changeReason = ""
                        showChangeDialog = false
                    }
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = booking?.bookingReference ?: "Booking Details",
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
                    .widthIn(max = 880.dp)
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
                                Text("Loading booking application...")
                            }
                        }
                    }

                    booking == null || uiState.loadErrorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Booking Unavailable",
                            message = uiState.loadErrorMessage ?: "Unable to open this booking application.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        uiState.actionSuccessMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Booking Updated",
                                message = msg,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                        uiState.actionErrorMessage?.let { msg ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Action Notice",
                                message = msg,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Summary & Separated Statuses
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
                                text = booking.facilityNameSnapshot,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = booking.facilityAddressSnapshot,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = booking.formattedSlot,
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            BookingThreeStatusRow(
                                applicationStatus = booking.applicationStatus,
                                paymentStatus = booking.paymentStatus,
                                confirmationStatus = booking.confirmationStatus
                            )
                            Text(
                                text = booking.applicationStatus.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        // Officer Feedback (never exposes internalComments)
                        booking.officerFeedback?.let { feedback ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Booking Officer Feedback",
                                message = feedback,
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                        }

                        // Municipal Finance & Payment Status
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Payments, contentDescription = null, tint = NavyPrimary)
                                Text(
                                    text = "Municipal Invoice & Payment Status",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                            }
                            Text(
                                text = "Payment State: ${booking.paymentStatus.citizenLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            val linkedInv = uiState.linkedInvoice
                            if (linkedInv != null) {
                                Text(
                                    text = "Invoice ${linkedInv.invoiceNumber} · ${linkedInv.effectiveStatus().displayName} · Outstanding ${formatCurrencyCents(linkedInv.outstandingBalanceCents)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                MsmpPrimaryButton(
                                    text = "Open Invoice & Submit Payment Proof",
                                    onClick = { onOpenInvoiceDetail(linkedInv.invoiceId) }
                                )
                            } else {
                                booking.invoiceReferenceDemo?.let { ref ->
                                    Text(
                                        text = "Invoice Reference: $ref",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ReceiptLong,
                                title = "Verification Rule (Simulated Local Prototype)",
                                message = "Uploading a proof of payment or issuing an invoice does NOT verify payment or confirm your booking. Finance Officer verification is required before booking confirmation changes to Confirmed.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                            if (booking.applicationStatus == BookingApplicationStatus.APPROVED &&
                                !booking.paymentVerifiedByFinanceDemo
                            ) {
                                MsmpOutlinedButton(
                                    text = "Upload Proof of Payment (Unverified)",
                                    enabled = !uiState.isSubmittingAction,
                                    onClick = {
                                        pendingDocType = BookingDocumentType.PROOF_OF_PAYMENT_UNVERIFIED
                                        docPickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                                    }
                                )
                            }
                        }

                        // Event Details
                        MsmpCard {
                            Text(
                                text = "Event & Applicant Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            DetailRow("Applicant", "${booking.applicantName} (${booking.contactNumber})")
                            DetailRow("Email", booking.emailAddress)
                            DetailRow("Event Type", booking.eventType)
                            DetailRow("Estimated Attendees", "${booking.estimatedAttendees} people")
                            DetailRow("Purpose / Description", booking.eventDescription)
                            booking.additionalRequirements?.let { DetailRow("Additional Requirements", it) }
                            booking.specialArrangements?.let { DetailRow("Special Arrangements", it) }
                        }

                        // Documents
                        MsmpCard {
                            Text(
                                text = "Supporting Documents (${booking.documents.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (booking.documents.isEmpty()) {
                                Text(
                                    text = "No documents uploaded yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                booking.documents.forEach { doc ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = AccentBlueSurface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = doc.fileName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "${doc.documentType.displayName} · ${formatFileSizeReadable(doc.fileSizeBytes)} · ${dateFormat.format(Date(doc.uploadedAtEpochMillis))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                            if (booking.applicationStatus.allowsCitizenDocumentUpload) {
                                MsmpOutlinedButton(
                                    text = if (booking.applicationStatus == BookingApplicationStatus.INFORMATION_REQUIRED) {
                                        "Upload Requested Information"
                                    } else {
                                        "Upload Supporting Document"
                                    },
                                    enabled = !uiState.isSubmittingAction,
                                    onClick = {
                                        pendingDocType = if (booking.applicationStatus == BookingApplicationStatus.INFORMATION_REQUIRED) {
                                            BookingDocumentType.ADDITIONAL_INFO
                                        } else {
                                            BookingDocumentType.SUPPORTING_DOCUMENT
                                        }
                                        docPickerLauncher.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                                    }
                                )
                            }
                        }

                        // Change / Cancellation Requests
                        if (booking.changeRequests.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Change & Cancellation Requests",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                booking.changeRequests.forEach { req ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = MaterialTheme.shapes.medium,
                                        color = MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = "${req.requestType.displayName} · ${req.reviewDecision.displayName}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "Reason: ${req.reason}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            if (req.requestedDateEpochDay != null &&
                                                req.requestedStartTimeMinutes != null &&
                                                req.requestedEndTimeMinutes != null
                                            ) {
                                                Text(
                                                    text = "Requested Slot: ${formatEpochDay(req.requestedDateEpochDay)} " +
                                                        "${formatTimeMinutes(req.requestedStartTimeMinutes)}–${formatTimeMinutes(req.requestedEndTimeMinutes)}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = NavyPrimary
                                                )
                                            }
                                            if (req.refundStatusLabel != "NONE") {
                                                Text(
                                                    text = "Refund State: ${req.refundStatusLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = WarningAmber
                                                )
                                            }
                                            req.decisionNotes?.let {
                                                Text(
                                                    text = "Officer Decision Notes: $it",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextMuted
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Application Timeline
                        MsmpCard {
                            Text(
                                text = "Application Timeline",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            booking.statusHistory.forEach { item ->
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
                                    Text(
                                        text = item.changeReason,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        if (booking.applicationStatus == BookingApplicationStatus.DRAFT) {
                            MsmpPrimaryButton(
                                text = "Resume & Submit Draft",
                                onClick = { onResumeDraft(booking.facilityId, booking.bookingId) }
                            )
                        }

                        if (booking.applicationStatus.allowsCitizenCancellationOrChange) {
                            MsmpOutlinedButton(
                                text = "Request Date / Time Change",
                                enabled = !uiState.isSubmittingAction,
                                onClick = { showChangeDialog = true }
                            )
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                enabled = !uiState.isSubmittingAction,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.2.dp, ErrorRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed)
                            ) {
                                Text("Request Cancellation")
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
private fun DetailRow(label: String, value: String) {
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
