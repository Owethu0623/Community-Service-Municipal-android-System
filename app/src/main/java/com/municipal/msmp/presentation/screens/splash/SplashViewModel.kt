package com.municipal.msmp.presentation.screens.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.AuthRepository
import com.municipal.msmp.domain.repository.IdentityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface SplashDestination {
    data object Welcome : SplashDestination
    data class Dashboard(val role: UserRoleType) : SplashDestination
}

data class SplashUiState(
    val statusMessage: String = "Initializing municipal identity foundation...",
    val targetDestination: SplashDestination? = null
)

class SplashViewModel(
    private val identityRepository: IdentityRepository,
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        initializePlatform()
    }

    private fun initializePlatform() {
        viewModelScope.launch {
            identityRepository.ensureFoundationSeeded()
            val restoredUser = authRepository.restoreRememberedSession()
            delay(900L)

            if (restoredUser != null) {
                sessionManager.startSession(restoredUser)
                _uiState.value = SplashUiState(
                    statusMessage = "Restoring active session...",
                    targetDestination = SplashDestination.Dashboard(restoredUser.primaryRole)
                )
            } else {
                _uiState.value = SplashUiState(
                    statusMessage = "Ready",
                    targetDestination = SplashDestination.Welcome
                )
            }
        }
    }

    companion object {
        fun provideFactory(
            identityRepository: IdentityRepository,
            authRepository: AuthRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SplashViewModel(
                    identityRepository = identityRepository,
                    authRepository = authRepository,
                    sessionManager = sessionManager
                ) as T
            }
        }
    }
}
