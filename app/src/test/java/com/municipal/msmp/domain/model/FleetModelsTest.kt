package com.municipal.msmp.domain.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FleetModelsTest {

    private fun testUser(
        userId: Long,
        role: UserRoleType,
        accountStatus: AccountStatus = AccountStatus.ACTIVE
    ): AuthenticatedUser = AuthenticatedUser(
        userId = userId,
        email = "user$userId@msmp.local",
        firstName = "Fleet",
        lastName = "User$userId",
        fullName = "Fleet User$userId",
        phoneNumber = "082000000$userId",
        nationalIdNumber = null,
        accountStatus = accountStatus,
        roles = listOf(role),
        primaryRole = role,
        createdAtEpochMillis = 1_700_000_000_000L
    )

    private fun fuelItem(
        id: Long,
        epochDay: Long,
        odometerKm: Long,
        litres: Double,
        costCents: Long
    ): FuelTransactionItem = FuelTransactionItem(
        fuelTransactionId = id,
        vehicleId = 1L,
        fleetNumber = "FLT-TEST-001",
        driverId = 1L,
        driverName = "Test Driver",
        receiptReference = "RCPT-$id",
        fuelType = FuelType.DIESEL,
        quantityLitres = litres,
        costCents = costCents,
        odometerMileageKm = odometerKm,
        stationName = "Civic Municipal Depot",
        transactionDateEpochDay = epochDay,
        isFullTank = true,
        notes = null,
        recordedByName = "Fleet Officer"
    )

    @Test
    fun enums_coverRequiredVehicleTypesStatusesAndCodeLookups() {
        assertEquals(11, VehicleType.entries.size)
        assertEquals(6, FuelType.entries.size)
        assertEquals(5, VehicleConditionRating.entries.size)
        assertEquals(5, VehicleOperationalStatus.entries.size)
        assertEquals(4, DriverStatus.entries.size)
        assertEquals(3, AssignmentStatus.entries.size)
        assertEquals(3, TripStatus.entries.size)
        assertEquals(7, VehicleMaintenanceType.entries.size)
        assertEquals(3, VehicleMaintenanceStatus.entries.size)
        assertEquals(5, VehicleServiceType.entries.size)
        assertEquals(8, VehicleDocumentType.entries.size)

        assertEquals(VehicleType.VACUUM_TANKER, VehicleType.fromCode("vacuum_tanker"))
        assertEquals(VehicleType.OTHER, VehicleType.fromCode("unknown_type"))
        assertEquals(FuelType.ELECTRIC, FuelType.fromCode("ELECTRIC"))
        assertEquals(VehicleOperationalStatus.IN_MAINTENANCE, VehicleOperationalStatus.fromCode("in_maintenance"))
        assertEquals(DriverStatus.LICENCE_EXPIRED, DriverStatus.fromCode("licence_expired"))
    }

    @Test
    fun fleetPolicy_enforcesRoleRestrictionsAndActiveAccountStatus() {
        val citizen = testUser(1L, UserRoleType.CITIZEN)
        val candidate = testUser(2L, UserRoleType.CANDIDATE)
        val fleetOfficer = testUser(3L, UserRoleType.FLEET_OFFICER)
        val admin = testUser(4L, UserRoleType.ADMINISTRATOR)
        val supervisor = testUser(5L, UserRoleType.SUPERVISOR)
        val deptManager = testUser(6L, UserRoleType.DEPARTMENT_MANAGER)
        val technician = testUser(7L, UserRoleType.TECHNICIAN)
        val auditor = testUser(8L, UserRoleType.AUDITOR)
        val finance = testUser(9L, UserRoleType.FINANCE_OFFICER)
        val compliance = testUser(10L, UserRoleType.COMPLIANCE_OFFICER)
        val suspendedOfficer = testUser(11L, UserRoleType.FLEET_OFFICER, AccountStatus.SUSPENDED)

        // Citizens, candidates, null, and suspended users have zero fleet access
        assertFalse(FleetPolicy.canAccessFleet(null))
        assertFalse(FleetPolicy.canAccessFleet(citizen))
        assertFalse(FleetPolicy.canAccessFleet(candidate))
        assertFalse(FleetPolicy.canManageVehicleRegister(citizen))
        assertFalse(FleetPolicy.canManageAssignments(citizen))
        assertFalse(FleetPolicy.canLogTripsAndFuel(citizen))
        assertFalse(FleetPolicy.canManageMaintenanceAndService(citizen))
        assertFalse(FleetPolicy.canViewFleetReports(citizen))
        assertFalse(FleetPolicy.canAccessFleet(suspendedOfficer))
        assertFalse(FleetPolicy.canManageVehicleRegister(suspendedOfficer))
        assertFalse(FleetPolicy.canManageAssignments(suspendedOfficer))

        // Fleet officers, admins, supervisors, and department managers have full operational control
        listOf(fleetOfficer, admin, supervisor, deptManager).forEach { user ->
            assertTrue(FleetPolicy.canAccessFleet(user))
            assertTrue(FleetPolicy.canManageVehicleRegister(user))
            assertTrue(FleetPolicy.canManageAssignments(user))
            assertTrue(FleetPolicy.canLogTripsAndFuel(user))
            assertTrue(FleetPolicy.canManageMaintenanceAndService(user))
            assertTrue(FleetPolicy.canViewFleetReports(user))
        }

        // Technicians can log trips/fuel and workshop repairs/services, but cannot register vehicles, assign, or view reports
        assertTrue(FleetPolicy.canAccessFleet(technician))
        assertFalse(FleetPolicy.canManageVehicleRegister(technician))
        assertFalse(FleetPolicy.canManageAssignments(technician))
        assertTrue(FleetPolicy.canLogTripsAndFuel(technician))
        assertTrue(FleetPolicy.canManageMaintenanceAndService(technician))
        assertFalse(FleetPolicy.canViewFleetReports(technician))

        // Auditors, Finance, Compliance can view fleet & reports read-only, never mutate
        listOf(auditor, finance, compliance).forEach { user ->
            assertTrue(FleetPolicy.canAccessFleet(user))
            assertTrue(FleetPolicy.canViewFleetReports(user))
            assertFalse(FleetPolicy.canManageVehicleRegister(user))
            assertFalse(FleetPolicy.canManageAssignments(user))
            assertFalse(FleetPolicy.canLogTripsAndFuel(user))
            assertFalse(FleetPolicy.canManageMaintenanceAndService(user))
        }
    }

    @Test
    fun serviceRemindersAndExpiryWindows_detectOverdueAndThirtyDayThresholds() {
        val today = 20_000L

        assertTrue(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = today, nextServiceDueMileageKm = 50_000L, currentMileageKm = 40_000L, todayEpochDay = today))
        assertTrue(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = today - 5L, nextServiceDueMileageKm = 50_000L, currentMileageKm = 40_000L, todayEpochDay = today))
        assertTrue(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = today + 30L, nextServiceDueMileageKm = 50_000L, currentMileageKm = 50_000L, todayEpochDay = today))
        assertTrue(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = null, nextServiceDueMileageKm = 50_000L, currentMileageKm = 50_500L, todayEpochDay = today))
        assertFalse(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = today + 1L, nextServiceDueMileageKm = 50_000L, currentMileageKm = 49_999L, todayEpochDay = today))
        assertFalse(FleetPolicy.isServiceOverdue(nextServiceDueDateEpochDay = null, nextServiceDueMileageKm = null, currentMileageKm = 49_999L, todayEpochDay = today))

        assertTrue(FleetPolicy.isExpiringSoonOrExpired(today - 1L, today))
        assertTrue(FleetPolicy.isExpiringSoonOrExpired(today, today))
        assertTrue(FleetPolicy.isExpiringSoonOrExpired(today + 30L, today))
        assertFalse(FleetPolicy.isExpiringSoonOrExpired(today + 31L, today))
        assertFalse(FleetPolicy.isExpiringSoonOrExpired(null, today))
        assertEquals(15L, FleetPolicy.daysUntilExpiry(today + 15L, today))
        assertEquals(LocalDate.of(2026, 6, 15).toEpochDay(), FleetPolicy.parseIsoDateEpochDay(" 2026-06-15 "))
        assertNull(FleetPolicy.parseIsoDateEpochDay("not-a-date"))
    }

    @Test
    fun computeFuelConsumption_reportsInsufficientDataUnlessChronologicalDistanceAndLitresExist() {
        val empty = FleetPolicy.computeFuelConsumption(emptyList())
        assertFalse(empty.hasSufficientData)
        assertNull(empty.litresPer100Km)
        assertNull(empty.costPerKmCents)
        assertEquals("Insufficient data", FleetPolicy.formatConsumptionRate(empty.litresPer100Km))

        val single = FleetPolicy.computeFuelConsumption(
            listOf(fuelItem(1L, 20_000L, 10_000L, 50.0, 115_000L))
        )
        assertFalse(single.hasSufficientData)
        assertEquals(1, single.transactionCount)
        assertEquals(50.0, single.totalLitres, 0.001)
        assertNull(single.litresPer100Km)

        val zeroProgression = FleetPolicy.computeFuelConsumption(
            listOf(
                fuelItem(1L, 20_000L, 10_000L, 50.0, 115_000L),
                fuelItem(2L, 20_005L, 10_000L, 20.0, 46_000L)
            )
        )
        assertFalse(zeroProgression.hasSufficientData)
        assertNull(zeroProgression.litresPer100Km)

        // Pass transactions out of chronological order; sorted baseline = 10,000 km, refills = 45L + 55L = 100L over 1,000 km -> 10.0 L/100km
        val sufficient = FleetPolicy.computeFuelConsumption(
            listOf(
                fuelItem(3L, 20_014L, 11_000L, 55.0, 132_000L),
                fuelItem(1L, 20_000L, 10_000L, 60.0, 144_000L),
                fuelItem(2L, 20_007L, 10_450L, 45.0, 108_000L)
            )
        )
        assertTrue(sufficient.hasSufficientData)
        assertEquals(3, sufficient.transactionCount)
        assertEquals(160.0, sufficient.totalLitres, 0.001)
        assertEquals(384_000L, sufficient.totalCostCents)
        assertEquals(1_000L, sufficient.coveredDistanceKm)
        assertNotNull(sufficient.litresPer100Km)
        assertEquals(10.0, sufficient.litresPer100Km!!, 0.001)
        assertEquals(240L, sufficient.costPerKmCents)
        assertEquals("10.0 L/100km", FleetPolicy.formatConsumptionRate(sufficient.litresPer100Km))
    }
}
