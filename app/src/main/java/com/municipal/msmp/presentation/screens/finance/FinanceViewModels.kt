package com.municipal.msmp.presentation.screens.finance

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.CreateInvoiceInput
import com.municipal.msmp.domain.model.FinanceActionResult
import com.municipal.msmp.domain.model.FinanceCustomerOption
import com.municipal.msmp.domain.model.FinanceDashboardStats
import com.municipal.msmp.domain.model.FinanceInvoiceResult
import com.municipal.msmp.domain.model.FinancePaymentResult
import com.municipal.msmp.domain.model.FinanceReportSnapshot
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.InvoiceLineItemInput
import com.municipal.msmp.domain.model.InvoiceLineItemType
import com.municipal.msmp.domain.model.InvoiceServiceType
import com.municipal.msmp.domain.model.InvoiceStatus
import com.municipal.msmp.domain.model.PaymentDetail
import com.municipal.msmp.domain.model.PaymentMethod
import com.municipal.msmp.domain.model.PaymentVerificationStatus
import com.municipal.msmp.domain.model.RecordPaymentInput
import com.municipal.msmp.domain.model.RefundRequestDetail
import com.municipal.msmp.domain.model.RefundStatus
import com.municipal.msmp.domain.model.StagedPaymentProofInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import com.municipal.msmp.domain.repository.FinanceRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 1. Finance Officer Dashboard ViewModel
data class FinanceDashboardUiState(
    val isLoading: Boolean = true,
    val officerName: String = "Finance Officer",
    val stats: FinanceDashboardStats = FinanceDashboardStats(),
    val pendingVerificationPayments: List<PaymentDetail> = emptyList(),
    val overdueInvoices: List<InvoiceDetail> = emptyList(),
    val approvedBookingsAwaitingInvoice: List<Pair<Long, String>> = emptyList(),
    val pendingRefunds: List<RefundRequestDetail> = emptyList(),
    val errorMessage: String? = null
)

class FinanceDashboardViewModel(
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceDashboardUiState())
    val uiState: StateFlow<FinanceDashboardUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                val todayEpochDay = LocalDate.now().toEpochDay()
                val bookingsQueue = financeRepository.getApprovedBookingsAwaitingInvoice()
                combine(
                    sessionManager.currentUser,
                    financeRepository.observeDashboardStats(todayEpochDay),
                    financeRepository.observeAllInvoices(),
                    financeRepository.observeAllPayments(),
                    financeRepository.observeAllRefundRequests()
                ) { user, stats, invoices, payments, refunds ->
                    FinanceDashboardUiState(
                        isLoading = false,
                        officerName = user?.fullName ?: "Finance Officer",
                        stats = stats,
                        pendingVerificationPayments = payments.filter {
                            it.verificationStatus == PaymentVerificationStatus.PENDING_VERIFICATION
                        }.take(5),
                        overdueInvoices = invoices.filter {
                            it.effectiveStatus(todayEpochDay) == InvoiceStatus.OVERDUE
                        }.take(5),
                        approvedBookingsAwaitingInvoice = bookingsQueue,
                        pendingRefunds = refunds.filter {
                            it.status == RefundStatus.REQUESTED || it.status == RefundStatus.APPROVED
                        }.take(5),
                        errorMessage = null
                    )
                }.collect { newState ->
                    _uiState.value = newState
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Unable to load finance dashboard."
                    )
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceDashboardViewModel(financeRepository, sessionManager) as T
            }
        }
    }
}

