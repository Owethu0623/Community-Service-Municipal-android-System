package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.InventoryItemEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.StockApprovalEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.StockReorderLevelEntity
import com.municipal.msmp.data.local.entity.StockRequestEntity
import com.municipal.msmp.data.local.entity.StockRequestItemEntity
import com.municipal.msmp.data.local.entity.StockSupplierLinkEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.relation.InventoryItemWithDetails
import com.municipal.msmp.data.local.relation.StockRequestWithDetails
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AddSupplierLinkInput
import com.municipal.msmp.domain.model.InventoryActionResult
import com.municipal.msmp.domain.model.InventoryAuditRecord
import com.municipal.msmp.domain.model.InventoryCategoryOption
import com.municipal.msmp.domain.model.InventoryDashboardSummary
import com.municipal.msmp.domain.model.InventoryDepartmentOption
import com.municipal.msmp.domain.model.InventoryEmployeeOption
import com.municipal.msmp.domain.model.InventoryItemDetail
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.InventoryLocationOption
import com.municipal.msmp.domain.model.InventoryMaintenanceRefOption
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.InventoryProcurementPrepSummary
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.ProcurementReorderRecommendation
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.ReorderAlertSeverity
import com.municipal.msmp.domain.model.SaveInventoryItemInput
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockApprovalRecord
import com.municipal.msmp.domain.model.StockApprovalStage
import com.municipal.msmp.domain.model.StockMovementRecord
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.StockReorderLevelRecord
import com.municipal.msmp.domain.model.StockRequestItemRecord
import com.municipal.msmp.domain.model.StockRequestRecord
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.StockRequestUrgency
import com.municipal.msmp.domain.model.StockSupplierLinkRecord
import com.municipal.msmp.domain.model.SubmitStockRequestInput
import com.municipal.msmp.domain.model.UpdateReorderLevelInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.InventoryRepository
import java.time.LocalDate
import java.time.Year
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [InventoryRepository] for Module 12 / Batch 14
 * (Stores & Inventory Management).
 *
 * - Enforces all role and permission rules in business logic via [InventoryPolicy].
 * - Executes stock movements, stock request issues, and balance updates inside Room transactions.
 * - Rejects duplicate movement references and insufficient stock (never silently alters quantities).
 * - Prepares low-stock alerts and reorder recommendations for Batch 16 without auto-creating POs.
 * - Persists locally on a single Android device without cross-device synchronisation.
 */
class InventoryRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : InventoryRepository {

    private val inventoryDao = database.inventoryDao()
    private val departmentDao = database.departmentDao()
    private val userDao = database.userDao()
    private val maintenanceRequestDao = database.maintenanceRequestDao()
    private val notificationDao = database.notificationCentreDao()

