package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.CandidateEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.CandidateLicenceEntity
import com.municipal.msmp.data.local.entity.CandidateProfileEntity
import com.municipal.msmp.data.local.entity.CandidateQualificationEntity
import com.municipal.msmp.data.local.entity.CandidateSkillEntity
import com.municipal.msmp.data.local.relation.CandidateProfileWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface CandidateProfileDao {

    @Transaction
    @Query("SELECT * FROM candidate_profiles WHERE user_id = :userId LIMIT 1")
    fun observeProfileWithDetails(userId: Long): Flow<CandidateProfileWithDetails?>

    @Transaction
    @Query("SELECT * FROM candidate_profiles WHERE user_id = :userId LIMIT 1")
    suspend fun getProfileWithDetailsByUserId(userId: Long): CandidateProfileWithDetails?

    @Query("SELECT * FROM candidate_profiles WHERE user_id = :userId LIMIT 1")
    suspend fun getProfileByUserId(userId: Long): CandidateProfileEntity?

    @Query("SELECT * FROM candidate_profiles WHERE LOWER(national_id_number) = LOWER(:nationalId) LIMIT 1")
    suspend fun getProfileByNationalId(nationalId: String): CandidateProfileEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProfile(profile: CandidateProfileEntity): Long

    @Update
    suspend fun updateProfile(profile: CandidateProfileEntity): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQualifications(items: List<CandidateQualificationEntity>)

    @Query("DELETE FROM candidate_qualifications WHERE candidate_profile_id = :candidateProfileId")
    suspend fun deleteQualifications(candidateProfileId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertEmploymentHistory(items: List<CandidateEmploymentHistoryEntity>)

    @Query("DELETE FROM candidate_employment_history WHERE candidate_profile_id = :candidateProfileId")
    suspend fun deleteEmploymentHistory(candidateProfileId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSkills(items: List<CandidateSkillEntity>)

    @Query("DELETE FROM candidate_skills WHERE candidate_profile_id = :candidateProfileId")
    suspend fun deleteSkills(candidateProfileId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLicences(items: List<CandidateLicenceEntity>)

    @Query("DELETE FROM candidate_licences WHERE candidate_profile_id = :candidateProfileId")
    suspend fun deleteLicences(candidateProfileId: Long)
}
