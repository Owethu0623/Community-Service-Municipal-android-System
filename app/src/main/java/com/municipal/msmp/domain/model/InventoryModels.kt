package com.municipal.msmp.domain.model

import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.util.Locale

enum class InventoryItemStatus(
    val code: String,
    val displayName: String
) {
    ACTIVE("ACTIVE", "In Stock"),
    LOW_STOCK("LOW_STOCK", "Low Stock"),
    OUT_OF_STOCK("OUT_OF_STOCK", "Out of Stock"),
    DISCONTINUED("DISCONTINUED", "Discontinued");

    companion object {
        fun fromCode(code: String?): InventoryItemStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

enum class StockMovementType(
    val code: String,
    val displayName: String,
    val directionSign: Int // +1 increases balance, -1 decreases balance, 0 relocates location
) {
    RECEIPT("RECEIPT", "Receipt (+)", 1),
    ISSUE("ISSUE", "Issue (-)", -1),
    RETURN("RETURN", "Return (+)", 1),
    ADJUSTMENT_IN("ADJUSTMENT_IN", "Adjustment (+)", 1),
    ADJUSTMENT_OUT("ADJUSTMENT_OUT", "Adjustment (-)", -1),
    DAMAGED_LOST("DAMAGED_LOST", "Damaged / Lost (-)", -1),
    TRANSFER("TRANSFER", "Store Transfer", 0);

    companion object {
        fun fromCode(code: String?): StockMovementType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RECEIPT
    }
}

enum class StockRequestUrgency(
    val code: String,
    val displayName: String
) {
    NORMAL("NORMAL", "Normal"),
    URGENT("URGENT", "Urgent"),
    EMERGENCY("EMERGENCY", "Emergency");

    companion object {
        fun fromCode(code: String?): StockRequestUrgency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NORMAL
    }
}

enum class StockRequestStatus(
    val code: String,
    val displayName: String
) {
    SUBMITTED("SUBMITTED", "Submitted"),
    SUPERVISOR_APPROVED("SUPERVISOR_APPROVED", "Supervisor Approved"),
    SUPERVISOR_REJECTED("SUPERVISOR_REJECTED", "Supervisor Rejected"),
    STORES_APPROVED("STORES_APPROVED", "Stores Approved"),
    ISSUED("ISSUED", "Issued"),
    REJECTED("REJECTED", "Stores Rejected"),
    CANCELLED("CANCELLED", "Cancelled");

    val isPendingAction: Boolean
        get() = this == SUBMITTED || this == SUPERVISOR_APPROVED || this == STORES_APPROVED

    companion object {
        fun fromCode(code: String?): StockRequestStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUBMITTED
    }
}

enum class StockApprovalStage(
    val code: String,
    val displayName: String
) {
    SUPERVISOR_REVIEW("SUPERVISOR_REVIEW", "Supervisor Review"),
    STORES_REVIEW("STORES_REVIEW", "Stores Availability Check"),
    STORES_ISSUE("STORES_ISSUE", "Stores Stock Issue");

    companion object {
        fun fromCode(code: String?): StockApprovalStage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SUPERVISOR_REVIEW
    }
}

enum class StockApprovalDecision(
    val code: String,
    val displayName: String
) {
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String?): StockApprovalDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVED
    }
}

enum class ReorderAlertSeverity(
    val displayName: String
) {
    HEALTHY("Healthy Stock"),
    LOW_STOCK("Low Stock Alert"),
    OUT_OF_STOCK("Out of Stock (Critical)")
}

enum class InventoryStockFilter(val displayName: String) {
    ALL("All Items"),
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock"),
    DISCONTINUED("Discontinued")
}

data class InventoryCategoryOption(
    val categoryId: Long,
    val categoryCode: String,
    val name: String,
    val description: String
)

data class InventoryLocationOption(
    val locationId: Long,
    val locationCode: String,
    val name: String,
    val depotOrBuilding: String,
    val aisleOrBin: String,
    val departmentId: Long?,
    val departmentName: String?
)

data class InventoryDepartmentOption(
    val departmentId: Long,
    val departmentCode: String,
    val name: String
)

data class InventoryMaintenanceRefOption(
    val requestId: Long,
    val requestReference: String,
    val title: String,
    val status: String
)

data class InventoryEmployeeOption(
    val userId: Long,
    val fullName: String,
    val email: String,
    val departmentId: Long?
)

data class StockSupplierLinkRecord(
    val supplierLinkId: Long,
    val itemId: Long,
    val supplierCode: String,
    val supplierName: String,
    val supplierSku: String?,
    val contactPhone: String,
    val contactEmail: String?,
    val quotedUnitCostCents: Long,
    val leadTimeDays: Int,
    val isPreferred: Boolean,
    val isDemonstrationData: Boolean
)

