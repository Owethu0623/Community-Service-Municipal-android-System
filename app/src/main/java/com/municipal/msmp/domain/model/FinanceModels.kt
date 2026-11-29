package com.municipal.msmp.domain.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate

enum class InvoiceServiceType(val code: String, val displayName: String) {
    FACILITY_BOOKING("FACILITY_BOOKING", "Facility Booking"),
    MUNICIPAL_HIRE("MUNICIPAL_HIRE", "Municipal Equipment / Space Hire"),
    PERMIT_FEE("PERMIT_FEE", "Municipal Permit & Event Fee"),
    PROCUREMENT_PAYABLE("PROCUREMENT_PAYABLE", "Procurement Supplier Payable"),
    PROJECT_EXPENDITURE("PROJECT_EXPENDITURE", "Capital Project Expenditure"),
    OTHER_MUNICIPAL_SERVICE("OTHER_MUNICIPAL_SERVICE", "Other Municipal Service");

    companion object {
        fun fromCode(code: String): InvoiceServiceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER_MUNICIPAL_SERVICE
    }
}

enum class InvoiceLineItemType(val code: String, val displayName: String) {
    BASE_FEE("BASE_FEE", "Base Service Fee"),
    ADDITIONAL_CHARGE("ADDITIONAL_CHARGE", "Additional Charge"),
    SECURITY_DEPOSIT("SECURITY_DEPOSIT", "Refundable Security Deposit"),
    EQUIPMENT_FEE("EQUIPMENT_FEE", "Equipment & Setup Fee");

    companion object {
        fun fromCode(code: String): InvoiceLineItemType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BASE_FEE
    }
}

enum class InvoiceStatus(
    val code: String,
    val displayName: String,
    val allowsPaymentRecording: Boolean
) {
    DRAFT("DRAFT", "Draft", false),
    ISSUED("ISSUED", "Issued", true),
    PARTIALLY_PAID("PARTIALLY_PAID", "Partially Paid", true),
    PAID("PAID", "Paid", false),
    OVERDUE("OVERDUE", "Overdue", true),
    CANCELLED("CANCELLED", "Cancelled", false);

    companion object {
        fun fromCode(code: String): InvoiceStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DRAFT
    }
}

enum class PaymentMethod(val code: String, val displayName: String, val requiresOfficerForRecording: Boolean) {
    EFT_BANK_TRANSFER("EFT_BANK_TRANSFER", "EFT / Bank Transfer (Simulated)", false),
    CARD_SIMULATED("CARD_SIMULATED", "Card Payment (Simulated)", false),
    CASH_COUNTER("CASH_COUNTER", "Municipal Cash Counter (Officer Recorded)", true),
    DIRECT_DEPOSIT("DIRECT_DEPOSIT", "Direct Bank Deposit (Simulated)", false);

    companion object {
        fun fromCode(code: String): PaymentMethod =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EFT_BANK_TRANSFER
    }
}

enum class PaymentVerificationStatus(val code: String, val displayName: String) {
    PENDING_VERIFICATION("PENDING_VERIFICATION", "Awaiting Verification"),
    VERIFIED("VERIFIED", "Verified"),
    REJECTED("REJECTED", "Rejected");

    companion object {
        fun fromCode(code: String): PaymentVerificationStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: PENDING_VERIFICATION
    }
}

