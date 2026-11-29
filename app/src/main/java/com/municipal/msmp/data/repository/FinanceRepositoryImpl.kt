package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.local.AuditSecurityLogger
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.BookingStatusHistoryEntity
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
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AuditActionType
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.CreateInvoiceInput
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.FinanceCrossModuleSummary
import com.municipal.msmp.domain.model.FinanceCustomerOption
import com.municipal.msmp.domain.model.FinanceDashboardStats
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.FinanceInvoiceResult
import com.municipal.msmp.domain.model.FinancePaymentResult
import com.municipal.msmp.domain.model.FinanceReportSnapshot
import com.municipal.msmp.domain.model.FinancialTransactionItem
import com.municipal.msmp.domain.model.InvoiceCreditNoteItem
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.InvoiceLineItem
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentDetail
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentProofItem
import com.municipal.msmp.domain.model.PaymentVerificationRecord
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.PreparedProcurementPayableItem
import com.municipal.msmp.domain.model.ProjectExpenditureFinanceItem
import com.municipal.msmp.domain.model.RecordPaymentInput
import com.municipal.msmp.domain.model.RefundRequestDetail
import com.municipal.msmp.domain.model.RefundRequestSummary
import com.municipal.msmp.domain.model.RefundStatus
import com.municipal.msmp.domain.model.SecurityEventType
import com.municipal.msmp.domain.model.SecuritySeverity
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.calculateInvoiceTotals
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.repository.FinanceRepository
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FinanceRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder
) : FinanceRepository {

    override fun observeDashboardStats(todayEpochDay: Long): Flow<FinanceDashboardStats> {
        val dao = database.financeDao()
        return combine(
            dao.observeAllInvoicesWithDetails(),
            dao.observeAllPaymentsWithDetails(),
            dao.observeAllRefundRequestsWithDetails(),
            database.procurementDao().observeAllPurchaseOrdersWithDetails(),
            database.projectDao().observeAllProjectsWithDetails()
        ) { invoices, payments, refunds, purchaseOrders, projects ->
            val domainInvoices = invoices.map { it.toDomain() }
            val domainPayments = payments.map { it.toDomain() }
            val domainRefunds = refunds.map { it.toDomain() }

            val activeOpenInvoices = domainInvoices.filter {
                val eff = it.effectiveStatus(todayEpochDay)
                eff == InvoiceStatus.ISSUED || eff == InvoiceStatus.PARTIALLY_PAID || eff == InvoiceStatus.OVERDUE
            }
            val overdue = domainInvoices.filter { it.effectiveStatus(todayEpochDay) == InvoiceStatus.OVERDUE }
            val pendingPayments = domainPayments.filter { it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION }
            val verifiedPayments = domainPayments.filter { it.verificationStatus == PaymentVerificationStatus.VERIFIED }
            val rejectedPayments = domainPayments.filter { it.verificationStatus == PaymentVerificationStatus.REJECTED }
            val pendingRefunds = domainRefunds.filter {
                it.status == RefundStatus.REQUESTED || it.status == RefundStatus.APPROVED
            }
            val processedRefunds = domainRefunds.filter { it.status == RefundStatus.PROCESSED_SIMULATED }

            val verifiedTotal = verifiedPayments.sumOf { it.amountCents }
            val refundedTotal = processedRefunds.sumOf { it.amountCents }
            val allCreditNotes = domainInvoices.flatMap { it.creditNotes }

            val preparedPos = purchaseOrders.filter {
                it.purchaseOrder.financeHandoffStatus == FinanceHandoffStatus.PREPARED_FOR_FINANCE.code
            }
            val allProjectExpenditures = projects.flatMap { it.expenditures }

            FinanceDashboardStats(
                totalInvoices = domainInvoices.size,
                draftInvoices = domainInvoices.count { it.storedStatus == InvoiceStatus.DRAFT },
                outstandingInvoices = activeOpenInvoices.size,
                overdueInvoices = overdue.size,
                paidInvoices = domainInvoices.count { it.storedStatus == InvoiceStatus.PAID },
                cancelledInvoices = domainInvoices.count { it.storedStatus == InvoiceStatus.CANCELLED },
                outstandingBalanceTotalCents = activeOpenInvoices.sumOf { it.outstandingBalanceCents },
                overdueBalanceTotalCents = overdue.sumOf { it.outstandingBalanceCents },
                paymentsAwaitingVerificationCount = pendingPayments.size,
                paymentsAwaitingVerificationTotalCents = pendingPayments.sumOf { it.amountCents },
                verifiedPaymentsCount = verifiedPayments.size,
                verifiedPaymentsTotalCents = verifiedTotal,
                rejectedPaymentsCount = rejectedPayments.size,
                refundRequestsPendingCount = pendingRefunds.size,
                processedRefundsCount = processedRefunds.size,
                processedRefundsTotalCents = refundedTotal,
                netRecordedRevenueCents = verifiedTotal - refundedTotal,
                creditNotesIssuedCount = allCreditNotes.size,
                creditNotesTotalCents = allCreditNotes.sumOf { it.amountCents },
                preparedProcurementPayablesCount = preparedPos.size,
                preparedProcurementPayablesTotalCents = preparedPos.sumOf {
                    it.purchaseOrder.supplierInvoiceAmountCents ?: it.purchaseOrder.totalAmountCents
                },
                projectExpendituresCount = allProjectExpenditures.size,
                projectExpendituresTotalCents = allProjectExpenditures.sumOf { it.amountCents }
            )
        }.flowOn(Dispatchers.IO)
    }

    override fun observeAllInvoices(): Flow<List<InvoiceDetail>> =
        database.financeDao()
            .observeAllInvoicesWithDetails()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeInvoiceDetail(invoiceId: Long): Flow<InvoiceDetail?> =
        database.financeDao()
            .observeInvoiceWithDetails(invoiceId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun observeLatestInvoiceForBooking(bookingId: Long): Flow<InvoiceDetail?> =
        database.financeDao()
            .observeLatestInvoiceForBooking(bookingId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun observeCitizenInvoices(citizenUserId: Long): Flow<List<InvoiceDetail>> =
        database.financeDao()
            .observeInvoicesForCitizen(citizenUserId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeCitizenInvoiceDetail(invoiceId: Long, citizenUserId: Long): Flow<InvoiceDetail?> =
        database.financeDao()
            .observeCitizenInvoiceWithDetails(invoiceId, citizenUserId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun observeAllPayments(): Flow<List<PaymentDetail>> =
        database.financeDao()
            .observeAllPaymentsWithDetails()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observePaymentDetail(paymentId: Long): Flow<PaymentDetail?> =
        database.financeDao()
            .observePaymentWithDetails(paymentId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    override fun observeAllRefundRequests(): Flow<List<RefundRequestDetail>> =
        database.financeDao()
            .observeAllRefundRequestsWithDetails()
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeRefundRequestsForUser(userId: Long): Flow<List<RefundRequestDetail>> =
        database.financeDao()
            .observeRefundRequestsForUser(userId)
            .map { list -> list.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun observeRecentAuditLogs(limit: Int): Flow<List<FinanceAuditEntity>> =
        database.financeDao()
            .observeRecentAuditLogs(limit)
            .flowOn(Dispatchers.IO)

    override suspend fun listCustomerOptions(): List<FinanceCustomerOption> = withContext(Dispatchers.IO) {
        database.userDao().getAllUsersWithRoles()
            .filter { it.user.isActive }
            .map { relation ->
                FinanceCustomerOption(
                    userId = relation.user.userId,
                    fullName = relation.user.fullName,
                    email = relation.user.email,
                    phoneNumber = relation.user.phoneNumber
                )
            }
    }

    override suspend fun getApprovedBookingsAwaitingInvoice(): List<Pair<Long, String>> = withContext(Dispatchers.IO) {
        val dao = database.financeDao()
        database.facilityBookingDao().getAllBookingsWithDetails()
            .filter { it.booking.applicationStatus == BookingApplicationStatus.APPROVED.code }
            .filter { dao.getActiveInvoiceForBooking(it.booking.bookingId) == null }
            .map {
                it.booking.bookingId to
                    "${it.booking.bookingReference} · ${it.booking.facilityNameSnapshot} (${it.booking.applicantName})"
            }
    }

    override fun observeDashboardStatsForActor(
        actor: AuthenticatedUser?,
        todayEpochDay: Long
    ): Flow<FinanceDashboardStats> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(FinanceDashboardStats())
            return@flow
        }
        emitAll(observeDashboardStats(todayEpochDay))
    }.flowOn(Dispatchers.IO)

    override fun observeAllInvoicesForActor(actor: AuthenticatedUser?): Flow<List<InvoiceDetail>> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllInvoices())
    }.flowOn(Dispatchers.IO)

    override fun observeInvoiceDetailForActor(
        actor: AuthenticatedUser?,
        invoiceId: Long
    ): Flow<InvoiceDetail?> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(null)
            return@flow
        }
        emitAll(observeInvoiceDetail(invoiceId))
    }.flowOn(Dispatchers.IO)

    override fun observeAllPaymentsForActor(actor: AuthenticatedUser?): Flow<List<PaymentDetail>> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllPayments())
    }.flowOn(Dispatchers.IO)

    override fun observePaymentDetailForActor(
        actor: AuthenticatedUser?,
        paymentId: Long
    ): Flow<PaymentDetail?> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(null)
            return@flow
        }
        emitAll(observePaymentDetail(paymentId))
    }.flowOn(Dispatchers.IO)

    override fun observeAllRefundRequestsForActor(
        actor: AuthenticatedUser?
    ): Flow<List<RefundRequestDetail>> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(emptyList())
            return@flow
        }
        emitAll(observeAllRefundRequests())
    }.flowOn(Dispatchers.IO)

    override suspend fun listCustomerOptionsForActor(
        actor: AuthenticatedUser?
    ): List<FinanceCustomerOption> = withContext(Dispatchers.IO) {
        if (actor == null || !hasFinanceOfficerRole(actor.userId)) return@withContext emptyList()
        listCustomerOptions()
    }

    override suspend fun getApprovedBookingsAwaitingInvoiceForActor(
        actor: AuthenticatedUser?
    ): List<Pair<Long, String>> = withContext(Dispatchers.IO) {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) return@withContext emptyList()
        getApprovedBookingsAwaitingInvoice()
    }

    override suspend fun createOrUpdateInvoice(
        actingUserId: Long,
        input: CreateInvoiceInput
    ): FinanceInvoiceResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(actingUserId, "CREATE_INVOICE", "Blocked non-Finance user from creating invoice.")
            return@withContext FinanceInvoiceResult.Failure(
                "Only authorized Finance Officers may create or edit municipal invoices."
            )
        }

        ValidationUtils.validateInvoiceTitle(input.title)?.let {
            return@withContext FinanceInvoiceResult.Failure(it)
        }
        val cleanServiceRef = input.serviceReference.trim()
        if (cleanServiceRef.length < 2) {
            return@withContext FinanceInvoiceResult.Failure("Related booking or service reference is required.")
        }
        if (input.dueDateEpochDay < input.issueDateEpochDay) {
            return@withContext FinanceInvoiceResult.Failure("Due date cannot be earlier than issue date.")
        }
        if (input.lineItems.isEmpty()) {
            return@withContext FinanceInvoiceResult.Failure("At least one invoice line item is required.")
        }
        if (input.additionalChargesCents < 0L) {
            return@withContext FinanceInvoiceResult.Failure("Additional charges cannot be negative.")
        }
        for (item in input.lineItems) {
            if (item.description.trim().length < 2) {
                return@withContext FinanceInvoiceResult.Failure("Each line item requires a description.")
            }
            if (item.quantity <= 0) {
                return@withContext FinanceInvoiceResult.Failure("Line item quantity must be at least 1.")
            }
            if (item.unitPriceCents < 0L) {
                return@withContext FinanceInvoiceResult.Failure("Line item unit price cannot be negative.")
            }
        }

        val customer = database.userDao().getUserById(input.citizenUserId)
            ?: return@withContext FinanceInvoiceResult.Failure("Selected customer account was not found.")

        val totals = calculateInvoiceTotals(
            lineItems = input.lineItems,
            additionalChargesCents = input.additionalChargesCents,
            paidVerifiedCents = 0L
        )
        if (input.issueImmediately && totals.totalCents <= 0L) {
            return@withContext FinanceInvoiceResult.Failure(
                "Issued invoice total must be greater than zero."
            )
        }

        val linkedBooking = input.bookingId?.let { bId ->
            val booking = database.facilityBookingDao().getBookingById(bId)
                ?: return@withContext FinanceInvoiceResult.Failure("Linked facility booking was not found.")
            if (booking.applicationStatus != BookingApplicationStatus.APPROVED.code) {
                return@withContext FinanceInvoiceResult.Failure(
                    "Facility booking ${booking.bookingReference} must be APPROVED before invoicing."
                )
            }
            val existingActive = database.financeDao().getActiveInvoiceForBooking(bId)
            if (existingActive != null && existingActive.invoiceId != input.draftInvoiceId) {
                return@withContext FinanceInvoiceResult.Failure(
                    "Booking ${booking.bookingReference} already has active invoice ${existingActive.invoiceNumber}."
                )
            }
            booking
        }

        val existingDraft = input.draftInvoiceId?.let { id ->
            val found = database.financeDao().getInvoiceById(id)
                ?: return@withContext FinanceInvoiceResult.Failure("Draft invoice not found.")
            if (found.status != InvoiceStatus.DRAFT.code) {
                return@withContext FinanceInvoiceResult.Failure("Only DRAFT invoices can be edited.")
            }
            found
        }

        val now = System.currentTimeMillis()
        val year = LocalDate.now().year
        val status = if (input.issueImmediately) InvoiceStatus.ISSUED else InvoiceStatus.DRAFT
        val cleanNotes = input.notes?.trim()?.takeIf { it.isNotEmpty() }

        var savedInvoiceId = 0L
        var savedInvoiceNumber = ""

        database.withTransaction {
            val dao = database.financeDao()
            if (existingDraft == null) {
                val nextSeq = (dao.getMaxInvoiceId() ?: 0L) + 1L
                savedInvoiceNumber = generateUniqueInvoiceNumber(year, nextSeq)
                savedInvoiceId = dao.insertInvoice(
                    InvoiceEntity(
                        invoiceNumber = savedInvoiceNumber,
                        citizenUserId = customer.userId,
                        customerNameSnapshot = customer.fullName,
                        customerEmailSnapshot = customer.email,
                        customerPhoneSnapshot = customer.phoneNumber,
                        bookingId = linkedBooking?.bookingId,
                        serviceType = input.serviceType.code,
                        serviceReference = cleanServiceRef,
                        title = input.title.trim(),
                        notes = cleanNotes,
                        issueDateEpochDay = input.issueDateEpochDay,
                        dueDateEpochDay = input.dueDateEpochDay,
                        subtotalCents = totals.subtotalCents,
                        chargesCents = totals.chargesCents,
                        totalCents = totals.totalCents,
                        paidVerifiedCents = 0L,
                        overpaymentCents = 0L,
                        outstandingBalanceCents = totals.outstandingBalanceCents,
                        currencyCode = "ZAR",
                        status = status.code,
                        issuedByUserId = if (input.issueImmediately) actingUserId else null,
                        issuedAtEpochMillis = if (input.issueImmediately) now else null,
                        createdByUserId = actingUserId,
                        isDemonstrationData = false,
                        createdAtEpochMillis = now,
                        updatedAtEpochMillis = now
                    )
                )
            } else {
                savedInvoiceId = existingDraft.invoiceId
                savedInvoiceNumber = existingDraft.invoiceNumber
                dao.updateInvoice(
                    existingDraft.copy(
                        citizenUserId = customer.userId,
                        customerNameSnapshot = customer.fullName,
                        customerEmailSnapshot = customer.email,
                        customerPhoneSnapshot = customer.phoneNumber,
                        bookingId = linkedBooking?.bookingId,
                        serviceType = input.serviceType.code,
                        serviceReference = cleanServiceRef,
                        title = input.title.trim(),
                        notes = cleanNotes,
                        issueDateEpochDay = input.issueDateEpochDay,
                        dueDateEpochDay = input.dueDateEpochDay,
                        subtotalCents = totals.subtotalCents,
                        chargesCents = totals.chargesCents,
                        totalCents = totals.totalCents,
                        paidVerifiedCents = 0L,
                        overpaymentCents = 0L,
                        outstandingBalanceCents = totals.outstandingBalanceCents,
                        status = status.code,
                        issuedByUserId = if (input.issueImmediately) actingUserId else null,
                        issuedAtEpochMillis = if (input.issueImmediately) now else null,
                        updatedAtEpochMillis = now
                    )
                )
                dao.deleteLineItemsForInvoice(savedInvoiceId)
            }

            dao.insertLineItems(
                input.lineItems.mapIndexed { index, item ->
                    val qty = item.quantity
                    val unit = item.unitPriceCents
                    InvoiceLineItemEntity(
                        invoiceId = savedInvoiceId,
                        description = item.description.trim(),
                        itemType = item.itemType.code,
                        quantity = qty,
                        unitPriceCents = unit,
                        lineTotalCents = qty.toLong() * unit,
                        displayOrder = index + 1
                    )
                }
            )

            if (input.issueImmediately) {
                recordInvoiceIssuedArtifacts(
                    invoiceId = savedInvoiceId,
                    invoiceNumber = savedInvoiceNumber,
                    totalCents = totals.totalCents,
                    issueDateEpochDay = input.issueDateEpochDay,
                    actingUserId = actingUserId,
                    linkedBooking = linkedBooking,
                    now = now
                )
            }

            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "INVOICE",
                    entityId = savedInvoiceId,
                    action = if (input.issueImmediately) "INVOICE_ISSUED" else "INVOICE_DRAFT_SAVED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "${if (input.issueImmediately) "Issued" else "Saved draft"} invoice $savedInvoiceNumber (${formatCurrencyCents(totals.totalCents)})",
                    details = "Customer: ${customer.fullName}; Service: $cleanServiceRef",
                    createdAtEpochMillis = now
                )
            )
        }

        FinanceInvoiceResult.Success(
            invoiceId = savedInvoiceId,
            invoiceNumber = savedInvoiceNumber,
            message = if (input.issueImmediately) {
                "Invoice $savedInvoiceNumber issued (${formatCurrencyCents(totals.totalCents)})."
            } else {
                "Draft invoice $savedInvoiceNumber saved."
            }
        )
    }

    override suspend fun issueDraftInvoice(
        invoiceId: Long,
        actingUserId: Long
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(actingUserId, "ISSUE_DRAFT_INVOICE", "Blocked non-Finance user from issuing draft invoice #$invoiceId.")
            return@withContext FinanceActionResult.Failure(
                "Only authorized Finance Officers may issue invoices."
            )
        }
        val dao = database.financeDao()
        val invoice = dao.getInvoiceById(invoiceId)
            ?: return@withContext FinanceActionResult.Failure("Invoice not found.")
        if (invoice.status != InvoiceStatus.DRAFT.code) {
            return@withContext FinanceActionResult.Failure("Only DRAFT invoices can be issued.")
        }
        if (invoice.totalCents <= 0L) {
            return@withContext FinanceActionResult.Failure("Invoice total must be greater than zero before issuing.")
        }
        val linkedBooking = invoice.bookingId?.let { bId ->
            val booking = database.facilityBookingDao().getBookingById(bId)
                ?: return@withContext FinanceActionResult.Failure("Linked booking no longer exists.")
            if (booking.applicationStatus != BookingApplicationStatus.APPROVED.code) {
                return@withContext FinanceActionResult.Failure(
                    "Linked booking ${booking.bookingReference} must remain APPROVED to issue an invoice."
                )
            }
            booking
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            dao.updateInvoice(
                invoice.copy(
                    status = InvoiceStatus.ISSUED.code,
                    issuedByUserId = actingUserId,
                    issuedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            recordInvoiceIssuedArtifacts(
                invoiceId = invoice.invoiceId,
                invoiceNumber = invoice.invoiceNumber,
                totalCents = invoice.totalCents,
                issueDateEpochDay = invoice.issueDateEpochDay,
                actingUserId = actingUserId,
                linkedBooking = linkedBooking,
                now = now
            )
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "INVOICE",
                    entityId = invoice.invoiceId,
                    action = "INVOICE_ISSUED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Issued draft invoice ${invoice.invoiceNumber} (${formatCurrencyCents(invoice.totalCents)})",
                    createdAtEpochMillis = now
                )
            )
        }
        FinanceActionResult.Success("Invoice ${invoice.invoiceNumber} has been issued.")
    }

    override suspend fun cancelInvoice(
        invoiceId: Long,
        actingUserId: Long,
        reason: String
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(actingUserId, "CANCEL_INVOICE", "Blocked non-Finance user from cancelling invoice #$invoiceId.")
            return@withContext FinanceActionResult.Failure(
                "Only authorized Finance Officers may cancel municipal invoices."
            )
        }
        ValidationUtils.validateFinanceReason(reason, "Cancellation reason")?.let {
            return@withContext FinanceActionResult.Failure(it)
        }
        val dao = database.financeDao()
        val invoice = dao.getInvoiceById(invoiceId)
            ?: return@withContext FinanceActionResult.Failure("Invoice not found.")
        if (invoice.status == InvoiceStatus.CANCELLED.code) {
            return@withContext FinanceActionResult.Failure("Invoice ${invoice.invoiceNumber} is already cancelled.")
        }
        val payments = dao.getPaymentsForInvoice(invoiceId)
        if (payments.any { it.verificationStatus == PaymentVerificationStatus.VERIFIED.code }) {
            return@withContext FinanceActionResult.Failure(
                "Invoices with verified payments cannot be cancelled directly. Process a refund request first."
            )
        }
        if (payments.any { it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION.code }) {
            return@withContext FinanceActionResult.Failure(
                "Reject or clear pending payment submissions on ${invoice.invoiceNumber} before cancelling."
            )
        }

        val now = System.currentTimeMillis()
        val todayEpochDay = LocalDate.now().toEpochDay()
        val cleanReason = reason.trim()
        database.withTransaction {
            dao.updateInvoice(
                invoice.copy(
                    status = InvoiceStatus.CANCELLED.code,
                    outstandingBalanceCents = 0L,
                    cancellationReason = cleanReason,
                    cancelledByUserId = actingUserId,
                    cancelledAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            if (invoice.status != InvoiceStatus.DRAFT.code) {
                val txnSeq = (dao.getMaxTransactionId() ?: 0L) + 1L
                dao.insertFinancialTransaction(
                    FinancialTransactionEntity(
                        transactionReference = generateUniqueTransactionReference(LocalDate.now().year, txnSeq),
                        invoiceId = invoice.invoiceId,
                        entryType = "INVOICE_CANCELLED",
                        debitCredit = "CREDIT",
                        amountCents = invoice.totalCents,
                        description = "Authorized cancellation of ${invoice.invoiceNumber}: $cleanReason",
                        recordedByUserId = actingUserId,
                        occurredAtEpochDay = todayEpochDay,
                        occurredAtEpochMillis = now
                    )
                )
            }
            invoice.bookingId?.let { bId ->
                val booking = database.facilityBookingDao().getBookingById(bId)
                if (booking != null && booking.confirmationStatus != BookingConfirmationStatus.CONFIRMED.code) {
                    database.facilityBookingDao().updateBooking(
                        booking.copy(
                            paymentStatus = BookingPaymentStatus.NOT_INVOICED.code,
                            invoiceReferenceDemo = null,
                            invoiceIssuedAtEpochMillis = null,
                            updatedAtEpochMillis = now
                        )
                    )
                    database.facilityBookingDao().insertStatusHistory(
                        BookingStatusHistoryEntity(
                            bookingId = bId,
                            previousStatus = booking.applicationStatus,
                            newStatus = booking.applicationStatus,
                            changedByUserId = actingUserId,
                            changeReason = "Finance invoice ${invoice.invoiceNumber} cancelled: $cleanReason",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                }
            }
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "INVOICE",
                    entityId = invoice.invoiceId,
                    action = "INVOICE_CANCELLED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Cancelled invoice ${invoice.invoiceNumber}",
                    details = cleanReason,
                    createdAtEpochMillis = now
                )
            )
        }
        FinanceActionResult.Success("Invoice ${invoice.invoiceNumber} cancelled.")
    }

    override suspend fun issueCreditNoteOrReversal(
        invoiceId: Long,
        actingUserId: Long,
        amountCents: Long,
        reason: String
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "ISSUE_CREDIT_NOTE",
                "Blocked unauthorized user #$actingUserId from issuing credit note on invoice #$invoiceId."
            )
            return@withContext FinanceActionResult.Failure(
                "Only authorized Finance Officers may issue credit notes or invoice reversals."
            )
        }
        ValidationUtils.validateFinanceReason(reason, "Credit note reason")?.let {
            return@withContext FinanceActionResult.Failure(it)
        }
        if (amountCents <= 0L) {
            return@withContext FinanceActionResult.Failure("Credit note amount must be greater than zero.")
        }

        val dao = database.financeDao()
        val invoice = dao.getInvoiceById(invoiceId)
            ?: return@withContext FinanceActionResult.Failure("Invoice not found.")
        val storedStatus = InvoiceStatus.fromCode(invoice.status)
        if (storedStatus == InvoiceStatus.DRAFT || storedStatus == InvoiceStatus.CANCELLED) {
            return@withContext FinanceActionResult.Failure(
                "Credit notes cannot be issued on an invoice in ${storedStatus.displayName} status."
            )
        }
        val existingCredits = dao.getCreditNotesForInvoice(invoiceId)
        val alreadyCredited = existingCredits.sumOf { it.amountCents }
        val maxCreditable = (invoice.totalCents - alreadyCredited).coerceAtLeast(0L)
        if (amountCents > maxCreditable) {
            return@withContext FinanceActionResult.Failure(
                "Credit note amount (${formatCurrencyCents(amountCents)}) exceeds remaining uncredited total (${formatCurrencyCents(maxCreditable)})."
            )
        }

        val payments = dao.getPaymentsForInvoice(invoiceId)
        val paidVerifiedCents = payments
            .filter { it.verificationStatus == PaymentVerificationStatus.VERIFIED.code }
            .sumOf { it.amountCents }

        val newCreditedTotal = alreadyCredited + amountCents
        val collectibleTotal = (invoice.totalCents - newCreditedTotal).coerceAtLeast(0L)
        val newOutstanding = (collectibleTotal - paidVerifiedCents).coerceAtLeast(0L)
        val newOverpayment = (paidVerifiedCents - collectibleTotal).coerceAtLeast(0L)
        val isFullReversal = collectibleTotal == 0L
        val nextStatus = when {
            isFullReversal && paidVerifiedCents == 0L -> InvoiceStatus.CANCELLED
            newOutstanding == 0L && paidVerifiedCents > 0L -> InvoiceStatus.PAID
            paidVerifiedCents > 0L -> InvoiceStatus.PARTIALLY_PAID
            else -> InvoiceStatus.ISSUED
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val cleanReason = reason.trim()
        var creditNoteNo = ""

        database.withTransaction {
            val cnSeq = (dao.getMaxCreditNoteId() ?: 0L) + 1L
            creditNoteNo = String.format(Locale.US, "CN-%04d-%05d", today.year, cnSeq)
            val cnId = dao.insertCreditNote(
                InvoiceCreditNoteEntity(
                    creditNoteNumber = creditNoteNo,
                    invoiceId = invoice.invoiceId,
                    amountCents = amountCents,
                    reason = cleanReason,
                    isFullReversal = isFullReversal,
                    createdByUserId = actingUserId,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            dao.updateInvoice(
                invoice.copy(
                    outstandingBalanceCents = newOutstanding,
                    overpaymentCents = newOverpayment,
                    status = nextStatus.code,
                    cancellationReason = if (nextStatus == InvoiceStatus.CANCELLED) {
                        "Full reversal via $creditNoteNo: $cleanReason"
                    } else {
                        invoice.cancellationReason
                    },
                    cancelledByUserId = if (nextStatus == InvoiceStatus.CANCELLED) actingUserId else invoice.cancelledByUserId,
                    cancelledAtEpochMillis = if (nextStatus == InvoiceStatus.CANCELLED) now else invoice.cancelledAtEpochMillis,
                    updatedAtEpochMillis = now
                )
            )
            val txnSeq = (dao.getMaxTransactionId() ?: 0L) + 1L
            dao.insertFinancialTransaction(
                FinancialTransactionEntity(
                    transactionReference = generateUniqueTransactionReference(today.year, txnSeq),
                    invoiceId = invoice.invoiceId,
                    entryType = if (isFullReversal) "CREDIT_NOTE_FULL_REVERSAL" else "CREDIT_NOTE_PARTIAL",
                    debitCredit = "CREDIT",
                    amountCents = amountCents,
                    description = "Credit note $creditNoteNo against ${invoice.invoiceNumber}: $cleanReason",
                    recordedByUserId = actingUserId,
                    occurredAtEpochDay = today.toEpochDay(),
                    occurredAtEpochMillis = now
                )
            )
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "CREDIT_NOTE",
                    entityId = cnId,
                    action = "CREDIT_NOTE_ISSUED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Issued credit note $creditNoteNo (${formatCurrencyCents(amountCents)}) for ${invoice.invoiceNumber}",
                    details = "FullReversal=$isFullReversal; NewOutstanding=${formatCurrencyCents(newOutstanding)}; Reason=$cleanReason",
                    createdAtEpochMillis = now
                )
            )
            AuditSecurityLogger.recordAuditByActorId(
                database = database,
                actorUserId = actingUserId,
                actionType = AuditActionType.RECORD_CREATED,
                moduleCode = "MOD_07_FINANCE",
                recordReference = creditNoteNo,
                summary = "Issued formal credit note $creditNoteNo for ${invoice.invoiceNumber}",
                details = "Amount=${formatCurrencyCents(amountCents)}; Reason=$cleanReason",
                targetUserId = invoice.citizenUserId,
                timestampEpochMillis = now
            )
        }

        FinanceActionResult.Success(
            "Credit note $creditNoteNo issued for ${formatCurrencyCents(amountCents)}. Original invoice ledger history preserved."
        )
    }

    override fun observeCrossModuleFinanceSummaryForActor(
        actor: AuthenticatedUser?
    ): Flow<FinanceCrossModuleSummary> = flow {
        if (actor == null || !hasFinanceReadAccess(actor.userId)) {
            emit(FinanceCrossModuleSummary())
            return@flow
        }
        emitAll(
            combine(
                database.procurementDao().observeAllPurchaseOrdersWithDetails(),
                database.projectDao().observeAllProjectsWithDetails()
            ) { purchaseOrders, projects ->
                val preparedPos = purchaseOrders.filter {
                    it.purchaseOrder.financeHandoffStatus == FinanceHandoffStatus.PREPARED_FOR_FINANCE.code
                }.map { poRel ->
                    PreparedProcurementPayableItem(
                        purchaseOrderId = poRel.purchaseOrder.purchaseOrderId,
                        poNumber = poRel.purchaseOrder.poNumber,
                        supplierName = poRel.supplier?.name ?: "Supplier #${poRel.purchaseOrder.supplierId}",
                        supplierInvoiceNumber = poRel.purchaseOrder.supplierInvoiceNumber,
                        totalAmountCents = poRel.purchaseOrder.supplierInvoiceAmountCents
                            ?: poRel.purchaseOrder.totalAmountCents,
                        financeHandoffNotes = poRel.purchaseOrder.financeNotes,
                        linkedInvoiceNumber = null
                    )
                }
                val projectExpenditures = projects.flatMap { proj ->
                    proj.expenditures.map { exp ->
                        ProjectExpenditureFinanceItem(
                            expenditureId = exp.expenditureId,
                            expenditureReference = exp.expenditureReference,
                            projectId = exp.projectId,
                            description = exp.description,
                            amountCents = exp.amountCents,
                            categoryCode = exp.categoryCode,
                            approvalReference = exp.approvalReference,
                            incurredEpochDay = exp.incurredEpochDay
                        )
                    }
                }.sortedByDescending { it.incurredEpochDay }
                FinanceCrossModuleSummary(
                    preparedPurchaseOrdersCount = preparedPos.size,
                    preparedPurchaseOrdersTotalCents = preparedPos.sumOf { it.totalAmountCents },
                    preparedPoItems = preparedPos,
                    projectExpendituresCount = projectExpenditures.size,
                    projectExpendituresTotalCents = projectExpenditures.sumOf { it.amountCents },
                    recentProjectExpenditures = projectExpenditures.take(10)
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun generateInvoiceForApprovedBooking(
        bookingId: Long,
        actingUserId: Long,
        additionalChargesCents: Long,
        additionalChargeDescription: String?,
        dueInDays: Long
    ): FinanceInvoiceResult = withContext(Dispatchers.IO) {
        seeder.seedFoundationIfNeeded()
        if (!canGenerateBookingInvoice(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "GENERATE_BOOKING_INVOICE",
                "Blocked unauthorized user from generating invoice for booking #$bookingId."
            )
            return@withContext FinanceInvoiceResult.Failure(
                "Only authorized Finance Officers, Booking Officers, or Administrators may generate a booking invoice."
            )
        }
        val booking = database.facilityBookingDao().getBookingById(bookingId)
            ?: return@withContext FinanceInvoiceResult.Failure("Facility booking not found.")
        if (booking.applicationStatus != BookingApplicationStatus.APPROVED.code) {
            return@withContext FinanceInvoiceResult.Failure(
                "Booking application ${booking.bookingReference} must be APPROVED before generating an invoice."
            )
        }
        if (additionalChargesCents < 0L) {
            return@withContext FinanceInvoiceResult.Failure("Additional charges cannot be negative.")
        }

        val dao = database.financeDao()
        val existingInvoice = dao.getActiveInvoiceForBooking(bookingId)
        if (existingInvoice != null) {
            val now = System.currentTimeMillis()
            if (booking.invoiceReferenceDemo != existingInvoice.invoiceNumber) {
                database.facilityBookingDao().updateBooking(
                    booking.copy(
                        invoiceReferenceDemo = existingInvoice.invoiceNumber,
                        invoiceIssuedAtEpochMillis = existingInvoice.issuedAtEpochMillis ?: now,
                        paymentStatus = if (existingInvoice.status == InvoiceStatus.PAID.code) {
                            BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code
                        } else {
                            BookingPaymentStatus.INVOICE_ISSUED_DEMO.code
                        },
                        updatedAtEpochMillis = now
                    )
                )
            }
            return@withContext FinanceInvoiceResult.Success(
                invoiceId = existingInvoice.invoiceId,
                invoiceNumber = existingInvoice.invoiceNumber,
                message = "Existing Finance invoice ${existingInvoice.invoiceNumber} linked to ${booking.bookingReference}."
            )
        }

        val baseFeeCents = booking.estimatedFeeCents.coerceAtLeast(10_000L) // fallback R100.00 if zero-fee rate configured
        val lineItems = mutableListOf(
            InvoiceLineItemEntity(
                invoiceId = 0L,
                description = "${booking.facilityNameSnapshot} · ${booking.eventType} (${booking.bookingReference})",
                itemType = InvoiceLineItemType.BASE_FEE.code,
                quantity = 1,
                unitPriceCents = baseFeeCents,
                lineTotalCents = baseFeeCents,
                displayOrder = 1
            )
        )
        val extraDesc = additionalChargeDescription?.trim()?.takeIf { it.isNotEmpty() }
        val totalCents = baseFeeCents + additionalChargesCents
        val today = LocalDate.now()
        val issueEpochDay = today.toEpochDay()
        val dueEpochDay = today.plusDays(dueInDays.coerceIn(1L, 90L)).toEpochDay()
        val now = System.currentTimeMillis()

        var createdInvoiceId = 0L
        var createdInvoiceNumber = ""

        database.withTransaction {
            val nextSeq = (dao.getMaxInvoiceId() ?: 0L) + 1L
            createdInvoiceNumber = generateUniqueInvoiceNumber(today.year, nextSeq)
            createdInvoiceId = dao.insertInvoice(
                InvoiceEntity(
                    invoiceNumber = createdInvoiceNumber,
                    citizenUserId = booking.citizenUserId,
                    customerNameSnapshot = booking.applicantName,
                    customerEmailSnapshot = booking.emailAddress,
                    customerPhoneSnapshot = booking.contactNumber,
                    bookingId = booking.bookingId,
                    serviceType = InvoiceServiceType.FACILITY_BOOKING.code,
                    serviceReference = booking.bookingReference,
                    title = "Facility Hire Invoice · ${booking.facilityNameSnapshot}",
                    notes = extraDesc?.let { "Additional charges ($it). " }.orEmpty() +
                        "Generated from approved booking ${booking.bookingReference}. Issuing an invoice does not confirm the booking until Finance verifies payment.",
                    issueDateEpochDay = issueEpochDay,
                    dueDateEpochDay = dueEpochDay,
                    subtotalCents = baseFeeCents,
                    chargesCents = additionalChargesCents,
                    totalCents = totalCents,
                    paidVerifiedCents = 0L,
                    overpaymentCents = 0L,
                    outstandingBalanceCents = totalCents,
                    currencyCode = "ZAR",
                    status = InvoiceStatus.ISSUED.code,
                    issuedByUserId = actingUserId,
                    issuedAtEpochMillis = now,
                    createdByUserId = actingUserId,
                    isDemonstrationData = false,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            dao.insertLineItems(lineItems.map { it.copy(invoiceId = createdInvoiceId) })
            recordInvoiceIssuedArtifacts(
                invoiceId = createdInvoiceId,
                invoiceNumber = createdInvoiceNumber,
                totalCents = totalCents,
                issueDateEpochDay = issueEpochDay,
                actingUserId = actingUserId,
                linkedBooking = booking,
                now = now
            )
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "BOOKING_INTEGRATION",
                    entityId = createdInvoiceId,
                    action = "BOOKING_INVOICE_GENERATED",
                    actorUserId = actingUserId,
                    actorRoleCode = primaryRoleCode(actingUserId),
                    summary = "Generated invoice $createdInvoiceNumber for booking ${booking.bookingReference}",
                    details = "Total ${formatCurrencyCents(totalCents)}; booking confirmation remains AWAITING_PAYMENT_VERIFICATION.",
                    createdAtEpochMillis = now
                )
            )
        }

        FinanceInvoiceResult.Success(
            invoiceId = createdInvoiceId,
            invoiceNumber = createdInvoiceNumber,
            message = "Invoice $createdInvoiceNumber issued for ${booking.bookingReference}. Payment verification by Finance is required before confirmation."
        )
    }

    override suspend fun recordOfficerPayment(
        actingUserId: Long,
        input: RecordPaymentInput
    ): FinancePaymentResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "RECORD_OFFICER_PAYMENT",
                "Blocked non-Finance user from recording payment against invoice #${input.invoiceId}."
            )
            return@withContext FinancePaymentResult.Failure(
                "Only authorized Finance Officers may record municipal counter or bank payments."
            )
        }
        recordPaymentInternal(
            recordedByUserId = actingUserId,
            isCitizenSubmission = false,
            input = input
        )
    }

    override suspend fun submitCitizenPaymentWithProof(
        citizenUserId: Long,
        input: RecordPaymentInput
    ): FinancePaymentResult = withContext(Dispatchers.IO) {
        val user = database.userDao().getUserById(citizenUserId)
        if (user == null || !user.isActive || user.accountStatus != AccountStatus.ACTIVE.code) {
            return@withContext FinancePaymentResult.Failure("Citizen account is inactive or unavailable.")
        }
        val invoice = database.financeDao().getInvoiceById(input.invoiceId)
            ?: return@withContext FinancePaymentResult.Failure("Invoice not found.")
        if (invoice.citizenUserId != citizenUserId) {
            recordRbacDenial(
                citizenUserId,
                "CITIZEN_PAYMENT_OWNERSHIP",
                "Citizen attempted to submit payment proof on invoice #${input.invoiceId} belonging to another user."
            )
            return@withContext FinancePaymentResult.Failure(
                "You may only submit payment proofs for your own municipal invoices."
            )
        }
        if (input.paymentMethod.requiresOfficerForRecording) {
            return@withContext FinancePaymentResult.Failure(
                "${input.paymentMethod.displayName} must be recorded at a municipal office by an authorized Finance Officer."
            )
        }
        if (input.proof == null) {
            return@withContext FinancePaymentResult.Failure(
                "Please attach a proof of payment document. Uploading proof logs a pending submission for Finance verification."
            )
        }
        recordPaymentInternal(
            recordedByUserId = citizenUserId,
            isCitizenSubmission = true,
            input = input
        )
    }

    private suspend fun recordPaymentInternal(
        recordedByUserId: Long,
        isCitizenSubmission: Boolean,
        input: RecordPaymentInput
    ): FinancePaymentResult {
        ValidationUtils.validatePaymentReference(input.paymentReference)?.let {
            return FinancePaymentResult.Failure(it)
        }
        if (input.amountCents <= 0L) {
            return FinancePaymentResult.Failure("Payment amount must be greater than zero.")
        }
        input.proof?.let { proof ->
            if (!AttachmentStorageManager.isValidFinanceProofMetadata(proof.mimeType, proof.fileSizeBytes)) {
                return FinancePaymentResult.Failure(
                    "Proof document \"${proof.fileName}\" has an unsupported format or exceeds 10 MB."
                )
            }
        }

        val dao = database.financeDao()
        val invoice = dao.getInvoiceById(input.invoiceId)
            ?: return FinancePaymentResult.Failure("Invoice not found.")
        val storedStatus = InvoiceStatus.fromCode(invoice.status)
        if (!storedStatus.allowsPaymentRecording) {
            return FinancePaymentResult.Failure(
                "Payments cannot be recorded on an invoice in ${storedStatus.displayName} status."
            )
        }

        val cleanReference = input.paymentReference.trim().uppercase(Locale.US)
        val duplicate = dao.getPaymentByReference(cleanReference)
        if (duplicate != null) {
            val now = System.currentTimeMillis()
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PAYMENT",
                    entityId = duplicate.paymentId,
                    action = "DUPLICATE_PAYMENT_REFERENCE_REJECTED",
                    actorUserId = recordedByUserId,
                    actorRoleCode = primaryRoleCode(recordedByUserId),
                    summary = "Rejected duplicate payment reference $cleanReference",
                    details = "Attempted against ${invoice.invoiceNumber}; already used on invoice #${duplicate.invoiceId}.",
                    createdAtEpochMillis = now
                )
            )
            return FinancePaymentResult.Failure(
                "Duplicate payment reference \"$cleanReference\". A payment with this reference is already recorded."
            )
        }

        val remainingBalance = invoice.outstandingBalanceCents.coerceAtLeast(0L)
        val isUnderpayment = input.amountCents < remainingBalance
        val isOverpayment = input.amountCents > remainingBalance
        val overpaymentCents = (input.amountCents - remainingBalance).coerceAtLeast(0L)
        val now = System.currentTimeMillis()
        val cleanNotes = input.notes?.trim()?.takeIf { it.isNotEmpty() }

        var savedPaymentId = 0L
        database.withTransaction {
            savedPaymentId = dao.insertPayment(
                PaymentEntity(
                    paymentReference = cleanReference,
                    invoiceId = invoice.invoiceId,
                    bookingId = invoice.bookingId,
                    payerUserId = invoice.citizenUserId,
                    recordedByUserId = recordedByUserId,
                    amountCents = input.amountCents,
                    paymentDateEpochDay = input.paymentDateEpochDay,
                    paymentMethod = input.paymentMethod.code,
                    verificationStatus = PaymentVerificationStatus.PENDING_VERIFICATION.code,
                    isUnderpayment = isUnderpayment,
                    isOverpayment = isOverpayment,
                    overpaymentCents = overpaymentCents,
                    notes = cleanNotes,
                    isDemonstrationData = false,
                    recordedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )

            input.proof?.let { proof ->
                dao.insertPaymentProof(
                    PaymentProofEntity(
                        paymentId = savedPaymentId,
                        uploadedByUserId = recordedByUserId,
                        fileName = proof.fileName,
                        relativeStoragePath = proof.relativeStoragePath,
                        mimeType = proof.mimeType,
                        fileSizeBytes = proof.fileSizeBytes,
                        notes = proof.notes?.trim()?.takeIf { it.isNotEmpty() },
                        uploadedAtEpochMillis = now
                    )
                )
            }

            invoice.bookingId?.let { bId ->
                val booking = database.facilityBookingDao().getBookingById(bId)
                if (booking != null && !booking.paymentVerifiedByFinanceDemo) {
                    database.facilityBookingDao().updateBooking(
                        booking.copy(
                            paymentStatus = BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code,
                            updatedAtEpochMillis = now
                        )
                    )
                    database.facilityBookingDao().insertStatusHistory(
                        BookingStatusHistoryEntity(
                            bookingId = bId,
                            previousStatus = booking.applicationStatus,
                            newStatus = booking.applicationStatus,
                            changedByUserId = recordedByUserId,
                            changeReason = if (isCitizenSubmission) {
                                "Citizen submitted unverified payment proof ($cleanReference, ${formatCurrencyCents(input.amountCents)}). Awaiting Finance Officer verification."
                            } else {
                                "Payment ($cleanReference, ${formatCurrencyCents(input.amountCents)}) recorded and awaiting separate Finance Officer verification."
                            },
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                }
            }

            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "PAYMENT",
                    entityId = savedPaymentId,
                    action = if (isCitizenSubmission) "CITIZEN_PAYMENT_PROOF_SUBMITTED" else "PAYMENT_RECORDED",
                    actorUserId = recordedByUserId,
                    actorRoleCode = primaryRoleCode(recordedByUserId),
                    summary = "Recorded ${input.paymentMethod.displayName} $cleanReference (${formatCurrencyCents(input.amountCents)}) for ${invoice.invoiceNumber} [PENDING_VERIFICATION]",
                    details = buildString {
                        if (isUnderpayment) append("Partial/underpayment against balance ${formatCurrencyCents(remainingBalance)}. ")
                        if (isOverpayment) append("Overpayment of ${formatCurrencyCents(overpaymentCents)} detected. ")
                        append("Simulated local payment record only.")
                    },
                    createdAtEpochMillis = now
                )
            )
        }

        val suffix = buildString {
            if (isUnderpayment) append(" Marked as partial payment (${formatCurrencyCents(remainingBalance - input.amountCents)} remaining once verified).")
            if (isOverpayment) append(" Overpayment of ${formatCurrencyCents(overpaymentCents)} flagged for Finance review.")
        }
        return FinancePaymentResult.Success(
            paymentId = savedPaymentId,
            paymentReference = cleanReference,
            message = "Simulated payment $cleanReference recorded and awaiting Finance Officer verification.$suffix"
        )
    }

    override suspend fun verifyOrRejectPayment(
        paymentId: Long,
        actingUserId: Long,
        decision: PaymentVerificationStatus,
        reason: String
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "VERIFY_PAYMENT",
                "Blocked unauthorized user #$actingUserId from verifying/rejecting payment #$paymentId."
            )
            return@withContext FinanceActionResult.Failure(
                "Payment verification and rejection are strictly restricted to Finance Officers."
            )
        }
        if (decision == PaymentVerificationStatus.PENDING_VERIFICATION) {
            return@withContext FinanceActionResult.Failure("Verification decision must be Verified or Rejected.")
        }
        val reasonError = if (decision == PaymentVerificationStatus.REJECTED) {
            ValidationUtils.validateRejectionReason(reason)
        } else {
            ValidationUtils.validateFinanceReason(reason, "Verification note")
        }
        if (reasonError != null) {
            return@withContext FinanceActionResult.Failure(reasonError)
        }

        val dao = database.financeDao()
        val payment = dao.getPaymentById(paymentId)
            ?: return@withContext FinanceActionResult.Failure("Payment record not found.")
        if (payment.verificationStatus != PaymentVerificationStatus.PENDING_VERIFICATION.code) {
            return@withContext FinanceActionResult.Failure(
                "Payment ${payment.paymentReference} has already been reviewed (${payment.verificationStatus})."
            )
        }
        val invoice = dao.getInvoiceById(payment.invoiceId)
            ?: return@withContext FinanceActionResult.Failure("Linked invoice not found.")
        if (invoice.status == InvoiceStatus.CANCELLED.code || invoice.status == InvoiceStatus.DRAFT.code) {
            return@withContext FinanceActionResult.Failure(
                "Cannot verify payments on a ${invoice.status} invoice."
            )
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val cleanReason = reason.trim()

        var message = ""
        database.withTransaction {
            dao.insertPaymentVerification(
                PaymentVerificationEntity(
                    paymentId = payment.paymentId,
                    invoiceId = invoice.invoiceId,
                    verifiedByUserId = actingUserId,
                    decision = decision.code,
                    reason = cleanReason,
                    verifiedAtEpochMillis = now
                )
            )

            if (decision == PaymentVerificationStatus.VERIFIED) {
                val remainingBefore = invoice.outstandingBalanceCents.coerceAtLeast(0L)
                val isUnder = payment.amountCents < remainingBefore
                val isOver = payment.amountCents > remainingBefore
                val overCents = (payment.amountCents - remainingBefore).coerceAtLeast(0L)

                dao.updatePayment(
                    payment.copy(
                        verificationStatus = PaymentVerificationStatus.VERIFIED.code,
                        isUnderpayment = isUnder,
                        isOverpayment = isOver,
                        overpaymentCents = overCents,
                        updatedAtEpochMillis = now
                    )
                )

                val allPayments = dao.getPaymentsForInvoice(invoice.invoiceId)
                val newPaidVerified = allPayments
                    .filter { it.verificationStatus == PaymentVerificationStatus.VERIFIED.code }
                    .sumOf { it.amountCents }
                val totalCredited = dao.getCreditNotesForInvoice(invoice.invoiceId).sumOf { it.amountCents }
                val collectibleTotal = (invoice.totalCents - totalCredited).coerceAtLeast(0L)
                val newOutstanding = (collectibleTotal - newPaidVerified).coerceAtLeast(0L)
                val newTotalOverpayment = (newPaidVerified - collectibleTotal).coerceAtLeast(0L)
                val newInvoiceStatus = if (newOutstanding == 0L) InvoiceStatus.PAID else InvoiceStatus.PARTIALLY_PAID

                dao.updateInvoice(
                    invoice.copy(
                        paidVerifiedCents = newPaidVerified,
                        outstandingBalanceCents = newOutstanding,
                        overpaymentCents = newTotalOverpayment,
                        status = newInvoiceStatus.code,
                        updatedAtEpochMillis = now
                    )
                )

                val txnSeq = (dao.getMaxTransactionId() ?: 0L) + 1L
                dao.insertFinancialTransaction(
                    FinancialTransactionEntity(
                        transactionReference = generateUniqueTransactionReference(today.year, txnSeq),
                        invoiceId = invoice.invoiceId,
                        paymentId = payment.paymentId,
                        entryType = "PAYMENT_VERIFIED",
                        debitCredit = "CREDIT",
                        amountCents = payment.amountCents,
                        description = "Verified ${PaymentMethod.fromCode(payment.paymentMethod).displayName} ${payment.paymentReference} for ${invoice.invoiceNumber}",
                        recordedByUserId = actingUserId,
                        occurredAtEpochDay = today.toEpochDay(),
                        occurredAtEpochMillis = now
                    )
                )

                invoice.bookingId?.let { bId ->
                    val booking = database.facilityBookingDao().getBookingById(bId)
                    if (booking != null && booking.applicationStatus == BookingApplicationStatus.APPROVED.code) {
                        if (newOutstanding == 0L) {
                            database.facilityBookingDao().updateBooking(
                                booking.copy(
                                    paymentStatus = BookingPaymentStatus.PAYMENT_VERIFIED_DEMO.code,
                                    confirmationStatus = BookingConfirmationStatus.CONFIRMED.code,
                                    paymentVerifiedByFinanceDemo = true,
                                    updatedAtEpochMillis = now
                                )
                            )
                            database.bookingAvailabilityHoldDao().releaseHoldsForBooking(bId)
                            database.facilityBookingDao().insertStatusHistory(
                                BookingStatusHistoryEntity(
                                    bookingId = bId,
                                    previousStatus = booking.applicationStatus,
                                    newStatus = booking.applicationStatus,
                                    changedByUserId = actingUserId,
                                    changeReason = "Finance Officer verified payment ${payment.paymentReference} (${formatCurrencyCents(payment.amountCents)}). Invoice settled and booking is now CONFIRMED.",
                                    isCitizenVisible = true,
                                    changedAtEpochMillis = now
                                )
                            )
                            AuditSecurityLogger.recordAuditByActorId(
                                database = database,
                                actorUserId = actingUserId,
                                actionType = AuditActionType.BOOKING_CONFIRMED,
                                moduleCode = "MOD_03_FACILITY_BOOKING",
                                recordReference = booking.bookingReference,
                                summary = "Facility booking ${booking.bookingReference} confirmed after payment settlement (${payment.paymentReference}).",
                                details = "Invoice=${invoice.invoiceNumber}",
                                targetUserId = booking.citizenUserId,
                                timestampEpochMillis = now
                            )
                        } else {
                            val hasMorePending = allPayments.any {
                                it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION.code
                            }
                            database.facilityBookingDao().updateBooking(
                                booking.copy(
                                    paymentStatus = if (hasMorePending) {
                                        BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code
                                    } else {
                                        BookingPaymentStatus.INVOICE_ISSUED_DEMO.code
                                    },
                                    confirmationStatus = BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code,
                                    paymentVerifiedByFinanceDemo = false,
                                    updatedAtEpochMillis = now
                                )
                            )
                            database.facilityBookingDao().insertStatusHistory(
                                BookingStatusHistoryEntity(
                                    bookingId = bId,
                                    previousStatus = booking.applicationStatus,
                                    newStatus = booking.applicationStatus,
                                    changedByUserId = actingUserId,
                                    changeReason = "Partial payment ${payment.paymentReference} verified (${formatCurrencyCents(payment.amountCents)}). Balance remaining: ${formatCurrencyCents(newOutstanding)}; booking remains awaiting full settlement.",
                                    isCitizenVisible = true,
                                    changedAtEpochMillis = now
                                )
                            )
                        }
                    }
                }

                dao.insertAuditLog(
                    FinanceAuditEntity(
                        entityType = "PAYMENT_VERIFICATION",
                        entityId = payment.paymentId,
                        action = "PAYMENT_VERIFIED",
                        actorUserId = actingUserId,
                        actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                        summary = "Verified payment ${payment.paymentReference} (${formatCurrencyCents(payment.amountCents)}) -> ${invoice.invoiceNumber} is ${newInvoiceStatus.displayName}",
                        details = buildString {
                            append("Reason: $cleanReason.")
                            if (newTotalOverpayment > 0L) {
                                append(" Overpayment balance: ${formatCurrencyCents(newTotalOverpayment)}.")
                            }
                        },
                        createdAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = actingUserId,
                    actionType = AuditActionType.PAYMENT_VERIFIED,
                    moduleCode = "MOD_07_FINANCE",
                    recordReference = payment.paymentReference,
                    summary = "Verified payment ${payment.paymentReference} (${formatCurrencyCents(payment.amountCents)}) for ${invoice.invoiceNumber}.",
                    details = "InvoiceStatus=${newInvoiceStatus.displayName}; Reason=$cleanReason",
                    targetUserId = invoice.citizenUserId,
                    timestampEpochMillis = now
                )

                message = buildString {
                    append("Payment ${payment.paymentReference} verified.")
                    if (newOutstanding == 0L) {
                        append(" Invoice ${invoice.invoiceNumber} is now PAID.")
                    } else {
                        append(" Outstanding balance: ${formatCurrencyCents(newOutstanding)}.")
                    }
                    if (newTotalOverpayment > 0L) {
                        append(" Overpayment of ${formatCurrencyCents(newTotalOverpayment)} recorded.")
                    }
                }
            } else {
                dao.updatePayment(
                    payment.copy(
                        verificationStatus = PaymentVerificationStatus.REJECTED.code,
                        updatedAtEpochMillis = now
                    )
                )
                val allPayments = dao.getPaymentsForInvoice(invoice.invoiceId)
                invoice.bookingId?.let { bId ->
                    val booking = database.facilityBookingDao().getBookingById(bId)
                    if (booking != null && !booking.paymentVerifiedByFinanceDemo) {
                        val hasPending = allPayments.any {
                            it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION.code
                        }
                        database.facilityBookingDao().updateBooking(
                            booking.copy(
                                paymentStatus = if (hasPending) {
                                    BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code
                                } else {
                                    BookingPaymentStatus.INVOICE_ISSUED_DEMO.code
                                },
                                confirmationStatus = BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code,
                                updatedAtEpochMillis = now
                            )
                        )
                        database.facilityBookingDao().insertStatusHistory(
                            BookingStatusHistoryEntity(
                                bookingId = bId,
                                previousStatus = booking.applicationStatus,
                                newStatus = booking.applicationStatus,
                                changedByUserId = actingUserId,
                                changeReason = "Payment ${payment.paymentReference} rejected by Finance Officer: $cleanReason",
                                isCitizenVisible = true,
                                changedAtEpochMillis = now
                            )
                        )
                    }
                }
                dao.insertAuditLog(
                    FinanceAuditEntity(
                        entityType = "PAYMENT_VERIFICATION",
                        entityId = payment.paymentId,
                        action = "PAYMENT_REJECTED",
                        actorUserId = actingUserId,
                        actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                        summary = "Rejected payment ${payment.paymentReference}",
                        details = cleanReason,
                        createdAtEpochMillis = now
                    )
                )
                AuditSecurityLogger.recordAuditByActorId(
                    database = database,
                    actorUserId = actingUserId,
                    actionType = AuditActionType.PAYMENT_REJECTED,
                    moduleCode = "MOD_07_FINANCE",
                    recordReference = payment.paymentReference,
                    summary = "Rejected payment ${payment.paymentReference} on ${invoice.invoiceNumber}.",
                    details = cleanReason,
                    targetUserId = invoice.citizenUserId,
                    timestampEpochMillis = now
                )
                message = "Payment ${payment.paymentReference} rejected."
            }
        }

        FinanceActionResult.Success(message)
    }

    override suspend fun requestRefund(
        paymentId: Long,
        actingUserId: Long,
        amountCents: Long,
        reason: String
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        ValidationUtils.validateFinanceReason(reason, "Refund reason")?.let {
            return@withContext FinanceActionResult.Failure(it)
        }
        if (amountCents <= 0L) {
            return@withContext FinanceActionResult.Failure("Refund amount must be greater than zero.")
        }

        val dao = database.financeDao()
        val payment = dao.getPaymentById(paymentId)
            ?: return@withContext FinanceActionResult.Failure("Original payment not found.")

        val isFinanceOfficer = hasFinanceOfficerRole(actingUserId)
        if (!isFinanceOfficer && actingUserId != payment.payerUserId) {
            recordRbacDenial(
                actingUserId,
                "REQUEST_REFUND",
                "Blocked unauthorized user #$actingUserId from requesting refund on payment #$paymentId."
            )
            return@withContext FinanceActionResult.Failure(
                "You may only request a refund for your own verified payments unless you are an authorized Finance Officer."
            )
        }
        if (payment.verificationStatus != PaymentVerificationStatus.VERIFIED.code) {
            return@withContext FinanceActionResult.Failure(
                "Refund requests can only be linked to a VERIFIED payment."
            )
        }

        val existingRefunds = dao.getRefundRequestsForPayment(paymentId)
            .filter { it.refundStatus != RefundStatus.REJECTED.code }
        val alreadyClaimedCents = existingRefunds.sumOf { it.amountCents }
        val remainingRefundableCents = (payment.amountCents - alreadyClaimedCents).coerceAtLeast(0L)
        if (amountCents > remainingRefundableCents) {
            return@withContext FinanceActionResult.Failure(
                "Refund amount (${formatCurrencyCents(amountCents)}) exceeds remaining refundable verified payment (${formatCurrencyCents(remainingRefundableCents)})."
            )
        }

        val now = System.currentTimeMillis()
        val year = LocalDate.now().year
        val cleanReason = reason.trim()
        var refundRef = ""

        database.withTransaction {
            val nextSeq = (dao.getMaxRefundRequestId() ?: 0L) + 1L
            refundRef = generateUniqueRefundReference(year, nextSeq)
            val id = dao.insertRefundRequest(
                RefundRequestEntity(
                    refundReference = refundRef,
                    paymentId = payment.paymentId,
                    invoiceId = payment.invoiceId,
                    bookingId = payment.bookingId,
                    requestedByUserId = actingUserId,
                    reason = cleanReason,
                    amountCents = amountCents,
                    refundStatus = RefundStatus.REQUESTED.code,
                    isDemonstrationData = false,
                    requestedAtEpochMillis = now
                )
            )
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "REFUND_REQUEST",
                    entityId = id,
                    action = "REFUND_REQUESTED",
                    actorUserId = actingUserId,
                    actorRoleCode = primaryRoleCode(actingUserId),
                    summary = "Requested refund $refundRef (${formatCurrencyCents(amountCents)}) against ${payment.paymentReference}",
                    details = cleanReason,
                    createdAtEpochMillis = now
                )
            )
        }

        FinanceActionResult.Success(
            "Refund request $refundRef submitted for Finance Officer review (simulated local workflow)."
        )
    }

    override suspend fun reviewRefundRequest(
        refundRequestId: Long,
        actingUserId: Long,
        approve: Boolean,
        reviewNotes: String
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "REVIEW_REFUND",
                "Blocked non-Finance user #$actingUserId from reviewing refund #$refundRequestId."
            )
            return@withContext FinanceActionResult.Failure(
                "Only authorized Finance Officers may approve or reject refund requests."
            )
        }
        ValidationUtils.validateFinanceReason(reviewNotes, "Review notes")?.let {
            return@withContext FinanceActionResult.Failure(it)
        }
        val dao = database.financeDao()
        val refund = dao.getRefundRequestById(refundRequestId)
            ?: return@withContext FinanceActionResult.Failure("Refund request not found.")
        if (refund.requestedByUserId == actingUserId) {
            recordRbacDenial(
                actingUserId,
                "SELF_APPROVE_REFUND_BLOCKED",
                "Blocked segregation-of-duties violation: requester #$actingUserId attempted to review own refund ${refund.refundReference}."
            )
            AuditSecurityLogger.recordSecurityEvent(
                database = database,
                eventType = SecurityEventType.PRIVILEGE_ESCALATION_BLOCKED,
                severity = SecuritySeverity.HIGH,
                actorUserId = actingUserId,
                actorIdentifier = "User #$actingUserId",
                actorRoleCode = primaryRoleCode(actingUserId) ?: UserRoleType.FINANCE_OFFICER.roleCode,
                moduleCode = "MOD_07_FINANCE",
                recordReference = refund.refundReference,
                description = "Blocked self-review / self-approval attempt on refund ${refund.refundReference}."
            )
            return@withContext FinanceActionResult.Failure(
                "Segregation of duties: You cannot approve or reject a refund request that you submitted yourself."
            )
        }
        if (refund.refundStatus != RefundStatus.REQUESTED.code) {
            return@withContext FinanceActionResult.Failure(
                "Refund ${refund.refundReference} has already been reviewed (${refund.refundStatus})."
            )
        }

        val now = System.currentTimeMillis()
        val nextStatus = if (approve) RefundStatus.APPROVED else RefundStatus.REJECTED
        val cleanNotes = reviewNotes.trim()

        database.withTransaction {
            dao.updateRefundRequest(
                refund.copy(
                    refundStatus = nextStatus.code,
                    reviewedByUserId = actingUserId,
                    reviewNotes = cleanNotes,
                    reviewedAtEpochMillis = now
                )
            )
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "REFUND_REQUEST",
                    entityId = refund.refundRequestId,
                    action = if (approve) "REFUND_APPROVED" else "REFUND_REJECTED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "${nextStatus.displayName} refund ${refund.refundReference} (${formatCurrencyCents(refund.amountCents)})",
                    details = cleanNotes,
                    createdAtEpochMillis = now
                )
            )
        }
        FinanceActionResult.Success("Refund ${refund.refundReference} marked ${nextStatus.displayName}.")
    }

    override suspend fun processSimulatedRefund(
        refundRequestId: Long,
        actingUserId: Long,
        processingNotes: String?
    ): FinanceActionResult = withContext(Dispatchers.IO) {
        if (!hasFinanceOfficerRole(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "PROCESS_REFUND",
                "Blocked non-Finance user #$actingUserId from processing refund #$refundRequestId."
            )
            return@withContext FinanceActionResult.Failure(
                "Only authorized Finance Officers may record refund processing references."
            )
        }
        val dao = database.financeDao()
        val refund = dao.getRefundRequestById(refundRequestId)
            ?: return@withContext FinanceActionResult.Failure("Refund request not found.")
        if (refund.refundStatus != RefundStatus.APPROVED.code) {
            return@withContext FinanceActionResult.Failure(
                "Refund ${refund.refundReference} must be APPROVED before processing."
            )
        }

        val now = System.currentTimeMillis()
        val today = LocalDate.now()
        val processingRef = "REF-SIM-${today.year}-${String.format(Locale.US, "%05d", refund.refundRequestId)}"
        val noteSuffix = processingNotes?.trim()?.takeIf { it.isNotEmpty() }?.let { " | $it" }.orEmpty()
        val combinedNotes = (refund.reviewNotes ?: "") +
            "$noteSuffix [Simulated local reference only — no real bank/gateway transfer occurred]"

        database.withTransaction {
            dao.updateRefundRequest(
                refund.copy(
                    refundStatus = RefundStatus.PROCESSED_SIMULATED.code,
                    processingReference = processingRef,
                    reviewNotes = combinedNotes.trim(),
                    processedAtEpochMillis = now
                )
            )
            val txnSeq = (dao.getMaxTransactionId() ?: 0L) + 1L
            dao.insertFinancialTransaction(
                FinancialTransactionEntity(
                    transactionReference = generateUniqueTransactionReference(today.year, txnSeq),
                    invoiceId = refund.invoiceId,
                    paymentId = refund.paymentId,
                    refundRequestId = refund.refundRequestId,
                    entryType = "REFUND_PROCESSED_SIMULATED",
                    debitCredit = "DEBIT",
                    amountCents = refund.amountCents,
                    description = "Simulated refund $processingRef for ${refund.refundReference} (no real gateway transfer)",
                    recordedByUserId = actingUserId,
                    occurredAtEpochDay = today.toEpochDay(),
                    occurredAtEpochMillis = now
                )
            )
            refund.bookingId?.let { bId ->
                val booking = database.facilityBookingDao().getBookingById(bId)
                if (booking != null) {
                    database.facilityBookingDao().insertStatusHistory(
                        BookingStatusHistoryEntity(
                            bookingId = bId,
                            previousStatus = booking.applicationStatus,
                            newStatus = booking.applicationStatus,
                            changedByUserId = actingUserId,
                            changeReason = "Finance recorded simulated refund reference $processingRef (${formatCurrencyCents(refund.amountCents)}). Local prototype record only.",
                            isCitizenVisible = true,
                            changedAtEpochMillis = now
                        )
                    )
                }
            }
            dao.insertAuditLog(
                FinanceAuditEntity(
                    entityType = "REFUND_REQUEST",
                    entityId = refund.refundRequestId,
                    action = "REFUND_PROCESSED_SIMULATED",
                    actorUserId = actingUserId,
                    actorRoleCode = UserRoleType.FINANCE_OFFICER.roleCode,
                    summary = "Recorded simulated refund $processingRef (${formatCurrencyCents(refund.amountCents)})",
                    details = "No live payment gateway transfer performed.",
                    createdAtEpochMillis = now
                )
            )
        }

        FinanceActionResult.Success(
            "Simulated refund recorded with reference $processingRef. No live bank transfer occurred in this local prototype."
        )
    }

    override suspend fun generateReport(
        actingUserId: Long,
        fromEpochDay: Long,
        toEpochDay: Long,
        todayEpochDay: Long
    ): FinanceReportSnapshot? = withContext(Dispatchers.IO) {
        if (!hasFinanceReadAccess(actingUserId)) {
            recordRbacDenial(
                actingUserId,
                "VIEW_FINANCE_REPORTS",
                "Blocked unauthorized user #$actingUserId from generating Finance report."
            )
            return@withContext null
        }
        val start = minOf(fromEpochDay, toEpochDay)
        val end = maxOf(fromEpochDay, toEpochDay)
        val dao = database.financeDao()

        val allInvoices = dao.getAllInvoicesWithDetails().map { it.toDomain() }
        val allPayments = dao.getAllPaymentsWithDetails().map { it.toDomain() }
        val allRefunds = dao.getAllRefundRequestsWithDetails().map { it.toDomain() }

        val invoicesInPeriod = allInvoices.filter {
            it.issueDateEpochDay in start..end && it.storedStatus != InvoiceStatus.DRAFT
        }
        val nonCancelledInPeriod = invoicesInPeriod.filter { it.storedStatus != InvoiceStatus.CANCELLED }

        val openInvoicesSnapshot = allInvoices.filter {
            val eff = it.effectiveStatus(todayEpochDay)
            eff == InvoiceStatus.ISSUED || eff == InvoiceStatus.PARTIALLY_PAID || eff == InvoiceStatus.OVERDUE
        }
        val overdueInvoicesSnapshot = allInvoices.filter {
            it.effectiveStatus(todayEpochDay) == InvoiceStatus.OVERDUE
        }

        val paymentsInPeriod = allPayments.filter { it.paymentDateEpochDay in start..end }
        val verifiedPaymentsInPeriod = paymentsInPeriod.filter {
            it.verificationStatus == PaymentVerificationStatus.VERIFIED
        }

        val zone = ZoneId.systemDefault()
        val refundsInPeriod = allRefunds.filter { refund ->
            val relevantEpochMillis = refund.processedAtEpochMillis ?: refund.requestedAtEpochMillis
            val refundDay = Instant.ofEpochMilli(relevantEpochMillis).atZone(zone).toLocalDate().toEpochDay()
            refundDay in start..end
        }
        val processedRefundsInPeriod = refundsInPeriod.filter {
            it.status == RefundStatus.PROCESSED_SIMULATED
        }

        val verifiedRev = verifiedPaymentsInPeriod.sumOf { it.amountCents }
        val refundedTot = processedRefundsInPeriod.sumOf { it.amountCents }

        FinanceReportSnapshot(
            fromEpochDay = start,
            toEpochDay = end,
            todayEpochDay = todayEpochDay,
            invoicedCount = nonCancelledInPeriod.size,
            invoicedTotalCents = nonCancelledInPeriod.sumOf { it.totalCents },
            outstandingInvoicesCount = openInvoicesSnapshot.size,
            outstandingTotalCents = openInvoicesSnapshot.sumOf { it.outstandingBalanceCents },
            overdueInvoicesCount = overdueInvoicesSnapshot.size,
            overdueTotalCents = overdueInvoicesSnapshot.sumOf { it.outstandingBalanceCents },
            verifiedPaymentsCount = verifiedPaymentsInPeriod.size,
            verifiedRevenueCents = verifiedRev,
            pendingVerificationPaymentsCount = paymentsInPeriod.count {
                it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION
            },
            processedRefundsCount = processedRefundsInPeriod.size,
            processedRefundsTotalCents = refundedTot,
            netRevenueAfterRefundsCents = verifiedRev - refundedTot,
            invoicesInPeriod = invoicesInPeriod,
            paymentsInPeriod = paymentsInPeriod,
            refundsInPeriod = refundsInPeriod
        )
    }

    private suspend fun recordInvoiceIssuedArtifacts(
        invoiceId: Long,
        invoiceNumber: String,
        totalCents: Long,
        issueDateEpochDay: Long,
        actingUserId: Long,
        linkedBooking: com.municipal.msmp.data.local.entity.FacilityBookingEntity?,
        now: Long
    ) {
        val dao = database.financeDao()
        val txnSeq = (dao.getMaxTransactionId() ?: 0L) + 1L
        dao.insertFinancialTransaction(
            FinancialTransactionEntity(
                transactionReference = generateUniqueTransactionReference(LocalDate.now().year, txnSeq),
                invoiceId = invoiceId,
                entryType = "INVOICE_ISSUED",
                debitCredit = "DEBIT",
                amountCents = totalCents,
                description = "Issued invoice $invoiceNumber (${formatCurrencyCents(totalCents)})",
                recordedByUserId = actingUserId,
                occurredAtEpochDay = issueDateEpochDay,
                occurredAtEpochMillis = now
            )
        )
        linkedBooking?.let { booking ->
            database.facilityBookingDao().updateBooking(
                booking.copy(
                    paymentStatus = BookingPaymentStatus.INVOICE_ISSUED_DEMO.code,
                    confirmationStatus = BookingConfirmationStatus.AWAITING_PAYMENT_VERIFICATION.code,
                    invoiceReferenceDemo = invoiceNumber,
                    invoiceIssuedAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            database.facilityBookingDao().insertStatusHistory(
                BookingStatusHistoryEntity(
                    bookingId = booking.bookingId,
                    previousStatus = booking.applicationStatus,
                    newStatus = booking.applicationStatus,
                    changedByUserId = actingUserId,
                    changeReason = "Finance invoice $invoiceNumber issued (${formatCurrencyCents(totalCents)}). Awaiting payment & Finance Officer verification before confirmation.",
                    isCitizenVisible = true,
                    changedAtEpochMillis = now
                )
            )
        }
    }

    private suspend fun generateUniqueInvoiceNumber(year: Int, startSeq: Long): String {
        var seq = startSeq
        val dao = database.financeDao()
        while (true) {
            val candidate = String.format(Locale.US, "INV-%04d-%05d", year, seq)
            if (dao.getInvoiceByNumber(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueRefundReference(year: Int, startSeq: Long): String {
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "RFD-%04d-%05d", year, seq)
            val exists = database.financeDao().getAllRefundRequestsWithDetails()
                .any { it.refundRequest.refundReference.equals(candidate, ignoreCase = true) }
            if (!exists) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueTransactionReference(year: Int, startSeq: Long): String {
        var seq = startSeq
        val existing = database.financeDao().getAllFinancialTransactions()
            .map { it.transactionReference.uppercase(Locale.US) }
            .toSet()
        while (true) {
            val candidate = String.format(Locale.US, "TXN-%04d-%05d", year, seq)
            if (!existing.contains(candidate)) return candidate
            seq += 1L
        }
    }

    private suspend fun hasFinanceOfficerRole(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive || userWithRoles.user.accountStatus != AccountStatus.ACTIVE.code) {
            return false
        }
        return userWithRoles.roles.any { UserRoleType.fromCode(it.roleCode) == UserRoleType.FINANCE_OFFICER }
    }

    private suspend fun hasFinanceReadAccess(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive || userWithRoles.user.accountStatus != AccountStatus.ACTIVE.code) {
            return false
        }
        return userWithRoles.roles.any {
            val role = UserRoleType.fromCode(it.roleCode)
            role == UserRoleType.FINANCE_OFFICER || role == UserRoleType.AUDITOR
        }
    }

    private suspend fun canGenerateBookingInvoice(userId: Long): Boolean {
        val userWithRoles = database.userDao().getUserWithRolesById(userId) ?: return false
        if (!userWithRoles.user.isActive || userWithRoles.user.accountStatus != AccountStatus.ACTIVE.code) {
            return false
        }
        return userWithRoles.roles.any {
            val role = UserRoleType.fromCode(it.roleCode)
            role == UserRoleType.FINANCE_OFFICER ||
                role == UserRoleType.BOOKING_OFFICER ||
                role == UserRoleType.ADMINISTRATOR ||
                role == UserRoleType.DEPARTMENT_MANAGER
        }
    }

    private suspend fun primaryRoleCode(userId: Long): String? =
        database.userDao().getUserWithRolesById(userId)?.roles?.firstOrNull()?.roleCode

    private suspend fun recordRbacDenial(userId: Long, action: String, details: String) {
        database.financeDao().insertAuditLog(
            FinanceAuditEntity(
                entityType = "RBAC_ACCESS",
                entityId = userId,
                action = "PERMISSION_DENIED_$action",
                actorUserId = userId.takeIf { database.userDao().getUserById(it) != null },
                actorRoleCode = primaryRoleCode(userId),
                summary = "Blocked unauthorized Finance action: $action",
                details = details,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
    }

    private fun InvoiceWithDetails.toDomain(): InvoiceDetail = InvoiceDetail(
        invoiceId = invoice.invoiceId,
        invoiceNumber = invoice.invoiceNumber,
        citizenUserId = invoice.citizenUserId,
        customerNameSnapshot = invoice.customerNameSnapshot,
        customerEmailSnapshot = invoice.customerEmailSnapshot,
        customerPhoneSnapshot = invoice.customerPhoneSnapshot,
        bookingId = invoice.bookingId,
        serviceType = InvoiceServiceType.fromCode(invoice.serviceType),
        serviceReference = invoice.serviceReference,
        title = invoice.title,
        notes = invoice.notes,
        issueDateEpochDay = invoice.issueDateEpochDay,
        dueDateEpochDay = invoice.dueDateEpochDay,
        subtotalCents = invoice.subtotalCents,
        chargesCents = invoice.chargesCents,
        totalCents = invoice.totalCents,
        paidVerifiedCents = invoice.paidVerifiedCents,
        overpaymentCents = invoice.overpaymentCents,
        outstandingBalanceCents = invoice.outstandingBalanceCents,
        currencyCode = invoice.currencyCode,
        storedStatus = InvoiceStatus.fromCode(invoice.status),
        cancellationReason = invoice.cancellationReason,
        cancelledByUserId = invoice.cancelledByUserId,
        cancelledAtEpochMillis = invoice.cancelledAtEpochMillis,
        issuedByUserId = invoice.issuedByUserId,
        issuedAtEpochMillis = invoice.issuedAtEpochMillis,
        createdByUserId = invoice.createdByUserId,
        isDemonstrationData = invoice.isDemonstrationData,
        createdAtEpochMillis = invoice.createdAtEpochMillis,
        updatedAtEpochMillis = invoice.updatedAtEpochMillis,
        lineItems = lineItems.sortedBy { it.displayOrder }.map { item ->
            InvoiceLineItem(
                lineItemId = item.lineItemId,
                invoiceId = item.invoiceId,
                description = item.description,
                itemType = InvoiceLineItemType.fromCode(item.itemType),
                quantity = item.quantity,
                unitPriceCents = item.unitPriceCents,
                lineTotalCents = item.lineTotalCents,
                displayOrder = item.displayOrder
            )
        },
        payments = payments.sortedByDescending { it.payment.recordedAtEpochMillis }.map { it.toDomain() },
        refundRequests = refundRequests.sortedByDescending { it.requestedAtEpochMillis }.map { it.toSummary() },
        transactions = transactions.sortedByDescending { it.occurredAtEpochMillis }.map { txn ->
            FinancialTransactionItem(
                transactionId = txn.transactionId,
                transactionReference = txn.transactionReference,
                invoiceId = txn.invoiceId,
                paymentId = txn.paymentId,
                refundRequestId = txn.refundRequestId,
                entryType = txn.entryType,
                debitCredit = txn.debitCredit,
                amountCents = txn.amountCents,
                description = txn.description,
                recordedByUserId = txn.recordedByUserId,
                occurredAtEpochDay = txn.occurredAtEpochDay,
                occurredAtEpochMillis = txn.occurredAtEpochMillis
            )
        },
        creditNotes = creditNotes.sortedByDescending { it.createdAtEpochMillis }.map { cn ->
            InvoiceCreditNoteItem(
                creditNoteId = cn.creditNoteId,
                creditNoteNumber = cn.creditNoteNumber,
                invoiceId = cn.invoiceId,
                amountCents = cn.amountCents,
                reason = cn.reason,
                isFullReversal = cn.isFullReversal,
                createdByUserId = cn.createdByUserId,
                isDemonstrationData = cn.isDemonstrationData,
                createdAtEpochMillis = cn.createdAtEpochMillis
            )
        },
        creditedTotalCents = creditNotes.sumOf { it.amountCents }
    )

    private fun PaymentWithDetails.toDomain(): PaymentDetail = PaymentDetail(
        paymentId = payment.paymentId,
        paymentReference = payment.paymentReference,
        invoiceId = payment.invoiceId,
        invoiceNumber = invoice?.invoiceNumber,
        bookingId = payment.bookingId,
        payerUserId = payment.payerUserId,
        recordedByUserId = payment.recordedByUserId,
        amountCents = payment.amountCents,
        paymentDateEpochDay = payment.paymentDateEpochDay,
        paymentMethod = PaymentMethod.fromCode(payment.paymentMethod),
        verificationStatus = PaymentVerificationStatus.fromCode(payment.verificationStatus),
        isUnderpayment = payment.isUnderpayment,
        isOverpayment = payment.isOverpayment,
        overpaymentCents = payment.overpaymentCents,
        notes = payment.notes,
        isDemonstrationData = payment.isDemonstrationData,
        recordedAtEpochMillis = payment.recordedAtEpochMillis,
        updatedAtEpochMillis = payment.updatedAtEpochMillis,
        proofs = proofs.sortedByDescending { it.uploadedAtEpochMillis }.map { p ->
            PaymentProofItem(
                proofId = p.proofId,
                paymentId = p.paymentId,
                uploadedByUserId = p.uploadedByUserId,
                fileName = p.fileName,
                relativeStoragePath = p.relativeStoragePath,
                mimeType = p.mimeType,
                fileSizeBytes = p.fileSizeBytes,
                notes = p.notes,
                uploadedAtEpochMillis = p.uploadedAtEpochMillis
            )
        },
        verifications = verifications.sortedByDescending { it.verifiedAtEpochMillis }.map { v ->
            PaymentVerificationRecord(
                verificationId = v.verificationId,
                paymentId = v.paymentId,
                invoiceId = v.invoiceId,
                verifiedByUserId = v.verifiedByUserId,
                decision = PaymentVerificationStatus.fromCode(v.decision),
                reason = v.reason,
                verifiedAtEpochMillis = v.verifiedAtEpochMillis
            )
        },
        refundRequests = refundRequests.sortedByDescending { it.requestedAtEpochMillis }.map { it.toSummary() }
    )

    private fun RefundRequestEntity.toSummary(): RefundRequestSummary = RefundRequestSummary(
        refundRequestId = refundRequestId,
        refundReference = refundReference,
        paymentId = paymentId,
        invoiceId = invoiceId,
        bookingId = bookingId,
        requestedByUserId = requestedByUserId,
        reason = reason,
        amountCents = amountCents,
        status = RefundStatus.fromCode(refundStatus),
        reviewedByUserId = reviewedByUserId,
        reviewNotes = reviewNotes,
        processingReference = processingReference,
        isDemonstrationData = isDemonstrationData,
        requestedAtEpochMillis = requestedAtEpochMillis,
        reviewedAtEpochMillis = reviewedAtEpochMillis,
        processedAtEpochMillis = processedAtEpochMillis
    )

    private fun RefundRequestWithDetails.toDomain(): RefundRequestDetail = RefundRequestDetail(
        refundRequestId = refundRequest.refundRequestId,
        refundReference = refundRequest.refundReference,
        paymentId = refundRequest.paymentId,
        paymentReference = payment?.paymentReference ?: "#${refundRequest.paymentId}",
        originalPaymentAmountCents = payment?.amountCents ?: refundRequest.amountCents,
        invoiceId = refundRequest.invoiceId,
        invoiceNumber = invoice?.invoiceNumber ?: "#${refundRequest.invoiceId}",
        bookingId = refundRequest.bookingId,
        requestedByUserId = refundRequest.requestedByUserId,
        reason = refundRequest.reason,
        amountCents = refundRequest.amountCents,
        status = RefundStatus.fromCode(refundRequest.refundStatus),
        reviewedByUserId = refundRequest.reviewedByUserId,
        reviewNotes = refundRequest.reviewNotes,
        processingReference = refundRequest.processingReference,
        isDemonstrationData = refundRequest.isDemonstrationData,
        requestedAtEpochMillis = refundRequest.requestedAtEpochMillis,
        reviewedAtEpochMillis = refundRequest.reviewedAtEpochMillis,
        processedAtEpochMillis = refundRequest.processedAtEpochMillis
    )
}
