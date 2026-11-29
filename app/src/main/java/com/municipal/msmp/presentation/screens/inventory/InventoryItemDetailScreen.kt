package com.municipal.msmp.presentation.screens.inventory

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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import com.municipal.msmp.domain.model.AddSupplierLinkInput
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.UpdateReorderLevelInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryItemDetailScreen(
    viewModel: InventoryItemDetailViewModel,
    onNavigateBack: () -> Unit,
    onOpenEditItem: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showMovementDialog by remember { mutableStateOf(false) }
    var showReorderDialog by remember { mutableStateOf(false) }
    var showSupplierDialog by remember { mutableStateOf(false) }

    val detail = uiState.detail

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.summary?.itemCode ?: "Inventory Item Detail",
                onNavigateBack = onNavigateBack,
                actions = {
                    if (detail != null && uiState.canManageRegister) {
                        IconButton(onClick = { onOpenEditItem(detail.summary.itemId) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit Item")
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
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
                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Inventory Updated",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionError?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Blocked",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (detail == null) {
                    MsmpCard {
                        Text("Inventory item not found.", color = ErrorRed)
                    }
                } else {
                    val s = detail.summary
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${s.itemCode} · ${s.name}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${s.categoryName} · ${s.departmentName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            InventoryStatusBadge(s.status)
                        }
                        Text(
                            text = s.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            InventoryTagChip(
                                label = "On Hand: ${InventoryPolicy.formatQuantity(s.quantityOnHand, s.unitOfMeasurement)}",
                                backgroundColor = AccentBlueSurface,
                                textColor = NavyPrimary
                            )
                            InventoryTagChip(
                                label = "Unit Cost: ${InventoryPolicy.formatCurrencyCents(s.unitCostCents)}",
                                backgroundColor = AccentBlueSurface,
                                textColor = NavyPrimary
                            )
                            InventoryTagChip(
                                label = "Stock Value: ${InventoryPolicy.formatCurrencyCents(s.totalValueCents)}",
                                backgroundColor = AccentBlueSurface,
                                textColor = NavyPrimary
                            )
                            ReorderSeverityBadge(s.alertSeverity)
                        }
                        Text(
                            text = "Storage Location: ${s.storageLocationName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.canRecordMovements) {
                            MsmpPrimaryButton(
                                text = "Record Stock Movement",
                                onClick = { showMovementDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (uiState.canConfigureReorder) {
                            MsmpOutlinedButton(
                                text = "Reorder Thresholds",
                                onClick = { showReorderDialog = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Reorder Thresholds & Supplier Links (Batch 16 Prep)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (uiState.canConfigureReorder) {
                                TextButton(onClick = { showSupplierDialog = true }) {
                                    Text("+ Link Supplier")
                                }
                            }
                        }
                        val cfg = detail.reorderConfig
                        if (cfg != null) {
                            Text(
                                text = "Minimum: ${InventoryPolicy.formatQuantity(cfg.minimumLevel, s.unitOfMeasurement)} · Reorder Point: ${InventoryPolicy.formatQuantity(cfg.reorderPoint, s.unitOfMeasurement)} · Target Max: ${InventoryPolicy.formatQuantity(cfg.targetMaxLevel, s.unitOfMeasurement)} · Rec Qty: ${InventoryPolicy.formatQuantity(cfg.recommendedReorderQty, s.unitOfMeasurement)} · Lead Time: ${cfg.leadTimeDays}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            Text(
                                text = "Reorder point: ${InventoryPolicy.formatQuantity(s.reorderLevel, s.unitOfMeasurement)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        if (detail.supplierLinks.isEmpty()) {
                            Text(
                                text = "No suppliers linked yet.",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        } else {
                            detail.supplierLinks.forEach { link ->
                                Text(
                                    text = "${if (link.isPreferred) "[Preferred] " else ""}${link.supplierName} (${link.supplierCode}) · Quoted ${InventoryPolicy.formatCurrencyCents(link.quotedUnitCostCents)} · ${link.leadTimeDays}d · ${link.contactPhone}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Stock Movement History (${detail.movements.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    if (detail.movements.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No movements recorded for this item yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    } else {
                        detail.movements.forEach { mov ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = mov.movementReference,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    StockMovementTypeBadge(mov.movementType)
                                }
                                Text(
                                    text = "Qty: ${InventoryPolicy.formatQuantity(mov.quantity, mov.unitOfMeasurement)} · Balance: ${mov.quantityBefore} -> ${mov.quantityAfter}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (mov.sourceLocationName != null || mov.destinationLocationName != null) {
                                    Text(
                                        text = "Locations: ${mov.sourceLocationName ?: "External"} -> ${mov.destinationLocationName ?: "Issued Out"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                }
                                if (mov.linkedMaintenanceReference != null) {
                                    Text(
                                        text = "Maintenance Link: ${mov.linkedMaintenanceReference}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary
                                    )
                                }
                                Text(
                                    text = "${mov.reason} · ${mov.responsibleEmployeeName} · ${formatInventoryTimestamp(mov.recordedAtEpochMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Text(
                        text = "Audit Trail (${detail.audits.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                    detail.audits.forEach { audit ->
                        MsmpCard {
                            Text(
                                text = "${audit.actionType} · ${audit.actorName} (${audit.actorRoleCode})",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = audit.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = formatInventoryTimestamp(audit.createdAtEpochMillis),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMovementDialog && detail != null) {
        RecordStockMovementDialog(
            items = uiState.allItems,
            preselectedItemId = detail.summary.itemId,
            locations = uiState.locations,
            maintenanceRequests = uiState.maintenanceRequests,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showMovementDialog = false },
            onSubmit = { input ->
                viewModel.recordMovement(input) { showMovementDialog = false }
            }
        )
    }

    if (showReorderDialog && detail != null) {
        ReorderConfigDialog(
            itemId = detail.summary.itemId,
            initialMin = detail.reorderConfig?.minimumLevel ?: 0.0,
            initialReorder = detail.reorderConfig?.reorderPoint ?: detail.summary.reorderLevel,
            initialMax = detail.reorderConfig?.targetMaxLevel ?: (detail.summary.reorderLevel * 2.0).coerceAtLeast(10.0),
            initialRecQty = detail.reorderConfig?.recommendedReorderQty ?: 20.0,
            initialLeadDays = detail.reorderConfig?.leadTimeDays ?: 7,
            initialAutoFlag = detail.reorderConfig?.autoFlagForProcurement ?: true,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showReorderDialog = false },
            onSubmit = { input ->
                viewModel.updateReorderLevel(input) { showReorderDialog = false }
            }
        )
    }

    if (showSupplierDialog && detail != null) {
        AddSupplierLinkDialog(
            itemId = detail.summary.itemId,
            defaultCostCents = detail.summary.unitCostCents,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showSupplierDialog = false },
            onSubmit = { input ->
                viewModel.addSupplierLink(input) { showSupplierDialog = false }
            }
        )
    }
}

@Composable
private fun ReorderConfigDialog(
    itemId: Long,
    initialMin: Double,
    initialReorder: Double,
    initialMax: Double,
    initialRecQty: Double,
    initialLeadDays: Int,
    initialAutoFlag: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (UpdateReorderLevelInput) -> Unit
) {
    var minText by remember { mutableStateOf(initialMin.toString()) }
    var reorderText by remember { mutableStateOf(initialReorder.toString()) }
    var maxText by remember { mutableStateOf(initialMax.toString()) }
    var recQtyText by remember { mutableStateOf(initialRecQty.toString()) }
    var leadText by remember { mutableStateOf(initialLeadDays.toString()) }
    var autoFlag by remember { mutableStateOf(initialAutoFlag) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Reorder Thresholds", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                err?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                MsmpTextField(minText, { minText = it }, "Minimum Level", null, keyboardType = KeyboardType.Decimal)
                MsmpTextField(reorderText, { reorderText = it }, "Reorder Point *", null, keyboardType = KeyboardType.Decimal)
                MsmpTextField(maxText, { maxText = it }, "Target Max Level *", null, keyboardType = KeyboardType.Decimal)
                MsmpTextField(recQtyText, { recQtyText = it }, "Recommended Reorder Qty *", null, keyboardType = KeyboardType.Decimal)
                MsmpTextField(leadText, { leadText = it }, "Lead Time (Days) *", null, keyboardType = KeyboardType.Number)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = autoFlag, onCheckedChange = { autoFlag = it })
                    Text("Flag automatically for Batch 16 Procurement", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val minV = minText.toDoubleOrNull()
                    val reoV = reorderText.toDoubleOrNull()
                    val maxV = maxText.toDoubleOrNull()
                    val recV = recQtyText.toDoubleOrNull()
                    val leadV = leadText.toIntOrNull()
                    if (minV == null || reoV == null || maxV == null || recV == null || leadV == null) {
                        err = "Enter valid numeric values for all threshold fields."
                        return@TextButton
                    }
                    onSubmit(
                        UpdateReorderLevelInput(
                            itemId = itemId,
                            minimumLevel = minV,
                            reorderPoint = reoV,
                            targetMaxLevel = maxV,
                            recommendedReorderQty = recV,
                            leadTimeDays = leadV,
                            autoFlagForProcurement = autoFlag
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddSupplierLinkDialog(
    itemId: Long,
    defaultCostCents: Long,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (AddSupplierLinkInput) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var costRands by remember { mutableStateOf(String.format(java.util.Locale.US, "%.2f", defaultCostCents / 100.0)) }
    var leadDays by remember { mutableStateOf("7") }
    var preferred by remember { mutableStateOf(true) }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Link Supplier for Batch 16 Prep", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                err?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                MsmpTextField(code, { code = it }, "Supplier Code *", null)
                MsmpTextField(name, { name = it }, "Supplier Name *", null)
                MsmpTextField(sku, { sku = it }, "Supplier SKU (Optional)", null)
                MsmpTextField(phone, { phone = it }, "Contact Phone *", null, keyboardType = KeyboardType.Phone)
                MsmpTextField(email, { email = it }, "Contact Email (Optional)", null)
                MsmpTextField(costRands, { costRands = it }, "Quoted Unit Cost (R) *", null, keyboardType = KeyboardType.Decimal)
                MsmpTextField(leadDays, { leadDays = it }, "Lead Time (Days) *", null, keyboardType = KeyboardType.Number)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = preferred, onCheckedChange = { preferred = it })
                    Text("Set as preferred supplier", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val cost = costRands.toDoubleOrNull()
                    val days = leadDays.toIntOrNull()
                    if (cost == null || cost < 0.0 || days == null || days < 1) {
                        err = "Enter valid unit cost and lead time (>= 1 day)."
                        return@TextButton
                    }
                    onSubmit(
                        AddSupplierLinkInput(
                            itemId = itemId,
                            supplierCode = code,
                            supplierName = name,
                            supplierSku = sku.trim().takeIf { it.isNotEmpty() },
                            contactPhone = phone,
                            contactEmail = email.trim().takeIf { it.isNotEmpty() },
                            quotedUnitCostCents = (cost * 100.0).roundToLong(),
                            leadTimeDays = days,
                            isPreferred = preferred
                        )
                    )
                }
            ) { Text("Link Supplier") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
