package com.municipal.msmp.presentation.screens.recruitment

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
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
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
import com.municipal.msmp.domain.model.CandidateLicence
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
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
import java.time.LocalDate

@Composable
fun CandidateProfileScreen(
    viewModel: CandidateProfileViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var showAddQualificationDialog by remember { mutableStateOf(false) }
    var showAddEmploymentDialog by remember { mutableStateOf(false) }
    var showAddSkillDialog by remember { mutableStateOf(false) }
    var showAddLicenceDialog by remember { mutableStateOf(false) }

    if (showAddQualificationDialog) {
        ProfileQualificationDialog(
            onDismiss = { showAddQualificationDialog = false },
            onAdd = {
                viewModel.addQualification(it)
                showAddQualificationDialog = false
            }
        )
    }

    if (showAddEmploymentDialog) {
        ProfileEmploymentDialog(
            onDismiss = { showAddEmploymentDialog = false },
            onAdd = {
                viewModel.addEmploymentHistory(it)
                showAddEmploymentDialog = false
            }
        )
    }

    if (showAddSkillDialog) {
        ProfileSkillDialog(
            onDismiss = { showAddSkillDialog = false },
            onAdd = {
                viewModel.addSkill(it)
                showAddSkillDialog = false
            }
        )
    }

    if (showAddLicenceDialog) {
        ProfileLicenceDialog(
            onDismiss = { showAddLicenceDialog = false },
            onAdd = {
                viewModel.addLicence(it)
                showAddLicenceDialog = false
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MsmpTopBar(
                title = "My Candidate Profile",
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
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Reusable Applicant Profile",
                    message = "Save your contact details, qualifications, work history, skills, and licences locally on this device to check vacancy eligibility and pre-fill new applications.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )

                uiState.statusMessage?.let { msg ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Profile Saved",
                        message = msg,
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                uiState.errorMessage?.let { err ->
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Notice",
                        message = err,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                if (uiState.accessDeniedMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Access Restricted",
                        message = uiState.accessDeniedMessage!!,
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
                        Text(
                            text = "1. Contact & Identity Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        Text(
                            text = "Account Email: ${uiState.email}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MsmpTextField(
                                value = uiState.firstName,
                                onValueChange = viewModel::updateFirstName,
                                label = "First Name *",
                                leadingIcon = Icons.Outlined.Person,
                                modifier = Modifier.weight(1f)
                            )
                            MsmpTextField(
                                value = uiState.lastName,
                                onValueChange = viewModel::updateLastName,
                                label = "Last Name *",
                                leadingIcon = null,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MsmpTextField(
                            value = uiState.phoneNumber,
                            onValueChange = viewModel::updatePhoneNumber,
                            label = "Contact Phone Number *",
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
                            label = "Residential Address *",
                            placeholder = "Street, suburb, postal code",
                            leadingIcon = Icons.Outlined.Home
                        )
                        MsmpTextField(
                            value = uiState.preferredCityOrWard,
                            onValueChange = viewModel::updatePreferredCityOrWard,
                            label = "City / Ward (Optional)",
                            leadingIcon = Icons.Outlined.LocationCity
                        )
                    }

                    MsmpCard {
                        Text(
                            text = "2. Career Overview & Highest Qualification",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = NavyPrimary
                        )
                        MsmpTextField(
                            value = uiState.highestQualificationSummary,
                            onValueChange = viewModel::updateHighestQualificationSummary,
                            label = "Highest Qualification",
                            placeholder = "e.g. National Diploma in Civil Engineering (NQF 6)",
                            leadingIcon = Icons.Outlined.School
                        )
                        MsmpTextField(
                            value = uiState.yearsExperienceText,
                            onValueChange = viewModel::updateYearsExperience,
                            label = "Total Years of Experience",
                            leadingIcon = null,
                            keyboardType = KeyboardType.Number
                        )
                        OutlinedTextField(
                            value = uiState.professionalSummary,
                            onValueChange = viewModel::updateProfessionalSummary,
                            label = { Text("Professional Summary / Cover Profile") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 3,
                            maxLines = 6
                        )
                    }

                    MsmpCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "3. Qualifications (${uiState.qualifications.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            TextButton(onClick = { showAddQualificationDialog = true }) { Text("+ Add") }
                        }
                        if (uiState.qualifications.isEmpty()) {
                            Text(
                                text = "Add degrees, diplomas, trade certificates, or matric details.",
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
                                        Text(q.qualificationTitle, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${q.institutionName} · ${q.nqfOrLevel} · ${q.completionYear}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { viewModel.removeQualification(idx) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove qualification")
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
                                text = "4. Employment History (${uiState.employmentHistory.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            TextButton(onClick = { showAddEmploymentDialog = true }) { Text("+ Add") }
                        }
                        if (uiState.employmentHistory.isEmpty()) {
                            Text(
                                text = "Record your past and current work history.",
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
                                        Text("${emp.jobTitle} — ${emp.employerName}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text("${emp.startDateLabel} to ${if (emp.isCurrentRole) "Present" else emp.endDateLabel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { viewModel.removeEmploymentHistory(idx) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove employment entry")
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
                                text = "5. Skills & Competencies (${uiState.skills.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            TextButton(onClick = { showAddSkillDialog = true }) { Text("+ Add") }
                        }
                        if (uiState.skills.isEmpty()) {
                            Text(
                                text = "Add municipal, technical, operational, or administrative skills.",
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
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove skill")
                                    }
                                }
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
                                text = "6. Driving & Trade Licences (${uiState.licences.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = NavyPrimary
                            )
                            TextButton(onClick = { showAddLicenceDialog = true }) { Text("+ Add") }
                        }
                        if (uiState.licences.isEmpty()) {
                            Text(
                                text = "Add Code 8/10/14 driver's licences, PrDP, wireman, or trade licences. These also carry over to your employee profile if appointed.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        } else {
                            uiState.licences.forEachIndexed { idx, lic ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lic.licenceCode.isNotBlank()) "${lic.licenceName} (${lic.licenceCode})" else lic.licenceName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = buildString {
                                                append("Issued by ${lic.issuingAuthority}")
                                                lic.licenceNumber?.let { append(" · #$it") }
                                                lic.expiryDateEpochDay?.let { append(" · Exp ${formatEpochDay(it)}") }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    IconButton(onClick = { viewModel.removeLicence(idx) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove licence")
                                    }
                                }
                                if (idx < uiState.licences.lastIndex) HorizontalDivider()
                            }
                        }
                    }

                    MsmpPrimaryButton(
                        text = "Save Candidate Profile",
                        onClick = viewModel::saveProfile,
                        isLoading = uiState.isSaving
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileQualificationDialog(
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
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Qualification Title *") }, singleLine = true)
                OutlinedTextField(value = institution, onValueChange = { institution = it }, label = { Text("Institution *") }, singleLine = true)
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
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProfileEmploymentDialog(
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
                OutlinedTextField(value = employer, onValueChange = { employer = it }, label = { Text("Employer Name *") }, singleLine = true)
                OutlinedTextField(value = jobTitle, onValueChange = { jobTitle = it }, label = { Text("Job Title *") }, singleLine = true)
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
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProfileSkillDialog(
    onDismiss: () -> Unit,
    onAdd: (ApplicantSkill) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("INTERMEDIATE") }
    var yearsText by remember { mutableStateOf("2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Skill") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Skill Name *") }, singleLine = true)
                OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Level (BEGINNER / INTERMEDIATE / ADVANCED)") }, singleLine = true)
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
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ProfileLicenceDialog(
    onDismiss: () -> Unit,
    onAdd: (CandidateLicence) -> Unit
) {
    var licenceName by remember { mutableStateOf("South African Driver's Licence") }
    var licenceCode by remember { mutableStateOf("Code C1 / EC") }
    var authority by remember { mutableStateOf("Department of Transport") }
    var number by remember { mutableStateOf("") }
    var expiryIso by remember { mutableStateOf("") }
    val trimmedExpiry = expiryIso.trim()
    val parsedExpiryEpochDay = trimmedExpiry.takeIf { it.isNotEmpty() }?.let { raw ->
        runCatching { LocalDate.parse(raw).toEpochDay() }.getOrNull()
    }
    val isExpiryValid = trimmedExpiry.isEmpty() || parsedExpiryEpochDay != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Driving or Trade Licence") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = licenceName, onValueChange = { licenceName = it }, label = { Text("Licence Name *") }, singleLine = true)
                OutlinedTextField(value = licenceCode, onValueChange = { licenceCode = it }, label = { Text("Code / Class (e.g. B, C1, PrDP)") }, singleLine = true)
                OutlinedTextField(value = authority, onValueChange = { authority = it }, label = { Text("Issuing Authority *") }, singleLine = true)
                OutlinedTextField(value = number, onValueChange = { number = it }, label = { Text("Licence Number (Optional)") }, singleLine = true)
                OutlinedTextField(
                    value = expiryIso,
                    onValueChange = { expiryIso = it },
                    label = { Text("Expiry Date YYYY-MM-DD (Optional)") },
                    isError = !isExpiryValid,
                    supportingText = if (!isExpiryValid) {
                        { Text("Use YYYY-MM-DD format (e.g. 2028-06-30).") }
                    } else null,
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onAdd(
                        CandidateLicence(
                            licenceName = licenceName,
                            licenceCode = licenceCode,
                            issuingAuthority = authority,
                            licenceNumber = number.trim().takeIf { it.isNotEmpty() },
                            expiryDateEpochDay = parsedExpiryEpochDay,
                            isActive = parsedExpiryEpochDay == null || parsedExpiryEpochDay >= LocalDate.now().toEpochDay()
                        )
                    )
                },
                enabled = licenceName.isNotBlank() && authority.isNotBlank() && isExpiryValid
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
