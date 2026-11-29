package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AddSupplierLinkInput
import com.municipal.msmp.domain.model.InventoryActionResult
import com.municipal.msmp.domain.model.InventoryCategoryOption
import com.municipal.msmp.domain.model.InventoryDashboardSummary
import com.municipal.msmp.domain.model.InventoryDepartmentOption
import com.municipal.msmp.domain.model.InventoryEmployeeOption
import com.municipal.msmp.domain.model.InventoryItemDetail
import com.municipal.msmp.domain.model.InventoryItemSummary
import com.municipal.msmp.domain.model.InventoryLocationOption
import com.municipal.msmp.domain.model.InventoryMaintenanceRefOption
import com.municipal.msmp.domain.model.InventoryProcurementPrepSummary
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.SaveInventoryItemInput
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockMovementRecord
import com.municipal.msmp.domain.model.StockRequestRecord
import com.municipal.msmp.domain.model.SubmitStockRequestInput
import com.municipal.msmp.domain.model.UpdateReorderLevelInput
import kotlinx.coroutines.flow.Flow

interface InventoryRepository {

    suspend fun ensureSeeded()

    fun observeAllItems(): Flow<List<InventoryItemSummary>>

    fun observeItemDetail(itemId: Long): Flow<InventoryItemDetail?>

    fun observeDashboardSummary(): Flow<InventoryDashboardSummary>

    fun observeAllMovements(): Flow<List<StockMovementRecord>>

    fun observeAllStockRequests(): Flow<List<StockRequestRecord>>

    fun observeProcurementPreparation(): Flow<InventoryProcurementPrepSummary>

    fun observeActiveCategories(): Flow<List<InventoryCategoryOption>>

    fun observeActiveLocations(): Flow<List<InventoryLocationOption>>

    suspend fun getFormReferenceOptions(): Triple<List<InventoryDepartmentOption>, List<InventoryMaintenanceRefOption>, List<InventoryEmployeeOption>>

    suspend fun saveInventoryItem(
        actorUserId: Long,
        input: SaveInventoryItemInput
    ): InventoryActionResult

    suspend fun recordStockMovement(
        actorUserId: Long,
        input: RecordStockMovementInput
    ): InventoryActionResult

    suspend fun submitStockRequest(
        requesterUserId: Long,
        input: SubmitStockRequestInput
    ): InventoryActionResult

    suspend fun reviewStockRequestAsSupervisor(
        stockRequestId: Long,
        supervisorUserId: Long,
        decision: StockApprovalDecision,
        comments: String?
    ): InventoryActionResult

    suspend fun processStockRequestAsStores(
        stockRequestId: Long,
        storesUserId: Long,
        decision: StockApprovalDecision,
        issueImmediately: Boolean,
        approvedQuantities: Map<Long, Double> = emptyMap(),
        movementReferencePrefix: String? = null,
        comments: String? = null
    ): InventoryActionResult

    suspend fun issueApprovedStockRequest(
        stockRequestId: Long,
        storesUserId: Long,
        movementReferencePrefix: String? = null,
        notes: String? = null
    ): InventoryActionResult

    suspend fun updateReorderLevel(
        actorUserId: Long,
        input: UpdateReorderLevelInput
    ): InventoryActionResult

    suspend fun addSupplierLink(
        actorUserId: Long,
        input: AddSupplierLinkInput
    ): InventoryActionResult
}
