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
import com.municipal.msmp.domain.model.AssetConditionRating
import com.municipal.msmp.domain.model.AssetMaintenanceType
import com.municipal.msmp.domain.model.AssetOperationalStatus
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.GisAssetActionResult
import com.municipal.msmp.domain.model.InspectionType
import com.municipal.msmp.domain.model.LocationCaptureSource
import com.municipal.msmp.domain.model.LocationEntryInput
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.MapPinEntityType
import com.municipal.msmp.domain.model.RecordAssetInspectionInput
import com.municipal.msmp.domain.model.RecordAssetMaintenanceInput
import com.municipal.msmp.domain.model.RegisterAssetInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReportAssetDamageInput
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.model.UpdateAssetInput
import com.municipal.msmp.domain.model.UserRoleType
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
class GisAssetRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var maintenanceRepository: MaintenanceRepositoryImpl
    private lateinit var gisAssetRepository: GisAssetRepositoryImpl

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
        maintenanceRepository = MaintenanceRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = AttachmentStorageManager(context)
        )
        gisAssetRepository = GisAssetRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration10To11_preservesUsersAndCreatesAllBatch12Tables() {
        val dbName = "msmp_migration_10_11_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(10) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Sipho Nkosi', 'Sipho', 'Nkosi', 'sipho@citizen.org', '0825550001', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_10_11.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("sipho@citizen.org", c.getString(0))
        }

        val expectedTables = listOf(
            "municipal_wards",
            "municipal_suburbs",
            "geographic_references",
            "asset_categories",
            "municipal_assets",
            "asset_locations",
            "asset_inspections",
            "asset_condition_history",
            "asset_maintenance_history"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_10_11", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun assetRegisterManualAndOptionalGps_inspectionDamageAndRbacChecks() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Buhle", "Zuma", "buhle@citizen.org", "0821112222", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val admin = (authRepository.provisionLocalDemoAccount(
            "Dumisani", "Mthembu", "admin.gis@msmp.gov", "0113001001", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Kabelo", "Modise", "tech.gis@msmp.gov", "0113001002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val auditor = (authRepository.provisionLocalDemoAccount(
            "Reneilwe", "Pule", "audit.gis@msmp.gov", "0113001003", "AuditPass1!",
            UserRoleType.AUDITOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val categories = gisAssetRepository.observeAssetCategories().first()
        val departments = gisAssetRepository.observeActiveDepartments().first()
        val wards = gisAssetRepository.observeWards().first()
        val suburbs = gisAssetRepository.observeSuburbs().first()
        assertTrue(categories.size >= 9)
        assertTrue(wards.size >= 12)
        assertTrue(suburbs.size >= 12)

        val ward1 = wards.first()
        val suburb1 = suburbs.first { it.wardId == ward1.wardId }

        // Citizen and Auditor cannot register assets
        val citizenAttempt = gisAssetRepository.registerAsset(
            actor = citizen,
            input = RegisterAssetInput(
                assetNumber = "AST-CIT-001",
                name = "Unauthorized Pole",
                description = "Attempted by citizen",
                categoryId = categories.first().categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.now().toEpochDay(),
                location = LocationEntryInput(
                    wardId = ward1.wardId,
                    suburbId = suburb1.suburbId,
                    wardName = ward1.wardName,
                    suburbName = suburb1.suburbName,
                    streetAddress = "5 Civic Street",
                    locationDescription = "Outside hall",
                    latitude = null,
                    longitude = null,
                    locationSource = LocationCaptureSource.MANUAL
                )
            )
        )
        assertTrue(citizenAttempt is GisAssetActionResult.Failure)

        val auditorAttempt = gisAssetRepository.registerAsset(
            actor = auditor,
            input = RegisterAssetInput(
                assetNumber = "AST-AUD-001",
                name = "Unauthorized Auditor Asset",
                description = "Auditors are read-only",
                categoryId = categories.first().categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.now().toEpochDay(),
                location = LocationEntryInput(
                    wardId = ward1.wardId,
                    suburbId = suburb1.suburbId,
                    wardName = ward1.wardName,
                    suburbName = suburb1.suburbName,
                    streetAddress = "5 Civic Street",
                    locationDescription = "Outside hall",
                    latitude = null,
                    longitude = null,
                    locationSource = LocationCaptureSource.MANUAL
                )
            )
        )
        assertTrue(auditorAttempt is GisAssetActionResult.Failure)

        // Register asset with MANUAL location only (GPS optional = null)
        val createResult = gisAssetRepository.registerAsset(
            actor = admin,
            input = RegisterAssetInput(
                assetNumber = "AST-TEST-101",
                name = "Westpark Booster Pump Station",
                description = "Primary potable water booster pump unit with dual manifold.",
                categoryId = categories.first { it.categoryCode.code == "WATER_PIPES" }.categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.of(2023, 5, 10).toEpochDay(),
                estimatedUsefulLifeYears = 20,
                conditionRating = AssetConditionRating.GOOD,
                operationalStatus = AssetOperationalStatus.OPERATIONAL,
                location = LocationEntryInput(
                    wardId = ward1.wardId,
                    suburbId = suburb1.suburbId,
                    wardName = ward1.wardName,
                    suburbName = suburb1.suburbName,
                    streetAddress = "18 Reservoir Avenue",
                    landmark = "Next to Westpark Water Tower",
                    locationDescription = "Secured municipal pump enclosure on west verge",
                    latitude = null,
                    longitude = null,
                    locationSource = LocationCaptureSource.MANUAL,
                    gisParcelCode = "ERF-TEST-101"
                )
            )
        )
        assertTrue(createResult is GisAssetActionResult.Success)
        val assetId = (createResult as GisAssetActionResult.Success).assetId!!

        // Duplicate custom asset number rejected
        val duplicateResult = gisAssetRepository.registerAsset(
            actor = admin,
            input = RegisterAssetInput(
                assetNumber = "AST-TEST-101",
                name = "Duplicate Asset Number",
                description = "Should fail due to unique constraint check",
                categoryId = categories.first().categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.now().toEpochDay(),
                location = LocationEntryInput(
                    wardName = ward1.wardName,
                    suburbName = suburb1.suburbName,
                    streetAddress = "19 Reservoir Avenue",
                    locationDescription = "East verge"
                )
            )
        )
        assertTrue(duplicateResult is GisAssetActionResult.Failure)

        // Update asset to add optional GPS coordinates
        val updateResult = gisAssetRepository.updateAsset(
            actor = admin,
            input = UpdateAssetInput(
                assetId = assetId,
                name = "Westpark Booster Pump Station A",
                description = "Primary potable water booster pump unit with telemetry.",
                categoryId = categories.first { it.categoryCode.code == "WATER_PIPES" }.categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.of(2023, 5, 10).toEpochDay(),
                estimatedUsefulLifeYears = 25,
                conditionRating = AssetConditionRating.GOOD,
                operationalStatus = AssetOperationalStatus.OPERATIONAL,
                updateReason = "Added field GPS coordinates",
                location = LocationEntryInput(
                    wardId = ward1.wardId,
                    suburbId = suburb1.suburbId,
                    wardName = ward1.wardName,
                    suburbName = suburb1.suburbName,
                    streetAddress = "18 Reservoir Avenue",
                    landmark = "Next to Westpark Water Tower",
                    locationDescription = "Secured municipal pump enclosure on west verge",
                    latitude = -26.20512,
                    longitude = 28.04195,
                    locationSource = LocationCaptureSource.MANUAL_WITH_GPS,
                    gisParcelCode = "ERF-TEST-101"
                )
            )
        )
        assertTrue(updateResult is GisAssetActionResult.Success)

        // Technician records an inspection & reports damage
        val inspectionResult = gisAssetRepository.recordInspection(
            actor = technician,
            input = RecordAssetInspectionInput(
                assetId = assetId,
                inspectionType = InspectionType.ROUTINE,
                recordedCondition = AssetConditionRating.FAIR,
                recordedOperationalStatus = AssetOperationalStatus.OPERATIONAL,
                damageReported = false,
                findingsSummary = "Minor flange weeping noticed during routine pressure check.",
                recommendedAction = "Replace flange gasket at next scheduled service.",
                latitudeAtInspection = -26.20513,
                longitudeAtInspection = 28.04196
            )
        )
        assertTrue(inspectionResult is GisAssetActionResult.Success)

        val damageResult = gisAssetRepository.reportDamage(
            actor = technician,
            input = ReportAssetDamageInput(
                assetId = assetId,
                severityCondition = AssetConditionRating.DAMAGED,
                newOperationalStatus = AssetOperationalStatus.MAINTENANCE_REQUIRED,
                damageSummary = "Pump discharge valve housing cracked following overnight surge.",
                recommendedAction = "Isolate line B and dispatch mechanical repair crew."
            )
        )
        assertTrue(damageResult is GisAssetActionResult.Success)

        val detail = gisAssetRepository.observeAssetDetail(assetId).first()
        assertNotNull(detail)
        assertEquals(AssetConditionRating.DAMAGED, detail?.conditionRating)
        assertEquals(AssetOperationalStatus.MAINTENANCE_REQUIRED, detail?.operationalStatus)
        assertTrue(detail?.isDamaged == true)
        assertEquals(-26.20512, detail?.location?.latitude ?: 0.0, 0.0001)
        assertEquals(LocationCaptureSource.MANUAL_WITH_GPS, detail?.location?.locationSource)
        assertEquals(2, detail?.inspections?.size)
        // Initial creation + update + inspection + damage report = 4 condition history entries
        assertEquals(4, detail?.conditionHistory?.size)
    }

    @Test
    fun linkingMaintenanceRequest_avoidsDuplicatesAndReportsCalculateFromRoom() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Thandi", "Moyo", "thandi@citizen.org", "0824445555", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val admin = (authRepository.provisionLocalDemoAccount(
            "Lerato", "Ngcobo", "admin.reports@msmp.gov", "0114002001", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val maintCategories = maintenanceRepository.getActiveCategories()
        val wards = gisAssetRepository.observeWards().first()
        val suburbs = gisAssetRepository.observeSuburbs().first()
        val targetWard = wards.first { it.wardName.contains("Ward 1") }
        val targetSuburb = suburbs.first { it.wardId == targetWard.wardId }

        val maintResult = maintenanceRepository.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen.userId,
                categoryId = maintCategories.first().categoryId,
                title = "Burst water main outside pump house",
                description = "High-pressure leak flooding the pavement near the municipal pump gate.",
                locationDescription = "Outside pump gate, 18 Reservoir Avenue",
                streetName = "18 Reservoir Avenue",
                suburbOrArea = targetSuburb.suburbName,
                municipalWard = targetWard.wardName,
                additionalInstructions = null,
                latitude = -26.2051,
                longitude = 28.0419,
                locationSource = "MANUAL_WITH_GPS",
                photos = emptyList()
            )
        )
        assertTrue(maintResult is MaintenanceSubmissionResult.Success)
        val requestId = (maintResult as MaintenanceSubmissionResult.Success).requestId
        val initialRequestCount = database.maintenanceRequestDao().observeAllOperationalRequestsWithDetails().first().size

        val assetCategories = gisAssetRepository.observeAssetCategories().first()
        val departments = gisAssetRepository.observeActiveDepartments().first()
        val createdAsset = gisAssetRepository.registerAsset(
            actor = admin,
            input = RegisterAssetInput(
                assetNumber = "AST-LINK-01",
                name = "Main Valve Chamber VC-01",
                description = "Trunk isolation valve chamber.",
                categoryId = assetCategories.first { it.categoryCode.code == "WATER_PIPES" }.categoryId,
                responsibleDepartmentId = departments.first().departmentId,
                acquisitionOrInstallDateEpochDay = LocalDate.of(2022, 1, 15).toEpochDay(),
                conditionRating = AssetConditionRating.DAMAGED,
                operationalStatus = AssetOperationalStatus.MAINTENANCE_REQUIRED,
                location = LocationEntryInput(
                    wardId = targetWard.wardId,
                    suburbId = targetSuburb.suburbId,
                    wardName = targetWard.wardName,
                    suburbName = targetSuburb.suburbName,
                    streetAddress = "18 Reservoir Avenue",
                    locationDescription = "Corner valve pit",
                    latitude = -26.2051,
                    longitude = 28.0419,
                    locationSource = LocationCaptureSource.MANUAL_WITH_GPS
                )
            )
        ) as GisAssetActionResult.Success
        val assetId = createdAsset.assetId!!

        // Link existing maintenance request without duplicating maintenance_requests
        val linkResult = gisAssetRepository.recordOrLinkMaintenance(
            actor = admin,
            input = RecordAssetMaintenanceInput(
                assetId = assetId,
                linkedMaintenanceRequestId = requestId,
                maintenanceType = AssetMaintenanceType.EMERGENCY_REPAIR,
                workSummary = "Emergency isolation linked to citizen report",
                workPerformedNotes = "Isolated chamber valve and assigned crew from existing request.",
                costCents = 450_000L
            )
        )
        assertTrue(linkResult is GisAssetActionResult.Success)

        val afterLinkRequestCount = database.maintenanceRequestDao().observeAllOperationalRequestsWithDetails().first().size
        assertEquals(initialRequestCount, afterLinkRequestCount)

        // Linking the same maintenance request a second time to the same asset must fail
        val duplicateLink = gisAssetRepository.recordOrLinkMaintenance(
            actor = admin,
            input = RecordAssetMaintenanceInput(
                assetId = assetId,
                linkedMaintenanceRequestId = requestId,
                maintenanceType = AssetMaintenanceType.CORRECTIVE,
                workSummary = "Duplicate link attempt",
                workPerformedNotes = "Should be blocked to avoid duplicate linking."
            )
        )
        assertTrue(duplicateLink is GisAssetActionResult.Failure)

        // Citizens must not see private maintenance request pins on map explorer
        val citizenMapPins = gisAssetRepository.observeMapLocations(citizen).first()
        assertFalse(citizenMapPins.any { it.entityType == MapPinEntityType.MAINTENANCE_REQUEST })
        assertTrue(citizenMapPins.any { it.entityType == MapPinEntityType.ASSET })

        // Staff see assets, facilities, AND maintenance request pins
        val staffMapPins = gisAssetRepository.observeMapLocations(admin).first()
        assertTrue(staffMapPins.any { it.entityType == MapPinEntityType.MAINTENANCE_REQUEST && it.entityId == requestId })

        // Reports reflect stored Room totals accurately
        val report = gisAssetRepository.observeGisAssetReports(admin).first()
        assertTrue(report.totalAssets >= 10)
        assertTrue(report.damagedAssets.any { it.assetId == assetId })
        assertTrue(report.openRequestsByLocation.any { it.requestId == requestId })
        assertTrue(report.assetsByWard.any { it.wardName == targetWard.wardName && it.totalAssets >= 1 })
        assertTrue(report.maintenanceHotspots.any { it.wardName == targetWard.wardName && it.totalHotspotScore >= 2 })

        // Citizen querying reports receives empty authorized summary
        val citizenReport = gisAssetRepository.observeGisAssetReports(citizen).first()
        assertEquals(0, citizenReport.totalAssets)
        assertTrue(citizenReport.damagedAssets.isEmpty())
    }
}