enum class RefundStatus(val code: String, val displayName: String) {
    REQUESTED("REQUESTED", "Requested"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected"),
    PROCESSED_SIMULATED("PROCESSED_SIMULATED", "Processed (Simulated Reference)");

    companion object {
        fun fromCode(code: String): RefundStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: REQUESTED
    }
}

data class InvoiceLineItem(
    val lineItemId: Long = 0L,
    val invoiceId: Long = 0L,
    val description: String,
    val itemType: InvoiceLineItemType,
    val quantity: Int,
    val unitPriceCents: Long,
    val lineTotalCents: Long,
    val displayOrder: Int = 0
)

data class PaymentProofItem(
    val proofId: Long,
    val paymentId: Long,
    val uploadedByUserId: Long,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String?,
    val uploadedAtEpochMillis: Long
)

data class PaymentVerificationRecord(
    val verificationId: Long,
    val paymentId: Long,
    val invoiceId: Long,
    val verifiedByUserId: Long,
    val decision: PaymentVerificationStatus,
    val reason: String,
    val verifiedAtEpochMillis: Long
)

data class PaymentDetail(
    val paymentId: Long,
    val paymentReference: String,
    val invoiceId: Long,
    val invoiceNumber: String?,
    val bookingId: Long?,
    val payerUserId: Long,
    val recordedByUserId: Long,
    val amountCents: Long,
    val paymentDateEpochDay: Long,
    val paymentMethod: PaymentMethod,
    val verificationStatus: PaymentVerificationStatus,
    val isUnderpayment: Boolean,
    val isOverpayment: Boolean,
    val overpaymentCents: Long,
    val notes: String?,
    val isDemonstrationData: Boolean,
    val recordedAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val proofs: List<PaymentProofItem>,
    val verifications: List<PaymentVerificationRecord>,
    val refundRequests: List<RefundRequestSummary>
) {
    val latestVerification: PaymentVerificationRecord?
        get() = verifications.maxByOrNull { it.verifiedAtEpochMillis }

    val formattedAmount: String
        get() = formatCurrencyCents(amountCents)
}

data class RefundRequestSummary(
    val refundRequestId: Long,
    val refundReference: String,
    val paymentId: Long,
    val invoiceId: Long,
    val bookingId: Long?,
    val requestedByUserId: Long,
    val reason: String,
    val amountCents: Long,
    val status: RefundStatus,
    val reviewedByUserId: Long?,
    val reviewNotes: String?,
    val processingReference: String?,
    val isDemonstrationData: Boolean,
    val requestedAtEpochMillis: Long,
    val reviewedAtEpochMillis: Long?,
    val processedAtEpochMillis: Long?
)

data class RefundRequestDetail(
    val refundRequestId: Long,
    val refundReference: String,
    val paymentId: Long,
    val paymentReference: String,
    val originalPaymentAmountCents: Long,
    val invoiceId: Long,
    val invoiceNumber: String,
    val bookingId: Long?,
    val requestedByUserId: Long,
    val reason: String,
    val amountCents: Long,
    val status: RefundStatus,
    val reviewedByUserId: Long?,
    val reviewNotes: String?,
    val processingReference: String?,
    val isDemonstrationData: Boolean,
    val requestedAtEpochMillis: Long,
    val reviewedAtEpochMillis: Long?,
    val processedAtEpochMillis: Long?
)

data class FinancialTransactionItem(
    val transactionId: Long,
    val transactionReference: String,
    val invoiceId: Long,
    val paymentId: Long?,
    val refundRequestId: Long?,
    val entryType: String,
    val debitCredit: String,
    val amountCents: Long,
    val description: String,
    val recordedByUserId: Long,
    val occurredAtEpochDay: Long,
    val occurredAtEpochMillis: Long
)

data class InvoiceCreditNoteItem(
    val creditNoteId: Long,
    val creditNoteNumber: String,
    val invoiceId: Long,
    val amountCents: Long,
    val reason: String,
    val isFullReversal: Boolean,
    val createdByUserId: Long,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long
)

data class FinanceCrossModuleSummary(
    val preparedPurchaseOrdersCount: Int = 0,
    val preparedPurchaseOrdersTotalCents: Long = 0L,
    val preparedPoItems: List<PreparedProcurementPayableItem> = emptyList(),
    val projectExpendituresCount: Int = 0,
    val projectExpendituresTotalCents: Long = 0L,
    val recentProjectExpenditures: List<ProjectExpenditureFinanceItem> = emptyList()
)

data class PreparedProcurementPayableItem(
    val purchaseOrderId: Long,
    val poNumber: String,
    val supplierName: String,
    val supplierInvoiceNumber: String?,
    val totalAmountCents: Long,
    val financeHandoffNotes: String?,
    val linkedInvoiceNumber: String?
)

data class ProjectExpenditureFinanceItem(
    val expenditureId: Long,
    val expenditureReference: String,
    val projectId: Long,
    val description: String,
    val amountCents: Long,
    val categoryCode: String,
    val approvalReference: String?,
    val incurredEpochDay: Long
)

data class InvoiceDetail(
    val invoiceId: Long,
    val invoiceNumber: String,
    val citizenUserId: Long,
    val customerNameSnapshot: String,
    val customerEmailSnapshot: String,
    val customerPhoneSnapshot: String,
    val bookingId: Long?,
    val serviceType: InvoiceServiceType,
    val serviceReference: String,
    val title: String,
    val notes: String?,
    val issueDateEpochDay: Long,
    val dueDateEpochDay: Long,
    val subtotalCents: Long,
    val chargesCents: Long,
    val totalCents: Long,
    val paidVerifiedCents: Long,
    val overpaymentCents: Long,
    val outstandingBalanceCents: Long,
    val currencyCode: String,
    val storedStatus: InvoiceStatus,
    val cancellationReason: String?,
    val cancelledByUserId: Long?,
    val cancelledAtEpochMillis: Long?,
    val issuedByUserId: Long?,
    val issuedAtEpochMillis: Long?,
    val createdByUserId: Long,
    val isDemonstrationData: Boolean,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val lineItems: List<InvoiceLineItem>,
    val payments: List<PaymentDetail>,
    val refundRequests: List<RefundRequestSummary>,
    val transactions: List<FinancialTransactionItem>,
    val creditNotes: List<InvoiceCreditNoteItem> = emptyList(),
    val creditedTotalCents: Long = creditNotes.sumOf { it.amountCents }
) {
    fun effectiveStatus(todayEpochDay: Long = LocalDate.now().toEpochDay()): InvoiceStatus {
        return computeEffectiveInvoiceStatus(
            storedStatus = storedStatus,
            dueDateEpochDay = dueDateEpochDay,
            outstandingBalanceCents = outstandingBalanceCents,
            todayEpochDay = todayEpochDay
        )
    }

    val pendingVerificationPaymentsCount: Int
        get() = payments.count { it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION }

    val pendingVerificationAmountCents: Long
        get() = payments
            .filter { it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION }
            .sumOf { it.amountCents }
}

data class FinanceDashboardStats(
    val totalInvoices: Int = 0,
    val draftInvoices: Int = 0,
    val outstandingInvoices: Int = 0,
    val overdueInvoices: Int = 0,
    val paidInvoices: Int = 0,
    val cancelledInvoices: Int = 0,
    val outstandingBalanceTotalCents: Long = 0L,
    val overdueBalanceTotalCents: Long = 0L,
    val paymentsAwaitingVerificationCount: Int = 0,
    val paymentsAwaitingVerificationTotalCents: Long = 0L,
    val verifiedPaymentsCount: Int = 0,
    val verifiedPaymentsTotalCents: Long = 0L,
    val rejectedPaymentsCount: Int = 0,
    val refundRequestsPendingCount: Int = 0,
    val processedRefundsCount: Int = 0,
    val processedRefundsTotalCents: Long = 0L,
    val netRecordedRevenueCents: Long = 0L,
    val creditNotesIssuedCount: Int = 0,
    val creditNotesTotalCents: Long = 0L,
    val preparedProcurementPayablesCount: Int = 0,
    val preparedProcurementPayablesTotalCents: Long = 0L,
    val projectExpendituresCount: Int = 0,
    val projectExpendituresTotalCents: Long = 0L
)

data class FinanceReportSnapshot(
    val fromEpochDay: Long,
    val toEpochDay: Long,
    val todayEpochDay: Long,
    val invoicedCount: Int,
    val invoicedTotalCents: Long,
    val outstandingInvoicesCount: Int,
    val outstandingTotalCents: Long,
    val overdueInvoicesCount: Int,
    val overdueTotalCents: Long,
    val verifiedPaymentsCount: Int,
    val verifiedRevenueCents: Long,
    val pendingVerificationPaymentsCount: Int,
    val processedRefundsCount: Int,
    val processedRefundsTotalCents: Long,
    val netRevenueAfterRefundsCents: Long,
    val invoicesInPeriod: List<InvoiceDetail>,
    val paymentsInPeriod: List<PaymentDetail>,
    val refundsInPeriod: List<RefundRequestDetail>
)

data class FinanceCustomerOption(
    val userId: Long,
    val fullName: String,
    val email: String,
    val phoneNumber: String
)

data class InvoiceTotalsCalculation(
    val subtotalCents: Long,
    val chargesCents: Long,
    val totalCents: Long,
    val outstandingBalanceCents: Long,
    val overpaymentCents: Long
)

data class InvoiceLineItemInput(
    val description: String,
    val itemType: InvoiceLineItemType,
    val quantity: Int,
    val unitPriceCents: Long
)

data class CreateInvoiceInput(
    val draftInvoiceId: Long? = null,
    val citizenUserId: Long,
    val bookingId: Long? = null,
    val serviceType: InvoiceServiceType,
    val serviceReference: String,
    val title: String,
    val notes: String?,
    val issueDateEpochDay: Long,
    val dueDateEpochDay: Long,
    val lineItems: List<InvoiceLineItemInput>,
    val additionalChargesCents: Long = 0L,
    val issueImmediately: Boolean = true
)

data class StagedPaymentProofInput(
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val notes: String? = null
)

data class RecordPaymentInput(
    val invoiceId: Long,
    val paymentReference: String,
    val amountCents: Long,
    val paymentDateEpochDay: Long,
    val paymentMethod: PaymentMethod,
    val notes: String?,
    val proof: StagedPaymentProofInput?
)

sealed class FinanceInvoiceResult {
    data class Success(
        val invoiceId: Long,
        val invoiceNumber: String,
        val message: String
    ) : FinanceInvoiceResult()

