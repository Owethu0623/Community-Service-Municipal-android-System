package com.municipal.msmp.presentation.screens.facility

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.data.repository.FacilityBookingRepositoryImpl
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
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

@Composable
fun ApplyFacilityBookingScreen(
    viewModel: ApplyFacilityBookingViewModel,
    onNavigateBack: () -> Unit,
    onOpenBookingDetail: (Long) -> Unit,
    onOpenMyBookings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val documentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        viewModel.onSupportingDocumentPicked(uri)
    }

    var startMenuExpanded by remember { mutableStateOf(false) }
    var endMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.submissionSuccess != null) "Booking Application Logged" else "Apply for Facility Booking",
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
                                Text("Preparing facility booking application...")
                            }
                        }
                    }

                    uiState.submissionSuccess != null -> {
                        val success = uiState.submissionSuccess!!
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = if (success.isDraft) "Booking Draft Saved" else "Application Submitted",
                            message = if (success.isDraft) {
                                "Your booking draft (${success.bookingReference}) is saved locally. Submit it once your schedule and supporting documents are finalized."
                            } else {
                                "Your municipal facility booking application has been logged under reference ${success.bookingReference}."
                            },
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )

                        MsmpCard {
                            Text(
                                text = "Booking Reference: ${success.bookingReference}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            BookingThreeStatusRow(
                                applicationStatus = if (success.isDraft) BookingApplicationStatus.DRAFT else BookingApplicationStatus.SUBMITTED,
                                paymentStatus = BookingPaymentStatus.NOT_INVOICED,
                                confirmationStatus = BookingConfirmationStatus.NOT_CONFIRMED
                            )
                            Text(
                                text = "Payment invoicing and confirmation are handled separately after Booking Officer approval and Finance verification (Batch 9).",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        MsmpPrimaryButton(
                            text = "View Booking Details",
                            onClick = { onOpenBookingDetail(success.bookingId) }
                        )
                        MsmpOutlinedButton(
                            text = "Open My Facility Bookings",
                            onClick = onOpenMyBookings
                        )
                    }

                    uiState.facility == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Facility Unavailable",
                            message = uiState.errorMessage ?: "Selected facility could not be loaded.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val facility = uiState.facility!!
                        val estimatedFee = FacilityBookingRepositoryImpl.calculateEstimatedFeeCents(
                            facility = facility,
                            startMinutes = uiState.startTimeMinutes,
                            endMinutes = uiState.endTimeMinutes
                        )

                        MsmpCard {
                            Text(
                                text = facility.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "${facility.category.name} · ${facility.physicalAddress} · Max ${facility.capacity} attendees",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Estimated Tariff (Demo): ${formatCurrencyCents(estimatedFee)} (${facility.rateSummary})",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                        }

                        if (uiState.errorMessage != null) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Validation Notice",
                                message = uiState.errorMessage!!,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        // Applicant Details
                        MsmpCard {
                            Text(
                                text = "Applicant Contact Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            MsmpTextField(
                                value = uiState.applicantName,
                                onValueChange = viewModel::onApplicantNameChanged,
                                label = "Applicant Full Name *",
                                leadingIcon = Icons.Outlined.Person
                            )
                            MsmpTextField(
                                value = uiState.contactNumber,
                                onValueChange = viewModel::onContactNumberChanged,
                                label = "Contact Phone Number *",
                                leadingIcon = Icons.Outlined.Phone,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )
                            MsmpTextField(
                                value = uiState.emailAddress,
                                onValueChange = viewModel::onEmailChanged,
                                label = "Email Address *",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                            )
                        }

                        // Schedule Selection
                        MsmpCard {
                            Text(
                                text = "Booking Date & Time Slot",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Selected Date: ${formatEpochDay(uiState.bookingDateEpochDay)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.selectableDates.take(30).forEach { epochDay ->
                                    FilterChip(
                                        selected = uiState.bookingDateEpochDay == epochDay,
                                        onClick = { viewModel.onDateSelected(epochDay) },
                                        label = { Text(formatEpochDay(epochDay)) }
                                    )
                                }
                            }

                            uiState.dayAvailability?.let { avail ->
                                val hoursLabel = avail.operatingHoursForDay?.formattedHours ?: "Closed"
                                Text(
                                    text = "Facility Operating Hours on Day: $hoursLabel",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (avail.activeClosuresForDay.isNotEmpty()) {
                                    MsmpNoticeBanner(
                                        icon = Icons.Outlined.ErrorOutline,
                                        title = "Closure / Maintenance Active",
                                        message = avail.activeClosuresForDay.joinToString("; ") { "${it.title}: ${it.reason}" },
                                        containerColor = ErrorContainer,
                                        contentColor = ErrorRed
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { startMenuExpanded = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Start: ${formatTimeMinutes(uiState.startTimeMinutes)}")
                                    }
                                    DropdownMenu(
                                        expanded = startMenuExpanded,
                                        onDismissRequest = { startMenuExpanded = false }
                                    ) {
                                        (6..21).forEach { hr ->
                                            val mins = hr * 60
                                            DropdownMenuItem(
                                                text = { Text(formatTimeMinutes(mins)) },
                                                onClick = {
                                                    viewModel.onStartTimeSelected(mins)
                                                    startMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedButton(
                                        onClick = { endMenuExpanded = true },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("End: ${formatTimeMinutes(uiState.endTimeMinutes)}")
                                    }
                                    DropdownMenu(
                                        expanded = endMenuExpanded,
                                        onDismissRequest = { endMenuExpanded = false }
                                    ) {
                                        (7..22).forEach { hr ->
                                            val mins = hr * 60
                                            if (mins > uiState.startTimeMinutes) {
                                                DropdownMenuItem(
                                                    text = { Text(formatTimeMinutes(mins)) },
                                                    onClick = {
                                                        viewModel.onEndTimeSelected(mins)
                                                        endMenuExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Event Info
                        MsmpCard {
                            Text(
                                text = "Event Details & Arrangements",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            MsmpTextField(
                                value = uiState.eventType,
                                onValueChange = viewModel::onEventTypeChanged,
                                label = "Event Type *",
                                placeholder = "e.g. Community Meeting, Youth Tournament, Workshop",
                                leadingIcon = Icons.Outlined.Event
                            )
                            MsmpTextField(
                                value = uiState.eventDescription,
                                onValueChange = viewModel::onEventDescriptionChanged,
                                label = "Event Description / Purpose *",
                                placeholder = "Describe planned activities, setup, and public impact...",
                                singleLine = false,
                                maxLines = 4
                            )
                            MsmpTextField(
                                value = uiState.estimatedAttendeesInput,
                                onValueChange = viewModel::onEstimatedAttendeesChanged,
                                label = "Estimated Attendees (Max ${facility.capacity}) *",
                                leadingIcon = Icons.Outlined.Groups,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                            MsmpTextField(
                                value = uiState.additionalRequirements,
                                onValueChange = viewModel::onAdditionalRequirementsChanged,
                                label = "Additional Requirements (Optional)",
                                placeholder = "e.g. Tables, PA audio, stage lighting, projector setup",
                                singleLine = false,
                                maxLines = 3
                            )
                            MsmpTextField(
                                value = uiState.specialArrangements,
                                onValueChange = viewModel::onSpecialArrangementsChanged,
                                label = "Special Arrangements (Optional)",
                                placeholder = "e.g. Early caretaker access, accessibility ramps",
                                singleLine = false,
                                maxLines = 3
                            )
                        }

                        // Booking Requirements Acknowledgement
                        if (facility.requirements.isNotEmpty()) {
                            MsmpCard {
                                Text(
                                    text = "Facility Requirements & Conditions",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                facility.requirements.forEach { req ->
                                    val checked = uiState.acknowledgedRequirementIds.contains(req.requirementId)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.toggleRequirement(req.requirementId) }
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Checkbox(
                                            checked = checked,
                                            onCheckedChange = { viewModel.toggleRequirement(req.requirementId) }
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = req.title + if (req.isMandatory) " *" else " (Optional)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = req.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Supporting Documents
                        MsmpCard {
                            Text(
                                text = "Supporting Documents (${uiState.stagedDocuments.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Managed Local Storage",
                                message = "Attach PDF, JPG, PNG, WEBP, or TXT files (up to 10 MB each), such as event plans, NGO letters, or ID verification.",
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                            uiState.documentNotice?.let { notice ->
                                Text(
                                    text = notice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                            uiState.stagedDocuments.forEach { doc ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = MaterialTheme.shapes.medium,
                                    color = AccentBlueSurface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = doc.fileName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "${doc.documentType.displayName} · ${formatFileSizeReadable(doc.fileSizeBytes)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextMuted
                                            )
                                        }
                                        IconButton(onClick = { viewModel.removeStagedDocument(doc.localId) }) {
                                            Icon(Icons.Outlined.Close, contentDescription = "Remove document")
                                        }
                                    }
                                }
                            }
                            MsmpOutlinedButton(
                                text = "Attach Supporting Document",
                                onClick = {
                                    documentLauncher.launch(
                                        arrayOf("application/pdf", "image/*", "text/plain")
                                    )
                                }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MsmpOutlinedButton(
                                text = "Save Draft",
                                enabled = !uiState.isSubmitting,
                                onClick = { viewModel.saveOrSubmit(saveAsDraft = true) },
                                modifier = Modifier.weight(1f)
                            )
                            MsmpPrimaryButton(
                                text = if (uiState.isSubmitting) "Submitting..." else "Submit Application",
                                enabled = !uiState.isSubmitting && facility.canAcceptNewBookings,
                                onClick = { viewModel.saveOrSubmit(saveAsDraft = false) },
                                modifier = Modifier.weight(1.4f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
