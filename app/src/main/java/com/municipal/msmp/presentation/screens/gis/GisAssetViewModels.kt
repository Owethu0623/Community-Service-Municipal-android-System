package com.municipal.msmp.presentation.screens.gis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.municipal.msmp.core.session.SessionManager
import com.municipal.msmp.domain.model.AssetCategoryCode
import com.municipal.msmp.domain.model.AssetCategoryItem
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetDepartmentOption
import com.municipal.msmp.domain.model.AssetFacilityOption
import com.municipal.msmp.domain.model.AssetMaintenanceType
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.GisAssetActionResult
import com.municipal.msmp.domain.model.GisAssetPolicy
import com.municipal.msmp.domain.model.GisAssetReportSummary
import com.municipal.msmp.domain.model.GisMapSdkStatus
import com.municipal.msmp.domain.model.InspectionType
import com.municipal.msmp.domain.model.LinkableMaintenanceRequestItem
import com.municipal.msmp.domain.model.LocationCaptureSource
import com.municipal.msmp.domain.model.LocationEntryInput
import com.municipal.msmp.domain.model.MapLocationItem
import com.municipal.msmp.domain.model.MapPinEntityType
import com.municipal.msmp.domain.model.MapLayerType
import com.municipal.msmp.domain.model.MunicipalAssetDetail
import com.municipal.msmp.domain.model.MunicipalAssetSummary
import com.municipal.msmp.domain.model.RecordAssetInspectionInput
import com.municipal.msmp.domain.model.RecordAssetMaintenanceInput
import com.municipal.msmp.domain.model.RegisterAssetInput
import com.municipal.msmp.domain.model.ReportAssetDamageInput
import com.municipal.msmp.domain.model.SuburbItem
import com.municipal.msmp.domain.model.UpdateAssetInput
import com.municipal.msmp.domain.model.WardItem
import com.municipal.msmp.domain.repository.GisAssetRepository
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

