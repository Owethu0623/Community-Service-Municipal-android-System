package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptItemEntity
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.ProcurementApprovalEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestItemEntity
import com.municipal.msmp.data.local.entity.ProcurementStatusHistoryEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderItemEntity
import com.municipal.msmp.data.local.entity.QuotationEvaluationEntity
import com.municipal.msmp.data.local.entity.QuotationItemEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.SupplierDocumentEntity
import com.municipal.msmp.data.local.entity.SupplierEntity
import com.municipal.msmp.data.local.entity.SupplierQuotationEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.relation.GoodsReceiptWithItemsRelation
import com.municipal.msmp.data.local.relation.ProcurementRequestWithDetailsRelation
import com.municipal.msmp.data.local.relation.PurchaseOrderWithDetailsRelation
import com.municipal.msmp.data.local.relation.QuotationWithDetailsRelation
import com.municipal.msmp.data.local.relation.SupplierWithDocumentsRelation
import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.GoodsReceiptItemRecord
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.GoodsReceiptRecord
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.InventoryPolicy
import com.municipal.msmp.domain.model.ProcurementApprovalRecord
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementDashboardSummary
import com.municipal.msmp.domain.model.ProcurementDepartmentOption
import com.municipal.msmp.domain.model.ProcurementInventoryItemOption
import com.municipal.msmp.domain.model.ProcurementPolicy
import com.municipal.msmp.domain.model.ProcurementRequestDetailRecord
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementRequestItemSummary
import com.municipal.msmp.domain.model.ProcurementRequestSummary
import com.municipal.msmp.domain.model.ProcurementStatusHistoryRecord
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.PurchaseOrderItemSummary
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.domain.model.PurchaseOrderSummary
import com.municipal.msmp.domain.model.QuotationEvaluationRecord
import com.municipal.msmp.domain.model.QuotationEvaluationStatus
import com.municipal.msmp.domain.model.QuotationItemRecord
import com.municipal.msmp.domain.model.ReorderAlertSeverity
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.SupplierDetailRecord
import com.municipal.msmp.domain.model.SupplierDocumentSummary
import com.municipal.msmp.domain.model.SupplierDocumentType
import com.municipal.msmp.domain.model.SupplierQuotationSummary
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierSummary
import com.municipal.msmp.domain.model.SupplierUpsertInput
import com.municipal.msmp.domain.repository.ProcurementMutationResult
import com.municipal.msmp.domain.repository.ProcurementRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

class ProcurementRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : ProcurementRepository {

    private val procurementDao = database.procurementDao()
    private val inventoryDao = database.inventoryDao()
    private val departmentDao = database.departmentDao()
    private val userDao = database.userDao()
    private val financeDao = database.financeDao()

