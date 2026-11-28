package com.municipal.msmp.presentation.screens.documents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.DocumentConfidentialityLevel
import com.municipal.msmp.domain.model.LinkedModuleAttachmentItem
import com.municipal.msmp.domain.model.ManagedDocumentDetail
import com.municipal.msmp.domain.model.formatFileSizeReadable
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.util.Date

@Composable
fun DocumentCentreScreen(
    viewModel: DocumentCentreViewModel,
    onNavigateBack: () -> Unit,
    onUploadDocument: (DocumentCategoryCode?) -> Unit,
    onDocumentSelected: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Document Centre",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Refresh documents")
                    }
                    IconButton(onClick = { onUploadDocument(uiState.selectedCategory) }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Upload document")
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpCard(containerColor = NavyPrimary, borderColor = NavyPrimary) {
                    Text(
                        text = "Secure Document Vault · ${uiState.userFullName.ifBlank { "MSMP User" }}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text(
                        text = "Role: ${uiState.primaryRoleLabel.ifBlank { "Citizen" }} · ${uiState.documents.size} accessible vault documents · ${uiState.linkedAttachments.size} service attachments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                    )
                }

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Lock,
                    title = "Ownership & Role-Based Confidentiality Enforced",
                    message = "Picked files are copied into private app-managed internal storage on this device (no cross-device cloud sync). Confidential documents and service attachments are strictly filtered by ownership, category policy, and explicit grants.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Document Centre Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                MsmpPrimaryButton(
                    text = "Upload Document (Android Document Picker)",
                    onClick = { onUploadDocument(uiState.selectedCategory) }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DocumentCentreSection.entries.forEach { section ->
                        val count = when (section) {
                            DocumentCentreSection.MANAGED_DOCUMENTS -> uiState.documents.size
                            DocumentCentreSection.LINKED_ATTACHMENTS -> uiState.linkedAttachments.size
                        }
                        FilterChip(
                            selected = uiState.selectedSection == section,
                            onClick = { viewModel.selectSection(section) },
                            label = { Text("${section.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                MsmpTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::updateSearchQuery,
                    label = "Search documents",
                    placeholder = "Reference, title, filename, or description...",
                    leadingIcon = Icons.Outlined.Search
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = uiState.selectedCategory == null,
                        onClick = { viewModel.selectCategory(null) },
                        label = { Text("All Categories") }
                    )
                    DocumentCategoryCode.entries.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category.displayName) }
                        )
                    }
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Loading accessible documents...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    uiState.selectedSection == DocumentCentreSection.MANAGED_DOCUMENTS -> {
                        val docs = uiState.filteredDocuments
                        if (docs.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.FolderOpen,
                                    title = "No Managed Documents Found",
                                    message = "Upload a document using the Android document picker or clear active filters. Confidential documents owned by other users remain hidden.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                docs.forEach { doc ->
                                    ManagedDocumentCard(
                                        document = doc,
                                        onClick = { onDocumentSelected(doc.documentId) }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        val attachments = uiState.filteredLinkedAttachments
                        if (attachments.isEmpty()) {
                            MsmpCard {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.Description,
                                    title = "No Linked Service Attachments",
                                    message = "Attachments uploaded through Maintenance, Facility Bookings, Recruitment, or Finance Payment Proofs appear here for authorized owners and officers.",
                                    containerColor = AccentBlueSurface,
                                    contentColor = NavyPrimary
                                )
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                attachments.forEach { item ->
                                    LinkedAttachmentCard(item = item)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ManagedDocumentCard(
    document: ManagedDocumentDetail,
    onClick: () -> Unit
) {
    val updatedFormatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(document.updatedAtEpochMillis))
    val latest = document.latestVersion

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${document.documentReference} · ${document.categoryDisplayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = if (document.confidentiality == DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY) {
                        WarningContainer
                    } else {
                        AccentBlueSurface
                    }
                ) {
                    Text(
                        text = document.confidentiality.displayName.substringBefore(" ("),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (document.confidentiality == DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY) {
                            WarningAmber
                        } else {
                            NavyPrimary
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = document.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = document.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (latest != null) {
                Text(
                    text = "v${latest.versionNumber}: ${latest.fileName} (${latest.mimeType} · ${formatFileSizeReadable(latest.fileSizeBytes)})",
                    style = MaterialTheme.typography.labelMedium,
                    color = NavyPrimary
                )
            }

            Text(
                text = "Owner: ${document.ownerDisplayName} · Updated $updatedFormatted",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun LinkedAttachmentCard(item: LinkedModuleAttachmentItem) {
    val uploadedFormatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(item.uploadedAtEpochMillis))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = "${item.category.displayName} · Ref: ${item.sourceReference}",
                style = MaterialTheme.typography.labelMedium,
                color = NavyPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = item.documentLabel,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "File: ${item.fileName} · ${item.mimeType} · ${formatFileSizeReadable(item.fileSizeBytes)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Text(
                text = "Stored in ${item.relativeStoragePath} · Uploaded $uploadedFormatted",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
        }
    }
}
