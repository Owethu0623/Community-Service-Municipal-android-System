package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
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
import com.municipal.msmp.data.local.entity.UserEntity

data class SupplierWithDocumentsRelation(
    @Embedded val supplier: SupplierEntity,
    @Relation(
        parentColumn = "supplierId",
        entityColumn = "supplier_id"
    )
    val documents: List<SupplierDocumentEntity>
)

data class QuotationWithDetailsRelation(
    @Embedded val quotation: SupplierQuotationEntity,
    @Relation(
        parentColumn = "supplier_id",
        entityColumn = "supplierId"
    )
    val supplier: SupplierEntity?,
    @Relation(
        parentColumn = "quotationId",
        entityColumn = "quotation_id"
    )
    val items: List<QuotationItemEntity>,
    @Relation(
        parentColumn = "quotationId",
        entityColumn = "quotation_id"
    )
    val evaluations: List<QuotationEvaluationEntity>
)

data class GoodsReceiptWithItemsRelation(
    @Embedded val receipt: GoodsReceiptEntity,
    @Relation(
        parentColumn = "goodsReceiptId",
        entityColumn = "goods_receipt_id"
    )
    val items: List<GoodsReceiptItemEntity>
)

data class PurchaseOrderWithDetailsRelation(
    @Embedded val purchaseOrder: PurchaseOrderEntity,
    @Relation(
        parentColumn = "supplier_id",
        entityColumn = "supplierId"
    )
    val supplier: SupplierEntity?,
    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "purchaseOrderId",
        entityColumn = "purchase_order_id"
    )
    val items: List<PurchaseOrderItemEntity>,
    @Relation(
        entity = GoodsReceiptEntity::class,
        parentColumn = "purchaseOrderId",
        entityColumn = "purchase_order_id"
    )
    val goodsReceipts: List<GoodsReceiptWithItemsRelation>,
    @Relation(
        parentColumn = "purchaseOrderId",
        entityColumn = "purchase_order_id"
    )
    val approvals: List<ProcurementApprovalEntity>
)

data class ProcurementRequestWithDetailsRelation(
    @Embedded val request: ProcurementRequestEntity,
    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "requested_by_user_id",
        entityColumn = "userId"
    )
    val requester: UserEntity?,
    @Relation(
        parentColumn = "awarded_supplier_id",
        entityColumn = "supplierId"
    )
    val awardedSupplier: SupplierEntity?,
    @Relation(
        parentColumn = "procurementRequestId",
        entityColumn = "procurement_request_id"
    )
    val items: List<ProcurementRequestItemEntity>,
    @Relation(
        parentColumn = "procurementRequestId",
        entityColumn = "procurement_request_id"
    )
    val approvals: List<ProcurementApprovalEntity>,
    @Relation(
        entity = SupplierQuotationEntity::class,
        parentColumn = "procurementRequestId",
        entityColumn = "procurement_request_id"
    )
    val quotations: List<QuotationWithDetailsRelation>,
    @Relation(
        entity = PurchaseOrderEntity::class,
        parentColumn = "procurementRequestId",
        entityColumn = "procurement_request_id"
    )
    val purchaseOrders: List<PurchaseOrderWithDetailsRelation>,
    @Relation(
        parentColumn = "procurementRequestId",
        entityColumn = "procurement_request_id"
    )
    val statusHistory: List<ProcurementStatusHistoryEntity>
)
