package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcurementModelsTest {

    @Test
    fun procurementPolicy_enforcesRbacAndSensitiveSupplierBoundaries() {
        assertTrue(ProcurementPolicy.canAccessProcurementModule(setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canAccessProcurementModule(setOf(UserRoleType.AUDITOR.roleCode)))
        assertTrue(ProcurementPolicy.canAccessProcurementModule(setOf(UserRoleType.TECHNICIAN.roleCode)))
        assertFalse(ProcurementPolicy.canAccessProcurementModule(setOf(UserRoleType.CITIZEN.roleCode)))
        assertFalse(ProcurementPolicy.canAccessProcurementModule(setOf(UserRoleType.CANDIDATE.roleCode)))

        assertTrue(ProcurementPolicy.canManageSuppliers(setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canManageSuppliers(setOf(UserRoleType.ADMINISTRATOR.roleCode)))
        assertFalse(ProcurementPolicy.canManageSuppliers(setOf(UserRoleType.TECHNICIAN.roleCode)))
        assertFalse(ProcurementPolicy.canManageSuppliers(setOf(UserRoleType.AUDITOR.roleCode)))

        // Sensitive supplier fields (tax/VAT, registration, CSD, masked bank ref) restricted
        assertTrue(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.FINANCE_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.COMPLIANCE_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.AUDITOR.roleCode)))
        assertFalse(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.TECHNICIAN.roleCode)))
        assertFalse(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.SUPERVISOR.roleCode)))
        assertFalse(ProcurementPolicy.canViewSensitiveSupplierInfo(setOf(UserRoleType.STORES_OFFICER.roleCode)))

        assertTrue(ProcurementPolicy.canRecordGoodsReceipt(setOf(UserRoleType.STORES_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canRecordGoodsReceipt(setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode)))
        assertFalse(ProcurementPolicy.canRecordGoodsReceipt(setOf(UserRoleType.FINANCE_OFFICER.roleCode)))

        assertTrue(ProcurementPolicy.canPrepareFinanceHandoff(setOf(UserRoleType.FINANCE_OFFICER.roleCode)))
        assertTrue(ProcurementPolicy.canPrepareFinanceHandoff(setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode)))
        assertFalse(ProcurementPolicy.canPrepareFinanceHandoff(setOf(UserRoleType.TECHNICIAN.roleCode)))
    }

    @Test
    fun procurementPolicy_prohibitsSelfApprovalAwardAndPoAuthorisation() {
        val requesterId = 101L
        val independentApproverId = 202L

        assertTrue(ProcurementPolicy.isProhibitedSelfApproval(requesterId, requesterId))
        assertFalse(ProcurementPolicy.isProhibitedSelfApproval(independentApproverId, requesterId))

        assertFalse(
            ProcurementPolicy.canApproveProcurementRequest(
                roleCodes = setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode),
                actorUserId = requesterId,
                requesterUserId = requesterId
            )
        )
        assertTrue(
            ProcurementPolicy.canApproveProcurementRequest(
                roleCodes = setOf(UserRoleType.PROCUREMENT_OFFICER.roleCode),
                actorUserId = independentApproverId,
                requesterUserId = requesterId
            )
        )

        assertFalse(
            ProcurementPolicy.canAwardRequest(
                roleCodes = setOf(UserRoleType.ADMINISTRATOR.roleCode),
                actorUserId = requesterId,
                requesterUserId = requesterId
            )
        )
        assertTrue(
            ProcurementPolicy.canAwardRequest(
                roleCodes = setOf(UserRoleType.ADMINISTRATOR.roleCode),
                actorUserId = independentApproverId,
                requesterUserId = requesterId
            )
        )

        assertFalse(
            ProcurementPolicy.canAuthorisePurchaseOrder(
                roleCodes = setOf(UserRoleType.DEPARTMENT_MANAGER.roleCode),
                actorUserId = requesterId,
                requesterUserId = requesterId
            )
        )
        assertTrue(
            ProcurementPolicy.canAuthorisePurchaseOrder(
                roleCodes = setOf(UserRoleType.DEPARTMENT_MANAGER.roleCode),
                actorUserId = independentApproverId,
                requesterUserId = requesterId
            )
        )
    }

    @Test
    fun workflowTransitions_coverAllTwelveStatusesAndTerminalLock() {
        assertEquals(12, ProcurementWorkflowStatus.entries.size)

        assertTrue(
            ProcurementPolicy.isValidTransition(
                ProcurementWorkflowStatus.DRAFT,
                ProcurementWorkflowStatus.SUBMITTED
            )
        )
        assertTrue(
            ProcurementPolicy.isValidTransition(
                ProcurementWorkflowStatus.APPROVED,
                ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION
            )
        )
        assertTrue(
            ProcurementPolicy.isValidTransition(
                ProcurementWorkflowStatus.PARTIALLY_DELIVERED,
                ProcurementWorkflowStatus.COMPLETED
            )
        )
        assertFalse(
            ProcurementPolicy.isValidTransition(
                ProcurementWorkflowStatus.DRAFT,
                ProcurementWorkflowStatus.ORDERED
            )
        )
        assertTrue(ProcurementPolicy.allowedNextStatuses(ProcurementWorkflowStatus.COMPLETED).isEmpty())
        assertTrue(ProcurementPolicy.allowedNextStatuses(ProcurementWorkflowStatus.REJECTED).isEmpty())
        assertTrue(ProcurementPolicy.allowedNextStatuses(ProcurementWorkflowStatus.CANCELLED).isEmpty())
    }

    @Test
    fun calculateWeightedScore_appliesWeightsAndClampsRange() {
        // 80*0.40 + 90*0.25 + 70*0.20 + 60*0.15 = 32 + 22.5 + 14 + 9 = 77.5
        val score = ProcurementPolicy.calculateWeightedScore(
            priceScore = 80,
            complianceScore = 90,
            technicalQualityScore = 70,
            deliveryScore = 60
        )
        assertEquals(77.5, score, 0.001)

        val clamped = ProcurementPolicy.calculateWeightedScore(
            priceScore = 150,
            complianceScore = -10,
            technicalQualityScore = 100,
            deliveryScore = 100
        )
        // 100*0.40 + 0*0.25 + 100*0.20 + 100*0.15 = 75.0
        assertEquals(75.0, clamped, 0.001)
    }

    @Test
    fun supplierStatusAndPurchaseOrderItemCalculations_behaveAccurately() {
        assertTrue(SupplierStatus.ACTIVE.isEligibleForQuotationAndAward)
        assertFalse(SupplierStatus.PENDING_VERIFICATION.isEligibleForQuotationAndAward)
        assertFalse(SupplierStatus.SUSPENDED.isEligibleForQuotationAndAward)
        assertFalse(SupplierStatus.BLACKLISTED.isEligibleForQuotationAndAward)
        assertFalse(SupplierStatus.INACTIVE.isEligibleForQuotationAndAward)

        val item = PurchaseOrderItemSummary(
            poItemId = 1L,
            purchaseOrderId = 10L,
            inventoryItemId = 5L,
            description = "PVC Pipe 110mm",
            unitOfMeasurement = "units",
            orderedQuantity = 20.0,
            receivedAcceptedQuantity = 12.0,
            damagedQuantity = 2.0,
            missingQuantity = 6.0,
            unitPriceCents = 15_000L,
            lineTotalCents = 300_000L
        )
        assertEquals(8.0, item.remainingQuantity, 0.001)
        assertEquals(180_000L, item.acceptedValueCents)
    }
}
