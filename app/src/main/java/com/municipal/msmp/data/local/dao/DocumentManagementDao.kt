package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.DocumentAccessEntity
import com.municipal.msmp.data.local.entity.DocumentCategoryEntity
import com.municipal.msmp.data.local.entity.DocumentEntity
import com.municipal.msmp.data.local.entity.DocumentVersionEntity
import com.municipal.msmp.data.local.relation.DocumentWithDetails
import com.municipal.msmp.data.local.relation.LinkedModuleAttachmentTuple
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentManagementDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<DocumentCategoryEntity>)

    @Query("SELECT * FROM document_categories WHERE is_active = 1 ORDER BY display_order ASC, display_name ASC")
    fun observeActiveCategories(): Flow<List<DocumentCategoryEntity>>

    @Query("SELECT * FROM document_categories WHERE is_active = 1 ORDER BY display_order ASC, display_name ASC")
    suspend fun getActiveCategories(): List<DocumentCategoryEntity>

    @Query("SELECT * FROM document_categories WHERE category_code = :categoryCode LIMIT 1")
    suspend fun getCategoryByCode(categoryCode: String): DocumentCategoryEntity?

    @Query("SELECT * FROM document_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Long): DocumentCategoryEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDocument(document: DocumentEntity): Long

    @Update
    suspend fun updateDocument(document: DocumentEntity)

    @Query("SELECT * FROM documents WHERE documentId = :documentId LIMIT 1")
    suspend fun getDocumentById(documentId: Long): DocumentEntity?

    @Query("SELECT MAX(documentId) FROM documents")
    suspend fun getMaxDocumentId(): Long?

    @Transaction
    @Query("SELECT * FROM documents ORDER BY updated_at_epoch_millis DESC, documentId DESC")
    fun observeAllDocumentsWithDetails(): Flow<List<DocumentWithDetails>>

    @Transaction
    @Query("SELECT * FROM documents WHERE documentId = :documentId LIMIT 1")
    fun observeDocumentWithDetailsById(documentId: Long): Flow<DocumentWithDetails?>

    @Transaction
    @Query("SELECT * FROM documents WHERE documentId = :documentId LIMIT 1")
    suspend fun getDocumentWithDetailsById(documentId: Long): DocumentWithDetails?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertVersion(version: DocumentVersionEntity): Long

    @Query("SELECT * FROM document_versions WHERE document_id = :documentId ORDER BY version_number DESC")
    suspend fun getVersionsForDocument(documentId: Long): List<DocumentVersionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAccessGrant(access: DocumentAccessEntity): Long

    @Query("SELECT * FROM document_access_controls WHERE accessId = :accessId LIMIT 1")
    suspend fun getAccessGrantById(accessId: Long): DocumentAccessEntity?

    @Query(
        "UPDATE document_access_controls SET is_active = 0, revoked_at_epoch_millis = :revokedAtEpochMillis " +
            "WHERE accessId = :accessId"
    )
    suspend fun revokeAccessGrant(accessId: Long, revokedAtEpochMillis: Long)

    @Query(
        "SELECT * FROM document_access_controls WHERE document_id = :documentId AND is_active = 1 " +
            "ORDER BY granted_at_epoch_millis DESC"
    )
    suspend fun getActiveAccessGrants(documentId: Long): List<DocumentAccessEntity>

    @Query(
        """
        SELECT 'MAINTENANCE' AS source_module,
               a.attachmentId AS source_record_id,
               r.request_reference AS source_reference,
               r.citizen_user_id AS owner_user_id,
               'MAINTENANCE' AS category_code,
               ('Maintenance ' || a.attachment_stage || ': ' || r.title) AS document_label,
               a.file_name AS file_name,
               a.relative_storage_path AS relative_storage_path,
               a.mime_type AS mime_type,
               a.file_size_bytes AS file_size_bytes,
               a.uploaded_by_user_id AS uploaded_by_user_id,
               a.uploaded_at_epoch_millis AS uploaded_at_epoch_millis
        FROM maintenance_request_attachments a
        INNER JOIN maintenance_requests r ON r.requestId = a.maintenance_request_id
        ORDER BY a.uploaded_at_epoch_millis DESC
        """
    )
    suspend fun getLinkedMaintenanceAttachments(): List<LinkedModuleAttachmentTuple>

    @Query(
        """
        SELECT 'BOOKINGS' AS source_module,
               d.documentId AS source_record_id,
               b.booking_reference AS source_reference,
               b.citizen_user_id AS owner_user_id,
               'BOOKINGS' AS category_code,
               ('Booking ' || d.document_type || ': ' || b.facility_name_snapshot) AS document_label,
               d.file_name AS file_name,
               d.relative_storage_path AS relative_storage_path,
               d.mime_type AS mime_type,
               d.file_size_bytes AS file_size_bytes,
               d.uploaded_by_user_id AS uploaded_by_user_id,
               d.uploaded_at_epoch_millis AS uploaded_at_epoch_millis
        FROM booking_documents d
        INNER JOIN facility_bookings b ON b.bookingId = d.booking_id
        ORDER BY d.uploaded_at_epoch_millis DESC
        """
    )
    suspend fun getLinkedBookingAttachments(): List<LinkedModuleAttachmentTuple>

    @Query(
        """
        SELECT 'RECRUITMENT' AS source_module,
               d.documentId AS source_record_id,
               j.application_reference AS source_reference,
               j.applicant_user_id AS owner_user_id,
               'RECRUITMENT' AS category_code,
               ('Recruitment ' || d.document_type || ': ' || j.vacancy_title_snapshot) AS document_label,
               d.file_name AS file_name,
               d.relative_storage_path AS relative_storage_path,
               d.mime_type AS mime_type,
               d.file_size_bytes AS file_size_bytes,
               d.uploaded_by_user_id AS uploaded_by_user_id,
               d.uploaded_at_epoch_millis AS uploaded_at_epoch_millis
        FROM recruitment_documents d
        INNER JOIN job_applications j ON j.applicationId = d.application_id
        ORDER BY d.uploaded_at_epoch_millis DESC
        """
    )
    suspend fun getLinkedRecruitmentAttachments(): List<LinkedModuleAttachmentTuple>

    @Query(
        """
        SELECT 'PAYMENT_EVIDENCE' AS source_module,
               pp.proofId AS source_record_id,
               p.payment_reference AS source_reference,
               i.citizen_user_id AS owner_user_id,
               'PAYMENT_EVIDENCE' AS category_code,
               ('Payment Proof (' || i.invoice_number || ')') AS document_label,
               pp.file_name AS file_name,
               pp.relative_storage_path AS relative_storage_path,
               pp.mime_type AS mime_type,
               pp.file_size_bytes AS file_size_bytes,
               pp.uploaded_by_user_id AS uploaded_by_user_id,
               pp.uploaded_at_epoch_millis AS uploaded_at_epoch_millis
        FROM payment_proofs pp
        INNER JOIN payments p ON p.paymentId = pp.payment_id
        INNER JOIN invoices i ON i.invoiceId = p.invoice_id
        ORDER BY pp.uploaded_at_epoch_millis DESC
        """
    )
    suspend fun getLinkedPaymentProofAttachments(): List<LinkedModuleAttachmentTuple>
}
