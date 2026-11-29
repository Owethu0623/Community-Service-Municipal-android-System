package com.municipal.msmp.presentation.screens.compliance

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
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.municipal.msmp.domain.model.RiskRating
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskScoringMethod
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RiskRegisterScreen(
    viewModel: RiskRegisterViewModel,
    onOpenRiskDetail: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateRiskDialog by remember { mutableStateOf(false) }
    var showScoringConfigDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Municipal Risk Register",
                onNavigateBack = onNavigateBack
            )
        },
        floatingActionButton = {
            if (uiState.canManageRisks) {
                FloatingActionButton(
                    onClick = {
                        viewModel.clearFeedback()
                        showCreateRiskDialog = true
                    },
                    containerColor = NavyPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Register Risk")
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

                uiState.feedbackMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Risk Register Updated",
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
                        message = "You do not have permission to view the risk register.",
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                } else {
                    val cfg = uiState.scoringConfig
                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Calculate, contentDescription = null, tint = NavyPrimary)
                                Column {
                                    Text(
                                        text = "Active Risk Scoring Method: ${cfg.method.displayLabel}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = NavyPrimary
                                    )
                                    Text(
                                        text = "${cfg.method.formulaSummary} · Bands: Low <${cfg.mediumThreshold}, Med ${cfg.mediumThreshold}-${cfg.highThreshold - 1}, High ${cfg.highThreshold}-${cfg.criticalThreshold - 1}, Crit ≥${cfg.criticalThreshold}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        if (uiState.canConfigureScoring) {
                            MsmpOutlinedButton(
                                text = "Configure Scoring Methodology",
                                onClick = {
                                    viewModel.clearFeedback()
                                    showScoringConfigDialog = true
                                }
                            )
                        }
                    }

                    ComplianceInputField(
                        value = uiState.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        label = "Search risks by code, title, category, or department"
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = uiState.activeOnly,
                            onClick = { viewModel.updateActiveOnly(!uiState.activeOnly) },
                            label = { Text(if (uiState.activeOnly) "Open Risks Only" else "Include Closed") }
                        )
                        FilterChip(
                            selected = uiState.selectedRating == null,
                            onClick = { viewModel.updateSelectedRating(null) },
                            label = { Text("All Ratings") }
                        )
                        RiskRating.entries.forEach { rating ->
                            FilterChip(
                                selected = uiState.selectedRating == rating,
                                onClick = { viewModel.updateSelectedRating(rating) },
                                label = { Text(rating.displayLabel) }
                            )
                        }
                    }

                    val items = uiState.filteredRisks
                    if (items.isEmpty()) {
                        MsmpCard {
                            Text("No risks match the selected filters.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    } else {
                        items.forEach { risk ->
                            RiskSummaryCard(risk = risk, onClick = { onOpenRiskDetail(risk.riskId) })
                        }
                    }
                }
            }
        }
    }

    if (showScoringConfigDialog) {
        ConfigureRiskScoringDialog(
            current = uiState.scoringConfig,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showScoringConfigDialog = false },
            onApply = { cfg, recalc ->
                viewModel.updateScoringConfig(cfg, recalc)
                showScoringConfigDialog = false
            }
        )
    }

    if (showCreateRiskDialog) {
        CreateRiskDialog(
            scoringConfig = uiState.scoringConfig,
            departments = uiState.departments,
            employees = uiState.employees,
            isSubmitting = uiState.isSubmitting,
            onDismiss = { showCreateRiskDialog = false },
            onSubmit = { title, desc, cat, l, i, deptId, ownerId, mitigation, reviewEpoch, status ->
                viewModel.saveRisk(title, desc, cat, l, i, deptId, ownerId, mitigation, reviewEpoch, status)
                showCreateRiskDialog = false
            }
        )
    }
}