// 2. Finance Invoices List ViewModel
data class FinanceInvoicesUiState(
    val isLoading: Boolean = true,
    val allInvoices: List<InvoiceDetail> = emptyList(),
    val filteredInvoices: List<InvoiceDetail> = emptyList(),
    val approvedBookingsAwaitingInvoice: List<Pair<Long, String>> = emptyList(),
    val searchQuery: String = "",
    val selectedStatusFilter: InvoiceStatus? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class FinanceInvoicesViewModel(
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceInvoicesUiState())
    val uiState: StateFlow<FinanceInvoicesUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            try {
                val awaiting = financeRepository.getApprovedBookingsAwaitingInvoice()
                financeRepository.observeAllInvoices().collect { list ->
                    _uiState.update { current ->
                        val updated = current.copy(
                            isLoading = false,
                            allInvoices = list,
                            approvedBookingsAwaitingInvoice = awaiting
                        )
                        updated.copy(
                            filteredInvoices = applyFilter(
                                list,
                                updated.searchQuery,
                                updated.selectedStatusFilter
                            )
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, actionErrorMessage = exception.message ?: "Unable to load invoices.")
                }
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredInvoices = applyFilter(current.allInvoices, query, current.selectedStatusFilter)
            )
        }
    }

    fun onStatusFilterSelected(status: InvoiceStatus?) {
        _uiState.update { current ->
            current.copy(
                selectedStatusFilter = status,
                filteredInvoices = applyFilter(current.allInvoices, current.searchQuery, status)
            )
        }
    }

    fun generateInvoiceForBooking(bookingId: Long) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.generateInvoiceForApprovedBooking(bookingId, officer.userId)) {
                is FinanceInvoiceResult.Success -> {
                    val refreshedBookings = financeRepository.getApprovedBookingsAwaitingInvoice()
                    _uiState.update {
                        it.copy(
                            isSubmittingAction = false,
                            approvedBookingsAwaitingInvoice = refreshedBookings,
                            actionSuccessMessage = res.message
                        )
                    }
                }
                is FinanceInvoiceResult.Failure -> {
                    _uiState.update {
                        it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                    }
                }
            }
        }
    }

    private fun applyFilter(
        list: List<InvoiceDetail>,
        query: String,
        status: InvoiceStatus?
    ): List<InvoiceDetail> {
        val today = LocalDate.now().toEpochDay()
        val q = query.trim().lowercase(Locale.US)
        return list.filter { inv ->
            val matchesStatus = status == null || inv.effectiveStatus(today) == status
            val matchesQuery = q.isEmpty() ||
                inv.invoiceNumber.lowercase(Locale.US).contains(q) ||
                inv.customerNameSnapshot.lowercase(Locale.US).contains(q) ||
                inv.serviceReference.lowercase(Locale.US).contains(q) ||
                inv.title.lowercase(Locale.US).contains(q)
            matchesStatus && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceInvoicesViewModel(financeRepository, sessionManager) as T
            }
        }
    }
}

// 3. Create / Edit Draft Invoice ViewModel
data class EditableLineItemDraft(
    val id: Int,
    val description: String = "",
    val itemType: InvoiceLineItemType = InvoiceLineItemType.BASE_FEE,
    val quantityText: String = "1",
    val unitPriceRandsText: String = ""
)

