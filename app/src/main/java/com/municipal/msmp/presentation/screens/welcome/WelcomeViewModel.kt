package com.municipal.msmp.presentation.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.domain.model.RoleSummary
import com.municipal.msmp.domain.repository.IdentityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class WelcomeUiState(
    val roles: List<RoleSummary> = emptyList()
)

class WelcomeViewModel(
    identityRepository: IdentityRepository
) : ViewModel() {

    val uiState: StateFlow<WelcomeUiState> = identityRepository.observeRoles()
        .map { roles -> WelcomeUiState(roles = roles) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WelcomeUiState()
        )

    companion object {
        fun provideFactory(identityRepository: IdentityRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return WelcomeViewModel(identityRepository) as T
                }
            }
    }
}
