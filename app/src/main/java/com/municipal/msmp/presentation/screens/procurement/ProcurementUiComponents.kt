package com.municipal.msmp.presentation.screens.procurement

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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.ProcurementRequestSummary
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.domain.model.PurchaseOrderSummary
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierSummary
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
fun ProcurementInputField(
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
fun ProcurementPrototypeBanner() {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Room Prototype & Demo Procurement Register",
        message = "Procurement records, quotations, Purchase Orders, Goods Receipts, and Batch 9 Finance handoffs are persisted locally in Room/SQLite on this device and do not synchronise between separate devices. Seeded items are clearly labelled (Demo).",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary
    )
}

@Composable
fun ProcurementTagChip(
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
fun SupplierStatusBadge(status: SupplierStatus) {
    val (bg, fg) = when (status) {
        SupplierStatus.ACTIVE -> SuccessContainer to SuccessGreen
        SupplierStatus.PENDING_VERIFICATION -> WarningContainer to WarningAmber
        SupplierStatus.SUSPENDED, SupplierStatus.BLACKLISTED -> ErrorContainer to ErrorRed
        SupplierStatus.INACTIVE -> SurfaceVariantGrey to TextSecondary
    }
    ProcurementTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun ProcurementWorkflowBadge(status: ProcurementWorkflowStatus) {
    val (bg, fg) = when (status) {
        ProcurementWorkflowStatus.DRAFT -> SurfaceVariantGrey to TextSecondary
        ProcurementWorkflowStatus.SUBMITTED, ProcurementWorkflowStatus.UNDER_REVIEW -> WarningContainer to WarningAmber
        ProcurementWorkflowStatus.APPROVED,
        ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION,
        ProcurementWorkflowStatus.EVALUATION,
        ProcurementWorkflowStatus.AWARDED,
        ProcurementWorkflowStatus.ORDERED -> AccentBlueSurface to NavyPrimary
        ProcurementWorkflowStatus.PARTIALLY_DELIVERED -> WarningContainer to WarningAmber
        ProcurementWorkflowStatus.COMPLETED -> SuccessContainer to SuccessGreen
        ProcurementWorkflowStatus.REJECTED, ProcurementWorkflowStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    ProcurementTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun PurchaseOrderStatusBadge(status: PurchaseOrderStatus) {
    val (bg, fg) = when (status) {
        PurchaseOrderStatus.DRAFT_PENDING_APPROVAL -> WarningContainer to WarningAmber
        PurchaseOrderStatus.AUTHORISED, PurchaseOrderStatus.ORDERED -> AccentBlueSurface to NavyPrimary
        PurchaseOrderStatus.PARTIALLY_DELIVERED -> WarningContainer to WarningAmber
        PurchaseOrderStatus.COMPLETED -> SuccessContainer to SuccessGreen
        PurchaseOrderStatus.CANCELLED -> ErrorContainer to ErrorRed
    }
    ProcurementTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@Composable
fun FinanceHandoffBadge(status: FinanceHandoffStatus) {
    val (bg, fg) = when (status) {
        FinanceHandoffStatus.NOT_READY -> SurfaceVariantGrey to TextMuted
        FinanceHandoffStatus.READY_FOR_PREP -> WarningContainer to WarningAmber
        FinanceHandoffStatus.PREPARED_FOR_FINANCE -> SuccessContainer to SuccessGreen
    }
    ProcurementTagChip(label = status.displayLabel, backgroundColor = bg, textColor = fg)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupplierSummaryCard(
    supplier: SupplierSummary,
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
                    text = supplier.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "${supplier.supplierCode} · ${supplier.category}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
            SupplierStatusBadge(supplier.status)
        }
        Text(
            text = "Contact: ${supplier.contactPerson} · ${supplier.phone} · ${supplier.email}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (supplier.hasSensitiveAccess) {
                ProcurementTagChip(
                    label = "CSD: ${supplier.csdNumber ?: "N/A"}",
                    backgroundColor = AccentBlueSurface,
                    textColor = NavyPrimary
                )
                ProcurementTagChip(
                    label = "Docs: ${supplier.verifiedDocumentsCount}/${supplier.totalDocumentsCount} verified"
                )
            } else {
                ProcurementTagChip(
                    label = "Tax/CSD/Docs Restricted",
                    backgroundColor = WarningContainer,
                    textColor = WarningAmber
                )
            }
            if (supplier.isDemonstrationData) {
                ProcurementTagChip(label = "Demo Record")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProcurementRequestCard(
    request: ProcurementRequestSummary,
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
                    text = request.requestReference,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = request.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
            }
            ProcurementWorkflowBadge(request.workflowStatus)
        }
        Text(
            text = "${request.departmentName} · Requested by ${request.requesterName}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        HorizontalDivider()
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ProcurementTagChip(
                label = "Est: ${ProcurementPolicy.formatCurrencyCents(request.estimatedTotalCents)}",
                backgroundColor = AccentBlueSurface,
                textColor = NavyPrimary
            )
            ProcurementTagChip(label = "${request.itemCount} item(s)")
            ProcurementTagChip(label = "${request.quotationCount} quote(s)")
            ProcurementTagChip(label = "Req By: ${LocalDate.ofEpochDay(request.requiredDateEpochDay)}")
            if (request.awardedSupplierName != null) {
                ProcurementTagChip(
                    label = "Awarded: ${request.awardedSupplierName}",
                    backgroundColor = SuccessContainer,
                    textColor = SuccessGreen
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PurchaseOrderCard(
    order: PurchaseOrderSummary,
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
                    text = "${order.poNumber} · ${order.supplierName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "${order.requestReference} · ${order.departmentName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            PurchaseOrderStatusBadge(order.poStatus)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ProcurementTagChip(
                label = "PO Total: ${ProcurementPolicy.formatCurrencyCents(order.totalAmountCents)}",
                backgroundColor = AccentBlueSurface,
                textColor = NavyPrimary
            )
            ProcurementTagChip(
                label = "Accepted: ${ProcurementPolicy.formatCurrencyCents(order.acceptedDeliveryValueCents)}"
            )
            FinanceHandoffBadge(order.financeHandoffStatus)
            ProcurementTagChip(label = "${order.goodsReceipts.size} receipt(s)")
        }
    }
}

@Composable
fun RestrictedComplianceNoticeCard() {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Lock,
        title = "Confidential Supplier Compliance Restricted",
        message = "Tax/VAT PINs, company registration numbers, CSD identifiers, bank references, and compliance certificates are restricted to Procurement, Finance, Compliance, Audit, and Management roles.",
        containerColor = WarningContainer,
        contentColor = WarningAmber
    )
}

fun formatEpochMillis(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))
