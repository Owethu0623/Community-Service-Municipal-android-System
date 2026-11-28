package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.municipal.msmp.data.local.entity.InterviewEntity
import com.municipal.msmp.data.local.entity.InterviewEvaluationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InterviewDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInterview(interview: InterviewEntity): Long

    @Update
    suspend fun updateInterview(interview: InterviewEntity)

    @Query("SELECT * FROM interviews WHERE interviewId = :interviewId LIMIT 1")
    suspend fun getInterviewById(interviewId: Long): InterviewEntity?

    @Query("SELECT * FROM interviews WHERE application_id = :applicationId ORDER BY interview_round DESC, interviewId DESC")
    suspend fun getInterviewsForApplication(applicationId: Long): List<InterviewEntity>

    @Query("SELECT * FROM interviews ORDER BY interview_date_epoch_day ASC, start_time_minutes ASC")
    fun observeAllInterviews(): Flow<List<InterviewEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEvaluation(evaluation: InterviewEvaluationEntity): Long

    @Query("SELECT * FROM interview_evaluations WHERE interview_id = :interviewId ORDER BY evaluated_at_epoch_millis DESC")
    suspend fun getEvaluationsForInterview(interviewId: Long): List<InterviewEvaluationEntity>
}
