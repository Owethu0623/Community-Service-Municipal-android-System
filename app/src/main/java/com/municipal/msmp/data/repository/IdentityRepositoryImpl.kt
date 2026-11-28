package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.CitizenProfileEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.relation.UserWithRoles
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DemoAccountSummary
import com.municipal.msmp.domain.model.ProfileUpdateResult
import com.municipal.msmp.domain.model.RoleSummary
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.IdentityRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [IdentityRepository].
 */
class IdentityRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : IdentityRepository {

    override suspend fun ensureFoundationSeeded() {
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
        }
    }

    override fun observeRoles(): Flow<List<RoleSummary>> =
        database.roleDao().observeAllRoles().map { roles ->
            roles.map { entity ->
                RoleSummary(
                    roleId = entity.roleId,
                    roleCode = entity.roleCode,
                    roleName = entity.roleName,
                    description = entity.description
                )
            }
        }

    override fun observeDemoAccountSummaries(): Flow<List<DemoAccountSummary>> =
        database.userDao().observeAllUsersWithRoles().map { users ->
            users.mapNotNull { relation ->
                val primaryRole = relation.roles
                    .firstNotNullOfOrNull { UserRoleType.fromCode(it.roleCode) }
                    ?: return@mapNotNull null

                DemoAccountSummary(
                    userId = relation.user.userId,
                    email = relation.user.email,
                    fullName = relation.user.fullName,
                    primaryRole = primaryRole,
                    accountStatus = AccountStatus.fromCode(relation.user.accountStatus)
                )
            }
        }

    override fun observeUserCount(): Flow<Int> =
        database.userDao().observeUserCount()

    override suspend fun getUserProfile(userId: Long): AuthenticatedUser? =
        withContext(Dispatchers.IO) {
            val relation = database.userDao().getUserWithRolesById(userId) ?: return@withContext null
            relation.toAuthenticatedUser(sessionToken = null)
        }

    override suspend fun updateOwnProfile(
        userId: Long,
        firstName: String,
        lastName: String,
        phoneNumber: String,
        nationalIdNumber: String
    ): ProfileUpdateResult = withContext(Dispatchers.IO) {
        val trimmedFirst = firstName.trim()
        val trimmedLast = lastName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedNationalId = nationalIdNumber.trim()

        if (trimmedFirst.length < 2) {
            return@withContext ProfileUpdateResult.ValidationError("First name must be at least 2 characters.")
        }
        if (trimmedLast.length < 2) {
            return@withContext ProfileUpdateResult.ValidationError("Last name must be at least 2 characters.")
        }
        if (!ValidationUtils.isValidPhoneNumber(trimmedPhone)) {
            return@withContext ProfileUpdateResult.ValidationError("Enter a valid phone number.")
        }
        if (!ValidationUtils.isValidOptionalNationalId(trimmedNationalId)) {
            return@withContext ProfileUpdateResult.ValidationError(
                "National ID must be 6–20 alphanumeric characters if provided."
            )
        }

        try {
            val existingRelation = database.userDao().getUserWithRolesById(userId)
                ?: return@withContext ProfileUpdateResult.Error("Account record not found.")

            val fullName = "$trimmedFirst $trimmedLast".trim()
            val now = System.currentTimeMillis()
            val roles = existingRelation.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
            val isCitizen = roles.contains(UserRoleType.CITIZEN)

            database.withTransaction {
                // Only permitted personal fields are updated; roles and account status remain untouched.
                database.userDao().updatePermittedProfileFields(
                    userId = userId,
                    firstName = trimmedFirst,
                    lastName = trimmedLast,
                    fullName = fullName,
                    phoneNumber = trimmedPhone,
                    updatedAtEpochMillis = now
                )

                if (isCitizen) {
                    val existingCitizenProfile = database.citizenProfileDao().getByUserId(userId)
                    val normalizedId = trimmedNationalId.ifEmpty { null }
                    if (existingCitizenProfile == null) {
                        database.citizenProfileDao().upsertProfile(
                            CitizenProfileEntity(
                                userId = userId,
                                nationalIdNumber = normalizedId,
                                createdAtEpochMillis = now,
                                updatedAtEpochMillis = now
                            )
                        )
                    } else {
                        database.citizenProfileDao().updateNationalId(
                            userId = userId,
                            nationalIdNumber = normalizedId,
                            updatedAtEpochMillis = now
                        )
                    }
                }

                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = userId,
                        eventType = "PROFILE_UPDATED",
                        summary = "Permitted profile details updated by account holder.",
                        createdAtEpochMillis = now
                    )
                )
            }

            val updatedRelation = database.userDao().getUserWithRolesById(userId)
                ?: return@withContext ProfileUpdateResult.Error("Unable to reload updated profile.")
            val mapped = updatedRelation.toAuthenticatedUser(sessionToken = null)
                ?: return@withContext ProfileUpdateResult.Error("No valid municipal role assigned.")

            ProfileUpdateResult.Success(mapped)
        } catch (exception: Exception) {
            ProfileUpdateResult.Error(exception.message ?: "Unable to update profile.")
        }
    }

    private fun UserWithRoles.toAuthenticatedUser(sessionToken: String?): AuthenticatedUser? {
        val mappedRoles = roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
        val primaryRole = mappedRoles.firstOrNull() ?: return null
        val derivedFirst = user.firstName.ifBlank {
            user.fullName.substringBefore(' ', user.fullName)
        }
        val derivedLast = user.lastName.ifBlank {
            user.fullName.substringAfter(' ', "")
        }

        return AuthenticatedUser(
            userId = user.userId,
            email = user.email,
            firstName = derivedFirst,
            lastName = derivedLast,
            fullName = user.fullName,
            phoneNumber = user.phoneNumber,
            nationalIdNumber = citizenProfile?.nationalIdNumber,
            accountStatus = AccountStatus.fromCode(user.accountStatus),
            roles = mappedRoles,
            primaryRole = primaryRole,
            createdAtEpochMillis = user.createdAtEpochMillis,
            sessionToken = sessionToken,
            isDemonstrationSession = true
        )
    }
}
