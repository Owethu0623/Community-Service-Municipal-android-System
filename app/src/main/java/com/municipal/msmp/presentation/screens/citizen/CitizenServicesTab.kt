package com.municipal.msmp.presentation.screens.citizen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.CitizenServiceShortcut
import com.municipal.msmp.presentation.components.CitizenServiceShortcutCard
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun CitizenServicesTab(
    shortcuts: List<CitizenServiceShortcut>,
    onShortcutClick: (CitizenServiceShortcut) -> Unit,
    onOpenInvoices: () -> Unit = {},
    onOpenPublicParticipation: () -> Unit = {},
    onOpenGisMap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val grouped = shortcuts.groupBy { it.categoryLabel }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val columns = if (maxWidth >= 600.dp) 3 else 2

        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Municipal Services Directory",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Select a municipal service below to submit requests, track status, or view public records.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            MsmpNoticeBanner(
                icon = Icons.Outlined.Construction,
                title = "Active Municipal Modules",
                message = "Account & Identity, Citizen Home, Public Announcements, Maintenance Requests, Facility Bookings, HR & Recruitment, Organisation & Departments, Municipal Invoices & Payments, Notifications & Documents, and Complaints, Appeals & Public Participation (Local Prototype) are active.",
                containerColor = WarningContainer,
                contentColor = WarningAmber
            )

            MsmpCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.ReceiptLong, contentDescription = null, tint = NavyPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Municipal Invoices & Payments",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "View issued municipal invoices, upload simulated payment proofs (awaiting Finance verification), and track refund requests.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                MsmpOutlinedButton(
                    text = "Open My Invoices & Payments",
                    onClick = onOpenInvoices
                )
            }

            MsmpCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Forum, contentDescription = null, tint = NavyPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Public Participation & Consultations",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Browse municipal consultations, public meetings, surveys, service feedback, and civic proposals without exposing personal resident details.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                MsmpOutlinedButton(
                    text = "Open Public Participation",
                    onClick = onOpenPublicParticipation
                )
            }

            MsmpCard {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Map, contentDescription = null, tint = NavyPrimary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Municipal GIS & Infrastructure Directory",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Explore municipal wards, suburbs, public facilities, roads, water/electricity infrastructure, and waste sites.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                MsmpOutlinedButton(
                    text = "Open GIS Location Explorer",
                    onClick = onOpenGisMap
                )
            }

            grouped.forEach { (category, items) ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    items.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { shortcut ->
                                CitizenServiceShortcutCard(
                                    shortcut = shortcut,
                                    onClick = { onShortcutClick(shortcut) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
