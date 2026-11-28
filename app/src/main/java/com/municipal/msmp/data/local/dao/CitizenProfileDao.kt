package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.CitizenProfileEntity

@Dao
interface CitizenProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: CitizenProfileEntity): Long

    @Query("SELECT * FROM citizen_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getByUserId(userId: Long): CitizenProfileEntity?

    @Query(
        """
        UPDATE citizen_profiles
        SET national_id_number = :nationalIdNumber,
            updated_at_epoch_millis = :updatedAtEpochMillis
        WHERE userId = :userId
        """
    )
    suspend fun updateNationalId(
        userId: Long,
        nationalIdNumber: String?,
        updatedAtEpochMillis: Long
    ): Int
}
