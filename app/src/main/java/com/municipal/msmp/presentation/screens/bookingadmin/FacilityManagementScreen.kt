package com.municipal.msmp.presentation.screens.bookingadmin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.RateType
import com.municipal.msmp.domain.model.UpsertFacilityInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.screens.facility.FacilityAvailabilityBadge
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun FacilityManagementScreen(
    viewModel: FacilityManagementViewModel,
    onNavigateBack: () -> Unit,
    onOpenOperatingHours: (Long) -> Unit,
    onOpenClosures: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var editingFacility by remember { mutableStateOf<FacilityDetail?>(null) }
    var showFacilityDialog by remember { mutableStateOf(false) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var rateTargetFacility by remember { mutableStateOf<FacilityDetail?>(null) }
    var requirementTargetFacility by remember { mutableStateOf<FacilityDetail?>(null) }

    if (showFacilityDialog) {
        val existing = editingFacility
        var code by remember(existing?.facilityId) { mutableStateOf(existing?.facilityCode ?: "") }
        var name by remember(existing?.facilityId) { mutableStateOf(existing?.name ?: "") }
        var desc by remember(existing?.facilityId) { mutableStateOf(existing?.description ?: "") }
        var address by remember(existing?.facilityId) { mutableStateOf(existing?.physicalAddress ?: "") }
        var suburb by remember(existing?.facilityId) { mutableStateOf(existing?.suburbOrArea ?: "") }
        var ward by remember(existing?.facilityId) { mutableStateOf(existing?.municipalWard ?: "") }
        var capacityStr by remember(existing?.facilityId) { mutableStateOf(existing?.capacity?.toString() ?: "100") }
        var features by remember(existing?.facilityId) { mutableStateOf(existing?.featuresSummary ?: "") }
        var selectedCatId by remember(existing?.facilityId, uiState.categories) {
            mutableLongStateOf(existing?.category?.categoryId ?: uiState.categories.firstOrNull()?.categoryId ?: 1L)
        }
        var availability by remember(existing?.facilityId) {
            mutableStateOf(existing?.availabilityStatus ?: FacilityAvailabilityStatus.AVAILABLE)
        }
        var isActive by remember(existing?.facilityId) { mutableStateOf(existing?.isActive ?: true) }
        var catExpanded by remember { mutableStateOf(false) }
        var statusExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showFacilityDialog = false },
            title = { Text(if (existing == null) "Add Municipal Facility" else "Edit ${existing.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Facility Code *") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Facility Name *") }, singleLine = true)
                    Box {
                        val catName = uiState.categories.firstOrNull { it.categoryId == selectedCatId }?.name ?: "Select Category"
                        OutlinedButton(onClick = { catExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Category: $catName")
                        }
                        DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                            uiState.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.name) },
                                    onClick = {
                                        selectedCatId = cat.categoryId
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description *") }, minLines = 2)
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Physical Address *") }, singleLine = true)
                    OutlinedTextField(value = suburb, onValueChange = { suburb = it }, label = { Text("Suburb / Area *") }, singleLine = true)
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Municipal Ward") }, singleLine = true)
                    OutlinedTextField(
                        value = capacityStr,
                        onValueChange = { capacityStr = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Capacity *") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = features,
                        onValueChange = { features = it },
                        label = { Text("Features (comma-separated)") },
                        minLines = 2
                    )
                    Box {
                        OutlinedButton(onClick = { statusExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Availability: ${availability.displayName}")
                        }
                        DropdownMenu(expanded = statusExpanded, onDismissRequest = { statusExpanded = false }) {
                            FacilityAvailabilityStatus.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.displayName) },
                                    onClick = {
                                        availability = st
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Facility Active")
                        Switch(checked = isActive, onCheckedChange = { isActive = it })
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.upsertFacility(
                            UpsertFacilityInput(
                                facilityId = existing?.facilityId,
                                facilityCode = code,
                                categoryId = selectedCatId,
                                name = name,
                                description = desc,
                                physicalAddress = address,
                                suburbOrArea = suburb,
                                municipalWard = ward,
                                capacity = capacityStr.toIntOrNull() ?: 0,
                                featuresSummary = features,
                                availabilityStatus = availability,
                                isActive = isActive
                            )
                        )
                        showFacilityDialog = false
                    }
                ) { Text("Save Facility") }
            },
            dismissButton = {
                TextButton(onClick = { showFacilityDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showCategoryDialog) {
        var catCode by remember { mutableStateOf("") }
        var catName by remember { mutableStateOf("") }
        var catDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCategoryDialog = false },
            title = { Text("Add Facility Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = catCode, onValueChange = { catCode = it }, label = { Text("Category Code *") }, singleLine = true)
                    OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Category Name *") }, singleLine = true)
                    OutlinedTextField(value = catDesc, onValueChange = { catDesc = it }, label = { Text("Description") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.upsertCategory(null, catCode, catName, catDesc)
                        showCategoryDialog = false
                    }
                ) { Text("Save Category") }
            },
            dismissButton = {
                TextButton(onClick = { showCategoryDialog = false }) { Text("Cancel") }
            }
        )
    }

    rateTargetFacility?.let { facility ->
        var rateName by remember { mutableStateOf("") }
        var rateType by remember { mutableStateOf(RateType.HOURLY) }
        var randsInput by remember { mutableStateOf("") }
        var rateNotes by remember { mutableStateOf("") }
        var typeExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { rateTargetFacility = null },
            title = { Text("Rates · ${facility.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    facility.rates.forEach { rate ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${rate.rateName}: ${rate.formattedAmount}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.deactivateRate(rate.rateId) }) {
                                Text("Archive", color = ErrorRed)
                            }
                        }
                    }
                    OutlinedTextField(value = rateName, onValueChange = { rateName = it }, label = { Text("New Rate Label *") }, singleLine = true)
                    Box {
                        OutlinedButton(onClick = { typeExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("Rate Type: ${rateType.displayName}")
                        }
                        DropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                            RateType.entries.forEach { rt ->
                                DropdownMenuItem(
                                    text = { Text(rt.displayName) },
                                    onClick = {
                                        rateType = rt
                                        typeExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = randsInput,
                        onValueChange = { randsInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Amount (ZAR whole Rands) *") },
                        singleLine = true
                    )
                    OutlinedTextField(value = rateNotes, onValueChange = { rateNotes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cents = (randsInput.toLongOrNull() ?: 0L) * 100L
                        viewModel.addRate(facility.facilityId, rateName, rateType, cents, rateNotes)
                        rateTargetFacility = null
                    }
                ) { Text("Add Rate") }
            },
            dismissButton = {
                TextButton(onClick = { rateTargetFacility = null }) { Text("Close") }
            }
        )
    }

    requirementTargetFacility?.let { facility ->
        var reqTitle by remember { mutableStateOf("") }
        var reqDesc by remember { mutableStateOf("") }
        var mandatory by remember { mutableStateOf(true) }
        var requiresDoc by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { requirementTargetFacility = null },
            title = { Text("Requirements · ${facility.name}") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    facility.requirements.forEach { req ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(req.title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = { viewModel.deactivateRequirement(req.requirementId) }) {
                                Text("Remove", color = ErrorRed)
                            }
                        }
                    }
                    OutlinedTextField(value = reqTitle, onValueChange = { reqTitle = it }, label = { Text("Requirement Title *") }, singleLine = true)
                    OutlinedTextField(value = reqDesc, onValueChange = { reqDesc = it }, label = { Text("Requirement Description *") }, minLines = 2)
                    Row(
                        modifier = Modifier.clickable { mandatory = !mandatory },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = mandatory, onCheckedChange = { mandatory = it })
                        Text("Mandatory Requirement")
                    }
                    Row(
                        modifier = Modifier.clickable { requiresDoc = !requiresDoc },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = requiresDoc, onCheckedChange = { requiresDoc = it })
                        Text("Requires Supporting Document Upload")
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.addRequirement(facility.facilityId, reqTitle, reqDesc, mandatory, requiresDoc)
                        requirementTargetFacility = null
                    }
                ) { Text("Add Requirement") }
            },
            dismissButton = {
                TextButton(onClick = { requirementTargetFacility = null }) { Text("Close") }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Facility Administration",
                onNavigateBack = onNavigateBack,
                actions = {
                    IconButton(onClick = {
                        editingFacility = null
                        showFacilityDialog = true
                    }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add Facility")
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                uiState.actionSuccessMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.actionErrorMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Notice",
                        message = msg,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MsmpPrimaryButton(
                        text = "Add Municipal Facility",
                        onClick = {
                            editingFacility = null
                            showFacilityDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MsmpOutlinedButton(
                        text = "Add Category",
                        onClick = { showCategoryDialog = true },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (uiState.isLoading) {
                    MsmpCard {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator()
                            Text("Loading municipal facilities...")
                        }
                    }
                } else {
                    uiState.facilities.forEach { facility ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = facility.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = NavyPrimary
                                        )
                                        Text(
                                            text = "${facility.facilityCode} · ${facility.category.name} · Capacity ${facility.capacity}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    FacilityAvailabilityBadge(
                                        status = facility.availabilityStatus,
                                        isActive = facility.isActive
                                    )
                                }

                                Text(
                                    text = "${facility.physicalAddress} · ${facility.rateSummary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (facility.isActive) "Active in Directory" else "Deactivated (Historical bookings preserved)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (facility.isActive) SuccessGreen else ErrorRed
                                    )
                                    Switch(
                                        checked = facility.isActive,
                                        onCheckedChange = { checked ->
                                            viewModel.setFacilityStatus(
                                                facilityId = facility.facilityId,
                                                isActive = checked,
                                                availability = if (checked) FacilityAvailabilityStatus.AVAILABLE else FacilityAvailabilityStatus.CLOSED
                                            )
                                        }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpOutlinedButton(
                                        text = "Edit Details",
                                        onClick = {
                                            editingFacility = facility
                                            showFacilityDialog = true
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Hours",
                                        onClick = { onOpenOperatingHours(facility.facilityId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Closures",
                                        onClick = { onOpenClosures(facility.facilityId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MsmpOutlinedButton(
                                        text = "Rates (${facility.rates.size})",
                                        onClick = { rateTargetFacility = facility },
                                        modifier = Modifier.weight(1f)
                                    )
                                    MsmpOutlinedButton(
                                        text = "Requirements (${facility.requirements.size})",
                                        onClick = { requirementTargetFacility = facility },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
