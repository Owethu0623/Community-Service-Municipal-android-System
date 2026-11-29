package com.municipal.msmp.presentation.screens.complaints

import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ConsultationStance
import com.municipal.msmp.domain.model.ParticipationType
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicParticipationScreen(
    viewModel: PublicParticipationViewModel,
    onNavigateBack: () -> Unit,
    onOpenConsultationDetail: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showCreateConsultationDialog by rememberSaveable { mutableStateOf(false) }
    var showCreateAnnouncementDialog by rememberSaveable { mutableStateOf(false) }

    if (showCreateConsultationDialog) {
        var type by rememberSaveable { mutableStateOf(ParticipationType.CONSULTATION) }
        var title by rememberSaveable { mutableStateOf("") }
        var summary by rememberSaveable { mutableStateOf("") }
        var details by rememberSaveable { mutableStateOf("") }
        var departmentName by rememberSaveable { mutableStateOf("Governance & Administration") }
        var wardScope by rememberSaveable { mutableStateOf("All Wards") }
        var scheduleLabel by rememberSaveable { mutableStateOf("") }
        var durationDaysText by rememberSaveable { mutableStateOf("30") }

        AlertDialog(
            onDismissRequest = { showCreateConsultationDialog = false },
            title = { Text("Publish Public Consultation") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ParticipationType.entries.forEach { item ->
                            FilterChip(
                                selected = type == item,
                                onClick = { type = item },
                                label = { Text(item.displayName) }
                            )
                        }
                    }
                    MsmpTextField(value = title, onValueChange = { title = it }, label = "Title", leadingIcon = null)
                    MsmpTextField(value = summary, onValueChange = { summary = it }, label = "Summary", leadingIcon = null)
                    OutlinedTextField(
                        value = details,
                        onValueChange = { details = it },
                        label = { Text("Full Proposal / Notice Details") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    MsmpTextField(value = departmentName, onValueChange = { departmentName = it }, label = "Department", leadingIcon = null)
                    MsmpTextField(value = wardScope, onValueChange = { wardScope = it }, label = "Ward / Scope", leadingIcon = null)
                    MsmpTextField(value = scheduleLabel, onValueChange = { scheduleLabel = it }, label = "Meeting Schedule (Optional)", leadingIcon = null)
                    MsmpTextField(value = durationDaysText, onValueChange = { durationDaysText = it }, label = "Open Duration (Days)", leadingIcon = null)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.publishConsultation(
                            type = type,
                            title = title,
                            summary = summary,
                            fullDetails = details,
                            departmentName = departmentName,
                            wardOrScope = wardScope,
                            meetingScheduleLabel = scheduleLabel,
                            durationDays = durationDaysText.toLongOrNull() ?: 30L
                        )
                        showCreateConsultationDialog = false
                    }
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateConsultationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showCreateAnnouncementDialog) {
        var title by rememberSaveable { mutableStateOf("") }
        var summary by rememberSaveable { mutableStateOf("") }
        var body by rememberSaveable { mutableStateOf("") }
        var category by rememberSaveable { mutableStateOf("Governance & Public Notices") }
        var departmentName by rememberSaveable { mutableStateOf("Municipal Communications") }

        AlertDialog(
            onDismissRequest = { showCreateAnnouncementDialog = false },
            title = { Text("Publish Public Announcement") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MsmpTextField(value = title, onValueChange = { title = it }, label = "Announcement Title", leadingIcon = null)
                    MsmpTextField(value = summary, onValueChange = { summary = it }, label = "Short Summary", leadingIcon = null)
                    OutlinedTextField(
                        value = body,
                        onValueChange = { body = it },
                        label = { Text("Full Notice Body") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                    MsmpTextField(value = category, onValueChange = { category = it }, label = "Category", leadingIcon = null)
                    MsmpTextField(value = departmentName, onValueChange = { departmentName = it }, label = "Issuing Department", leadingIcon = null)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.publishAnnouncement(title, summary, body, category, departmentName)
                        showCreateAnnouncementDialog = false
                    }
                ) {
                    Text("Publish")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateAnnouncementDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Public Participation",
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
                    .widthIn(max = 860.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Resident Privacy & Local Prototype Notice",
                    message = "Consultation responses are published without exposing citizen names, emails, phone numbers, or user IDs. Preloaded municipal items are labelled as Demonstration Data and stored locally on this device.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                        title = if (uiState.isError) "Publishing Error" else "Published",
                        message = msg,
                        containerColor = if (uiState.isError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.isError) ErrorRed else SuccessGreen
                    )
                }

                if (uiState.canPublishNotices) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpPrimaryButton(
                            text = "Publish Consultation",
                            onClick = { showCreateConsultationDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                        MsmpOutlinedButton(
                            text = "Publish Announcement",
                            onClick = { showCreateAnnouncementDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ParticipationSectionTab.entries.forEach { tab ->
                        val count = if (tab == ParticipationSectionTab.CONSULTATIONS) {
                            uiState.consultations.size
                        } else {
                            uiState.announcements.size
                        }
                        FilterChip(
                            selected = uiState.selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            label = { Text("${tab.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading public participation notices...")
                        }
                    }
                } else if (uiState.selectedTab == ParticipationSectionTab.CONSULTATIONS) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedTypeFilter == null,
                            onClick = { viewModel.selectTypeFilter(null) },
                            label = { Text("All (${uiState.consultations.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                        ParticipationType.entries.forEach { type ->
                            FilterChip(
                                selected = uiState.selectedTypeFilter == type,
                                onClick = { viewModel.selectTypeFilter(type) },
                                label = { Text(type.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NavyPrimary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    val filtered = if (uiState.selectedTypeFilter == null) {
                        uiState.consultations
                    } else {
                        uiState.consultations.filter { it.participationType == uiState.selectedTypeFilter }
                    }

                    filtered.forEach { item ->
                        MsmpCard(
                            modifier = Modifier.clickable { onOpenConsultationDetail(item.consultationId) }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.consultationReference} · ${item.participationType.displayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                ConsultationStatusChip(status = item.status)
                            }
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = item.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            item.meetingScheduleLabel?.let { sched ->
                                Text(
                                    text = "Schedule: $sched",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.departmentName} · ${item.wardOrScope} · ${item.responseCount} response(s)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                                if (item.isDemonstrationData) {
                                    StatusTagChip(
                                        label = "Demonstration",
                                        backgroundColor = WarningContainer,
                                        textColor = WarningAmber
                                    )
                                }
                            }
                        }
                    }
                } else {
                    uiState.announcements.forEach { notice ->
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${notice.category} · ${notice.publishedDateLabel}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                if (notice.isDemonstrationData) {
                                    StatusTagChip(
                                        label = "Demonstration Notice",
                                        backgroundColor = WarningContainer,
                                        textColor = WarningAmber
                                    )
                                }
                            }
                            Text(
                                text = notice.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = notice.body,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Issued by ${notice.departmentName} (${notice.announcementCode})",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ConsultationDetailScreen(
    viewModel: ConsultationDetailViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Consultation & Feedback",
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
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.isError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircleOutline,
                        title = if (uiState.isError) "Submission Notice" else "Feedback Recorded",
                        message = msg,
                        containerColor = if (uiState.isError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.isError) ErrorRed else SuccessGreen
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator()
                                Text("Loading consultation details...")
                            }
                        }
                    }

                    uiState.detail == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Consultation Not Found",
                            message = "This public consultation record is no longer available.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val detail = uiState.detail!!

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${detail.consultationReference} · ${detail.participationType.displayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                ConsultationStatusChip(status = detail.status)
                            }
                            Text(
                                text = detail.title,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "${detail.departmentName} · ${detail.wardOrScope}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Window: ${formatEpochDay(detail.opensAtEpochDay)} to ${formatEpochDay(detail.closesAtEpochDay)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            detail.meetingScheduleLabel?.let { sched ->
                                Text(
                                    text = "Meeting Schedule: $sched",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (detail.isDemonstrationData) {
                                StatusTagChip(
                                    label = "Demonstration Record",
                                    backgroundColor = WarningContainer,
                                    textColor = WarningAmber
                                )
                            }
                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = detail.fullDetails,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Participation Tally (${detail.responseCount} total responses)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ConsultationStance.entries.forEach { stance ->
                                    val count = detail.stanceBreakdown[stance] ?: 0
                                    StatusTagChip(
                                        label = "${stance.displayName}: $count",
                                        backgroundColor = SurfaceVariantGrey,
                                        textColor = NavyPrimary
                                    )
                                }
                            }
                        }

                        if (detail.isAcceptingResponses) {
                            MsmpCard {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Forum, contentDescription = null, tint = NavyPrimary)
                                    Text(
                                        text = "Submit Your Public Response",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "Your public submission displays as 'Your Submission' to you and 'Verified Resident' to others—never exposing your personal identity details.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ConsultationStance.entries.forEach { stance ->
                                        FilterChip(
                                            selected = uiState.selectedStance == stance,
                                            onClick = { viewModel.selectStance(stance) },
                                            label = { Text(stance.displayName) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = NavyPrimary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            )
                                        )
                                    }
                                }
                                MsmpTextField(
                                    value = uiState.subject,
                                    onValueChange = viewModel::onSubjectChange,
                                    label = "Response Subject",
                                    placeholder = "e.g., Support with extended evening hours",
                                    leadingIcon = null
                                )
                                MsmpTextField(
                                    value = uiState.wardLabel,
                                    onValueChange = viewModel::onWardChange,
                                    label = "Ward (Optional, e.g., Ward 4)",
                                    leadingIcon = null
                                )
                                OutlinedTextField(
                                    value = uiState.responseText,
                                    onValueChange = viewModel::onResponseTextChange,
                                    label = { Text("Your Consultation Feedback or Proposal") },
                                    modifier = Modifier.fillMaxWidth(),
                                    minLines = 3
                                )
                                MsmpPrimaryButton(
                                    text = "Submit Public Feedback",
                                    isLoading = uiState.isSubmitting,
                                    onClick = viewModel::submitResponse
                                )
                            }
                        } else {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Campaign,
                                title = "Consultation Closed for New Responses",
                                message = "This ${detail.participationType.displayName.lowercase()} is no longer accepting new citizen submissions.",
                                containerColor = SurfaceVariantGrey,
                                contentColor = TextSecondary
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Public Feedback Feed (${detail.responses.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (detail.responses.isEmpty()) {
                                Text(
                                    text = "No citizen feedback recorded yet. Be the first resident to contribute.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                detail.responses.forEach { item ->
                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = if (item.isOwnResponse) AccentBlueSurface else SurfaceVariantGrey,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = item.respondentLabel + (item.wardLabel?.let { " · $it" } ?: ""),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = NavyPrimary
                                                )
                                                StatusTagChip(
                                                    label = item.stance.displayName,
                                                    backgroundColor = MaterialTheme.colorScheme.surface,
                                                    textColor = NavyPrimary
                                                )
                                            }
                                            Text(
                                                text = item.subject,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = item.responseText,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                            Text(
                                                text = formatBatch11Timestamp(item.submittedAtEpochMillis),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