data class GisMapExplorerUiState(
    val isLoading: Boolean = true,
    val sdkStatus: GisMapSdkStatus = GisMapSdkStatus(),
    val allLocations: List<MapLocationItem> = emptyList(),
    val wards: List<WardItem> = emptyList(),
    val suburbs: List<SuburbItem> = emptyList(),
    val selectedLayer: MapLayerType = MapLayerType.ALL,
    val selectedWardName: String? = null,
    val selectedSuburbName: String? = null,
    val attentionNeededOnly: Boolean = false,
    val searchQuery: String = "",
    val deviceLatitude: Double? = null,
    val deviceLongitude: Double? = null,
    val deviceLocationMessage: String? = null,
    val canAccessAssetRegister: Boolean = false,
    val canViewReports: Boolean = false,
    val canViewMaintenancePins: Boolean = false
) {
    val filteredLocations: List<MapLocationItem>
        get() {
            val query = searchQuery.trim().lowercase(Locale.US)
            return allLocations.filter { item ->
                val matchesLayer = when (selectedLayer) {
                    MapLayerType.ALL -> true
                    MapLayerType.MAINTENANCE_REQUESTS ->
                        item.entityType == MapPinEntityType.MAINTENANCE_REQUEST
                    MapLayerType.FACILITIES ->
                        item.entityType == MapPinEntityType.FACILITY
                    else -> item.mapLayer == selectedLayer
                }
                val matchesWard = selectedWardName == null ||
                    item.wardName.equals(selectedWardName, ignoreCase = true)
                val matchesSuburb = selectedSuburbName == null ||
                    item.suburbName.equals(selectedSuburbName, ignoreCase = true)
                val matchesAttention = !attentionNeededOnly || item.isAttentionNeeded
                val matchesQuery = query.isEmpty() ||
                    item.title.lowercase(Locale.US).contains(query) ||
                    item.referenceCode.lowercase(Locale.US).contains(query) ||
                    item.streetAddress.lowercase(Locale.US).contains(query) ||
                    item.suburbName.lowercase(Locale.US).contains(query) ||
                    item.wardName.lowercase(Locale.US).contains(query) ||
                    (item.landmark?.lowercase(Locale.US)?.contains(query) == true) ||
                    (item.gisParcelCode?.lowercase(Locale.US)?.contains(query) == true)

                matchesLayer && matchesWard && matchesSuburb && matchesAttention && matchesQuery
            }
        }

    val coordinatesCapturedCount: Int
        get() = filteredLocations.count { it.latitude != null && it.longitude != null }

    val availableSuburbsForSelectedWard: List<SuburbItem>
        get() = if (selectedWardName == null) {
            suburbs
        } else {
            suburbs.filter { it.wardName.equals(selectedWardName, ignoreCase = true) }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GisMapExplorerViewModel(
    private val repository: GisAssetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        GisMapExplorerUiState(sdkStatus = repository.getMapSdkStatus())
    )
    val uiState: StateFlow<GisMapExplorerUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                sessionManager.currentUser.flatMapLatest { user ->
                    repository.observeMapLocations(user)
                },
                repository.observeWards(),
                repository.observeSuburbs()
            ) { user, locations, wards, suburbs ->
                Quadruple(user, locations, wards, suburbs)
            }.collect { (user, locations, wards, suburbs) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        allLocations = locations,
                        wards = wards,
                        suburbs = suburbs,
                        canAccessAssetRegister = GisAssetPolicy.canAccessStaffAssetRegister(user),
                        canViewReports = GisAssetPolicy.canViewReports(user),
                        canViewMaintenancePins = GisAssetPolicy.canViewMaintenanceMapPins(user)
                    )
                }
            }
        }
    }

    fun selectLayer(layer: MapLayerType) {
        _uiState.update { it.copy(selectedLayer = layer) }
    }

    fun selectWard(wardName: String?) {
        _uiState.update { state ->
            val resetSuburb = if (wardName != null &&
                state.selectedSuburbName != null &&
                state.suburbs.none {
                    it.wardName.equals(wardName, ignoreCase = true) &&
                        it.suburbName.equals(state.selectedSuburbName, ignoreCase = true)
                }
            ) {
                null
            } else {
                state.selectedSuburbName
            }
            state.copy(
                selectedWardName = wardName,
                selectedSuburbName = resetSuburb
            )
        }
    }

    fun selectSuburb(suburbName: String?) {
        _uiState.update { it.copy(selectedSuburbName = suburbName) }
    }

    fun toggleAttentionOnly() {
        _uiState.update { it.copy(attentionNeededOnly = !it.attentionNeededOnly) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedLayer = MapLayerType.ALL,
                selectedWardName = null,
                selectedSuburbName = null,
                attentionNeededOnly = false,
                searchQuery = ""
            )
        }
    }

    fun onDeviceCoordinatesCaptured(latitude: Double, longitude: Double) {
        val formatted = GisAssetPolicy.formatCoordinates(latitude, longitude).orEmpty()
        _uiState.update {
            it.copy(
                deviceLatitude = latitude,
                deviceLongitude = longitude,
                deviceLocationMessage = "Optional device GPS fix captured ($formatted). Use ward/suburb filters below to browse matching municipal sites."
            )
        }
    }

    fun onDeviceLocationUnavailable(message: String) {
        _uiState.update {
            it.copy(deviceLocationMessage = message)
        }
    }

    fun clearDeviceCoordinates() {
        _uiState.update {
            it.copy(
                deviceLatitude = null,
                deviceLongitude = null,
                deviceLocationMessage = null
            )
        }
    }

    companion object {
        fun provideFactory(
            repository: GisAssetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GisMapExplorerViewModel(repository, sessionManager) as T
        }
    }
}

