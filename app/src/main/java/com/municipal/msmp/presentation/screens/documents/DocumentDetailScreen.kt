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
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.DocumentAccessLevel
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.formatFileSizeReadable
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.text.DateFormat
import java.util.Date

@Composable
fun DocumentDetailScreen(
    viewModel: DocumentDetailViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isArchivedSuccess) {
        if (uiState.isArchivedSuccess) {
            onNavigateBack()
        }
    }

    val versionPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadNewVersionFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Document Details",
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
                    .widthIn(max = 880.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Document Access or Validation Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                uiState.statusMessage?.let { status ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Updated",
                        message = status,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                when {
                    uiState.isLoading -> {
                        MsmpCard {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Text("Verifying permissions and loading document...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    uiState.document != null -> {
                        val doc = uiState.document!!
                        val createdFormatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(doc.createdAtEpochMillis))
                        val updatedFormatted = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
                            .format(Date(doc.updatedAtEpochMillis))

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${doc.documentReference} · ${doc.categoryDisplayName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NavyPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.extraSmall,
                                    color = AccentBlueSurface
                                ) {
                                    Text(
                                        text = "v${doc.currentVersionNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NavyPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = doc.title,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Text(
                                text = doc.description,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            HorizontalDivider(color = DividerLight)

                            Text(
                                text = "Owner: ${doc.ownerDisplayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Confidentiality: ${doc.confidentiality.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "Uploaded: $createdFormatted · Last updated: $updatedFormatted",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            doc.latestVersion?.let { latest ->
                                Text(
                                    text = "Current File: ${latest.fileName} (${latest.mimeType} · ${formatFileSizeReadable(latest.fileSizeBytes)})",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "Local Storage Path: ${latest.relativeStoragePath} · Verified on device: ${if (uiState.fileExistsLocally) "Yes" else "Not found"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }

                        uiState.textPreviewSnippet?.let { snippet ->
                            MsmpCard {
                                Text(
                                    text = "Local Text Preview",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = AccentBlueSurface
                                ) {
                                    Text(
                                        text = snippet,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "Version History (${doc.versions.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            doc.versions.forEach { ver ->
                                val verDate = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                    .format(Date(ver.uploadedAtEpochMillis))
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "v${ver.versionNumber} · ${ver.fileName} (${formatFileSizeReadable(ver.fileSizeBytes)})",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${ver.mimeType} · $verDate${ver.changeNotes?.let { " · $it" } ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                HorizontalDivider(color = DividerLight)
                            }

                            if (doc.canCurrentUserUploadVersion) {
                                MsmpTextField(
                                    value = uiState.versionNotes,
                                    onValueChange = viewModel::updateVersionNotes,
                                    label = "New Version Change Notes (optional)",
                                    placeholder = "Describe updates in this revision...",
                                    leadingIcon = null
                                )
                                MsmpOutlinedButton(
                                    text = if (uiState.isWorking) "Uploading Version..." else "Upload New Version",
                                    enabled = !uiState.isWorking,
                                    onClick = {
                                        versionPicker.launch(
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
                            }
                        }

                        if (doc.canCurrentUserManageAccess) {
                            MsmpCard {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = NavyPrimary)
                                    Text(
                                        text = "Access Permissions & Sharing",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = NavyPrimary
                                    )
                                }

                                if (doc.activeAccessGrants.isEmpty()) {
                                    Text(
                                        text = "No explicit user or role grants added beyond default category rules.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                } else {
                                    doc.activeAccessGrants.forEach { grant ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                val targetLabel = buildString {
                                                    grant.granteeUserId?.let { append("User #$it") }
                                                    grant.granteeRole?.let {
                                                        if (isNotEmpty()) append(" · ")
                                                        append("Role: ${it.displayName}")
                                                    }
                                                }
                                                Text(
                                                    text = "$targetLabel (${grant.accessLevel.displayName})",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                grant.notes?.let {
                                                    Text(
                                                        text = it,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { viewModel.revokeAccess(grant.accessId) }) {
                                                Icon(
                                                    imageVector = Icons.Outlined.DeleteOutline,
                                                    contentDescription = "Revoke access"
                                                )
                                            }
                                        }
                                        HorizontalDivider(color = DividerLight)
                                    }
                                }

                                Text(
                                    text = "Grant Access to Specific User or Role",
                                    style = MaterialTheme.typography.labelLarge
                                )
                                MsmpTextField(
                                    value = uiState.grantEmailInput,
                                    onValueChange = viewModel::updateGrantEmail,
                                    label = "Recipient User Email (optional)",
                                    placeholder = "user@municipal.gov",
                                    leadingIcon = Icons.Outlined.Email
                                )

                                Text(
                                    text = "Or Select Municipal Role",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilterChip(
                                        selected = uiState.grantRoleSelection == null,
                                        onClick = { viewModel.selectGrantRole(null) },
                                        label = { Text("None") }
                                    )
                                    UserRoleType.entries.filter { it.isEmployeeRole }.forEach { role ->
                                        FilterChip(
                                            selected = uiState.grantRoleSelection == role,
                                            onClick = { viewModel.selectGrantRole(role) },
                                            label = { Text(role.displayName) }
                                        )
                                    }
                                }

                                Text(
                                    text = "Permission Level",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DocumentAccessLevel.entries.forEach { level ->
                                        FilterChip(
                                            selected = uiState.grantAccessLevel == level,
                                            onClick = { viewModel.selectGrantAccessLevel(level) },
                                            label = { Text(level.displayName) }
                                        )
                                    }
                                }

                                MsmpTextField(
                                    value = uiState.grantNotes,
                                    onValueChange = viewModel::updateGrantNotes,
                                    label = "Access Reason / Notes (optional)",
                                    placeholder = "Reason for granting access...",
                                    leadingIcon = null
                                )

                                MsmpPrimaryButton(
                                    text = "Grant Document Access",
                                    enabled = !uiState.isWorking,
                                    onClick = viewModel::grantAccess
                                )

                                MsmpOutlinedButton(
                                    text = "Archive Document",
                                    enabled = !uiState.isWorking,
                                    onClick = viewModel::archiveDocument
                                )
                            }
                        }

                        MsmpNoticeBanner(
                            icon = Icons.Outlined.Info,
                            title = "Local Storage Prototype Disclosure",
                            message = "This document and its versions reside exclusively in local app-managed storage on this device. They are not synchronized to external phones or cloud storage.",
                            containerColor = AccentBlueSurface,
                            contentColor = NavyPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
