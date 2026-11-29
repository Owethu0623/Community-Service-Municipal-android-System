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
import com.municipal.msmp.domain.model.AddSupplierLinkInput
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.InventoryActionResult
import com.municipal.msmp.domain.model.InventoryItemStatus
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.RecordStockMovementInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.SaveInventoryItemInput
import com.municipal.msmp.domain.model.StockApprovalDecision
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.StockRequestLineInput
import com.municipal.msmp.domain.model.StockRequestStatus
import com.municipal.msmp.domain.model.StockRequestUrgency
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.model.SubmitStockRequestInput
import com.municipal.msmp.domain.model.UpdateReorderLevelInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.WorkflowActionResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class InventoryRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var inventoryRepository: InventoryRepositoryImpl
    private lateinit var maintenanceRepo: MaintenanceRepositoryImpl
    private lateinit var workflowRepo: MaintenanceWorkflowRepositoryImpl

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
        inventoryRepository = InventoryRepositoryImpl(
            database = database,
            seeder = seeder
        )
        val attachmentStorageManager = AttachmentStorageManager(context)
        maintenanceRepo = MaintenanceRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
        workflowRepo = MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = attachmentStorageManager
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration12To13_preservesExistingDataAndCreatesAllBatch14Tables() {
        val dbName = "msmp_migration_12_13_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(12) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `maintenance_requests` (`requestId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `request_reference` TEXT NOT NULL, `citizen_user_id` INTEGER NOT NULL, `category_id` INTEGER NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `priority` TEXT NOT NULL, `status` TEXT NOT NULL, `assigned_department_id` INTEGER, `street_address` TEXT NOT NULL, `suburb_or_ward` TEXT NOT NULL, `latitude` REAL, `longitude` REAL, `landmark_notes` TEXT, `location_captured_method` TEXT NOT NULL, `sla_target_epoch_millis` INTEGER NOT NULL, `is_draft` INTEGER NOT NULL DEFAULT 0, `submitted_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `maintenance_materials` (`materialUsageId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `maintenance_request_id` INTEGER NOT NULL, `assignment_id` INTEGER NOT NULL, `recorded_by_user_id` INTEGER NOT NULL, `material_description` TEXT NOT NULL, `quantity` REAL NOT NULL, `unit_of_measurement` TEXT NOT NULL, `notes` TEXT, `inventory_item_code` TEXT, `recorded_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Sipho Nkosi', 'Sipho', 'Nkosi', 'sipho@msmp.gov', '0824441122', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'ROADS_TRANSPORT', 'Roads & Transport', 'Roads unit', 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_12_13.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("sipho@msmp.gov", c.getString(0))
        }
        db.query("SELECT `department_code` FROM `departments` WHERE `departmentId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("ROADS_TRANSPORT", c.getString(0))
        }

        val expectedTables = listOf(
            "inventory_categories",
            "inventory_locations",
            "inventory_items",
            "stock_movements",
            "stock_requests",
            "stock_request_items",
            "stock_approvals",
            "stock_reorder_levels",
            "stock_supplier_links",
            "inventory_audits"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_12_13", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun itemRegisterAndMovements_enforceTransactionsDuplicatesInsufficientStockAndTransfers() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Nomsa", "Khumalo", "nomsa.inv@citizen.org", "0821112222", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val storesOfficer = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Mabena", "stores.officer@msmp.gov", "0114001001", "StoresPass1!",
            UserRoleType.STORES_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Bhekizizwe", "Dlamini", "tech.inv@msmp.gov", "0114001002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        inventoryRepository.ensureSeeded()
        val categories = inventoryRepository.observeActiveCategories().first()
        val locations = inventoryRepository.observeActiveLocations().first()
        val (departments, _, _) = inventoryRepository.getFormReferenceOptions()
        assertTrue(categories.isNotEmpty())
        assertTrue(locations.size >= 2)
        assertTrue(departments.isNotEmpty())

        // Role restriction: Citizen and Technician cannot register inventory items
        val citizenCreate = inventoryRepository.saveInventoryItem(
            citizen.userId,
            SaveInventoryItemInput(
                itemCode = "CIT-99",
                name = "Unauthorized Item",
                description = "Blocked",
                categoryId = categories.first().categoryId,
                unitOfMeasurement = "units",
                initialOrCurrentQuantity = 10.0,
                reorderLevel = 2.0,
                targetMaxLevel = 20.0,
                unitCostCents = 1000L,
                storageLocationId = locations.first().locationId,
                departmentId = departments.first().departmentId
            )
        )
        assertTrue(citizenCreate is InventoryActionResult.Failure)

        val techCreate = inventoryRepository.saveInventoryItem(
            technician.userId,
            SaveInventoryItemInput(
                itemCode = "TEC-99",
                name = "Unauthorized Tech Item",
                description = "Blocked",
                categoryId = categories.first().categoryId,
                unitOfMeasurement = "units",
                initialOrCurrentQuantity = 10.0,
                reorderLevel = 2.0,
                targetMaxLevel = 20.0,
                unitCostCents = 1000L,
                storageLocationId = locations.first().locationId,
                departmentId = departments.first().departmentId
            )
        )
        assertTrue(techCreate is InventoryActionResult.Failure)

        // Stores Officer creates a new unique item with initial stock = 20
        val created = inventoryRepository.saveInventoryItem(
            storesOfficer.userId,
            SaveInventoryItemInput(
                itemCode = "INV-TEST-01",
                name = "Brass Gate Valve 50mm",
                description = "High-pressure municipal main isolation valve",
                categoryId = categories.first().categoryId,
                unitOfMeasurement = "units",
                initialOrCurrentQuantity = 20.0,
                reorderLevel = 8.0,
                targetMaxLevel = 40.0,
                unitCostCents = 45_000L,
                storageLocationId = locations.first().locationId,
                departmentId = departments.first().departmentId
            )
        )
        assertTrue(created is InventoryActionResult.Success)
        val itemId = (created as InventoryActionResult.Success).recordId

        // Duplicate itemCode is rejected
        val duplicateItem = inventoryRepository.saveInventoryItem(
            storesOfficer.userId,
            SaveInventoryItemInput(
                itemCode = "inv-test-01",
                name = "Duplicate Code Attempt",
                description = "Should fail",
                categoryId = categories.first().categoryId,
                unitOfMeasurement = "units",
                initialOrCurrentQuantity = 5.0,
                reorderLevel = 2.0,
                targetMaxLevel = 10.0,
                unitCostCents = 10_000L,
                storageLocationId = locations.first().locationId,
                departmentId = departments.first().departmentId
            )
        )
        assertTrue(duplicateItem is InventoryActionResult.Failure)

        // Direct quantity overwrite on edit is silently rejected (must use stock movements)
        val editBlockedQtyChange = inventoryRepository.saveInventoryItem(
            storesOfficer.userId,
            SaveInventoryItemInput(
                itemId = itemId,
                itemCode = "INV-TEST-01",
                name = "Brass Gate Valve 50mm",
                description = "Attempt silent qty change",
                categoryId = categories.first().categoryId,
                unitOfMeasurement = "units",
                initialOrCurrentQuantity = 99.0,
                reorderLevel = 8.0,
                targetMaxLevel = 40.0,
                unitCostCents = 45_000L,
                storageLocationId = locations.first().locationId,
                departmentId = departments.first().departmentId
            )
        )
        assertTrue(editBlockedQtyChange is InventoryActionResult.Failure)

        // Receipt +10 -> 30
        val receipt = inventoryRepository.recordStockMovement(
            storesOfficer.userId,
            RecordStockMovementInput(
                itemId = itemId,
                movementType = StockMovementType.RECEIPT,
                quantity = 10.0,
                movementReference = "MOV-REC-001",
                reason = "Supplier delivery GRN-101"
            )
        )
        assertTrue(receipt is InventoryActionResult.Success)
        assertEquals(30.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Duplicate movementReference is rejected without altering balance
        val dupMovement = inventoryRepository.recordStockMovement(
            storesOfficer.userId,
            RecordStockMovementInput(
                itemId = itemId,
                movementType = StockMovementType.RECEIPT,
                quantity = 5.0,
                movementReference = "MOV-REC-001",
                reason = "Duplicate voucher"
            )
        )
        assertTrue(dupMovement is InventoryActionResult.Failure)
        assertEquals(30.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Issue -12 -> 18
        assertTrue(
            inventoryRepository.recordStockMovement(
                storesOfficer.userId,
                RecordStockMovementInput(
                    itemId = itemId,
                    movementType = StockMovementType.ISSUE,
                    quantity = 12.0,
                    movementReference = "MOV-ISS-001",
                    reason = "Issued to sector 4 maintenance"
                )
            ) is InventoryActionResult.Success
        )
        assertEquals(18.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Return +3 -> 21
        assertTrue(
            inventoryRepository.recordStockMovement(
                storesOfficer.userId,
                RecordStockMovementInput(
                    itemId = itemId,
                    movementType = StockMovementType.RETURN,
                    quantity = 3.0,
                    movementReference = "MOV-RET-001",
                    reason = "Unused valves returned to stores"
                )
            ) is InventoryActionResult.Success
        )
        assertEquals(21.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Adjustment Out -16 -> 5 (now LOW_STOCK because <= 8.0)
        assertTrue(
            inventoryRepository.recordStockMovement(
                storesOfficer.userId,
                RecordStockMovementInput(
                    itemId = itemId,
                    movementType = StockMovementType.ADJUSTMENT_OUT,
                    quantity = 16.0,
                    movementReference = "MOV-ADJ-001",
                    reason = "Cycle count reconciliation"
                )
            ) is InventoryActionResult.Success
        )
        val afterAdj = inventoryRepository.observeItemDetail(itemId).first()!!.summary
        assertEquals(5.0, afterAdj.quantityOnHand, 0.001)
        assertEquals(InventoryItemStatus.LOW_STOCK, afterAdj.status)

        // Damaged/Lost -2 -> 3
        assertTrue(
            inventoryRepository.recordStockMovement(
                storesOfficer.userId,
                RecordStockMovementInput(
                    itemId = itemId,
                    movementType = StockMovementType.DAMAGED_LOST,
                    quantity = 2.0,
                    movementReference = "MOV-DMG-001",
                    reason = "Cracked housing during handling"
                )
            ) is InventoryActionResult.Success
        )
        assertEquals(3.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Insufficient stock rejected atomically (balance remains 3.0)
        val overIssue = inventoryRepository.recordStockMovement(
            storesOfficer.userId,
            RecordStockMovementInput(
                itemId = itemId,
                movementType = StockMovementType.ISSUE,
                quantity = 5.0,
                movementReference = "MOV-OVER-001",
                reason = "Attempt issue exceeding stock"
            )
        )
        assertTrue(overIssue is InventoryActionResult.Failure)
        assertEquals(3.0, inventoryRepository.observeItemDetail(itemId).first()!!.summary.quantityOnHand, 0.001)

        // Transfer updates storage location without changing balance
        val destLocation = locations.first { it.locationId != afterAdj.storageLocationId }
        val transfer = inventoryRepository.recordStockMovement(
            storesOfficer.userId,
            RecordStockMovementInput(
                itemId = itemId,
                movementType = StockMovementType.TRANSFER,
                quantity = 3.0,
                movementReference = "MOV-TRN-001",
                destinationLocationId = destLocation.locationId,
                reason = "Relocate remaining valves to depot store"
            )
        )
        assertTrue(transfer is InventoryActionResult.Success)
        val afterTransfer = inventoryRepository.observeItemDetail(itemId).first()!!.summary
        assertEquals(destLocation.locationId, afterTransfer.storageLocationId)
        assertEquals(3.0, afterTransfer.quantityOnHand, 0.001)
    }

    @Test
    fun stockRequestWorkflow_doesNotDeductOnSubmissionAndEnforcesSupervisorAndStoresStages() = runBlocking {
        val technician = (authRepository.provisionLocalDemoAccount(
            "Kagiso", "Mahlangu", "tech.req@msmp.gov", "0114002001", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val supervisor = (authRepository.provisionLocalDemoAccount(
            "Thandiwe", "Ngubane", "sup.req@msmp.gov", "0114002002", "SupPass1!",
            UserRoleType.SUPERVISOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val storesOfficer = (authRepository.provisionLocalDemoAccount(
            "Mandla", "Sibiya", "stores.req@msmp.gov", "0114002003", "StoresPass1!",
            UserRoleType.STORES_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        inventoryRepository.ensureSeeded()
        val asphalt = inventoryRepository.observeAllItems().first().first { it.itemCode == "MAT-ASP-25" }
        val initialQty = asphalt.quantityOnHand
        val (departments, _, _) = inventoryRepository.getFormReferenceOptions()
        val deptId = departments.first().departmentId

        // 1. Technician submits stock request for 6 bags -> stock MUST NOT be deducted
        val submitted = inventoryRepository.submitStockRequest(
            technician.userId,
            SubmitStockRequestInput(
                departmentId = deptId,
                purpose = "Ward 7 arterial pothole patching shift",
                urgency = StockRequestUrgency.URGENT,
                lines = listOf(StockRequestLineInput(itemId = asphalt.itemId, requestedQuantity = 6.0))
            )
        )
        assertTrue(submitted is InventoryActionResult.Success)
        val reqId = (submitted as InventoryActionResult.Success).recordId
        assertEquals(
            initialQty,
            inventoryRepository.observeItemDetail(asphalt.itemId).first()!!.summary.quantityOnHand,
            0.001
        )

        // Stores cannot issue before supervisor approval
        val prematureStores = inventoryRepository.processStockRequestAsStores(
            stockRequestId = reqId,
            storesUserId = storesOfficer.userId,
            decision = StockApprovalDecision.APPROVED,
            issueImmediately = true
        )
        assertTrue(prematureStores is InventoryActionResult.Failure)

        // 2. Supervisor approves -> stock STILL not deducted
        val supApprove = inventoryRepository.reviewStockRequestAsSupervisor(
            stockRequestId = reqId,
            supervisorUserId = supervisor.userId,
            decision = StockApprovalDecision.APPROVED,
            comments = "Approved for Ward 7 road repairs"
        )
        assertTrue(supApprove is InventoryActionResult.Success)
        assertEquals(
            initialQty,
            inventoryRepository.observeItemDetail(asphalt.itemId).first()!!.summary.quantityOnHand,
            0.001
        )

        // 3. Supervisor cannot perform Stores issue
        val supStoresAttempt = inventoryRepository.processStockRequestAsStores(
            stockRequestId = reqId,
            storesUserId = supervisor.userId,
            decision = StockApprovalDecision.APPROVED,
            issueImmediately = true
        )
        assertTrue(supStoresAttempt is InventoryActionResult.Failure)

        // 4. Stores verifies availability, approves, and issues -> balance deducts by 6 and logs ISSUE movement
        val storesIssue = inventoryRepository.processStockRequestAsStores(
            stockRequestId = reqId,
            storesUserId = storesOfficer.userId,
            decision = StockApprovalDecision.APPROVED,
            issueImmediately = true,
            movementReferencePrefix = "REQ-ISS-TEST",
            comments = "Issued at depot counter"
        )
        assertTrue(storesIssue is InventoryActionResult.Success)

        val detailAfter = inventoryRepository.observeItemDetail(asphalt.itemId).first()!!
        assertEquals(initialQty - 6.0, detailAfter.summary.quantityOnHand, 0.001)
        assertTrue(
            detailAfter.movements.any {
                it.linkedStockRequestId == reqId &&
                    it.movementType == StockMovementType.ISSUE &&
                    it.quantity == 6.0
            }
        )
        val finalReq = inventoryRepository.observeAllStockRequests().first().first { it.stockRequestId == reqId }
        assertEquals(StockRequestStatus.ISSUED, finalReq.status)
        assertEquals(3, finalReq.approvals.size)

        // Supervisor self-approval blocked
        val supSelfReq = inventoryRepository.submitStockRequest(
            supervisor.userId,
            SubmitStockRequestInput(
                departmentId = deptId,
                purpose = "Supervisor field emergency stock",
                urgency = StockRequestUrgency.NORMAL,
                lines = listOf(StockRequestLineInput(itemId = asphalt.itemId, requestedQuantity = 2.0))
            )
        ) as InventoryActionResult.Success
        val selfApproveAttempt = inventoryRepository.reviewStockRequestAsSupervisor(
            stockRequestId = supSelfReq.recordId,
            supervisorUserId = supervisor.userId,
            decision = StockApprovalDecision.APPROVED,
            comments = "Self approve"
        )
        assertTrue(selfApproveAttempt is InventoryActionResult.Failure)
    }

    @Test
    fun maintenanceMaterialUsage_integratesWithInventoryAndBlocksInsufficientStock() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Peter", "Nkuna", "peter.mat@citizen.org", "0829998888", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val admin = (authRepository.provisionLocalDemoAccount(
            "Dumisani", "Zulu", "admin.mat@msmp.gov", "0114003001", "AdminPass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val tech = (authRepository.provisionLocalDemoAccount(
            "Sibusiso", "Khumalo", "tech.mat@msmp.gov", "0114003002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val categories = maintenanceRepo.observeActiveCategories().first()
        val submission = maintenanceRepo.submitRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen.userId,
                categoryId = categories.first().categoryId,
                title = "Deep pothole on Main Reef Road",
                description = "Large asphalt crater causing traffic hazard",
                priority = MaintenancePriority.HIGH,
                streetAddress = "44 Main Reef Rd",
                suburbOrWard = "Ward 9",
                latitude = -26.20,
                longitude = 28.04,
                landmarkNotes = null,
                locationCapturedMethod = "MANUAL",
                isDraft = false,
                stagedAttachments = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success
        val reqId = submission.requestId

        assertTrue(
            workflowRepo.reviewRequest(
                reqId, admin.userId, ReviewDecision.APPROVED, MaintenancePriority.HIGH, null, "Approved"
            ) is WorkflowActionResult.Success
        )
        val deptId = workflowRepo.observeDepartments().first().first().departmentId
        assertTrue(workflowRepo.assignDepartment(reqId, admin.userId, deptId, null) is WorkflowActionResult.Success)
        assertTrue(workflowRepo.assignTechnician(reqId, admin.userId, tech.userId, null) is WorkflowActionResult.Success)
        assertTrue(workflowRepo.acknowledgeAssignment(reqId, tech.userId) is WorkflowActionResult.Success)
        assertTrue(workflowRepo.startWork(reqId, tech.userId) is WorkflowActionResult.Success)

        val asphaltBefore = inventoryRepository.observeAllItems().first().first { it.itemCode == "MAT-ASP-25" }
        assertEquals(48.0, asphaltBefore.quantityOnHand, 0.001)

        // Excess quantity must fail without changing balance or logging material
        val excessAttempt = workflowRepo.logMaterialUsed(
            requestId = reqId,
            technicianUserId = tech.userId,
            materialDescription = "Cold-mix asphalt",
            quantity = 100.0,
            unitOfMeasurement = "bags",
            notes = "Too much",
            inventoryItemCode = "MAT-ASP-25"
        )
        assertTrue(excessAttempt is WorkflowActionResult.Failure)
        assertEquals(
            48.0,
            inventoryRepository.observeItemDetail(asphaltBefore.itemId).first()!!.summary.quantityOnHand,
            0.001
        )

        // Unknown catalog code fails cleanly
        val unknownCode = workflowRepo.logMaterialUsed(
            requestId = reqId,
            technicianUserId = tech.userId,
            materialDescription = "Unknown part",
            quantity = 2.0,
            unitOfMeasurement = "units",
            notes = null,
            inventoryItemCode = "DOES-NOT-EXIST"
        )
        assertTrue(unknownCode is WorkflowActionResult.Failure)

        // Valid catalog usage deducts 5.0 bags and records linked StockMovementEntity
        val validLog = workflowRepo.logMaterialUsed(
            requestId = reqId,
            technicianUserId = tech.userId,
            materialDescription = "Cold-mix asphalt bags",
            quantity = 5.0,
            unitOfMeasurement = "bags",
            notes = "Compacted surface patch",
            inventoryItemCode = "MAT-ASP-25"
        )
        assertTrue(validLog is WorkflowActionResult.Success)

        val detailAfter = inventoryRepository.observeItemDetail(asphaltBefore.itemId).first()!!
        assertEquals(43.0, detailAfter.summary.quantityOnHand, 0.001)
        val linkedMovement = detailAfter.movements.firstOrNull { it.linkedMaintenanceRequestId == reqId }
        assertNotNull(linkedMovement)
        assertEquals(StockMovementType.ISSUE, linkedMovement!!.movementType)
        assertEquals(5.0, linkedMovement.quantity, 0.001)
        assertNotNull(linkedMovement.linkedMaterialUsageId)

        val requestDetail = workflowRepo.observeOperationalRequestById(reqId).first()!!
        assertEquals(1, requestDetail.materialsUsed.size)
        assertEquals("MAT-ASP-25", requestDetail.materialsUsed.first().inventoryItemCode)
    }

    @Test
    fun procurementPreparation_flagsLowAndOutOfStockItemsWithoutAutoCreatingPurchaseOrders() = runBlocking {
        val procurementOfficer = (authRepository.provisionLocalDemoAccount(
            "Palesa", "Mohlala", "proc.prep@msmp.gov", "0114004001", "ProcPass1!",
            UserRoleType.PROCUREMENT_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        inventoryRepository.ensureSeeded()
        val items = inventoryRepository.observeAllItems().first()
        val asphalt = items.first { it.itemCode == "MAT-ASP-25" }

        // Update reorder thresholds and link preferred supplier via Procurement Officer role
        assertTrue(
            inventoryRepository.updateReorderLevel(
                procurementOfficer.userId,
                UpdateReorderLevelInput(
                    itemId = asphalt.itemId,
                    minimumLevel = 15.0,
                    reorderPoint = 55.0,
                    targetMaxLevel = 120.0,
                    recommendedReorderQty = 70.0,
                    leadTimeDays = 3,
                    autoFlagForProcurement = true
                )
            ) is InventoryActionResult.Success
        )
        assertTrue(
            inventoryRepository.addSupplierLink(
                procurementOfficer.userId,
                AddSupplierLinkInput(
                    itemId = asphalt.itemId,
                    supplierCode = "SUP-ROAD-99",
                    supplierName = "Gauteng Bitumen Corp",
                    supplierSku = "GBC-25KG",
                    contactPhone = "011-700-9900",
                    contactEmail = "quotes@gautengbitumen.example",
                    quotedUnitCostCents = 17_900L,
                    leadTimeDays = 3,
                    isPreferred = true
                )
            ) is InventoryActionResult.Success
        )

        val prepSummary = inventoryRepository.observeProcurementPreparation().first()
        assertTrue(prepSummary.totalAlertItems >= 3)
        assertTrue(prepSummary.outOfStockCount >= 1)
        assertTrue(prepSummary.lowStockCount >= 2)
        assertTrue(prepSummary.totalEstimatedReplenishmentCostCents > 0L)

        val asphaltRec = prepSummary.recommendations.firstOrNull { it.itemId == asphalt.itemId }
        assertNotNull(asphaltRec)
        assertEquals("Gauteng Bitumen Corp", asphaltRec!!.preferredSupplierName)
        assertEquals(72.0, asphaltRec.recommendedOrderQuantity, 0.001)
        assertEquals("READY_FOR_BATCH16_REQUISITION", asphaltRec.batch16HandoffStatus)
        assertFalse(asphaltRec.preferredSupplierCode.isNullOrBlank())

        // Verify no purchase_orders table or PO auto-creation exists in Batch 14
        val poTablesCursor = database.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name LIKE '%purchase_order%'"
        )
        poTablesCursor.use { assertFalse(it.moveToFirst()) }
    }
}
