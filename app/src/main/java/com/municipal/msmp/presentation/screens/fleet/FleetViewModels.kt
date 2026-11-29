package com.municipal.msmp.presentation.screens.fleet

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.storage.StoredAttachmentResult
import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.AttachVehicleDocumentInput
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.CompleteVehicleMaintenanceInput
import com.municipal.msmp.domain.model.FleetActionResult
import com.municipal.msmp.domain.model.FleetDashboardSummary
import com.municipal.msmp.domain.model.FleetDepartmentOption
import com.municipal.msmp.domain.model.FleetEmployeeOption
import com.municipal.msmp.domain.model.FleetMaintenanceRequestOption
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.FleetReportSummary
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.RecordFuelTransactionInput
import com.municipal.msmp.domain.model.RecordTripInput
import com.municipal.msmp.domain.model.RecordVehicleMaintenanceInput
import com.municipal.msmp.domain.model.RecordVehicleServiceInput
import com.municipal.msmp.domain.model.RegisterDriverInput
import com.municipal.msmp.domain.model.RegisterVehicleInput
import com.municipal.msmp.domain.model.ReturnVehicleInput
import com.municipal.msmp.domain.model.UpdateVehicleInput
import com.municipal.msmp.domain.model.UpdateVehicleStatusInput
import com.municipal.msmp.domain.model.VehicleAssignmentItem
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleDetail
import com.municipal.msmp.domain.model.VehicleDocumentType
import com.municipal.msmp.domain.model.VehicleDriverItem
import com.municipal.msmp.domain.model.VehicleMaintenanceType
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleServiceType
import com.municipal.msmp.domain.model.VehicleSummary
import com.municipal.msmp.domain.model.VehicleTripItem
import com.municipal.msmp.domain.model.VehicleType
import com.municipal.msmp.domain.repository.FleetRepository
import java.time.LocalDate
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class FleetDashboardUiState(
    val isLoading: Boolean = true,
    val officerName: String = "Fleet Officer",
    val summary: FleetDashboardSummary = FleetDashboardSummary(),
    val drivers: List<VehicleDriverItem> = emptyList(),
    val departments: List<FleetDepartmentOption> = emptyList(),
    val employees: List<FleetEmployeeOption> = emptyList(),
    val hasAccess: Boolean = true,
    val canManageVehicles: Boolean = false,
    val canManageAssignments: Boolean = false,
    val canViewReports: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FleetDashboardViewModel(
    private val repository: FleetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FleetDashboardUiState())
    val uiState: StateFlow<FleetDashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                sessionManager.currentUser.flatMapLatest { user ->
                    repository.observeFleetDashboard(user)
                },
                repository.observeDrivers(),
                repository.observeActiveDepartments(),
                repository.observeEmployeeOptions()
            ) { user, summary, drivers, departments, employees ->
                FleetTuple5(user, summary, drivers, departments, employees)
            }.collect { (user, summary, drivers, departments, employees) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        officerName = user?.fullName ?: "Fleet Officer",
                        summary = summary,
                        drivers = drivers,
                        departments = departments,
                        employees = employees,
                        hasAccess = FleetPolicy.canAccessFleet(user),
                        canManageVehicles = FleetPolicy.canManageVehicleRegister(user),
                        canManageAssignments = FleetPolicy.canManageAssignments(user),
                        canViewReports = FleetPolicy.canViewFleetReports(user)
                    )
                }
            }
        }
    }

    fun registerDriver(input: RegisterDriverInput, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = repository.registerDriver(sessionManager.currentUser.value, input)) {
                is FleetActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is FleetActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(actionMessage = null, actionError = null) }
    }

    companion object {
        fun provideFactory(
            repository: FleetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FleetDashboardViewModel(repository, sessionManager) as T
        }
    }
}

