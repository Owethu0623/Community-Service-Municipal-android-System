package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.ApplicantEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.ApplicantQualificationEntity
import com.municipal.msmp.data.local.entity.ApplicantSkillEntity
import com.municipal.msmp.data.local.entity.JobApplicationEntity
import com.municipal.msmp.data.local.entity.RecruitmentDocumentEntity
import com.municipal.msmp.data.local.entity.RecruitmentStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ShortlistingEntity
import com.municipal.msmp.data.local.relation.JobApplicationWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface JobApplicationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertApplication(application: JobApplicationEntity): Long

    @Update
    suspend fun updateApplication(application: JobApplicationEntity)

    @Query("SELECT MAX(applicationId) FROM job_applications")
    suspend fun getMaxApplicationId(): Long?

    @Query("SELECT * FROM job_applications WHERE applicationId = :applicationId LIMIT 1")
    suspend fun getApplicationById(applicationId: Long): JobApplicationEntity?

    @Query("SELECT * FROM job_applications WHERE vacancy_id = :vacancyId AND applicant_user_id = :applicantUserId ORDER BY applicationId DESC")
    suspend fun getApplicationsByVacancyAndUser(
        vacancyId: Long,
        applicantUserId: Long
    ): List<JobApplicationEntity>

    @Transaction
    @Query("SELECT * FROM job_applications WHERE applicant_user_id = :applicantUserId ORDER BY updated_at_epoch_millis DESC, applicationId DESC")
    fun observeApplicationsForApplicant(applicantUserId: Long): Flow<List<JobApplicationWithDetails>>

    @Transaction
    @Query("SELECT * FROM job_applications WHERE applicant_user_id = :applicantUserId ORDER BY updated_at_epoch_millis DESC, applicationId DESC")
    suspend fun getApplicationsForApplicant(applicantUserId: Long): List<JobApplicationWithDetails>

    @Transaction
    @Query("SELECT * FROM job_applications ORDER BY updated_at_epoch_millis DESC, applicationId DESC")
    fun observeAllApplications(): Flow<List<JobApplicationWithDetails>>

    @Transaction
    @Query("SELECT * FROM job_applications WHERE vacancy_id = :vacancyId ORDER BY updated_at_epoch_millis DESC, applicationId DESC")
    fun observeApplicationsForVacancy(vacancyId: Long): Flow<List<JobApplicationWithDetails>>

    @Transaction
    @Query("SELECT * FROM job_applications WHERE applicationId = :applicationId LIMIT 1")
    fun observeApplicationWithDetailsById(applicationId: Long): Flow<JobApplicationWithDetails?>

    @Transaction
    @Query("SELECT * FROM job_applications WHERE applicationId = :applicationId LIMIT 1")
    suspend fun getApplicationWithDetailsById(applicationId: Long): JobApplicationWithDetails?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQualifications(items: List<ApplicantQualificationEntity>)

    @Query("DELETE FROM applicant_qualifications WHERE application_id = :applicationId")
    suspend fun deleteQualificationsForApplication(applicationId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEmploymentHistory(items: List<ApplicantEmploymentHistoryEntity>)

    @Query("DELETE FROM applicant_employment_history WHERE application_id = :applicationId")
    suspend fun deleteEmploymentHistoryForApplication(applicationId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSkills(items: List<ApplicantSkillEntity>)

    @Query("DELETE FROM applicant_skills WHERE application_id = :applicationId")
    suspend fun deleteSkillsForApplication(applicationId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDocument(document: RecruitmentDocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDocuments(documents: List<RecruitmentDocumentEntity>)

    @Query("SELECT * FROM recruitment_documents WHERE documentId = :documentId LIMIT 1")
    suspend fun getDocumentById(documentId: Long): RecruitmentDocumentEntity?

    @Query("DELETE FROM recruitment_documents WHERE documentId = :documentId")
    suspend fun deleteDocumentById(documentId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertShortlisting(shortlisting: ShortlistingEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistory(history: RecruitmentStatusHistoryEntity): Long
}
