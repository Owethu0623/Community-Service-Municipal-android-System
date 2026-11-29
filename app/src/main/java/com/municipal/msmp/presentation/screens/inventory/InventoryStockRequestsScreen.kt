package com.municipal.msmp.presentation.screens.inventory

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.municipal.msmp.domain.model.InventoryDepartmentOption
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.InventoryMaintenanceRefOption
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockRequestLineInput
import com.municipal.msmp.domain.model.StockRequestRecord
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.StockRequestUrgency
import com.municipal.msmp.domain.model.SubmitStockRequestInput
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

private enum class StockRequestDecisionMode {
    SUPERVISOR_APPROVE,
    SUPERVISOR_REJECT,
    STORES_APPROVE,
    STORES_REJECT,
    STORES_ISSUE
}

private data class PendingStockRequestDecision(
    val request: StockRequestRecord,
    val mode: StockRequestDecisionMode
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryStockRequestsScreen(
    viewModel: InventoryStockRequestsViewModel,
    onNavigateBack: () -> Unit,
    onOpenItemDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }
    var activeDecision by remember { mutableStateOf<PendingStockRequestDecision?>(null) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Departmental Stock Requests",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canSubmitRequest && uiState.items.isNotEmpty() && uiState.departments.isNotEmpty()) {
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Submit Stock Request")
                }
            }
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
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Three-Stage Requisition Control",
                    message = "Submitting a stock request never deducts store inventory. Stock balances update only when Stores verifies availability and issues the approved stock.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Stock Request Updated",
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

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "Departmental stock requests are restricted to active municipal staff.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStatusFilter == null,
                            onClick = { viewModel.onStatusFilterSelected(null) },
                            label = { Text("All (${uiState.allRequests.size})") }
                        )
                        StockRequestStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.selectedStatusFilter == st,
                                onClick = { viewModel.onStatusFilterSelected(st) },
                                label = { Text(st.displayName) }
                            )
                        }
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
                    } else if (uiState.filteredRequests.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No stock requests match the selected status.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        uiState.filteredRequests.forEach { req ->
                            StockRequestCard(
                                req = req,
                                currentUserId = uiState.currentUserId,
                                canSupervisorReview = uiState.canSupervisorReview,
                                canStoresProcess = uiState.canStoresProcess,
                                isSubmitting = uiState.isSubmitting,
                                onOpenItemDetail = onOpenItemDetail,
                                onDecisionClicked = { mode ->
                                    activeDecision = PendingStockRequestDecision(req, mode)
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        SubmitStockRequestDialog(
            items = uiState.items,
            departments = uiState.departments,
            maintenanceRequests = uiState.maintenanceRequests,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateDialog = false },
            onSubmit = { input ->
                viewModel.submitStockRequest(input) { showCreateDialog = false }
            }
        )
    }

    activeDecision?.let { pending ->
        StockRequestDecisionDialog(
            pending = pending,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { activeDecision = null },
            onConfirm = { issueImmediately, refPrefix, comments ->
                val reqId = pending.request.stockRequestId
                when (pending.mode) {
                    StockRequestDecisionMode.SUPERVISOR_APPROVE -> {
                        viewModel.reviewAsSupervisor(reqId, StockApprovalDecision.APPROVED, comments)
                    }
                    StockRequestDecisionMode.SUPERVISOR_REJECT -> {
                        viewModel.reviewAsSupervisor(reqId, StockApprovalDecision.REJECTED, comments)
                    }
                    StockRequestDecisionMode.STORES_APPROVE -> {
                        viewModel.processAsStores(
                            stockRequestId = reqId,
                            decision = StockApprovalDecision.APPROVED,
                            issueImmediately = issueImmediately,
                            movementRefPrefix = refPrefix,
                            comments = comments
                        )
                    }
                    StockRequestDecisionMode.STORES_ISSUE -> {
                        viewModel.processAsStores(
                            stockRequestId = reqId,
                            decision = StockApprovalDecision.APPROVED,
                            issueImmediately = true,
                            movementRefPrefix = refPrefix,
                            comments = comments
                        )
                    }
                    StockRequestDecisionMode.STORES_REJECT -> {
                        viewModel.processAsStores(
                            stockRequestId = reqId,
                            decision = StockApprovalDecision.REJECTED,
                            issueImmediately = false,
                            movementRefPrefix = null,
                            comments = comments
                        )
                    }
                }
                activeDecision = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StockRequestCard(
    req: StockRequestRecord,
    currentUserId: Long,
    canSupervisorReview: Boolean,
    canStoresProcess: Boolean,
    isSubmitting: Boolean,
    onOpenItemDetail: (Long) -> Unit,
    onDecisionClicked: (StockRequestDecisionMode) -> Unit
) {
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${req.requestReference} · ${req.departmentName}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = NavyPrimary
                )
                Text(
                    text = "Requested by ${req.requestedByName} · ${formatInventoryTimestamp(req.requestedAtEpochMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            StockRequestStatusBadge(req.status)
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            StockUrgencyBadge(req.urgency)
            req.requiredByEpochDay?.let { day ->
                InventoryTagChip(
                    label = "Needed: ${formatInventoryEpochDay(day)}",
                    backgroundColor = AccentBlueSurface,
                    textColor = NavyPrimary
                )
            }
            req.linkedMaintenanceReference?.let { maintRef ->
                InventoryTagChip(
                    label = "Job: $maintRef",
                    backgroundColor = AccentBlueSurface,
                    textColor = NavyPrimary
                )
            }
        }

        Text(
            text = "Purpose: ${req.purpose}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        HorizontalDivider()
        Text(
            text = "Requested Line Items (${req.items.size})",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )
        req.items.forEach { line ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenItemDetail(line.itemId) }
                    .padding(vertical = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${line.itemCode} · ${line.itemName}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Req: ${InventoryPolicy.formatQuantity(line.requestedQuantity, line.unitOfMeasurement)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )
                }
                Text(
                    text = "Store On Hand: ${InventoryPolicy.formatQuantity(line.currentAvailableOnHand, line.unitOfMeasurement)} · Issued: ${InventoryPolicy.formatQuantity(line.issuedQuantity, line.unitOfMeasurement)} · ${if (line.hasSufficientStock) "Available" else "Insufficient Stock"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (line.hasSufficientStock || req.status == StockRequestStatus.ISSUED) SuccessGreen else ErrorRed
                )
            }
        }

        if (req.approvals.isNotEmpty()) {
            HorizontalDivider()
            Text(
                text = "Approval & Issue Trail",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = NavyPrimary
            )
            req.approvals.forEach { app ->
                val noteSuffix = app.comments?.takeIf { it.isNotBlank() }?.let { " — \"$it\"" }.orEmpty()
                Text(
                    text = "${app.stage.displayName}: ${app.decision.displayName} by ${app.reviewerName} (${formatInventoryTimestamp(app.decidedAtEpochMillis)})$noteSuffix",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        if (req.status == StockRequestStatus.SUBMITTED && canSupervisorReview) {
            if (req.requestedByUserId == currentUserId) {
                Text(
                    text = "Self-approval blocked: another supervisor or manager must review this requisition.",
                    style = MaterialTheme.typography.labelSmall,
                    color = ErrorRed
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MsmpPrimaryButton(
                        text = "Supervisor Approve",
                        enabled = !isSubmitting,
                        onClick = { onDecisionClicked(StockRequestDecisionMode.SUPERVISOR_APPROVE) },
                        modifier = Modifier.weight(1f)
                    )
                    MsmpOutlinedButton(
                        text = "Reject",
                        enabled = !isSubmitting,
                        onClick = { onDecisionClicked(StockRequestDecisionMode.SUPERVISOR_REJECT) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else if (req.status == StockRequestStatus.SUPERVISOR_APPROVED && canStoresProcess) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpPrimaryButton(
                    text = if (req.allLinesAvailableForIssue) "Stores Approve / Issue" else "Stock Insufficient",
                    enabled = !isSubmitting && req.allLinesAvailableForIssue,
                    onClick = { onDecisionClicked(StockRequestDecisionMode.STORES_APPROVE) },
                    modifier = Modifier.weight(1f)
                )
                MsmpOutlinedButton(
                    text = "Stores Reject",
                    enabled = !isSubmitting,
                    onClick = { onDecisionClicked(StockRequestDecisionMode.STORES_REJECT) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else if (req.status == StockRequestStatus.STORES_APPROVED && canStoresProcess) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MsmpPrimaryButton(
                    text = "Issue Approved Stock",
                    enabled = !isSubmitting && req.allLinesAvailableForIssue,
                    onClick = { onDecisionClicked(StockRequestDecisionMode.STORES_ISSUE) },
                    modifier = Modifier.weight(1f)
                )
                MsmpOutlinedButton(
                    text = "Cancel / Reject",
                    enabled = !isSubmitting,
                    onClick = { onDecisionClicked(StockRequestDecisionMode.STORES_REJECT) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private data class DraftRequestLine(
    val item: InventoryItemSummary,
    val quantity: Double,
    val notes: String?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitStockRequestDialog(
    items: List<InventoryItemSummary>,
    departments: List<InventoryDepartmentOption>,
    maintenanceRequests: List<InventoryMaintenanceRefOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (SubmitStockRequestInput) -> Unit
) {
    var selectedDept by remember(departments) { mutableStateOf(departments.firstOrNull()) }
    var selectedUrgency by remember { mutableStateOf(StockRequestUrgency.NORMAL) }
    var selectedMaint by remember { mutableStateOf<InventoryMaintenanceRefOption?>(null) }
    var purpose by remember { mutableStateOf("") }
    var requiredByDate by remember { mutableStateOf("") }

    var candidateItem by remember(items) { mutableStateOf(items.firstOrNull()) }
    var candidateQty by remember { mutableStateOf("") }
    val draftLines = remember { mutableStateListOf<DraftRequestLine>() }

    var deptExpanded by remember { mutableStateOf(false) }
    var urgencyExpanded by remember { mutableStateOf(false) }
    var maintExpanded by remember { mutableStateOf(false) }
    var itemExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Departmental Stock Request", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Stock is not deducted at submission; supervisor review and stores availability confirmation follow.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NavyPrimary
                )
                localError?.let {
                    Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }

                ExposedDropdownMenuBox(
                    expanded = deptExpanded,
                    onExpandedChange = { deptExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedDept?.name ?: "Select Department",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Department *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = deptExpanded,
                        onDismissRequest = { deptExpanded = false }
                    ) {
                        departments.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.name) },
                                onClick = {
                                    selectedDept = d
                                    deptExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = urgencyExpanded,
                    onExpandedChange = { urgencyExpanded = it }
                ) {
                    OutlinedTextField(
                        value = selectedUrgency.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Urgency *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = urgencyExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = urgencyExpanded,
                        onDismissRequest = { urgencyExpanded = false }
                    ) {
                        StockRequestUrgency.entries.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u.displayName) },
                                onClick = {
                                    selectedUrgency = u
                                    urgencyExpanded = false
                                }
                            )
                        }
                    }
                }

                if (maintenanceRequests.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = maintExpanded,
                        onExpandedChange = { maintExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedMaint?.let { "${it.requestReference} · ${it.title}" }
                                ?: "None (Operational Store Requisition)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Maintenance Request (Optional)") },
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
                                text = { Text("None") },
                                onClick = {
                                    selectedMaint = null
                                    maintExpanded = false
                                }
                            )
                            maintenanceRequests.take(15).forEach { req ->
                                DropdownMenuItem(
                                    text = { Text("${req.requestReference} · ${req.title}") },
                                    onClick = {
                                        selectedMaint = req
                                        maintExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                MsmpTextField(
                    value = purpose,
                    onValueChange = { purpose = it },
                    label = "Purpose / Job Scope *",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = requiredByDate,
                    onValueChange = { requiredByDate = it },
                    label = "Required By Date (YYYY-MM-DD, Optional)",
                    leadingIcon = null
                )

                HorizontalDivider()
                Text(
                    text = "Add Stock Line Items",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )

                ExposedDropdownMenuBox(
                    expanded = itemExpanded,
                    onExpandedChange = { itemExpanded = it }
                ) {
                    OutlinedTextField(
                        value = candidateItem?.let {
                            "${it.itemCode} · ${it.name} (Avail: ${InventoryPolicy.formatQuantity(it.quantityOnHand, it.unitOfMeasurement)})"
                        } ?: "Select Item",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Item") },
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
                                    candidateItem = item
                                    itemExpanded = false
                                }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = candidateQty,
                        onValueChange = { candidateQty = it },
                        label = { Text("Qty (${candidateItem?.unitOfMeasurement ?: "units"})") },
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = {
                            val item = candidateItem
                            val qty = candidateQty.trim().toDoubleOrNull()
                            if (item == null || qty == null || qty <= 0.0) {
                                localError = "Select an item and enter a valid positive quantity before adding."
                                return@TextButton
                            }
                            if (draftLines.any { it.item.itemId == item.itemId }) {
                                localError = "${item.itemCode} is already in this request."
                                return@TextButton
                            }
                            draftLines += DraftRequestLine(item, qty, null)
                            candidateQty = ""
                            localError = null
                        }
                    ) {
                        Text("+ Add Line")
                    }
                }

                draftLines.forEachIndexed { index, line ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${line.item.itemCode}: ${InventoryPolicy.formatQuantity(line.quantity, line.item.unitOfMeasurement)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { draftLines.removeAt(index) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove Line", tint = ErrorRed)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val dept = selectedDept
                    if (dept == null) {
                        localError = "Select a requesting department."
                        return@TextButton
                    }
                    if (purpose.trim().length < 5) {
                        localError = "Enter a clear purpose (at least 5 characters)."
                        return@TextButton
                    }
                    val parsedDate = if (requiredByDate.isBlank()) {
                        null
                    } else {
                        InventoryPolicy.parseIsoDateEpochDay(requiredByDate) ?: run {
                            localError = "Invalid Required By date. Use YYYY-MM-DD."
                            return@TextButton
                        }
                    }
                    if (draftLines.isEmpty()) {
                        localError = "Add at least one line item before submitting."
                        return@TextButton
                    }
                    onSubmit(
                        SubmitStockRequestInput(
                            departmentId = dept.departmentId,
                            linkedMaintenanceRequestId = selectedMaint?.requestId,
                            purpose = purpose.trim(),
                            urgency = selectedUrgency,
                            requiredByEpochDay = parsedDate,
                            lines = draftLines.map {
                                StockRequestLineInput(
                                    itemId = it.item.itemId,
                                    requestedQuantity = it.quantity,
                                    notes = it.notes
                                )
                            }
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Submitting..." else "Submit Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun StockRequestDecisionDialog(
    pending: PendingStockRequestDecision,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (issueImmediately: Boolean, refPrefix: String?, comments: String?) -> Unit
) {
    var comments by remember { mutableStateOf("") }
    var refPrefix by remember { mutableStateOf("") }
    var issueImmediately by remember(pending.mode) {
        mutableStateOf(
            pending.mode == StockRequestDecisionMode.STORES_APPROVE ||
                pending.mode == StockRequestDecisionMode.STORES_ISSUE
        )
    }
    var err by remember { mutableStateOf<String?>(null) }

    val title = when (pending.mode) {
        StockRequestDecisionMode.SUPERVISOR_APPROVE -> "Supervisor Approve ${pending.request.requestReference}"
        StockRequestDecisionMode.SUPERVISOR_REJECT -> "Supervisor Reject ${pending.request.requestReference}"
        StockRequestDecisionMode.STORES_APPROVE -> "Stores Review & Approve ${pending.request.requestReference}"
        StockRequestDecisionMode.STORES_ISSUE -> "Issue Approved Stock (${pending.request.requestReference})"
        StockRequestDecisionMode.STORES_REJECT -> "Reject Stock Request (${pending.request.requestReference})"
    }

    val isRejection = pending.mode == StockRequestDecisionMode.SUPERVISOR_REJECT ||
        pending.mode == StockRequestDecisionMode.STORES_REJECT

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                err?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                if (pending.mode == StockRequestDecisionMode.STORES_APPROVE) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = issueImmediately, onCheckedChange = { issueImmediately = it })
                        Text("Issue stock & deduct store balance immediately", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if ((pending.mode == StockRequestDecisionMode.STORES_APPROVE && issueImmediately) ||
                    pending.mode == StockRequestDecisionMode.STORES_ISSUE
                ) {
                    MsmpTextField(
                        value = refPrefix,
                        onValueChange = { refPrefix = it },
                        label = "Issue Reference Prefix (Optional)",
                        leadingIcon = null
                    )
                }
                MsmpTextField(
                    value = comments,
                    onValueChange = { comments = it },
                    label = if (isRejection) "Rejection Reason *" else "Approval / Issue Notes (Optional)",
                    leadingIcon = null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    if (isRejection && comments.trim().length < 3) {
                        err = "Provide a rejection reason (at least 3 characters)."
                        return@TextButton
                    }
                    onConfirm(
                        issueImmediately,
                        refPrefix.trim().takeIf { it.isNotEmpty() },
                        comments.trim().takeIf { it.isNotEmpty() }
                    )
                }
            ) {
                Text(if (isSubmitting) "Processing..." else "Confirm")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