data class AssetRegisterUiState(
    val isLoading: Boolean = true,
    val assets: List<MunicipalAssetSummary> = emptyList(),
    val categories: List<AssetCategoryItem> = emptyList(),
    val wards: List<WardItem> = emptyList(),
    val selectedCategoryCode: AssetCategoryCode? = null,
    val selectedWardName: String? = null,
    val selectedCondition: AssetConditionRating? = null,
    val selectedOperationalStatus: AssetOperationalStatus? = null,
    val damagedOnly: Boolean = false,
    val searchQuery: String = "",
    val canAccessRegister: Boolean = false,
    val canManageAssets: Boolean = false,
    val canViewReports: Boolean = false
) {
    val filteredAssets: List<MunicipalAssetSummary>
        get() {
            val query = searchQuery.trim().lowercase(Locale.US)
            return assets.filter { asset ->
                val matchesCat = selectedCategoryCode == null ||
                    asset.category.categoryCode == selectedCategoryCode
                val matchesWard = selectedWardName == null ||
                    asset.wardName.equals(selectedWardName, ignoreCase = true)
                val matchesCond = selectedCondition == null ||
                    asset.conditionRating == selectedCondition
                val matchesStatus = selectedOperationalStatus == null ||
                    asset.operationalStatus == selectedOperationalStatus
                val matchesDamaged = !damagedOnly || asset.isDamaged ||
                    asset.conditionRating.isDamagedOrCritical
                val matchesQuery = query.isEmpty() ||
                    asset.assetNumber.lowercase(Locale.US).contains(query) ||
                    asset.name.lowercase(Locale.US).contains(query) ||
                    asset.responsibleDepartmentName.lowercase(Locale.US).contains(query) ||
                    asset.streetAddress.lowercase(Locale.US).contains(query) ||
                    asset.suburbName.lowercase(Locale.US).contains(query) ||
                    asset.wardName.lowercase(Locale.US).contains(query)
                matchesCat && matchesWard && matchesCond && matchesStatus && matchesDamaged && matchesQuery
            }
        }
}

class AssetRegisterViewModel(
    private val repository: GisAssetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssetRegisterUiState())
    val uiState: StateFlow<AssetRegisterUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeAssets(),
                repository.observeAssetCategories(),
                repository.observeWards()
            ) { user, assets, categories, wards ->
                Quadruple(user, assets, categories, wards)
            }.collect { (user, assets, categories, wards) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        assets = assets,
                        categories = categories,
                        wards = wards,
                        canAccessRegister = GisAssetPolicy.canAccessStaffAssetRegister(user),
                        canManageAssets = GisAssetPolicy.canManageAssets(user),
                        canViewReports = GisAssetPolicy.canViewReports(user)
                    )
                }
            }
        }
    }

    fun selectCategory(categoryCode: AssetCategoryCode?) {
        _uiState.update { it.copy(selectedCategoryCode = categoryCode) }
    }

    fun selectWard(wardName: String?) {
        _uiState.update { it.copy(selectedWardName = wardName) }
    }

    fun selectCondition(condition: AssetConditionRating?) {
        _uiState.update { it.copy(selectedCondition = condition) }
    }

    fun selectOperationalStatus(status: AssetOperationalStatus?) {
        _uiState.update { it.copy(selectedOperationalStatus = status) }
    }

    fun toggleDamagedOnly() {
        _uiState.update { it.copy(damagedOnly = !it.damagedOnly) }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedCategoryCode = null,
                selectedWardName = null,
                selectedCondition = null,
                selectedOperationalStatus = null,
                damagedOnly = false,
                searchQuery = ""
            )
        }
    }

    companion object {
        fun provideFactory(
            repository: GisAssetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AssetRegisterViewModel(repository, sessionManager) as T
        }
    }
}

data class RegisterOrEditAssetUiState(
    val isLoading: Boolean = true,
    val isEditMode: Boolean = false,
    val existingAssetNumber: String? = null,
    val customAssetNumber: String = "",
    val name: String = "",
    val description: String = "",
    val categories: List<AssetCategoryItem> = emptyList(),
    val departments: List<AssetDepartmentOption> = emptyList(),
    val facilities: List<AssetFacilityOption> = emptyList(),
    val wards: List<WardItem> = emptyList(),
    val suburbs: List<SuburbItem> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedDepartmentId: Long? = null,
    val selectedFacilityId: Long? = null,
    val acquisitionDateText: String = LocalDate.now().toString(),
    val usefulLifeYearsText: String = "",
    val selectedCondition: AssetConditionRating = AssetConditionRating.GOOD,
    val selectedOperationalStatus: AssetOperationalStatus = AssetOperationalStatus.OPERATIONAL,
    val selectedWardId: Long? = null,
    val selectedSuburbId: Long? = null,
    val wardName: String = "",
    val suburbName: String = "",
    val streetAddress: String = "",
    val landmark: String = "",
    val locationDescription: String = "",
    val gisParcelCode: String = "",
    val latitudeText: String = "",
    val longitudeText: String = "",
    val locationSource: LocationCaptureSource = LocationCaptureSource.MANUAL,
    val gpsFeedbackMessage: String? = null,
    val updateReason: String = "",
    val isAuthorized: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val savedAssetId: Long? = null
) {
    val suburbsForSelectedWard: List<SuburbItem>
        get() = if (selectedWardId != null) {
            suburbs.filter { it.wardId == selectedWardId }
        } else if (wardName.isNotBlank()) {
            suburbs.filter { it.wardName.equals(wardName.trim(), ignoreCase = true) }
        } else {
            suburbs
        }
}

