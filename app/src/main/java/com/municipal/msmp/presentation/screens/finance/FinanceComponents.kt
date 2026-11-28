package com.municipal.msmp.presentation.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentDetail
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RefundStatus
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun FinancePrototypeBanner(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Simulated Local Finance & Payment Prototype",
        message = "All payments, proof checks, and refunds are stored locally in this device's Room database. No live payment gateway, bank transfer, or multi-device synchronization exists.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

@Composable
fun FinanceStatCard(
    label: String,
    value: String,
    subtitle: String? = null,
    accentColor: Color = NavyPrimary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun FinanceStatusChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun InvoiceStatusBadge(
    status: InvoiceStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        InvoiceStatus.DRAFT -> MaterialTheme.colorScheme.surfaceVariant to TextSecondary
        InvoiceStatus.ISSUED -> AccentBlueSurface to NavyPrimary
        InvoiceStatus.PARTIALLY_PAID -> WarningContainer to WarningAmber
        InvoiceStatus.PAID -> SuccessContainer to SuccessGreen
        InvoiceStatus.OVERDUE -> ErrorContainer to ErrorRed
        InvoiceStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    FinanceStatusChip(label = status.displayName, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun PaymentVerificationBadge(
    status: PaymentVerificationStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        PaymentVerificationStatus.PENDING_VERIFICATION -> WarningContainer to WarningAmber
        PaymentVerificationStatus.VERIFIED -> SuccessContainer to SuccessGreen
        PaymentVerificationStatus.REJECTED -> ErrorContainer to ErrorRed
    }
    FinanceStatusChip(label = status.displayName, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun RefundStatusBadge(
    status: RefundStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        RefundStatus.REQUESTED -> WarningContainer to WarningAmber
        RefundStatus.APPROVED -> AccentBlueSurface to NavyPrimary
        RefundStatus.REJECTED -> ErrorContainer to ErrorRed
        RefundStatus.PROCESSED_SIMULATED -> SuccessContainer to SuccessGreen
    }
    FinanceStatusChip(label = status.displayName, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun InvoiceSummaryCard(
    invoice: InvoiceDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val effectiveStatus = invoice.effectiveStatus()
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = invoice.invoiceNumber,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                InvoiceStatusBadge(status = effectiveStatus)
            }
            Text(
                text = invoice.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${invoice.customerNameSnapshot} · ${invoice.serviceType.displayName} (${invoice.serviceReference})",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total: ${formatCurrencyCents(invoice.totalCents)} · Due: ${formatEpochDay(invoice.dueDateEpochDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Bal: ${formatCurrencyCents(invoice.outstandingBalanceCents)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (invoice.outstandingBalanceCents > 0L) WarningAmber else SuccessGreen
                )
            }
            if (invoice.pendingVerificationPaymentsCount > 0) {
                FinanceStatusChip(
                    label = "${invoice.pendingVerificationPaymentsCount} payment(s) awaiting Finance verification",
                    containerColor = WarningContainer,
                    contentColor = WarningAmber
                )
            }
        }
    }
}

@Composable
fun PaymentSummaryCard(
    payment: PaymentDetail,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = payment.paymentReference,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                PaymentVerificationBadge(status = payment.verificationStatus)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${payment.paymentMethod.displayName} · Invoice ${payment.invoiceNumber ?: "#${payment.invoiceId}"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = payment.formattedAmount,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Date: ${formatEpochDay(payment.paymentDateEpochDay)} · Proofs: ${payment.proofs.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                if (payment.isUnderpayment) {
                    FinanceStatusChip("Underpayment", WarningContainer, WarningAmber)
                }
                if (payment.isOverpayment) {
                    FinanceStatusChip("Overpayment +${formatCurrencyCents(payment.overpaymentCents)}", AccentBlueSurface, NavyPrimary)
                }
            }
        }
    }
}

@Composable
fun FinanceDetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = valueColor,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
fun FinanceMultilineField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    maxLines: Int = 4,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = if (placeholder.isNotEmpty()) {
            { Text(placeholder) }
        } else null,
        singleLine = false,
        minLines = 2,
        maxLines = maxLines,
        shape = MaterialTheme.shapes.medium,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
    )
}
