package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.GoodsReceiptEntity
import com.municipal.msmp.data.local.entity.GoodsReceiptItemEntity
import com.municipal.msmp.data.local.entity.ProcurementApprovalEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestEntity
import com.municipal.msmp.data.local.entity.ProcurementRequestItemEntity
import com.municipal.msmp.data.local.entity.ProcurementStatusHistoryEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderEntity
import com.municipal.msmp.data.local.entity.PurchaseOrderItemEntity
import com.municipal.msmp.data.local.entity.QuotationEvaluationEntity
import com.municipal.msmp.data.local.entity.QuotationItemEntity
import com.municipal.msmp.data.local.entity.SupplierDocumentEntity
import com.municipal.msmp.data.local.entity.SupplierEntity
import com.municipal.msmp.data.local.entity.SupplierQuotationEntity
import com.municipal.msmp.data.local.relation.ProcurementRequestWithDetailsRelation
import com.municipal.msmp.data.local.relation.PurchaseOrderWithDetailsRelation
import com.municipal.msmp.data.local.relation.QuotationWithDetailsRelation
import com.municipal.msmp.data.local.relation.SupplierWithDocumentsRelation
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcurementDao {

    // Suppliers & Documents
    @Transaction
    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    fun observeAllSuppliersWithDocuments(): Flow<List<SupplierWithDocumentsRelation>>

    @Transaction
    @Query("SELECT * FROM suppliers WHERE supplierId = :supplierId LIMIT 1")
    fun observeSupplierWithDocuments(supplierId: Long): Flow<SupplierWithDocumentsRelation?>

    @Transaction
    @Query("SELECT * FROM suppliers WHERE supplierId = :supplierId LIMIT 1")
    suspend fun getSupplierWithDocumentsById(supplierId: Long): SupplierWithDocumentsRelation?

    @Query("SELECT * FROM suppliers WHERE supplierId = :supplierId LIMIT 1")
    suspend fun getSupplierById(supplierId: Long): SupplierEntity?

    @Query("SELECT * FROM suppliers WHERE supplier_code = :supplierCode LIMIT 1")
    suspend fun getSupplierByCode(supplierCode: String): SupplierEntity?

    @Query("SELECT COUNT(*) FROM suppliers")
    suspend fun getSupplierCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplierStrict(entity: SupplierEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSupplierIgnore(entity: SupplierEntity): Long

    @Update
    suspend fun updateSupplier(entity: SupplierEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSupplierDocumentStrict(entity: SupplierDocumentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSupplierDocumentIgnore(entity: SupplierDocumentEntity): Long

    @Query("UPDATE supplier_documents SET is_verified = :isVerified WHERE documentId = :documentId")
    suspend fun updateSupplierDocumentVerified(documentId: Long, isVerified: Boolean)

    // Procurement Requests & Items
    @Transaction
    @Query("SELECT * FROM procurement_requests ORDER BY updated_at_epoch_millis DESC, procurementRequestId DESC")
    fun observeAllRequestsWithDetails(): Flow<List<ProcurementRequestWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM procurement_requests WHERE procurementRequestId = :requestId LIMIT 1")
    fun observeRequestWithDetails(requestId: Long): Flow<ProcurementRequestWithDetailsRelation?>

    @Transaction
    @Query("SELECT * FROM procurement_requests WHERE procurementRequestId = :requestId LIMIT 1")
    suspend fun getRequestWithDetailsById(requestId: Long): ProcurementRequestWithDetailsRelation?

    @Query("SELECT * FROM procurement_requests WHERE procurementRequestId = :requestId LIMIT 1")
    suspend fun getRequestById(requestId: Long): ProcurementRequestEntity?

    @Query("SELECT * FROM procurement_requests WHERE request_reference = :reference LIMIT 1")
    suspend fun getRequestByReference(reference: String): ProcurementRequestEntity?

    @Query("SELECT MAX(procurementRequestId) FROM procurement_requests")
    suspend fun getMaxRequestId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRequestStrict(entity: ProcurementRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRequestIgnore(entity: ProcurementRequestEntity): Long

    @Update
    suspend fun updateRequest(entity: ProcurementRequestEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRequestItemsStrict(items: List<ProcurementRequestItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRequestItemIgnore(item: ProcurementRequestItemEntity): Long

    @Query("DELETE FROM procurement_request_items WHERE procurement_request_id = :requestId")
    suspend fun deleteRequestItemsForRequest(requestId: Long)

    @Query("SELECT * FROM procurement_request_items WHERE procurement_request_id = :requestId ORDER BY requestItemId ASC")
    suspend fun getRequestItemsForRequest(requestId: Long): List<ProcurementRequestItemEntity>

    // Approvals & Status History
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertApprovalStrict(entity: ProcurementApprovalEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertApprovalIgnore(entity: ProcurementApprovalEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistoryStrict(entity: ProcurementStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStatusHistoryIgnore(entity: ProcurementStatusHistoryEntity): Long

    // Quotations, Items & Evaluations
    @Transaction
    @Query("SELECT * FROM supplier_quotations WHERE procurement_request_id = :requestId ORDER BY received_at_epoch_millis DESC")
    suspend fun getQuotationsWithDetailsForRequest(requestId: Long): List<QuotationWithDetailsRelation>

    @Query("SELECT * FROM supplier_quotations WHERE quotationId = :quotationId LIMIT 1")
    suspend fun getQuotationById(quotationId: Long): SupplierQuotationEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuotationStrict(entity: SupplierQuotationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuotationIgnore(entity: SupplierQuotationEntity): Long

    @Update
    suspend fun updateQuotation(entity: SupplierQuotationEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuotationItemsStrict(items: List<QuotationItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuotationItemIgnore(item: QuotationItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertQuotationEvaluationStrict(entity: QuotationEvaluationEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuotationEvaluationIgnore(entity: QuotationEvaluationEntity): Long

    @Query("SELECT * FROM quotation_evaluations WHERE procurement_request_id = :requestId ORDER BY total_weighted_score DESC")
    suspend fun getEvaluationsForRequest(requestId: Long): List<QuotationEvaluationEntity>

    @Query("UPDATE quotation_evaluations SET is_recommended_award = 0 WHERE procurement_request_id = :requestId")
    suspend fun clearRecommendedAwardsForRequest(requestId: Long)

    // Purchase Orders & Items
    @Transaction
    @Query("SELECT * FROM purchase_orders ORDER BY created_at_epoch_millis DESC, purchaseOrderId DESC")
    fun observeAllPurchaseOrdersWithDetails(): Flow<List<PurchaseOrderWithDetailsRelation>>

    @Transaction
    @Query("SELECT * FROM purchase_orders WHERE purchaseOrderId = :purchaseOrderId LIMIT 1")
    fun observePurchaseOrderWithDetails(purchaseOrderId: Long): Flow<PurchaseOrderWithDetailsRelation?>

    @Transaction
    @Query("SELECT * FROM purchase_orders WHERE purchaseOrderId = :purchaseOrderId LIMIT 1")
    suspend fun getPurchaseOrderWithDetailsById(purchaseOrderId: Long): PurchaseOrderWithDetailsRelation?

    @Query("SELECT * FROM purchase_orders WHERE purchaseOrderId = :purchaseOrderId LIMIT 1")
    suspend fun getPurchaseOrderById(purchaseOrderId: Long): PurchaseOrderEntity?

    @Query("SELECT * FROM purchase_orders WHERE po_number = :poNumber LIMIT 1")
    suspend fun getPurchaseOrderByNumber(poNumber: String): PurchaseOrderEntity?

    @Query("SELECT MAX(purchaseOrderId) FROM purchase_orders")
    suspend fun getMaxPurchaseOrderId(): Long?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPurchaseOrderStrict(entity: PurchaseOrderEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPurchaseOrderIgnore(entity: PurchaseOrderEntity): Long

    @Update
    suspend fun updatePurchaseOrder(entity: PurchaseOrderEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPurchaseOrderItemsStrict(items: List<PurchaseOrderItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPurchaseOrderItemIgnore(item: PurchaseOrderItemEntity): Long

    @Query("SELECT * FROM purchase_order_items WHERE purchase_order_id = :purchaseOrderId ORDER BY poItemId ASC")
    suspend fun getPurchaseOrderItems(purchaseOrderId: Long): List<PurchaseOrderItemEntity>

    @Update
    suspend fun updatePurchaseOrderItem(item: PurchaseOrderItemEntity)

    // Goods Receipts
    @Query("SELECT MAX(goodsReceiptId) FROM goods_receipts")
    suspend fun getMaxGoodsReceiptId(): Long?

    @Query("SELECT * FROM goods_receipts WHERE receipt_reference = :receiptReference LIMIT 1")
    suspend fun getGoodsReceiptByReference(receiptReference: String): GoodsReceiptEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGoodsReceiptStrict(entity: GoodsReceiptEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGoodsReceiptIgnore(entity: GoodsReceiptEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertGoodsReceiptItemsStrict(items: List<GoodsReceiptItemEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGoodsReceiptItemIgnore(item: GoodsReceiptItemEntity): Long

    @Query("UPDATE goods_receipts SET inventory_updated_count = :inventoryUpdatedCount WHERE goodsReceiptId = :goodsReceiptId")
    suspend fun updateGoodsReceiptInventoryCount(goodsReceiptId: Long, inventoryUpdatedCount: Int)
}