@Composable
private fun ConfigureRiskScoringDialog(
    current: RiskScoringConfig,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onApply: (RiskScoringConfig, Boolean) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(current.method) }
    var lWeightText by remember { mutableStateOf(current.likelihoodWeight.toString()) }
    var iWeightText by remember { mutableStateOf(current.impactWeight.toString()) }
    var medText by remember { mutableStateOf(current.mediumThreshold.toString()) }
    var highText by remember { mutableStateOf(current.highThreshold.toString()) }
    var critText by remember { mutableStateOf(current.criticalThreshold.toString()) }
    var recalculateOpen by remember { mutableStateOf(true) }
    var localError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Risk Scoring Model") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                localError?.let { Text(it, color = ErrorRed, style = MaterialTheme.typography.bodySmall) }
                RiskScoringMethod.entries.forEach { method ->
                    FilterChip(
                        selected = selectedMethod == method,
                        onClick = {
                            selectedMethod = method
                            val def = RiskScoringConfig.defaultFor(method)
                            lWeightText = def.likelihoodWeight.toString()
                            iWeightText = def.impactWeight.toString()
                            medText = def.mediumThreshold.toString()
                            highText = def.highThreshold.toString()
                            critText = def.criticalThreshold.toString()
                        },
                        label = { Text(method.displayLabel) }
                    )
                }
                if (selectedMethod == RiskScoringMethod.WEIGHTED_SUM_5X5) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ComplianceInputField(
                            value = lWeightText,
                            onValueChange = { lWeightText = it },
                            label = "Likelihood Weight",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                        ComplianceInputField(
                            value = iWeightText,
                            onValueChange = { iWeightText = it },
                            label = "Impact Weight",
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComplianceInputField(
                        value = medText,
                        onValueChange = { medText = it },
                        label = "Medium ≥",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ComplianceInputField(
                        value = highText,
                        onValueChange = { highText = it },
                        label = "High ≥",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ComplianceInputField(
                        value = critText,
                        onValueChange = { critText = it },
                        label = "Critical ≥",
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = recalculateOpen, onCheckedChange = { recalculateOpen = it })
                    Text("Recalculate all open/active risks with new explanation", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val candidate = RiskScoringConfig(
                        method = selectedMethod,
                        likelihoodWeight = lWeightText.toIntOrNull() ?: 1,
                        impactWeight = iWeightText.toIntOrNull() ?: 1,
                        mediumThreshold = medText.toIntOrNull() ?: 6,
                        highThreshold = highText.toIntOrNull() ?: 12,
                        criticalThreshold = critText.toIntOrNull() ?: 20
                    )
                    val err = candidate.validationError()
                    if (err != null) {
                        localError = err
                        return@TextButton
                    }
                    onApply(candidate, recalculateOpen)
                }
            ) { Text("Save Configuration") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateRiskDialog(
    scoringConfig: RiskScoringConfig,
    departments: List<com.municipal.msmp.domain.model.ComplianceDepartmentOption>,
    employees: List<com.municipal.msmp.domain.model.ComplianceEmployeeOption>,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, Int, Int, Long, Long?, String, Long, RiskStatus) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("OPERATIONAL") }
    var likelihood by remember { mutableIntStateOf(3) }
    var impact by remember { mutableIntStateOf(4) }
    var selectedDeptId by remember { mutableStateOf(departments.firstOrNull()?.departmentId ?: 0L) }
    var selectedOwnerId by remember { mutableStateOf<Long?>(employees.firstOrNull()?.userId) }
    var mitigationSummary by remember { mutableStateOf("") }
    var reviewDaysText by remember { mutableStateOf("30") }
    var deptExpanded by remember { mutableStateOf(false) }
    var empExpanded by remember { mutableStateOf(false) }

    val liveCalc = ComplianceRiskPerformancePolicy.calculateRiskScore(likelihood, impact, scoringConfig)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Municipal Risk") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ComplianceInputField(value = title, onValueChange = { title = it }, label = "Risk Title *")
                ComplianceInputField(value = category, onValueChange = { category = it }, label = "Category *")
                ComplianceInputField(
                    value = description,
                    onValueChange = { description = it },
                    label = "Description *",
                    singleLine = false,
                    minLines = 2
                )
                Text("Likelihood (1–5): $likelihood", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        FilterChip(
                            selected = likelihood == lvl,
                            onClick = { likelihood = lvl },
                            label = { Text("$lvl") }
                        )
                    }
                }
                Text("Impact (1–5): $impact", style = MaterialTheme.typography.labelMedium, color = NavyPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { lvl ->
                        FilterChip(
                            selected = impact == lvl,
                            onClick = { impact = lvl },
                            label = { Text("$lvl") }
                        )
                    }
                }
                MsmpCard(containerColor = AccentBlueSurface) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Live Score Preview", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = NavyPrimary)
                        RiskRatingBadge(liveCalc.rating, liveCalc.scoreValue)
                    }
                    Text(liveCalc.explanation, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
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
                ExposedDropdownMenuBox(expanded = empExpanded, onExpandedChange = { empExpanded = !empExpanded }) {
                    val ownerName = employees.firstOrNull { it.userId == selectedOwnerId }?.fullName ?: "Unassigned"
                    OutlinedTextField(
                        value = ownerName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Risk Owner") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = empExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = empExpanded, onDismissRequest = { empExpanded = false }) {
                        DropdownMenuItem(text = { Text("Unassigned") }, onClick = { selectedOwnerId = null; empExpanded = false })
                        employees.forEach { e ->
                            DropdownMenuItem(text = { Text(e.fullName) }, onClick = { selectedOwnerId = e.userId; empExpanded = false })
                        }
                    }
                }
                ComplianceInputField(
                    value = mitigationSummary,
                    onValueChange = { mitigationSummary = it },
                    label = "Initial Mitigation Strategy *",
                    singleLine = false,
                    minLines = 2
                )
                ComplianceInputField(
                    value = reviewDaysText,
                    onValueChange = { reviewDaysText = it },
                    label = "Next Review in Days *",
                    keyboardType = KeyboardType.Number
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    val offset = reviewDaysText.trim().toLongOrNull() ?: 30L
                    onSubmit(
                        title,
                        description,
                        category,
                        likelihood,
                        impact,
                        selectedDeptId,
                        selectedOwnerId,
                        mitigationSummary,
                        LocalDate.now().toEpochDay() + offset,
                        RiskStatus.OPEN
                    )
                }
            ) { Text("Register Risk") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
