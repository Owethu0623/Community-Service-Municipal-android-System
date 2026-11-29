package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.DocumentAccessEntity
import com.municipal.msmp.data.local.entity.DocumentCategoryEntity
import com.municipal.msmp.data.local.entity.DocumentEntity
import com.municipal.msmp.data.local.entity.DocumentVersionEntity
import com.municipal.msmp.data.local.relation.DocumentWithDetails
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.DocumentAccessGrantSummary
import com.municipal.msmp.domain.model.DocumentAccessLevel
import com.municipal.msmp.domain.model.DocumentAccessPolicy
import com.municipal.msmp.domain.model.DocumentActionResult
import com.municipal.msmp.domain.model.DocumentCategoryCode
import com.municipal.msmp.domain.model.DocumentCategorySummary
import com.municipal.msmp.domain.model.DocumentConfidentialityLevel
import com.municipal.msmp.domain.model.DocumentVersionSummary
import com.municipal.msmp.domain.model.GrantDocumentAccessInput
import com.municipal.msmp.domain.model.LinkedModuleAttachmentItem
import com.municipal.msmp.domain.model.ManagedDocumentDetail
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.UploadDocumentInput
import com.municipal.msmp.domain.model.UploadDocumentVersionInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.DocumentRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [DocumentRepository].
 *
 * Enforces ownership, confidentiality levels, MIME/size metadata validation, app-managed
 * storage path confinement, and role-based access control directly in business logic.
 */
class DocumentRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : DocumentRepository {

    private val documentDao = database.documentManagementDao()

