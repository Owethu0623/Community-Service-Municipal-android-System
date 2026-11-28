package com.municipal.msmp.presentation.screens.bookingadmin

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
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ClosureType
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.time.LocalDate

@Composable
fun FacilityClosuresScreen(
    viewModel: FacilityClosuresViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectableDates = remember { (0L..60L).map { LocalDate.now().plusDays(it).toEpochDay() } }

    var closureType by remember { mutableStateOf(ClosureType.MAINTENANCE) }
    var title by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var startDate by remember { mutableLongStateOf(LocalDate.now().plusDays(1).toEpochDay()) }
    var endDate by remember { mutableLongStateOf(LocalDate.now().plusDays(1).toEpochDay()) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Closures & Maintenance",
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
                uiState.facility?.let { facility ->
                    MsmpCard {
                        Text(
                            text = facility.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Block dates for scheduled maintenance or official municipal closures.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Error",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                // Add Closure Form
                MsmpCard {
                    Text(
                        text = "Schedule Closure / Maintenance Period",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ClosureType.entries.forEach { type ->
                            FilterChip(
                                selected = closureType == type,
                                onClick = { closureType = type },
                                label = { Text(type.displayName) }
                            )
                        }
                    }
                    MsmpTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Closure Title *",
                        placeholder = "e.g. Electrical Switchboard Maintenance"
                    )
                    MsmpTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = "Reason / Public Notice *",
                        singleLine = false,
                        maxLines = 3
                    )

                    Text("Start Date: ${formatEpochDay(startDate)}", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectableDates.take(30).forEach { d ->
                            FilterChip(
                                selected = startDate == d,
                                onClick = {
                                    startDate = d
                                    if (endDate < d) endDate = d
                                },
                                label = { Text(formatEpochDay(d)) }
                            )
                        }
                    }

                    Text("End Date: ${formatEpochDay(endDate)}", style = MaterialTheme.typography.labelLarge, color = NavyPrimary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        selectableDates.filter { it >= startDate }.take(30).forEach { d ->
                            FilterChip(
                                selected = endDate == d,
                                onClick = { endDate = d },
                                label = { Text(formatEpochDay(d)) }
                            )
                        }
                    }

                    MsmpPrimaryButton(
                        text = if (uiState.isSubmitting) "Saving..." else "Add Closure Notice",
                        enabled = !uiState.isSubmitting,
                        onClick = {
                            viewModel.addClosure(closureType, title, reason, startDate, endDate)
                            title = ""
                            reason = ""
                        }
                    )
                }

                // Active Closures List
                if (uiState.isLoading) {
                    MsmpCard { CircularProgressIndicator() }
                } else {
                    val closures = uiState.facility?.activeClosures.orEmpty()
                    MsmpCard {
                        Text(
                            text = "Active Closures & Maintenance (${closures.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (closures.isEmpty()) {
                            Text(
                                text = "No active closures scheduled for this facility.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            closures.forEach { closure ->
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.WarningAmber,
                                    title = "${closure.closureType.displayName}: ${closure.title}",
                                    message = "${formatEpochDay(closure.startDateEpochDay)} to ${formatEpochDay(closure.endDateEpochDay)} — ${closure.reason}",
                                    containerColor = WarningContainer,
                                    contentColor = WarningAmber
                                )
                                MsmpOutlinedButton(
                                    text = "Deactivate Closure",
                                    enabled = !uiState.isSubmitting,
                                    onClick = { viewModel.deactivateClosure(closure.closureId) }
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
