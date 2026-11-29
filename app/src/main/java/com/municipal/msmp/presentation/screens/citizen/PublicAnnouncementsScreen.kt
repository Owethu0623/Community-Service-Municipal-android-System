package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AnnouncementCategory
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.components.PublicAnnouncementCard
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicAnnouncementsScreen(
    viewModel: CitizenDashboardViewModel,
    onNavigateBack: () -> Unit,
    onOpenPublicParticipation: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState.selectedAnnouncementForDetail?.let { announcement ->
        AlertDialog(
            onDismissRequest = viewModel::dismissAnnouncementDetail,
            title = {
                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${announcement.category.displayName} · ${announcement.publishedDateLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    Text(
                        text = announcement.fullBody,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Source: ${announcement.departmentSource} (Local Demonstration Notice)",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::dismissAnnouncementDetail) {
                    Text("Close")
                }
            }
        )
    }

    val filtered = if (uiState.selectedAnnouncementCategory == null) {
        uiState.announcements
    } else {
        uiState.announcements.filter { it.category == uiState.selectedAnnouncementCategory }
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Public Announcements",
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
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Local Municipal Announcements",
                    message = "Notices below combine Room-stored announcements and local demonstration items on this device. Join open consultations and surveys in Public Participation.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                MsmpOutlinedButton(
                    text = "Open Public Participation & Consultations",
                    onClick = onOpenPublicParticipation
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedAnnouncementCategory == null,
                        onClick = { viewModel.selectAnnouncementCategory(null) },
                        label = { Text("All (${uiState.announcements.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    AnnouncementCategory.entries.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedAnnouncementCategory == category,
                            onClick = { viewModel.selectAnnouncementCategory(category) },
                            label = { Text(category.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    filtered.forEach { announcement ->
                        PublicAnnouncementCard(
                            announcement = announcement,
                            onClick = { viewModel.onAnnouncementSelected(announcement) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
