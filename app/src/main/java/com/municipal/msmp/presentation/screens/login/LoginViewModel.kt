package com.municipal.msmp.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.AuthRepository
import com.municipal.msmp.domain.repository.IdentityRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val identityRepository: IdentityRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LoginUiState(
            email = authRepository.getRememberedEmail(),
            rememberMe = authRepository.isRememberMeEnabled(),
            isDemonstrationMode = authRepository.isDemonstrationMode
        )
    )
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<LoginNavigationEvent>()
    val navigationEvents: SharedFlow<LoginNavigationEvent> = _navigationEvents.asSharedFlow()

    init {
        observeLocalAccounts()
    }

    private fun observeLocalAccounts() {
        viewModelScope.launch {
            identityRepository.ensureFoundationSeeded()
            identityRepository.observeDemoAccountSummaries().collect { accounts ->
                _uiState.update { it.copy(localAccounts = accounts) }
            }
        }
    }

    fun onEmailChanged(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                authErrorMessage = null
            )
        }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update {
            it.copy(
                password = password,
                passwordError = null,
                authErrorMessage = null
            )
        }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRememberMeChanged(rememberMe: Boolean) {
        _uiState.update { it.copy(rememberMe = rememberMe) }
    }

    fun onSelectLocalEmail(email: String) {
        _uiState.update {
            it.copy(
                email = email,
                emailError = null,
                authErrorMessage = null
            )
        }
    }

    fun onLoginClick() {
        val current = _uiState.value
        val trimmedEmail = current.email.trim()

        val emailError = when {
            trimmedEmail.isEmpty() -> "Email address is required."
            !ValidationUtils.isValidEmail(trimmedEmail) -> "Enter a valid email address."
            else -> null
        }
        val passwordError = when {
            current.password.isEmpty() -> "Password is required."
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    authErrorMessage = null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authErrorMessage = null) }

            when (
                val result = authRepository.authenticate(
                    email = trimmedEmail,
                    password = current.password,
                    rememberMe = current.rememberMe
                )
            ) {
                is AuthResult.Success -> {
                    sessionManager.startSession(result.user)
                    _uiState.update { it.copy(isLoading = false, password = "") }
                    _navigationEvents.emit(
                        LoginNavigationEvent.NavigateToDashboard(result.user.primaryRole)
                    )
                }

                is AuthResult.InvalidCredentials -> {
                    val remainingHint = result.remainingAttempts?.let { remaining ->
                        if (remaining > 0) {
                            " ($remaining attempt${if (remaining == 1) "" else "s"} remaining before temporary lockout)"
                        } else {
                            ""
                        }
                    }.orEmpty()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = if (it.localAccounts.isEmpty()) {
                                "No local accounts exist yet. Register as a Citizen or provision a local demo user below."
                            } else {
                                "Invalid email address or password.$remainingHint"
                            }
                        )
                    }
                }

                AuthResult.AccountSuspended -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = "This account has been suspended and cannot sign in. Contact municipal administration."
                        )
                    }
                }

                AuthResult.AccountDeactivated -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = "This account is deactivated and cannot sign in."
                        )
                    }
                }

                is AuthResult.AccountLocked -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = "This account is temporarily locked due to repeated failed sign-in attempts. Use Forgot password to reset or wait for the lockout period to expire."
                        )
                    }
                }

                is AuthResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            authErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun onOpenProvisionDialog() {
        _uiState.update {
            it.copy(
                isProvisionDialogVisible = true,
                provisionErrorMessage = null,
                demoStatusBannerMessage = null
            )
        }
    }

    fun onDismissProvisionDialog() {
        _uiState.update {
            it.copy(
                isProvisionDialogVisible = false,
                provisionPassword = "",
                isProvisionPasswordVisible = false,
                provisionErrorMessage = null
            )
        }
    }

    fun onProvisionFirstNameChanged(value: String) {
        _uiState.update { it.copy(provisionFirstName = value, provisionErrorMessage = null) }
    }

    fun onProvisionLastNameChanged(value: String) {
        _uiState.update { it.copy(provisionLastName = value, provisionErrorMessage = null) }
    }

    fun onProvisionEmailChanged(email: String) {
        _uiState.update { it.copy(provisionEmail = email, provisionErrorMessage = null) }
    }

    fun onProvisionPhoneChanged(value: String) {
        _uiState.update { it.copy(provisionPhoneNumber = value, provisionErrorMessage = null) }
    }

    fun onProvisionPasswordChanged(password: String) {
        _uiState.update { it.copy(provisionPassword = password, provisionErrorMessage = null) }
    }

    fun onToggleProvisionPasswordVisibility() {
        _uiState.update {
            it.copy(isProvisionPasswordVisible = !it.isProvisionPasswordVisible)
        }
    }

    fun onProvisionRoleSelected(roleType: UserRoleType) {
        _uiState.update { it.copy(provisionRole = roleType, provisionErrorMessage = null) }
    }

    fun onProvisionDepartmentSelected(departmentCode: String) {
        _uiState.update { it.copy(provisionDepartmentCode = departmentCode, provisionErrorMessage = null) }
    }

    fun onProvisionAccountStatusSelected(status: AccountStatus) {
        _uiState.update { it.copy(provisionAccountStatus = status, provisionErrorMessage = null) }
    }

    fun onSubmitProvisionLocalDemoAccount() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isProvisionLoading = true, provisionErrorMessage = null) }

            val deptCode = if (current.provisionRole.isEmployeeRole) current.provisionDepartmentCode else null

            when (
                val result = authRepository.provisionLocalDemoAccount(
                    firstName = current.provisionFirstName,
                    lastName = current.provisionLastName,
                    email = current.provisionEmail,
                    phoneNumber = current.provisionPhoneNumber,
                    password = current.provisionPassword,
                    roleType = current.provisionRole,
                    accountStatus = current.provisionAccountStatus,
                    departmentCode = deptCode
                )
            ) {
                is DemoProvisionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isProvisionDialogVisible = false,
                            isProvisionLoading = false,
                            provisionFirstName = "",
                            provisionLastName = "",
                            provisionEmail = "",
                            provisionPhoneNumber = "",
                            provisionPassword = "",
                            isProvisionPasswordVisible = false,
                            provisionErrorMessage = null,
                            email = result.user.email,
                            password = "",
                            emailError = null,
                            authErrorMessage = null,
                            demoStatusBannerMessage = "Demo account created for ${result.user.email} (${result.user.primaryRole.displayName} · ${result.user.accountStatus.displayName})."
                        )
                    }
                }

                DemoProvisionResult.EmailAlreadyExists -> {
                    _uiState.update {
                        it.copy(
                            isProvisionLoading = false,
                            provisionErrorMessage = "An account with this email already exists in the local database."
                        )
                    }
                }

                is DemoProvisionResult.ValidationError -> {
                    _uiState.update {
                        it.copy(
                            isProvisionLoading = false,
                            provisionErrorMessage = result.message
                        )
                    }
                }

                is DemoProvisionResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isProvisionLoading = false,
                            provisionErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            authRepository: AuthRepository,
            identityRepository: IdentityRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return LoginViewModel(
                    authRepository = authRepository,
                    identityRepository = identityRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