data class FleetVehiclesUiState(
    val isLoading: Boolean = true,
    val allVehicles: List<VehicleSummary> = emptyList(),
    val departments: List<FleetDepartmentOption> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: VehicleOperationalStatus? = null,
    val selectedDepartmentId: Long? = null,
    val selectedFuelType: FuelType? = null,
    val attentionOnly: Boolean = false,
    val canManageVehicles: Boolean = false
) {
    val filteredVehicles: List<VehicleSummary>
        get() {
            val q = searchQuery.trim().lowercase(Locale.US)
            return allVehicles.filter { v ->
                val matchesStatus = selectedStatus == null || v.operationalStatus == selectedStatus
                val matchesDept = selectedDepartmentId == null || v.departmentId == selectedDepartmentId
                val matchesFuel = selectedFuelType == null || v.fuelType == selectedFuelType
                val matchesAttention = !attentionOnly ||
                    v.isServiceOverdue ||
                    v.isLicenceExpiringSoonOrExpired ||
                    v.isInsuranceExpiringSoonOrExpired ||
                    v.isRoadworthyExpiringSoonOrExpired ||
                    v.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE ||
                    v.operationalStatus == VehicleOperationalStatus.OUT_OF_SERVICE
                val matchesQuery = q.isEmpty() ||
                    v.fleetNumber.lowercase(Locale.US).contains(q) ||
                    v.registrationNumber.lowercase(Locale.US).contains(q) ||
                    v.make.lowercase(Locale.US).contains(q) ||
                    v.model.lowercase(Locale.US).contains(q) ||
                    v.departmentName.lowercase(Locale.US).contains(q) ||
                    (v.assignedDriverName?.lowercase(Locale.US)?.contains(q) == true)
                matchesStatus && matchesDept && matchesFuel && matchesAttention && matchesQuery
            }
        }
}

class FleetVehiclesViewModel(
    private val repository: FleetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FleetVehiclesUiState())
    val uiState: StateFlow<FleetVehiclesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeVehicles(),
                repository.observeActiveDepartments()
            ) { user, vehicles, departments ->
                Triple(user, vehicles, departments)
            }.collect { (user, vehicles, departments) ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        allVehicles = vehicles,
                        departments = departments,
                        canManageVehicles = FleetPolicy.canManageVehicleRegister(user)
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectStatus(status: VehicleOperationalStatus?) {
        _uiState.update { it.copy(selectedStatus = status) }
    }

    fun selectDepartment(departmentId: Long?) {
        _uiState.update { it.copy(selectedDepartmentId = departmentId) }
    }

    fun selectFuelType(fuelType: FuelType?) {
        _uiState.update { it.copy(selectedFuelType = fuelType) }
    }

    fun toggleAttentionOnly() {
        _uiState.update { it.copy(attentionOnly = !it.attentionOnly) }
    }

    companion object {
        fun provideFactory(
            repository: FleetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FleetVehiclesViewModel(repository, sessionManager) as T
        }
    }
}

data class RegisterOrEditVehicleUiState(
    val isLoading: Boolean = true,
    val isEditMode: Boolean = false,
    val vehicleId: Long? = null,
    val departments: List<FleetDepartmentOption> = emptyList(),
    val fleetNumber: String = "",
    val registrationNumber: String = "",
    val vehicleType: VehicleType = VehicleType.BAKKIE,
    val make: String = "",
    val model: String = "",
    val modelYear: String = LocalDate.now().year.toString(),
    val vinNumber: String = "",
    val selectedDepartmentId: Long? = null,
    val currentMileageKm: String = "0",
    val fuelType: FuelType = FuelType.DIESEL,
    val tankCapacityLitres: String = "80",
    val licenceExpiryDate: String = LocalDate.now().plusYears(1).toString(),
    val insuranceExpiryDate: String = LocalDate.now().plusYears(1).toString(),
    val roadworthyExpiryDate: String = LocalDate.now().plusYears(1).toString(),
    val serviceIntervalKm: String = "15000",
    val serviceIntervalDays: String = "180",
    val nextServiceDueDate: String = LocalDate.now().plusDays(180).toString(),
    val nextServiceDueMileageKm: String = "15000",
    val conditionRating: VehicleConditionRating = VehicleConditionRating.GOOD,
    val operationalStatus: VehicleOperationalStatus = VehicleOperationalStatus.AVAILABLE,
    val homeDepot: String = "Civic Fleet Depot",
    val notes: String = "",
    val updateReason: String = "",
    val canManageVehicles: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val savedVehicleId: Long? = null
)

