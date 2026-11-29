package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.FuelTransactionEntity
import com.municipal.msmp.data.local.entity.VehicleAssignmentEntity
import com.municipal.msmp.data.local.entity.VehicleDocumentEntity
import com.municipal.msmp.data.local.entity.VehicleDriverEntity
import com.municipal.msmp.data.local.entity.VehicleEntity
import com.municipal.msmp.data.local.entity.VehicleMaintenanceEntity
import com.municipal.msmp.data.local.entity.VehicleServiceEntity
import com.municipal.msmp.data.local.entity.VehicleStatusHistoryEntity
import com.municipal.msmp.data.local.entity.VehicleTripEntity

data class VehicleWithDetails(
    @Embedded val vehicle: VehicleEntity,

    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,

    @Relation(
        parentColumn = "assigned_driver_id",
        entityColumn = "driverId"
    )
    val assignedDriver: VehicleDriverEntity?,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val assignments: List<VehicleAssignmentEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val trips: List<VehicleTripEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val maintenanceRecords: List<VehicleMaintenanceEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val serviceRecords: List<VehicleServiceEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val fuelTransactions: List<FuelTransactionEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val documents: List<VehicleDocumentEntity>,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "vehicle_id"
    )
    val statusHistory: List<VehicleStatusHistoryEntity>
)
