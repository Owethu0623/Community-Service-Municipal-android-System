package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InventoryModelsTest {

    @Test
    fun inventoryPolicy_enforcesRoleAccessBoundaries() {
        assertTrue(InventoryPolicy.canViewInventory(setOf(UserRoleType.STORES_OFFICER)))
        assertTrue(InventoryPolicy.canViewInventory(setOf(UserRoleType.TECHNICIAN)))
        assertTrue(InventoryPolicy.canViewInventory(setOf(UserRoleType.SUPERVISOR)))
        assertFalse(InventoryPolicy.canViewInventory(setOf(UserRoleType.CITIZEN)))
        assertFalse(InventoryPolicy.canViewInventory(setOf(UserRoleType.CANDIDATE)))
        assertFalse(InventoryPolicy.canViewInventory(setOf(UserRoleType.SYSTEM_ADMINISTRATOR)))

        assertTrue(InventoryPolicy.canManageInventoryRegister(setOf(UserRoleType.STORES_OFFICER)))
        assertTrue(InventoryPolicy.canManageInventoryRegister(setOf(UserRoleType.ADMINISTRATOR)))
        assertTrue(InventoryPolicy.canManageInventoryRegister(setOf(UserRoleType.DEPARTMENT_MANAGER)))
        assertFalse(InventoryPolicy.canManageInventoryRegister(setOf(UserRoleType.TECHNICIAN)))

        assertTrue(InventoryPolicy.canRecordStockMovements(setOf(UserRoleType.STORES_OFFICER)))
        assertFalse(InventoryPolicy.canRecordStockMovements(setOf(UserRoleType.TECHNICIAN)))
        assertFalse(InventoryPolicy.canRecordStockMovements(setOf(UserRoleType.PROCUREMENT_OFFICER)))

        assertTrue(InventoryPolicy.canSubmitStockRequest(setOf(UserRoleType.TECHNICIAN)))
        assertTrue(InventoryPolicy.canSubmitStockRequest(setOf(UserRoleType.SUPERVISOR)))
        assertFalse(InventoryPolicy.canSubmitStockRequest(setOf(UserRoleType.CITIZEN)))

        assertTrue(InventoryPolicy.canSupervisorReviewStockRequest(setOf(UserRoleType.SUPERVISOR)))
        assertFalse(InventoryPolicy.canSupervisorReviewStockRequest(setOf(UserRoleType.TECHNICIAN)))

        assertTrue(InventoryPolicy.canStoresProcessStockRequest(setOf(UserRoleType.STORES_OFFICER)))
        assertFalse(InventoryPolicy.canStoresProcessStockRequest(setOf(UserRoleType.SUPERVISOR)))

        assertTrue(InventoryPolicy.canViewProcurementPreparation(setOf(UserRoleType.PROCUREMENT_OFFICER)))
        assertTrue(InventoryPolicy.canViewProcurementPreparation(setOf(UserRoleType.STORES_OFFICER)))
        assertTrue(InventoryPolicy.canConfigureReorderLevels(setOf(UserRoleType.PROCUREMENT_OFFICER)))
        assertFalse(InventoryPolicy.canConfigureReorderLevels(setOf(UserRoleType.TECHNICIAN)))
    }

    @Test
    fun deriveItemStatusAndAlertSeverity_classifyBalancesAccurately() {
        assertEquals(
            InventoryItemStatus.OUT_OF_STOCK,
            InventoryPolicy.deriveItemStatus(isDiscontinued = false, quantityOnHand = 0.0, reorderLevel = 10.0)
        )
        assertEquals(
            InventoryItemStatus.LOW_STOCK,
            InventoryPolicy.deriveItemStatus(isDiscontinued = false, quantityOnHand = 10.0, reorderLevel = 10.0)
        )
        assertEquals(
            InventoryItemStatus.ACTIVE,
            InventoryPolicy.deriveItemStatus(isDiscontinued = false, quantityOnHand = 10.5, reorderLevel = 10.0)
        )
        assertEquals(
            InventoryItemStatus.DISCONTINUED,
            InventoryPolicy.deriveItemStatus(isDiscontinued = true, quantityOnHand = 0.0, reorderLevel = 10.0)
        )

        assertEquals(
            ReorderAlertSeverity.OUT_OF_STOCK,
            InventoryPolicy.deriveAlertSeverity(InventoryItemStatus.OUT_OF_STOCK, 0.0, 10.0)
        )
        assertEquals(
            ReorderAlertSeverity.LOW_STOCK,
            InventoryPolicy.deriveAlertSeverity(InventoryItemStatus.LOW_STOCK, 8.0, 10.0)
        )
        assertEquals(
            ReorderAlertSeverity.HEALTHY,
            InventoryPolicy.deriveAlertSeverity(InventoryItemStatus.DISCONTINUED, 0.0, 10.0)
        )
    }

    @Test
    fun computeNextBalance_handlesAllMovementTypesAndBlocksNegativeOrZeroQuantities() {
        assertEquals(
            65.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.RECEIPT, 15.0)!!,
            0.0001
        )
        assertEquals(
            58.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.RETURN, 8.0)!!,
            0.0001
        )
        assertEquals(
            55.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.ADJUSTMENT_IN, 5.0)!!,
            0.0001
        )
        assertEquals(
            35.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.ISSUE, 15.0)!!,
            0.0001
        )
        assertEquals(
            42.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.ADJUSTMENT_OUT, 8.0)!!,
            0.0001
        )
        assertEquals(
            47.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.DAMAGED_LOST, 3.0)!!,
            0.0001
        )
        assertEquals(
            50.0,
            InventoryPolicy.computeNextBalance(50.0, StockMovementType.TRANSFER, 20.0)!!,
            0.0001
        )

        // Blocks insufficient stock and non-positive movements
        assertNull(InventoryPolicy.computeNextBalance(10.0, StockMovementType.ISSUE, 10.5))
        assertNull(InventoryPolicy.computeNextBalance(10.0, StockMovementType.DAMAGED_LOST, 12.0))
        assertNull(InventoryPolicy.computeNextBalance(10.0, StockMovementType.TRANSFER, 11.0))
        assertNull(InventoryPolicy.computeNextBalance(10.0, StockMovementType.RECEIPT, 0.0))
        assertNull(InventoryPolicy.computeNextBalance(10.0, StockMovementType.RECEIPT, -4.0))
    }

    @Test
    fun computeRecommendedOrderQuantity_respectsTargetMaxAndConfiguredMinimum() {
        assertEquals(
            0.0,
            InventoryPolicy.computeRecommendedOrderQuantity(
                quantityOnHand = 25.0,
                reorderPoint = 20.0,
                targetMaxLevel = 80.0,
                configuredRecommendedQty = 40.0
            ),
            0.0001
        )
        assertEquals(
            70.0,
            InventoryPolicy.computeRecommendedOrderQuantity(
                quantityOnHand = 10.0,
                reorderPoint = 20.0,
                targetMaxLevel = 80.0,
                configuredRecommendedQty = 40.0
            ),
            0.0001
        )
        assertEquals(
            50.0,
            InventoryPolicy.computeRecommendedOrderQuantity(
                quantityOnHand = 15.0,
                reorderPoint = 20.0,
                targetMaxLevel = 45.0,
                configuredRecommendedQty = 50.0
            ),
            0.0001
        )
    }
}
