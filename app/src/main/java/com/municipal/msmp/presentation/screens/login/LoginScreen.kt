package com.municipal.msmp.presentation.screens.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.DemoAccountSummary
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.presentation.components.MsmpBrandEmblem
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPasswordField
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextMuted
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToRegistration: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToDashboard: (UserRoleType) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        viewModel.navigationEvents.collect { event ->
            when (event) {
                is LoginNavigationEvent.NavigateToDashboard -> {
                    onNavigateToDashboard(event.role)
                }
            }
        }
    }

    if (uiState.isProvisionDialogVisible) {
        ProvisionDemoAccountDialog(
            firstName = uiState.provisionFirstName,
            lastName = uiState.provisionLastName,
            email = uiState.provisionEmail,
            phoneNumber = uiState.provisionPhoneNumber,
            password = uiState.provisionPassword,
            isPasswordVisible = uiState.isProvisionPasswordVisible,
            selectedRole = uiState.provisionRole,
            selectedDepartmentCode = uiState.provisionDepartmentCode,
            selectedStatus = uiState.provisionAccountStatus,
            isLoading = uiState.isProvisionLoading,
            errorMessage = uiState.provisionErrorMessage,
            onFirstNameChanged = viewModel::onProvisionFirstNameChanged,
            onLastNameChanged = viewModel::onProvisionLastNameChanged,
            onEmailChanged = viewModel::onProvisionEmailChanged,
            onPhoneChanged = viewModel::onProvisionPhoneChanged,
            onPasswordChanged = viewModel::onProvisionPasswordChanged,
            onTogglePasswordVisibility = viewModel::onToggleProvisionPasswordVisibility,
            onRoleSelected = viewModel::onProvisionRoleSelected,
            onDepartmentSelected = viewModel::onProvisionDepartmentSelected,
            onStatusSelected = viewModel::onProvisionAccountStatusSelected,
            onDismiss = viewModel::onDismissProvisionDialog,
            onSubmit = viewModel::onSubmitProvisionLocalDemoAccount
        )
    }

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Portal Sign In",
                onNavigateBack = onNavigateBack
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    MsmpBrandEmblem(
                        size = 52.dp,
                        containerColor = NavyPrimary,
                        foregroundColor = MaterialTheme.colorScheme.onPrimary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Sign in to MSMP",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Access your role-specific municipal workspace",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }

                if (uiState.demoStatusBannerMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Local Demo Account Ready",
                        message = uiState.demoStatusBannerMessage.orEmpty(),
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )
                }

                MsmpCard {
                    if (uiState.authErrorMessage != null) {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.ErrorOutline,
                            title = "Authentication Failed",
                            message = uiState.authErrorMessage.orEmpty(),
                            containerColor = ErrorContainer,
                            contentColor = ErrorRed
                        )
                    }

                    MsmpTextField(
                        value = uiState.email,
                        onValueChange = viewModel::onEmailChanged,
                        label = "Email Address",
                        placeholder = "name@municipality.gov",
                        errorMessage = uiState.emailError,
                        enabled = !uiState.isLoading,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        )
                    )

                    MsmpPasswordField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChanged,
                        label = "Password",
                        isPasswordVisible = uiState.isPasswordVisible,
                        onTogglePasswordVisibility = viewModel::onTogglePasswordVisibility,
                        errorMessage = uiState.passwordError,
                        enabled = !uiState.isLoading,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.onLoginClick()
                            }
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable(enabled = !uiState.isLoading) {
                                viewModel.onRememberMeChanged(!uiState.rememberMe)
                            }
                        ) {
                            Checkbox(
                                checked = uiState.rememberMe,
                                onCheckedChange = viewModel::onRememberMeChanged,
                                enabled = !uiState.isLoading,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            Text(
                                text = "Remember me",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        MsmpTextButton(
                            text = "Forgot password?",
                            onClick = onNavigateToForgotPassword,
                            enabled = !uiState.isLoading
                        )
                    }

                    MsmpPrimaryButton(
                        text = "Login",
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.onLoginClick()
                        },
                        isLoading = uiState.isLoading
                    )

                    HorizontalDivider(color = DividerLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New public citizen?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        MsmpTextButton(
                            text = "Create Account",
                            onClick = onNavigateToRegistration,
                            enabled = !uiState.isLoading
                        )
                    }
                }

                if (uiState.isDemonstrationMode) {
                    LocalDemonstrationSection(
                        localAccounts = uiState.localAccounts,
                        onOpenProvisionDialog = viewModel::onOpenProvisionDialog,
                        onSelectEmail = viewModel::onSelectLocalEmail
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LocalDemonstrationSection(
    localAccounts: List<DemoAccountSummary>,
    onOpenProvisionDialog: () -> Unit,
    onSelectEmail: (String) -> Unit
) {
    MsmpCard(
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = MaterialTheme.colorScheme.outline
    ) {
        MsmpNoticeBanner(
            icon = Icons.Outlined.Info,
            title = "Local Demonstration Authentication",
            message = "This local prototype verifies credentials against Room SQLite using salted PBKDF2-SHA256 hashes. Local password storage is for demonstration only and does not represent shared municipal production authentication.",
            containerColor = WarningContainer,
            contentColor = WarningAmber
        )

        MsmpOutlinedButton(
            text = "Provision Local Demo Account (All Roles)",
            onClick = onOpenProvisionDialog
        )

        if (localAccounts.isNotEmpty()) {
            HorizontalDivider(color = DividerLight)
            Text(
                text = "Local Room Accounts (tap to fill email)",
                style = MaterialTheme.typography.labelMedium,
                color = TextMuted
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localAccounts.forEach { account ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectEmail(account.email) },
                        shape = MaterialTheme.shapes.small,
                        color = AccentBlueSurface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = account.fullName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${account.email} · ${account.accountStatus.displayName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = MaterialTheme.shapes.extraSmall,
                                color = if (account.accountStatus == AccountStatus.ACTIVE) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    ErrorRed
                                }
                            ) {
                                Text(
                                    text = account.primaryRole.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProvisionDemoAccountDialog(
    firstName: String,
    lastName: String,
    email: String,
    phoneNumber: String,
    password: String,
    isPasswordVisible: Boolean,
    selectedRole: UserRoleType,
    selectedDepartmentCode: String,
    selectedStatus: AccountStatus,
    isLoading: Boolean,
    errorMessage: String?,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    onRoleSelected: (UserRoleType) -> Unit,
    onDepartmentSelected: (String) -> Unit,
    onStatusSelected: (AccountStatus) -> Unit,
    onDismiss: () -> Unit,
    onSubmit: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        icon = {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Provision Local Demo User",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Evaluator tool to test any of the 16 municipal roles or suspended status locally without hardcoding passwords.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                if (errorMessage != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.ErrorOutline,
                        title = "Validation Error",
                        message = errorMessage,
                        containerColor = ErrorContainer,
                        contentColor = ErrorRed
                    )
                }

                MsmpTextField(
                    value = firstName,
                    onValueChange = onFirstNameChanged,
                    label = "First Name",
                    leadingIcon = Icons.Outlined.Person,
                    enabled = !isLoading
                )

                MsmpTextField(
                    value = lastName,
                    onValueChange = onLastNameChanged,
                    label = "Last Name",
                    leadingIcon = Icons.Outlined.Person,
                    enabled = !isLoading
                )

                MsmpTextField(
                    value = email,
                    onValueChange = onEmailChanged,
                    label = "Email Address",
                    enabled = !isLoading,
                    keyboardType = KeyboardType.Email
                )

                MsmpTextField(
                    value = phoneNumber,
                    onValueChange = onPhoneChanged,
                    label = "Phone Number",
                    leadingIcon = Icons.Outlined.Phone,
                    enabled = !isLoading,
                    keyboardType = KeyboardType.Phone
                )

                MsmpPasswordField(
                    value = password,
                    onValueChange = onPasswordChanged,
                    label = "Demo Password",
                    isPasswordVisible = isPasswordVisible,
                    onTogglePasswordVisibility = onTogglePasswordVisibility,
                    supportingHint = "Minimum 8 characters",
                    enabled = !isLoading
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Municipal Role",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        UserRoleType.entries.forEach { role ->
                            FilterChip(
                                selected = selectedRole == role,
                                onClick = { if (!isLoading) onRoleSelected(role) },
                                label = { Text(role.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }

                if (selectedRole.isEmployeeRole) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Municipal Department",
                            style = MaterialTheme.typography.labelLarge
                        )
                        val departments = listOf(
                            "ROADS_TRANSPORT" to "Roads & Transport",
                            "WATER_SANITATION" to "Water & Sanitation",
                            "ELECTRICITY" to "Electricity",
                            "WASTE_MANAGEMENT" to "Waste Management",
                            "PUBLIC_FACILITIES" to "Public Facilities"
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            departments.forEach { (code, label) ->
                                FilterChip(
                                    selected = selectedDepartmentCode == code,
                                    onClick = { if (!isLoading) onDepartmentSelected(code) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Initial Account Status",
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(AccountStatus.ACTIVE, AccountStatus.SUSPENDED).forEach { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { if (!isLoading) onStatusSelected(status) },
                                label = { Text(status.displayName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onSubmit,
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Saving..." else "Create Account")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isLoading
            ) {
                Text("Cancel")
            }
        }
    )
}
