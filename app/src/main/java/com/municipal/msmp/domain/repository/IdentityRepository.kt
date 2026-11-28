package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DemoAccountSummary
import com.municipal.msmp.domain.model.ProfileUpdateResult
import com.municipal.msmp.domain.model.RoleSummary
import kotlinx.coroutines.flow.Flow

/**
 * Repository contract for foundational shared identity structures (roles, permissions, and profiles).
 */
interface IdentityRepository {
    suspend fun ensureFoundationSeeded()
    fun observeRoles(): Flow<List<RoleSummary>>
    fun observeDemoAccountSummaries(): Flow<List<DemoAccountSummary>>
    fun observeUserCount(): Flow<Int>
    suspend fun getUserProfile(userId: Long): AuthenticatedUser?
    suspend fun updateOwnProfile(
        userId: Long,
        firstName: String,
        lastName: String,
        phoneNumber: String,
        nationalIdNumber: String
    ): ProfileUpdateResult
}
