package com.municipal.msmp.presentation.screens.gis

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.MapPinEntityType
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
fun GisTagChip(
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
fun AssetConditionChip(
    condition: AssetConditionRating,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (condition) {
        AssetConditionRating.EXCELLENT,
        AssetConditionRating.GOOD -> SuccessContainer to SuccessGreen
        AssetConditionRating.FAIR -> AccentBlueSurface to NavyPrimary
        AssetConditionRating.POOR -> WarningContainer to WarningAmber
        AssetConditionRating.CRITICAL,
        AssetConditionRating.DAMAGED -> ErrorContainer to ErrorRed
    }
    GisTagChip(
        label = condition.displayName,
        backgroundColor = bg,
        textColor = fg,
        modifier = modifier
    )
}

@Composable
fun AssetOperationalStatusChip(
    status: AssetOperationalStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        AssetOperationalStatus.OPERATIONAL -> SuccessContainer to SuccessGreen
        AssetOperationalStatus.MAINTENANCE_REQUIRED,
        AssetOperationalStatus.UNDER_REPAIR -> WarningContainer to WarningAmber
        AssetOperationalStatus.OUT_OF_SERVICE -> ErrorContainer to ErrorRed
        AssetOperationalStatus.DECOMMISSIONED -> SurfaceVariantGrey to TextSecondary
    }
    GisTagChip(
        label = status.displayName,
        backgroundColor = bg,
        textColor = fg,
        modifier = modifier
    )
}

@Composable
fun MapPinTypeChip(
    entityType: MapPinEntityType,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (entityType) {
        MapPinEntityType.ASSET -> AccentBlueSurface to NavyPrimary
        MapPinEntityType.FACILITY -> SuccessContainer to SuccessGreen
        MapPinEntityType.MAINTENANCE_REQUEST -> WarningContainer to WarningAmber
    }
    GisTagChip(
        label = entityType.displayName,
        backgroundColor = bg,
        textColor = fg,
        modifier = modifier
    )
}

@Composable
fun LocalGisPrototypeNotice(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Single-Device GIS & Asset Prototype",
        message = "Assets marked (Demo) are pre-seeded local demonstration records. All municipal asset records, inspections, coordinates, and maintenance links persist locally in Room on this device and do not synchronise across separate phones.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

fun formatGisTimestamp(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))
