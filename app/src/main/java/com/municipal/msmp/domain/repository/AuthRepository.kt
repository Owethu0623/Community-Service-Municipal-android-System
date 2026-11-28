package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuthResult
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.PasswordResetResult
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.UserRoleType
import kotlinx.coroutines.flow.Flow

/**
 * Authentication contract separating presentation/domain layers from the concrete auth mechanism.
 *
 * In Batch 2, this contract continues to be backed by
 * [com.municipal.msmp.data.repository.LocalDemoAuthRepository] using Room SQLite and salted
 * PBKDF2 password hashing for local demonstration. A future shared authentication service can
 * implement this interface without modifying ViewModels or Compose screens.
 */
interface AuthRepository {
    val isDemonstrationMode: Boolean

    suspend fun registerCitizen(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        nationalIdNumber: String,
        password: String,
        confirmPassword: String
    ): RegistrationResult

    suspend fun authenticate(
        email: String,
        password: String,
        rememberMe: Boolean
    ): AuthResult

    suspend fun restoreRememberedSession(): AuthenticatedUser?

    suspend fun logout(sessionToken: String?)

    suspend fun verifyAccountForDemoPasswordReset(email: String): PasswordResetResult

    suspend fun completeDemoPasswordReset(
        email: String,
        newPassword: String,
        confirmPassword: String
    ): PasswordResetResult

    suspend fun provisionLocalDemoAccount(
        firstName: String,
        lastName: String,
        email: String,
        phoneNumber: String,
        password: String,
        roleType: UserRoleType,
        accountStatus: AccountStatus = AccountStatus.ACTIVE,
        departmentCode: String? = null,
        skillCategoryCodes: List<String> = emptyList()
    ): DemoProvisionResult

    fun isRememberMeEnabled(): Boolean
    fun getRememberedEmail(): String
    fun observeLocalAccountCount(): Flow<Int>
}
