package com.municipal.msmp.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.municipal.msmp.presentation.theme.AccentBlue
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.NavyDark
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.NavyPrimaryContainer

/**
 * Vector-drawn municipal seal/emblem featuring civic pediment and columns.
 */
@Composable
fun MsmpBrandEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    containerColor: Color = Color.White.copy(alpha = 0.14f),
    foregroundColor: Color = Color.White,
    accentColor: Color = AccentBlueSoft
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.64f)) {
            val w = this.size.width
            val h = this.size.height

            // Civic triangular pediment
            val pediment = Path().apply {
                moveTo(w * 0.5f, h * 0.08f)
                lineTo(w * 0.92f, h * 0.34f)
                lineTo(w * 0.08f, h * 0.34f)
                close()
            }
            drawPath(path = pediment, color = foregroundColor)

            // Entablature beam
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(w * 0.11f, h * 0.37f),
                size = Size(w * 0.78f, h * 0.07f),
                cornerRadius = CornerRadius(2f, 2f)
            )

            // Four civic columns
            val columnPositions = listOf(0.16f, 0.36f, 0.55f, 0.75f)
            columnPositions.forEach { xRatio ->
                drawRoundRect(
                    color = foregroundColor,
                    topLeft = Offset(w * xRatio, h * 0.47f),
                    size = Size(w * 0.09f, h * 0.34f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
            }

            // Foundation plinth
            drawRoundRect(
                color = accentColor,
                topLeft = Offset(w * 0.06f, h * 0.84f),
                size = Size(w * 0.88f, h * 0.09f),
                cornerRadius = CornerRadius(3f, 3f)
            )
        }
    }
}

/**
 * Municipal hero visual card displayed on the Welcome screen.
 */
@Composable
fun MsmpCivicHeroVisual(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        shadowElevation = 4.dp
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(NavyDark, NavyPrimary, NavyPrimaryContainer)
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MsmpBrandEmblem(size = 64.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "MSMP",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Municipal Service Management Platform",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AccentBlueSoft
                        )
                    }
                }

                // Subtle role capability tiles representing unified municipal governance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CivicDomainTile(
                        icon = Icons.Outlined.AccountBalance,
                        label = "Citizens",
                        modifier = Modifier.weight(1f)
                    )
                    CivicDomainTile(
                        icon = Icons.Outlined.Badge,
                        label = "Staff",
                        modifier = Modifier.weight(1f)
                    )
                    CivicDomainTile(
                        icon = Icons.Outlined.Groups,
                        label = "Candidates",
                        modifier = Modifier.weight(1f)
                    )
                    CivicDomainTile(
                        icon = Icons.Outlined.AdminPanelSettings,
                        label = "Admins",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CivicDomainTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = Color.White.copy(alpha = 0.10f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = AccentBlueSoft,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
