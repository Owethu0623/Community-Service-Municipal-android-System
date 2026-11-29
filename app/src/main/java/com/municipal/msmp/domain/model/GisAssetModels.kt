package com.municipal.msmp.domain.model

import java.util.Locale

enum class MapLayerType(
    val code: String,
    val displayName: String
) {
    ALL("ALL", "All Locations"),
    MAINTENANCE_REQUESTS("MAINTENANCE_REQUESTS", "Maintenance Requests"),
    FACILITIES("FACILITIES", "Facilities"),
    ROADS("ROADS", "Roads"),
    WATER_INFRASTRUCTURE("WATER_INFRASTRUCTURE", "Water & Sewerage"),
    ELECTRICITY_INFRASTRUCTURE("ELECTRICITY_INFRASTRUCTURE", "Electricity & Streetlights"),
    WASTE_FACILITIES("WASTE_FACILITIES", "Waste Facilities"),
    MUNICIPAL_BUILDINGS("MUNICIPAL_BUILDINGS", "Buildings"),
    ASSETS_GENERAL("ASSETS_GENERAL", "Parks & Equipment");

    companion object {
        fun fromCode(code: String?): MapLayerType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ALL
    }
}

enum class AssetCategoryCode(
    val code: String,
    val displayName: String,
    val description: String,
    val defaultDepartmentCode: String,
    val mapLayer: MapLayerType,
    val displayOrder: Int
) {
    ROADS(
        code = "ROADS",
        displayName = "Roads & Stormwater",
        description = "Municipal carriageways, kerbing, stormwater culverts, bridges, and road traffic signage.",
        defaultDepartmentCode = "ROADS_TRANSPORT",
        mapLayer = MapLayerType.ROADS,
        displayOrder = 1
    ),
    STREETLIGHTS(
        code = "STREETLIGHTS",
        displayName = "Streetlights",
        description = "Public street lighting poles, feeder pillars, LED luminaires, and control relays.",
        defaultDepartmentCode = "ELECTRICITY",
        mapLayer = MapLayerType.ELECTRICITY_INFRASTRUCTURE,
        displayOrder = 2
    ),
    WATER_PIPES(
        code = "WATER_PIPES",
        displayName = "Water Pipes & Reticulation",
        description = "Potable water trunk mains, distribution pipelines, isolation valves, fire hydrants, and reservoirs.",
        defaultDepartmentCode = "WATER_SANITATION",
        mapLayer = MapLayerType.WATER_INFRASTRUCTURE,
        displayOrder = 3
    ),
    SEWERAGE(
        code = "SEWERAGE",
        displayName = "Sewerage Infrastructure",
        description = "Sanitation collector mains, sewer pump stations, inspection manholes, and attenuation works.",
        defaultDepartmentCode = "WATER_SANITATION",
        mapLayer = MapLayerType.WATER_INFRASTRUCTURE,
        displayOrder = 4
    ),
    ELECTRICITY(
        code = "ELECTRICITY",
        displayName = "Electricity Infrastructure",
        description = "Municipal substations, mini-substations, overhead/underground LV feeders, and distribution kiosks.",
        defaultDepartmentCode = "ELECTRICITY",
        mapLayer = MapLayerType.ELECTRICITY_INFRASTRUCTURE,
        displayOrder = 5
    ),
    BUILDINGS(
        code = "BUILDINGS",
        displayName = "Municipal Buildings",
        description = "Civic offices, works depots, community halls, municipal clinics, and operational complexes.",
        defaultDepartmentCode = "PUBLIC_FACILITIES",
        mapLayer = MapLayerType.MUNICIPAL_BUILDINGS,
        displayOrder = 6
    ),
    PARKS(
        code = "PARKS",
        displayName = "Parks & Recreation",
        description = "Public parks, playgrounds, sports grounds, botanical pavilions, and public open-space amenities.",
        defaultDepartmentCode = "COMMUNITY_SERVICES",
        mapLayer = MapLayerType.ASSETS_GENERAL,
        displayOrder = 7
    ),
    WASTE_FACILITIES(
        code = "WASTE_FACILITIES",
        displayName = "Waste Facilities",
        description = "Waste transfer stations, garden refuse drop-off hubs, weighbridges, and public skip enclosures.",
        defaultDepartmentCode = "WASTE_MANAGEMENT",
        mapLayer = MapLayerType.WASTE_FACILITIES,
        displayOrder = 8
    ),
    EQUIPMENT(
        code = "EQUIPMENT",
        displayName = "Fixed Plant & Equipment",
        description = "Standby generators, booster pumps, telemetry cabinets, and fixed operational plant.",
        defaultDepartmentCode = "INFRASTRUCTURE",
        mapLayer = MapLayerType.ASSETS_GENERAL,
        displayOrder = 9
    );

    companion object {
        fun fromCode(code: String?): AssetCategoryCode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EQUIPMENT
    }
}

