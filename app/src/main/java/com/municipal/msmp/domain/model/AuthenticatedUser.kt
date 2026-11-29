package com.municipal.msmp.domain.model

/**
 * Domain model representing an authenticated user session and profile details.
 */
data class AuthenticatedUser(
    val userId: Long,
    val email: String,
    val firstName: String,
    val lastName: String,
    val fullName: String,
    val phoneNumber: String,
    val nationalIdNumber: String?,
    val accountStatus: AccountStatus,
    val roles: List<UserRoleType>,
    val primaryRole: UserRoleType,
    val createdAtEpochMillis: Long,
    val sessionToken: String? = null,
    val isDemonstrationSession: Boolean = true
) {
    val primaryRoleCode: String
        get() = primaryRole.roleCode

    val roleCodes: List<String>
        get() = roles.map { it.roleCode }

    fun hasRole(role: UserRoleType): Boolean =
        roles.contains(role) || primaryRole == role
}
