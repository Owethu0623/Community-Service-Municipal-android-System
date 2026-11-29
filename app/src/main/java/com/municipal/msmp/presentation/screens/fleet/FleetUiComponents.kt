package com.municipal.msmp.presentation.screens.fleet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.municipal.msmp.domain.model.AssignmentStatus
import com.municipal.msmp.domain.model.FleetDepartmentOption
import com.municipal.msmp.domain.model.FleetEmployeeOption
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.RegisterDriverInput
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleMaintenanceStatus
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.SurfaceVariantGrey
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.text.DateFormat
import java.time.LocalDate
import java.util.Date

@Composable
fun FleetTagChip(
    label: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = backgroundColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun VehicleStatusBadge(
    status: VehicleOperationalStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        VehicleOperationalStatus.AVAILABLE -> SuccessContainer to SuccessGreen
        VehicleOperationalStatus.ASSIGNED -> AccentBlueSurface to NavyPrimary
        VehicleOperationalStatus.IN_MAINTENANCE -> WarningContainer to WarningAmber
        VehicleOperationalStatus.OUT_OF_SERVICE -> ErrorContainer to ErrorRed
        VehicleOperationalStatus.DECOMMISSIONED -> SurfaceVariantGrey to TextSecondary
    }
    FleetTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun VehicleConditionBadge(
    condition: VehicleConditionRating,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (condition) {
        VehicleConditionRating.EXCELLENT,
        VehicleConditionRating.GOOD -> SuccessContainer to SuccessGreen
        VehicleConditionRating.FAIR -> AccentBlueSurface to NavyPrimary
        VehicleConditionRating.POOR -> WarningContainer to WarningAmber
        VehicleConditionRating.CRITICAL -> ErrorContainer to ErrorRed
    }
    FleetTagChip(label = condition.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun AssignmentStatusBadge(
    status: AssignmentStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        AssignmentStatus.ACTIVE -> AccentBlueSurface to NavyPrimary
        AssignmentStatus.RETURNED -> SuccessContainer to SuccessGreen
        AssignmentStatus.CANCELLED -> SurfaceVariantGrey to TextSecondary
    }
    FleetTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun VehicleMaintenanceStatusBadge(
    status: VehicleMaintenanceStatus,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (status) {
        VehicleMaintenanceStatus.IN_PROGRESS -> WarningContainer to WarningAmber
        VehicleMaintenanceStatus.COMPLETED -> SuccessContainer to SuccessGreen
        VehicleMaintenanceStatus.CANCELLED -> SurfaceVariantGrey to TextSecondary
    }
    FleetTagChip(label = status.displayName, backgroundColor = bg, textColor = fg, modifier = modifier)
}

@Composable
fun LocalFleetPrototypeNotice(
    modifier: Modifier = Modifier
) {
    MsmpNoticeBanner(
        icon = Icons.Outlined.Info,
        title = "Local Single-Device Fleet Prototype",
        message = "Records labeled (Demo) are pre-seeded demonstration vehicles, drivers, and logs. All fleet register updates, assignments, trips, servicing, fuel logs, and attached vehicle documents persist locally in Room on this device and do not synchronise between phones.",
        containerColor = AccentBlueSurface,
        contentColor = NavyPrimary,
        modifier = modifier
    )
}

fun formatFleetTimestamp(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT)
        .format(Date(epochMillis))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterDriverDialog(
    departments: List<FleetDepartmentOption>,
    employees: List<FleetEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (RegisterDriverInput) -> Unit
) {
    var selectedEmployee by remember { mutableStateOf<FleetEmployeeOption?>(null) }
    var selectedDept by remember { mutableStateOf(departments.firstOrNull()) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var licenceNo by remember { mutableStateOf("") }
    var licenceCode by remember { mutableStateOf("C1") }
    var licenceExpiry by remember { mutableStateOf(LocalDate.now().plusYears(2).toString()) }
    var prdpExpiry by remember { mutableStateOf("") }
    var empExpanded by remember { mutableStateOf(false) }
    var deptExpanded by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Municipal Driver", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (localError != null) {
                    Text(
                        text = localError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorRed
                    )
                }
                if (employees.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = empExpanded,
                        onExpandedChange = { empExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedEmployee?.let { "${it.fullName} (${it.employeeNumber})" } ?: "Unlinked / External Driver",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Link Employee Profile (Optional)") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = empExpanded,
                            onDismissRequest = { empExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("No Linked Profile (Manual Entry)") },
                                onClick = {
                                    selectedEmployee = null
                                    empExpanded = false
                                }
                            )
                            employees.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text("${emp.fullName} · ${emp.employeeNumber}") },
                                    onClick = {
                                        selectedEmployee = emp
                                        if (fullName.isBlank()) fullName = emp.fullName.removeSuffix(" (Demo)")
                                        if (phone.isBlank()) phone = emp.phoneNumber
                                        departments.firstOrNull { it.departmentId == emp.departmentId }?.let {
                                            selectedDept = it
                                        }
                                        empExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                if (departments.isNotEmpty()) {
                    ExposedDropdownMenuBox(
                        expanded = deptExpanded,
                        onExpandedChange = { deptExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedDept?.name ?: "Select Department",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Department") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = deptExpanded,
                            onDismissRequest = { deptExpanded = false }
                        ) {
                            departments.forEach { dept ->
                                DropdownMenuItem(
                                    text = { Text(dept.name) },
                                    onClick = {
                                        selectedDept = dept
                                        deptExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                MsmpTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = "Driver Full Name",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone Number",
                    leadingIcon = null,
                    keyboardType = KeyboardType.Phone
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MsmpTextField(
                        value = licenceNo,
                        onValueChange = { licenceNo = it },
                        label = "Licence Number",
                        leadingIcon = null,
                        modifier = Modifier.weight(1.4f)
                    )
                    MsmpTextField(
                        value = licenceCode,
                        onValueChange = { licenceCode = it },
                        label = "Code",
                        leadingIcon = null,
                        modifier = Modifier.weight(0.6f)
                    )
                }
                MsmpTextField(
                    value = licenceExpiry,
                    onValueChange = { licenceExpiry = it },
                    label = "Licence Expiry (YYYY-MM-DD)",
                    leadingIcon = null
                )
                MsmpTextField(
                    value = prdpExpiry,
                    onValueChange = { prdpExpiry = it },
                    label = "PrDP Expiry (Optional YYYY-MM-DD)",
                    leadingIcon = null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val expDay = FleetPolicy.parseIsoDateEpochDay(licenceExpiry)
                    if (expDay == null) {
                        localError = "Enter a valid licence expiry date (YYYY-MM-DD)."
                        return@TextButton
                    }
                    val prdpDay = if (prdpExpiry.isBlank()) null else {
                        FleetPolicy.parseIsoDateEpochDay(prdpExpiry) ?: run {
                            localError = "Enter PrDP expiry as YYYY-MM-DD or leave blank."
                            return@TextButton
                        }
                    }
                    onSubmit(
                        RegisterDriverInput(
                            employeeProfileId = selectedEmployee?.employeeProfileId,
                            departmentId = selectedDept?.departmentId,
                            fullName = fullName,
                            phoneNumber = phone,
                            licenceNumber = licenceNo,
                            licenceCode = licenceCode,
                            licenceExpiryEpochDay = expDay,
                            prdpExpiryEpochDay = prdpDay
                        )
                    )
                }
            ) {
                Text(if (isSubmitting) "Saving..." else "Register Driver")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
