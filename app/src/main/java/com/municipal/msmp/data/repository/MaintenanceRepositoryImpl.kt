package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.MaintenanceCategoryEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestAttachmentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.RequestLocationEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity
import com.municipal.msmp.data.local.entity.UserAccountHistoryEntity
import com.municipal.msmp.data.local.relation.MaintenanceRequestWithDetails
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.EditMaintenanceRequestInput
import com.municipal.msmp.domain.model.MaintenanceActionResult
import com.municipal.msmp.domain.model.MaintenanceAttachment
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestComment
import com.municipal.msmp.domain.model.MaintenanceRequestDetail
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.RequestLocation
import com.municipal.msmp.domain.model.RequestStatusHistoryItem
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.repository.MaintenanceRepository
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [MaintenanceRepository].
 *
 * Enforces ownership checks ([citizenUserId]), input and attachment validations,
 * unique human-readable reference generation (`MSR-YYYY-NNNNN`), immutable
 * [RequestStatusHistoryEntity] auditing, and strict isolation of internal notes.
 */
class MaintenanceRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : MaintenanceRepository {

    override fun observeActiveCategories(): Flow<List<MaintenanceCategory>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.maintenanceCategoryDao()
                .observeActiveCategories()
                .map { entities -> entities.map { it.toDomain() } }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun getActiveCategories(): List<MaintenanceCategory> =
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
            database.maintenanceCategoryDao().getActiveCategories().map { it.toDomain() }
        }

    override suspend fun getCategoryById(categoryId: Long): MaintenanceCategory? =
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
            database.maintenanceCategoryDao().getCategoryById(categoryId)?.toDomain()
        }

    override fun observeCitizenRequests(citizenUserId: Long): Flow<List<MaintenanceRequestDetail>> =
        database.maintenanceRequestDao()
            .observeRequestsForCitizenWithDetails(citizenUserId)
            .map { rows -> rows.map { it.toCitizenSafeDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeCitizenRequestDetail(
        requestId: Long,
        citizenUserId: Long
    ): Flow<MaintenanceRequestDetail?> =
        database.maintenanceRequestDao()
            .observeCitizenRequestWithDetailsById(requestId = requestId, citizenUserId = citizenUserId)
            .map { row -> row?.toCitizenSafeDomain() }
            .flowOn(Dispatchers.IO)

    override suspend fun getCitizenRequestDetail(
        requestId: Long,
        citizenUserId: Long
    ): MaintenanceRequestDetail? = withContext(Dispatchers.IO) {
        database.maintenanceRequestDao()
            .getCitizenRequestWithDetailsById(requestId = requestId, citizenUserId = citizenUserId)
            ?.toCitizenSafeDomain()
    }

    override suspend fun submitMaintenanceRequest(
        input: SubmitMaintenanceRequestInput
    ): MaintenanceSubmissionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()

        val validationError = validateRequestFields(
            categoryId = input.categoryId,
            title = input.title,
            description = input.description,
            locationDescription = input.locationDescription,
            streetName = input.streetName,
            suburbOrArea = input.suburbOrArea,
            photos = input.photos
        )
        if (validationError != null) {
            return@withContext MaintenanceSubmissionResult.Failure(validationError)
        }

        val citizen = database.userDao().getUserById(input.citizenUserId)
            ?: return@withContext MaintenanceSubmissionResult.Failure(
                "Active citizen account could not be verified."
            )
        if (!citizen.isActive) {
            return@withContext MaintenanceSubmissionResult.Failure(
                "Only active citizen accounts can submit maintenance requests."
            )
        }

        val category = database.maintenanceCategoryDao().getCategoryById(input.categoryId)
        if (category == null || !category.isActive) {
            return@withContext MaintenanceSubmissionResult.Failure(
                "Selected maintenance category is unavailable."
            )
        }

        val now = System.currentTimeMillis()
        val year = Calendar.getInstance().apply { timeInMillis = now }.get(Calendar.YEAR)

        try {
            val (createdId, generatedReference) = database.withTransaction {
                val nextSequence = (database.maintenanceRequestDao().getMaxRequestId() ?: 0L) + 1L
                val candidateReference = formatRequestReference(year, nextSequence)

                val requestId = database.maintenanceRequestDao().insertRequest(
                    MaintenanceRequestEntity(
                        requestReference = candidateReference,
                        citizenUserId = input.citizenUserId,
                        categoryId = input.categoryId,
                        title = input.title.trim(),
                        description = input.description.trim(),
                        currentStatus = MaintenanceRequestStatus.SUBMITTED.code,
                        submittedAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )

                database.requestLocationDao().upsertLocation(
                    RequestLocationEntity(
                        maintenanceRequestId = requestId,
                        locationDescription = input.locationDescription.trim(),
                        streetName = input.streetName.trim(),
                        suburbOrArea = input.suburbOrArea.trim(),
                        municipalWard = input.municipalWard?.trim()?.takeIf { it.isNotEmpty() },
                        additionalInstructions = input.additionalInstructions?.trim()?.takeIf { it.isNotEmpty() },
                        latitude = input.latitude,
                        longitude = input.longitude,
                        locationSource = input.locationSource,
                        updatedAtEpochMillis = now
                    )
                )

                if (input.photos.isNotEmpty()) {
                    val attachmentEntities = input.photos.map { photo ->
                        MaintenanceRequestAttachmentEntity(
                            maintenanceRequestId = requestId,
                            uploadedByUserId = input.citizenUserId,
                            fileName = photo.fileName,
                            relativeStoragePath = photo.relativeStoragePath,
                            mimeType = photo.mimeType,
                            fileSizeBytes = photo.fileSizeBytes,
                            attachmentStage = STAGE_CITIZEN_SUBMISSION,
                            uploadedAtEpochMillis = now
                        )
                    }
                    database.maintenanceRequestAttachmentDao().insertAttachments(attachmentEntities)
                }

                database.requestStatusHistoryDao().insertStatusHistory(
                    RequestStatusHistoryEntity(
                        maintenanceRequestId = requestId,
                        previousStatus = null,
                        newStatus = MaintenanceRequestStatus.SUBMITTED.code,
                        changedByUserId = input.citizenUserId,
                        changeReason = "Maintenance request submitted by citizen (${category.name}).",
                        isCitizenVisible = true,
                        changedAtEpochMillis = now
                    )
                )

                database.userAccountHistoryDao().insertHistory(
                    UserAccountHistoryEntity(
                        userId = input.citizenUserId,
                        eventType = "MAINTENANCE_SUBMITTED",
                        summary = "Submitted maintenance request $candidateReference: ${input.title.trim()}",
                        createdAtEpochMillis = now
                    )
                )

                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = input.citizenUserId,
                    actionType = AuditActionType.RECORD_CREATED,
                    moduleCode = "MOD_02_MAINTENANCE",
                    recordReference = candidateReference,
                    summary = "Created maintenance request $candidateReference (${category.name}).",
                    details = "Title=${input.title.trim()}; Suburb=${input.suburbOrArea.trim()}",
                    targetUserId = input.citizenUserId,
                    timestampEpochMillis = now
                )

                requestId to candidateReference
            }

            MaintenanceSubmissionResult.Success(
                requestId = createdId,
                requestReference = generatedReference
            )
        } catch (exception: Exception) {
            MaintenanceSubmissionResult.Failure(
                exception.message ?: "Unable to submit maintenance request."
            )
        }
    }

    override suspend fun updateCitizenRequest(
        input: EditMaintenanceRequestInput
    ): MaintenanceActionResult = withContext(Dispatchers.IO) {
        val validationError = validateRequestFields(
            categoryId = input.categoryId,
            title = input.title,
            description = input.description,
            locationDescription = input.locationDescription,
            streetName = input.streetName,
            suburbOrArea = input.suburbOrArea,
            photos = input.photos
        )
        if (validationError != null) {
            return@withContext MaintenanceActionResult.Failure(validationError)
        }

        val existing = database.maintenanceRequestDao()
            .getCitizenRequestWithDetailsById(
                requestId = input.requestId,
                citizenUserId = input.citizenUserId
            )
            ?: return@withContext MaintenanceActionResult.Failure(
                "Maintenance request not found for the active citizen account."
            )

        val currentStatus = MaintenanceRequestStatus.fromCode(existing.request.currentStatus)
        if (!currentStatus.isCitizenEditable) {
            return@withContext MaintenanceActionResult.Failure(
                "Requests in ${currentStatus.citizenLabel} status can no longer be edited directly."
            )
        }

        val category = database.maintenanceCategoryDao().getCategoryById(input.categoryId)
        if (category == null || !category.isActive) {
            return@withContext MaintenanceActionResult.Failure("Selected category is unavailable.")
        }

        val now = System.currentTimeMillis()
        val removedFilesToDelete = mutableListOf<String>()

        database.withTransaction {
            database.maintenanceRequestDao().updateCitizenRequestFields(
                requestId = input.requestId,
                citizenUserId = input.citizenUserId,
                categoryId = input.categoryId,
                title = input.title.trim(),
                description = input.description.trim(),
                updatedAtEpochMillis = now
            )

            val updatedRows = database.requestLocationDao().updateLocationForRequest(
                maintenanceRequestId = input.requestId,
                locationDescription = input.locationDescription.trim(),
                streetName = input.streetName.trim(),
                suburbOrArea = input.suburbOrArea.trim(),
                municipalWard = input.municipalWard?.trim()?.takeIf { it.isNotEmpty() },
                additionalInstructions = input.additionalInstructions?.trim()?.takeIf { it.isNotEmpty() },
                latitude = input.latitude,
                longitude = input.longitude,
                locationSource = input.locationSource,
                updatedAtEpochMillis = now
            )
            if (updatedRows == 0) {
                database.requestLocationDao().upsertLocation(
                    RequestLocationEntity(
                        maintenanceRequestId = input.requestId,
                        locationDescription = input.locationDescription.trim(),
                        streetName = input.streetName.trim(),
                        suburbOrArea = input.suburbOrArea.trim(),
                        municipalWard = input.municipalWard?.trim()?.takeIf { it.isNotEmpty() },
                        additionalInstructions = input.additionalInstructions?.trim()?.takeIf { it.isNotEmpty() },
                        latitude = input.latitude,
                        longitude = input.longitude,
                        locationSource = input.locationSource,
                        updatedAtEpochMillis = now
                    )
                )
            }

            val retainedExistingIds = input.photos.mapNotNull { it.existingAttachmentId }.toSet()
            existing.attachments
                .filter { it.attachmentId !in retainedExistingIds }
                .forEach { removed ->
                    database.maintenanceRequestAttachmentDao()
                        .deleteAttachmentById(removed.attachmentId, input.requestId)
                    removedFilesToDelete += removed.relativeStoragePath
                }

            val newPhotos = input.photos.filter { it.existingAttachmentId == null }
            if (newPhotos.isNotEmpty()) {
                database.maintenanceRequestAttachmentDao().insertAttachments(
                    newPhotos.map { photo ->
                        MaintenanceRequestAttachmentEntity(
                            maintenanceRequestId = input.requestId,
                            uploadedByUserId = input.citizenUserId,
                            fileName = photo.fileName,
                            relativeStoragePath = photo.relativeStoragePath,
                            mimeType = photo.mimeType,
                            fileSizeBytes = photo.fileSizeBytes,
                            attachmentStage = STAGE_CITIZEN_SUBMISSION,
                            uploadedAtEpochMillis = now
                        )
                    }
                )
            }

            val nextStatus = if (currentStatus == MaintenanceRequestStatus.INFORMATION_REQUIRED) {
                MaintenanceRequestStatus.UNDER_REVIEW
            } else {
                currentStatus
            }
            if (nextStatus != currentStatus) {
                database.maintenanceRequestDao().updateRequestStatus(
                    requestId = input.requestId,
                    newStatus = nextStatus.code,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = null
                )
            }

            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = input.requestId,
                    previousStatus = currentStatus.code,
                    newStatus = nextStatus.code,
                    changedByUserId = input.citizenUserId,
                    changeReason = if (currentStatus == MaintenanceRequestStatus.INFORMATION_REQUIRED) {
                        "Citizen updated request details in response to information request."
                    } else {
                        "Citizen updated request details prior to assessment."
                    },
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = input.citizenUserId,
                actionType = AuditActionType.RECORD_UPDATED,
                moduleCode = "MOD_02_MAINTENANCE",
                recordReference = existing.request.requestReference,
                summary = "Updated maintenance request ${existing.request.requestReference}.",
                details = "Status=${nextStatus.code}; Title=${input.title.trim()}",
                targetUserId = input.citizenUserId,
                timestampEpochMillis = now
            )
        }

        removedFilesToDelete.forEach { path ->
            attachmentStorageManager.deleteManagedFile(path)
        }

        MaintenanceActionResult.Success(
            "Request ${existing.request.requestReference} updated successfully."
        )
    }

    override suspend fun cancelOrRequestCancellation(
        requestId: Long,
        citizenUserId: Long,
        reason: String
    ): MaintenanceActionResult = withContext(Dispatchers.IO) {
        val cleanReason = reason.trim()
        if (cleanReason.length < 5) {
            return@withContext MaintenanceActionResult.Failure(
                "Please provide a brief cancellation reason (at least 5 characters)."
            )
        }

        val existing = database.maintenanceRequestDao()
            .getCitizenRequestWithDetailsById(requestId = requestId, citizenUserId = citizenUserId)
            ?: return@withContext MaintenanceActionResult.Failure(
                "Maintenance request not found for the active citizen account."
            )

        val currentStatus = MaintenanceRequestStatus.fromCode(existing.request.currentStatus)
        if (currentStatus.isTerminal) {
            return@withContext MaintenanceActionResult.Failure(
                "This request is already ${currentStatus.citizenLabel.lowercase(Locale.US)} and cannot be cancelled."
            )
        }

        val now = System.currentTimeMillis()
        when {
            currentStatus.isDirectCancelEligible -> {
                database.withTransaction {
                    database.maintenanceRequestDao().updateRequestStatus(
                        requestId = requestId,
                        newStatus = MaintenanceRequestStatus.CANCELLED.code,
                        updatedAtEpochMillis = now,
                        closedAtEpochMillis = now
                    )
                    database.requestStatusHistoryDao().insertStatusHistory(
                        RequestStatusHistoryEntity(
                            maintenanceRequestId = requestId,
                            previousStatus = currentStatus.code,
                            newStatus = MaintenanceRequestStatus.CANCELLED.code,
                            changedByUserId = citizenUserId,
                            changeReason = "Cancelled by citizen: $cleanReason",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                    database.userAccountHistoryDao().insertHistory(
                        UserAccountHistoryEntity(
                            userId = citizenUserId,
                            eventType = "MAINTENANCE_CANCELLED",
                            summary = "Cancelled maintenance request ${existing.request.requestReference}.",
                            createdAtEpochMillis = now
                        )
                    )
                }
                MaintenanceActionResult.Success(
                    "Request ${existing.request.requestReference} has been cancelled and preserved in your history."
                )
            }

            currentStatus.isPostAssignmentCancellationRequestEligible -> {
                database.withTransaction {
                    database.maintenanceRequestCommentDao().insertComment(
                        MaintenanceRequestCommentEntity(
                            maintenanceRequestId = requestId,
                            authorUserId = citizenUserId,
                            commentText = "Citizen cancellation request: $cleanReason",
                            commentVisibility = MaintenanceRequestCommentEntity.VISIBILITY_CITIZEN_PUBLIC,
                            createdAtEpochMillis = now
                        )
                    )
                    database.requestStatusHistoryDao().insertStatusHistory(
                        RequestStatusHistoryEntity(
                            maintenanceRequestId = requestId,
                            previousStatus = currentStatus.code,
                            newStatus = currentStatus.code,
                            changedByUserId = citizenUserId,
                            changeReason = "Citizen submitted a cancellation request while work is ${currentStatus.citizenLabel.lowercase(Locale.US)}: $cleanReason",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                }
                MaintenanceActionResult.Success(
                    "Because field work is already ${currentStatus.citizenLabel.lowercase(Locale.US)}, your cancellation request has been logged for municipal supervisor review."
                )
            }

            else -> MaintenanceActionResult.Failure(
                "Cancellation is unavailable for status ${currentStatus.citizenLabel}."
            )
        }
    }

    override suspend fun addCitizenFollowUpComment(
        requestId: Long,
        citizenUserId: Long,
        commentText: String
    ): MaintenanceActionResult = withContext(Dispatchers.IO) {
        val cleanComment = commentText.trim()
        if (cleanComment.length < 3) {
            return@withContext MaintenanceActionResult.Failure("Comment cannot be empty.")
        }

        val existing = database.maintenanceRequestDao()
            .getCitizenRequestWithDetailsById(requestId = requestId, citizenUserId = citizenUserId)
            ?: return@withContext MaintenanceActionResult.Failure(
                "Maintenance request not found for the active citizen account."
            )

        val now = System.currentTimeMillis()
        database.maintenanceRequestCommentDao().insertComment(
            MaintenanceRequestCommentEntity(
                maintenanceRequestId = existing.request.requestId,
                authorUserId = citizenUserId,
                commentText = cleanComment,
                commentVisibility = MaintenanceRequestCommentEntity.VISIBILITY_CITIZEN_PUBLIC,
                createdAtEpochMillis = now
            )
        )
        MaintenanceActionResult.Success("Follow-up note added to ${existing.request.requestReference}.")
    }

    private fun validateRequestFields(
        categoryId: Long,
        title: String,
        description: String,
        locationDescription: String,
        streetName: String,
        suburbOrArea: String,
        photos: List<StagedPhotoDraft>
    ): String? {
        if (categoryId <= 0L) return "Please select a maintenance service category."
        ValidationUtils.validateRequestTitle(title)?.let { return it }
        ValidationUtils.validateRequestDescription(description)?.let { return it }
        ValidationUtils.validateStreetName(streetName)?.let { return it }
        ValidationUtils.validateSuburbOrArea(suburbOrArea)?.let { return it }
        ValidationUtils.validateLocationDescription(locationDescription)?.let { return it }

        if (photos.size > AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST) {
            return "You may attach up to ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} photographs per request."
        }
        photos.forEach { photo ->
            if (!AttachmentStorageManager.isValidAttachmentMetadata(photo.mimeType, photo.fileSizeBytes)) {
                return "Photograph \"${photo.fileName}\" failed format or 5 MB size validation."
            }
            if (attachmentStorageManager.resolveManagedFile(photo.relativeStoragePath) == null) {
                return "Photograph \"${photo.fileName}\" must be copied into app storage before submission."
            }
        }
        return null
    }

    private fun MaintenanceCategoryEntity.toDomain(): MaintenanceCategory = MaintenanceCategory(
        categoryId = categoryId,
        categoryCode = categoryCode,
        name = name,
        description = description,
        subTypesSummary = subTypesSummary,
        iconKey = iconKey,
        displayOrder = displayOrder,
        isActive = isActive
    )

    private fun MaintenanceRequestWithDetails.toCitizenSafeDomain(): MaintenanceRequestDetail {
        val safeLocation = location?.let { loc ->
            RequestLocation(
                locationDescription = loc.locationDescription,
                streetName = loc.streetName,
                suburbOrArea = loc.suburbOrArea,
                municipalWard = loc.municipalWard,
                additionalInstructions = loc.additionalInstructions,
                latitude = loc.latitude,
                longitude = loc.longitude,
                locationSource = loc.locationSource,
                gisParcelCode = loc.gisParcelCode
            )
        } ?: RequestLocation(
            locationDescription = "Location details pending",
            streetName = "Not recorded",
            suburbOrArea = "Not recorded",
            municipalWard = null,
            additionalInstructions = null,
            latitude = null,
            longitude = null,
            locationSource = "MANUAL",
            gisParcelCode = null
        )

        val visibleHistory = statusHistory
            .filter { it.isCitizenVisible }
            .sortedWith(compareBy({ it.changedAtEpochMillis }, { it.statusHistoryId }))
            .map { entry ->
                RequestStatusHistoryItem(
                    statusHistoryId = entry.statusHistoryId,
                    previousStatus = entry.previousStatus?.let { MaintenanceRequestStatus.fromCode(it) },
                    newStatus = MaintenanceRequestStatus.fromCode(entry.newStatus),
                    changeReason = entry.changeReason,
                    changedAtEpochMillis = entry.changedAtEpochMillis
                )
            }

        val publicComments = comments
            .filter { it.commentVisibility == MaintenanceRequestCommentEntity.VISIBILITY_CITIZEN_PUBLIC }
            .sortedWith(compareBy({ it.createdAtEpochMillis }, { it.commentId }))
            .map { comment ->
                MaintenanceRequestComment(
                    commentId = comment.commentId,
                    authorUserId = comment.authorUserId,
                    isCitizenAuthor = comment.authorUserId == request.citizenUserId,
                    commentText = comment.commentText,
                    createdAtEpochMillis = comment.createdAtEpochMillis
                )
            }

        val citizenAttachments = attachments
            .sortedBy { it.uploadedAtEpochMillis }
            .map { att ->
                MaintenanceAttachment(
                    attachmentId = att.attachmentId,
                    fileName = att.fileName,
                    relativeStoragePath = att.relativeStoragePath,
                    mimeType = att.mimeType,
                    fileSizeBytes = att.fileSizeBytes,
                    attachmentStage = att.attachmentStage,
                    uploadedAtEpochMillis = att.uploadedAtEpochMillis
                )
            }
        val exposedEvidenceAttachments = evidence
            .filter { it.isCitizenExposed }
            .sortedBy { it.uploadedAtEpochMillis }
            .map { ev ->
                MaintenanceAttachment(
                    attachmentId = -ev.evidenceId,
                    fileName = ev.fileName,
                    relativeStoragePath = ev.relativeStoragePath,
                    mimeType = ev.mimeType,
                    fileSizeBytes = ev.fileSizeBytes,
                    attachmentStage = "EVIDENCE_${ev.evidenceType}",
                    uploadedAtEpochMillis = ev.uploadedAtEpochMillis
                )
            }

        return MaintenanceRequestDetail(
            requestId = request.requestId,
            requestReference = request.requestReference,
            citizenUserId = request.citizenUserId,
            category = category.toDomain(),
            title = request.title,
            description = request.description,
            status = MaintenanceRequestStatus.fromCode(request.currentStatus),
            priority = MaintenancePriority.fromCode(request.currentPriority),
            assignedDepartmentName = request.assignedDepartmentName,
            assignedTechnicianPublicLabel = request.assignedTechnicianPublicLabel,
            location = safeLocation,
            attachments = citizenAttachments + exposedEvidenceAttachments,
            statusHistory = visibleHistory,
            publicComments = publicComments,
            submittedAtEpochMillis = request.submittedAtEpochMillis,
            updatedAtEpochMillis = request.updatedAtEpochMillis,
            closedAtEpochMillis = request.closedAtEpochMillis
        )
    }

    companion object {
        private const val STAGE_CITIZEN_SUBMISSION = "CITIZEN_SUBMISSION"

        fun formatRequestReference(year: Int, sequenceNumber: Long): String {
            return String.format(Locale.US, "MSR-%04d-%05d", year, sequenceNumber)
        }
    }
}
