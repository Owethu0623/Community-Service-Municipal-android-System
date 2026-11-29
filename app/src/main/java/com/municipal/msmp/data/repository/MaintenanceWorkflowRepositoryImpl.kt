package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.AssignmentReassignmentRequestEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.MaintenanceChecklistResponseEntity
import com.municipal.msmp.data.local.entity.MaintenanceEvidenceEntity
import com.municipal.msmp.data.local.entity.MaintenanceMaterialEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestCommentEntity
import com.municipal.msmp.data.local.entity.MaintenanceUpdateEntity
import com.municipal.msmp.data.local.entity.MaintenanceWorkNoteEntity
import com.municipal.msmp.data.local.entity.OperationalNotificationEntity
import com.municipal.msmp.data.local.entity.RequestAssignmentEntity
import com.municipal.msmp.data.local.entity.RequestPriorityHistoryEntity
import com.municipal.msmp.data.local.entity.RequestReviewEntity
import com.municipal.msmp.data.local.entity.RequestStatusHistoryEntity
import com.municipal.msmp.data.local.entity.CompletionVerificationEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.relation.EmployeeProfileWithSkills
import com.municipal.msmp.data.local.relation.MaintenanceOperationalRequestWithDetails
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.ChecklistResponseRecord
import com.municipal.msmp.domain.model.CompletionChecklistItem
import com.municipal.msmp.domain.model.CompletionSubmissionInput
import com.municipal.msmp.domain.model.CompletionVerificationRecord
import com.municipal.msmp.domain.model.DepartmentSummary
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeSkillSummary
import com.municipal.msmp.domain.model.EvidenceType
import com.municipal.msmp.domain.model.HoldReason
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.MaintenanceAttachment
import com.municipal.msmp.domain.model.MaintenanceCategory
import com.municipal.msmp.domain.model.MaintenanceEvidenceRecord
import com.municipal.msmp.domain.model.MaintenanceMaterialRecord
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceRequestComment
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.MaintenanceUpdateRecord
import com.municipal.msmp.domain.model.MaintenanceWorkNoteRecord
import com.municipal.msmp.domain.model.OperationalMaintenanceRequestDetail
import com.municipal.msmp.domain.model.OperationalNotificationRecord
import com.municipal.msmp.domain.model.ReassignmentReason
import com.municipal.msmp.domain.model.ReassignmentRequestRecord
import com.municipal.msmp.domain.model.RequestAssignmentRecord
import com.municipal.msmp.domain.model.RequestLocation
import com.municipal.msmp.domain.model.RequestPriorityHistoryItem
import com.municipal.msmp.domain.model.RequestReviewRecord
import com.municipal.msmp.domain.model.RequestStatusHistoryItem
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.StagedPhotoDraft
import com.municipal.msmp.domain.model.TechnicianProfileSummary
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VerificationDecision
import com.municipal.msmp.domain.model.WorkNoteCategory
import com.municipal.msmp.domain.model.WorkflowActionResult
import com.municipal.msmp.domain.repository.MaintenanceWorkflowRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed operational workflow repository for Module 2 employee processing:
 * Administrative review/triage, Technician assignment, Technician field execution,
 * and independent Supervisor completion verification.
 */
class MaintenanceWorkflowRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : MaintenanceWorkflowRepository {

