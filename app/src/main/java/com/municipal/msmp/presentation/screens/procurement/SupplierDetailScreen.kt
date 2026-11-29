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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.SupplierDocumentType
import com.municipal.msmp.domain.model.SupplierStatus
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

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SupplierDetailScreen(
    viewModel: SupplierDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showStatusDialog by remember { mutableStateOf(false) }
    var showUploadDialog by remember { mutableStateOf(false) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.stagePickedDocument(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = uiState.detail?.summary?.supplierCode ?: "Supplier Record",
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
                        title = "Saved",
                        message = uiState.feedbackMessage!!,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Action Error",
                        message = uiState.errorMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (uiState.detail == null) {
                    MsmpCard {
                        Text("Supplier record not found or access restricted.", color = TextSecondary)
                    }
                } else {
                    val detail = uiState.detail!!
                    val s = detail.summary

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${s.supplierCode} · Category: ${s.category}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            SupplierStatusBadge(s.status)
                        }
                        HorizontalDivider()
                        Text("Primary Contact: ${s.contactPerson}", style = MaterialTheme.typography.bodyMedium)
                        Text("Phone: ${s.phone} · Email: ${s.email}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Physical Address: ${s.physicalAddress}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (!s.postalAddress.isNullOrBlank()) {
                            Text("Postal Address: ${s.postalAddress}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    if (!s.hasSensitiveAccess) {
                        RestrictedComplianceNoticeCard()
                    } else {
                        MsmpCard {
                            Text(
                                text = "Restricted Compliance & Tax Credentials",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text("Registration No.: ${s.registrationNumber ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            Text("Tax / VAT No.: ${s.taxVatNumber ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            Text("CSD Number: ${s.csdNumber ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            Text("B-BBEE Level: ${s.bbbeeLevel ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            Text("Bank Account (Masked): ${s.bankReferenceMasked ?: "—"}", style = MaterialTheme.typography.bodySmall)
                            if (!s.complianceNotes.isNullOrBlank()) {
                                Text("Compliance Notes: ${s.complianceNotes}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }

                    if (uiState.canManageSuppliers) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MsmpPrimaryButton(
                                text = "Update Status",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showStatusDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                            MsmpOutlinedButton(
                                text = "Attach Compliance Doc",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showUploadDialog = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Compliance Documents (${detail.documents.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        if (!s.hasSensitiveAccess && detail.documents.isEmpty()) {
                            Text(
                                text = "Confidential supplier compliance documents are hidden for your role.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else if (detail.documents.isEmpty()) {
                            Text(
                                text = "No compliance documents uploaded yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        } else {
                            detail.documents.forEach { doc ->
                                HorizontalDivider()
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(doc.title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                        Text(
                                            text = "${doc.documentType.displayLabel} · ${doc.fileName}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        if (doc.expiryEpochDay != null) {
                                            Text(
                                                text = "Expires: ${LocalDate.ofEpochDay(doc.expiryEpochDay)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        ProcurementTagChip(
                                            label = if (doc.isVerified) "Verified" else "Unverified",
                                            backgroundColor = if (doc.isVerified) SuccessContainer else WarningContainer,
                                            textColor = if (doc.isVerified) SuccessGreen else WarningAmber
                                        )
                                        if (doc.isConfidential) {
                                            ProcurementTagChip(
                                                label = "Confidential",
                                                backgroundColor = AccentBlueSurface,
                                                textColor = NavyPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStatusDialog && uiState.detail != null) {
        var selectedStatus by remember { mutableStateOf(uiState.detail!!.summary.status) }
        var notes by remember { mutableStateOf("") }
        var expanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            title = { Text("Update Supplier Status", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = selectedStatus.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Operational Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            SupplierStatus.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.displayLabel) },
                                    onClick = {
                                        selectedStatus = st
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                    ProcurementInputField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = "Audit Reason / Verification Notes *",
                        singleLine = false,
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.updateStatus(selectedStatus, notes) {
                            showStatusDialog = false
                        }
                    }
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { showStatusDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showUploadDialog) {
        var docType by remember { mutableStateOf(SupplierDocumentType.TAX_CLEARANCE) }
        var docTypeExpanded by remember { mutableStateOf(false) }
        var title by remember { mutableStateOf("") }
        var isVerified by remember { mutableStateOf(true) }
        var isConfidential by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showUploadDialog = false },
            title = { Text("Attach Compliance Document", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = docTypeExpanded,
                        onExpandedChange = { docTypeExpanded = !docTypeExpanded }
                    ) {
                        OutlinedTextField(
                            value = docType.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Document Type") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(docTypeExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = docTypeExpanded,
                            onDismissRequest = { docTypeExpanded = false }
                        ) {
                            SupplierDocumentType.entries.forEach { dt ->
                                DropdownMenuItem(
                                    text = { Text(dt.displayLabel) },
                                    onClick = {
                                        docType = dt
                                        docTypeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    ProcurementInputField(title, { title = it }, "Document Title *")
                    OutlinedButton(
                        onClick = {
                            filePicker.launch(arrayOf("application/pdf", "image/*", "text/plain"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.AttachFile, contentDescription = null)
                        Text(uiState.stagedDocument?.fileName ?: "Select File (PDF / Image / TXT)")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isVerified, onCheckedChange = { isVerified = it })
                        Text("Verified compliant")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = isConfidential, onCheckedChange = { isConfidential = it })
                        Text("Confidential (restricted RBAC)")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting && uiState.stagedDocument != null,
                    onClick = {
                        viewModel.addDocument(
                            docType = docType,
                            title = title,
                            expiryEpochDay = LocalDate.now().plusDays(180).toEpochDay(),
                            isVerified = isVerified,
                            isConfidential = isConfidential
                        ) {
                            showUploadDialog = false
                        }
                    }
                ) { Text("Attach") }
            },
            dismissButton = {
                TextButton(onClick = { showUploadDialog = false }) { Text("Cancel") }
            }
        )
    }
}
