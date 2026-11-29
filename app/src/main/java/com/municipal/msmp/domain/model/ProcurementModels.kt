package com.municipal.msmp.domain.model

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

enum class SupplierStatus(val code: String, val displayLabel: String) {
    PENDING_VERIFICATION("PENDING_VERIFICATION", "Pending Verification"),
    ACTIVE("ACTIVE", "Active & Approved"),
    SUSPENDED("SUSPENDED", "Suspended"),
    BLACKLISTED("BLACKLISTED", "Blacklisted"),
    INACTIVE("INACTIVE", "Inactive");

    val isEligibleForQuotationAndAward: Boolean
        get() = this == ACTIVE

    companion object {
        fun fromCode(code: String?): SupplierStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING_VERIFICATION
    }
}

enum class SupplierDocumentType(val code: String, val displayLabel: String) {
    TAX_CLEARANCE("TAX_CLEARANCE", "SARS Tax Clearance / PIN"),
    CIPC_REG("CIPC_REG", "CIPC Company Registration"),
    CSD_REPORT("CSD_REPORT", "National Treasury CSD Report"),
    BBBEE_CERT("BBBEE_CERT", "B-BBEE Certificate / Affidavit"),
    INSURANCE("INSURANCE", "Public Liability / COIDA"),
    OTHER("OTHER", "Other Compliance Document");

    companion object {
        fun fromCode(code: String?): SupplierDocumentType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class ProcurementWorkflowStatus(val code: String, val displayLabel: String) {
    DRAFT("DRAFT", "Draft"),
    SUBMITTED("SUBMITTED", "Submitted"),
    UNDER_REVIEW("UNDER_REVIEW", "Under Review"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected"),
    REQUEST_FOR_QUOTATION("REQUEST_FOR_QUOTATION", "Request for Quotation (RFQ)"),
    EVALUATION("EVALUATION", "Quotation Evaluation"),
    AWARDED("AWARDED", "Awarded"),
    ORDERED("ORDERED", "Ordered (PO Issued)"),
    PARTIALLY_DELIVERED("PARTIALLY_DELIVERED", "Partially Delivered"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    val isTerminal: Boolean
        get() = this == REJECTED || this == COMPLETED || this == CANCELLED

    val isOpenPipeline: Boolean
        get() = !isTerminal

    companion object {
        fun fromCode(code: String?): ProcurementWorkflowStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DRAFT
    }
}

enum class ProcurementApprovalStage(val code: String, val displayLabel: String) {
    DEPARTMENT_REVIEW("DEPARTMENT_REVIEW", "Departmental Review"),
    FINANCE_BUDGET_CHECK("FINANCE_BUDGET_CHECK", "Finance / Budget Verification"),
    AWARD_AUTHORISATION("AWARD_AUTHORISATION", "Award Authorisation"),
    PO_AUTHORISATION("PO_AUTHORISATION", "Purchase Order Authorisation");

    companion object {
        fun fromCode(code: String?): ProcurementApprovalStage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEPARTMENT_REVIEW
    }
}

enum class ApprovalDecision(val code: String, val displayLabel: String) {
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected"),
    RETURNED("RETURNED", "Returned for Clarification");

    companion object {
        fun fromCode(code: String?): ApprovalDecision =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: APPROVED
    }
}

enum class QuotationEvaluationStatus(val code: String, val displayLabel: String) {
    RECEIVED("RECEIVED", "Received"),
    SHORTLISTED("SHORTLISTED", "Shortlisted"),
    DISQUALIFIED("DISQUALIFIED", "Disqualified"),
    SELECTED("SELECTED", "Selected / Awarded");

    companion object {
        fun fromCode(code: String?): QuotationEvaluationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: RECEIVED
    }
}

enum class PurchaseOrderStatus(val code: String, val displayLabel: String) {
    DRAFT_PENDING_APPROVAL("DRAFT_PENDING_APPROVAL", "Pending PO Authorisation"),
    AUTHORISED("AUTHORISED", "Authorised"),
    ORDERED("ORDERED", "Ordered / Dispatched"),
    PARTIALLY_DELIVERED("PARTIALLY_DELIVERED", "Partially Delivered"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String?): PurchaseOrderStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DRAFT_PENDING_APPROVAL
    }
}

enum class FinanceHandoffStatus(val code: String, val displayLabel: String) {
    NOT_READY("NOT_READY", "Awaiting Accepted Delivery"),
    READY_FOR_PREP("READY_FOR_PREP", "Ready for Finance Prep"),
    PREPARED_FOR_FINANCE("PREPARED_FOR_FINANCE", "Prepared for Finance");

    companion object {
        fun fromCode(code: String?): FinanceHandoffStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: NOT_READY
    }
}

object ProcurementPolicy {
    const val WEIGHT_PRICE = 0.40
    const val WEIGHT_COMPLIANCE = 0.25
    const val WEIGHT_TECHNICAL = 0.20
    const val WEIGHT_DELIVERY = 0.15

    private val SUPPLIER_MANAGER_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode
    )

    private val SENSITIVE_SUPPLIER_VIEW_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.FINANCE_OFFICER.roleCode,
        UserRoleType.COMPLIANCE_OFFICER.roleCode,
        UserRoleType.AUDITOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode
    )

    private val REQUEST_SUBMITTER_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.STORES_OFFICER.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.PROJECT_MANAGER.roleCode,
        UserRoleType.FLEET_OFFICER.roleCode,
        UserRoleType.FINANCE_OFFICER.roleCode,
        UserRoleType.TECHNICIAN.roleCode,
        UserRoleType.HR_OFFICER.roleCode,
        UserRoleType.BOOKING_OFFICER.roleCode,
        UserRoleType.COMPLIANCE_OFFICER.roleCode
    )

