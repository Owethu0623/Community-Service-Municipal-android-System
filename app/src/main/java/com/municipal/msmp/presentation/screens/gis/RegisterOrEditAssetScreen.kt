package com.municipal.msmp.presentation.screens.gis

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.core.location.DeviceLocationHelper
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterOrEditAssetScreen(
    viewModel: RegisterOrEditAssetViewModel,
    onNavigateBack: () -> Unit,
    onAssetSaved: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.savedAssetId) {
        uiState.savedAssetId?.let { id ->
            onAssetSaved(id)
        }
    }

    var categoryExpanded by remember { mutableStateOf(false) }
    var departmentExpanded by remember { mutableStateOf(false) }
    var facilityExpanded by remember { mutableStateOf(false) }
    var wardExpanded by remember { mutableStateOf(false) }
    var suburbExpanded by remember { mutableStateOf(false) }

    val captureDeviceGps: () -> Unit = {
        val loc = DeviceLocationHelper.readBestLastKnownLocation(context)
        if (loc != null) {
            viewModel.applyGpsCoordinates(loc.latitude, loc.longitude)
        } else {
            viewModel.onGpsUnavailable(
                "Location permission granted, but no cached GPS fix was available. Enter ward, suburb, street, and optional coordinates manually."
            )
        }
    }

    val gpsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            captureDeviceGps()
        } else {
            viewModel.onGpsUnavailable(
                "GPS permission declined. Manual ward, suburb, street, landmark, and coordinate fields remain fully usable."
            )
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.isEditMode) "Edit Municipal Asset" else "Register Municipal Asset",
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
                if (!uiState.isLoading && !uiState.isAuthorized) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Permission Required",
                        message = "Only authorised municipal managers, administrators, supervisors, project managers, or fleet officers can register or edit asset records.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                    return@Column
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading asset registration form...")
                        }
                    }
                    return@Column
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation / Save Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                MsmpCard {
                    Text(
                        text = "Asset Identification & Department Ownership",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavyPrimary
                    )

                    if (uiState.isEditMode) {
                        Text(
                            text = "Asset Number: ${uiState.existingAssetNumber.orEmpty()}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NavyPrimary
                        )
                    } else {
                        MsmpTextField(
                            value = uiState.customAssetNumber,
                            onValueChange = viewModel::onCustomAssetNumberChange,
                            label = "Asset Number (Optional — leave blank to auto-generate)",
                            placeholder = "e.g. AST-RD-042",
                            leadingIcon = Icons.Outlined.Badge
                        )
                    }

                    MsmpTextField(
                        value = uiState.name,
                        onValueChange = viewModel::onNameChange,
                        label = "Asset Name *",
                        placeholder = "e.g. Oakdale Mini-Substation MS-07",
                        leadingIcon = Icons.Outlined.Badge
                    )

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = viewModel::onDescriptionChange,
                        label = { Text("Technical Description *") },
                        placeholder = { Text("Describe specification, capacity, construction, or role...") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )

                    val selectedCategory = uiState.categories.firstOrNull {
                        it.categoryId == uiState.selectedCategoryId
                    }
                    ExposedDropdownMenuBox(
                        expanded = categoryExpanded,
                        onExpandedChange = { categoryExpanded = !categoryExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.displayName ?: "Select Asset Category",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Asset Category *") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = categoryExpanded,
                            onDismissRequest = { categoryExpanded = false }
                        ) {
                            uiState.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.displayName) },
                                    onClick = {
                                        viewModel.selectCategory(cat)
                                        categoryExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    val selectedDept = uiState.departments.firstOrNull {
                        it.departmentId == uiState.selectedDepartmentId
                    }
                    ExposedDropdownMenuBox(
                        expanded = departmentExpanded,
                        onExpandedChange = { departmentExpanded = !departmentExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedDept?.name ?: "Select Responsible Department",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Responsible Department *") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = departmentExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = departmentExpanded,
                            onDismissRequest = { departmentExpanded = false }
                        ) {
                            uiState.departments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text("${dept.name} (${dept.departmentCode})") },
                                    onClick = {
                                        viewModel.selectDepartment(dept.departmentId)
                                        departmentExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    val selectedFacility = uiState.facilities.firstOrNull {
                        it.facilityId == uiState.selectedFacilityId
                    }
                    ExposedDropdownMenuBox(
                        expanded = facilityExpanded,
                        onExpandedChange = { facilityExpanded = !facilityExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedFacility?.name ?: "None (Standalone / Network Asset)",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Linked Municipal Facility (Optional)") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = facilityExpanded)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = facilityExpanded,
                            onDismissRequest = { facilityExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("None (Standalone / Network Asset)") },
                                onClick = {
                                    viewModel.selectFacility(null)
                                    facilityExpanded = false
                                }
                            )
                            uiState.facilities.forEach { fac ->
                                DropdownMenuItem(
                                    text = { Text("${fac.name} (${fac.facilityCode})") },
                                    onClick = {
                                        viewModel.selectFacility(fac.facilityId)
                                        facilityExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpTextField(
                            value = uiState.acquisitionDateText,
                            onValueChange = viewModel::onAcquisitionDateChange,
                            label = "Install / Acquisition Date *",
                            placeholder = "YYYY-MM-DD",
                            leadingIcon = Icons.Outlined.CalendarToday,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpTextField(
                            value = uiState.usefulLifeYearsText,
                            onValueChange = viewModel::onUsefulLifeChange,
                            label = "Useful Life (Years)",
                            placeholder = "e.g. 25",
                            leadingIcon = null,
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "Condition Rating",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssetConditionRating.entries.forEach { rating ->
                            FilterChip(
                                selected = uiState.selectedCondition == rating,
                                onClick = { viewModel.selectCondition(rating) },
                                label = { Text(rating.displayName) }
                            )
                        }
                    }

                    Text(
                        text = "Operational Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AssetOperationalStatus.entries.forEach { status ->
                            FilterChip(
                                selected = uiState.selectedOperationalStatus == status,
                                onClick = { viewModel.selectOperationalStatus(status) },
                                label = { Text(status.displayName) }
                            )
                        }
                    }
                }

                MsmpCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = NavyPrimary)
                            Text(
                                text = "Location & Optional GPS Coordinates",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                        }
                        if (uiState.latitudeText.isNotBlank() || uiState.longitudeText.isNotBlank()) {
                            TextButton(onClick = viewModel::clearCoordinates) {
                                Text("Clear GPS")
                            }
                        }
                    }

                    Text(
                        text = "GPS is optional. Always confirm ward, suburb, and street details; you may also capture current device GPS coordinates or type coordinates manually.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = wardExpanded,
                            onExpandedChange = { wardExpanded = !wardExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = uiState.wardName,
                                onValueChange = viewModel::onWardNameChange,
                                label = { Text("Municipal Ward *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = wardExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = wardExpanded,
                                onDismissRequest = { wardExpanded = false }
                            ) {
                                uiState.wards.forEach { ward ->
                                    DropdownMenuItem(
                                        text = { Text("${ward.wardName} (${ward.wardCode})") },
                                        onClick = {
                                            viewModel.selectWard(ward)
                                            wardExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = suburbExpanded,
                            onExpandedChange = { suburbExpanded = !suburbExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = uiState.suburbName,
                                onValueChange = viewModel::onSuburbNameChange,
                                label = { Text("Suburb / Area *") },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = suburbExpanded)
                                },
                                modifier = Modifier
                                    .menuAnchor()
                                    .fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = suburbExpanded,
                                onDismissRequest = { suburbExpanded = false }
                            ) {
                                uiState.suburbsForSelectedWard.forEach { suburb ->
                                    DropdownMenuItem(
                                        text = { Text("${suburb.suburbName} (${suburb.wardName})") },
                                        onClick = {
                                            viewModel.selectSuburb(suburb)
                                            suburbExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    MsmpTextField(
                        value = uiState.streetAddress,
                        onValueChange = viewModel::onStreetAddressChange,
                        label = "Street Address / Site Line *",
                        placeholder = "e.g. 14 Commissioner Street",
                        leadingIcon = Icons.Outlined.LocationOn
                    )

                    MsmpTextField(
                        value = uiState.landmark,
                        onValueChange = viewModel::onLandmarkChange,
                        label = "Nearest Landmark (Optional)",
                        placeholder = "e.g. Opposite Civic Library entrance",
                        leadingIcon = Icons.Outlined.LocationOn
                    )

                    OutlinedTextField(
                        value = uiState.locationDescription,
                        onValueChange = viewModel::onLocationDescriptionChange,
                        label = { Text("Exact Site / Access Description *") },
                        placeholder = { Text("Describe corner, verge, pump room, or pole position...") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )

                    MsmpTextField(
                        value = uiState.gisParcelCode,
                        onValueChange = viewModel::onGisParcelCodeChange,
                        label = "GIS Parcel / Erf Code (Optional)",
                        placeholder = "e.g. ERF-W01-1042",
                        leadingIcon = null
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MsmpTextField(
                            value = uiState.latitudeText,
                            onValueChange = viewModel::onLatitudeChange,
                            label = "Latitude (Optional)",
                            placeholder = "-26.20410",
                            leadingIcon = Icons.Outlined.MyLocation,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        MsmpTextField(
                            value = uiState.longitudeText,
                            onValueChange = viewModel::onLongitudeChange,
                            label = "Longitude (Optional)",
                            placeholder = "28.04730",
                            leadingIcon = Icons.Outlined.MyLocation,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    uiState.gpsFeedbackMessage?.let { feedback ->
                        Text(
                            text = feedback,
                            style = MaterialTheme.typography.bodySmall,
                            color = NavyPrimary
                        )
                    }

                    MsmpOutlinedButton(
                        text = "Capture Current Device GPS (Optional)",
                        onClick = {
                            if (DeviceLocationHelper.hasLocationPermission(context)) {
                                captureDeviceGps()
                            } else {
                                gpsPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                    )
                }

                if (uiState.isEditMode) {
                    MsmpCard {
                        Text(
                            text = "Audit Trail Reason",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        MsmpTextField(
                            value = uiState.updateReason,
                            onValueChange = viewModel::onUpdateReasonChange,
                            label = "Reason for Update *",
                            placeholder = "e.g. Updated GIS coordinates and condition rating",
                            leadingIcon = null
                        )
                    }
                }

                MsmpPrimaryButton(
                    text = if (uiState.isEditMode) "Save Asset Changes" else "Register Asset in Room",
                    onClick = viewModel::submit,
                    isLoading = uiState.isSubmitting
                )

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
