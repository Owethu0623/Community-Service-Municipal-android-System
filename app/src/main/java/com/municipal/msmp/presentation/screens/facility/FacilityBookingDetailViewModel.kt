package com.municipal.msmp.presentation.screens.facility

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.BookingDocumentType
import com.municipal.msmp.domain.model.FacilityBookingActionResult
import com.municipal.msmp.domain.model.FacilityBookingDetail
import com.municipal.msmp.domain.model.InvoiceDetail
import com.municipal.msmp.domain.model.StagedBookingDocumentDraft
import com.municipal.msmp.domain.repository.FacilityBookingRepository
import com.municipal.msmp.domain.repository.FinanceRepository
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FacilityBookingDetailUiState(
    val isLoading: Boolean = true,
    val booking: FacilityBookingDetail? = null,
    val linkedInvoice: InvoiceDetail? = null,
    val isSubmittingAction: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null,
    val loadErrorMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FacilityBookingDetailViewModel(
    private val bookingId: Long,
    private val repository: FacilityBookingRepository,
    private val attachmentStorageManager: AttachmentStorageManager,
    private val sessionManager: SessionManager,
    private val financeRepository: FinanceRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(FacilityBookingDetailUiState())
    val uiState: StateFlow<FacilityBookingDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val invoiceFlow = financeRepository?.observeLatestInvoiceForBooking(bookingId) ?: flowOf(null)
                combine(
                    sessionManager.currentUser.flatMapLatest { user ->
                        if (user == null) flowOf(null)
                        else repository.observeCitizenBookingDetail(bookingId, user.userId)
                    },
                    invoiceFlow
                ) { booking, linkedInvoice -> booking to linkedInvoice }
                    .collect { (booking, linkedInvoice) ->
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                booking = booking,
                                linkedInvoice = linkedInvoice,
                                loadErrorMessage = if (booking == null) {
                                    "Booking record not found for the signed-in citizen."
                                } else {
                                    null
                                }
                            )
                        }
                    }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loadErrorMessage = exception.message ?: "Unable to load booking details."
                    )
                }
            }
        }
    }

    fun uploadDocument(uri: Uri?, documentType: BookingDocumentType) {
        if (uri == null) return
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            when (val stored = attachmentStorageManager.copyPickedBookingDocumentToManagedStorage(uri)) {
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update {
                        it.copy(isSubmittingAction = false, actionErrorMessage = stored.message)
                    }
                }
                is StoredAttachmentResult.Success -> {
                    val result = repository.uploadCitizenDocument(
                        bookingId = bookingId,
                        citizenUserId = user.userId,
                        draft = StagedBookingDocumentDraft(
                            localId = UUID.randomUUID().toString(),
                            documentType = documentType,
                            fileName = stored.fileName,
                            relativeStoragePath = stored.relativeStoragePath,
                            mimeType = stored.mimeType,
                            fileSizeBytes = stored.fileSizeBytes
                        )
                    )
                    applyActionResult(result)
                }
            }
        }
    }

    fun requestCancellation(reason: String) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            val result = repository.requestCitizenCancellation(
                bookingId = bookingId,
                citizenUserId = user.userId,
                reason = reason
            )
            applyActionResult(result)
        }
    }

    fun requestDateTimeChange(
        newDateEpochDay: Long,
        newStartMinutes: Int,
        newEndMinutes: Int,
        reason: String
    ) {
        val user = sessionManager.currentUser.value ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true, actionErrorMessage = null, actionSuccessMessage = null) }
            val result = repository.requestCitizenDateTimeChange(
                bookingId = bookingId,
                citizenUserId = user.userId,
                newDateEpochDay = newDateEpochDay,
                newStartMinutes = newStartMinutes,
                newEndMinutes = newEndMinutes,
                reason = reason
            )
            applyActionResult(result)
        }
    }

    private fun applyActionResult(result: FacilityBookingActionResult) {
        when (result) {
            is FacilityBookingActionResult.Success -> {
                _uiState.update {
                    it.copy(isSubmittingAction = false, actionSuccessMessage = result.message)
                }
            }
            is FacilityBookingActionResult.Failure -> {
                _uiState.update {
                    it.copy(isSubmittingAction = false, actionErrorMessage = result.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            bookingId: Long,
            repository: FacilityBookingRepository,
            attachmentStorageManager: AttachmentStorageManager,
            sessionManager: SessionManager,
            financeRepository: FinanceRepository? = null
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return FacilityBookingDetailViewModel(
                    bookingId = bookingId,
                    repository = repository,
                    attachmentStorageManager = attachmentStorageManager,
                    sessionManager = sessionManager,
                    financeRepository = financeRepository
                ) as T
            }
        }
    }
}
