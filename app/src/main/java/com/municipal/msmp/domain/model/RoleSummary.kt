package com.municipal.msmp.domain.model

/**
 * Read-only summary of a municipal role persisted in Room.
 */
data class RoleSummary(
    val roleId: Long,
    val roleCode: String,
    val roleName: String,
    val description: String
)

/**
 * Read-only summary of a local demonstration account without exposing any credential hash.
 */
data class DemoAccountSummary(
    val userId: Long,
    val email: String,
    val fullName: String,
    val primaryRole: UserRoleType,
    val accountStatus: AccountStatus
)
