package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.InventoryCategoryEntity
import com.municipal.msmp.data.local.entity.InventoryItemEntity
import com.municipal.msmp.data.local.entity.InventoryLocationEntity
import com.municipal.msmp.data.local.entity.StockApprovalEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.StockReorderLevelEntity
import com.municipal.msmp.data.local.entity.StockRequestEntity
import com.municipal.msmp.data.local.entity.StockRequestItemEntity
import com.municipal.msmp.data.local.entity.StockSupplierLinkEntity
import com.municipal.msmp.data.local.relation.InventoryItemWithDetails
import com.municipal.msmp.data.local.relation.StockRequestWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    // Categories
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoryIgnore(category: InventoryCategoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategoriesIgnore(categories: List<InventoryCategoryEntity>): List<Long>

    @Query("SELECT * FROM inventory_categories WHERE is_active = 1 ORDER BY display_order ASC, name ASC")
    fun observeActiveCategories(): Flow<List<InventoryCategoryEntity>>

    @Query("SELECT * FROM inventory_categories ORDER BY display_order ASC, name ASC")
    suspend fun getAllCategories(): List<InventoryCategoryEntity>

    @Query("SELECT * FROM inventory_categories WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getCategoryById(categoryId: Long): InventoryCategoryEntity?

    @Query("SELECT * FROM inventory_categories WHERE LOWER(category_code) = LOWER(:code) LIMIT 1")
    suspend fun getCategoryByCode(code: String): InventoryCategoryEntity?

    // Locations
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLocationIgnore(location: InventoryLocationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLocationsIgnore(locations: List<InventoryLocationEntity>): List<Long>

    @Query("SELECT * FROM inventory_locations WHERE is_active = 1 ORDER BY location_code ASC")
    fun observeActiveLocations(): Flow<List<InventoryLocationEntity>>

    @Query("SELECT * FROM inventory_locations ORDER BY location_code ASC")
    suspend fun getAllLocations(): List<InventoryLocationEntity>

    @Query("SELECT * FROM inventory_locations WHERE locationId = :locationId LIMIT 1")
    suspend fun getLocationById(locationId: Long): InventoryLocationEntity?

    @Query("SELECT * FROM inventory_locations WHERE LOWER(location_code) = LOWER(:code) LIMIT 1")
    suspend fun getLocationByCode(code: String): InventoryLocationEntity?

    // Inventory Items
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItemIgnore(item: InventoryItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertItemStrict(item: InventoryItemEntity): Long

    @Update
    suspend fun updateItem(item: InventoryItemEntity): Int

    @Query("SELECT COUNT(*) FROM inventory_items")
    suspend fun countItems(): Int

    @Query("SELECT MAX(itemId) FROM inventory_items")
    suspend fun getMaxItemId(): Long?

    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getItemById(itemId: Long): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items WHERE LOWER(item_code) = LOWER(:itemCode) LIMIT 1")
    suspend fun getItemByCode(itemCode: String): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items ORDER BY item_code ASC")
    suspend fun getAllItems(): List<InventoryItemEntity>

    @Transaction
    @Query("SELECT * FROM inventory_items ORDER BY item_code ASC")
    fun observeAllItemsWithDetails(): Flow<List<InventoryItemWithDetails>>

    @Transaction
    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId LIMIT 1")
    fun observeItemWithDetailsById(itemId: Long): Flow<InventoryItemWithDetails?>

    @Transaction
    @Query("SELECT * FROM inventory_items WHERE itemId = :itemId LIMIT 1")
    suspend fun getItemWithDetailsById(itemId: Long): InventoryItemWithDetails?

    // Stock Movements
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMovementStrict(movement: StockMovementEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMovementIgnore(movement: StockMovementEntity): Long

    @Query("SELECT * FROM stock_movements WHERE LOWER(movement_reference) = LOWER(:reference) LIMIT 1")
    suspend fun getMovementByReference(reference: String): StockMovementEntity?

    @Query("SELECT MAX(movementId) FROM stock_movements")
    suspend fun getMaxMovementId(): Long?

    @Query("SELECT * FROM stock_movements ORDER BY recorded_at_epoch_millis DESC, movementId DESC")
    fun observeAllMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements WHERE item_id = :itemId ORDER BY recorded_at_epoch_millis DESC, movementId DESC")
    suspend fun getMovementsForItem(itemId: Long): List<StockMovementEntity>

    @Query("SELECT * FROM stock_movements WHERE linked_maintenance_request_id = :maintenanceRequestId ORDER BY recorded_at_epoch_millis DESC")
    suspend fun getMovementsForMaintenanceRequest(maintenanceRequestId: Long): List<StockMovementEntity>

    // Stock Requests & Items & Approvals
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStockRequestStrict(request: StockRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStockRequestIgnore(request: StockRequestEntity): Long

    @Update
    suspend fun updateStockRequest(request: StockRequestEntity): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStockRequestItemStrict(item: StockRequestItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStockRequestItemIgnore(item: StockRequestItemEntity): Long

    @Update
    suspend fun updateStockRequestItem(item: StockRequestItemEntity): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStockApprovalStrict(approval: StockApprovalEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStockApprovalIgnore(approval: StockApprovalEntity): Long

    @Query("SELECT * FROM stock_requests WHERE stockRequestId = :stockRequestId LIMIT 1")
    suspend fun getStockRequestById(stockRequestId: Long): StockRequestEntity?

    @Query("SELECT * FROM stock_requests WHERE LOWER(request_reference) = LOWER(:reference) LIMIT 1")
    suspend fun getStockRequestByReference(reference: String): StockRequestEntity?

    @Query("SELECT MAX(stockRequestId) FROM stock_requests")
    suspend fun getMaxStockRequestId(): Long?

    @Query("SELECT * FROM stock_request_items WHERE stock_request_id = :stockRequestId ORDER BY requestItemId ASC")
    suspend fun getItemsForStockRequest(stockRequestId: Long): List<StockRequestItemEntity>

    @Transaction
    @Query("SELECT * FROM stock_requests ORDER BY requested_at_epoch_millis DESC, stockRequestId DESC")
    fun observeAllStockRequestsWithDetails(): Flow<List<StockRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM stock_requests WHERE stockRequestId = :stockRequestId LIMIT 1")
    suspend fun getStockRequestWithDetailsById(stockRequestId: Long): StockRequestWithDetails?

    // Reorder Levels & Supplier Links
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertReorderLevelIgnore(level: StockReorderLevelEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReorderLevel(level: StockReorderLevelEntity): Long

    @Query("SELECT * FROM stock_reorder_levels WHERE item_id = :itemId LIMIT 1")
    suspend fun getReorderLevelForItem(itemId: Long): StockReorderLevelEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSupplierLinkIgnore(link: StockSupplierLinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplierLinkStrict(link: StockSupplierLinkEntity): Long

    @Update
    suspend fun updateSupplierLink(link: StockSupplierLinkEntity): Int

    @Query("SELECT * FROM stock_supplier_links WHERE item_id = :itemId ORDER BY is_preferred DESC, quoted_unit_cost_cents ASC")
    suspend fun getSupplierLinksForItem(itemId: Long): List<StockSupplierLinkEntity>

    // Audits
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAuditStrict(audit: InventoryAuditEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAuditIgnore(audit: InventoryAuditEntity): Long

    @Query("SELECT * FROM inventory_audits ORDER BY created_at_epoch_millis DESC, auditId DESC")
    fun observeAllAudits(): Flow<List<InventoryAuditEntity>>

    @Query("SELECT * FROM inventory_audits WHERE item_id = :itemId ORDER BY created_at_epoch_millis DESC, auditId DESC")
    suspend fun getAuditsForItem(itemId: Long): List<InventoryAuditEntity>
}
