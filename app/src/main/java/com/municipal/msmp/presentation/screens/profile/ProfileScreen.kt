package com.municipal.msmp.presentation.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.AccentBlueSurface
import com.municipal.msmp.presentation.theme.DividerLight
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.NavyPrimary
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    showTopBar: Boolean = true,
    onOpenAccountSettings: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (showTopBar) {
        Scaffold(
            modifier = modifier,
            topBar = {
                MsmpTopBar(
                    title = "Account Profile",
                    onNavigateBack = onNavigateBack
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            ProfileScreenBody(
                uiState = uiState,
                viewModel = viewModel,
                onOpenAccountSettings = onOpenAccountSettings,
                onSignOut = onSignOut,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    } else {
        ProfileScreenBody(
            uiState = uiState,
            viewModel = viewModel,
            onOpenAccountSettings = onOpenAccountSettings,
            onSignOut = onSignOut,
            modifier = modifier.fillMaxSize()
        )
    }
}

@Composable
private fun ProfileScreenBody(
    uiState: ProfileUiState,
    viewModel: ProfileViewModel,
    onOpenAccountSettings: (() -> Unit)?,
    onSignOut: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.bannerSuccessMessage != null) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.CheckCircle,
                    title = "Profile Saved",
                    message = uiState.bannerSuccessMessage,
                    containerColor = SuccessContainer,
                    contentColor = SuccessGreen
                )
            }

            if (uiState.bannerErrorMessage != null) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.ErrorOutline,
                    title = "Update Failed",
                    message = uiState.bannerErrorMessage,
                    containerColor = ErrorContainer,
                    contentColor = ErrorRed
                )
            }

            // Read-only Account Summary & Governance Fields
            MsmpCard {
                Text(
                    text = uiState.fullName.ifBlank { "Account Holder" },
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = uiState.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                HorizontalDivider(color = DividerLight)

                ProfileReadOnlyRow(label = "Account Role", value = uiState.roleLabel)
                ProfileReadOnlyRow(label = "Account Status", value = uiState.statusLabel)
                ProfileReadOnlyRow(
                    label = "Registration Date",
                    value = uiState.registrationDateLabel.ifBlank { "Unavailable" }
                )

                MsmpNoticeBanner(
                    icon = Icons.Outlined.Lock,
                    title = "Protected Governance Fields",
                    message = "Role assignments and account status are controlled by municipal governance and cannot be altered by the account holder.",
                    containerColor = AccentBlueSurface,
                    contentColor = NavyPrimary
                )
            }

            // Editable Permitted Profile Information
            MsmpCard {
                Text(
                    text = "Personal Contact Details",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Update permitted contact fields stored in your local account profile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                MsmpTextField(
                    value = uiState.firstName,
                    onValueChange = viewModel::onFirstNameChanged,
                    label = "First Name",
                    leadingIcon = Icons.Outlined.Person,
                    errorMessage = uiState.firstNameError,
                    enabled = !uiState.isSaving,
                    imeAction = ImeAction.Next
                )

                MsmpTextField(
                    value = uiState.lastName,
                    onValueChange = viewModel::onLastNameChanged,
                    label = "Last Name",
                    leadingIcon = Icons.Outlined.Person,
                    errorMessage = uiState.lastNameError,
                    enabled = !uiState.isSaving,
                    imeAction = ImeAction.Next
                )

                MsmpTextField(
                    value = uiState.phoneNumber,
                    onValueChange = viewModel::onPhoneNumberChanged,
                    label = "Phone Number",
                    leadingIcon = Icons.Outlined.Phone,
                    errorMessage = uiState.phoneError,
                    enabled = !uiState.isSaving,
                    keyboardType = KeyboardType.Phone,
                    imeAction = if (uiState.isCitizenAccount) ImeAction.Next else ImeAction.Done
                )

                if (uiState.isCitizenAccount) {
                    MsmpTextField(
                        value = uiState.nationalIdNumber,
                        onValueChange = viewModel::onNationalIdChanged,
                        label = "National ID Number (Optional)",
                        leadingIcon = Icons.Outlined.Badge,
                        errorMessage = uiState.nationalIdError,
                        enabled = !uiState.isSaving,
                        imeAction = ImeAction.Done
                    )
                }

                MsmpPrimaryButton(
                    text = "Save Profile Changes",
                    onClick = viewModel::onSaveProfileClick,
                    isLoading = uiState.isSaving
                )
            }

            if (onOpenAccountSettings != null || onSignOut != null) {
                MsmpCard {
                    Text(
                        text = "Account & Session Controls",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Manage local sign-in preferences, recovery options, or end your active session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    if (onOpenAccountSettings != null) {
                        MsmpOutlinedButton(
                            text = "Account Settings",
                            onClick = onOpenAccountSettings
                        )
                    }
                    if (onSignOut != null) {
                        MsmpPrimaryButton(
                            text = "Sign Out",
                            onClick = onSignOut
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfileReadOnlyRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Surface(
            shape = MaterialTheme.shapes.extraSmall,
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}
