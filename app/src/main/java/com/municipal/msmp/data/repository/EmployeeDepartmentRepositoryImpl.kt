package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.EmployeeCertificationEntity
import com.municipal.msmp.data.local.entity.EmployeeEmploymentHistoryEntity
import com.municipal.msmp.data.local.entity.EmployeeProfileEntity
import com.municipal.msmp.data.local.entity.EmployeeQualificationEntity
import com.municipal.msmp.data.local.entity.EmployeeSkillEntity
import com.municipal.msmp.data.local.entity.EmployeeTransferEntity
import com.municipal.msmp.data.local.entity.JobTitleEntity
import com.municipal.msmp.data.local.entity.ReportingRelationshipEntity
import com.municipal.msmp.data.local.relation.EmployeeFullRecordRelation
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.AddEmployeeCertificationInput
import com.municipal.msmp.domain.model.AddEmployeeQualificationInput
import com.municipal.msmp.domain.model.AddEmployeeSkillInput
import com.municipal.msmp.domain.model.AssignReportingRelationshipInput
import com.municipal.msmp.domain.model.CertificationStatus
import com.municipal.msmp.domain.model.DepartmentDirectoryItem
import com.municipal.msmp.domain.model.EmployeeCertificationRecord
import com.municipal.msmp.domain.model.EmployeeDetailRecord
import com.municipal.msmp.domain.model.EmployeeEmploymentHistoryRecord
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmployeeQualificationRecord
import com.municipal.msmp.domain.model.EmployeeSkillSummary
import com.municipal.msmp.domain.model.EmployeeSummaryRecord
import com.municipal.msmp.domain.model.EmployeeTransferRecord
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.JobTitleRecord
import com.municipal.msmp.domain.model.LinkableUserAccountSummary
import com.municipal.msmp.domain.model.OrganisationActionResult
import com.municipal.msmp.domain.model.OrganisationHierarchyNode
import com.municipal.msmp.domain.model.OrganisationOverviewSummary
import com.municipal.msmp.domain.model.RecordTransferOrPromotionInput
import com.municipal.msmp.domain.model.ReportingRelationshipRecord
import com.municipal.msmp.domain.model.ReportingRelationshipType
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.TransferActionType
import com.municipal.msmp.domain.model.UpsertDepartmentInput
import com.municipal.msmp.domain.model.UpsertEmployeeInput
import com.municipal.msmp.domain.model.UpsertJobTitleInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.EmployeeDepartmentRepository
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
 * Room-backed repository for Batch 8: Municipal Employee and Organisational Management.
 *
 * Local-prototype boundaries:
 * - Stored in local Room/SQLite on this device; records do not synchronise across phones.
 * - Reuses [EmployeeProfileEntity], [DepartmentEntity], and [EmployeeSkillEntity] so Batch 5
 *   technician skills and assignments stay seamlessly synchronised.
 * - Enforces role-based authorization and anti-privilege-escalation checks in business logic.
 */
class EmployeeDepartmentRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : EmployeeDepartmentRepository {

