package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.AppealDecisionEntity
import com.municipal.msmp.data.local.entity.AppealEntity
import com.municipal.msmp.data.local.entity.AppealEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplaintAssignmentEntity
import com.municipal.msmp.data.local.entity.ComplaintAttachmentEntity
import com.municipal.msmp.data.local.entity.ComplaintEntity
import com.municipal.msmp.data.local.entity.ComplaintInvestigationEntity
import com.municipal.msmp.data.local.entity.ComplaintResolutionEntity
import com.municipal.msmp.data.local.entity.ComplaintStatusHistoryEntity
import com.municipal.msmp.data.local.entity.ConsultationResponseEntity
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.entity.PublicAnnouncementEntity
import com.municipal.msmp.data.local.entity.PublicConsultationEntity
import com.municipal.msmp.data.local.relation.AppealWithDetails
import com.municipal.msmp.data.local.relation.ComplaintWithDetails
import com.municipal.msmp.data.local.relation.ConsultationWithResponses
import com.municipal.msmp.domain.model.AppealActionResult
import com.municipal.msmp.domain.model.AppealDecisionItem
import com.municipal.msmp.domain.model.AppealDetail
import com.municipal.msmp.domain.model.AppealEvidenceItem
import com.municipal.msmp.domain.model.AppealSourceModule
import com.municipal.msmp.domain.model.AppealStatus
import com.municipal.msmp.domain.model.AppealSummary
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplaintActionResult
import com.municipal.msmp.domain.model.ComplaintAppealPolicy
import com.municipal.msmp.domain.model.ComplaintAssignmentItem
import com.municipal.msmp.domain.model.ComplaintAttachmentItem
import com.municipal.msmp.domain.model.ComplaintCategoryCode
import com.municipal.msmp.domain.model.ComplaintCategoryItem
import com.municipal.msmp.domain.model.ComplaintDetail
import com.municipal.msmp.domain.model.ComplaintInvestigationItem
import com.municipal.msmp.domain.model.ComplaintResolutionItem
import com.municipal.msmp.domain.model.ComplaintStatus
import com.municipal.msmp.domain.model.ComplaintStatusHistoryItem
import com.municipal.msmp.domain.model.ComplaintSummary
import com.municipal.msmp.domain.model.ConsultationResponsePublicView
import com.municipal.msmp.domain.model.ConsultationStance
import com.municipal.msmp.domain.model.ConsultationStatus
import com.municipal.msmp.domain.model.CreateConsultationInput
import com.municipal.msmp.domain.model.EligibleAppealTarget
import com.municipal.msmp.domain.model.LocalEvidenceDraft
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.ParticipationActionResult
import com.municipal.msmp.domain.model.ParticipationType
import com.municipal.msmp.domain.model.PublicAnnouncementRecord
import com.municipal.msmp.domain.model.PublicConsultationDetail
import com.municipal.msmp.domain.model.SubmitAppealInput
import com.municipal.msmp.domain.model.SubmitComplaintInput
import com.municipal.msmp.domain.model.SubmitConsultationResponseInput
import com.municipal.msmp.domain.repository.ComplaintsAppealsRepository
import java.time.LocalDate
import java.time.Year
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [ComplaintsAppealsRepository] for Batch 11.
 *
 * Enforces all permissions, citizen ownership, internal investigation note secrecy,
 * independent appeal review, and PII-free public participation rules in business logic.
 * Stored locally in Room on a single device (no cross-device server sync).
 */
class ComplaintsAppealsRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : ComplaintsAppealsRepository {

    private val dao = database.complaintsAppealsDao()
    private val userDao = database.userDao()
    private val departmentDao = database.departmentDao()
    private val notificationDao = database.notificationCentreDao()