data class StockReorderLevelRecord(
    val reorderLevelId: Long,
    val itemId: Long,
    val minimumLevel: Double,
    val reorderPoint: Double,
    val targetMaxLevel: Double,
    val recommendedReorderQty: Double,
    val leadTimeDays: Int,
    val autoFlagForProcurement: Boolean,
    val updatedAtEpochMillis: Long
)

data class StockMovementRecord(
    val movementId: Long,
    val movementReference: String,
    val itemId: Long,
    val itemCode: String,
    val itemName: String,
    val unitOfMeasurement: String,
    val movementType: StockMovementType,
    val quantity: Double,
    val quantityBefore: Double,
    val quantityAfter: Double,
    val unitCostCents: Long,
    val movementDateEpochDay: Long,
    val recordedAtEpochMillis: Long,
    val responsibleEmployeeUserId: Long?,
    val responsibleEmployeeName: String,
    val sourceLocationId: Long?,
    val sourceLocationName: String?,
    val destinationLocationId: Long?,
    val destinationLocationName: String?,
    val linkedStockRequestId: Long?,
    val linkedMaintenanceRequestId: Long?,
    val linkedMaintenanceReference: String?,
    val linkedMaterialUsageId: Long?,
    val reason: String,
    val notes: String?
)

data class InventoryAuditRecord(
    val auditId: Long,
    val itemId: Long?,
    val stockRequestId: Long?,
    val movementId: Long?,
    val actionType: String,
    val previousQuantity: Double?,
    val newQuantity: Double?,
    val actorUserId: Long?,
    val actorName: String,
    val actorRoleCode: String,
    val summary: String,
    val createdAtEpochMillis: Long
)

