package com.municipal.msmp.presentation.screens.recruitment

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.municipal.msmp.domain.model.ApplicantEmploymentHistory
import com.municipal.msmp.domain.model.ApplicantQualification
import com.municipal.msmp.domain.model.ApplicantSkill
import com.municipal.msmp.domain.model.RecruitmentDocumentType
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun ApplyForJobScreen(
    viewModel: ApplyForJobViewModel,
    onNavigateBack: () -> Unit,
    onOpenApplicationDetail: (Long) -> Unit,
    onOpenMyApplications: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddQualificationDialog by remember { mutableStateOf(false) }
    var showAddEmploymentDialog by remember { mutableStateOf(false) }
    var showAddSkillDialog by remember { mutableStateOf(false) }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.onDocumentPicked(uri)
        }
    }

    if (showAddQualificationDialog) {
        AddQualificationDialog(
            onDismiss = { showAddQualificationDialog = false },
            onAdd = { item ->
                viewModel.addQualification(item)
                showAddQualificationDialog = false
            }
        )
    }

    if (showAddEmploymentDialog) {
        AddEmploymentDialog(
            onDismiss = { showAddEmploymentDialog = false },
            onAdd = { item ->
                viewModel.addEmploymentHistory(item)
                showAddEmploymentDialog = false
            }
        )
    }

    if (showAddSkillDialog) {
        AddSkillDialog(
            onDismiss = { showAddSkillDialog = false },
            onAdd = { item ->
                viewModel.addSkill(item)
                showAddSkillDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "Job Application Form",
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
                when {
                    uiState.accessDeniedMessage != null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Access Restricted",
                            message = uiState.accessDeniedMessage!!,
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    uiState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    uiState.successApplicationId != null -> {
                        MsmpCard {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.CheckCircle,
                                title = if (uiState.savedAsDraft) "Application Saved as Draft" else "Application Submitted",
                                message = if (uiState.savedAsDraft) {
                                    "Your draft (${uiState.successReference}) has been saved locally on this device."
                                } else {
                                    "Your application reference ${uiState.successReference} has been logged for HR review."
                                },
                                containerColor = SuccessContainer,
                                contentColor = SuccessGreen
                            )
                            MsmpPrimaryButton(
                                text = "View Application Status",
                                onClick = { onOpenApplicationDetail(uiState.successApplicationId!!) }
                            )
                            MsmpOutlinedButton(
                                text = "Go to My Job Applications",
                                onClick = onOpenMyApplications
                            )
                        }
                    }

                    uiState.vacancy == null -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Vacancy Unavailable",
                            message = uiState.errorMessage ?: "This vacancy is no longer available.",
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    else -> {
                        val vacancy = uiState.vacancy!!

                        if (uiState.isCorrectionMode) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "HR Requested Corrections",
                                message = uiState.correctionRequestReason
                                    ?: "Update your details or supporting files and submit your corrected application.",
                                containerColor = WarningContainer,
                                contentColor = WarningAmber
                            )
                        } else if (uiState.preFilledFromProfile) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.Info,
                                title = "Pre-Filled from Your Candidate Profile",
                                message = "Your saved contact details, qualifications, work history, and skills have been loaded. Review and attach your CV before submitting.",
                                containerColor = AccentBlueSurface,
                                contentColor = NavyPrimary
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "${vacancy.vacancyReference} · ${vacancy.departmentName}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Text(
                                text = vacancy.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Required documents: ${vacancy.requiredDocumentsSummary}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        uiState.errorMessage?.let { error ->
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = if (uiState.duplicateReference != null) {
                                    "Duplicate Application Blocked (${uiState.duplicateReference})"
                                } else {
                                    "Application Validation"
                                },
                                message = error,
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "1. Applicant & Contact Details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            MsmpTextField(
                                value = uiState.applicantFullName,
                                onValueChange = viewModel::updateApplicantFullName,
                                label = "Full Name",
                                leadingIcon = Icons.Outlined.Person
                            )
                            MsmpTextField(
                                value = uiState.emailAddress,
                                onValueChange = viewModel::updateEmailAddress,
                                label = "Email Address",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardType = KeyboardType.Email
                            )
                            MsmpTextField(
                                value = uiState.phoneNumber,
                                onValueChange = viewModel::updatePhoneNumber,
                                label = "Contact Phone Number",
                                leadingIcon = Icons.Outlined.Phone,
                                keyboardType = KeyboardType.Phone
                            )
                            MsmpTextField(
                                value = uiState.nationalIdNumber,
                                onValueChange = viewModel::updateNationalIdNumber,
                                label = "National ID / Passport Number (Optional)",
                                leadingIcon = Icons.Outlined.Badge
                            )
                            MsmpTextField(
                                value = uiState.residentialAddress,
                                onValueChange = viewModel::updateResidentialAddress,
                                label = "Residential Address",
                                placeholder = "Street, suburb, ward",
                                leadingIcon = Icons.Outlined.Home
                            )
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "2. Qualifications (${uiState.qualifications.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                TextButton(onClick = { showAddQualificationDialog = true }) {
                                    Text("+ Add")
                                }
                            }
                            if (uiState.qualifications.isEmpty()) {
                                Text(
                                    text = "Add diplomas, degrees, trade certificates, or matric qualifications.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                uiState.qualifications.forEachIndexed { idx, q ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = q.qualificationTitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${q.institutionName} · ${q.nqfOrLevel} · ${q.completionYear}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        IconButton(onClick = { viewModel.removeQualification(idx) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove")
                                        }
                                    }
                                    if (idx < uiState.qualifications.lastIndex) HorizontalDivider()
                                }
                            }
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "3. Employment History (${uiState.employmentHistory.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                TextButton(onClick = { showAddEmploymentDialog = true }) {
                                    Text("+ Add")
                                }
                            }
                            if (uiState.employmentHistory.isEmpty()) {
                                Text(
                                    text = "Add relevant municipal, public-sector, or private work experience.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                uiState.employmentHistory.forEachIndexed { idx, emp ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${emp.jobTitle} — ${emp.employerName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${emp.startDateLabel} to ${if (emp.isCurrentRole) "Present" else emp.endDateLabel}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            if (emp.keyDuties.isNotBlank()) {
                                                Text(
                                                    text = emp.keyDuties,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.removeEmploymentHistory(idx) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove")
                                        }
                                    }
                                    if (idx < uiState.employmentHistory.lastIndex) HorizontalDivider()
                                }
                            }
                        }

                        MsmpCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "4. Skills & Competencies (${uiState.skills.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                TextButton(onClick = { showAddSkillDialog = true }) {
                                    Text("+ Add")
                                }
                            }
                            if (uiState.skills.isEmpty()) {
                                Text(
                                    text = "Add technical skills, licences, or software proficiencies.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            } else {
                                uiState.skills.forEachIndexed { idx, skill ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${skill.skillName} (${skill.proficiencyLevel}, ${skill.yearsExperience} yrs)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { viewModel.removeSkill(idx) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove")
                                        }
                                    }
                                }
                            }
                        }

                        MsmpCard {
                            Text(
                                text = "5. Motivation Statement",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            OutlinedTextField(
                                value = uiState.motivationSummary,
                                onValueChange = viewModel::updateMotivationSummary,
                                label = { Text("Why are you a strong fit for this municipal role?") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 4,
                                maxLines = 8
                            )
                        }

                        MsmpCard {
                            Text(
                                text = "6. CV, Motivation Letter & Supporting Documents",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            Text(
                                text = "Select a document type and attach PDF, JPG, PNG, WEBP, or TXT files (max 10 MB each). At least your CV is required to submit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RecruitmentDocumentType.entries.forEach { docType ->
                                    FilterChip(
                                        selected = uiState.selectedDocumentType == docType,
                                        onClick = { viewModel.selectDocumentType(docType) },
                                        label = { Text(docType.displayName) }
                                    )
                                }
                            }

                            MsmpOutlinedButton(
                                text = "Attach ${uiState.selectedDocumentType.displayName}",
                                onClick = {
                                    documentPickerLauncher.launch(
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

                            if (uiState.existingDocuments.isNotEmpty()) {
                                Text(
                                    text = "Saved Documents (${uiState.existingDocuments.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = NavyPrimary
                                )
                                uiState.existingDocuments.forEach { doc ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Outlined.Description, contentDescription = null, tint = NavyPrimary)
                                            Column {
                                                Text(
                                                    text = doc.fileName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "${doc.documentType.displayName} · ${doc.fileSizeBytes / 1024} KB · Saved",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        if (!uiState.isCorrectionMode) {
                                            IconButton(onClick = { viewModel.deleteExistingDraftDocument(doc.documentId) }) {
                                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved document")
                                            }
                                        }
                                    }
                                }
                            } else if (uiState.existingDocumentsCount > 0) {
                                Text(
                                    text = "${uiState.existingDocumentsCount} document(s) already saved on draft.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NavyPrimary
                                )
                            }

                            uiState.stagedDocuments.forEachIndexed { idx, doc ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.AttachFile, contentDescription = null, tint = NavyPrimary)
                                        Column {
                                            Text(
                                                text = doc.fileName,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "${doc.documentType.displayName} · ${doc.fileSizeBytes / 1024} KB",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    IconButton(onClick = { viewModel.removeStagedDocument(idx) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove attachment")
                                    }
                                }
                            }
                        }

                        MsmpPrimaryButton(
                            text = if (uiState.isCorrectionMode) "Submit Corrected Application" else "Submit Job Application",
                            onClick = { viewModel.submit(saveAsDraft = false) },
                            isLoading = uiState.isSubmitting
                        )
                        if (!uiState.isCorrectionMode) {
                            MsmpOutlinedButton(
                                text = "Save as Draft Locally",
                                onClick = { viewModel.submit(saveAsDraft = true) },
                                enabled = !uiState.isSubmitting
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun AddQualificationDialog(
    onDismiss: () -> Unit,
    onAdd: (ApplicantQualification) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var institution by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("NQF Level 6") }
    var year by remember { mutableStateOf("2022") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Qualification") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Qualification Title") }, singleLine = true)
                OutlinedTextField(value = institution, onValueChange = { institution = it }, label = { Text("Institution") }, singleLine = true)
                OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("NQF / Level") }, singleLine = true)
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Completion Year") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        ApplicantQualification(
                            qualificationTitle = title,
                            institutionName = institution,
                            nqfOrLevel = level,
                            completionYear = year,
                            isCompleted = true
                        )
                    )
                },
                enabled = title.isNotBlank() && institution.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddEmploymentDialog(
    onDismiss: () -> Unit,
    onAdd: (ApplicantEmploymentHistory) -> Unit
) {
    var employer by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var isCurrent by remember { mutableStateOf(false) }
    var duties by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Employment History") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = employer, onValueChange = { employer = it }, label = { Text("Employer Name") }, singleLine = true)
                OutlinedTextField(value = jobTitle, onValueChange = { jobTitle = it }, label = { Text("Job Title") }, singleLine = true)
                OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start (e.g. Jan 2021)") }, singleLine = true)
                if (!isCurrent) {
                    OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End (e.g. Dec 2024)") }, singleLine = true)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isCurrent, onCheckedChange = { isCurrent = it })
                    Text("Current Role", style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = duties, onValueChange = { duties = it }, label = { Text("Key Duties") }, minLines = 2)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        ApplicantEmploymentHistory(
                            employerName = employer,
                            jobTitle = jobTitle,
                            startDateLabel = startDate,
                            endDateLabel = endDate,
                            isCurrentRole = isCurrent,
                            keyDuties = duties
                        )
                    )
                },
                enabled = employer.isNotBlank() && jobTitle.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun AddSkillDialog(
    onDismiss: () -> Unit,
    onAdd: (ApplicantSkill) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("INTERMEDIATE") }
    var yearsText by remember { mutableStateOf("2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Skill or Licence") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Skill / Certification") }, singleLine = true)
                OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Proficiency (BEGINNER / INTERMEDIATE / ADVANCED)") }, singleLine = true)
                OutlinedTextField(value = yearsText, onValueChange = { yearsText = it }, label = { Text("Years Experience") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        ApplicantSkill(
                            skillName = name,
                            proficiencyLevel = level,
                            yearsExperience = yearsText.toIntOrNull() ?: 0
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
