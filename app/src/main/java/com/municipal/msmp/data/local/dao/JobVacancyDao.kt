package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.JobVacancyEntity
import com.municipal.msmp.data.local.relation.JobVacancyWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface JobVacancyDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertVacancy(vacancy: JobVacancyEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVacanciesIgnore(vacancies: List<JobVacancyEntity>)

    @Update
    suspend fun updateVacancy(vacancy: JobVacancyEntity)

    @Query("SELECT COUNT(*) FROM job_vacancies")
    suspend fun countVacancies(): Int

    @Query("SELECT MAX(vacancyId) FROM job_vacancies")
    suspend fun getMaxVacancyId(): Long?

    @Query("SELECT * FROM job_vacancies WHERE vacancyId = :vacancyId LIMIT 1")
    suspend fun getVacancyById(vacancyId: Long): JobVacancyEntity?

    @Transaction
    @Query("SELECT * FROM job_vacancies WHERE vacancy_status = 'PUBLISHED' ORDER BY closing_date_epoch_day ASC, vacancyId DESC")
    fun observePublishedVacancies(): Flow<List<JobVacancyWithDetails>>

    @Transaction
    @Query("SELECT * FROM job_vacancies ORDER BY updated_at_epoch_millis DESC, vacancyId DESC")
    fun observeAllVacancies(): Flow<List<JobVacancyWithDetails>>

    @Transaction
    @Query("SELECT * FROM job_vacancies WHERE vacancyId = :vacancyId LIMIT 1")
    fun observeVacancyWithDetailsById(vacancyId: Long): Flow<JobVacancyWithDetails?>

    @Transaction
    @Query("SELECT * FROM job_vacancies WHERE vacancyId = :vacancyId LIMIT 1")
    suspend fun getVacancyWithDetailsById(vacancyId: Long): JobVacancyWithDetails?
}
