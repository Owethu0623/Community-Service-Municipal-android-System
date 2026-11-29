package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.AppealDecisionEntity
import com.municipal.msmp.data.local.entity.AppealEntity
import com.municipal.msmp.data.local.entity.AppealEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplaintAssignmentEntity
import com.municipal.msmp.data.local.entity.ComplaintAttachmentEntity
import com.municipal.msmp.data.local.entity.ComplaintCategoryEntity
import com.municipal.msmp.data.local.entity.ComplaintEntity
import com.municipal.msmp.data.local.entity.ComplaintInvestigationEntity
import com.municipal.msmp.data.local.entity.ComplaintResolutionEntity
import com.municipal.msmp.data.local.entity.ComplaintStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ConsultationResponseEntity
import com.municipal.msmp.data.local.entity.PublicAnnouncementEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.relation.AppealWithDetails
import com.municipal.msmp.data.local.relation.ComplaintWithDetails
import com.municipal.msmp.data.local.relation.ConsultationWithResponses
import kotlinx.coroutines.flow.Flow

@Dao
interface ComplaintsAppealsDao {

    // Complaint Categories
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<ComplaintCategoryEntity>)

    @Query("SELECT * FROM complaint_categories WHERE is_active = 1 ORDER BY display_order ASC, display_name ASC")
    fun observeActiveCategories(): Flow<List<ComplaintCategoryEntity>>

    @Query("SELECT * FROM complaint_categories WHERE is_active = 1 ORDER BY display_order ASC, display_name ASC")
    suspend fun getActiveCategories(): List<ComplaintCategoryEntity>

    @Query("SELECT * FROM complaint_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Long): ComplaintCategoryEntity?

    @Query("SELECT * FROM complaint_categories WHERE category_code = :categoryCode LIMIT 1")
    suspend fun getCategoryByCode(categoryCode: String): ComplaintCategoryEntity?

    // Complaints
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplaint(complaint: ComplaintEntity): Long

    @Update
    suspend fun updateComplaint(complaint: ComplaintEntity)

    @Query("SELECT MAX(complaintId) FROM complaints")
    suspend fun getMaxComplaintId(): Long?

    @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
    suspend fun getComplaintById(complaintId: Long): ComplaintEntity?

    @Query("SELECT * FROM complaints WHERE complaint_reference = :reference LIMIT 1")
    suspend fun getComplaintByReference(reference: String): ComplaintEntity?

    @Transaction
    @Query("SELECT * FROM complaints WHERE citizen_user_id = :citizenUserId ORDER BY updated_at_epoch_millis DESC, complaintId DESC")
    fun observeComplaintsForCitizen(citizenUserId: Long): Flow<List<ComplaintWithDetails>>

    @Transaction
    @Query("SELECT * FROM complaints WHERE citizen_user_id = :citizenUserId ORDER BY updated_at_epoch_millis DESC, complaintId DESC")
    suspend fun getComplaintsForCitizen(citizenUserId: Long): List<ComplaintWithDetails>

    @Transaction
    @Query("SELECT * FROM complaints ORDER BY updated_at_epoch_millis DESC, complaintId DESC")
    fun observeAllComplaints(): Flow<List<ComplaintWithDetails>>

    @Transaction
    @Query("SELECT * FROM complaints ORDER BY updated_at_epoch_millis DESC, complaintId DESC")
    suspend fun getAllComplaints(): List<ComplaintWithDetails>

    @Transaction
    @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
    fun observeComplaintWithDetailsById(complaintId: Long): Flow<ComplaintWithDetails?>

    @Transaction
    @Query("SELECT * FROM complaints WHERE complaintId = :complaintId LIMIT 1")
    suspend fun getComplaintWithDetailsById(complaintId: Long): ComplaintWithDetails?

    // Complaint Attachments, Assignments, Status History, Investigations, Resolutions
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplaintAttachment(attachment: ComplaintAttachmentEntity): Long

    @Query("UPDATE complaint_assignments SET is_current = 0 WHERE complaint_id = :complaintId AND is_current = 1")
    suspend fun clearCurrentAssignmentsForComplaint(complaintId: Long)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplaintAssignment(assignment: ComplaintAssignmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplaintStatusHistory(history: ComplaintStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertComplaintInvestigation(investigation: ComplaintInvestigationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertComplaintResolution(resolution: ComplaintResolutionEntity): Long

    // Appeals
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppeal(appeal: AppealEntity): Long

    @Update
    suspend fun updateAppeal(appeal: AppealEntity)

    @Query("SELECT MAX(appealId) FROM appeals")
    suspend fun getMaxAppealId(): Long?

    @Query("SELECT * FROM appeals WHERE appealId = :appealId LIMIT 1")
    suspend fun getAppealById(appealId: Long): AppealEntity?

    @Query("SELECT * FROM appeals WHERE appeal_reference = :reference LIMIT 1")
    suspend fun getAppealByReference(reference: String): AppealEntity?

    @Query(
        "SELECT * FROM appeals WHERE source_module = :sourceModule AND source_record_id = :sourceRecordId " +
            "AND current_status NOT IN ('UPHELD', 'DISMISSED', 'CLOSED') LIMIT 1"
    )
    suspend fun getActiveAppealForSource(sourceModule: String, sourceRecordId: Long): AppealEntity?

    @Transaction
    @Query("SELECT * FROM appeals WHERE appellant_user_id = :userId ORDER BY updated_at_epoch_millis DESC, appealId DESC")
    fun observeAppealsForUser(userId: Long): Flow<List<AppealWithDetails>>

    @Transaction
    @Query("SELECT * FROM appeals WHERE appellant_user_id = :userId ORDER BY updated_at_epoch_millis DESC, appealId DESC")
    suspend fun getAppealsForUser(userId: Long): List<AppealWithDetails>

    @Transaction
    @Query("SELECT * FROM appeals ORDER BY updated_at_epoch_millis DESC, appealId DESC")
    fun observeAllAppeals(): Flow<List<AppealWithDetails>>

    @Transaction
    @Query("SELECT * FROM appeals ORDER BY updated_at_epoch_millis DESC, appealId DESC")
    suspend fun getAllAppeals(): List<AppealWithDetails>

    @Transaction
    @Query("SELECT * FROM appeals WHERE appealId = :appealId LIMIT 1")
    fun observeAppealWithDetailsById(appealId: Long): Flow<AppealWithDetails?>

    @Transaction
    @Query("SELECT * FROM appeals WHERE appealId = :appealId LIMIT 1")
    suspend fun getAppealWithDetailsById(appealId: Long): AppealWithDetails?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppealEvidence(evidence: AppealEvidenceEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAppealDecision(decision: AppealDecisionEntity): Long

    // Public Announcements
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPublicAnnouncements(announcements: List<PublicAnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPublicAnnouncement(announcement: PublicAnnouncementEntity): Long

    @Query("SELECT * FROM public_announcements WHERE is_active = 1 ORDER BY created_at_epoch_millis DESC, announcementId DESC")
    fun observeActivePublicAnnouncements(): Flow<List<PublicAnnouncementEntity>>

    @Query("SELECT * FROM public_announcements WHERE is_active = 1 ORDER BY created_at_epoch_millis DESC, announcementId DESC")
    suspend fun getActivePublicAnnouncements(): List<PublicAnnouncementEntity>

    @Query("SELECT COUNT(*) FROM public_announcements")
    suspend fun countPublicAnnouncements(): Int

    // Public Consultations & Responses
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPublicConsultations(consultations: List<PublicConsultationEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPublicConsultation(consultation: PublicConsultationEntity): Long

    @Update
    suspend fun updatePublicConsultation(consultation: PublicConsultationEntity)

    @Query("SELECT MAX(consultationId) FROM public_consultations")
    suspend fun getMaxConsultationId(): Long?

    @Query("SELECT * FROM public_consultations WHERE consultationId = :consultationId LIMIT 1")
    suspend fun getConsultationById(consultationId: Long): PublicConsultationEntity?

    @Query("SELECT COUNT(*) FROM public_consultations")
    suspend fun countPublicConsultations(): Int

    @Transaction
    @Query("SELECT * FROM public_consultations ORDER BY opens_at_epoch_day DESC, consultationId DESC")
    fun observeAllConsultationsWithResponses(): Flow<List<ConsultationWithResponses>>

    @Transaction
    @Query("SELECT * FROM public_consultations WHERE consultationId = :consultationId LIMIT 1")
    fun observeConsultationWithResponsesById(consultationId: Long): Flow<ConsultationWithResponses?>

    @Transaction
    @Query("SELECT * FROM public_consultations WHERE consultationId = :consultationId LIMIT 1")
    suspend fun getConsultationWithResponsesById(consultationId: Long): ConsultationWithResponses?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertConsultationResponse(response: ConsultationResponseEntity): Long

    @Query("SELECT * FROM consultation_responses WHERE respondent_user_id = :userId ORDER BY submitted_at_epoch_millis DESC")
    fun observeConsultationResponsesForUser(userId: Long): Flow<List<ConsultationResponseEntity>>
}
