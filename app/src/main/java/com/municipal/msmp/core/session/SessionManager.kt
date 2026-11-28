package com.municipal.msmp.core.session

import com.municipal.msmp.domain.model.AuthenticatedUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory holder for the active authenticated municipal session.
 */
class SessionManager {

    private val _currentUser = MutableStateFlow<AuthenticatedUser?>(null)
    val currentUser: StateFlow<AuthenticatedUser?> = _currentUser.asStateFlow()

    fun startSession(user: AuthenticatedUser) {
        _currentUser.value = user
    }

    fun clearSession() {
        _currentUser.value = null
    }
}