class RegisterOrEditVehicleViewModel(
    private val vehicleId: Long?,
    private val repository: FleetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegisterOrEditVehicleUiState(
            isEditMode = vehicleId != null,
            vehicleId = vehicleId
        )
    )
    val uiState: StateFlow<RegisterOrEditVehicleUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val departments = repository.observeActiveDepartments().firstOrNull().orEmpty()
            val user = sessionManager.currentUser.value
            val existing = if (vehicleId != null) {
                repository.observeVehicleDetail(vehicleId).firstOrNull()
            } else {
                null
            }
            _uiState.update { state ->
                if (existing != null) {
                    val s = existing.summary
                    state.copy(
                        isLoading = false,
                        departments = departments,
                        fleetNumber = s.fleetNumber,
                        registrationNumber = s.registrationNumber,
                        vehicleType = s.vehicleType,
                        make = s.make,
                        model = s.model,
                        modelYear = s.modelYear.toString(),
                        vinNumber = existing.vinNumber.orEmpty(),
                        selectedDepartmentId = s.departmentId,
                        currentMileageKm = s.currentMileageKm.toString(),
                        fuelType = s.fuelType,
                        tankCapacityLitres = existing.tankCapacityLitres?.toString().orEmpty(),
                        licenceExpiryDate = LocalDate.ofEpochDay(s.licenceExpiryEpochDay).toString(),
                        insuranceExpiryDate = LocalDate.ofEpochDay(s.insuranceExpiryEpochDay).toString(),
                        roadworthyExpiryDate = s.roadworthyExpiryEpochDay?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty(),
                        serviceIntervalKm = existing.serviceIntervalKm.toString(),
                        serviceIntervalDays = existing.serviceIntervalDays.toString(),
                        nextServiceDueDate = s.nextServiceDueDateEpochDay?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty(),
                        nextServiceDueMileageKm = s.nextServiceDueMileageKm?.toString().orEmpty(),
                        conditionRating = s.conditionRating,
                        operationalStatus = s.operationalStatus,
                        homeDepot = s.homeDepot,
                        notes = existing.notes.orEmpty(),
                        canManageVehicles = FleetPolicy.canManageVehicleRegister(user)
                    )
                } else {
                    state.copy(
                        isLoading = false,
                        departments = departments,
                        selectedDepartmentId = state.selectedDepartmentId ?: departments.firstOrNull()?.departmentId,
                        canManageVehicles = FleetPolicy.canManageVehicleRegister(user)
                    )
                }
            }
        }
    }

    fun updateField(transform: (RegisterOrEditVehicleUiState) -> RegisterOrEditVehicleUiState) {
        _uiState.update { transform(it).copy(errorMessage = null) }
    }

    fun saveVehicle() {
        val s = _uiState.value
        val deptId = s.selectedDepartmentId
        if (deptId == null) {
            _uiState.update { it.copy(errorMessage = "Select an owning department.") }
            return
        }
        val year = s.modelYear.trim().toIntOrNull()
        if (year == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid numeric model year.") }
            return
        }
        val mileage = s.currentMileageKm.trim().toLongOrNull()
        if (mileage == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid numeric odometer reading.") }
            return
        }
        val tank = if (s.tankCapacityLitres.isBlank()) null else s.tankCapacityLitres.trim().toDoubleOrNull()
        if (s.tankCapacityLitres.isNotBlank() && tank == null) {
            _uiState.update { it.copy(errorMessage = "Enter a valid numeric tank capacity in litres.") }
            return
        }
        val licenceDay = FleetPolicy.parseIsoDateEpochDay(s.licenceExpiryDate)
        val insuranceDay = FleetPolicy.parseIsoDateEpochDay(s.insuranceExpiryDate)
        if (licenceDay == null || insuranceDay == null) {
            _uiState.update { it.copy(errorMessage = "Enter licence and insurance expiry dates as YYYY-MM-DD.") }
            return
        }
        val roadworthyDay = if (s.roadworthyExpiryDate.isBlank()) {
            null
        } else {
            FleetPolicy.parseIsoDateEpochDay(s.roadworthyExpiryDate)
                ?: run {
                    _uiState.update { it.copy(errorMessage = "Enter roadworthy expiry date as YYYY-MM-DD or leave blank.") }
                    return
                }
        }
        val intervalKm = s.serviceIntervalKm.trim().toLongOrNull() ?: -1L
        val intervalDays = s.serviceIntervalDays.trim().toIntOrNull() ?: -1
        val nextSvcDay = if (s.nextServiceDueDate.isBlank()) {
            null
        } else {
            FleetPolicy.parseIsoDateEpochDay(s.nextServiceDueDate)
                ?: run {
                    _uiState.update { it.copy(errorMessage = "Enter next service due date as YYYY-MM-DD or leave blank.") }
                    return
                }
        }
        val nextSvcKm = if (s.nextServiceDueMileageKm.isBlank()) {
            null
        } else {
            s.nextServiceDueMileageKm.trim().toLongOrNull()
                ?: run {
                    _uiState.update { it.copy(errorMessage = "Enter a valid numeric next service mileage or leave blank.") }
                    return
                }
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val user = sessionManager.currentUser.value
            val result = if (s.isEditMode && s.vehicleId != null) {
                repository.updateVehicle(
                    actor = user,
                    input = UpdateVehicleInput(
                        vehicleId = s.vehicleId,
                        fleetNumber = s.fleetNumber,
                        registrationNumber = s.registrationNumber,
                        vehicleType = s.vehicleType,
                        make = s.make,
                        model = s.model,
                        modelYear = year,
                        vinNumber = s.vinNumber,
                        departmentId = deptId,
                        currentMileageKm = mileage,
                        fuelType = s.fuelType,
                        tankCapacityLitres = tank,
                        licenceExpiryEpochDay = licenceDay,
                        insuranceExpiryEpochDay = insuranceDay,
                        roadworthyExpiryEpochDay = roadworthyDay,
                        serviceIntervalKm = intervalKm,
                        serviceIntervalDays = intervalDays,
                        nextServiceDueDateEpochDay = nextSvcDay,
                        nextServiceDueMileageKm = nextSvcKm,
                        conditionRating = s.conditionRating,
                        operationalStatus = s.operationalStatus,
                        homeDepot = s.homeDepot,
                        notes = s.notes,
                        updateReason = s.updateReason
                    )
                )
            } else {
                repository.registerVehicle(
                    actor = user,
                    input = RegisterVehicleInput(
                        fleetNumber = s.fleetNumber,
                        registrationNumber = s.registrationNumber,
                        vehicleType = s.vehicleType,
                        make = s.make,
                        model = s.model,
                        modelYear = year,
                        vinNumber = s.vinNumber,
                        departmentId = deptId,
                        currentMileageKm = mileage,
                        fuelType = s.fuelType,
                        tankCapacityLitres = tank,
                        licenceExpiryEpochDay = licenceDay,
                        insuranceExpiryEpochDay = insuranceDay,
                        roadworthyExpiryEpochDay = roadworthyDay,
                        serviceIntervalKm = intervalKm,
                        serviceIntervalDays = intervalDays,
                        nextServiceDueDateEpochDay = nextSvcDay,
                        nextServiceDueMileageKm = nextSvcKm,
                        conditionRating = s.conditionRating,
                        operationalStatus = s.operationalStatus,
                        homeDepot = s.homeDepot,
                        notes = s.notes
                    )
                )
            }

            when (result) {
                is FleetActionResult.Success -> _uiState.update {
                    it.copy(isSubmitting = false, savedVehicleId = result.recordId)
                }
                is FleetActionResult.Failure -> _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = result.message)
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            vehicleId: Long?,
            repository: FleetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RegisterOrEditVehicleViewModel(vehicleId, repository, sessionManager) as T
        }
    }
}

