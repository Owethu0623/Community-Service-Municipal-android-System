package com.municipal.msmp.presentation.screens.forgotpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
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
import com.municipal.msmp.presentation.components.MsmpOutlinedButton
import com.municipal.msmp.presentation.components.MsmpPasswordField
import com.municipal.msmp.presentation.components.MsmpPrimaryButton
import com.municipal.msmp.presentation.components.MsmpTextField
import com.municipal.msmp.presentation.components.MsmpTopBar
import com.municipal.msmp.presentation.theme.ErrorContainer
import com.municipal.msmp.presentation.theme.ErrorRed
import com.municipal.msmp.presentation.theme.SuccessContainer
import com.municipal.msmp.presentation.theme.SuccessGreen
import com.municipal.msmp.presentation.theme.TextSecondary
import com.municipal.msmp.presentation.theme.WarningAmber
import com.municipal.msmp.presentation.theme.WarningContainer

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onNavigateBack: () -> Unit,
    onReturnToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current

    Scaffold(
        topBar = {
            MsmpTopBar(
                title = "Password Recovery",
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MsmpNoticeBanner(
                    icon = Icons.Outlined.Info,
                    title = "Demonstration Password Reset Flow",
                    message = "No municipal email server is connected in this local prototype, so no recovery email is sent. Production email-based recovery will replace this local reset step in a later batch.",
                    containerColor = WarningContainer,
                    contentColor = WarningAmber
                )

                when (uiState.step) {
                    PasswordRecoveryStep.VERIFY_ACCOUNT -> {
                        MsmpCard {
                            Text(
                                text = "Locate Local Account",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Enter the email address registered on this device to verify account eligibility for a local password reset.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            if (uiState.bannerErrorMessage != null) {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.ErrorOutline,
                                    title = "Account Check Failed",
                                    message = uiState.bannerErrorMessage.orEmpty(),
                                    containerColor = ErrorContainer,
                                    contentColor = ErrorRed
                                )
                            }

                            MsmpTextField(
                                value = uiState.email,
                                onValueChange = viewModel::onEmailChanged,
                                label = "Registered Email Address",
                                placeholder = "name@municipality.gov",
                                errorMessage = uiState.emailError,
                                enabled = !uiState.isLoading,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        viewModel.onVerifyAccountClick()
                                    }
                                )
                            )

                            MsmpPrimaryButton(
                                text = "Verify Account",
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.onVerifyAccountClick()
                                },
                                isLoading = uiState.isLoading
                            )

                            MsmpOutlinedButton(
                                text = "Return to Sign In",
                                onClick = onReturnToLogin,
                                enabled = !uiState.isLoading
                            )
                        }
                    }

                    PasswordRecoveryStep.SET_NEW_PASSWORD -> {
                        MsmpCard {
                            Text(
                                text = "Set New Local Password",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "Account verified for ${uiState.email.trim()}. Enter a new password to replace the stored credential hash.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            if (uiState.bannerErrorMessage != null) {
                                MsmpNoticeBanner(
                                    icon = Icons.Outlined.ErrorOutline,
                                    title = "Reset Failed",
                                    message = uiState.bannerErrorMessage.orEmpty(),
                                    containerColor = ErrorContainer,
                                    contentColor = ErrorRed
                                )
                            }

                            MsmpPasswordField(
                                value = uiState.newPassword,
                                onValueChange = viewModel::onNewPasswordChanged,
                                label = "New Password",
                                isPasswordVisible = uiState.isNewPasswordVisible,
                                onTogglePasswordVisibility = viewModel::onToggleNewPasswordVisibility,
                                errorMessage = uiState.newPasswordError,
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
                                label = "Confirm New Password",
                                isPasswordVisible = uiState.isConfirmPasswordVisible,
                                onTogglePasswordVisibility = viewModel::onToggleConfirmPasswordVisibility,
                                errorMessage = uiState.confirmPasswordError,
                                enabled = !uiState.isLoading,
                                imeAction = ImeAction.Done,
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        focusManager.clearFocus()
                                        viewModel.onResetPasswordClick()
                                    }
                                )
                            )

                            MsmpPrimaryButton(
                                text = "Update Password",
                                onClick = {
                                    focusManager.clearFocus()
                                    viewModel.onResetPasswordClick()
                                },
                                isLoading = uiState.isLoading
                            )
                        }
                    }

                    PasswordRecoveryStep.COMPLETED -> {
                        MsmpNoticeBanner(
                            icon = Icons.Outlined.CheckCircle,
                            title = "Password Updated",
                            message = "Your local password hash has been updated and any previous sign-in lockout has been cleared.",
                            containerColor = SuccessContainer,
                            contentColor = SuccessGreen
                        )

                        MsmpPrimaryButton(
                            text = "Return to Sign In",
                            onClick = onReturnToLogin
                        )
                    }
                }
            }
        }
    }
}
