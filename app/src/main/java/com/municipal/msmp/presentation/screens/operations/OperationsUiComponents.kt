package com.municipal.msmp.presentation.screens.operations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.MaintenanceEvidenceRecord
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.screens.maintenance.MaintenancePriorityBadge
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceStatusBadge
import com.municipal.msmp.presentation.screens.maintenance.ManagedAttachmentThumbnail
import com.municipal.msmp.presentation.theme.AccentBlueSurface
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
import java.text.DateFormat
import java.util.Date

data class KpiMetric(
    val label: String,
    val count: Int,
    val containerColor: Color = AccentBlueSurface,
    val contentColor: Color = NavyPrimary
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OperationalKpiGrid(
    metrics: List<KpiMetric>,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        maxItemsInEachRow = 3
    ) {
        metrics.forEach { metric ->
            Surface(
                modifier = Modifier.weight(1f, fill = true),
                shape = MaterialTheme.shapes.medium,
                color = metric.containerColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = metric.count.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = metric.contentColor
                    )
                    Text(
                        text = metric.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun OperationalRequestCard(
    request: OperationalMaintenanceRequestDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
    val isOverdue = request.isOverdue()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isOverdue) ErrorRed else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.requestReference,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                MaintenanceStatusBadge(status = request.status)
            }

            Text(
                text = request.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.category.name,
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary
                )
                request.priority?.let {
                    MaintenancePriorityBadge(priority = it)
                }
                if (isOverdue) {
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = ErrorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Overdue",
                                style = MaterialTheme.typography.labelSmall,
                                color = ErrorRed,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = listOfNotNull(
                        request.location.streetName,
                        request.location.suburbOrArea,
                        request.location.municipalWard
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (request.assignedDepartmentName != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Apartment,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = request.assignedDepartmentName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    if (request.activeAssignment != null) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Engineering,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = request.activeAssignment!!.technicianName,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
                Text(
                    text = dateFormat.format(Date(request.submittedAtEpochMillis)),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun OperationalEvidenceSectionCard(
    evidence: List<MaintenanceEvidenceRecord>,
    attachmentStorageManager: AttachmentStorageManager,
    onSelectPhoto: (MaintenanceEvidenceRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val grouped = EvidenceType.entries.associateWith { type ->
        evidence.filter { it.evidenceType == type }
    }

    MsmpCard(modifier = modifier) {
        Text(
            text = "Before & After Field Evidence (${evidence.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        if (evidence.isEmpty()) {
            Text(
                text = "No technician photographic evidence uploaded yet.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        } else {
            EvidenceType.entries.forEach { type ->
                val items = grouped[type].orEmpty()
                if (items.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = MaterialTheme.shapes.extraSmall,
                            color = when (type) {
                                EvidenceType.BEFORE_WORK -> WarningContainer
                                EvidenceType.DURING_WORK -> AccentBlueSurface
                                EvidenceType.AFTER_WORK -> SuccessContainer
                            }
                        ) {
                            Text(
                                text = "${type.displayName} (${items.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = when (type) {
                                    EvidenceType.BEFORE_WORK -> WarningAmber
                                    EvidenceType.DURING_WORK -> NavyPrimary
                                    EvidenceType.AFTER_WORK -> SuccessGreen
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items.forEach { photo ->
                                Column(
                                    modifier = Modifier
                                        .width(116.dp)
                                        .clickable { onSelectPhoto(photo) },
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    ManagedAttachmentThumbnail(
                                        relativeStoragePath = photo.relativeStoragePath,
                                        storageManager = attachmentStorageManager,
                                        contentDescription = photo.fileName,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(84.dp)
                                    )
                                    Text(
                                        text = photo.fileName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OperationalSectionEmptyNotice(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = SurfaceVariantGrey
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.padding(14.dp)
        )
    }
}