    override fun observeCategories(): Flow<List<DocumentCategorySummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            documentDao.observeActiveCategories().map { list ->
                list.map { it.toDomain() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAccessibleDocuments(
        actingUser: AuthenticatedUser
    ): Flow<List<ManagedDocumentDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            documentDao.observeAllDocumentsWithDetails().map { allDocs ->
                val userNames = loadOwnerNames(allDocs.map { it.document.ownerUserId }.distinct())
                allDocs
                    .filterNot { it.document.isArchived }
                    .mapNotNull { doc ->
                        toAuthorizedDetailOrNull(
                            relation = doc,
                            actingUser = actingUser,
                            ownerName = userNames[doc.document.ownerUserId] ?: "User #${doc.document.ownerUserId}"
                        )
                    }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAccessibleDocumentDetail(
        documentId: Long,
        actingUser: AuthenticatedUser
    ): Flow<ManagedDocumentDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            documentDao.observeDocumentWithDetailsById(documentId).map { relation ->
                if (relation == null) {
                    null
                } else {
                    val ownerName = database.userDao().getUserById(relation.document.ownerUserId)?.fullName
                        ?: "User #${relation.document.ownerUserId}"
                    toAuthorizedDetailOrNull(relation, actingUser, ownerName)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun getAccessibleDocumentDetail(
        documentId: Long,
        actingUser: AuthenticatedUser
    ): ManagedDocumentDetail? = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val relation = documentDao.getDocumentWithDetailsById(documentId) ?: return@withContext null
        val ownerName = database.userDao().getUserById(relation.document.ownerUserId)?.fullName
            ?: "User #${relation.document.ownerUserId}"
        val detail = toAuthorizedDetailOrNull(relation, actingUser, ownerName)
        if (detail == null) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                description = "Blocked unauthorized read access to document ${relation.document.documentReference} by ${actingUser.email}."
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_ACCESS_DENIED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                summary = "Denied document read for ${relation.document.documentReference}.",
                details = "Confidentiality=${relation.document.confidentialityLevel}; ActorRole=${actingUser.primaryRoleCode}."
            )
        }
        detail
    }

    override suspend fun getAccessibleLinkedModuleAttachments(
        actingUser: AuthenticatedUser
    ): List<LinkedModuleAttachmentItem> = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val combined = buildList {
            addAll(documentDao.getLinkedMaintenanceAttachments())
            addAll(documentDao.getLinkedBookingAttachments())
            addAll(documentDao.getLinkedRecruitmentAttachments())
            addAll(documentDao.getLinkedPaymentProofAttachments())
        }

        combined
            .map { tuple ->
                LinkedModuleAttachmentItem(
                    sourceModule = tuple.sourceModule,
                    sourceRecordId = tuple.sourceRecordId,
                    sourceReference = tuple.sourceReference,
                    ownerUserId = tuple.ownerUserId,
                    category = DocumentCategoryCode.fromCode(tuple.categoryCode),
                    documentLabel = tuple.documentLabel,
                    fileName = tuple.fileName,
                    relativeStoragePath = tuple.relativeStoragePath,
                    mimeType = tuple.mimeType,
                    fileSizeBytes = tuple.fileSizeBytes,
                    uploadedByUserId = tuple.uploadedByUserId,
                    uploadedAtEpochMillis = tuple.uploadedAtEpochMillis
                )
            }
            .filter { item ->
                DocumentAccessPolicy.canViewLinkedModuleAttachment(
                    actingUser = actingUser,
                    ownerUserId = item.ownerUserId,
                    category = item.category
                )
            }
            .sortedByDescending { it.uploadedAtEpochMillis }
    }

    override suspend fun uploadNewDocument(
        actingUser: AuthenticatedUser,
        input: UploadDocumentInput
    ): DocumentActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val trimmedTitle = input.title.trim()
        val trimmedDescription = input.description.trim()
        val trimmedFileName = input.fileName.trim()

        if (trimmedTitle.isBlank()) {
            return@withContext DocumentActionResult.ValidationError("Document title is required.")
        }
        if (trimmedDescription.isBlank()) {
            return@withContext DocumentActionResult.ValidationError("Document description is required.")
        }
        if (trimmedFileName.isBlank()) {
            return@withContext DocumentActionResult.ValidationError("Please attach a file before saving.")
        }
        if (!AttachmentStorageManager.isValidManagedDocumentMetadata(input.mimeType, input.fileSizeBytes)) {
            return@withContext DocumentActionResult.ValidationError(
                "Invalid file type or size. Allowed: PDF, JPG, PNG, WEBP, TXT up to 10 MB."
            )
        }
        val storedFile = attachmentStorageManager.resolveManagedFile(input.relativeStoragePath)
        if (storedFile == null || !storedFile.exists() || storedFile.length() <= 0L) {
            return@withContext DocumentActionResult.ValidationError(
                "Attached file could not be verified inside app-managed internal storage."
            )
        }

        val categoryEntity = documentDao.getCategoryByCode(input.categoryCode.code)
            ?: return@withContext DocumentActionResult.NotFound("Selected document category was not found.")
        val categorySummary = categoryEntity.toDomain()

        val permissionError = DocumentAccessPolicy.validateUploadPermission(
            actingUser = actingUser,
            category = categorySummary,
            requestedConfidentiality = input.confidentiality
        )
        if (permissionError != null) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = "DOC-UPLOAD-${input.categoryCode.code}",
                description = permissionError
            )
            return@withContext DocumentActionResult.AccessDenied(permissionError)
        }

        val now = System.currentTimeMillis()
        val year = LocalDate.now().year
        val createdDocumentId = database.withTransaction {
            val nextSeq = (documentDao.getMaxDocumentId() ?: 0L) + 1L
            val reference = String.format(Locale.US, "DOC-%04d-%05d", year, nextSeq)
            val docId = documentDao.insertDocument(
                DocumentEntity(
                    documentReference = reference,
                    ownerUserId = actingUser.userId,
                    categoryId = categoryEntity.categoryId,
                    title = trimmedTitle,
                    description = trimmedDescription,
                    confidentialityLevel = input.confidentiality.code,
                    linkedEntityType = input.linkedEntityType,
                    linkedEntityId = input.linkedEntityId,
                    currentVersionNumber = 1,
                    isArchived = false,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            documentDao.insertVersion(
                DocumentVersionEntity(
                    documentId = docId,
                    versionNumber = 1,
                    fileName = trimmedFileName,
                    relativeStoragePath = input.relativeStoragePath,
                    mimeType = input.mimeType.lowercase(Locale.US),
                    fileSizeBytes = input.fileSizeBytes,
                    uploadedByUserId = actingUser.userId,
                    changeNotes = input.changeNotes?.trim()?.takeIf { it.isNotBlank() } ?: "Initial document upload",
                    uploadedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_UPLOADED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = reference,
                summary = "Uploaded managed document '$trimmedTitle' ($reference).",
                details = "Category=${input.categoryCode.code}; Confidentiality=${input.confidentiality.code}; Size=${input.fileSizeBytes}B",
                timestampEpochMillis = now
            )
            docId
        }

        DocumentActionResult.Success(
            message = "Document saved securely to app-managed storage.",
            documentId = createdDocumentId
        )
    }

    override suspend fun uploadDocumentVersion(
        actingUser: AuthenticatedUser,
        input: UploadDocumentVersionInput
    ): DocumentActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val relation = documentDao.getDocumentWithDetailsById(input.documentId)
            ?: return@withContext DocumentActionResult.NotFound("Document record was not found.")

        val activeGrants = relation.accessGrants.filter { it.isActive }.map { it.toDomain() }
        if (!DocumentAccessPolicy.canUploadNewVersion(actingUser, relation.document.ownerUserId, activeGrants)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                description = "Blocked unauthorized version upload on ${relation.document.documentReference} by ${actingUser.email}."
            )
            return@withContext DocumentActionResult.AccessDenied(
                "You do not have permission to upload a new version for this document."
            )
        }
        if (relation.document.isArchived) {
            return@withContext DocumentActionResult.ValidationError("Cannot upload a new version to an archived document.")
        }
        if (!AttachmentStorageManager.isValidManagedDocumentMetadata(input.mimeType, input.fileSizeBytes)) {
            return@withContext DocumentActionResult.ValidationError(
                "Invalid file type or size. Allowed: PDF, JPG, PNG, WEBP, TXT up to 10 MB."
            )
        }
        val storedFile = attachmentStorageManager.resolveManagedFile(input.relativeStoragePath)
        if (storedFile == null || !storedFile.exists() || storedFile.length() <= 0L) {
            return@withContext DocumentActionResult.ValidationError(
                "Uploaded version could not be verified inside app-managed internal storage."
            )
        }

        val now = System.currentTimeMillis()
        val nextVersion = relation.document.currentVersionNumber + 1
        database.withTransaction {
            documentDao.insertVersion(
                DocumentVersionEntity(
                    documentId = relation.document.documentId,
                    versionNumber = nextVersion,
                    fileName = input.fileName.trim(),
                    relativeStoragePath = input.relativeStoragePath,
                    mimeType = input.mimeType.lowercase(Locale.US),
                    fileSizeBytes = input.fileSizeBytes,
                    uploadedByUserId = actingUser.userId,
                    changeNotes = input.changeNotes?.trim()?.takeIf { it.isNotBlank() }
                        ?: "Updated to version $nextVersion",
                    uploadedAtEpochMillis = now
                )
            )
            documentDao.updateDocument(
                relation.document.copy(
                    currentVersionNumber = nextVersion,
                    updatedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_UPLOADED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                summary = "Uploaded version $nextVersion for ${relation.document.documentReference}.",
                details = "File=${input.fileName.trim()}; Size=${input.fileSizeBytes}B",
                timestampEpochMillis = now
            )
        }

        DocumentActionResult.Success(
            message = "Version $nextVersion uploaded successfully.",
            documentId = relation.document.documentId
        )
    }

    override suspend fun grantAccess(
        actingUser: AuthenticatedUser,
        input: GrantDocumentAccessInput
    ): DocumentActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val relation = documentDao.getDocumentWithDetailsById(input.documentId)
            ?: return@withContext DocumentActionResult.NotFound("Document record was not found.")

        val activeGrants = relation.accessGrants.filter { it.isActive }.map { it.toDomain() }
        if (!DocumentAccessPolicy.canManageAccess(actingUser, relation.document.ownerUserId, activeGrants)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                description = "Blocked unauthorized access grant attempt on ${relation.document.documentReference} by ${actingUser.email}."
            )
            return@withContext DocumentActionResult.AccessDenied(
                "Only the document owner or an authorized access manager can grant document access."
            )
        }

        var resolvedUserId: Long? = input.granteeUserIdOrNull
        val emailInput = input.granteeUserEmailOrNull?.trim()?.takeIf { it.isNotBlank() }
        if (resolvedUserId == null && emailInput != null) {
            val foundUser = database.userDao().getUserByEmail(emailInput.lowercase(Locale.US))
                ?: return@withContext DocumentActionResult.NotFound("No registered user found with email \"$emailInput\".")
            resolvedUserId = foundUser.userId
        }
        if (resolvedUserId != null && database.userDao().getUserById(resolvedUserId) == null) {
            return@withContext DocumentActionResult.NotFound("Target grantee user was not found.")
        }
        if (resolvedUserId == null && input.granteeRole == null) {
            return@withContext DocumentActionResult.ValidationError(
                "Specify either a recipient user email/ID or a municipal role to grant access."
            )
        }

        val duplicate = activeGrants.any { grant ->
            grant.granteeUserId == resolvedUserId &&
                grant.granteeRole == input.granteeRole &&
                grant.accessLevel == input.accessLevel
        }
        if (duplicate) {
            return@withContext DocumentActionResult.ValidationError("An identical active access grant already exists.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            documentDao.insertAccessGrant(
                DocumentAccessEntity(
                    documentId = relation.document.documentId,
                    granteeUserId = resolvedUserId,
                    granteeRoleCode = input.granteeRole?.roleCode,
                    accessLevel = input.accessLevel.code,
                    grantedByUserId = actingUser.userId,
                    notes = input.notes?.trim()?.takeIf { it.isNotBlank() },
                    isActive = true,
                    grantedAtEpochMillis = now,
                    revokedAtEpochMillis = null
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_ACCESS_CHANGED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                summary = "Granted ${input.accessLevel.code} access on ${relation.document.documentReference}.",
                details = "GranteeUserId=$resolvedUserId; GranteeRole=${input.granteeRole?.roleCode}",
                targetUserId = resolvedUserId,
                timestampEpochMillis = now
            )
        }

        DocumentActionResult.Success(
            message = "Access permission granted.",
            documentId = relation.document.documentId
        )
    }

    override suspend fun revokeAccess(
        actingUser: AuthenticatedUser,
        documentId: Long,
        accessId: Long
    ): DocumentActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val relation = documentDao.getDocumentWithDetailsById(documentId)
            ?: return@withContext DocumentActionResult.NotFound("Document record was not found.")

        val activeGrants = relation.accessGrants.filter { it.isActive }.map { it.toDomain() }
        if (!DocumentAccessPolicy.canManageAccess(actingUser, relation.document.ownerUserId, activeGrants)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                description = "Blocked unauthorized access revocation on ${relation.document.documentReference} by ${actingUser.email}."
            )
            return@withContext DocumentActionResult.AccessDenied(
                "Only the document owner or an authorized access manager can revoke access."
            )
        }

        val targetGrant = documentDao.getAccessGrantById(accessId)
            ?: return@withContext DocumentActionResult.NotFound("Access grant record was not found.")
        if (targetGrant.documentId != documentId) {
            return@withContext DocumentActionResult.ValidationError("Access grant does not belong to this document.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            documentDao.revokeAccessGrant(accessId, now)
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_ACCESS_CHANGED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                summary = "Revoked access grant #$accessId on ${relation.document.documentReference}.",
                details = "Previous granteeUserId=${targetGrant.granteeUserId}; role=${targetGrant.granteeRoleCode}",
                targetUserId = targetGrant.granteeUserId,
                timestampEpochMillis = now
            )
        }
        DocumentActionResult.Success("Access permission revoked.", documentId = documentId)
    }

    override suspend fun archiveDocument(
        actingUser: AuthenticatedUser,
        documentId: Long
    ): DocumentActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val relation = documentDao.getDocumentWithDetailsById(documentId)
            ?: return@withContext DocumentActionResult.NotFound("Document record was not found.")

        val activeGrants = relation.accessGrants.filter { it.isActive }.map { it.toDomain() }
        if (!DocumentAccessPolicy.canManageAccess(actingUser, relation.document.ownerUserId, activeGrants)) {
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.DOCUMENT_ACCESS_DENIED,
                severity = SecuritySeverity.MEDIUM,
                actorUserId = actingUser.userId,
                actorIdentifier = actingUser.email,
                actorRoleCode = actingUser.primaryRoleCode,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                description = "Blocked unauthorized archive attempt on ${relation.document.documentReference} by ${actingUser.email}."
            )
            return@withContext DocumentActionResult.AccessDenied(
                "Only the document owner or an authorized access manager can archive this document."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            documentDao.updateDocument(
                relation.document.copy(
                    isArchived = true,
                    updatedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actingUser,
                actionType = AuditActionType.DOCUMENT_ACCESS_CHANGED,
                moduleCode = MODULE_DOCUMENTS,
                recordReference = relation.document.documentReference,
                summary = "Archived document ${relation.document.documentReference}.",
                details = "Document marked archived by ${actingUser.email}.",
                timestampEpochMillis = now
            )
        }
        DocumentActionResult.Success("Document archived.", documentId = documentId)
    }

    private companion object {
        const val MODULE_DOCUMENTS = "MOD_06_NOTIFICATIONS_DOCS"
    }

    private suspend fun loadOwnerNames(ownerIds: List<Long>): Map<Long, String> {
        val result = mutableMapOf<Long, String>()
        ownerIds.forEach { ownerId ->
            database.userDao().getUserById(ownerId)?.let { user ->
                result[ownerId] = user.fullName
            }
        }
        return result
    }

    private fun toAuthorizedDetailOrNull(
        relation: DocumentWithDetails,
        actingUser: AuthenticatedUser,
        ownerName: String
    ): ManagedDocumentDetail? {
        val categoryCode = DocumentCategoryCode.fromCode(relation.category.categoryCode)
        val confidentiality = DocumentConfidentialityLevel.fromCode(relation.document.confidentialityLevel)
        val categoryAllowedRoles = DocumentAccessPolicy.parseRoleCsv(relation.category.allowedRolesCsv)
        val activeGrants = relation.accessGrants.filter { it.isActive }.map { it.toDomain() }

        if (!DocumentAccessPolicy.canViewDocument(
                actingUser = actingUser,
                ownerUserId = relation.document.ownerUserId,
                confidentiality = confidentiality,
                categoryAllowedRoles = categoryAllowedRoles,
                activeGrants = activeGrants
            )
        ) {
            return null
        }

        val versions = relation.versions
            .sortedByDescending { it.versionNumber }
            .map {
                DocumentVersionSummary(
                    versionId = it.versionId,
                    versionNumber = it.versionNumber,
                    fileName = it.fileName,
                    relativeStoragePath = it.relativeStoragePath,
                    mimeType = it.mimeType,
                    fileSizeBytes = it.fileSizeBytes,
                    uploadedByUserId = it.uploadedByUserId,
                    changeNotes = it.changeNotes,
                    uploadedAtEpochMillis = it.uploadedAtEpochMillis
                )
            }

        return ManagedDocumentDetail(
            documentId = relation.document.documentId,
            documentReference = relation.document.documentReference,
            ownerUserId = relation.document.ownerUserId,
            ownerDisplayName = ownerName,
            category = categoryCode,
            categoryDisplayName = relation.category.displayName,
            title = relation.document.title,
            description = relation.document.description,
            confidentiality = confidentiality,
            linkedEntityType = relation.document.linkedEntityType,
            linkedEntityId = relation.document.linkedEntityId,
            currentVersionNumber = relation.document.currentVersionNumber,
            latestVersion = versions.firstOrNull(),
            versions = versions,
            activeAccessGrants = activeGrants.sortedByDescending { it.grantedAtEpochMillis },
            isArchived = relation.document.isArchived,
            isDemonstrationData = relation.document.isDemonstrationData,
            canCurrentUserUploadVersion = DocumentAccessPolicy.canUploadNewVersion(
                actingUser = actingUser,
                ownerUserId = relation.document.ownerUserId,
                activeGrants = activeGrants
            ),
            canCurrentUserManageAccess = DocumentAccessPolicy.canManageAccess(
                actingUser = actingUser,
                ownerUserId = relation.document.ownerUserId,
                activeGrants = activeGrants
            ),
            createdAtEpochMillis = relation.document.createdAtEpochMillis,
            updatedAtEpochMillis = relation.document.updatedAtEpochMillis
        )
    }

    private fun DocumentCategoryEntity.toDomain(): DocumentCategorySummary =
        DocumentCategorySummary(
            categoryId = categoryId,
            categoryCode = DocumentCategoryCode.fromCode(categoryCode),
            displayName = displayName,
            description = description,
            defaultConfidentiality = DocumentConfidentialityLevel.fromCode(defaultConfidentiality),
            allowedRoles = DocumentAccessPolicy.parseRoleCsv(allowedRolesCsv),
            citizenUploadAllowed = citizenUploadAllowed
        )

    private fun DocumentAccessEntity.toDomain(): DocumentAccessGrantSummary =
        DocumentAccessGrantSummary(
            accessId = accessId,
            documentId = documentId,
            granteeUserId = granteeUserId,
            granteeRole = granteeRoleCode?.let { UserRoleType.fromCode(it) },
            accessLevel = DocumentAccessLevel.fromCode(accessLevel),
            grantedByUserId = grantedByUserId,
            notes = notes,
            isActive = isActive,
            grantedAtEpochMillis = grantedAtEpochMillis
        )
}
