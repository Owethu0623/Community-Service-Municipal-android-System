package com.municipal.msmp.data.repository

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.municipal.msmp.core.preferences.AuthPreferences
import com.municipal.msmp.core.security.PasswordHasher
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.data.local.entity.MaintenanceRequestEntity
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AttendanceStatus
import com.municipal.msmp.domain.model.AvailabilityApprovalStatus
import com.municipal.msmp.domain.model.AvailabilityType
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.FieldTaskCategory
import com.municipal.msmp.domain.model.FieldTaskEvidenceType
import com.municipal.msmp.domain.model.FieldTaskPriority
import com.municipal.msmp.domain.model.FieldTaskStatus
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ShiftAssignmentStatus
import com.municipal.msmp.domain.model.ShiftCrewRole
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.WorkShiftStatus
import com.municipal.msmp.domain.repository.WorkforceMutationResult
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WorkforceSchedulingRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var repository: WorkforceSchedulingRepositoryImpl

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, MsmpDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val authPreferences = AuthPreferences(context).apply { clearActiveSessionToken() }
        val seeder = DatabaseSeeder(database)
        authRepository = LocalDemoAuthRepository(
            database = database,
            seeder = seeder,
            passwordHasher = PasswordHasher(),
            authPreferences = authPreferences
        )
        repository = WorkforceSchedulingRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration16To17_preservesExistingDataAndCreatesAll9Batch18Tables() {
        val dbName = "msmp_migration_16_17_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(16) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `maintenance_requests` (`requestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `request_reference` TEXT NOT NULL, `citizen_user_id` INTEGER NOT NULL, `category_id` INTEGER NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `current_status` TEXT NOT NULL DEFAULT 'SUBMITTED', `submitted_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Bongani Zwane', 'Bongani', 'Zwane', 'bongani.wf@msmp.gov', '0825551234', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'WATER_SANITATION', 'Water & Sanitation', 'Field Operations', 1, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `maintenance_requests` (`requestId`, `request_reference`, `citizen_user_id`, `category_id`, `title`, `description`, `current_status`, `submitted_at_epoch_millis`, `updated_at_epoch_millis`) VALUES (1, 'MSR-2026-09999', 1, 1, 'Burst Valve Main Rd', 'Leak near pump house', 'ASSIGNED', 1700000000000, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_16_17.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("bongani.wf@msmp.gov", c.getString(0))
        }
        db.query("SELECT `request_reference` FROM `maintenance_requests` WHERE `requestId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("MSR-2026-09999", c.getString(0))
        }

        val expectedTables = listOf(
            "work_shifts",
            "shift_assignments",
            "employee_attendance",
            "workforce_availability",
            "field_tasks",
            "field_task_assignments",
            "field_task_updates",
            "field_task_evidence",
            "field_task_status_history"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table after MIGRATION_16_17", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun shiftSchedulingConflictAndApprovedAbsenceBlocking_enforcesOverlapAndPermissionRules() = runBlocking {
        repository.ensureSeededFoundation()

        val citizen = (authRepository.registerCitizen(
            "Nomsa", "Maseko", "nomsa.wf@citizen.org", "0824441001", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val manager = (authRepository.provisionLocalDemoAccount(
            "Sizwe", "Dlamini", "sizwe.mgr@msmp.gov", "0118001001", "MgrPass1!",
            UserRoleType.DEPARTMENT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val supervisor = (authRepository.provisionLocalDemoAccount(
            "Kagiso", "Molefe", "kagiso.sup@msmp.gov", "0118001002", "SupPass1!",
            UserRoleType.SUPERVISOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Thabo", "Sithole", "thabo.tech@msmp.gov", "0118001003", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val deptId = repository.getDepartments().first().departmentId
        val targetDay = LocalDate.now().plusDays(5).toEpochDay()

        // Citizen & Technician cannot schedule shifts
        assertTrue(
            repository.createOrUpdateShift(
                citizen.userId, citizen.primaryRoleCode, null, "Citizen Shift", deptId, "Depot 1",
                targetDay, 480, 960, null, WorkShiftStatus.SCHEDULED, ""
            ) is WorkforceMutationResult.Error
        )
        assertTrue(
            repository.createOrUpdateShift(
                technician.userId, technician.primaryRoleCode, null, "Tech Shift", deptId, "Depot 1",
                targetDay, 480, 960, null, WorkShiftStatus.SCHEDULED, ""
            ) is WorkforceMutationResult.Error
        )

        // Invalid time window blocked
        assertTrue(
            repository.createOrUpdateShift(
                manager.userId, manager.primaryRoleCode, null, "Invalid Shift", deptId, "Depot 1",
                targetDay, 960, 480, supervisor.userId, WorkShiftStatus.SCHEDULED, ""
            ) is WorkforceMutationResult.Error
        )

        // Create Shift A (08:00-16:00) and overlapping Shift B (14:00-20:00) + adjacent Shift C (16:00-21:00)
        val shiftAId = (repository.createOrUpdateShift(
            manager.userId, manager.primaryRoleCode, null, "Day Shift Zone 1", deptId, "Northern Depot",
            targetDay, 480, 960, supervisor.userId, WorkShiftStatus.SCHEDULED, "Normal crew"
        ) as WorkforceMutationResult.Success).data
        val shiftBId = (repository.createOrUpdateShift(
            manager.userId, manager.primaryRoleCode, null, "Overlapping Afternoon Shift", deptId, "Central Depot",
            targetDay, 840, 1200, supervisor.userId, WorkShiftStatus.SCHEDULED, "Overlap test"
        ) as WorkforceMutationResult.Success).data
        val shiftCId = (repository.createOrUpdateShift(
            manager.userId, manager.primaryRoleCode, null, "Adjacent Evening Shift", deptId, "Central Depot",
            targetDay, 960, 1260, supervisor.userId, WorkShiftStatus.SCHEDULED, "Non-overlapping test"
        ) as WorkforceMutationResult.Success).data

        // Assign technician to Shift A succeeds
        val assignA = repository.assignEmployeeToShift(
            manager.userId, manager.primaryRoleCode, shiftAId, technician.userId, ShiftCrewRole.LEAD_TECHNICIAN, "Primary"
        )
        assertTrue(assignA is WorkforceMutationResult.Success)
        val assignAId = (assignA as WorkforceMutationResult.Success).data

        // Assign same technician to overlapping Shift B fails
        val overlapAttempt = repository.assignEmployeeToShift(
            manager.userId, manager.primaryRoleCode, shiftBId, technician.userId, ShiftCrewRole.CREW_MEMBER, "Overlap"
        )
        assertTrue(overlapAttempt is WorkforceMutationResult.Error)

        // Assign same technician to adjacent non-overlapping Shift C succeeds
        assertTrue(
            repository.assignEmployeeToShift(
                manager.userId, manager.primaryRoleCode, shiftCId, technician.userId, ShiftCrewRole.CREW_MEMBER, "Standby"
            ) is WorkforceMutationResult.Success
        )

        // Technician acknowledges Shift A assignment
        assertTrue(repository.acknowledgeShiftAssignment(technician.userId, assignAId) is WorkforceMutationResult.Success)
        val shiftsAfterAck = repository.observeAllShifts().first()
        val shiftA = shiftsAfterAck.first { it.shiftId == shiftAId }
        assertEquals(
            ShiftAssignmentStatus.ACKNOWLEDGED,
            shiftA.assignments.first { it.shiftAssignmentId == assignAId }.assignmentStatus
        )

        // Approved leave on targetDay + 2 blocks shift assignment on targetDay + 2
        val leaveDay = targetDay + 2
        val leaveId = (repository.submitAvailabilityOrAbsence(
            actorUserId = technician.userId,
            actorRoleCode = technician.primaryRoleCode,
            employeeUserId = technician.userId,
            departmentId = deptId,
            startDateEpochDay = leaveDay,
            endDateEpochDay = leaveDay,
            availabilityType = AvailabilityType.APPROVED_LEAVE,
            reason = "Scheduled family leave",
            autoApproveIfManager = false
        ) as WorkforceMutationResult.Success).data

        assertTrue(
            repository.decideAvailabilityRequest(
                manager.userId, manager.primaryRoleCode, leaveId, AvailabilityApprovalStatus.APPROVED
            ) is WorkforceMutationResult.Success
        )

        val leaveDayShiftId = (repository.createOrUpdateShift(
            manager.userId, manager.primaryRoleCode, null, "Leave Day Shift", deptId, "Depot B",
            leaveDay, 480, 960, supervisor.userId, WorkShiftStatus.SCHEDULED, ""
        ) as WorkforceMutationResult.Success).data

        val blockedByLeave = repository.assignEmployeeToShift(
            manager.userId, manager.primaryRoleCode, leaveDayShiftId, technician.userId, ShiftCrewRole.CREW_MEMBER, "Should block"
        )
        assertTrue(blockedByLeave is WorkforceMutationResult.Error)
    }

    @Test
    fun attendanceAndFieldTaskExecutionSupervisionAndBatch5Integration_worksEndToEnd() = runBlocking {
        repository.ensureSeededFoundation()

        val manager = (authRepository.provisionLocalDemoAccount(
            "Palesa", "Nkomo", "palesa.mgr@msmp.gov", "0118101001", "MgrPass1!",
            UserRoleType.DEPARTMENT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val supervisor = (authRepository.provisionLocalDemoAccount(
            "Jabulani", "Mkhize", "jabulani.sup@msmp.gov", "0118101002", "SupPass1!",
            UserRoleType.SUPERVISOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val tech1 = (authRepository.provisionLocalDemoAccount(
            "Tshepo", "Khumalo", "tshepo.tech@msmp.gov", "0118101003", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val tech2 = (authRepository.provisionLocalDemoAccount(
            "Lindiwe", "Ngubane", "lindiwe.tech@msmp.gov", "0118101004", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val citizen = (authRepository.registerCitizen(
            "Sipho", "Citizen", "sipho.wf@citizen.org", "0824449999", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user

        val deptId = repository.getDepartments().first().departmentId

        // 1. Attendance: local prototype clock-in & clock-out + supervisor lateness entry requiring reason
        val clockInId = (repository.clockInSelf(
            tech1.userId, tech1.primaryRoleCode, null, "Starting morning patrol"
        ) as WorkforceMutationResult.Success).data
        assertTrue(
            repository.clockOutSelf(tech1.userId, tech1.primaryRoleCode, clockInId, "Shift finished")
                is WorkforceMutationResult.Success
        )

        val today = LocalDate.now().toEpochDay()
        assertTrue(
            repository.recordSupervisorAttendance(
                supervisor.userId, supervisor.primaryRoleCode, tech2.userId, null, today,
                AttendanceStatus.LATE, System.currentTimeMillis(), null, "Late"
            ) is WorkforceMutationResult.Error
        )
        assertTrue(
            repository.recordSupervisorAttendance(
                supervisor.userId, supervisor.primaryRoleCode, tech2.userId, null, today,
                AttendanceStatus.LATE, System.currentTimeMillis(), null, "Road closure on M2 highway"
            ) is WorkforceMutationResult.Success
        )

        val attendanceList = repository.observeAllAttendance().first()
        assertTrue(attendanceList.any { it.attendanceId == clockInId && it.isLocalPrototypeRecord && it.clockOutEpochMillis != null })

        // 2. Field Tasks: Technician cannot create tasks; Supervisor creates & assigns tech1
        assertTrue(
            repository.createFieldTask(
                tech1.userId, tech1.primaryRoleCode, null, "Unauthorized Task", "Desc", deptId,
                "Ward 1", null, null, FieldTaskPriority.MEDIUM, today + 1, FieldTaskCategory.FIELD_INSPECTION,
                "Crew A", null
            ) is WorkforceMutationResult.Error
        )

        val taskId = (repository.createFieldTask(
            actorUserId = supervisor.userId,
            actorRoleCode = supervisor.primaryRoleCode,
            taskReference = "FLD-TEST-901",
            title = "Inspect Pump House Pressure Gauge",
            description = "Verify pressure valves and log seal condition.",
            departmentId = deptId,
            locationDescription = "Ward 9 Pump Station",
            latitude = null,
            longitude = null,
            priority = FieldTaskPriority.HIGH,
            dueDateEpochDay = today + 1,
            category = FieldTaskCategory.PREVENTIVE_SERVICE,
            requiredTeamLabel = "Water Ops Crew",
            initialAssigneeUserId = tech1.userId
        ) as WorkforceMutationResult.Success).data

        // Reassign eligible task from tech1 to tech2
        assertTrue(
            repository.assignOrReassignFieldTask(
                supervisor.userId, supervisor.primaryRoleCode, taskId, tech2.userId,
                "Water Rapid Response", "LEAD", "Tech1 reassigned to emergency callout"
            ) is WorkforceMutationResult.Success
        )

        // tech1 can no longer start task after reassignment; tech2 can
        assertTrue(
            repository.startFieldTask(tech1.userId, tech1.primaryRoleCode, taskId, "Trying stale assignment")
                is WorkforceMutationResult.Error
        )
        assertTrue(
            repository.acknowledgeFieldTask(tech2.userId, tech2.primaryRoleCode, taskId, "Accepted reassignment")
                is WorkforceMutationResult.Success
        )
        assertTrue(
            repository.startFieldTask(tech2.userId, tech2.primaryRoleCode, taskId, "Arrived at Ward 9 Pump Station")
                is WorkforceMutationResult.Success
        )
        assertTrue(
            repository.recordFieldTaskProgress(
                tech2.userId, tech2.primaryRoleCode, taskId, 65,
                "Replaced worn flange gasket and calibrated gauge.", "1x 80mm EPDM Gasket"
            ) is WorkforceMutationResult.Success
        )
        assertTrue(
            repository.attachFieldTaskEvidence(
                tech2.userId, tech2.primaryRoleCode, taskId,
                FieldTaskEvidenceType.SIMULATED_SITE_PHOTO, "After gasket replacement",
                "sim_pump_ward9.jpg", "field_task_evidence/sim_pump_ward9.jpg", "image/jpeg", 48_000L
            ) is WorkforceMutationResult.Success
        )
        assertTrue(
            repository.submitFieldTaskCompletion(
                tech2.userId, tech2.primaryRoleCode, taskId,
                "Pump pressure steady at 4.2 bar; no weeping.", "1x 80mm EPDM Gasket"
            ) is WorkforceMutationResult.Success
        )

        // Cannot reassign once COMPLETION_SUBMITTED
        assertTrue(
            repository.assignOrReassignFieldTask(
                supervisor.userId, supervisor.primaryRoleCode, taskId, tech1.userId,
                "Crew B", "LEAD", "Too late"
            ) is WorkforceMutationResult.Error
        )

        // Non-supervisors cannot approve completion; Supervisor can add note and approve
        assertTrue(
            repository.reviewFieldTaskCompletion(
                tech2.userId, tech2.primaryRoleCode, taskId, true, "Trying self-approval"
            ) is WorkforceMutationResult.Error
        )
        assertTrue(
            repository.addSupervisorTaskNote(
                supervisor.userId, supervisor.primaryRoleCode, taskId, "Checked telemetry reading remotely."
            ) is WorkforceMutationResult.Success
        )
        assertTrue(
            repository.reviewFieldTaskCompletion(
                supervisor.userId, supervisor.primaryRoleCode, taskId, true, "Completion verified against site photo."
            ) is WorkforceMutationResult.Success
        )

        val detail = repository.observeFieldTaskDetail(taskId).first()!!
        assertEquals(FieldTaskStatus.APPROVED_COMPLETED, detail.summary.status)
        assertEquals(100, detail.summary.latestProgressPercentage)
        assertEquals(1, detail.evidenceList.size)
        assertTrue(detail.assignments.count { !it.isActive } == 1)
        assertTrue(detail.statusHistory.size >= 5)

        // 3. Batch 5 Maintenance Integration without duplicating into field_tasks
        val dept = repository.getDepartments().first()
        val categoryId = database.maintenanceCategoryDao().getActiveCategories().first().categoryId
        val now = System.currentTimeMillis()
        database.maintenanceRequestDao().insertRequest(
            MaintenanceRequestEntity(
                requestReference = "MSR-B18-INT-01",
                citizenUserId = citizen.userId,
                categoryId = categoryId,
                assignedDepartmentId = dept.departmentId,
                assignedDepartmentName = dept.name,
                title = "Stormwater Culvert Blocked",
                description = "Debris obstructing culvert inlet",
                currentPriority = "HIGH",
                currentStatus = "ASSIGNED",
                submittedAtEpochMillis = now - 86_400_000L,
                updatedAtEpochMillis = now
            )
        )

        val dashboard = repository.observeDashboardSummary(manager.userId, manager.primaryRoleCode).first()
        assertTrue(dashboard.integratedMaintenanceJobs.any { it.requestReference == "MSR-B18-INT-01" })
        val allFieldTasks = repository.observeAllFieldTasks().first()
        assertFalse(allFieldTasks.any { it.title == "Stormwater Culvert Blocked" })
    }
}
