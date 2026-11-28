package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DocumentActionResult
import com.municipal.msmp.domain.model.DocumentCategorySummary
import com.municipal.msmp.domain.model.GrantDocumentAccessInput
import com.municipal.msmp.domain.model.LinkedModuleAttachmentItem
import com.municipal.msmp.domain.model.ManagedDocumentDetail
import com.municipal.msmp.domain.model.UploadDocumentInput
import com.municipal.msmp.domain.model.UploadDocumentVersionInput
import kotlinx.coroutines.flow.Flow

/**
 * Secure Document Centre contract enforcing ownership, category confidentiality,
 * file metadata validation, and role-based access control in business logic (Batch 10).
 */
interface DocumentRepository {

    fun observeCategories(): Flow<List<DocumentCategorySummary>>

    fun observeAccessibleDocuments(actingUser: AuthenticatedUser): Flow<List<ManagedDocumentDetail>>

    fun observeAccessibleDocumentDetail(
        documentId: Long,
        actingUser: AuthenticatedUser
    ): Flow<ManagedDocumentDetail?>

    suspend fun getAccessibleDocumentDetail(
        documentId: Long,
        actingUser: AuthenticatedUser
    ): ManagedDocumentDetail?

    suspend fun getAccessibleLinkedModuleAttachments(
        actingUser: AuthenticatedUser
    ): List<LinkedModuleAttachmentItem>

    suspend fun uploadNewDocument(
        actingUser: AuthenticatedUser,
        input: UploadDocumentInput
    ): DocumentActionResult

    suspend fun uploadDocumentVersion(
        actingUser: AuthenticatedUser,
        input: UploadDocumentVersionInput
    ): DocumentActionResult

    suspend fun grantAccess(
        actingUser: AuthenticatedUser,
        input: GrantDocumentAccessInput
    ): DocumentActionResult

    suspend fun revokeAccess(
        actingUser: AuthenticatedUser,
        documentId: Long,
        accessId: Long
    ): DocumentActionResult

    suspend fun archiveDocument(
        actingUser: AuthenticatedUser,
        documentId: Long
    ): DocumentActionResult
}
