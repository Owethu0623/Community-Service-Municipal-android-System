package com.municipal.msmp.presentation.screens.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicProjectsScreen(
    viewModel: PublicProjectsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Infrastructure Projects",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Public Infrastructure Transparency Portal",
                    message = "Displays citizen-approved public summaries, ward/suburb locations, progress percentages, planned completion dates, public milestones, and site photos. Confidential supplier contracts, vendor bids, and internal treasury ledgers are excluded.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::onSearchQueryChanged,
                    label = { Text("Search ward, suburb, department, or project title") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.filteredProjects.isEmpty()) {
                    MsmpCard {
                        Text(
                            text = "No published municipal infrastructure projects match your search.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                } else {
                    uiState.filteredProjects.forEach { project ->
                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${project.projectReference} · ${project.title}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = project.departmentName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                ProjectStatusBadge(project.status)
                            }

                            Text(
                                text = project.publicDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                ProjectTagChip(project.publicLocation, AccentBlueSurface, NavyPrimary)
                                project.wardName?.let { ProjectTagChip(it, AccentBlueSurface, NavyPrimary) }
                                project.suburbName?.let { ProjectTagChip(it, AccentBlueSurface, NavyPrimary) }
                                if (project.isDelayed) {
                                    ProjectTagChip("Schedule Delayed", ErrorContainer, ErrorRed)
                                }
                                if (project.isDemonstrationData) {
                                    ProjectTagChip("Demo Record", SuccessContainer, SuccessGreen)
                                }
                            }

                            LinearProgressIndicator(
                                progress = { (project.progressPercentage / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (project.isDelayed) ErrorRed else NavyPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Public Progress: ${project.progressPercentage}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = project.actualCompletionEpochDay?.let {
                                        "Completed: ${formatProjectEpochDay(it)}"
                                    } ?: "Planned Completion: ${formatProjectEpochDay(project.plannedCompletionEpochDay)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                            }

                            if (project.publicMilestones.isNotEmpty()) {
                                Text(
                                    text = "Public Milestones:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                project.publicMilestones.forEach { ms ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "• ${ms.title} (Target ${formatProjectEpochDay(ms.targetDateEpochDay)})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ProjectMilestoneStatusBadge(ms.status)
                                    }
                                }
                            }

                            if (project.publicUpdates.isNotEmpty()) {
                                Text(
                                    text = "Recent Public Updates:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                project.publicUpdates.take(3).forEach { upd ->
                                    Text(
                                        text = "${upd.progressPercentage}% · ${upd.summary} (${formatProjectTimestamp(upd.recordedAtEpochMillis)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            if (project.publicAttachments.isNotEmpty()) {
                                Text(
                                    text = "Public Documents & Site Photos: ${project.publicAttachments.joinToString { it.title }}",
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
}