data class FinanceCreateInvoiceUiState(
    val isLoading: Boolean = true,
    val customers: List<FinanceCustomerOption> = emptyList(),
    val selectedCustomerId: Long? = null,
    val linkedBookingId: Long? = null,
    val serviceType: InvoiceServiceType = InvoiceServiceType.OTHER_MUNICIPAL_SERVICE,
    val serviceReference: String = "",
    val title: String = "",
    val notes: String = "",
    val dueInDaysText: String = "14",
    val additionalChargesRandsText: String = "0.00",
    val lineItems: List<EditableLineItemDraft> = listOf(EditableLineItemDraft(id = 1)),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

class FinanceCreateInvoiceViewModel(
    private val bookingId: Long?,
    private val financeRepository: FinanceRepository,
    private val bookingRepository: FacilityBookingRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceCreateInvoiceUiState())
    val uiState: StateFlow<FinanceCreateInvoiceUiState> = _uiState.asStateFlow()
    private var nextLineId = 2

    init {
        viewModelScope.launch {
            try {
                val customers = financeRepository.listCustomerOptions()
                val booking = bookingId?.let {
                    bookingRepository.observeOperationalBookingDetail(it).let { flow ->
                        var loaded: com.municipal.msmp.domain.model.FacilityBookingDetail? = null
                        flow.collect { detail ->
                            loaded = detail
                            return@collect
                        }
                        loaded
                    }
                }
                _uiState.update {
                    if (booking != null) {
                        val rands = String.format(Locale.US, "%.2f", booking.estimatedFeeCents.coerceAtLeast(10_000L) / 100.0)
                        it.copy(
                            isLoading = false,
                            customers = customers,
                            selectedCustomerId = booking.citizenUserId,
                            linkedBookingId = booking.bookingId,
                            serviceType = InvoiceServiceType.FACILITY_BOOKING,
                            serviceReference = booking.bookingReference,
                            title = "Facility Hire · ${booking.facilityNameSnapshot}",
                            notes = "Generated for approved booking ${booking.bookingReference} (${booking.formattedSlot}).",
                            lineItems = listOf(
                                EditableLineItemDraft(
                                    id = 1,
                                    description = "${booking.facilityNameSnapshot} · ${booking.eventType}",
                                    itemType = InvoiceLineItemType.BASE_FEE,
                                    quantityText = "1",
                                    unitPriceRandsText = rands
                                )
                            )
                        )
                    } else {
                        it.copy(
                            isLoading = false,
                            customers = customers,
                            selectedCustomerId = customers.firstOrNull()?.userId
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Unable to prepare invoice form.")
                }
            }
        }
    }

    fun selectCustomer(userId: Long) = _uiState.update { it.copy(selectedCustomerId = userId) }
    fun selectServiceType(type: InvoiceServiceType) = _uiState.update { it.copy(serviceType = type) }
    fun onServiceReferenceChanged(value: String) = _uiState.update { it.copy(serviceReference = value) }
    fun onTitleChanged(value: String) = _uiState.update { it.copy(title = value) }
    fun onNotesChanged(value: String) = _uiState.update { it.copy(notes = value) }
    fun onDueInDaysChanged(value: String) = _uiState.update { it.copy(dueInDaysText = value) }
    fun onAdditionalChargesChanged(value: String) = _uiState.update { it.copy(additionalChargesRandsText = value) }

    fun addLineItem() {
        val newId = nextLineId++
        _uiState.update {
            it.copy(lineItems = it.lineItems + EditableLineItemDraft(id = newId))
        }
    }

    fun removeLineItem(id: Int) {
        _uiState.update { state ->
            if (state.lineItems.size <= 1) state
            else state.copy(lineItems = state.lineItems.filterNot { it.id == id })
        }
    }

    fun updateLineItem(id: Int, transform: (EditableLineItemDraft) -> EditableLineItemDraft) {
        _uiState.update { state ->
            state.copy(lineItems = state.lineItems.map { if (it.id == id) transform(it) else it })
        }
    }

    fun submit(issueImmediately: Boolean, onSuccess: (Long) -> Unit) {
        val officer = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        val customerId = state.selectedCustomerId
        if (customerId == null) {
            _uiState.update { it.copy(errorMessage = "Select a customer account.") }
            return
        }
        val parsedItems = state.lineItems.map { draft ->
            val qty = draft.quantityText.trim().toIntOrNull() ?: 0
            val cents = parseRandsToCents(draft.unitPriceRandsText) ?: -1L
            InvoiceLineItemInput(
                description = draft.description,
                itemType = draft.itemType,
                quantity = qty,
                unitPriceCents = cents
            )
        }
        val chargesCents = parseRandsToCents(state.additionalChargesRandsText)
        if (chargesCents == null || chargesCents < 0L) {
            _uiState.update { it.copy(errorMessage = "Enter a valid non-negative additional charges amount.") }
            return
        }
        val dueInDays = state.dueInDaysText.trim().toLongOrNull()?.coerceIn(0L, 180L) ?: 14L
        val today = LocalDate.now()

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result = financeRepository.createOrUpdateInvoice(
                actingUserId = officer.userId,
                input = CreateInvoiceInput(
                    citizenUserId = customerId,
                    bookingId = state.linkedBookingId,
                    serviceType = state.serviceType,
                    serviceReference = state.serviceReference,
                    title = state.title,
                    notes = state.notes,
                    issueDateEpochDay = today.toEpochDay(),
                    dueDateEpochDay = today.plusDays(dueInDays).toEpochDay(),
                    lineItems = parsedItems,
                    additionalChargesCents = chargesCents,
                    issueImmediately = issueImmediately
                )
            )
            when (result) {
                is FinanceInvoiceResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess(result.invoiceId)
                }
                is FinanceInvoiceResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = result.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            bookingId: Long?,
            financeRepository: FinanceRepository,
            bookingRepository: FacilityBookingRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceCreateInvoiceViewModel(
                    bookingId,
                    financeRepository,
                    bookingRepository,
                    sessionManager
                ) as T
            }
        }
    }
}

