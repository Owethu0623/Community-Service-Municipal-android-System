package com.municipal.msmp.domain

import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.domain.model.InvoiceLineItemInput
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.calculateInvoiceTotals
import com.municipal.msmp.domain.model.computeEffectiveInvoiceStatus
import com.municipal.msmp.domain.model.formatCentsAsDecimalInput
import com.municipal.msmp.domain.model.parseExactRandsToCents
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FinanceModelsTest {

    @Test
    fun calculateInvoiceTotals_computesSubtotalChargesTotalBalanceAndOverpayment() {
        val items = listOf(
            InvoiceLineItemInput("Hall Hire", InvoiceLineItemType.BASE_FEE, quantity = 3, unitPriceCents = 25_000L),
            InvoiceLineItemInput("Sound System", InvoiceLineItemType.EQUIPMENT_FEE, quantity = 1, unitPriceCents = 15_000L)
        )

        val unpaid = calculateInvoiceTotals(items, additionalChargesCents = 5_000L, paidVerifiedCents = 0L)
        assertEquals(90_000L, unpaid.subtotalCents)
        assertEquals(5_000L, unpaid.chargesCents)
        assertEquals(95_000L, unpaid.totalCents)
        assertEquals(95_000L, unpaid.outstandingBalanceCents)
        assertEquals(0L, unpaid.overpaymentCents)

        val partial = calculateInvoiceTotals(items, additionalChargesCents = 5_000L, paidVerifiedCents = 40_000L)
        assertEquals(55_000L, partial.outstandingBalanceCents)
        assertEquals(0L, partial.overpaymentCents)

        val overpaid = calculateInvoiceTotals(items, additionalChargesCents = 5_000L, paidVerifiedCents = 110_000L)
        assertEquals(0L, overpaid.outstandingBalanceCents)
        assertEquals(15_000L, overpaid.overpaymentCents)

        val partialCredit = calculateInvoiceTotals(
            items,
            additionalChargesCents = 5_000L,
            paidVerifiedCents = 40_000L,
            creditedCents = 20_000L
        )
        assertEquals(95_000L, partialCredit.totalCents)
        assertEquals(35_000L, partialCredit.outstandingBalanceCents)
        assertEquals(0L, partialCredit.overpaymentCents)

        val fullCreditAfterPayment = calculateInvoiceTotals(
            items,
            additionalChargesCents = 5_000L,
            paidVerifiedCents = 40_000L,
            creditedCents = 95_000L
        )
        assertEquals(0L, fullCreditAfterPayment.outstandingBalanceCents)
        assertEquals(40_000L, fullCreditAfterPayment.overpaymentCents)
    }

    @Test
    fun exactMoneyHelpers_parseAndFormatWithoutFloatingPointDrift() {
        assertEquals(12_345L, parseExactRandsToCents("123.45"))
        assertEquals(12_340L, parseExactRandsToCents("123.4"))
        assertEquals(12_300L, parseExactRandsToCents("123,00"))
        assertEquals(0L, parseExactRandsToCents("0.00"))
        assertNull(parseExactRandsToCents("12.345"))
        assertNull(parseExactRandsToCents("-10.00"))
        assertNull(parseExactRandsToCents("abc"))
        assertNull(parseExactRandsToCents("  "))

        assertEquals("0.00", formatCentsAsDecimalInput(0L))
        assertEquals("0.05", formatCentsAsDecimalInput(5L))
        assertEquals("123.45", formatCentsAsDecimalInput(12_345L))
        assertEquals("9999999.99", formatCentsAsDecimalInput(999_999_999L))
    }

    @Test
    fun computeEffectiveInvoiceStatus_marksPastDueOpenInvoicesAsOverdueOnly() {
        val today = 20_500L
        assertEquals(
            InvoiceStatus.OVERDUE,
            computeEffectiveInvoiceStatus(InvoiceStatus.ISSUED, dueDateEpochDay = today - 1, outstandingBalanceCents = 10_000L, todayEpochDay = today)
        )
        assertEquals(
            InvoiceStatus.OVERDUE,
            computeEffectiveInvoiceStatus(InvoiceStatus.PARTIALLY_PAID, dueDateEpochDay = today - 3, outstandingBalanceCents = 5_000L, todayEpochDay = today)
        )
        assertEquals(
            InvoiceStatus.ISSUED,
            computeEffectiveInvoiceStatus(InvoiceStatus.ISSUED, dueDateEpochDay = today, outstandingBalanceCents = 10_000L, todayEpochDay = today)
        )
        assertEquals(
            InvoiceStatus.PAID,
            computeEffectiveInvoiceStatus(InvoiceStatus.PAID, dueDateEpochDay = today - 10, outstandingBalanceCents = 0L, todayEpochDay = today)
        )
        assertEquals(
            InvoiceStatus.DRAFT,
            computeEffectiveInvoiceStatus(InvoiceStatus.DRAFT, dueDateEpochDay = today - 10, outstandingBalanceCents = 10_000L, todayEpochDay = today)
        )
        assertEquals(
            InvoiceStatus.CANCELLED,
            computeEffectiveInvoiceStatus(InvoiceStatus.CANCELLED, dueDateEpochDay = today - 10, outstandingBalanceCents = 0L, todayEpochDay = today)
        )
    }

    @Test
    fun financeValidators_enforcePaymentReferenceAndReasonConstraints() {
        assertNull(ValidationUtils.validatePaymentReference("EFT-2026/001"))
        assertNotNull(ValidationUtils.validatePaymentReference("ab"))
        assertNotNull(ValidationUtils.validatePaymentReference("BAD REF WITH SPACE"))

        assertNull(ValidationUtils.validateInvoiceTitle("Civic Hall Hire"))
        assertNotNull(ValidationUtils.validateInvoiceTitle("ab"))

        assertNull(ValidationUtils.validateFinanceReason("Bank statement EFT verified"))
        assertNotNull(ValidationUtils.validateFinanceReason("ok"))
    }
}