    override fun observeAllDepartments(): Flow<List<DepartmentDirectoryItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.departmentDao().observeAllDepartments(),
                database.employeeProfileDao().observeAllEmployeeFullRecords()
            ) { departments, employees ->
                mapDepartmentDirectoryItems(departments, employees)
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllEmployees(): Flow<List<EmployeeSummaryRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            database.employeeProfileDao().observeAllEmployeeFullRecords().map { rows ->
                mapEmployeeSummaries(rows)
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeEmployeeDetail(employeeProfileId: Long): Flow<EmployeeDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.employeeProfileDao().observeAllEmployeeFullRecords(),
                database.employeeOrgRecordsDao().observeActiveReportingRelationships(),
                database.userDao().observeAllUsersWithRoles()
            ) { allRows, activeRelationships, users ->
                val summaries = mapEmployeeSummaries(allRows)
                val summariesById = summaries.associateBy { it.employeeProfileId }
                val usersById = users.associate { it.user.userId to it.user.fullName }
                val targetRelation = allRows.firstOrNull { it.profile.employeeProfileId == employeeProfileId }
                    ?: return@combine null
                val targetSummary = summariesById[employeeProfileId] ?: return@combine null

                val directReports = summaries.filter { it.supervisorEmployeeId == employeeProfileId }
                val reportingRecords = activeRelationships
                    .filter {
                        it.employeeProfileId == employeeProfileId ||
                            it.supervisorEmployeeProfileId == employeeProfileId
                    }
                    .map { rel ->
                        val emp = summariesById[rel.employeeProfileId]
                        val sup = summariesById[rel.supervisorEmployeeProfileId]
                        ReportingRelationshipRecord(
                            relationshipId = rel.relationshipId,
                            employeeProfileId = rel.employeeProfileId,
                            employeeName = emp?.fullName ?: "Employee #${rel.employeeProfileId}",
                            employeeNumber = emp?.employeeNumber ?: "",
                            supervisorEmployeeProfileId = rel.supervisorEmployeeProfileId,
                            supervisorName = sup?.fullName ?: "Supervisor #${rel.supervisorEmployeeProfileId}",
                            supervisorEmployeeNumber = sup?.employeeNumber ?: "",
                            departmentId = rel.departmentId,
                            departmentName = targetRelation.department?.name,
                            relationshipType = ReportingRelationshipType.fromCode(rel.relationshipType),
                            effectiveDateEpochDay = rel.effectiveDateEpochDay,
                            endDateEpochDay = rel.endDateEpochDay,
                            isActive = rel.isActive,
                            notes = rel.notes
                        )
                    }

                EmployeeDetailRecord(
                    summary = targetSummary,
                    skills = targetSummary.skills,
                    qualifications = targetRelation.qualifications
                        .sortedByDescending { it.completionYear }
                        .map { q ->
                            EmployeeQualificationRecord(
                                qualificationId = q.qualificationId,
                                employeeProfileId = q.employeeProfileId,
                                qualificationTitle = q.qualificationTitle,
                                institutionName = q.institutionName,
                                nqfOrLevel = q.nqfOrLevel,
                                fieldOfStudy = q.fieldOfStudy,
                                completionYear = q.completionYear,
                                isVerified = q.isVerified,
                                verifiedByUserId = q.verifiedByUserId,
                                recordedAtEpochMillis = q.recordedAtEpochMillis
                            )
                        },
                    certifications = targetRelation.certifications
                        .sortedByDescending { it.recordedAtEpochMillis }
                        .map { c ->
                            EmployeeCertificationRecord(
                                certificationId = c.certificationId,
                                employeeProfileId = c.employeeProfileId,
                                certificationName = c.certificationName,
                                issuingAuthority = c.issuingAuthority,
                                certificateNumber = c.certificateNumber,
                                issuedDateEpochDay = c.issuedDateEpochDay,
                                expiryDateEpochDay = c.expiryDateEpochDay,
                                status = CertificationStatus.fromCode(c.certificationStatus),
                                recordedAtEpochMillis = c.recordedAtEpochMillis
                            )
                        },
                    employmentHistory = targetRelation.employmentHistory
                        .sortedWith(compareByDescending<EmployeeEmploymentHistoryEntity> { it.effectiveDateEpochDay }
                            .thenByDescending { it.historyId })
                        .map { h ->
                            EmployeeEmploymentHistoryRecord(
                                historyId = h.historyId,
                                employeeProfileId = h.employeeProfileId,
                                eventType = h.eventType,
                                departmentId = h.departmentId,
                                departmentName = h.departmentNameSnapshot,
                                jobTitle = h.jobTitleSnapshot,
                                employmentType = EmploymentType.fromCode(h.employmentTypeSnapshot),
                                employmentStatus = EmployeeEmploymentStatus.fromCode(h.employmentStatusSnapshot),
                                workLocation = h.workLocationSnapshot,
                                effectiveDateEpochDay = h.effectiveDateEpochDay,
                                endDateEpochDay = h.endDateEpochDay,
                                notes = h.notes,
                                createdAtEpochMillis = h.createdAtEpochMillis
                            )
                        },
                    transfers = targetRelation.transfers
                        .sortedWith(compareByDescending<EmployeeTransferEntity> { it.effectiveDateEpochDay }
                            .thenByDescending { it.transferId })
                        .map { t ->
                            EmployeeTransferRecord(
                                transferId = t.transferId,
                                transferReference = t.transferReference,
                                employeeProfileId = t.employeeProfileId,
                                employeeName = targetSummary.fullName,
                                employeeNumber = targetSummary.employeeNumber,
                                actionType = TransferActionType.fromCode(t.actionType),
                                fromDepartmentId = t.fromDepartmentId,
                                fromDepartmentName = t.fromDepartmentName,
                                toDepartmentId = t.toDepartmentId,
                                toDepartmentName = t.toDepartmentName,
                                fromJobTitle = t.fromJobTitle,
                                toJobTitle = t.toJobTitle,
                                fromWorkLocation = t.fromWorkLocation,
                                toWorkLocation = t.toWorkLocation,
                                effectiveDateEpochDay = t.effectiveDateEpochDay,
                                reason = t.reason,
                                approvedByName = t.approvedByUserId?.let { usersById[it] },
                                createdAtEpochMillis = t.createdAtEpochMillis
                            )
                        },
                    reportingRelationships = reportingRecords,
                    directReports = directReports
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeJobTitles(): Flow<List<JobTitleRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.jobTitleDao().observeAllJobTitles(),
                database.departmentDao().observeAllDepartments()
            ) { titles, departments ->
                val deptNames = departments.associate { it.departmentId to it.name }
                titles.map { t ->
                    JobTitleRecord(
                        jobTitleId = t.jobTitleId,
                        titleCode = t.titleCode,
                        titleName = t.titleName,
                        departmentId = t.departmentId,
                        departmentName = t.departmentId?.let { deptNames[it] },
                        gradeLevel = t.gradeLevel,
                        defaultRoleCode = t.defaultRoleCode,
                        description = t.description,
                        isManagementRole = t.isManagementRole,
                        isActive = t.isActive,
                        isDemonstrationData = t.isDemonstrationData
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllTransfers(): Flow<List<EmployeeTransferRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.employeeOrgRecordsDao().observeAllTransfers(),
                database.employeeProfileDao().observeAllEmployeeFullRecords(),
                database.userDao().observeAllUsersWithRoles()
            ) { transfers, employees, users ->
                val empById = employees.associateBy { it.profile.employeeProfileId }
                val userNamesById = users.associate { it.user.userId to it.user.fullName }
                transfers.map { t ->
                    val emp = empById[t.employeeProfileId]
                    val empName = emp?.let { resolveDisplayName(it) } ?: "Employee #${t.employeeProfileId}"
                    EmployeeTransferRecord(
                        transferId = t.transferId,
                        transferReference = t.transferReference,
                        employeeProfileId = t.employeeProfileId,
                        employeeName = empName,
                        employeeNumber = emp?.profile?.employeeNumber ?: "",
                        actionType = TransferActionType.fromCode(t.actionType),
                        fromDepartmentId = t.fromDepartmentId,
                        fromDepartmentName = t.fromDepartmentName,
                        toDepartmentId = t.toDepartmentId,
                        toDepartmentName = t.toDepartmentName,
                        fromJobTitle = t.fromJobTitle,
                        toJobTitle = t.toJobTitle,
                        fromWorkLocation = t.fromWorkLocation,
                        toWorkLocation = t.toWorkLocation,
                        effectiveDateEpochDay = t.effectiveDateEpochDay,
                        reason = t.reason,
                        approvedByName = t.approvedByUserId?.let { userNamesById[it] },
                        createdAtEpochMillis = t.createdAtEpochMillis
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeOrganisationHierarchy(): Flow<List<OrganisationHierarchyNode>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.departmentDao().observeAllDepartments(),
                database.employeeProfileDao().observeAllEmployeeFullRecords(),
                database.employeeOrgRecordsDao().observeActiveReportingRelationships()
            ) { departments, employeeRows, activeRelationships ->
                val deptItems = mapDepartmentDirectoryItems(departments, employeeRows)
                val deptItemsById = deptItems.associateBy { it.departmentId }
                val empSummaries = mapEmployeeSummaries(employeeRows)
                val empById = empSummaries.associateBy { it.employeeProfileId }

                deptItems.map { dept ->
                    val members = empSummaries.filter { it.departmentId == dept.departmentId }
                    val manager = dept.headEmployeeProfileId?.let { empById[it] }
                    val memberIds = members.map { it.employeeProfileId }.toSet()
                    val links = activeRelationships
                        .filter { rel ->
                            rel.departmentId == dept.departmentId || rel.employeeProfileId in memberIds
                        }
                        .map { rel ->
                            val emp = empById[rel.employeeProfileId]
                            val sup = empById[rel.supervisorEmployeeProfileId]
                            ReportingRelationshipRecord(
                                relationshipId = rel.relationshipId,
                                employeeProfileId = rel.employeeProfileId,
                                employeeName = emp?.fullName ?: "Employee #${rel.employeeProfileId}",
                                employeeNumber = emp?.employeeNumber ?: "",
                                supervisorEmployeeProfileId = rel.supervisorEmployeeProfileId,
                                supervisorName = sup?.fullName ?: "Supervisor #${rel.supervisorEmployeeProfileId}",
                                supervisorEmployeeNumber = sup?.employeeNumber ?: "",
                                departmentId = rel.departmentId,
                                departmentName = rel.departmentId?.let { deptItemsById[it]?.name },
                                relationshipType = ReportingRelationshipType.fromCode(rel.relationshipType),
                                effectiveDateEpochDay = rel.effectiveDateEpochDay,
                                endDateEpochDay = rel.endDateEpochDay,
                                isActive = rel.isActive,
                                notes = rel.notes
                            )
                        }
                    val childDepts = deptItems.filter { it.parentDepartmentId == dept.departmentId }
                    OrganisationHierarchyNode(
                        department = dept,
                        manager = manager,
                        members = members,
                        reportingLinks = links,
                        childDepartments = childDepts
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeOverviewSummary(): Flow<OrganisationOverviewSummary> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.departmentDao().observeAllDepartments(),
                database.employeeProfileDao().observeAllEmployeeFullRecords(),
                database.employeeOrgRecordsDao().observeAllTransfers()
            ) { departments, employees, transfers ->
                OrganisationOverviewSummary(
                    totalDepartments = departments.size,
                    activeDepartments = departments.count { it.isActive },
                    totalEmployees = employees.size,
                    activeEmployees = employees.count {
                        EmployeeEmploymentStatus.fromCode(it.profile.employmentStatus) == EmployeeEmploymentStatus.ACTIVE
                    },
                    linkedAccountsCount = employees.count { it.profile.userId != null },
                    transfersRecordedCount = transfers.size
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeLinkableUserAccounts(): Flow<List<LinkableUserAccountSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                database.userDao().observeAllUsersWithRoles(),
                database.employeeProfileDao().observeAllEmployeeFullRecords()
            ) { users, profiles ->
                val profileByUserId = profiles.mapNotNull { rel ->
                    rel.profile.userId?.let { it to rel.profile }
                }.toMap()

                users.map { rel ->
                    val mappedRoles = rel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
                    val existingProfile = profileByUserId[rel.user.userId]
                    LinkableUserAccountSummary(
                        userId = rel.user.userId,
                        email = rel.user.email,
                        fullName = rel.user.fullName,
                        accountStatus = AccountStatus.fromCode(rel.user.accountStatus),
                        roles = mappedRoles,
                        linkedEmployeeProfileId = existingProfile?.employeeProfileId,
                        linkedEmployeeNumber = existingProfile?.employeeNumber
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDepartmentsForActor(actor: AuthenticatedUser?): Flow<List<DepartmentDirectoryItem>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in ORG_STRUCTURE_VIEW_ROLES }) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllDepartments())
    }.flowOn(Dispatchers.IO)

    override fun observeEmployeesForActor(actor: AuthenticatedUser?): Flow<List<EmployeeSummaryRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in HR_RECORD_VIEW_ROLES }) {
            if (actor != null) {
                AuditSecurityLogger.recordSecurityEvent(
                    database = database,
                    eventType = SecurityEventType.UNAUTHORIZED_ACCESS_ATTEMPT,
                    severity = SecuritySeverity.MEDIUM,
                    moduleCode = "MOD_06_HR_ORG",
                    description = "Blocked non-HR role (${roles.joinToString { it.roleCode }.ifBlank { "NONE" }}) from reading employee HR directory.",
                    actorUserId = actor.userId,
                    emailAttempted = actor.email
                )
            }
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllEmployees())
    }.flowOn(Dispatchers.IO)

    override fun observeEmployeeDetailForActor(
        actor: AuthenticatedUser?,
        employeeProfileId: Long
    ): Flow<EmployeeDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (actor == null || roles.isEmpty()) {
            emit(null)
            return@flow
        }
        val canReadAllHr = roles.any { it in HR_RECORD_VIEW_ROLES }
        if (canReadAllHr) {
            emitAll(observeEmployeeDetail(employeeProfileId))
        } else {
            emitAll(
                observeEmployeeDetail(employeeProfileId).map { detail ->
                    if (detail != null && detail.summary.userId == actor.userId) detail else null
                }
            )
        }
    }.flowOn(Dispatchers.IO)

    override fun observeJobTitlesForActor(actor: AuthenticatedUser?): Flow<List<JobTitleRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in ORG_STRUCTURE_VIEW_ROLES }) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeJobTitles())
    }.flowOn(Dispatchers.IO)

    override fun observeTransfersForActor(actor: AuthenticatedUser?): Flow<List<EmployeeTransferRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in HR_RECORD_VIEW_ROLES }) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllTransfers())
    }.flowOn(Dispatchers.IO)

    override fun observeOrganisationHierarchyForActor(
        actor: AuthenticatedUser?
    ): Flow<List<OrganisationHierarchyNode>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in ORG_STRUCTURE_VIEW_ROLES }) {
            emit(emptyList())
            return@flow
        }
        val canViewHrMembers = roles.any { it in HR_RECORD_VIEW_ROLES }
        emitAll(
            observeOrganisationHierarchy().map { nodes ->
                if (canViewHrMembers) {
                    nodes
                } else {
                    nodes.map { node ->
                        node.copy(
                            manager = node.manager?.copy(
                                email = "",
                                phoneNumber = "",
                                linkedUserEmail = null
                            ),
                            members = emptyList(),
                            reportingLinks = emptyList()
                        )
                    }
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeOverviewSummaryForActor(actor: AuthenticatedUser?): Flow<OrganisationOverviewSummary> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in ORG_STRUCTURE_VIEW_ROLES }) {
            emit(OrganisationOverviewSummary())
            return@flow
        }
        emitAll(observeOverviewSummary())
    }.flowOn(Dispatchers.IO)

    override fun observeLinkableUserAccountsForActor(
        actor: AuthenticatedUser?
    ): Flow<List<LinkableUserAccountSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        val roles = resolveActiveRolesFromDb(actor)
        if (roles.none { it in EMPLOYEE_ADMIN_ROLES }) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeLinkableUserAccounts())
    }.flowOn(Dispatchers.IO)

    override suspend fun createOrUpdateDepartment(
        actorUserId: Long,
        input: UpsertDepartmentInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, DEPARTMENT_ADMIN_ROLES, "create or edit departments")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanCode = input.departmentCode.trim().uppercase()
        val cleanName = input.name.trim()
        val cleanDescription = input.description.trim()
        val cleanOffice = input.officeLocation.trim()
        val cleanEmail = input.contactEmail.trim()

        ValidationUtils.validateDepartmentCode(cleanCode)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        ValidationUtils.validateDepartmentName(cleanName)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        if (cleanDescription.length < 5) {
            return@withContext OrganisationActionResult.Failure(
                "Department description must be at least 5 characters."
            )
        }
        if (cleanEmail.isNotEmpty() && !ValidationUtils.isValidEmail(cleanEmail)) {
            return@withContext OrganisationActionResult.Failure("Enter a valid department contact email.")
        }

        val existingByCode = database.departmentDao().getDepartmentByCode(cleanCode)
        if (existingByCode != null && existingByCode.departmentId != input.departmentId) {
            return@withContext OrganisationActionResult.Failure(
                "Department code '$cleanCode' is already in use."
            )
        }
        val existingByName = database.departmentDao().getDepartmentByName(cleanName)
        if (existingByName != null && existingByName.departmentId != input.departmentId) {
            return@withContext OrganisationActionResult.Failure(
                "A department named '$cleanName' already exists."
            )
        }

        if (input.parentDepartmentId != null) {
            if (input.departmentId != null && input.parentDepartmentId == input.departmentId) {
                return@withContext OrganisationActionResult.Failure(
                    "A department cannot be its own parent unit."
                )
            }
            val parentDept = database.departmentDao().getDepartmentById(input.parentDepartmentId)
                ?: return@withContext OrganisationActionResult.Failure("Selected parent department does not exist.")
            if (input.departmentId != null && wouldCreateDepartmentCycle(input.departmentId, parentDept.departmentId)) {
                return@withContext OrganisationActionResult.Failure(
                    "Parent department selection creates a circular department hierarchy."
                )
            }
        }

        if (input.headEmployeeProfileId != null) {
            database.employeeProfileDao().getById(input.headEmployeeProfileId)
                ?: return@withContext OrganisationActionResult.Failure(
                    "Selected department manager profile could not be found."
                )
        }

        val now = System.currentTimeMillis()
        if (input.departmentId == null) {
            val newId = database.departmentDao().insertDepartment(
                DepartmentEntity(
                    departmentCode = cleanCode,
                    name = cleanName,
                    description = cleanDescription,
                    isActive = true,
                    parentDepartmentId = input.parentDepartmentId,
                    headEmployeeProfileId = input.headEmployeeProfileId,
                    officeLocation = cleanOffice,
                    contactEmail = cleanEmail,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = actorUserId,
                actionType = AuditActionType.DEPARTMENT_CONFIG_UPDATED,
                moduleCode = "MOD_06_HR_ORG",
                recordReference = cleanCode,
                summary = "Created department $cleanName ($cleanCode).",
                details = "Location=${cleanOffice.ifBlank { "Unspecified" }}",
                timestampEpochMillis = now
            )
            OrganisationActionResult.Success("Created department $cleanName ($cleanCode).", newId)
        } else {
            val existing = database.departmentDao().getDepartmentById(input.departmentId)
                ?: return@withContext OrganisationActionResult.Failure("Department record not found.")
            database.departmentDao().updateDepartmentDetails(
                departmentId = existing.departmentId,
                departmentCode = cleanCode,
                name = cleanName,
                description = cleanDescription,
                parentDepartmentId = input.parentDepartmentId,
                headEmployeeProfileId = input.headEmployeeProfileId,
                officeLocation = cleanOffice,
                contactEmail = cleanEmail,
                updatedAtEpochMillis = now
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = actorUserId,
                actionType = AuditActionType.DEPARTMENT_CONFIG_UPDATED,
                moduleCode = "MOD_06_HR_ORG",
                recordReference = cleanCode,
                summary = "Updated department $cleanName ($cleanCode).",
                details = "Location=${cleanOffice.ifBlank { "Unspecified" }}",
                timestampEpochMillis = now
            )
            OrganisationActionResult.Success("Updated department $cleanName.", existing.departmentId)
        }
    }

    override suspend fun setDepartmentActiveStatus(
        actorUserId: Long,
        departmentId: Long,
        isActive: Boolean
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, DEPARTMENT_ADMIN_ROLES, "activate or deactivate departments")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val department = database.departmentDao().getDepartmentById(departmentId)
            ?: return@withContext OrganisationActionResult.Failure("Department record not found.")

        val now = System.currentTimeMillis()
        database.departmentDao().setDepartmentActive(
            departmentId = departmentId,
            isActive = isActive,
            updatedAtEpochMillis = now
        )
        val label = if (isActive) "activated" else "deactivated"
        AuditSecurityLogger.recordAuditByActorId(
            database = database,
            actorUserId = actorUserId,
            actionType = AuditActionType.DEPARTMENT_CONFIG_UPDATED,
            moduleCode = "MOD_06_HR_ORG",
            recordReference = department.departmentCode,
            summary = "${department.name} department $label.",
            details = "isActive=$isActive",
            timestampEpochMillis = now
        )
        OrganisationActionResult.Success("${department.name} department $label.", departmentId)
    }

    override suspend fun upsertJobTitle(
        actorUserId: Long,
        input: UpsertJobTitleInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "manage job titles")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanCode = input.titleCode.trim().uppercase()
        val cleanName = input.titleName.trim()
        if (cleanCode.length < 2 || !Regex("^[A-Z0-9_]{2,36}$").matches(cleanCode)) {
            return@withContext OrganisationActionResult.Failure(
                "Job title code must be 2–36 uppercase letters, digits, or underscores."
            )
        }
        ValidationUtils.validateJobTitle(cleanName)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }

        val existingByCode = database.jobTitleDao().getJobTitleByCode(cleanCode)
        if (existingByCode != null && existingByCode.jobTitleId != input.jobTitleId) {
            return@withContext OrganisationActionResult.Failure("Job title code '$cleanCode' already exists.")
        }

        val now = System.currentTimeMillis()
        if (input.jobTitleId == null) {
            val id = database.jobTitleDao().insertJobTitle(
                JobTitleEntity(
                    titleCode = cleanCode,
                    titleName = cleanName,
                    departmentId = input.departmentId,
                    gradeLevel = input.gradeLevel.trim(),
                    defaultRoleCode = input.defaultRoleCode?.trim()?.takeIf { it.isNotEmpty() },
                    description = input.description.trim(),
                    isManagementRole = input.isManagementRole,
                    isActive = true,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            OrganisationActionResult.Success("Job title '$cleanName' created.", id)
        } else {
            val current = database.jobTitleDao().getJobTitleById(input.jobTitleId)
                ?: return@withContext OrganisationActionResult.Failure("Job title record not found.")
            database.jobTitleDao().updateJobTitle(
                current.copy(
                    titleCode = cleanCode,
                    titleName = cleanName,
                    departmentId = input.departmentId,
                    gradeLevel = input.gradeLevel.trim(),
                    defaultRoleCode = input.defaultRoleCode?.trim()?.takeIf { it.isNotEmpty() },
                    description = input.description.trim(),
                    isManagementRole = input.isManagementRole
                )
            )
            OrganisationActionResult.Success("Job title '$cleanName' updated.", current.jobTitleId)
        }
    }

    override suspend fun registerOrUpdateEmployee(
        actorUserId: Long,
        input: UpsertEmployeeInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "register or update employees")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanEmpNo = input.employeeNumber.trim().uppercase()
        val cleanFirst = input.firstName.trim()
        val cleanLast = input.lastName.trim()
        val cleanEmail = input.email.trim().lowercase()
        val cleanPhone = input.phoneNumber.trim()
        val cleanJobTitle = input.jobTitle.trim()
        val cleanWorkLocation = input.workLocation.trim()

        ValidationUtils.validateEmployeeNumber(cleanEmpNo)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        if (cleanFirst.length < 2) {
            return@withContext OrganisationActionResult.Failure("Employee first name must be at least 2 characters.")
        }
        if (cleanLast.length < 2) {
            return@withContext OrganisationActionResult.Failure("Employee last name must be at least 2 characters.")
        }
        if (!ValidationUtils.isValidEmail(cleanEmail)) {
            return@withContext OrganisationActionResult.Failure("Enter a valid employee contact email address.")
        }
        if (!ValidationUtils.isValidPhoneNumber(cleanPhone)) {
            return@withContext OrganisationActionResult.Failure("Enter a valid employee contact phone number.")
        }
        ValidationUtils.validateJobTitle(cleanJobTitle)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        if (cleanWorkLocation.length < 2) {
            return@withContext OrganisationActionResult.Failure("Work location is required.")
        }
        if (input.startDateEpochDay <= 0L) {
            return@withContext OrganisationActionResult.Failure("Valid employment start date is required.")
        }

        val duplicateEmpNo = database.employeeProfileDao().getByEmployeeNumber(cleanEmpNo)
        if (duplicateEmpNo != null && duplicateEmpNo.employeeProfileId != input.employeeProfileId) {
            return@withContext OrganisationActionResult.Failure(
                "Employee number '$cleanEmpNo' is already assigned to another employee."
            )
        }
        val duplicateEmail = database.employeeProfileDao().getByEmail(cleanEmail)
        if (duplicateEmail != null && duplicateEmail.employeeProfileId != input.employeeProfileId) {
            return@withContext OrganisationActionResult.Failure(
                "Email '$cleanEmail' is already assigned to another employee (${duplicateEmail.employeeNumber})."
            )
        }

        val targetDept = input.departmentId?.let { deptId ->
            val dept = database.departmentDao().getDepartmentById(deptId)
                ?: return@withContext OrganisationActionResult.Failure("Selected department does not exist.")
            if (!dept.isActive && input.employeeProfileId == null) {
                return@withContext OrganisationActionResult.Failure(
                    "Cannot assign a new employee to inactive department '${dept.name}'."
                )
            }
            dept
        }

        if (input.supervisorEmployeeId != null) {
            if (input.employeeProfileId != null && input.supervisorEmployeeId == input.employeeProfileId) {
                return@withContext OrganisationActionResult.Failure("An employee cannot supervise themselves.")
            }
            database.employeeProfileDao().getById(input.supervisorEmployeeId)
                ?: return@withContext OrganisationActionResult.Failure("Selected supervisor profile does not exist.")
            if (input.employeeProfileId != null &&
                wouldCreateSupervisorCycle(input.employeeProfileId, input.supervisorEmployeeId)
            ) {
                return@withContext OrganisationActionResult.Failure(
                    "Selected supervisor creates a circular reporting hierarchy."
                )
            }
        }

        if (input.linkUserId != null) {
            val linkError = validateUserAccountLink(input.linkUserId, input.employeeProfileId)
            if (linkError != null) return@withContext OrganisationActionResult.Failure(linkError)
        }

        val now = System.currentTimeMillis()
        val fullName = "$cleanFirst $cleanLast"
        val resolvedAvailable = input.isFieldAvailable && input.employmentStatus == EmployeeEmploymentStatus.ACTIVE

        if (input.employeeProfileId == null) {
            val savedId = database.withTransaction {
                val newId = database.employeeProfileDao().insertProfileStrict(
                    EmployeeProfileEntity(
                        userId = input.linkUserId,
                        employeeNumber = cleanEmpNo,
                        firstName = cleanFirst,
                        lastName = cleanLast,
                        fullName = fullName,
                        email = cleanEmail,
                        phoneNumber = cleanPhone,
                        departmentId = targetDept?.departmentId,
                        jobTitleId = input.jobTitleId,
                        jobTitle = cleanJobTitle,
                        employmentType = input.employmentType.code,
                        startDateEpochDay = input.startDateEpochDay,
                        employmentStatus = input.employmentStatus.code,
                        supervisorEmployeeId = input.supervisorEmployeeId,
                        workLocation = cleanWorkLocation,
                        isFieldAvailable = resolvedAvailable,
                        isDemonstrationData = false,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                database.employeeOrgRecordsDao().insertEmploymentHistory(
                    EmployeeEmploymentHistoryEntity(
                        employeeProfileId = newId,
                        eventType = "APPOINTED",
                        departmentId = targetDept?.departmentId,
                        departmentNameSnapshot = targetDept?.name ?: "Unassigned",
                        jobTitleSnapshot = cleanJobTitle,
                        employmentTypeSnapshot = input.employmentType.code,
                        employmentStatusSnapshot = input.employmentStatus.code,
                        workLocationSnapshot = cleanWorkLocation,
                        effectiveDateEpochDay = input.startDateEpochDay,
                        recordedByUserId = actorUserId,
                        notes = "Employee profile registered in municipal directory.",
                        createdAtEpochMillis = now
                    )
                )
                if (input.supervisorEmployeeId != null) {
                    database.employeeOrgRecordsDao().insertReportingRelationship(
                        ReportingRelationshipEntity(
                            employeeProfileId = newId,
                            supervisorEmployeeProfileId = input.supervisorEmployeeId,
                            departmentId = targetDept?.departmentId,
                            relationshipType = ReportingRelationshipType.DIRECT.code,
                            effectiveDateEpochDay = input.startDateEpochDay,
                            isActive = true,
                            assignedByUserId = actorUserId,
                            notes = "Initial direct reporting line.",
                            createdAtEpochMillis = now
                        )
                    )
                }
                newId
            }
            OrganisationActionResult.Success("Registered employee $fullName ($cleanEmpNo).", savedId)
        } else {
            val existing = database.employeeProfileDao().getById(input.employeeProfileId)
                ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")
            database.withTransaction {
                database.employeeProfileDao().updateProfile(
                    existing.copy(
                        userId = input.linkUserId,
                        employeeNumber = cleanEmpNo,
                        firstName = cleanFirst,
                        lastName = cleanLast,
                        fullName = fullName,
                        email = cleanEmail,
                        phoneNumber = cleanPhone,
                        departmentId = targetDept?.departmentId,
                        jobTitleId = input.jobTitleId,
                        jobTitle = cleanJobTitle,
                        employmentType = input.employmentType.code,
                        startDateEpochDay = input.startDateEpochDay,
                        employmentStatus = input.employmentStatus.code,
                        supervisorEmployeeId = input.supervisorEmployeeId,
                        workLocation = cleanWorkLocation,
                        isFieldAvailable = resolvedAvailable,
                        updatedAtEpochMillis = now
                    )
                )
                if (existing.supervisorEmployeeId != input.supervisorEmployeeId) {
                    val today = LocalDate.now().toEpochDay()
                    database.employeeOrgRecordsDao().deactivateActiveRelationshipsByType(
                        employeeProfileId = existing.employeeProfileId,
                        relationshipType = ReportingRelationshipType.DIRECT.code,
                        endDateEpochDay = today
                    )
                    if (input.supervisorEmployeeId != null) {
                        database.employeeOrgRecordsDao().insertReportingRelationship(
                            ReportingRelationshipEntity(
                                employeeProfileId = existing.employeeProfileId,
                                supervisorEmployeeProfileId = input.supervisorEmployeeId,
                                departmentId = targetDept?.departmentId,
                                relationshipType = ReportingRelationshipType.DIRECT.code,
                                effectiveDateEpochDay = today,
                                isActive = true,
                                assignedByUserId = actorUserId,
                                notes = "Supervisor updated during employee profile maintenance.",
                                createdAtEpochMillis = now
                            )
                        )
                    }
                }
                if (existing.jobTitle != cleanJobTitle ||
                    existing.departmentId != targetDept?.departmentId ||
                    existing.employmentStatus != input.employmentStatus.code
                ) {
                    database.employeeOrgRecordsDao().insertEmploymentHistory(
                        EmployeeEmploymentHistoryEntity(
                            employeeProfileId = existing.employeeProfileId,
                            eventType = "PROFILE_UPDATED",
                            departmentId = targetDept?.departmentId,
                            departmentNameSnapshot = targetDept?.name ?: "Unassigned",
                            jobTitleSnapshot = cleanJobTitle,
                            employmentTypeSnapshot = input.employmentType.code,
                            employmentStatusSnapshot = input.employmentStatus.code,
                            workLocationSnapshot = cleanWorkLocation,
                            effectiveDateEpochDay = LocalDate.now().toEpochDay(),
                            recordedByUserId = actorUserId,
                            notes = "Employee profile updated by authorised HR/Admin officer.",
                            createdAtEpochMillis = now
                        )
                    )
                }
            }
            OrganisationActionResult.Success("Updated employee $fullName ($cleanEmpNo).", existing.employeeProfileId)
        }
    }

    override suspend fun updateEmployeeStatus(
        actorUserId: Long,
        employeeProfileId: Long,
        newStatus: EmployeeEmploymentStatus,
        isFieldAvailable: Boolean,
        reason: String
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "change employment status")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanReason = reason.trim()
        if (cleanReason.length < 3) {
            return@withContext OrganisationActionResult.Failure(
                "Please provide a brief reason for the employment status change."
            )
        }

        val profile = database.employeeProfileDao().getById(employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")
        val dept = profile.departmentId?.let { database.departmentDao().getDepartmentById(it) }
        val now = System.currentTimeMillis()
        val resolvedAvailability = isFieldAvailable && newStatus == EmployeeEmploymentStatus.ACTIVE

        database.withTransaction {
            database.employeeProfileDao().updateEmploymentStatus(
                employeeProfileId = employeeProfileId,
                employmentStatus = newStatus.code,
                isFieldAvailable = resolvedAvailability,
                updatedAtEpochMillis = now
            )
            database.employeeOrgRecordsDao().insertEmploymentHistory(
                EmployeeEmploymentHistoryEntity(
                    employeeProfileId = employeeProfileId,
                    eventType = "STATUS_CHANGED",
                    departmentId = dept?.departmentId,
                    departmentNameSnapshot = dept?.name ?: "Unassigned",
                    jobTitleSnapshot = profile.jobTitle,
                    employmentTypeSnapshot = profile.employmentType,
                    employmentStatusSnapshot = newStatus.code,
                    workLocationSnapshot = profile.workLocation,
                    effectiveDateEpochDay = LocalDate.now().toEpochDay(),
                    recordedByUserId = actorUserId,
                    notes = "Status set to ${newStatus.displayName}: $cleanReason",
                    createdAtEpochMillis = now
                )
            )
        }

        OrganisationActionResult.Success(
            "Updated status for ${profile.fullName.ifBlank { profile.employeeNumber }} to ${newStatus.displayName}.",
            employeeProfileId
        )
    }

    override suspend fun recordTransferOrPromotion(
        actorUserId: Long,
        input: RecordTransferOrPromotionInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "record transfers or promotions")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanTitle = input.toJobTitle.trim()
        val cleanLocation = input.toWorkLocation.trim()
        val cleanReason = input.reason.trim()

        ValidationUtils.validateJobTitle(cleanTitle)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        if (cleanLocation.length < 2) {
            return@withContext OrganisationActionResult.Failure("Target work location is required.")
        }
        ValidationUtils.validateTransferReason(cleanReason)?.let {
            return@withContext OrganisationActionResult.Failure(it)
        }
        if (input.effectiveDateEpochDay <= 0L) {
            return@withContext OrganisationActionResult.Failure("Valid effective date is required.")
        }

        val profile = database.employeeProfileDao().getById(input.employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")
        val fromDept = profile.departmentId?.let { database.departmentDao().getDepartmentById(it) }
        val toDept = input.toDepartmentId?.let { deptId ->
            val dept = database.departmentDao().getDepartmentById(deptId)
                ?: return@withContext OrganisationActionResult.Failure("Target department does not exist.")
            if (!dept.isActive) {
                return@withContext OrganisationActionResult.Failure(
                    "Cannot transfer employee to inactive department '${dept.name}'."
                )
            }
            dept
        }

        if (input.newSupervisorEmployeeId != null) {
            if (input.newSupervisorEmployeeId == profile.employeeProfileId) {
                return@withContext OrganisationActionResult.Failure("An employee cannot supervise themselves.")
            }
            database.employeeProfileDao().getById(input.newSupervisorEmployeeId)
                ?: return@withContext OrganisationActionResult.Failure("Selected new supervisor profile not found.")
            if (wouldCreateSupervisorCycle(profile.employeeProfileId, input.newSupervisorEmployeeId)) {
                return@withContext OrganisationActionResult.Failure(
                    "Selected supervisor creates a circular reporting hierarchy."
                )
            }
        }

        val now = System.currentTimeMillis()
        val year = LocalDate.now().year
        val nextSeq = (database.employeeOrgRecordsDao().getMaxTransferId() ?: 0L) + 1L
        val transferRef = String.format(Locale.US, "TRF-%d-%05d", year, nextSeq)

        val transferId = database.withTransaction {
            val insertedTransferId = database.employeeOrgRecordsDao().insertTransfer(
                EmployeeTransferEntity(
                    transferReference = transferRef,
                    employeeProfileId = profile.employeeProfileId,
                    actionType = input.actionType.code,
                    fromDepartmentId = fromDept?.departmentId,
                    fromDepartmentName = fromDept?.name,
                    toDepartmentId = toDept?.departmentId,
                    toDepartmentName = toDept?.name,
                    fromJobTitle = profile.jobTitle,
                    toJobTitle = cleanTitle,
                    fromWorkLocation = profile.workLocation.ifBlank { null },
                    toWorkLocation = cleanLocation,
                    effectiveDateEpochDay = input.effectiveDateEpochDay,
                    reason = cleanReason,
                    approvedByUserId = actorUserId,
                    createdAtEpochMillis = now
                )
            )

            // Updates profile department/title/location WITHOUT removing existing Batch 5 request_assignments.
            database.employeeProfileDao().updateAssignmentAndTitle(
                employeeProfileId = profile.employeeProfileId,
                departmentId = toDept?.departmentId,
                jobTitleId = input.toJobTitleId ?: profile.jobTitleId,
                jobTitle = cleanTitle,
                workLocation = cleanLocation,
                updatedAtEpochMillis = now
            )

            if (input.newSupervisorEmployeeId != null) {
                database.employeeProfileDao().updateSupervisor(
                    employeeProfileId = profile.employeeProfileId,
                    supervisorEmployeeId = input.newSupervisorEmployeeId,
                    updatedAtEpochMillis = now
                )
                database.employeeOrgRecordsDao().deactivateActiveRelationshipsByType(
                    employeeProfileId = profile.employeeProfileId,
                    relationshipType = ReportingRelationshipType.DIRECT.code,
                    endDateEpochDay = input.effectiveDateEpochDay
                )
                database.employeeOrgRecordsDao().insertReportingRelationship(
                    ReportingRelationshipEntity(
                        employeeProfileId = profile.employeeProfileId,
                        supervisorEmployeeProfileId = input.newSupervisorEmployeeId,
                        departmentId = toDept?.departmentId,
                        relationshipType = ReportingRelationshipType.DIRECT.code,
                        effectiveDateEpochDay = input.effectiveDateEpochDay,
                        isActive = true,
                        assignedByUserId = actorUserId,
                        notes = "Updated via ${input.actionType.displayName} ($transferRef)",
                        createdAtEpochMillis = now
                    )
                )
            }

            database.employeeOrgRecordsDao().insertEmploymentHistory(
                EmployeeEmploymentHistoryEntity(
                    employeeProfileId = profile.employeeProfileId,
                    eventType = input.actionType.code,
                    departmentId = toDept?.departmentId,
                    departmentNameSnapshot = toDept?.name ?: "Unassigned",
                    jobTitleSnapshot = cleanTitle,
                    employmentTypeSnapshot = profile.employmentType,
                    employmentStatusSnapshot = profile.employmentStatus,
                    workLocationSnapshot = cleanLocation,
                    effectiveDateEpochDay = input.effectiveDateEpochDay,
                    recordedByUserId = actorUserId,
                    notes = "$transferRef · $cleanReason",
                    createdAtEpochMillis = now
                )
            )

            insertedTransferId
        }

        OrganisationActionResult.Success(
            "Recorded ${input.actionType.displayName} ($transferRef) for ${profile.fullName.ifBlank { profile.employeeNumber }}.",
            transferId
        )
    }

    override suspend fun assignSupervisor(
        actorUserId: Long,
        input: AssignReportingRelationshipInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "assign supervisors and reporting lines")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        if (input.employeeProfileId == input.supervisorEmployeeProfileId) {
            return@withContext OrganisationActionResult.Failure(
                "An employee cannot be assigned as their own supervisor."
            )
        }
        val employee = database.employeeProfileDao().getById(input.employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")
        val supervisor = database.employeeProfileDao().getById(input.supervisorEmployeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Supervisor profile not found.")

        if (wouldCreateSupervisorCycle(employee.employeeProfileId, supervisor.employeeProfileId)) {
            return@withContext OrganisationActionResult.Failure(
                "Cannot assign supervisor: this would create a circular reporting loop."
            )
        }

        val now = System.currentTimeMillis()
        val relationshipId = database.withTransaction {
            database.employeeOrgRecordsDao().deactivateActiveRelationshipsByType(
                employeeProfileId = employee.employeeProfileId,
                relationshipType = input.relationshipType.code,
                endDateEpochDay = input.effectiveDateEpochDay
            )
            if (input.relationshipType == ReportingRelationshipType.DIRECT) {
                database.employeeProfileDao().updateSupervisor(
                    employeeProfileId = employee.employeeProfileId,
                    supervisorEmployeeId = supervisor.employeeProfileId,
                    updatedAtEpochMillis = now
                )
            }
            database.employeeOrgRecordsDao().insertReportingRelationship(
                ReportingRelationshipEntity(
                    employeeProfileId = employee.employeeProfileId,
                    supervisorEmployeeProfileId = supervisor.employeeProfileId,
                    departmentId = input.departmentId ?: employee.departmentId,
                    relationshipType = input.relationshipType.code,
                    effectiveDateEpochDay = input.effectiveDateEpochDay,
                    isActive = true,
                    assignedByUserId = actorUserId,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    createdAtEpochMillis = now
                )
            )
        }

        OrganisationActionResult.Success(
            "Assigned ${supervisor.fullName.ifBlank { supervisor.employeeNumber }} as ${input.relationshipType.displayName}.",
            relationshipId
        )
    }

    override suspend fun linkEmployeeToUserAccount(
        actorUserId: Long,
        employeeProfileId: Long,
        targetUserId: Long?
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "link employee profiles to user accounts")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val profile = database.employeeProfileDao().getById(employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")

        if (targetUserId != null) {
            val linkError = validateUserAccountLink(targetUserId, employeeProfileId)
            if (linkError != null) return@withContext OrganisationActionResult.Failure(linkError)
        }

        val now = System.currentTimeMillis()
        val dept = profile.departmentId?.let { database.departmentDao().getDepartmentById(it) }
        val linkedEmail = targetUserId?.let { database.userDao().getUserById(it)?.email }

        database.withTransaction {
            // Only updates the profile's userId link; NEVER alters user_roles or grants privileged roles.
            database.employeeProfileDao().updateUserAccountLink(
                employeeProfileId = employeeProfileId,
                userId = targetUserId,
                updatedAtEpochMillis = now
            )
            database.employeeOrgRecordsDao().insertEmploymentHistory(
                EmployeeEmploymentHistoryEntity(
                    employeeProfileId = employeeProfileId,
                    eventType = if (targetUserId != null) "ACCOUNT_LINKED" else "ACCOUNT_UNLINKED",
                    departmentId = dept?.departmentId,
                    departmentNameSnapshot = dept?.name ?: "Unassigned",
                    jobTitleSnapshot = profile.jobTitle,
                    employmentTypeSnapshot = profile.employmentType,
                    employmentStatusSnapshot = profile.employmentStatus,
                    workLocationSnapshot = profile.workLocation,
                    effectiveDateEpochDay = LocalDate.now().toEpochDay(),
                    recordedByUserId = actorUserId,
                    notes = if (linkedEmail != null) {
                        "Linked employee profile to existing staff account $linkedEmail without elevating roles."
                    } else {
                        "Unlinked user login account from employee profile."
                    },
                    createdAtEpochMillis = now
                )
            )
        }

        val msg = if (linkedEmail != null) {
            "Linked employee ${profile.employeeNumber} to user account $linkedEmail."
        } else {
            "Unlinked user account from employee ${profile.employeeNumber}."
        }
        OrganisationActionResult.Success(msg, employeeProfileId)
    }

    override suspend fun attemptSelfPrivilegeGrant(
        actorUserId: Long,
        targetUserId: Long,
        requestedRole: UserRoleType
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        val actorRel = database.userDao().getUserWithRolesById(actorUserId)
        val actorEmail = actorRel?.user?.email ?: "user#$actorUserId"
        val actorRole = actorRel?.roles?.firstOrNull()?.roleCode ?: "UNKNOWN"
        AuditSecurityLogger.recordSecurityEvent(
            database = database,
            eventType = SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED,
            severity = SecuritySeverity.HIGH,
            actorUserId = actorUserId,
            actorIdentifier = actorEmail,
            actorRoleCode = actorRole,
            moduleCode = "MOD_08_SECURITY",
            recordReference = "USER-$targetUserId-${requestedRole.roleCode}",
            description = "Blocked unauthorised attempt to grant ${requestedRole.roleCode} to userId=$targetUserId from Organisation module."
        )
        if (actorUserId == targetUserId) {
            return@withContext OrganisationActionResult.Failure(
                "Security policy violation: users cannot grant themselves privileged roles (${requestedRole.displayName})."
            )
        }
        OrganisationActionResult.Failure(
            "Employee administration does not permit assigning login roles (${requestedRole.displayName})."
        )
    }

    override suspend fun addEmployeeSkill(
        actorUserId: Long,
        input: AddEmployeeSkillInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "record employee skills")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val cleanName = input.skillName.trim()
        val cleanCode = input.skillCode.trim().uppercase().ifBlank {
            cleanName.uppercase().replace(Regex("[^A-Z0-9]+"), "_").trim('_').take(32)
        }
        if (cleanName.length < 2) {
            return@withContext OrganisationActionResult.Failure("Skill name must be at least 2 characters.")
        }
        database.employeeProfileDao().getById(input.employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")

        if (input.categoryId != null) {
            database.maintenanceCategoryDao().getActiveCategories()
                .firstOrNull { it.categoryId == input.categoryId }
                ?: return@withContext OrganisationActionResult.Failure(
                    "Selected maintenance category does not exist or is inactive."
                )
        }

        val id = database.employeeSkillDao().insertSkill(
            EmployeeSkillEntity(
                employeeProfileId = input.employeeProfileId,
                skillCode = cleanCode.ifBlank { "SKILL" },
                skillName = cleanName,
                categoryId = input.categoryId,
                proficiencyLevel = input.proficiencyLevel.code,
                verifiedAtEpochMillis = System.currentTimeMillis()
            )
        )
        OrganisationActionResult.Success("Added skill '$cleanName'.", id)
    }

    override suspend fun removeEmployeeSkill(
        actorUserId: Long,
        employeeSkillId: Long
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "remove employee skills")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val deleted = database.employeeSkillDao().deleteSkillById(employeeSkillId)
        if (deleted > 0) {
            OrganisationActionResult.Success("Skill removed.")
        } else {
            OrganisationActionResult.Failure("Skill record not found.")
        }
    }

    override suspend fun addEmployeeQualification(
        actorUserId: Long,
        input: AddEmployeeQualificationInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "record employee qualifications")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        if (input.qualificationTitle.trim().length < 2) {
            return@withContext OrganisationActionResult.Failure("Qualification title is required.")
        }
        if (input.institutionName.trim().length < 2) {
            return@withContext OrganisationActionResult.Failure("Institution name is required.")
        }
        if (input.completionYear.trim().length != 4 || input.completionYear.trim().toIntOrNull() == null) {
            return@withContext OrganisationActionResult.Failure("Enter a valid 4-digit completion year.")
        }
        database.employeeProfileDao().getById(input.employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")

        val id = database.employeeOrgRecordsDao().insertQualification(
            EmployeeQualificationEntity(
                employeeProfileId = input.employeeProfileId,
                qualificationTitle = input.qualificationTitle.trim(),
                institutionName = input.institutionName.trim(),
                nqfOrLevel = input.nqfOrLevel.trim().ifBlank { "Specified" },
                fieldOfStudy = input.fieldOfStudy.trim().ifBlank { "General" },
                completionYear = input.completionYear.trim(),
                isVerified = input.isVerified,
                verifiedByUserId = if (input.isVerified) actorUserId else null,
                recordedAtEpochMillis = System.currentTimeMillis()
            )
        )
        OrganisationActionResult.Success("Qualification recorded.", id)
    }

    override suspend fun removeEmployeeQualification(
        actorUserId: Long,
        qualificationId: Long
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "remove qualifications")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val deleted = database.employeeOrgRecordsDao().deleteQualificationById(qualificationId)
        if (deleted > 0) {
            OrganisationActionResult.Success("Qualification removed.")
        } else {
            OrganisationActionResult.Failure("Qualification record not found.")
        }
    }

    override suspend fun addEmployeeCertification(
        actorUserId: Long,
        input: AddEmployeeCertificationInput
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "record employee certifications")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        if (input.certificationName.trim().length < 2) {
            return@withContext OrganisationActionResult.Failure("Certification name is required.")
        }
        if (input.issuingAuthority.trim().length < 2) {
            return@withContext OrganisationActionResult.Failure("Issuing authority is required.")
        }
        if (input.issuedDateEpochDay != null && input.expiryDateEpochDay != null &&
            input.expiryDateEpochDay < input.issuedDateEpochDay
        ) {
            return@withContext OrganisationActionResult.Failure(
                "Certification expiry date cannot be before issue date."
            )
        }
        database.employeeProfileDao().getById(input.employeeProfileId)
            ?: return@withContext OrganisationActionResult.Failure("Employee profile not found.")

        val id = database.employeeOrgRecordsDao().insertCertification(
            EmployeeCertificationEntity(
                employeeProfileId = input.employeeProfileId,
                certificationName = input.certificationName.trim(),
                issuingAuthority = input.issuingAuthority.trim(),
                certificateNumber = input.certificateNumber?.trim()?.takeIf { it.isNotEmpty() },
                issuedDateEpochDay = input.issuedDateEpochDay,
                expiryDateEpochDay = input.expiryDateEpochDay,
                certificationStatus = input.status.code,
                recordedByUserId = actorUserId,
                recordedAtEpochMillis = System.currentTimeMillis()
            )
        )
        OrganisationActionResult.Success("Certification recorded.", id)
    }

    override suspend fun removeEmployeeCertification(
        actorUserId: Long,
        certificationId: Long
    ): OrganisationActionResult = withContext(Dispatchers.IO) {
        val authError = verifyAuthorizedRole(actorUserId, EMPLOYEE_ADMIN_ROLES, "remove certifications")
        if (authError != null) return@withContext OrganisationActionResult.Failure(authError)

        val deleted = database.employeeOrgRecordsDao().deleteCertificationById(certificationId)
        if (deleted > 0) {
            OrganisationActionResult.Success("Certification removed.")
        } else {
            OrganisationActionResult.Failure("Certification record not found.")
        }
    }

    private suspend fun verifyAuthorizedRole(
        actorUserId: Long,
        allowedRoles: Set<UserRoleType>,
        actionDescription: String
    ): String? {
        val actor = database.userDao().getUserWithRolesById(actorUserId)
            ?: return "Authenticated staff user record could not be verified."
        if (!actor.user.isActive || AccountStatus.fromCode(actor.user.accountStatus) != AccountStatus.ACTIVE) {
            return "Only active accounts may $actionDescription."
        }
        val actorRoles = actor.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }.toSet()
        if (actorRoles.none { it in allowedRoles }) {
            val allowedNames = allowedRoles.joinToString(" or ") { it.displayName }
            return "Access denied: only $allowedNames may $actionDescription."
        }
        return null
    }

    private suspend fun validateUserAccountLink(
        targetUserId: Long,
        targetEmployeeProfileId: Long?
    ): String? {
        val userWithRoles = database.userDao().getUserWithRolesById(targetUserId)
            ?: return "Selected user account does not exist."
        val mappedRoles = userWithRoles.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }
        if (mappedRoles.none { it.isEmployeeRole }) {
            return "Selected account (${userWithRoles.user.email}) is a non-staff account. Employee linking cannot grant privileged staff roles."
        }
        val existingLink = database.employeeProfileDao().getByUserId(targetUserId)
        if (existingLink != null && existingLink.employeeProfileId != targetEmployeeProfileId) {
            return "User account ${userWithRoles.user.email} is already linked to employee ${existingLink.employeeNumber}."
        }
        return null
    }

    private suspend fun wouldCreateSupervisorCycle(
        employeeProfileId: Long,
        proposedSupervisorId: Long
    ): Boolean {
        val allProfilesById = database.employeeProfileDao().getAllProfiles()
            .associateBy { it.employeeProfileId }
        val visited = mutableSetOf(employeeProfileId)
        var current: Long? = proposedSupervisorId
        while (current != null) {
            if (!visited.add(current)) return true
            current = allProfilesById[current]?.supervisorEmployeeId
        }
        return false
    }

    private suspend fun wouldCreateDepartmentCycle(
        departmentId: Long,
        proposedParentId: Long
    ): Boolean {
        val allDepartmentsById = database.departmentDao().getAllDepartments()
            .associateBy { it.departmentId }
        val visited = mutableSetOf(departmentId)
        var current: Long? = proposedParentId
        while (current != null) {
            if (!visited.add(current)) return true
            current = allDepartmentsById[current]?.parentDepartmentId
        }
        return false
    }

    private fun mapDepartmentDirectoryItems(
        departments: List<DepartmentEntity>,
        employees: List<EmployeeFullRecordRelation>
    ): List<DepartmentDirectoryItem> {
        val deptNameById = departments.associate { it.departmentId to it.name }
        val empById = employees.associateBy { it.profile.employeeProfileId }

        return departments.map { dept ->
            val deptEmployees = employees.filter { it.profile.departmentId == dept.departmentId }
            val headRel = dept.headEmployeeProfileId?.let { empById[it] }
            DepartmentDirectoryItem(
                departmentId = dept.departmentId,
                departmentCode = dept.departmentCode,
                name = dept.name,
                description = dept.description,
                isActive = dept.isActive,
                parentDepartmentId = dept.parentDepartmentId,
                parentDepartmentName = dept.parentDepartmentId?.let { deptNameById[it] },
                headEmployeeProfileId = dept.headEmployeeProfileId,
                headEmployeeName = headRel?.let { resolveDisplayName(it) },
                headEmployeeNumber = headRel?.profile?.employeeNumber,
                officeLocation = dept.officeLocation,
                contactEmail = dept.contactEmail,
                employeeCount = deptEmployees.size,
                activeEmployeeCount = deptEmployees.count {
                    EmployeeEmploymentStatus.fromCode(it.profile.employmentStatus) == EmployeeEmploymentStatus.ACTIVE
                },
                isDemonstrationData = dept.isDemonstrationData,
                createdAtEpochMillis = dept.createdAtEpochMillis,
                updatedAtEpochMillis = dept.updatedAtEpochMillis
            )
        }
    }

    private fun mapEmployeeSummaries(
        rows: List<EmployeeFullRecordRelation>
    ): List<EmployeeSummaryRecord> {
        val rowsById = rows.associateBy { it.profile.employeeProfileId }
        val directReportCountBySupervisor = rows
            .mapNotNull { it.profile.supervisorEmployeeId }
            .groupingBy { it }
            .eachCount()

        return rows.map { rel ->
            val p = rel.profile
            val supRel = p.supervisorEmployeeId?.let { rowsById[it] }
            val fullName = resolveDisplayName(rel)
            val firstName = p.firstName.ifBlank {
                rel.user?.firstName?.ifBlank { fullName.substringBefore(' ', fullName) }
                    ?: fullName.substringBefore(' ', fullName)
            }
            val lastName = p.lastName.ifBlank {
                rel.user?.lastName?.ifBlank { fullName.substringAfter(' ', "") }
                    ?: fullName.substringAfter(' ', "")
            }

            EmployeeSummaryRecord(
                employeeProfileId = p.employeeProfileId,
                employeeNumber = p.employeeNumber,
                userId = p.userId,
                linkedUserEmail = rel.user?.email,
                linkedRoles = rel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) },
                firstName = firstName,
                lastName = lastName,
                fullName = fullName,
                email = p.email.ifBlank { rel.user?.email.orEmpty() },
                phoneNumber = p.phoneNumber.ifBlank { rel.user?.phoneNumber.orEmpty() },
                departmentId = p.departmentId,
                departmentName = rel.department?.name,
                jobTitleId = p.jobTitleId,
                jobTitle = p.jobTitle,
                employmentType = EmploymentType.fromCode(p.employmentType),
                startDateEpochDay = p.startDateEpochDay,
                employmentStatus = EmployeeEmploymentStatus.fromCode(p.employmentStatus),
                supervisorEmployeeId = p.supervisorEmployeeId,
                supervisorName = supRel?.let { resolveDisplayName(it) },
                supervisorEmployeeNumber = supRel?.profile?.employeeNumber,
                workLocation = p.workLocation,
                isFieldAvailable = p.isFieldAvailable,
                isDemonstrationData = p.isDemonstrationData,
                skills = rel.skills.map { s ->
                    EmployeeSkillSummary(
                        employeeSkillId = s.employeeSkillId,
                        skillCode = s.skillCode,
                        skillName = s.skillName,
                        categoryId = s.categoryId,
                        proficiencyLevel = s.proficiencyLevel
                    )
                },
                qualificationsCount = rel.qualifications.size,
                certificationsCount = rel.certifications.size,
                directReportsCount = directReportCountBySupervisor[p.employeeProfileId] ?: 0
            )
        }
    }

    private fun resolveDisplayName(rel: EmployeeFullRecordRelation): String =
        rel.profile.fullName.ifBlank {
            rel.user?.fullName?.ifBlank { rel.profile.employeeNumber } ?: rel.profile.employeeNumber
        }

    private suspend fun resolveActiveRolesFromDb(actor: AuthenticatedUser?): Set<UserRoleType> {
        if (actor == null) return emptySet()
        val userWithRoles = database.userDao().getUserWithRolesById(actor.userId) ?: return emptySet()
        if (!userWithRoles.user.isActive ||
            AccountStatus.fromCode(userWithRoles.user.accountStatus) != AccountStatus.ACTIVE
        ) {
            return emptySet()
        }
        return userWithRoles.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }.toSet()
    }

    private companion object {
        val DEPARTMENT_ADMIN_ROLES = setOf(
            UserRoleType.ADMINISTRATOR,
            UserRoleType.SYSTEM_ADMINISTRATOR
        )
        val EMPLOYEE_ADMIN_ROLES = setOf(
            UserRoleType.HR_OFFICER,
            UserRoleType.ADMINISTRATOR,
            UserRoleType.SYSTEM_ADMINISTRATOR
        )
        val HR_RECORD_VIEW_ROLES = setOf(
            UserRoleType.HR_OFFICER,
            UserRoleType.ADMINISTRATOR,
            UserRoleType.SYSTEM_ADMINISTRATOR,
            UserRoleType.DEPARTMENT_MANAGER,
            UserRoleType.AUDITOR
        )
        val ORG_STRUCTURE_VIEW_ROLES = UserRoleType.entries
            .filter { it.isEmployeeRole }
            .toSet()
    }
}
