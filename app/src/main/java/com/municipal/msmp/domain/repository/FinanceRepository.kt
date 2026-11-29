package com.municipal.msmp.domain.repository

import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.CreateInvoiceInput
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.FinanceCrossModuleSummary
import com.municipal.msmp.domain.model.FinanceCustomerOption
import com.municipal.msmp.domain.model.FinanceDashboardStats
import com.municipal.msmp.domain.model.FinanceInvoiceResult
import com.municipal.msmp.domain.model.FinancePaymentResult
import com.municipal.msmp.domain.model.FinanceReportSnapshot
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.PaymentDetail
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RecordPaymentInput
import com.municipal.msmp.domain.model.RefundRequestDetail
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {

    fun observeDashboardStats(todayEpochDay: Long = LocalDate.now().toEpochDay()): Flow<FinanceDashboardStats>

    fun observeDashboardStatsForActor(
        actor: AuthenticatedUser?,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Flow<FinanceDashboardStats>

    fun observeAllInvoices(): Flow<List<InvoiceDetail>>

    fun observeAllInvoicesForActor(actor: AuthenticatedUser?): Flow<List<InvoiceDetail>>

    fun observeInvoiceDetail(invoiceId: Long): Flow<InvoiceDetail?>

    fun observeInvoiceDetailForActor(actor: AuthenticatedUser?, invoiceId: Long): Flow<InvoiceDetail?>

    fun observeLatestInvoiceForBooking(bookingId: Long): Flow<InvoiceDetail?>

    fun observeCitizenInvoices(citizenUserId: Long): Flow<List<InvoiceDetail>>

    fun observeCitizenInvoiceDetail(invoiceId: Long, citizenUserId: Long): Flow<InvoiceDetail?>

    fun observeAllPayments(): Flow<List<PaymentDetail>>

    fun observeAllPaymentsForActor(actor: AuthenticatedUser?): Flow<List<PaymentDetail>>

    fun observePaymentDetail(paymentId: Long): Flow<PaymentDetail?>

    fun observePaymentDetailForActor(actor: AuthenticatedUser?, paymentId: Long): Flow<PaymentDetail?>

    fun observeAllRefundRequests(): Flow<List<RefundRequestDetail>>

    fun observeAllRefundRequestsForActor(actor: AuthenticatedUser?): Flow<List<RefundRequestDetail>>

    fun observeRefundRequestsForUser(userId: Long): Flow<List<RefundRequestDetail>>

    fun observeRecentAuditLogs(limit: Int = 50): Flow<List<FinanceAuditEntity>>

    suspend fun listCustomerOptions(): List<FinanceCustomerOption>

    suspend fun listCustomerOptionsForActor(actor: AuthenticatedUser?): List<FinanceCustomerOption>

    suspend fun getApprovedBookingsAwaitingInvoice(): List<Pair<Long, String>>

    suspend fun getApprovedBookingsAwaitingInvoiceForActor(actor: AuthenticatedUser?): List<Pair<Long, String>>

    suspend fun createOrUpdateInvoice(
        actingUserId: Long,
        input: CreateInvoiceInput
    ): FinanceInvoiceResult

    suspend fun issueDraftInvoice(
        invoiceId: Long,
        actingUserId: Long
    ): FinanceActionResult

    suspend fun cancelInvoice(
        invoiceId: Long,
        actingUserId: Long,
        reason: String
    ): FinanceActionResult

    suspend fun issueCreditNoteOrReversal(
        invoiceId: Long,
        actingUserId: Long,
        amountCents: Long,
        reason: String
    ): FinanceActionResult

    fun observeCrossModuleFinanceSummaryForActor(
        actor: AuthenticatedUser?
    ): Flow<FinanceCrossModuleSummary>

    suspend fun generateInvoiceForApprovedBooking(
        bookingId: Long,
        actingUserId: Long,
        additionalChargesCents: Long = 0L,
        additionalChargeDescription: String? = null,
        dueInDays: Long = 14L
    ): FinanceInvoiceResult

    suspend fun recordOfficerPayment(
        actingUserId: Long,
        input: RecordPaymentInput
    ): FinancePaymentResult

    suspend fun submitCitizenPaymentWithProof(
        citizenUserId: Long,
        input: RecordPaymentInput
    ): FinancePaymentResult

    suspend fun verifyOrRejectPayment(
        paymentId: Long,
        actingUserId: Long,
        decision: PaymentVerificationStatus,
        reason: String
    ): FinanceActionResult

    suspend fun requestRefund(
        paymentId: Long,
        actingUserId: Long,
        amountCents: Long,
        reason: String
    ): FinanceActionResult

    suspend fun reviewRefundRequest(
        refundRequestId: Long,
        actingUserId: Long,
        approve: Boolean,
        reviewNotes: String
    ): FinanceActionResult

    suspend fun processSimulatedRefund(
        refundRequestId: Long,
        actingUserId: Long,
        processingNotes: String?
    ): FinanceActionResult

    suspend fun generateReport(
        actingUserId: Long,
        fromEpochDay: Long,
        toEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): FinanceReportSnapshot?
}
