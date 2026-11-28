package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.UserSessionEntity

@Dao
interface UserSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UserSessionEntity): Long

    @Query("SELECT * FROM user_sessions WHERE session_token = :sessionToken AND is_active = 1 LIMIT 1")
    suspend fun getActiveSessionByToken(sessionToken: String): UserSessionEntity?

    @Query(
        """
        UPDATE user_sessions
        SET is_active = 0, ended_at_epoch_millis = :endedAtEpochMillis
        WHERE session_token = :sessionToken AND is_active = 1
        """
    )
    suspend fun deactivateSession(sessionToken: String, endedAtEpochMillis: Long)

    @Query(
        """
        UPDATE user_sessions
        SET is_active = 0, ended_at_epoch_millis = :endedAtEpochMillis
        WHERE userId = :userId AND is_active = 1
        """
    )
    suspend fun deactivateAllSessionsForUser(userId: Long, endedAtEpochMillis: Long)
}