// 4. Finance Officer Invoice Detail ViewModel
data class FinanceInvoiceDetailUiState(
    val isLoading: Boolean = true,
    val invoice: InvoiceDetail? = null,
    val paymentRefInput: String = "",
    val paymentAmountRandsInput: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
    val paymentNotesInput: String = "",
    val stagedProof: StagedPaymentProofInput? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val loadErrorMessage: String? = null
)

class FinanceInvoiceDetailViewModel(
    private val invoiceId: Long,
    private val financeRepository: FinanceRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceInvoiceDetailUiState())
    val uiState: StateFlow<FinanceInvoiceDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                financeRepository.observeInvoiceDetail(invoiceId).collect { invoice ->
                    _uiState.update { current ->
                        val suggestedAmount = if (current.paymentAmountRandsInput.isBlank() &&
                            invoice != null &&
                            invoice.outstandingBalanceCents > 0L
                        ) {
                            String.format(Locale.US, "%.2f", invoice.outstandingBalanceCents / 100.0)
                        } else {
                            current.paymentAmountRandsInput
                        }
                        current.copy(
                            isLoading = false,
                            invoice = invoice,
                            paymentAmountRandsInput = suggestedAmount,
                            loadErrorMessage = if (invoice == null) "Invoice not found." else null
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadErrorMessage = exception.message ?: "Unable to load invoice.")
                }
            }
        }
    }

    fun onPaymentRefChanged(value: String) = _uiState.update { it.copy(paymentRefInput = value) }
    fun onPaymentAmountChanged(value: String) = _uiState.update { it.copy(paymentAmountRandsInput = value) }
    fun onPaymentMethodSelected(method: PaymentMethod) = _uiState.update { it.copy(paymentMethod = method) }
    fun onPaymentNotesChanged(value: String) = _uiState.update { it.copy(paymentNotesInput = value) }

    fun attachProofUri(uri: Uri?) {
        if (uri == null) return
        when (val res = attachmentStorageManager.copyPickedFinanceProofToManagedStorage(uri)) {
            is StoredAttachmentResult.Success -> {
                _uiState.update {
                    it.copy(
                        stagedProof = StagedPaymentProofInput(
                            fileName = res.fileName,
                            relativeStoragePath = res.relativeStoragePath,
                            mimeType = res.mimeType,
                            fileSizeBytes = res.fileSizeBytes
                        ),
                        actionErrorMessage = null
                    )
                }
            }
            is StoredAttachmentResult.ValidationError -> {
                _uiState.update { it.copy(actionErrorMessage = res.message) }
            }
        }
    }

    fun clearStagedProof() = _uiState.update { it.copy(stagedProof = null) }

    fun issueDraftInvoice() {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            applyResult(financeRepository.issueDraftInvoice(invoiceId, officer.userId))
        }
    }

    fun cancelInvoice(reason: String) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            applyResult(financeRepository.cancelInvoice(invoiceId, officer.userId, reason))
        }
    }

    fun recordOfficerPayment() {
        val officer = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        val cents = parseRandsToCents(state.paymentAmountRandsInput)
        if (cents == null || cents <= 0L) {
            _uiState.update { it.copy(actionErrorMessage = "Enter a valid positive payment amount.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (
                val res = financeRepository.recordOfficerPayment(
                    actingUserId = officer.userId,
                    input = RecordPaymentInput(
                        invoiceId = invoiceId,
                        paymentReference = state.paymentRefInput,
                        amountCents = cents,
                        paymentDateEpochDay = LocalDate.now().toEpochDay(),
                        paymentMethod = state.paymentMethod,
                        notes = state.paymentNotesInput,
                        proof = state.stagedProof
                    )
                )
            ) {
                is FinancePaymentResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        paymentRefInput = "",
                        paymentNotesInput = "",
                        stagedProof = null,
                        actionSuccessMessage = res.message
                    )
                }
                is FinancePaymentResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    fun requestRefund(paymentId: Long, amountRandsText: String, reason: String) {
        val user = sessionManager.currentUser.value ?: return
        val cents = parseRandsToCents(amountRandsText)
        if (cents == null || cents <= 0L) {
            _uiState.update { it.copy(actionErrorMessage = "Enter a valid positive refund amount.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            applyResult(financeRepository.requestRefund(paymentId, user.userId, cents, reason))
        }
    }

    private fun applyResult(res: FinanceActionResult) {
        when (res) {
            is FinanceActionResult.Success -> _uiState.update {
                it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
            }
            is FinanceActionResult.Failure -> _uiState.update {
                it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            invoiceId: Long,
            financeRepository: FinanceRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceInvoiceDetailViewModel(
                    invoiceId,
                    financeRepository,
                    attachmentStorageManager,
                    sessionManager
                ) as T
            }
        }
    }
}

// 5. Payments Queue ViewModel
data class FinancePaymentsUiState(
    val isLoading: Boolean = true,
    val allPayments: List<PaymentDetail> = emptyList(),
    val filteredPayments: List<PaymentDetail> = emptyList(),
    val selectedStatus: PaymentVerificationStatus? = PaymentVerificationStatus.PENDING_VERIFICATION,
    val searchQuery: String = "",
    val errorMessage: String? = null
)

class FinancePaymentsViewModel(
    private val financeRepository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinancePaymentsUiState())
    val uiState: StateFlow<FinancePaymentsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                financeRepository.observeAllPayments().collect { payments ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            allPayments = payments,
                            filteredPayments = applyFilter(payments, current.selectedStatus, current.searchQuery)
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Unable to load payments.")
                }
            }
        }
    }

    fun onStatusSelected(status: PaymentVerificationStatus?) {
        _uiState.update { current ->
            current.copy(
                selectedStatus = status,
                filteredPayments = applyFilter(current.allPayments, status, current.searchQuery)
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            current.copy(
                searchQuery = query,
                filteredPayments = applyFilter(current.allPayments, current.selectedStatus, query)
            )
        }
    }

    private fun applyFilter(
        payments: List<PaymentDetail>,
        status: PaymentVerificationStatus?,
        query: String
    ): List<PaymentDetail> {
        val q = query.trim().lowercase(Locale.US)
        return payments.filter { p ->
            val matchesStatus = status == null || p.verificationStatus == status
            val matchesQuery = q.isEmpty() ||
                p.paymentReference.lowercase(Locale.US).contains(q) ||
                (p.invoiceNumber?.lowercase(Locale.US)?.contains(q) == true)
            matchesStatus && matchesQuery
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinancePaymentsViewModel(financeRepository) as T
            }
        }
    }
}

