package com.municipal.msmp.presentation.screens.complaints

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.ConsultationStatus
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.util.Date

@Composable
fun ComplaintStatusChip(
    status: ComplaintStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        ComplaintStatus.SUBMITTED,
        ComplaintStatus.ACKNOWLEDGED -> AccentBlueSurface to NavyPrimary
        ComplaintStatus.UNDER_REVIEW -> WarningContainer to WarningAmber
        ComplaintStatus.INFORMATION_REQUIRED -> WarningContainer to WarningAmber
        ComplaintStatus.ESCALATED,
        ComplaintStatus.REJECTED -> ErrorContainer to ErrorRed
        ComplaintStatus.RESOLVED -> SuccessContainer to SuccessGreen
        ComplaintStatus.CLOSED -> SurfaceVariantGrey to TextSecondary
    }
    StatusTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun AppealStatusChip(
    status: AppealStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        AppealStatus.SUBMITTED -> AccentBlueSurface to NavyPrimary
        AppealStatus.UNDER_REVIEW,
        AppealStatus.ADDITIONAL_INFO_REQUESTED -> WarningContainer to WarningAmber
        AppealStatus.UPHELD -> SuccessContainer to SuccessGreen
        AppealStatus.DISMISSED -> ErrorContainer to ErrorRed
        AppealStatus.CLOSED -> SurfaceVariantGrey to TextSecondary
    }
    StatusTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ConsultationStatusChip(
    status: ConsultationStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        ConsultationStatus.OPEN -> SuccessContainer to SuccessGreen
        ConsultationStatus.SCHEDULED -> AccentBlueSurface to NavyPrimary
        ConsultationStatus.CLOSED -> SurfaceVariantGrey to TextSecondary
        ConsultationStatus.OUTCOME_PUBLISHED -> AccentBlueSurface to NavyPrimary
    }
    StatusTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun StatusTagChip(
    label: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun LocalComplaintsStorageNotice(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Prototype Storage",
        message = "Complaints, appeals, evidence files, and consultation responses are saved locally in Room on this device and do not synchronise between separate phones.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

@Composable
fun EvidenceFileRow(
    fileName: String,
    mimeType: String,
    fileSizeBytes: Long,
    stageLabel: String? = null,
    onRemove: (() -> Unit)? = null
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = SurfaceVariantGrey,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AttachFile,
                contentDescription = null,
                tint = NavyPrimary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = fileName,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold
                )
                val sizeKb = (fileSizeBytes / 1024L).coerceAtLeast(1L)
                val stagePart = if (stageLabel != null) " · $stageLabel" else ""
                Text(
                    text = "$mimeType · $sizeKb KB$stagePart",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            if (onRemove != null) {
                IconButton(onClick = onRemove) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Remove attachment",
                        tint = ErrorRed
                    )
                }
            }
        }
    }
}

fun formatBatch11Timestamp(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))
