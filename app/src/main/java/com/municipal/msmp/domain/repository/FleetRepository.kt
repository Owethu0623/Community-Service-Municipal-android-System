package com.municipal.msmp.domain.repository

import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.AttachVehicleDocumentInput
import com.municipal.msmp.domain.model.AuthenticatedUser
import com.municipal.msmp.domain.model.CompleteVehicleMaintenanceInput
import com.municipal.msmp.domain.model.FleetActionResult
import com.municipal.msmp.domain.model.FleetDashboardSummary
import com.municipal.msmp.domain.model.FleetDepartmentOption
import com.municipal.msmp.domain.model.FleetEmployeeOption
import com.municipal.msmp.domain.model.FleetMaintenanceRequestOption
import com.municipal.msmp.domain.model.FleetReportSummary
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
import com.municipal.msmp.domain.model.VehicleDetail
import com.municipal.msmp.domain.model.VehicleDriverItem
import com.municipal.msmp.domain.model.VehicleSummary
import com.municipal.msmp.domain.model.VehicleTripItem
import kotlinx.coroutines.flow.Flow

interface FleetRepository {

    fun observeFleetDashboard(actor: AuthenticatedUser?): Flow<FleetDashboardSummary>

    fun observeVehicles(): Flow<List<VehicleSummary>>

    fun observeVehicleDetail(vehicleId: Long): Flow<VehicleDetail?>

    fun observeDrivers(): Flow<List<VehicleDriverItem>>

    fun observeAssignments(): Flow<List<VehicleAssignmentItem>>

    fun observeTrips(): Flow<List<VehicleTripItem>>

    fun observeActiveDepartments(): Flow<List<FleetDepartmentOption>>

    fun observeEmployeeOptions(): Flow<List<FleetEmployeeOption>>

    fun observeLinkableMaintenanceRequests(): Flow<List<FleetMaintenanceRequestOption>>

    fun observeFleetReports(actor: AuthenticatedUser?): Flow<FleetReportSummary?>

    suspend fun registerVehicle(
        actor: AuthenticatedUser?,
        input: RegisterVehicleInput
    ): FleetActionResult

    suspend fun updateVehicle(
        actor: AuthenticatedUser?,
        input: UpdateVehicleInput
    ): FleetActionResult

    suspend fun registerDriver(
        actor: AuthenticatedUser?,
        input: RegisterDriverInput
    ): FleetActionResult

    suspend fun assignVehicle(
        actor: AuthenticatedUser?,
        input: AssignVehicleInput
    ): FleetActionResult

    suspend fun returnVehicle(
        actor: AuthenticatedUser?,
        input: ReturnVehicleInput
    ): FleetActionResult

    suspend fun recordTrip(
        actor: AuthenticatedUser?,
        input: RecordTripInput
    ): FleetActionResult

    suspend fun recordService(
        actor: AuthenticatedUser?,
        input: RecordVehicleServiceInput
    ): FleetActionResult

    suspend fun recordMaintenance(
        actor: AuthenticatedUser?,
        input: RecordVehicleMaintenanceInput
    ): FleetActionResult

    suspend fun completeMaintenance(
        actor: AuthenticatedUser?,
        input: CompleteVehicleMaintenanceInput
    ): FleetActionResult

    suspend fun recordFuelTransaction(
        actor: AuthenticatedUser?,
        input: RecordFuelTransactionInput
    ): FleetActionResult

    suspend fun attachVehicleDocument(
        actor: AuthenticatedUser?,
        input: AttachVehicleDocumentInput
    ): FleetActionResult

    suspend fun updateVehicleStatus(
        actor: AuthenticatedUser?,
        input: UpdateVehicleStatusInput
    ): FleetActionResult
}