class RegisterOrEditAssetViewModel(
    private val assetId: Long?,
    private val repository: GisAssetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val isEdit = assetId != null && assetId > 0L
    private val _uiState = MutableStateFlow(RegisterOrEditAssetUiState(isEditMode = isEdit))
    val uiState: StateFlow<RegisterOrEditAssetUiState> = _uiState.asStateFlow()

    private var hasAppliedInitialData = false

    init {
        viewModelScope.launch {
            val detailFlow = if (isEdit && assetId != null) {
                repository.observeAssetDetail(assetId)
            } else {
                flowOf(null)
            }
            combine(
                sessionManager.currentUser,
                repository.observeAssetCategories(),
                repository.observeActiveDepartments(),
                repository.observeActiveFacilities(),
                repository.observeWards(),
                repository.observeSuburbs(),
                detailFlow
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                val user = values[0] as AuthenticatedUser?
                @Suppress("UNCHECKED_CAST")
                val categories = values[1] as List<AssetCategoryItem>
                @Suppress("UNCHECKED_CAST")
                val departments = values[2] as List<AssetDepartmentOption>
                @Suppress("UNCHECKED_CAST")
                val facilities = values[3] as List<AssetFacilityOption>
                @Suppress("UNCHECKED_CAST")
                val wards = values[4] as List<WardItem>
                @Suppress("UNCHECKED_CAST")
                val suburbs = values[5] as List<SuburbItem>
                val detail = values[6] as MunicipalAssetDetail?

                _uiState.update { state ->
                    val canManage = GisAssetPolicy.canManageAssets(user)
                    if (isEdit && detail != null && !hasAppliedInitialData) {
                        hasAppliedInitialData = true
                        val installDate = runCatching {
                            LocalDate.ofEpochDay(detail.acquisitionOrInstallDateEpochDay).toString()
                        }.getOrElse { LocalDate.now().toString() }
                        state.copy(
                            isLoading = false,
                            categories = categories,
                            departments = departments,
                            facilities = facilities,
                            wards = wards,
                            suburbs = suburbs,
                            existingAssetNumber = detail.assetNumber,
                            name = detail.name,
                            description = detail.description,
                            selectedCategoryId = detail.category.categoryId,
                            selectedDepartmentId = detail.responsibleDepartmentId,
                            selectedFacilityId = detail.linkedFacilityId,
                            acquisitionDateText = installDate,
                            usefulLifeYearsText = detail.estimatedUsefulLifeYears?.toString().orEmpty(),
                            selectedCondition = detail.conditionRating,
                            selectedOperationalStatus = detail.operationalStatus,
                            selectedWardId = detail.location.wardId,
                            selectedSuburbId = detail.location.suburbId,
                            wardName = detail.location.wardName,
                            suburbName = detail.location.suburbName,
                            streetAddress = detail.location.streetAddress,
                            landmark = detail.location.landmark.orEmpty(),
                            locationDescription = detail.location.locationDescription,
                            gisParcelCode = detail.location.gisParcelCode.orEmpty(),
                            latitudeText = detail.location.latitude?.let {
                                String.format(Locale.US, "%.5f", it)
                            }.orEmpty(),
                            longitudeText = detail.location.longitude?.let {
                                String.format(Locale.US, "%.5f", it)
                            }.orEmpty(),
                            locationSource = detail.location.locationSource,
                            isAuthorized = canManage
                        )
                    } else if (!isEdit && !hasAppliedInitialData && categories.isNotEmpty() && departments.isNotEmpty()) {
                        hasAppliedInitialData = true
                        val defaultCategory = categories.firstOrNull()
                        val defaultDept = defaultCategory?.defaultDepartmentCode?.let { code ->
                            departments.firstOrNull { it.departmentCode == code }
                        } ?: departments.firstOrNull()
                        val defaultWard = wards.firstOrNull()
                        val defaultSuburb = defaultWard?.let { w ->
                            suburbs.firstOrNull { it.wardId == w.wardId }
                        }
                        state.copy(
                            isLoading = false,
                            categories = categories,
                            departments = departments,
                            facilities = facilities,
                            wards = wards,
                            suburbs = suburbs,
                            selectedCategoryId = defaultCategory?.categoryId,
                            selectedDepartmentId = defaultDept?.departmentId,
                            selectedWardId = defaultWard?.wardId,
                            wardName = defaultWard?.wardName.orEmpty(),
                            selectedSuburbId = defaultSuburb?.suburbId,
                            suburbName = defaultSuburb?.suburbName.orEmpty(),
                            isAuthorized = canManage
                        )
                    } else {
                        state.copy(
                            isLoading = false,
                            categories = categories,
                            departments = departments,
                            facilities = facilities,
                            wards = wards,
                            suburbs = suburbs,
                            isAuthorized = canManage
                        )
                    }
                }
            }.collect {}
        }
    }

    fun onCustomAssetNumberChange(value: String) =
        _uiState.update { it.copy(customAssetNumber = value, errorMessage = null) }

    fun onNameChange(value: String) =
        _uiState.update { it.copy(name = value, errorMessage = null) }

    fun onDescriptionChange(value: String) =
        _uiState.update { it.copy(description = value, errorMessage = null) }

    fun selectCategory(category: AssetCategoryItem) {
        _uiState.update { state ->
            val suggestedDept = if (!state.isEditMode) {
                category.defaultDepartmentCode?.let { code ->
                    state.departments.firstOrNull { it.departmentCode == code }?.departmentId
                } ?: state.selectedDepartmentId
            } else {
                state.selectedDepartmentId
            }
            state.copy(
                selectedCategoryId = category.categoryId,
                selectedDepartmentId = suggestedDept,
                errorMessage = null
            )
        }
    }

    fun selectDepartment(departmentId: Long) =
        _uiState.update { it.copy(selectedDepartmentId = departmentId, errorMessage = null) }

    fun selectFacility(facilityId: Long?) =
        _uiState.update { it.copy(selectedFacilityId = facilityId, errorMessage = null) }

    fun onAcquisitionDateChange(value: String) =
        _uiState.update { it.copy(acquisitionDateText = value, errorMessage = null) }

    fun onUsefulLifeChange(value: String) =
        _uiState.update { it.copy(usefulLifeYearsText = value, errorMessage = null) }

    fun selectCondition(condition: AssetConditionRating) =
        _uiState.update { it.copy(selectedCondition = condition, errorMessage = null) }

    fun selectOperationalStatus(status: AssetOperationalStatus) =
        _uiState.update { it.copy(selectedOperationalStatus = status, errorMessage = null) }

    fun selectWard(ward: WardItem) {
        _uiState.update { state ->
            val matchingSuburb = state.suburbs.firstOrNull { it.wardId == ward.wardId }
            state.copy(
                selectedWardId = ward.wardId,
                wardName = ward.wardName,
                selectedSuburbId = matchingSuburb?.suburbId,
                suburbName = matchingSuburb?.suburbName ?: state.suburbName,
                errorMessage = null
            )
        }
    }

    fun onWardNameChange(value: String) =
        _uiState.update { it.copy(selectedWardId = null, wardName = value, errorMessage = null) }

    fun selectSuburb(suburb: SuburbItem) {
        _uiState.update {
            it.copy(
                selectedSuburbId = suburb.suburbId,
                suburbName = suburb.suburbName,
                selectedWardId = suburb.wardId,
                wardName = suburb.wardName,
                errorMessage = null
            )
        }
    }

    fun onSuburbNameChange(value: String) =
        _uiState.update { it.copy(selectedSuburbId = null, suburbName = value, errorMessage = null) }

    fun onStreetAddressChange(value: String) =
        _uiState.update { it.copy(streetAddress = value, errorMessage = null) }

    fun onLandmarkChange(value: String) =
        _uiState.update { it.copy(landmark = value, errorMessage = null) }

    fun onLocationDescriptionChange(value: String) =
        _uiState.update { it.copy(locationDescription = value, errorMessage = null) }

    fun onGisParcelCodeChange(value: String) =
        _uiState.update { it.copy(gisParcelCode = value, errorMessage = null) }

    fun onLatitudeChange(value: String) {
        _uiState.update {
            it.copy(
                latitudeText = value,
                locationSource = LocationCaptureSource.MANUAL,
                errorMessage = null
            )
        }
    }

    fun onLongitudeChange(value: String) {
        _uiState.update {
            it.copy(
                longitudeText = value,
                locationSource = LocationCaptureSource.MANUAL,
                errorMessage = null
            )
        }
    }

    fun applyGpsCoordinates(latitude: Double, longitude: Double) {
        val latFormatted = String.format(Locale.US, "%.5f", latitude)
        val lonFormatted = String.format(Locale.US, "%.5f", longitude)
        _uiState.update { state ->
            val hasManualAddress = state.streetAddress.isNotBlank() || state.wardName.isNotBlank()
            state.copy(
                latitudeText = latFormatted,
                longitudeText = lonFormatted,
                locationSource = if (hasManualAddress) {
                    LocationCaptureSource.MANUAL_WITH_GPS
                } else {
                    LocationCaptureSource.GPS_DEVICE
                },
                gpsFeedbackMessage = "Device GPS coordinates applied ($latFormatted, $lonFormatted). You can still edit any manual field.",
                errorMessage = null
            )
        }
    }

    fun onGpsUnavailable(message: String) {
        _uiState.update {
            it.copy(gpsFeedbackMessage = message)
        }
    }

    fun clearCoordinates() {
        _uiState.update {
            it.copy(
                latitudeText = "",
                longitudeText = "",
                locationSource = LocationCaptureSource.MANUAL,
                gpsFeedbackMessage = "Coordinates cleared. Manual ward, suburb, and street entry remains active."
            )
        }
    }

    fun onUpdateReasonChange(value: String) =
        _uiState.update { it.copy(updateReason = value, errorMessage = null) }

    fun submit() {
        val actor = sessionManager.currentUser.value
        if (actor == null) {
            _uiState.update { it.copy(errorMessage = "Please sign in as an authorised municipal employee.") }
            return
        }
        val state = _uiState.value
        val categoryId = state.selectedCategoryId
        if (categoryId == null) {
            _uiState.update { it.copy(errorMessage = "Please select an asset category.") }
            return
        }
        val departmentId = state.selectedDepartmentId
        if (departmentId == null) {
            _uiState.update { it.copy(errorMessage = "Please select a responsible department.") }
            return
        }
        val parsedDate = runCatching { LocalDate.parse(state.acquisitionDateText.trim()) }.getOrNull()
        if (parsedDate == null) {
            _uiState.update { it.copy(errorMessage = "Enter acquisition/installation date in YYYY-MM-DD format.") }
            return
        }
        val usefulLife = if (state.usefulLifeYearsText.isBlank()) {
            null
        } else {
            val years = state.usefulLifeYearsText.trim().toIntOrNull()
            if (years == null || years <= 0 || years > 150) {
                _uiState.update { it.copy(errorMessage = "Useful life must be a whole number between 1 and 150 years.") }
                return
            }
            years
        }
        val coordsResult = GisAssetPolicy.parseCoordinatePair(state.latitudeText, state.longitudeText)
        if (coordsResult.isFailure) {
            _uiState.update {
                it.copy(errorMessage = coordsResult.exceptionOrNull()?.message ?: "Invalid coordinates.")
            }
            return
        }
        val (lat, lon) = coordsResult.getOrThrow()

        val locationInput = LocationEntryInput(
            wardId = state.selectedWardId,
            suburbId = state.selectedSuburbId,
            wardName = state.wardName.trim(),
            suburbName = state.suburbName.trim(),
            streetAddress = state.streetAddress.trim(),
            landmark = state.landmark.trim().ifEmpty { null },
            locationDescription = state.locationDescription.trim(),
            latitude = lat,
            longitude = lon,
            locationSource = if (lat != null && lon != null) {
                if (state.locationSource == LocationCaptureSource.GPS_DEVICE) {
                    LocationCaptureSource.MANUAL_WITH_GPS
                } else {
                    state.locationSource
                }
            } else {
                LocationCaptureSource.MANUAL
            },
            gisParcelCode = state.gisParcelCode.trim().ifEmpty { null }
        )

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val result = if (state.isEditMode && assetId != null) {
                repository.updateAsset(
                    actor = actor,
                    input = UpdateAssetInput(
                        assetId = assetId,
                        name = state.name,
                        description = state.description,
                        categoryId = categoryId,
                        responsibleDepartmentId = departmentId,
                        linkedFacilityId = state.selectedFacilityId,
                        acquisitionOrInstallDateEpochDay = parsedDate.toEpochDay(),
                        estimatedUsefulLifeYears = usefulLife,
                        conditionRating = state.selectedCondition,
                        operationalStatus = state.selectedOperationalStatus,
                        updateReason = state.updateReason,
                        location = locationInput
                    )
                )
            } else {
                repository.registerAsset(
                    actor = actor,
                    input = RegisterAssetInput(
                        assetNumber = state.customAssetNumber.trim().ifEmpty { null },
                        name = state.name,
                        description = state.description,
                        categoryId = categoryId,
                        responsibleDepartmentId = departmentId,
                        linkedFacilityId = state.selectedFacilityId,
                        acquisitionOrInstallDateEpochDay = parsedDate.toEpochDay(),
                        estimatedUsefulLifeYears = usefulLife,
                        conditionRating = state.selectedCondition,
                        operationalStatus = state.selectedOperationalStatus,
                        location = locationInput
                    )
                )
            }

            when (result) {
                is GisAssetActionResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            savedAssetId = result.assetId ?: assetId
                        )
                    }
                }
                is GisAssetActionResult.Failure -> {
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = result.message)
                    }
                }
            }
        }
    }

    companion object {
        fun provideFactory(
            assetId: Long?,
            repository: GisAssetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                RegisterOrEditAssetViewModel(assetId, repository, sessionManager) as T
        }
    }
}

