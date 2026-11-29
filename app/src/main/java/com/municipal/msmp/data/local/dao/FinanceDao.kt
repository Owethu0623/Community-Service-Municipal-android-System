package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.FinanceAuditEntity
import com.municipal.msmp.data.local.entity.FinancialTransactionEntity
import com.municipal.msmp.data.local.entity.InvoiceCreditNoteEntity
import com.municipal.msmp.data.local.entity.InvoiceEntity
import com.municipal.msmp.data.local.entity.InvoiceLineItemEntity
import com.municipal.msmp.data.local.entity.PaymentEntity
import com.municipal.msmp.data.local.entity.PaymentProofEntity
import com.municipal.msmp.data.local.entity.PaymentVerificationEntity
import com.municipal.msmp.data.local.entity.RefundRequestEntity
import com.municipal.msmp.data.local.relation.InvoiceWithDetails
import com.municipal.msmp.data.local.relation.PaymentWithDetails
import com.municipal.msmp.data.local.relation.RefundRequestWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertLineItems(items: List<InvoiceLineItemEntity>): List<Long>

    @Query("DELETE FROM invoice_line_items WHERE invoice_id = :invoiceId")
    suspend fun deleteLineItemsForInvoice(invoiceId: Long)

    @Query("SELECT MAX(invoiceId) FROM invoices")
    suspend fun getMaxInvoiceId(): Long?

    @Query("SELECT * FROM invoices WHERE invoiceId = :invoiceId LIMIT 1")
    suspend fun getInvoiceById(invoiceId: Long): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE LOWER(invoice_number) = LOWER(:invoiceNumber) LIMIT 1")
    suspend fun getInvoiceByNumber(invoiceNumber: String): InvoiceEntity?

    @Query("SELECT * FROM invoices WHERE booking_id = :bookingId AND status != 'CANCELLED' ORDER BY invoiceId DESC LIMIT 1")
    suspend fun getActiveInvoiceForBooking(bookingId: Long): InvoiceEntity?

    @Transaction
    @Query("SELECT * FROM invoices WHERE invoiceId = :invoiceId LIMIT 1")
    fun observeInvoiceWithDetails(invoiceId: Long): Flow<InvoiceWithDetails?>

    @Transaction
    @Query("SELECT * FROM invoices WHERE invoiceId = :invoiceId LIMIT 1")
    suspend fun getInvoiceWithDetails(invoiceId: Long): InvoiceWithDetails?

    @Transaction
    @Query("SELECT * FROM invoices WHERE booking_id = :bookingId ORDER BY invoiceId DESC LIMIT 1")
    fun observeLatestInvoiceForBooking(bookingId: Long): Flow<InvoiceWithDetails?>

    @Transaction
    @Query("SELECT * FROM invoices WHERE booking_id = :bookingId ORDER BY invoiceId DESC LIMIT 1")
    suspend fun getLatestInvoiceForBooking(bookingId: Long): InvoiceWithDetails?

    @Transaction
    @Query("SELECT * FROM invoices ORDER BY updated_at_epoch_millis DESC, invoiceId DESC")
    fun observeAllInvoicesWithDetails(): Flow<List<InvoiceWithDetails>>

    @Transaction
    @Query("SELECT * FROM invoices ORDER BY updated_at_epoch_millis DESC, invoiceId DESC")
    suspend fun getAllInvoicesWithDetails(): List<InvoiceWithDetails>

    @Transaction
    @Query("SELECT * FROM invoices WHERE citizen_user_id = :citizenUserId ORDER BY updated_at_epoch_millis DESC, invoiceId DESC")
    fun observeInvoicesForCitizen(citizenUserId: Long): Flow<List<InvoiceWithDetails>>

    @Transaction
    @Query("SELECT * FROM invoices WHERE citizen_user_id = :citizenUserId AND invoiceId = :invoiceId LIMIT 1")
    fun observeCitizenInvoiceWithDetails(invoiceId: Long, citizenUserId: Long): Flow<InvoiceWithDetails?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Update
    suspend fun updatePayment(payment: PaymentEntity): Int

    @Query("SELECT MAX(paymentId) FROM payments")
    suspend fun getMaxPaymentId(): Long?

    @Query("SELECT * FROM payments WHERE paymentId = :paymentId LIMIT 1")
    suspend fun getPaymentById(paymentId: Long): PaymentEntity?

    @Query("SELECT * FROM payments WHERE LOWER(payment_reference) = LOWER(:reference) LIMIT 1")
    suspend fun getPaymentByReference(reference: String): PaymentEntity?

    @Query("SELECT * FROM payments WHERE invoice_id = :invoiceId ORDER BY recorded_at_epoch_millis DESC")
    suspend fun getPaymentsForInvoice(invoiceId: Long): List<PaymentEntity>

    @Transaction
    @Query("SELECT * FROM payments WHERE paymentId = :paymentId LIMIT 1")
    fun observePaymentWithDetails(paymentId: Long): Flow<PaymentWithDetails?>

    @Transaction
    @Query("SELECT * FROM payments WHERE paymentId = :paymentId LIMIT 1")
    suspend fun getPaymentWithDetails(paymentId: Long): PaymentWithDetails?

    @Transaction
    @Query("SELECT * FROM payments ORDER BY recorded_at_epoch_millis DESC, paymentId DESC")
    fun observeAllPaymentsWithDetails(): Flow<List<PaymentWithDetails>>

    @Transaction
    @Query("SELECT * FROM payments ORDER BY recorded_at_epoch_millis DESC, paymentId DESC")
    suspend fun getAllPaymentsWithDetails(): List<PaymentWithDetails>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPaymentProof(proof: PaymentProofEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPaymentVerification(verification: PaymentVerificationEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertRefundRequest(refundRequest: RefundRequestEntity): Long

    @Update
    suspend fun updateRefundRequest(refundRequest: RefundRequestEntity): Int

    @Query("SELECT MAX(refundRequestId) FROM refund_requests")
    suspend fun getMaxRefundRequestId(): Long?

    @Query("SELECT * FROM refund_requests WHERE refundRequestId = :refundRequestId LIMIT 1")
    suspend fun getRefundRequestById(refundRequestId: Long): RefundRequestEntity?

    @Query("SELECT * FROM refund_requests WHERE payment_id = :paymentId")
    suspend fun getRefundRequestsForPayment(paymentId: Long): List<RefundRequestEntity>

    @Transaction
    @Query("SELECT * FROM refund_requests ORDER BY requested_at_epoch_millis DESC, refundRequestId DESC")
    fun observeAllRefundRequestsWithDetails(): Flow<List<RefundRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM refund_requests WHERE requested_by_user_id = :userId ORDER BY requested_at_epoch_millis DESC, refundRequestId DESC")
    fun observeRefundRequestsForUser(userId: Long): Flow<List<RefundRequestWithDetails>>

    @Transaction
    @Query("SELECT * FROM refund_requests ORDER BY requested_at_epoch_millis DESC, refundRequestId DESC")
    suspend fun getAllRefundRequestsWithDetails(): List<RefundRequestWithDetails>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFinancialTransaction(transaction: FinancialTransactionEntity): Long

    @Query("SELECT MAX(transactionId) FROM financial_transactions")
    suspend fun getMaxTransactionId(): Long?

    @Query("SELECT * FROM financial_transactions ORDER BY occurred_at_epoch_millis DESC, transactionId DESC")
    fun observeAllFinancialTransactions(): Flow<List<FinancialTransactionEntity>>

    @Query("SELECT * FROM financial_transactions ORDER BY occurred_at_epoch_millis DESC, transactionId DESC")
    suspend fun getAllFinancialTransactions(): List<FinancialTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCreditNote(creditNote: InvoiceCreditNoteEntity): Long

    @Query("SELECT MAX(creditNoteId) FROM invoice_credit_notes")
    suspend fun getMaxCreditNoteId(): Long?

    @Query("SELECT * FROM invoice_credit_notes WHERE invoice_id = :invoiceId ORDER BY created_at_epoch_millis DESC, creditNoteId DESC")
    suspend fun getCreditNotesForInvoice(invoiceId: Long): List<InvoiceCreditNoteEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAuditLog(audit: FinanceAuditEntity): Long

    @Query("SELECT * FROM finance_audit_logs ORDER BY created_at_epoch_millis DESC, auditId DESC LIMIT :limit")
    fun observeRecentAuditLogs(limit: Int = 100): Flow<List<FinanceAuditEntity>>

    @Query("SELECT * FROM finance_audit_logs ORDER BY created_at_epoch_millis DESC, auditId DESC")
    suspend fun getAllAuditLogs(): List<FinanceAuditEntity>
}
