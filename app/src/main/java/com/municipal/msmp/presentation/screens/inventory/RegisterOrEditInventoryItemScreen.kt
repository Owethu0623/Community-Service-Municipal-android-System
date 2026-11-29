package com.municipal.msmp.presentation.screens.inventory

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.InventoryCategoryOption
import com.municipal.msmp.domain.model.InventoryDepartmentOption
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryLocationOption
import com.municipal.msmp.domain.model.SaveInventoryItemInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.TextSecondary
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterOrEditInventoryItemScreen(
    viewModel: RegisterOrEditInventoryItemViewModel,
    onNavigateBack: () -> Unit,
    onItemSaved: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var itemCode by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var unitOfMeasurement by remember { mutableStateOf("units") }
    var quantityText by remember { mutableStateOf("0") }
    var reorderLevelText by remember { mutableStateOf("10") }
    var targetMaxText by remember { mutableStateOf("50") }
    var unitCostRandsText by remember { mutableStateOf("0.00") }
    var selectedCategory by remember { mutableStateOf<InventoryCategoryOption?>(null) }
    var selectedLocation by remember { mutableStateOf<InventoryLocationOption?>(null) }
    var selectedDepartment by remember { mutableStateOf<InventoryDepartmentOption?>(null) }
    var markDiscontinued by remember { mutableStateOf(false) }

    var catExpanded by remember { mutableStateOf(false) }
    var locExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var formInitialized by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.isLoading, uiState.existingItem) {
        if (!uiState.isLoading && !formInitialized) {
            val detail = uiState.existingItem
            if (detail != null) {
                val s = detail.summary
                itemCode = s.itemCode
                name = s.name
                description = s.description
                unitOfMeasurement = s.unitOfMeasurement
                quantityText = s.quantityOnHand.toString()
                reorderLevelText = s.reorderLevel.toString()
                targetMaxText = (detail.reorderConfig?.targetMaxLevel ?: (s.reorderLevel * 2.0)).toString()
                unitCostRandsText = String.format(java.util.Locale.US, "%.2f", s.unitCostCents / 100.0)
                selectedCategory = uiState.categories.firstOrNull { it.categoryId == s.categoryId }
                selectedLocation = uiState.locations.firstOrNull { it.locationId == s.storageLocationId }
                selectedDepartment = uiState.departments.firstOrNull { it.departmentId == s.departmentId }
                markDiscontinued = s.status == InventoryItemStatus.DISCONTINUED
            } else {
                selectedCategory = uiState.categories.firstOrNull()
                selectedLocation = uiState.locations.firstOrNull()
                selectedDepartment = uiState.departments.firstOrNull()
            }
            formInitialized = true
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = if (uiState.isEditing) "Edit Inventory Item" else "Register Inventory Item",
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
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.canManageRegister) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Permission Restricted",
                        message = "Only Stores Officers, Administrators, or Department Managers may register or edit inventory catalogue items.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val displayedErr = validationError ?: uiState.errorMessage
                    displayedErr?.let { err ->
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Validation Error",
                            message = err,
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "Item Specification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        MsmpTextField(
                            value = itemCode,
                            onValueChange = { itemCode = it },
                            label = "Unique Item Code (e.g. INV-WTR-200) *",
                            leadingIcon = null
                        )
                        MsmpTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = "Item Name *",
                            leadingIcon = null
                        )
                        MsmpTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = "Description *",
                            leadingIcon = null,
                            singleLine = false
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = unitOfMeasurement,
                                onValueChange = { unitOfMeasurement = it },
                                label = "Unit (bags, units, m) *",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = unitCostRandsText,
                                onValueChange = { unitCostRandsText = it },
                                label = "Unit Cost (R) *",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (!uiState.isEditing) {
                            MsmpTextField(
                                value = quantityText,
                                onValueChange = { quantityText = it },
                                label = "Opening Stock Quantity *",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal
                            )
                        } else {
                            Text(
                                text = "Current Stock On Hand: ${quantityText} ${unitOfMeasurement} (Protected: record Stock Movements to change stock balances.)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            MsmpTextField(
                                value = reorderLevelText,
                                onValueChange = { reorderLevelText = it },
                                label = "Reorder Level *",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = targetMaxText,
                                onValueChange = { targetMaxText = it },
                                label = "Target Max Level *",
                                leadingIcon = null,
                                keyboardType = KeyboardType.Decimal,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    MsmpCard {
                        Text(
                            text = "Classification & Storage Assignment",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )

                        ExposedDropdownMenuBox(
                            expanded = catExpanded,
                            onExpandedChange = { catExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedCategory?.name ?: "Select Category",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Category *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = catExpanded,
                                onDismissRequest = { catExpanded = false }
                            ) {
                                uiState.categories.forEach { cat ->
                                    DropdownMenuItem(
                                        text = { Text(cat.name) },
                                        onClick = {
                                            selectedCategory = cat
                                            catExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = locExpanded,
                            onExpandedChange = { locExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedLocation?.let { "${it.locationCode} · ${it.name}" }
                                    ?: "Select Storage Location",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Storage Location *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = locExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = locExpanded,
                                onDismissRequest = { locExpanded = false }
                            ) {
                                uiState.locations.forEach { loc ->
                                    DropdownMenuItem(
                                        text = { Text("${loc.locationCode} · ${loc.name} (${loc.aisleOrBin})") },
                                        onClick = {
                                            selectedLocation = loc
                                            locExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = deptExpanded,
                            onExpandedChange = { deptExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = selectedDepartment?.name ?: "Select Department",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Custodian Department *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = deptExpanded,
                                onDismissRequest = { deptExpanded = false }
                            ) {
                                uiState.departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept.name) },
                                        onClick = {
                                            selectedDepartment = dept
                                            deptExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = markDiscontinued,
                                onCheckedChange = { markDiscontinued = it }
                            )
                            Text(
                                text = "Mark item Discontinued (prevents future issues & requests)",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    MsmpPrimaryButton(
                        text = if (uiState.isSubmitting) {
                            "Saving..."
                        } else if (uiState.isEditing) {
                            "Save Item Changes"
                        } else {
                            "Register Inventory Item"
                        },
                        enabled = !uiState.isSubmitting,
                        onClick = {
                            val qty = quantityText.trim().toDoubleOrNull()
                            val reorder = reorderLevelText.trim().toDoubleOrNull()
                            val targetMax = targetMaxText.trim().toDoubleOrNull()
                            val unitCostRands = unitCostRandsText.trim().toDoubleOrNull()
                            val cat = selectedCategory
                            val loc = selectedLocation
                            val dept = selectedDepartment
                            when {
                                qty == null || qty < 0.0 ->
                                    validationError = "Enter a valid non-negative stock quantity."
                                reorder == null || reorder < 0.0 ->
                                    validationError = "Enter a valid non-negative reorder level."
                                targetMax == null || targetMax < reorder ->
                                    validationError = "Target max stock must be >= reorder level."
                                unitCostRands == null || unitCostRands < 0.0 ->
                                    validationError = "Enter a valid non-negative unit cost in Rands."
                                cat == null || loc == null || dept == null ->
                                    validationError = "Select category, storage location, and department."
                                else -> {
                                    validationError = null
                                    viewModel.saveItem(
                                        SaveInventoryItemInput(
                                            itemId = uiState.existingItem?.summary?.itemId,
                                            itemCode = itemCode,
                                            name = name,
                                            description = description,
                                            categoryId = cat.categoryId,
                                            unitOfMeasurement = unitOfMeasurement,
                                            initialOrCurrentQuantity = qty,
                                            reorderLevel = reorder,
                                            targetMaxLevel = targetMax,
                                            unitCostCents = (unitCostRands * 100.0).roundToLong(),
                                            storageLocationId = loc.locationId,
                                            departmentId = dept.departmentId,
                                            markDiscontinued = markDiscontinued
                                        ),
                                        onSaved = onItemSaved
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
