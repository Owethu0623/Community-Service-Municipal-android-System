package com.municipal.msmp.presentation.screens.documents

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.formatFileSizeReadable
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
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun UploadDocumentScreen(
    viewModel: UploadDocumentViewModel,
    onNavigateBack: () -> Unit,
    onDocumentUploaded: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.createdDocumentId) {
        val createdId = uiState.createdDocumentId
        if (createdId != null) {
            onDocumentUploaded(createdId)
        }
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachPickedDocument(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Upload Document",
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
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "App-Managed Internal Storage",
                    message = "Selected files (PDF, JPG, PNG, WEBP, TXT up to 10 MB) are validated and copied directly into private app-managed internal storage with durable Room metadata.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation or Access Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Preparing upload categories...", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } else {
                    MsmpCard {
                        Text(
                            text = "1. Pick File via Android Document Picker",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        MsmpOutlinedButton(
                            text = if (uiState.stagedFile == null) {
                                "Select File (PDF, JPG, PNG, WEBP, TXT)"
                            } else {
                                "Replace Selected File"
                            },
                            onClick = {
                                documentPicker.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "image/jpeg",
                                        "image/png",
                                        "image/webp",
                                        "text/plain"
                                    )
                                )
                            }
                        )

                        uiState.stagedFile?.let { file ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = "File Copied & Verified",
                                message = "${file.fileName}\nType: ${file.mimeType} · Size: ${formatFileSizeReadable(file.fileSizeBytes)}",
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "2. Category & Confidentiality",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        Text(
                            text = "Document Category",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            uiState.availableCategories.forEach { category ->
                                FilterChip(
                                    selected = uiState.selectedCategory == category.categoryCode,
                                    onClick = { viewModel.selectCategory(category.categoryCode) },
                                    label = { Text(category.displayName) }
                                )
                            }
                        }
                        uiState.availableCategories
                            .firstOrNull { it.categoryCode == uiState.selectedCategory }
                            ?.let { activeCat ->
                                Text(
                                    text = activeCat.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }

                        Text(
                            text = "Confidentiality & Access Policy",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            uiState.allowedConfidentialityLevels.forEach { level ->
                                FilterChip(
                                    selected = uiState.selectedConfidentiality == level,
                                    onClick = { viewModel.selectConfidentiality(level) },
                                    label = { Text(level.displayName) }
                                )
                            }
                        }
                        Text(
                            text = uiState.selectedConfidentiality.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "3. Document Metadata",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        MsmpTextField(
                            value = uiState.title,
                            onValueChange = viewModel::updateTitle,
                            label = "Document Title *",
                            placeholder = "e.g. Certified National ID Copy",
                            leadingIcon = Icons.Outlined.Description
                        )

                        OutlinedTextField(
                            value = uiState.description,
                            onValueChange = viewModel::updateDescription,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Description *") },
                            placeholder = { Text("Summarize the purpose and context of this document...") },
                            minLines = 3,
                            maxLines = 5,
                            shape = MaterialTheme.shapes.medium,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface
                            )
                        )

                        MsmpTextField(
                            value = uiState.changeNotes,
                            onValueChange = viewModel::updateChangeNotes,
                            label = "Version Notes (optional)",
                            placeholder = "Initial upload notes...",
                            leadingIcon = null
                        )

                        MsmpPrimaryButton(
                            text = if (uiState.isSaving) "Saving Document..." else "Save Document to Vault",
                            enabled = !uiState.isSaving,
                            onClick = viewModel::submitDocument
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
