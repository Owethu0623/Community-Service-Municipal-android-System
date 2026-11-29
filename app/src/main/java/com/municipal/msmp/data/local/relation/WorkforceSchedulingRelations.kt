package com.municipal.msmp.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.municipal.msmp.data.local.entity.DepartmentEntity
import com.municipal.msmp.data.local.entity.EmployeeAttendanceEntity
import com.municipal.msmp.data.local.entity.FieldTaskAssignmentEntity
import com.municipal.msmp.data.local.entity.FieldTaskEntity
import com.municipal.msmp.data.local.entity.FieldTaskEvidenceEntity
import com.municipal.msmp.data.local.entity.FieldTaskStatusHistoryEntity
import com.municipal.msmp.data.local.entity.FieldTaskUpdateEntity
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.data.local.entity.ShiftAssignmentEntity
import com.municipal.msmp.data.local.entity.UserEntity
import com.municipal.msmp.data.local.entity.WorkShiftEntity
import com.municipal.msmp.data.local.entity.WorkforceAvailabilityEntity

data class ShiftAssignmentWithUserRelation(
    @Embedded val assignment: ShiftAssignmentEntity,
    @Relation(
        parentColumn = "employee_user_id",
        entityColumn = "userId"
    )
    val employee: UserEntity?,
    @Relation(
        parentColumn = "assigned_by_user_id",
        entityColumn = "userId"
    )
    val assignedBy: UserEntity?
)

data class WorkShiftWithDetailsRelation(
    @Embedded val shift: WorkShiftEntity,
    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "supervisor_user_id",
        entityColumn = "userId"
    )
    val supervisor: UserEntity?,
    @Relation(
        entity = ShiftAssignmentEntity::class,
        parentColumn = "shiftId",
        entityColumn = "shift_id"
    )
    val assignments: List<ShiftAssignmentWithUserRelation>
)

data class EmployeeAttendanceWithDetailsRelation(
    @Embedded val attendance: EmployeeAttendanceEntity,
    @Relation(
        parentColumn = "employee_user_id",
        entityColumn = "userId"
    )
    val employee: UserEntity?,
    @Relation(
        parentColumn = "shift_id",
        entityColumn = "shiftId"
    )
    val shift: WorkShiftEntity?,
    @Relation(
        parentColumn = "recorded_by_user_id",
        entityColumn = "userId"
    )
    val recordedBy: UserEntity?
)

data class WorkforceAvailabilityWithDetailsRelation(
    @Embedded val availability: WorkforceAvailabilityEntity,
    @Relation(
        parentColumn = "employee_user_id",
        entityColumn = "userId"
    )
    val employee: UserEntity?,
    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "approved_by_user_id",
        entityColumn = "userId"
    )
    val approvedBy: UserEntity?
)

data class FieldTaskAssignmentWithUserRelation(
    @Embedded val assignment: FieldTaskAssignmentEntity,
    @Relation(
        parentColumn = "employee_user_id",
        entityColumn = "userId"
    )
    val employee: UserEntity?,
    @Relation(
        parentColumn = "assigned_by_user_id",
        entityColumn = "userId"
    )
    val assignedBy: UserEntity?
)

data class FieldTaskUpdateWithUserRelation(
    @Embedded val update: FieldTaskUpdateEntity,
    @Relation(
        parentColumn = "updated_by_user_id",
        entityColumn = "userId"
    )
    val updatedBy: UserEntity?
)

data class FieldTaskEvidenceWithUserRelation(
    @Embedded val evidence: FieldTaskEvidenceEntity,
    @Relation(
        parentColumn = "uploaded_by_user_id",
        entityColumn = "userId"
    )
    val uploadedBy: UserEntity?
)

data class FieldTaskStatusHistoryWithUserRelation(
    @Embedded val history: FieldTaskStatusHistoryEntity,
    @Relation(
        parentColumn = "changed_by_user_id",
        entityColumn = "userId"
    )
    val changedBy: UserEntity?
)

data class FieldTaskWithDetailsRelation(
    @Embedded val task: FieldTaskEntity,
    @Relation(
        parentColumn = "department_id",
        entityColumn = "departmentId"
    )
    val department: DepartmentEntity?,
    @Relation(
        parentColumn = "linked_maintenance_request_id",
        entityColumn = "requestId"
    )
    val linkedMaintenanceRequest: MaintenanceRequestEntity?,
    @Relation(
        parentColumn = "reviewed_by_user_id",
        entityColumn = "userId"
    )
    val reviewedBy: UserEntity?,
    @Relation(
        entity = FieldTaskAssignmentEntity::class,
        parentColumn = "taskId",
        entityColumn = "task_id"
    )
    val assignments: List<FieldTaskAssignmentWithUserRelation>,
    @Relation(
        entity = FieldTaskUpdateEntity::class,
        parentColumn = "taskId",
        entityColumn = "task_id"
    )
    val updates: List<FieldTaskUpdateWithUserRelation>,
    @Relation(
        entity = FieldTaskEvidenceEntity::class,
        parentColumn = "taskId",
        entityColumn = "task_id"
    )
    val evidenceList: List<FieldTaskEvidenceWithUserRelation>,
    @Relation(
        entity = FieldTaskStatusHistoryEntity::class,
        parentColumn = "taskId",
        entityColumn = "task_id"
    )
    val statusHistory: List<FieldTaskStatusHistoryWithUserRelation>
)
