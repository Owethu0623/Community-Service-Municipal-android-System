package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.FacilityClosureEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FacilityClosureDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertClosure(closure: FacilityClosureEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClosures(closures: List<FacilityClosureEntity>): List<Long>

    @Query(
        """
        SELECT * FROM facility_closures
        WHERE facility_id = :facilityId AND is_active = 1
        ORDER BY start_date_epoch_day ASC
        """
    )
    fun observeActiveClosuresForFacility(facilityId: Long): Flow<List<FacilityClosureEntity>>

    @Query(
        """
        SELECT * FROM facility_closures
        WHERE facility_id = :facilityId
          AND is_active = 1
          AND start_date_epoch_day <= :epochDay
          AND end_date_epoch_day >= :epochDay
        """
    )
    suspend fun getActiveClosuresOnDate(facilityId: Long, epochDay: Long): List<FacilityClosureEntity>

    @Query(
        """
        SELECT * FROM facility_closures
        WHERE facility_id = :facilityId
          AND is_active = 1
          AND end_date_epoch_day >= :fromEpochDay
          AND start_date_epoch_day <= :toEpochDay
        ORDER BY start_date_epoch_day ASC
        """
    )
    suspend fun getActiveClosuresInRange(
        facilityId: Long,
        fromEpochDay: Long,
        toEpochDay: Long
    ): List<FacilityClosureEntity>

    @Query("UPDATE facility_closures SET is_active = 0 WHERE closureId = :closureId")
    suspend fun deactivateClosure(closureId: Long): Int
}