data class AssetDetailUiState(
    val isLoading: Boolean = true,
    val detail: MunicipalAssetDetail? = null,
    val linkableRequests: List<LinkableMaintenanceRequestItem> = emptyList(),
    val canManageAssets: Boolean = false,
    val canInspectOrReportDamage: Boolean = false,
    val canRecordOrLinkMaintenance: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionSuccessMessage: String? = null,
    val actionErrorMessage: String? = null
)

class AssetDetailViewModel(
    private val assetId: Long,
    private val repository: GisAssetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AssetDetailUiState())
    val uiState: StateFlow<AssetDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                repository.observeAssetDetail(assetId),
                repository.observeLinkableMaintenanceRequests(assetId)
            ) { user, detail, linkableRequests ->
                Triple(user, detail, linkableRequests)
            }.collect { (user, detail, linkableRequests) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        detail = detail,
                        linkableRequests = linkableRequests,
                        canManageAssets = GisAssetPolicy.canManageAssets(user),
                        canInspectOrReportDamage = GisAssetPolicy.canInspectOrReportDamage(user),
                        canRecordOrLinkMaintenance = GisAssetPolicy.canRecordOrLinkMaintenance(user)
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(actionSuccessMessage = null, actionErrorMessage = null) }
    }

    fun submitInspection(
        inspectionType: InspectionType,
        recordedCondition: AssetConditionRating,
        recordedStatus: AssetOperationalStatus,
        damageReported: Boolean,
        findingsSummary: String,
        recommendedAction: String?,
        latitude: Double?,
        longitude: Double?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
        viewModelScope.launch {
            val result = repository.recordInspection(
                actor = actor,
                input = RecordAssetInspectionInput(
                    assetId = assetId,
                    inspectionType = inspectionType,
                    recordedCondition = recordedCondition,
                    recordedOperationalStatus = recordedStatus,
                    damageReported = damageReported,
                    findingsSummary = findingsSummary,
                    recommendedAction = recommendedAction?.trim()?.ifEmpty { null },
                    latitudeAtInspection = latitude,
                    longitudeAtInspection = longitude
                )
            )
            applyResult(result)
        }
    }

    fun submitDamageReport(
        severityCondition: AssetConditionRating,
        newStatus: AssetOperationalStatus,
        damageSummary: String,
        recommendedAction: String?,
        latitude: Double?,
        longitude: Double?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
        viewModelScope.launch {
            val result = repository.reportDamage(
                actor = actor,
                input = ReportAssetDamageInput(
                    assetId = assetId,
                    severityCondition = severityCondition,
                    newOperationalStatus = newStatus,
                    damageSummary = damageSummary,
                    recommendedAction = recommendedAction?.trim()?.ifEmpty { null },
                    latitude = latitude,
                    longitude = longitude
                )
            )
            applyResult(result)
        }
    }

    fun submitMaintenanceRecord(
        linkedRequestId: Long?,
        maintenanceType: AssetMaintenanceType,
        workSummary: String,
        workPerformedNotes: String,
        costRandsText: String,
        updatedCondition: AssetConditionRating?,
        updatedOperationalStatus: AssetOperationalStatus?
    ) {
        val actor = sessionManager.currentUser.value ?: return
        val costCents: Long? = if (costRandsText.isBlank()) {
            null
        } else {
            val parsed = costRandsText.trim().toDoubleOrNull()
            if (parsed == null || parsed < 0.0) {
                _uiState.update {
                    it.copy(actionErrorMessage = "Enter a valid non-negative Rand amount (or leave blank).")
                }
                return
            }
            Math.round(parsed * 100.0)
        }

        _uiState.update { it.copy(isSubmitting = true, actionErrorMessage = null, actionSuccessMessage = null) }
        viewModelScope.launch {
            val result = repository.recordOrLinkMaintenance(
                actor = actor,
                input = RecordAssetMaintenanceInput(
                    assetId = assetId,
                    linkedMaintenanceRequestId = linkedRequestId,
                    maintenanceType = maintenanceType,
                    workSummary = workSummary,
                    workPerformedNotes = workPerformedNotes,
                    costCents = costCents,
                    updatedCondition = updatedCondition,
                    updatedOperationalStatus = updatedOperationalStatus
                )
            )
            applyResult(result)
        }
    }

    private fun applyResult(result: GisAssetActionResult) {
        when (result) {
            is GisAssetActionResult.Success -> _uiState.update {
                it.copy(isSubmitting = false, actionSuccessMessage = result.message)
            }
            is GisAssetActionResult.Failure -> _uiState.update {
                it.copy(isSubmitting = false, actionErrorMessage = result.message)
            }
        }
    }

    companion object {
        fun provideFactory(
            assetId: Long,
            repository: GisAssetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                AssetDetailViewModel(assetId, repository, sessionManager) as T
        }
    }
}

