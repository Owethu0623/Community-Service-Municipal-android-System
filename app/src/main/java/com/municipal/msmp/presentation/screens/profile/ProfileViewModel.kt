package com.municipal.msmp.presentation.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.ProfileUpdateResult
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.IdentityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

data class ProfileUiState(
    val userId: Long? = null,
    val fullName: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val nationalIdNumber: String = "",
    val isCitizenAccount: Boolean = false,
    val roleLabel: String = "",
    val statusLabel: String = "",
    val registrationDateLabel: String = "",
    val firstNameError: String? = null,
    val lastNameError: String? = null,
    val phoneError: String? = null,
    val nationalIdError: String? = null,
    val bannerErrorMessage: String? = null,
    val bannerSuccessMessage: String? = null,
    val isSaving: Boolean = false
)

class ProfileViewModel(
    private val identityRepository: IdentityRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadActiveProfile()
    }

    private fun loadActiveProfile() {
        val current = sessionManager.currentUser.value ?: return
        val formattedDate = DateFormat.getDateInstance(DateFormat.MEDIUM)
            .format(Date(current.createdAtEpochMillis))

        _uiState.value = ProfileUiState(
            userId = current.userId,
            fullName = current.fullName,
            firstName = current.firstName,
            lastName = current.lastName,
            email = current.email,
            phoneNumber = current.phoneNumber,
            nationalIdNumber = current.nationalIdNumber.orEmpty(),
            isCitizenAccount = current.roles.contains(UserRoleType.CITIZEN),
            roleLabel = current.primaryRole.displayName,
            statusLabel = current.accountStatus.displayName,
            registrationDateLabel = formattedDate
        )

        viewModelScope.launch {
            val latest = identityRepository.getUserProfile(current.userId) ?: return@launch
            val refreshedDate = DateFormat.getDateInstance(DateFormat.MEDIUM)
                .format(Date(latest.createdAtEpochMillis))
            _uiState.update {
                it.copy(
                    fullName = latest.fullName,
                    firstName = latest.firstName,
                    lastName = latest.lastName,
                    email = latest.email,
                    phoneNumber = latest.phoneNumber,
                    nationalIdNumber = latest.nationalIdNumber.orEmpty(),
                    isCitizenAccount = latest.roles.contains(UserRoleType.CITIZEN),
                    roleLabel = latest.primaryRole.displayName,
                    statusLabel = latest.accountStatus.displayName,
                    registrationDateLabel = refreshedDate
                )
            }
        }
    }

    fun onFirstNameChanged(value: String) {
        _uiState.update {
            it.copy(firstName = value, firstNameError = null, bannerErrorMessage = null, bannerSuccessMessage = null)
        }
    }

    fun onLastNameChanged(value: String) {
        _uiState.update {
            it.copy(lastName = value, lastNameError = null, bannerErrorMessage = null, bannerSuccessMessage = null)
        }
    }

    fun onPhoneNumberChanged(value: String) {
        _uiState.update {
            it.copy(phoneNumber = value, phoneError = null, bannerErrorMessage = null, bannerSuccessMessage = null)
        }
    }

    fun onNationalIdChanged(value: String) {
        _uiState.update {
            it.copy(
                nationalIdNumber = value,
                nationalIdError = null,
                bannerErrorMessage = null,
                bannerSuccessMessage = null
            )
        }
    }

    fun onSaveProfileClick() {
        val current = _uiState.value
        val userId = current.userId ?: return

        val firstErr = if (current.firstName.trim().length < 2) {
            "First name must be at least 2 characters."
        } else null
        val lastErr = if (current.lastName.trim().length < 2) {
            "Last name must be at least 2 characters."
        } else null
        val phoneErr = if (!ValidationUtils.isValidPhoneNumber(current.phoneNumber)) {
            "Enter a valid phone number."
        } else null
        val nationalIdErr = if (current.isCitizenAccount &&
            !ValidationUtils.isValidOptionalNationalId(current.nationalIdNumber)
        ) {
            "National ID must be 6–20 alphanumeric characters if provided."
        } else null

        if (listOf(firstErr, lastErr, phoneErr, nationalIdErr).any { it != null }) {
            _uiState.update {
                it.copy(
                    firstNameError = firstErr,
                    lastNameError = lastErr,
                    phoneError = phoneErr,
                    nationalIdError = nationalIdErr
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, bannerErrorMessage = null, bannerSuccessMessage = null)
            }

            when (
                val result = identityRepository.updateOwnProfile(
                    userId = userId,
                    firstName = current.firstName,
                    lastName = current.lastName,
                    phoneNumber = current.phoneNumber,
                    nationalIdNumber = current.nationalIdNumber
                )
            ) {
                is ProfileUpdateResult.Success -> {
                    val activeToken = sessionManager.currentUser.value?.sessionToken
                    val updatedSessionUser = result.user.copy(sessionToken = activeToken)
                    sessionManager.startSession(updatedSessionUser)

                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            fullName = updatedSessionUser.fullName,
                            firstName = updatedSessionUser.firstName,
                            lastName = updatedSessionUser.lastName,
                            phoneNumber = updatedSessionUser.phoneNumber,
                            nationalIdNumber = updatedSessionUser.nationalIdNumber.orEmpty(),
                            bannerSuccessMessage = "Profile details updated successfully."
                        )
                    }
                }

                is ProfileUpdateResult.ValidationError -> {
                    _uiState.update {
                        it.copy(isSaving = false, bannerErrorMessage = result.message)
                    }
                }

                is ProfileUpdateResult.Error -> {
                    _uiState.update {
                        it.copy(isSaving = false, bannerErrorMessage = result.message)
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            identityRepository: IdentityRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(
                    identityRepository = identityRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