    override fun observeAllOperationalRequests(): Flow<List<OperationalMaintenanceRequestDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.maintenanceRequestDao()
                .observeAllRequestsOperational()
                .map { rows ->
                    val context = buildLookupContext()
                    rows.map { it.toOperationalDomain(context) }
                }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeOperationalRequestById(
        requestId: Long
    ): Flow<OperationalMaintenanceRequestDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.maintenanceRequestDao()
                .observeOperationalRequestById(requestId)
                .map { row ->
                    row?.let {
                        val context = buildLookupContext()
                        it.toOperationalDomain(context)
                    }
                }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeTechnicianAssignedRequests(
        technicianUserId: Long
    ): Flow<List<OperationalMaintenanceRequestDetail>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.maintenanceRequestDao()
                .observeOperationalRequestsForTechnician(technicianUserId)
                .map { rows ->
                    val context = buildLookupContext()
                    rows.map { it.toOperationalDomain(context) }
                }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveDepartments(): Flow<List<DepartmentSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.departmentDao()
                .observeActiveDepartments()
                .map { entities ->
                    entities.map {
                        DepartmentSummary(
                            departmentId = it.departmentId,
                            departmentCode = it.departmentCode,
                            name = it.name,
                            description = it.description,
                            isActive = it.isActive
                        )
                    }
                }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun getActiveDepartments(): List<DepartmentSummary> =
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
            database.departmentDao().getActiveDepartments().map {
                DepartmentSummary(
                    departmentId = it.departmentId,
                    departmentCode = it.departmentCode,
                    name = it.name,
                    description = it.description,
                    isActive = it.isActive
                )
            }
        }

    override fun observeTechnicians(): Flow<List<TechnicianProfileSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.employeeProfileDao().observeAllEmployeeProfilesWithSkills(),
                database.maintenanceRequestDao().observeAllRequestsOperational()
            ) { profiles, requests ->
                val activeWorkloadByTech = requests
                    .asSequence()
                    .filter { !MaintenanceRequestStatus.fromCode(it.request.currentStatus).isTerminal }
                    .mapNotNull { it.request.assignedTechnicianUserId }
                    .groupingBy { it }
                    .eachCount()

                profiles
                    .filter { profileWithSkills ->
                        profileWithSkills.user != null &&
                            profileWithSkills.roles.any {
                                UserRoleType.fromCode(it.roleCode) == UserRoleType.TECHNICIAN
                            }
                    }
                    .mapNotNull { item ->
                        item.toTechnicianSummary(
                            activeWorkload = item.user?.let { activeWorkloadByTech[it.userId] } ?: 0
                        )
                    }
                    .sortedWith(compareBy({ !it.isEligibleForAssignment }, { it.activeWorkloadCount }, { it.fullName }))
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeCompletionChecklist(): Flow<List<CompletionChecklistItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.maintenanceCompletionChecklistDao()
                .observeActiveChecklistItems()
                .map { items ->
                    items.map {
                        CompletionChecklistItem(
                            checklistItemId = it.checklistItemId,
                            itemCode = it.itemCode,
                            title = it.title,
                            description = it.description,
                            isMandatory = it.isMandatory,
                            displayOrder = it.displayOrder
                        )
                    }
                }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeOperationalNotifications(
        userId: Long
    ): Flow<List<OperationalNotificationRecord>> =
        database.operationalNotificationDao()
            .observeNotificationsForUser(userId)
            .map { rows ->
                rows.map {
                    OperationalNotificationRecord(
                        notificationId = it.notificationId,
                        recipientUserId = it.recipientUserId,
                        maintenanceRequestId = it.maintenanceRequestId,
                        title = it.title,
                        message = it.message,
                        notificationType = it.notificationType,
                        isRead = it.isRead,
                        createdAtEpochMillis = it.createdAtEpochMillis
                    )
                }
            }
            .flowOn(Dispatchers.IO)

    override suspend fun markNotificationRead(notificationId: Long, userId: Long) =
        withContext(Dispatchers.IO) {
            database.operationalNotificationDao().markAsRead(notificationId, userId)
        }

    override suspend fun markAllNotificationsRead(userId: Long) =
        withContext(Dispatchers.IO) {
            database.operationalNotificationDao().markAllAsRead(userId)
        }

    override suspend fun reviewRequest(
        requestId: Long,
        adminUserId: Long,
        decision: ReviewDecision,
        citizenFacingExplanation: String?,
        internalNotes: String?,
        duplicateOfRequestId: Long?
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(adminUserId, setOf(UserRoleType.ADMINISTRATOR))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal) {
            return@withContext WorkflowActionResult.Failure(
                "Terminal requests (${currentStatus.citizenLabel}) cannot undergo intake review."
            )
        }

        val cleanExplanation = citizenFacingExplanation?.trim()?.takeIf { it.isNotEmpty() }
        val cleanInternal = internalNotes?.trim()?.takeIf { it.isNotEmpty() }

        when (decision) {
            ReviewDecision.REJECT -> {
                if (cleanExplanation == null || cleanExplanation.length < 5) {
                    return@withContext WorkflowActionResult.Failure(
                        "A citizen-facing explanation (at least 5 characters) is required when rejecting a request."
                    )
                }
            }

            ReviewDecision.REQUEST_INFO -> {
                if (cleanExplanation == null || cleanExplanation.length < 5) {
                    return@withContext WorkflowActionResult.Failure(
                        "Please specify what additional information is needed from the citizen."
                    )
                }
            }

            ReviewDecision.MARK_DUPLICATE -> {
                if (duplicateOfRequestId == null || duplicateOfRequestId == requestId) {
                    return@withContext WorkflowActionResult.Failure(
                        "Select a distinct existing maintenance request as the original ticket."
                    )
                }
            }

            ReviewDecision.APPROVE -> Unit
        }

        val duplicateTarget = if (decision == ReviewDecision.MARK_DUPLICATE && duplicateOfRequestId != null) {
            database.maintenanceRequestDao().getRequestById(duplicateOfRequestId)
                ?: return@withContext WorkflowActionResult.Failure(
                    "Selected original request for duplicate linking could not be found."
                )
        } else {
            null
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            val nextStatus = when (decision) {
                ReviewDecision.APPROVE -> MaintenanceRequestStatus.APPROVED
                ReviewDecision.REJECT -> MaintenanceRequestStatus.REJECTED
                ReviewDecision.REQUEST_INFO -> MaintenanceRequestStatus.INFORMATION_REQUIRED
                ReviewDecision.MARK_DUPLICATE -> MaintenanceRequestStatus.CLOSED
            }

            database.requestReviewDao().insertReview(
                RequestReviewEntity(
                    maintenanceRequestId = requestId,
                    reviewedByUserId = adminUserId,
                    reviewDecision = decision.code,
                    citizenFacingExplanation = cleanExplanation,
                    internalNotes = cleanInternal,
                    duplicateOfRequestId = duplicateTarget?.requestId,
                    reviewedAtEpochMillis = now
                )
            )

            if (decision == ReviewDecision.MARK_DUPLICATE && duplicateTarget != null) {
                database.maintenanceRequestDao().markRequestAsDuplicate(
                    requestId = requestId,
                    originalRequestId = duplicateTarget.requestId,
                    newStatus = nextStatus.code,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = now
                )
                database.requestAssignmentDao().closeActiveAssignmentsForRequest(
                    maintenanceRequestId = requestId,
                    newStatus = "CANCELLED_DUPLICATE",
                    endedAtEpochMillis = now
                )
            } else {
                val closedAt = if (nextStatus.isTerminal) now else null
                database.maintenanceRequestDao().updateRequestStatus(
                    requestId = requestId,
                    newStatus = nextStatus.code,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = closedAt
                )
                if (nextStatus.isTerminal) {
                    database.requestAssignmentDao().closeActiveAssignmentsForRequest(
                        maintenanceRequestId = requestId,
                        newStatus = "CANCELLED",
                        endedAtEpochMillis = now
                    )
                }
            }

            val historyReason = when (decision) {
                ReviewDecision.APPROVE ->
                    cleanExplanation?.let { "Approved by administration: $it" }
                        ?: "Approved by municipal administration for operational dispatch."
                ReviewDecision.REJECT ->
                    "Rejected by administration: $cleanExplanation"
                ReviewDecision.REQUEST_INFO ->
                    "Additional information requested: $cleanExplanation"
                ReviewDecision.MARK_DUPLICATE ->
                    "Linked as duplicate of ${duplicateTarget?.requestReference}: ${cleanExplanation ?: "Tracked under original ticket."}"
            }

            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = nextStatus.code,
                    changedByUserId = adminUserId,
                    changeReason = historyReason,
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )

            if (cleanExplanation != null && decision != ReviewDecision.APPROVE) {
                database.maintenanceRequestCommentDao().insertComment(
                    MaintenanceRequestCommentEntity(
                        maintenanceRequestId = requestId,
                        authorUserId = adminUserId,
                        commentText = cleanExplanation,
                        commentVisibility = MaintenanceRequestCommentEntity.VISIBILITY_CITIZEN_PUBLIC,
                        createdAtEpochMillis = now
                    )
                )
            }

            if (cleanInternal != null) {
                database.maintenanceRequestCommentDao().insertComment(
                    MaintenanceRequestCommentEntity(
                        maintenanceRequestId = requestId,
                        authorUserId = adminUserId,
                        commentText = cleanInternal,
                        commentVisibility = MaintenanceRequestCommentEntity.VISIBILITY_INTERNAL_ADMIN,
                        createdAtEpochMillis = now
                    )
                )
            }

            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = adminUserId,
                actionType = when (decision) {
                    ReviewDecision.APPROVE -> AuditActionType.APPROVAL_DECISION
                    ReviewDecision.REJECT -> AuditActionType.REJECTION_DECISION
                    else -> AuditActionType.RECORD_UPDATED
                },
                moduleCode = "MOD_02_MAINTENANCE",
                recordReference = request.requestReference,
                summary = "Maintenance request ${request.requestReference} intake decision: ${decision.code}.",
                details = historyReason,
                targetUserId = request.citizenUserId,
                timestampEpochMillis = now
            )
        }

        WorkflowActionResult.Success(
            when (decision) {
                ReviewDecision.APPROVE -> "Request ${request.requestReference} approved."
                ReviewDecision.REJECT -> "Request ${request.requestReference} rejected with explanation."
                ReviewDecision.REQUEST_INFO -> "Requested additional information for ${request.requestReference}."
                ReviewDecision.MARK_DUPLICATE ->
                    "Linked ${request.requestReference} as duplicate of ${duplicateTarget?.requestReference}."
            }
        )
    }

    override suspend fun assignOrUpdatePriority(
        requestId: Long,
        adminUserId: Long,
        newPriority: MaintenancePriority,
        reason: String,
        slaDeadlineEpochMillis: Long?
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(adminUserId, setOf(UserRoleType.ADMINISTRATOR))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanReason = reason.trim()
        if (cleanReason.length < 3) {
            return@withContext WorkflowActionResult.Failure(
                "Please provide a brief reason for setting or changing priority."
            )
        }

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        if (MaintenanceRequestStatus.fromCode(request.currentStatus).isTerminal) {
            return@withContext WorkflowActionResult.Failure("Cannot change priority of a closed request.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.maintenanceRequestDao().updateRequestPriority(
                requestId = requestId,
                priority = newPriority.code,
                updatedAtEpochMillis = now
            )
            if (slaDeadlineEpochMillis != null) {
                database.maintenanceRequestDao().updateSlaDeadline(
                    requestId = requestId,
                    slaDeadlineEpochMillis = slaDeadlineEpochMillis,
                    updatedAtEpochMillis = now
                )
            }
            database.requestPriorityHistoryDao().insertPriorityHistory(
                RequestPriorityHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousPriority = request.currentPriority,
                    newPriority = newPriority.code,
                    changedByUserId = adminUserId,
                    changeReason = cleanReason,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success(
            "Priority set to ${newPriority.displayName} for ${request.requestReference}."
        )
    }

    override suspend fun assignOrUpdateDepartment(
        requestId: Long,
        adminUserId: Long,
        departmentId: Long,
        reason: String
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(adminUserId, setOf(UserRoleType.ADMINISTRATOR))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanReason = reason.trim()
        if (cleanReason.length < 3) {
            return@withContext WorkflowActionResult.Failure(
                "Please provide a brief reason for department assignment."
            )
        }

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal) {
            return@withContext WorkflowActionResult.Failure("Cannot assign department to a closed request.")
        }

        val department = database.departmentDao().getDepartmentById(departmentId)
        if (department == null || !department.isActive) {
            return@withContext WorkflowActionResult.Failure("Selected municipal department is unavailable.")
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.maintenanceRequestDao().updateAssignedDepartment(
                requestId = requestId,
                departmentId = department.departmentId,
                departmentName = department.name,
                updatedAtEpochMillis = now
            )
            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = currentStatus.code,
                    changedByUserId = adminUserId,
                    changeReason = "Assigned to ${department.name} department: $cleanReason",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success(
            "Assigned ${request.requestReference} to ${department.name}."
        )
    }

    override suspend fun assignTechnician(
        requestId: Long,
        actorUserId: Long,
        technicianUserId: Long,
        assignmentNotes: String?
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(
            actorUserId,
            setOf(UserRoleType.ADMINISTRATOR, UserRoleType.SUPERVISOR)
        )
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal) {
            return@withContext WorkflowActionResult.Failure(
                "Cannot assign technician to a ${currentStatus.citizenLabel.lowercase()} request."
            )
        }
        if (currentStatus == MaintenanceRequestStatus.SUBMITTED ||
            currentStatus == MaintenanceRequestStatus.INFORMATION_REQUIRED
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Request must pass administrative intake review (Approved) before technician assignment."
            )
        }

        val techProfile = database.employeeProfileDao().getEmployeeProfileWithSkillsByUserId(technicianUserId)
            ?: return@withContext WorkflowActionResult.Failure(
                "Selected employee does not have an active technician profile."
            )
        val techUser = techProfile.user
            ?: return@withContext WorkflowActionResult.Failure(
                "Selected technician employee profile is not linked to an active user account."
            )
        val hasTechRole = techProfile.roles.any {
            UserRoleType.fromCode(it.roleCode) == UserRoleType.TECHNICIAN
        }
        if (!hasTechRole) {
            return@withContext WorkflowActionResult.Failure(
                "Only users with the Technician role can be assigned field maintenance jobs."
            )
        }
        if (!techUser.isActive ||
            AccountStatus.fromCode(techUser.accountStatus) != AccountStatus.ACTIVE ||
            !techProfile.profile.employmentStatus.equals("ACTIVE", ignoreCase = true)
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Inactive, suspended, or on-leave employees cannot be assigned maintenance requests."
            )
        }

        val now = System.currentTimeMillis()
        val cleanNotes = assignmentNotes?.trim()?.takeIf { it.isNotEmpty() }
        val resolvedDepartmentId = request.assignedDepartmentId ?: techProfile.profile.departmentId
        val publicLabel = "Municipal Field Technician (${techProfile.profile.employeeNumber})"

        database.withTransaction {
            val previousAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
            if (previousAssignment != null) {
                database.requestAssignmentDao().closeActiveAssignmentsForRequest(
                    maintenanceRequestId = requestId,
                    newStatus = "REASSIGNED",
                    endedAtEpochMillis = now
                )
            }

            database.assignmentReassignmentRequestDao().resolvePendingForRequest(
                maintenanceRequestId = requestId,
                requestStatus = "APPROVED",
                reviewedByUserId = actorUserId,
                reviewNotes = cleanNotes ?: "Reassigned by authorised operations staff.",
                reviewedAtEpochMillis = now
            )

            database.requestAssignmentDao().insertAssignment(
                RequestAssignmentEntity(
                    maintenanceRequestId = requestId,
                    departmentId = resolvedDepartmentId,
                    technicianUserId = technicianUserId,
                    assignedByUserId = actorUserId,
                    assignmentStatus = MaintenanceRequestStatus.ASSIGNED.code,
                    assignmentNotes = cleanNotes,
                    isActiveAssignment = true,
                    assignedAtEpochMillis = now
                )
            )

            database.maintenanceRequestDao().updateTechnicianAssignmentOnRequest(
                requestId = requestId,
                technicianUserId = technicianUserId,
                publicLabel = publicLabel,
                newStatus = MaintenanceRequestStatus.ASSIGNED.code,
                updatedAtEpochMillis = now
            )

            if (request.assignedDepartmentId == null && techProfile.department != null) {
                database.maintenanceRequestDao().updateAssignedDepartment(
                    requestId = requestId,
                    departmentId = techProfile.department.departmentId,
                    departmentName = techProfile.department.name,
                    updatedAtEpochMillis = now
                )
            }

            val reasonText = if (previousAssignment != null) {
                "Work order reassigned to field technician (${techProfile.profile.employeeNumber})."
            } else {
                "Field technician (${techProfile.profile.employeeNumber}) assigned to work order."
            }

            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = MaintenanceRequestStatus.ASSIGNED.code,
                    changedByUserId = actorUserId,
                    changeReason = reasonText,
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )

            database.operationalNotificationDao().insertNotification(
                OperationalNotificationEntity(
                    recipientUserId = technicianUserId,
                    maintenanceRequestId = requestId,
                    title = "New Maintenance Job Assigned",
                    message = "${request.requestReference}: ${request.title}" +
                        (cleanNotes?.let { " · Note: $it" } ?: ""),
                    notificationType = "JOB_ASSIGNED",
                    isRead = false,
                    createdAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success(
            "Assigned ${request.requestReference} to ${techUser.fullName}."
        )
    }

    override suspend fun updateTechnicianProfile(
        actorUserId: Long,
        technicianUserId: Long,
        departmentId: Long?,
        employmentStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        skillCategoryIds: List<Long>
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(
            actorUserId,
            setOf(UserRoleType.ADMINISTRATOR, UserRoleType.SUPERVISOR)
        )
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val profileWithSkills = database.employeeProfileDao().getEmployeeProfileWithSkillsByUserId(technicianUserId)
            ?: return@withContext WorkflowActionResult.Failure("Technician profile not found.")
        val techUserName = profileWithSkills.user?.fullName?.ifBlank { profileWithSkills.profile.fullName }
            ?: profileWithSkills.profile.fullName
        val categoriesById = database.maintenanceCategoryDao().getActiveCategories().associateBy { it.categoryId }
        val now = System.currentTimeMillis()

        database.withTransaction {
            database.employeeProfileDao().updateEmployeeOperationalProfile(
                employeeProfileId = profileWithSkills.profile.employeeProfileId,
                departmentId = departmentId,
                employmentStatus = employmentStatus.code,
                isFieldAvailable = isFieldAvailable && employmentStatus == EmployeeEmploymentStatus.ACTIVE,
                updatedAtEpochMillis = now
            )

            database.employeeSkillDao().deleteCategoryMappedSkillsForProfile(profileWithSkills.profile.employeeProfileId)
            val newSkills = skillCategoryIds.distinct().mapNotNull { catId ->
                val category = categoriesById[catId] ?: return@mapNotNull null
                EmployeeSkillEntity(
                    employeeProfileId = profileWithSkills.profile.employeeProfileId,
                    skillCode = category.categoryCode,
                    skillName = category.name,
                    categoryId = category.categoryId,
                    proficiencyLevel = "CERTIFIED",
                    verifiedAtEpochMillis = now
                )
            }
            if (newSkills.isNotEmpty()) {
                database.employeeSkillDao().insertSkills(newSkills)
            }
        }

        WorkflowActionResult.Success(
            "Updated operational profile for $techUserName."
        )
    }

    override suspend fun acknowledgeAssignment(
        requestId: Long,
        technicianUserId: Long
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can acknowledge this job."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus != MaintenanceRequestStatus.ASSIGNED &&
            currentStatus != MaintenanceRequestStatus.RETURNED_FOR_REWORK
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Assignment is already in ${currentStatus.citizenLabel} state."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.requestAssignmentDao().updateAssignmentLifecycle(
                assignmentId = activeAssignment.assignmentId,
                status = MaintenanceRequestStatus.ACKNOWLEDGED.code,
                acknowledgedAt = now,
                startedAt = null,
                completedSubmittedAt = null,
                endedAt = null
            )
            database.maintenanceRequestDao().updateRequestStatus(
                requestId = requestId,
                newStatus = MaintenanceRequestStatus.ACKNOWLEDGED.code,
                updatedAtEpochMillis = now,
                closedAtEpochMillis = null
            )
            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = MaintenanceRequestStatus.ACKNOWLEDGED.code,
                    changedByUserId = technicianUserId,
                    changeReason = "Assigned technician acknowledged the maintenance work order.",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success("Acknowledged ${request.requestReference}.")
    }

    override suspend fun startWork(
        requestId: Long,
        technicianUserId: Long
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can start work on this job."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus !in setOf(
                MaintenanceRequestStatus.ASSIGNED,
                MaintenanceRequestStatus.ACKNOWLEDGED,
                MaintenanceRequestStatus.ON_HOLD,
                MaintenanceRequestStatus.RETURNED_FOR_REWORK
            )
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Cannot start field work while status is ${currentStatus.citizenLabel}."
            )
        }

        val now = System.currentTimeMillis()
        val reasonText = when (currentStatus) {
            MaintenanceRequestStatus.ON_HOLD -> "Field technician resumed work from On Hold status."
            MaintenanceRequestStatus.RETURNED_FOR_REWORK -> "Field technician started remedial rework."
            else -> "Field maintenance work started on site."
        }

        database.withTransaction {
            database.requestAssignmentDao().updateAssignmentLifecycle(
                assignmentId = activeAssignment.assignmentId,
                status = MaintenanceRequestStatus.IN_PROGRESS.code,
                acknowledgedAt = activeAssignment.acknowledgedAtEpochMillis ?: now,
                startedAt = activeAssignment.startedAtEpochMillis ?: now,
                completedSubmittedAt = null,
                endedAt = null
            )
            database.maintenanceRequestDao().updateRequestStatus(
                requestId = requestId,
                newStatus = MaintenanceRequestStatus.IN_PROGRESS.code,
                updatedAtEpochMillis = now,
                closedAtEpochMillis = null
            )
            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = MaintenanceRequestStatus.IN_PROGRESS.code,
                    changedByUserId = technicianUserId,
                    changeReason = reasonText,
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success("Work started on ${request.requestReference}.")
    }

    override suspend fun recordProgressUpdate(
        requestId: Long,
        technicianUserId: Long,
        progressDescription: String,
        workStatus: MaintenanceRequestStatus,
        percentageCompleted: Int,
        isCitizenVisible: Boolean,
        duringWorkPhotos: List<StagedPhotoDraft>
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanDescription = progressDescription.trim()
        if (cleanDescription.length < 5) {
            return@withContext WorkflowActionResult.Failure(
                "Please enter a progress description (at least 5 characters)."
            )
        }

        if (workStatus !in setOf(
                MaintenanceRequestStatus.ACKNOWLEDGED,
                MaintenanceRequestStatus.IN_PROGRESS,
                MaintenanceRequestStatus.ON_HOLD
            )
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Field progress updates must use Acknowledged, In Progress, or On Hold status."
            )
        }

        val photoError = validatePhotos(duringWorkPhotos)
        if (photoError != null) return@withContext WorkflowActionResult.Failure(photoError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can record progress updates."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal || currentStatus == MaintenanceRequestStatus.COMPLETION_SUBMITTED) {
            return@withContext WorkflowActionResult.Failure(
                "Progress updates cannot be added while request is ${currentStatus.citizenLabel}."
            )
        }

        val clampedPercent = percentageCompleted.coerceIn(0, 100)
        val now = System.currentTimeMillis()

        database.withTransaction {
            database.maintenanceUpdateDao().insertUpdate(
                MaintenanceUpdateEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    updatedByUserId = technicianUserId,
                    progressDescription = cleanDescription,
                    workStatus = workStatus.code,
                    percentageCompleted = clampedPercent,
                    isCitizenVisible = isCitizenVisible,
                    createdAtEpochMillis = now
                )
            )

            if (duringWorkPhotos.isNotEmpty()) {
                database.maintenanceEvidenceDao().insertEvidenceList(
                    duringWorkPhotos.map { photo ->
                        MaintenanceEvidenceEntity(
                            maintenanceRequestId = requestId,
                            assignmentId = activeAssignment.assignmentId,
                            uploadedByUserId = technicianUserId,
                            evidenceType = EvidenceType.DURING_WORK.code,
                            fileName = photo.fileName,
                            relativeStoragePath = photo.relativeStoragePath,
                            mimeType = photo.mimeType,
                            fileSizeBytes = photo.fileSizeBytes,
                            isCitizenExposed = false,
                            uploadedAtEpochMillis = now
                        )
                    }
                )
            }

            if (workStatus != currentStatus) {
                database.requestAssignmentDao().updateAssignmentLifecycle(
                    assignmentId = activeAssignment.assignmentId,
                    status = workStatus.code,
                    acknowledgedAt = activeAssignment.acknowledgedAtEpochMillis ?: now,
                    startedAt = if (workStatus == MaintenanceRequestStatus.IN_PROGRESS) {
                        activeAssignment.startedAtEpochMillis ?: now
                    } else null,
                    completedSubmittedAt = null,
                    endedAt = null
                )
                database.maintenanceRequestDao().updateRequestStatus(
                    requestId = requestId,
                    newStatus = workStatus.code,
                    updatedAtEpochMillis = now,
                    closedAtEpochMillis = null
                )
                database.requestStatusHistoryDao().insertStatusHistory(
                    RequestStatusHistoryEntity(
                        maintenanceRequestId = requestId,
                        previousStatus = currentStatus.code,
                        newStatus = workStatus.code,
                        changedByUserId = technicianUserId,
                        changeReason = "Field update ($clampedPercent%): $cleanDescription",
                        isCitizenVisible = isCitizenVisible,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        WorkflowActionResult.Success("Progress update recorded ($clampedPercent%).")
    }

    override suspend fun placeJobOnHold(
        requestId: Long,
        technicianUserId: Long,
        holdReason: HoldReason,
        explanation: String
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanExplanation = explanation.trim()
        if (cleanExplanation.length < 5) {
            return@withContext WorkflowActionResult.Failure(
                "Please explain why the job is being placed on hold (at least 5 characters)."
            )
        }

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can place this job on hold."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal || currentStatus == MaintenanceRequestStatus.COMPLETION_SUBMITTED) {
            return@withContext WorkflowActionResult.Failure(
                "Cannot place request on hold while status is ${currentStatus.citizenLabel}."
            )
        }

        val now = System.currentTimeMillis()
        val combinedReason = "${holdReason.displayName}: $cleanExplanation"

        database.withTransaction {
            database.requestAssignmentDao().updateAssignmentLifecycle(
                assignmentId = activeAssignment.assignmentId,
                status = MaintenanceRequestStatus.ON_HOLD.code,
                acknowledgedAt = activeAssignment.acknowledgedAtEpochMillis ?: now,
                startedAt = activeAssignment.startedAtEpochMillis,
                completedSubmittedAt = null,
                endedAt = null
            )
            database.maintenanceRequestDao().updateRequestStatus(
                requestId = requestId,
                newStatus = MaintenanceRequestStatus.ON_HOLD.code,
                updatedAtEpochMillis = now,
                closedAtEpochMillis = null
            )
            database.maintenanceWorkNoteDao().insertWorkNote(
                MaintenanceWorkNoteEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    authorUserId = technicianUserId,
                    noteCategory = WorkNoteCategory.HOLD_REASON.code,
                    noteText = combinedReason,
                    createdAtEpochMillis = now
                )
            )
            database.maintenanceUpdateDao().insertUpdate(
                MaintenanceUpdateEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    updatedByUserId = technicianUserId,
                    progressDescription = "Placed on hold — $combinedReason",
                    workStatus = MaintenanceRequestStatus.ON_HOLD.code,
                    percentageCompleted = 0,
                    isCitizenVisible = true,
                    createdAtEpochMillis = now
                )
            )
            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = MaintenanceRequestStatus.ON_HOLD.code,
                    changedByUserId = technicianUserId,
                    changeReason = "Work placed on hold (${holdReason.displayName}).",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success("${request.requestReference} placed on hold.")
    }

    override suspend fun requestReassignment(
        requestId: Long,
        technicianUserId: Long,
        reasonCategory: ReassignmentReason,
        explanation: String
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanExplanation = explanation.trim()
        if (cleanExplanation.length < 5) {
            return@withContext WorkflowActionResult.Failure(
                "Please explain why reassignment is requested (at least 5 characters)."
            )
        }

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can request reassignment."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal) {
            return@withContext WorkflowActionResult.Failure(
                "Reassignment cannot be requested for a closed job."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            database.assignmentReassignmentRequestDao().insertReassignmentRequest(
                AssignmentReassignmentRequestEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    requestedByUserId = technicianUserId,
                    reasonCategory = reasonCategory.code,
                    explanation = cleanExplanation,
                    requestStatus = "PENDING",
                    requestedAtEpochMillis = now
                )
            )
            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = currentStatus.code,
                    changedByUserId = technicianUserId,
                    changeReason = "Technician requested reassignment (${reasonCategory.displayName}): $cleanExplanation",
                    isCitizenVisible = false,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success(
            "Reassignment request logged for supervisor review. Current assignment remains active until reassigned."
        )
    }

    override suspend fun addWorkNote(
        requestId: Long,
        technicianUserId: Long,
        category: WorkNoteCategory,
        noteText: String
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanText = noteText.trim()
        if (cleanText.length < 3) {
            return@withContext WorkflowActionResult.Failure("Work note cannot be empty.")
        }

        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can record internal work notes."
            )
        }

        database.maintenanceWorkNoteDao().insertWorkNote(
            MaintenanceWorkNoteEntity(
                maintenanceRequestId = requestId,
                assignmentId = activeAssignment.assignmentId,
                authorUserId = technicianUserId,
                noteCategory = category.code,
                noteText = cleanText,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )

        WorkflowActionResult.Success("${category.displayName} note saved.")
    }

    override suspend fun logMaterialUsed(
        requestId: Long,
        technicianUserId: Long,
        materialDescription: String,
        quantity: Double,
        unitOfMeasurement: String,
        notes: String?,
        inventoryItemCode: String?
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanDesc = materialDescription.trim()
        val cleanUnit = unitOfMeasurement.trim()
        if (cleanDesc.length < 2) {
            return@withContext WorkflowActionResult.Failure("Material description is required.")
        }
        if (quantity <= 0.0 || quantity.isNaN() || quantity.isInfinite()) {
            return@withContext WorkflowActionResult.Failure("Quantity must be greater than zero.")
        }
        if (cleanUnit.isEmpty()) {
            return@withContext WorkflowActionResult.Failure("Unit of measurement is required.")
        }

        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can log materials used."
            )
        }

        val cleanCode = inventoryItemCode?.trim()?.takeIf { it.isNotEmpty() }?.uppercase(Locale.US)
        val cleanNotes = notes?.trim()?.takeIf { it.isNotEmpty() }
        val now = System.currentTimeMillis()

        if (cleanCode == null) {
            database.maintenanceMaterialDao().insertMaterial(
                MaintenanceMaterialEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    recordedByUserId = technicianUserId,
                    materialDescription = cleanDesc,
                    quantity = quantity,
                    unitOfMeasurement = cleanUnit,
                    notes = cleanNotes,
                    inventoryItemCode = null,
                    recordedAtEpochMillis = now
                )
            )
            return@withContext WorkflowActionResult.Success(
                "Material entry recorded ($quantity $cleanUnit · $cleanDesc)."
            )
        }

        val inventoryDao = database.inventoryDao()
        val request = database.maintenanceRequestDao().getRequestById(requestId)
        val today = LocalDate.now().toEpochDay()

        database.withTransaction {
            val invItem = inventoryDao.getItemByCode(cleanCode)
                ?: return@withTransaction WorkflowActionResult.Failure(
                    "Inventory item '$cleanCode' was not found in municipal stores. Select a valid store item or leave code blank for non-catalog sundries."
                )

            if (invItem.itemStatus == InventoryItemStatus.DISCONTINUED.code) {
                return@withTransaction WorkflowActionResult.Failure(
                    "Inventory item '${invItem.itemCode}' (${invItem.name}) is discontinued and cannot be issued."
                )
            }

            if (!invItem.unitOfMeasurement.equals(cleanUnit, ignoreCase = true)) {
                return@withTransaction WorkflowActionResult.Failure(
                    "Unit mismatch for ${invItem.itemCode}: stores tracks '${invItem.unitOfMeasurement}', got '$cleanUnit'. Quantities are never silently changed."
                )
            }

            val nextBalance = InventoryPolicy.computeNextBalance(
                currentQuantity = invItem.quantityOnHand,
                movementType = StockMovementType.ISSUE,
                movementQuantity = quantity
            ) ?: return@withTransaction WorkflowActionResult.Failure(
                "Insufficient store stock for ${invItem.itemCode} (${invItem.name}): requested ${InventoryPolicy.formatQuantity(quantity, invItem.unitOfMeasurement)}, available ${InventoryPolicy.formatQuantity(invItem.quantityOnHand, invItem.unitOfMeasurement)}."
            )

            val materialUsageId = database.maintenanceMaterialDao().insertMaterial(
                MaintenanceMaterialEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    recordedByUserId = technicianUserId,
                    materialDescription = cleanDesc,
                    quantity = quantity,
                    unitOfMeasurement = invItem.unitOfMeasurement,
                    notes = cleanNotes,
                    inventoryItemCode = invItem.itemCode,
                    recordedAtEpochMillis = now
                )
            )

            val reorderCfg = inventoryDao.getReorderLevelForItem(invItem.itemId)
            val effectiveReorder = reorderCfg?.reorderPoint ?: invItem.reorderLevel
            val nextStatus = InventoryPolicy.deriveItemStatus(
                isDiscontinued = false,
                quantityOnHand = nextBalance,
                reorderLevel = effectiveReorder
            )

            inventoryDao.updateItem(
                invItem.copy(
                    quantityOnHand = nextBalance,
                    itemStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )

            var movRef = "MOV-MAINT-$requestId-$materialUsageId"
            if (inventoryDao.getMovementByReference(movRef) != null) {
                movRef = "$movRef-$now"
            }

            val movementId = inventoryDao.insertMovementStrict(
                StockMovementEntity(
                    movementReference = movRef,
                    itemId = invItem.itemId,
                    movementType = StockMovementType.ISSUE.code,
                    quantity = quantity,
                    quantityBefore = invItem.quantityOnHand,
                    quantityAfter = nextBalance,
                    unitCostCents = invItem.unitCostCents,
                    movementDateEpochDay = today,
                    recordedAtEpochMillis = now,
                    responsibleEmployeeUserId = technicianUserId,
                    sourceLocationId = invItem.storageLocationId,
                    linkedMaintenanceRequestId = requestId,
                    linkedMaterialUsageId = materialUsageId,
                    reason = "Maintenance material issue for ${request?.requestReference ?: "REQ-$requestId"}: $cleanDesc",
                    notes = cleanNotes
                )
            )

            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    itemId = invItem.itemId,
                    movementId = movementId,
                    actionType = "MAINTENANCE_MATERIAL_ISSUE",
                    previousQuantity = invItem.quantityOnHand,
                    newQuantity = nextBalance,
                    actorUserId = technicianUserId,
                    actorRoleCode = UserRoleType.TECHNICIAN.roleCode,
                    summary = "Maintenance job ${request?.requestReference ?: requestId} issued ${InventoryPolicy.formatQuantity(quantity, invItem.unitOfMeasurement)} of ${invItem.itemCode}. Balance: ${invItem.quantityOnHand} -> $nextBalance.",
                    createdAtEpochMillis = now
                )
            )

            WorkflowActionResult.Success(
                "Material recorded & issued from inventory (${invItem.itemCode}: ${InventoryPolicy.formatQuantity(quantity, invItem.unitOfMeasurement)} deducted, ${InventoryPolicy.formatQuantity(nextBalance, invItem.unitOfMeasurement)} left)."
            )
        }
    }

    override suspend fun uploadEvidencePhotos(
        requestId: Long,
        technicianUserId: Long,
        evidenceType: EvidenceType,
        photos: List<StagedPhotoDraft>
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        if (photos.isEmpty()) {
            return@withContext WorkflowActionResult.Failure("Select at least one photograph to upload.")
        }
        val photoError = validatePhotos(photos)
        if (photoError != null) return@withContext WorkflowActionResult.Failure(photoError)

        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can upload photographic evidence."
            )
        }

        val now = System.currentTimeMillis()
        database.maintenanceEvidenceDao().insertEvidenceList(
            photos.map { photo ->
                MaintenanceEvidenceEntity(
                    maintenanceRequestId = requestId,
                    assignmentId = activeAssignment.assignmentId,
                    uploadedByUserId = technicianUserId,
                    evidenceType = evidenceType.code,
                    fileName = photo.fileName,
                    relativeStoragePath = photo.relativeStoragePath,
                    mimeType = photo.mimeType,
                    fileSizeBytes = photo.fileSizeBytes,
                    isCitizenExposed = false,
                    uploadedAtEpochMillis = now
                )
            }
        )

        WorkflowActionResult.Success(
            "Uploaded ${photos.size} ${evidenceType.displayName.lowercase()} photo(s)."
        )
    }

    override suspend fun submitCompletion(
        input: CompletionSubmissionInput
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(input.technicianUserId, setOf(UserRoleType.TECHNICIAN))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val cleanDescription = input.workCompletedDescription.trim()
        if (cleanDescription.length < 8) {
            return@withContext WorkflowActionResult.Failure(
                "Please describe the completed maintenance work (at least 8 characters)."
            )
        }

        val photoError = validatePhotos(input.afterWorkPhotos)
        if (photoError != null) return@withContext WorkflowActionResult.Failure(photoError)

        val request = database.maintenanceRequestDao().getRequestById(input.requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(input.requestId)
        if (activeAssignment == null || activeAssignment.technicianUserId != input.technicianUserId) {
            return@withContext WorkflowActionResult.Failure(
                "Only the currently assigned technician can submit completion."
            )
        }

        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)
        if (currentStatus.isTerminal || currentStatus == MaintenanceRequestStatus.COMPLETION_SUBMITTED) {
            return@withContext WorkflowActionResult.Failure(
                "Completion cannot be submitted while status is ${currentStatus.citizenLabel}."
            )
        }

        val checklistItems = database.maintenanceCompletionChecklistDao().getActiveChecklistItems()
        val answerMap = input.checklistAnswers.associateBy { it.checklistItemId }
        val uncheckedMandatory = checklistItems.filter { item ->
            item.isMandatory && answerMap[item.checklistItemId]?.isChecked != true
        }
        if (uncheckedMandatory.isNotEmpty()) {
            return@withContext WorkflowActionResult.Failure(
                "All mandatory quality and safety checklist items must be confirmed (${uncheckedMandatory.first().title})."
            )
        }

        val existingEvidence = database.maintenanceEvidenceDao().getEvidenceForRequest(input.requestId)
        val hasExistingAfterPhoto = existingEvidence.any {
            it.evidenceType.equals(EvidenceType.AFTER_WORK.code, ignoreCase = true)
        }
        if (!hasExistingAfterPhoto && input.afterWorkPhotos.isEmpty()) {
            return@withContext WorkflowActionResult.Failure(
                "At least one after-work photograph must be attached before submitting completion."
            )
        }

        val now = System.currentTimeMillis()
        val existingVerifications = database.completionVerificationDao().getVerificationsForRequest(input.requestId)
        val nextRound = (existingVerifications.maxOfOrNull { it.submissionRound } ?: 0) + 1

        database.withTransaction {
            if (input.afterWorkPhotos.isNotEmpty()) {
                database.maintenanceEvidenceDao().insertEvidenceList(
                    input.afterWorkPhotos.map { photo ->
                        MaintenanceEvidenceEntity(
                            maintenanceRequestId = input.requestId,
                            assignmentId = activeAssignment.assignmentId,
                            uploadedByUserId = input.technicianUserId,
                            evidenceType = EvidenceType.AFTER_WORK.code,
                            fileName = photo.fileName,
                            relativeStoragePath = photo.relativeStoragePath,
                            mimeType = photo.mimeType,
                            fileSizeBytes = photo.fileSizeBytes,
                            isCitizenExposed = false,
                            uploadedAtEpochMillis = now
                        )
                    }
                )
            }

            if (input.checklistAnswers.isNotEmpty()) {
                database.maintenanceChecklistResponseDao().insertResponses(
                    input.checklistAnswers.map { ans ->
                        MaintenanceChecklistResponseEntity(
                            maintenanceRequestId = input.requestId,
                            assignmentId = activeAssignment.assignmentId,
                            checklistItemId = ans.checklistItemId,
                            submissionRound = nextRound,
                            isChecked = ans.isChecked,
                            remarks = ans.remarks?.trim()?.takeIf { it.isNotEmpty() },
                            respondedByUserId = input.technicianUserId,
                            respondedAtEpochMillis = now
                        )
                    }
                )
            }

            database.completionVerificationDao().insertVerificationSubmission(
                CompletionVerificationEntity(
                    maintenanceRequestId = input.requestId,
                    assignmentId = activeAssignment.assignmentId,
                    submittedByUserId = input.technicianUserId,
                    workCompletedDescription = cleanDescription,
                    workCompletionDateEpochMillis = input.workCompletionDateEpochMillis,
                    outstandingIssues = input.outstandingIssues?.trim()?.takeIf { it.isNotEmpty() },
                    technicianComments = input.technicianComments?.trim()?.takeIf { it.isNotEmpty() },
                    submittedAtEpochMillis = now,
                    submissionRound = nextRound,
                    verificationStatus = "PENDING_VERIFICATION"
                )
            )

            database.requestAssignmentDao().updateAssignmentLifecycle(
                assignmentId = activeAssignment.assignmentId,
                status = MaintenanceRequestStatus.COMPLETION_SUBMITTED.code,
                acknowledgedAt = activeAssignment.acknowledgedAtEpochMillis ?: now,
                startedAt = activeAssignment.startedAtEpochMillis ?: now,
                completedSubmittedAt = now,
                endedAt = null
            )

            database.maintenanceRequestDao().updateRequestStatus(
                requestId = input.requestId,
                newStatus = MaintenanceRequestStatus.COMPLETION_SUBMITTED.code,
                updatedAtEpochMillis = now,
                closedAtEpochMillis = null
            )

            database.requestStatusHistoryDao().insertStatusHistory(
                RequestStatusHistoryEntity(
                    maintenanceRequestId = input.requestId,
                    previousStatus = currentStatus.code,
                    newStatus = MaintenanceRequestStatus.COMPLETION_SUBMITTED.code,
                    changedByUserId = input.technicianUserId,
                    changeReason = "Technician submitted completion report (Round $nextRound) awaiting independent supervisor verification.",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }

        WorkflowActionResult.Success(
            "Completion submitted (Round $nextRound) for independent supervisor verification."
        )
    }

    override suspend fun verifyCompletion(
        requestId: Long,
        verificationId: Long,
        supervisorUserId: Long,
        decision: VerificationDecision,
        comments: String?
    ): WorkflowActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(supervisorUserId, setOf(UserRoleType.SUPERVISOR))
        if (authError != null) return@withContext WorkflowActionResult.Failure(authError)

        val request = database.maintenanceRequestDao().getRequestById(requestId)
            ?: return@withContext WorkflowActionResult.Failure("Maintenance request not found.")
        val verification = database.completionVerificationDao().getVerificationById(verificationId)
        if (verification == null || verification.maintenanceRequestId != requestId) {
            return@withContext WorkflowActionResult.Failure("Completion submission record not found.")
        }
        if (!verification.verificationStatus.equals("PENDING_VERIFICATION", ignoreCase = true)) {
            return@withContext WorkflowActionResult.Failure(
                "This completion submission has already been verified."
            )
        }

        val activeAssignment = database.requestAssignmentDao().getActiveAssignmentForRequest(requestId)
        if (supervisorUserId == verification.submittedByUserId ||
            supervisorUserId == activeAssignment?.technicianUserId
        ) {
            return@withContext WorkflowActionResult.Failure(
                "Independent verification enforced: a supervisor cannot verify work they submitted or executed."
            )
        }

        val cleanComments = comments?.trim()?.takeIf { it.isNotEmpty() }
        if (decision == VerificationDecision.RETURN_FOR_REWORK &&
            (cleanComments == null || cleanComments.length < 5)
        ) {
            return@withContext WorkflowActionResult.Failure(
                "A clear explanation (at least 5 characters) is required when returning work for rework."
            )
        }

        val now = System.currentTimeMillis()
        val currentStatus = MaintenanceRequestStatus.fromCode(request.currentStatus)

        database.withTransaction {
            when (decision) {
                VerificationDecision.APPROVE_COMPLETION -> {
                    database.completionVerificationDao().recordVerificationDecision(
                        verificationId = verificationId,
                        verificationStatus = "APPROVED",
                        verifiedByUserId = supervisorUserId,
                        verificationComments = cleanComments ?: "Verified and approved by municipal supervisor.",
                        verifiedAtEpochMillis = now
                    )
                    database.requestAssignmentDao().closeActiveAssignmentsForRequest(
                        maintenanceRequestId = requestId,
                        newStatus = MaintenanceRequestStatus.COMPLETED.code,
                        endedAtEpochMillis = now
                    )
                    database.maintenanceRequestDao().updateRequestStatus(
                        requestId = requestId,
                        newStatus = MaintenanceRequestStatus.COMPLETED.code,
                        updatedAtEpochMillis = now,
                        closedAtEpochMillis = now
                    )
                    database.requestStatusHistoryDao().insertStatusHistory(
                        RequestStatusHistoryEntity(
                            maintenanceRequestId = requestId,
                            previousStatus = currentStatus.code,
                            newStatus = MaintenanceRequestStatus.COMPLETED.code,
                            changedByUserId = supervisorUserId,
                            changeReason = cleanComments?.let {
                                "Completion verified by supervisor: $it"
                            } ?: "Completion independently verified and approved by municipal supervisor.",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                    database.operationalNotificationDao().insertNotification(
                        OperationalNotificationEntity(
                            recipientUserId = verification.submittedByUserId,
                            maintenanceRequestId = requestId,
                            title = "Completion Verified & Approved",
                            message = "${request.requestReference} passed supervisor verification and is marked Completed.",
                            notificationType = "VERIFICATION_APPROVED",
                            isRead = false,
                            createdAtEpochMillis = now
                        )
                    )
                }

                VerificationDecision.RETURN_FOR_REWORK -> {
                    database.completionVerificationDao().recordVerificationDecision(
                        verificationId = verificationId,
                        verificationStatus = "RETURNED_FOR_REWORK",
                        verifiedByUserId = supervisorUserId,
                        verificationComments = cleanComments,
                        verifiedAtEpochMillis = now
                    )
                    if (activeAssignment != null) {
                        database.requestAssignmentDao().updateAssignmentLifecycle(
                            assignmentId = activeAssignment.assignmentId,
                            status = MaintenanceRequestStatus.RETURNED_FOR_REWORK.code,
                            acknowledgedAt = activeAssignment.acknowledgedAtEpochMillis,
                            startedAt = activeAssignment.startedAtEpochMillis,
                            completedSubmittedAt = null,
                            endedAt = null
                        )
                    }
                    database.maintenanceRequestDao().updateRequestStatus(
                        requestId = requestId,
                        newStatus = MaintenanceRequestStatus.RETURNED_FOR_REWORK.code,
                        updatedAtEpochMillis = now,
                        closedAtEpochMillis = null
                    )
                    database.requestStatusHistoryDao().insertStatusHistory(
                        RequestStatusHistoryEntity(
                            maintenanceRequestId = requestId,
                            previousStatus = currentStatus.code,
                            newStatus = MaintenanceRequestStatus.RETURNED_FOR_REWORK.code,
                            changedByUserId = supervisorUserId,
                            changeReason = "Returned for rework by supervisor: $cleanComments",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                    database.operationalNotificationDao().insertNotification(
                        OperationalNotificationEntity(
                            recipientUserId = verification.submittedByUserId,
                            maintenanceRequestId = requestId,
                            title = "Rework Required — ${request.requestReference}",
                            message = "Supervisor returned ${request.requestReference} for rework: $cleanComments",
                            notificationType = "REWORK_RETURNED",
                            isRead = false,
                            createdAtEpochMillis = now
                        )
                    )
                }
            }
        }

        WorkflowActionResult.Success(
            when (decision) {
                VerificationDecision.APPROVE_COMPLETION ->
                    "Verified ${request.requestReference} and marked it Completed."
                VerificationDecision.RETURN_FOR_REWORK ->
                    "Returned ${request.requestReference} to technician for rework."
            }
        )
    }

    private suspend fun verifyAuthorizedRole(
        actorUserId: Long,
        allowedRoles: Set<UserRoleType>
    ): String? {
        val userWithRoles = database.userDao().getUserWithRolesById(actorUserId)
            ?: return "Authenticated municipal user account not found."
        if (!userWithRoles.user.isActive ||
            AccountStatus.fromCode(userWithRoles.user.accountStatus) != AccountStatus.ACTIVE
        ) {
            return "Active municipal employee account required to perform this action."
        }
        val userRoles = userWithRoles.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }.toSet()
        if (UserRoleType.SYSTEM_ADMINISTRATOR in userRoles && userRoles.none { it in allowedRoles }) {
            return "System Administrators manage technical configuration and do not hold municipal maintenance approvals."
        }
        if (userRoles.none { it in allowedRoles }) {
            return "Access denied: role lacks authorization for this maintenance operation."
        }
        return null
    }

    private fun validatePhotos(photos: List<StagedPhotoDraft>): String? {
        if (photos.size > AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST) {
            return "Up to ${AttachmentStorageManager.MAX_ATTACHMENTS_PER_REQUEST} photographs may be uploaded at once."
        }
        photos.forEach { photo ->
            if (!AttachmentStorageManager.isValidAttachmentMetadata(photo.mimeType, photo.fileSizeBytes)) {
                return "Photograph \"${photo.fileName}\" failed format or 5 MB size validation."
            }
            if (attachmentStorageManager.resolveManagedFile(photo.relativeStoragePath) == null) {
                return "Photograph \"${photo.fileName}\" could not be verified in secure app storage."
            }
        }
        return null
    }

    private data class LookupContext(
        val userNamesById: Map<Long, String>,
        val departmentsById: Map<Long, String>,
        val employeeNumbersByUserId: Map<Long, String>,
        val checklistTitlesById: Map<Long, String>
    )

    private suspend fun buildLookupContext(): LookupContext {
        val users = database.userDao().getAllUsersWithRoles()
        val departments = database.departmentDao().getActiveDepartments()
        val profiles = database.employeeProfileDao().getAllEmployeeProfilesWithSkills()
        val checklist = database.maintenanceCompletionChecklistDao().getActiveChecklistItems()

        return LookupContext(
            userNamesById = users.associate { it.user.userId to it.user.fullName },
            departmentsById = departments.associate { it.departmentId to it.name },
            employeeNumbersByUserId = profiles.mapNotNull { relation ->
                relation.user?.let { it.userId to relation.profile.employeeNumber }
            }.toMap(),
            checklistTitlesById = checklist.associate { it.checklistItemId to it.title }
        )
    }

    private fun EmployeeProfileWithSkills.toTechnicianSummary(
        activeWorkload: Int
    ): TechnicianProfileSummary? {
        val linkedUser = user ?: return null
        return TechnicianProfileSummary(
            userId = linkedUser.userId,
            employeeProfileId = profile.employeeProfileId,
            employeeNumber = profile.employeeNumber,
            fullName = linkedUser.fullName.ifBlank { profile.fullName },
            email = linkedUser.email.ifBlank { profile.email },
            phoneNumber = linkedUser.phoneNumber.ifBlank { profile.phoneNumber },
            departmentId = profile.departmentId,
            departmentName = department?.name,
            jobTitle = profile.jobTitle,
            employmentStatus = EmployeeEmploymentStatus.fromCode(profile.employmentStatus),
            isActiveAccount = linkedUser.isActive && AccountStatus.fromCode(linkedUser.accountStatus) == AccountStatus.ACTIVE,
            isFieldAvailable = profile.isFieldAvailable,
            skills = skills.map {
                EmployeeSkillSummary(
                    employeeSkillId = it.employeeSkillId,
                    skillCode = it.skillCode,
                    skillName = it.skillName,
                    categoryId = it.categoryId,
                    proficiencyLevel = it.proficiencyLevel
                )
            },
            activeWorkloadCount = activeWorkload
        )
    }

    private fun MaintenanceOperationalRequestWithDetails.toOperationalDomain(
        ctx: LookupContext
    ): OperationalMaintenanceRequestDetail {
        val loc = location?.let {
            RequestLocation(
                locationDescription = it.locationDescription,
                streetName = it.streetName,
                suburbOrArea = it.suburbOrArea,
                municipalWard = it.municipalWard,
                additionalInstructions = it.additionalInstructions,
                latitude = it.latitude,
                longitude = it.longitude,
                locationSource = it.locationSource,
                gisParcelCode = it.gisParcelCode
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

        return OperationalMaintenanceRequestDetail(
            requestId = request.requestId,
            requestReference = request.requestReference,
            citizenUserId = request.citizenUserId,
            citizenFullName = citizenUser.fullName,
            citizenEmail = citizenUser.email,
            citizenPhoneNumber = citizenUser.phoneNumber,
            category = MaintenanceCategory(
                categoryId = category.categoryId,
                categoryCode = category.categoryCode,
                name = category.name,
                description = category.description,
                subTypesSummary = category.subTypesSummary,
                iconKey = category.iconKey,
                displayOrder = category.displayOrder,
                isActive = category.isActive
            ),
            title = request.title,
            description = request.description,
            status = MaintenanceRequestStatus.fromCode(request.currentStatus),
            priority = MaintenancePriority.fromCode(request.currentPriority),
            assignedDepartmentId = request.assignedDepartmentId,
            assignedDepartmentName = request.assignedDepartmentName
                ?: request.assignedDepartmentId?.let { ctx.departmentsById[it] },
            assignedTechnicianUserId = request.assignedTechnicianUserId,
            assignedTechnicianPublicLabel = request.assignedTechnicianPublicLabel,
            slaDeadlineEpochMillis = request.slaDeadlineEpochMillis,
            duplicateOfRequestId = request.duplicateOfRequestId,
            location = loc,
            citizenAttachments = attachments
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
                },
            statusHistory = statusHistory
                .sortedWith(compareBy({ it.changedAtEpochMillis }, { it.statusHistoryId }))
                .map { entry ->
                    RequestStatusHistoryItem(
                        statusHistoryId = entry.statusHistoryId,
                        previousStatus = entry.previousStatus?.let { MaintenanceRequestStatus.fromCode(it) },
                        newStatus = MaintenanceRequestStatus.fromCode(entry.newStatus),
                        changeReason = entry.changeReason,
                        changedAtEpochMillis = entry.changedAtEpochMillis
                    )
                },
            priorityHistory = priorityHistory
                .sortedWith(compareByDescending<RequestPriorityHistoryEntity> { it.changedAtEpochMillis }
                    .thenByDescending { it.priorityHistoryId })
                .map { entry ->
                    RequestPriorityHistoryItem(
                        priorityHistoryId = entry.priorityHistoryId,
                        previousPriority = MaintenancePriority.fromCode(entry.previousPriority),
                        newPriority = MaintenancePriority.fromCode(entry.newPriority) ?: MaintenancePriority.MEDIUM,
                        changedByUserId = entry.changedByUserId,
                        changedByName = ctx.userNamesById[entry.changedByUserId] ?: "Municipal Officer",
                        changeReason = entry.changeReason,
                        changedAtEpochMillis = entry.changedAtEpochMillis
                    )
                },
            comments = comments
                .sortedWith(compareBy({ it.createdAtEpochMillis }, { it.commentId }))
                .map { comment ->
                    MaintenanceRequestComment(
                        commentId = comment.commentId,
                        authorUserId = comment.authorUserId,
                        isCitizenAuthor = comment.authorUserId == request.citizenUserId,
                        commentText = comment.commentText,
                        createdAtEpochMillis = comment.createdAtEpochMillis
                    )
                },
            reviews = reviews
                .sortedWith(compareByDescending<RequestReviewEntity> { it.reviewedAtEpochMillis }
                    .thenByDescending { it.reviewId })
                .map { rev ->
                    RequestReviewRecord(
                        reviewId = rev.reviewId,
                        maintenanceRequestId = rev.maintenanceRequestId,
                        reviewedByUserId = rev.reviewedByUserId,
                        reviewedByName = ctx.userNamesById[rev.reviewedByUserId] ?: "Administrator",
                        decision = ReviewDecision.fromCode(rev.reviewDecision),
                        citizenFacingExplanation = rev.citizenFacingExplanation,
                        internalNotes = rev.internalNotes,
                        duplicateOfRequestId = rev.duplicateOfRequestId,
                        reviewedAtEpochMillis = rev.reviewedAtEpochMillis
                    )
                },
            assignments = assignments
                .sortedWith(compareByDescending<RequestAssignmentEntity> { it.isActiveAssignment }
                    .thenByDescending { it.assignedAtEpochMillis })
                .map { a ->
                    RequestAssignmentRecord(
                        assignmentId = a.assignmentId,
                        maintenanceRequestId = a.maintenanceRequestId,
                        departmentId = a.departmentId,
                        departmentName = a.departmentId?.let { ctx.departmentsById[it] },
                        technicianUserId = a.technicianUserId,
                        technicianName = ctx.userNamesById[a.technicianUserId] ?: "Technician",
                        technicianEmployeeNumber = ctx.employeeNumbersByUserId[a.technicianUserId],
                        assignedByUserId = a.assignedByUserId,
                        assignedByName = ctx.userNamesById[a.assignedByUserId] ?: "Operations Officer",
                        assignmentStatus = a.assignmentStatus,
                        assignmentNotes = a.assignmentNotes,
                        isActiveAssignment = a.isActiveAssignment,
                        assignedAtEpochMillis = a.assignedAtEpochMillis,
                        acknowledgedAtEpochMillis = a.acknowledgedAtEpochMillis,
                        startedAtEpochMillis = a.startedAtEpochMillis,
                        completedSubmittedAtEpochMillis = a.completedSubmittedAtEpochMillis,
                        endedAtEpochMillis = a.endedAtEpochMillis
                    )
                },
            updates = updates
                .sortedWith(compareByDescending<MaintenanceUpdateEntity> { it.createdAtEpochMillis }
                    .thenByDescending { it.updateId })
                .map { u ->
                    MaintenanceUpdateRecord(
                        updateId = u.updateId,
                        assignmentId = u.assignmentId,
                        updatedByUserId = u.updatedByUserId,
                        updatedByName = ctx.userNamesById[u.updatedByUserId] ?: "Technician",
                        progressDescription = u.progressDescription,
                        workStatus = MaintenanceRequestStatus.fromCode(u.workStatus),
                        percentageCompleted = u.percentageCompleted,
                        isCitizenVisible = u.isCitizenVisible,
                        createdAtEpochMillis = u.createdAtEpochMillis
                    )
                },
            workNotes = workNotes
                .sortedWith(compareByDescending<MaintenanceWorkNoteEntity> { it.createdAtEpochMillis }
                    .thenByDescending { it.workNoteId })
                .map { n ->
                    MaintenanceWorkNoteRecord(
                        workNoteId = n.workNoteId,
                        assignmentId = n.assignmentId,
                        authorUserId = n.authorUserId,
                        authorName = ctx.userNamesById[n.authorUserId] ?: "Technician",
                        noteCategory = WorkNoteCategory.fromCode(n.noteCategory),
                        noteText = n.noteText,
                        createdAtEpochMillis = n.createdAtEpochMillis
                    )
                },
            materials = materials
                .sortedWith(compareByDescending<MaintenanceMaterialEntity> { it.recordedAtEpochMillis }
                    .thenByDescending { it.materialUsageId })
                .map { m ->
                    MaintenanceMaterialRecord(
                        materialUsageId = m.materialUsageId,
                        assignmentId = m.assignmentId,
                        recordedByUserId = m.recordedByUserId,
                        recordedByName = ctx.userNamesById[m.recordedByUserId] ?: "Technician",
                        materialDescription = m.materialDescription,
                        quantity = m.quantity,
                        unitOfMeasurement = m.unitOfMeasurement,
                        notes = m.notes,
                        inventoryItemCode = m.inventoryItemCode,
                        recordedAtEpochMillis = m.recordedAtEpochMillis
                    )
                },
            evidence = evidence
                .sortedWith(compareBy<MaintenanceEvidenceEntity> { it.uploadedAtEpochMillis }
                    .thenBy { it.evidenceId })
                .map { e ->
                    MaintenanceEvidenceRecord(
                        evidenceId = e.evidenceId,
                        assignmentId = e.assignmentId,
                        uploadedByUserId = e.uploadedByUserId,
                        uploadedByName = ctx.userNamesById[e.uploadedByUserId] ?: "Technician",
                        evidenceType = EvidenceType.fromCode(e.evidenceType),
                        fileName = e.fileName,
                        relativeStoragePath = e.relativeStoragePath,
                        mimeType = e.mimeType,
                        fileSizeBytes = e.fileSizeBytes,
                        isCitizenExposed = e.isCitizenExposed,
                        uploadedAtEpochMillis = e.uploadedAtEpochMillis
                    )
                },
            checklistResponses = checklistResponses
                .sortedWith(compareByDescending<MaintenanceChecklistResponseEntity> { it.submissionRound }
                    .thenBy { it.responseId })
                .map { r ->
                    ChecklistResponseRecord(
                        responseId = r.responseId,
                        assignmentId = r.assignmentId,
                        checklistItemId = r.checklistItemId,
                        checklistTitle = ctx.checklistTitlesById[r.checklistItemId] ?: "Checklist Item",
                        submissionRound = r.submissionRound,
                        isChecked = r.isChecked,
                        remarks = r.remarks,
                        respondedByUserId = r.respondedByUserId,
                        respondedAtEpochMillis = r.respondedAtEpochMillis
                    )
                },
            verifications = verifications
                .sortedWith(compareByDescending<CompletionVerificationEntity> { it.submissionRound }
                    .thenByDescending { it.verificationId })
                .map { v ->
                    CompletionVerificationRecord(
                        verificationId = v.verificationId,
                        assignmentId = v.assignmentId,
                        submittedByUserId = v.submittedByUserId,
                        submittedByName = ctx.userNamesById[v.submittedByUserId] ?: "Technician",
                        workCompletedDescription = v.workCompletedDescription,
                        workCompletionDateEpochMillis = v.workCompletionDateEpochMillis,
                        outstandingIssues = v.outstandingIssues,
                        technicianComments = v.technicianComments,
                        submittedAtEpochMillis = v.submittedAtEpochMillis,
                        submissionRound = v.submissionRound,
                        verificationStatus = v.verificationStatus,
                        verifiedByUserId = v.verifiedByUserId,
                        verifiedByName = v.verifiedByUserId?.let { ctx.userNamesById[it] ?: "Supervisor" },
                        verificationComments = v.verificationComments,
                        verifiedAtEpochMillis = v.verifiedAtEpochMillis
                    )
                },
            reassignmentRequests = reassignmentRequests
                .sortedWith(compareByDescending<AssignmentReassignmentRequestEntity> { it.requestedAtEpochMillis }
                    .thenByDescending { it.reassignmentRequestId })
                .map { rr ->
                    ReassignmentRequestRecord(
                        reassignmentRequestId = rr.reassignmentRequestId,
                        assignmentId = rr.assignmentId,
                        requestedByUserId = rr.requestedByUserId,
                        requestedByName = ctx.userNamesById[rr.requestedByUserId] ?: "Technician",
                        reasonCategory = ReassignmentReason.fromCode(rr.reasonCategory),
                        explanation = rr.explanation,
                        requestStatus = rr.requestStatus,
                        reviewedByUserId = rr.reviewedByUserId,
                        reviewedByName = rr.reviewedByUserId?.let { ctx.userNamesById[it] ?: "Supervisor" },
                        reviewNotes = rr.reviewNotes,
                        requestedAtEpochMillis = rr.requestedAtEpochMillis,
                        reviewedAtEpochMillis = rr.reviewedAtEpochMillis
                    )
                },
            submittedAtEpochMillis = request.submittedAtEpochMillis,
            updatedAtEpochMillis = request.updatedAtEpochMillis,
            closedAtEpochMillis = request.closedAtEpochMillis
        )
    }
}
