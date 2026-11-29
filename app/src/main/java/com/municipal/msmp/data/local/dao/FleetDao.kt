package com.municipal.msmp.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDocumentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity
import com.municipal.msmp.data.local.relation.VehicleWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface FleetDao {

    // Drivers
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDriverIgnore(driver: VehicleDriverEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertDriverStrict(driver: VehicleDriverEntity): Long

    @Update
    suspend fun updateDriver(driver: VehicleDriverEntity): Int

    @Query("SELECT * FROM vehicle_drivers ORDER BY full_name ASC")
    fun observeAllDrivers(): Flow<List<VehicleDriverEntity>>

    @Query("SELECT * FROM vehicle_drivers ORDER BY full_name ASC")
    suspend fun getAllDrivers(): List<VehicleDriverEntity>

    @Query("SELECT * FROM vehicle_drivers WHERE driverId = :driverId LIMIT 1")
    suspend fun getDriverById(driverId: Long): VehicleDriverEntity?

    @Query("SELECT * FROM vehicle_drivers WHERE LOWER(driver_code) = LOWER(:driverCode) LIMIT 1")
    suspend fun getDriverByCode(driverCode: String): VehicleDriverEntity?

    @Query("SELECT * FROM vehicle_drivers WHERE LOWER(licence_number) = LOWER(:licenceNumber) LIMIT 1")
    suspend fun getDriverByLicenceNumber(licenceNumber: String): VehicleDriverEntity?

    @Query("SELECT MAX(driverId) FROM vehicle_drivers")
    suspend fun getMaxDriverId(): Long?

    // Vehicles
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVehicleIgnore(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertVehicleStrict(vehicle: VehicleEntity): Long

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity): Int

    @Query("SELECT * FROM vehicles WHERE vehicleId = :vehicleId LIMIT 1")
    suspend fun getVehicleById(vehicleId: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE LOWER(fleet_number) = LOWER(:fleetNumber) LIMIT 1")
    suspend fun getVehicleByFleetNumber(fleetNumber: String): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE LOWER(registration_number) = LOWER(:registrationNumber) LIMIT 1")
    suspend fun getVehicleByRegistrationNumber(registrationNumber: String): VehicleEntity?

    @Query("SELECT MAX(vehicleId) FROM vehicles")
    suspend fun getMaxVehicleId(): Long?

    @Query("SELECT COUNT(*) FROM vehicles")
    suspend fun countVehicles(): Int

    @Transaction
    @Query("SELECT * FROM vehicles ORDER BY fleet_number ASC")
    fun observeAllVehiclesWithDetails(): Flow<List<VehicleWithDetails>>

    @Transaction
    @Query("SELECT * FROM vehicles WHERE vehicleId = :vehicleId LIMIT 1")
    fun observeVehicleWithDetailsById(vehicleId: Long): Flow<VehicleWithDetails?>

    @Transaction
    @Query("SELECT * FROM vehicles WHERE vehicleId = :vehicleId LIMIT 1")
    suspend fun getVehicleWithDetailsById(vehicleId: Long): VehicleWithDetails?

    // Assignments
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAssignmentStrict(assignment: VehicleAssignmentEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAssignmentIgnore(assignment: VehicleAssignmentEntity): Long

    @Update
    suspend fun updateAssignment(assignment: VehicleAssignmentEntity): Int

    @Query("SELECT * FROM vehicle_assignments ORDER BY assigned_at_epoch_millis DESC")
    fun observeAllAssignments(): Flow<List<VehicleAssignmentEntity>>

    @Query("SELECT * FROM vehicle_assignments WHERE assignmentId = :assignmentId LIMIT 1")
    suspend fun getAssignmentById(assignmentId: Long): VehicleAssignmentEntity?

    @Query(
        """
        SELECT * FROM vehicle_assignments
        WHERE vehicle_id = :vehicleId AND assignment_status = 'ACTIVE'
        LIMIT 1
        """
    )
    suspend fun getActiveAssignmentForVehicle(vehicleId: Long): VehicleAssignmentEntity?

    @Query(
        """
        SELECT * FROM vehicle_assignments
        WHERE driver_id = :driverId AND assignment_status = 'ACTIVE'
        LIMIT 1
        """
    )
    suspend fun getActiveAssignmentForDriver(driverId: Long): VehicleAssignmentEntity?

    @Query("SELECT MAX(assignmentId) FROM vehicle_assignments")
    suspend fun getMaxAssignmentId(): Long?

    // Trips
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTripStrict(trip: VehicleTripEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTripIgnore(trip: VehicleTripEntity): Long

    @Update
    suspend fun updateTrip(trip: VehicleTripEntity): Int

    @Query("SELECT * FROM vehicle_trips ORDER BY started_at_epoch_millis DESC")
    fun observeAllTrips(): Flow<List<VehicleTripEntity>>

    @Query("SELECT * FROM vehicle_trips WHERE tripId = :tripId LIMIT 1")
    suspend fun getTripById(tripId: Long): VehicleTripEntity?

    @Query(
        """
        SELECT * FROM vehicle_trips
        WHERE vehicle_id = :vehicleId AND trip_status = 'IN_PROGRESS'
        LIMIT 1
        """
    )
    suspend fun getInProgressTripForVehicle(vehicleId: Long): VehicleTripEntity?

    @Query("SELECT MAX(tripId) FROM vehicle_trips")
    suspend fun getMaxTripId(): Long?

    // Maintenance & Services
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertMaintenanceStrict(maintenance: VehicleMaintenanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMaintenanceIgnore(maintenance: VehicleMaintenanceEntity): Long

    @Update
    suspend fun updateMaintenance(maintenance: VehicleMaintenanceEntity): Int

    @Query("SELECT * FROM vehicle_maintenance WHERE maintenanceId = :maintenanceId LIMIT 1")
    suspend fun getMaintenanceById(maintenanceId: Long): VehicleMaintenanceEntity?

    @Query("SELECT * FROM vehicle_maintenance ORDER BY started_date_epoch_day DESC, created_at_epoch_millis DESC")
    fun observeAllMaintenance(): Flow<List<VehicleMaintenanceEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertServiceStrict(service: VehicleServiceEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertServiceIgnore(service: VehicleServiceEntity): Long

    @Query("SELECT * FROM vehicle_services ORDER BY service_date_epoch_day DESC, created_at_epoch_millis DESC")
    fun observeAllServices(): Flow<List<VehicleServiceEntity>>

    // Fuel
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFuelTransactionStrict(transaction: FuelTransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFuelTransactionIgnore(transaction: FuelTransactionEntity): Long

    @Query(
        """
        SELECT * FROM fuel_transactions
        WHERE vehicle_id = :vehicleId
        ORDER BY transaction_date_epoch_day ASC, odometer_mileage_km ASC, fuelTransactionId ASC
        """
    )
    suspend fun getFuelTransactionsForVehicleAsc(vehicleId: Long): List<FuelTransactionEntity>

    @Query("SELECT * FROM fuel_transactions ORDER BY transaction_date_epoch_day DESC, created_at_epoch_millis DESC")
    fun observeAllFuelTransactions(): Flow<List<FuelTransactionEntity>>

    // Documents & Status History
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertVehicleDocumentStrict(document: VehicleDocumentEntity): Long

    @Query("SELECT * FROM vehicle_documents WHERE vehicle_id = :vehicleId ORDER BY uploaded_at_epoch_millis DESC")
    fun observeDocumentsForVehicle(vehicleId: Long): Flow<List<VehicleDocumentEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStatusHistoryStrict(history: VehicleStatusHistoryEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStatusHistoryIgnore(history: VehicleStatusHistoryEntity): Long
}