enum class AssetConditionRating(
    val code: String,
    val displayName: String,
    val isDamagedOrCritical: Boolean
) {
    EXCELLENT("EXCELLENT", "Excellent", false),
    GOOD("GOOD", "Good", false),
    FAIR("FAIR", "Fair", false),
    POOR("POOR", "Poor", true),
    CRITICAL("CRITICAL", "Critical", true),
    DAMAGED("DAMAGED", "Damaged", true);

    companion object {
        fun fromCode(code: String?): AssetConditionRating =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: GOOD
    }
}

enum class AssetOperationalStatus(
    val code: String,
    val displayName: String
) {
    OPERATIONAL("OPERATIONAL", "Operational"),
    MAINTENANCE_REQUIRED("MAINTENANCE_REQUIRED", "Maintenance Required"),
    UNDER_REPAIR("UNDER_REPAIR", "Under Repair"),
    OUT_OF_SERVICE("OUT_OF_SERVICE", "Out of Service"),
    DECOMMISSIONED("DECOMMISSIONED", "Decommissioned");

    companion object {
        fun fromCode(code: String?): AssetOperationalStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OPERATIONAL
    }
}

enum class LocationCaptureSource(
    val code: String,
    val displayName: String
) {
    MANUAL("MANUAL", "Manual Entry"),
    GPS_DEVICE("GPS_DEVICE", "Device GPS"),
    MANUAL_WITH_GPS("MANUAL_WITH_GPS", "Manual + GPS"),
    NONE("NONE", "Not Captured");

    companion object {
        fun fromCode(code: String?): LocationCaptureSource =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MANUAL
    }
}

enum class InspectionType(
    val code: String,
    val displayName: String
) {
    ROUTINE("ROUTINE", "Routine Inspection"),
    DAMAGE_ASSESSMENT("DAMAGE_ASSESSMENT", "Damage Assessment"),
    POST_REPAIR("POST_REPAIR", "Post-Repair Verification"),
    SAFETY_AUDIT("SAFETY_AUDIT", "Safety Audit");

    companion object {
        fun fromCode(code: String?): InspectionType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ROUTINE
    }
}

enum class AssetMaintenanceType(
    val code: String,
    val displayName: String
) {
    PREVENTATIVE("PREVENTATIVE", "Preventative Maintenance"),
    CORRECTIVE("CORRECTIVE", "Corrective Repair"),
    EMERGENCY_REPAIR("EMERGENCY_REPAIR", "Emergency Repair"),
    INSPECTION_FOLLOWUP("INSPECTION_FOLLOWUP", "Inspection Follow-Up");

    companion object {
        fun fromCode(code: String?): AssetMaintenanceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CORRECTIVE
    }
}

enum class MapPinEntityType(
    val code: String,
    val displayName: String
) {
    ASSET("ASSET", "Municipal Asset"),
    FACILITY("FACILITY", "Municipal Facility"),
    MAINTENANCE_REQUEST("MAINTENANCE_REQUEST", "Maintenance Request")
}

data class GisMapSdkStatus(
    val isMapSdkConfigured: Boolean = false,
    val hasApiCredentials: Boolean = false,
    val providerName: String = "No Map SDK Configured",
    val statusTitle: String = "Map SDK Not Configured — Location Directory Active",
    val statusMessage: String = "No external Map SDK or API credentials are configured in this local build. Rather than rendering simulated or fake map tiles, this screen displays real GPS/manual coordinates, wards, suburbs, and GIS parcel references stored in Room.",
    val prototypeDisclosure: String = "Local Single-Device Prototype: All asset, facility, and maintenance locations are stored locally on this device and do not synchronise between separate phones until connected to a shared municipal GIS backend."
)

