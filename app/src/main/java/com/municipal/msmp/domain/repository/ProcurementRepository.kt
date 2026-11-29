package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementDashboardSummary
import com.municipal.msmp.domain.model.ProcurementDepartmentOption
import com.municipal.msmp.domain.model.ProcurementInventoryItemOption
import com.municipal.msmp.domain.model.ProcurementRequestDetailRecord
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementRequestSummary
import com.municipal.msmp.domain.model.PurchaseOrderSummary
import com.municipal.msmp.domain.model.SupplierDetailRecord
import com.municipal.msmp.domain.model.SupplierDocumentType
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierSummary
import com.municipal.msmp.domain.model.SupplierUpsertInput
import kotlinx.coroutines.flow.Flow

sealed interface ProcurementMutationResult<out T> {
    data class Success<T>(val data: T, val message: String) : ProcurementMutationResult<T>
    data class Failure(val message: String) : ProcurementMutationResult<Nothing>
}

interface ProcurementRepository {
    fun observeDashboardSummary(actor: AuthenticatedUser?): Flow<ProcurementDashboardSummary>
    fun observeSuppliers(actor: AuthenticatedUser?): Flow<List<SupplierSummary>>
    fun observeSupplierDetail(supplierId: Long, actor: AuthenticatedUser?): Flow<SupplierDetailRecord?>
    fun observeProcurementRequests(): Flow<List<ProcurementRequestSummary>>
    fun observeProcurementRequestDetail(requestId: Long): Flow<ProcurementRequestDetailRecord?>
    fun observePurchaseOrders(): Flow<List<PurchaseOrderSummary>>
    fun observePurchaseOrderDetail(purchaseOrderId: Long): Flow<PurchaseOrderSummary?>
    fun observeDepartmentOptions(): Flow<List<ProcurementDepartmentOption>>
    fun observeInventoryItemOptions(): Flow<List<ProcurementInventoryItemOption>>

    suspend fun saveSupplier(
        input: SupplierUpsertInput,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long>

    suspend fun updateSupplierStatus(
        supplierId: Long,
        newStatus: SupplierStatus,
        notes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun addSupplierDocument(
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
    ): ProcurementMutationResult<Long>

    suspend fun saveProcurementRequest(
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
    ): ProcurementMutationResult<Long>

    suspend fun submitDraftRequest(
        requestId: Long,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun recordRequestApprovalDecision(
        requestId: Long,
        stage: ProcurementApprovalStage,
        decision: ApprovalDecision,
        comments: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun moveApprovedRequestToRfq(
        requestId: Long,
        notes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun recordSupplierQuotation(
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
    ): ProcurementMutationResult<Long>

    suspend fun evaluateQuotation(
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
    ): ProcurementMutationResult<Long>

    suspend fun awardRequestToEvaluatedQuotation(
        requestId: Long,
        quotationId: Long,
        awardJustification: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun createPurchaseOrderFromAward(
        requestId: Long,
        deliveryAddress: String,
        expectedDeliveryEpochDay: Long,
        paymentTerms: String,
        notes: String?,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long>

    suspend fun authoriseAndIssuePurchaseOrder(
        purchaseOrderId: Long,
        comments: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>

    suspend fun recordGoodsReceipt(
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
    ): ProcurementMutationResult<Long>

    suspend fun preparePurchaseOrderForFinance(
        purchaseOrderId: Long,
        supplierInvoiceNumber: String,
        supplierInvoiceAmountCents: Long,
        financeNotes: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Long>

    suspend fun cancelProcurementRequest(
        requestId: Long,
        reason: String,
        actor: AuthenticatedUser
    ): ProcurementMutationResult<Unit>
}