// 6. Payment Verification Detail ViewModel
data class FinancePaymentDetailUiState(
    val isLoading: Boolean = true,
    val payment: PaymentDetail? = null,
    val isFinanceOfficer: Boolean = false,
    val reasonInput: String = "",
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val loadErrorMessage: String? = null
)

class FinancePaymentDetailViewModel(
    private val paymentId: Long,
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinancePaymentDetailUiState())
    val uiState: StateFlow<FinancePaymentDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                combine(
                    sessionManager.currentUser,
                    financeRepository.observePaymentDetail(paymentId)
                ) { user, payment -> user to payment }
                    .collect { (user, payment) ->
                        val isFinance = user?.activeRole == UserRoleType.FINANCE_OFFICER ||
                            (user?.assignedRoles?.contains(UserRoleType.FINANCE_OFFICER) == true)
                        _uiState.update { current ->
                            current.copy(
                                isLoading = false,
                                payment = payment,
                                isFinanceOfficer = isFinance,
                                loadErrorMessage = if (payment == null) "Payment record not found." else null
                            )
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadErrorMessage = exception.message ?: "Unable to load payment.")
                }
            }
        }
    }

    fun onReasonChanged(value: String) = _uiState.update { it.copy(reasonInput = value) }

    fun submitDecision(decision: PaymentVerificationStatus) {
        val user = sessionManager.currentUser.value ?: return
        val reason = _uiState.value.reasonInput
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.verifyOrRejectPayment(paymentId, user.userId, decision, reason)) {
                is FinanceActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, reasonInput = "", actionSuccessMessage = res.message)
                }
                is FinanceActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    fun requestRefund(amountRandsText: String, reason: String) {
        val user = sessionManager.currentUser.value ?: return
        val cents = parseRandsToCents(amountRandsText)
        if (cents == null || cents <= 0L) {
            _uiState.update { it.copy(actionErrorMessage = "Enter a valid positive refund amount.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.requestRefund(paymentId, user.userId, cents, reason)) {
                is FinanceActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is FinanceActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            paymentId: Long,
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinancePaymentDetailViewModel(paymentId, financeRepository, sessionManager) as T
            }
        }
    }
}