    override suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            seeder.seedFoundationIfNeeded()
        }
    }

    override fun observeAllItems(): Flow<List<InventoryItemSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeAllItemsWithDetails(),
                departmentDao.observeAllDepartments()
            ) { items, departments ->
                val deptMap = departments.associateBy { it.departmentId }
                items.map { rel ->
                    rel.toSummary(deptMap[rel.item.departmentId]?.name)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeItemDetail(itemId: Long): Flow<InventoryItemDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeItemWithDetailsById(itemId),
                inventoryDao.observeActiveLocations(),
                userDao.observeAllUsersWithRoles(),
                maintenanceRequestDao.observeAllRequests()
            ) { rel, locations, users, maintenanceReqs ->
                if (rel == null) {
                    null
                } else {
                    val locMap = locations.associateBy { it.locationId }
                    val userMap = users.associateBy { it.user.userId }
                    val maintMap = maintenanceReqs.associateBy { it.requestId }
                    InventoryItemDetail(
                        summary = rel.toSummary(rel.department?.name),
                        reorderConfig = rel.reorderLevelConfig?.toRecord(),
                        supplierLinks = rel.supplierLinks
                            .sortedWith(
                                compareByDescending<StockSupplierLinkEntity> { it.isPreferred }
                                    .thenBy { it.quotedUnitCostCents }
                            )
                            .map { it.toRecord() },
                        movements = rel.movements
                            .sortedByDescending { it.recordedAtEpochMillis }
                            .map { mov ->
                                mov.toRecord(
                                    item = rel.item,
                                    locNameLookup = { locId -> locId?.let { locMap[it]?.name } },
                                    userNameLookup = { uId -> uId?.let { userMap[it]?.user?.fullName } ?: "Stores System" },
                                    maintRefLookup = { reqId -> reqId?.let { maintMap[it]?.requestReference } }
                                )
                            },
                        audits = rel.audits
                            .sortedByDescending { it.createdAtEpochMillis }
                            .map { audit ->
                                audit.toRecord(
                                    actorName = audit.actorUserId?.let { userMap[it]?.user?.fullName } ?: "System"
                                )
                            }
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDashboardSummary(): Flow<InventoryDashboardSummary> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeAllItemsWithDetails(),
                inventoryDao.observeAllStockRequestsWithDetails(),
                inventoryDao.observeAllMovements()
            ) { items, requests, movements ->
                val summaries = items.map { it.toSummary(it.department?.name) }
                val pendingRequests = requests.filter {
                    StockRequestStatus.fromCode(it.request.requestStatus).isPendingAction
                }
                val awaitingSup = requests.count {
                    StockRequestStatus.fromCode(it.request.requestStatus) == StockRequestStatus.SUBMITTED
                }
                val awaitingStores = requests.count {
                    val st = StockRequestStatus.fromCode(it.request.requestStatus)
                    st == StockRequestStatus.SUPERVISOR_APPROVED || st == StockRequestStatus.STORES_APPROVED
                }
                val activeItems = summaries.filter { it.status != InventoryItemStatus.DISCONTINUED }
                val lowOrOut = summaries.count {
                    it.alertSeverity == ReorderAlertSeverity.LOW_STOCK ||
                        it.alertSeverity == ReorderAlertSeverity.OUT_OF_STOCK
                }
                InventoryDashboardSummary(
                    totalItems = summaries.size,
                    availableItems = summaries.count { it.status == InventoryItemStatus.ACTIVE },
                    lowStockItems = summaries.count { it.status == InventoryItemStatus.LOW_STOCK },
                    outOfStockItems = summaries.count { it.status == InventoryItemStatus.OUT_OF_STOCK },
                    discontinuedItems = summaries.count { it.status == InventoryItemStatus.DISCONTINUED },
                    totalUnitsOnHand = activeItems.sumOf { it.quantityOnHand },
                    totalStockValuationCents = activeItems.sumOf { it.totalValueCents },
                    pendingStockRequestsCount = pendingRequests.size,
                    awaitingSupervisorReviewCount = awaitingSup,
                    awaitingStoresProcessingCount = awaitingStores,
                    recentMovementsCount = movements.size,
                    reorderAlertsCount = lowOrOut
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllMovements(): Flow<List<StockMovementRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeAllMovements(),
                inventoryDao.observeAllItemsWithDetails(),
                inventoryDao.observeActiveLocations(),
                userDao.observeAllUsersWithRoles(),
                maintenanceRequestDao.observeAllRequests()
            ) { movements, items, locations, users, maintenanceReqs ->
                val itemMap = items.associateBy { it.item.itemId }
                val locMap = locations.associateBy { it.locationId }
                val userMap = users.associateBy { it.user.userId }
                val maintMap = maintenanceReqs.associateBy { it.requestId }
                movements.mapNotNull { mov ->
                    val item = itemMap[mov.itemId]?.item ?: return@mapNotNull null
                    mov.toRecord(
                        item = item,
                        locNameLookup = { locId -> locId?.let { locMap[it]?.name } },
                        userNameLookup = { uId -> uId?.let { userMap[it]?.user?.fullName } ?: "Stores System" },
                        maintRefLookup = { reqId -> reqId?.let { maintMap[it]?.requestReference } }
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAllStockRequests(): Flow<List<StockRequestRecord>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeAllStockRequestsWithDetails(),
                inventoryDao.observeAllItemsWithDetails(),
                userDao.observeAllUsersWithRoles()
            ) { requests, items, users ->
                val itemMap = items.associateBy { it.item.itemId }
                val userMap = users.associateBy { it.user.userId }
                requests.map { rel ->
                    rel.toRecord(itemMap = itemMap, userMap = userMap)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeProcurementPreparation(): Flow<InventoryProcurementPrepSummary> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            inventoryDao.observeAllItemsWithDetails().map { items ->
                val recommendations = items
                    .mapNotNull { rel ->
                        val summary = rel.toSummary(rel.department?.name)
                        if (summary.status == InventoryItemStatus.DISCONTINUED) return@mapNotNull null
                        val reorderConfig = rel.reorderLevelConfig
                        val reorderPoint = reorderConfig?.reorderPoint ?: rel.item.reorderLevel
                        val minimumLevel = reorderConfig?.minimumLevel ?: 0.0
                        val targetMaxLevel = reorderConfig?.targetMaxLevel ?: maxOf(reorderPoint * 2.0, 10.0)
                        val severity = InventoryPolicy.deriveAlertSeverity(
                            status = summary.status,
                            quantityOnHand = summary.quantityOnHand,
                            reorderPoint = reorderPoint
                        )
                        if (severity == ReorderAlertSeverity.HEALTHY) return@mapNotNull null

                        val recQty = InventoryPolicy.computeRecommendedOrderQuantity(
                            quantityOnHand = summary.quantityOnHand,
                            reorderPoint = reorderPoint,
                            targetMaxLevel = targetMaxLevel,
                            configuredRecommendedQty = reorderConfig?.recommendedReorderQty ?: targetMaxLevel
                        )
                        val preferredSupplier = rel.supplierLinks
                            .sortedWith(
                                compareByDescending<StockSupplierLinkEntity> { it.isPreferred }
                                    .thenBy { it.quotedUnitCostCents }
                            )
                            .firstOrNull()
                        val effectiveUnitCost = preferredSupplier?.quotedUnitCostCents ?: rel.item.unitCostCents
                        val estCost = (recQty * effectiveUnitCost.toDouble()).roundToLong()

                        ProcurementReorderRecommendation(
                            itemId = rel.item.itemId,
                            itemCode = rel.item.itemCode,
                            itemName = rel.item.name,
                            categoryName = rel.category?.name ?: "Uncategorised",
                            departmentName = rel.department?.name ?: "General Stores",
                            storageLocationName = rel.location?.name ?: "Central Store",
                            unitOfMeasurement = rel.item.unitOfMeasurement,
                            currentQuantityOnHand = rel.item.quantityOnHand,
                            minimumLevel = minimumLevel,
                            reorderPoint = reorderPoint,
                            targetMaxLevel = targetMaxLevel,
                            recommendedOrderQuantity = recQty,
                            unitCostCents = effectiveUnitCost,
                            estimatedReplenishmentCostCents = estCost,
                            severity = severity,
                            preferredSupplierName = preferredSupplier?.supplierName,
                            preferredSupplierCode = preferredSupplier?.supplierCode,
                            preferredSupplierPhone = preferredSupplier?.contactPhone,
                            leadTimeDays = preferredSupplier?.leadTimeDays ?: reorderConfig?.leadTimeDays ?: 7,
                            autoFlaggedForProcurement = reorderConfig?.autoFlagForProcurement ?: true
                        )
                    }
                    .sortedWith(
                        compareByDescending<ProcurementReorderRecommendation> {
                            it.severity == ReorderAlertSeverity.OUT_OF_STOCK
                        }.thenBy { it.currentQuantityOnHand }
                    )

                InventoryProcurementPrepSummary(
                    totalAlertItems = recommendations.size,
                    outOfStockCount = recommendations.count { it.severity == ReorderAlertSeverity.OUT_OF_STOCK },
                    lowStockCount = recommendations.count { it.severity == ReorderAlertSeverity.LOW_STOCK },
                    totalEstimatedReplenishmentCostCents = recommendations.sumOf { it.estimatedReplenishmentCostCents },
                    recommendations = recommendations
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveCategories(): Flow<List<InventoryCategoryOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            inventoryDao.observeActiveCategories().map { list ->
                list.map {
                    InventoryCategoryOption(
                        categoryId = it.categoryId,
                        categoryCode = it.categoryCode,
                        name = it.name,
                        description = it.description
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveLocations(): Flow<List<InventoryLocationOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                inventoryDao.observeActiveLocations(),
                departmentDao.observeAllDepartments()
            ) { locs, depts ->
                val deptMap = depts.associateBy { it.departmentId }
                locs.map {
                    InventoryLocationOption(
                        locationId = it.locationId,
                        locationCode = it.locationCode,
                        name = it.name,
                        depotOrBuilding = it.depotOrBuilding,
                        aisleOrBin = it.aisleOrBin,
                        departmentId = it.departmentId,
                        departmentName = it.departmentId?.let { dId -> deptMap[dId]?.name }
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun getFormReferenceOptions(): Triple<
        List<InventoryDepartmentOption>,
        List<InventoryMaintenanceRefOption>,
        List<InventoryEmployeeOption>
        > = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val departments = departmentDao.getActiveDepartments().map {
            InventoryDepartmentOption(
                departmentId = it.departmentId,
                departmentCode = it.departmentCode,
                name = it.name
            )
        }
        val requests = maintenanceRequestDao.getAllRequestsForAdmin().map {
            InventoryMaintenanceRefOption(
                requestId = it.requestId,
                requestReference = it.requestReference,
                title = it.title,
                status = it.currentStatus
            )
        }
        val empProfiles = database.employeeProfileDao().getAllProfiles().associateBy { it.userId }
        val employees = userDao.getAllUsersWithRoles()
            .filter { rel ->
                rel.user.isActive &&
                    AccountStatus.fromCode(rel.user.accountStatus) == AccountStatus.ACTIVE &&
                    rel.roles.any { role ->
                        val rType = UserRoleType.fromCode(role.roleCode)
                        rType != null && rType.isEmployeeRole && rType != UserRoleType.SYSTEM_ADMINISTRATOR
                    }
            }
            .map { rel ->
                InventoryEmployeeOption(
                    userId = rel.user.userId,
                    fullName = rel.user.fullName,
                    email = rel.user.email,
                    departmentId = empProfiles[rel.user.userId]?.departmentId
                )
            }
        Triple(departments, requests, employees)
    }

    override suspend fun saveInventoryItem(
        actorUserId: Long,
        input: SaveInventoryItemInput
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (actor, roles) = resolveActiveActor(actorUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may access inventory.")
        if (!InventoryPolicy.canManageInventoryRegister(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Stores Officers, Administrators, or Department Managers can register or edit inventory items."
            )
        }

        val cleanCode = input.itemCode.trim().uppercase(Locale.US)
        val cleanName = input.name.trim()
        val cleanDesc = input.description.trim()
        val cleanUnit = input.unitOfMeasurement.trim()

        if (cleanCode.length < 3) {
            return@withContext InventoryActionResult.Failure("Item code must be at least 3 characters.")
        }
        if (cleanName.length < 2) {
            return@withContext InventoryActionResult.Failure("Item name must be at least 2 characters.")
        }
        if (cleanDesc.length < 5) {
            return@withContext InventoryActionResult.Failure("Provide a clear item description (at least 5 characters).")
        }
        if (cleanUnit.isEmpty()) {
            return@withContext InventoryActionResult.Failure("Unit of measurement is required.")
        }
        if (input.initialOrCurrentQuantity < 0.0) {
            return@withContext InventoryActionResult.Failure("Stock quantity cannot be negative.")
        }
        if (input.reorderLevel < 0.0) {
            return@withContext InventoryActionResult.Failure("Reorder level cannot be negative.")
        }
        if (input.targetMaxLevel < input.reorderLevel) {
            return@withContext InventoryActionResult.Failure("Target maximum stock level must be at least the reorder level.")
        }
        if (input.unitCostCents < 0L) {
            return@withContext InventoryActionResult.Failure("Unit cost cannot be negative.")
        }

        val category = inventoryDao.getCategoryById(input.categoryId)
            ?: return@withContext InventoryActionResult.Failure("Selected inventory category does not exist.")
        val location = inventoryDao.getLocationById(input.storageLocationId)
            ?: return@withContext InventoryActionResult.Failure("Selected storage location does not exist.")
        val department = departmentDao.getDepartmentById(input.departmentId)
            ?: return@withContext InventoryActionResult.Failure("Selected municipal department does not exist.")
        if (!category.isActive || !location.isActive || !department.isActive) {
            return@withContext InventoryActionResult.Failure("Selected category, storage location, or department is inactive.")
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val existingByCode = inventoryDao.getItemByCode(cleanCode)
            if (existingByCode != null && existingByCode.itemId != input.itemId) {
                return@withTransaction InventoryActionResult.Failure(
                    "Item code '$cleanCode' is already registered in municipal stores."
                )
            }

            if (input.itemId == null) {
                val initialQty = input.initialOrCurrentQuantity
                val derivedStatus = InventoryPolicy.deriveItemStatus(
                    isDiscontinued = input.markDiscontinued,
                    quantityOnHand = initialQty,
                    reorderLevel = input.reorderLevel
                )
                val insertedId = inventoryDao.insertItemStrict(
                    InventoryItemEntity(
                        itemCode = cleanCode,
                        name = cleanName,
                        description = cleanDesc,
                        categoryId = category.categoryId,
                        unitOfMeasurement = cleanUnit,
                        quantityOnHand = initialQty,
                        reorderLevel = input.reorderLevel,
                        unitCostCents = input.unitCostCents,
                        storageLocationId = location.locationId,
                        departmentId = department.departmentId,
                        itemStatus = derivedStatus.code,
                        isDemonstrationData = false,
                        createdByUserId = actor.userId,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                inventoryDao.upsertReorderLevel(
                    StockReorderLevelEntity(
                        itemId = insertedId,
                        minimumLevel = (input.reorderLevel * 0.5).coerceAtLeast(0.0),
                        reorderPoint = input.reorderLevel,
                        targetMaxLevel = maxOf(input.targetMaxLevel, input.reorderLevel),
                        recommendedReorderQty = (input.targetMaxLevel - input.reorderLevel).coerceAtLeast(1.0),
                        leadTimeDays = 7,
                        autoFlagForProcurement = true,
                        updatedByUserId = actor.userId,
                        updatedAtEpochMillis = now
                    )
                )

                var openingMovId: Long? = null
                if (initialQty > 0.0) {
                    val movRef = generateUniqueMovementReference("OPEN")
                    openingMovId = inventoryDao.insertMovementStrict(
                        StockMovementEntity(
                            movementReference = movRef,
                            itemId = insertedId,
                            movementType = StockMovementType.RECEIPT.code,
                            quantity = initialQty,
                            quantityBefore = 0.0,
                            quantityAfter = initialQty,
                            unitCostCents = input.unitCostCents,
                            movementDateEpochDay = today,
                            recordedAtEpochMillis = now,
                            responsibleEmployeeUserId = actor.userId,
                            destinationLocationId = location.locationId,
                            reason = "Initial opening stock on item registration."
                        )
                    )
                }

                inventoryDao.insertAuditStrict(
                    InventoryAuditEntity(
                        itemId = insertedId,
                        movementId = openingMovId,
                        actionType = "ITEM_REGISTERED",
                        previousQuantity = 0.0,
                        newQuantity = initialQty,
                        actorUserId = actor.userId,
                        actorRoleCode = roleCode,
                        summary = "Registered inventory item $cleanCode ($cleanName) at ${location.name} with $initialQty $cleanUnit.",
                        createdAtEpochMillis = now
                    )
                )
                InventoryActionResult.Success(
                    message = "Inventory item $cleanCode registered.",
                    recordId = insertedId
                )
            } else {
                val existing = inventoryDao.getItemById(input.itemId)
                    ?: return@withTransaction InventoryActionResult.Failure("Inventory item not found.")

                if (abs(input.initialOrCurrentQuantity - existing.quantityOnHand) > 1e-4) {
                    return@withTransaction InventoryActionResult.Failure(
                        "Stock quantity cannot be edited directly here (${existing.quantityOnHand} ${existing.unitOfMeasurement}). Record a Stock Movement to change stock balances."
                    )
                }

                val derivedStatus = InventoryPolicy.deriveItemStatus(
                    isDiscontinued = input.markDiscontinued,
                    quantityOnHand = existing.quantityOnHand,
                    reorderLevel = input.reorderLevel
                )
                inventoryDao.updateItem(
                    existing.copy(
                        itemCode = cleanCode,
                        name = cleanName,
                        description = cleanDesc,
                        categoryId = category.categoryId,
                        unitOfMeasurement = cleanUnit,
                        reorderLevel = input.reorderLevel,
                        unitCostCents = input.unitCostCents,
                        storageLocationId = location.locationId,
                        departmentId = department.departmentId,
                        itemStatus = derivedStatus.code,
                        updatedAtEpochMillis = now
                    )
                )
                val existingReorder = inventoryDao.getReorderLevelForItem(existing.itemId)
                inventoryDao.upsertReorderLevel(
                    StockReorderLevelEntity(
                        reorderLevelId = existingReorder?.reorderLevelId ?: 0L,
                        itemId = existing.itemId,
                        minimumLevel = existingReorder?.minimumLevel ?: (input.reorderLevel * 0.5),
                        reorderPoint = input.reorderLevel,
                        targetMaxLevel = maxOf(input.targetMaxLevel, input.reorderLevel),
                        recommendedReorderQty = existingReorder?.recommendedReorderQty
                            ?: (input.targetMaxLevel - input.reorderLevel).coerceAtLeast(1.0),
                        leadTimeDays = existingReorder?.leadTimeDays ?: 7,
                        autoFlagForProcurement = existingReorder?.autoFlagForProcurement ?: true,
                        updatedByUserId = actor.userId,
                        updatedAtEpochMillis = now
                    )
                )
                inventoryDao.insertAuditStrict(
                    InventoryAuditEntity(
                        itemId = existing.itemId,
                        actionType = "ITEM_UPDATED",
                        previousQuantity = existing.quantityOnHand,
                        newQuantity = existing.quantityOnHand,
                        actorUserId = actor.userId,
                        actorRoleCode = roleCode,
                        summary = "Updated register metadata for $cleanCode ($cleanName).",
                        createdAtEpochMillis = now
                    )
                )
                InventoryActionResult.Success(
                    message = "Inventory item $cleanCode updated.",
                    recordId = existing.itemId
                )
            }
        }
        result
    }

    override suspend fun recordStockMovement(
        actorUserId: Long,
        input: RecordStockMovementInput
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (actor, roles) = resolveActiveActor(actorUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may record stock movements.")
        if (!InventoryPolicy.canRecordStockMovements(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Stores Officers or Administrators may post stock movements."
            )
        }

        if (input.quantity <= 0.0 || input.quantity.isNaN() || input.quantity.isInfinite()) {
            return@withContext InventoryActionResult.Failure("Movement quantity must be greater than zero.")
        }
        val cleanReason = input.reason.trim()
        if (cleanReason.length < 3) {
            return@withContext InventoryActionResult.Failure("Provide a clear reason for this stock movement.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val item = inventoryDao.getItemById(input.itemId)
                ?: return@withTransaction InventoryActionResult.Failure("Inventory item not found.")

            if (item.itemStatus == InventoryItemStatus.DISCONTINUED.code) {
                return@withTransaction InventoryActionResult.Failure(
                    "Item ${item.itemCode} is discontinued and cannot process stock movements unless reactivated."
                )
            }

            val ref = input.movementReference?.trim()?.takeIf { it.isNotEmpty() }
                ?.uppercase(Locale.US)
                ?: generateUniqueMovementReference(input.movementType.code.take(3))

            if (inventoryDao.getMovementByReference(ref) != null) {
                return@withTransaction InventoryActionResult.Failure(
                    "Duplicate movement reference '$ref'. Each stock movement requires a unique reference."
                )
            }

            if (input.linkedMaintenanceRequestId != null) {
                val maintReq = maintenanceRequestDao.getRequestById(input.linkedMaintenanceRequestId)
                    ?: return@withTransaction InventoryActionResult.Failure("Linked maintenance request not found.")
                if (maintReq.currentStatus == "CANCELLED") {
                    return@withTransaction InventoryActionResult.Failure("Cannot issue stock against a cancelled maintenance request.")
                }
            }

            var destinationLocId: Long? = input.destinationLocationId
            var sourceLocId: Long? = null
            var updatedStorageLocId = item.storageLocationId

            when (input.movementType) {
                StockMovementType.RECEIPT,
                StockMovementType.RETURN,
                StockMovementType.ADJUSTMENT_IN -> {
                    destinationLocId = item.storageLocationId
                }
                StockMovementType.ISSUE,
                StockMovementType.ADJUSTMENT_OUT,
                StockMovementType.DAMAGED_LOST -> {
                    sourceLocId = item.storageLocationId
                }
                StockMovementType.TRANSFER -> {
                    val targetLocId = input.destinationLocationId
                        ?: return@withTransaction InventoryActionResult.Failure(
                            "Select a destination storage location for stock transfers."
                        )
                    val targetLoc = inventoryDao.getLocationById(targetLocId)
                        ?: return@withTransaction InventoryActionResult.Failure("Destination storage location not found.")
                    if (!targetLoc.isActive) {
                        return@withTransaction InventoryActionResult.Failure("Destination storage location is inactive.")
                    }
                    if (targetLoc.locationId == item.storageLocationId) {
                        return@withTransaction InventoryActionResult.Failure(
                            "Destination location must differ from the current storage location."
                        )
                    }
                    sourceLocId = item.storageLocationId
                    destinationLocId = targetLoc.locationId
                    updatedStorageLocId = targetLoc.locationId
                }
            }

            val nextBalance = InventoryPolicy.computeNextBalance(
                currentQuantity = item.quantityOnHand,
                movementType = input.movementType,
                movementQuantity = input.quantity
            ) ?: return@withTransaction InventoryActionResult.Failure(
                "Insufficient stock for ${item.itemCode} (${item.name}): requested ${InventoryPolicy.formatQuantity(input.quantity, item.unitOfMeasurement)}, available ${InventoryPolicy.formatQuantity(item.quantityOnHand, item.unitOfMeasurement)}."
            )

            val reorderCfg = inventoryDao.getReorderLevelForItem(item.itemId)
            val effectiveReorder = reorderCfg?.reorderPoint ?: item.reorderLevel
            val nextStatus = InventoryPolicy.deriveItemStatus(
                isDiscontinued = false,
                quantityOnHand = nextBalance,
                reorderLevel = effectiveReorder
            )

            inventoryDao.updateItem(
                item.copy(
                    quantityOnHand = nextBalance,
                    storageLocationId = updatedStorageLocId,
                    itemStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )

            val movementId = inventoryDao.insertMovementStrict(
                StockMovementEntity(
                    movementReference = ref,
                    itemId = item.itemId,
                    movementType = input.movementType.code,
                    quantity = input.quantity,
                    quantityBefore = item.quantityOnHand,
                    quantityAfter = nextBalance,
                    unitCostCents = item.unitCostCents,
                    movementDateEpochDay = input.movementDateEpochDay,
                    recordedAtEpochMillis = now,
                    responsibleEmployeeUserId = actor.userId,
                    sourceLocationId = sourceLocId,
                    destinationLocationId = destinationLocId,
                    linkedMaintenanceRequestId = input.linkedMaintenanceRequestId,
                    reason = cleanReason,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() }
                )
            )

            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    itemId = item.itemId,
                    movementId = movementId,
                    actionType = "STOCK_MOVEMENT_${input.movementType.code}",
                    previousQuantity = item.quantityOnHand,
                    newQuantity = nextBalance,
                    actorUserId = actor.userId,
                    actorRoleCode = roleCode,
                    summary = "${input.movementType.displayName} of ${InventoryPolicy.formatQuantity(input.quantity, item.unitOfMeasurement)} for ${item.itemCode} (Ref: $ref). Balance: ${item.quantityOnHand} -> $nextBalance.",
                    createdAtEpochMillis = now
                )
            )

            if (nextStatus == InventoryItemStatus.LOW_STOCK || nextStatus == InventoryItemStatus.OUT_OF_STOCK) {
                notifyStoresAndProcurementLowStock(
                    itemCode = item.itemCode,
                    itemName = item.name,
                    newBalance = nextBalance,
                    unit = item.unitOfMeasurement,
                    status = nextStatus,
                    itemId = item.itemId,
                    now = now
                )
            }

            InventoryActionResult.Success(
                message = "${input.movementType.displayName} recorded ($ref). New balance: ${InventoryPolicy.formatQuantity(nextBalance, item.unitOfMeasurement)}.",
                recordId = movementId
            )
        }
        result
    }

    override suspend fun submitStockRequest(
        requesterUserId: Long,
        input: SubmitStockRequestInput
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (requester, roles) = resolveActiveActor(requesterUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may submit stock requests.")
        if (!InventoryPolicy.canSubmitStockRequest(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: your role cannot submit internal stock requests."
            )
        }

        val cleanPurpose = input.purpose.trim()
        if (cleanPurpose.length < 5) {
            return@withContext InventoryActionResult.Failure("Provide a clear operational purpose (at least 5 characters).")
        }
        if (input.lines.isEmpty()) {
            return@withContext InventoryActionResult.Failure("Add at least one stock item line to submit a request.")
        }
        if (input.lines.any { it.requestedQuantity <= 0.0 }) {
            return@withContext InventoryActionResult.Failure("Every requested quantity must be greater than zero.")
        }
        if (input.lines.map { it.itemId }.distinct().size != input.lines.size) {
            return@withContext InventoryActionResult.Failure("Duplicate items on the same stock request are not allowed; combine quantities onto one line.")
        }

        val dept = departmentDao.getDepartmentById(input.departmentId)
            ?: return@withContext InventoryActionResult.Failure("Selected requesting department does not exist.")
        if (!dept.isActive) {
            return@withContext InventoryActionResult.Failure("Selected requesting department is inactive.")
        }

        if (input.linkedMaintenanceRequestId != null) {
            maintenanceRequestDao.getRequestById(input.linkedMaintenanceRequestId)
                ?: return@withContext InventoryActionResult.Failure("Linked maintenance request not found.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val loadedItems = mutableListOf<Pair<InventoryItemEntity, com.municipal.msmp.domain.model.StockRequestLineInput>>()
            for (line in input.lines) {
                val item = inventoryDao.getItemById(line.itemId)
                    ?: return@withTransaction InventoryActionResult.Failure("Requested inventory item ID ${line.itemId} not found.")
                if (item.itemStatus == InventoryItemStatus.DISCONTINUED.code) {
                    return@withTransaction InventoryActionResult.Failure("Item ${item.itemCode} is discontinued and cannot be requested.")
                }
                loadedItems += item to line
            }

            val ref = generateUniqueStockRequestReference()
            // IMPORTANT: Do NOT deduct stock upon submission.
            val reqId = inventoryDao.insertStockRequestStrict(
                StockRequestEntity(
                    requestReference = ref,
                    requestedByUserId = requester.userId,
                    departmentId = dept.departmentId,
                    linkedMaintenanceRequestId = input.linkedMaintenanceRequestId,
                    purpose = cleanPurpose,
                    urgencyLevel = input.urgency.code,
                    requestStatus = StockRequestStatus.SUBMITTED.code,
                    requiredByEpochDay = input.requiredByEpochDay,
                    requestedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            loadedItems.forEach { (item, line) ->
                inventoryDao.insertStockRequestItemStrict(
                    StockRequestItemEntity(
                        stockRequestId = reqId,
                        itemId = item.itemId,
                        requestedQuantity = line.requestedQuantity,
                        approvedQuantity = null,
                        issuedQuantity = 0.0,
                        notes = line.notes?.trim()?.takeIf { it.isNotEmpty() }
                    )
                )
            }

            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    stockRequestId = reqId,
                    actionType = "STOCK_REQUEST_SUBMITTED",
                    actorUserId = requester.userId,
                    actorRoleCode = roleCode,
                    summary = "Stock request $ref submitted for ${dept.name} (${loadedItems.size} line item(s)). No stock deducted at submission.",
                    createdAtEpochMillis = now
                )
            )

            notifyRoles(
                targetRoles = setOf(UserRoleType.SUPERVISOR, UserRoleType.STORES_OFFICER),
                title = "New Stock Request $ref",
                message = "${requester.fullName} (${dept.name}) submitted stock requisition $ref for review.",
                relatedRecordId = reqId,
                priority = if (input.urgency == StockRequestUrgency.EMERGENCY) NotificationPriority.HIGH else NotificationPriority.NORMAL,
                now = now
            )

            InventoryActionResult.Success(
                message = "Stock request $ref submitted for supervisor review (stock balances unchanged).",
                recordId = reqId
            )
        }
        result
    }

    override suspend fun reviewStockRequestAsSupervisor(
        stockRequestId: Long,
        supervisorUserId: Long,
        decision: StockApprovalDecision,
        comments: String?
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (supervisor, roles) = resolveActiveActor(supervisorUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may review stock requests.")
        if (!InventoryPolicy.canSupervisorReviewStockRequest(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Supervisors, Department Managers, or Administrators can review submitted stock requests."
            )
        }

        val cleanComments = comments?.trim()?.takeIf { it.isNotEmpty() }
        if (decision == StockApprovalDecision.REJECTED && (cleanComments == null || cleanComments.length < 3)) {
            return@withContext InventoryActionResult.Failure("Provide a rejection reason when rejecting a stock request.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val req = inventoryDao.getStockRequestById(stockRequestId)
                ?: return@withTransaction InventoryActionResult.Failure("Stock request not found.")
            if (StockRequestStatus.fromCode(req.requestStatus) != StockRequestStatus.SUBMITTED) {
                return@withTransaction InventoryActionResult.Failure(
                    "Only SUBMITTED stock requests can undergo supervisor review."
                )
            }
            if (req.requestedByUserId == supervisor.userId) {
                return@withTransaction InventoryActionResult.Failure(
                    "Separation of duties: the requester cannot supervisor-approve their own stock request."
                )
            }

            val nextStatus = if (decision == StockApprovalDecision.APPROVED) {
                StockRequestStatus.SUPERVISOR_APPROVED
            } else {
                StockRequestStatus.SUPERVISOR_REJECTED
            }

            inventoryDao.updateStockRequest(
                req.copy(
                    requestStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            inventoryDao.insertStockApprovalStrict(
                StockApprovalEntity(
                    stockRequestId = req.stockRequestId,
                    approvalStage = StockApprovalStage.SUPERVISOR_REVIEW.code,
                    decision = decision.code,
                    reviewerUserId = supervisor.userId,
                    comments = cleanComments,
                    decidedAtEpochMillis = now
                )
            )
            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    stockRequestId = req.stockRequestId,
                    actionType = "STOCK_REQUEST_SUPERVISOR_${decision.code}",
                    actorUserId = supervisor.userId,
                    actorRoleCode = roleCode,
                    summary = "Supervisor ${supervisor.fullName} ${decision.displayName.lowercase(Locale.US)} stock request ${req.requestReference}.",
                    createdAtEpochMillis = now
                )
            )

            if (decision == StockApprovalDecision.APPROVED) {
                notifyRoles(
                    targetRoles = setOf(UserRoleType.STORES_OFFICER),
                    title = "Stock Request Ready for Stores: ${req.requestReference}",
                    message = "Supervisor approved ${req.requestReference}. Check store availability and issue stock.",
                    relatedRecordId = req.stockRequestId,
                    priority = NotificationPriority.NORMAL,
                    now = now
                )
            }

            InventoryActionResult.Success(
                message = "Stock request ${req.requestReference} ${decision.displayName.lowercase(Locale.US)} by supervisor.",
                recordId = req.stockRequestId
            )
        }
        result
    }

    override suspend fun processStockRequestAsStores(
        stockRequestId: Long,
        storesUserId: Long,
        decision: StockApprovalDecision,
        issueImmediately: Boolean,
        approvedQuantities: Map<Long, Double>,
        movementReferencePrefix: String?,
        comments: String?
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (storesUser, roles) = resolveActiveActor(storesUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may process stores requisitions.")
        if (!InventoryPolicy.canStoresProcessStockRequest(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Stores Officers or Administrators may approve availability or issue stock requests."
            )
        }

        val cleanComments = comments?.trim()?.takeIf { it.isNotEmpty() }
        if (decision == StockApprovalDecision.REJECTED && (cleanComments == null || cleanComments.length < 3)) {
            return@withContext InventoryActionResult.Failure("Provide a reason when rejecting a stock request in stores.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val req = inventoryDao.getStockRequestById(stockRequestId)
                ?: return@withTransaction InventoryActionResult.Failure("Stock request not found.")
            val currentStatus = StockRequestStatus.fromCode(req.requestStatus)
            if (currentStatus != StockRequestStatus.SUPERVISOR_APPROVED &&
                currentStatus != StockRequestStatus.STORES_APPROVED
            ) {
                return@withTransaction InventoryActionResult.Failure(
                    "Stores processing requires a Supervisor-approved request (current status: ${currentStatus.displayName})."
                )
            }

            if (decision == StockApprovalDecision.REJECTED) {
                inventoryDao.updateStockRequest(
                    req.copy(
                        requestStatus = StockRequestStatus.REJECTED.code,
                        updatedAtEpochMillis = now
                    )
                )
                inventoryDao.insertStockApprovalStrict(
                    StockApprovalEntity(
                        stockRequestId = req.stockRequestId,
                        approvalStage = StockApprovalStage.STORES_REVIEW.code,
                        decision = StockApprovalDecision.REJECTED.code,
                        reviewerUserId = storesUser.userId,
                        comments = cleanComments,
                        decidedAtEpochMillis = now
                    )
                )
                inventoryDao.insertAuditStrict(
                    InventoryAuditEntity(
                        stockRequestId = req.stockRequestId,
                        actionType = "STOCK_REQUEST_STORES_REJECTED",
                        actorUserId = storesUser.userId,
                        actorRoleCode = roleCode,
                        summary = "Stores rejected stock request ${req.requestReference}: $cleanComments",
                        createdAtEpochMillis = now
                    )
                )
                return@withTransaction InventoryActionResult.Success(
                    message = "Stock request ${req.requestReference} rejected by stores.",
                    recordId = req.stockRequestId
                )
            }

            val lines = inventoryDao.getItemsForStockRequest(req.stockRequestId)
            if (lines.isEmpty()) {
                return@withTransaction InventoryActionResult.Failure("Stock request has no line items.")
            }

            // Availability check and quantity validation for every line before committing
            val resolvedLines = mutableListOf<Triple<StockRequestItemEntity, InventoryItemEntity, Double>>()
            for (line in lines) {
                val item = inventoryDao.getItemById(line.itemId)
                    ?: return@withTransaction InventoryActionResult.Failure("Inventory item ID ${line.itemId} no longer exists.")
                if (item.itemStatus == InventoryItemStatus.DISCONTINUED.code) {
                    return@withTransaction InventoryActionResult.Failure(
                        "Item ${item.itemCode} (${item.name}) is discontinued and cannot be issued."
                    )
                }
                val targetQty = approvedQuantities[line.requestItemId]
                    ?: line.approvedQuantity
                    ?: line.requestedQuantity
                if (targetQty <= 0.0 || targetQty > line.requestedQuantity + 1e-6) {
                    return@withTransaction InventoryActionResult.Failure(
                        "Approved quantity for ${item.itemCode} must be > 0 and at most requested (${line.requestedQuantity})."
                    )
                }
                if (item.quantityOnHand + 1e-6 < targetQty) {
                    return@withTransaction InventoryActionResult.Failure(
                        "Insufficient stock for ${item.itemCode} (${item.name}): requested ${InventoryPolicy.formatQuantity(targetQty, item.unitOfMeasurement)}, available ${InventoryPolicy.formatQuantity(item.quantityOnHand, item.unitOfMeasurement)}."
                    )
                }
                resolvedLines += Triple(line, item, targetQty)
            }

            resolvedLines.forEach { (line, _, targetQty) ->
                inventoryDao.updateStockRequestItem(
                    line.copy(approvedQuantity = targetQty)
                )
            }

            if (currentStatus == StockRequestStatus.SUPERVISOR_APPROVED) {
                inventoryDao.insertStockApprovalStrict(
                    StockApprovalEntity(
                        stockRequestId = req.stockRequestId,
                        approvalStage = StockApprovalStage.STORES_REVIEW.code,
                        decision = StockApprovalDecision.APPROVED.code,
                        reviewerUserId = storesUser.userId,
                        comments = cleanComments ?: "Availability verified in municipal stores.",
                        decidedAtEpochMillis = now
                    )
                )
            }

            if (!issueImmediately) {
                inventoryDao.updateStockRequest(
                    req.copy(
                        requestStatus = StockRequestStatus.STORES_APPROVED.code,
                        updatedAtEpochMillis = now
                    )
                )
                inventoryDao.insertAuditStrict(
                    InventoryAuditEntity(
                        stockRequestId = req.stockRequestId,
                        actionType = "STOCK_REQUEST_STORES_APPROVED",
                        actorUserId = storesUser.userId,
                        actorRoleCode = roleCode,
                        summary = "Stores checked availability and approved ${req.requestReference} for issuing.",
                        createdAtEpochMillis = now
                    )
                )
                return@withTransaction InventoryActionResult.Success(
                    message = "Availability verified: ${req.requestReference} approved by stores (ready to issue).",
                    recordId = req.stockRequestId
                )
            }

            issueLinesInTransaction(
                req = req,
                resolvedLines = resolvedLines,
                storesUser = storesUser,
                roleCode = roleCode,
                movementReferencePrefix = movementReferencePrefix,
                notes = cleanComments,
                now = now
            )
        }
        result
    }

    override suspend fun issueApprovedStockRequest(
        stockRequestId: Long,
        storesUserId: Long,
        movementReferencePrefix: String?,
        notes: String?
    ): InventoryActionResult = processStockRequestAsStores(
        stockRequestId = stockRequestId,
        storesUserId = storesUserId,
        decision = StockApprovalDecision.APPROVED,
        issueImmediately = true,
        movementReferencePrefix = movementReferencePrefix,
        comments = notes
    )

    private suspend fun issueLinesInTransaction(
        req: StockRequestEntity,
        resolvedLines: List<Triple<StockRequestItemEntity, InventoryItemEntity, Double>>,
        storesUser: UserEntity,
        roleCode: String,
        movementReferencePrefix: String?,
        notes: String?,
        now: Long
    ): InventoryActionResult {
        val today = LocalDate.now().toEpochDay()
        val cleanPrefix = movementReferencePrefix?.trim()?.takeIf { it.isNotEmpty() }?.uppercase(Locale.US)

        for ((index, entry) in resolvedLines.withIndex()) {
            val (line, currentItem, qtyToIssue) = entry
            val ref = if (cleanPrefix != null) {
                if (resolvedLines.size == 1) cleanPrefix else "$cleanPrefix-${index + 1}"
            } else {
                generateUniqueMovementReference("ISS")
            }
            if (inventoryDao.getMovementByReference(ref) != null) {
                return InventoryActionResult.Failure(
                    "Duplicate movement reference '$ref'. Supply a unique issue reference."
                )
            }

            val nextBalance = InventoryPolicy.computeNextBalance(
                currentQuantity = currentItem.quantityOnHand,
                movementType = StockMovementType.ISSUE,
                movementQuantity = qtyToIssue
            ) ?: return InventoryActionResult.Failure(
                "Insufficient stock for ${currentItem.itemCode}: available ${currentItem.quantityOnHand}, requested $qtyToIssue."
            )

            val reorderCfg = inventoryDao.getReorderLevelForItem(currentItem.itemId)
            val effectiveReorder = reorderCfg?.reorderPoint ?: currentItem.reorderLevel
            val nextStatus = InventoryPolicy.deriveItemStatus(
                isDiscontinued = false,
                quantityOnHand = nextBalance,
                reorderLevel = effectiveReorder
            )

            inventoryDao.updateItem(
                currentItem.copy(
                    quantityOnHand = nextBalance,
                    itemStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )

            inventoryDao.updateStockRequestItem(
                line.copy(
                    approvedQuantity = qtyToIssue,
                    issuedQuantity = qtyToIssue
                )
            )

            val movementId = inventoryDao.insertMovementStrict(
                StockMovementEntity(
                    movementReference = ref,
                    itemId = currentItem.itemId,
                    movementType = StockMovementType.ISSUE.code,
                    quantity = qtyToIssue,
                    quantityBefore = currentItem.quantityOnHand,
                    quantityAfter = nextBalance,
                    unitCostCents = currentItem.unitCostCents,
                    movementDateEpochDay = today,
                    recordedAtEpochMillis = now,
                    responsibleEmployeeUserId = storesUser.userId,
                    sourceLocationId = currentItem.storageLocationId,
                    linkedStockRequestId = req.stockRequestId,
                    linkedMaintenanceRequestId = req.linkedMaintenanceRequestId,
                    reason = "Issued against stock request ${req.requestReference}: ${req.purpose}",
                    notes = notes
                )
            )

            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    itemId = currentItem.itemId,
                    stockRequestId = req.stockRequestId,
                    movementId = movementId,
                    actionType = "STOCK_REQUEST_ITEM_ISSUED",
                    previousQuantity = currentItem.quantityOnHand,
                    newQuantity = nextBalance,
                    actorUserId = storesUser.userId,
                    actorRoleCode = roleCode,
                    summary = "Issued ${InventoryPolicy.formatQuantity(qtyToIssue, currentItem.unitOfMeasurement)} of ${currentItem.itemCode} for ${req.requestReference} ($ref).",
                    createdAtEpochMillis = now
                )
            )

            if (nextStatus == InventoryItemStatus.LOW_STOCK || nextStatus == InventoryItemStatus.OUT_OF_STOCK) {
                notifyStoresAndProcurementLowStock(
                    itemCode = currentItem.itemCode,
                    itemName = currentItem.name,
                    newBalance = nextBalance,
                    unit = currentItem.unitOfMeasurement,
                    status = nextStatus,
                    itemId = currentItem.itemId,
                    now = now
                )
            }
        }

        inventoryDao.updateStockRequest(
            req.copy(
                requestStatus = StockRequestStatus.ISSUED.code,
                updatedAtEpochMillis = now
            )
        )
        inventoryDao.insertStockApprovalStrict(
            StockApprovalEntity(
                stockRequestId = req.stockRequestId,
                approvalStage = StockApprovalStage.STORES_ISSUE.code,
                decision = StockApprovalDecision.APPROVED.code,
                reviewerUserId = storesUser.userId,
                comments = notes ?: "Stock issued and movement ledger updated.",
                decidedAtEpochMillis = now
            )
        )

        notifyUser(
            userId = req.requestedByUserId,
            title = "Stock Issued: ${req.requestReference}",
            message = "Municipal stores issued your stock request ${req.requestReference} (${resolvedLines.size} line item(s)).",
            relatedRecordId = req.stockRequestId,
            priority = NotificationPriority.NORMAL,
            now = now
        )

        return InventoryActionResult.Success(
            message = "Stock request ${req.requestReference} issued and ${resolvedLines.size} stock movement(s) recorded.",
            recordId = req.stockRequestId
        )
    }

    override suspend fun updateReorderLevel(
        actorUserId: Long,
        input: UpdateReorderLevelInput
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (actor, roles) = resolveActiveActor(actorUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may update reorder thresholds.")
        if (!InventoryPolicy.canConfigureReorderLevels(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Stores Officers, Procurement Officers, or Administrators can update reorder thresholds."
            )
        }
        if (input.minimumLevel < 0.0 || input.reorderPoint < input.minimumLevel ||
            input.targetMaxLevel < input.reorderPoint || input.recommendedReorderQty <= 0.0
        ) {
            return@withContext InventoryActionResult.Failure(
                "Ensure 0 <= minimum <= reorder point <= target max, and recommended reorder qty > 0."
            )
        }
        if (input.leadTimeDays < 1) {
            return@withContext InventoryActionResult.Failure("Supplier lead time must be at least 1 day.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val item = inventoryDao.getItemById(input.itemId)
                ?: return@withTransaction InventoryActionResult.Failure("Inventory item not found.")
            val existing = inventoryDao.getReorderLevelForItem(item.itemId)
            inventoryDao.upsertReorderLevel(
                StockReorderLevelEntity(
                    reorderLevelId = existing?.reorderLevelId ?: 0L,
                    itemId = item.itemId,
                    minimumLevel = input.minimumLevel,
                    reorderPoint = input.reorderPoint,
                    targetMaxLevel = input.targetMaxLevel,
                    recommendedReorderQty = input.recommendedReorderQty,
                    leadTimeDays = input.leadTimeDays,
                    autoFlagForProcurement = input.autoFlagForProcurement,
                    updatedByUserId = actor.userId,
                    updatedAtEpochMillis = now
                )
            )
            val nextStatus = InventoryPolicy.deriveItemStatus(
                isDiscontinued = item.itemStatus == InventoryItemStatus.DISCONTINUED.code,
                quantityOnHand = item.quantityOnHand,
                reorderLevel = input.reorderPoint
            )
            inventoryDao.updateItem(
                item.copy(
                    reorderLevel = input.reorderPoint,
                    itemStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    itemId = item.itemId,
                    actionType = "REORDER_LEVEL_UPDATED",
                    previousQuantity = item.quantityOnHand,
                    newQuantity = item.quantityOnHand,
                    actorUserId = actor.userId,
                    actorRoleCode = roleCode,
                    summary = "Updated reorder point for ${item.itemCode} to ${input.reorderPoint} (Target max ${input.targetMaxLevel}, recommended qty ${input.recommendedReorderQty}).",
                    createdAtEpochMillis = now
                )
            )
            InventoryActionResult.Success(
                message = "Reorder thresholds updated for ${item.itemCode}.",
                recordId = item.itemId
            )
        }
        result
    }

    override suspend fun addSupplierLink(
        actorUserId: Long,
        input: AddSupplierLinkInput
    ): InventoryActionResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        val (actor, roles) = resolveActiveActor(actorUserId)
            ?: return@withContext InventoryActionResult.Failure("Only active municipal accounts may link suppliers.")
        if (!InventoryPolicy.canConfigureReorderLevels(roles)) {
            return@withContext InventoryActionResult.Failure(
                "Permission denied: only Stores Officers, Procurement Officers, or Administrators can link suppliers."
            )
        }
        val cleanCode = input.supplierCode.trim().uppercase(Locale.US)
        val cleanName = input.supplierName.trim()
        val cleanPhone = input.contactPhone.trim()
        if (cleanCode.length < 2 || cleanName.length < 2 || cleanPhone.length < 5) {
            return@withContext InventoryActionResult.Failure("Supplier code, name, and valid contact phone are required.")
        }
        if (input.quotedUnitCostCents < 0L || input.leadTimeDays < 1) {
            return@withContext InventoryActionResult.Failure("Quoted unit cost must be >= 0 and lead time >= 1 day.")
        }

        val now = System.currentTimeMillis()
        val roleCode = primaryRoleCode(roles)

        val result = database.withTransaction {
            val item = inventoryDao.getItemById(input.itemId)
                ?: return@withTransaction InventoryActionResult.Failure("Inventory item not found.")

            if (input.isPreferred) {
                inventoryDao.getSupplierLinksForItem(item.itemId).forEach { existingLink ->
                    if (existingLink.isPreferred) {
                        inventoryDao.updateSupplierLink(existingLink.copy(isPreferred = false))
                    }
                }
            }

            val linkId = inventoryDao.insertSupplierLinkStrict(
                StockSupplierLinkEntity(
                    itemId = item.itemId,
                    supplierCode = cleanCode,
                    supplierName = cleanName,
                    supplierSku = input.supplierSku?.trim()?.takeIf { it.isNotEmpty() },
                    contactPhone = cleanPhone,
                    contactEmail = input.contactEmail?.trim()?.takeIf { it.isNotEmpty() },
                    quotedUnitCostCents = input.quotedUnitCostCents,
                    leadTimeDays = input.leadTimeDays,
                    isPreferred = input.isPreferred,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            inventoryDao.insertAuditStrict(
                InventoryAuditEntity(
                    itemId = item.itemId,
                    actionType = "SUPPLIER_LINK_ADDED",
                    actorUserId = actor.userId,
                    actorRoleCode = roleCode,
                    summary = "Linked supplier $cleanCode ($cleanName) to ${item.itemCode} for Batch 16 procurement prep.",
                    createdAtEpochMillis = now
                )
            )
            InventoryActionResult.Success(
                message = "Supplier $cleanName linked to ${item.itemCode}.",
                recordId = linkId
            )
        }
        result
    }

    private suspend fun resolveActiveActor(userId: Long): Pair<UserEntity, Set<UserRoleType>>? {
        val rel = userDao.getUserWithRoles(userId) ?: return null
        if (!rel.user.isActive || AccountStatus.fromCode(rel.user.accountStatus) != AccountStatus.ACTIVE) {
            return null
        }
        val roles = rel.roles.mapNotNull { UserRoleType.fromCode(it.roleCode) }.toSet()
        return rel.user to roles
    }

    private fun primaryRoleCode(roles: Set<UserRoleType>): String =
        roles.firstOrNull { it == UserRoleType.STORES_OFFICER }?.roleCode
            ?: roles.firstOrNull()?.roleCode
            ?: "STAFF"

    private suspend fun generateUniqueMovementReference(tag: String): String {
        val year = Year.now().value
        var seq = (inventoryDao.getMaxMovementId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "MOV-%s-%d-%05d", tag.uppercase(Locale.US), year, seq)
            if (inventoryDao.getMovementByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueStockRequestReference(): String {
        val year = Year.now().value
        var seq = (inventoryDao.getMaxStockRequestId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "STK-%d-%05d", year, seq)
            if (inventoryDao.getStockRequestByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun notifyStoresAndProcurementLowStock(
        itemCode: String,
        itemName: String,
        newBalance: Double,
        unit: String,
        status: InventoryItemStatus,
        itemId: Long,
        now: Long
    ) {
        val title = if (status == InventoryItemStatus.OUT_OF_STOCK) {
            "Out of Stock Alert: $itemCode"
        } else {
            "Low Stock Alert: $itemCode"
        }
        val priority = if (status == InventoryItemStatus.OUT_OF_STOCK) {
            NotificationPriority.URGENT
        } else {
            NotificationPriority.HIGH
        }
        val msg = "$itemName ($itemCode) balance is now ${InventoryPolicy.formatQuantity(newBalance, unit)}. Flagged for Batch 16 procurement preparation."
        notifyRoles(
            targetRoles = setOf(UserRoleType.STORES_OFFICER, UserRoleType.PROCUREMENT_OFFICER),
            title = title,
            message = msg,
            relatedRecordId = itemId,
            priority = priority,
            now = now
        )
    }

    private suspend fun notifyRoles(
        targetRoles: Set<UserRoleType>,
        title: String,
        message: String,
        relatedRecordId: Long,
        priority: NotificationPriority,
        now: Long
    ) {
        val targetUsers = userDao.getAllUsersWithRoles().filter { rel ->
            rel.user.isActive &&
                AccountStatus.fromCode(rel.user.accountStatus) == AccountStatus.ACTIVE &&
                rel.roles.any { UserRoleType.fromCode(it.roleCode) in targetRoles }
        }
        targetUsers.forEach { rel ->
            notifyUser(rel.user.userId, title, message, relatedRecordId, priority, now)
        }
    }

    private suspend fun notifyUser(
        userId: Long,
        title: String,
        message: String,
        relatedRecordId: Long,
        priority: NotificationPriority,
        now: Long
    ) {
        notificationDao.insertNotificationIgnore(
            NotificationEntity(
                recipientUserId = userId,
                categoryCode = NotificationCategory.SYSTEM_ALERT.code,
                priorityCode = priority.code,
                title = title,
                message = message,
                sourceModule = "MOD_12_INVENTORY",
                relatedRecordType = "INVENTORY",
                relatedRecordId = relatedRecordId,
                createdAtEpochMillis = now
            )
        )
    }

    private fun InventoryItemWithDetails.toSummary(departmentNameOverride: String?): InventoryItemSummary {
        val effectiveReorder = reorderLevelConfig?.reorderPoint ?: item.reorderLevel
        val derivedStatus = InventoryPolicy.deriveItemStatus(
            isDiscontinued = item.itemStatus == InventoryItemStatus.DISCONTINUED.code,
            quantityOnHand = item.quantityOnHand,
            reorderLevel = effectiveReorder
        )
        val alertSeverity = InventoryPolicy.deriveAlertSeverity(
            status = derivedStatus,
            quantityOnHand = item.quantityOnHand,
            reorderPoint = effectiveReorder
        )
        val totalVal = (item.quantityOnHand * item.unitCostCents.toDouble()).roundToLong()
        return InventoryItemSummary(
            itemId = item.itemId,
            itemCode = item.itemCode,
            name = item.name,
            description = item.description,
            categoryId = item.categoryId,
            categoryName = category?.name ?: "Uncategorised",
            unitOfMeasurement = item.unitOfMeasurement,
            quantityOnHand = item.quantityOnHand,
            reorderLevel = effectiveReorder,
            unitCostCents = item.unitCostCents,
            storageLocationId = item.storageLocationId,
            storageLocationName = location?.name ?: "Store Location",
            departmentId = item.departmentId,
            departmentName = departmentNameOverride ?: department?.name ?: "Department",
            status = derivedStatus,
            alertSeverity = alertSeverity,
            totalValueCents = totalVal,
            isDemonstrationData = item.isDemonstrationData,
            updatedAtEpochMillis = item.updatedAtEpochMillis
        )
    }

    private fun StockReorderLevelEntity.toRecord(): StockReorderLevelRecord = StockReorderLevelRecord(
        reorderLevelId = reorderLevelId,
        itemId = itemId,
        minimumLevel = minimumLevel,
        reorderPoint = reorderPoint,
        targetMaxLevel = targetMaxLevel,
        recommendedReorderQty = recommendedReorderQty,
        leadTimeDays = leadTimeDays,
        autoFlagForProcurement = autoFlagForProcurement,
        updatedAtEpochMillis = updatedAtEpochMillis
    )

    private fun StockSupplierLinkEntity.toRecord(): StockSupplierLinkRecord = StockSupplierLinkRecord(
        supplierLinkId = supplierLinkId,
        itemId = itemId,
        supplierCode = supplierCode,
        supplierName = supplierName,
        supplierSku = supplierSku,
        contactPhone = contactPhone,
        contactEmail = contactEmail,
        quotedUnitCostCents = quotedUnitCostCents,
        leadTimeDays = leadTimeDays,
        isPreferred = isPreferred,
        isDemonstrationData = isDemonstrationData
    )

    private fun StockMovementEntity.toRecord(
        item: InventoryItemEntity,
        locNameLookup: (Long?) -> String?,
        userNameLookup: (Long?) -> String,
        maintRefLookup: (Long?) -> String?
    ): StockMovementRecord = StockMovementRecord(
        movementId = movementId,
        movementReference = movementReference,
        itemId = itemId,
        itemCode = item.itemCode,
        itemName = item.name,
        unitOfMeasurement = item.unitOfMeasurement,
        movementType = StockMovementType.fromCode(movementType),
        quantity = quantity,
        quantityBefore = quantityBefore,
        quantityAfter = quantityAfter,
        unitCostCents = unitCostCents,
        movementDateEpochDay = movementDateEpochDay,
        recordedAtEpochMillis = recordedAtEpochMillis,
        responsibleEmployeeUserId = responsibleEmployeeUserId,
        responsibleEmployeeName = userNameLookup(responsibleEmployeeUserId),
        sourceLocationId = sourceLocationId,
        sourceLocationName = locNameLookup(sourceLocationId),
        destinationLocationId = destinationLocationId,
        destinationLocationName = locNameLookup(destinationLocationId),
        linkedStockRequestId = linkedStockRequestId,
        linkedMaintenanceRequestId = linkedMaintenanceRequestId,
        linkedMaintenanceReference = maintRefLookup(linkedMaintenanceRequestId),
        linkedMaterialUsageId = linkedMaterialUsageId,
        reason = reason,
        notes = notes
    )

    private fun InventoryAuditEntity.toRecord(actorName: String): InventoryAuditRecord =
        InventoryAuditRecord(
            auditId = auditId,
            itemId = itemId,
            stockRequestId = stockRequestId,
            movementId = movementId,
            actionType = actionType,
            previousQuantity = previousQuantity,
            newQuantity = newQuantity,
            actorUserId = actorUserId,
            actorName = actorName,
            actorRoleCode = actorRoleCode,
            summary = summary,
            createdAtEpochMillis = createdAtEpochMillis
        )

    private fun StockRequestWithDetails.toRecord(
        itemMap: Map<Long, InventoryItemWithDetails>,
        userMap: Map<Long, com.municipal.msmp.data.local.relation.UserWithRoles>
    ): StockRequestRecord = StockRequestRecord(
        stockRequestId = request.stockRequestId,
        requestReference = request.requestReference,
        requestedByUserId = request.requestedByUserId,
        requestedByName = requestedByUser?.fullName ?: "Staff",
        departmentId = request.departmentId,
        departmentName = department?.name ?: "Department",
        linkedMaintenanceRequestId = request.linkedMaintenanceRequestId,
        linkedMaintenanceReference = linkedMaintenanceRequest?.requestReference,
        purpose = request.purpose,
        urgency = StockRequestUrgency.fromCode(request.urgencyLevel),
        status = StockRequestStatus.fromCode(request.requestStatus),
        requiredByEpochDay = request.requiredByEpochDay,
        requestedAtEpochMillis = request.requestedAtEpochMillis,
        updatedAtEpochMillis = request.updatedAtEpochMillis,
        items = items.map { line ->
            val invItem = itemMap[line.itemId]?.item
            StockRequestItemRecord(
                requestItemId = line.requestItemId,
                stockRequestId = line.stockRequestId,
                itemId = line.itemId,
                itemCode = invItem?.itemCode ?: "ITEM-${line.itemId}",
                itemName = invItem?.name ?: "Unknown Item",
                unitOfMeasurement = invItem?.unitOfMeasurement ?: "units",
                requestedQuantity = line.requestedQuantity,
                approvedQuantity = line.approvedQuantity,
                issuedQuantity = line.issuedQuantity,
                currentAvailableOnHand = invItem?.quantityOnHand ?: 0.0,
                notes = line.notes
            )
        },
        approvals = approvals
            .sortedBy { it.decidedAtEpochMillis }
            .map { app ->
                StockApprovalRecord(
                    approvalId = app.approvalId,
                    stockRequestId = app.stockRequestId,
                    stage = StockApprovalStage.fromCode(app.approvalStage),
                    decision = StockApprovalDecision.fromCode(app.decision),
                    reviewerUserId = app.reviewerUserId,
                    reviewerName = userMap[app.reviewerUserId]?.user?.fullName ?: "Reviewer",
                    comments = app.comments,
                    decidedAtEpochMillis = app.decidedAtEpochMillis
                )
            }
    )
}
