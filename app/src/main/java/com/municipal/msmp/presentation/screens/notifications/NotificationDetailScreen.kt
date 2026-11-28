package com.municipal.msmp.presentation.screens.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MarkEmailRead
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import java.text.DateFormat
import java.util.Date

@Composable
fun NotificationDetailScreen(
    viewModel: NotificationDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Notification Details",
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
                    .widthIn(max = 820.dp)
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
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Loading notification...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    uiState.errorMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Restricted or Missing Notification",
                            message = uiState.errorMessage ?: "Unable to open notification.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    uiState.notification != null -> {
                        val item = uiState.notification!!
                        val createdFormatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(item.createdAtEpochMillis))
                        val readFormatted = item.readAtEpochMillis?.let {
                            DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it))
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = AccentBlueSurface
                                ) {
                                    Text(
                                        text = "${item.category.displayName} · ${item.priority.displayName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = if (item.isRead) SuccessContainer else AccentBlueSurface
                                ) {
                                    Text(
                                        text = if (item.isRead) "Read" else "Unread",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (item.isRead) SuccessGreen else NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                text = item.message,
                                style = MaterialTheme.typography.bodyLarge
                            )

                            HorizontalDivider(color = DividerLight)

                            Text(
                                text = "Delivered locally: $createdFormatted",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            if (readFormatted != null) {
                                Text(
                                    text = "Marked read: $readFormatted",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (item.relatedEntityType != null) {
                                val refSuffix = item.relatedEntityId?.let { " #$it" } ?: ""
                                Text(
                                    text = "Event Context: ${item.relatedEntityType}$refSuffix",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (item.isDemonstrationData) {
                                Text(
                                    text = "Source: Local Demonstration Notice",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NavyPrimary
                                )
                            }

                            if (!item.isRead) {
                                MsmpOutlinedButton(
                                    text = "Mark as Read",
                                    onClick = viewModel::markAsRead
                                )
                            }
                        }

                        uiState.statusMessage?.let { status ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.MarkEmailRead,
                                title = "Read State Updated",
                                message = status,
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }

                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Local Prototype Limitation",
                            message = "This alert is stored in Room on this device only. Local notifications do not synchronize or push across separate phones.",
                            containerColor = AccentBlueSurface,
                            contentColor = NavyPrimary
                        )
                    }
                }
            }
        }
    }
}
