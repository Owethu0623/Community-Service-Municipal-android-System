package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.municipal.msmp.data.local.entity.CompletionVerificationEntity

@Dao
interface CompletionVerificationDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertVerificationSubmission(submission: CompletionVerificationEntity): Long

    @Query("SELECT * FROM completion_verifications WHERE maintenance_request_id = :maintenanceRequestId ORDER BY submission_round DESC, verificationId DESC")
    suspend fun getVerificationsForRequest(maintenanceRequestId: Long): List<CompletionVerificationEntity>

    @Query("SELECT * FROM completion_verifications WHERE verificationId = :verificationId LIMIT 1")
    suspend fun getVerificationById(verificationId: Long): CompletionVerificationEntity?

    @Query(
        """
        UPDATE completion_verifications
        SET verification_status = :verificationStatus,
            verified_by_user_id = :verifiedByUserId,
            verification_comments = :verificationComments,
            verified_at_epoch_millis = :verifiedAtEpochMillis
        WHERE verificationId = :verificationId
        """
    )
    suspend fun recordVerificationDecision(
        verificationId: Long,
        verificationStatus: String,
        verifiedByUserId: Long,
        verificationComments: String?,
        verifiedAtEpochMillis: Long
    ): Int
}
