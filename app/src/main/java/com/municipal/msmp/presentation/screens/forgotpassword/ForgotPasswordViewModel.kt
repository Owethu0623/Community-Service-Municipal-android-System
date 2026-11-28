package com.municipal.msmp.presentation.screens.forgotpassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.PasswordResetResult
import com.municipal.msmp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PasswordRecoveryStep {
    VERIFY_ACCOUNT,
    SET_NEW_PASSWORD,
    COMPLETED
}

data class ForgotPasswordUiState(
    val step: PasswordRecoveryStep = PasswordRecoveryStep.VERIFY_ACCOUNT,
    val email: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isNewPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val newPasswordError: String? = null,
    val confirmPasswordError: String? = null,
    val bannerErrorMessage: String? = null,
    val isLoading: Boolean = false
)

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, bannerErrorMessage = null) }
    }

    fun onNewPasswordChanged(value: String) {
        _uiState.update {
            it.copy(newPassword = value, newPasswordError = null, bannerErrorMessage = null)
        }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, bannerErrorMessage = null)
        }
    }

    fun onToggleNewPasswordVisibility() {
        _uiState.update { it.copy(isNewPasswordVisible = !it.isNewPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onVerifyAccountClick() {
        val currentEmail = _uiState.value.email.trim()
        if (currentEmail.isEmpty()) {
            _uiState.update { it.copy(emailError = "Email address is required.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bannerErrorMessage = null, emailError = null) }

            when (val result = authRepository.verifyAccountForDemoPasswordReset(currentEmail)) {
                PasswordResetResult.Verified -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = PasswordRecoveryStep.SET_NEW_PASSWORD
                        )
                    }
                }

                PasswordResetResult.AccountNotFound -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = "No local account was found for that email address."
                        )
                    }
                }

                is PasswordResetResult.AccountUnavailable -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = result.message
                        )
                    }
                }

                is PasswordResetResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = result.message
                        )
                    }
                }

                is PasswordResetResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = result.message
                        )
                    }
                }

                PasswordResetResult.Completed -> Unit
            }
        }
    }

    fun onResetPasswordClick() {
        val current = _uiState.value
        val passwordErr = when {
            current.newPassword.isBlank() -> "New password is required."
            current.newPassword.length < 8 -> "Password must be at least 8 characters long."
            else -> null
        }
        val confirmErr = when {
            current.confirmPassword.isEmpty() -> "Please confirm the new password."
            current.newPassword != current.confirmPassword -> "Password confirmation does not match."
            else -> null
        }

        if (passwordErr != null || confirmErr != null) {
            _uiState.update {
                it.copy(
                    newPasswordError = passwordErr,
                    confirmPasswordError = confirmErr,
                    bannerErrorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, bannerErrorMessage = null) }

            when (
                val result = authRepository.completeDemoPasswordReset(
                    email = current.email,
                    newPassword = current.newPassword,
                    confirmPassword = current.confirmPassword
                )
            ) {
                PasswordResetResult.Completed -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            newPassword = "",
                            confirmPassword = "",
                            step = PasswordRecoveryStep.COMPLETED
                        )
                    }
                }

                PasswordResetResult.AccountNotFound -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = "Account record could not be located."
                        )
                    }
                }

                is PasswordResetResult.AccountUnavailable -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = result.message
                        )
                    }
                }

                is PasswordResetResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = result.message
                        )
                    }
                }

                is PasswordResetResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            bannerErrorMessage = result.message
                        )
                    }
                }

                PasswordResetResult.Verified -> Unit
            }
        }
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ForgotPasswordViewModel(authRepository) as T
                }
            }
    }
}
