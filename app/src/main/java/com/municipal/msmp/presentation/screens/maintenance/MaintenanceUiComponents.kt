package com.municipal.msmp.presentation.screens.maintenance

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Construction
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Plumbing
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.presentation.theme.AccentBlue
import com.municipal.msmp.presentation.theme.AccentBlueSoft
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
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun iconForMaintenanceCategory(iconKey: String): ImageVector = when (iconKey.uppercase(Locale.US)) {
    "ROAD" -> Icons.Outlined.Construction
    "WATER" -> Icons.Outlined.WaterDrop
    "ELECTRICITY" -> Icons.Outlined.Bolt
    "SEWERAGE" -> Icons.Outlined.Plumbing
    "WASTE" -> Icons.Outlined.DeleteOutline
    "FACILITIES" -> Icons.Outlined.Apartment
    else -> Icons.Outlined.Build
}

data class StatusColorStyle(
    val containerColor: Color,
    val contentColor: Color
)

fun statusColorsFor(status: MaintenanceRequestStatus): StatusColorStyle = when (status) {
    MaintenanceRequestStatus.SUBMITTED -> StatusColorStyle(AccentBlueSurface, NavyPrimary)
    MaintenanceRequestStatus.UNDER_REVIEW,
    MaintenanceRequestStatus.APPROVED,
    MaintenanceRequestStatus.PLANNING -> StatusColorStyle(AccentBlueSoft, NavyPrimary)
    MaintenanceRequestStatus.INFORMATION_REQUIRED,
    MaintenanceRequestStatus.ON_HOLD,
    MaintenanceRequestStatus.RETURNED_FOR_REWORK -> StatusColorStyle(WarningContainer, WarningAmber)
    MaintenanceRequestStatus.ASSIGNED,
    MaintenanceRequestStatus.ACKNOWLEDGED,
    MaintenanceRequestStatus.IN_PROGRESS,
    MaintenanceRequestStatus.COMPLETION_SUBMITTED,
    MaintenanceRequestStatus.VERIFICATION_REQUIRED -> StatusColorStyle(AccentBlueSoft, AccentBlue)
    MaintenanceRequestStatus.COMPLETED,
    MaintenanceRequestStatus.CLOSED -> StatusColorStyle(SuccessContainer, SuccessGreen)
    MaintenanceRequestStatus.REJECTED -> StatusColorStyle(ErrorContainer, ErrorRed)
    MaintenanceRequestStatus.CANCELLED -> StatusColorStyle(SurfaceVariantGrey, TextSecondary)
}

@Composable
fun MaintenanceStatusBadge(
    status: MaintenanceRequestStatus,
    modifier: Modifier = Modifier
) {
    val style = statusColorsFor(status)
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = style.containerColor
    ) {
        Text(
            text = status.citizenLabel,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = style.contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun MaintenancePriorityBadge(
    priority: MaintenancePriority,
    modifier: Modifier = Modifier
) {
    val (container, content) = when (priority) {
        MaintenancePriority.URGENT -> ErrorContainer to ErrorRed
        MaintenancePriority.HIGH -> WarningContainer to WarningAmber
        MaintenancePriority.MEDIUM -> AccentBlueSurface to NavyPrimary
        MaintenancePriority.LOW -> SurfaceVariantGrey to TextSecondary
    }
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = container
    ) {
        Text(
            text = "${priority.displayName} Priority",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ManagedAttachmentThumbnail(
    relativeStoragePath: String,
    storageManager: AttachmentStorageManager,
    contentDescription: String,
    modifier: Modifier = Modifier,
    maxDimensionPx: Int = 420
) {
    val bitmapState = produceState<Bitmap?>(initialValue = null, relativeStoragePath) {
        value = withContext(Dispatchers.IO) {
            val file = storageManager.resolveManagedFile(relativeStoragePath)
            if (file == null || !file.exists()) {
                null
            } else {
                decodeSampledBitmap(file.absolutePath, maxDimensionPx)
            }
        }
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = SurfaceVariantGrey,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        val bitmap = bitmapState.value
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SurfaceVariantGrey),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Image,
                    contentDescription = contentDescription,
                    tint = TextMuted,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private fun decodeSampledBitmap(path: String, maxDimensionPx: Int): Bitmap? {
    val boundsOptions = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    BitmapFactory.decodeFile(path, boundsOptions)
    val largest = maxOf(boundsOptions.outWidth, boundsOptions.outHeight)
    var sampleSize = 1
    if (largest > maxDimensionPx && maxDimensionPx > 0) {
        while (largest / sampleSize > maxDimensionPx) {
            sampleSize *= 2
        }
    }
    val decodeOptions = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
    }
    return BitmapFactory.decodeFile(path, decodeOptions)
}

fun formatFileSizeReadable(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    return String.format(Locale.US, "%.2f MB", kb / 1024.0)
}
