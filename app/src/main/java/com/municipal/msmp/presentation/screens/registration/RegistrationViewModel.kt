package com.municipal.msmp.presentation.screens.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val nationalIdNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val emailError: String? = null,
    val phoneError: String? = null,
    val nationalIdError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val formErrorMessage: String? = null,
    val isLoading: Boolean = false,
    val registeredEmail: String? = null
)

class RegistrationViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistrationUiState())
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun onFirstNameChanged(value: String) {
        _uiState.update { it.copy(firstName = value, firstNameError = null, formErrorMessage = null) }
    }

    fun onLastNameChanged(value: String) {
        _uiState.update { it.copy(lastName = value, lastNameError = null, formErrorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, emailError = null, formErrorMessage = null) }
    }

    fun onPhoneNumberChanged(value: String) {
        _uiState.update { it.copy(phoneNumber = value, phoneError = null, formErrorMessage = null) }
    }

    fun onNationalIdChanged(value: String) {
        _uiState.update { it.copy(nationalIdNumber = value, nationalIdError = null, formErrorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null, formErrorMessage = null) }
    }

    fun onConfirmPasswordChanged(value: String) {
        _uiState.update {
            it.copy(confirmPassword = value, confirmPasswordError = null, formErrorMessage = null)
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun onRegisterClick() {
        val current = _uiState.value
        val firstErr = if (current.firstName.trim().length < 2) {
            "First name must be at least 2 characters."
        } else null
        val lastErr = if (current.lastName.trim().length < 2) {
            "Last name must be at least 2 characters."
        } else null
        val emailErr = when {
            current.email.trim().isEmpty() -> "Email address is required."
            !ValidationUtils.isValidEmail(current.email) -> "Enter a valid email address."
            else -> null
        }
        val phoneErr = when {
            current.phoneNumber.trim().isEmpty() -> "Phone number is required."
            !ValidationUtils.isValidPhoneNumber(current.phoneNumber) -> "Enter a valid phone number."
            else -> null
        }
        val nationalIdErr = if (!ValidationUtils.isValidOptionalNationalId(current.nationalIdNumber)) {
            "National ID must be 6–20 alphanumeric characters if provided."
        } else null
        val passwordErr = ValidationUtils.validatePassword(current.password)
        val confirmErr = when {
            current.confirmPassword.isEmpty() -> "Please confirm your password."
            current.password != current.confirmPassword -> "Password confirmation does not match."
            else -> null
        }

        if (listOf(firstErr, lastErr, emailErr, phoneErr, nationalIdErr, passwordErr, confirmErr).any { it != null }) {
            _uiState.update {
                it.copy(
                    firstNameError = firstErr,
                    lastNameError = lastErr,
                    emailError = emailErr,
                    phoneError = phoneErr,
                    nationalIdError = nationalIdErr,
                    passwordError = passwordErr,
                    confirmPasswordError = confirmErr,
                    formErrorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formErrorMessage = null) }

            when (
                val result = authRepository.registerCitizen(
                    firstName = current.firstName,
                    lastName = current.lastName,
                    email = current.email,
                    phoneNumber = current.phoneNumber,
                    nationalIdNumber = current.nationalIdNumber,
                    password = current.password,
                    confirmPassword = current.confirmPassword
                )
            ) {
                is RegistrationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            password = "",
                            confirmPassword = "",
                            registeredEmail = result.user.email
                        )
                    }
                }

                RegistrationResult.EmailAlreadyExists -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            emailError = "An account with this email address already exists."
                        )
                    }
                }

                is RegistrationResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            formErrorMessage = result.message
                        )
                    }
                }

                is RegistrationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            formErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(authRepository: AuthRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RegistrationViewModel(authRepository) as T
                }
            }
    }
}