data class VehicleDetailUiState(
    val isLoading: Boolean = true,
    val detail: VehicleDetail? = null,
    val drivers: List<VehicleDriverItem> = emptyList(),
    val maintenanceRequests: List<FleetMaintenanceRequestOption> = emptyList(),
    val canManageVehicles: Boolean = false,
    val canManageAssignments: Boolean = false,
    val canLogTripsAndFuel: Boolean = false,
    val canManageMaintenance: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

class VehicleDetailViewModel(
    private val vehicleId: Long,
    private val repository: FleetRepository,
    private val sessionManager: SessionManager,
    private val attachmentStorageManager: AttachmentStorageManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(VehicleDetailUiState())
    val uiState: StateFlow<VehicleDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeVehicleDetail(vehicleId),
                repository.observeDrivers(),
                repository.observeLinkableMaintenanceRequests()
            ) { user, detail, drivers, requests ->
                FleetTuple4(user, detail, drivers, requests)
            }.collect { (user, detail, drivers, requests) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        detail = detail,
                        drivers = drivers,
                        maintenanceRequests = requests,
                        canManageVehicles = FleetPolicy.canManageVehicleRegister(user),
                        canManageAssignments = FleetPolicy.canManageAssignments(user),
                        canLogTripsAndFuel = FleetPolicy.canLogTripsAndFuel(user),
                        canManageMaintenance = FleetPolicy.canManageMaintenanceAndService(user)
                    )
                }
            }
        }
    }

    fun assignVehicle(input: AssignVehicleInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.assignVehicle(sessionManager.currentUser.value, input) }

    fun returnVehicle(input: ReturnVehicleInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.returnVehicle(sessionManager.currentUser.value, input) }

    fun recordTrip(input: RecordTripInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.recordTrip(sessionManager.currentUser.value, input) }

    fun recordService(input: RecordVehicleServiceInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.recordService(sessionManager.currentUser.value, input) }

    fun recordMaintenance(input: RecordVehicleMaintenanceInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.recordMaintenance(sessionManager.currentUser.value, input) }

    fun completeMaintenance(input: CompleteVehicleMaintenanceInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.completeMaintenance(sessionManager.currentUser.value, input) }

    fun recordFuelTransaction(input: RecordFuelTransactionInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.recordFuelTransaction(sessionManager.currentUser.value, input) }

    fun updateVehicleStatus(input: UpdateVehicleStatusInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.updateVehicleStatus(sessionManager.currentUser.value, input) }

    fun attachDocumentFromUri(
        uri: Uri,
        documentType: VehicleDocumentType,
        title: String,
        expiryDateEpochDay: Long?,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            val stored = withContext(Dispatchers.IO) {
                attachmentStorageManager.copyPickedFleetDocumentToManagedStorage(uri)
            }
            when (stored) {
                is StoredAttachmentResult.ValidationError -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = stored.message) }
                }
                is StoredAttachmentResult.Success -> {
                    val result = repository.attachVehicleDocument(
                        actor = sessionManager.currentUser.value,
                        input = AttachVehicleDocumentInput(
                            vehicleId = vehicleId,
                            documentType = documentType,
                            title = title,
                            fileName = stored.fileName,
                            relativeStoragePath = stored.relativeStoragePath,
                            mimeType = stored.mimeType,
                            fileSizeBytes = stored.fileSizeBytes,
                            expiryDateEpochDay = expiryDateEpochDay
                        )
                    )
                    when (result) {
                        is FleetActionResult.Success -> {
                            _uiState.update { it.copy(isSubmitting = false, actionMessage = result.message) }
                            onSuccess()
                        }
                        is FleetActionResult.Failure -> {
                            _uiState.update { it.copy(isSubmitting = false, actionError = result.message) }
                        }
                    }
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(actionMessage = null, actionError = null) }
    }

    private fun runAction(
        onSuccess: () -> Unit,
        block: suspend () -> FleetActionResult
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = block()) {
                is FleetActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is FleetActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            vehicleId: Long,
            repository: FleetRepository,
            sessionManager: SessionManager,
            attachmentStorageManager: AttachmentStorageManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                VehicleDetailViewModel(vehicleId, repository, sessionManager, attachmentStorageManager) as T
        }
    }
}