// 7. Refunds Management ViewModel
data class FinanceRefundsUiState(
    val isLoading: Boolean = true,
    val allRefunds: List<RefundRequestDetail> = emptyList(),
    val filteredRefunds: List<RefundRequestDetail> = emptyList(),
    val selectedStatus: RefundStatus? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class FinanceRefundsViewModel(
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceRefundsUiState())
    val uiState: StateFlow<FinanceRefundsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                financeRepository.observeAllRefundRequests().collect { refunds ->
                    _uiState.update { current ->
                        current.copy(
                            isLoading = false,
                            allRefunds = refunds,
                            filteredRefunds = if (current.selectedStatus == null) refunds
                            else refunds.filter { it.status == current.selectedStatus }
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, actionErrorMessage = exception.message ?: "Unable to load refunds.")
                }
            }
        }
    }

    fun selectStatusFilter(status: RefundStatus?) {
        _uiState.update { current ->
            current.copy(
                selectedStatus = status,
                filteredRefunds = if (status == null) current.allRefunds
                else current.allRefunds.filter { it.status == status }
            )
        }
    }

    fun reviewRefund(refundRequestId: Long, approve: Boolean, notes: String) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.reviewRefundRequest(refundRequestId, officer.userId, approve, notes)) {
                is FinanceActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is FinanceActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    fun processRefund(refundRequestId: Long, notes: String?) {
        val officer = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.processSimulatedRefund(refundRequestId, officer.userId, notes)) {
                is FinanceActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is FinanceActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceRefundsViewModel(financeRepository, sessionManager) as T
            }
        }
    }
}