    override fun observeCategories(): Flow<List<ComplaintCategoryItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeActiveCategories().map { rows ->
                rows.map { row ->
                    ComplaintCategoryItem(
                        categoryId = row.categoryId,
                        categoryCode = ComplaintCategoryCode.fromCode(row.categoryCode),
                        displayName = row.displayName,
                        description = row.description,
                        defaultDepartmentCode = row.defaultDepartmentCode
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveDepartments(): Flow<List<DepartmentEntity>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(departmentDao.observeActiveDepartments())
    }.flowOn(Dispatchers.IO)

    override fun observeCitizenComplaints(citizenUserId: Long): Flow<List<ComplaintSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeComplaintsForCitizen(citizenUserId).map { list ->
                list.map { it.toSummary() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllComplaints(actingUser: AuthenticatedUser): Flow<List<ComplaintSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        if (!ComplaintAppealPolicy.canViewInternalInvestigations(actingUser)) {
            emitAll(
                dao.observeComplaintsForCitizen(actingUser.userId).map { list ->
                    list.map { it.toSummary() }
                }
            )
        } else {
            emitAll(
                dao.observeAllComplaints().map { list ->
                    list.map { it.toSummary() }
                }
            )
        }
    }.flowOn(Dispatchers.IO)

    override fun observeComplaintDetail(
        complaintId: Long,
        actingUser: AuthenticatedUser
    ): Flow<ComplaintDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeComplaintWithDetailsById(complaintId).map { relation ->
                if (relation == null) {
                    null
                } else if (!ComplaintAppealPolicy.canViewComplaint(actingUser, relation.complaint.citizenUserId)) {
                    null
                } else {
                    val userNames = loadUserNamesMap()
                    val departments = departmentDao.getAllDepartments().associateBy { it.departmentId }
                    val existingAppeal = dao.getActiveAppealForSource(
                        AppealSourceModule.COMPLAINT.code,
                        relation.complaint.complaintId
                    )
                    relation.toDetail(
                        actingUser = actingUser,
                        userNames = userNames,
                        departments = departments,
                        existingAppealId = existingAppeal?.appealId
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun submitComplaint(
        actingUser: AuthenticatedUser,
        input: SubmitComplaintInput
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canSubmitComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Active account required to submit a municipal complaint."
            )
        }
        val title = input.title.trim()
        val description = input.description.trim()
        val location = input.locationDescription.trim()
        if (title.length < 5) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please enter a clear complaint title (at least 5 characters)."
            )
        }
        if (description.length < 15) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please describe the complaint details (at least 15 characters)."
            )
        }
        if (location.length < 3) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please specify the location, facility, or service area involved."
            )
        }
        if (input.attachments.size > AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST) {
            return@withContext ComplaintActionResult.ValidationError(
                "Maximum ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} supporting files per complaint."
            )
        }
        for (draft in input.attachments) {
            if (!AttachmentStorageManager.isValidComplaintEvidenceMetadata(draft.mimeType, draft.fileSizeBytes)) {
                return@withContext ComplaintActionResult.ValidationError(
                    "Attachment \"${draft.fileName}\" failed format or size validation."
                )
            }
            if (attachmentStorageManager.resolveManagedFile(draft.relativeStoragePath) == null) {
                return@withContext ComplaintActionResult.ValidationError(
                    "Attachment \"${draft.fileName}\" must be copied into app-managed storage first."
                )
            }
        }

        seeder.seedFoundationIfNeeded()
        val category = dao.getCategoryByCode(input.categoryCode.code)
            ?: return@withContext ComplaintActionResult.ValidationError("Selected complaint category is unavailable.")

        val now = System.currentTimeMillis()
        val year = Year.now().value
        var createdId = 0L

        database.withTransaction {
            val nextSeq = (dao.getMaxComplaintId() ?: 0L) + 1L
            val reference = generateUniqueComplaintReference(year, nextSeq)
            val entity = ComplaintEntity(
                complaintReference = reference,
                citizenUserId = actingUser.userId,
                categoryId = category.categoryId,
                title = title,
                description = description,
                relatedReference = input.relatedReference?.trim()?.ifBlank { null },
                relatedEntityType = input.relatedEntityType?.trim()?.ifBlank { null },
                relatedEntityId = input.relatedEntityId,
                locationDescription = location,
                municipalWard = input.municipalWard?.trim()?.ifBlank { null },
                currentStatus = ComplaintStatus.SUBMITTED.code,
                assignedDepartmentId = null,
                assignedOfficerUserId = null,
                isEscalated = false,
                escalationReason = null,
                informationRequestPrompt = null,
                citizenReplyText = null,
                isDemonstrationData = false,
                submittedAtEpochMillis = now,
                updatedAtEpochMillis = now,
                closedAtEpochMillis = null
            )
            createdId = dao.insertComplaint(entity)

            input.attachments.forEach { draft ->
                dao.insertComplaintAttachment(
                    ComplaintAttachmentEntity(
                        complaintId = createdId,
                        uploadedByUserId = actingUser.userId,
                        fileName = draft.fileName,
                        relativeStoragePath = draft.relativeStoragePath,
                        mimeType = draft.mimeType,
                        fileSizeBytes = draft.fileSizeBytes,
                        attachmentStage = "INITIAL_SUBMISSION",
                        notes = draft.notes?.trim()?.ifBlank { null },
                        uploadedAtEpochMillis = now
                    )
                )
            }

            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = createdId,
                    previousStatus = null,
                    newStatus = ComplaintStatus.SUBMITTED.code,
                    changedByUserId = actingUser.userId,
                    reason = "Complaint submitted by ${actingUser.fullName} ($reference).",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )

            notifyUserLocally(
                recipientUserId = actingUser.userId,
                category = NotificationCategory.COMPLAINTS,
                title = "Complaint Logged: $reference",
                message = "Your ${category.displayName} complaint \"$title\" was logged locally for municipal review.",
                priority = NotificationPriority.NORMAL,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = createdId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = createdId,
            message = "Complaint submitted and logged for municipal review."
        )
    }

    override suspend fun acknowledgeAndReviewComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        notes: String
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can acknowledge or review complaints."
            )
        }
        val cleanNotes = notes.trim()
        if (cleanNotes.length < 5) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please record a public review or acknowledgement note (at least 5 characters)."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")

        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        val targetStatus = if (currentStatus == ComplaintStatus.SUBMITTED) {
            ComplaintStatus.ACKNOWLEDGED
        } else {
            ComplaintStatus.UNDER_REVIEW
        }

        if (currentStatus == targetStatus) {
            return@withContext ComplaintActionResult.ValidationError(
                "Complaint is already in ${targetStatus.displayName} status."
            )
        }
        if (!ComplaintAppealPolicy.isValidComplaintTransition(currentStatus, targetStatus)) {
            return@withContext ComplaintActionResult.ValidationError(
                "Cannot transition complaint from ${currentStatus.displayName} to ${targetStatus.displayName}."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateComplaint(
                existing.copy(
                    currentStatus = targetStatus.code,
                    assignedOfficerUserId = existing.assignedOfficerUserId ?: actingUser.userId,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = targetStatus.code,
                    changedByUserId = actingUser.userId,
                    reason = cleanNotes,
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "${existing.complaintReference} ${targetStatus.displayName}",
                message = cleanNotes,
                priority = NotificationPriority.NORMAL,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Complaint marked ${targetStatus.displayName}."
        )
    }

    override suspend fun assignComplaintDepartment(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        departmentId: Long,
        officerUserId: Long?,
        assignmentReason: String
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can assign complaints to departments."
            )
        }
        val cleanReason = assignmentReason.trim()
        if (cleanReason.length < 5) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please provide an assignment reason (at least 5 characters)."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        if (currentStatus == ComplaintStatus.CLOSED || currentStatus == ComplaintStatus.RESOLVED || currentStatus == ComplaintStatus.REJECTED) {
            return@withContext ComplaintActionResult.ValidationError(
                "Cannot reassign a complaint that is already ${currentStatus.displayName}."
            )
        }
        val department = departmentDao.getDepartmentById(departmentId)
            ?: return@withContext ComplaintActionResult.ValidationError("Selected department was not found.")

        val nextStatus = when (currentStatus) {
            ComplaintStatus.SUBMITTED,
            ComplaintStatus.ACKNOWLEDGED -> ComplaintStatus.UNDER_REVIEW
            else -> currentStatus
        }
        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.clearCurrentAssignmentsForComplaint(complaintId)
            dao.insertComplaintAssignment(
                ComplaintAssignmentEntity(
                    complaintId = complaintId,
                    departmentId = department.departmentId,
                    assignedOfficerUserId = officerUserId,
                    assignedByUserId = actingUser.userId,
                    assignmentReason = cleanReason,
                    isCurrent = true,
                    assignedAtEpochMillis = now
                )
            )
            dao.updateComplaint(
                existing.copy(
                    assignedDepartmentId = department.departmentId,
                    assignedOfficerUserId = officerUserId ?: actingUser.userId,
                    currentStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = nextStatus.code,
                    changedByUserId = actingUser.userId,
                    reason = "Assigned to ${department.name}: $cleanReason",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "${existing.complaintReference} Assigned to ${department.name}",
                message = "Your complaint is now under review by ${department.name}.",
                priority = NotificationPriority.NORMAL,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Assigned to ${department.name}."
        )
    }

    override suspend fun requestComplaintInformation(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        prompt: String
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can request additional information."
            )
        }
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.length < 10) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please explain what additional information or evidence is required (at least 10 characters)."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        if (!ComplaintAppealPolicy.isValidComplaintTransition(currentStatus, ComplaintStatus.INFORMATION_REQUIRED)) {
            return@withContext ComplaintActionResult.ValidationError(
                "Cannot request information when status is ${currentStatus.displayName}."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateComplaint(
                existing.copy(
                    currentStatus = ComplaintStatus.INFORMATION_REQUIRED.code,
                    informationRequestPrompt = cleanPrompt,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = ComplaintStatus.INFORMATION_REQUIRED.code,
                    changedByUserId = actingUser.userId,
                    reason = "Information requested: $cleanPrompt",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "Information Needed: ${existing.complaintReference}",
                message = cleanPrompt,
                priority = NotificationPriority.IMPORTANT,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Information request sent to citizen."
        )
    }

    override suspend fun submitCitizenComplaintReply(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        replyText: String,
        attachments: List<LocalEvidenceDraft>
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        if (existing.citizenUserId != actingUser.userId) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only the citizen who submitted this complaint can respond to information requests."
            )
        }
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        if (currentStatus != ComplaintStatus.INFORMATION_REQUIRED) {
            return@withContext ComplaintActionResult.ValidationError(
                "Additional reply is only required when the complaint status is Information Required."
            )
        }
        val cleanReply = replyText.trim()
        if (cleanReply.length < 5) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please enter your response (at least 5 characters)."
            )
        }
        for (draft in attachments) {
            if (!AttachmentStorageManager.isValidComplaintEvidenceMetadata(draft.mimeType, draft.fileSizeBytes) ||
                attachmentStorageManager.resolveManagedFile(draft.relativeStoragePath) == null
            ) {
                return@withContext ComplaintActionResult.ValidationError(
                    "Attachment \"${draft.fileName}\" failed local storage validation."
                )
            }
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateComplaint(
                existing.copy(
                    currentStatus = ComplaintStatus.UNDER_REVIEW.code,
                    citizenReplyText = cleanReply,
                    updatedAtEpochMillis = now
                )
            )
            attachments.forEach { draft ->
                dao.insertComplaintAttachment(
                    ComplaintAttachmentEntity(
                        complaintId = complaintId,
                        uploadedByUserId = actingUser.userId,
                        fileName = draft.fileName,
                        relativeStoragePath = draft.relativeStoragePath,
                        mimeType = draft.mimeType,
                        fileSizeBytes = draft.fileSizeBytes,
                        attachmentStage = "CITIZEN_REPLY",
                        notes = draft.notes?.trim()?.ifBlank { null },
                        uploadedAtEpochMillis = now
                    )
                )
            }
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = ComplaintStatus.UNDER_REVIEW.code,
                    changedByUserId = actingUser.userId,
                    reason = "Citizen supplied requested information: $cleanReply",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Response submitted. Complaint returned to Under Review."
        )
    }

    override suspend fun addInternalInvestigationNote(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        findingSummary: String,
        internalNotes: String,
        evidenceReviewedSummary: String?,
        recommendedAction: String?
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers may record private internal investigation notes."
            )
        }
        val cleanFinding = findingSummary.trim()
        val cleanNotes = internalNotes.trim()
        if (cleanFinding.length < 5 || cleanNotes.length < 10) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please enter both a finding summary and detailed internal investigation notes."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.insertComplaintInvestigation(
                ComplaintInvestigationEntity(
                    complaintId = complaintId,
                    investigatorUserId = actingUser.userId,
                    findingSummary = cleanFinding,
                    internalNotes = cleanNotes,
                    evidenceReviewedSummary = evidenceReviewedSummary?.trim()?.ifBlank { null },
                    recommendedAction = recommendedAction?.trim()?.ifBlank { null },
                    isPrivate = true,
                    recordedAtEpochMillis = now
                )
            )
            val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
            val updatedStatus = if (currentStatus == ComplaintStatus.SUBMITTED || currentStatus == ComplaintStatus.ACKNOWLEDGED) {
                ComplaintStatus.UNDER_REVIEW
            } else {
                currentStatus
            }
            dao.updateComplaint(
                existing.copy(
                    currentStatus = updatedStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = updatedStatus.code,
                    changedByUserId = actingUser.userId,
                    reason = "Internal investigation entry recorded by ${actingUser.fullName}: $cleanFinding",
                    isCitizenVisible = false,
                    changedAtEpochMillis = now
                )
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Private internal investigation note saved (hidden from citizens)."
        )
    }

    override suspend fun escalateComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        escalationReason: String
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can escalate complaints."
            )
        }
        val cleanReason = escalationReason.trim()
        if (cleanReason.length < 10) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please record a clear escalation reason (at least 10 characters)."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        if (!ComplaintAppealPolicy.isValidComplaintTransition(currentStatus, ComplaintStatus.ESCALATED)) {
            return@withContext ComplaintActionResult.ValidationError(
                "Complaint in ${currentStatus.displayName} status cannot be escalated."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateComplaint(
                existing.copy(
                    currentStatus = ComplaintStatus.ESCALATED.code,
                    isEscalated = true,
                    escalationReason = cleanReason,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = ComplaintStatus.ESCALATED.code,
                    changedByUserId = actingUser.userId,
                    reason = "Escalated for senior review: $cleanReason",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "Complaint Escalated: ${existing.complaintReference}",
                message = "Your complaint has been escalated for senior municipal oversight.",
                priority = NotificationPriority.URGENT,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Complaint escalated."
        )
    }

    override suspend fun resolveOrRejectComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        isResolved: Boolean,
        resolutionSummary: String,
        reason: String,
        correctiveAction: String?,
        isAppealable: Boolean
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can resolve or reject complaints."
            )
        }
        val cleanSummary = resolutionSummary.trim()
        val cleanReason = reason.trim()
        if (cleanSummary.length < 10 || cleanReason.length < 10) {
            return@withContext ComplaintActionResult.ValidationError(
                "Please provide both a resolution summary and formal reason (at least 10 characters each)."
            )
        }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        val targetStatus = if (isResolved) ComplaintStatus.RESOLVED else ComplaintStatus.REJECTED
        if (!ComplaintAppealPolicy.isValidComplaintTransition(currentStatus, targetStatus)) {
            return@withContext ComplaintActionResult.ValidationError(
                "Cannot mark complaint ${targetStatus.displayName} from ${currentStatus.displayName}."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.upsertComplaintResolution(
                ComplaintResolutionEntity(
                    complaintId = complaintId,
                    resolvedByUserId = actingUser.userId,
                    outcomeStatus = targetStatus.code,
                    resolutionSummary = cleanSummary,
                    reason = cleanReason,
                    correctiveAction = correctiveAction?.trim()?.ifBlank { null },
                    isAppealable = isAppealable,
                    resolvedAtEpochMillis = now
                )
            )
            dao.updateComplaint(
                existing.copy(
                    currentStatus = targetStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = targetStatus.code,
                    changedByUserId = actingUser.userId,
                    reason = "${targetStatus.displayName}: $cleanReason",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "${existing.complaintReference} ${targetStatus.displayName}",
                message = "$cleanSummary ($cleanReason)",
                priority = NotificationPriority.IMPORTANT,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Complaint marked ${targetStatus.displayName}."
        )
    }

    override suspend fun closeComplaint(
        actingUser: AuthenticatedUser,
        complaintId: Long,
        closingNotes: String
    ): ComplaintActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManageComplaints(actingUser)) {
            return@withContext ComplaintActionResult.AccessDenied(
                "Only authorized municipal officers can formally close complaints."
            )
        }
        val cleanNotes = closingNotes.trim().ifBlank { "Complaint formally closed following outcome recording." }
        val existing = dao.getComplaintById(complaintId)
            ?: return@withContext ComplaintActionResult.NotFound("Complaint record not found.")
        val currentStatus = ComplaintStatus.fromCode(existing.currentStatus)
        if (!ComplaintAppealPolicy.isValidComplaintTransition(currentStatus, ComplaintStatus.CLOSED)) {
            return@withContext ComplaintActionResult.ValidationError(
                "Only Resolved or Rejected complaints can be formally closed."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateComplaint(
                existing.copy(
                    currentStatus = ComplaintStatus.CLOSED.code,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = now
                )
            )
            dao.insertComplaintStatusHistory(
                ComplaintStatusHistoryEntity(
                    complaintId = complaintId,
                    previousStatus = currentStatus.code,
                    newStatus = ComplaintStatus.CLOSED.code,
                    changedByUserId = actingUser.userId,
                    reason = cleanNotes,
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.citizenUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "${existing.complaintReference} Closed",
                message = cleanNotes,
                priority = NotificationPriority.NORMAL,
                relatedEntityType = "COMPLAINT",
                relatedEntityId = complaintId,
                now = now
            )
        }

        ComplaintActionResult.Success(
            complaintId = complaintId,
            message = "Complaint closed."
        )
    }

    // --- Appeals ---

    override suspend fun getEligibleAppealTargets(actingUser: AuthenticatedUser): List<EligibleAppealTarget> =
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
            val userId = actingUser.userId
            val userAppeals = dao.getAppealsForUser(userId)
            val activeAppealsByKey = userAppeals
                .filter { !AppealStatus.fromCode(it.appeal.currentStatus).isTerminal && it.appeal.currentStatus !in setOf("UPHELD", "DISMISSED") }
                .associateBy { it.appeal.sourceModule to it.appeal.sourceRecordId }

            val results = mutableListOf<EligibleAppealTarget>()

            dao.getComplaintsForCitizen(userId).forEach { cmp ->
                val status = ComplaintStatus.fromCode(cmp.complaint.currentStatus)
                val appealable = cmp.resolution?.isAppealable ?: true
                if (ComplaintAppealPolicy.isComplaintAppealEligible(status) && appealable) {
                    val active = activeAppealsByKey[AppealSourceModule.COMPLAINT.code to cmp.complaint.complaintId]
                    results += EligibleAppealTarget(
                        sourceModule = AppealSourceModule.COMPLAINT,
                        sourceRecordId = cmp.complaint.complaintId,
                        sourceReference = cmp.complaint.complaintReference,
                        title = cmp.complaint.title,
                        originalDecision = status.displayName,
                        originalDecisionSummary = cmp.resolution?.reason
                            ?: "Complaint outcome recorded as ${status.displayName}.",
                        decisionDateEpochMillis = cmp.resolution?.resolvedAtEpochMillis ?: cmp.complaint.updatedAtEpochMillis,
                        hasActiveAppeal = active != null,
                        existingAppealId = active?.appeal?.appealId
                    )
                }
            }

            database.maintenanceRequestDao().getRequestsForCitizenWithDetails(userId).forEach { req ->
                if (req.request.currentStatus in setOf("REJECTED", "COMPLETED", "CLOSED")) {
                    val active = activeAppealsByKey[AppealSourceModule.MAINTENANCE_REQUEST.code to req.request.requestId]
                    results += EligibleAppealTarget(
                        sourceModule = AppealSourceModule.MAINTENANCE_REQUEST,
                        sourceRecordId = req.request.requestId,
                        sourceReference = req.request.requestReference,
                        title = req.request.title,
                        originalDecision = req.request.currentStatus,
                        originalDecisionSummary = "Maintenance request status: ${req.request.currentStatus}.",
                        decisionDateEpochMillis = req.request.updatedAtEpochMillis,
                        hasActiveAppeal = active != null,
                        existingAppealId = active?.appeal?.appealId
                    )
                }
            }

            database.facilityBookingDao().getBookingsForCitizen(userId).forEach { bkg ->
                if (bkg.booking.applicationStatus in setOf("REJECTED", "CANCELLED", "EXPIRED")) {
                    val active = activeAppealsByKey[AppealSourceModule.FACILITY_BOOKING.code to bkg.booking.bookingId]
                    results += EligibleAppealTarget(
                        sourceModule = AppealSourceModule.FACILITY_BOOKING,
                        sourceRecordId = bkg.booking.bookingId,
                        sourceReference = bkg.booking.bookingReference,
                        title = "${bkg.booking.facilityNameSnapshot} (${bkg.booking.eventType})",
                        originalDecision = bkg.booking.applicationStatus,
                        originalDecisionSummary = "Facility booking status: ${bkg.booking.applicationStatus}.",
                        decisionDateEpochMillis = bkg.booking.updatedAtEpochMillis,
                        hasActiveAppeal = active != null,
                        existingAppealId = active?.appeal?.appealId
                    )
                }
            }

            database.jobApplicationDao().getApplicationsForApplicant(userId).forEach { app ->
                if (app.application.applicationStatus == "UNSUCCESSFUL") {
                    val active = activeAppealsByKey[AppealSourceModule.JOB_APPLICATION.code to app.application.applicationId]
                    results += EligibleAppealTarget(
                        sourceModule = AppealSourceModule.JOB_APPLICATION,
                        sourceRecordId = app.application.applicationId,
                        sourceReference = app.application.applicationReference,
                        title = app.application.vacancyTitleSnapshot,
                        originalDecision = app.application.applicationStatus,
                        originalDecisionSummary = "Recruitment application marked Unsuccessful.",
                        decisionDateEpochMillis = app.application.updatedAtEpochMillis,
                        hasActiveAppeal = active != null,
                        existingAppealId = active?.appeal?.appealId
                    )
                }
            }

            database.financeDao().getAllPaymentsWithDetails().forEach { pay ->
                if (pay.payment.payerUserId == userId && pay.payment.verificationStatus == "REJECTED") {
                    val active = activeAppealsByKey[AppealSourceModule.FINANCE_PAYMENT.code to pay.payment.paymentId]
                    results += EligibleAppealTarget(
                        sourceModule = AppealSourceModule.FINANCE_PAYMENT,
                        sourceRecordId = pay.payment.paymentId,
                        sourceReference = pay.payment.paymentReference,
                        title = "Payment on Invoice ${pay.invoice?.invoiceNumber ?: pay.payment.invoiceId}",
                        originalDecision = "PAYMENT_REJECTED",
                        originalDecisionSummary = pay.verifications.lastOrNull()?.reason
                            ?: "Payment proof rejected by Finance verification.",
                        decisionDateEpochMillis = pay.payment.updatedAtEpochMillis,
                        hasActiveAppeal = active != null,
                        existingAppealId = active?.appeal?.appealId
                    )
                }
            }

            results.sortedByDescending { it.decisionDateEpochMillis }
        }

    override fun observeUserAppeals(userId: Long): Flow<List<AppealSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeAppealsForUser(userId).map { list ->
                list.map { it.toSummary() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllAppeals(actingUser: AuthenticatedUser): Flow<List<AppealSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        val canReviewOrAudit = actingUser.roles.any {
            it in ComplaintAppealPolicy.APPEAL_REVIEW_ROLES || it == com.municipal.msmp.domain.model.UserRoleType.AUDITOR
        }
        if (!canReviewOrAudit) {
            emitAll(
                dao.observeAppealsForUser(actingUser.userId).map { list ->
                    list.map { it.toSummary() }
                }
            )
        } else {
            emitAll(
                dao.observeAllAppeals().map { list ->
                    list.map { it.toSummary() }
                }
            )
        }
    }.flowOn(Dispatchers.IO)

    override fun observeAppealDetail(appealId: Long, actingUser: AuthenticatedUser): Flow<AppealDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeAppealWithDetailsById(appealId).map { relation ->
                if (relation == null) {
                    null
                } else if (!ComplaintAppealPolicy.canViewAppeal(actingUser, relation.appeal.appellantUserId)) {
                    null
                } else {
                    val userNames = loadUserNamesMap()
                    relation.toDetail(actingUser = actingUser, userNames = userNames)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun submitAppeal(
        actingUser: AuthenticatedUser,
        input: SubmitAppealInput
    ): AppealActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canSubmitComplaints(actingUser)) {
            return@withContext AppealActionResult.AccessDenied("Active user account required to lodge an appeal.")
        }
        val cleanReason = input.appealReason.trim()
        val cleanRequested = input.requestedOutcome.trim()
        if (cleanReason.length < 15) {
            return@withContext AppealActionResult.ValidationError(
                "Please state the grounds for your appeal (at least 15 characters)."
            )
        }
        if (cleanRequested.length < 5) {
            return@withContext AppealActionResult.ValidationError(
                "Please specify the outcome you are requesting."
            )
        }
        for (draft in input.evidence) {
            if (!AttachmentStorageManager.isValidAppealEvidenceMetadata(draft.mimeType, draft.fileSizeBytes) ||
                attachmentStorageManager.resolveManagedFile(draft.relativeStoragePath) == null
            ) {
                return@withContext AppealActionResult.ValidationError(
                    "Evidence file \"${draft.fileName}\" failed format, size, or managed-storage validation."
                )
            }
        }

        val resolvedTarget = resolveOwnedEligibleTarget(actingUser.userId, input.sourceModule, input.sourceRecordId)
            ?: return@withContext AppealActionResult.ValidationError(
                "Selected municipal record is either not owned by your account or is not currently eligible for an appeal."
            )

        val duplicate = dao.getActiveAppealForSource(input.sourceModule.code, input.sourceRecordId)
        if (duplicate != null) {
            return@withContext AppealActionResult.ValidationError(
                "An active appeal (${duplicate.appealReference}) is already open for ${resolvedTarget.sourceReference}."
            )
        }

        val now = System.currentTimeMillis()
        val year = Year.now().value
        var appealId = 0L

        database.withTransaction {
            val nextSeq = (dao.getMaxAppealId() ?: 0L) + 1L
            val reference = generateUniqueAppealReference(year, nextSeq)
            appealId = dao.insertAppeal(
                AppealEntity(
                    appealReference = reference,
                    appellantUserId = actingUser.userId,
                    sourceModule = input.sourceModule.code,
                    sourceRecordId = input.sourceRecordId,
                    sourceReference = resolvedTarget.sourceReference,
                    originalDecision = resolvedTarget.originalDecision,
                    originalDecisionSummary = resolvedTarget.originalDecisionSummary,
                    appealReason = cleanReason,
                    requestedOutcome = cleanRequested,
                    currentStatus = AppealStatus.SUBMITTED.code,
                    assignedReviewerUserId = null,
                    finalOutcome = null,
                    finalOutcomeReason = null,
                    isDemonstrationData = false,
                    submittedAtEpochMillis = now,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = null
                )
            )
            input.evidence.forEach { draft ->
                dao.insertAppealEvidence(
                    AppealEvidenceEntity(
                        appealId = appealId,
                        uploadedByUserId = actingUser.userId,
                        fileName = draft.fileName,
                        relativeStoragePath = draft.relativeStoragePath,
                        mimeType = draft.mimeType,
                        fileSizeBytes = draft.fileSizeBytes,
                        notes = draft.notes?.trim()?.ifBlank { null },
                        uploadedAtEpochMillis = now
                    )
                )
            }
            dao.insertAppealDecision(
                AppealDecisionEntity(
                    appealId = appealId,
                    reviewerUserId = actingUser.userId,
                    previousStatus = null,
                    newStatus = AppealStatus.SUBMITTED.code,
                    decisionOutcome = "APPEAL_LODGED",
                    decisionReason = "Formal appeal lodged against ${resolvedTarget.sourceReference} (${resolvedTarget.originalDecision}).",
                    remedialInstructions = cleanRequested,
                    isCitizenVisible = true,
                    decidedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = actingUser.userId,
                category = NotificationCategory.COMPLAINTS,
                title = "Appeal Submitted: $reference",
                message = "Your appeal against ${resolvedTarget.sourceReference} was logged for independent review.",
                priority = NotificationPriority.NORMAL,
                relatedEntityType = "APPEAL",
                relatedEntityId = appealId,
                now = now
            )
        }

        AppealActionResult.Success(
            appealId = appealId,
            message = "Appeal submitted for independent municipal review."
        )
    }

    override suspend fun recordAppealReviewStep(
        actingUser: AuthenticatedUser,
        appealId: Long,
        newStatus: AppealStatus,
        decisionOutcome: String,
        decisionReason: String,
        remedialInstructions: String?
    ): AppealActionResult = withContext(Dispatchers.IO) {
        val existing = dao.getAppealById(appealId)
            ?: return@withContext AppealActionResult.NotFound("Appeal record not found.")

        if (!ComplaintAppealPolicy.canDecideAppeal(actingUser, existing.appellantUserId)) {
            return@withContext AppealActionResult.AccessDenied(
                if (existing.appellantUserId == actingUser.userId) {
                    "Separation of duties prevents an officer from deciding an appeal they lodged."
                } else {
                    "Only Administrators, Compliance Officers, or Department Managers may review and decide appeals."
                }
            )
        }

        val cleanOutcome = decisionOutcome.trim().ifBlank { newStatus.displayName }
        val cleanReason = decisionReason.trim()
        if (cleanReason.length < 10) {
            return@withContext AppealActionResult.ValidationError(
                "Please record a clear reason for this appeal decision (at least 10 characters)."
            )
        }

        val currentStatus = AppealStatus.fromCode(existing.currentStatus)
        if (!ComplaintAppealPolicy.isValidAppealTransition(currentStatus, newStatus)) {
            return@withContext AppealActionResult.ValidationError(
                "Invalid appeal status transition from ${currentStatus.displayName} to ${newStatus.displayName}."
            )
        }

        val now = System.currentTimeMillis()
        val isFinalOutcome = newStatus == AppealStatus.UPHELD || newStatus == AppealStatus.DISMISSED
        val isClosing = newStatus == AppealStatus.CLOSED

        database.withTransaction {
            dao.updateAppeal(
                existing.copy(
                    currentStatus = newStatus.code,
                    assignedReviewerUserId = actingUser.userId,
                    finalOutcome = if (isFinalOutcome) cleanOutcome else existing.finalOutcome,
                    finalOutcomeReason = if (isFinalOutcome) cleanReason else existing.finalOutcomeReason,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = if (isClosing) now else existing.closedAtEpochMillis
                )
            )
            dao.insertAppealDecision(
                AppealDecisionEntity(
                    appealId = appealId,
                    reviewerUserId = actingUser.userId,
                    previousStatus = currentStatus.code,
                    newStatus = newStatus.code,
                    decisionOutcome = cleanOutcome,
                    decisionReason = cleanReason,
                    remedialInstructions = remedialInstructions?.trim()?.ifBlank { null },
                    isCitizenVisible = true,
                    decidedAtEpochMillis = now
                )
            )
            notifyUserLocally(
                recipientUserId = existing.appellantUserId,
                category = NotificationCategory.COMPLAINTS,
                title = "${existing.appealReference}: ${newStatus.displayName}",
                message = "$cleanOutcome — $cleanReason",
                priority = if (isFinalOutcome) NotificationPriority.IMPORTANT else NotificationPriority.NORMAL,
                relatedEntityType = "APPEAL",
                relatedEntityId = appealId,
                now = now
            )
        }

        AppealActionResult.Success(
            appealId = appealId,
            message = "Appeal updated to ${newStatus.displayName}."
        )
    }

    // --- Public Participation & Announcements ---

    override fun observePublicAnnouncements(): Flow<List<PublicAnnouncementRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeActivePublicAnnouncements().map { list ->
                list.map { it.toDomain() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeConsultations(actingUser: AuthenticatedUser?): Flow<List<PublicConsultationDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        val today = LocalDate.now().toEpochDay()
        emitAll(
            dao.observeAllConsultationsWithResponses().map { list ->
                list.map { it.toDomain(actingUserId = actingUser?.userId, todayEpochDay = today) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeConsultationDetail(
        consultationId: Long,
        actingUser: AuthenticatedUser?
    ): Flow<PublicConsultationDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        val today = LocalDate.now().toEpochDay()
        emitAll(
            dao.observeConsultationWithResponsesById(consultationId).map { relation ->
                relation?.toDomain(actingUserId = actingUser?.userId, todayEpochDay = today)
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun submitConsultationResponse(
        actingUser: AuthenticatedUser,
        input: SubmitConsultationResponseInput
    ): ParticipationActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canSubmitComplaints(actingUser)) {
            return@withContext ParticipationActionResult.AccessDenied(
                "Active registered account required to submit a public consultation response."
            )
        }
        val consultation = dao.getConsultationById(input.consultationId)
            ?: return@withContext ParticipationActionResult.NotFound("Public consultation record not found.")

        val status = ConsultationStatus.fromCode(consultation.status)
        val today = LocalDate.now().toEpochDay()
        if (!ComplaintAppealPolicy.isConsultationAcceptingResponses(
                status = status,
                allowCitizenResponses = consultation.allowCitizenResponses,
                todayEpochDay = today,
                opensAtEpochDay = consultation.opensAtEpochDay,
                closesAtEpochDay = consultation.closesAtEpochDay
            )
        ) {
            return@withContext ParticipationActionResult.ValidationError(
                "This consultation is not currently accepting citizen responses."
            )
        }

        val cleanSubject = input.subject.trim()
        val cleanText = input.responseText.trim()
        if (cleanSubject.length < 4) {
            return@withContext ParticipationActionResult.ValidationError(
                "Please enter a short response subject (at least 4 characters)."
            )
        }
        if (cleanText.length < 10) {
            return@withContext ParticipationActionResult.ValidationError(
                "Please enter your feedback or proposal comment (at least 10 characters)."
            )
        }

        val now = System.currentTimeMillis()
        val responseId = dao.insertConsultationResponse(
            ConsultationResponseEntity(
                consultationId = consultation.consultationId,
                respondentUserId = actingUser.userId,
                stanceOrRating = input.stance.code,
                subject = cleanSubject,
                responseText = cleanText,
                wardLabel = input.wardLabel?.trim()?.ifBlank { null },
                isDemonstrationData = false,
                submittedAtEpochMillis = now
            )
        )

        ParticipationActionResult.Success(
            recordId = responseId,
            message = "Your public participation response was recorded anonymously for public display."
        )
    }

    override suspend fun createConsultation(
        actingUser: AuthenticatedUser,
        input: CreateConsultationInput
    ): ParticipationActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManagePublicParticipation(actingUser)) {
            return@withContext ParticipationActionResult.AccessDenied(
                "Only Administrators, Compliance Officers, or Department Managers may publish consultations."
            )
        }
        val cleanTitle = input.title.trim()
        val cleanSummary = input.summary.trim()
        val cleanDetails = input.fullDetails.trim()
        if (cleanTitle.length < 6 || cleanSummary.length < 10 || cleanDetails.length < 15) {
            return@withContext ParticipationActionResult.ValidationError(
                "Please provide a valid title, summary, and full consultation details."
            )
        }
        if (input.closesAtEpochDay < input.opensAtEpochDay) {
            return@withContext ParticipationActionResult.ValidationError(
                "Closing date must not precede opening date."
            )
        }

        val now = System.currentTimeMillis()
        val nextSeq = (dao.getMaxConsultationId() ?: 0L) + 1L
        val reference = String.format(Locale.US, "PART-%d-%04d", Year.now().value, nextSeq)
        val today = LocalDate.now().toEpochDay()
        val initialStatus = if (input.opensAtEpochDay > today) {
            ConsultationStatus.SCHEDULED
        } else {
            ConsultationStatus.OPEN
        }

        val id = dao.insertPublicConsultation(
            PublicConsultationEntity(
                consultationReference = reference,
                participationType = input.participationType.code,
                title = cleanTitle,
                summary = cleanSummary,
                fullDetails = cleanDetails,
                departmentName = input.departmentName.trim().ifBlank { "Administration" },
                wardOrScope = input.wardOrScope.trim().ifBlank { "All Municipal Wards" },
                meetingScheduleLabel = input.meetingScheduleLabel?.trim()?.ifBlank { null },
                status = initialStatus.code,
                allowCitizenResponses = input.allowCitizenResponses,
                opensAtEpochDay = input.opensAtEpochDay,
                closesAtEpochDay = input.closesAtEpochDay,
                createdByUserId = actingUser.userId,
                isDemonstrationData = false,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )

        ParticipationActionResult.Success(
            recordId = id,
            message = "Public participation notice $reference published."
        )
    }

    override suspend fun publishAnnouncement(
        actingUser: AuthenticatedUser,
        title: String,
        summary: String,
        body: String,
        category: String,
        departmentName: String
    ): ParticipationActionResult = withContext(Dispatchers.IO) {
        if (!ComplaintAppealPolicy.canManagePublicParticipation(actingUser)) {
            return@withContext ParticipationActionResult.AccessDenied(
                "Only Administrators, Compliance Officers, or Department Managers may publish announcements."
            )
        }
        val cleanTitle = title.trim()
        val cleanSummary = summary.trim()
        val cleanBody = body.trim()
        if (cleanTitle.length < 5 || cleanSummary.length < 10 || cleanBody.length < 15) {
            return@withContext ParticipationActionResult.ValidationError(
                "Please provide a valid announcement title, summary, and full notice."
            )
        }

        val now = System.currentTimeMillis()
        val code = "ANN-${now % 100_000_000L}"
        val dateLabel = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US))
        val id = dao.insertPublicAnnouncement(
            PublicAnnouncementEntity(
                announcementCode = code,
                title = cleanTitle,
                summary = cleanSummary,
                body = cleanBody,
                category = category.trim().ifBlank { "Municipal Governance" },
                departmentName = departmentName.trim().ifBlank { "Administration" },
                publishedDateLabel = dateLabel,
                publishedByUserId = actingUser.userId,
                isActive = true,
                isDemonstrationData = false,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )

        ParticipationActionResult.Success(
            recordId = id,
            message = "Public announcement published locally."
        )
    }

    // --- Helpers ---

    private suspend fun resolveOwnedEligibleTarget(
        userId: Long,
        sourceModule: AppealSourceModule,
        sourceRecordId: Long
    ): EligibleAppealTarget? {
        return when (sourceModule) {
            AppealSourceModule.COMPLAINT -> {
                val cmp = dao.getComplaintWithDetailsById(sourceRecordId) ?: return null
                if (cmp.complaint.citizenUserId != userId) return null
                val status = ComplaintStatus.fromCode(cmp.complaint.currentStatus)
                if (!ComplaintAppealPolicy.isComplaintAppealEligible(status)) return null
                if (cmp.resolution?.isAppealable == false) return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = cmp.complaint.complaintReference,
                    title = cmp.complaint.title,
                    originalDecision = status.displayName,
                    originalDecisionSummary = cmp.resolution?.reason ?: "Outcome: ${status.displayName}",
                    decisionDateEpochMillis = cmp.resolution?.resolvedAtEpochMillis ?: cmp.complaint.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
            AppealSourceModule.MAINTENANCE_REQUEST -> {
                val req = database.maintenanceRequestDao().getCitizenRequestWithDetailsById(sourceRecordId, userId)
                    ?: return null
                if (req.request.currentStatus !in setOf("REJECTED", "COMPLETED", "CLOSED")) return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = req.request.requestReference,
                    title = req.request.title,
                    originalDecision = req.request.currentStatus,
                    originalDecisionSummary = "Maintenance request decision: ${req.request.currentStatus}",
                    decisionDateEpochMillis = req.request.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
            AppealSourceModule.FACILITY_BOOKING -> {
                val bkg = database.facilityBookingDao().getCitizenBookingById(sourceRecordId, userId)
                    ?: return null
                if (bkg.applicationStatus !in setOf("REJECTED", "CANCELLED", "EXPIRED")) return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = bkg.bookingReference,
                    title = bkg.facilityNameSnapshot,
                    originalDecision = bkg.applicationStatus,
                    originalDecisionSummary = "Booking application status: ${bkg.applicationStatus}",
                    decisionDateEpochMillis = bkg.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
            AppealSourceModule.JOB_APPLICATION -> {
                val app = database.jobApplicationDao().getApplicationById(sourceRecordId) ?: return null
                if (app.applicantUserId != userId || app.applicationStatus != "UNSUCCESSFUL") return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = app.applicationReference,
                    title = app.vacancyTitleSnapshot,
                    originalDecision = app.applicationStatus,
                    originalDecisionSummary = "Recruitment decision: ${app.applicationStatus}",
                    decisionDateEpochMillis = app.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
            AppealSourceModule.FINANCE_PAYMENT -> {
                val pay = database.financeDao().getPaymentWithDetails(sourceRecordId) ?: return null
                if (pay.payment.payerUserId != userId || pay.payment.verificationStatus != "REJECTED") return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = pay.payment.paymentReference,
                    title = "Payment ${pay.payment.paymentReference}",
                    originalDecision = "PAYMENT_REJECTED",
                    originalDecisionSummary = pay.verifications.lastOrNull()?.reason ?: "Payment rejected.",
                    decisionDateEpochMillis = pay.payment.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
            AppealSourceModule.INVOICE -> {
                val inv = database.financeDao().getInvoiceById(sourceRecordId) ?: return null
                if (inv.citizenUserId != userId || inv.status !in setOf("ISSUED", "OVERDUE", "CANCELLED")) return null
                EligibleAppealTarget(
                    sourceModule = sourceModule,
                    sourceRecordId = sourceRecordId,
                    sourceReference = inv.invoiceNumber,
                    title = "Invoice ${inv.invoiceNumber}",
                    originalDecision = inv.status,
                    originalDecisionSummary = "Invoice status: ${inv.status}",
                    decisionDateEpochMillis = inv.updatedAtEpochMillis,
                    hasActiveAppeal = false,
                    existingAppealId = null
                )
            }
        }
    }

    private suspend fun generateUniqueComplaintReference(year: Int, startSeq: Long): String {
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "CMP-%d-%05d", year, seq)
            if (dao.getComplaintByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueAppealReference(year: Int, startSeq: Long): String {
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "APL-%d-%05d", year, seq)
            if (dao.getAppealByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun loadUserNamesMap(): Map<Long, String> =
        userDao.getAllUsersWithRoles().associate { it.user.userId to it.user.fullName }

    private suspend fun notifyUserLocally(
        recipientUserId: Long,
        category: NotificationCategory,
        title: String,
        message: String,
        priority: NotificationPriority,
        relatedEntityType: String,
        relatedEntityId: Long,
        now: Long
    ) {
        val pref = notificationDao.getPreference(recipientUserId, category.code)
        val allow = when {
            pref == null -> true
            !pref.inAppEnabled -> false
            pref.urgentOnly && priority != NotificationPriority.URGENT -> false
            else -> true
        }
        if (!allow) return

        val notificationId = notificationDao.insertNotification(
            NotificationEntity(
                recipientUserId = recipientUserId,
                categoryCode = category.code,
                title = title,
                message = message,
                priority = priority.code,
                relatedEntityType = relatedEntityType,
                relatedEntityId = relatedEntityId,
                actionLabel = "Open",
                isDemonstrationData = false,
                createdAtEpochMillis = now
            )
        )
        notificationDao.upsertReadState(
            NotificationReadStateEntity(
                notificationId = notificationId,
                userId = recipientUserId,
                isRead = false,
                readAtEpochMillis = null,
                isArchived = false,
                updatedAtEpochMillis = now
            )
        )
    }

    private fun ComplaintWithDetails.toSummary(): ComplaintSummary =
        ComplaintSummary(
            complaintId = complaint.complaintId,
            complaintReference = complaint.complaintReference,
            citizenUserId = complaint.citizenUserId,
            citizenDisplayName = citizenUser?.fullName ?: "Citizen #${complaint.citizenUserId}",
            category = ComplaintCategoryCode.fromCode(category.categoryCode),
            categoryDisplayName = category.displayName,
            title = complaint.title,
            relatedReference = complaint.relatedReference,
            locationDescription = complaint.locationDescription,
            municipalWard = complaint.municipalWard,
            currentStatus = ComplaintStatus.fromCode(complaint.currentStatus),
            assignedDepartmentName = assignedDepartment?.name,
            assignedOfficerName = assignedOfficer?.fullName,
            isEscalated = complaint.isEscalated,
            isDemonstrationData = complaint.isDemonstrationData,
            submittedAtEpochMillis = complaint.submittedAtEpochMillis,
            updatedAtEpochMillis = complaint.updatedAtEpochMillis
        )

    private fun ComplaintWithDetails.toDetail(
        actingUser: AuthenticatedUser,
        userNames: Map<Long, String>,
        departments: Map<Long, DepartmentEntity>,
        existingAppealId: Long?
    ): ComplaintDetail {
        val canViewInternal = ComplaintAppealPolicy.canViewInternalInvestigations(actingUser)
        val canManage = ComplaintAppealPolicy.canManageComplaints(actingUser)
        val status = ComplaintStatus.fromCode(complaint.currentStatus)
        val isOwner = actingUser.userId == complaint.citizenUserId

        val visibleHistory = statusHistory
            .filter { canViewInternal || it.isCitizenVisible }
            .sortedByDescending { it.changedAtEpochMillis }
            .map { entry ->
                ComplaintStatusHistoryItem(
                    statusHistoryId = entry.statusHistoryId,
                    previousStatus = entry.previousStatus?.let { ComplaintStatus.fromCode(it) },
                    newStatus = ComplaintStatus.fromCode(entry.newStatus),
                    changedByName = userNames[entry.changedByUserId] ?: "Municipal Officer",
                    reason = entry.reason,
                    isCitizenVisible = entry.isCitizenVisible,
                    changedAtEpochMillis = entry.changedAtEpochMillis
                )
            }

        // Strict citizen privacy: internal investigations NEVER leave repository when !canViewInternal.
        val mappedInvestigations = if (canViewInternal) {
            investigations
                .sortedByDescending { it.recordedAtEpochMillis }
                .map { inv ->
                    ComplaintInvestigationItem(
                        investigationId = inv.investigationId,
                        investigatorUserId = inv.investigatorUserId,
                        investigatorName = userNames[inv.investigatorUserId] ?: "Investigating Officer",
                        findingSummary = inv.findingSummary,
                        internalNotes = inv.internalNotes,
                        evidenceReviewedSummary = inv.evidenceReviewedSummary,
                        recommendedAction = inv.recommendedAction,
                        recordedAtEpochMillis = inv.recordedAtEpochMillis
                    )
                }
        } else {
            emptyList()
        }

        return ComplaintDetail(
            summary = toSummary(),
            description = complaint.description,
            relatedEntityType = complaint.relatedEntityType,
            relatedEntityId = complaint.relatedEntityId,
            escalationReason = complaint.escalationReason,
            informationRequestPrompt = complaint.informationRequestPrompt,
            citizenReplyText = complaint.citizenReplyText,
            attachments = attachments
                .sortedByDescending { it.uploadedAtEpochMillis }
                .map { att ->
                    ComplaintAttachmentItem(
                        attachmentId = att.attachmentId,
                        fileName = att.fileName,
                        relativeStoragePath = att.relativeStoragePath,
                        mimeType = att.mimeType,
                        fileSizeBytes = att.fileSizeBytes,
                        attachmentStage = att.attachmentStage,
                        notes = att.notes,
                        uploadedAtEpochMillis = att.uploadedAtEpochMillis
                    )
                },
            assignments = assignments
                .sortedByDescending { it.assignedAtEpochMillis }
                .map { asg ->
                    ComplaintAssignmentItem(
                        assignmentId = asg.assignmentId,
                        departmentId = asg.departmentId,
                        departmentName = departments[asg.departmentId]?.name ?: "Department #${asg.departmentId}",
                        assignedOfficerUserId = asg.assignedOfficerUserId,
                        assignedOfficerName = asg.assignedOfficerUserId?.let { userNames[it] ?: "Officer #$it" },
                        assignedByUserId = asg.assignedByUserId,
                        assignedByName = userNames[asg.assignedByUserId] ?: "Officer #${asg.assignedByUserId}",
                        assignmentReason = asg.assignmentReason,
                        isCurrent = asg.isCurrent,
                        assignedAtEpochMillis = asg.assignedAtEpochMillis
                    )
                },
            statusHistory = visibleHistory,
            investigations = mappedInvestigations,
            resolution = resolution?.let { res ->
                ComplaintResolutionItem(
                    resolutionId = res.resolutionId,
                    resolvedByName = userNames[res.resolvedByUserId] ?: "Municipal Officer",
                    outcomeStatus = ComplaintStatus.fromCode(res.outcomeStatus),
                    resolutionSummary = res.resolutionSummary,
                    reason = res.reason,
                    correctiveAction = res.correctiveAction,
                    isAppealable = res.isAppealable,
                    resolvedAtEpochMillis = res.resolvedAtEpochMillis
                )
            },
            canViewInternalNotes = canViewInternal,
            canManageComplaint = canManage,
            canReplyToInfoRequest = isOwner && status == ComplaintStatus.INFORMATION_REQUIRED,
            canAppeal = isOwner &&
                ComplaintAppealPolicy.isComplaintAppealEligible(status) &&
                (resolution?.isAppealable ?: true) &&
                existingAppealId == null,
            existingAppealId = existingAppealId
        )
    }

    private fun AppealWithDetails.toSummary(): AppealSummary =
        AppealSummary(
            appealId = appeal.appealId,
            appealReference = appeal.appealReference,
            appellantUserId = appeal.appellantUserId,
            appellantDisplayName = appellantUser?.fullName ?: "User #${appeal.appellantUserId}",
            sourceModule = AppealSourceModule.fromCode(appeal.sourceModule),
            sourceRecordId = appeal.sourceRecordId,
            sourceReference = appeal.sourceReference,
            originalDecision = appeal.originalDecision,
            currentStatus = AppealStatus.fromCode(appeal.currentStatus),
            assignedReviewerName = assignedReviewer?.fullName,
            finalOutcome = appeal.finalOutcome,
            isDemonstrationData = appeal.isDemonstrationData,
            submittedAtEpochMillis = appeal.submittedAtEpochMillis,
            updatedAtEpochMillis = appeal.updatedAtEpochMillis
        )

    private fun AppealWithDetails.toDetail(
        actingUser: AuthenticatedUser,
        userNames: Map<Long, String>
    ): AppealDetail =
        AppealDetail(
            summary = toSummary(),
            originalDecisionSummary = appeal.originalDecisionSummary,
            appealReason = appeal.appealReason,
            requestedOutcome = appeal.requestedOutcome,
            finalOutcomeReason = appeal.finalOutcomeReason,
            evidence = evidence.sortedByDescending { it.uploadedAtEpochMillis }.map { ev ->
                AppealEvidenceItem(
                    evidenceId = ev.evidenceId,
                    fileName = ev.fileName,
                    relativeStoragePath = ev.relativeStoragePath,
                    mimeType = ev.mimeType,
                    fileSizeBytes = ev.fileSizeBytes,
                    notes = ev.notes,
                    uploadedAtEpochMillis = ev.uploadedAtEpochMillis
                )
            },
            decisions = decisions.sortedByDescending { it.decidedAtEpochMillis }.map { dec ->
                AppealDecisionItem(
                    decisionId = dec.decisionId,
                    reviewerUserId = dec.reviewerUserId,
                    reviewerName = userNames[dec.reviewerUserId] ?: "Appeal Reviewer",
                    previousStatus = dec.previousStatus?.let { AppealStatus.fromCode(it) },
                    newStatus = AppealStatus.fromCode(dec.newStatus),
                    decisionOutcome = dec.decisionOutcome,
                    decisionReason = dec.decisionReason,
                    remedialInstructions = dec.remedialInstructions,
                    decidedAtEpochMillis = dec.decidedAtEpochMillis
                )
            },
            canReviewAppeal = ComplaintAppealPolicy.canDecideAppeal(actingUser, appeal.appellantUserId)
        )

    private fun PublicAnnouncementEntity.toDomain(): PublicAnnouncementRecord =
        PublicAnnouncementRecord(
            announcementId = announcementId,
            announcementCode = announcementCode,
            title = title,
            summary = summary,
            body = body,
            category = category,
            departmentName = departmentName,
            publishedDateLabel = publishedDateLabel,
            isActive = isActive,
            isDemonstrationData = isDemonstrationData,
            createdAtEpochMillis = createdAtEpochMillis
        )

    private fun ConsultationWithResponses.toDomain(
        actingUserId: Long?,
        todayEpochDay: Long
    ): PublicConsultationDetail {
        val parsedStatus = ConsultationStatus.fromCode(consultation.status)
        val accepting = ComplaintAppealPolicy.isConsultationAcceptingResponses(
            status = parsedStatus,
            allowCitizenResponses = consultation.allowCitizenResponses,
            todayEpochDay = todayEpochDay,
            opensAtEpochDay = consultation.opensAtEpochDay,
            closesAtEpochDay = consultation.closesAtEpochDay
        )
        val publicResponses = responses
            .sortedByDescending { it.submittedAtEpochMillis }
            .map { resp ->
                val isOwn = actingUserId != null && resp.respondentUserId == actingUserId
                ConsultationResponsePublicView(
                    responseId = resp.responseId,
                    consultationId = resp.consultationId,
                    stance = ConsultationStance.fromCode(resp.stanceOrRating),
                    subject = resp.subject,
                    responseText = resp.responseText,
                    wardLabel = resp.wardLabel,
                    respondentLabel = ComplaintAppealPolicy.sanitizeConsultationResponseLabel(isOwn),
                    isOwnResponse = isOwn,
                    isDemonstrationData = resp.isDemonstrationData,
                    submittedAtEpochMillis = resp.submittedAtEpochMillis
                )
            }
        val breakdown = ConsultationStance.entries.associateWith { stance ->
            publicResponses.count { it.stance == stance }
        }
        return PublicConsultationDetail(
            consultationId = consultation.consultationId,
            consultationReference = consultation.consultationReference,
            participationType = ParticipationType.fromCode(consultation.participationType),
            title = consultation.title,
            summary = consultation.summary,
            fullDetails = consultation.fullDetails,
            departmentName = consultation.departmentName,
            wardOrScope = consultation.wardOrScope,
            meetingScheduleLabel = consultation.meetingScheduleLabel,
            status = parsedStatus,
            allowCitizenResponses = consultation.allowCitizenResponses,
            isAcceptingResponses = accepting,
            opensAtEpochDay = consultation.opensAtEpochDay,
            closesAtEpochDay = consultation.closesAtEpochDay,
            responseCount = publicResponses.size,
            stanceBreakdown = breakdown,
            responses = publicResponses,
            isDemonstrationData = consultation.isDemonstrationData
        )
    }
}