data class WardItem(
    val wardId: Long,
    val wardCode: String,
    val wardName: String,
    val councillorOfficeLabel: String?,
    val centerLatitude: Double?,
    val centerLongitude: Double?,
    val isDemonstrationData: Boolean
)

data class SuburbItem(
    val suburbId: Long,
    val suburbCode: String,
    val wardId: Long,
    val wardName: String,
    val suburbName: String,
    val postalCode: String?,
    val zoneType: String,
    val centerLatitude: Double?,
    val centerLongitude: Double?,
    val isDemonstrationData: Boolean
)

data class AssetCategoryItem(
    val categoryId: Long,
    val categoryCode: AssetCategoryCode,
    val displayName: String,
    val description: String,
    val defaultDepartmentCode: String?,
    val mapLayer: MapLayerType
)

data class AssetDepartmentOption(
    val departmentId: Long,
    val departmentCode: String,
    val name: String,
    val officeLocation: String
)

data class AssetFacilityOption(
    val facilityId: Long,
    val facilityCode: String,
    val name: String,
    val physicalAddress: String,
    val suburbOrArea: String,
    val municipalWard: String?
)

data class AssetLocationItem(
    val wardId: Long?,
    val suburbId: Long?,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val landmark: String?,
    val locationDescription: String,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: LocationCaptureSource,
    val gisParcelCode: String?
)

data class MapLocationItem(
    val stableKey: String,
    val entityType: MapPinEntityType,
    val entityId: Long,
    val referenceCode: String,
    val title: String,
    val categoryLabel: String,
    val mapLayer: MapLayerType,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val landmark: String?,
    val statusLabel: String,
    val conditionOrUrgencyLabel: String?,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: LocationCaptureSource,
    val gisParcelCode: String?,
    val isAttentionNeeded: Boolean,
    val isDemonstrationData: Boolean
)