    data class Failure(val message: String) : FinanceInvoiceResult()
}

sealed class FinancePaymentResult {
    data class Success(
        val paymentId: Long,
        val paymentReference: String,
        val message: String
    ) : FinancePaymentResult()

    data class Failure(val message: String) : FinancePaymentResult()
}

sealed class FinanceActionResult {
    data class Success(val message: String) : FinanceActionResult()
    data class Failure(val message: String) : FinanceActionResult()
}

fun calculateInvoiceTotals(
    lineItems: List<InvoiceLineItemInput>,
    additionalChargesCents: Long,
    paidVerifiedCents: Long = 0L,
    creditedCents: Long = 0L
): InvoiceTotalsCalculation {
    val safeCharges = additionalChargesCents.coerceAtLeast(0L)
    val subtotal = lineItems.sumOf { item ->
        item.quantity.coerceAtLeast(0).toLong() * item.unitPriceCents.coerceAtLeast(0L)
    }
    val total = subtotal + safeCharges
    val safeCredited = creditedCents.coerceIn(0L, total)
    val collectibleTotal = (total - safeCredited).coerceAtLeast(0L)
    val safePaid = paidVerifiedCents.coerceAtLeast(0L)
    val outstanding = (collectibleTotal - safePaid).coerceAtLeast(0L)
    val overpayment = (safePaid - collectibleTotal).coerceAtLeast(0L)
    return InvoiceTotalsCalculation(
        subtotalCents = subtotal,
        chargesCents = safeCharges,
        totalCents = total,
        outstandingBalanceCents = outstanding,
        overpaymentCents = overpayment
    )
}

fun formatCentsAsDecimalInput(cents: Long): String {
    if (cents <= 0L) return "0.00"
    return BigDecimal.valueOf(cents, 2).setScale(2, RoundingMode.UNNECESSARY).toPlainString()
}

fun parseExactRandsToCents(raw: String): Long? {
    val trimmed = raw.trim().replace(",", ".")
    if (trimmed.isEmpty()) return null
    val parsed = trimmed.toBigDecimalOrNull() ?: return null
    if (parsed < BigDecimal.ZERO) return null
    if (parsed.stripTrailingZeros().scale() > 2) return null
    return try {
        parsed.movePointRight(2).longValueExact()
    } catch (_: ArithmeticException) {
        null
    }
}

fun computeEffectiveInvoiceStatus(
    storedStatus: InvoiceStatus,
    dueDateEpochDay: Long,
    outstandingBalanceCents: Long,
    todayEpochDay: Long
): InvoiceStatus {
    return if (
        (storedStatus == InvoiceStatus.ISSUED || storedStatus == InvoiceStatus.PARTIALLY_PAID) &&
        outstandingBalanceCents > 0L &&
        dueDateEpochDay < todayEpochDay
    ) {
        InvoiceStatus.OVERDUE
    } else {
        storedStatus
    }
}