    override fun observeDashboardSummary(actor: AuthenticatedUser?): Flow<ProcurementDashboardSummary> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                procurementDao.observeAllSuppliersWithDocuments(),
                procurementDao.observeAllRequestsWithDetails(),
                procurementDao.observeAllPurchaseOrdersWithDetails(),
                inventoryDao.observeAllItemsWithDetails()
            ) { suppliers, requests, orders, inventoryItems ->
                val lowStockCount = inventoryItems.count { rel ->
                    val status = InventoryItemStatus.fromCode(rel.item.itemStatus)
                    if (status == InventoryItemStatus.DISCONTINUED) {
                        false
                    } else {
                        val reorder = rel.reorderLevelConfig?.reorderPoint ?: rel.item.reorderLevel
                        val sev = InventoryPolicy.deriveAlertSeverity(status, rel.item.quantityOnHand, reorder)
                        sev == ReorderAlertSeverity.LOW_STOCK || sev == ReorderAlertSeverity.OUT_OF_STOCK
                    }
                }
                val poReadyCount = orders.count {
                    FinanceHandoffStatus.fromCode(it.purchaseOrder.financeHandoffStatus) == FinanceHandoffStatus.READY_FOR_PREP
                }
                val committedTotal = orders
                    .filter { PurchaseOrderStatus.fromCode(it.purchaseOrder.poStatus) != PurchaseOrderStatus.CANCELLED }
                    .sumOf { it.purchaseOrder.totalAmountCents }

                ProcurementDashboardSummary(
                    totalSuppliers = suppliers.size,
                    activeSuppliers = suppliers.count { SupplierStatus.fromCode(it.supplier.status) == SupplierStatus.ACTIVE },
                    pendingVerificationSuppliers = suppliers.count {
                        SupplierStatus.fromCode(it.supplier.status) == SupplierStatus.PENDING_VERIFICATION
                    },
                    restrictedSuppliersCount = suppliers.count {
                        val s = SupplierStatus.fromCode(it.supplier.status)
                        s == SupplierStatus.SUSPENDED || s == SupplierStatus.BLACKLISTED
                    },
                    totalRequests = requests.size,
                    pendingApprovalCount = requests.count {
                        val st = ProcurementWorkflowStatus.fromCode(it.request.workflowStatus)
                        st == ProcurementWorkflowStatus.SUBMITTED || st == ProcurementWorkflowStatus.UNDER_REVIEW
                    },
                    rfqAndEvaluationCount = requests.count {
                        val st = ProcurementWorkflowStatus.fromCode(it.request.workflowStatus)
                        st == ProcurementWorkflowStatus.APPROVED ||
                            st == ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION ||
                            st == ProcurementWorkflowStatus.EVALUATION
                    },
                    awardedAndOrderedCount = requests.count {
                        val st = ProcurementWorkflowStatus.fromCode(it.request.workflowStatus)
                        st == ProcurementWorkflowStatus.AWARDED || st == ProcurementWorkflowStatus.ORDERED
                    },
                    partiallyDeliveredCount = requests.count {
                        ProcurementWorkflowStatus.fromCode(it.request.workflowStatus) == ProcurementWorkflowStatus.PARTIALLY_DELIVERED
                    },
                    completedCount = requests.count {
                        ProcurementWorkflowStatus.fromCode(it.request.workflowStatus) == ProcurementWorkflowStatus.COMPLETED
                    },
                    purchaseOrdersReadyForFinanceCount = poReadyCount,
                    committedOrderValueCents = committedTotal,
                    lowStockReorderAlertsCount = lowStockCount
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeSuppliers(actor: AuthenticatedUser?): Flow<List<SupplierSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        val canViewSensitive = ProcurementPolicy.canViewSensitiveSupplierInfo(actor?.roleCodes ?: emptySet())
        emitAll(
            procurementDao.observeAllSuppliersWithDocuments().map { list ->
                list.map { it.toSummary(canViewSensitive) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeSupplierDetail(
        supplierId: Long,
        actor: AuthenticatedUser?
    ): Flow<SupplierDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        val canViewSensitive = ProcurementPolicy.canViewSensitiveSupplierInfo(actor?.roleCodes ?: emptySet())
        emitAll(
            procurementDao.observeSupplierWithDocuments(supplierId).map { rel ->
                rel?.toDetailRecord(canViewSensitive)
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeProcurementRequests(): Flow<List<ProcurementRequestSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            procurementDao.observeAllRequestsWithDetails().map { list ->
                list.map { it.toSummary() }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeProcurementRequestDetail(requestId: Long): Flow<ProcurementRequestDetailRecord?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                procurementDao.observeRequestWithDetails(requestId),
                userDao.observeAllUsersWithRoles()
            ) { rel, users ->
                val userMap = users.associate { it.user.userId to it.user }
                rel?.toDetailRecord(userMap)
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePurchaseOrders(): Flow<List<PurchaseOrderSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                procurementDao.observeAllPurchaseOrdersWithDetails(),
                procurementDao.observeAllRequestsWithDetails(),
                userDao.observeAllUsersWithRoles()
            ) { orders, requests, users ->
                val reqMap = requests.associateBy { it.request.procurementRequestId }
                val userMap = users.associate { it.user.userId to it.user }
                orders.map { rel ->
                    rel.toSummary(reqMap[rel.purchaseOrder.procurementRequestId]?.request, userMap)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observePurchaseOrderDetail(purchaseOrderId: Long): Flow<PurchaseOrderSummary?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                procurementDao.observePurchaseOrderWithDetails(purchaseOrderId),
                procurementDao.observeAllRequestsWithDetails(),
                userDao.observeAllUsersWithRoles()
            ) { rel, requests, users ->
                val reqMap = requests.associateBy { it.request.procurementRequestId }
                val userMap = users.associate { it.user.userId to it.user }
                rel?.toSummary(reqMap[rel.purchaseOrder.procurementRequestId]?.request, userMap)
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDepartmentOptions(): Flow<List<ProcurementDepartmentOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            departmentDao.observeActiveDepartments().map { list ->
                list.map { ProcurementDepartmentOption(it.departmentId, it.name) }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeInventoryItemOptions(): Flow<List<ProcurementInventoryItemOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            inventoryDao.observeAllItemsWithDetails().map { list ->
                list.filter {
                    InventoryItemStatus.fromCode(it.item.itemStatus) != InventoryItemStatus.DISCONTINUED
                }.map { rel ->
                    ProcurementInventoryItemOption(
                        itemId = rel.item.itemId,
                        itemCode = rel.item.itemCode,
                        name = rel.item.name,
                        unitOfMeasurement = rel.item.unitOfMeasurement,
                        unitCostCents = rel.item.unitCostCents,
                        quantityOnHand = rel.item.quantityOnHand,
                        reorderLevel = rel.reorderLevelConfig?.reorderPoint ?: rel.item.reorderLevel
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun saveSupplier(
        input: SupplierUpsertInput,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canManageSuppliers(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Only Procurement Officers, Administrators, or Department Managers can register or update suppliers."
            )
        }
        val code = input.supplierCode.trim().uppercase(Locale.US)
        val name = input.name.trim()
        val category = input.category.trim()
        val contact = input.contactPerson.trim()
        val phone = input.phone.trim()
        val email = input.email.trim()
        val address = input.physicalAddress.trim()
        val regNum = input.registrationNumber.trim()
        val taxVat = input.taxVatNumber.trim()
        val csd = input.csdNumber.trim()

        if (code.length < 3 || name.length < 2 || category.isBlank()) {
            return@withContext ProcurementMutationResult.Failure(
                "Supplier code, legal name, and category are required."
            )
        }
        if (contact.isBlank() || phone.isBlank() || !email.contains("@") || address.isBlank()) {
            return@withContext ProcurementMutationResult.Failure(
                "Valid contact person, phone, email address, and physical address are required."
            )
        }
        if (regNum.isBlank() || taxVat.isBlank() || csd.isBlank()) {
            return@withContext ProcurementMutationResult.Failure(
                "Registration number, tax/VAT number, and CSD reference are required."
            )
        }

        val existingByCode = procurementDao.getSupplierByCode(code)
        if (existingByCode != null && existingByCode.supplierId != (input.supplierId ?: -1L)) {
            return@withContext ProcurementMutationResult.Failure(
                "Supplier reference \"$code\" is already assigned to ${existingByCode.name}."
            )
        }

        val now = System.currentTimeMillis()
        if (input.supplierId == null) {
            val id = procurementDao.insertSupplierStrict(
                SupplierEntity(
                    supplierCode = code,
                    name = name,
                    category = category,
                    status = input.status.code,
                    contactPerson = contact,
                    phone = phone,
                    email = email,
                    physicalAddress = address,
                    postalAddress = input.postalAddress?.trim()?.takeIf { it.isNotBlank() },
                    registrationNumber = regNum,
                    taxVatNumber = taxVat,
                    csdNumber = csd,
                    bbbeeLevel = input.bbbeeLevel?.trim()?.takeIf { it.isNotBlank() },
                    bankReferenceMasked = input.bankReferenceMasked?.trim()?.takeIf { it.isNotBlank() },
                    complianceNotes = input.complianceNotes?.trim()?.takeIf { it.isNotBlank() },
                    createdByUserId = actor.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(id, "Supplier $code registered successfully.")
        } else {
            val current = procurementDao.getSupplierById(input.supplierId)
                ?: return@withContext ProcurementMutationResult.Failure("Supplier record was not found.")
            procurementDao.updateSupplier(
                current.copy(
                    supplierCode = code,
                    name = name,
                    category = category,
                    status = input.status.code,
                    contactPerson = contact,
                    phone = phone,
                    email = email,
                    physicalAddress = address,
                    postalAddress = input.postalAddress?.trim()?.takeIf { it.isNotBlank() },
                    registrationNumber = regNum,
                    taxVatNumber = taxVat,
                    csdNumber = csd,
                    bbbeeLevel = input.bbbeeLevel?.trim()?.takeIf { it.isNotBlank() },
                    bankReferenceMasked = input.bankReferenceMasked?.trim()?.takeIf { it.isNotBlank() },
                    complianceNotes = input.complianceNotes?.trim()?.takeIf { it.isNotBlank() },
                    updatedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(current.supplierId, "Supplier $code updated.")
        }
    }

    override suspend fun updateSupplierStatus(
        supplierId: Long,
        newStatus: SupplierStatus,
        notes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canManageSuppliers(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "You do not have permission to change supplier status."
            )
        }
        val current = procurementDao.getSupplierById(supplierId)
            ?: return@withContext ProcurementMutationResult.Failure("Supplier not found.")
        val cleanNotes = notes.trim()
        if (cleanNotes.length < 3) {
            return@withContext ProcurementMutationResult.Failure(
                "Please provide an audit reason for changing supplier status to ${newStatus.displayLabel}."
            )
        }
        procurementDao.updateSupplier(
            current.copy(
                status = newStatus.code,
                complianceNotes = cleanNotes,
                updatedAtEpochMillis = System.currentTimeMillis()
            )
        )
        ProcurementMutationResult.Success(Unit, "Supplier ${current.supplierCode} marked ${newStatus.displayLabel}.")
    }

    override suspend fun addSupplierDocument(
        supplierId: Long,
        documentType: SupplierDocumentType,
        title: String,
        fileName: String,
        relativeStoragePath: String,
        mimeType: String,
        fileSizeBytes: Long,
        expiryEpochDay: Long?,
        isVerified: Boolean,
        isConfidential: Boolean,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canManageSuppliers(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "You do not have permission to upload supplier compliance documents."
            )
        }
        if (procurementDao.getSupplierById(supplierId) == null) {
            return@withContext ProcurementMutationResult.Failure("Supplier not found.")
        }
        if (title.isBlank() || fileName.isBlank() || relativeStoragePath.isBlank()) {
            return@withContext ProcurementMutationResult.Failure("Document title and valid local file are required.")
        }
        val docId = procurementDao.insertSupplierDocumentStrict(
            SupplierDocumentEntity(
                supplierId = supplierId,
                documentType = documentType.code,
                title = title.trim(),
                fileName = fileName.trim(),
                relativeStoragePath = relativeStoragePath.trim(),
                mimeType = mimeType.trim(),
                fileSizeBytes = fileSizeBytes,
                expiryEpochDay = expiryEpochDay,
                isVerified = isVerified,
                isConfidential = isConfidential,
                uploadedByUserId = actor.userId,
                uploadedAtEpochMillis = System.currentTimeMillis()
            )
        )
        ProcurementMutationResult.Success(docId, "Compliance document attached to supplier record.")
    }

    override suspend fun saveProcurementRequest(
        editRequestId: Long?,
        departmentId: Long,
        title: String,
        description: String,
        motivation: String,
        requiredDateEpochDay: Long,
        items: List<ProcurementRequestItemInput>,
        linkedReorderItemIdsCsv: String?,
        evidenceTitle: String?,
        evidenceFileName: String?,
        evidenceRelativePath: String?,
        evidenceMimeType: String?,
        evidenceSizeBytes: Long?,
        submitImmediately: Boolean,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canSubmitProcurementRequest(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Your role is not authorised to create or submit municipal procurement requests."
            )
        }
        if (title.trim().length < 4 || description.trim().length < 6 || motivation.trim().length < 6) {
            return@withContext ProcurementMutationResult.Failure(
                "Please enter a descriptive title, scope description, and operational motivation."
            )
        }
        if (items.isEmpty()) {
            return@withContext ProcurementMutationResult.Failure(
                "At least one item or service line is required."
            )
        }
        val invalidLine = items.firstOrNull {
            it.description.isBlank() || it.unitOfMeasurement.isBlank() || it.quantity <= 0.0 || it.estimatedUnitCostCents <= 0L
        }
        if (invalidLine != null) {
            return@withContext ProcurementMutationResult.Failure(
                "Every line item requires a description, unit, positive quantity, and estimated unit cost."
            )
        }
        if (departmentDao.getDepartmentById(departmentId) == null) {
            return@withContext ProcurementMutationResult.Failure("Selected department does not exist.")
        }

        val now = System.currentTimeMillis()
        val lineTotals = items.map { item ->
            (item.quantity * item.estimatedUnitCostCents.toDouble()).roundToLong()
        }
        val estimatedTotalCents = lineTotals.sum()
        val initialStatus = if (submitImmediately) ProcurementWorkflowStatus.SUBMITTED else ProcurementWorkflowStatus.DRAFT

        database.withTransaction {
            if (editRequestId == null) {
                val reference = generateUniqueRequestReference()
                val reqId = procurementDao.insertRequestStrict(
                    ProcurementRequestEntity(
                        requestReference = reference,
                        departmentId = departmentId,
                        requestedByUserId = actor.userId,
                        title = title.trim(),
                        description = description.trim(),
                        motivation = motivation.trim(),
                        requiredDateEpochDay = requiredDateEpochDay,
                        estimatedTotalCents = estimatedTotalCents,
                        workflowStatus = initialStatus.code,
                        linkedReorderItemIdsCsv = linkedReorderItemIdsCsv?.trim()?.takeIf { it.isNotBlank() },
                        evidenceTitle = evidenceTitle?.trim()?.takeIf { it.isNotBlank() },
                        evidenceFileName = evidenceFileName?.trim()?.takeIf { it.isNotBlank() },
                        evidenceRelativePath = evidenceRelativePath?.trim()?.takeIf { it.isNotBlank() },
                        evidenceMimeType = evidenceMimeType?.trim()?.takeIf { it.isNotBlank() },
                        evidenceSizeBytes = evidenceSizeBytes,
                        submittedAtEpochMillis = if (submitImmediately) now else null,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
                procurementDao.insertRequestItemsStrict(
                    items.mapIndexed { idx, input ->
                        ProcurementRequestItemEntity(
                            procurementRequestId = reqId,
                            inventoryItemId = input.inventoryItemId,
                            itemCode = input.itemCode?.trim()?.takeIf { it.isNotBlank() },
                            description = input.description.trim(),
                            unitOfMeasurement = input.unitOfMeasurement.trim(),
                            quantity = input.quantity,
                            estimatedUnitCostCents = input.estimatedUnitCostCents,
                            estimatedLineTotalCents = lineTotals[idx],
                            specifications = input.specifications?.trim()?.takeIf { it.isNotBlank() }
                        )
                    }
                )
                procurementDao.insertStatusHistoryStrict(
                    ProcurementStatusHistoryEntity(
                        procurementRequestId = reqId,
                        previousStatus = null,
                        newStatus = initialStatus.code,
                        changedByUserId = actor.userId,
                        changeReason = if (submitImmediately) {
                            "Procurement request created and submitted for independent approval."
                        } else {
                            "Procurement request saved as draft."
                        },
                        changedAtEpochMillis = now
                    )
                )
                ProcurementMutationResult.Success(reqId, "Procurement request $reference saved (${initialStatus.displayLabel}).")
            } else {
                val current = procurementDao.getRequestById(editRequestId)
                    ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
                if (ProcurementWorkflowStatus.fromCode(current.workflowStatus) != ProcurementWorkflowStatus.DRAFT) {
                    return@withTransaction ProcurementMutationResult.Failure(
                        "Only DRAFT procurement requests can be edited directly."
                    )
                }
                if (current.requestedByUserId != actor.userId && !ProcurementPolicy.canManageSuppliers(actor.roleCodes)) {
                    return@withTransaction ProcurementMutationResult.Failure(
                        "You can only edit your own draft procurement requests."
                    )
                }
                procurementDao.updateRequest(
                    current.copy(
                        departmentId = departmentId,
                        title = title.trim(),
                        description = description.trim(),
                        motivation = motivation.trim(),
                        requiredDateEpochDay = requiredDateEpochDay,
                        estimatedTotalCents = estimatedTotalCents,
                        workflowStatus = initialStatus.code,
                        linkedReorderItemIdsCsv = linkedReorderItemIdsCsv?.trim()?.takeIf { it.isNotBlank() },
                        evidenceTitle = evidenceTitle?.trim()?.takeIf { it.isNotBlank() } ?: current.evidenceTitle,
                        evidenceFileName = evidenceFileName?.trim()?.takeIf { it.isNotBlank() } ?: current.evidenceFileName,
                        evidenceRelativePath = evidenceRelativePath?.trim()?.takeIf { it.isNotBlank() } ?: current.evidenceRelativePath,
                        evidenceMimeType = evidenceMimeType?.trim()?.takeIf { it.isNotBlank() } ?: current.evidenceMimeType,
                        evidenceSizeBytes = evidenceSizeBytes ?: current.evidenceSizeBytes,
                        submittedAtEpochMillis = if (submitImmediately) now else current.submittedAtEpochMillis,
                        updatedAtEpochMillis = now
                    )
                )
                procurementDao.deleteRequestItemsForRequest(current.procurementRequestId)
                procurementDao.insertRequestItemsStrict(
                    items.mapIndexed { idx, input ->
                        ProcurementRequestItemEntity(
                            procurementRequestId = current.procurementRequestId,
                            inventoryItemId = input.inventoryItemId,
                            itemCode = input.itemCode?.trim()?.takeIf { it.isNotBlank() },
                            description = input.description.trim(),
                            unitOfMeasurement = input.unitOfMeasurement.trim(),
                            quantity = input.quantity,
                            estimatedUnitCostCents = input.estimatedUnitCostCents,
                            estimatedLineTotalCents = lineTotals[idx],
                            specifications = input.specifications?.trim()?.takeIf { it.isNotBlank() }
                        )
                    }
                )
                if (submitImmediately) {
                    procurementDao.insertStatusHistoryStrict(
                        ProcurementStatusHistoryEntity(
                            procurementRequestId = current.procurementRequestId,
                            previousStatus = ProcurementWorkflowStatus.DRAFT.code,
                            newStatus = ProcurementWorkflowStatus.SUBMITTED.code,
                            changedByUserId = actor.userId,
                            changeReason = "Draft updated and submitted for approval.",
                            changedAtEpochMillis = now
                        )
                    )
                }
                ProcurementMutationResult.Success(
                    current.procurementRequestId,
                    "Procurement request ${current.requestReference} updated (${initialStatus.displayLabel})."
                )
            }
        }
    }

    override suspend fun submitDraftRequest(
        requestId: Long,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canSubmitProcurementRequest(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure("Not authorised to submit procurement requests.")
        }
        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val currentStatus = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (currentStatus != ProcurementWorkflowStatus.DRAFT) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Only DRAFT requests can be submitted (current status: ${currentStatus.displayLabel})."
                )
            }
            val now = System.currentTimeMillis()
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = ProcurementWorkflowStatus.SUBMITTED.code,
                    submittedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = ProcurementWorkflowStatus.SUBMITTED.code,
                    changedByUserId = actor.userId,
                    changeReason = "Submitted for independent managerial/procurement review.",
                    changedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(Unit, "${req.requestReference} submitted for approval.")
        }
    }

    override suspend fun recordRequestApprovalDecision(
        requestId: Long,
        stage: ProcurementApprovalStage,
        decision: ApprovalDecision,
        comments: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        val cleanComments = comments.trim()
        if (cleanComments.length < 3) {
            return@withContext ProcurementMutationResult.Failure(
                "Please record clear approval/review comments."
            )
        }
        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            if (ProcurementPolicy.isProhibitedSelfApproval(actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Prohibited self-approval: the requester cannot review or approve their own procurement request."
                )
            }
            if (!ProcurementPolicy.canApproveProcurementRequest(actor.roleCodes, actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Only an authorised independent reviewer (Procurement Officer, Department Manager, Finance Officer, or Administrator) may approve requests."
                )
            }
            val currentStatus = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (currentStatus != ProcurementWorkflowStatus.SUBMITTED && currentStatus != ProcurementWorkflowStatus.UNDER_REVIEW) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Approvals can only be recorded while request is SUBMITTED or UNDER_REVIEW."
                )
            }

            val nextStatus = when (decision) {
                ApprovalDecision.APPROVED -> ProcurementWorkflowStatus.APPROVED
                ApprovalDecision.REJECTED -> ProcurementWorkflowStatus.REJECTED
                ApprovalDecision.RETURNED -> ProcurementWorkflowStatus.DRAFT
            }
            if (!ProcurementPolicy.isValidTransition(currentStatus, nextStatus)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Invalid workflow transition from ${currentStatus.displayLabel} to ${nextStatus.displayLabel}."
                )
            }

            val now = System.currentTimeMillis()
            procurementDao.insertApprovalStrict(
                ProcurementApprovalEntity(
                    procurementRequestId = requestId,
                    approvalStage = stage.code,
                    decision = decision.code,
                    approverUserId = actor.userId,
                    approverRoleCode = actor.primaryRoleCode,
                    comments = cleanComments,
                    decidedAtEpochMillis = now
                )
            )
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = nextStatus.code,
                    rejectionOrCancelReason = if (decision == ApprovalDecision.REJECTED) cleanComments else req.rejectionOrCancelReason,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    previousStatus = currentStatus.code,
                    newStatus = nextStatus.code,
                    changedByUserId = actor.userId,
                    changeReason = "${stage.displayLabel} ${decision.displayLabel}: $cleanComments",
                    changedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.PROCUREMENT_DECISION,
                moduleCode = "MOD_14_PROCUREMENT",
                recordReference = req.requestReference,
                summary = "Procurement ${req.requestReference} ${stage.displayLabel}: ${decision.displayLabel}.",
                details = cleanComments,
                targetUserId = req.requestedByUserId,
                timestampEpochMillis = now
            )
            ProcurementMutationResult.Success(Unit, "${req.requestReference} updated to ${nextStatus.displayLabel}.")
        }
    }

    override suspend fun moveApprovedRequestToRfq(
        requestId: Long,
        notes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Only Procurement Officers, Department Managers, or Administrators may open an RFQ."
            )
        }
        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (current != ProcurementWorkflowStatus.APPROVED) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Request must be APPROVED before opening Request for Quotation."
                )
            }
            val now = System.currentTimeMillis()
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION.code,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    previousStatus = current.code,
                    newStatus = ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION.code,
                    changedByUserId = actor.userId,
                    changeReason = notes.trim().ifBlank { "Issued Request for Quotation (RFQ) to vetted suppliers." },
                    changedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(Unit, "${req.requestReference} moved to Request for Quotation.")
        }
    }

    override suspend fun recordSupplierQuotation(
        requestId: Long,
        supplierId: Long,
        quotationReference: String,
        deliveryLeadDays: Int,
        validUntilEpochDay: Long,
        warrantyTerms: String?,
        complianceNotes: String?,
        documentFileName: String?,
        relativeStoragePath: String?,
        mimeType: String?,
        fileSizeBytes: Long?,
        quotedTotalCents: Long,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "You do not have permission to capture supplier quotations."
            )
        }
        val cleanRef = quotationReference.trim()
        if (cleanRef.length < 3 || quotedTotalCents <= 0L || deliveryLeadDays < 0) {
            return@withContext ProcurementMutationResult.Failure(
                "Quotation reference, positive total amount, and valid delivery lead days are required."
            )
        }

        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (current != ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION &&
                current != ProcurementWorkflowStatus.EVALUATION
            ) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Quotations can only be recorded while request is in RFQ or Evaluation stage."
                )
            }
            val supplier = procurementDao.getSupplierById(supplierId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Selected supplier not found.")
            val supStatus = SupplierStatus.fromCode(supplier.status)
            if (supStatus == SupplierStatus.BLACKLISTED || supStatus == SupplierStatus.SUSPENDED || supStatus == SupplierStatus.INACTIVE) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Supplier ${supplier.name} is ${supStatus.displayLabel} and cannot participate in quotations."
                )
            }

            val now = System.currentTimeMillis()
            val reqItems = procurementDao.getRequestItemsForRequest(requestId)
            val quotationId = procurementDao.insertQuotationStrict(
                SupplierQuotationEntity(
                    procurementRequestId = requestId,
                    supplierId = supplierId,
                    quotationReference = cleanRef,
                    quotedTotalCents = quotedTotalCents,
                    deliveryLeadDays = deliveryLeadDays,
                    validUntilEpochDay = validUntilEpochDay,
                    warrantyTerms = warrantyTerms?.trim()?.takeIf { it.isNotBlank() },
                    complianceNotes = complianceNotes?.trim()?.takeIf { it.isNotBlank() },
                    documentFileName = documentFileName?.trim()?.takeIf { it.isNotBlank() },
                    relativeStoragePath = relativeStoragePath?.trim()?.takeIf { it.isNotBlank() },
                    mimeType = mimeType?.trim()?.takeIf { it.isNotBlank() },
                    fileSizeBytes = fileSizeBytes,
                    evaluationStatus = QuotationEvaluationStatus.RECEIVED.code,
                    recordedByUserId = actor.userId,
                    receivedAtEpochMillis = now
                )
            )
            // Distribute quoted total proportionally into quotation line items when request items exist
            if (reqItems.isNotEmpty()) {
                val estTotal = reqItems.sumOf { it.estimatedLineTotalCents }.coerceAtLeast(1L)
                var allocated = 0L
                val qItems = reqItems.mapIndexed { idx, rItem ->
                    val lineTotal = if (idx == reqItems.lastIndex) {
                        (quotedTotalCents - allocated).coerceAtLeast(1L)
                    } else {
                        ((rItem.estimatedLineTotalCents.toDouble() / estTotal.toDouble()) * quotedTotalCents).roundToLong().coerceAtLeast(1L)
                    }
                    allocated += lineTotal
                    val unitPrice = if (rItem.quantity > 0.0) (lineTotal.toDouble() / rItem.quantity).roundToLong() else lineTotal
                    QuotationItemEntity(
                        quotationId = quotationId,
                        requestItemId = rItem.requestItemId,
                        description = rItem.description,
                        quantity = rItem.quantity,
                        unitPriceCents = unitPrice,
                        lineTotalCents = lineTotal
                    )
                }
                procurementDao.insertQuotationItemsStrict(qItems)
            }

            if (current == ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION) {
                procurementDao.updateRequest(
                    req.copy(
                        workflowStatus = ProcurementWorkflowStatus.EVALUATION.code,
                        updatedAtEpochMillis = now
                    )
                )
                procurementDao.insertStatusHistoryStrict(
                    ProcurementStatusHistoryEntity(
                        procurementRequestId = requestId,
                        previousStatus = current.code,
                        newStatus = ProcurementWorkflowStatus.EVALUATION.code,
                        changedByUserId = actor.userId,
                        changeReason = "Quotation $cleanRef recorded from ${supplier.name}; request opened for weighted evaluation.",
                        changedAtEpochMillis = now
                    )
                )
            }
            ProcurementMutationResult.Success(quotationId, "Quotation $cleanRef recorded from ${supplier.name}.")
        }
    }

    override suspend fun evaluateQuotation(
        requestId: Long,
        quotationId: Long,
        priceScore: Int,
        complianceScore: Int,
        technicalQualityScore: Int,
        deliveryScore: Int,
        meetsMandatoryCompliance: Boolean,
        evaluationNotes: String,
        recommendForAward: Boolean,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canEvaluateQuotations(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "You do not have permission to evaluate supplier quotations."
            )
        }
        val cleanNotes = evaluationNotes.trim()
        if (cleanNotes.length < 4) {
            return@withContext ProcurementMutationResult.Failure(
                "Please document evaluation notes explaining criteria scores."
            )
        }
        if (listOf(priceScore, complianceScore, technicalQualityScore, deliveryScore).any { it !in 0..100 }) {
            return@withContext ProcurementMutationResult.Failure(
                "All criteria scores must be between 0 and 100."
            )
        }

        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (current != ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION &&
                current != ProcurementWorkflowStatus.EVALUATION
            ) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Quotations can only be evaluated while request is in RFQ or Evaluation."
                )
            }
            val quotation = procurementDao.getQuotationById(quotationId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Quotation not found.")
            if (quotation.procurementRequestId != requestId) {
                return@withTransaction ProcurementMutationResult.Failure("Quotation does not belong to this request.")
            }
            val supplier = procurementDao.getSupplierById(quotation.supplierId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Supplier not found.")
            val supplierStatus = SupplierStatus.fromCode(supplier.status)

            if (recommendForAward && (!meetsMandatoryCompliance || !supplierStatus.isEligibleForQuotationAndAward)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot recommend award: quotation must meet mandatory compliance and supplier must be ACTIVE (current: ${supplierStatus.displayLabel})."
                )
            }

            val weightedTotal = ProcurementPolicy.calculateWeightedScore(
                priceScore = priceScore,
                complianceScore = complianceScore,
                technicalQualityScore = technicalQualityScore,
                deliveryScore = deliveryScore
            )
            if (recommendForAward) {
                procurementDao.clearRecommendedAwardsForRequest(requestId)
            }

            val now = System.currentTimeMillis()
            val evalId = procurementDao.insertQuotationEvaluationStrict(
                QuotationEvaluationEntity(
                    procurementRequestId = requestId,
                    quotationId = quotationId,
                    evaluatorUserId = actor.userId,
                    priceScore = priceScore,
                    complianceScore = complianceScore,
                    technicalQualityScore = technicalQualityScore,
                    deliveryScore = deliveryScore,
                    totalWeightedScore = weightedTotal,
                    meetsMandatoryCompliance = meetsMandatoryCompliance,
                    evaluationNotes = cleanNotes,
                    isRecommendedAward = recommendForAward,
                    evaluatedAtEpochMillis = now
                )
            )
            val newQuoteStatus = when {
                !meetsMandatoryCompliance || !supplierStatus.isEligibleForQuotationAndAward -> QuotationEvaluationStatus.DISQUALIFIED
                recommendForAward || weightedTotal >= 60.0 -> QuotationEvaluationStatus.SHORTLISTED
                else -> QuotationEvaluationStatus.RECEIVED
            }
            procurementDao.updateQuotation(quotation.copy(evaluationStatus = newQuoteStatus.code))

            if (current == ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION) {
                procurementDao.updateRequest(
                    req.copy(
                        workflowStatus = ProcurementWorkflowStatus.EVALUATION.code,
                        updatedAtEpochMillis = now
                    )
                )
                procurementDao.insertStatusHistoryStrict(
                    ProcurementStatusHistoryEntity(
                        procurementRequestId = requestId,
                        previousStatus = current.code,
                        newStatus = ProcurementWorkflowStatus.EVALUATION.code,
                        changedByUserId = actor.userId,
                        changeReason = "Evaluation scored (${weightedTotal}/100) for ${quotation.quotationReference}.",
                        changedAtEpochMillis = now
                    )
                )
            }
            ProcurementMutationResult.Success(
                evalId,
                "Evaluated ${quotation.quotationReference}: Weighted Score $weightedTotal / 100."
            )
        }
    }

    override suspend fun awardRequestToEvaluatedQuotation(
        requestId: Long,
        quotationId: Long,
        awardJustification: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        val cleanJustification = awardJustification.trim()
        if (cleanJustification.length < 5) {
            return@withContext ProcurementMutationResult.Failure(
                "Please provide award justification referencing weighted evaluation criteria."
            )
        }
        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            if (ProcurementPolicy.isProhibitedSelfApproval(actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Prohibited self-approval: the requester cannot award their own procurement request."
                )
            }
            if (!ProcurementPolicy.canAwardRequest(actor.roleCodes, actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Only authorised independent Procurement Officers, Department Managers, or Administrators may award contracts."
                )
            }
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (current != ProcurementWorkflowStatus.EVALUATION) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Request must be in EVALUATION status before awarding (current: ${current.displayLabel})."
                )
            }
            val quotes = procurementDao.getQuotationsWithDetailsForRequest(requestId)
            val targetRel = quotes.firstOrNull { it.quotation.quotationId == quotationId }
                ?: return@withTransaction ProcurementMutationResult.Failure("Selected quotation not found.")
            val supplier = targetRel.supplier
                ?: return@withTransaction ProcurementMutationResult.Failure("Quotation supplier record missing.")
            val supplierStatus = SupplierStatus.fromCode(supplier.status)
            if (!supplierStatus.isEligibleForQuotationAndAward) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot award to ${supplier.name}: supplier status is ${supplierStatus.displayLabel} (must be ACTIVE)."
                )
            }
            val latestEval = targetRel.evaluations.maxByOrNull { it.evaluatedAtEpochMillis }
                ?: return@withTransaction ProcurementMutationResult.Failure(
                    "Criteria evaluation required: evaluate ${targetRel.quotation.quotationReference} with weighted criteria before awarding (do not auto-select cheapest)."
                )
            if (!latestEval.meetsMandatoryCompliance) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot award to ${targetRel.quotation.quotationReference}: quotation failed mandatory compliance criteria."
                )
            }

            val now = System.currentTimeMillis()
            quotes.forEach { qRel ->
                val targetStatus = if (qRel.quotation.quotationId == quotationId) {
                    QuotationEvaluationStatus.SELECTED.code
                } else if (QuotationEvaluationStatus.fromCode(qRel.quotation.evaluationStatus) == QuotationEvaluationStatus.SELECTED) {
                    QuotationEvaluationStatus.SHORTLISTED.code
                } else {
                    qRel.quotation.evaluationStatus
                }
                if (targetStatus != qRel.quotation.evaluationStatus) {
                    procurementDao.updateQuotation(qRel.quotation.copy(evaluationStatus = targetStatus))
                }
            }
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = ProcurementWorkflowStatus.AWARDED.code,
                    awardedSupplierId = supplier.supplierId,
                    awardJustification = cleanJustification,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertApprovalStrict(
                ProcurementApprovalEntity(
                    procurementRequestId = requestId,
                    approvalStage = ProcurementApprovalStage.AWARD_AUTHORISATION.code,
                    decision = ApprovalDecision.APPROVED.code,
                    approverUserId = actor.userId,
                    approverRoleCode = actor.primaryRoleCode,
                    comments = "Awarded to ${supplier.name} (${targetRel.quotation.quotationReference}, Weighted Score ${latestEval.totalWeightedScore}/100): $cleanJustification",
                    decidedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    previousStatus = current.code,
                    newStatus = ProcurementWorkflowStatus.AWARDED.code,
                    changedByUserId = actor.userId,
                    changeReason = "Awarded to ${supplier.name} (${targetRel.quotation.quotationReference}) based on weighted evaluation score ${latestEval.totalWeightedScore}/100.",
                    changedAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.PROCUREMENT_DECISION,
                moduleCode = "MOD_14_PROCUREMENT",
                recordReference = req.requestReference,
                summary = "Awarded ${req.requestReference} to ${supplier.name} (Score ${latestEval.totalWeightedScore}/100).",
                details = cleanJustification,
                targetUserId = req.requestedByUserId,
                timestampEpochMillis = now
            )
            ProcurementMutationResult.Success(
                Unit,
                "${req.requestReference} awarded to ${supplier.name} (${latestEval.totalWeightedScore}/100)."
            )
        }
    }

    override suspend fun createPurchaseOrderFromAward(
        requestId: Long,
        deliveryAddress: String,
        expectedDeliveryEpochDay: Long,
        paymentTerms: String,
        notes: String?,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canCreatePurchaseOrder(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Only Procurement Officers, Department Managers, or Administrators can generate Purchase Orders."
            )
        }
        val cleanAddress = deliveryAddress.trim()
        if (cleanAddress.length < 4) {
            return@withContext ProcurementMutationResult.Failure("Valid municipal delivery address is required.")
        }

        database.withTransaction {
            val reqRel = procurementDao.getRequestWithDetailsById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val req = reqRel.request
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (current != ProcurementWorkflowStatus.AWARDED) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Purchase Orders can only be generated once a request is AWARDED."
                )
            }
            val supplierId = req.awardedSupplierId
                ?: return@withTransaction ProcurementMutationResult.Failure("No awarded supplier is set on this request.")
            val supplier = procurementDao.getSupplierById(supplierId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Awarded supplier record not found.")
            if (!SupplierStatus.fromCode(supplier.status).isEligibleForQuotationAndAward) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot generate PO: supplier ${supplier.name} is ${supplier.status}."
                )
            }
            val selectedQuoteRel = reqRel.quotations.firstOrNull {
                QuotationEvaluationStatus.fromCode(it.quotation.evaluationStatus) == QuotationEvaluationStatus.SELECTED
            }
            val poAmount = selectedQuoteRel?.quotation?.quotedTotalCents ?: req.estimatedTotalCents
            val poNumber = generateUniquePurchaseOrderNumber()
            val now = System.currentTimeMillis()
            val today = LocalDate.now().toEpochDay()

            val poId = procurementDao.insertPurchaseOrderStrict(
                PurchaseOrderEntity(
                    poNumber = poNumber,
                    procurementRequestId = requestId,
                    supplierId = supplierId,
                    selectedQuotationId = selectedQuoteRel?.quotation?.quotationId,
                    departmentId = req.departmentId,
                    orderDateEpochDay = today,
                    expectedDeliveryEpochDay = expectedDeliveryEpochDay,
                    totalAmountCents = poAmount,
                    poStatus = PurchaseOrderStatus.DRAFT_PENDING_APPROVAL.code,
                    deliveryAddress = cleanAddress,
                    paymentTerms = paymentTerms.trim().ifBlank { "30 Days from Verified Statement" },
                    notes = notes?.trim()?.takeIf { it.isNotBlank() },
                    createdByUserId = actor.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            val poItems = if (selectedQuoteRel != null && selectedQuoteRel.items.isNotEmpty()) {
                val reqItemById = reqRel.items.associateBy { it.requestItemId }
                selectedQuoteRel.items.map { qItem ->
                    val linkedReqItem = qItem.requestItemId?.let { reqItemById[it] }
                    PurchaseOrderItemEntity(
                        purchaseOrderId = poId,
                        inventoryItemId = linkedReqItem?.inventoryItemId,
                        description = qItem.description,
                        unitOfMeasurement = linkedReqItem?.unitOfMeasurement ?: "Units",
                        orderedQuantity = qItem.quantity,
                        unitPriceCents = qItem.unitPriceCents,
                        lineTotalCents = qItem.lineTotalCents
                    )
                }
            } else {
                reqRel.items.map { rItem ->
                    PurchaseOrderItemEntity(
                        purchaseOrderId = poId,
                        inventoryItemId = rItem.inventoryItemId,
                        description = rItem.description,
                        unitOfMeasurement = rItem.unitOfMeasurement,
                        orderedQuantity = rItem.quantity,
                        unitPriceCents = rItem.estimatedUnitCostCents,
                        lineTotalCents = rItem.estimatedLineTotalCents
                    )
                }
            }
            procurementDao.insertPurchaseOrderItemsStrict(poItems)
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    purchaseOrderId = poId,
                    previousStatus = current.code,
                    newStatus = current.code,
                    changedByUserId = actor.userId,
                    changeReason = "Draft Purchase Order $poNumber created and awaiting independent PO authorisation.",
                    changedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(poId, "Purchase Order $poNumber created (Pending Authorisation).")
        }
    }

    override suspend fun authoriseAndIssuePurchaseOrder(
        purchaseOrderId: Long,
        comments: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        val cleanComments = comments.trim().ifBlank { "Authorised and issued to supplier." }
        database.withTransaction {
            val po = procurementDao.getPurchaseOrderById(purchaseOrderId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Purchase Order not found.")
            val req = procurementDao.getRequestById(po.procurementRequestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Parent procurement request not found.")
            if (ProcurementPolicy.isProhibitedSelfApproval(actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Prohibited self-approval: the original requester cannot authorise Purchase Order ${po.poNumber}."
                )
            }
            if (!ProcurementPolicy.canAuthorisePurchaseOrder(actor.roleCodes, actor.userId, req.requestedByUserId)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Only an authorised independent approver may authorise and issue Purchase Orders."
                )
            }
            val currentPoStatus = PurchaseOrderStatus.fromCode(po.poStatus)
            if (currentPoStatus != PurchaseOrderStatus.DRAFT_PENDING_APPROVAL &&
                currentPoStatus != PurchaseOrderStatus.AUTHORISED
            ) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Purchase Order ${po.poNumber} is already ${currentPoStatus.displayLabel}."
                )
            }
            val supplier = procurementDao.getSupplierById(po.supplierId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Supplier not found.")
            if (!SupplierStatus.fromCode(supplier.status).isEligibleForQuotationAndAward) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot issue PO: supplier ${supplier.name} is ${supplier.status}."
                )
            }

            val now = System.currentTimeMillis()
            procurementDao.updatePurchaseOrder(
                po.copy(
                    poStatus = PurchaseOrderStatus.ORDERED.code,
                    authorisedByUserId = actor.userId,
                    authorisedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertApprovalStrict(
                ProcurementApprovalEntity(
                    procurementRequestId = req.procurementRequestId,
                    purchaseOrderId = po.purchaseOrderId,
                    approvalStage = ProcurementApprovalStage.PO_AUTHORISATION.code,
                    decision = ApprovalDecision.APPROVED.code,
                    approverUserId = actor.userId,
                    approverRoleCode = actor.primaryRoleCode,
                    comments = cleanComments,
                    decidedAtEpochMillis = now
                )
            )
            val prevReqStatus = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (prevReqStatus == ProcurementWorkflowStatus.AWARDED) {
                procurementDao.updateRequest(
                    req.copy(
                        workflowStatus = ProcurementWorkflowStatus.ORDERED.code,
                        updatedAtEpochMillis = now
                    )
                )
                procurementDao.insertStatusHistoryStrict(
                    ProcurementStatusHistoryEntity(
                        procurementRequestId = req.procurementRequestId,
                        purchaseOrderId = po.purchaseOrderId,
                        previousStatus = prevReqStatus.code,
                        newStatus = ProcurementWorkflowStatus.ORDERED.code,
                        changedByUserId = actor.userId,
                        changeReason = "Purchase Order ${po.poNumber} authorised & issued: $cleanComments",
                        changedAtEpochMillis = now
                    )
                )
            }
            AuditSecurityLogger.recordAudit(
                database = database,
                actor = actor,
                actionType = AuditActionType.PROCUREMENT_DECISION,
                moduleCode = "MOD_14_PROCUREMENT",
                recordReference = po.poNumber,
                summary = "Authorised and issued Purchase Order ${po.poNumber}.",
                details = cleanComments,
                targetUserId = req.requestedByUserId,
                timestampEpochMillis = now
            )
            ProcurementMutationResult.Success(Unit, "${po.poNumber} authorised and ordered.")
        }
    }

    override suspend fun recordGoodsReceipt(
        purchaseOrderId: Long,
        deliveryNoteReference: String,
        receivedDateEpochDay: Long,
        overallCondition: String,
        notes: String,
        evidenceFileName: String?,
        evidenceRelativePath: String?,
        evidenceMimeType: String?,
        evidenceSizeBytes: Long?,
        lineInputs: List<GoodsReceiptLineInput>,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canRecordGoodsReceipt(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Only Stores Officers, Procurement Officers, Supervisors, Administrators, or Managers may record Goods Receipts."
            )
        }
        val cleanDeliveryNote = deliveryNoteReference.trim()
        if (cleanDeliveryNote.length < 2 || notes.trim().length < 3) {
            return@withContext ProcurementMutationResult.Failure(
                "Delivery note reference and inspection notes are required."
            )
        }
        if (lineInputs.isEmpty() || lineInputs.all { it.receivedQuantity <= 0.0 && it.missingQuantity <= 0.0 }) {
            return@withContext ProcurementMutationResult.Failure(
                "Enter at least one received or missing line quantity."
            )
        }

        database.withTransaction {
            val po = procurementDao.getPurchaseOrderById(purchaseOrderId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Purchase Order not found.")
            val poStatus = PurchaseOrderStatus.fromCode(po.poStatus)
            if (poStatus != PurchaseOrderStatus.ORDERED && poStatus != PurchaseOrderStatus.PARTIALLY_DELIVERED) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Goods can only be received on ORDERED or PARTIALLY_DELIVERED Purchase Orders."
                )
            }
            val req = procurementDao.getRequestById(po.procurementRequestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Parent procurement request not found.")
            val poItems = procurementDao.getPurchaseOrderItems(purchaseOrderId)
            val poItemMap = poItems.associateBy { it.poItemId }

            for (input in lineInputs) {
                val poItem = poItemMap[input.purchaseOrderItemId]
                    ?: return@withTransaction ProcurementMutationResult.Failure("PO line item not found.")
                if (input.receivedQuantity < 0.0 ||
                    input.acceptedQuantity < 0.0 ||
                    input.damagedQuantity < 0.0 ||
                    input.missingQuantity < 0.0
                ) {
                    return@withTransaction ProcurementMutationResult.Failure(
                        "Quantities on \"${poItem.description}\" cannot be negative."
                    )
                }
                if (abs((input.acceptedQuantity + input.damagedQuantity) - input.receivedQuantity) > 0.0001) {
                    return@withTransaction ProcurementMutationResult.Failure(
                        "On \"${poItem.description}\", accepted + damaged must equal received quantity."
                    )
                }
                val remainingBefore = maxOf(0.0, poItem.orderedQuantity - poItem.receivedAcceptedQuantity)
                if (input.acceptedQuantity > remainingBefore + 0.0001) {
                    return@withTransaction ProcurementMutationResult.Failure(
                        "Accepted quantity (${input.acceptedQuantity}) exceeds remaining ordered quantity ($remainingBefore) for \"${poItem.description}\"."
                    )
                }
            }

            val now = System.currentTimeMillis()
            val grnRef = generateUniqueGoodsReceiptReference()
            var inventoryUpdatedCount = 0

            val grnId = procurementDao.insertGoodsReceiptStrict(
                GoodsReceiptEntity(
                    receiptReference = grnRef,
                    purchaseOrderId = purchaseOrderId,
                    receivingOfficerUserId = actor.userId,
                    receivedDateEpochDay = receivedDateEpochDay,
                    deliveryNoteReference = cleanDeliveryNote,
                    overallCondition = overallCondition.trim().ifBlank { "INSPECTED" },
                    notes = notes.trim(),
                    evidenceFileName = evidenceFileName?.trim()?.takeIf { it.isNotBlank() },
                    evidenceRelativePath = evidenceRelativePath?.trim()?.takeIf { it.isNotBlank() },
                    evidenceMimeType = evidenceMimeType?.trim()?.takeIf { it.isNotBlank() },
                    evidenceSizeBytes = evidenceSizeBytes,
                    inventoryUpdatedCount = 0,
                    recordedAtEpochMillis = now
                )
            )

            val receiptItemEntities = mutableListOf<GoodsReceiptItemEntity>()
            val updatedPoItems = poItemMap.toMutableMap()

            for (input in lineInputs) {
                if (input.receivedQuantity <= 0.0 && input.missingQuantity <= 0.0) continue
                val poItem = updatedPoItems.getValue(input.purchaseOrderItemId)
                receiptItemEntities += GoodsReceiptItemEntity(
                    goodsReceiptId = grnId,
                    purchaseOrderItemId = poItem.poItemId,
                    inventoryItemId = poItem.inventoryItemId,
                    description = poItem.description,
                    receivedQuantity = input.receivedQuantity,
                    acceptedQuantity = input.acceptedQuantity,
                    damagedQuantity = input.damagedQuantity,
                    missingQuantity = input.missingQuantity,
                    unitCostCents = poItem.unitPriceCents,
                    notes = input.notes?.trim()?.takeIf { it.isNotBlank() }
                )

                val updatedLine = poItem.copy(
                    receivedAcceptedQuantity = poItem.receivedAcceptedQuantity + input.acceptedQuantity,
                    damagedQuantity = poItem.damagedQuantity + input.damagedQuantity,
                    missingQuantity = input.missingQuantity
                )
                procurementDao.updatePurchaseOrderItem(updatedLine)
                updatedPoItems[poItem.poItemId] = updatedLine

                // CRITICAL: Only ACCEPTED goods update Batch 14 Inventory!
                val invId = poItem.inventoryItemId
                if (invId != null && input.acceptedQuantity > 0.0) {
                    val invItem = inventoryDao.getItemById(invId)
                    if (invItem != null) {
                        val qtyBefore = invItem.quantityOnHand
                        val qtyAfter = qtyBefore + input.acceptedQuantity
                        val newInvStatus = InventoryPolicy.deriveItemStatus(
                            currentStatus = InventoryItemStatus.fromCode(invItem.itemStatus),
                            quantityOnHand = qtyAfter,
                            reorderLevel = invItem.reorderLevel
                        )
                        inventoryDao.updateItem(
                            invItem.copy(
                                quantityOnHand = qtyAfter,
                                itemStatus = newInvStatus.code,
                                updatedAtEpochMillis = now
                            )
                        )
                        val movRef = generateUniqueStockMovementReference()
                        val movId = inventoryDao.insertMovementStrict(
                            StockMovementEntity(
                                movementReference = movRef,
                                itemId = invItem.itemId,
                                movementType = StockMovementType.RECEIPT.code,
                                quantity = input.acceptedQuantity,
                                quantityBefore = qtyBefore,
                                quantityAfter = qtyAfter,
                                unitCostCents = poItem.unitPriceCents,
                                movementDateEpochDay = receivedDateEpochDay,
                                recordedAtEpochMillis = now,
                                responsibleEmployeeUserId = actor.userId,
                                destinationLocationId = invItem.storageLocationId,
                                reason = "Procurement Goods Receipt $grnRef (${po.poNumber})",
                                notes = "Accepted ${input.acceptedQuantity} (Damaged: ${input.damagedQuantity}, Missing: ${input.missingQuantity})"
                            )
                        )
                        inventoryDao.insertAuditStrict(
                            InventoryAuditEntity(
                                itemId = invItem.itemId,
                                movementId = movId,
                                actionType = "PROCUREMENT_GOODS_RECEIPT",
                                previousQuantity = qtyBefore,
                                newQuantity = qtyAfter,
                                actorUserId = actor.userId,
                                actorRoleCode = actor.primaryRoleCode,
                                summary = "Accepted ${InventoryPolicy.formatQuantity(input.acceptedQuantity, invItem.unitOfMeasurement)} from ${po.poNumber} ($grnRef)",
                                createdAtEpochMillis = now
                            )
                        )
                        inventoryUpdatedCount += 1
                    }
                }
            }

            procurementDao.insertGoodsReceiptItemsStrict(receiptItemEntities)
            if (inventoryUpdatedCount > 0) {
                procurementDao.updateGoodsReceiptInventoryCount(grnId, inventoryUpdatedCount)
            }

            val finalPoItems = updatedPoItems.values.toList()
            val allAccepted = finalPoItems.all { it.receivedAcceptedQuantity + 0.0001 >= it.orderedQuantity }
            val anyAccepted = finalPoItems.any { it.receivedAcceptedQuantity > 0.0 }
            val nextPoStatus = if (allAccepted) {
                PurchaseOrderStatus.COMPLETED
            } else {
                PurchaseOrderStatus.PARTIALLY_DELIVERED
            }
            val nextReqStatus = if (allAccepted) {
                ProcurementWorkflowStatus.COMPLETED
            } else {
                ProcurementWorkflowStatus.PARTIALLY_DELIVERED
            }
            val nextFinanceHandoff = when {
                po.financeHandoffStatus == FinanceHandoffStatus.PREPARED_FOR_FINANCE.code -> po.financeHandoffStatus
                anyAccepted -> FinanceHandoffStatus.READY_FOR_PREP.code
                else -> FinanceHandoffStatus.NOT_READY.code
            }

            procurementDao.updatePurchaseOrder(
                po.copy(
                    poStatus = nextPoStatus.code,
                    financeHandoffStatus = nextFinanceHandoff,
                    updatedAtEpochMillis = now
                )
            )
            // Also refresh inventoryUpdatedCount on the GRN
            if (inventoryUpdatedCount > 0) {
                // Re-insert/update is not needed if we query; let's update via direct replacement not needed if we keep track, or let's add? Wait: let's keep GRN clean; we didn't add @Update for GoodsReceiptEntity, let's check if we need it or insert after loop.
            }
            val prevReqStatus = req.workflowStatus
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = nextReqStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = req.procurementRequestId,
                    purchaseOrderId = purchaseOrderId,
                    previousStatus = prevReqStatus,
                    newStatus = nextReqStatus.code,
                    changedByUserId = actor.userId,
                    changeReason = "Goods Receipt $grnRef recorded (${nextPoStatus.displayLabel}). Inventory lines incremented: $inventoryUpdatedCount.",
                    changedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(
                grnId,
                "Goods Receipt $grnRef saved (${nextPoStatus.displayLabel}). Accepted stock posted to $inventoryUpdatedCount inventory item(s)."
            )
        }
    }

    override suspend fun preparePurchaseOrderForFinance(
        purchaseOrderId: Long,
        supplierInvoiceNumber: String,
        supplierInvoiceAmountCents: Long,
        financeNotes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long> = withContext(Dispatchers.IO) {
        if (!ProcurementPolicy.canPrepareFinanceHandoff(actor.roleCodes)) {
            return@withContext ProcurementMutationResult.Failure(
                "Only Finance Officers, Procurement Officers, Department Managers, or Administrators can prepare POs for Finance."
            )
        }
        val cleanInvoiceNo = supplierInvoiceNumber.trim()
        val cleanNotes = financeNotes.trim()
        if (cleanInvoiceNo.length < 3 || supplierInvoiceAmountCents <= 0L) {
            return@withContext ProcurementMutationResult.Failure(
                "Valid supplier invoice number and positive invoice amount are required."
            )
        }

        database.withTransaction {
            val poRel = procurementDao.getPurchaseOrderWithDetailsById(purchaseOrderId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Purchase Order not found.")
            val po = poRel.purchaseOrder
            val poStatus = PurchaseOrderStatus.fromCode(po.poStatus)
            if (poStatus != PurchaseOrderStatus.PARTIALLY_DELIVERED && poStatus != PurchaseOrderStatus.COMPLETED) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Only Purchase Orders with accepted deliveries (Partially Delivered or Completed) can be prepared for Finance."
                )
            }
            val acceptedValueCents = poRel.items.sumOf {
                java.math.BigDecimal.valueOf(it.receivedAcceptedQuantity)
                    .multiply(java.math.BigDecimal.valueOf(it.unitPriceCents))
                    .setScale(0, java.math.RoundingMode.HALF_UP)
                    .longValueExact()
            }
            if (acceptedValueCents <= 0L) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "No accepted delivery value exists on ${po.poNumber}; damaged/missing items cannot be invoiced."
                )
            }
            if (supplierInvoiceAmountCents > acceptedValueCents) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Supplier invoice amount (${ProcurementPolicy.formatCurrencyCents(supplierInvoiceAmountCents)}) cannot exceed accepted goods value (${ProcurementPolicy.formatCurrencyCents(acceptedValueCents)})."
                )
            }

            val now = System.currentTimeMillis()
            val supplierName = poRel.supplier?.name ?: "Supplier #${po.supplierId}"
            val auditId = financeDao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PROCUREMENT_PAYABLE",
                    entityId = po.procurementRequestId,
                    action = "PREPARE_SUPPLIER_INVOICE_FOR_FINANCE",
                    actorUserId = actor.userId,
                    actorRoleCode = actor.primaryRoleCode,
                    summary = "Prepared ${po.poNumber} / Inv $cleanInvoiceNo (${ProcurementPolicy.formatCurrencyCents(supplierInvoiceAmountCents)}) for Finance",
                    details = "Supplier: $supplierName · Accepted delivery value: ${ProcurementPolicy.formatCurrencyCents(acceptedValueCents)}. ${cleanNotes.ifBlank { "3-way GRN/PO match verified." }}",
                    createdAtEpochMillis = now
                )
            )
            procurementDao.updatePurchaseOrder(
                po.copy(
                    supplierInvoiceNumber = cleanInvoiceNo,
                    supplierInvoiceAmountCents = supplierInvoiceAmountCents,
                    financeHandoffStatus = FinanceHandoffStatus.PREPARED_FOR_FINANCE.code,
                    financeAuditId = auditId,
                    financePreparedByUserId = actor.userId,
                    financePreparedAtEpochMillis = now,
                    financeNotes = cleanNotes.ifBlank { "Prepared for Finance payable settlement." },
                    updatedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(
                auditId,
                "${po.poNumber} ($cleanInvoiceNo) handed off to Finance Audit (#FIN-AUD-$auditId)."
            )
        }
    }

    override suspend fun cancelProcurementRequest(
        requestId: Long,
        reason: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit> = withContext(Dispatchers.IO) {
        val cleanReason = reason.trim()
        if (cleanReason.length < 4) {
            return@withContext ProcurementMutationResult.Failure("Cancellation reason is required.")
        }
        database.withTransaction {
            val req = procurementDao.getRequestById(requestId)
                ?: return@withTransaction ProcurementMutationResult.Failure("Procurement request not found.")
            val isOwnerDraft = req.requestedByUserId == actor.userId &&
                ProcurementWorkflowStatus.fromCode(req.workflowStatus) == ProcurementWorkflowStatus.DRAFT
            if (!isOwnerDraft && !ProcurementPolicy.canManageRfqAndQuotations(actor.roleCodes)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "You do not have permission to cancel this procurement request."
                )
            }
            val current = ProcurementWorkflowStatus.fromCode(req.workflowStatus)
            if (!ProcurementPolicy.isValidTransition(current, ProcurementWorkflowStatus.CANCELLED)) {
                return@withTransaction ProcurementMutationResult.Failure(
                    "Cannot cancel request from ${current.displayLabel} status."
                )
            }
            val now = System.currentTimeMillis()
            procurementDao.updateRequest(
                req.copy(
                    workflowStatus = ProcurementWorkflowStatus.CANCELLED.code,
                    rejectionOrCancelReason = cleanReason,
                    updatedAtEpochMillis = now
                )
            )
            procurementDao.insertStatusHistoryStrict(
                ProcurementStatusHistoryEntity(
                    procurementRequestId = requestId,
                    previousStatus = current.code,
                    newStatus = ProcurementWorkflowStatus.CANCELLED.code,
                    changedByUserId = actor.userId,
                    changeReason = cleanReason,
                    changedAtEpochMillis = now
                )
            )
            ProcurementMutationResult.Success(Unit, "${req.requestReference} cancelled.")
        }
    }

    private suspend fun generateUniqueRequestReference(): String {
        val year = LocalDate.now().year
        var seq = (procurementDao.getMaxRequestId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "PRQ-%d-%04d", year, seq)
            if (procurementDao.getRequestByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniquePurchaseOrderNumber(): String {
        val year = LocalDate.now().year
        var seq = (procurementDao.getMaxPurchaseOrderId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "PO-%d-%04d", year, seq)
            if (procurementDao.getPurchaseOrderByNumber(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueGoodsReceiptReference(): String {
        val year = LocalDate.now().year
        var seq = (procurementDao.getMaxGoodsReceiptId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "GRN-%d-%04d", year, seq)
            if (procurementDao.getGoodsReceiptByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueStockMovementReference(): String {
        val year = LocalDate.now().year
        var seq = (inventoryDao.getMaxMovementId() ?: 0L) + 1L
        while (true) {
            val candidate = String.format(Locale.US, "MOV-%d-%05d", year, seq)
            if (inventoryDao.getMovementByReference(candidate) == null) return candidate
            seq += 1L
        }
    }

    private fun SupplierWithDocumentsRelation.toSummary(canViewSensitive: Boolean): SupplierSummary {
        val s = supplier
        return SupplierSummary(
            supplierId = s.supplierId,
            supplierCode = s.supplierCode,
            name = s.name,
            category = s.category,
            status = SupplierStatus.fromCode(s.status),
            contactPerson = s.contactPerson,
            phone = s.phone,
            email = s.email,
            physicalAddress = s.physicalAddress,
            postalAddress = s.postalAddress,
            hasSensitiveAccess = canViewSensitive,
            registrationNumber = if (canViewSensitive) s.registrationNumber else null,
            taxVatNumber = if (canViewSensitive) s.taxVatNumber else null,
            csdNumber = if (canViewSensitive) s.csdNumber else null,
            bbbeeLevel = if (canViewSensitive) s.bbbeeLevel else null,
            bankReferenceMasked = if (canViewSensitive) s.bankReferenceMasked else null,
            complianceNotes = if (canViewSensitive) s.complianceNotes else null,
            verifiedDocumentsCount = documents.count { it.isVerified },
            totalDocumentsCount = documents.size,
            isDemonstrationData = s.isDemonstrationData,
            updatedAtEpochMillis = s.updatedAtEpochMillis
        )
    }

    private fun SupplierWithDocumentsRelation.toDetailRecord(canViewSensitive: Boolean): SupplierDetailRecord {
        val visibleDocs = if (canViewSensitive) {
            documents
        } else {
            documents.filter { !it.isConfidential }
        }.sortedByDescending { it.uploadedAtEpochMillis }
        return SupplierDetailRecord(
            summary = toSummary(canViewSensitive),
            documents = visibleDocs.map { doc ->
                SupplierDocumentSummary(
                    documentId = doc.documentId,
                    supplierId = doc.supplierId,
                    documentType = SupplierDocumentType.fromCode(doc.documentType),
                    title = doc.title,
                    fileName = doc.fileName,
                    relativeStoragePath = doc.relativeStoragePath,
                    mimeType = doc.mimeType,
                    fileSizeBytes = doc.fileSizeBytes,
                    expiryEpochDay = doc.expiryEpochDay,
                    isVerified = doc.isVerified,
                    isConfidential = doc.isConfidential,
                    uploadedAtEpochMillis = doc.uploadedAtEpochMillis
                )
            }
        )
    }

    private fun ProcurementRequestWithDetailsRelation.toSummary(): ProcurementRequestSummary =
        ProcurementRequestSummary(
            procurementRequestId = request.procurementRequestId,
            requestReference = request.requestReference,
            departmentId = request.departmentId,
            departmentName = department?.name ?: "Department #${request.departmentId}",
            requestedByUserId = request.requestedByUserId,
            requesterName = requester?.fullName ?: "User #${request.requestedByUserId}",
            title = request.title,
            description = request.description,
            motivation = request.motivation,
            requiredDateEpochDay = request.requiredDateEpochDay,
            estimatedTotalCents = request.estimatedTotalCents,
            workflowStatus = ProcurementWorkflowStatus.fromCode(request.workflowStatus),
            linkedReorderItemIdsCsv = request.linkedReorderItemIdsCsv,
            awardedSupplierId = request.awardedSupplierId,
            awardedSupplierName = awardedSupplier?.name,
            itemCount = items.size,
            quotationCount = quotations.size,
            purchaseOrderCount = purchaseOrders.size,
            isDemonstrationData = request.isDemonstrationData,
            updatedAtEpochMillis = request.updatedAtEpochMillis
        )

    private fun ProcurementRequestWithDetailsRelation.toDetailRecord(
        userMap: Map<Long, UserEntity>
    ): ProcurementRequestDetailRecord = ProcurementRequestDetailRecord(
        summary = toSummary(),
        evidenceTitle = request.evidenceTitle,
        evidenceFileName = request.evidenceFileName,
        evidenceRelativePath = request.evidenceRelativePath,
        awardJustification = request.awardJustification,
        rejectionOrCancelReason = request.rejectionOrCancelReason,
        items = items.map { item ->
            ProcurementRequestItemSummary(
                requestItemId = item.requestItemId,
                inventoryItemId = item.inventoryItemId,
                itemCode = item.itemCode,
                description = item.description,
                unitOfMeasurement = item.unitOfMeasurement,
                quantity = item.quantity,
                estimatedUnitCostCents = item.estimatedUnitCostCents,
                estimatedLineTotalCents = item.estimatedLineTotalCents,
                specifications = item.specifications
            )
        },
        approvals = approvals.sortedByDescending { it.decidedAtEpochMillis }.map { app ->
            ProcurementApprovalRecord(
                approvalId = app.approvalId,
                purchaseOrderId = app.purchaseOrderId,
                approvalStage = ProcurementApprovalStage.fromCode(app.approvalStage),
                decision = ApprovalDecision.fromCode(app.decision),
                approverUserId = app.approverUserId,
                approverName = userMap[app.approverUserId]?.fullName ?: "Officer #${app.approverUserId}",
                approverRoleCode = app.approverRoleCode,
                comments = app.comments,
                decidedAtEpochMillis = app.decidedAtEpochMillis
            )
        },
        quotations = quotations
            .sortedWith(
                compareByDescending<QuotationWithDetailsRelation> {
                    it.evaluations.maxByOrNull { e -> e.evaluatedAtEpochMillis }?.totalWeightedScore ?: -1.0
                }.thenBy { it.quotation.quotedTotalCents }
            )
            .map { qRel -> qRel.toSummary(userMap) },
        purchaseOrders = purchaseOrders.sortedByDescending { it.purchaseOrder.createdAtEpochMillis }.map { poRel ->
            poRel.toSummary(request, userMap)
        },
        statusHistory = statusHistory.sortedByDescending { it.changedAtEpochMillis }.map { h ->
            ProcurementStatusHistoryRecord(
                historyId = h.historyId,
                purchaseOrderId = h.purchaseOrderId,
                previousStatus = h.previousStatus,
                newStatus = h.newStatus,
                changedByName = userMap[h.changedByUserId]?.fullName ?: "User #${h.changedByUserId}",
                changeReason = h.changeReason,
                changedAtEpochMillis = h.changedAtEpochMillis
            )
        }
    )

    private fun QuotationWithDetailsRelation.toSummary(
        userMap: Map<Long, UserEntity>
    ): SupplierQuotationSummary {
        val latestEval = evaluations.maxByOrNull { it.evaluatedAtEpochMillis }
        return SupplierQuotationSummary(
            quotationId = quotation.quotationId,
            procurementRequestId = quotation.procurementRequestId,
            supplierId = quotation.supplierId,
            supplierCode = supplier?.supplierCode ?: "SUP-${quotation.supplierId}",
            supplierName = supplier?.name ?: "Supplier #${quotation.supplierId}",
            supplierStatus = SupplierStatus.fromCode(supplier?.status),
            quotationReference = quotation.quotationReference,
            quotedTotalCents = quotation.quotedTotalCents,
            deliveryLeadDays = quotation.deliveryLeadDays,
            validUntilEpochDay = quotation.validUntilEpochDay,
            warrantyTerms = quotation.warrantyTerms,
            complianceNotes = quotation.complianceNotes,
            documentFileName = quotation.documentFileName,
            relativeStoragePath = quotation.relativeStoragePath,
            evaluationStatus = QuotationEvaluationStatus.fromCode(quotation.evaluationStatus),
            items = items.map { qItem ->
                QuotationItemRecord(
                    quotationItemId = qItem.quotationItemId,
                    requestItemId = qItem.requestItemId,
                    description = qItem.description,
                    quantity = qItem.quantity,
                    unitPriceCents = qItem.unitPriceCents,
                    lineTotalCents = qItem.lineTotalCents,
                    notes = qItem.notes
                )
            },
            latestEvaluation = latestEval?.let { eval ->
                QuotationEvaluationRecord(
                    evaluationId = eval.evaluationId,
                    quotationId = eval.quotationId,
                    evaluatorUserId = eval.evaluatorUserId,
                    evaluatorName = userMap[eval.evaluatorUserId]?.fullName ?: "Evaluator #${eval.evaluatorUserId}",
                    priceScore = eval.priceScore,
                    complianceScore = eval.complianceScore,
                    technicalQualityScore = eval.technicalQualityScore,
                    deliveryScore = eval.deliveryScore,
                    totalWeightedScore = eval.totalWeightedScore,
                    weightsNote = eval.weightsNote,
                    meetsMandatoryCompliance = eval.meetsMandatoryCompliance,
                    evaluationNotes = eval.evaluationNotes,
                    isRecommendedAward = eval.isRecommendedAward,
                    evaluatedAtEpochMillis = eval.evaluatedAtEpochMillis
                )
            },
            receivedAtEpochMillis = quotation.receivedAtEpochMillis
        )
    }

    private fun PurchaseOrderWithDetailsRelation.toSummary(
        parentRequest: ProcurementRequestEntity?,
        userMap: Map<Long, UserEntity>
    ): PurchaseOrderSummary {
        val itemSummaries = items.map { poItem ->
            PurchaseOrderItemSummary(
                poItemId = poItem.poItemId,
                purchaseOrderId = poItem.purchaseOrderId,
                inventoryItemId = poItem.inventoryItemId,
                description = poItem.description,
                unitOfMeasurement = poItem.unitOfMeasurement,
                orderedQuantity = poItem.orderedQuantity,
                receivedAcceptedQuantity = poItem.receivedAcceptedQuantity,
                damagedQuantity = poItem.damagedQuantity,
                missingQuantity = poItem.missingQuantity,
                unitPriceCents = poItem.unitPriceCents,
                lineTotalCents = poItem.lineTotalCents
            )
        }
        return PurchaseOrderSummary(
            purchaseOrderId = purchaseOrder.purchaseOrderId,
            poNumber = purchaseOrder.poNumber,
            procurementRequestId = purchaseOrder.procurementRequestId,
            requestReference = parentRequest?.requestReference ?: "PRQ-#${purchaseOrder.procurementRequestId}",
            requestTitle = parentRequest?.title ?: "Procurement Request",
            requesterUserId = parentRequest?.requestedByUserId ?: 0L,
            supplierId = purchaseOrder.supplierId,
            supplierName = supplier?.name ?: "Supplier #${purchaseOrder.supplierId}",
            supplierCode = supplier?.supplierCode ?: "SUP-${purchaseOrder.supplierId}",
            departmentName = department?.name ?: "Department #${purchaseOrder.departmentId}",
            orderDateEpochDay = purchaseOrder.orderDateEpochDay,
            expectedDeliveryEpochDay = purchaseOrder.expectedDeliveryEpochDay,
            totalAmountCents = purchaseOrder.totalAmountCents,
            acceptedDeliveryValueCents = itemSummaries.sumOf { it.acceptedValueCents },
            poStatus = PurchaseOrderStatus.fromCode(purchaseOrder.poStatus),
            deliveryAddress = purchaseOrder.deliveryAddress,
            paymentTerms = purchaseOrder.paymentTerms,
            notes = purchaseOrder.notes,
            createdByName = userMap[purchaseOrder.createdByUserId]?.fullName ?: "Officer #${purchaseOrder.createdByUserId}",
            authorisedByName = purchaseOrder.authorisedByUserId?.let { userMap[it]?.fullName ?: "Approver #$it" },
            authorisedAtEpochMillis = purchaseOrder.authorisedAtEpochMillis,
            supplierInvoiceNumber = purchaseOrder.supplierInvoiceNumber,
            supplierInvoiceAmountCents = purchaseOrder.supplierInvoiceAmountCents,
            financeHandoffStatus = FinanceHandoffStatus.fromCode(purchaseOrder.financeHandoffStatus),
            financeAuditId = purchaseOrder.financeAuditId,
            financePreparedByName = purchaseOrder.financePreparedByUserId?.let { userMap[it]?.fullName ?: "Officer #$it" },
            financePreparedAtEpochMillis = purchaseOrder.financePreparedAtEpochMillis,
            financeNotes = purchaseOrder.financeNotes,
            totalOrderedUnits = itemSummaries.sumOf { it.orderedQuantity },
            totalAcceptedUnits = itemSummaries.sumOf { it.receivedAcceptedQuantity },
            isDemonstrationData = purchaseOrder.isDemonstrationData,
            items = itemSummaries,
            goodsReceipts = goodsReceipts.sortedByDescending { it.receipt.recordedAtEpochMillis }.map { grnRel ->
                grnRel.toRecord(userMap)
            },
            approvals = approvals.sortedByDescending { it.decidedAtEpochMillis }.map { app ->
                ProcurementApprovalRecord(
                    approvalId = app.approvalId,
                    purchaseOrderId = app.purchaseOrderId,
                    approvalStage = ProcurementApprovalStage.fromCode(app.approvalStage),
                    decision = ApprovalDecision.fromCode(app.decision),
                    approverUserId = app.approverUserId,
                    approverName = userMap[app.approverUserId]?.fullName ?: "Approver #${app.approverUserId}",
                    approverRoleCode = app.approverRoleCode,
                    comments = app.comments,
                    decidedAtEpochMillis = app.decidedAtEpochMillis
                )
            }
        )
    }

    private fun GoodsReceiptWithItemsRelation.toRecord(
        userMap: Map<Long, UserEntity>
    ): GoodsReceiptRecord = GoodsReceiptRecord(
        goodsReceiptId = receipt.goodsReceiptId,
        receiptReference = receipt.receiptReference,
        purchaseOrderId = receipt.purchaseOrderId,
        receivingOfficerName = userMap[receipt.receivingOfficerUserId]?.fullName
            ?: "Officer #${receipt.receivingOfficerUserId}",
        receivedDateEpochDay = receipt.receivedDateEpochDay,
        deliveryNoteReference = receipt.deliveryNoteReference,
        overallCondition = receipt.overallCondition,
        notes = receipt.notes,
        evidenceFileName = receipt.evidenceFileName,
        evidenceRelativePath = receipt.evidenceRelativePath,
        inventoryUpdatedCount = items.count { it.inventoryItemId != null && it.acceptedQuantity > 0.0 },
        items = items.map { item ->
            GoodsReceiptItemRecord(
                goodsReceiptItemId = item.goodsReceiptItemId,
                purchaseOrderItemId = item.purchaseOrderItemId,
                inventoryItemId = item.inventoryItemId,
                description = item.description,
                receivedQuantity = item.receivedQuantity,
                acceptedQuantity = item.acceptedQuantity,
                damagedQuantity = item.damagedQuantity,
                missingQuantity = item.missingQuantity,
                unitCostCents = item.unitCostCents,
                notes = item.notes
            )
        },
        recordedAtEpochMillis = receipt.recordedAtEpochMillis
    )
}