data class MunicipalAssetSummary(
    val assetId: Long,
    val assetNumber: String,
    val name: String,
    val category: AssetCategoryItem,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val linkedFacilityId: Long?,
    val linkedFacilityName: String?,
    val conditionRating: AssetConditionRating,
    val operationalStatus: AssetOperationalStatus,
    val isDamaged: Boolean,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val latitude: Double?,
    val longitude: Double?,
    val locationSource: LocationCaptureSource,
    val gisParcelCode: String?,
    val inspectionCount: Int,
    val maintenanceCount: Int,
    val lastInspectionAtEpochMillis: Long?,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class AssetInspectionItem(
    val inspectionId: Long,
    val assetId: Long,
    val inspectorUserId: Long,
    val inspectorName: String,
    val inspectionType: InspectionType,
    val recordedCondition: AssetConditionRating,
    val recordedOperationalStatus: AssetOperationalStatus,
    val damageReported: Boolean,
    val findingsSummary: String,
    val recommendedAction: String?,
    val latitudeAtInspection: Double?,
    val longitudeAtInspection: Double?,
    val inspectedAtEpochMillis: Long
)

data class AssetConditionHistoryItem(
    val historyId: Long,
    val assetId: Long,
    val previousCondition: AssetConditionRating?,
    val newCondition: AssetConditionRating,
    val previousOperationalStatus: AssetOperationalStatus?,
    val newOperationalStatus: AssetOperationalStatus,
    val changedByName: String,
    val changeSource: String,
    val reason: String,
    val changedAtEpochMillis: Long
)

data class AssetMaintenanceHistoryItem(
    val maintenanceHistoryId: Long,
    val assetId: Long,
    val linkedMaintenanceRequestId: Long?,
    val linkedMaintenanceRequestRef: String?,
    val linkedMaintenanceRequestTitle: String?,
    val linkedMaintenanceRequestStatus: MaintenanceRequestStatus?,
    val maintenanceType: AssetMaintenanceType,
    val workSummary: String,
    val workPerformedNotes: String,
    val costCents: Long?,
    val recordedByName: String,
    val performedAtEpochMillis: Long
)

data class MunicipalAssetDetail(
    val assetId: Long,
    val assetNumber: String,
    val name: String,
    val description: String,
    val category: AssetCategoryItem,
    val responsibleDepartmentId: Long,
    val responsibleDepartmentName: String,
    val linkedFacilityId: Long?,
    val linkedFacilityName: String?,
    val acquisitionOrInstallDateEpochDay: Long,
    val estimatedUsefulLifeYears: Int?,
    val conditionRating: AssetConditionRating,
    val operationalStatus: AssetOperationalStatus,
    val isDamaged: Boolean,
    val damageSummary: String?,
    val lastInspectionAtEpochMillis: Long?,
    val isDemonstrationData: Boolean,
    val location: AssetLocationItem,
    val inspections: List<AssetInspectionItem>,
    val conditionHistory: List<AssetConditionHistoryItem>,
    val maintenanceHistory: List<AssetMaintenanceHistoryItem>,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)

data class LinkableMaintenanceRequestItem(
    val requestId: Long,
    val requestReference: String,
    val title: String,
    val status: MaintenanceRequestStatus,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val alreadyLinkedToAsset: Boolean
)

data class AssetCategoryReportRow(
    val categoryName: String,
    val categoryCode: AssetCategoryCode,
    val totalCount: Int,
    val damagedOrCriticalCount: Int,
    val maintenanceRequiredCount: Int
)

data class AssetWardReportRow(
    val wardName: String,
    val totalAssets: Int,
    val damagedOrCriticalAssets: Int,
    val outOfServiceAssets: Int
)

data class LocationHotspotRow(
    val wardName: String,
    val suburbName: String,
    val openMaintenanceRequestsCount: Int,
    val damagedAssetsCount: Int,
    val totalHotspotScore: Int
)

data class OpenRequestLocationRow(
    val requestId: Long,
    val requestReference: String,
    val title: String,
    val categoryName: String,
    val status: MaintenanceRequestStatus,
    val priorityLabel: String?,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val latitude: Double?,
    val longitude: Double?
)

data class GisAssetReportSummary(
    val totalAssets: Int,
    val operationalAssets: Int,
    val damagedAssetsCount: Int,
    val maintenanceRequiredAssetsCount: Int,
    val openMaintenanceRequestsCount: Int,
    val totalFacilitiesCount: Int,
    val coordinatesCapturedCount: Int,
    val assetsByCategory: List<AssetCategoryReportRow>,
    val assetsByWard: List<AssetWardReportRow>,
    val damagedAssets: List<MunicipalAssetSummary>,
    val maintenanceHotspots: List<LocationHotspotRow>,
    val openRequestsByLocation: List<OpenRequestLocationRow>
)

data class LocationEntryInput(
    val wardId: Long? = null,
    val suburbId: Long? = null,
    val wardName: String,
    val suburbName: String,
    val streetAddress: String,
    val landmark: String? = null,
    val locationDescription: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationSource: LocationCaptureSource = LocationCaptureSource.MANUAL,
    val gisParcelCode: String? = null
)

data class RegisterAssetInput(
    val assetNumber: String? = null,
    val name: String,
    val description: String,
    val categoryId: Long,
    val responsibleDepartmentId: Long,
    val linkedFacilityId: Long? = null,
    val acquisitionOrInstallDateEpochDay: Long,
    val estimatedUsefulLifeYears: Int? = null,
    val conditionRating: AssetConditionRating = AssetConditionRating.GOOD,
    val operationalStatus: AssetOperationalStatus = AssetOperationalStatus.OPERATIONAL,
    val location: LocationEntryInput
)

data class UpdateAssetInput(
    val assetId: Long,
    val name: String,
    val description: String,
    val categoryId: Long,
    val responsibleDepartmentId: Long,
    val linkedFacilityId: Long? = null,
    val acquisitionOrInstallDateEpochDay: Long,
    val estimatedUsefulLifeYears: Int? = null,
    val conditionRating: AssetConditionRating,
    val operationalStatus: AssetOperationalStatus,
    val updateReason: String,
    val location: LocationEntryInput
)

data class RecordAssetInspectionInput(
    val assetId: Long,
    val inspectionType: InspectionType,
    val recordedCondition: AssetConditionRating,
    val recordedOperationalStatus: AssetOperationalStatus,
    val damageReported: Boolean,
    val findingsSummary: String,
    val recommendedAction: String? = null,
    val latitudeAtInspection: Double? = null,
    val longitudeAtInspection: Double? = null
)

data class ReportAssetDamageInput(
    val assetId: Long,
    val severityCondition: AssetConditionRating,
    val newOperationalStatus: AssetOperationalStatus,
    val damageSummary: String,
    val recommendedAction: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class RecordAssetMaintenanceInput(
    val assetId: Long,
    val linkedMaintenanceRequestId: Long? = null,
    val maintenanceType: AssetMaintenanceType,
    val workSummary: String,
    val workPerformedNotes: String,
    val costCents: Long? = null,
    val updatedCondition: AssetConditionRating? = null,
    val updatedOperationalStatus: AssetOperationalStatus? = null
)

sealed class GisAssetActionResult {
    data class Success(
        val message: String,
        val assetId: Long? = null,
        val assetNumber: String? = null
    ) : GisAssetActionResult()

    data class Failure(val message: String) : GisAssetActionResult()
}

object GisAssetPolicy {

    private val assetManageRoles = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.FLEET_OFFICER
    )

    private val inspectionAndDamageRoles = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.TECHNICIAN,
        UserRoleType.FLEET_OFFICER,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.BOOKING_OFFICER
    )

    private val maintenanceLinkRoles = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.TECHNICIAN,
        UserRoleType.FLEET_OFFICER
    )

    private val reportViewRoles = setOf(
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.AUDITOR,
        UserRoleType.COMPLIANCE_OFFICER,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.FLEET_OFFICER
    )

    fun canAccessStaffAssetRegister(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it.isEmployeeRole }
    }

    fun canManageAssets(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in assetManageRoles }
    }

    fun canInspectOrReportDamage(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in inspectionAndDamageRoles }
    }

    fun canRecordOrLinkMaintenance(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in maintenanceLinkRoles }
    }

    fun canViewReports(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in reportViewRoles }
    }

    fun canViewMaintenanceMapPins(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it.isEmployeeRole }
    }

    fun validateLocationInput(input: LocationEntryInput): String? {
        if (input.wardName.trim().isEmpty()) {
            return "Please select or enter a municipal ward."
        }
        if (input.suburbName.trim().isEmpty()) {
            return "Please select or enter a suburb or area."
        }
        if (input.streetAddress.trim().length < 3) {
            return "Please enter a street name or physical site address (minimum 3 characters)."
        }
        if (input.locationDescription.trim().length < 5) {
            return "Please provide a clear location description or nearest intersection (minimum 5 characters)."
        }
        val lat = input.latitude
        val lon = input.longitude
        if ((lat == null) != (lon == null)) {
            return "Provide both latitude and longitude together, or leave both blank (GPS is optional)."
        }
        if (lat != null && lon != null) {
            if (!lat.isFinite() || lat !in -90.0..90.0) {
                return "Latitude must be between -90.0 and 90.0 degrees."
            }
            if (!lon.isFinite() || lon !in -180.0..180.0) {
                return "Longitude must be between -180.0 and 180.0 degrees."
            }
        }
        return null
    }

    fun validateOptionalCoordinates(latitude: Double?, longitude: Double?): String? {
        if ((latitude == null) != (longitude == null)) {
            return "Provide both latitude and longitude together, or leave coordinates blank."
        }
        if (latitude != null && longitude != null) {
            if (!latitude.isFinite() || latitude !in -90.0..90.0) {
                return "Latitude must be between -90.0 and 90.0 degrees."
            }
            if (!longitude.isFinite() || longitude !in -180.0..180.0) {
                return "Longitude must be between -180.0 and 180.0 degrees."
            }
        }
        return null
    }

    fun formatCoordinates(latitude: Double?, longitude: Double?): String? {
        if (latitude == null || longitude == null) return null
        return String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
    }

    fun parseCoordinatePair(latText: String, lonText: String): Result<Pair<Double?, Double?>> {
        val cleanLat = latText.trim()
        val cleanLon = lonText.trim()
        if (cleanLat.isEmpty() && cleanLon.isEmpty()) {
            return Result.success(null to null)
        }
        if (cleanLat.isEmpty() || cleanLon.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter both latitude and longitude, or clear both fields."))
        }
        val lat = cleanLat.toDoubleOrNull()
            ?: return Result.failure(IllegalArgumentException("Latitude must be a valid decimal number."))
        val lon = cleanLon.toDoubleOrNull()
            ?: return Result.failure(IllegalArgumentException("Longitude must be a valid decimal number."))
        val error = validateOptionalCoordinates(lat, lon)
        return if (error != null) {
            Result.failure(IllegalArgumentException(error))
        } else {
            Result.success(lat to lon)
        }
    }
}
