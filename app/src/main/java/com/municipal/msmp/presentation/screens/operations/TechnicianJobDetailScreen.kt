package com.municipal.msmp.presentation.screens.operations

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.HoldReason
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.MaintenanceEvidenceRecord
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.ReassignmentReason
import com.municipal.msmp.domain.model.WorkNoteCategory
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.maintenance.MaintenancePriorityBadge
import com.municipal.msmp.presentation.screens.maintenance.MaintenanceStatusBadge
import com.municipal.msmp.presentation.screens.maintenance.ManagedAttachmentThumbnail
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.util.Date
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TechnicianJobDetailScreen(
    viewModel: TechnicianJobDetailViewModel,
    attachmentStorageManager: AttachmentStorageManager,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val detail = uiState.detail
    val dateFormat = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)

    var showHoldDialog by remember { mutableStateOf(false) }
    var selectedHoldReason by remember { mutableStateOf(HoldReason.AWAITING_PARTS) }
    var holdExplanation by remember { mutableStateOf("") }

    var showReassignDialog by remember { mutableStateOf(false) }
    var selectedReassignReason by remember { mutableStateOf(ReassignmentReason.MISSING_EQUIPMENT) }
    var reassignExplanation by remember { mutableStateOf("") }

    var progressDescription by remember { mutableStateOf("") }
    var progressStatus by remember { mutableStateOf(MaintenanceRequestStatus.IN_PROGRESS) }
    var progressPercentage by remember { mutableFloatStateOf(50f) }
    var isProgressCitizenVisible by remember { mutableStateOf(true) }

    var noteCategory by remember { mutableStateOf(WorkNoteCategory.WORK_PERFORMED) }
    var noteText by remember { mutableStateOf("") }

    var materialDesc by remember { mutableStateOf("") }
    var materialQty by remember { mutableStateOf("") }
    var materialUnit by remember { mutableStateOf("units") }
    var materialCode by remember { mutableStateOf("") }
    var materialNotes by remember { mutableStateOf("") }

    var completionDesc by remember { mutableStateOf("") }
    var outstandingIssues by remember { mutableStateOf("") }
    var technicianComments by remember { mutableStateOf("") }

    var enlargedEvidence by remember { mutableStateOf<MaintenanceEvidenceRecord?>(null) }

    val evidencePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        viewModel.onEvidencePhotosPicked(uris, forCompletionReport = false)
    }

    val completionAfterPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        viewModel.onEvidencePhotosPicked(uris, forCompletionReport = true)
    }

    if (showHoldDialog) {
        AlertDialog(
            onDismissRequest = { showHoldDialog = false },
            title = { Text("Place Job On Hold") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Hold Reason Category", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HoldReason.entries.forEach { reason ->
                            FilterChip(
                                selected = selectedHoldReason == reason,
                                onClick = { selectedHoldReason = reason },
                                label = { Text(reason.displayName) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = holdExplanation,
                        onValueChange = { holdExplanation = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Explanation for Supervisor *") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.placeOnHold(selectedHoldReason, holdExplanation)
                        holdExplanation = ""
                        showHoldDialog = false
                    }
                ) {
                    Text("Place On Hold")
                }
            },
            dismissButton = {
                TextButton(onClick = { showHoldDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showReassignDialog) {
        AlertDialog(
            onDismissRequest = { showReassignDialog = false },
            title = { Text("Request Reassignment") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Your current assignment remains active until a supervisor or administrator reassigns the work order.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ReassignmentReason.entries.forEach { reason ->
                            FilterChip(
                                selected = selectedReassignReason == reason,
                                onClick = { selectedReassignReason = reason },
                                label = { Text(reason.displayName) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reassignExplanation,
                        onValueChange = { reassignExplanation = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Reason Explanation *") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.requestReassignment(selectedReassignReason, reassignExplanation)
                        reassignExplanation = ""
                        showReassignDialog = false
                    }
                ) {
                    Text("Submit Request")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReassignDialog = false }) { Text("Cancel") }
            }
        )
    }

    enlargedEvidence?.let { ev ->
        AlertDialog(
            onDismissRequest = { enlargedEvidence = null },
            title = { Text("${ev.evidenceType.displayName} · ${ev.fileName}") },
            text = {
                ManagedAttachmentThumbnail(
                    relativeStoragePath = ev.relativeStoragePath,
                    storageManager = attachmentStorageManager,
                    contentDescription = ev.fileName,
                    maxDimensionPx = 1080,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { enlargedEvidence = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = detail?.requestReference ?: "Field Job Execution",
                onNavigateBack = onNavigateBack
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading assigned maintenance job...")
                        }
                    }
                } else if (detail == null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Job Not Found",
                        message = "Maintenance job could not be loaded.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    if (uiState.actionSuccessMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = "Saved",
                            message = uiState.actionSuccessMessage.orEmpty(),
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )
                    }
                    if (uiState.actionErrorMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Action Notice",
                            message = uiState.actionErrorMessage.orEmpty(),
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    val latestVerification = detail.latestVerification
                    if (detail.status == MaintenanceRequestStatus.RETURNED_FOR_REWORK &&
                        latestVerification != null
                    ) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.WarningAmber,
                            title = "Returned for Rework (Round ${latestVerification.submissionRound})",
                            message = latestVerification.verificationComments ?: "Supervisor requested additional remedial work before final approval.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${detail.requestReference} · ${detail.category.name}",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            MaintenanceStatusBadge(status = detail.status)
                        }
                        Text(
                            text = detail.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = detail.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            detail.priority?.let { MaintenancePriorityBadge(priority = it) }
                            detail.assignedDepartmentName?.let { dept ->
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = AccentBlueSurface
                                ) {
                                    Text(
                                        text = dept,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        detail.activeAssignment?.assignmentNotes?.let { notes ->
                            Text(
                                text = "Dispatch Instructions: $notes",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        HorizontalDivider(color = DividerLight)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = NavyPrimary
                            )
                            Text(
                                text = "${detail.location.streetName}, ${detail.location.suburbOrArea}" +
                                    (detail.location.municipalWard?.let { " · $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = detail.location.locationDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    val isEditableWorkOrder = !detail.status.isTerminal &&
                        detail.status != MaintenanceRequestStatus.COMPLETION_SUBMITTED &&
                        detail.status != MaintenanceRequestStatus.VERIFICATION_REQUIRED

                    if (isEditableWorkOrder) {
                        MsmpCard {
                            Text(
                                text = "Job Status Actions",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (detail.status == MaintenanceRequestStatus.ASSIGNED) {
                                    OutlinedButton(
                                        onClick = viewModel::acknowledgeJob,
                                        enabled = !uiState.isSubmittingAction
                                    ) {
                                        Text("Acknowledge Assignment")
                                    }
                                }
                                if (detail.status in setOf(
                                        MaintenanceRequestStatus.ASSIGNED,
                                        MaintenanceRequestStatus.ACKNOWLEDGED,
                                        MaintenanceRequestStatus.ON_HOLD,
                                        MaintenanceRequestStatus.RETURNED_FOR_REWORK
                                    )
                                ) {
                                    OutlinedButton(
                                        onClick = viewModel::startWork,
                                        enabled = !uiState.isSubmittingAction
                                    ) {
                                        Text(
                                            when (detail.status) {
                                                MaintenanceRequestStatus.ON_HOLD -> "Resume Work"
                                                MaintenanceRequestStatus.RETURNED_FOR_REWORK -> "Start Rework"
                                                else -> "Start Work"
                                            }
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = { showHoldDialog = true },
                                    enabled = !uiState.isSubmittingAction
                                ) {
                                    Text("Place On Hold")
                                }
                                OutlinedButton(
                                    onClick = { showReassignDialog = true },
                                    enabled = !uiState.isSubmittingAction
                                ) {
                                    Text("Request Reassignment")
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Work Progress Update",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(
                                    MaintenanceRequestStatus.ACKNOWLEDGED,
                                    MaintenanceRequestStatus.IN_PROGRESS,
                                    MaintenanceRequestStatus.ON_HOLD
                                ).forEach { st ->
                                    FilterChip(
                                        selected = progressStatus == st,
                                        onClick = { progressStatus = st },
                                        label = { Text(st.citizenLabel) }
                                    )
                                }
                            }
                            Text(
                                text = "Completion Progress: ${progressPercentage.roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Slider(
                                value = progressPercentage,
                                onValueChange = { progressPercentage = it },
                                valueRange = 0f..100f
                            )
                            OutlinedTextField(
                                value = progressDescription,
                                onValueChange = { progressDescription = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Progress Description *") },
                                minLines = 2
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isProgressCitizenVisible,
                                    onCheckedChange = { isProgressCitizenVisible = it }
                                )
                                Text("Share milestone summary in citizen timeline", style = MaterialTheme.typography.bodySmall)
                            }
                            MsmpOutlinedButton(
                                text = "Record Progress Update",
                                enabled = !uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.recordProgressUpdate(
                                        description = progressDescription,
                                        workStatus = progressStatus,
                                        percentageCompleted = progressPercentage.roundToInt(),
                                        isCitizenVisible = isProgressCitizenVisible
                                    )
                                    progressDescription = ""
                                }
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Internal Work Notes & Technical Observations",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf(
                                    WorkNoteCategory.WORK_PERFORMED,
                                    WorkNoteCategory.PROBLEM_ENCOUNTERED,
                                    WorkNoteCategory.TECHNICAL_OBSERVATION,
                                    WorkNoteCategory.ADDITIONAL_REQUIREMENT
                                ).forEach { cat ->
                                    FilterChip(
                                        selected = noteCategory == cat,
                                        onClick = { noteCategory = cat },
                                        label = { Text(cat.displayName) }
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Work Note (Internal Staff Only)") },
                                minLines = 2
                            )
                            MsmpOutlinedButton(
                                text = "Save Work Note",
                                enabled = !uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.addWorkNote(noteCategory, noteText)
                                    noteText = ""
                                }
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Materials Used Log",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            if (uiState.inventoryItems.isNotEmpty()) {
                                var catalogExpanded by remember { mutableStateOf(false) }
                                val matchedCatalogItem = uiState.inventoryItems.firstOrNull {
                                    it.itemCode.equals(materialCode.trim(), ignoreCase = true)
                                }
                                ExposedDropdownMenuBox(
                                    expanded = catalogExpanded,
                                    onExpandedChange = { catalogExpanded = it }
                                ) {
                                    OutlinedTextField(
                                        value = matchedCatalogItem?.let {
                                            "${it.itemCode} · ${it.name} (${InventoryPolicy.formatQuantity(it.quantityOnHand, it.unitOfMeasurement)} avail.)"
                                        } ?: "Select Store Catalog Item (Optional)",
                                        onValueChange = {},
                                        readOnly = true,
                                        label = { Text("Municipal Stores Item") },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = catalogExpanded)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .menuAnchor()
                                    )
                                    ExposedDropdownMenu(
                                        expanded = catalogExpanded,
                                        onDismissRequest = { catalogExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Non-Catalog / Sundry Item (No Store Deduction)") },
                                            onClick = {
                                                materialCode = ""
                                                catalogExpanded = false
                                            }
                                        )
                                        uiState.inventoryItems.forEach { catItem ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        "${catItem.itemCode} · ${catItem.name} (${InventoryPolicy.formatQuantity(catItem.quantityOnHand, catItem.unitOfMeasurement)})"
                                                    )
                                                },
                                                onClick = {
                                                    materialCode = catItem.itemCode
                                                    materialDesc = catItem.name
                                                    materialUnit = catItem.unitOfMeasurement
                                                    catalogExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                                if (matchedCatalogItem != null) {
                                    Text(
                                        text = "Store issue linked: logging this entry validates unit (${matchedCatalogItem.unitOfMeasurement}) and deducts from ${matchedCatalogItem.storageLocationName} balance (${InventoryPolicy.formatQuantity(matchedCatalogItem.quantityOnHand, matchedCatalogItem.unitOfMeasurement)} available).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NavyPrimary
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = materialDesc,
                                onValueChange = { materialDesc = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Material Description *") },
                                placeholder = { Text("e.g. Cold-mix asphalt bags or PVC coupling 110mm") }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = materialQty,
                                    onValueChange = { materialQty = it },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Quantity *") }
                                )
                                OutlinedTextField(
                                    value = materialUnit,
                                    onValueChange = { materialUnit = it },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Unit *") }
                                )
                            }
                            OutlinedTextField(
                                value = materialCode,
                                onValueChange = { materialCode = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Inventory Item Code (Optional)") }
                            )
                            OutlinedTextField(
                                value = materialNotes,
                                onValueChange = { materialNotes = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Material Notes (Optional)") }
                            )
                            MsmpOutlinedButton(
                                text = "Log Material Entry",
                                enabled = !uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.logMaterial(
                                        description = materialDesc,
                                        quantityText = materialQty,
                                        unit = materialUnit,
                                        notes = materialNotes,
                                        inventoryItemCode = materialCode
                                    )
                                    materialDesc = ""
                                    materialQty = ""
                                    materialCode = ""
                                    materialNotes = ""
                                }
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "Upload Photographic Evidence",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                EvidenceType.entries.forEach { evType ->
                                    FilterChip(
                                        selected = uiState.stagedEvidenceType == evType,
                                        onClick = { viewModel.onEvidenceTypeSelected(evType) },
                                        label = { Text(evType.displayName) }
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = { evidencePickerLauncher.launch("image/*") },
                                enabled = !uiState.isSubmittingAction
                            ) {
                                Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Select ${uiState.stagedEvidenceType.displayName} Photos")
                            }
                            if (uiState.stagedEvidencePhotos.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    uiState.stagedEvidencePhotos.forEach { photo ->
                                        Column(
                                            modifier = Modifier.width(110.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            ManagedAttachmentThumbnail(
                                                relativeStoragePath = photo.relativeStoragePath,
                                                storageManager = attachmentStorageManager,
                                                contentDescription = photo.fileName,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(80.dp)
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = photo.fileName,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                IconButton(
                                                    onClick = { viewModel.removeStagedPhoto(photo.localId, false) }
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.DeleteOutline,
                                                        contentDescription = "Remove photo",
                                                        tint = ErrorRed
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                MsmpPrimaryButton(
                                    text = "Upload ${uiState.stagedEvidencePhotos.size} ${uiState.stagedEvidenceType.displayName} Photo(s)",
                                    isLoading = uiState.isSubmittingAction,
                                    onClick = viewModel::uploadStagedEvidence
                                )
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Submit Job Completion Report & Mandatory Checklist",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Submitting completion sends the work order to an independent Supervisor for verification. Technicians cannot mark their own work Completed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            OutlinedTextField(
                                value = completionDesc,
                                onValueChange = { completionDesc = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Work Completed Summary *") },
                                minLines = 3
                            )
                            OutlinedTextField(
                                value = outstandingIssues,
                                onValueChange = { outstandingIssues = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Remaining / Outstanding Issues (Optional)") }
                            )
                            OutlinedTextField(
                                value = technicianComments,
                                onValueChange = { technicianComments = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Technician Comments (Optional)") }
                            )

                            HorizontalDivider(color = DividerLight)
                            Text(
                                text = "Mandatory Quality & Safety Checklist",
                                style = MaterialTheme.typography.labelLarge,
                                color = NavyPrimary
                            )
                            uiState.checklistItems.forEach { item ->
                                val isChecked = uiState.checklistCheckedState[item.checklistItemId] == true
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = if (isChecked) SuccessContainer else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { viewModel.onChecklistToggled(item.checklistItemId, !isChecked) }
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = isChecked,
                                                onCheckedChange = { viewModel.onChecklistToggled(item.checklistItemId, it) }
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = item.title + if (item.isMandatory) " *" else "",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = item.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { completionAfterPhotoLauncher.launch("image/*") },
                                enabled = !uiState.isSubmittingAction
                            ) {
                                Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Attach After-Work Photos (${uiState.stagedCompletionPhotos.size} staged)")
                            }

                            if (uiState.stagedCompletionPhotos.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    uiState.stagedCompletionPhotos.forEach { photo ->
                                        Column(modifier = Modifier.width(96.dp)) {
                                            ManagedAttachmentThumbnail(
                                                relativeStoragePath = photo.relativeStoragePath,
                                                storageManager = attachmentStorageManager,
                                                contentDescription = photo.fileName,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(72.dp)
                                            )
                                            TextButton(
                                                onClick = { viewModel.removeStagedPhoto(photo.localId, true) }
                                            ) {
                                                Text("Remove", color = ErrorRed)
                                            }
                                        }
                                    }
                                }
                            }

                            MsmpPrimaryButton(
                                text = "Submit Completion for Verification",
                                isLoading = uiState.isSubmittingAction,
                                onClick = {
                                    viewModel.submitCompletion(
                                        workCompletedDescription = completionDesc,
                                        outstandingIssues = outstandingIssues,
                                        technicianComments = technicianComments
                                    )
                                }
                            )
                        }
                    }

                    OperationalEvidenceSectionCard(
                        evidence = detail.evidence,
                        attachmentStorageManager = attachmentStorageManager,
                        onSelectPhoto = { enlargedEvidence = it }
                    )

                    if (detail.updates.isNotEmpty() || detail.workNotes.isNotEmpty() || detail.materials.isNotEmpty()) {
                        MsmpCard {
                            Text(
                                text = "Recorded Field Logs",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            detail.updates.forEach { upd ->
                                Text(
                                    text = "[Update · ${upd.percentageCompleted}%] ${upd.progressDescription} (${dateFormat.format(Date(upd.createdAtEpochMillis))})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            detail.workNotes.forEach { note ->
                                Text(
                                    text = "[${note.noteCategory.displayName}] ${note.noteText}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            detail.materials.forEach { mat ->
                                Text(
                                    text = "[Material] ${mat.quantity} ${mat.unitOfMeasurement} · ${mat.materialDescription}" +
                                        (mat.inventoryItemCode?.let { " ($it)" } ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}
