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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import java.time.LocalDate
import kotlin.math.roundToLong

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProcurementRequestsScreen(
    viewModel: ProcurementRequestsViewModel,
    onNavigateBack: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    val evidencePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.stageEvidenceFile(uri)
        }
    }

    // Automatically open requisition dialog if launched from a Batch 14 reorder recommendation
    LaunchedEffect(uiState.prefillFromReorderItems) {
        if (uiState.prefillFromReorderItems.isNotEmpty()) {
            showCreateDialog = true
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Procurement Requests",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canSubmitRequest) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "New Procurement Request")
                }
            }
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
                        title = "Request Recorded",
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

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view procurement requests.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    ProcurementInputField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        label = "Search by reference, title, department, or requester"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStatus == null,
                            onClick = { viewModel.onStatusFilterChange(null) },
                            label = { Text("All (${uiState.requests.size})") }
                        )
                        ProcurementWorkflowStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.selectedStatus == st,
                                onClick = {
                                    viewModel.onStatusFilterChange(
                                        if (uiState.selectedStatus == st) null else st
                                    )
                                },
                                label = { Text(st.displayLabel) }
                            )
                        }
                    }

                    val list = uiState.filteredRequests
                    if (list.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No procurement requests match the selected filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        list.forEach { req ->
                            ProcurementRequestCard(
                                request = req,
                                onClick = { onOpenRequestDetail(req.procurementRequestId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog && uiState.departmentOptions.isNotEmpty()) {
        val defaultDept = uiState.departmentOptions.first()
        var selectedDept by remember { mutableStateOf(defaultDept) }
        var deptExpanded by remember { mutableStateOf(false) }
        var title by remember {
            mutableStateOf(
                if (uiState.prefillFromReorderItems.isNotEmpty()) {
                    "Stores Replenishment: ${uiState.prefillFromReorderItems.first().description}"
                } else {
                    ""
                }
            )
        }
        var description by remember {
            mutableStateOf(
                if (uiState.prefillFromReorderItems.isNotEmpty()) {
                    "Replenishment requisition prepared from Batch 14 low-stock reorder alert."
                } else {
                    ""
                }
            )
        }
        var motivation by remember {
            mutableStateOf(
                if (uiState.prefillFromReorderItems.isNotEmpty()) {
                    "Required to restore safe municipal stores operating stock levels."
                } else {
                    ""
                }
            )
        }
        var requiredInDays by remember { mutableStateOf("14") }
        var evidenceTitle by remember { mutableStateOf("") }

        val lineItems = remember(uiState.prefillFromReorderItems) {
            mutableStateListOf<ProcurementRequestItemInput>().apply {
                addAll(uiState.prefillFromReorderItems)
            }
        }

        // Line item builder state
        var selectedInvItem by remember { mutableStateOf(uiState.inventoryOptions.firstOrNull()) }
        var invExpanded by remember { mutableStateOf(false) }
        var lineDesc by remember { mutableStateOf("") }
        var lineUnit by remember { mutableStateOf("Units") }
        var lineQty by remember { mutableStateOf("10") }
        var lineUnitCostRands by remember { mutableStateOf("250.00") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Create Procurement Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = deptExpanded,
                        onExpandedChange = { deptExpanded = !deptExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedDept.name,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Requesting Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(deptExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = deptExpanded,
                            onDismissRequest = { deptExpanded = false }
                        ) {
                            uiState.departmentOptions.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept.name) },
                                    onClick = {
                                        selectedDept = dept
                                        deptExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    ProcurementInputField(title, { title = it }, "Request Title *")
                    ProcurementInputField(description, { description = it }, "Scope / Item Description *", singleLine = false, minLines = 2)
                    ProcurementInputField(motivation, { motivation = it }, "Operational Motivation *", singleLine = false, minLines = 2)
                    ProcurementInputField(requiredInDays, { requiredInDays = it }, "Required Within (Days)", keyboardType = KeyboardType.Number)

                    HorizontalDivider()
                    Text(
                        text = "Line Items (${lineItems.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    lineItems.forEachIndexed { index, item ->
                        Text(
                            text = "${index + 1}. ${item.description} · ${ProcurementPolicy.formatQuantity(item.quantity, item.unitOfMeasurement)} @ ${ProcurementPolicy.formatCurrencyCents(item.estimatedUnitCostCents)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    if (uiState.inventoryOptions.isNotEmpty()) {
                        ExposedDropdownMenuBox(
                            expanded = invExpanded,
                            onExpandedChange = { invExpanded = !invExpanded }
                        ) {
                            OutlinedTextField(
                                value = selectedInvItem?.let { "${it.itemCode} · ${it.name}" } ?: "Select Store Item (Optional)",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Link Batch 14 Inventory Item (Optional)") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(invExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = invExpanded,
                                onDismissRequest = { invExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Custom / Non-Inventory Service or Item") },
                                    onClick = {
                                        selectedInvItem = null
                                        invExpanded = false
                                    }
                                )
                                uiState.inventoryOptions.forEach { inv ->
                                    DropdownMenuItem(
                                        text = { Text("${inv.itemCode} · ${inv.name} (${inv.quantityOnHand} ${inv.unitOfMeasurement})") },
                                        onClick = {
                                            selectedInvItem = inv
                                            lineDesc = inv.name
                                            lineUnit = inv.unitOfMeasurement
                                            lineUnitCostRands = String.format(java.util.Locale.US, "%.2f", inv.unitCostCents / 100.0)
                                            invExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    ProcurementInputField(lineDesc, { lineDesc = it }, "Line Item Description")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ProcurementInputField(lineQty, { lineQty = it }, "Qty", modifier = Modifier.weight(1f), keyboardType = KeyboardType.Decimal)
                        ProcurementInputField(lineUnit, { lineUnit = it }, "Unit", modifier = Modifier.weight(1f))
                    }
                    ProcurementInputField(lineUnitCostRands, { lineUnitCostRands = it }, "Est. Unit Cost (ZAR)", keyboardType = KeyboardType.Decimal)
                    OutlinedButton(
                        onClick = {
                            val qty = lineQty.toDoubleOrNull() ?: 0.0
                            val unitCents = ((lineUnitCostRands.toDoubleOrNull() ?: 0.0) * 100.0).roundToLong()
                            if (lineDesc.isNotBlank() && qty > 0.0 && unitCents > 0L) {
                                lineItems.add(
                                    ProcurementRequestItemInput(
                                        inventoryItemId = selectedInvItem?.itemId,
                                        itemCode = selectedInvItem?.itemCode,
                                        description = lineDesc.trim(),
                                        unitOfMeasurement = lineUnit.trim().ifBlank { "Units" },
                                        quantity = qty,
                                        estimatedUnitCostCents = unitCents
                                    )
                                )
                                lineDesc = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Add Line Item")
                    }

                    HorizontalDivider()
                    ProcurementInputField(evidenceTitle, { evidenceTitle = it }, "Supporting Evidence Label (Optional)")
                    OutlinedButton(
                        onClick = { evidencePicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Text(uiState.stagedEvidence?.fileName ?: "Attach Specification / Evidence")
                    }
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextButton(
                        enabled = !uiState.isSubmitting,
                        onClick = {
                            val days = requiredInDays.toLongOrNull()?.coerceAtLeast(1L) ?: 14L
                            viewModel.saveRequest(
                                departmentId = selectedDept.departmentId,
                                title = title,
                                description = description,
                                motivation = motivation,
                                requiredDateEpochDay = LocalDate.now().plusDays(days).toEpochDay(),
                                items = lineItems.toList(),
                                linkedReorderCsv = uiState.prefillReorderCsv,
                                evidenceTitle = evidenceTitle,
                                submitImmediately = false
                            ) { createdId ->
                                showCreateDialog = false
                                onOpenRequestDetail(createdId)
                            }
                        }
                    ) { Text("Save Draft") }

                    TextButton(
                        enabled = !uiState.isSubmitting,
                        onClick = {
                            val days = requiredInDays.toLongOrNull()?.coerceAtLeast(1L) ?: 14L
                            viewModel.saveRequest(
                                departmentId = selectedDept.departmentId,
                                title = title,
                                description = description,
                                motivation = motivation,
                                requiredDateEpochDay = LocalDate.now().plusDays(days).toEpochDay(),
                                items = lineItems.toList(),
                                linkedReorderCsv = uiState.prefillReorderCsv,
                                evidenceTitle = evidenceTitle,
                                submitImmediately = true
                            ) { createdId ->
                                showCreateDialog = false
                                onOpenRequestDetail(createdId)
                            }
                        }
                    ) { Text("Submit") }
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
