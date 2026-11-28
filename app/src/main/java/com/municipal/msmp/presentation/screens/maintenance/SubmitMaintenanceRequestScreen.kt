package com.municipal.msmp.presentation.screens.maintenance

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.domain.model.MunicipalWardDirectory
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSoft
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitMaintenanceRequestScreen(
    viewModel: SubmitMaintenanceRequestViewModel,
    attachmentStorageManager: AttachmentStorageManager,
    onNavigateBack: () -> Unit,
    onOpenRequestDetail: (Long) -> Unit,
    onOpenMyRequests: () -> Unit,
    onReturnToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        viewModel.onPhotosPicked(uris)
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            val location = readBestLastKnownLocation(context)
            if (location != null) {
                viewModel.onDeviceCoordinatesCaptured(location.latitude, location.longitude)
            } else {
                viewModel.onDeviceLocationUnavailable(
                    "Location permission granted, but no recent GPS fix is available on this device. Manual street details remain completely sufficient."
                )
            }
        } else {
            viewModel.onDeviceLocationUnavailable(
                "Location permission declined. Please enter the street name, suburb, and exact location description manually."
            )
        }
    }

    val topTitle = when (uiState.wizardStep) {
        RequestWizardStep.FORM -> if (uiState.isEditMode) "Edit Maintenance Request" else "Report Maintenance Issue"
        RequestWizardStep.REVIEW -> if (uiState.isEditMode) "Review Request Updates" else "Review Before Submitting"
        RequestWizardStep.CONFIRMED -> if (uiState.isEditMode) "Request Updated" else "Request Submitted"
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = topTitle,
                onNavigateBack = if (uiState.wizardStep == RequestWizardStep.CONFIRMED) {
                    null
                } else {
                    {
                        if (uiState.wizardStep == RequestWizardStep.REVIEW) {
                            viewModel.backToEditForm()
                        } else {
                            onNavigateBack()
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
                    .widthIn(max = 840.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoadingInitial) {
                    MsmpCard {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Loading maintenance form...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    when (uiState.wizardStep) {
                        RequestWizardStep.FORM -> RequestFormContent(
                            uiState = uiState,
                            attachmentStorageManager = attachmentStorageManager,
                            onCategorySelected = viewModel::selectCategory,
                            onTitleChanged = viewModel::onTitleChanged,
                            onDescriptionChanged = viewModel::onDescriptionChanged,
                            onStreetChanged = viewModel::onStreetNameChanged,
                            onSuburbChanged = viewModel::onSuburbChanged,
                            onLocationDescriptionChanged = viewModel::onLocationDescriptionChanged,
                            onWardChanged = viewModel::onMunicipalWardChanged,
                            onInstructionsChanged = viewModel::onAdditionalInstructionsChanged,
                            onRequestDeviceLocation = {
                                val hasFine = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                val hasCoarse = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasFine || hasCoarse) {
                                    val location = readBestLastKnownLocation(context)
                                    if (location != null) {
                                        viewModel.onDeviceCoordinatesCaptured(location.latitude, location.longitude)
                                    } else {
                                        viewModel.onDeviceLocationUnavailable(
                                            "No recent GPS coordinate cached on device. Manual street details remain primary."
                                        )
                                    }
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.ACCESS_FINE_LOCATION
                                        )
                                    )
                                }
                            },
                            onClearCoordinates = viewModel::clearDeviceCoordinates,
                            onPickPhotos = { imagePickerLauncher.launch("image/*") },
                            onRemovePhoto = viewModel::removePhoto,
                            onProceedToReview = viewModel::proceedToReview
                        )

                        RequestWizardStep.REVIEW -> RequestReviewContent(
                            uiState = uiState,
                            attachmentStorageManager = attachmentStorageManager,
                            onBackToEdit = viewModel::backToEditForm,
                            onConfirmSubmit = viewModel::confirmAndSubmit
                        )

                        RequestWizardStep.CONFIRMED -> RequestConfirmedContent(
                            uiState = uiState,
                            onOpenDetail = {
                                uiState.confirmedRequestId?.let(onOpenRequestDetail)
                            },
                            onOpenMyRequests = onOpenMyRequests,
                            onReturnToDashboard = onReturnToDashboard
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RequestFormContent(
    uiState: SubmitMaintenanceRequestUiState,
    attachmentStorageManager: AttachmentStorageManager,
    onCategorySelected: (Long) -> Unit,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onStreetChanged: (String) -> Unit,
    onSuburbChanged: (String) -> Unit,
    onLocationDescriptionChanged: (String) -> Unit,
    onWardChanged: (String) -> Unit,
    onInstructionsChanged: (String) -> Unit,
    onRequestDeviceLocation: () -> Unit,
    onClearCoordinates: () -> Unit,
    onPickPhotos: () -> Unit,
    onRemovePhoto: (String) -> Unit,
    onProceedToReview: () -> Unit
) {
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var wardDropdownExpanded by remember { mutableStateOf(false) }
    val selectedCategory = uiState.categories.firstOrNull { it.categoryId == uiState.selectedCategoryId }

    if (uiState.isEditMode && uiState.existingReference != null) {
        MsmpNoticeBanner(
            icon = Icons.Outlined.Info,
            title = "Editing ${uiState.existingReference}",
            message = "You can update problem details, street location, and photographs while this request awaits initial municipal assessment.",
            containerColor = AccentBlueSurface,
            contentColor = NavyPrimary
        )
    }

    if (uiState.submitErrorMessage != null) {
        MsmpNoticeBanner(
            icon = Icons.Outlined.ErrorOutline,
            title = "Validation Notice",
            message = uiState.submitErrorMessage,
            containerColor = ErrorContainer,
            contentColor = ErrorRed
        )
    }

    // 1. Category & Problem Details Card
    MsmpCard {
        Text(
            text = "1. Problem Details",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        ExposedDropdownMenuBox(
            expanded = categoryDropdownExpanded,
            onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedCategory?.name ?: "Select category",
                onValueChange = {},
                readOnly = true,
                label = { Text("Maintenance Category *") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                },
                isError = uiState.categoryError != null,
                supportingText = uiState.categoryError?.let { msg -> { Text(msg) } }
                    ?: selectedCategory?.let { cat -> { Text(cat.subTypesSummary) } },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            ExposedDropdownMenu(
                expanded = categoryDropdownExpanded,
                onDismissRequest = { categoryDropdownExpanded = false }
            ) {
                uiState.categories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(category.name, fontWeight = FontWeight.Medium)
                                Text(
                                    category.subTypesSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        },
                        onClick = {
                            onCategorySelected(category.categoryId)
                            categoryDropdownExpanded = false
                        }
                    )
                }
            }
        }

        MsmpTextField(
            value = uiState.title,
            onValueChange = onTitleChanged,
            label = "Request Title *",
            placeholder = "e.g. Burst water pipe near Oak Avenue corner",
            leadingIcon = Icons.Outlined.Title,
            errorMessage = uiState.titleError,
            imeAction = ImeAction.Next
        )

        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChanged,
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            maxLines = 7,
            label = { Text("Problem Description *") },
            placeholder = {
                Text("Describe severity, visible damage, safety risks, and how long the problem has been present...")
            },
            isError = uiState.descriptionError != null,
            supportingText = uiState.descriptionError?.let { msg -> { Text(msg) } }
                ?: { Text("${uiState.description.length}/1500 characters (minimum 15)") },
            shape = MaterialTheme.shapes.medium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )
    }

    // 2. Location Details Card
    MsmpCard {
        Text(
            text = "2. Problem Location",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        MsmpTextField(
            value = uiState.streetName,
            onValueChange = onStreetChanged,
            label = "Street Name / Nearest Road *",
            placeholder = "e.g. 48 Jacaranda Road",
            leadingIcon = Icons.Outlined.Place,
            errorMessage = uiState.streetNameError,
            imeAction = ImeAction.Next
        )

        MsmpTextField(
            value = uiState.suburbOrArea,
            onValueChange = onSuburbChanged,
            label = "Suburb / Area *",
            placeholder = "e.g. Westview North",
            leadingIcon = Icons.Outlined.LocationOn,
            errorMessage = uiState.suburbError,
            imeAction = ImeAction.Next
        )

        MsmpTextField(
            value = uiState.locationDescription,
            onValueChange = onLocationDescriptionChanged,
            label = "Exact Location Description *",
            placeholder = "e.g. Opposite municipal library entrance, south kerb",
            leadingIcon = Icons.Outlined.Description,
            errorMessage = uiState.locationDescriptionError,
            imeAction = ImeAction.Next
        )

        ExposedDropdownMenuBox(
            expanded = wardDropdownExpanded,
            onExpandedChange = { wardDropdownExpanded = !wardDropdownExpanded }
        ) {
            OutlinedTextField(
                value = uiState.municipalWard.ifBlank { "Optional — Not specified" },
                onValueChange = {},
                readOnly = true,
                label = { Text("Municipal Ward (Optional)") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = wardDropdownExpanded)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline
                )
            )
            ExposedDropdownMenu(
                expanded = wardDropdownExpanded,
                onDismissRequest = { wardDropdownExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Not specified") },
                    onClick = {
                        onWardChanged("")
                        wardDropdownExpanded = false
                    }
                )
                MunicipalWardDirectory.AVAILABLE_WARDS.forEach { ward ->
                    DropdownMenuItem(
                        text = { Text(ward) },
                        onClick = {
                            onWardChanged(ward)
                            wardDropdownExpanded = false
                        }
                    )
                }
            }
        }

        MsmpTextField(
            value = uiState.additionalInstructions,
            onValueChange = onInstructionsChanged,
            label = "Additional Instructions (Optional)",
            placeholder = "e.g. Gate code, landmark, or daytime access note",
            leadingIcon = Icons.Outlined.Info,
            imeAction = ImeAction.Done
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = AccentBlueSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = null,
                        tint = NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Optional GPS Coordinates",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                }

                if (uiState.latitude != null && uiState.longitude != null) {
                    Text(
                        text = String.format(
                            Locale.US,
                            "Attached coordinates: %.5f, %.5f",
                            uiState.latitude,
                            uiState.longitude
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = SuccessGreen
                    )
                    MsmpTextButton(
                        text = "Remove GPS Coordinates",
                        onClick = onClearCoordinates
                    )
                } else {
                    Text(
                        text = "You can optionally attach your device location, or rely purely on the street details entered above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    MsmpOutlinedButton(
                        text = "Use Current Device Location (Optional)",
                        onClick = onRequestDeviceLocation
                    )
                }

                if (uiState.deviceLocationMessage != null) {
                    Text(
                        text = uiState.deviceLocationMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }

    // 3. Supporting Photographs Card
    MsmpCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "3. Supporting Photographs (Optional)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NavyPrimary
                )
                Text(
                    text = "Up to ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} images (JPG, PNG, WEBP · max 5 MB each)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Text(
                text = "${uiState.photos.size}/${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST}",
                style = MaterialTheme.typography.labelLarge,
                color = NavyPrimary
            )
        }

        if (uiState.photoFeedbackMessage != null) {
            MsmpNoticeBanner(
                icon = Icons.Outlined.ErrorOutline,
                title = "Photograph Notice",
                message = uiState.photoFeedbackMessage,
                containerColor = ErrorContainer,
                contentColor = ErrorRed
            )
        }

        if (uiState.photos.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.photos.forEach { photo ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .width(140.dp)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                ManagedAttachmentThumbnail(
                                    relativeStoragePath = photo.relativeStoragePath,
                                    storageManager = attachmentStorageManager,
                                    contentDescription = photo.fileName,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(92.dp)
                                )
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clickable { onRemovePhoto(photo.localId) },
                                    shape = MaterialTheme.shapes.small,
                                    color = ErrorContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = "Remove ${photo.fileName}",
                                        tint = ErrorRed,
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = photo.fileName,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = formatFileSizeReadable(photo.fileSizeBytes),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        MsmpOutlinedButton(
            text = if (uiState.isCopyingPhotos) "Saving Selected Photographs..." else "Add Photographs from Device",
            onClick = onPickPhotos,
            enabled = !uiState.isCopyingPhotos && uiState.photos.size < AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST
        )
    }

    MsmpPrimaryButton(
        text = if (uiState.isEditMode) "Review Changes" else "Review Before Submission",
        onClick = onProceedToReview,
        enabled = !uiState.isCopyingPhotos
    )
}

@Composable
private fun RequestReviewContent(
    uiState: SubmitMaintenanceRequestUiState,
    attachmentStorageManager: AttachmentStorageManager,
    onBackToEdit: () -> Unit,
    onConfirmSubmit: () -> Unit
) {
    val selectedCategory = uiState.categories.firstOrNull { it.categoryId == uiState.selectedCategoryId }

    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Pre-Submission Verification",
        message = "Verify your category, street location, and photographs before creating your municipal service ticket.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary
    )

    if (uiState.submitErrorMessage != null) {
        MsmpNoticeBanner(
            icon = Icons.Outlined.ErrorOutline,
            title = "Submission Error",
            message = uiState.submitErrorMessage,
            containerColor = ErrorContainer,
            contentColor = ErrorRed
        )
    }

    MsmpCard {
        Text(
            text = "Summary of Maintenance Request",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = NavyPrimary
        )

        ReviewFieldRow(label = "Service Category", value = selectedCategory?.name ?: "Selected Category")
        ReviewFieldRow(label = "Title", value = uiState.title.trim())
        ReviewFieldRow(label = "Description", value = uiState.description.trim())
        ReviewFieldRow(label = "Street / Nearest Road", value = uiState.streetName.trim())
        ReviewFieldRow(label = "Suburb / Area", value = uiState.suburbOrArea.trim())
        ReviewFieldRow(label = "Location Description", value = uiState.locationDescription.trim())
        if (uiState.municipalWard.isNotBlank()) {
            ReviewFieldRow(label = "Municipal Ward", value = uiState.municipalWard)
        }
        if (uiState.additionalInstructions.isNotBlank()) {
            ReviewFieldRow(label = "Additional Instructions", value = uiState.additionalInstructions.trim())
        }
        if (uiState.latitude != null && uiState.longitude != null) {
            ReviewFieldRow(
                label = "Device GPS Coordinates",
                value = String.format(Locale.US, "%.5f, %.5f", uiState.latitude, uiState.longitude)
            )
        }
        ReviewFieldRow(
            label = "Supporting Photographs",
            value = if (uiState.photos.isEmpty()) "None attached" else "${uiState.photos.size} photograph(s) attached"
        )

        if (uiState.photos.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                uiState.photos.forEach { photo ->
                    ManagedAttachmentThumbnail(
                        relativeStoragePath = photo.relativeStoragePath,
                        storageManager = attachmentStorageManager,
                        contentDescription = photo.fileName,
                        modifier = Modifier.size(88.dp)
                    )
                }
            }
        }
    }

    MsmpPrimaryButton(
        text = if (uiState.isEditMode) "Save Request Updates" else "Confirm & Submit Request",
        onClick = onConfirmSubmit,
        isLoading = uiState.isSubmitting
    )

    MsmpOutlinedButton(
        text = "Back to Edit Details",
        onClick = onBackToEdit,
        enabled = !uiState.isSubmitting
    )
}

@Composable
private fun RequestConfirmedContent(
    uiState: SubmitMaintenanceRequestUiState,
    onOpenDetail: () -> Unit,
    onOpenMyRequests: () -> Unit,
    onReturnToDashboard: () -> Unit
) {
    MsmpCard(
        containerColor = SuccessContainer.copy(alpha = 0.45f),
        borderColor = SuccessGreen.copy(alpha = 0.35f)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = SuccessGreen,
                modifier = Modifier.size(32.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (uiState.isEditMode) "Request Updated" else "Maintenance Request Submitted",
                    style = MaterialTheme.typography.titleLarge,
                    color = SuccessGreen
                )
                if (uiState.confirmedReference != null) {
                    Text(
                        text = "Reference: ${uiState.confirmedReference}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                }
            }
        }

        Text(
            text = uiState.confirmationNotice
                ?: "Your maintenance service request has been recorded.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Submitted Title: ${uiState.title.trim()}",
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = "Location: ${uiState.streetName.trim()}, ${uiState.suburbOrArea.trim()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = "Status: ${if (uiState.isEditMode) "Updated & Active" else "Submitted — awaiting municipal intake review"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = NavyPrimary
                )
            }
        }
    }

    if (uiState.confirmedRequestId != null) {
        MsmpPrimaryButton(
            text = "View Request Details & Timeline",
            onClick = onOpenDetail
        )
    }

    MsmpOutlinedButton(
        text = "View My Maintenance Requests",
        onClick = onOpenMyRequests
    )

    MsmpTextButton(
        text = "Return to Citizen Dashboard",
        onClick = onReturnToDashboard,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ReviewFieldRow(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@SuppressLint("MissingPermission")
private fun readBestLastKnownLocation(context: Context): Location? {
    return try {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = manager.getProviders(true)
        providers
            .mapNotNull { provider ->
                runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            }
            .maxByOrNull { it.time }
    } catch (_: SecurityException) {
        null
    } catch (_: Exception) {
        null
    }
}
