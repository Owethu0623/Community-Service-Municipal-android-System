package com.municipal.msmp.presentation.screens.procurement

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierUpsertInput
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SupplierDirectoryScreen(
    viewModel: SupplierDirectoryViewModel,
    onNavigateBack: () -> Unit,
    onOpenSupplierDetail: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Supplier Directory & Vetting",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManageSuppliers) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Register Supplier")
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
                if (!uiState.canViewSensitive && uiState.hasAccess) {
                    RestrictedComplianceNoticeCard()
                }
                if (uiState.feedbackMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Supplier Register Updated",
                        message = uiState.feedbackMessage!!,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                if (uiState.errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Supplier Validation Notice",
                        message = uiState.errorMessage!!,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view the municipal supplier register.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    ProcurementInputField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        label = "Search suppliers by code, name, category, or contact"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = uiState.selectedStatus == null,
                            onClick = { viewModel.onStatusFilterChange(null) },
                            label = { Text("All (${uiState.suppliers.size})") }
                        )
                        SupplierStatus.entries.forEach { st ->
                            FilterChip(
                                selected = uiState.selectedStatus == st,
                                onClick = { viewModel.onStatusFilterChange(st) },
                                label = { Text(st.displayLabel) }
                            )
                        }
                    }

                    val list = uiState.filteredSuppliers
                    if (list.isEmpty()) {
                        MsmpCard {
                            Text(
                                text = "No suppliers match the selected filter.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    } else {
                        list.forEach { sup ->
                            SupplierSummaryCard(
                                supplier = sup,
                                onClick = { onOpenSupplierDetail(sup.supplierId) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var supplierCode by remember { mutableStateOf("SUP-") }
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("CIVIL_ROADS") }
        var contactPerson by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var physicalAddress by remember { mutableStateOf("") }
        var registrationNumber by remember { mutableStateOf("") }
        var taxVatNumber by remember { mutableStateOf("") }
        var csdNumber by remember { mutableStateOf("MAAA") }
        var bbbeeLevel by remember { mutableStateOf("Level 1 Contributor") }
        var status by remember { mutableStateOf(SupplierStatus.PENDING_VERIFICATION) }
        var statusExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Register Municipal Supplier", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProcurementInputField(supplierCode, { supplierCode = it }, "Supplier Reference Code *")
                    ProcurementInputField(name, { name = it }, "Supplier Legal Name *")
                    ProcurementInputField(category, { category = it }, "Category (e.g. WATER_PLUMBING) *")
                    ExposedDropdownMenuBox(
                        expanded = statusExpanded,
                        onExpandedChange = { statusExpanded = !statusExpanded }
                    ) {
                        OutlinedTextField(
                            value = status.displayLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Initial Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(statusExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = statusExpanded,
                            onDismissRequest = { statusExpanded = false }
                        ) {
                            SupplierStatus.entries.forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt.displayLabel) },
                                    onClick = {
                                        status = opt
                                        statusExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    ProcurementInputField(contactPerson, { contactPerson = it }, "Contact Person *")
                    ProcurementInputField(phone, { phone = it }, "Phone *", keyboardType = KeyboardType.Phone)
                    ProcurementInputField(email, { email = it }, "Email *", keyboardType = KeyboardType.Email)
                    ProcurementInputField(physicalAddress, { physicalAddress = it }, "Physical Address *", singleLine = false, minLines = 2)
                    ProcurementInputField(registrationNumber, { registrationNumber = it }, "Company Registration No. *")
                    ProcurementInputField(taxVatNumber, { taxVatNumber = it }, "Tax / VAT Number *")
                    ProcurementInputField(csdNumber, { csdNumber = it }, "CSD Reference *")
                    ProcurementInputField(bbbeeLevel, { bbbeeLevel = it }, "B-BBEE Level")
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.saveSupplier(
                            SupplierUpsertInput(
                                supplierCode = supplierCode,
                                name = name,
                                category = category,
                                status = status,
                                contactPerson = contactPerson,
                                phone = phone,
                                email = email,
                                physicalAddress = physicalAddress,
                                registrationNumber = registrationNumber,
                                taxVatNumber = taxVatNumber,
                                csdNumber = csdNumber,
                                bbbeeLevel = bbbeeLevel
                            )
                        ) {
                            showCreateDialog = false
                        }
                    }
                ) {
                    Text(if (uiState.isSubmitting) "Saving..." else "Save Supplier")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}