data class FleetAssignmentsAndTripsUiState(
    val isLoading: Boolean = true,
    val assignments: List<VehicleAssignmentItem> = emptyList(),
    val trips: List<VehicleTripItem> = emptyList(),
    val vehicles: List<VehicleSummary> = emptyList(),
    val drivers: List<VehicleDriverItem> = emptyList(),
    val departments: List<FleetDepartmentOption> = emptyList(),
    val employees: List<FleetEmployeeOption> = emptyList(),
    val maintenanceRequests: List<FleetMaintenanceRequestOption> = emptyList(),
    val canManageAssignments: Boolean = false,
    val canLogTrips: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionMessage: String? = null,
    val actionError: String? = null
)

class FleetAssignmentsAndTripsViewModel(
    private val repository: FleetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FleetAssignmentsAndTripsUiState())
    val uiState: StateFlow<FleetAssignmentsAndTripsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeAssignments(),
                repository.observeTrips(),
                repository.observeVehicles(),
                repository.observeDrivers()
            ) { user, assignments, trips, vehicles, drivers ->
                FleetTuple5(user, assignments, trips, vehicles, drivers)
            }.combine(
                combine(
                    repository.observeActiveDepartments(),
                    repository.observeEmployeeOptions(),
                    repository.observeLinkableMaintenanceRequests()
                ) { depts, emps, reqs -> Triple(depts, emps, reqs) }
            ) { core, refs ->
                FleetAssignmentsAndTripsUiState(
                    isLoading = false,
                    assignments = core.second,
                    trips = core.third,
                    vehicles = core.fourth,
                    drivers = core.fifth,
                    departments = refs.first,
                    employees = refs.second,
                    maintenanceRequests = refs.third,
                    canManageAssignments = FleetPolicy.canManageAssignments(core.first),
                    canLogTrips = FleetPolicy.canLogTripsAndFuel(core.first),
                    isSubmitting = _uiState.value.isSubmitting,
                    actionMessage = _uiState.value.actionMessage,
                    actionError = _uiState.value.actionError
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    fun assignVehicle(input: AssignVehicleInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.assignVehicle(sessionManager.currentUser.value, input) }

    fun returnVehicle(input: ReturnVehicleInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.returnVehicle(sessionManager.currentUser.value, input) }

    fun recordTrip(input: RecordTripInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.recordTrip(sessionManager.currentUser.value, input) }

    fun registerDriver(input: RegisterDriverInput, onSuccess: () -> Unit) =
        runAction(onSuccess) { repository.registerDriver(sessionManager.currentUser.value, input) }

    fun clearFeedback() {
        _uiState.update { it.copy(actionMessage = null, actionError = null) }
    }

    private fun runAction(onSuccess: () -> Unit, block: suspend () -> FleetActionResult) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, actionError = null, actionMessage = null) }
            when (val res = block()) {
                is FleetActionResult.Success -> {
                    _uiState.update { it.copy(isSubmitting = false, actionMessage = res.message) }
                    onSuccess()
                }
                is FleetActionResult.Failure -> {
                    _uiState.update { it.copy(isSubmitting = false, actionError = res.message) }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: FleetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FleetAssignmentsAndTripsViewModel(repository, sessionManager) as T
        }
    }
}

data class FleetReportsUiState(
    val isLoading: Boolean = true,
    val canViewReports: Boolean = false,
    val report: FleetReportSummary? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class FleetReportsViewModel(
    private val repository: FleetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(FleetReportsUiState())
    val uiState: StateFlow<FleetReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                sessionManager.currentUser.flatMapLatest { user ->
                    repository.observeFleetReports(user)
                }
            ) { user, report ->
                FleetReportsUiState(
                    isLoading = false,
                    canViewReports = FleetPolicy.canViewFleetReports(user),
                    report = report
                )
            }.collect { next ->
                _uiState.value = next
            }
        }
    }

    companion object {
        fun provideFactory(
            repository: FleetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                FleetReportsViewModel(repository, sessionManager) as T
        }
    }
}

private data class FleetTuple4<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

private data class FleetTuple5<A, B, C, D, E>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E
)
