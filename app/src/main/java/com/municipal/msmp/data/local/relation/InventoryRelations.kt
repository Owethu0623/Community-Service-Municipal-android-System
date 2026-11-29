package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.InventoryAuditEntity
import com.municipal.msmp.data.local.entity.InventoryCategoryEntity
import com.municipal.msmp.data.local.entity.InventoryItemEntity
import com.municipal.msmp.data.local.entity.InventoryLocationEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.StockApprovalEntity
import com.municipal.msmp.data.local.entity.StockMovementEntity
import com.municipal.msmp.data.local.entity.StockReorderLevelEntity
import com.municipal.msmp.data.local.entity.StockRequestEntity
import com.municipal.msmp.data.local.entity.StockRequestItemEntity
import com.municipal.msmp.data.local.entity.StockSupplierLinkEntity
import com.municipal.msmp.data.local.entity.UserEntity

data class InventoryItemWithDetails(
    @Embedded val item: InventoryItemEntity,

    @Relation(
        parentColumn = "category_id",
        entityColumn = "categoryId"
    )
    val category: InventoryCategoryEntity?,

    @Relation(
        parentColumn = "storage_location_id",
        entityColumn = "locationId"
    )
    val location: InventoryLocationEntity?,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,

    @Relation(
        parentColumn = "itemId",
        entityColumn = "item_id"
    )
    val reorderLevelConfig: StockReorderLevelEntity?,

    @Relation(
        parentColumn = "itemId",
        entityColumn = "item_id"
    )
    val supplierLinks: List<StockSupplierLinkEntity>,

    @Relation(
        parentColumn = "itemId",
        entityColumn = "item_id"
    )
    val movements: List<StockMovementEntity>,

    @Relation(
        parentColumn = "itemId",
        entityColumn = "item_id"
    )
    val audits: List<InventoryAuditEntity>
)

data class StockRequestWithDetails(
    @Embedded val request: StockRequestEntity,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,

    @Relation(
        parentColumn = "requested_by_user_id",
        entityColumn = "userId"
    )
    val requestedByUser: UserEntity?,

    @Relation(
        parentColumn = "linked_maintenance_request_id",
        entityColumn = "requestId"
    )
    val linkedMaintenanceRequest: MaintenanceRequestEntity?,

    @Relation(
        parentColumn = "stockRequestId",
        entityColumn = "stock_request_id"
    )
    val items: List<StockRequestItemEntity>,

    @Relation(
        parentColumn = "stockRequestId",
        entityColumn = "stock_request_id"
    )
    val approvals: List<StockApprovalEntity>
)
