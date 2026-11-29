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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.PurchaseOrderStatus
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
import java.util.Locale
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PurchaseOrderDetailScreen(
    viewModel: PurchaseOrderDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAuthoriseDialog by remember { mutableStateOf(false) }
    var showGoodsReceiptDialog by remember { mutableStateOf(false) }
    var showFinanceHandoffDialog by remember { mutableStateOf(false) }

    val receiptDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.stageReceiptEvidence(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = uiState.order?.poNumber ?: "Purchase Order",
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
                        title = "Purchase Order Updated",
                        message = uiState.feedbackMessage!!,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Notice",
                        message = uiState.errorMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.order == null || uiState.actor == null) {
                    MsmpCard {
                        Text("Purchase Order not found.", color = TextSecondary)
                    }
                } else {
                    val po = uiState.order!!
                    val actor = uiState.actor!!
                    val isSelfRequester = ProcurementPolicy.isProhibitedSelfApproval(
                        actor.userId,
                        po.requesterUserId
                    )

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${po.poNumber} · ${po.supplierName}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${po.requestReference} · ${po.requestTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            PurchaseOrderStatusBadge(po.poStatus)
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProcurementTagChip(
                                label = "PO Total: ${ProcurementPolicy.formatCurrencyCents(po.totalAmountCents)}",
                                backgroundColor = AccentBlueSurface,
                                textColor = NavyPrimary
                            )
                            ProcurementTagChip(
                                label = "Accepted Value: ${ProcurementPolicy.formatCurrencyCents(po.acceptedDeliveryValueCents)}",
                                backgroundColor = SuccessContainer,
                                textColor = SuccessGreen
                            )
                            FinanceHandoffBadge(po.financeHandoffStatus)
                        }
                        Text("Delivery Address: ${po.deliveryAddress}", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "Order Date: ${LocalDate.ofEpochDay(po.orderDateEpochDay)} · Expected: ${LocalDate.ofEpochDay(po.expectedDeliveryEpochDay)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text("Payment Terms: ${po.paymentTerms}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Prepared By: ${po.createdByName} · Authorised By: ${po.authorisedByName ?: "Pending Authorisation"}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }

                    if (isSelfRequester && po.poStatus == PurchaseOrderStatus.DRAFT_PENDING_APPROVAL) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Segregation of Duties",
                            message = "The original procurement requester cannot authorise this Purchase Order.",
                            containerColor = WarningContainer,
                            contentColor = WarningAmber
                        )
                    }

                    // Actions card
                    MsmpCard {
                        Text(
                            text = "Order & Delivery Controls",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (po.poStatus == PurchaseOrderStatus.DRAFT_PENDING_APPROVAL &&
                            ProcurementPolicy.canAuthorisePurchaseOrder(actor.roleCodes, actor.userId, po.requesterUserId)
                        ) {
                            MsmpPrimaryButton(
                                text = "Authorise & Issue Purchase Order",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showAuthoriseDialog = true
                                }
                            )
                        }
                        if ((po.poStatus == PurchaseOrderStatus.ORDERED || po.poStatus == PurchaseOrderStatus.PARTIALLY_DELIVERED) &&
                            ProcurementPolicy.canRecordGoodsReceipt(actor.roleCodes)
                        ) {
                            MsmpPrimaryButton(
                                text = "Record Goods Receipt (GRN)",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showGoodsReceiptDialog = true
                                }
                            )
                        }
                        if ((po.poStatus == PurchaseOrderStatus.PARTIALLY_DELIVERED || po.poStatus == PurchaseOrderStatus.COMPLETED) &&
                            po.acceptedDeliveryValueCents > 0L &&
                            po.financeHandoffStatus != FinanceHandoffStatus.PREPARED_FOR_FINANCE &&
                            ProcurementPolicy.canPrepareFinanceHandoff(actor.roleCodes)
                        ) {
                            MsmpOutlinedButton(
                                text = "Prepare Accepted Invoice for Batch 9 Finance",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showFinanceHandoffDialog = true
                                }
                            )
                        }
                        if (po.financeHandoffStatus == FinanceHandoffStatus.PREPARED_FOR_FINANCE) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "Prepared for Batch 9 Finance (${po.supplierInvoiceNumber ?: "Recorded"})",
                                message = "Amount: ${ProcurementPolicy.formatCurrencyCents(po.supplierInvoiceAmountCents ?: 0L)} · Finance Audit Ref: #FIN-AUD-${po.financeAuditId ?: 0} · ${po.financeNotes ?: ""}",
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                    }

                    // Line items
                    MsmpCard {
                        Text(
                            text = "Order Line Items & Receipt Progress (${po.items.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        po.items.forEach { item ->
                            HorizontalDivider()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(item.description, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(ProcurementPolicy.formatCurrencyCents(item.lineTotalCents), fontWeight = FontWeight.Bold, color = NavyPrimary)
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ProcurementTagChip(label = "Ordered: ${ProcurementPolicy.formatQuantity(item.orderedQuantity, item.unitOfMeasurement)}")
                                    ProcurementTagChip(
                                        label = "Accepted: ${ProcurementPolicy.formatQuantity(item.receivedAcceptedQuantity, item.unitOfMeasurement)}",
                                        backgroundColor = SuccessContainer,
                                        textColor = SuccessGreen
                                    )
                                    if (item.damagedQuantity > 0.0) {
                                        ProcurementTagChip(
                                            label = "Damaged: ${ProcurementPolicy.formatQuantity(item.damagedQuantity, item.unitOfMeasurement)}",
                                            backgroundColor = ErrorContainer,
                                            textColor = ErrorRed
                                        )
                                    }
                                    ProcurementTagChip(label = "Remaining: ${ProcurementPolicy.formatQuantity(item.remainingQuantity, item.unitOfMeasurement)}")
                                    if (item.inventoryItemId != null) {
                                        ProcurementTagChip(
                                            label = "Batch 14 Stores Item #${item.inventoryItemId}",
                                            backgroundColor = AccentBlueSurface,
                                            textColor = NavyPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Goods Receipt History
                    MsmpCard {
                        Text(
                            text = "Goods Receipt History (${po.goodsReceipts.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (po.goodsReceipts.isEmpty()) {
                            Text("No deliveries recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        } else {
                            po.goodsReceipts.forEach { grn ->
                                HorizontalDivider()
                                Text(
                                    text = "${grn.receiptReference} · DN: ${grn.deliveryNoteReference} · ${grn.overallCondition}",
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Received by ${grn.receivingOfficerName} on ${LocalDate.ofEpochDay(grn.receivedDateEpochDay)} · Inventory lines updated: ${grn.inventoryUpdatedCount}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Text(grn.notes, style = MaterialTheme.typography.bodySmall)
                                grn.items.forEach { gItem ->
                                    Text(
                                        text = "  • ${gItem.description}: Recv ${gItem.receivedQuantity}, Accepted ${gItem.acceptedQuantity}, Damaged ${gItem.damagedQuantity}, Missing ${gItem.missingQuantity}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAuthoriseDialog) {
        var comments by remember { mutableStateOf("Authorised against approved requisition & budget.") }
        AlertDialog(
            onDismissRequest = { showAuthoriseDialog = false },
            title = { Text("Authorise & Issue Purchase Order", fontWeight = FontWeight.Bold) },
            text = {
                ProcurementInputField(comments, { comments = it }, "Authorisation Comments *", singleLine = false, minLines = 2)
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.authorisePurchaseOrder(comments) {
                            showAuthoriseDialog = false
                        }
                    }
                ) { Text("Authorise & Issue") }
            },
            dismissButton = {
                TextButton(onClick = { showAuthoriseDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showGoodsReceiptDialog && uiState.order != null) {
        val po = uiState.order!!
        var deliveryNote by remember { mutableStateOf("DN-") }
        var condition by remember { mutableStateOf("PARTIAL_OR_GOOD") }
        var notes by remember { mutableStateOf("") }

        val acceptedMap = remember(po.purchaseOrderId) {
            mutableStateMapOf<Long, String>().apply {
                po.items.forEach { put(it.poItemId, if (it.remainingQuantity % 1.0 == 0.0) it.remainingQuantity.toLong().toString() else it.remainingQuantity.toString()) }
            }
        }
        val damagedMap = remember(po.purchaseOrderId) {
            mutableStateMapOf<Long, String>().apply {
                po.items.forEach { put(it.poItemId, "0") }
            }
        }
        val missingMap = remember(po.purchaseOrderId) {
            mutableStateMapOf<Long, String>().apply {
                po.items.forEach { put(it.poItemId, "0") }
            }
        }

        AlertDialog(
            onDismissRequest = { showGoodsReceiptDialog = false },
            title = { Text("Record Goods Receipt (${po.poNumber})", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Only ACCEPTED quantities are posted into Batch 14 Inventory.",
                        style = MaterialTheme.typography.labelSmall,
                        color = NavyPrimary
                    )
                    ProcurementInputField(deliveryNote, { deliveryNote = it }, "Supplier Delivery Note Ref *")
                    ProcurementInputField(condition, { condition = it }, "Overall Delivery Condition *")
                    ProcurementInputField(notes, { notes = it }, "Inspection Notes *", singleLine = false, minLines = 2)

                    OutlinedButton(
                        onClick = { receiptDocPicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Text(uiState.stagedReceiptEvidence?.fileName ?: "Attach Delivery Note / Photo")
                    }

                    po.items.filter { it.remainingQuantity > 0.0 }.forEach { item ->
                        HorizontalDivider()
                        Text(
                            text = "${item.description} (Remaining: ${ProcurementPolicy.formatQuantity(item.remainingQuantity, item.unitOfMeasurement)})",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ProcurementInputField(
                                value = acceptedMap[item.poItemId] ?: "0",
                                onValueChange = { acceptedMap[item.poItemId] = it },
                                label = "Accepted",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Decimal
                            )
                            ProcurementInputField(
                                value = damagedMap[item.poItemId] ?: "0",
                                onValueChange = { damagedMap[item.poItemId] = it },
                                label = "Damaged",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Decimal
                            )
                            ProcurementInputField(
                                value = missingMap[item.poItemId] ?: "0",
                                onValueChange = { missingMap[item.poItemId] = it },
                                label = "Missing",
                                modifier = Modifier.weight(1f),
                                keyboardType = KeyboardType.Decimal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        val lines = po.items.filter { it.remainingQuantity > 0.0 }.map { item ->
                            val acc = acceptedMap[item.poItemId]?.toDoubleOrNull() ?: 0.0
                            val dmg = damagedMap[item.poItemId]?.toDoubleOrNull() ?: 0.0
                            val mis = missingMap[item.poItemId]?.toDoubleOrNull() ?: 0.0
                            GoodsReceiptLineInput(
                                purchaseOrderItemId = item.poItemId,
                                receivedQuantity = acc + dmg,
                                acceptedQuantity = acc,
                                damagedQuantity = dmg,
                                missingQuantity = mis
                            )
                        }
                        viewModel.recordGoodsReceipt(deliveryNote, condition, notes, lines) {
                            showGoodsReceiptDialog = false
                        }
                    }
                ) { Text("Post Receipt") }
            },
            dismissButton = {
                TextButton(onClick = { showGoodsReceiptDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showFinanceHandoffDialog && uiState.order != null) {
        val po = uiState.order!!
        var invoiceNo by remember { mutableStateOf("INV-") }
        var amountRands by remember {
            mutableStateOf(String.format(Locale.US, "%.2f", po.acceptedDeliveryValueCents / 100.0))
        }
        var finNotes by remember { mutableStateOf("3-way matched PO, GRN & Supplier Invoice.") }

        AlertDialog(
            onDismissRequest = { showFinanceHandoffDialog = false },
            title = { Text("Prepare for Batch 9 Finance", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Max Payable (Accepted Goods): ${ProcurementPolicy.formatCurrencyCents(po.acceptedDeliveryValueCents)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    ProcurementInputField(invoiceNo, { invoiceNo = it }, "Supplier Invoice Number *")
                    ProcurementInputField(amountRands, { amountRands = it }, "Invoice Amount (ZAR) *", keyboardType = KeyboardType.Decimal)
                    ProcurementInputField(finNotes, { finNotes = it }, "Finance Verification Notes", singleLine = false, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        val cents = ((amountRands.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
                        viewModel.prepareForFinance(invoiceNo, cents, finNotes) {
                            showFinanceHandoffDialog = false
                        }
                    }
                ) { Text("Hand Off to Finance") }
            },
            dismissButton = {
                TextButton(onClick = { showFinanceHandoffDialog = false }) { Text("Cancel") }
            }
        )
    }
}