data class GisAssetReportsUiState(
    val isLoading: Boolean = true,
    val canViewReports: Boolean = false,
    val wards: List<WardItem> = emptyList(),
    val selectedWardFilter: String? = null,
    val report: GisAssetReportSummary = GisAssetReportSummary(
        totalAssets = 0,
        operationalAssets = 0,
        damagedAssetsCount = 0,
        maintenanceRequiredAssetsCount = 0,
        openMaintenanceRequestsCount = 0,
        totalFacilitiesCount = 0,
        coordinatesCapturedCount = 0,
        assetsByCategory = emptyList(),
        assetsByWard = emptyList(),
        damagedAssets = emptyList(),
        maintenanceHotspots = emptyList(),
        openRequestsByLocation = emptyList()
    )
) {
    val filteredOpenRequests
        get() = if (selectedWardFilter == null) {
            report.openRequestsByLocation
        } else {
            report.openRequestsByLocation.filter {
                it.wardName.equals(selectedWardFilter, ignoreCase = true)
            }
        }

    val filteredHotspots
        get() = if (selectedWardFilter == null) {
            report.maintenanceHotspots
        } else {
            report.maintenanceHotspots.filter {
                it.wardName.equals(selectedWardFilter, ignoreCase = true)
            }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class GisAssetReportsViewModel(
    private val repository: GisAssetRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(GisAssetReportsUiState())
    val uiState: StateFlow<GisAssetReportsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                sessionManager.currentUser,
                sessionManager.currentUser.flatMapLatest { user ->
                    repository.observeGisAssetReports(user)
                },
                repository.observeWards()
            ) { user, report, wards ->
                Triple(user, report, wards)
            }.collect { (user, report, wards) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        canViewReports = GisAssetPolicy.canViewReports(user),
                        wards = wards,
                        report = report
                    )
                }
            }
        }
    }

    fun selectWardFilter(wardName: String?) {
        _uiState.update { it.copy(selectedWardFilter = wardName) }
    }

    companion object {
        fun provideFactory(
            repository: GisAssetRepository,
            sessionManager: SessionManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                GisAssetReportsViewModel(repository, sessionManager) as T
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
