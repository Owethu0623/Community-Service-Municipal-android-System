package com.municipal.msmp.presentation.screens.registration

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.municipal.msmp.presentation.components.MsmpCard
import com.municipal.msmp.presentation.components.MsmpNoticeBanner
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
import com.municipal.msmp.presentation.theme.TextSecondary

@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Create Citizen Account",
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
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.registeredEmail != null) {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.CheckCircle,
                        title = "Citizen Account Created",
                        message = "Your Citizen account (${uiState.registeredEmail}) has been saved in the local MSMP identity database. Sign in using your email and password.",
                        containerColor = SuccessContainer,
                        contentColor = SuccessGreen
                    )

                    MsmpCard {
                        Text(
                            text = "Registration Complete",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Public registration assigns the Citizen role by default. Municipal employee and administrative roles are provisioned exclusively through authorized municipal administration.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        MsmpPrimaryButton(
                            text = "Proceed to Sign In",
                            onClick = onNavigateToLogin
                        )
                    }
                } else {
                    MsmpNoticeBanner(
                        icon = Icons.Outlined.Info,
                        title = "Public Citizen Registration (Local Demonstration)",
                        message = "New public accounts are registered with the Citizen role only. Employee, candidate, and administrative roles require authorized onboarding.",
                        containerColor = AccentBlueSurface,
                        contentColor = NavyPrimary
                    )

                    MsmpCard {
                        if (uiState.formErrorMessage != null) {
                            MsmpNoticeBanner(
                                icon = Icons.Outlined.ErrorOutline,
                                title = "Registration Error",
                                message = uiState.formErrorMessage.orEmpty(),
                                containerColor = ErrorContainer,
                                contentColor = ErrorRed
                            )
                        }

                        MsmpTextField(
                            value = uiState.firstName,
                            onValueChange = viewModel::onFirstNameChanged,
                            label = "First Name",
                            placeholder = "e.g., Lerato",
                            leadingIcon = Icons.Outlined.Person,
                            errorMessage = uiState.firstNameError,
                            enabled = !uiState.isLoading,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )

                        MsmpTextField(
                            value = uiState.lastName,
                            onValueChange = viewModel::onLastNameChanged,
                            label = "Last Name",
                            placeholder = "e.g., Dlamini",
                            leadingIcon = Icons.Outlined.Person,
                            errorMessage = uiState.lastNameError,
                            enabled = !uiState.isLoading,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )

                        MsmpTextField(
                            value = uiState.email,
                            onValueChange = viewModel::onEmailChanged,
                            label = "Email Address",
                            placeholder = "name@example.com",
                            errorMessage = uiState.emailError,
                            enabled = !uiState.isLoading,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )

                        MsmpTextField(
                            value = uiState.phoneNumber,
                            onValueChange = viewModel::onPhoneNumberChanged,
                            label = "Phone Number",
                            placeholder = "e.g., +27 82 555 0148",
                            leadingIcon = Icons.Outlined.Phone,
                            errorMessage = uiState.phoneError,
                            enabled = !uiState.isLoading,
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )

                        MsmpTextField(
                            value = uiState.nationalIdNumber,
                            onValueChange = viewModel::onNationalIdChanged,
                            label = "National ID Number (Optional)",
                            placeholder = "Optional for demonstration",
                            leadingIcon = Icons.Outlined.Badge,
                            errorMessage = uiState.nationalIdError,
                            enabled = !uiState.isLoading,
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
                            supportingHint = "Minimum 8 characters",
                            enabled = !uiState.isLoading,
                            imeAction = ImeAction.Next,
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            )
                        )

                        MsmpPasswordField(
                            value = uiState.confirmPassword,
                            onValueChange = viewModel::onConfirmPasswordChanged,
                            label = "Confirm Password",
                            isPasswordVisible = uiState.isConfirmPasswordVisible,
                            onTogglePasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
                            errorMessage = uiState.confirmPasswordError,
                            enabled = !uiState.isLoading,
                            imeAction = ImeAction.Done,
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus()
                                    viewModel.onRegisterClick()
                                }
                            )
                        )

                        MsmpPrimaryButton(
                            text = "Register Citizen Account",
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.onRegisterClick()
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
                                text = "Already registered?",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            MsmpTextButton(
                                text = "Sign In",
                                onClick = onNavigateToLogin,
                                enabled = !uiState.isLoading
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
