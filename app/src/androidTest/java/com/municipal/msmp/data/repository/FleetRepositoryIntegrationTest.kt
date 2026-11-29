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
import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.data.local.DatabaseSeeder
import com.municipal.msmp.data.local.MsmpDatabase
import com.municipal.msmp.data.local.MsmpDatabaseMigrations
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.AssignVehicleInput
import com.municipal.msmp.domain.model.AssignmentStatus
import com.municipal.msmp.domain.model.CompleteVehicleMaintenanceInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.DriverStatus
import com.municipal.msmp.domain.model.FleetActionResult
import com.municipal.msmp.domain.model.FuelType
import com.municipal.msmp.domain.model.RecordFuelTransactionInput
import com.municipal.msmp.domain.model.RecordTripInput
import com.municipal.msmp.domain.model.RecordVehicleMaintenanceInput
import com.municipal.msmp.domain.model.RecordVehicleServiceInput
import com.municipal.msmp.domain.model.RegisterDriverInput
import com.municipal.msmp.domain.model.RegisterVehicleInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReturnVehicleInput
import com.municipal.msmp.domain.model.UpdateVehicleInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.VehicleConditionRating
import com.municipal.msmp.domain.model.VehicleMaintenanceStatus
import com.municipal.msmp.domain.model.VehicleMaintenanceType
import com.municipal.msmp.domain.model.VehicleOperationalStatus
import com.municipal.msmp.domain.model.VehicleServiceType
import com.municipal.msmp.domain.model.VehicleType
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class FleetRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var fleetRepository: FleetRepositoryImpl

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
        fleetRepository = FleetRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = AttachmentStorageManager(context)
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration11To12_preservesExistingRecordsAndCreatesAllBatch13Tables() {
        val dbName = "msmp_migration_11_12_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(11) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Bongiwe Zulu', 'Bongiwe', 'Zulu', 'bongiwe@msmp.gov', '0825550011', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'ROADS_TRANSPORT', 'Roads & Transport', 'Roads dept', 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_11_12.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("bongiwe@msmp.gov", c.getString(0))
        }
        db.query("SELECT `department_code` FROM `departments` WHERE `departmentId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("ROADS_TRANSPORT", c.getString(0))
        }

        val expectedTables = listOf(
            "vehicle_drivers",
            "vehicles",
            "vehicle_assignments",
            "vehicle_trips",
            "vehicle_maintenance",
            "vehicle_services",
            "fuel_transactions",
            "vehicle_documents",
            "vehicle_status_history"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_11_12", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun vehicleRegistrationAndUpdate_enforcesUniquenessMileageValidationAndRoleRestrictions() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Lindiwe", "Dube", "lindiwe.fleet@citizen.org", "0821113333", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val fleetOfficer = (authRepository.provisionLocalDemoAccount(
            "Thabo", "Mokoena", "fleet.officer@msmp.gov", "0113004001", "FleetPass1!",
            UserRoleType.FLEET_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Jabu", "Ndlovu", "tech.fleet@msmp.gov", "0113004002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val auditor = (authRepository.provisionLocalDemoAccount(
            "Nomsa", "Khumalo", "audit.fleet@msmp.gov", "0113004003", "AuditPass1!",
            UserRoleType.AUDITOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val dept = fleetRepository.observeActiveDepartments().first().first()
        val today = LocalDate.now().toEpochDay()

        val validInput = RegisterVehicleInput(
            fleetNumber = "FLT-2026-101",
            registrationNumber = "MP-FL-101GP",
            vehicleType = VehicleType.BAKKIE,
            make = "Ford",
            model = "Ranger 2.0D",
            modelYear = 2024,
            vinNumber = "6FPPXXMJ2P2026101",
            departmentId = dept.departmentId,
            currentMileageKm = 12_500L,
            fuelType = FuelType.DIESEL,
            tankCapacityLitres = 80.0,
            licenceExpiryEpochDay = today + 180L,
            insuranceExpiryEpochDay = today + 200L,
            roadworthyExpiryEpochDay = today + 220L,
            conditionRating = VehicleConditionRating.EXCELLENT,
            operationalStatus = VehicleOperationalStatus.AVAILABLE,
            homeDepot = "Civic Fleet Depot"
        )

        // Role restrictions
        assertTrue(fleetRepository.registerVehicle(citizen, validInput) is FleetActionResult.Failure)
        assertTrue(fleetRepository.registerVehicle(technician, validInput) is FleetActionResult.Failure)
        assertTrue(fleetRepository.registerVehicle(auditor, validInput) is FleetActionResult.Failure)

        // Cannot register directly as ASSIGNED
        val directAssigned = fleetRepository.registerVehicle(
            fleetOfficer,
            validInput.copy(operationalStatus = VehicleOperationalStatus.ASSIGNED)
        )
        assertTrue(directAssigned is FleetActionResult.Failure)

        // Negative odometer rejected
        val negativeOdo = fleetRepository.registerVehicle(
            fleetOfficer,
            validInput.copy(currentMileageKm = -5L)
        )
        assertTrue(negativeOdo is FleetActionResult.Failure)

        // Authorised Fleet Officer registers vehicle
        val created = fleetRepository.registerVehicle(fleetOfficer, validInput)
        assertTrue(created is FleetActionResult.Success)
        val vehicleId = (created as FleetActionResult.Success).recordId!!

        // Duplicate fleet number rejected (case-insensitive)
        val dupFleet = fleetRepository.registerVehicle(
            fleetOfficer,
            validInput.copy(fleetNumber = "flt-2026-101", registrationNumber = "MP-FL-999GP")
        )
        assertTrue(dupFleet is FleetActionResult.Failure)

        // Duplicate registration number rejected
        val dupReg = fleetRepository.registerVehicle(
            fleetOfficer,
            validInput.copy(fleetNumber = "FLT-2026-102", registrationNumber = "mp-fl-101gp")
        )
        assertTrue(dupReg is FleetActionResult.Failure)

        // Update rejects backwards mileage
        val backwardsUpdate = fleetRepository.updateVehicle(
            fleetOfficer,
            UpdateVehicleInput(
                vehicleId = vehicleId,
                fleetNumber = validInput.fleetNumber,
                registrationNumber = validInput.registrationNumber,
                vehicleType = validInput.vehicleType,
                make = validInput.make,
                model = validInput.model,
                modelYear = validInput.modelYear,
                vinNumber = validInput.vinNumber,
                departmentId = dept.departmentId,
                currentMileageKm = 12_000L,
                fuelType = validInput.fuelType,
                tankCapacityLitres = validInput.tankCapacityLitres,
                licenceExpiryEpochDay = validInput.licenceExpiryEpochDay,
                insuranceExpiryEpochDay = validInput.insuranceExpiryEpochDay,
                roadworthyExpiryEpochDay = validInput.roadworthyExpiryEpochDay,
                conditionRating = VehicleConditionRating.GOOD,
                operationalStatus = VehicleOperationalStatus.AVAILABLE,
                homeDepot = validInput.homeDepot,
                updateReason = "Attempt rollback"
            )
        )
        assertTrue(backwardsUpdate is FleetActionResult.Failure)

        // Valid update records status/condition change in audit history
        val validUpdate = fleetRepository.updateVehicle(
            fleetOfficer,
            UpdateVehicleInput(
                vehicleId = vehicleId,
                fleetNumber = validInput.fleetNumber,
                registrationNumber = validInput.registrationNumber,
                vehicleType = validInput.vehicleType,
                make = validInput.make,
                model = validInput.model,
                modelYear = validInput.modelYear,
                vinNumber = validInput.vinNumber,
                departmentId = dept.departmentId,
                currentMileageKm = 12_650L,
                fuelType = validInput.fuelType,
                tankCapacityLitres = validInput.tankCapacityLitres,
                licenceExpiryEpochDay = validInput.licenceExpiryEpochDay,
                insuranceExpiryEpochDay = validInput.insuranceExpiryEpochDay,
                roadworthyExpiryEpochDay = validInput.roadworthyExpiryEpochDay,
                conditionRating = VehicleConditionRating.GOOD,
                operationalStatus = VehicleOperationalStatus.AVAILABLE,
                homeDepot = validInput.homeDepot,
                updateReason = "Routine inspection odometer adjustment"
            )
        )
        assertTrue(validUpdate is FleetActionResult.Success)

        val detail = fleetRepository.observeVehicleDetail(vehicleId).first()
        assertNotNull(detail)
        assertEquals(12_650L, detail?.summary?.currentMileageKm)
        assertEquals(2, detail?.statusHistory?.size)
    }

    @Test
    fun assignmentsReturnsAndTrips_preventConflictsExpiredLicencesAndInvalidMileage() = runBlocking {
        val fleetOfficer = (authRepository.provisionLocalDemoAccount(
            "Kgomotso", "Tau", "officer.asg@msmp.gov", "0113004010", "FleetPass1!",
            UserRoleType.FLEET_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Mpho", "Mabena", "tech.asg@msmp.gov", "0113004011", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val dept = fleetRepository.observeActiveDepartments().first().first()
        val today = LocalDate.now().toEpochDay()

        val vehicleAId = (fleetRepository.registerVehicle(
            fleetOfficer,
            RegisterVehicleInput(
                fleetNumber = "FLT-ASG-TEST-1",
                registrationNumber = "MP-AT-001GP",
                vehicleType = VehicleType.VAN,
                make = "Nissan",
                model = "NV350",
                modelYear = 2023,
                departmentId = dept.departmentId,
                currentMileageKm = 30_000L,
                fuelType = FuelType.PETROL,
                tankCapacityLitres = 65.0,
                licenceExpiryEpochDay = today + 150L,
                insuranceExpiryEpochDay = today + 150L
            )
        ) as FleetActionResult.Success).recordId!!

        val vehicleBId = (fleetRepository.registerVehicle(
            fleetOfficer,
            RegisterVehicleInput(
                fleetNumber = "FLT-ASG-TEST-2",
                registrationNumber = "MP-AT-002GP",
                vehicleType = VehicleType.SEDAN,
                make = "Toyota",
                model = "Corolla Quest",
                modelYear = 2024,
                departmentId = dept.departmentId,
                currentMileageKm = 10_000L,
                fuelType = FuelType.PETROL,
                tankCapacityLitres = 55.0,
                licenceExpiryEpochDay = today + 150L,
                insuranceExpiryEpochDay = today + 150L
            )
        ) as FleetActionResult.Success).recordId!!

        val validDriverId = (fleetRepository.registerDriver(
            fleetOfficer,
            RegisterDriverInput(
                departmentId = dept.departmentId,
                fullName = "Vusi Nkosi",
                phoneNumber = "0825559901",
                licenceNumber = "EC-TEST-9901",
                licenceCode = "C1",
                licenceExpiryEpochDay = today + 180L,
                driverStatus = DriverStatus.ACTIVE
            )
        ) as FleetActionResult.Success).recordId!!

        val secondDriverId = (fleetRepository.registerDriver(
            fleetOfficer,
            RegisterDriverInput(
                departmentId = dept.departmentId,
                fullName = "Andile Mdluli",
                phoneNumber = "0825559902",
                licenceNumber = "B-TEST-9902",
                licenceCode = "B",
                licenceExpiryEpochDay = today + 180L,
                driverStatus = DriverStatus.ACTIVE
            )
        ) as FleetActionResult.Success).recordId!!

        val expiredDriverId = (fleetRepository.registerDriver(
            fleetOfficer,
            RegisterDriverInput(
                departmentId = dept.departmentId,
                fullName = "Expired Licence Driver",
                phoneNumber = "0825559903",
                licenceNumber = "B-EXP-9903",
                licenceCode = "B",
                licenceExpiryEpochDay = today - 2L,
                driverStatus = DriverStatus.ACTIVE
            )
        ) as FleetActionResult.Success).recordId!!

        // Technician cannot assign vehicles
        assertTrue(
            fleetRepository.assignVehicle(
                technician,
                AssignVehicleInput(vehicleAId, validDriverId, dept.departmentId, "Field check", today + 1L, 30_000L)
            ) is FleetActionResult.Failure
        )

        // Driver with expired licence cannot be assigned
        assertTrue(
            fleetRepository.assignVehicle(
                fleetOfficer,
                AssignVehicleInput(vehicleAId, expiredDriverId, dept.departmentId, "Field check", today + 1L, 30_000L)
            ) is FleetActionResult.Failure
        )

        // Backwards start mileage rejected
        assertTrue(
            fleetRepository.assignVehicle(
                fleetOfficer,
                AssignVehicleInput(vehicleAId, validDriverId, dept.departmentId, "Water meter inspection", today + 1L, 29_950L)
            ) is FleetActionResult.Failure
        )

        // Valid assignment succeeds
        val assignRes = fleetRepository.assignVehicle(
            fleetOfficer,
            AssignVehicleInput(vehicleAId, validDriverId, dept.departmentId, "Water meter inspection", today + 2L, 30_000L)
        )
        assertTrue(assignRes is FleetActionResult.Success)
        val assignmentId = (assignRes as FleetActionResult.Success).recordId!!

        // Conflicting assignment on already-assigned vehicle A fails
        assertTrue(
            fleetRepository.assignVehicle(
                fleetOfficer,
                AssignVehicleInput(vehicleAId, secondDriverId, dept.departmentId, "Double booking", today + 1L, 30_000L)
            ) is FleetActionResult.Failure
        )

        // Conflicting assignment for already-assigned driver on vehicle B fails
        assertTrue(
            fleetRepository.assignVehicle(
                fleetOfficer,
                AssignVehicleInput(vehicleBId, validDriverId, dept.departmentId, "Second vehicle for same driver", today + 1L, 10_000L)
            ) is FleetActionResult.Failure
        )

        // Trip logging validates mileage & updates vehicle odometer
        assertTrue(
            fleetRepository.recordTrip(
                technician,
                RecordTripInput(
                    vehicleId = vehicleAId,
                    driverId = validDriverId,
                    assignmentId = assignmentId,
                    purpose = "Invalid trip",
                    originLocation = "Depot",
                    destinationLocation = "Ward 2",
                    startMileageKm = 30_000L,
                    endMileageKm = 30_000L
                )
            ) is FleetActionResult.Failure
        )

        val validTrip = fleetRepository.recordTrip(
            technician,
            RecordTripInput(
                vehicleId = vehicleAId,
                driverId = validDriverId,
                assignmentId = assignmentId,
                purpose = "Ward 2 reservoir valve check",
                originLocation = "Civic Depot",
                destinationLocation = "Ward 2 Reservoir",
                startMileageKm = 30_000L,
                endMileageKm = 30_140L
            )
        )
        assertTrue(validTrip is FleetActionResult.Success)

        // Return with end mileage lower than current vehicle odometer (30,140 km) fails
        assertTrue(
            fleetRepository.returnVehicle(
                fleetOfficer,
                ReturnVehicleInput(
                    assignmentId = assignmentId,
                    endMileageKm = 30_100L,
                    conditionRating = VehicleConditionRating.GOOD
                )
            ) is FleetActionResult.Failure
        )

        // Valid return succeeds and resets vehicle to AVAILABLE
        val returnRes = fleetRepository.returnVehicle(
            fleetOfficer,
            ReturnVehicleInput(
                assignmentId = assignmentId,
                endMileageKm = 30_180L,
                conditionRating = VehicleConditionRating.GOOD,
                returnConditionNotes = "Clean interior, no defects"
            )
        )
        assertTrue(returnRes is FleetActionResult.Success)

        val detailAfterReturn = fleetRepository.observeVehicleDetail(vehicleAId).first()
        assertNotNull(detailAfterReturn)
        assertEquals(VehicleOperationalStatus.AVAILABLE, detailAfterReturn?.summary?.operationalStatus)
        assertNull(detailAfterReturn?.summary?.assignedDriverId)
        assertNull(detailAfterReturn?.activeAssignment)
        assertEquals(30_180L, detailAfterReturn?.summary?.currentMileageKm)
        assertEquals(AssignmentStatus.RETURNED, detailAfterReturn?.assignments?.first()?.assignmentStatus)
    }

    @Test
    fun serviceRemindersMaintenanceFuelAndReports_enforceValidationAndSufficientDataRules() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Sindi", "Ngwenya", "sindi.rep@citizen.org", "0821114444", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val fleetOfficer = (authRepository.provisionLocalDemoAccount(
            "Derrick", "Naidoo", "fleet.rep@msmp.gov", "0113004020", "FleetPass1!",
            UserRoleType.FLEET_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val auditor = (authRepository.provisionLocalDemoAccount(
            "Precious", "Baloyi", "audit.rep@msmp.gov", "0113004021", "AuditPass1!",
            UserRoleType.AUDITOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val dept = fleetRepository.observeActiveDepartments().first().first()
        val today = LocalDate.now().toEpochDay()

        // Register a vehicle initially overdue for service (nextServiceDueDateEpochDay <= today)
        val vehicleId = (fleetRepository.registerVehicle(
            fleetOfficer,
            RegisterVehicleInput(
                fleetNumber = "FLT-SVC-TEST-1",
                registrationNumber = "MP-SV-701GP",
                vehicleType = VehicleType.TRUCK,
                make = "Hino",
                model = "300 Series 815",
                modelYear = 2022,
                departmentId = dept.departmentId,
                currentMileageKm = 60_000L,
                fuelType = FuelType.DIESEL,
                tankCapacityLitres = 100.0,
                licenceExpiryEpochDay = today + 10L, // Expiring within 30 days
                insuranceExpiryEpochDay = today + 180L,
                nextServiceDueDateEpochDay = today - 3L,
                nextServiceDueMileageKm = 59_500L
            )
        ) as FleetActionResult.Success).recordId!!

        assertTrue(fleetRepository.observeVehicleDetail(vehicleId).first()!!.summary.isServiceOverdue)

        // Invalid next service date/mileage rejected
        assertTrue(
            fleetRepository.recordService(
                fleetOfficer,
                RecordVehicleServiceInput(
                    vehicleId = vehicleId,
                    serviceType = VehicleServiceType.SCHEDULED_MAJOR,
                    serviceDateEpochDay = today,
                    serviceMileageKm = 60_100L,
                    providerName = "Municipal Central Workshop",
                    costCents = 650_000L,
                    downtimeDays = 1,
                    nextServiceDateEpochDay = today, // Must be after serviceDateEpochDay
                    nextServiceMileageKm = 75_100L
                )
            ) is FleetActionResult.Failure
        )

        // Valid service clears overdue reminder and updates next due threshold
        val svcRes = fleetRepository.recordService(
            fleetOfficer,
            RecordVehicleServiceInput(
                vehicleId = vehicleId,
                serviceType = VehicleServiceType.SCHEDULED_MAJOR,
                serviceDateEpochDay = today,
                serviceMileageKm = 60_100L,
                providerName = "Municipal Central Workshop",
                costCents = 650_000L,
                downtimeDays = 1,
                nextServiceDateEpochDay = today + 180L,
                nextServiceMileageKm = 75_100L
            )
        )
        assertTrue(svcRes is FleetActionResult.Success)
        val afterService = fleetRepository.observeVehicleDetail(vehicleId).first()!!
        assertFalse(afterService.summary.isServiceOverdue)
        assertEquals(60_100L, afterService.summary.currentMileageKm)

        // Open workshop repair -> vehicle moves to IN_MAINTENANCE, then complete -> AVAILABLE
        val maintStart = fleetRepository.recordMaintenance(
            fleetOfficer,
            RecordVehicleMaintenanceInput(
                vehicleId = vehicleId,
                maintenanceType = VehicleMaintenanceType.TYRE_REPLACEMENT,
                issueSummary = "Rear axle tyre wear beyond legal tread",
                workPerformed = "Stripped rear dual wheel assembly.",
                providerName = "Civic Tyre & Axle Centre",
                costCents = 900_000L,
                odometerMileageKm = 60_100L,
                startedDateEpochDay = today,
                completedDateEpochDay = null,
                downtimeDays = 1,
                markVehicleInMaintenance = true
            )
        )
        assertTrue(maintStart is FleetActionResult.Success)
        val maintenanceId = (maintStart as FleetActionResult.Success).recordId!!
        assertEquals(
            VehicleOperationalStatus.IN_MAINTENANCE,
            fleetRepository.observeVehicleDetail(vehicleId).first()!!.summary.operationalStatus
        )

        val maintDone = fleetRepository.completeMaintenance(
            fleetOfficer,
            CompleteVehicleMaintenanceInput(
                maintenanceId = maintenanceId,
                workPerformed = "Fitted 4 new rear tyres and completed alignment.",
                finalCostCents = 980_000L,
                completedDateEpochDay = today + 1L,
                downtimeDays = 2,
                updatedCondition = VehicleConditionRating.GOOD
            )
        )
        assertTrue(maintDone is FleetActionResult.Success)
        val afterMaint = fleetRepository.observeVehicleDetail(vehicleId).first()!!
        assertEquals(VehicleOperationalStatus.AVAILABLE, afterMaint.summary.operationalStatus)
        assertEquals(VehicleMaintenanceStatus.COMPLETED, afterMaint.maintenanceRecords.first().maintenanceStatus)
        assertEquals(1_630_000L, afterMaint.totalMaintenanceAndServiceCostCents)
        assertEquals(3, afterMaint.totalDowntimeDays)

        // Fuel validation: <= 0 litres, > tank capacity * 1.15, and backwards odometer rejected
        assertTrue(
            fleetRepository.recordFuelTransaction(
                fleetOfficer,
                RecordFuelTransactionInput(vehicleId, null, "RCPT-BAD-0", FuelType.DIESEL, 0.0, 0L, 60_100L, "Depot Pump", today)
            ) is FleetActionResult.Failure
        )
        assertTrue(
            fleetRepository.recordFuelTransaction(
                fleetOfficer,
                RecordFuelTransactionInput(vehicleId, null, "RCPT-BAD-CAP", FuelType.DIESEL, 130.0, 299_000L, 60_100L, "Depot Pump", today)
            ) is FleetActionResult.Failure
        )
        assertTrue(
            fleetRepository.recordFuelTransaction(
                fleetOfficer,
                RecordFuelTransactionInput(vehicleId, null, "RCPT-BAD-ODO", FuelType.DIESEL, 60.0, 138_000L, 59_900L, "Depot Pump", today)
            ) is FleetActionResult.Failure
        )

        // First fuel entry: recorded but consumption summary reports insufficient data
        val fuel1 = fleetRepository.recordFuelTransaction(
            fleetOfficer,
            RecordFuelTransactionInput(vehicleId, null, "RCPT-OK-1", FuelType.DIESEL, 70.0, 161_000L, 60_100L, "Depot Pump A", today)
        )
        assertTrue(fuel1 is FleetActionResult.Success)
        val afterFuel1 = fleetRepository.observeVehicleDetail(vehicleId).first()!!
        assertFalse(afterFuel1.fuelConsumptionSummary.hasSufficientData)
        assertNull(afterFuel1.fuelConsumptionSummary.litresPer100Km)

        // Second fuel entry 500 km later using 60 L -> 12.0 L/100km
        val fuel2 = fleetRepository.recordFuelTransaction(
            fleetOfficer,
            RecordFuelTransactionInput(vehicleId, null, "RCPT-OK-2", FuelType.DIESEL, 60.0, 138_000L, 60_600L, "Depot Pump A", today + 2L)
        )
        assertTrue(fuel2 is FleetActionResult.Success)
        val afterFuel2 = fleetRepository.observeVehicleDetail(vehicleId).first()!!
        assertTrue(afterFuel2.fuelConsumptionSummary.hasSufficientData)
        assertEquals(500L, afterFuel2.fuelConsumptionSummary.coveredDistanceKm)
        assertEquals(12.0, afterFuel2.fuelConsumptionSummary.litresPer100Km!!, 0.001)

        // Dashboard and Reports reflect Room totals & enforce role restrictions
        val citizenDashboard = fleetRepository.observeFleetDashboard(citizen).first()
        assertEquals(0, citizenDashboard.totalVehicles)
        assertNull(fleetRepository.observeFleetReports(citizen).first())

        val officerDashboard = fleetRepository.observeFleetDashboard(fleetOfficer).first()
        assertTrue(officerDashboard.totalVehicles >= 5)
        assertTrue(officerDashboard.expiryAlertsContainsVehicle(vehicleId))

        val auditorReport = fleetRepository.observeFleetReports(auditor).first()
        assertNotNull(auditorReport)
        val vehicleUtil = auditorReport!!.vehicleUtilisation.first { it.vehicleId == vehicleId }
        assertEquals(1_630_000L, vehicleUtil.totalMaintenanceAndServiceCostCents)
        assertEquals(3, vehicleUtil.totalDowntimeDays)
        assertTrue(vehicleUtil.fuelConsumption.hasSufficientData)
        assertEquals(12.0, vehicleUtil.fuelConsumption.litresPer100Km!!, 0.001)
    }

    private fun com.municipal.msmp.domain.model.FleetDashboardSummary.expiryAlertsContainsVehicle(
        vehicleId: Long
    ): Boolean = expiryAndServiceAlerts.any { it.vehicleId == vehicleId }
}
