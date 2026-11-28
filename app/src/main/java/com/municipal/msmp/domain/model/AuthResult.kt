package com.municipal.msmp.domain.model

/**
 * Outcome of an authentication attempt.
 */
sealed interface AuthResult {
    data class Success(val user: AuthenticatedUser) : AuthResult
    data class InvalidCredentials(val remainingAttempts: Int? = null) : AuthResult
    data object AccountSuspended : AuthResult
    data object AccountDeactivated : AuthResult
    data class AccountLocked(val lockedUntilEpochMillis: Long? = null) : AuthResult
    data class Error(val message: String) : AuthResult
}

/**
 * Outcome of public Citizen self-registration.
 */
sealed interface RegistrationResult {
    data class Success(val user: AuthenticatedUser) : RegistrationResult
    data object EmailAlreadyExists : RegistrationResult
    data class ValidationError(val message: String) : RegistrationResult
    data class Error(val message: String) : RegistrationResult
}

/**
 * Outcome of local demonstration password recovery.
 */
sealed interface PasswordResetResult {
    data object Verified : PasswordResetResult
    data object Completed : PasswordResetResult
    data object AccountNotFound : PasswordResetResult
    data class AccountUnavailable(val message: String) : PasswordResetResult
    data class ValidationError(val message: String) : PasswordResetResult
    data class Error(val message: String) : PasswordResetResult
}

/**
 * Outcome of updating permitted profile information.
 */
sealed interface ProfileUpdateResult {
    data class Success(val user: AuthenticatedUser) : ProfileUpdateResult
    data class ValidationError(val message: String) : ProfileUpdateResult
    data class Error(val message: String) : ProfileUpdateResult
}

/**
 * Outcome of provisioning a local demonstration account in Room.
 */
sealed interface DemoProvisionResult {
    data class Success(val user: AuthenticatedUser) : DemoProvisionResult
    data object EmailAlreadyExists : DemoProvisionResult
    data class ValidationError(val message: String) : DemoProvisionResult
    data class Error(val message: String) : DemoProvisionResult
}
