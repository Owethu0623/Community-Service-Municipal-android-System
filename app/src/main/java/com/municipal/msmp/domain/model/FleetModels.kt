package com.municipal.msmp.domain.model

import java.time.LocalDate
import java.util.Locale

enum class VehicleType(
    val code: String,
    val displayName: String
) {
    BAKKIE("BAKKIE", "Utility Bakkie / Pickup"),
    SEDAN("SEDAN", "Inspector Pool Sedan"),
    TRUCK("TRUCK", "Municipal Truck"),
    VACUUM_TANKER("VACUUM_TANKER", "Vacuum / Sewer Tanker"),
    AERIAL_BUCKET_TRUCK("AERIAL_BUCKET_TRUCK", "Aerial Bucket Truck"),
    COMPACTOR_TRUCK("COMPACTOR_TRUCK", "Refuse Compactor"),
    SUV("SUV", "Field SUV / 4x4"),
    VAN("VAN", "Service Panel Van"),
    TRACTOR("TRACTOR", "Tractor / Plant"),
    TRAILER("TRAILER", "Towable Trailer"),
    OTHER("OTHER", "Other Municipal Vehicle");

    companion object {
        fun fromCode(code: String?): VehicleType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

enum class FuelType(
    val code: String,
    val displayName: String
) {
    DIESEL("DIESEL", "Diesel"),
    PETROL("PETROL", "Petrol"),
    HYBRID("HYBRID", "Hybrid"),
    ELECTRIC("ELECTRIC", "Electric"),
    LPG("LPG", "LPG"),
    NONE("NONE", "Non-Motorised / Trailer");

    companion object {
        fun fromCode(code: String?): FuelType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DIESEL
    }
}

enum class VehicleConditionRating(
    val code: String,
    val displayName: String
) {
    EXCELLENT("EXCELLENT", "Excellent"),
    GOOD("GOOD", "Good"),
    FAIR("FAIR", "Fair"),
    POOR("POOR", "Poor"),
    CRITICAL("CRITICAL", "Critical");

    companion object {
        fun fromCode(code: String?): VehicleConditionRating =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: GOOD
    }
}

enum class VehicleOperationalStatus(
    val code: String,
    val displayName: String
) {
    AVAILABLE("AVAILABLE", "Available"),
    ASSIGNED("ASSIGNED", "Assigned"),
    IN_MAINTENANCE("IN_MAINTENANCE", "In Maintenance"),
    OUT_OF_SERVICE("OUT_OF_SERVICE", "Out of Service"),
    DECOMMISSIONED("DECOMMISSIONED", "Decommissioned");

    companion object {
        fun fromCode(code: String?): VehicleOperationalStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: AVAILABLE
    }
}

enum class DriverStatus(
    val code: String,
    val displayName: String
) {
    ACTIVE("ACTIVE", "Active"),
    SUSPENDED("SUSPENDED", "Suspended"),
    LICENCE_EXPIRED("LICENCE_EXPIRED", "Licence Expired"),
    INACTIVE("INACTIVE", "Inactive");

    companion object {
        fun fromCode(code: String?): DriverStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

enum class AssignmentStatus(
    val code: String,
    val displayName: String
) {
    ACTIVE("ACTIVE", "Active"),
    RETURNED("RETURNED", "Returned"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String?): AssignmentStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}

enum class TripStatus(
    val code: String,
    val displayName: String
) {
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String?): TripStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: COMPLETED
    }
}

enum class VehicleMaintenanceType(
    val code: String,
    val displayName: String
) {
    CORRECTIVE_REPAIR("CORRECTIVE_REPAIR", "Corrective Repair"),
    ACCIDENT_REPAIR("ACCIDENT_REPAIR", "Accident / Body Repair"),
    TYRE_REPLACEMENT("TYRE_REPLACEMENT", "Tyres & Alignment"),
    ELECTRICAL_REPAIR("ELECTRICAL_REPAIR", "Auto Electrical Repair"),
    HYDRAULIC_REPAIR("HYDRAULIC_REPAIR", "Hydraulic / Boom Repair"),
    INSPECTION_REMEDIAL("INSPECTION_REMEDIAL", "Inspection Remedial"),
    OTHER("OTHER", "Other Workshop Repair");

    companion object {
        fun fromCode(code: String?): VehicleMaintenanceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: CORRECTIVE_REPAIR
    }
}

enum class VehicleMaintenanceStatus(
    val code: String,
    val displayName: String
) {
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromCode(code: String?): VehicleMaintenanceStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: COMPLETED
    }
}

enum class VehicleServiceType(
    val code: String,
    val displayName: String
) {
    SCHEDULED_MINOR("SCHEDULED_MINOR", "Scheduled Minor Service"),
    SCHEDULED_MAJOR("SCHEDULED_MAJOR", "Scheduled Major Service"),
    ROADWORTHY_INSPECTION("ROADWORTHY_INSPECTION", "Roadworthy Inspection"),
    ANNUAL_SAFETY("ANNUAL_SAFETY", "Annual Safety Inspection"),
    OEM_WARRANTY("OEM_WARRANTY", "OEM Warranty Service");

    companion object {
        fun fromCode(code: String?): VehicleServiceType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: SCHEDULED_MINOR
    }
}

enum class VehicleDocumentType(
    val code: String,
    val displayName: String
) {
    LICENCE_DISC("LICENCE_DISC", "Licence Disc"),
    INSURANCE_CERTIFICATE("INSURANCE_CERTIFICATE", "Insurance Certificate"),
    ROADWORTHY_CERTIFICATE("ROADWORTHY_CERTIFICATE", "Roadworthy Certificate"),
    SERVICE_INVOICE("SERVICE_INVOICE", "Service Invoice"),
    REPAIR_QUOTE("REPAIR_QUOTE", "Workshop Repair Quote"),
    TRIP_LOGSHEET("TRIP_LOGSHEET", "Trip Logsheet"),
    DRIVER_LICENCE_COPY("DRIVER_LICENCE_COPY", "Driver Licence Copy"),
    OTHER("OTHER", "Other Fleet Document");

    companion object {
        fun fromCode(code: String?): VehicleDocumentType =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OTHER
    }
}

data class FleetDepartmentOption(
    val departmentId: Long,
    val departmentCode: String,
    val name: String
)

data class FleetEmployeeOption(
    val employeeProfileId: Long,
    val employeeNumber: String,
    val fullName: String,
    val phoneNumber: String,
    val departmentId: Long?,
    val departmentName: String?
)

data class FleetMaintenanceRequestOption(
    val requestId: Long,
    val requestReference: String,
    val title: String,
    val statusLabel: String
)

data class VehicleDriverItem(
    val driverId: Long,
    val employeeProfileId: Long?,
    val departmentId: Long?,
    val departmentName: String?,
    val driverCode: String,
    val fullName: String,
    val phoneNumber: String,
    val licenceNumber: String,
    val licenceCode: String,
    val licenceExpiryEpochDay: Long,
    val prdpExpiryEpochDay: Long?,
    val driverStatus: DriverStatus,
    val hasActiveAssignment: Boolean,
    val isLicenceExpired: Boolean,
    val isLicenceExpiringSoon: Boolean,
    val isDemonstrationData: Boolean
)

data class VehicleSummary(
    val vehicleId: Long,
    val fleetNumber: String,
    val registrationNumber: String,
    val vehicleType: VehicleType,
    val make: String,
    val model: String,
    val modelYear: Int,
    val departmentId: Long,
    val departmentName: String,
    val assignedDriverId: Long?,
    val assignedDriverName: String?,
    val currentMileageKm: Long,
    val fuelType: FuelType,
    val licenceExpiryEpochDay: Long,
    val insuranceExpiryEpochDay: Long,
    val roadworthyExpiryEpochDay: Long?,
    val nextServiceDueDateEpochDay: Long?,
    val nextServiceDueMileageKm: Long?,
    val conditionRating: VehicleConditionRating,
    val operationalStatus: VehicleOperationalStatus,
    val homeDepot: String,
    val isServiceOverdue: Boolean,
    val isLicenceExpiringSoonOrExpired: Boolean,
    val isInsuranceExpiringSoonOrExpired: Boolean,
    val isRoadworthyExpiringSoonOrExpired: Boolean,
    val isDemonstrationData: Boolean,
    val updatedAtEpochMillis: Long
)

data class VehicleAssignmentItem(
    val assignmentId: Long,
    val assignmentReference: String,
    val vehicleId: Long,
    val fleetNumber: String,
    val registrationNumber: String,
    val vehicleDisplayName: String,
    val driverId: Long,
    val driverName: String,
    val driverCode: String,
    val departmentId: Long,
    val departmentName: String,
    val assignedByName: String,
    val returnedByName: String?,
    val purpose: String,
    val assignedAtEpochMillis: Long,
    val expectedReturnEpochDay: Long?,
    val returnedAtEpochMillis: Long?,
    val startMileageKm: Long,
    val endMileageKm: Long?,
    val assignmentStatus: AssignmentStatus,
    val returnConditionNotes: String?
)

data class VehicleTripItem(
    val tripId: Long,
    val tripReference: String,
    val assignmentId: Long?,
    val vehicleId: Long,
    val fleetNumber: String,
    val registrationNumber: String,
    val driverId: Long,
    val driverName: String,
    val linkedMaintenanceRequestId: Long?,
    val linkedMaintenanceRequestRef: String?,
    val purpose: String,
    val originLocation: String,
    val destinationLocation: String,
    val startedAtEpochMillis: Long,
    val endedAtEpochMillis: Long?,
    val startMileageKm: Long,
    val endMileageKm: Long?,
    val distanceKm: Long?,
    val tripStatus: TripStatus,
    val notes: String?
)

data class VehicleMaintenanceItem(
    val maintenanceId: Long,
    val vehicleId: Long,
    val fleetNumber: String,
    val maintenanceType: VehicleMaintenanceType,
    val issueSummary: String,
    val workPerformed: String,
    val providerName: String,
    val costCents: Long,
    val odometerMileageKm: Long,
    val startedDateEpochDay: Long,
    val completedDateEpochDay: Long?,
    val downtimeDays: Int,
    val maintenanceStatus: VehicleMaintenanceStatus,
    val recordedByName: String
)

data class VehicleServiceItem(
    val serviceId: Long,
    val vehicleId: Long,
    val fleetNumber: String,
    val serviceType: VehicleServiceType,
    val serviceDateEpochDay: Long,
    val serviceMileageKm: Long,
    val providerName: String,
    val costCents: Long,
    val downtimeDays: Int,
    val nextServiceDateEpochDay: Long,
    val nextServiceMileageKm: Long,
    val notes: String?,
    val recordedByName: String
)

data class FuelTransactionItem(
    val fuelTransactionId: Long,
    val vehicleId: Long,
    val fleetNumber: String,
    val driverId: Long?,
    val driverName: String?,
    val receiptReference: String,
    val fuelType: FuelType,
    val quantityLitres: Double,
    val costCents: Long,
    val odometerMileageKm: Long,
    val stationName: String,
    val transactionDateEpochDay: Long,
    val isFullTank: Boolean,
    val notes: String?,
    val recordedByName: String
)

data class FuelConsumptionSummary(
    val transactionCount: Int,
    val totalLitres: Double,
    val totalCostCents: Long,
    val coveredDistanceKm: Long?,
    val litresPer100Km: Double?,
    val costPerKmCents: Long?,
    val hasSufficientData: Boolean,
    val statusExplanation: String
)

data class VehicleDocumentItem(
    val vehicleDocumentId: Long,
    val vehicleId: Long,
    val documentType: VehicleDocumentType,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val expiryDateEpochDay: Long?,
    val uploadedByName: String,
    val uploadedAtEpochMillis: Long
)

data class VehicleStatusHistoryItem(
    val statusHistoryId: Long,
    val vehicleId: Long,
    val previousStatus: VehicleOperationalStatus?,
    val newStatus: VehicleOperationalStatus,
    val previousCondition: VehicleConditionRating?,
    val newCondition: VehicleConditionRating,
    val mileageAtChangeKm: Long,
    val changedByName: String,
    val changeSource: String,
    val reason: String,
    val changedAtEpochMillis: Long
)

data class VehicleDetail(
    val summary: VehicleSummary,
    val vinNumber: String?,
    val tankCapacityLitres: Double?,
    val serviceIntervalKm: Long,
    val serviceIntervalDays: Int,
    val lastServiceDateEpochDay: Long?,
    val lastServiceMileageKm: Long?,
    val notes: String?,
    val activeAssignment: VehicleAssignmentItem?,
    val assignments: List<VehicleAssignmentItem>,
    val trips: List<VehicleTripItem>,
    val maintenanceRecords: List<VehicleMaintenanceItem>,
    val serviceRecords: List<VehicleServiceItem>,
    val fuelTransactions: List<FuelTransactionItem>,
    val fuelConsumptionSummary: FuelConsumptionSummary,
    val documents: List<VehicleDocumentItem>,
    val statusHistory: List<VehicleStatusHistoryItem>,
    val totalMaintenanceAndServiceCostCents: Long,
    val totalDowntimeDays: Int,
    val createdAtEpochMillis: Long
)

data class FleetExpiryAlertItem(
    val stableKey: String,
    val alertTitle: String,
    val subtitle: String,
    val alertCategory: String,
    val expiryEpochDay: Long,
    val daysRemaining: Long,
    val isOverdueOrExpired: Boolean,
    val vehicleId: Long? = null,
    val driverId: Long? = null
)

data class FleetDashboardSummary(
    val totalVehicles: Int = 0,
    val availableVehicles: Int = 0,
    val assignedVehicles: Int = 0,
    val maintenanceVehicles: Int = 0,
    val outOfServiceVehicles: Int = 0,
    val overdueServicingCount: Int = 0,
    val upcomingLicenceOrInspectionExpiriesCount: Int = 0,
    val activeAssignmentsCount: Int = 0,
    val activeDriversCount: Int = 0,
    val attentionVehicles: List<VehicleSummary> = emptyList(),
    val expiryAndServiceAlerts: List<FleetExpiryAlertItem> = emptyList(),
    val recentAssignments: List<VehicleAssignmentItem> = emptyList()
)

data class FleetDepartmentUtilisationRow(
    val departmentName: String,
    val totalVehicles: Int,
    val availableVehicles: Int,
    val assignedVehicles: Int,
    val maintenanceVehicles: Int,
    val totalTripsCount: Int,
    val totalTripDistanceKm: Long
)

data class VehicleUtilisationRow(
    val vehicleId: Long,
    val fleetNumber: String,
    val registrationNumber: String,
    val vehicleDisplayName: String,
    val operationalStatus: VehicleOperationalStatus,
    val currentMileageKm: Long,
    val assignmentCount: Int,
    val completedTripsCount: Int,
    val totalTripDistanceKm: Long,
    val totalMaintenanceAndServiceCostCents: Long,
    val totalDowntimeDays: Int,
    val fuelConsumption: FuelConsumptionSummary
)

data class FleetReportSummary(
    val totalVehicles: Int,
    val availableVehicles: Int,
    val assignedVehicles: Int,
    val inMaintenanceVehicles: Int,
    val outOfServiceVehicles: Int,
    val decommissionedVehicles: Int,
    val overdueServiceCount: Int,
    val totalActiveAssignments: Int,
    val totalReturnedAssignments: Int,
    val totalTripsCompleted: Int,
    val totalRecordedTripDistanceKm: Long,
    val totalServiceCostCents: Long,
    val totalMaintenanceRepairCostCents: Long,
    val totalWorkshopDowntimeDays: Int,
    val totalFuelTransactionsCount: Int,
    val totalFuelLitres: Double,
    val totalFuelCostCents: Long,
    val vehiclesWithSufficientFuelData: Int,
    val departmentBreakdown: List<FleetDepartmentUtilisationRow>,
    val vehicleUtilisation: List<VehicleUtilisationRow>,
    val expiryAlerts: List<FleetExpiryAlertItem>
)

data class RegisterVehicleInput(
    val fleetNumber: String,
    val registrationNumber: String,
    val vehicleType: VehicleType,
    val make: String,
    val model: String,
    val modelYear: Int,
    val vinNumber: String? = null,
    val departmentId: Long,
    val currentMileageKm: Long,
    val fuelType: FuelType,
    val tankCapacityLitres: Double? = null,
    val licenceExpiryEpochDay: Long,
    val insuranceExpiryEpochDay: Long,
    val roadworthyExpiryEpochDay: Long? = null,
    val serviceIntervalKm: Long = 15_000L,
    val serviceIntervalDays: Int = 180,
    val lastServiceDateEpochDay: Long? = null,
    val lastServiceMileageKm: Long? = null,
    val nextServiceDueDateEpochDay: Long? = null,
    val nextServiceDueMileageKm: Long? = null,
    val conditionRating: VehicleConditionRating = VehicleConditionRating.GOOD,
    val operationalStatus: VehicleOperationalStatus = VehicleOperationalStatus.AVAILABLE,
    val homeDepot: String = "Civic Fleet Depot",
    val notes: String? = null
)

data class UpdateVehicleInput(
    val vehicleId: Long,
    val fleetNumber: String,
    val registrationNumber: String,
    val vehicleType: VehicleType,
    val make: String,
    val model: String,
    val modelYear: Int,
    val vinNumber: String? = null,
    val departmentId: Long,
    val currentMileageKm: Long,
    val fuelType: FuelType,
    val tankCapacityLitres: Double? = null,
    val licenceExpiryEpochDay: Long,
    val insuranceExpiryEpochDay: Long,
    val roadworthyExpiryEpochDay: Long? = null,
    val serviceIntervalKm: Long = 15_000L,
    val serviceIntervalDays: Int = 180,
    val nextServiceDueDateEpochDay: Long? = null,
    val nextServiceDueMileageKm: Long? = null,
    val conditionRating: VehicleConditionRating,
    val operationalStatus: VehicleOperationalStatus,
    val homeDepot: String,
    val notes: String? = null,
    val updateReason: String
)

data class RegisterDriverInput(
    val employeeProfileId: Long? = null,
    val departmentId: Long? = null,
    val driverCode: String? = null,
    val fullName: String,
    val phoneNumber: String,
    val licenceNumber: String,
    val licenceCode: String,
    val licenceExpiryEpochDay: Long,
    val prdpExpiryEpochDay: Long? = null,
    val driverStatus: DriverStatus = DriverStatus.ACTIVE
)

data class AssignVehicleInput(
    val vehicleId: Long,
    val driverId: Long,
    val departmentId: Long? = null,
    val purpose: String,
    val expectedReturnEpochDay: Long? = null,
    val startMileageKm: Long
)

data class ReturnVehicleInput(
    val assignmentId: Long,
    val endMileageKm: Long,
    val conditionRating: VehicleConditionRating,
    val returnConditionNotes: String? = null,
    val sendToMaintenance: Boolean = false
)

data class RecordTripInput(
    val vehicleId: Long,
    val driverId: Long? = null,
    val assignmentId: Long? = null,
    val linkedMaintenanceRequestId: Long? = null,
    val purpose: String,
    val originLocation: String,
    val destinationLocation: String,
    val startMileageKm: Long,
    val endMileageKm: Long,
    val notes: String? = null
)

data class RecordVehicleServiceInput(
    val vehicleId: Long,
    val serviceType: VehicleServiceType,
    val serviceDateEpochDay: Long,
    val serviceMileageKm: Long,
    val providerName: String,
    val costCents: Long,
    val downtimeDays: Int = 0,
    val nextServiceDateEpochDay: Long,
    val nextServiceMileageKm: Long,
    val notes: String? = null
)

data class RecordVehicleMaintenanceInput(
    val vehicleId: Long,
    val maintenanceType: VehicleMaintenanceType,
    val issueSummary: String,
    val workPerformed: String,
    val providerName: String,
    val costCents: Long,
    val odometerMileageKm: Long,
    val startedDateEpochDay: Long,
    val completedDateEpochDay: Long? = null,
    val downtimeDays: Int = 0,
    val markVehicleInMaintenance: Boolean = true
)

data class CompleteVehicleMaintenanceInput(
    val maintenanceId: Long,
    val workPerformed: String,
    val finalCostCents: Long,
    val completedDateEpochDay: Long,
    val downtimeDays: Int,
    val updatedCondition: VehicleConditionRating = VehicleConditionRating.GOOD
)

data class RecordFuelTransactionInput(
    val vehicleId: Long,
    val driverId: Long? = null,
    val receiptReference: String,
    val fuelType: FuelType,
    val quantityLitres: Double,
    val costCents: Long,
    val odometerMileageKm: Long,
    val stationName: String,
    val transactionDateEpochDay: Long,
    val isFullTank: Boolean = true,
    val notes: String? = null
)

data class AttachVehicleDocumentInput(
    val vehicleId: Long,
    val documentType: VehicleDocumentType,
    val title: String,
    val fileName: String,
    val relativeStoragePath: String,
    val mimeType: String,
    val fileSizeBytes: Long,
    val expiryDateEpochDay: Long? = null
)

data class UpdateVehicleStatusInput(
    val vehicleId: Long,
    val newStatus: VehicleOperationalStatus,
    val newCondition: VehicleConditionRating,
    val mileageAtChangeKm: Long,
    val reason: String
)

sealed class FleetActionResult {
    data class Success(
        val message: String,
        val recordId: Long? = null,
        val referenceCode: String? = null
    ) : FleetActionResult()

    data class Failure(val message: String) : FleetActionResult()
}

object FleetPolicy {

    const val EXPIRY_WARNING_WINDOW_DAYS = 30L

    private val vehicleRegisterManageRoles = setOf(
        UserRoleType.FLEET_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR
    )

    private val assignmentManageRoles = setOf(
        UserRoleType.FLEET_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR
    )

    private val tripAndFuelLogRoles = setOf(
        UserRoleType.FLEET_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.TECHNICIAN,
        UserRoleType.PROJECT_MANAGER,
        UserRoleType.STORES_OFFICER
    )

    private val maintenanceAndServiceRoles = setOf(
        UserRoleType.FLEET_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.TECHNICIAN
    )

    private val reportViewRoles = setOf(
        UserRoleType.FLEET_OFFICER,
        UserRoleType.ADMINISTRATOR,
        UserRoleType.DEPARTMENT_MANAGER,
        UserRoleType.SUPERVISOR,
        UserRoleType.AUDITOR,
        UserRoleType.FINANCE_OFFICER,
        UserRoleType.COMPLIANCE_OFFICER
    )

    fun canAccessFleet(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it.isEmployeeRole }
    }

    fun canManageVehicleRegister(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in vehicleRegisterManageRoles }
    }

    fun canManageAssignments(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in assignmentManageRoles }
    }

    fun canLogTripsAndFuel(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in tripAndFuelLogRoles }
    }

    fun canManageMaintenanceAndService(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in maintenanceAndServiceRoles }
    }

    fun canViewFleetReports(user: AuthenticatedUser?): Boolean {
        if (user == null || user.accountStatus != AccountStatus.ACTIVE) return false
        return user.roles.any { it in reportViewRoles }
    }

    fun isServiceOverdue(
        nextServiceDueDateEpochDay: Long?,
        nextServiceDueMileageKm: Long?,
        currentMileageKm: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Boolean {
        val overdueByDate = nextServiceDueDateEpochDay != null && nextServiceDueDateEpochDay <= todayEpochDay
        val overdueByMileage = nextServiceDueMileageKm != null && currentMileageKm >= nextServiceDueMileageKm
        return overdueByDate || overdueByMileage
    }

    fun daysUntilExpiry(
        expiryEpochDay: Long,
        todayEpochDay: Long = LocalDate.now().toEpochDay()
    ): Long = expiryEpochDay - todayEpochDay

    fun isExpiringSoonOrExpired(
        expiryEpochDay: Long?,
        todayEpochDay: Long = LocalDate.now().toEpochDay(),
        windowDays: Long = EXPIRY_WARNING_WINDOW_DAYS
    ): Boolean {
        if (expiryEpochDay == null) return false
        return expiryEpochDay <= todayEpochDay + windowDays
    }

    /**
     * Calculates fuel consumption (L/100km and cost/km) strictly when enough real
     * odometer-backed fuel logs exist; otherwise reports insufficient data honestly.
     */
    fun computeFuelConsumption(transactions: List<FuelTransactionItem>): FuelConsumptionSummary {
        if (transactions.isEmpty()) {
            return FuelConsumptionSummary(
                transactionCount = 0,
                totalLitres = 0.0,
                totalCostCents = 0L,
                coveredDistanceKm = null,
                litresPer100Km = null,
                costPerKmCents = null,
                hasSufficientData = false,
                statusExplanation = "No fuel transactions recorded yet. At least 2 chronological odometer-backed fills are required to calculate consumption."
            )
        }

        val sorted = transactions.sortedWith(
            compareBy<FuelTransactionItem>(
                { it.transactionDateEpochDay },
                { it.odometerMileageKm },
                { it.fuelTransactionId }
            )
        )
        val totalLitres = sorted.sumOf { it.quantityLitres }
        val totalCostCents = sorted.sumOf { it.costCents }

        if (sorted.size < 2) {
            return FuelConsumptionSummary(
                transactionCount = sorted.size,
                totalLitres = totalLitres,
                totalCostCents = totalCostCents,
                coveredDistanceKm = null,
                litresPer100Km = null,
                costPerKmCents = null,
                hasSufficientData = false,
                statusExplanation = "Insufficient fuel history (1 entry recorded). Record at least one subsequent odometer-backed fuel fill to calculate L/100km."
            )
        }

        val first = sorted.first()
        val last = sorted.last()
        val distanceKm = last.odometerMileageKm - first.odometerMileageKm
        if (distanceKm <= 0L) {
            return FuelConsumptionSummary(
                transactionCount = sorted.size,
                totalLitres = totalLitres,
                totalCostCents = totalCostCents,
                coveredDistanceKm = null,
                litresPer100Km = null,
                costPerKmCents = null,
                hasSufficientData = false,
                statusExplanation = "Insufficient odometer progression (${first.odometerMileageKm} km to ${last.odometerMileageKm} km) to calculate fuel consumption."
            )
        }

        val subsequentTransactions = sorted.drop(1)
        val litresUsed = subsequentTransactions.sumOf { it.quantityLitres }
        val costUsedCents = subsequentTransactions.sumOf { it.costCents }
        if (litresUsed <= 0.0) {
            return FuelConsumptionSummary(
                transactionCount = sorted.size,
                totalLitres = totalLitres,
                totalCostCents = totalCostCents,
                coveredDistanceKm = distanceKm,
                litresPer100Km = null,
                costPerKmCents = null,
                hasSufficientData = false,
                statusExplanation = "Subsequent fuel entries have zero litres; cannot compute L/100km."
            )
        }

        val litresPer100Km = (litresUsed / distanceKm.toDouble()) * 100.0
        val costPerKmCents = (costUsedCents.toDouble() / distanceKm.toDouble()).toLong()

        return FuelConsumptionSummary(
            transactionCount = sorted.size,
            totalLitres = totalLitres,
            totalCostCents = totalCostCents,
            coveredDistanceKm = distanceKm,
            litresPer100Km = litresPer100Km,
            costPerKmCents = costPerKmCents,
            hasSufficientData = true,
            statusExplanation = String.format(
                Locale.US,
                "Calculated across %,d km between %,d km and %,d km (%d refills after baseline).",
                distanceKm,
                first.odometerMileageKm,
                last.odometerMileageKm,
                subsequentTransactions.size
            )
        )
    }

    fun formatConsumptionRate(litresPer100Km: Double?): String =
        if (litresPer100Km == null) "Insufficient data"
        else String.format(Locale.US, "%.1f L/100km", litresPer100Km)

    fun formatLitres(litres: Double): String =
        String.format(Locale.US, "%.1f L", litres)

    fun parseIsoDateEpochDay(dateText: String): Long? {
        val clean = dateText.trim()
        if (clean.isEmpty()) return null
        return runCatching { LocalDate.parse(clean).toEpochDay() }.getOrNull()
    }
}