data class InventoryItemSummary(
    val itemId: Long,
    val itemCode: String,
    val name: String,
    val description: String,
    val categoryId: Long,
    val categoryName: String,
    val unitOfMeasurement: String,
    val quantityOnHand: Double,
    val reorderLevel: Double,
    val unitCostCents: Long,
    val storageLocationId: Long,
    val storageLocationName: String,
    val departmentId: Long,
    val departmentName: String,
    val status: InventoryItemStatus,
    val alertSeverity: ReorderAlertSeverity,
    val totalValueCents: Long,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class InventoryItemDetail(
    val summary: InventoryItemSummary,
    val reorderConfig: StockReorderLevelRecord?,
    val supplierLinks: List<StockSupplierLinkRecord>,
    val movements: List<StockMovementRecord>,
    val audits: List<InventoryAuditRecord>
)

data class StockRequestItemRecord(
    val requestItemId: Long,
    val stockRequestId: Long,
    val itemId: Long,
    val itemCode: String,
    val itemName: String,
    val unitOfMeasurement: String,
    val requestedQuantity: Double,
    val approvedQuantity: Double?,
    val issuedQuantity: Double,
    val currentAvailableOnHand: Double,
    val notes: String?
) {
    val effectiveQuantityToIssue: Double
        get() = approvedQuantity ?: requestedQuantity

    val hasSufficientStock: Boolean
        get() = currentAvailableOnHand >= effectiveQuantityToIssue
}

data class StockApprovalRecord(
    val approvalId: Long,
    val stockRequestId: Long,
    val stage: StockApprovalStage,
    val decision: StockApprovalDecision,
    val reviewerUserId: Long,
    val reviewerName: String,
    val comments: String?,
    val decidedAtEpochMillis: Long
)

data class StockRequestRecord(
    val stockRequestId: Long,
    val requestReference: String,
    val requestedByUserId: Long,
    val requestedByName: String,
    val departmentId: Long,
    val departmentName: String,
    val linkedMaintenanceRequestId: Long?,
    val linkedMaintenanceReference: String?,
    val purpose: String,
    val urgency: StockRequestUrgency,
    val status: StockRequestStatus,
    val requiredByEpochDay: Long?,
    val requestedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val items: List<StockRequestItemRecord>,
    val approvals: List<StockApprovalRecord>
) {
    val allLinesAvailableForIssue: Boolean
        get() = items.isNotEmpty() && items.all { it.hasSufficientStock }
}

data class ProcurementReorderRecommendation(
    val itemId: Long,
    val itemCode: String,
    val itemName: String,
    val categoryName: String,
    val departmentName: String,
    val storageLocationName: String,
    val unitOfMeasurement: String,
    val currentQuantityOnHand: Double,
    val minimumLevel: Double,
    val reorderPoint: Double,
    val targetMaxLevel: Double,
    val recommendedOrderQuantity: Double,
    val unitCostCents: Long,
    val estimatedReplenishmentCostCents: Long,
    val severity: ReorderAlertSeverity,
    val preferredSupplierName: String?,
    val preferredSupplierCode: String?,
    val preferredSupplierPhone: String?,
    val leadTimeDays: Int,
    val autoFlaggedForProcurement: Boolean,
    val batch16HandoffStatus: String = "READY_FOR_BATCH16_REQUISITION"
)

data class InventoryDashboardSummary(
    val totalItems: Int = 0,
    val availableItems: Int = 0,
    val lowStockItems: Int = 0,
    val outOfStockItems: Int = 0,
    val discontinuedItems: Int = 0,
    val totalUnitsOnHand: Double = 0.0,
    val totalStockValuationCents: Long = 0L,
    val pendingStockRequestsCount: Int = 0,
    val awaitingSupervisorReviewCount: Int = 0,
    val awaitingStoresProcessingCount: Int = 0,
    val recentMovementsCount: Int = 0,
    val reorderAlertsCount: Int = 0
)

data class InventoryProcurementPrepSummary(
    val totalAlertItems: Int = 0,
    val outOfStockCount: Int = 0,
    val lowStockCount: Int = 0,
    val totalEstimatedReplenishmentCostCents: Long = 0L,
    val recommendations: List<ProcurementReorderRecommendation> = emptyList()
)

data class SaveInventoryItemInput(
    val itemId: Long? = null,
    val itemCode: String,
    val name: String,
    val description: String,
    val categoryId: Long,
    val unitOfMeasurement: String,
    val initialOrCurrentQuantity: Double,
    val reorderLevel: Double,
    val targetMaxLevel: Double,
    val unitCostCents: Long,
    val storageLocationId: Long,
    val departmentId: Long,
    val markDiscontinued: Boolean = false
)

data class RecordStockMovementInput(
    val itemId: Long,
    val movementType: StockMovementType,
    val quantity: Double,
    val movementReference: String? = null,
    val movementDateEpochDay: Long = LocalDate.now().toEpochDay(),
    val destinationLocationId: Long? = null,
    val linkedMaintenanceRequestId: Long? = null,
    val reason: String,
    val notes: String? = null
)

data class StockRequestLineInput(
    val itemId: Long,
    val requestedQuantity: Double,
    val notes: String? = null
)

data class SubmitStockRequestInput(
    val departmentId: Long,
    val linkedMaintenanceRequestId: Long? = null,
    val purpose: String,
    val urgency: StockRequestUrgency = StockRequestUrgency.NORMAL,
    val requiredByEpochDay: Long? = null,
    val lines: List<StockRequestLineInput>
)

data class UpdateReorderLevelInput(
    val itemId: Long,
    val minimumLevel: Double,
    val reorderPoint: Double,
    val targetMaxLevel: Double,
    val recommendedReorderQty: Double,
    val leadTimeDays: Int,
    val autoFlagForProcurement: Boolean
)

data class AddSupplierLinkInput(
    val itemId: Long,
    val supplierCode: String,
    val supplierName: String,
    val supplierSku: String? = null,
    val contactPhone: String,
    val contactEmail: String? = null,
    val quotedUnitCostCents: Long,
    val leadTimeDays: Int = 7,
    val isPreferred: Boolean = true
)

sealed interface InventoryActionResult {
    data class Success(
        val message: String,
        val recordId: Long = 0L
    ) : InventoryActionResult

    data class Failure(
        val message: String
    ) : InventoryActionResult
}

object InventoryPolicy {

    private val VIEW_INVENTORY_ROLES = UserRoleType.entries
        .filter { it.isEmployeeRole && it != UserRoleType.SYSTEM_ADMINISTRATOR }
        .toSet()

    private val MANAGE_REGISTER_ROLES = setOf(
        UserRoleType.STORES_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER
    )

    private val RECORD_MOVEMENT_ROLES = setOf(
        UserRoleType.STORES_OFFICER,
        UserRoleType.ADMINISTRATOR
    )

    private val SUBMIT_STOCK_REQUEST_ROLES = setOf(
        UserRoleType.TECHNICIAN,
        UserRoleType.SUPERVISOR,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.FLEET_OFFICER,
        UserRoleType.BOOKING_OFFICER,
        UserRoleType.STORES_OFFICER
    )

    private val SUPERVISOR_REVIEW_ROLES = setOf(
        UserRoleType.SUPERVISOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.ADMINISTRATOR
    )

    private val STORES_ISSUE_ROLES = setOf(
        UserRoleType.STORES_OFFICER,
        UserRoleType.ADMINISTRATOR
    )

    private val PROCUREMENT_PREP_VIEW_ROLES = setOf(
        UserRoleType.STORES_OFFICER,
        UserRoleType.PROCUREMENT_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.AUDITOR
    )

    private val PROCUREMENT_PREP_CONFIG_ROLES = setOf(
        UserRoleType.STORES_OFFICER,
        UserRoleType.PROCUREMENT_OFFICER,
        UserRoleType.ADMINISTRATOR
    )

    fun canViewInventory(roles: Set<UserRoleType>): Boolean =
        roles.any { it in VIEW_INVENTORY_ROLES }

    fun canManageInventoryRegister(roles: Set<UserRoleType>): Boolean =
        roles.any { it in MANAGE_REGISTER_ROLES }

    fun canRecordStockMovements(roles: Set<UserRoleType>): Boolean =
        roles.any { it in RECORD_MOVEMENT_ROLES }

    fun canSubmitStockRequest(roles: Set<UserRoleType>): Boolean =
        roles.any { it in SUBMIT_STOCK_REQUEST_ROLES }

    fun canSupervisorReviewStockRequest(roles: Set<UserRoleType>): Boolean =
        roles.any { it in SUPERVISOR_REVIEW_ROLES }

    fun canStoresProcessStockRequest(roles: Set<UserRoleType>): Boolean =
        roles.any { it in STORES_ISSUE_ROLES }

    fun canViewProcurementPreparation(roles: Set<UserRoleType>): Boolean =
        roles.any { it in PROCUREMENT_PREP_VIEW_ROLES }

    fun canConfigureReorderLevels(roles: Set<UserRoleType>): Boolean =
        roles.any { it in PROCUREMENT_PREP_CONFIG_ROLES }

    fun deriveItemStatus(
        isDiscontinued: Boolean,
        quantityOnHand: Double,
        reorderLevel: Double
    ): InventoryItemStatus = when {
        isDiscontinued -> InventoryItemStatus.DISCONTINUED
        quantityOnHand <= 0.0 -> InventoryItemStatus.OUT_OF_STOCK
        quantityOnHand <= reorderLevel -> InventoryItemStatus.LOW_STOCK
        else -> InventoryItemStatus.ACTIVE
    }

    fun deriveAlertSeverity(
        status: InventoryItemStatus,
        quantityOnHand: Double,
        reorderPoint: Double
    ): ReorderAlertSeverity = when {
        status == InventoryItemStatus.DISCONTINUED -> ReorderAlertSeverity.HEALTHY
        quantityOnHand <= 0.0 -> ReorderAlertSeverity.OUT_OF_STOCK
        quantityOnHand <= reorderPoint -> ReorderAlertSeverity.LOW_STOCK
        else -> ReorderAlertSeverity.HEALTHY
    }

    /**
     * Computes resulting stock balance for a movement type, or returns null when invalid
     * (e.g., non-positive quantity or insufficient stock causing negative inventory).
     */
    fun computeNextBalance(
        currentQuantity: Double,
        movementType: StockMovementType,
        movementQuantity: Double
    ): Double? {
        if (movementQuantity <= 0.0 || movementQuantity.isNaN() || movementQuantity.isInfinite()) {
            return null
        }
        return when (movementType.directionSign) {
            1 -> currentQuantity + movementQuantity
            -1 -> {
                val candidate = currentQuantity - movementQuantity
                if (candidate < -1e-6) null else maxOf(0.0, candidate)
            }
            0 -> if (movementQuantity <= currentQuantity + 1e-6) currentQuantity else null
            else -> null
        }
    }

    fun computeRecommendedOrderQuantity(
        quantityOnHand: Double,
        reorderPoint: Double,
        targetMaxLevel: Double,
        configuredRecommendedQty: Double
    ): Double {
        if (quantityOnHand > reorderPoint) return 0.0
        val shortfallToTarget = (targetMaxLevel - quantityOnHand).coerceAtLeast(0.0)
        return maxOf(shortfallToTarget, configuredRecommendedQty).coerceAtLeast(1.0)
    }

    fun formatCurrencyCents(cents: Long): String {
        val rands = cents / 100.0
        return String.format(Locale.US, "R %.2f", rands)
    }

    fun formatQuantity(qty: Double, unit: String): String {
        val formattedNum = if (kotlin.math.abs(qty - qty.toLong()) < 1e-4) {
            qty.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", qty)
        }
        return "$formattedNum $unit"
    }

    fun parseIsoDateEpochDay(raw: String?): Long? {
        val cleaned = raw?.trim().orEmpty()
        if (cleaned.isEmpty()) return null
        return try {
            LocalDate.parse(cleaned).toEpochDay()
        } catch (_: DateTimeParseException) {
            null
        }
    }
}
