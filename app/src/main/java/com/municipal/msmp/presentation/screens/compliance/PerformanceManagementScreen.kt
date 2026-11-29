package com.municipal.msmp.presentation.screens.compliance

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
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
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceIndicatorDetailRecord
import com.municipal.msmp.domain.model.PerformanceResultSummary
import com.municipal.msmp.domain.model.ReportingFrequency
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerformanceManagementScreen(
    viewModel: PerformanceManagementViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateIndicatorDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showRecordResultDialog by remember { mutableStateOf(false) }
    var attachEvidenceResult by remember { mutableStateOf<PerformanceResultSummary?>(null) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.attachEvidenceFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Performance & KPIs",
                onNavigateBack = {
                    if (uiState.selectedIndicatorId != null) {
                        viewModel.selectIndicator(null)
                    } else {
                        onNavigateBack()
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.canManageFramework && uiState.selectedIndicatorId == null) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateIndicatorDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Create KPI")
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompliancePrototypeBanner()

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Insights,
                    title = "Data Provenance Transparency",
                    message = "Every reported KPI figure is explicitly classified as Actual (Verified), Estimated, or Demonstration (Sample) so governance reviewers never confuse sample or estimated values with verified municipal outcomes.",
                    containerColor = WarningContainer,
                    contentColor = WarningAmber
                )

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Performance Record Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }
                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else if (!uiState.hasAccess) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = "You do not have permission to view performance indicators.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val detail = uiState.selectedIndicatorDetail
                    if (detail != null) {
                        IndicatorDetailView(
                            detail = detail,
                            canManageFramework = uiState.canManageFramework,
                            canRecordResults = uiState.canRecordResults,
                            onBackToList = { viewModel.selectIndicator(null) },
                            onOpenSetTarget = {
                                viewModel.clearFeedback()
                                showTargetDialog = true
                            },
                            onOpenRecordResult = {
                                viewModel.clearFeedback()
                                showRecordResultDialog = true
                            },
                            onOpenAttachEvidence = { res ->
                                viewModel.clearFeedback()
                                attachEvidenceResult = res
                            }
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FilterChip(
                                selected = uiState.classificationFilter == null,
                                onClick = { viewModel.updateClassificationFilter(null) },
                                label = { Text("All Data Types") }
                            )
                            PerformanceDataClassification.entries.forEach { cls ->
                                FilterChip(
                                    selected = uiState.classificationFilter == cls,
                                    onClick = { viewModel.updateClassificationFilter(cls) },
                                    label = { Text(cls.displayLabel) }
                                )
                            }
                        }

                        if (uiState.indicators.isEmpty()) {
                            MsmpCard {
                                Text("No performance indicators match the selected data classification.", color = TextSecondary)
                            }
                        } else {
                            uiState.indicators.forEach { indicator ->
                                PerformanceIndicatorCard(
                                    indicator = indicator,
                                    onClick = { viewModel.selectIndicator(indicator.indicatorId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateIndicatorDialog) {
        CreateIndicatorDialog(
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateIndicatorDialog = false },
            onSubmit = { title, desc, cat, deptId, ownerId, unit, direction, freq ->
                viewModel.createIndicator(title, desc, cat, deptId, ownerId, unit, direction, freq)
                showCreateIndicatorDialog = false
            }
        )
    }

    val selectedDetail = uiState.selectedIndicatorDetail
    if (showTargetDialog && selectedDetail != null) {
        SetPerformanceTargetDialog(
            unit = selectedDetail.summary.unitOfMeasurement,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showTargetDialog = false },
            onSubmit = { period, targetVal, warnVal, rationale ->
                val today = LocalDate.now()
                viewModel.setTarget(
                    indicatorId = selectedDetail.summary.indicatorId,
                    reportingPeriod = period,
                    targetValue = targetVal,
                    warningThresholdValue = warnVal,
                    periodStartEpochDay = today.minusDays(30).toEpochDay(),
                    periodEndEpochDay = today.plusDays(60).toEpochDay(),
                    rationale = rationale
                )
                showTargetDialog = false
            }
        )
    }

    if (showRecordResultDialog && selectedDetail != null) {
        RecordPerformanceResultDialog(
            detail = selectedDetail,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showRecordResultDialog = false },
            onSubmit = { period, actualVal, cls, note ->
                viewModel.recordResult(
                    indicatorId = selectedDetail.summary.indicatorId,
                    reportingPeriod = period,
                    actualValue = actualVal,
                    dataClassification = cls,
                    calculationNote = note
                )
                showRecordResultDialog = false
            }
        )
    }

    attachEvidenceResult?.let { targetRes ->
        var evTitle by remember(targetRes.resultId) { mutableStateOf("") }
        var evDesc by remember(targetRes.resultId) { mutableStateOf("") }
        var simulateLocal by remember(targetRes.resultId) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { attachEvidenceResult = null },
            title = { Text("Attach KPI Evidence (${targetRes.reportingPeriod})") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ComplianceInputField(value = evTitle, onValueChange = { evTitle = it }, label = "Evidence Title *")
                    ComplianceInputField(
                        value = evDesc,
                        onValueChange = { evDesc = it },
                        label = "Description *",
                        singleLine = false,
                        minLines = 2
                    )
                    MsmpOutlinedButton(
                        text = uiState.pickedEvidence?.fileName ?: "Pick Document (PDF / Image / TXT)",
                        onClick = { filePicker.launch(arrayOf("application/pdf", "image/*", "text/plain")) }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = simulateLocal, onCheckedChange = { simulateLocal = it })
                        Text("Simulate local prototype document if no device file picked", style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !uiState.isSubmitting,
                    onClick = {
                        viewModel.attachEvidenceToResult(targetRes.resultId, evTitle, evDesc, simulateLocal)
                        attachEvidenceResult = null
                    }
                ) { Text("Attach Evidence") }
            },
            dismissButton = {
                TextButton(onClick = { attachEvidenceResult = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IndicatorDetailView(
    detail: PerformanceIndicatorDetailRecord,
    canManageFramework: Boolean,
    canRecordResults: Boolean,
    onBackToList: () -> Unit,
    onOpenSetTarget: () -> Unit,
    onOpenRecordResult: () -> Unit,
    onOpenAttachEvidence: (PerformanceResultSummary) -> Unit
) {
    val ind = detail.summary
    MsmpOutlinedButton(text = "← All Indicators", onClick = onBackToList)

    MsmpCard {
        Text(
            text = "${ind.indicatorCode} · ${ind.category}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )
        Text(
            text = ind.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = NavyPrimary
        )
        Text(text = ind.description, style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider()
        Text(
            text = "${ind.responsibleDepartmentName} · Unit: ${ind.unitOfMeasurement} · ${ind.direction.displayLabel} · ${ind.reportingFrequency.displayLabel}",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        if (ind.isDemonstrationData) {
            ComplianceTagChip("Demo Indicator")
        }
    }

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (canManageFramework) {
            MsmpOutlinedButton(text = "Set Period Target", onClick = onOpenSetTarget)
        }
        if (canRecordResults) {
            MsmpPrimaryButton(text = "Record Result", onClick = onOpenRecordResult)
        }
    }

    Text(
        text = "Configured Targets (${detail.targets.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = NavyPrimary
    )
    if (detail.targets.isEmpty()) {
        MsmpCard {
            Text("No period targets set yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    } else {
        detail.targets.forEach { t ->
            MsmpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(t.reportingPeriod, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = NavyPrimary)
                    ComplianceTagChip(
                        label = "Target: ${ComplianceRiskPerformancePolicy.formatMetricValue(t.targetValue, ind.unitOfMeasurement)}",
                        backgroundColor = AccentBlueSurface,
                        textColor = NavyPrimary
                    )
                }
                Text(
                    text = "Warning Threshold: ${ComplianceRiskPerformancePolicy.formatMetricValue(t.warningThresholdValue, ind.unitOfMeasurement)} · ${t.targetRationale}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
    }

    Text(
        text = "Reported Results & Evidence (${detail.results.size})",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = NavyPrimary
    )
    if (detail.results.isEmpty()) {
        MsmpCard {
            Text("No performance results recorded yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    } else {
        detail.results.forEach { res ->
            MsmpCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${res.reportingPeriod}: ${ComplianceRiskPerformancePolicy.formatMetricValue(res.actualValue, ind.unitOfMeasurement)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = NavyPrimary
                    )
                    PerformanceStatusBadge(res.performanceStatus)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PerformanceDataClassificationBadge(res.dataClassification)
                    res.targetValue?.let {
                        ComplianceTagChip("Target: ${ComplianceRiskPerformancePolicy.formatMetricValue(it, ind.unitOfMeasurement)}")
                    }
                    res.attainmentPercentage?.let {
                        ComplianceTagChip("Attainment: ${ComplianceRiskPerformancePolicy.formatNumber(it)}%")
                    }
                }
                Text(text = res.calculationNote, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text(
                    text = "Recorded by ${res.recordedByName} · ${formatComplianceEpochMillis(res.recordedAtEpochMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                if (res.evidenceList.isNotEmpty()) {
                    HorizontalDivider()
                    res.evidenceList.forEach { ev ->
                        Text(
                            text = "• Evidence: ${ev.title} (${ev.fileName}) · ${ev.uploadedByName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NavyPrimary
                        )
                    }
                }
                if (canRecordResults) {
                    MsmpOutlinedButton(
                        text = "Attach Supporting Evidence",
                        onClick = { onOpenAttachEvidence(res) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateIndicatorDialog(
    departments: List<com.municipal.msmp.domain.model.ComplianceDepartmentOption>,
    employees: List<com.municipal.msmp.domain.model.ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Long, Long?, String, IndicatorDirection, ReportingFrequency) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SERVICE_DELIVERY") }
    var unit by remember { mutableStateOf("%") }
    var selectedDeptId by remember { mutableStateOf(departments.firstOrNull()?.departmentId ?: 0L) }
    var selectedOwnerId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var direction by remember { mutableStateOf(IndicatorDirection.HIGHER_IS_BETTER) }
    var frequency by remember { mutableStateOf(ReportingFrequency.QUARTERLY) }
    var deptExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Performance Indicator") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComplianceInputField(value = title, onValueChange = { title = it }, label = "Indicator Title *")
                ComplianceInputField(value = category, onValueChange = { category = it }, label = "Category *")
                ComplianceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Measurement Definition *",
                    singleLine = false,
                    minLines = 2
                )
                ComplianceInputField(value = unit, onValueChange = { unit = it }, label = "Unit of Measurement (e.g., %, hours, ZAR) *")
                ExposedDropdownMenuBox(expanded = deptExpanded, onExpandedChange = { deptExpanded = !deptExpanded }) {
                    val deptName = departments.firstOrNull { it.departmentId == selectedDeptId }?.name ?: "Select Department"
                    OutlinedTextField(
                        value = deptName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Responsible Department *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = deptExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = deptExpanded, onDismissRequest = { deptExpanded = false }) {
                        departments.forEach { d ->
                            DropdownMenuItem(text = { Text(d.name) }, onClick = { selectedDeptId = d.departmentId; deptExpanded = false })
                        }
                    }
                }
                Text("Direction", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                IndicatorDirection.entries.forEach { dir ->
                    FilterChip(selected = direction == dir, onClick = { direction = dir }, label = { Text(dir.displayLabel) })
                }
                Text("Reporting Frequency", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ReportingFrequency.entries.forEach { freq ->
                        FilterChip(selected = frequency == freq, onClick = { frequency = freq }, label = { Text(freq.displayLabel) })
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = { onSubmit(title, description, category, selectedDeptId, selectedOwnerId, unit, direction, frequency) }
            ) { Text("Create KPI") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SetPerformanceTargetDialog(
    unit: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, Double, Double, String) -> Unit
) {
    var period by remember { mutableStateOf("2026-Q4") }
    var targetText by remember { mutableStateOf("90") }
    var warnText by remember { mutableStateOf("80") }
    var rationale by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set KPI Period Target") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ComplianceInputField(value = period, onValueChange = { period = it }, label = "Reporting Period (e.g. 2026-Q4) *")
                ComplianceInputField(value = targetText, onValueChange = { targetText = it }, label = "Target Value ($unit) *", keyboardType = KeyboardType.Decimal)
                ComplianceInputField(value = warnText, onValueChange = { warnText = it }, label = "Warning Threshold ($unit) *", keyboardType = KeyboardType.Decimal)
                ComplianceInputField(value = rationale, onValueChange = { rationale = it }, label = "Target Rationale *", singleLine = false, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val tVal = targetText.trim().toDoubleOrNull() ?: 0.0
                    val wVal = warnText.trim().toDoubleOrNull() ?: tVal
                    onSubmit(period, tVal, wVal, rationale)
                }
            ) { Text("Save Target") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun RecordPerformanceResultDialog(
    detail: PerformanceIndicatorDetailRecord,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, Double, PerformanceDataClassification, String) -> Unit
) {
    val defaultPeriod = detail.targets.firstOrNull()?.reportingPeriod ?: "2026-Q4"
    var period by remember { mutableStateOf(defaultPeriod) }
    var actualText by remember { mutableStateOf("") }
    var classification by remember { mutableStateOf(PerformanceDataClassification.ACTUAL_VERIFIED) }
    var note by remember { mutableStateOf("") }

    val matchingTarget = detail.targets.firstOrNull { it.reportingPeriod.equals(period.trim(), ignoreCase = true) }
    val previewActual = actualText.trim().toDoubleOrNull()
    val liveEval = previewActual?.let {
        ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = it,
            targetValue = matchingTarget?.targetValue,
            warningThresholdValue = matchingTarget?.warningThresholdValue,
            direction = detail.summary.direction,
            unitOfMeasurement = detail.summary.unitOfMeasurement
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record KPI Result") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComplianceInputField(value = period, onValueChange = { period = it }, label = "Reporting Period *")
                ComplianceInputField(
                    value = actualText,
                    onValueChange = { actualText = it },
                    label = "Measured Value (${detail.summary.unitOfMeasurement}) *",
                    keyboardType = KeyboardType.Decimal
                )
                Text("Data Provenance Classification *", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                PerformanceDataClassification.entries.forEach { cls ->
                    FilterChip(
                        selected = classification == cls,
                        onClick = { classification = cls },
                        label = { Text(cls.displayLabel) }
                    )
                }
                liveEval?.let { eval ->
                    MsmpCard(containerColor = AccentBlueSurface) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Status Preview", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                            PerformanceStatusBadge(eval.status)
                        }
                        Text(eval.explanation, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                ComplianceInputField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Methodology / Basis Note *",
                    singleLine = false,
                    minLines = 2
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting && previewActual != null,
                onClick = {
                    if (previewActual != null) {
                        onSubmit(period, previewActual, classification, note)
                    }
                }
            ) { Text("Save Result") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
