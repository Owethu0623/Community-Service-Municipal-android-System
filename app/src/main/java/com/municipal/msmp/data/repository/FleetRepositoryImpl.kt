package com.municipal.msmp.data.repository

import androidx.room.withTransaction
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.NotificationEntity
import com.municipal.msmp.data.local.entity.NotificationReadStateEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDocumentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity
import com.municipal.msmp.data.local.relation.VehicleWithDetails
import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.AssignmentStatus
import com.municipal.msmp.domain.model.AttachVehicleDocumentInput
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.CompleteVehicleMaintenanceInput
import com.municipal.msmp.domain.model.DriverStatus
import com.municipal.msmp.domain.model.FleetActionResult
import com.municipal.msmp.domain.model.FleetDashboardSummary
import com.municipal.msmp.domain.model.FleetDepartmentOption
import com.municipal.msmp.domain.model.FleetDepartmentUtilisationRow
import com.municipal.msmp.domain.model.FleetEmployeeOption
import com.municipal.msmp.domain.model.FleetExpiryAlertItem
import com.municipal.msmp.domain.model.FleetMaintenanceRequestOption
import com.municipal.msmp.domain.model.FleetPolicy
import com.municipal.msmp.domain.model.FleetReportSummary
import com.municipal.msmp.domain.model.FuelTransactionItem
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import com.municipal.msmp.domain.model.NotificationCategory
import com.municipal.msmp.domain.model.NotificationPriority
import com.municipal.msmp.domain.model.RecordFuelTransactionInput
import com.municipal.msmp.domain.model.RecordTripInput
import com.municipal.msmp.domain.model.RecordVehicleMaintenanceInput
import com.municipal.msmp.domain.model.RecordVehicleServiceInput
import com.municipal.msmp.domain.model.RegisterDriverInput
import com.municipal.msmp.domain.model.RegisterVehicleInput
import com.municipal.msmp.domain.model.ReturnVehicleInput
import com.municipal.msmp.domain.model.TripStatus
import com.municipal.msmp.domain.model.UpdateVehicleInput
import com.municipal.msmp.domain.model.UpdateVehicleStatusInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VehicleAssignmentItem
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleDetail
import com.municipal.msmp.domain.model.VehicleDocumentItem
import com.municipal.msmp.domain.model.VehicleDocumentType
import com.municipal.msmp.domain.model.VehicleDriverItem
import com.municipal.msmp.domain.model.VehicleMaintenanceItem
import com.municipal.msmp.domain.model.VehicleMaintenanceStatus
import com.municipal.msmp.domain.model.VehicleMaintenanceType
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleServiceItem
import com.municipal.msmp.domain.model.VehicleServiceType
import com.municipal.msmp.domain.model.VehicleStatusHistoryItem
import com.municipal.msmp.domain.model.VehicleSummary
import com.municipal.msmp.domain.model.VehicleTripItem
import com.municipal.msmp.domain.model.VehicleType
import com.municipal.msmp.domain.model.VehicleUtilisationRow
import com.municipal.msmp.domain.model.formatEpochDay
import com.municipal.msmp.domain.repository.FleetRepository
import java.time.LocalDate
import java.time.Year
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Room-backed implementation of [FleetRepository] for Module 11 (Batch 13).
 *
 * - Enforces all fleet role/permission checks in business logic ([FleetPolicy]).
 * - Prevents overlapping active vehicle/driver assignments and backwards odometer readings.
 * - Computes fuel efficiency only when at least 2 chronological odometer-backed logs exist.
 * - Persists records locally on a single device with Room without cross-device sync.
 */