    private val APPROVER_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.FINANCE_OFFICER.roleCode
    )

    private val EVALUATOR_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.FINANCE_OFFICER.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.COMPLIANCE_OFFICER.roleCode
    )

    private val AWARD_AND_PO_ROLES = setOf(
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode
    )

    private val GOODS_RECEIPT_ROLES = setOf(
        UserRoleType.STORES_OFFICER.roleCode,
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.SUPERVISOR.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode
    )

    private val FINANCE_HANDOFF_ROLES = setOf(
        UserRoleType.FINANCE_OFFICER.roleCode,
        UserRoleType.PROCUREMENT_OFFICER.roleCode,
        UserRoleType.ADMINISTRATOR.roleCode,
        UserRoleType.DEPARTMENT_MANAGER.roleCode
    )

    private val READ_ONLY_OVERSIGHT_ROLES = setOf(
        UserRoleType.AUDITOR.roleCode,
        UserRoleType.COMPLIANCE_OFFICER.roleCode
    )

    fun canAccessProcurementModule(roleCodes: Collection<String>): Boolean =
        roleCodes.any {
            it in REQUEST_SUBMITTER_ROLES ||
                it in SUPPLIER_MANAGER_ROLES ||
                it in SENSITIVE_SUPPLIER_VIEW_ROLES ||
                it in READ_ONLY_OVERSIGHT_ROLES
        }

    fun canManageSuppliers(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in SUPPLIER_MANAGER_ROLES }

    fun canViewSensitiveSupplierInfo(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in SENSITIVE_SUPPLIER_VIEW_ROLES }

    fun canSubmitProcurementRequest(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in REQUEST_SUBMITTER_ROLES }

    fun canApproveProcurementRequest(
        roleCodes: Collection<String>,
        actorUserId: Long,
        requesterUserId: Long
    ): Boolean = roleCodes.any { it in APPROVER_ROLES } && !isProhibitedSelfApproval(actorUserId, requesterUserId)

    fun isProhibitedSelfApproval(actorUserId: Long, requesterUserId: Long): Boolean =
        actorUserId > 0L && actorUserId == requesterUserId

    fun canManageRfqAndQuotations(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in AWARD_AND_PO_ROLES }

    fun canEvaluateQuotations(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in EVALUATOR_ROLES }

    fun canAwardRequest(
        roleCodes: Collection<String>,
        actorUserId: Long,
        requesterUserId: Long
    ): Boolean = roleCodes.any { it in AWARD_AND_PO_ROLES } && !isProhibitedSelfApproval(actorUserId, requesterUserId)

    fun canCreatePurchaseOrder(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in AWARD_AND_PO_ROLES }

    fun canAuthorisePurchaseOrder(
        roleCodes: Collection<String>,
        actorUserId: Long,
        requesterUserId: Long
    ): Boolean = roleCodes.any { it in APPROVER_ROLES } && !isProhibitedSelfApproval(actorUserId, requesterUserId)

    fun canRecordGoodsReceipt(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in GOODS_RECEIPT_ROLES }

    fun canPrepareFinanceHandoff(roleCodes: Collection<String>): Boolean =
        roleCodes.any { it in FINANCE_HANDOFF_ROLES }

    fun calculateWeightedScore(
        priceScore: Int,
        complianceScore: Int,
        technicalQualityScore: Int,
        deliveryScore: Int
    ): Double {
        val p = priceScore.coerceIn(0, 100)
        val c = complianceScore.coerceIn(0, 100)
        val t = technicalQualityScore.coerceIn(0, 100)
        val d = deliveryScore.coerceIn(0, 100)
        val raw = (p * WEIGHT_PRICE) + (c * WEIGHT_COMPLIANCE) + (t * WEIGHT_TECHNICAL) + (d * WEIGHT_DELIVERY)
        return (raw * 100.0).roundToLong() / 100.0
    }

    fun allowedNextStatuses(from: ProcurementWorkflowStatus): Set<ProcurementWorkflowStatus> = when (from) {
        ProcurementWorkflowStatus.DRAFT -> setOf(
            ProcurementWorkflowStatus.SUBMITTED,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.SUBMITTED -> setOf(
            ProcurementWorkflowStatus.UNDER_REVIEW,
            ProcurementWorkflowStatus.APPROVED,
            ProcurementWorkflowStatus.REJECTED,
            ProcurementWorkflowStatus.DRAFT,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.UNDER_REVIEW -> setOf(
            ProcurementWorkflowStatus.APPROVED,
            ProcurementWorkflowStatus.REJECTED,
            ProcurementWorkflowStatus.DRAFT,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.APPROVED -> setOf(
            ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION -> setOf(
            ProcurementWorkflowStatus.EVALUATION,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.EVALUATION -> setOf(
            ProcurementWorkflowStatus.AWARDED,
            ProcurementWorkflowStatus.REQUEST_FOR_QUOTATION,
            ProcurementWorkflowStatus.REJECTED,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.AWARDED -> setOf(
            ProcurementWorkflowStatus.ORDERED,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.ORDERED -> setOf(
            ProcurementWorkflowStatus.PARTIALLY_DELIVERED,
            ProcurementWorkflowStatus.COMPLETED,
            ProcurementWorkflowStatus.CANCELLED
        )
        ProcurementWorkflowStatus.PARTIALLY_DELIVERED -> setOf(
            ProcurementWorkflowStatus.PARTIALLY_DELIVERED,
            ProcurementWorkflowStatus.COMPLETED
        )
        ProcurementWorkflowStatus.REJECTED,
        ProcurementWorkflowStatus.COMPLETED,
        ProcurementWorkflowStatus.CANCELLED -> emptySet()
    }

    fun isValidTransition(from: ProcurementWorkflowStatus, to: ProcurementWorkflowStatus): Boolean =
        to in allowedNextStatuses(from)

    fun formatCurrencyCents(cents: Long): String {
        val bd = java.math.BigDecimal.valueOf(cents, 2)
        val fmt = NumberFormat.getCurrencyInstance(Locale("en", "ZA"))
        return fmt.format(bd).replace("ZAR", "R").replace("R ", "R ")
    }

    fun formatQuantity(qty: Double, unit: String): String {
        val text = if (qty % 1.0 == 0.0) qty.toLong().toString() else String.format(Locale.US, "%.2f", qty)
        return "$text $unit"
    }
}

data class ProcurementDashboardSummary(
    val totalSuppliers: Int = 0,
    val activeSuppliers: Int = 0,
    val pendingVerificationSuppliers: Int = 0,
    val restrictedSuppliersCount: Int = 0,
    val totalRequests: Int = 0,
    val pendingApprovalCount: Int = 0,
    val rfqAndEvaluationCount: Int = 0,
    val awardedAndOrderedCount: Int = 0,
    val partiallyDeliveredCount: Int = 0,
    val completedCount: Int = 0,
    val purchaseOrdersReadyForFinanceCount: Int = 0,
    val committedOrderValueCents: Long = 0L,
    val lowStockReorderAlertsCount: Int = 0
)

data class SupplierDocumentSummary(
    val documentId: Long,
    val supplierId: Long,
    val documentType: SupplierDocumentType,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val expiryEpochDay: Long?,
    val isVerified: Boolean,
    val isConfidential: Boolean,
    val uploadedAtEpochMillis: Long
)

data class SupplierSummary(
    val supplierId: Long,
    val supplierCode: String,
    val name: String,
    val category: String,
    val status: SupplierStatus,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val physicalAddress: String,
    val postalAddress: String?,
    val hasSensitiveAccess: Boolean,
    val registrationNumber: String?,
    val taxVatNumber: String?,
    val csdNumber: String?,
    val bbbeeLevel: String?,
    val bankReferenceMasked: String?,
    val complianceNotes: String?,
    val verifiedDocumentsCount: Int,
    val totalDocumentsCount: Int,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class SupplierDetailRecord(
    val summary: SupplierSummary,
    val documents: List<SupplierDocumentSummary>
)

data class ProcurementRequestItemSummary(
    val requestItemId: Long,
    val inventoryItemId: Long?,
    val itemCode: String?,
    val description: String,
    val unitOfMeasurement: String,
    val quantity: Double,
    val estimatedUnitCostCents: Long,
    val estimatedLineTotalCents: Long,
    val specifications: String?
)

data class ProcurementApprovalRecord(
    val approvalId: Long,
    val purchaseOrderId: Long?,
    val approvalStage: ProcurementApprovalStage,
    val decision: ApprovalDecision,
    val approverUserId: Long,
    val approverName: String,
    val approverRoleCode: String,
    val comments: String,
    val decidedAtEpochMillis: Long
)

data class QuotationItemRecord(
    val quotationItemId: Long,
    val requestItemId: Long?,
    val description: String,
    val quantity: Double,
    val unitPriceCents: Long,
    val lineTotalCents: Long,
    val notes: String?
)

data class QuotationEvaluationRecord(
    val evaluationId: Long,
    val quotationId: Long,
    val evaluatorUserId: Long,
    val evaluatorName: String,
    val priceScore: Int,
    val complianceScore: Int,
    val technicalQualityScore: Int,
    val deliveryScore: Int,
    val totalWeightedScore: Double,
    val weightsNote: String,
    val meetsMandatoryCompliance: Boolean,
    val evaluationNotes: String,
    val isRecommendedAward: Boolean,
    val evaluatedAtEpochMillis: Long
)

data class SupplierQuotationSummary(
    val quotationId: Long,
    val procurementRequestId: Long,
    val supplierId: Long,
    val supplierCode: String,
    val supplierName: String,
    val supplierStatus: SupplierStatus,
    val quotationReference: String,
    val quotedTotalCents: Long,
    val deliveryLeadDays: Int,
    val validUntilEpochDay: Long,
    val warrantyTerms: String?,
    val complianceNotes: String?,
    val documentFileName: String?,
    val relativeStoragePath: String?,
    val evaluationStatus: QuotationEvaluationStatus,
    val items: List<QuotationItemRecord>,
    val latestEvaluation: QuotationEvaluationRecord?,
    val receivedAtEpochMillis: Long
)

data class ProcurementStatusHistoryRecord(
    val historyId: Long,
    val purchaseOrderId: Long?,
    val previousStatus: String?,
    val newStatus: String,
    val changedByName: String,
    val changeReason: String,
    val changedAtEpochMillis: Long
)

data class PurchaseOrderItemSummary(
    val poItemId: Long,
    val purchaseOrderId: Long,
    val inventoryItemId: Long?,
    val description: String,
    val unitOfMeasurement: String,
    val orderedQuantity: Double,
    val receivedAcceptedQuantity: Double,
    val damagedQuantity: Double,
    val missingQuantity: Double,
    val unitPriceCents: Long,
    val lineTotalCents: Long
) {
    val remainingQuantity: Double
        get() = maxOf(0.0, orderedQuantity - receivedAcceptedQuantity)

    val acceptedValueCents: Long
        get() = (receivedAcceptedQuantity * unitPriceCents.toDouble()).roundToLong()
}

data class GoodsReceiptItemRecord(
    val goodsReceiptItemId: Long,
    val purchaseOrderItemId: Long,
    val inventoryItemId: Long?,
    val description: String,
    val receivedQuantity: Double,
    val acceptedQuantity: Double,
    val damagedQuantity: Double,
    val missingQuantity: Double,
    val unitCostCents: Long,
    val notes: String?
)

data class GoodsReceiptRecord(
    val goodsReceiptId: Long,
    val receiptReference: String,
    val purchaseOrderId: Long,
    val receivingOfficerName: String,
    val receivedDateEpochDay: Long,
    val deliveryNoteReference: String,
    val overallCondition: String,
    val notes: String,
    val evidenceFileName: String?,
    val evidenceRelativePath: String?,
    val inventoryUpdatedCount: Int,
    val items: List<GoodsReceiptItemRecord>,
    val recordedAtEpochMillis: Long
)

data class PurchaseOrderSummary(
    val purchaseOrderId: Long,
    val poNumber: String,
    val procurementRequestId: Long,
    val requestReference: String,
    val requestTitle: String,
    val requesterUserId: Long,
    val supplierId: Long,
    val supplierName: String,
    val supplierCode: String,
    val departmentName: String,
    val orderDateEpochDay: Long,
    val expectedDeliveryEpochDay: Long,
    val totalAmountCents: Long,
    val acceptedDeliveryValueCents: Long,
    val poStatus: PurchaseOrderStatus,
    val deliveryAddress: String,
    val paymentTerms: String,
    val notes: String?,
    val createdByName: String,
    val authorisedByName: String?,
    val authorisedAtEpochMillis: Long?,
    val supplierInvoiceNumber: String?,
    val supplierInvoiceAmountCents: Long?,
    val financeHandoffStatus: FinanceHandoffStatus,
    val financeAuditId: Long?,
    val financePreparedByName: String?,
    val financePreparedAtEpochMillis: Long?,
    val financeNotes: String?,
    val totalOrderedUnits: Double,
    val totalAcceptedUnits: Double,
    val isDemonstrationData: Boolean,
    val items: List<PurchaseOrderItemSummary>,
    val goodsReceipts: List<GoodsReceiptRecord>,
    val approvals: List<ProcurementApprovalRecord>
)

data class ProcurementRequestSummary(
    val procurementRequestId: Long,
    val requestReference: String,
    val departmentId: Long,
    val departmentName: String,
    val requestedByUserId: Long,
    val requesterName: String,
    val title: String,
    val description: String,
    val motivation: String,
    val requiredDateEpochDay: Long,
    val estimatedTotalCents: Long,
    val workflowStatus: ProcurementWorkflowStatus,
    val linkedReorderItemIdsCsv: String?,
    val awardedSupplierId: Long?,
    val awardedSupplierName: String?,
    val itemCount: Int,
    val quotationCount: Int,
    val purchaseOrderCount: Int,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class ProcurementRequestDetailRecord(
    val summary: ProcurementRequestSummary,
    val evidenceTitle: String?,
    val evidenceFileName: String?,
    val evidenceRelativePath: String?,
    val awardJustification: String?,
    val rejectionOrCancelReason: String?,
    val items: List<ProcurementRequestItemSummary>,
    val approvals: List<ProcurementApprovalRecord>,
    val quotations: List<SupplierQuotationSummary>,
    val purchaseOrders: List<PurchaseOrderSummary>,
    val statusHistory: List<ProcurementStatusHistoryRecord>
)

data class ProcurementDepartmentOption(
    val departmentId: Long,
    val name: String
)

data class ProcurementInventoryItemOption(
    val itemId: Long,
    val itemCode: String,
    val name: String,
    val unitOfMeasurement: String,
    val unitCostCents: Long,
    val quantityOnHand: Double,
    val reorderLevel: Double
)

data class ProcurementRequestItemInput(
    val inventoryItemId: Long? = null,
    val itemCode: String? = null,
    val description: String,
    val unitOfMeasurement: String,
    val quantity: Double,
    val estimatedUnitCostCents: Long,
    val specifications: String? = null
)

data class SupplierUpsertInput(
    val supplierId: Long? = null,
    val supplierCode: String,
    val name: String,
    val category: String,
    val status: SupplierStatus,
    val contactPerson: String,
    val phone: String,
    val email: String,
    val physicalAddress: String,
    val postalAddress: String? = null,
    val registrationNumber: String,
    val taxVatNumber: String,
    val csdNumber: String,
    val bbbeeLevel: String? = null,
    val bankReferenceMasked: String? = null,
    val complianceNotes: String? = null
)

data class GoodsReceiptLineInput(
    val purchaseOrderItemId: Long,
    val receivedQuantity: Double,
    val acceptedQuantity: Double,
    val damagedQuantity: Double,
    val missingQuantity: Double,
    val notes: String? = null
)
