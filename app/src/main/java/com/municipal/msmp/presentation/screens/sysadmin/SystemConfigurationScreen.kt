package com.municipal.msmp.presentation.screens.sysadmin

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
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
import com.municipal.msmp.domain.model.DepartmentConfigItem
import com.municipal.msmp.domain.model.SystemSettingCategory
import com.municipal.msmp.domain.model.SystemSettingItem
import com.municipal.msmp.domain.model.SystemSettingValueType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SystemConfigurationScreen(
    viewModel: SystemConfigurationViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var editingSetting by remember { mutableStateOf<SystemSettingItem?>(null) }
    var editingDepartment by remember { mutableStateOf<DepartmentConfigItem?>(null) }
    var showCreateDepartment by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "System Configuration",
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
                SystemAdminPrototypeBanner()

                uiState.actionMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = if (uiState.actionIsError) Icons.Outlined.ErrorOutline else Icons.Outlined.CheckCircle,
                        title = if (uiState.actionIsError) "Configuration Validation" else "Configuration Saved",
                        message = msg,
                        containerColor = if (uiState.actionIsError) ErrorContainer else SuccessContainer,
                        contentColor = if (uiState.actionIsError) ErrorRed else SuccessGreen
                    )
                }

                if (!uiState.isLoading && !uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Denied",
                        message = "System configuration is restricted strictly to active System Administrator accounts.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else if (uiState.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    MsmpCard {
                        SysAdminSectionHeader(
                            title = "Configuration Domains",
                            subtitle = "Manage municipal details, notifications, reference prefixes, document rules, demo-data banners, security thresholds, and municipal departments."
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !uiState.showDepartmentsTab && uiState.selectedCategory == null,
                                onClick = { viewModel.selectSettingsCategory(null) },
                                label = { Text("All Settings") }
                            )
                            SystemSettingCategory.entries.forEach { category ->
                                FilterChip(
                                    selected = !uiState.showDepartmentsTab && uiState.selectedCategory == category,
                                    onClick = { viewModel.selectSettingsCategory(category) },
                                    label = { Text(category.displayLabel) }
                                )
                            }
                            FilterChip(
                                selected = uiState.showDepartmentsTab,
                                onClick = { viewModel.openDepartmentsSection() },
                                label = { Text("Manage Departments (${uiState.departments.size})") }
                            )
                        }
                    }

                    if (uiState.showDepartmentsTab) {
                        MsmpPrimaryButton(
                            text = "Create Municipal Department",
                            onClick = { showCreateDepartment = true }
                        )
                        uiState.departments.forEach { dept ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${dept.name} (${dept.departmentCode})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = dept.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    SysAdminTagChip(
                                        label = if (dept.isActive) "Active" else "Inactive",
                                        backgroundColor = if (dept.isActive) SuccessContainer else SurfaceVariantGrey,
                                        textColor = if (dept.isActive) SuccessGreen else TextSecondary
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (dept.officeLocation.isNotBlank()) {
                                        SysAdminTagChip("Office: ${dept.officeLocation}")
                                    }
                                    if (dept.contactEmail.isNotBlank()) {
                                        SysAdminTagChip("Email: ${dept.contactEmail}")
                                    }
                                    if (dept.isDemonstrationData) {
                                        SysAdminTagChip("Demo", WarningContainer, WarningAmber)
                                    }
                                }
                                TextButton(onClick = { editingDepartment = dept }) {
                                    Text("Edit Department")
                                }
                            }
                        }
                    } else {
                        uiState.settings.forEach { setting ->
                            MsmpCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = setting.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "${setting.category.displayLabel} · ${setting.settingKey}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    SysAdminTagChip(setting.valueType.code, AccentBlueSurface, NavyPrimary)
                                }
                                Text(
                                    text = "Current Value: ${setting.value}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = setting.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Updated: ${formatSysAdminTimestamp(setting.updatedAtEpochMillis)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted
                                    )
                                    TextButton(onClick = { editingSetting = setting }) {
                                        Text("Edit Setting")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingSetting?.let { setting ->
        EditSystemSettingDialog(
            setting = setting,
            onDismiss = { editingSetting = null },
            onConfirm = { newValue ->
                viewModel.updateSetting(setting.settingKey, newValue)
                editingSetting = null
            }
        )
    }

    if (showCreateDepartment || editingDepartment != null) {
        EditDepartmentDialog(
            existing = editingDepartment,
            onDismiss = {
                showCreateDepartment = false
                editingDepartment = null
            },
            onConfirm = { code, name, description, office, email, isActive ->
                viewModel.saveDepartment(
                    departmentId = editingDepartment?.departmentId,
                    departmentCode = code,
                    name = name,
                    description = description,
                    officeLocation = office,
                    contactEmail = email,
                    isActive = isActive
                )
                showCreateDepartment = false
                editingDepartment = null
            }
        )
    }
}

@Composable
private fun EditSystemSettingDialog(
    setting: SystemSettingItem,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var valueText by remember { mutableStateOf(setting.value) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${setting.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = setting.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                if (setting.valueType == SystemSettingValueType.BOOLEAN) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = valueText == "true",
                            onClick = { valueText = "true" },
                            label = { Text("true (Enabled)") }
                        )
                        FilterChip(
                            selected = valueText == "false",
                            onClick = { valueText = "false" },
                            label = { Text("false (Disabled)") }
                        )
                    }
                } else {
                    SysAdminInputField(
                        value = valueText,
                        onValueChange = { valueText = it },
                        label = "Value (${setting.valueType.code})",
                        singleLine = setting.valueType != SystemSettingValueType.TEXT
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(valueText.trim()) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun EditDepartmentDialog(
    existing: DepartmentConfigItem?,
    onDismiss: () -> Unit,
    onConfirm: (code: String, name: String, description: String, office: String, email: String, isActive: Boolean) -> Unit
) {
    var code by remember { mutableStateOf(existing?.departmentCode.orEmpty()) }
    var name by remember { mutableStateOf(existing?.name.orEmpty()) }
    var description by remember { mutableStateOf(existing?.description.orEmpty()) }
    var office by remember { mutableStateOf(existing?.officeLocation.orEmpty()) }
    var email by remember { mutableStateOf(existing?.contactEmail.orEmpty()) }
    var isActive by remember { mutableStateOf(existing?.isActive ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Create Department" else "Edit ${existing.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SysAdminInputField(value = code, onValueChange = { code = it; error = null }, label = "Department Code (e.g. WATER_OPS)")
                SysAdminInputField(value = name, onValueChange = { name = it; error = null }, label = "Department Name")
                SysAdminInputField(value = description, onValueChange = { description = it; error = null }, label = "Description", singleLine = false, minLines = 2)
                SysAdminInputField(value = office, onValueChange = { office = it }, label = "Office Location")
                SysAdminInputField(value = email, onValueChange = { email = it }, label = "Contact Email")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isActive, onCheckedChange = { isActive = it })
                    Text("Department Active", style = MaterialTheme.typography.bodySmall)
                }
                error?.let {
                    Text(it, style = MaterialTheme.typography.labelSmall, color = ErrorRed)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (code.trim().length < 2 || name.trim().length < 2 || description.trim().length < 5) {
                        error = "Enter valid code, name, and description (5+ characters)."
                    } else {
                        onConfirm(code, name, description, office, email, isActive)
                    }
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