// 8. Finance Reports ViewModel
data class FinanceReportsUiState(
    val isLoading: Boolean = true,
    val fromEpochDay: Long = LocalDate.now().minusDays(30).toEpochDay(),
    val toEpochDay: Long = LocalDate.now().toEpochDay(),
    val report: FinanceReportSnapshot? = null,
    val errorMessage: String? = null
)

class FinanceReportsViewModel(
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceReportsUiState())
    val uiState: StateFlow<FinanceReportsUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun applyRangePresetDays(daysBack: Long) {
        val today = LocalDate.now()
        val from = if (daysBack <= 0L) today else today.minusDays(daysBack)
        _uiState.update {
            it.copy(fromEpochDay = from.toEpochDay(), toEpochDay = today.toEpochDay())
        }
        loadReport()
    }

    fun applyYearToDate() {
        val today = LocalDate.now()
        val startOfYear = today.withDayOfYear(1)
        _uiState.update {
            it.copy(fromEpochDay = startOfYear.toEpochDay(), toEpochDay = today.toEpochDay())
        }
        loadReport()
    }

    fun loadReport() {
        val officer = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val snap = financeRepository.generateReport(
                    actingUserId = officer.userId,
                    fromEpochDay = state.fromEpochDay,
                    toEpochDay = state.toEpochDay
                )
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        report = snap,
                        errorMessage = if (snap == null) "Finance Officer authorization required to generate reports." else null
                    )
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Failed to generate report.")
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FinanceReportsViewModel(financeRepository, sessionManager) as T
            }
        }
    }
}

// 9. Citizen Invoices List & Detail ViewModels
data class CitizenInvoicesUiState(
    val isLoading: Boolean = true,
    val invoices: List<InvoiceDetail> = emptyList(),
    val refunds: List<RefundRequestDetail> = emptyList(),
    val errorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CitizenInvoicesViewModel(
    private val financeRepository: FinanceRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CitizenInvoicesUiState())
    val uiState: StateFlow<CitizenInvoicesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                sessionManager.currentUser
                    .flatMapLatest { user ->
                        if (user == null) {
                            flowOf(emptyList<InvoiceDetail>() to emptyList())
                        } else {
                            combine(
                                financeRepository.observeCitizenInvoices(user.userId),
                                financeRepository.observeRefundRequestsForUser(user.userId)
                            ) { invoices, refunds -> invoices to refunds }
                        }
                    }
                    .collect { (invoices, refunds) ->
                        _uiState.update {
                            it.copy(isLoading = false, invoices = invoices, refunds = refunds, errorMessage = null)
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = exception.message ?: "Unable to load your invoices.")
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            financeRepository: FinanceRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CitizenInvoicesViewModel(financeRepository, sessionManager) as T
            }
        }
    }
}

