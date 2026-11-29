package com.municipal.msmp.presentation.screens.procurement

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.SupplierQuotationSummary
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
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
import java.time.LocalDate
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProcurementRequestDetailScreen(
    viewModel: ProcurementRequestDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenPurchaseOrder: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showApprovalDialog by remember { mutableStateOf(false) }
    var showQuotationDialog by remember { mutableStateOf(false) }
    var evaluatingQuotation by remember { mutableStateOf<SupplierQuotationSummary?>(null) }
    var awardingQuotation by remember { mutableStateOf<SupplierQuotationSummary?>(null) }
    var showCreatePoDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    val quoteDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.stageQuotationDocument(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = uiState.detail?.summary?.requestReference ?: "Procurement Request",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.feedbackMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Workflow Updated",
                        message = uiState.feedbackMessage!!,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Rule / Validation Notice",
                        message = uiState.errorMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.detail == null || uiState.actor == null) {
                    MsmpCard {
                        Text("Procurement request not found.", color = TextSecondary)
                    }
                } else {
                    val detail = uiState.detail!!
                    val summary = detail.summary
                    val actor = uiState.actor!!
                    val isSelfRequester = ProcurementPolicy.isProhibitedSelfApproval(
                        actor.userId,
                        summary.requestedByUserId
                    )

                    // Header summary card
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${summary.requestReference} · ${summary.departmentName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            ProcurementWorkflowBadge(summary.workflowStatus)
                        }
                        Text(summary.description, style = MaterialTheme.typography.bodyMedium)
                        Text("Motivation: ${summary.motivation}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProcurementTagChip(
                                label = "Estimated: ${ProcurementPolicy.formatCurrencyCents(summary.estimatedTotalCents)}",
                                backgroundColor = AccentBlueSurface,
                                textColor = NavyPrimary
                            )
                            ProcurementTagChip(label = "Requester: ${summary.requesterName}")
                            ProcurementTagChip(label = "Required: ${LocalDate.ofEpochDay(summary.requiredDateEpochDay)}")
                            if (!detail.evidenceFileName.isNullOrBlank()) {
                                ProcurementTagChip(label = "Evidence: ${detail.evidenceFileName}")
                            }
                        }
                        if (!detail.awardJustification.isNullOrBlank()) {
                            Text(
                                text = "Award Basis: ${detail.awardJustification}",
                                style = MaterialTheme.typography.bodySmall,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (!detail.rejectionOrCancelReason.isNullOrBlank()) {
                            Text(
                                text = "Rejection / Cancel Reason: ${detail.rejectionOrCancelReason}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRed
                            )
                        }
                    }

                    if (isSelfRequester && (
                            summary.workflowStatus == ProcurementWorkflowStatus.SUBMITTED ||
                                summary.workflowStatus == ProcurementWorkflowStatus.UNDER_REVIEW ||
                                summary.workflowStatus == ProcurementWorkflowStatus.EVALUATION
                            )
                    ) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Segregation of Duties (Self-Approval Blocked)",
                            message = "You submitted this request (${summary.requesterName}). An independent Finance Officer, Department Manager, Administrator, or another Procurement Officer must approve or award it.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    // Contextual Workflow Actions
                    MsmpCard {
                        Text(
                            text = "Workflow Actions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        when (summary.workflowStatus) {
                            ProcurementWorkflowStatus.DRAFT -> {
                                if (ProcurementPolicy.canSubmitProcurementRequest(actor.roleCodes)) {
                                    MsmpPrimaryButton(
                                        text = "Submit Request for Approval",
                                        onClick = {
                                            viewModel.clearFeedback()
                                            viewModel.submitDraft()
                                        }
                                    )
                                }
                            }
                            ProcurementWorkflowStatus.SUBMITTED, ProcurementWorkflowStatus.UNDER_REVIEW -> {
                                if (ProcurementPolicy.canApproveProcurementRequest(
                                        actor.roleCodes,
                                        actor.userId,
                                        summary.requestedByUserId
                                    )
                                ) {
                                    MsmpPrimaryButton(
                                        text = "Record Approval / Review Decision",
                                        onClick = {
                                            viewModel.clearFeedback()
                                            showApprovalDialog = true
                                        }
                                    )
                                }
                            }
                            ProcurementWorkflowStatus.APPROVED -> {
                                if (ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes)) {
                                    MsmpPrimaryButton(
                                        text = "Issue Request for Quotation (RFQ)",
                                        onClick = {
                                            viewModel.clearFeedback()
                                            viewModel.openRfq("Issued RFQ to approved municipal supplier panel.")
                                        }
                                    )
                                }
                            }
                            ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION, ProcurementWorkflowStatus.EVALUATION -> {
                                if (ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes)) {
                                    MsmpPrimaryButton(
                                        text = "Record Supplier Quotation",
                                        onClick = {
                                            viewModel.clearFeedback()
                                            showQuotationDialog = true
                                        }
                                    )
                                }
                            }
                            ProcurementWorkflowStatus.AWARDED -> {
                                if (ProcurementPolicy.canCreatePurchaseOrder(actor.roleCodes) && detail.purchaseOrders.isEmpty()) {
                                    MsmpPrimaryButton(
                                        text = "Generate Purchase Order (PO)",
                                        onClick = {
                                            viewModel.clearFeedback()
                                            showCreatePoDialog = true
                                        }
                                    )
                                }
                            }
                            else -> Unit
                        }

                        if (!summary.workflowStatus.isTerminal &&
                            summary.workflowStatus != ProcurementWorkflowStatus.ORDERED &&
                            summary.workflowStatus != ProcurementWorkflowStatus.PARTIALLY_DELIVERED &&
                            (ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes) ||
                                (isSelfRequester && summary.workflowStatus == ProcurementWorkflowStatus.DRAFT))
                        ) {
                            MsmpOutlinedButton(
                                text = "Cancel Request",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showCancelDialog = true
                                }
                            )
                        }
                    }

                    // Line Items
                    MsmpCard {
                        Text(
                            text = "Requested Items & Services (${detail.items.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        detail.items.forEach { item ->
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.description,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "${ProcurementPolicy.formatQuantity(item.quantity, item.unitOfMeasurement)} × ${ProcurementPolicy.formatCurrencyCents(item.estimatedUnitCostCents)}" +
                                            if (item.inventoryItemId != null) " · Linked to Stores Item #${item.inventoryItemId}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = ProcurementPolicy.formatCurrencyCents(item.estimatedLineTotalCents),
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }

                    // Weighted Quotations Comparison
                    MsmpCard {
                        Text(
                            text = "Quotations & Weighted Evaluation (${detail.quotations.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Criteria weights: Price 40% · Compliance 25% · Technical/Quality 20% · Delivery 15%. Mandatory compliance & criteria scoring required before award.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        if (detail.quotations.isEmpty()) {
                            Text("No supplier quotations recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            detail.quotations.forEach { q ->
                                HorizontalDivider()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${q.supplierName} (${q.quotationReference})",
                                                fontWeight = FontWeight.Bold,
                                                color = NavyPrimary
                                            )
                                            Text(
                                                text = "Quote Total: ${ProcurementPolicy.formatCurrencyCents(q.quotedTotalCents)} · Lead: ${q.deliveryLeadDays}d · Supplier: ${q.supplierStatus.displayLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        ProcurementTagChip(label = q.evaluationStatus.displayLabel)
                                    }

                                    val eval = q.latestEvaluation
                                    if (eval == null) {
                                        Text(
                                            text = "Not yet evaluated — cannot auto-select on price alone.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarningAmber
                                        )
                                    } else {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            ProcurementTagChip(
                                                label = "Weighted Score: ${eval.totalWeightedScore}/100",
                                                backgroundColor = if (eval.meetsMandatoryCompliance) SuccessContainer else ErrorContainer,
                                                textColor = if (eval.meetsMandatoryCompliance) SuccessGreen else ErrorRed
                                            )
                                            ProcurementTagChip(label = "P:${eval.priceScore} C:${eval.complianceScore} T:${eval.technicalQualityScore} D:${eval.deliveryScore}")
                                            if (eval.isRecommendedAward) {
                                                ProcurementTagChip(
                                                    label = "Recommended",
                                                    backgroundColor = AccentBlueSurface,
                                                    textColor = NavyPrimary
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Evaluation Notes (${eval.evaluatorName}): ${eval.evaluationNotes}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }

                                    if (summary.workflowStatus == ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION ||
                                        summary.workflowStatus == ProcurementWorkflowStatus.EVALUATION
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (ProcurementPolicy.canEvaluateQuotations(actor.roleCodes)) {
                                                MsmpOutlinedButton(
                                                    text = if (eval == null) "Evaluate Criteria" else "Re-Evaluate",
                                                    onClick = {
                                                        viewModel.clearFeedback()
                                                        evaluatingQuotation = q
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (summary.workflowStatus == ProcurementWorkflowStatus.EVALUATION &&
                                                eval != null &&
                                                eval.meetsMandatoryCompliance &&
                                                q.supplierStatus.isEligibleForQuotationAndAward &&
                                                ProcurementPolicy.canAwardRequest(
                                                    actor.roleCodes,
                                                    actor.userId,
                                                    summary.requestedByUserId
                                                )
                                            ) {
                                                MsmpPrimaryButton(
                                                    text = "Award Request",
                                                    onClick = {
                                                        viewModel.clearFeedback()
                                                        awardingQuotation = q
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Linked Purchase Orders
                    if (detail.purchaseOrders.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Linked Purchase Orders (${detail.purchaseOrders.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.purchaseOrders.forEach { po ->
                                PurchaseOrderCard(
                                    order = po,
                                    onClick = { onOpenPurchaseOrder(po.purchaseOrderId) }
                                )
                            }
                        }
                    }

                    // Approvals & Workflow Audit Trail
                    MsmpCard {
                        Text(
                            text = "Approval History & Workflow Audit Trail",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        detail.approvals.forEach { app ->
                            HorizontalDivider()
                            Text(
                                text = "${app.approvalStage.displayLabel} · ${app.decision.displayLabel} by ${app.approverName} (${app.approverRoleCode})",
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.bodySmall,
                                color = NavyPrimary
                            )
                            Text(app.comments, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        detail.statusHistory.forEach { h ->
                            HorizontalDivider()
                            Text(
                                text = "${h.previousStatus ?: "NEW"} -> ${h.newStatus} · ${h.changedByName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${h.changeReason} · ${formatEpochMillis(h.changedAtEpochMillis)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

    if (showApprovalDialog) {
        var stage by remember { mutableStateOf(ProcurementApprovalStage.DEPARTMENT_REVIEW) }
        var stageExp by remember { mutableStateOf(false) }
        var decision by remember { mutableStateOf(ApprovalDecision.APPROVED) }
        var decExp by remember { mutableStateOf(false) }
        var comments by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showApprovalDialog = false },
            title = { Text("Record Approval Decision", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(expanded = stageExp, onExpandedChange = { stageExp = !stageExp }) {
                        OutlinedTextField(
                            value = stage.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Approval Stage") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(stageExp) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = stageExp, onDismissRequest = { stageExp = false }) {
                            listOf(
                                ProcurementApprovalStage.DEPARTMENT_REVIEW,
                                ProcurementApprovalStage.FINANCE_BUDGET_CHECK
                            ).forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.displayLabel) },
                                    onClick = { stage = opt; stageExp = false }
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(expanded = decExp, onExpandedChange = { decExp = !decExp }) {
                        OutlinedTextField(
                            value = decision.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Decision") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(decExp) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = decExp, onDismissRequest = { decExp = false }) {
                            ApprovalDecision.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.displayLabel) },
                                    onClick = { decision = opt; decExp = false }
                                )
                            }
                        }
                    }
                    ProcurementInputField(comments, { comments = it }, "Decision Comments *", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.recordApproval(stage, decision, comments) {
                            showApprovalDialog = false
                        }
                    }
                ) { Text("Record") }
            },
            dismissButton = {
                TextButton(onClick = { showApprovalDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showQuotationDialog) {
        var selectedSupplier by remember { mutableStateOf(uiState.activeSuppliers.firstOrNull()) }
        var supExp by remember { mutableStateOf(false) }
        var quoteRef by remember { mutableStateOf("QTN-") }
        var totalRands by remember { mutableStateOf("") }
        var leadDays by remember { mutableStateOf("7") }
        var warranty by remember { mutableStateOf("12-month standard warranty") }
        var complianceNotes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showQuotationDialog = false },
            title = { Text("Record Supplier Quotation", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(expanded = supExp, onExpandedChange = { supExp = !supExp }) {
                        OutlinedTextField(
                            value = selectedSupplier?.let { "${it.supplierCode} · ${it.name}" } ?: "No eligible suppliers",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Supplier") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(supExp) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(expanded = supExp, onDismissRequest = { supExp = false }) {
                            uiState.activeSuppliers.forEach { sup ->
                                DropdownMenuItem(
                                    text = { Text("${sup.supplierCode} · ${sup.name} (${sup.status.displayLabel})") },
                                    onClick = { selectedSupplier = sup; supExp = false }
                                )
                            }
                        }
                    }
                    ProcurementInputField(quoteRef, { quoteRef = it }, "Quotation Reference *")
                    ProcurementInputField(totalRands, { totalRands = it }, "Quoted Total (ZAR) *", keyboardType = KeyboardType.Decimal)
                    ProcurementInputField(leadDays, { leadDays = it }, "Delivery Lead Days *", keyboardType = KeyboardType.Number)
                    ProcurementInputField(warranty, { warranty = it }, "Warranty Terms")
                    ProcurementInputField(complianceNotes, { complianceNotes = it }, "Compliance / Spec Notes", singleLine = false, minLines = 2)
                    OutlinedButton(
                        onClick = { quoteDocPicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Text(uiState.stagedQuotationFile?.fileName ?: "Attach Quotation Document")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting && selectedSupplier != null,
                    onClick = {
                        val cents = ((totalRands.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
                        val days = leadDays.toIntOrNull() ?: -1
                        selectedSupplier?.let { sup ->
                            viewModel.recordQuotation(
                                supplierId = sup.supplierId,
                                quotationReference = quoteRef,
                                deliveryLeadDays = days,
                                validUntilEpochDay = LocalDate.now().plusDays(30).toEpochDay(),
                                warrantyTerms = warranty,
                                complianceNotes = complianceNotes,
                                quotedTotalCents = cents
                            ) {
                                showQuotationDialog = false
                            }
                        }
                    }
                ) { Text("Save Quote") }
            },
            dismissButton = {
                TextButton(onClick = { showQuotationDialog = false }) { Text("Cancel") }
            }
        )
    }

    evaluatingQuotation?.let { quote ->
        var priceScore by remember { mutableStateOf("80") }
        var complianceScore by remember { mutableStateOf("90") }
        var techScore by remember { mutableStateOf("85") }
        var deliveryScore by remember { mutableStateOf("85") }
        var meetsCompliance by remember { mutableStateOf(quote.supplierStatus.isEligibleForQuotationAndAward) }
        var recommend by remember { mutableStateOf(true) }
        var notes by remember { mutableStateOf("") }

        val previewWeighted = ProcurementPolicy.calculateWeightedScore(
            priceScore.toIntOrNull() ?: 0,
            complianceScore.toIntOrNull() ?: 0,
            techScore.toIntOrNull() ?: 0,
            deliveryScore.toIntOrNull() ?: 0
        )

        AlertDialog(
            onDismissRequest = { evaluatingQuotation = null },
            title = { Text("Evaluate ${quote.quotationReference}", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${quote.supplierName} · Weighted Preview: $previewWeighted / 100",
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    ProcurementInputField(priceScore, { priceScore = it }, "Price Score (40%, 0-100)", keyboardType = KeyboardType.Number)
                    ProcurementInputField(complianceScore, { complianceScore = it }, "Compliance Score (25%, 0-100)", keyboardType = KeyboardType.Number)
                    ProcurementInputField(techScore, { techScore = it }, "Technical/Quality Score (20%, 0-100)", keyboardType = KeyboardType.Number)
                    ProcurementInputField(deliveryScore, { deliveryScore = it }, "Delivery Lead-Time Score (15%, 0-100)", keyboardType = KeyboardType.Number)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = meetsCompliance, onCheckedChange = { meetsCompliance = it })
                        Text("Meets mandatory CSD/Tax & technical specs")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = recommend, onCheckedChange = { recommend = it })
                        Text("Recommend for Award")
                    }
                    ProcurementInputField(notes, { notes = it }, "Evaluation Justification *", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.evaluateQuotation(
                            quotationId = quote.quotationId,
                            priceScore = priceScore.toIntOrNull() ?: -1,
                            complianceScore = complianceScore.toIntOrNull() ?: -1,
                            technicalQualityScore = techScore.toIntOrNull() ?: -1,
                            deliveryScore = deliveryScore.toIntOrNull() ?: -1,
                            meetsMandatoryCompliance = meetsCompliance,
                            evaluationNotes = notes,
                            recommendForAward = recommend
                        ) {
                            evaluatingQuotation = null
                        }
                    }
                ) { Text("Save Evaluation") }
            },
            dismissButton = {
                TextButton(onClick = { evaluatingQuotation = null }) { Text("Cancel") }
            }
        )
    }

    awardingQuotation?.let { quote ->
        var justification by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { awardingQuotation = null },
            title = { Text("Award to ${quote.supplierName}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Quotation ${quote.quotationReference} · Weighted Score: ${quote.latestEvaluation?.totalWeightedScore}/100 · Amount: ${ProcurementPolicy.formatCurrencyCents(quote.quotedTotalCents)}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    ProcurementInputField(justification, { justification = it }, "Award Justification *", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.awardToQuotation(quote.quotationId, justification) {
                            awardingQuotation = null
                        }
                    }
                ) { Text("Confirm Award") }
            },
            dismissButton = {
                TextButton(onClick = { awardingQuotation = null }) { Text("Cancel") }
            }
        )
    }

    if (showCreatePoDialog) {
        var deliveryAddress by remember { mutableStateOf("Municipal Central Stores · Depot 1") }
        var expectedDays by remember { mutableStateOf("7") }
        var paymentTerms by remember { mutableStateOf("30 Days from Verified Goods Receipt") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreatePoDialog = false },
            title = { Text("Generate Purchase Order", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProcurementInputField(deliveryAddress, { deliveryAddress = it }, "Municipal Delivery Address *")
                    ProcurementInputField(expectedDays, { expectedDays = it }, "Expected Delivery (Days)", keyboardType = KeyboardType.Number)
                    ProcurementInputField(paymentTerms, { paymentTerms = it }, "Payment Terms")
                    ProcurementInputField(notes, { notes = it }, "PO Instructions (Optional)", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        val days = expectedDays.toLongOrNull()?.coerceAtLeast(1L) ?: 7L
                        viewModel.createPurchaseOrder(
                            deliveryAddress = deliveryAddress,
                            expectedDeliveryEpochDay = LocalDate.now().plusDays(days).toEpochDay(),
                            paymentTerms = paymentTerms,
                            notes = notes
                        ) { poId ->
                            showCreatePoDialog = false
                            onOpenPurchaseOrder(poId)
                        }
                    }
                ) { Text("Create Draft PO") }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePoDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCancelDialog) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Procurement Request", fontWeight = FontWeight.Bold) },
            text = {
                ProcurementInputField(reason, { reason = it }, "Cancellation Reason *", singleLine = false, minLines = 2)
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.cancelRequest(reason) {
                            showCancelDialog = false
                        }
                    }
                ) { Text("Confirm Cancel") }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) { Text("Close") }
            }
        )
    }
}
