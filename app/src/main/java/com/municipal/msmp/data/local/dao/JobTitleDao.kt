package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.municipal.msmp.data.local.entity.JobTitleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JobTitleDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertJobTitles(titles: List<JobTitleEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertJobTitle(title: JobTitleEntity): Long

    @Update
    suspend fun updateJobTitle(title: JobTitleEntity): Int

    @Query("SELECT * FROM job_titles ORDER BY is_active DESC, title_name ASC")
    fun observeAllJobTitles(): Flow<List<JobTitleEntity>>

    @Query("SELECT * FROM job_titles ORDER BY is_active DESC, title_name ASC")
    suspend fun getAllJobTitles(): List<JobTitleEntity>

    @Query("SELECT * FROM job_titles WHERE jobTitleId = :jobTitleId LIMIT 1")
    suspend fun getJobTitleById(jobTitleId: Long): JobTitleEntity?

    @Query("SELECT * FROM job_titles WHERE LOWER(title_code) = LOWER(:titleCode) LIMIT 1")
    suspend fun getJobTitleByCode(titleCode: String): JobTitleEntity?

    @Query("SELECT COUNT(*) FROM job_titles")
    suspend fun countJobTitles(): Int
}
