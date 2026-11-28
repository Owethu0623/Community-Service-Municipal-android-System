package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountHistoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHistory(entry: UserAccountHistoryEntity): Long

    @Query("SELECT * FROM user_account_history WHERE userId = :userId ORDER BY created_at_epoch_millis DESC")
    suspend fun getHistoryForUser(userId: Long): List<UserAccountHistoryEntity>

    @Query("SELECT * FROM user_account_history WHERE userId = :userId ORDER BY created_at_epoch_millis DESC LIMIT :limit")
    fun observeHistoryForUser(userId: Long, limit: Int = 20): Flow<List<UserAccountHistoryEntity>>
}

