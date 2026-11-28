package com.municipal.msmp.presentation.screens.bookingadmin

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen

@Composable
fun FacilityOperatingHoursScreen(
    viewModel: FacilityOperatingHoursViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Operating Hours",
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
                    }
                }

                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Schedule Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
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
                            Text("Loading weekly schedule...")
                        }
                    }
                } else {
                    uiState.editableHours.forEach { entry ->
                        var openMenu by remember(entry.dayOfWeek) { mutableStateOf(false) }
                        var closeMenu by remember(entry.dayOfWeek) { mutableStateOf(false) }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = entry.dayLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (entry.isClosed) "Closed" else "Open")
                                    Switch(
                                        checked = !entry.isClosed,
                                        onCheckedChange = { isOpen ->
                                            viewModel.updateDayHours(
                                                dayOfWeek = entry.dayOfWeek,
                                                isClosed = !isOpen,
                                                openMinutes = entry.openTimeMinutes,
                                                closeMinutes = entry.closeTimeMinutes
                                            )
                                        }
                                    )
                                }
                            }

                            if (!entry.isClosed) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        OutlinedButton(
                                            onClick = { openMenu = true },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Open: ${formatTimeMinutes(entry.openTimeMinutes)}")
                                        }
                                        DropdownMenu(expanded = openMenu, onDismissRequest = { openMenu = false }) {
                                            (5..20).forEach { hr ->
                                                val mins = hr * 60
                                                DropdownMenuItem(
                                                    text = { Text(formatTimeMinutes(mins)) },
                                                    onClick = {
                                                        viewModel.updateDayHours(
                                                            entry.dayOfWeek,
                                                            false,
                                                            mins,
                                                            entry.closeTimeMinutes
                                                        )
                                                        openMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        OutlinedButton(
                                            onClick = { closeMenu = true },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Close: ${formatTimeMinutes(entry.closeTimeMinutes)}")
                                        }
                                        DropdownMenu(expanded = closeMenu, onDismissRequest = { closeMenu = false }) {
                                            (8..23).forEach { hr ->
                                                val mins = hr * 60
                                                DropdownMenuItem(
                                                    text = { Text(formatTimeMinutes(mins)) },
                                                    onClick = {
                                                        viewModel.updateDayHours(
                                                            entry.dayOfWeek,
                                                            false,
                                                            entry.openTimeMinutes,
                                                            mins
                                                        )
                                                        closeMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MsmpPrimaryButton(
                        text = if (uiState.isSubmitting) "Saving..." else "Save Operating Hours",
                        enabled = !uiState.isSubmitting,
                        onClick = viewModel::saveOperatingHours
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
