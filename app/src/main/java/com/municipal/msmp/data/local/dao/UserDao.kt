package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.relation.UserWithRoles
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int

    @Query("SELECT COUNT(*) FROM users")
    fun observeUserCount(): Flow<Int>

    @Transaction
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserWithRolesByEmail(email: String): UserWithRoles?

    @Transaction
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserWithRolesById(userId: Long): UserWithRoles?

    @Transaction
    @Query("SELECT * FROM users ORDER BY created_at_epoch_millis DESC")
    fun observeAllUsersWithRoles(): Flow<List<UserWithRoles>>

    @Transaction
    @Query("SELECT * FROM users ORDER BY created_at_epoch_millis DESC")
    suspend fun getAllUsersWithRoles(): List<UserWithRoles>

    @Query(
        """
        UPDATE users
        SET failed_login_attempts = :failedAttempts,
            account_status = :accountStatus,
            is_active = :isActive,
            locked_until_epoch_millis = :lockedUntilEpochMillis,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun updateFailedLoginState(
        userId: Long,
        failedAttempts: Int,
        accountStatus: String,
        isActive: Boolean,
        lockedUntilEpochMillis: Long?,
        updatedAtEpochMillis: Long
    )

    @Query(
        """
        UPDATE users
        SET failed_login_attempts = 0,
            locked_until_epoch_millis = NULL,
            account_status = 'ACTIVE',
            is_active = 1,
            last_login_at_epoch_millis = :loginAtEpochMillis,
            updated_at_epoch_millis = :loginAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun recordSuccessfulLogin(
        userId: Long,
        loginAtEpochMillis: Long
    )

    @Query(
        """
        UPDATE users
        SET password_hash = :passwordHash,
            failed_login_attempts = 0,
            locked_until_epoch_millis = NULL,
            account_status = :accountStatus,
            is_active = :isActive,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun updatePasswordAndResetLockout(
        userId: Long,
        passwordHash: String,
        accountStatus: String,
        isActive: Boolean,
        updatedAtEpochMillis: Long
    )

    @Query(
        """
        UPDATE users
        SET first_name = :firstName,
            last_name = :lastName,
            full_name = :fullName,
            phone_number = :phoneNumber,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun updatePermittedProfileFields(
        userId: Long,
        firstName: String,
        lastName: String,
        fullName: String,
        phoneNumber: String,
        updatedAtEpochMillis: Long
    )
}
