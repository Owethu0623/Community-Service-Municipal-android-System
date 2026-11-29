package com.municipal.msmp.presentation.screens.compliance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.ComplianceEvidenceStatus
import com.municipal.msmp.domain.model.ComplianceRequirementStatus
import com.municipal.msmp.domain.model.ComplianceRequirementSummary
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.CorrectiveActionSummary
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceIndicatorSummary
import com.municipal.msmp.domain.model.PerformanceStatus
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskRating
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.domain.model.RiskSummary
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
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
import java.time.LocalDate
import java.util.Date

@Composable
fun CompliancePrototypeBanner() {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Room Prototype · Single-Device Persistence",
        message = "Compliance requirements, evidence reviews, risk calculations, corrective actions, and performance metrics are stored locally in Room/SQLite on this device and do not synchronise across phones. Sample records are labelled (Demo).",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary
    )
}

@Composable
fun ComplianceInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun ComplianceTagChip(
    label: String,
    backgroundColor: Color = SurfaceVariantGrey,
    textColor: Color = TextSecondary
) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ComplianceRequirementStatusBadge(
    status: ComplianceRequirementStatus,
    isOverdue: Boolean = false
) {
    val (bg, fg) = when {
        status == ComplianceRequirementStatus.COMPLIANT -> SuccessContainer to SuccessGreen
        status == ComplianceRequirementStatus.NON_COMPLIANT || isOverdue -> ErrorContainer to ErrorRed
        status == ComplianceRequirementStatus.PENDING_REVIEW -> WarningContainer to WarningAmber
        status == ComplianceRequirementStatus.OPEN -> AccentBlueSurface to NavyPrimary
        else -> SurfaceVariantGrey to TextSecondary
    }
    val label = if (isOverdue && !status.isClosedOrSatisfied) {
        "${status.displayLabel} · OVERDUE"
    } else {
        status.displayLabel
    }
    ComplianceTagChip(label = label, backgroundColor = bg, textColor = fg)
}

