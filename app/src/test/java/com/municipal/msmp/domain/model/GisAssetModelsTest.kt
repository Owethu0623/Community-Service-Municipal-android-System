package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GisAssetModelsTest {

    private fun testUser(
        userId: Long,
        role: UserRoleType,
        accountStatus: AccountStatus = AccountStatus.ACTIVE
    ): AuthenticatedUser = AuthenticatedUser(
        userId = userId,
        email = "user$userId@msmp.local",
        firstName = "Test",
        lastName = "User$userId",
        fullName = "Test User$userId",
        phoneNumber = "082000000$userId",
        nationalIdNumber = null,
        accountStatus = accountStatus,
        roles = listOf(role),
        primaryRole = role,
        createdAtEpochMillis = 1_700_000_000_000L
    )

    @Test
    fun enums_coverRequiredAssetCategoriesMapLayersAndStatuses() {
        assertEquals(9, AssetCategoryCode.entries.size)
        assertEquals(9, MapLayerType.entries.size)
        assertEquals(6, AssetConditionRating.entries.size)
        assertEquals(5, AssetOperationalStatus.entries.size)
        assertTrue(AssetConditionRating.POOR.isDamagedOrCritical)
        assertTrue(AssetConditionRating.CRITICAL.isDamagedOrCritical)
        assertTrue(AssetConditionRating.DAMAGED.isDamagedOrCritical)
        assertFalse(AssetConditionRating.GOOD.isDamagedOrCritical)
        assertEquals(AssetCategoryCode.STREETLIGHTS, AssetCategoryCode.fromCode("streetlights"))
        assertEquals(MapLayerType.WATER_INFRASTRUCTURE, MapLayerType.fromCode("WATER_INFRASTRUCTURE"))
    }

    @Test
    fun rbacPolicy_enforcesStaffAccessAuditorReadOnlyAndCitizenIsolation() {
        val citizen = testUser(1L, UserRoleType.CITIZEN)
        val candidate = testUser(2L, UserRoleType.CANDIDATE)
        val admin = testUser(3L, UserRoleType.ADMINISTRATOR)
        val manager = testUser(4L, UserRoleType.DEPARTMENT_MANAGER)
        val supervisor = testUser(5L, UserRoleType.SUPERVISOR)
        val technician = testUser(6L, UserRoleType.TECHNICIAN)
        val auditor = testUser(7L, UserRoleType.AUDITOR)
        val suspendedAdmin = testUser(8L, UserRoleType.ADMINISTRATOR, AccountStatus.SUSPENDED)

        assertFalse(GisAssetPolicy.canAccessStaffAssetRegister(citizen))
        assertFalse(GisAssetPolicy.canAccessStaffAssetRegister(candidate))
        assertFalse(GisAssetPolicy.canManageAssets(citizen))
        assertFalse(GisAssetPolicy.canViewMaintenanceMapPins(citizen))
        assertFalse(GisAssetPolicy.canViewReports(citizen))

        assertTrue(GisAssetPolicy.canAccessStaffAssetRegister(technician))
        assertFalse(GisAssetPolicy.canManageAssets(technician))
        assertTrue(GisAssetPolicy.canInspectOrReportDamage(technician))
        assertTrue(GisAssetPolicy.canRecordOrLinkMaintenance(technician))

        assertTrue(GisAssetPolicy.canManageAssets(admin))
        assertTrue(GisAssetPolicy.canManageAssets(manager))
        assertTrue(GisAssetPolicy.canManageAssets(supervisor))
        assertTrue(GisAssetPolicy.canViewReports(admin))

        // Auditor can view register & reports read-only, cannot mutate
        assertTrue(GisAssetPolicy.canAccessStaffAssetRegister(auditor))
        assertTrue(GisAssetPolicy.canViewReports(auditor))
        assertFalse(GisAssetPolicy.canManageAssets(auditor))
        assertFalse(GisAssetPolicy.canInspectOrReportDamage(auditor))
        assertFalse(GisAssetPolicy.canRecordOrLinkMaintenance(auditor))

        // Suspended employee denied everything
        assertFalse(GisAssetPolicy.canAccessStaffAssetRegister(suspendedAdmin))
        assertFalse(GisAssetPolicy.canManageAssets(suspendedAdmin))
        assertFalse(GisAssetPolicy.canViewReports(suspendedAdmin))
    }

    @Test
    fun locationValidationAndCoordinates_makeGpsOptionalAndEnforceBounds() {
        val manualOnly = LocationEntryInput(
            wardName = "Ward 1",
            suburbName = "Civic Central",
            streetAddress = "10 Civic Way",
            landmark = "Opposite Town Hall",
            locationDescription = "North-east corner pavement kiosk",
            latitude = null,
            longitude = null,
            locationSource = LocationCaptureSource.MANUAL
        )
        assertNull(GisAssetPolicy.validateLocationInput(manualOnly))

        val halfCoords = manualOnly.copy(latitude = -26.2041, longitude = null)
        assertNotNull(GisAssetPolicy.validateLocationInput(halfCoords))

        val outOfBoundsLat = manualOnly.copy(latitude = -95.0, longitude = 28.0)
        assertNotNull(GisAssetPolicy.validateLocationInput(outOfBoundsLat))

        val outOfBoundsLon = manualOnly.copy(latitude = -26.2, longitude = 185.0)
        assertNotNull(GisAssetPolicy.validateLocationInput(outOfBoundsLon))

        val validWithGps = manualOnly.copy(
            latitude = -26.2041,
            longitude = 28.0473,
            locationSource = LocationCaptureSource.MANUAL_WITH_GPS
        )
        assertNull(GisAssetPolicy.validateLocationInput(validWithGps))

        val blankParsed = GisAssetPolicy.parseCoordinatePair("", "")
        assertTrue(blankParsed.isSuccess)
        assertEquals(null to null, blankParsed.getOrThrow())

        val validParsed = GisAssetPolicy.parseCoordinatePair("-26.2041", "28.0473")
        assertTrue(validParsed.isSuccess)
        assertEquals("-26.20410, 28.04730", GisAssetPolicy.formatCoordinates(-26.2041, 28.0473))

        assertTrue(GisAssetPolicy.parseCoordinatePair("-26.2041", "").isFailure)
        assertTrue(GisAssetPolicy.parseCoordinatePair("abc", "28.0").isFailure)
    }
}
