package com.municipal.msmp.presentation.screens.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.InventoryLocationOption
import com.municipal.msmp.domain.model.InventoryMaintenanceRefOption
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.ReorderAlertSeverity
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.StockRequestUrgency
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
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
import java.time.LocalDate
import java.util.Date

@Composable
fun InventoryTagChip(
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
fun InventoryStatusBadge(
    status: InventoryItemStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        InventoryItemStatus.ACTIVE -> SuccessContainer to SuccessGreen
        InventoryItemStatus.LOW_STOCK -> WarningContainer to WarningAmber
        InventoryItemStatus.OUT_OF_STOCK -> ErrorContainer to ErrorRed
        InventoryItemStatus.DISCONTINUED -> SurfaceVariantGrey to TextSecondary
    }
    InventoryTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun StockMovementTypeBadge(
    movementType: StockMovementType,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (movementType) {
        StockMovementType.RECEIPT,
        StockMovementType.RETURN,
        StockMovementType.ADJUSTMENT_IN -> SuccessContainer to SuccessGreen
        StockMovementType.ISSUE,
        StockMovementType.ADJUSTMENT_OUT -> AccentBlueSurface to NavyPrimary
        StockMovementType.DAMAGED_LOST -> ErrorContainer to ErrorRed
        StockMovementType.TRANSFER -> WarningContainer to WarningAmber
    }
    InventoryTagChip(label = movementType.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun StockRequestStatusBadge(
    status: StockRequestStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        StockRequestStatus.SUBMITTED -> WarningContainer to WarningAmber
        StockRequestStatus.SUPERVISOR_APPROVED -> AccentBlueSurface to NavyPrimary
        StockRequestStatus.STORES_APPROVED -> AccentBlueSurface to NavyPrimary
        StockRequestStatus.ISSUED -> SuccessContainer to SuccessGreen
        StockRequestStatus.SUPERVISOR_REJECTED,
        StockRequestStatus.REJECTED -> ErrorContainer to ErrorRed
        StockRequestStatus.CANCELLED -> SurfaceVariantGrey to TextSecondary
    }
    InventoryTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun StockUrgencyBadge(
    urgency: StockRequestUrgency,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (urgency) {
        StockRequestUrgency.NORMAL -> SurfaceVariantGrey to TextSecondary
        StockRequestUrgency.URGENT -> WarningContainer to WarningAmber
        StockRequestUrgency.EMERGENCY -> ErrorContainer to ErrorRed
    }
    InventoryTagChip(label = urgency.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun ReorderSeverityBadge(
    severity: ReorderAlertSeverity,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (severity) {
        ReorderAlertSeverity.HEALTHY -> SuccessContainer to SuccessGreen
        ReorderAlertSeverity.LOW_STOCK -> WarningContainer to WarningAmber
        ReorderAlertSeverity.OUT_OF_STOCK -> ErrorContainer to ErrorRed
    }
    InventoryTagChip(label = severity.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun LocalInventoryPrototypeNotice(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Single-Device Stores Prototype",
        message = "Items marked (Demo) are pre-seeded municipal spares and consumables. Register entries, transactional stock movements, stock requests, maintenance material issues, and reorder alerts persist locally in Room on this device and do not synchronise across phones.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

fun formatInventoryTimestamp(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))

fun formatInventoryEpochDay(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).toString()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordStockMovementDialog(
    items: List<InventoryItemSummary>,
    preselectedItemId: Long?,
    locations: List<InventoryLocationOption>,
    maintenanceRequests: List<InventoryMaintenanceRefOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RecordStockMovementInput) -> Unit
) {
    var selectedItem by remember(preselectedItemId, items) {
        mutableStateOf(
            items.firstOrNull { it.itemId == preselectedItemId } ?: items.firstOrNull()
        )
    }
    var selectedType by remember { mutableStateOf(StockMovementType.RECEIPT) }
    var quantityText by remember { mutableStateOf("") }
    var referenceText by remember { mutableStateOf("") }
    var reasonText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var selectedDestLoc by remember(selectedItem, locations) {
        mutableStateOf(locations.firstOrNull { it.locationId != selectedItem?.storageLocationId })
    }
    var selectedMaintReq by remember { mutableStateOf<InventoryMaintenanceRefOption?>(null) }

    var itemExpanded by remember { mutableStateOf(false) }
    var typeExpanded by remember { mutableStateOf(false) }
    var locExpanded by remember { mutableStateOf(false) }
    var maintExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Stock Movement", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                localError?.let {
                    Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }

                ExposedDropdownMenuBox(
                    expanded = itemExpanded,
                    onExpandedChange = { itemExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedItem?.let {
                            "${it.itemCode} · ${it.name} (${InventoryPolicy.formatQuantity(it.quantityOnHand, it.unitOfMeasurement)})"
                        } ?: "Select Inventory Item",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Inventory Item *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = itemExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = itemExpanded,
                        onDismissRequest = { itemExpanded = false }
                    ) {
                        items.forEach { item ->
                            DropdownMenuItem(
                                text = {
                                    Text("${item.itemCode} · ${item.name} (${InventoryPolicy.formatQuantity(item.quantityOnHand, item.unitOfMeasurement)})")
                                },
                                onClick = {
                                    selectedItem = item
                                    selectedDestLoc = locations.firstOrNull { it.locationId != item.storageLocationId }
                                    itemExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Movement Type *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false }
                    ) {
                        StockMovementType.entries.forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName) },
                                onClick = {
                                    selectedType = type
                                    typeExpanded = false
                                }
                            )
                        }
                    }
                }

                MsmpTextField(
                    value = quantityText,
                    onValueChange = { quantityText = it },
                    label = "Quantity (${selectedItem?.unitOfMeasurement ?: "units"}) *",
                    leadingIcon = null,
                    keyboardType = KeyboardType.Decimal
                )

                if (selectedType == StockMovementType.TRANSFER) {
                    ExposedDropdownMenuBox(
                        expanded = locExpanded,
                        onExpandedChange = { locExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedDestLoc?.let { "${it.locationCode} · ${it.name}" } ?: "Select Destination Store",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Destination Storage Location *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = locExpanded,
                            onDismissRequest = { locExpanded = false }
                        ) {
                            locations
                                .filter { it.locationId != selectedItem?.storageLocationId }
                                .forEach { loc ->
                                    DropdownMenuItem(
                                        text = { Text("${loc.locationCode} · ${loc.name}") },
                                        onClick = {
                                            selectedDestLoc = loc
                                            locExpanded = false
                                        }
                                    )
                                }
                        }
                    }
                }

                if (selectedType == StockMovementType.ISSUE && maintenanceRequests.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = maintExpanded,
                        onExpandedChange = { maintExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedMaintReq?.let { "${it.requestReference} · ${it.title}" }
                                ?: "None (General Store Issue)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link Maintenance Request (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = maintExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = maintExpanded,
                            onDismissRequest = { maintExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (General Store Issue)") },
                                onClick = {
                                    selectedMaintReq = null
                                    maintExpanded = false
                                }
                            )
                            maintenanceRequests.take(15).forEach { req ->
                                DropdownMenuItem(
                                    text = { Text("${req.requestReference} · ${req.title}") },
                                    onClick = {
                                        selectedMaintReq = req
                                        maintExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                MsmpTextField(
                    value = referenceText,
                    onValueChange = { referenceText = it },
                    label = "Movement Reference (Optional - Auto if blank)",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = reasonText,
                    onValueChange = { reasonText = it },
                    label = "Reason / Voucher Details *",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = "Notes (Optional)",
                    leadingIcon = null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val item = selectedItem
                    if (item == null) {
                        localError = "Select an inventory item."
                        return@TextButton
                    }
                    val qty = quantityText.trim().toDoubleOrNull()
                    if (qty == null || qty <= 0.0) {
                        localError = "Enter a valid positive quantity."
                        return@TextButton
                    }
                    if (reasonText.trim().length < 3) {
                        localError = "Enter a reason (at least 3 characters)."
                        return@TextButton
                    }
                    onSubmit(
                        RecordStockMovementInput(
                            itemId = item.itemId,
                            movementType = selectedType,
                            quantity = qty,
                            movementReference = referenceText.trim().takeIf { it.isNotEmpty() },
                            destinationLocationId = if (selectedType == StockMovementType.TRANSFER) {
                                selectedDestLoc?.locationId
                            } else {
                                null
                            },
                            linkedMaintenanceRequestId = if (selectedType == StockMovementType.ISSUE) {
                                selectedMaintReq?.requestId
                            } else {
                                null
                            },
                            reason = reasonText.trim(),
                            notes = notesText.trim().takeIf { it.isNotEmpty() }
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Posting..." else "Post Movement")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
