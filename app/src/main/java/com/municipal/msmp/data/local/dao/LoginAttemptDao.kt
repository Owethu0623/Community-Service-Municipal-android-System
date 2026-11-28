package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.LoginAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoginAttemptDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttempt(attempt: LoginAttemptEntity): Long

    @Query("SELECT * FROM login_attempts WHERE LOWER(email) = LOWER(:email) ORDER BY attempted_at_epoch_millis DESC LIMIT :limit")
    suspend fun getRecentAttemptsForEmail(email: String, limit: Int = 10): List<LoginAttemptEntity>

    @Query("SELECT * FROM login_attempts WHERE userId = :userId ORDER BY attempted_at_epoch_millis DESC LIMIT :limit")
    fun observeRecentAttemptsForUser(userId: Long, limit: Int = 10): Flow<List<LoginAttemptEntity>>
}

