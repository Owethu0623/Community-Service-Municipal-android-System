package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.data.local.entity.ComplianceEvidenceEntity
import com.municipal.msmp.data.local.entity.ComplianceRequirementEntity
import com.municipal.msmp.data.local.entity.ComplianceReviewEntity
import com.municipal.msmp.data.local.entity.CorrectiveActionEntity
import com.municipal.msmp.data.local.entity.PerformanceEvidenceEntity
import com.municipal.msmp.data.local.entity.PerformanceIndicatorEntity
import com.municipal.msmp.data.local.entity.PerformanceResultEntity
import com.municipal.msmp.data.local.entity.PerformanceTargetEntity
import com.municipal.msmp.data.local.entity.RiskEntity
import com.municipal.msmp.data.local.entity.RiskMitigationEntity
import com.municipal.msmp.data.local.entity.RiskReviewEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.relation.ComplianceRequirementWithDetailsRelation
import com.municipal.msmp.data.local.relation.CorrectiveActionWithDetailsRelation
import com.municipal.msmp.data.local.relation.PerformanceIndicatorWithDetailsRelation
import com.municipal.msmp.data.local.relation.RiskWithDetailsRelation
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.ComplianceDashboardSummary
import com.municipal.msmp.domain.model.ComplianceDepartmentOption
import com.municipal.msmp.domain.model.ComplianceEmployeeOption
import com.municipal.msmp.domain.model.ComplianceEvidenceStatus
import com.municipal.msmp.domain.model.ComplianceEvidenceSummary
import com.municipal.msmp.domain.model.ComplianceReportsBundle
import com.municipal.msmp.domain.model.ComplianceRequirementDetailRecord
import com.municipal.msmp.domain.model.ComplianceRequirementStatus
import com.municipal.msmp.domain.model.ComplianceRequirementSummary
import com.municipal.msmp.domain.model.ComplianceReviewDecision
import com.municipal.msmp.domain.model.ComplianceReviewRecord
import com.municipal.msmp.domain.model.ComplianceRiskPerformancePolicy
import com.municipal.msmp.domain.model.CorrectiveActionReviewDecision
import com.municipal.msmp.domain.model.CorrectiveActionStatus
import com.municipal.msmp.domain.model.CorrectiveActionSummary
import com.municipal.msmp.domain.model.DepartmentPerformanceSummaryItem
import com.municipal.msmp.domain.model.IndicatorDirection
import com.municipal.msmp.domain.model.PerformanceDataClassification
import com.municipal.msmp.domain.model.PerformanceEvidenceSummary
import com.municipal.msmp.domain.model.PerformanceIndicatorDetailRecord
import com.municipal.msmp.domain.model.PerformanceIndicatorSummary
import com.municipal.msmp.domain.model.PerformanceResultSummary
import com.municipal.msmp.domain.model.PerformanceStatus
import com.municipal.msmp.domain.model.PerformanceTargetSummary
import com.municipal.msmp.domain.model.ReportingFrequency
import com.municipal.msmp.domain.model.RiskDetailRecord
import com.municipal.msmp.domain.model.RiskMitigationRecord
import com.municipal.msmp.domain.model.RiskMitigationStatus
import com.municipal.msmp.domain.model.RiskRating
import com.municipal.msmp.domain.model.RiskReviewRecord
import com.municipal.msmp.domain.model.RiskScoringConfig
import com.municipal.msmp.domain.model.RiskScoringMethod
import com.municipal.msmp.domain.model.RiskStatus
import com.municipal.msmp.domain.model.RiskSummary
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.ComplianceMutationResult
import com.municipal.msmp.domain.repository.ComplianceRiskPerformanceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class ComplianceRiskPerformanceRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : ComplianceRiskPerformanceRepository {

    private val dao = database.complianceRiskPerformanceDao()
    private val departmentDao = database.departmentDao()
    private val userDao = database.userDao()

    private val _riskScoringConfig = MutableStateFlow(
        RiskScoringConfig.defaultFor(RiskScoringMethod.MULTIPLICATIVE_5X5)
    )
    override val riskScoringConfig: StateFlow<RiskScoringConfig> = _riskScoringConfig.asStateFlow()

    override fun observeDashboardSummary(actor: AuthenticatedUser?): Flow<ComplianceDashboardSummary> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeAllComplianceRequirements(),
                dao.observeAllRisks(),
                dao.observeAllCorrectiveActions(),
                dao.observeAllPerformanceIndicators(),
                departmentDao.observeActiveDepartments()
            ) { reqRelations, riskRelations, actionRelations, indRelations, departments ->
                val today = LocalDate.now().toEpochDay()
                val reqSummaries = reqRelations.map { it.toSummary(emptyMap(), today) }
                val riskSummaries = riskRelations.map { it.toSummary(today) }
                val actionSummaries = actionRelations.map { it.toSummary(emptyMap(), today) }
                val indSummaries = indRelations.map { it.toSummary(emptyMap()) }

                val deptSummaries = departments.map { dept ->
                    val deptReqs = reqSummaries.filter { it.responsibleDepartmentId == dept.departmentId }
                    val deptRisks = riskSummaries.filter { it.responsibleDepartmentId == dept.departmentId }
                    val deptActions = actionSummaries.filter { it.responsibleDepartmentId == dept.departmentId }
                    val deptInds = indSummaries.filter { it.responsibleDepartmentId == dept.departmentId }

                    val compliantReqs = deptReqs.count {
                        it.status == ComplianceRequirementStatus.COMPLIANT ||
                            it.status == ComplianceRequirementStatus.EXEMPT
                    }
                    val rate = if (deptReqs.isEmpty()) 100 else (compliantReqs * 100) / deptReqs.size

                    DepartmentPerformanceSummaryItem(
                        departmentId = dept.departmentId,
                        departmentName = dept.name,
                        totalRequirements = deptReqs.size,
                        compliantRequirements = compliantReqs,
                        overdueRequirements = deptReqs.count { it.isOverdue },
                        openRisksCount = deptRisks.count { it.status.isActiveOpenRisk },
                        highOrCriticalRisksCount = deptRisks.count {
                            it.status.isActiveOpenRisk &&
                                (it.rating == RiskRating.HIGH || it.rating == RiskRating.CRITICAL)
                        },
                        openCorrectiveActionsCount = deptActions.count { !it.status.isClosed },
                        overdueCorrectiveActionsCount = deptActions.count { it.isOverdue },
                        indicatorsCount = deptInds.size,
                        onTrackOrExceededIndicatorsCount = deptInds.count { ind ->
                            val st = ind.latestResult?.performanceStatus
                            st == PerformanceStatus.ON_TRACK || st == PerformanceStatus.EXCEEDED
                        },
                        complianceRatePercent = rate
                    )
                }.filter {
                    it.totalRequirements > 0 || it.openRisksCount > 0 ||
                        it.openCorrectiveActionsCount > 0 || it.indicatorsCount > 0
                }

                val allResults = indRelations.flatMap { it.results }
                ComplianceDashboardSummary(
                    totalRequirements = reqSummaries.size,
                    compliantCount = reqSummaries.count { it.status == ComplianceRequirementStatus.COMPLIANT },
                    outstandingRequirementsCount = reqSummaries.count { !it.status.isClosedOrSatisfied },
                    pendingReviewRequirementsCount = reqSummaries.count {
                        it.status == ComplianceRequirementStatus.PENDING_REVIEW
                    },
                    dueSoonRequirementsCount = reqSummaries.count { it.isDueSoon },
                    overdueRequirementsCount = reqSummaries.count { it.isOverdue },
                    totalRisksCount = riskSummaries.size,
                    openRisksCount = riskSummaries.count { it.status.isActiveOpenRisk },
                    highOrCriticalOpenRisksCount = riskSummaries.count {
                        it.status.isActiveOpenRisk &&
                            (it.rating == RiskRating.HIGH || it.rating == RiskRating.CRITICAL)
                    },
                    overdueRiskReviewsCount = riskSummaries.count { it.isReviewOverdue },
                    openCorrectiveActionsCount = actionSummaries.count { !it.status.isClosed },
                    overdueCorrectiveActionsCount = actionSummaries.count { it.isOverdue },
                    awaitingActionClosureCount = actionSummaries.count {
                        it.status == CorrectiveActionStatus.EVIDENCE_SUBMITTED
                    },
                    totalIndicatorsCount = indSummaries.size,
                    onTrackIndicatorsCount = indSummaries.count { ind ->
                        val st = ind.latestResult?.performanceStatus
                        st == PerformanceStatus.ON_TRACK || st == PerformanceStatus.EXCEEDED
                    },
                    offTrackOrAtRiskIndicatorsCount = indSummaries.count { ind ->
                        val st = ind.latestResult?.performanceStatus
                        st == PerformanceStatus.AT_RISK || st == PerformanceStatus.OFF_TRACK
                    },
                    demonstrationResultsCount = allResults.count {
                        PerformanceDataClassification.fromCode(it.result.dataClassification) ==
                            PerformanceDataClassification.DEMONSTRATION
                    },
                    actualVerifiedResultsCount = allResults.count {
                        PerformanceDataClassification.fromCode(it.result.dataClassification) ==
                            PerformanceDataClassification.ACTUAL_VERIFIED
                    },
                    estimatedResultsCount = allResults.count {
                        PerformanceDataClassification.fromCode(it.result.dataClassification) ==
                            PerformanceDataClassification.ESTIMATED
                    },
                    departmentSummaries = deptSummaries
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeComplianceRequirements(): Flow<List<ComplianceRequirementSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeAllComplianceRequirements(),
                userDao.observeAllUsersWithRoles()
            ) { list, users ->
                val userMap = users.associate { it.user.userId to it.user }
                val today = LocalDate.now().toEpochDay()
                list.map { it.toSummary(userMap, today) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeComplianceRequirementDetail(requirementId: Long): Flow<ComplianceRequirementDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeComplianceRequirementById(requirementId),
                dao.observeAllCorrectiveActions(),
                userDao.observeAllUsersWithRoles(),
                departmentDao.observeAllDepartments()
            ) { rel, allActions, users, departments ->
                if (rel == null) {
                    null
                } else {
                    val userMap = users.associate { it.user.userId to it.user }
                    val deptMap = departments.associateBy { it.departmentId }
                    val today = LocalDate.now().toEpochDay()
                    val summary = rel.toSummary(userMap, today)
                    val evidence = rel.evidenceList
                        .sortedByDescending { it.uploadedAtEpochMillis }
                        .map { ev ->
                            ComplianceEvidenceSummary(
                                evidenceId = ev.evidenceId,
                                requirementId = ev.requirementId,
                                title = ev.title,
                                description = ev.description,
                                fileName = ev.fileName,
                                relativeStoragePath = ev.relativeStoragePath,
                                mimeType = ev.mimeType,
                                fileSizeBytes = ev.fileSizeBytes,
                                evidenceStatus = ComplianceEvidenceStatus.fromCode(ev.evidenceStatus),
                                isDemonstrationData = ev.isDemonstrationData,
                                uploadedByUserId = ev.uploadedByUserId,
                                uploadedByName = userMap[ev.uploadedByUserId]?.fullName
                                    ?: "User #${ev.uploadedByUserId}",
                                uploadedAtEpochMillis = ev.uploadedAtEpochMillis
                            )
                        }
                    val reviews = rel.reviews
                        .sortedByDescending { it.reviewedAtEpochMillis }
                        .map { rev ->
                            ComplianceReviewRecord(
                                reviewId = rev.reviewId,
                                requirementId = rev.requirementId,
                                evidenceId = rev.evidenceId,
                                reviewerUserId = rev.reviewerUserId,
                                reviewerName = userMap[rev.reviewerUserId]?.fullName
                                    ?: "User #${rev.reviewerUserId}",
                                reviewerRoleCode = rev.reviewerRoleCode,
                                decision = ComplianceReviewDecision.fromCode(rev.decision),
                                previousStatus = ComplianceRequirementStatus.fromCode(rev.previousRequirementStatus),
                                resultingStatus = ComplianceRequirementStatus.fromCode(rev.resultingRequirementStatus),
                                reviewNotes = rev.reviewNotes,
                                isDemonstrationData = rev.isDemonstrationData,
                                reviewedAtEpochMillis = rev.reviewedAtEpochMillis
                            )
                        }
                    val linkedActions = allActions
                        .filter { it.action.complianceRequirementId == requirementId }
                        .map { it.toSummary(userMap, today, deptMap) }

                    ComplianceRequirementDetailRecord(
                        summary = summary,
                        evidenceList = evidence,
                        reviews = reviews,
                        linkedActions = linkedActions
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeRisks(): Flow<List<RiskSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            dao.observeAllRisks().map { list ->
                val today = LocalDate.now().toEpochDay()
                list.map { it.toSummary(today) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeRiskDetail(riskId: Long): Flow<RiskDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeRiskById(riskId),
                dao.observeAllCorrectiveActions(),
                userDao.observeAllUsersWithRoles(),
                departmentDao.observeAllDepartments()
            ) { rel, allActions, users, departments ->
                if (rel == null) {
                    null
                } else {
                    val userMap = users.associate { it.user.userId to it.user }
                    val deptMap = departments.associateBy { it.departmentId }
                    val today = LocalDate.now().toEpochDay()
                    val summary = rel.toSummary(today)
                    val mitigations = rel.mitigations
                        .sortedBy { it.targetDateEpochDay }
                        .map { m ->
                            RiskMitigationRecord(
                                mitigationId = m.mitigationId,
                                riskId = m.riskId,
                                controlTitle = m.controlTitle,
                                actionPlan = m.actionPlan,
                                ownerUserId = m.ownerUserId,
                                ownerName = m.ownerUserId?.let { userMap[it]?.fullName },
                                targetDateEpochDay = m.targetDateEpochDay,
                                mitigationStatus = RiskMitigationStatus.fromCode(m.mitigationStatus),
                                effectivenessNote = m.effectivenessNote,
                                isDemonstrationData = m.isDemonstrationData,
                                updatedAtEpochMillis = m.updatedAtEpochMillis
                            )
                        }
                    val reviews = rel.reviews
                        .sortedByDescending { it.reviewedAtEpochMillis }
                        .map { rev ->
                            RiskReviewRecord(
                                riskReviewId = rev.riskReviewId,
                                riskId = rev.riskId,
                                reviewerUserId = rev.reviewerUserId,
                                reviewerName = userMap[rev.reviewerUserId]?.fullName
                                    ?: "User #${rev.reviewerUserId}",
                                reviewerRoleCode = rev.reviewerRoleCode,
                                previousRating = RiskRating.fromCode(rev.previousRating),
                                newRating = RiskRating.fromCode(rev.newRating),
                                assessedLikelihood = rev.assessedLikelihood,
                                assessedImpact = rev.assessedImpact,
                                assessedScore = rev.assessedScore,
                                scoringMethod = RiskScoringMethod.fromCode(rev.scoringMethod),
                                resultingStatus = RiskStatus.fromCode(rev.resultingStatus),
                                reviewNotes = rev.reviewNotes,
                                nextReviewDateEpochDay = rev.nextReviewDateEpochDay,
                                isDemonstrationData = rev.isDemonstrationData,
                                reviewedAtEpochMillis = rev.reviewedAtEpochMillis
                            )
                        }
                    val linkedActions = allActions
                        .filter { it.action.riskId == riskId }
                        .map { it.toSummary(userMap, today, deptMap) }

                    RiskDetailRecord(
                        summary = summary,
                        mitigations = mitigations,
                        reviews = reviews,
                        linkedActions = linkedActions
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeCorrectiveActions(): Flow<List<CorrectiveActionSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeAllCorrectiveActions(),
                userDao.observeAllUsersWithRoles(),
                departmentDao.observeAllDepartments()
            ) { list, users, departments ->
                val userMap = users.associate { it.user.userId to it.user }
                val deptMap = departments.associateBy { it.departmentId }
                val today = LocalDate.now().toEpochDay()
                list.map { it.toSummary(userMap, today, deptMap) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePerformanceIndicators(): Flow<List<PerformanceIndicatorSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observeAllPerformanceIndicators(),
                userDao.observeAllUsersWithRoles()
            ) { list, users ->
                val userMap = users.associate { it.user.userId to it.user }
                list.map { it.toSummary(userMap) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePerformanceIndicatorDetail(indicatorId: Long): Flow<PerformanceIndicatorDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                dao.observePerformanceIndicatorById(indicatorId),
                userDao.observeAllUsersWithRoles()
            ) { rel, users ->
                if (rel == null) {
                    null
                } else {
                    val userMap = users.associate { it.user.userId to it.user }
                    val direction = IndicatorDirection.fromCode(rel.indicator.direction)
                    val targetMap = rel.targets.associateBy { it.targetId }
                    val targets = rel.targets
                        .sortedByDescending { it.periodEndEpochDay }
                        .map { it.toSummary() }
                    val results = rel.results
                        .sortedByDescending { it.result.recordedAtEpochMillis }
                        .map { resRel ->
                            resRel.toSummary(
                                unitOfMeasurement = rel.indicator.unitOfMeasurement,
                                direction = direction,
                                target = resRel.result.targetId?.let { targetMap[it] },
                                userMap = userMap
                            )
                        }

                    PerformanceIndicatorDetailRecord(
                        summary = rel.toSummary(userMap),
                        targets = targets,
                        results = results
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeComplianceReports(): Flow<ComplianceReportsBundle> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                observeComplianceRequirements(),
                observeRisks(),
                observeCorrectiveActions(),
                observePerformanceIndicators(),
                observeDashboardSummary(null)
            ) { reqs, risks, actions, indicators, dashboard ->
                val allResults = indicators.mapNotNull { it.latestResult }
                ComplianceReportsBundle(
                    generatedAtEpochMillis = System.currentTimeMillis(),
                    activeScoringConfig = _riskScoringConfig.value,
                    totalRequirements = reqs.size,
                    compliantRequirements = reqs.count { it.status == ComplianceRequirementStatus.COMPLIANT },
                    pendingReviewRequirements = reqs.count { it.status == ComplianceRequirementStatus.PENDING_REVIEW },
                    nonCompliantRequirements = reqs.count { it.status == ComplianceRequirementStatus.NON_COMPLIANT },
                    openRequirements = reqs.count { it.status == ComplianceRequirementStatus.OPEN },
                    exemptRequirements = reqs.count { it.status == ComplianceRequirementStatus.EXEMPT },
                    overdueRequirements = reqs.filter { it.isOverdue }.sortedBy { it.dueDateEpochDay },
                    upcomingDeadlines = reqs.filter { it.isDueSoon }.sortedBy { it.dueDateEpochDay },
                    criticalRisksCount = risks.count { it.rating == RiskRating.CRITICAL },
                    highRisksCount = risks.count { it.rating == RiskRating.HIGH },
                    mediumRisksCount = risks.count { it.rating == RiskRating.MEDIUM },
                    lowRisksCount = risks.count { it.rating == RiskRating.LOW },
                    openRisks = risks.filter { it.status.isActiveOpenRisk },
                    overdueRiskReviews = risks.filter { it.isReviewOverdue },
                    openCorrectiveActions = actions.filter { !it.status.isClosed },
                    overdueCorrectiveActions = actions.filter { it.isOverdue },
                    closedCorrectiveActions = actions.filter { it.status.isClosed },
                    departmentPerformanceReports = dashboard.departmentSummaries,
                    indicatorsWithLatestResults = indicators,
                    actualVerifiedCount = allResults.count {
                        it.dataClassification == PerformanceDataClassification.ACTUAL_VERIFIED
                    },
                    estimatedCount = allResults.count {
                        it.dataClassification == PerformanceDataClassification.ESTIMATED
                    },
                    demonstrationCount = allResults.count {
                        it.dataClassification == PerformanceDataClassification.DEMONSTRATION
                    }
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDepartmentOptions(): Flow<List<ComplianceDepartmentOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            departmentDao.observeActiveDepartments().map { list ->
                list.map { ComplianceDepartmentOption(departmentId = it.departmentId, name = it.name) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeEmployeeOptions(): Flow<List<ComplianceEmployeeOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            userDao.observeAllUsersWithRoles().map { list ->
                list.filter { userWithRoles ->
                    userWithRoles.user.isActive && userWithRoles.roles.any { role ->
                        val rt = UserRoleType.fromCode(role.roleCode)
                        rt?.isEmployeeRole == true
                    }
                }.map { userWithRoles ->
                    val roleName = UserRoleType.fromCode(userWithRoles.user.primaryRoleCode)?.displayName
                        ?: userWithRoles.user.primaryRoleCode
                    ComplianceEmployeeOption(
                        userId = userWithRoles.user.userId,
                        fullName = userWithRoles.user.fullName,
                        roleLabel = roleName
                    )
                }.sortedBy { it.fullName }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun saveComplianceRequirement(
        editRequirementId: Long?,
        title: String,
        description: String,
        policyReference: String,
        category: String,
        responsibleDepartmentId: Long,
        responsibleUserId: Long?,
        dueDateEpochDay: Long,
        evidenceRequirements: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageComplianceRegister(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can register or edit compliance requirements."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val cleanPolicy = policyReference.trim()
        val cleanCategory = category.trim()
        val cleanEvReq = evidenceRequirements.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank() || cleanPolicy.isBlank() || cleanCategory.isBlank() || cleanEvReq.isBlank()) {
            return@withContext ComplianceMutationResult.Failure(
                "Title, description, policy/statutory reference, category, and evidence requirements are all required."
            )
        }
        val dept = departmentDao.getDepartmentById(responsibleDepartmentId)
            ?: return@withContext ComplianceMutationResult.Failure("Selected responsible department was not found.")
        if (responsibleUserId != null) {
            userDao.getUserById(responsibleUserId)
                ?: return@withContext ComplianceMutationResult.Failure("Selected responsible employee was not found.")
        }

        val now = System.currentTimeMillis()
        if (editRequirementId != null && editRequirementId > 0L) {
            val existing = dao.getComplianceRequirementById(editRequirementId)
                ?: return@withContext ComplianceMutationResult.Failure("Compliance requirement not found.")
            dao.updateComplianceRequirement(
                existing.copy(
                    title = cleanTitle,
                    description = cleanDesc,
                    policyReference = cleanPolicy,
                    category = cleanCategory,
                    responsibleDepartmentId = dept.departmentId,
                    responsibleUserId = responsibleUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    evidenceRequirements = cleanEvReq,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                editRequirementId,
                "Compliance requirement ${existing.requirementCode} updated."
            )
        } else {
            val nextSeq = (dao.getMaxRequirementId() ?: 0L) + 1L
            val code = "CMP-${LocalDate.now().year}-${nextSeq.toString().padStart(4, '0')}"
            val insertedId = dao.insertComplianceRequirementStrict(
                ComplianceRequirementEntity(
                    requirementCode = code,
                    title = cleanTitle,
                    description = cleanDesc,
                    policyReference = cleanPolicy,
                    category = cleanCategory,
                    responsibleDepartmentId = dept.departmentId,
                    responsibleUserId = responsibleUserId,
                    dueDateEpochDay = dueDateEpochDay,
                    evidenceRequirements = cleanEvReq,
                    status = ComplianceRequirementStatus.OPEN.code,
                    isDemonstrationData = false,
                    createdByUserId = actor.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                insertedId,
                "Compliance requirement $code registered for ${dept.name}."
            )
        }
    }

    override suspend fun submitComplianceEvidence(
        requirementId: Long,
        title: String,
        description: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canUploadComplianceEvidence(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "You do not have permission to upload compliance evidence."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank()) {
            return@withContext ComplianceMutationResult.Failure(
                "Evidence title and description are required."
            )
        }
        if (fileName.isBlank() || relativeStoragePath.isBlank() ||
            !AttachmentStorageManager.isValidComplianceEvidenceMetadata(mimeType, fileSizeBytes)
        ) {
            return@withContext ComplianceMutationResult.Failure(
                "Invalid compliance evidence file metadata. Accepted formats: PDF, JPG, PNG, WEBP, TXT up to 10 MB."
            )
        }

        database.withTransaction {
            val requirement = dao.getComplianceRequirementById(requirementId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Compliance requirement not found.")

            val now = System.currentTimeMillis()
            val evidenceId = dao.insertComplianceEvidenceStrict(
                ComplianceEvidenceEntity(
                    requirementId = requirementId,
                    title = cleanTitle,
                    description = cleanDesc,
                    fileName = fileName.trim(),
                    relativeStoragePath = relativeStoragePath.trim(),
                    mimeType = mimeType.trim(),
                    fileSizeBytes = fileSizeBytes,
                    evidenceStatus = ComplianceEvidenceStatus.PENDING_REVIEW.code,
                    isDemonstrationData = false,
                    uploadedByUserId = actor.userId,
                    uploadedAtEpochMillis = now
                )
            )

            // Critical business rule: uploading evidence moves the requirement to PENDING_REVIEW,
            // NEVER to COMPLIANT — an independent review decision is always required.
            val currentStatus = ComplianceRequirementStatus.fromCode(requirement.status)
            val nextStatus = if (currentStatus == ComplianceRequirementStatus.EXEMPT) {
                ComplianceRequirementStatus.EXEMPT
            } else {
                ComplianceRequirementStatus.PENDING_REVIEW
            }
            dao.updateComplianceRequirement(
                requirement.copy(
                    status = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )

            ComplianceMutationResult.Success(
                evidenceId,
                "Evidence uploaded with status Pending Independent Review. Uploading evidence does not mark the requirement Compliant until reviewed."
            )
        }
    }

    override suspend fun reviewComplianceRequirement(
        requirementId: Long,
        evidenceId: Long?,
        decision: ComplianceReviewDecision,
        reviewNotes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageComplianceRegister(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators may record compliance reviews."
            )
        }
        val cleanNotes = reviewNotes.trim()
        if (cleanNotes.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Review notes and rationale are required.")
        }

        database.withTransaction {
            val requirement = dao.getComplianceRequirementById(requirementId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Compliance requirement not found.")

            val targetEvidence = if (evidenceId != null) {
                val ev = dao.getComplianceEvidenceById(evidenceId)
                    ?: return@withTransaction ComplianceMutationResult.Failure("Selected compliance evidence item was not found.")
                if (ev.requirementId != requirementId) {
                    return@withTransaction ComplianceMutationResult.Failure("Selected evidence does not belong to this requirement.")
                }
                if (!ComplianceRiskPerformancePolicy.canReviewComplianceEvidence(
                        actor.roleCodes,
                        actor.userId,
                        ev.uploadedByUserId
                    )
                ) {
                    return@withTransaction ComplianceMutationResult.Failure(
                        "Separation of duties: you cannot review or approve compliance evidence that you uploaded yourself."
                    )
                }
                ev
            } else {
                null
            }

            if (decision == ComplianceReviewDecision.APPROVED_COMPLIANT && targetEvidence == null) {
                return@withTransaction ComplianceMutationResult.Failure(
                    "Select an uploaded evidence document to approve before marking this requirement Compliant."
                )
            }
            if (decision == ComplianceReviewDecision.REJECTED_EVIDENCE && targetEvidence == null) {
                return@withTransaction ComplianceMutationResult.Failure(
                    "Select the specific evidence document being rejected."
                )
            }

            val previousStatus = ComplianceRequirementStatus.fromCode(requirement.status)
            val resultingStatus = when (decision) {
                ComplianceReviewDecision.APPROVED_COMPLIANT -> ComplianceRequirementStatus.COMPLIANT
                ComplianceReviewDecision.REJECTED_EVIDENCE -> ComplianceRequirementStatus.NON_COMPLIANT
                ComplianceReviewDecision.MARKED_NON_COMPLIANT -> ComplianceRequirementStatus.NON_COMPLIANT
                ComplianceReviewDecision.REQUEST_MORE_EVIDENCE -> ComplianceRequirementStatus.OPEN
                ComplianceReviewDecision.EXEMPTED -> ComplianceRequirementStatus.EXEMPT
            }

            val now = System.currentTimeMillis()
            if (targetEvidence != null) {
                val updatedEvidenceStatus = when (decision) {
                    ComplianceReviewDecision.APPROVED_COMPLIANT -> ComplianceEvidenceStatus.ACCEPTED
                    ComplianceReviewDecision.REJECTED_EVIDENCE,
                    ComplianceReviewDecision.MARKED_NON_COMPLIANT -> ComplianceEvidenceStatus.REJECTED
                    ComplianceReviewDecision.REQUEST_MORE_EVIDENCE,
                    ComplianceReviewDecision.EXEMPTED -> ComplianceEvidenceStatus.fromCode(targetEvidence.evidenceStatus)
                }
                dao.updateComplianceEvidence(
                    targetEvidence.copy(evidenceStatus = updatedEvidenceStatus.code)
                )
            }

            dao.updateComplianceRequirement(
                requirement.copy(
                    status = resultingStatus.code,
                    lastReviewedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            val reviewId = dao.insertComplianceReviewStrict(
                ComplianceReviewEntity(
                    requirementId = requirementId,
                    evidenceId = targetEvidence?.evidenceId,
                    reviewerUserId = actor.userId,
                    reviewerRoleCode = actor.primaryRoleCode,
                    decision = decision.code,
                    previousRequirementStatus = previousStatus.code,
                    resultingRequirementStatus = resultingStatus.code,
                    reviewNotes = cleanNotes,
                    isDemonstrationData = false,
                    reviewedAtEpochMillis = now
                )
            )

            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.COMPLIANCE_DECISION,
                moduleCode = "MOD_15_COMPLIANCE_RISK_PERF",
                recordReference = requirement.requirementCode,
                summary = "Compliance review (${requirement.requirementCode}): ${previousStatus.displayLabel} -> ${resultingStatus.displayLabel}.",
                details = cleanNotes,
                targetUserId = requirement.responsibleUserId,
                timestampEpochMillis = now
            )

            ComplianceMutationResult.Success(
                reviewId,
                "Review recorded: ${previousStatus.displayLabel} -> ${resultingStatus.displayLabel}."
            )
        }
    }

    override suspend fun updateRiskScoringConfig(
        newConfig: RiskScoringConfig,
        recalculateOpenRisks: Boolean,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Int> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canConfigureRiskScoring(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can configure the risk scoring methodology."
            )
        }
        newConfig.validationError()?.let { err ->
            return@withContext ComplianceMutationResult.Failure(err)
        }
        _riskScoringConfig.value = newConfig
        var recalculatedCount = 0
        if (recalculateOpenRisks) {
            val now = System.currentTimeMillis()
            database.withTransaction {
                val allRisks = dao.getAllRiskEntities()
                allRisks.filter { RiskStatus.fromCode(it.status).isActiveOpenRisk }.forEach { risk ->
                    val calc = ComplianceRiskPerformancePolicy.calculateRiskScore(
                        likelihood = risk.likelihood,
                        impact = risk.impact,
                        config = newConfig
                    )
                    dao.updateRisk(
                        risk.copy(
                            scoringMethod = calc.scoringMethod.code,
                            scoreValue = calc.scoreValue,
                            rating = calc.rating.code,
                            calculationExplanation = calc.explanation,
                            updatedAtEpochMillis = now
                        )
                    )
                    recalculatedCount++
                }
            }
        }
        ComplianceMutationResult.Success(
            recalculatedCount,
            "Scoring configuration updated to ${newConfig.method.displayLabel}" +
                if (recalculateOpenRisks) " ($recalculatedCount open risk(s) recalculated)." else "."
        )
    }

    override suspend fun saveRisk(
        editRiskId: Long?,
        title: String,
        description: String,
        category: String,
        likelihood: Int,
        impact: Int,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        mitigationSummary: String,
        reviewDateEpochDay: Long,
        status: RiskStatus,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageRiskRegister(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can register or edit risks."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val cleanCat = category.trim()
        val cleanMitigation = mitigationSummary.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank() || cleanCat.isBlank() || cleanMitigation.isBlank()) {
            return@withContext ComplianceMutationResult.Failure(
                "Risk title, description, category, and mitigation summary are required."
            )
        }
        if (likelihood !in 1..5 || impact !in 1..5) {
            return@withContext ComplianceMutationResult.Failure("Likelihood and impact must both be between 1 and 5.")
        }
        val dept = departmentDao.getDepartmentById(responsibleDepartmentId)
            ?: return@withContext ComplianceMutationResult.Failure("Responsible department not found.")
        if (ownerUserId != null) {
            userDao.getUserById(ownerUserId)
                ?: return@withContext ComplianceMutationResult.Failure("Risk owner user not found.")
        }

        val calc = ComplianceRiskPerformancePolicy.calculateRiskScore(
            likelihood = likelihood,
            impact = impact,
            config = _riskScoringConfig.value
        )
        val now = System.currentTimeMillis()
        if (editRiskId != null && editRiskId > 0L) {
            val existing = dao.getRiskById(editRiskId)
                ?: return@withContext ComplianceMutationResult.Failure("Risk record not found.")
            dao.updateRisk(
                existing.copy(
                    title = cleanTitle,
                    description = cleanDesc,
                    category = cleanCat,
                    likelihood = calc.likelihood,
                    impact = calc.impact,
                    scoringMethod = calc.scoringMethod.code,
                    scoreValue = calc.scoreValue,
                    rating = calc.rating.code,
                    calculationExplanation = calc.explanation,
                    responsibleDepartmentId = dept.departmentId,
                    ownerUserId = ownerUserId,
                    mitigationSummary = cleanMitigation,
                    reviewDateEpochDay = reviewDateEpochDay,
                    status = status.code,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                editRiskId,
                "Risk ${existing.riskCode} updated (${calc.rating.displayLabel} · Score ${calc.scoreValue}/${calc.maxPossibleScore})."
            )
        } else {
            val nextSeq = (dao.getMaxRiskId() ?: 0L) + 1L
            val riskCode = "RSK-${LocalDate.now().year}-${nextSeq.toString().padStart(4, '0')}"
            val insertedId = dao.insertRiskStrict(
                RiskEntity(
                    riskCode = riskCode,
                    title = cleanTitle,
                    description = cleanDesc,
                    category = cleanCat,
                    likelihood = calc.likelihood,
                    impact = calc.impact,
                    scoringMethod = calc.scoringMethod.code,
                    scoreValue = calc.scoreValue,
                    rating = calc.rating.code,
                    calculationExplanation = calc.explanation,
                    responsibleDepartmentId = dept.departmentId,
                    ownerUserId = ownerUserId,
                    mitigationSummary = cleanMitigation,
                    reviewDateEpochDay = reviewDateEpochDay,
                    status = status.code,
                    isDemonstrationData = false,
                    createdByUserId = actor.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                insertedId,
                "Risk $riskCode registered (${calc.rating.displayLabel} · Score ${calc.scoreValue}/${calc.maxPossibleScore})."
            )
        }
    }

    override suspend fun addOrUpdateRiskMitigation(
        riskId: Long,
        editMitigationId: Long?,
        controlTitle: String,
        actionPlan: String,
        ownerUserId: Long?,
        targetDateEpochDay: Long,
        mitigationStatus: RiskMitigationStatus,
        effectivenessNote: String?,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageRiskRegister(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can manage risk mitigations."
            )
        }
        dao.getRiskById(riskId)
            ?: return@withContext ComplianceMutationResult.Failure("Risk record not found.")
        val cleanTitle = controlTitle.trim()
        val cleanPlan = actionPlan.trim()
        if (cleanTitle.isBlank() || cleanPlan.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Control title and action plan are required.")
        }
        val now = System.currentTimeMillis()
        if (editMitigationId != null && editMitigationId > 0L) {
            val existing = dao.getRiskMitigationById(editMitigationId)
                ?: return@withContext ComplianceMutationResult.Failure("Mitigation record not found.")
            dao.updateRiskMitigation(
                existing.copy(
                    controlTitle = cleanTitle,
                    actionPlan = cleanPlan,
                    ownerUserId = ownerUserId,
                    targetDateEpochDay = targetDateEpochDay,
                    mitigationStatus = mitigationStatus.code,
                    effectivenessNote = effectivenessNote?.trim()?.ifBlank { null },
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(editMitigationId, "Mitigation \"$cleanTitle\" updated.")
        } else {
            val insertedId = dao.insertRiskMitigationStrict(
                RiskMitigationEntity(
                    riskId = riskId,
                    controlTitle = cleanTitle,
                    actionPlan = cleanPlan,
                    ownerUserId = ownerUserId,
                    targetDateEpochDay = targetDateEpochDay,
                    mitigationStatus = mitigationStatus.code,
                    effectivenessNote = effectivenessNote?.trim()?.ifBlank { null },
                    isDemonstrationData = false,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(insertedId, "Mitigation control \"$cleanTitle\" added.")
        }
    }

    override suspend fun recordRiskReview(
        riskId: Long,
        assessedLikelihood: Int,
        assessedImpact: Int,
        resultingStatus: RiskStatus,
        reviewNotes: String,
        nextReviewDateEpochDay: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageRiskRegister(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can record risk reviews."
            )
        }
        if (assessedLikelihood !in 1..5 || assessedImpact !in 1..5) {
            return@withContext ComplianceMutationResult.Failure("Assessed likelihood and impact must be between 1 and 5.")
        }
        val cleanNotes = reviewNotes.trim()
        if (cleanNotes.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Risk review notes are required.")
        }

        database.withTransaction {
            val risk = dao.getRiskById(riskId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Risk record not found.")
            val calc = ComplianceRiskPerformancePolicy.calculateRiskScore(
                likelihood = assessedLikelihood,
                impact = assessedImpact,
                config = _riskScoringConfig.value
            )
            val now = System.currentTimeMillis()
            val reviewId = dao.insertRiskReviewStrict(
                RiskReviewEntity(
                    riskId = riskId,
                    reviewerUserId = actor.userId,
                    reviewerRoleCode = actor.primaryRoleCode,
                    previousRating = risk.rating,
                    newRating = calc.rating.code,
                    assessedLikelihood = calc.likelihood,
                    assessedImpact = calc.impact,
                    assessedScore = calc.scoreValue,
                    scoringMethod = calc.scoringMethod.code,
                    resultingStatus = resultingStatus.code,
                    reviewNotes = cleanNotes,
                    nextReviewDateEpochDay = nextReviewDateEpochDay,
                    isDemonstrationData = false,
                    reviewedAtEpochMillis = now
                )
            )
            dao.updateRisk(
                risk.copy(
                    likelihood = calc.likelihood,
                    impact = calc.impact,
                    scoringMethod = calc.scoringMethod.code,
                    scoreValue = calc.scoreValue,
                    rating = calc.rating.code,
                    calculationExplanation = calc.explanation,
                    reviewDateEpochDay = nextReviewDateEpochDay,
                    status = resultingStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                reviewId,
                "Risk review logged: ${risk.rating} -> ${calc.rating.displayLabel} (Score ${calc.scoreValue}/${calc.maxPossibleScore})."
            )
        }
    }

    override suspend fun createCorrectiveAction(
        complianceRequirementId: Long?,
        riskId: Long?,
        title: String,
        description: String,
        responsibleDepartmentId: Long,
        assignedEmployeeUserId: Long?,
        dueDateEpochDay: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManageCorrectiveActions(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can create and assign corrective actions."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Corrective action title and description are required.")
        }
        val dept = departmentDao.getDepartmentById(responsibleDepartmentId)
            ?: return@withContext ComplianceMutationResult.Failure("Responsible department not found.")
        if (complianceRequirementId != null) {
            dao.getComplianceRequirementById(complianceRequirementId)
                ?: return@withContext ComplianceMutationResult.Failure("Linked compliance requirement not found.")
        }
        if (riskId != null) {
            dao.getRiskById(riskId)
                ?: return@withContext ComplianceMutationResult.Failure("Linked risk record not found.")
        }
        val assigneeName = if (assignedEmployeeUserId != null) {
            userDao.getUserById(assignedEmployeeUserId)?.fullName
                ?: return@withContext ComplianceMutationResult.Failure("Assigned employee not found.")
        } else {
            "Unassigned"
        }

        val now = System.currentTimeMillis()
        val nextSeq = (dao.getMaxActionId() ?: 0L) + 1L
        val actionCode = "CAP-${LocalDate.now().year}-${nextSeq.toString().padStart(4, '0')}"
        val initialHistory = formatHistoryEntry(
            now,
            actor.fullName,
            "CREATED ($actionCode) for ${dept.name}, assigned to $assigneeName, due ${LocalDate.ofEpochDay(dueDateEpochDay)}"
        )

        val insertedId = dao.insertCorrectiveActionStrict(
            CorrectiveActionEntity(
                actionCode = actionCode,
                complianceRequirementId = complianceRequirementId,
                riskId = riskId,
                title = cleanTitle,
                description = cleanDesc,
                responsibleDepartmentId = dept.departmentId,
                assignedEmployeeUserId = assignedEmployeeUserId,
                dueDateEpochDay = dueDateEpochDay,
                progressPercentage = 0,
                progressNotes = "",
                status = CorrectiveActionStatus.OPEN.code,
                actionHistoryLog = initialHistory,
                isDemonstrationData = false,
                createdByUserId = actor.userId,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )
        ComplianceMutationResult.Success(insertedId, "Corrective action $actionCode created and assigned.")
    }

    override suspend fun updateCorrectiveActionProgress(
        actionId: Long,
        progressPercentage: Int,
        progressNotes: String,
        newStatus: CorrectiveActionStatus?,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canUpdateCorrectiveActionProgress(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "You do not have permission to update corrective action progress."
            )
        }
        if (progressPercentage !in 0..100) {
            return@withContext ComplianceMutationResult.Failure("Progress percentage must be between 0 and 100.")
        }
        val cleanNotes = progressNotes.trim()
        if (cleanNotes.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Progress notes are required.")
        }

        database.withTransaction {
            val existing = dao.getCorrectiveActionById(actionId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Corrective action not found.")
            val currentStatus = CorrectiveActionStatus.fromCode(existing.status)
            if (currentStatus == CorrectiveActionStatus.VERIFIED_CLOSED) {
                return@withTransaction ComplianceMutationResult.Failure(
                    "Verified and closed corrective actions cannot be edited directly."
                )
            }
            if (newStatus == CorrectiveActionStatus.VERIFIED_CLOSED) {
                return@withTransaction ComplianceMutationResult.Failure(
                    "Corrective actions cannot be closed without evidence submission and independent verification review."
                )
            }

            val resolvedStatus = when {
                newStatus == CorrectiveActionStatus.OPEN || newStatus == CorrectiveActionStatus.IN_PROGRESS -> newStatus
                progressPercentage > 0 && currentStatus == CorrectiveActionStatus.OPEN -> CorrectiveActionStatus.IN_PROGRESS
                else -> currentStatus
            }
            val now = System.currentTimeMillis()
            val entry = formatHistoryEntry(
                now,
                actor.fullName,
                "PROGRESS $progressPercentage% (${resolvedStatus.displayLabel}): $cleanNotes"
            )
            dao.updateCorrectiveAction(
                existing.copy(
                    progressPercentage = progressPercentage,
                    progressNotes = cleanNotes,
                    status = resolvedStatus.code,
                    actionHistoryLog = appendHistory(existing.actionHistoryLog, entry),
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                Unit,
                "Progress updated for ${existing.actionCode} ($progressPercentage%)."
            )
        }
    }

    override suspend fun submitCorrectiveActionEvidence(
        actionId: Long,
        evidenceTitle: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        notes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canUpdateCorrectiveActionProgress(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "You do not have permission to submit corrective action closure evidence."
            )
        }
        val cleanTitle = evidenceTitle.trim()
        if (cleanTitle.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Evidence title is required.")
        }
        if (fileName.isBlank() || relativeStoragePath.isBlank() ||
            !AttachmentStorageManager.isValidComplianceEvidenceMetadata(mimeType, fileSizeBytes)
        ) {
            return@withContext ComplianceMutationResult.Failure(
                "Invalid evidence attachment. Supported: PDF, JPG, PNG, WEBP, TXT up to 10 MB."
            )
        }

        database.withTransaction {
            val existing = dao.getCorrectiveActionById(actionId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Corrective action not found.")
            if (CorrectiveActionStatus.fromCode(existing.status) == CorrectiveActionStatus.VERIFIED_CLOSED) {
                return@withTransaction ComplianceMutationResult.Failure("Action is already verified and closed.")
            }
            val now = System.currentTimeMillis()
            val cleanNotes = notes.trim().ifBlank { existing.progressNotes }
            val entry = formatHistoryEntry(
                now,
                actor.fullName,
                "EVIDENCE SUBMITTED (\"$cleanTitle\" / $fileName) — awaiting independent review"
            )
            dao.updateCorrectiveAction(
                existing.copy(
                    progressPercentage = 100,
                    progressNotes = cleanNotes,
                    status = CorrectiveActionStatus.EVIDENCE_SUBMITTED.code,
                    evidenceTitle = cleanTitle,
                    evidenceFileName = fileName.trim(),
                    evidenceRelativePath = relativeStoragePath.trim(),
                    evidenceMimeType = mimeType.trim(),
                    evidenceSizeBytes = fileSizeBytes,
                    evidenceUploadedByUserId = actor.userId,
                    evidenceUploadedAtEpochMillis = now,
                    evidenceReviewDecision = null,
                    evidenceReviewNotes = null,
                    evidenceReviewedByUserId = null,
                    evidenceReviewedAtEpochMillis = null,
                    actionHistoryLog = appendHistory(existing.actionHistoryLog, entry),
                    updatedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                Unit,
                "Closure evidence submitted for ${existing.actionCode}. Awaiting independent verification review."
            )
        }
    }

    override suspend fun reviewAndCloseCorrectiveAction(
        actionId: Long,
        decision: CorrectiveActionReviewDecision,
        reviewAndClosureNotes: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Unit> = withContext(Dispatchers.IO) {
        val cleanNotes = reviewAndClosureNotes.trim()
        if (cleanNotes.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Review and closure notes are required.")
        }
        database.withTransaction {
            val existing = dao.getCorrectiveActionById(actionId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Corrective action not found.")
            if (existing.evidenceFileName.isNullOrBlank() || existing.evidenceUploadedByUserId == null) {
                return@withTransaction ComplianceMutationResult.Failure(
                    "Closure evidence must be submitted before a corrective action can be reviewed or closed."
                )
            }
            if (!ComplianceRiskPerformancePolicy.canVerifyAndCloseCorrectiveAction(
                    actor.roleCodes,
                    actor.userId,
                    existing.evidenceUploadedByUserId
                )
            ) {
                return@withTransaction ComplianceMutationResult.Failure(
                    if (ComplianceRiskPerformancePolicy.isSelfReviewProhibited(actor.userId, existing.evidenceUploadedByUserId)) {
                        "Separation of duties: the employee who uploaded corrective action evidence cannot verify and close it."
                    } else {
                        "Only Compliance Officers, Department Managers, or Administrators can verify and close corrective actions."
                    }
                )
            }

            val now = System.currentTimeMillis()
            val updated = when (decision) {
                CorrectiveActionReviewDecision.APPROVED_FOR_CLOSURE -> {
                    val entry = formatHistoryEntry(
                        now,
                        actor.fullName,
                        "VERIFIED & CLOSED (${existing.actionCode}): $cleanNotes"
                    )
                    existing.copy(
                        status = CorrectiveActionStatus.VERIFIED_CLOSED.code,
                        progressPercentage = 100,
                        evidenceReviewDecision = decision.code,
                        evidenceReviewNotes = cleanNotes,
                        evidenceReviewedByUserId = actor.userId,
                        evidenceReviewedAtEpochMillis = now,
                        closureNotes = cleanNotes,
                        closedByUserId = actor.userId,
                        closedAtEpochMillis = now,
                        actionHistoryLog = appendHistory(existing.actionHistoryLog, entry),
                        updatedAtEpochMillis = now
                    )
                }
                CorrectiveActionReviewDecision.REJECTED_INCOMPLETE -> {
                    val entry = formatHistoryEntry(
                        now,
                        actor.fullName,
                        "EVIDENCE REJECTED & REOPENED: $cleanNotes"
                    )
                    existing.copy(
                        status = CorrectiveActionStatus.REOPENED.code,
                        evidenceReviewDecision = decision.code,
                        evidenceReviewNotes = cleanNotes,
                        evidenceReviewedByUserId = actor.userId,
                        evidenceReviewedAtEpochMillis = now,
                        actionHistoryLog = appendHistory(existing.actionHistoryLog, entry),
                        updatedAtEpochMillis = now
                    )
                }
            }
            dao.updateCorrectiveAction(updated)
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.COMPLIANCE_DECISION,
                moduleCode = "MOD_15_COMPLIANCE_RISK_PERF",
                recordReference = existing.actionCode,
                summary = "Corrective action ${existing.actionCode} review: ${decision.code}.",
                details = cleanNotes,
                targetUserId = existing.assignedToUserId,
                timestampEpochMillis = now
            )
            ComplianceMutationResult.Success(
                Unit,
                if (decision == CorrectiveActionReviewDecision.APPROVED_FOR_CLOSURE) {
                    "Corrective action ${existing.actionCode} verified and closed with preserved history."
                } else {
                    "Evidence rejected; corrective action ${existing.actionCode} reopened."
                }
            )
        }
    }

    override suspend fun createPerformanceIndicator(
        title: String,
        description: String,
        category: String,
        responsibleDepartmentId: Long,
        ownerUserId: Long?,
        unitOfMeasurement: String,
        direction: IndicatorDirection,
        reportingFrequency: ReportingFrequency,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManagePerformanceFramework(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can register performance indicators."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        val cleanCategory = category.trim()
        val cleanUnit = unitOfMeasurement.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank() || cleanCategory.isBlank() || cleanUnit.isBlank()) {
            return@withContext ComplianceMutationResult.Failure(
                "Title, description, category, and unit of measurement are required."
            )
        }
        val dept = departmentDao.getDepartmentById(responsibleDepartmentId)
            ?: return@withContext ComplianceMutationResult.Failure("Responsible department not found.")

        val now = System.currentTimeMillis()
        val nextSeq = (dao.getMaxIndicatorId() ?: 0L) + 1L
        val code = "KPI-${LocalDate.now().year}-${nextSeq.toString().padStart(4, '0')}"
        val id = dao.insertPerformanceIndicatorStrict(
            PerformanceIndicatorEntity(
                indicatorCode = code,
                title = cleanTitle,
                description = cleanDesc,
                category = cleanCategory,
                responsibleDepartmentId = dept.departmentId,
                ownerUserId = ownerUserId,
                unitOfMeasurement = cleanUnit,
                direction = direction.code,
                reportingFrequency = reportingFrequency.code,
                isActive = true,
                isDemonstrationData = false,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )
        ComplianceMutationResult.Success(id, "Performance indicator $code registered for ${dept.name}.")
    }

    override suspend fun setPerformanceTarget(
        indicatorId: Long,
        reportingPeriod: String,
        targetValue: Double,
        warningThresholdValue: Double,
        periodStartEpochDay: Long,
        periodEndEpochDay: Long,
        targetRationale: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canManagePerformanceFramework(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "Only Compliance Officers, Department Managers, or Administrators can set indicator targets."
            )
        }
        val cleanPeriod = reportingPeriod.trim()
        if (cleanPeriod.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Reporting period (e.g. 2026-Q4) is required.")
        }
        if (targetValue < 0.0 || warningThresholdValue < 0.0) {
            return@withContext ComplianceMutationResult.Failure("Target and warning threshold values must be non-negative.")
        }
        if (periodEndEpochDay < periodStartEpochDay) {
            return@withContext ComplianceMutationResult.Failure("Period end date cannot precede start date.")
        }

        database.withTransaction {
            val indicator = dao.getPerformanceIndicatorById(indicatorId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Performance indicator not found.")
            val now = System.currentTimeMillis()
            val existing = dao.getTargetForIndicatorAndPeriod(indicatorId, cleanPeriod)
            val targetId = if (existing != null) {
                dao.updatePerformanceTarget(
                    existing.copy(
                        targetValue = targetValue,
                        warningThresholdValue = warningThresholdValue,
                        periodStartEpochDay = periodStartEpochDay,
                        periodEndEpochDay = periodEndEpochDay,
                        targetRationale = targetRationale.trim(),
                        setByUserId = actor.userId,
                        isDemonstrationData = false,
                        updatedAtEpochMillis = now
                    )
                )
                existing.targetId
            } else {
                dao.insertPerformanceTargetStrict(
                    PerformanceTargetEntity(
                        indicatorId = indicatorId,
                        reportingPeriod = cleanPeriod,
                        targetValue = targetValue,
                        warningThresholdValue = warningThresholdValue,
                        periodStartEpochDay = periodStartEpochDay,
                        periodEndEpochDay = periodEndEpochDay,
                        targetRationale = targetRationale.trim(),
                        isDemonstrationData = false,
                        setByUserId = actor.userId,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            }

            // Re-evaluate any existing results linked to this target
            val direction = IndicatorDirection.fromCode(indicator.direction)
            dao.getResultsForTarget(targetId).forEach { result ->
                val eval = ComplianceRiskPerformancePolicy.evaluatePerformance(
                    actualValue = result.actualValue,
                    targetValue = targetValue,
                    warningThresholdValue = warningThresholdValue,
                    direction = direction,
                    unitOfMeasurement = indicator.unitOfMeasurement
                )
                dao.updatePerformanceResult(
                    result.copy(
                        performanceStatus = eval.status.code,
                        calculationNote = eval.explanation
                    )
                )
            }

            ComplianceMutationResult.Success(
                targetId,
                "Target for ${indicator.indicatorCode} ($cleanPeriod) saved."
            )
        }
    }

    override suspend fun recordPerformanceResult(
        indicatorId: Long,
        reportingPeriod: String,
        actualValue: Double,
        dataClassification: PerformanceDataClassification,
        calculationNote: String,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canRecordPerformanceResult(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "You do not have permission to record performance results."
            )
        }
        val cleanPeriod = reportingPeriod.trim()
        if (cleanPeriod.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Reporting period is required.")
        }
        if (actualValue < 0.0) {
            return@withContext ComplianceMutationResult.Failure("Measured value cannot be negative.")
        }

        database.withTransaction {
            val indicator = dao.getPerformanceIndicatorById(indicatorId)
                ?: return@withTransaction ComplianceMutationResult.Failure("Performance indicator not found.")
            val target = dao.getTargetForIndicatorAndPeriod(indicatorId, cleanPeriod)
            val direction = IndicatorDirection.fromCode(indicator.direction)
            val eval = ComplianceRiskPerformancePolicy.evaluatePerformance(
                actualValue = actualValue,
                targetValue = target?.targetValue,
                warningThresholdValue = target?.warningThresholdValue,
                direction = direction,
                unitOfMeasurement = indicator.unitOfMeasurement
            )
            val userNote = calculationNote.trim()
            val combinedNote = if (userNote.isNotBlank()) {
                "${eval.explanation} · Note: $userNote"
            } else {
                eval.explanation
            }
            val now = System.currentTimeMillis()
            val resultId = dao.insertPerformanceResultStrict(
                PerformanceResultEntity(
                    indicatorId = indicatorId,
                    targetId = target?.targetId,
                    reportingPeriod = cleanPeriod,
                    actualValue = actualValue,
                    dataClassification = dataClassification.code,
                    performanceStatus = eval.status.code,
                    calculationNote = combinedNote,
                    isDemonstrationData = dataClassification == PerformanceDataClassification.DEMONSTRATION,
                    recordedByUserId = actor.userId,
                    recordedAtEpochMillis = now
                )
            )
            ComplianceMutationResult.Success(
                resultId,
                "${dataClassification.displayLabel} result recorded for ${indicator.indicatorCode} ($cleanPeriod): ${eval.status.displayLabel}."
            )
        }
    }

    override suspend fun attachPerformanceEvidence(
        resultId: Long,
        title: String,
        description: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        actor: AuthenticatedUser
    ): ComplianceMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ComplianceRiskPerformancePolicy.canRecordPerformanceResult(actor.roleCodes)) {
            return@withContext ComplianceMutationResult.Failure(
                "You do not have permission to upload performance evidence."
            )
        }
        val cleanTitle = title.trim()
        val cleanDesc = description.trim()
        if (cleanTitle.isBlank() || cleanDesc.isBlank()) {
            return@withContext ComplianceMutationResult.Failure("Evidence title and description are required.")
        }
        if (fileName.isBlank() || relativeStoragePath.isBlank() ||
            !AttachmentStorageManager.isValidPerformanceEvidenceMetadata(mimeType, fileSizeBytes)
        ) {
            return@withContext ComplianceMutationResult.Failure(
                "Invalid performance evidence file. Accepted: PDF, JPG, PNG, WEBP, TXT up to 10 MB."
            )
        }
        val result = dao.getPerformanceResultById(resultId)
            ?: return@withContext ComplianceMutationResult.Failure("Performance result not found.")
        val now = System.currentTimeMillis()
        val id = dao.insertPerformanceEvidenceStrict(
            PerformanceEvidenceEntity(
                resultId = resultId,
                indicatorId = result.indicatorId,
                title = cleanTitle,
                description = cleanDesc,
                fileName = fileName.trim(),
                relativeStoragePath = relativeStoragePath.trim(),
                mimeType = mimeType.trim(),
                fileSizeBytes = fileSizeBytes,
                isDemonstrationData = result.isDemonstrationData,
                uploadedByUserId = actor.userId,
                uploadedAtEpochMillis = now
            )
        )
        ComplianceMutationResult.Success(id, "Performance evidence \"$cleanTitle\" attached.")
    }

    private fun ComplianceRequirementWithDetailsRelation.toSummary(
        userMap: Map<Long, UserEntity>,
        todayEpochDay: Long
    ): ComplianceRequirementSummary {
        val st = ComplianceRequirementStatus.fromCode(requirement.status)
        val employeeName = requirement.responsibleUserId?.let {
            if (responsibleUser != null && responsibleUser.userId == it) responsibleUser.fullName
            else userMap[it]?.fullName
        } ?: responsibleUser?.fullName
        return ComplianceRequirementSummary(
            requirementId = requirement.requirementId,
            requirementCode = requirement.requirementCode,
            title = requirement.title,
            description = requirement.description,
            policyReference = requirement.policyReference,
            category = requirement.category,
            responsibleDepartmentId = requirement.responsibleDepartmentId,
            responsibleDepartmentName = department?.name ?: "Department #${requirement.responsibleDepartmentId}",
            responsibleUserId = requirement.responsibleUserId,
            responsibleEmployeeName = employeeName,
            dueDateEpochDay = requirement.dueDateEpochDay,
            evidenceRequirements = requirement.evidenceRequirements,
            status = st,
            isOverdue = ComplianceRiskPerformancePolicy.isComplianceOverdue(st, requirement.dueDateEpochDay, todayEpochDay),
            isDueSoon = ComplianceRiskPerformancePolicy.isComplianceDueSoon(st, requirement.dueDateEpochDay, todayEpochDay),
            evidenceCount = evidenceList.size,
            pendingEvidenceCount = evidenceList.count {
                ComplianceEvidenceStatus.fromCode(it.evidenceStatus) == ComplianceEvidenceStatus.PENDING_REVIEW
            },
            reviewsCount = reviews.size,
            correctiveActionsCount = correctiveActions.size,
            lastReviewedAtEpochMillis = requirement.lastReviewedAtEpochMillis,
            isDemonstrationData = requirement.isDemonstrationData,
            updatedAtEpochMillis = requirement.updatedAtEpochMillis
        )
    }

    private fun RiskWithDetailsRelation.toSummary(todayEpochDay: Long): RiskSummary {
        val st = RiskStatus.fromCode(risk.status)
        return RiskSummary(
            riskId = risk.riskId,
            riskCode = risk.riskCode,
            title = risk.title,
            description = risk.description,
            category = risk.category,
            likelihood = risk.likelihood,
            impact = risk.impact,
            scoringMethod = RiskScoringMethod.fromCode(risk.scoringMethod),
            scoreValue = risk.scoreValue,
            rating = RiskRating.fromCode(risk.rating),
            calculationExplanation = risk.calculationExplanation,
            responsibleDepartmentId = risk.responsibleDepartmentId,
            responsibleDepartmentName = department?.name ?: "Department #${risk.responsibleDepartmentId}",
            ownerUserId = risk.ownerUserId,
            ownerName = ownerUser?.fullName,
            mitigationSummary = risk.mitigationSummary,
            reviewDateEpochDay = risk.reviewDateEpochDay,
            isReviewOverdue = ComplianceRiskPerformancePolicy.isRiskReviewOverdue(st, risk.reviewDateEpochDay, todayEpochDay),
            status = st,
            mitigationCount = mitigations.size,
            reviewCount = reviews.size,
            correctiveActionCount = correctiveActions.size,
            isDemonstrationData = risk.isDemonstrationData,
            updatedAtEpochMillis = risk.updatedAtEpochMillis
        )
    }

    private fun CorrectiveActionWithDetailsRelation.toSummary(
        userMap: Map<Long, UserEntity>,
        todayEpochDay: Long,
        deptMap: Map<Long, com.municipal.msmp.data.local.entity.DepartmentEntity> = emptyMap()
    ): CorrectiveActionSummary {
        val st = CorrectiveActionStatus.fromCode(action.status)
        val historyLines = action.actionHistoryLog
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
        return CorrectiveActionSummary(
            actionId = action.actionId,
            actionCode = action.actionCode,
            complianceRequirementId = action.complianceRequirementId,
            linkedRequirementCode = linkedRequirement?.requirementCode,
            linkedRequirementTitle = linkedRequirement?.title,
            riskId = action.riskId,
            linkedRiskCode = linkedRisk?.riskCode,
            linkedRiskTitle = linkedRisk?.title,
            title = action.title,
            description = action.description,
            responsibleDepartmentId = action.responsibleDepartmentId,
            responsibleDepartmentName = department?.name
                ?: deptMap[action.responsibleDepartmentId]?.name
                ?: "Department #${action.responsibleDepartmentId}",
            assignedEmployeeUserId = action.assignedEmployeeUserId,
            assignedEmployeeName = assignedEmployee?.fullName
                ?: action.assignedEmployeeUserId?.let { userMap[it]?.fullName },
            dueDateEpochDay = action.dueDateEpochDay,
            isOverdue = ComplianceRiskPerformancePolicy.isCorrectiveActionOverdue(st, action.dueDateEpochDay, todayEpochDay),
            progressPercentage = action.progressPercentage,
            progressNotes = action.progressNotes,
            status = st,
            evidenceTitle = action.evidenceTitle,
            evidenceFileName = action.evidenceFileName,
            evidenceRelativePath = action.evidenceRelativePath,
            evidenceMimeType = action.evidenceMimeType,
            evidenceSizeBytes = action.evidenceSizeBytes,
            evidenceUploadedByUserId = action.evidenceUploadedByUserId,
            evidenceUploadedByName = action.evidenceUploadedByUserId?.let { userMap[it]?.fullName },
            evidenceUploadedAtEpochMillis = action.evidenceUploadedAtEpochMillis,
            evidenceReviewDecision = action.evidenceReviewDecision?.let {
                CorrectiveActionReviewDecision.fromCode(it)
            },
            evidenceReviewNotes = action.evidenceReviewNotes,
            evidenceReviewedByName = action.evidenceReviewedByUserId?.let { userMap[it]?.fullName },
            closureNotes = action.closureNotes,
            closedByName = action.closedByUserId?.let { userMap[it]?.fullName },
            closedAtEpochMillis = action.closedAtEpochMillis,
            historyEntries = historyLines,
            isDemonstrationData = action.isDemonstrationData,
            updatedAtEpochMillis = action.updatedAtEpochMillis
        )
    }

    private fun PerformanceTargetEntity.toSummary() = PerformanceTargetSummary(
        targetId = targetId,
        indicatorId = indicatorId,
        reportingPeriod = reportingPeriod,
        targetValue = targetValue,
        warningThresholdValue = warningThresholdValue,
        periodStartEpochDay = periodStartEpochDay,
        periodEndEpochDay = periodEndEpochDay,
        targetRationale = targetRationale,
        isDemonstrationData = isDemonstrationData
    )

    private fun com.municipal.msmp.data.local.relation.PerformanceResultWithEvidenceRelation.toSummary(
        unitOfMeasurement: String,
        direction: IndicatorDirection,
        target: PerformanceTargetEntity?,
        userMap: Map<Long, UserEntity>
    ): PerformanceResultSummary {
        val eval = ComplianceRiskPerformancePolicy.evaluatePerformance(
            actualValue = result.actualValue,
            targetValue = target?.targetValue,
            warningThresholdValue = target?.warningThresholdValue,
            direction = direction,
            unitOfMeasurement = unitOfMeasurement
        )
        return PerformanceResultSummary(
            resultId = result.resultId,
            indicatorId = result.indicatorId,
            targetId = result.targetId,
            targetValue = target?.targetValue,
            reportingPeriod = result.reportingPeriod,
            actualValue = result.actualValue,
            dataClassification = PerformanceDataClassification.fromCode(result.dataClassification),
            performanceStatus = PerformanceStatus.fromCode(result.performanceStatus),
            varianceFromTarget = eval.varianceFromTarget,
            attainmentPercentage = eval.attainmentPercentage,
            calculationNote = result.calculationNote,
            isDemonstrationData = result.isDemonstrationData,
            recordedByName = userMap[result.recordedByUserId]?.fullName ?: "User #${result.recordedByUserId}",
            recordedAtEpochMillis = result.recordedAtEpochMillis,
            evidenceList = evidenceList.map { ev ->
                PerformanceEvidenceSummary(
                    evidenceId = ev.evidenceId,
                    resultId = ev.resultId,
                    indicatorId = ev.indicatorId,
                    title = ev.title,
                    description = ev.description,
                    fileName = ev.fileName,
                    relativeStoragePath = ev.relativeStoragePath,
                    mimeType = ev.mimeType,
                    fileSizeBytes = ev.fileSizeBytes,
                    isDemonstrationData = ev.isDemonstrationData,
                    uploadedByName = userMap[ev.uploadedByUserId]?.fullName
                        ?: "User #${ev.uploadedByUserId}",
                    uploadedAtEpochMillis = ev.uploadedAtEpochMillis
                )
            }
        )
    }

    private fun PerformanceIndicatorWithDetailsRelation.toSummary(
        userMap: Map<Long, UserEntity>
    ): PerformanceIndicatorSummary {
        val direction = IndicatorDirection.fromCode(indicator.direction)
        val targetMap = targets.associateBy { it.targetId }
        val latestTarget = targets.maxByOrNull { it.periodEndEpochDay }
        val latestResultRel = results.maxByOrNull { it.result.recordedAtEpochMillis }
        val latestResultSummary = latestResultRel?.toSummary(
            unitOfMeasurement = indicator.unitOfMeasurement,
            direction = direction,
            target = latestResultRel.result.targetId?.let { targetMap[it] },
            userMap = userMap
        )
        return PerformanceIndicatorSummary(
            indicatorId = indicator.indicatorId,
            indicatorCode = indicator.indicatorCode,
            title = indicator.title,
            description = indicator.description,
            category = indicator.category,
            responsibleDepartmentId = indicator.responsibleDepartmentId,
            responsibleDepartmentName = department?.name ?: "Department #${indicator.responsibleDepartmentId}",
            ownerUserId = indicator.ownerUserId,
            ownerName = ownerUser?.fullName ?: indicator.ownerUserId?.let { userMap[it]?.fullName },
            unitOfMeasurement = indicator.unitOfMeasurement,
            direction = direction,
            reportingFrequency = ReportingFrequency.fromCode(indicator.reportingFrequency),
            isActive = indicator.isActive,
            latestTarget = latestTarget?.toSummary(),
            latestResult = latestResultSummary,
            targetsCount = targets.size,
            resultsCount = results.size,
            evidenceCount = results.sumOf { it.evidenceList.size },
            isDemonstrationData = indicator.isDemonstrationData,
            updatedAtEpochMillis = indicator.updatedAtEpochMillis
        )
    }

    private fun formatHistoryEntry(epochMillis: Long, actorName: String, details: String): String {
        val stamp = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.US)
            .format(Date(epochMillis))
        return "[$stamp] $actorName — $details"
    }

    private fun appendHistory(existingLog: String, newEntry: String): String =
        if (existingLog.isBlank()) newEntry else "$existingLog\n$newEntry"
}