data class CitizenInvoiceDetailUiState(
    val isLoading: Boolean = true,
    val invoice: InvoiceDetail? = null,
    val paymentRefInput: String = "",
    val paymentAmountRandsInput: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.EFT_BANK_TRANSFER,
    val paymentNotesInput: String = "",
    val stagedProof: StagedPaymentProofInput? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val loadErrorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CitizenInvoiceDetailViewModel(
    private val invoiceId: Long,
    private val financeRepository: FinanceRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(CitizenInvoiceDetailUiState())
    val uiState: StateFlow<CitizenInvoiceDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                sessionManager.currentUser
                    .flatMapLatest { user ->
                        if (user == null) flowOf(null)
                        else financeRepository.observeCitizenInvoiceDetail(invoiceId, user.userId)
                    }
                    .collect { invoice ->
                        _uiState.update { current ->
                            val suggestedAmount = if (current.paymentAmountRandsInput.isBlank() &&
                                invoice != null &&
                                invoice.outstandingBalanceCents > 0L
                            ) {
                                String.format(Locale.US, "%.2f", invoice.outstandingBalanceCents / 100.0)
                            } else {
                                current.paymentAmountRandsInput
                            }
                            current.copy(
                                isLoading = false,
                                invoice = invoice,
                                paymentAmountRandsInput = suggestedAmount,
                                loadErrorMessage = if (invoice == null) "Invoice not found for signed-in citizen." else null
                            )
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadErrorMessage = exception.message ?: "Unable to load invoice.")
                }
            }
        }
    }

    fun onPaymentRefChanged(value: String) = _uiState.update { it.copy(paymentRefInput = value) }
    fun onPaymentAmountChanged(value: String) = _uiState.update { it.copy(paymentAmountRandsInput = value) }
    fun onPaymentMethodSelected(method: PaymentMethod) = _uiState.update { it.copy(paymentMethod = method) }
    fun onPaymentNotesChanged(value: String) = _uiState.update { it.copy(paymentNotesInput = value) }

    fun attachProofUri(uri: Uri?) {
        if (uri == null) return
        when (val res = attachmentStorageManager.copyPickedFinanceProofToManagedStorage(uri)) {
            is StoredAttachmentResult.Success -> {
                _uiState.update {
                    it.copy(
                        stagedProof = StagedPaymentProofInput(
                            fileName = res.fileName,
                            relativeStoragePath = res.relativeStoragePath,
                            mimeType = res.mimeType,
                            fileSizeBytes = res.fileSizeBytes
                        ),
                        actionErrorMessage = null
                    )
                }
            }
            is StoredAttachmentResult.ValidationError -> {
                _uiState.update { it.copy(actionErrorMessage = res.message) }
            }
        }
    }

    fun clearStagedProof() = _uiState.update { it.copy(stagedProof = null) }

    fun submitPaymentProof() {
        val user = sessionManager.currentUser.value ?: return
        val state = _uiState.value
        val cents = parseRandsToCents(state.paymentAmountRandsInput)
        if (cents == null || cents <= 0L) {
            _uiState.update { it.copy(actionErrorMessage = "Enter a valid positive payment amount.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (
                val res = financeRepository.submitCitizenPaymentWithProof(
                    citizenUserId = user.userId,
                    input = RecordPaymentInput(
                        invoiceId = invoiceId,
                        paymentReference = state.paymentRefInput,
                        amountCents = cents,
                        paymentDateEpochDay = LocalDate.now().toEpochDay(),
                        paymentMethod = state.paymentMethod,
                        notes = state.paymentNotesInput,
                        proof = state.stagedProof
                    )
                )
            ) {
                is FinancePaymentResult.Success -> _uiState.update {
                    it.copy(
                        isSubmittingAction = false,
                        paymentRefInput = "",
                        paymentNotesInput = "",
                        stagedProof = null,
                        actionSuccessMessage = res.message
                    )
                }
                is FinancePaymentResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    fun requestRefund(paymentId: Long, amountRandsText: String, reason: String) {
        val user = sessionManager.currentUser.value ?: return
        val cents = parseRandsToCents(amountRandsText)
        if (cents == null || cents <= 0L) {
            _uiState.update { it.copy(actionErrorMessage = "Enter a valid positive refund amount.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val res = financeRepository.requestRefund(paymentId, user.userId, cents, reason)) {
                is FinanceActionResult.Success -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = res.message)
                }
                is FinanceActionResult.Failure -> _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = res.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            invoiceId: Long,
            financeRepository: FinanceRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return CitizenInvoiceDetailViewModel(
                    invoiceId,
                    financeRepository,
                    attachmentStorageManager,
                    sessionManager
                ) as T
            }
        }
    }
}

internal fun parseRandsToCents(input: String): Long? {
    val clean = input.trim().replace(",", ".").replace("R", "", ignoreCase = true).trim()
    if (clean.isEmpty()) return null
    val parsed = clean.toBigDecimalOrNull() ?: return null
    return try {
        parsed.movePointRight(2).toLong()
    } catch (_: Exception) {
        null
    }
}