@Composable
fun ComplianceEvidenceStatusBadge(status: ComplianceEvidenceStatus) {
    val (bg, fg) = when (status) {
        ComplianceEvidenceStatus.ACCEPTED -> SuccessContainer to SuccessGreen
        ComplianceEvidenceStatus.PENDING_REVIEW -> WarningContainer to WarningAmber
        ComplianceEvidenceStatus.REJECTED -> ErrorContainer to ErrorRed
    }
    ComplianceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun RiskRatingBadge(rating: RiskRating, score: Int? = null) {
    val (bg, fg) = when (rating) {
        RiskRating.LOW -> SuccessContainer to SuccessGreen
        RiskRating.MEDIUM -> AccentBlueSurface to NavyPrimary
        RiskRating.HIGH -> WarningContainer to WarningAmber
        RiskRating.CRITICAL -> ErrorContainer to ErrorRed
    }
    val label = if (score != null) "${rating.displayLabel} ($score)" else rating.displayLabel
    ComplianceTagChip(label = label, backgroundColor = bg, textColor = fg)
}

@Composable
fun RiskStatusBadge(status: RiskStatus) {
    val (bg, fg) = when (status) {
        RiskStatus.OPEN -> ErrorContainer to ErrorRed
        RiskStatus.MITIGATING -> WarningContainer to WarningAmber
        RiskStatus.MONITORED -> AccentBlueSurface to NavyPrimary
        RiskStatus.ACCEPTED -> SurfaceVariantGrey to TextSecondary
        RiskStatus.CLOSED -> SuccessContainer to SuccessGreen
    }
    ComplianceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun RiskMitigationStatusBadge(status: RiskMitigationStatus) {
    val (bg, fg) = when (status) {
        RiskMitigationStatus.PLANNED -> SurfaceVariantGrey to TextSecondary
        RiskMitigationStatus.IN_PROGRESS -> WarningContainer to WarningAmber
        RiskMitigationStatus.IMPLEMENTED -> AccentBlueSurface to NavyPrimary
        RiskMitigationStatus.VERIFIED -> SuccessContainer to SuccessGreen
    }
    ComplianceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun CorrectiveActionStatusBadge(status: CorrectiveActionStatus, isOverdue: Boolean = false) {
    val (bg, fg) = when {
        status == CorrectiveActionStatus.VERIFIED_CLOSED -> SuccessContainer to SuccessGreen
        isOverdue -> ErrorContainer to ErrorRed
        status == CorrectiveActionStatus.EVIDENCE_SUBMITTED -> WarningContainer to WarningAmber
        status == CorrectiveActionStatus.REOPENED -> ErrorContainer to ErrorRed
        status == CorrectiveActionStatus.IN_PROGRESS -> AccentBlueSurface to NavyPrimary
        else -> SurfaceVariantGrey to TextSecondary
    }
    val label = if (isOverdue && !status.isClosed) "${status.displayLabel} · OVERDUE" else status.displayLabel
    ComplianceTagChip(label = label, backgroundColor = bg, textColor = fg)
}

@Composable
fun PerformanceDataClassificationBadge(classification: PerformanceDataClassification) {
    val (bg, fg) = when (classification) {
        PerformanceDataClassification.ACTUAL_VERIFIED -> SuccessContainer to SuccessGreen
        PerformanceDataClassification.ESTIMATED -> WarningContainer to WarningAmber
        PerformanceDataClassification.DEMONSTRATION -> SurfaceVariantGrey to TextMuted
    }
    ComplianceTagChip(label = classification.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun PerformanceStatusBadge(status: PerformanceStatus) {
    val (bg, fg) = when (status) {
        PerformanceStatus.EXCEEDED, PerformanceStatus.ON_TRACK -> SuccessContainer to SuccessGreen
        PerformanceStatus.AT_RISK -> WarningContainer to WarningAmber
        PerformanceStatus.OFF_TRACK -> ErrorContainer to ErrorRed
        PerformanceStatus.NO_TARGET -> SurfaceVariantGrey to TextMuted
    }
    ComplianceTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComplianceRequirementCard(
    item: ComplianceRequirementSummary,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.requirementCode,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
            ComplianceRequirementStatusBadge(item.status, item.isOverdue)
        }
        Text(
            text = "${item.policyReference} · ${item.responsibleDepartmentName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (!item.responsibleEmployeeName.isNullOrBlank()) {
            Text(
                text = "Responsible Officer: ${item.responsibleEmployeeName}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
        HorizontalDivider()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ComplianceTagChip(
                label = "Due: ${LocalDate.ofEpochDay(item.dueDateEpochDay)}",
                backgroundColor = if (item.isOverdue) ErrorContainer else AccentBlueSurface,
                textColor = if (item.isOverdue) ErrorRed else NavyPrimary
            )
            ComplianceTagChip(label = "${item.evidenceCount} evidence (${item.pendingEvidenceCount} pending)")
            ComplianceTagChip(label = "${item.reviewsCount} review(s)")
            if (item.correctiveActionsCount > 0) {
                ComplianceTagChip(label = "${item.correctiveActionsCount} action(s)")
            }
            if (item.isDemonstrationData) {
                ComplianceTagChip(label = "Demo Record")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskSummaryCard(
    risk: RiskSummary,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${risk.riskCode} · ${risk.category}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = risk.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
            RiskRatingBadge(risk.rating, risk.scoreValue)
        }
        Text(
            text = "${risk.responsibleDepartmentName} · L=${risk.likelihood} / I=${risk.impact}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Text(
            text = risk.calculationExplanation,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
        HorizontalDivider()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            RiskStatusBadge(risk.status)
            ComplianceTagChip(
                label = "Review: ${LocalDate.ofEpochDay(risk.reviewDateEpochDay)}",
                backgroundColor = if (risk.isReviewOverdue) ErrorContainer else SurfaceVariantGrey,
                textColor = if (risk.isReviewOverdue) ErrorRed else TextSecondary
            )
            ComplianceTagChip(label = "${risk.mitigationCount} mitigation(s)")
            ComplianceTagChip(label = "${risk.reviewCount} review(s)")
            if (risk.isDemonstrationData) {
                ComplianceTagChip(label = "Demo Record")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CorrectiveActionCard(
    action: CorrectiveActionSummary,
    onClick: (() -> Unit)? = null
) {
    val mod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    MsmpCard(modifier = mod) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = action.actionCode,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = action.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
            CorrectiveActionStatusBadge(action.status, action.isOverdue)
        }
        Text(
            text = "${action.responsibleDepartmentName} · Assigned: ${action.assignedEmployeeName ?: "Unassigned"}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        LinearProgressIndicator(
            progress = { (action.progressPercentage.coerceIn(0, 100)) / 100f },
            modifier = Modifier.fillMaxWidth()
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ComplianceTagChip(
                label = "Progress: ${action.progressPercentage}%",
                backgroundColor = AccentBlueSurface,
                textColor = NavyPrimary
            )
            ComplianceTagChip(
                label = "Due: ${LocalDate.ofEpochDay(action.dueDateEpochDay)}",
                backgroundColor = if (action.isOverdue) ErrorContainer else SurfaceVariantGrey,
                textColor = if (action.isOverdue) ErrorRed else TextSecondary
            )
            action.linkedRequirementCode?.let { ComplianceTagChip(label = "Req: $it") }
            action.linkedRiskCode?.let { ComplianceTagChip(label = "Risk: $it") }
            if (action.isDemonstrationData) {
                ComplianceTagChip(label = "Demo Record")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceIndicatorCard(
    indicator: PerformanceIndicatorSummary,
    onClick: () -> Unit
) {
    MsmpCard(modifier = Modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${indicator.indicatorCode} · ${indicator.responsibleDepartmentName}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = indicator.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
            indicator.latestResult?.let {
                PerformanceStatusBadge(it.performanceStatus)
            } ?: PerformanceStatusBadge(PerformanceStatus.NO_TARGET)
        }
        Text(
            text = "${indicator.direction.displayLabel} · ${indicator.reportingFrequency.displayLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        val latest = indicator.latestResult
        val target = indicator.latestTarget
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (target != null) {
                ComplianceTagChip(
                    label = "Target (${target.reportingPeriod}): ${
                        ComplianceRiskPerformancePolicy.formatMetricValue(target.targetValue, indicator.unitOfMeasurement)
                    }",
                    backgroundColor = AccentBlueSurface,
                    textColor = NavyPrimary
                )
            }
            if (latest != null) {
                ComplianceTagChip(
                    label = "Result (${latest.reportingPeriod}): ${
                        ComplianceRiskPerformancePolicy.formatMetricValue(latest.actualValue, indicator.unitOfMeasurement)
                    }"
                )
                PerformanceDataClassificationBadge(latest.dataClassification)
            }
            ComplianceTagChip(label = "${indicator.evidenceCount} evidence file(s)")
            if (indicator.isDemonstrationData) {
                ComplianceTagChip(label = "Demo Indicator")
            }
        }
    }
}

fun formatComplianceEpochMillis(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))