class FleetRepositoryImpl(
    private val database: MsmpDatabase,
    private val seeder: DatabaseSeeder,
    private val attachmentStorageManager: AttachmentStorageManager
) : FleetRepository {

    private val fleetDao = database.fleetDao()
    private val departmentDao = database.departmentDao()
    private val employeeProfileDao = database.employeeProfileDao()
    private val maintenanceRequestDao = database.maintenanceRequestDao()
    private val userDao = database.userDao()
    private val notificationDao = database.notificationCentreDao()

    override fun observeFleetDashboard(actor: AuthenticatedUser?): Flow<FleetDashboardSummary> = flow {
        if (!FleetPolicy.canAccessFleet(actor)) {
            emit(FleetDashboardSummary())
            return@flow
        }
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllVehiclesWithDetails(),
                fleetDao.observeAllDrivers(),
                fleetDao.observeAllAssignments(),
                departmentDao.observeAllDepartments(),
                userDao.observeAllUsersWithRoles()
            ) { vehicles, drivers, assignments, departments, users ->
                val today = LocalDate.now().toEpochDay()
                val deptMap = departments.associateBy { it.departmentId }
                val driverMap = drivers.associateBy { it.driverId }
                val userMap = users.associateBy { it.user.userId }
                val vehicleMap = vehicles.associateBy { it.vehicle.vehicleId }

                val summaries = vehicles.map { rel ->
                    rel.toSummary(deptMap[rel.vehicle.departmentId]?.name, today)
                }

                val alerts = buildExpiryAndServiceAlerts(
                    vehicles = summaries,
                    drivers = drivers.map { d ->
                        d.toDriverItem(
                            departmentName = d.departmentId?.let { deptMap[it]?.name },
                            hasActiveAssignment = assignments.any {
                                it.driverId == d.driverId && it.assignmentStatus == AssignmentStatus.ACTIVE.code
                            },
                            todayEpochDay = today
                        )
                    },
                    todayEpochDay = today
                )

                val assignmentItems = assignments
                    .sortedByDescending { it.assignedAtEpochMillis }
                    .take(8)
                    .mapNotNull { asg ->
                        val vRel = vehicleMap[asg.vehicleId] ?: return@mapNotNull null
                        val driver = driverMap[asg.driverId] ?: return@mapNotNull null
                        val deptName = deptMap[asg.departmentId]?.name ?: "Department"
                        asg.toItem(
                            vehicle = vRel.vehicle,
                            driver = driver,
                            departmentName = deptName,
                            assignedByName = asg.assignedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Desk",
                            returnedByName = asg.returnedByUserId?.let { userMap[it]?.user?.fullName }
                        )
                    }

                FleetDashboardSummary(
                    totalVehicles = summaries.size,
                    availableVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.AVAILABLE },
                    assignedVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.ASSIGNED },
                    maintenanceVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE },
                    outOfServiceVehicles = summaries.count {
                        it.operationalStatus == VehicleOperationalStatus.OUT_OF_SERVICE ||
                            it.operationalStatus == VehicleOperationalStatus.DECOMMISSIONED
                    },
                    overdueServicingCount = summaries.count { it.isServiceOverdue },
                    upcomingLicenceOrInspectionExpiriesCount = alerts.count { it.alertCategory != "SERVICE" },
                    activeAssignmentsCount = assignments.count { it.assignmentStatus == AssignmentStatus.ACTIVE.code },
                    activeDriversCount = drivers.count { it.driverStatus == DriverStatus.ACTIVE.code },
                    attentionVehicles = summaries.filter {
                        it.isServiceOverdue ||
                            it.isLicenceExpiringSoonOrExpired ||
                            it.isInsuranceExpiringSoonOrExpired ||
                            it.isRoadworthyExpiringSoonOrExpired ||
                            it.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE ||
                            it.operationalStatus == VehicleOperationalStatus.OUT_OF_SERVICE
                    },
                    expiryAndServiceAlerts = alerts,
                    recentAssignments = assignmentItems
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeVehicles(): Flow<List<VehicleSummary>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllVehiclesWithDetails(),
                departmentDao.observeAllDepartments()
            ) { vehicles, departments ->
                val today = LocalDate.now().toEpochDay()
                val deptMap = departments.associateBy { it.departmentId }
                vehicles.map { rel ->
                    rel.toSummary(deptMap[rel.vehicle.departmentId]?.name, today)
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeVehicleDetail(vehicleId: Long): Flow<VehicleDetail?> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeVehicleWithDetailsById(vehicleId),
                fleetDao.observeAllDrivers(),
                departmentDao.observeAllDepartments(),
                userDao.observeAllUsersWithRoles(),
                maintenanceRequestDao.observeAllRequestsOperational()
            ) { rel, drivers, departments, users, requests ->
                if (rel == null) return@combine null
                val today = LocalDate.now().toEpochDay()
                val deptMap = departments.associateBy { it.departmentId }
                val driverMap = drivers.associateBy { it.driverId }
                val userMap = users.associateBy { it.user.userId }
                val requestMap = requests.associateBy { it.request.requestId }

                val summary = rel.toSummary(deptMap[rel.vehicle.departmentId]?.name, today)

                val assignmentItems = rel.assignments
                    .sortedByDescending { it.assignedAtEpochMillis }
                    .map { asg ->
                        val drv = driverMap[asg.driverId]
                        asg.toItem(
                            vehicle = rel.vehicle,
                            driverName = drv?.fullName ?: "Driver #${asg.driverId}",
                            driverCode = drv?.driverCode ?: "-",
                            departmentName = deptMap[asg.departmentId]?.name ?: "Department",
                            assignedByName = asg.assignedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Desk",
                            returnedByName = asg.returnedByUserId?.let { userMap[it]?.user?.fullName }
                        )
                    }

                val tripItems = rel.trips
                    .sortedByDescending { it.startedAtEpochMillis }
                    .map { trp ->
                        val drv = driverMap[trp.driverId]
                        val linkedReq = trp.linkedMaintenanceRequestId?.let { requestMap[it] }
                        VehicleTripItem(
                            tripId = trp.tripId,
                            tripReference = trp.tripReference,
                            assignmentId = trp.assignmentId,
                            vehicleId = trp.vehicleId,
                            fleetNumber = rel.vehicle.fleetNumber,
                            registrationNumber = rel.vehicle.registrationNumber,
                            driverId = trp.driverId,
                            driverName = drv?.fullName ?: "Driver #${trp.driverId}",
                            linkedMaintenanceRequestId = trp.linkedMaintenanceRequestId,
                            linkedMaintenanceRequestRef = linkedReq?.request?.requestReference,
                            purpose = trp.purpose,
                            originLocation = trp.originLocation,
                            destinationLocation = trp.destinationLocation,
                            startedAtEpochMillis = trp.startedAtEpochMillis,
                            endedAtEpochMillis = trp.endedAtEpochMillis,
                            startMileageKm = trp.startMileageKm,
                            endMileageKm = trp.endMileageKm,
                            distanceKm = trp.distanceKm,
                            tripStatus = TripStatus.fromCode(trp.tripStatus),
                            notes = trp.notes
                        )
                    }

                val maintenanceItems = rel.maintenanceRecords
                    .sortedWith(
                        compareByDescending<VehicleMaintenanceEntity> { it.startedDateEpochDay }
                            .thenByDescending { it.createdAtEpochMillis }
                    )
                    .map { m ->
                        VehicleMaintenanceItem(
                            maintenanceId = m.maintenanceId,
                            vehicleId = m.vehicleId,
                            fleetNumber = rel.vehicle.fleetNumber,
                            maintenanceType = VehicleMaintenanceType.fromCode(m.maintenanceType),
                            issueSummary = m.issueSummary,
                            workPerformed = m.workPerformed,
                            providerName = m.providerName,
                            costCents = m.costCents,
                            odometerMileageKm = m.odometerMileageKm,
                            startedDateEpochDay = m.startedDateEpochDay,
                            completedDateEpochDay = m.completedDateEpochDay,
                            downtimeDays = m.downtimeDays,
                            maintenanceStatus = VehicleMaintenanceStatus.fromCode(m.maintenanceStatus),
                            recordedByName = m.recordedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Workshop"
                        )
                    }

                val serviceItems = rel.serviceRecords
                    .sortedWith(
                        compareByDescending<VehicleServiceEntity> { it.serviceDateEpochDay }
                            .thenByDescending { it.createdAtEpochMillis }
                    )
                    .map { s ->
                        VehicleServiceItem(
                            serviceId = s.serviceId,
                            vehicleId = s.vehicleId,
                            fleetNumber = rel.vehicle.fleetNumber,
                            serviceType = VehicleServiceType.fromCode(s.serviceType),
                            serviceDateEpochDay = s.serviceDateEpochDay,
                            serviceMileageKm = s.serviceMileageKm,
                            providerName = s.providerName,
                            costCents = s.costCents,
                            downtimeDays = s.downtimeDays,
                            nextServiceDateEpochDay = s.nextServiceDateEpochDay,
                            nextServiceMileageKm = s.nextServiceMileageKm,
                            notes = s.notes,
                            recordedByName = s.recordedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Workshop"
                        )
                    }

                val fuelItems = rel.fuelTransactions
                    .sortedWith(
                        compareByDescending<FuelTransactionEntity> { it.transactionDateEpochDay }
                            .thenByDescending { it.odometerMileageKm }
                    )
                    .map { f ->
                        FuelTransactionItem(
                            fuelTransactionId = f.fuelTransactionId,
                            vehicleId = f.vehicleId,
                            fleetNumber = rel.vehicle.fleetNumber,
                            driverId = f.driverId,
                            driverName = f.driverId?.let { driverMap[it]?.fullName },
                            receiptReference = f.receiptReference,
                            fuelType = FuelType.fromCode(f.fuelType),
                            quantityLitres = f.quantityLitres,
                            costCents = f.costCents,
                            odometerMileageKm = f.odometerMileageKm,
                            stationName = f.stationName,
                            transactionDateEpochDay = f.transactionDateEpochDay,
                            isFullTank = f.isFullTank,
                            notes = f.notes,
                            recordedByName = f.recordedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Desk"
                        )
                    }

                val consumptionSummary = FleetPolicy.computeFuelConsumption(fuelItems)

                val docItems = rel.documents
                    .sortedByDescending { it.uploadedAtEpochMillis }
                    .map { d ->
                        VehicleDocumentItem(
                            vehicleDocumentId = d.vehicleDocumentId,
                            vehicleId = d.vehicleId,
                            documentType = VehicleDocumentType.fromCode(d.documentType),
                            title = d.title,
                            fileName = d.fileName,
                            relativeStoragePath = d.relativeStoragePath,
                            mimeType = d.mimeType,
                            fileSizeBytes = d.fileSizeBytes,
                            expiryDateEpochDay = d.expiryDateEpochDay,
                            uploadedByName = d.uploadedByUserId?.let { userMap[it]?.user?.fullName } ?: "Municipal Staff",
                            uploadedAtEpochMillis = d.uploadedAtEpochMillis
                        )
                    }

                val historyItems = rel.statusHistory
                    .sortedByDescending { it.changedAtEpochMillis }
                    .map { h ->
                        VehicleStatusHistoryItem(
                            statusHistoryId = h.statusHistoryId,
                            vehicleId = h.vehicleId,
                            previousStatus = h.previousStatus?.let { VehicleOperationalStatus.fromCode(it) },
                            newStatus = VehicleOperationalStatus.fromCode(h.newStatus),
                            previousCondition = h.previousCondition?.let { VehicleConditionRating.fromCode(it) },
                            newCondition = VehicleConditionRating.fromCode(h.newCondition),
                            mileageAtChangeKm = h.mileageAtChangeKm,
                            changedByName = h.changedByUserId?.let { userMap[it]?.user?.fullName } ?: "System Seed",
                            changeSource = h.changeSource,
                            reason = h.reason,
                            changedAtEpochMillis = h.changedAtEpochMillis
                        )
                    }

                val totalMaintenanceAndServiceCost =
                    maintenanceItems.sumOf { it.costCents } + serviceItems.sumOf { it.costCents }
                val totalDowntime =
                    maintenanceItems.sumOf { it.downtimeDays } + serviceItems.sumOf { it.downtimeDays }

                VehicleDetail(
                    summary = summary,
                    vinNumber = rel.vehicle.vinNumber,
                    tankCapacityLitres = rel.vehicle.tankCapacityLitres,
                    serviceIntervalKm = rel.vehicle.serviceIntervalKm,
                    serviceIntervalDays = rel.vehicle.serviceIntervalDays,
                    lastServiceDateEpochDay = rel.vehicle.lastServiceDateEpochDay,
                    lastServiceMileageKm = rel.vehicle.lastServiceMileageKm,
                    notes = rel.vehicle.notes,
                    activeAssignment = assignmentItems.firstOrNull { it.assignmentStatus == AssignmentStatus.ACTIVE },
                    assignments = assignmentItems,
                    trips = tripItems,
                    maintenanceRecords = maintenanceItems,
                    serviceRecords = serviceItems,
                    fuelTransactions = fuelItems,
                    fuelConsumptionSummary = consumptionSummary,
                    documents = docItems,
                    statusHistory = historyItems,
                    totalMaintenanceAndServiceCostCents = totalMaintenanceAndServiceCost,
                    totalDowntimeDays = totalDowntime,
                    createdAtEpochMillis = rel.vehicle.createdAtEpochMillis
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeDrivers(): Flow<List<VehicleDriverItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllDrivers(),
                fleetDao.observeAllAssignments(),
                departmentDao.observeAllDepartments()
            ) { drivers, assignments, departments ->
                val today = LocalDate.now().toEpochDay()
                val deptMap = departments.associateBy { it.departmentId }
                val activeDriverIds = assignments
                    .filter { it.assignmentStatus == AssignmentStatus.ACTIVE.code }
                    .map { it.driverId }
                    .toSet()

                drivers.map { d ->
                    d.toDriverItem(
                        departmentName = d.departmentId?.let { deptMap[it]?.name },
                        hasActiveAssignment = d.driverId in activeDriverIds,
                        todayEpochDay = today
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeAssignments(): Flow<List<VehicleAssignmentItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllAssignments(),
                fleetDao.observeAllVehiclesWithDetails(),
                fleetDao.observeAllDrivers(),
                departmentDao.observeAllDepartments(),
                userDao.observeAllUsersWithRoles()
            ) { assignments, vehicles, drivers, departments, users ->
                val vehicleMap = vehicles.associateBy { it.vehicle.vehicleId }
                val driverMap = drivers.associateBy { it.driverId }
                val deptMap = departments.associateBy { it.departmentId }
                val userMap = users.associateBy { it.user.userId }

                assignments.mapNotNull { asg ->
                    val vRel = vehicleMap[asg.vehicleId] ?: return@mapNotNull null
                    val drv = driverMap[asg.driverId]
                    asg.toItem(
                        vehicle = vRel.vehicle,
                        driverName = drv?.fullName ?: "Driver #${asg.driverId}",
                        driverCode = drv?.driverCode ?: "-",
                        departmentName = deptMap[asg.departmentId]?.name ?: "Department",
                        assignedByName = asg.assignedByUserId?.let { userMap[it]?.user?.fullName } ?: "Fleet Desk",
                        returnedByName = asg.returnedByUserId?.let { userMap[it]?.user?.fullName }
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeTrips(): Flow<List<VehicleTripItem>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllTrips(),
                fleetDao.observeAllVehiclesWithDetails(),
                fleetDao.observeAllDrivers(),
                maintenanceRequestDao.observeAllRequestsOperational()
            ) { trips, vehicles, drivers, requests ->
                val vehicleMap = vehicles.associateBy { it.vehicle.vehicleId }
                val driverMap = drivers.associateBy { it.driverId }
                val requestMap = requests.associateBy { it.request.requestId }

                trips.mapNotNull { trp ->
                    val vRel = vehicleMap[trp.vehicleId] ?: return@mapNotNull null
                    val drv = driverMap[trp.driverId]
                    val req = trp.linkedMaintenanceRequestId?.let { requestMap[it] }
                    VehicleTripItem(
                        tripId = trp.tripId,
                        tripReference = trp.tripReference,
                        assignmentId = trp.assignmentId,
                        vehicleId = trp.vehicleId,
                        fleetNumber = vRel.vehicle.fleetNumber,
                        registrationNumber = vRel.vehicle.registrationNumber,
                        driverId = trp.driverId,
                        driverName = drv?.fullName ?: "Driver #${trp.driverId}",
                        linkedMaintenanceRequestId = trp.linkedMaintenanceRequestId,
                        linkedMaintenanceRequestRef = req?.request?.requestReference,
                        purpose = trp.purpose,
                        originLocation = trp.originLocation,
                        destinationLocation = trp.destinationLocation,
                        startedAtEpochMillis = trp.startedAtEpochMillis,
                        endedAtEpochMillis = trp.endedAtEpochMillis,
                        startMileageKm = trp.startMileageKm,
                        endMileageKm = trp.endMileageKm,
                        distanceKm = trp.distanceKm,
                        tripStatus = TripStatus.fromCode(trp.tripStatus),
                        notes = trp.notes
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeActiveDepartments(): Flow<List<FleetDepartmentOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            departmentDao.observeActiveDepartments().map { rows ->
                rows.map { d ->
                    FleetDepartmentOption(
                        departmentId = d.departmentId,
                        departmentCode = d.departmentCode,
                        name = d.name
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeEmployeeOptions(): Flow<List<FleetEmployeeOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                employeeProfileDao.observeAllEmployeeProfilesWithSkills(),
                departmentDao.observeAllDepartments()
            ) { employees, departments ->
                val deptMap = departments.associateBy { it.departmentId }
                employees.filter { it.profile.employmentStatus == "ACTIVE" }.map { emp ->
                    FleetEmployeeOption(
                        employeeProfileId = emp.profile.employeeProfileId,
                        employeeNumber = emp.profile.employeeNumber,
                        fullName = emp.profile.fullName,
                        phoneNumber = emp.profile.phoneNumber,
                        departmentId = emp.profile.departmentId,
                        departmentName = emp.profile.departmentId?.let { deptMap[it]?.name }
                    )
                }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeLinkableMaintenanceRequests(): Flow<List<FleetMaintenanceRequestOption>> = flow {
        seeder.seedFoundationIfNeeded()
        emitAll(
            maintenanceRequestDao.observeAllRequestsOperational().map { rows ->
                rows.filter { !MaintenanceRequestStatus.fromCode(it.request.currentStatus).isTerminal }
                    .map { rel ->
                        FleetMaintenanceRequestOption(
                            requestId = rel.request.requestId,
                            requestReference = rel.request.requestReference,
                            title = rel.request.title,
                            statusLabel = MaintenanceRequestStatus.fromCode(rel.request.currentStatus).citizenLabel
                        )
                    }
            }
        )
    }.flowOn(Dispatchers.IO)

    override fun observeFleetReports(actor: AuthenticatedUser?): Flow<FleetReportSummary?> = flow {
        if (!FleetPolicy.canViewFleetReports(actor)) {
            emit(null)
            return@flow
        }
        seeder.seedFoundationIfNeeded()
        emitAll(
            combine(
                fleetDao.observeAllVehiclesWithDetails(),
                fleetDao.observeAllDrivers(),
                fleetDao.observeAllAssignments(),
                fleetDao.observeAllTrips(),
                departmentDao.observeAllDepartments()
            ) { vehicles, drivers, assignments, trips, departments ->
                val today = LocalDate.now().toEpochDay()
                val deptMap = departments.associateBy { it.departmentId }
                val summaries = vehicles.map { rel ->
                    rel.toSummary(deptMap[rel.vehicle.departmentId]?.name, today)
                }
                val driverItems = drivers.map { d ->
                    d.toDriverItem(
                        departmentName = d.departmentId?.let { deptMap[it]?.name },
                        hasActiveAssignment = assignments.any {
                            it.driverId == d.driverId && it.assignmentStatus == AssignmentStatus.ACTIVE.code
                        },
                        todayEpochDay = today
                    )
                }

                val totalServiceCost = vehicles.sumOf { v -> v.serviceRecords.sumOf { it.costCents } }
                val totalRepairCost = vehicles.sumOf { v -> v.maintenanceRecords.sumOf { it.costCents } }
                val totalDowntime = vehicles.sumOf { v ->
                    v.serviceRecords.sumOf { it.downtimeDays } + v.maintenanceRecords.sumOf { it.downtimeDays }
                }

                val allFuelTransactions = vehicles.flatMap { it.fuelTransactions }
                val totalFuelLitres = allFuelTransactions.sumOf { it.quantityLitres }
                val totalFuelCost = allFuelTransactions.sumOf { it.costCents }

                val completedTrips = trips.filter { it.tripStatus == TripStatus.COMPLETED.code }
                val totalTripDistance = completedTrips.sumOf { it.distanceKm ?: 0L }

                val deptBreakdown = summaries.groupBy { it.departmentId }.map { (deptId, deptVehicles) ->
                    val vehicleIds = deptVehicles.map { it.vehicleId }.toSet()
                    val deptTrips = completedTrips.filter { it.vehicleId in vehicleIds }
                    FleetDepartmentUtilisationRow(
                        departmentName = deptMap[deptId]?.name ?: "Department #$deptId",
                        totalVehicles = deptVehicles.size,
                        availableVehicles = deptVehicles.count { it.operationalStatus == VehicleOperationalStatus.AVAILABLE },
                        assignedVehicles = deptVehicles.count { it.operationalStatus == VehicleOperationalStatus.ASSIGNED },
                        maintenanceVehicles = deptVehicles.count { it.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE },
                        totalTripsCount = deptTrips.size,
                        totalTripDistanceKm = deptTrips.sumOf { it.distanceKm ?: 0L }
                    )
                }.sortedByDescending { it.totalVehicles }

                val vehicleUtilRows = vehicles.map { rel ->
                    val summary = rel.toSummary(deptMap[rel.vehicle.departmentId]?.name, today)
                    val fuelItems = rel.fuelTransactions.map { f ->
                        FuelTransactionItem(
                            fuelTransactionId = f.fuelTransactionId,
                            vehicleId = f.vehicleId,
                            fleetNumber = rel.vehicle.fleetNumber,
                            driverId = f.driverId,
                            driverName = null,
                            receiptReference = f.receiptReference,
                            fuelType = FuelType.fromCode(f.fuelType),
                            quantityLitres = f.quantityLitres,
                            costCents = f.costCents,
                            odometerMileageKm = f.odometerMileageKm,
                            stationName = f.stationName,
                            transactionDateEpochDay = f.transactionDateEpochDay,
                            isFullTank = f.isFullTank,
                            notes = f.notes,
                            recordedByName = ""
                        )
                    }
                    val consumption = FleetPolicy.computeFuelConsumption(fuelItems)
                    val vehicleCompletedTrips = rel.trips.filter { it.tripStatus == TripStatus.COMPLETED.code }
                    val costCents = rel.maintenanceRecords.sumOf { it.costCents } +
                        rel.serviceRecords.sumOf { it.costCents }
                    val downtime = rel.maintenanceRecords.sumOf { it.downtimeDays } +
                        rel.serviceRecords.sumOf { it.downtimeDays }

                    VehicleUtilisationRow(
                        vehicleId = rel.vehicle.vehicleId,
                        fleetNumber = rel.vehicle.fleetNumber,
                        registrationNumber = rel.vehicle.registrationNumber,
                        vehicleDisplayName = "${rel.vehicle.make} ${rel.vehicle.model} (${rel.vehicle.modelYear})",
                        operationalStatus = summary.operationalStatus,
                        currentMileageKm = rel.vehicle.currentMileageKm,
                        assignmentCount = rel.assignments.size,
                        completedTripsCount = vehicleCompletedTrips.size,
                        totalTripDistanceKm = vehicleCompletedTrips.sumOf { it.distanceKm ?: 0L },
                        totalMaintenanceAndServiceCostCents = costCents,
                        totalDowntimeDays = downtime,
                        fuelConsumption = consumption
                    )
                }

                val alerts = buildExpiryAndServiceAlerts(
                    vehicles = summaries,
                    drivers = driverItems,
                    todayEpochDay = today
                )

                FleetReportSummary(
                    totalVehicles = summaries.size,
                    availableVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.AVAILABLE },
                    assignedVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.ASSIGNED },
                    inMaintenanceVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE },
                    outOfServiceVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.OUT_OF_SERVICE },
                    decommissionedVehicles = summaries.count { it.operationalStatus == VehicleOperationalStatus.DECOMMISSIONED },
                    overdueServiceCount = summaries.count { it.isServiceOverdue },
                    totalActiveAssignments = assignments.count { it.assignmentStatus == AssignmentStatus.ACTIVE.code },
                    totalReturnedAssignments = assignments.count { it.assignmentStatus == AssignmentStatus.RETURNED.code },
                    totalTripsCompleted = completedTrips.size,
                    totalRecordedTripDistanceKm = totalTripDistance,
                    totalServiceCostCents = totalServiceCost,
                    totalMaintenanceRepairCostCents = totalRepairCost,
                    totalWorkshopDowntimeDays = totalDowntime,
                    totalFuelTransactionsCount = allFuelTransactions.size,
                    totalFuelLitres = totalFuelLitres,
                    totalFuelCostCents = totalFuelCost,
                    vehiclesWithSufficientFuelData = vehicleUtilRows.count { it.fuelConsumption.hasSufficientData },
                    departmentBreakdown = deptBreakdown,
                    vehicleUtilisation = vehicleUtilRows,
                    expiryAlerts = alerts
                )
            }
        )
    }.flowOn(Dispatchers.IO)

    override suspend fun registerVehicle(
        actor: AuthenticatedUser?,
        input: RegisterVehicleInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageVehicleRegister(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Managers, or Administrators can register fleet vehicles.")
        }
        seeder.seedFoundationIfNeeded()

        val fleetNo = input.fleetNumber.trim().uppercase(Locale.US)
        val regNo = input.registrationNumber.trim().uppercase(Locale.US)
        val make = input.make.trim()
        val model = input.model.trim()
        val depot = input.homeDepot.trim()

        if (fleetNo.length < 3) return@withContext FleetActionResult.Failure("Fleet number must be at least 3 characters.")
        if (regNo.length < 3) return@withContext FleetActionResult.Failure("Registration number must be at least 3 characters.")
        if (make.length < 2 || model.length < 2) return@withContext FleetActionResult.Failure("Vehicle make and model are required.")
        if (input.modelYear !in 1970..2100) return@withContext FleetActionResult.Failure("Enter a valid vehicle model year (1970–2100).")
        if (input.currentMileageKm < 0L) return@withContext FleetActionResult.Failure("Current odometer mileage cannot be negative.")
        if (input.serviceIntervalKm <= 0L || input.serviceIntervalDays <= 0) return@withContext FleetActionResult.Failure("Service intervals (km and days) must be positive.")
        if (input.tankCapacityLitres != null && input.tankCapacityLitres <= 0.0) return@withContext FleetActionResult.Failure("Tank capacity must be greater than zero.")
        if (depot.length < 2) return@withContext FleetActionResult.Failure("Home depot / station name is required.")
        if (input.operationalStatus == VehicleOperationalStatus.ASSIGNED) {
            return@withContext FleetActionResult.Failure("Register vehicles as Available, In Maintenance, or Out of Service, then use the assignment workflow to dispatch to a driver.")
        }

        val dept = departmentDao.getDepartmentById(input.departmentId)
            ?: return@withContext FleetActionResult.Failure("Selected department does not exist.")
        if (!dept.isActive) {
            return@withContext FleetActionResult.Failure("Selected department is inactive.")
        }

        if (fleetDao.getVehicleByFleetNumber(fleetNo) != null) {
            return@withContext FleetActionResult.Failure("Fleet number $fleetNo is already registered.")
        }
        if (fleetDao.getVehicleByRegistrationNumber(regNo) != null) {
            return@withContext FleetActionResult.Failure("Registration number $regNo is already registered.")
        }

        val now = System.currentTimeMillis()
        val computedNextServiceDate = input.nextServiceDueDateEpochDay
            ?: input.lastServiceDateEpochDay?.plus(input.serviceIntervalDays.toLong())
        val computedNextServiceMileage = input.nextServiceDueMileageKm
            ?: input.lastServiceMileageKm?.plus(input.serviceIntervalKm)
            ?: (input.currentMileageKm + input.serviceIntervalKm)

        val vehicleId = database.withTransaction {
            val insertedId = fleetDao.insertVehicleStrict(
                VehicleEntity(
                    fleetNumber = fleetNo,
                    registrationNumber = regNo,
                    vehicleType = input.vehicleType.code,
                    make = make,
                    model = model,
                    modelYear = input.modelYear,
                    vinNumber = input.vinNumber?.trim()?.takeIf { it.isNotEmpty() },
                    departmentId = dept.departmentId,
                    assignedDriverId = null,
                    currentMileageKm = input.currentMileageKm,
                    fuelType = input.fuelType.code,
                    tankCapacityLitres = input.tankCapacityLitres,
                    licenceExpiryEpochDay = input.licenceExpiryEpochDay,
                    insuranceExpiryEpochDay = input.insuranceExpiryEpochDay,
                    roadworthyExpiryEpochDay = input.roadworthyExpiryEpochDay,
                    serviceIntervalKm = input.serviceIntervalKm,
                    serviceIntervalDays = input.serviceIntervalDays,
                    lastServiceDateEpochDay = input.lastServiceDateEpochDay,
                    lastServiceMileageKm = input.lastServiceMileageKm,
                    nextServiceDueDateEpochDay = computedNextServiceDate,
                    nextServiceDueMileageKm = computedNextServiceMileage,
                    conditionRating = input.conditionRating.code,
                    operationalStatus = input.operationalStatus.code,
                    homeDepot = depot,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    isDemonstrationData = false,
                    createdByUserId = actor?.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.insertStatusHistoryStrict(
                VehicleStatusHistoryEntity(
                    vehicleId = insertedId,
                    previousStatus = null,
                    newStatus = input.operationalStatus.code,
                    previousCondition = null,
                    newCondition = input.conditionRating.code,
                    mileageAtChangeKm = input.currentMileageKm,
                    changedByUserId = actor?.userId,
                    changeSource = "REGISTRATION",
                    reason = "Vehicle registered in municipal fleet register.",
                    changedAtEpochMillis = now
                )
            )
            insertedId
        }

        FleetActionResult.Success(
            message = "Vehicle $fleetNo ($regNo) registered.",
            recordId = vehicleId,
            referenceCode = fleetNo
        )
    }

    override suspend fun updateVehicle(
        actor: AuthenticatedUser?,
        input: UpdateVehicleInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageVehicleRegister(actor)) {
            return@withContext FleetActionResult.Failure("You do not have permission to edit fleet vehicles.")
        }
        seeder.seedFoundationIfNeeded()

        val existing = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val fleetNo = input.fleetNumber.trim().uppercase(Locale.US)
        val regNo = input.registrationNumber.trim().uppercase(Locale.US)
        val make = input.make.trim()
        val model = input.model.trim()
        val depot = input.homeDepot.trim()
        val reason = input.updateReason.trim()

        if (fleetNo.length < 3 || regNo.length < 3 || make.length < 2 || model.length < 2 || depot.length < 2) {
            return@withContext FleetActionResult.Failure("Complete all required vehicle identification, make/model, and depot fields.")
        }
        if (input.modelYear !in 1970..2100) {
            return@withContext FleetActionResult.Failure("Enter a valid vehicle model year (1970–2100).")
        }
        if (input.currentMileageKm < 0L || input.currentMileageKm < existing.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Odometer mileage (${input.currentMileageKm} km) cannot be negative or less than recorded mileage (${existing.currentMileageKm} km)."
            )
        }
        if (input.serviceIntervalKm <= 0L || input.serviceIntervalDays <= 0) {
            return@withContext FleetActionResult.Failure("Service intervals must be positive.")
        }
        if (input.tankCapacityLitres != null && input.tankCapacityLitres <= 0.0) {
            return@withContext FleetActionResult.Failure("Tank capacity must be greater than zero.")
        }
        if (reason.length < 3) {
            return@withContext FleetActionResult.Failure("Provide a brief reason for updating the vehicle record.")
        }

        val dupFleet = fleetDao.getVehicleByFleetNumber(fleetNo)
        if (dupFleet != null && dupFleet.vehicleId != existing.vehicleId) {
            return@withContext FleetActionResult.Failure("Fleet number $fleetNo is already assigned to another vehicle.")
        }
        val dupReg = fleetDao.getVehicleByRegistrationNumber(regNo)
        if (dupReg != null && dupReg.vehicleId != existing.vehicleId) {
            return@withContext FleetActionResult.Failure("Registration number $regNo is already assigned to another vehicle.")
        }

        val activeAssignment = fleetDao.getActiveAssignmentForVehicle(existing.vehicleId)
        if (activeAssignment != null && input.operationalStatus != VehicleOperationalStatus.ASSIGNED) {
            return@withContext FleetActionResult.Failure(
                "Vehicle currently has active assignment ${activeAssignment.assignmentReference}. Return the vehicle before changing operational status."
            )
        }
        if (activeAssignment == null && input.operationalStatus == VehicleOperationalStatus.ASSIGNED) {
            return@withContext FleetActionResult.Failure(
                "Use the Assign Vehicle workflow to place a vehicle into ASSIGNED status."
            )
        }

        val dept = departmentDao.getDepartmentById(input.departmentId)
            ?: return@withContext FleetActionResult.Failure("Selected department does not exist.")
        val now = System.currentTimeMillis()

        database.withTransaction {
            fleetDao.updateVehicle(
                existing.copy(
                    fleetNumber = fleetNo,
                    registrationNumber = regNo,
                    vehicleType = input.vehicleType.code,
                    make = make,
                    model = model,
                    modelYear = input.modelYear,
                    vinNumber = input.vinNumber?.trim()?.takeIf { it.isNotEmpty() },
                    departmentId = dept.departmentId,
                    currentMileageKm = input.currentMileageKm,
                    fuelType = input.fuelType.code,
                    tankCapacityLitres = input.tankCapacityLitres,
                    licenceExpiryEpochDay = input.licenceExpiryEpochDay,
                    insuranceExpiryEpochDay = input.insuranceExpiryEpochDay,
                    roadworthyExpiryEpochDay = input.roadworthyExpiryEpochDay,
                    serviceIntervalKm = input.serviceIntervalKm,
                    serviceIntervalDays = input.serviceIntervalDays,
                    nextServiceDueDateEpochDay = input.nextServiceDueDateEpochDay,
                    nextServiceDueMileageKm = input.nextServiceDueMileageKm,
                    conditionRating = input.conditionRating.code,
                    operationalStatus = input.operationalStatus.code,
                    homeDepot = depot,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    updatedAtEpochMillis = now
                )
            )
            if (existing.operationalStatus != input.operationalStatus.code ||
                existing.conditionRating != input.conditionRating.code
            ) {
                fleetDao.insertStatusHistoryStrict(
                    VehicleStatusHistoryEntity(
                        vehicleId = existing.vehicleId,
                        previousStatus = existing.operationalStatus,
                        newStatus = input.operationalStatus.code,
                        previousCondition = existing.conditionRating,
                        newCondition = input.conditionRating.code,
                        mileageAtChangeKm = input.currentMileageKm,
                        changedByUserId = actor?.userId,
                        changeSource = "EDIT",
                        reason = reason,
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        FleetActionResult.Success(
            message = "Updated vehicle $fleetNo ($regNo).",
            recordId = existing.vehicleId,
            referenceCode = fleetNo
        )
    }

    override suspend fun registerDriver(
        actor: AuthenticatedUser?,
        input: RegisterDriverInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageAssignments(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Managers, or Administrators can register municipal drivers.")
        }
        seeder.seedFoundationIfNeeded()

        val fullName = input.fullName.trim()
        val phone = input.phoneNumber.trim()
        val licenceNumber = input.licenceNumber.trim().uppercase(Locale.US)
        val licenceCode = input.licenceCode.trim().uppercase(Locale.US)
        if (fullName.length < 3) return@withContext FleetActionResult.Failure("Driver full name is required.")
        if (phone.length < 7) return@withContext FleetActionResult.Failure("Driver contact phone number is required.")
        if (licenceNumber.length < 4) return@withContext FleetActionResult.Failure("Valid driving licence number is required.")
        if (licenceCode.isEmpty()) return@withContext FleetActionResult.Failure("Licence code (e.g., B, C1, EC) is required.")

        if (fleetDao.getDriverByLicenceNumber(licenceNumber) != null) {
            return@withContext FleetActionResult.Failure("Licence number $licenceNumber is already registered to another driver.")
        }

        val cleanCode = input.driverCode?.trim()?.uppercase(Locale.US)?.takeIf { it.isNotEmpty() }
            ?: generateUniqueDriverCode((fleetDao.getMaxDriverId() ?: 0L) + 1L)
        if (fleetDao.getDriverByCode(cleanCode) != null) {
            return@withContext FleetActionResult.Failure("Driver code $cleanCode already exists.")
        }

        val now = System.currentTimeMillis()
        val driverId = fleetDao.insertDriverStrict(
            VehicleDriverEntity(
                employeeProfileId = input.employeeProfileId,
                departmentId = input.departmentId,
                driverCode = cleanCode,
                fullName = fullName,
                phoneNumber = phone,
                licenceNumber = licenceNumber,
                licenceCode = licenceCode,
                licenceExpiryEpochDay = input.licenceExpiryEpochDay,
                prdpExpiryEpochDay = input.prdpExpiryEpochDay,
                driverStatus = input.driverStatus.code,
                isDemonstrationData = false,
                createdAtEpochMillis = now,
                updatedAtEpochMillis = now
            )
        )

        FleetActionResult.Success(
            message = "Driver $fullName ($cleanCode) registered.",
            recordId = driverId,
            referenceCode = cleanCode
        )
    }

    override suspend fun assignVehicle(
        actor: AuthenticatedUser?,
        input: AssignVehicleInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageAssignments(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Managers, or Administrators can assign municipal vehicles.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val driver = fleetDao.getDriverById(input.driverId)
            ?: return@withContext FleetActionResult.Failure("Selected driver not found.")

        val purpose = input.purpose.trim()
        if (purpose.length < 3) {
            return@withContext FleetActionResult.Failure("Specify the operational trip or assignment purpose.")
        }
        if (input.startMileageKm < 0L) {
            return@withContext FleetActionResult.Failure("Starting mileage cannot be negative.")
        }
        if (input.startMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Starting mileage (${input.startMileageKm} km) cannot be lower than the vehicle's current odometer (${vehicle.currentMileageKm} km)."
            )
        }

        val currentStatus = VehicleOperationalStatus.fromCode(vehicle.operationalStatus)
        if (currentStatus != VehicleOperationalStatus.AVAILABLE) {
            return@withContext FleetActionResult.Failure(
                "Vehicle ${vehicle.fleetNumber} is ${currentStatus.displayName} and cannot be assigned."
            )
        }

        val existingVehicleAssignment = fleetDao.getActiveAssignmentForVehicle(vehicle.vehicleId)
        if (existingVehicleAssignment != null) {
            return@withContext FleetActionResult.Failure(
                "Vehicle ${vehicle.fleetNumber} already has active assignment ${existingVehicleAssignment.assignmentReference}."
            )
        }

        val driverStatus = DriverStatus.fromCode(driver.driverStatus)
        if (driverStatus != DriverStatus.ACTIVE) {
            return@withContext FleetActionResult.Failure(
                "Driver ${driver.fullName} is ${driverStatus.displayName} and cannot be assigned a vehicle."
            )
        }

        val today = LocalDate.now().toEpochDay()
        if (driver.licenceExpiryEpochDay <= today) {
            return@withContext FleetActionResult.Failure(
                "Driver ${driver.fullName}'s driving licence expired on ${formatEpochDay(driver.licenceExpiryEpochDay)}."
            )
        }

        val existingDriverAssignment = fleetDao.getActiveAssignmentForDriver(driver.driverId)
        if (existingDriverAssignment != null) {
            return@withContext FleetActionResult.Failure(
                "Driver ${driver.fullName} already holds active assignment ${existingDriverAssignment.assignmentReference}. Return the current vehicle first."
            )
        }

        val departmentId = input.departmentId ?: driver.departmentId ?: vehicle.departmentId
        val now = System.currentTimeMillis()
        val ref = generateUniqueAssignmentReference((fleetDao.getMaxAssignmentId() ?: 0L) + 1L)

        val assignmentId = database.withTransaction {
            val insertedId = fleetDao.insertAssignmentStrict(
                VehicleAssignmentEntity(
                    assignmentReference = ref,
                    vehicleId = vehicle.vehicleId,
                    driverId = driver.driverId,
                    departmentId = departmentId,
                    assignedByUserId = actor?.userId,
                    purpose = purpose,
                    assignedAtEpochMillis = now,
                    expectedReturnEpochDay = input.expectedReturnEpochDay,
                    startMileageKm = input.startMileageKm,
                    assignmentStatus = AssignmentStatus.ACTIVE.code,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    assignedDriverId = driver.driverId,
                    currentMileageKm = input.startMileageKm,
                    operationalStatus = VehicleOperationalStatus.ASSIGNED.code,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.insertStatusHistoryStrict(
                VehicleStatusHistoryEntity(
                    vehicleId = vehicle.vehicleId,
                    previousStatus = vehicle.operationalStatus,
                    newStatus = VehicleOperationalStatus.ASSIGNED.code,
                    previousCondition = vehicle.conditionRating,
                    newCondition = vehicle.conditionRating,
                    mileageAtChangeKm = input.startMileageKm,
                    changedByUserId = actor?.userId,
                    changeSource = "ASSIGNMENT",
                    reason = "Assigned ($ref) to ${driver.fullName}: $purpose",
                    changedAtEpochMillis = now
                )
            )
            notifyDriverAndFleetOfficers(
                driver = driver,
                title = "Vehicle Assigned: ${vehicle.fleetNumber}",
                message = "${vehicle.fleetNumber} (${vehicle.registrationNumber}) assigned to ${driver.fullName} ($ref) for: $purpose",
                vehicleId = vehicle.vehicleId,
                now = now
            )
            insertedId
        }

        FleetActionResult.Success(
            message = "Assigned ${vehicle.fleetNumber} to ${driver.fullName} ($ref).",
            recordId = assignmentId,
            referenceCode = ref
        )
    }

    override suspend fun returnVehicle(
        actor: AuthenticatedUser?,
        input: ReturnVehicleInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageAssignments(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Managers, or Administrators can record vehicle returns.")
        }
        seeder.seedFoundationIfNeeded()

        val assignment = fleetDao.getAssignmentById(input.assignmentId)
            ?: return@withContext FleetActionResult.Failure("Assignment record not found.")
        if (assignment.assignmentStatus != AssignmentStatus.ACTIVE.code) {
            return@withContext FleetActionResult.Failure("Assignment ${assignment.assignmentReference} is not active.")
        }

        val vehicle = fleetDao.getVehicleById(assignment.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Linked vehicle not found.")

        if (input.endMileageKm < 0L) {
            return@withContext FleetActionResult.Failure("Ending mileage cannot be negative.")
        }
        if (input.endMileageKm < assignment.startMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Ending mileage (${input.endMileageKm} km) cannot be less than starting mileage (${assignment.startMileageKm} km)."
            )
        }
        if (input.endMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Ending mileage (${input.endMileageKm} km) cannot be less than recorded odometer (${vehicle.currentMileageKm} km)."
            )
        }

        val nextStatus = if (input.sendToMaintenance) {
            VehicleOperationalStatus.IN_MAINTENANCE
        } else {
            VehicleOperationalStatus.AVAILABLE
        }
        val now = System.currentTimeMillis()
        val notes = input.returnConditionNotes?.trim()?.takeIf { it.isNotEmpty() }

        database.withTransaction {
            fleetDao.updateAssignment(
                assignment.copy(
                    returnedByUserId = actor?.userId,
                    returnedAtEpochMillis = now,
                    endMileageKm = input.endMileageKm,
                    assignmentStatus = AssignmentStatus.RETURNED.code,
                    returnConditionNotes = notes,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    assignedDriverId = null,
                    currentMileageKm = input.endMileageKm,
                    conditionRating = input.conditionRating.code,
                    operationalStatus = nextStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.insertStatusHistoryStrict(
                VehicleStatusHistoryEntity(
                    vehicleId = vehicle.vehicleId,
                    previousStatus = vehicle.operationalStatus,
                    newStatus = nextStatus.code,
                    previousCondition = vehicle.conditionRating,
                    newCondition = input.conditionRating.code,
                    mileageAtChangeKm = input.endMileageKm,
                    changedByUserId = actor?.userId,
                    changeSource = "RETURN",
                    reason = buildString {
                        append("Returned from ${assignment.assignmentReference}")
                        if (notes != null) append(": $notes")
                    },
                    changedAtEpochMillis = now
                )
            )
        }

        FleetActionResult.Success(
            message = "Returned ${vehicle.fleetNumber} at ${input.endMileageKm} km (${nextStatus.displayName}).",
            recordId = assignment.assignmentId,
            referenceCode = assignment.assignmentReference
        )
    }

    override suspend fun recordTrip(
        actor: AuthenticatedUser?,
        input: RecordTripInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canLogTripsAndFuel(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised municipal operational staff can log fleet trips.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val status = VehicleOperationalStatus.fromCode(vehicle.operationalStatus)
        if (status == VehicleOperationalStatus.DECOMMISSIONED || status == VehicleOperationalStatus.OUT_OF_SERVICE) {
            return@withContext FleetActionResult.Failure("Cannot log trips on a vehicle marked ${status.displayName}.")
        }

        val purpose = input.purpose.trim()
        val origin = input.originLocation.trim()
        val destination = input.destinationLocation.trim()
        if (purpose.length < 3 || origin.length < 2 || destination.length < 2) {
            return@withContext FleetActionResult.Failure("Purpose, origin, and destination are required for trip logging.")
        }
        if (input.startMileageKm < 0L || input.endMileageKm < 0L) {
            return@withContext FleetActionResult.Failure("Trip odometer readings cannot be negative.")
        }
        if (input.startMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Trip start mileage (${input.startMileageKm} km) cannot be below vehicle odometer (${vehicle.currentMileageKm} km)."
            )
        }
        if (input.endMileageKm <= input.startMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Trip end mileage (${input.endMileageKm} km) must exceed start mileage (${input.startMileageKm} km)."
            )
        }

        val activeAssignment = fleetDao.getActiveAssignmentForVehicle(vehicle.vehicleId)
        val assignmentId = input.assignmentId ?: activeAssignment?.assignmentId
        val driverId = input.driverId
            ?: activeAssignment?.driverId
            ?: vehicle.assignedDriverId
            ?: return@withContext FleetActionResult.Failure("Select a registered driver for this trip.")

        val driver = fleetDao.getDriverById(driverId)
            ?: return@withContext FleetActionResult.Failure("Selected driver does not exist.")
        if (DriverStatus.fromCode(driver.driverStatus) != DriverStatus.ACTIVE) {
            return@withContext FleetActionResult.Failure("Driver ${driver.fullName} is not active.")
        }

        val now = System.currentTimeMillis()
        val tripRef = generateUniqueTripReference((fleetDao.getMaxTripId() ?: 0L) + 1L)
        val distance = input.endMileageKm - input.startMileageKm

        val tripId = database.withTransaction {
            val insertedId = fleetDao.insertTripStrict(
                VehicleTripEntity(
                    tripReference = tripRef,
                    assignmentId = assignmentId,
                    vehicleId = vehicle.vehicleId,
                    driverId = driver.driverId,
                    linkedMaintenanceRequestId = input.linkedMaintenanceRequestId,
                    purpose = purpose,
                    originLocation = origin,
                    destinationLocation = destination,
                    startedAtEpochMillis = now - 3_600_000L,
                    endedAtEpochMillis = now,
                    startMileageKm = input.startMileageKm,
                    endMileageKm = input.endMileageKm,
                    distanceKm = distance,
                    tripStatus = TripStatus.COMPLETED.code,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    recordedByUserId = actor?.userId,
                    createdAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    currentMileageKm = input.endMileageKm,
                    updatedAtEpochMillis = now
                )
            )
            insertedId
        }

        FleetActionResult.Success(
            message = "Trip $tripRef logged ($distance km).",
            recordId = tripId,
            referenceCode = tripRef
        )
    }

    override suspend fun recordService(
        actor: AuthenticatedUser?,
        input: RecordVehicleServiceInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageMaintenanceAndService(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Technicians, or Administrators can record vehicle servicing.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val provider = input.providerName.trim()
        if (provider.length < 2) {
            return@withContext FleetActionResult.Failure("Service workshop or provider name is required.")
        }
        if (input.costCents < 0L) {
            return@withContext FleetActionResult.Failure("Service cost cannot be negative.")
        }
        if (input.downtimeDays < 0) {
            return@withContext FleetActionResult.Failure("Downtime days cannot be negative.")
        }
        if (input.serviceMileageKm < 0L || input.serviceMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Service mileage (${input.serviceMileageKm} km) cannot be negative or less than vehicle odometer (${vehicle.currentMileageKm} km)."
            )
        }
        if (input.nextServiceMileageKm <= input.serviceMileageKm) {
            return@withContext FleetActionResult.Failure("Next service mileage must be greater than the service mileage.")
        }
        if (input.nextServiceDateEpochDay <= input.serviceDateEpochDay) {
            return@withContext FleetActionResult.Failure("Next service due date must be after the service date.")
        }

        val now = System.currentTimeMillis()
        val serviceId = database.withTransaction {
            val insertedId = fleetDao.insertServiceStrict(
                VehicleServiceEntity(
                    vehicleId = vehicle.vehicleId,
                    serviceType = input.serviceType.code,
                    serviceDateEpochDay = input.serviceDateEpochDay,
                    serviceMileageKm = input.serviceMileageKm,
                    providerName = provider,
                    costCents = input.costCents,
                    downtimeDays = input.downtimeDays,
                    nextServiceDateEpochDay = input.nextServiceDateEpochDay,
                    nextServiceMileageKm = input.nextServiceMileageKm,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    recordedByUserId = actor?.userId,
                    createdAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    currentMileageKm = maxOf(vehicle.currentMileageKm, input.serviceMileageKm),
                    lastServiceDateEpochDay = input.serviceDateEpochDay,
                    lastServiceMileageKm = input.serviceMileageKm,
                    nextServiceDueDateEpochDay = input.nextServiceDateEpochDay,
                    nextServiceDueMileageKm = input.nextServiceMileageKm,
                    updatedAtEpochMillis = now
                )
            )
            insertedId
        }

        FleetActionResult.Success(
            message = "Service logged for ${vehicle.fleetNumber}; next due ${formatEpochDay(input.nextServiceDateEpochDay)} or ${input.nextServiceMileageKm} km.",
            recordId = serviceId,
            referenceCode = vehicle.fleetNumber
        )
    }

    override suspend fun recordMaintenance(
        actor: AuthenticatedUser?,
        input: RecordVehicleMaintenanceInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageMaintenanceAndService(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Technicians, or Administrators can record vehicle repairs.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val issue = input.issueSummary.trim()
        val work = input.workPerformed.trim()
        val provider = input.providerName.trim()

        if (issue.length < 3 || work.length < 3 || provider.length < 2) {
            return@withContext FleetActionResult.Failure("Issue summary, work performed, and workshop provider are required.")
        }
        if (input.costCents < 0L || input.downtimeDays < 0) {
            return@withContext FleetActionResult.Failure("Repair cost and downtime days cannot be negative.")
        }
        if (input.odometerMileageKm < 0L || input.odometerMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Repair odometer (${input.odometerMileageKm} km) cannot be below current odometer (${vehicle.currentMileageKm} km)."
            )
        }
        if (input.completedDateEpochDay != null && input.completedDateEpochDay < input.startedDateEpochDay) {
            return@withContext FleetActionResult.Failure("Completion date cannot precede start date.")
        }

        if (input.markVehicleInMaintenance) {
            val activeAssignment = fleetDao.getActiveAssignmentForVehicle(vehicle.vehicleId)
            if (activeAssignment != null) {
                return@withContext FleetActionResult.Failure(
                    "Vehicle ${vehicle.fleetNumber} has active assignment ${activeAssignment.assignmentReference}. Return the vehicle before moving it into workshop maintenance."
                )
            }
        }

        val now = System.currentTimeMillis()
        val statusCode = if (input.completedDateEpochDay != null) {
            VehicleMaintenanceStatus.COMPLETED.code
        } else {
            VehicleMaintenanceStatus.IN_PROGRESS.code
        }
        val nextVehicleStatus = if (input.markVehicleInMaintenance && input.completedDateEpochDay == null) {
            VehicleOperationalStatus.IN_MAINTENANCE
        } else {
            VehicleOperationalStatus.fromCode(vehicle.operationalStatus)
        }

        val maintId = database.withTransaction {
            val insertedId = fleetDao.insertMaintenanceStrict(
                VehicleMaintenanceEntity(
                    vehicleId = vehicle.vehicleId,
                    maintenanceType = input.maintenanceType.code,
                    issueSummary = issue,
                    workPerformed = work,
                    providerName = provider,
                    costCents = input.costCents,
                    odometerMileageKm = input.odometerMileageKm,
                    startedDateEpochDay = input.startedDateEpochDay,
                    completedDateEpochDay = input.completedDateEpochDay,
                    downtimeDays = input.downtimeDays,
                    maintenanceStatus = statusCode,
                    recordedByUserId = actor?.userId,
                    createdAtEpochMillis = now,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    currentMileageKm = maxOf(vehicle.currentMileageKm, input.odometerMileageKm),
                    operationalStatus = nextVehicleStatus.code,
                    updatedAtEpochMillis = now
                )
            )
            if (nextVehicleStatus.code != vehicle.operationalStatus) {
                fleetDao.insertStatusHistoryStrict(
                    VehicleStatusHistoryEntity(
                        vehicleId = vehicle.vehicleId,
                        previousStatus = vehicle.operationalStatus,
                        newStatus = nextVehicleStatus.code,
                        previousCondition = vehicle.conditionRating,
                        newCondition = vehicle.conditionRating,
                        mileageAtChangeKm = input.odometerMileageKm,
                        changedByUserId = actor?.userId,
                        changeSource = "MAINTENANCE",
                        reason = "Workshop repair opened: $issue",
                        changedAtEpochMillis = now
                    )
                )
            }
            insertedId
        }

        FleetActionResult.Success(
            message = "Maintenance record saved for ${vehicle.fleetNumber}.",
            recordId = maintId,
            referenceCode = vehicle.fleetNumber
        )
    }

    override suspend fun completeMaintenance(
        actor: AuthenticatedUser?,
        input: CompleteVehicleMaintenanceInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageMaintenanceAndService(actor)) {
            return@withContext FleetActionResult.Failure("You do not have permission to complete fleet maintenance jobs.")
        }
        seeder.seedFoundationIfNeeded()

        val maint = fleetDao.getMaintenanceById(input.maintenanceId)
            ?: return@withContext FleetActionResult.Failure("Maintenance record not found.")
        if (maint.maintenanceStatus == VehicleMaintenanceStatus.COMPLETED.code) {
            return@withContext FleetActionResult.Failure("Maintenance record is already completed.")
        }
        val vehicle = fleetDao.getVehicleById(maint.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Linked vehicle not found.")

        val work = input.workPerformed.trim()
        if (work.length < 3) {
            return@withContext FleetActionResult.Failure("Describe the completed workshop work.")
        }
        if (input.finalCostCents < 0L || input.downtimeDays < 0) {
            return@withContext FleetActionResult.Failure("Final repair cost and downtime days cannot be negative.")
        }
        if (input.completedDateEpochDay < maint.startedDateEpochDay) {
            return@withContext FleetActionResult.Failure("Completion date cannot be earlier than repair start date.")
        }

        val now = System.currentTimeMillis()
        val updatedVehicleStatus = if (vehicle.operationalStatus == VehicleOperationalStatus.IN_MAINTENANCE.code) {
            VehicleOperationalStatus.AVAILABLE
        } else {
            VehicleOperationalStatus.fromCode(vehicle.operationalStatus)
        }

        database.withTransaction {
            fleetDao.updateMaintenance(
                maint.copy(
                    workPerformed = work,
                    costCents = input.finalCostCents,
                    completedDateEpochDay = input.completedDateEpochDay,
                    downtimeDays = input.downtimeDays,
                    maintenanceStatus = VehicleMaintenanceStatus.COMPLETED.code,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    operationalStatus = updatedVehicleStatus.code,
                    conditionRating = input.updatedCondition.code,
                    updatedAtEpochMillis = now
                )
            )
            if (vehicle.operationalStatus != updatedVehicleStatus.code ||
                vehicle.conditionRating != input.updatedCondition.code
            ) {
                fleetDao.insertStatusHistoryStrict(
                    VehicleStatusHistoryEntity(
                        vehicleId = vehicle.vehicleId,
                        previousStatus = vehicle.operationalStatus,
                        newStatus = updatedVehicleStatus.code,
                        previousCondition = vehicle.conditionRating,
                        newCondition = input.updatedCondition.code,
                        mileageAtChangeKm = vehicle.currentMileageKm,
                        changedByUserId = actor?.userId,
                        changeSource = "MAINTENANCE_COMPLETION",
                        reason = "Workshop repair completed: ${maint.issueSummary}",
                        changedAtEpochMillis = now
                    )
                )
            }
        }

        FleetActionResult.Success(
            message = "Completed repair for ${vehicle.fleetNumber}; vehicle is now ${updatedVehicleStatus.displayName}.",
            recordId = maint.maintenanceId,
            referenceCode = vehicle.fleetNumber
        )
    }

    override suspend fun recordFuelTransaction(
        actor: AuthenticatedUser?,
        input: RecordFuelTransactionInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canLogTripsAndFuel(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised municipal operational staff can record fuel transactions.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val receipt = input.receiptReference.trim()
        val station = input.stationName.trim()

        if (receipt.length < 2 || station.length < 2) {
            return@withContext FleetActionResult.Failure("Fuel receipt reference and station/depot name are required.")
        }
        if (!input.quantityLitres.isFinite() || input.quantityLitres <= 0.0) {
            return@withContext FleetActionResult.Failure("Fuel quantity must be greater than 0 litres.")
        }
        if (vehicle.tankCapacityLitres != null && input.quantityLitres > vehicle.tankCapacityLitres * 1.15) {
            return@withContext FleetActionResult.Failure(
                "Fuel quantity (${input.quantityLitres} L) exceeds vehicle tank capacity (${vehicle.tankCapacityLitres} L)."
            )
        }
        if (input.costCents < 0L) {
            return@withContext FleetActionResult.Failure("Fuel cost cannot be negative.")
        }
        if (input.odometerMileageKm < 0L || input.odometerMileageKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Fuel odometer (${input.odometerMileageKm} km) cannot be negative or less than vehicle's recorded mileage (${vehicle.currentMileageKm} km)."
            )
        }

        val priorLogs = fleetDao.getFuelTransactionsForVehicleAsc(vehicle.vehicleId)
        val latestPrior = priorLogs.lastOrNull()
        if (latestPrior != null &&
            input.transactionDateEpochDay >= latestPrior.transactionDateEpochDay &&
            input.odometerMileageKm < latestPrior.odometerMileageKm
        ) {
            return@withContext FleetActionResult.Failure(
                "Odometer reading (${input.odometerMileageKm} km) cannot be lower than the previous fuel entry (${latestPrior.odometerMileageKm} km)."
            )
        }

        val now = System.currentTimeMillis()
        val fuelId = database.withTransaction {
            val insertedId = fleetDao.insertFuelTransactionStrict(
                FuelTransactionEntity(
                    vehicleId = vehicle.vehicleId,
                    driverId = input.driverId ?: vehicle.assignedDriverId,
                    receiptReference = receipt,
                    fuelType = input.fuelType.code,
                    quantityLitres = input.quantityLitres,
                    costCents = input.costCents,
                    odometerMileageKm = input.odometerMileageKm,
                    stationName = station,
                    transactionDateEpochDay = input.transactionDateEpochDay,
                    isFullTank = input.isFullTank,
                    notes = input.notes?.trim()?.takeIf { it.isNotEmpty() },
                    recordedByUserId = actor?.userId,
                    createdAtEpochMillis = now
                )
            )
            fleetDao.updateVehicle(
                vehicle.copy(
                    currentMileageKm = maxOf(vehicle.currentMileageKm, input.odometerMileageKm),
                    updatedAtEpochMillis = now
                )
            )
            insertedId
        }

        FleetActionResult.Success(
            message = "Fuel entry ($receipt) recorded for ${vehicle.fleetNumber}.",
            recordId = fuelId,
            referenceCode = receipt
        )
    }

    override suspend fun attachVehicleDocument(
        actor: AuthenticatedUser?,
        input: AttachVehicleDocumentInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageVehicleRegister(actor) && !FleetPolicy.canManageMaintenanceAndService(actor)) {
            return@withContext FleetActionResult.Failure("You do not have permission to attach vehicle documents.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val title = input.title.trim()
        if (title.length < 2) {
            return@withContext FleetActionResult.Failure("Document title must be at least 2 characters.")
        }
        if (!AttachmentStorageManager.isValidFleetDocumentMetadata(input.mimeType, input.fileSizeBytes)) {
            return@withContext FleetActionResult.Failure("Document exceeds size limits or uses an unsupported file format.")
        }
        if (attachmentStorageManager.resolveManagedFile(input.relativeStoragePath) == null) {
            return@withContext FleetActionResult.Failure("Managed document file path is invalid.")
        }

        val now = System.currentTimeMillis()
        val docId = fleetDao.insertVehicleDocumentStrict(
            VehicleDocumentEntity(
                vehicleId = vehicle.vehicleId,
                documentType = input.documentType.code,
                title = title,
                fileName = input.fileName,
                relativeStoragePath = input.relativeStoragePath,
                mimeType = input.mimeType,
                fileSizeBytes = input.fileSizeBytes,
                expiryDateEpochDay = input.expiryDateEpochDay,
                uploadedByUserId = actor?.userId,
                uploadedAtEpochMillis = now
            )
        )

        FleetActionResult.Success(
            message = "Attached \"$title\" to ${vehicle.fleetNumber}.",
            recordId = docId,
            referenceCode = vehicle.fleetNumber
        )
    }

    override suspend fun updateVehicleStatus(
        actor: AuthenticatedUser?,
        input: UpdateVehicleStatusInput
    ): FleetActionResult = withContext(Dispatchers.IO) {
        if (!FleetPolicy.canManageVehicleRegister(actor)) {
            return@withContext FleetActionResult.Failure("Only authorised Fleet Officers, Supervisors, Managers, or Administrators can update vehicle operational status.")
        }
        seeder.seedFoundationIfNeeded()

        val vehicle = fleetDao.getVehicleById(input.vehicleId)
            ?: return@withContext FleetActionResult.Failure("Vehicle not found.")
        val reason = input.reason.trim()
        if (reason.length < 3) {
            return@withContext FleetActionResult.Failure("Provide a reason for changing the vehicle status.")
        }
        if (input.mileageAtChangeKm < 0L || input.mileageAtChangeKm < vehicle.currentMileageKm) {
            return@withContext FleetActionResult.Failure(
                "Mileage (${input.mileageAtChangeKm} km) cannot be negative or below current odometer (${vehicle.currentMileageKm} km)."
            )
        }
        if (input.newStatus == VehicleOperationalStatus.ASSIGNED) {
            return@withContext FleetActionResult.Failure("Use Assign Vehicle to place a vehicle into ASSIGNED status.")
        }
        val activeAssignment = fleetDao.getActiveAssignmentForVehicle(vehicle.vehicleId)
        if (activeAssignment != null) {
            return@withContext FleetActionResult.Failure(
                "Vehicle currently has active assignment ${activeAssignment.assignmentReference}. Return it before changing status."
            )
        }

        val now = System.currentTimeMillis()
        database.withTransaction {
            fleetDao.updateVehicle(
                vehicle.copy(
                    operationalStatus = input.newStatus.code,
                    conditionRating = input.newCondition.code,
                    currentMileageKm = input.mileageAtChangeKm,
                    updatedAtEpochMillis = now
                )
            )
            fleetDao.insertStatusHistoryStrict(
                VehicleStatusHistoryEntity(
                    vehicleId = vehicle.vehicleId,
                    previousStatus = vehicle.operationalStatus,
                    newStatus = input.newStatus.code,
                    previousCondition = vehicle.conditionRating,
                    newCondition = input.newCondition.code,
                    mileageAtChangeKm = input.mileageAtChangeKm,
                    changedByUserId = actor?.userId,
                    changeSource = "STATUS_UPDATE",
                    reason = reason,
                    changedAtEpochMillis = now
                )
            )
        }

        FleetActionResult.Success(
            message = "${vehicle.fleetNumber} updated to ${input.newStatus.displayName}.",
            recordId = vehicle.vehicleId,
            referenceCode = vehicle.fleetNumber
        )
    }

    private suspend fun generateUniqueDriverCode(startSeq: Long): String {
        val year = Year.now().value
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "DRV-%d-%04d", year, seq)
            if (fleetDao.getDriverByCode(candidate) == null) return candidate
            seq += 1L
        }
    }

    private suspend fun generateUniqueAssignmentReference(startSeq: Long): String {
        val year = Year.now().value
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "FLT-ASG-%d-%05d", year, seq)
            // assignment_reference unique index protects inserts, verify against existing via prefix check
            if (fleetDao.getMaxAssignmentId() == null || seq > (fleetDao.getMaxAssignmentId() ?: 0L)) {
                return candidate
            }
            seq += 1L
        }
    }

    private suspend fun generateUniqueTripReference(startSeq: Long): String {
        val year = Year.now().value
        var seq = startSeq
        while (true) {
            val candidate = String.format(Locale.US, "FLT-TRP-%d-%05d", year, seq)
            if (fleetDao.getMaxTripId() == null || seq > (fleetDao.getMaxTripId() ?: 0L)) {
                return candidate
            }
            seq += 1L
        }
    }

    private suspend fun notifyDriverAndFleetOfficers(
        driver: VehicleDriverEntity,
        title: String,
        message: String,
        vehicleId: Long,
        now: Long
    ) {
        val users = userDao.getAllUsersWithRoles()
        val linkedUserId = driver.employeeProfileId?.let { empId ->
            employeeProfileDao.getProfileById(empId)?.userId
        }
        val recipientIds = buildSet {
            if (linkedUserId != null) add(linkedUserId)
            users.filter { rel ->
                rel.user.isActive && rel.roles.any {
                    UserRoleType.fromCode(it.roleCode) == UserRoleType.FLEET_OFFICER
                }
            }.forEach { add(it.user.userId) }
        }
        recipientIds.forEach { uid ->
            val notifId = notificationDao.insertNotification(
                NotificationEntity(
                    recipientUserId = uid,
                    categoryCode = NotificationCategory.ASSIGNMENTS.code,
                    title = title,
                    message = message,
                    priority = NotificationPriority.NORMAL.code,
                    relatedEntityType = "VEHICLE",
                    relatedEntityId = vehicleId,
                    actionLabel = "View Vehicle",
                    isDemonstrationData = false,
                    createdAtEpochMillis = now
                )
            )
            notificationDao.upsertReadState(
                NotificationReadStateEntity(
                    notificationId = notifId,
                    userId = uid,
                    isRead = false,
                    isArchived = false,
                    updatedAtEpochMillis = now
                )
            )
        }
    }

    private fun buildExpiryAndServiceAlerts(
        vehicles: List<VehicleSummary>,
        drivers: List<VehicleDriverItem>,
        todayEpochDay: Long
    ): List<FleetExpiryAlertItem> {
        val alerts = mutableListOf<FleetExpiryAlertItem>()
        vehicles.forEach { v ->
            if (v.operationalStatus == VehicleOperationalStatus.DECOMMISSIONED) return@forEach
            if (v.isServiceOverdue) {
                val dueDay = v.nextServiceDueDateEpochDay ?: todayEpochDay
                alerts += FleetExpiryAlertItem(
                    stableKey = "SVC:${v.vehicleId}",
                    alertTitle = "${v.fleetNumber} · Service Overdue",
                    subtitle = buildString {
                        append("${v.make} ${v.model} (${v.registrationNumber})")
                        v.nextServiceDueDateEpochDay?.let { append(" · Due ${formatEpochDay(it)}") }
                        v.nextServiceDueMileageKm?.let { append(" · At $it km (current ${v.currentMileageKm} km)") }
                    },
                    alertCategory = "SERVICE",
                    expiryEpochDay = dueDay,
                    daysRemaining = FleetPolicy.daysUntilExpiry(dueDay, todayEpochDay),
                    isOverdueOrExpired = true,
                    vehicleId = v.vehicleId
                )
            }
            if (v.isLicenceExpiringSoonOrExpired) {
                val rem = FleetPolicy.daysUntilExpiry(v.licenceExpiryEpochDay, todayEpochDay)
                alerts += FleetExpiryAlertItem(
                    stableKey = "LIC:${v.vehicleId}",
                    alertTitle = "${v.fleetNumber} · Vehicle Licence ${if (rem <= 0L) "Expired" else "Expiring"}",
                    subtitle = "${v.registrationNumber} · Disc expiry ${formatEpochDay(v.licenceExpiryEpochDay)}",
                    alertCategory = "LICENCE",
                    expiryEpochDay = v.licenceExpiryEpochDay,
                    daysRemaining = rem,
                    isOverdueOrExpired = rem <= 0L,
                    vehicleId = v.vehicleId
                )
            }
            if (v.isInsuranceExpiringSoonOrExpired) {
                val rem = FleetPolicy.daysUntilExpiry(v.insuranceExpiryEpochDay, todayEpochDay)
                alerts += FleetExpiryAlertItem(
                    stableKey = "INS:${v.vehicleId}",
                    alertTitle = "${v.fleetNumber} · Insurance ${if (rem <= 0L) "Expired" else "Expiring"}",
                    subtitle = "${v.registrationNumber} · Policy expiry ${formatEpochDay(v.insuranceExpiryEpochDay)}",
                    alertCategory = "INSURANCE",
                    expiryEpochDay = v.insuranceExpiryEpochDay,
                    daysRemaining = rem,
                    isOverdueOrExpired = rem <= 0L,
                    vehicleId = v.vehicleId
                )
            }
            v.roadworthyExpiryEpochDay?.takeIf {
                FleetPolicy.isExpiringSoonOrExpired(it, todayEpochDay)
            }?.let { rwcDay ->
                val rem = FleetPolicy.daysUntilExpiry(rwcDay, todayEpochDay)
                alerts += FleetExpiryAlertItem(
                    stableKey = "RWC:${v.vehicleId}",
                    alertTitle = "${v.fleetNumber} · Roadworthy ${if (rem <= 0L) "Expired" else "Expiring"}",
                    subtitle = "${v.registrationNumber} · COF/RWC expiry ${formatEpochDay(rwcDay)}",
                    alertCategory = "INSPECTION",
                    expiryEpochDay = rwcDay,
                    daysRemaining = rem,
                    isOverdueOrExpired = rem <= 0L,
                    vehicleId = v.vehicleId
                )
            }
        }
        drivers.forEach { d ->
            if (d.driverStatus == DriverStatus.INACTIVE) return@forEach
            if (d.isLicenceExpired || d.isLicenceExpiringSoon) {
                val rem = FleetPolicy.daysUntilExpiry(d.licenceExpiryEpochDay, todayEpochDay)
                alerts += FleetExpiryAlertItem(
                    stableKey = "DRV_LIC:${d.driverId}",
                    alertTitle = "Driver ${d.fullName} · Licence ${if (rem <= 0L) "Expired" else "Expiring"}",
                    subtitle = "Licence ${d.licenceNumber} (Code ${d.licenceCode}) · Expiry ${formatEpochDay(d.licenceExpiryEpochDay)}",
                    alertCategory = "DRIVER_LICENCE",
                    expiryEpochDay = d.licenceExpiryEpochDay,
                    daysRemaining = rem,
                    isOverdueOrExpired = rem <= 0L,
                    driverId = d.driverId
                )
            }
        }
        return alerts.sortedWith(
            compareByDescending<FleetExpiryAlertItem> { it.isOverdueOrExpired }
                .thenBy { it.daysRemaining }
        )
    }

    private fun VehicleWithDetails.toSummary(
        departmentNameOverride: String?,
        todayEpochDay: Long
    ): VehicleSummary {
        return VehicleSummary(
            vehicleId = vehicle.vehicleId,
            fleetNumber = vehicle.fleetNumber,
            registrationNumber = vehicle.registrationNumber,
            vehicleType = VehicleType.fromCode(vehicle.vehicleType),
            make = vehicle.make,
            model = vehicle.model,
            modelYear = vehicle.modelYear,
            departmentId = vehicle.departmentId,
            departmentName = departmentNameOverride ?: department?.name ?: "Department",
            assignedDriverId = vehicle.assignedDriverId,
            assignedDriverName = assignedDriver?.fullName,
            currentMileageKm = vehicle.currentMileageKm,
            fuelType = FuelType.fromCode(vehicle.fuelType),
            licenceExpiryEpochDay = vehicle.licenceExpiryEpochDay,
            insuranceExpiryEpochDay = vehicle.insuranceExpiryEpochDay,
            roadworthyExpiryEpochDay = vehicle.roadworthyExpiryEpochDay,
            nextServiceDueDateEpochDay = vehicle.nextServiceDueDateEpochDay,
            nextServiceDueMileageKm = vehicle.nextServiceDueMileageKm,
            conditionRating = VehicleConditionRating.fromCode(vehicle.conditionRating),
            operationalStatus = VehicleOperationalStatus.fromCode(vehicle.operationalStatus),
            homeDepot = vehicle.homeDepot,
            isServiceOverdue = FleetPolicy.isServiceOverdue(
                nextServiceDueDateEpochDay = vehicle.nextServiceDueDateEpochDay,
                nextServiceDueMileageKm = vehicle.nextServiceDueMileageKm,
                currentMileageKm = vehicle.currentMileageKm,
                todayEpochDay = todayEpochDay
            ),
            isLicenceExpiringSoonOrExpired = FleetPolicy.isExpiringSoonOrExpired(
                vehicle.licenceExpiryEpochDay,
                todayEpochDay
            ),
            isInsuranceExpiringSoonOrExpired = FleetPolicy.isExpiringSoonOrExpired(
                vehicle.insuranceExpiryEpochDay,
                todayEpochDay
            ),
            isRoadworthyExpiringSoonOrExpired = FleetPolicy.isExpiringSoonOrExpired(
                vehicle.roadworthyExpiryEpochDay,
                todayEpochDay
            ),
            isDemonstrationData = vehicle.isDemonstrationData,
            updatedAtEpochMillis = vehicle.updatedAtEpochMillis
        )
    }

    private fun VehicleDriverEntity.toDriverItem(
        departmentName: String?,
        hasActiveAssignment: Boolean,
        todayEpochDay: Long
    ): VehicleDriverItem {
        val rem = FleetPolicy.daysUntilExpiry(licenceExpiryEpochDay, todayEpochDay)
        return VehicleDriverItem(
            driverId = driverId,
            employeeProfileId = employeeProfileId,
            departmentId = departmentId,
            departmentName = departmentName,
            driverCode = driverCode,
            fullName = fullName,
            phoneNumber = phoneNumber,
            licenceNumber = licenceNumber,
            licenceCode = licenceCode,
            licenceExpiryEpochDay = licenceExpiryEpochDay,
            prdpExpiryEpochDay = prdpExpiryEpochDay,
            driverStatus = DriverStatus.fromCode(driverStatus),
            hasActiveAssignment = hasActiveAssignment,
            isLicenceExpired = rem <= 0L,
            isLicenceExpiringSoon = rem in 1L..FleetPolicy.EXPIRY_WARNING_WINDOW_DAYS,
            isDemonstrationData = isDemonstrationData
        )
    }

    private fun VehicleAssignmentEntity.toItem(
        vehicle: VehicleEntity,
        driver: VehicleDriverEntity,
        departmentName: String,
        assignedByName: String,
        returnedByName: String?
    ): VehicleAssignmentItem = toItem(
        vehicle = vehicle,
        driverName = driver.fullName,
        driverCode = driver.driverCode,
        departmentName = departmentName,
        assignedByName = assignedByName,
        returnedByName = returnedByName
    )

    private fun VehicleAssignmentEntity.toItem(
        vehicle: VehicleEntity,
        driverName: String,
        driverCode: String,
        departmentName: String,
        assignedByName: String,
        returnedByName: String?
    ): VehicleAssignmentItem {
        return VehicleAssignmentItem(
            assignmentId = assignmentId,
            assignmentReference = assignmentReference,
            vehicleId = vehicleId,
            fleetNumber = vehicle.fleetNumber,
            registrationNumber = vehicle.registrationNumber,
            vehicleDisplayName = "${vehicle.make} ${vehicle.model}",
            driverId = driverId,
            driverName = driverName,
            driverCode = driverCode,
            departmentId = departmentId,
            departmentName = departmentName,
            assignedByName = assignedByName,
            returnedByName = returnedByName,
            purpose = purpose,
            assignedAtEpochMillis = assignedAtEpochMillis,
            expectedReturnEpochDay = expectedReturnEpochDay,
            returnedAtEpochMillis = returnedAtEpochMillis,
            startMileageKm = startMileageKm,
            endMileageKm = endMileageKm,
            assignmentStatus = AssignmentStatus.fromCode(assignmentStatus),
            returnConditionNotes = returnConditionNotes
        )
    }
}
