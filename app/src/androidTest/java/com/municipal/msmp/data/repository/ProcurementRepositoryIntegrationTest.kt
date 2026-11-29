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
import com.municipal.msmp.domain.model.AccountStatus
import com.municipal.msmp.domain.model.ApprovalDecision
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.FinanceHandoffStatus
import com.municipal.msmp.domain.model.GoodsReceiptLineInput
import com.municipal.msmp.domain.model.ProcurementApprovalStage
import com.municipal.msmp.domain.model.ProcurementRequestItemInput
import com.municipal.msmp.domain.model.ProcurementWorkflowStatus
import com.municipal.msmp.domain.model.PurchaseOrderStatus
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.StockMovementType
import com.municipal.msmp.domain.model.SupplierDocumentType
import com.municipal.msmp.domain.model.SupplierStatus
import com.municipal.msmp.domain.model.SupplierUpsertInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.repository.ProcurementMutationResult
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
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class ProcurementRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var procurementRepository: ProcurementRepositoryImpl
    private lateinit var inventoryRepository: InventoryRepositoryImpl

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
        procurementRepository = ProcurementRepositoryImpl(
            database = database,
            seeder = seeder
        )
        inventoryRepository = InventoryRepositoryImpl(
            database = database,
            seeder = seeder
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration14To15_preservesExistingDataAndCreatesAllBatch16Tables() {
        val dbName = "msmp_migration_14_15_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(14) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `inventory_items` (`itemId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `item_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `category_id` INTEGER NOT NULL, `unit_of_measurement` TEXT NOT NULL, `quantity_on_hand` REAL NOT NULL, `reorder_level` REAL NOT NULL, `unit_cost_cents` INTEGER NOT NULL, `storage_location_id` INTEGER NOT NULL, `department_id` INTEGER NOT NULL, `item_status` TEXT NOT NULL, `is_demonstration_data` INTEGER NOT NULL DEFAULT 0, `created_by_user_id` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `finance_audit_logs` (`auditId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `entity_type` TEXT NOT NULL, `entity_id` INTEGER NOT NULL, `action_type` TEXT NOT NULL, `performed_by_user_id` INTEGER NOT NULL, `reference_number` TEXT NOT NULL, `summary` TEXT NOT NULL, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (1, 'Thembi Dlamini', 'Thembi', 'Dlamini', 'thembi.proc@msmp.gov', '0829991100', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'SUPPLY_CHAIN', 'Supply Chain', 'Municipal Procurement Unit', 1, 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_14_15.migrate(db)

        db.query("SELECT `email` FROM `users` WHERE `userId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("thembi.proc@msmp.gov", c.getString(0))
        }
        db.query("SELECT `department_code` FROM `departments` WHERE `departmentId` = 1").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("SUPPLY_CHAIN", c.getString(0))
        }

        val expectedTables = listOf(
            "suppliers",
            "supplier_documents",
            "procurement_requests",
            "procurement_request_items",
            "procurement_approvals",
            "supplier_quotations",
            "quotation_items",
            "quotation_evaluations",
            "purchase_orders",
            "purchase_order_items",
            "goods_receipts",
            "goods_receipt_items",
            "procurement_status_history"
        )
        expectedTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name='$table'").use { c ->
                assertTrue("Expected table $table to exist after MIGRATION_14_15", c.moveToFirst())
            }
        }
        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun supplierRegistrationAndSensitiveFieldRestriction_enforcesRbac() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Lunga", "Mabena", "lunga.proc@citizen.org", "0821112233", null, "CitizenPass1!"
        ) as RegistrationResult.Success).user
        val procurementOfficer = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Ngcobo", "zanele.proc@msmp.gov", "0116001001", "ProcPass1!",
            UserRoleType.PROCUREMENT_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val technician = (authRepository.provisionLocalDemoAccount(
            "Kagiso", "Mohlala", "kagiso.proc@msmp.gov", "0116001002", "TechPass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val citizenCreate = procurementRepository.saveSupplier(
            SupplierUpsertInput(
                supplierCode = "SUP-CIT-99",
                name = "Unauthorized Co",
                category = "General",
                status = SupplierStatus.ACTIVE,
                contactPerson = "Test",
                phone = "0110000000",
                email = "a@b.co.za",
                physicalAddress = "1 Street",
                registrationNumber = "2020/111111/07",
                taxVatNumber = "4111111111",
                csdNumber = "MAAA0000111"
            ),
            actor = citizen
        )
        assertTrue(citizenCreate is ProcurementMutationResult.Failure)

        val createdId = (procurementRepository.saveSupplier(
            SupplierUpsertInput(
                supplierCode = "SUP-INT-001",
                name = "Vaal Municipal Civils Pty Ltd",
                category = "Infrastructure & Hardware",
                status = SupplierStatus.ACTIVE,
                contactPerson = "Siphiwe Mthembu",
                phone = "0115557788",
                email = "tenders@vaalcivils.co.za",
                physicalAddress = "44 Industrial Rd, Vereeniging",
                registrationNumber = "2018/456789/07",
                taxVatNumber = "4987654321",
                csdNumber = "MAAA9988776",
                bbbeeLevel = "Level 1",
                bankReferenceMasked = "FNB ****6789",
                complianceNotes = "Verified SARS & CSD"
            ),
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        // Confidential compliance doc added
        val docRes = procurementRepository.addSupplierDocument(
            supplierId = createdId,
            documentType = SupplierDocumentType.TAX_CLEARANCE,
            title = "Tax PIN Certificate",
            fileName = "sars_pin.pdf",
            relativeStoragePath = "procurement_documents/sars_pin.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 2048L,
            expiryEpochDay = LocalDate.now().plusDays(120).toEpochDay(),
            isVerified = true,
            isConfidential = true,
            actor = procurementOfficer
        )
        assertTrue(docRes is ProcurementMutationResult.Success)

        // Procurement Officer sees full sensitive info and confidential doc
        val detailForOfficer = procurementRepository.observeSupplierDetail(createdId, procurementOfficer).first()
        assertNotNull(detailForOfficer)
        assertTrue(detailForOfficer!!.summary.hasSensitiveAccess)
        assertEquals("4987654321", detailForOfficer.summary.taxVatNumber)
        assertEquals("MAAA9988776", detailForOfficer.summary.csdNumber)
        assertEquals(1, detailForOfficer.documents.size)

        // Technician can see basic directory profile, NOT tax/CSD/bank ref or confidential doc
        val detailForTech = procurementRepository.observeSupplierDetail(createdId, technician).first()
        assertNotNull(detailForTech)
        assertFalse(detailForTech!!.summary.hasSensitiveAccess)
        assertNull(detailForTech.summary.taxVatNumber)
        assertNull(detailForTech.summary.csdNumber)
        assertNull(detailForTech.summary.bankReferenceMasked)
        assertTrue(detailForTech.documents.isEmpty())
    }

    @Test
    fun endToEndProcurementWorkflow_blocksSelfApprovalAndNonCompliantQuotes_updatesInventoryOnlyAcceptedAndHandsOffToFinance() = runBlocking {
        val storesOfficer = (authRepository.provisionLocalDemoAccount(
            "Nomsa", "Khumalo", "nomsa.stores@msmp.gov", "0116002001", "StoresPass1!",
            UserRoleType.STORES_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val procurementOfficer = (authRepository.provisionLocalDemoAccount(
            "Thabiso", "Radebe", "thabiso.proc@msmp.gov", "0116002002", "ProcPass1!",
            UserRoleType.PROCUREMENT_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val deptManager = (authRepository.provisionLocalDemoAccount(
            "Bongani", "Zulu", "bongani.mgr@msmp.gov", "0116002003", "MgrPass1!",
            UserRoleType.DEPARTMENT_MANAGER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user
        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "Lerato", "Molefe", "lerato.fin@msmp.gov", "0116002004", "FinPass1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val depts = procurementRepository.observeDepartmentOptions().first()
        val deptId = depts.first().departmentId
        val invItems = procurementRepository.observeInventoryItemOptions().first()
        assertTrue(invItems.isNotEmpty())
        val targetInvItem = invItems.first()
        val initialQtyOnHand = targetInvItem.quantityOnHand

        // Two suppliers: Supplier A (ACTIVE) and Supplier B (ACTIVE but non-compliant/cheaper in quote)
        val supplierAId = (procurementRepository.saveSupplier(
            SupplierUpsertInput(
                supplierCode = "SUP-E2E-A",
                name = "Gauteng Valves & Pipes Ltd",
                category = "Plumbing & Water",
                status = SupplierStatus.ACTIVE,
                contactPerson = "J. Mokoena",
                phone = "0115551010",
                email = "sales@gvalves.co.za",
                physicalAddress = "10 Pipe Way",
                registrationNumber = "2017/100100/07",
                taxVatNumber = "4001001001",
                csdNumber = "MAAA1001001"
            ),
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        val supplierBId = (procurementRepository.saveSupplier(
            SupplierUpsertInput(
                supplierCode = "SUP-E2E-B",
                name = "Budget Cutters Co",
                category = "Plumbing & Water",
                status = SupplierStatus.ACTIVE,
                contactPerson = "K. Pretorius",
                phone = "0115552020",
                email = "quotes@budgetcutters.co.za",
                physicalAddress = "20 Cheap Rd",
                registrationNumber = "2021/200200/07",
                taxVatNumber = "4002002002",
                csdNumber = "MAAA2002002"
            ),
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        // 1. Stores Officer creates & submits procurement request linked to existing Batch 14 Inventory Item
        val reqId = (procurementRepository.saveProcurementRequest(
            editRequestId = null,
            departmentId = deptId,
            title = "Urgent Replenishment of ${targetInvItem.name}",
            description = "Replenish critical municipal stock below safety threshold.",
            motivation = "Operational continuity for Water & Maintenance teams.",
            requiredDateEpochDay = LocalDate.now().plusDays(14).toEpochDay(),
            items = listOf(
                ProcurementRequestItemInput(
                    inventoryItemId = targetInvItem.itemId,
                    itemCode = targetInvItem.itemCode,
                    description = targetInvItem.name,
                    unitOfMeasurement = targetInvItem.unitOfMeasurement,
                    quantity = 10.0,
                    estimatedUnitCostCents = 10_000L,
                    specifications = "SABS approved grade"
                )
            ),
            linkedReorderItemIdsCsv = targetInvItem.itemId.toString(),
            evidenceTitle = "Stores Reorder Inspection Sheet",
            evidenceFileName = "reorder_check.pdf",
            evidenceRelativePath = "procurement_documents/reorder_check.pdf",
            evidenceMimeType = "application/pdf",
            evidenceSizeBytes = 1024L,
            submitImmediately = true,
            actor = storesOfficer
        ) as ProcurementMutationResult.Success).data

        // Create a second request by Procurement Officer to explicitly test prohibited self-approval
        val selfReqId = (procurementRepository.saveProcurementRequest(
            editRequestId = null,
            departmentId = deptId,
            title = "Office Consumables Self Test",
            description = "Testing self-approval prevention.",
            motivation = "Governance check.",
            requiredDateEpochDay = LocalDate.now().plusDays(10).toEpochDay(),
            items = listOf(
                ProcurementRequestItemInput(
                    description = "Safety Gloves",
                    unitOfMeasurement = "boxes",
                    quantity = 5.0,
                    estimatedUnitCostCents = 5_000L
                )
            ),
            linkedReorderItemIdsCsv = null,
            evidenceTitle = null,
            evidenceFileName = null,
            evidenceRelativePath = null,
            evidenceMimeType = null,
            evidenceSizeBytes = null,
            submitImmediately = true,
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        val selfApproveAttempt = procurementRepository.recordRequestApprovalDecision(
            requestId = selfReqId,
            stage = ProcurementApprovalStage.DEPARTMENT_REVIEW,
            decision = ApprovalDecision.APPROVED,
            comments = "Trying to approve my own request",
            actor = procurementOfficer
        )
        assertTrue(selfApproveAttempt is ProcurementMutationResult.Failure)

        // 2. Department Manager + Finance approve request
        assertTrue(
            procurementRepository.recordRequestApprovalDecision(
                requestId = reqId,
                stage = ProcurementApprovalStage.DEPARTMENT_REVIEW,
                decision = ApprovalDecision.APPROVED,
                comments = "Confirmed operational need",
                actor = deptManager
            ) is ProcurementMutationResult.Success
        )
        assertTrue(
            procurementRepository.recordRequestApprovalDecision(
                requestId = reqId,
                stage = ProcurementApprovalStage.FINANCE_BUDGET_CHECK,
                decision = ApprovalDecision.APPROVED,
                comments = "Budget verified",
                actor = financeOfficer
            ) is ProcurementMutationResult.Success
        )

        var reqDetail = procurementRepository.observeProcurementRequestDetail(reqId).first()!!
        assertEquals(ProcurementWorkflowStatus.APPROVED, reqDetail.summary.workflowStatus)

        // 3. Move to RFQ & capture competing quotes
        assertTrue(
            procurementRepository.moveApprovedRequestToRfq(
                requestId = reqId,
                notes = "Issued RFQ to pre-vetted plumbing suppliers",
                actor = procurementOfficer
            ) is ProcurementMutationResult.Success
        )

        val cheapestQuoteId = (procurementRepository.recordSupplierQuotation(
            requestId = reqId,
            supplierId = supplierBId,
            quotationReference = "Q-CHEAP-01",
            deliveryLeadDays = 21,
            validUntilEpochDay = LocalDate.now().plusDays(30).toEpochDay(),
            warrantyTerms = "3 months",
            complianceNotes = "Missing valid tax pin",
            documentFileName = "q_cheap.pdf",
            relativeStoragePath = "procurement_documents/q_cheap.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 1500L,
            quotedTotalCents = 80_000L,
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        val compliantQuoteId = (procurementRepository.recordSupplierQuotation(
            requestId = reqId,
            supplierId = supplierAId,
            quotationReference = "Q-COMPLIANT-02",
            deliveryLeadDays = 5,
            validUntilEpochDay = LocalDate.now().plusDays(30).toEpochDay(),
            warrantyTerms = "24 months",
            complianceNotes = "Full SARS & SABS compliance verified",
            documentFileName = "q_compliant.pdf",
            relativeStoragePath = "procurement_documents/q_compliant.pdf",
            mimeType = "application/pdf",
            fileSizeBytes = 2100L,
            quotedTotalCents = 95_000L,
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        // 4. Evaluate both quotes; cheapest quote fails mandatory compliance and CANNOT be awarded
        assertTrue(
            procurementRepository.evaluateQuotation(
                requestId = reqId,
                quotationId = cheapestQuoteId,
                priceScore = 95,
                complianceScore = 20,
                technicalQualityScore = 50,
                deliveryScore = 40,
                meetsMandatoryCompliance = false,
                evaluationNotes = "Cheapest price but failed mandatory tax clearance compliance.",
                recommendForAward = false,
                actor = financeOfficer
            ) is ProcurementMutationResult.Success
        )
        val awardCheapestAttempt = procurementRepository.awardRequestToEvaluatedQuotation(
            requestId = reqId,
            quotationId = cheapestQuoteId,
            awardJustification = "Attempt cheapest despite compliance failure",
            actor = procurementOfficer
        )
        assertTrue(awardCheapestAttempt is ProcurementMutationResult.Failure)

        assertTrue(
            procurementRepository.evaluateQuotation(
                requestId = reqId,
                quotationId = compliantQuoteId,
                priceScore = 82,
                complianceScore = 96,
                technicalQualityScore = 90,
                deliveryScore = 92,
                meetsMandatoryCompliance = true,
                evaluationNotes = "Meets all technical, warranty, and mandatory compliance criteria.",
                recommendForAward = true,
                actor = financeOfficer
            ) is ProcurementMutationResult.Success
        )

        assertTrue(
            procurementRepository.awardRequestToEvaluatedQuotation(
                requestId = reqId,
                quotationId = compliantQuoteId,
                awardJustification = "Highest weighted score (88.6/100) with full mandatory compliance.",
                actor = procurementOfficer
            ) is ProcurementMutationResult.Success
        )

        // 5. Generate PO and authorise independently
        val poId = (procurementRepository.createPurchaseOrderFromAward(
            requestId = reqId,
            deliveryAddress = "Central Municipal Stores Yard",
            expectedDeliveryEpochDay = LocalDate.now().plusDays(5).toEpochDay(),
            paymentTerms = "30 Days from GRN",
            notes = "Deliver before 15:00",
            actor = procurementOfficer
        ) as ProcurementMutationResult.Success).data

        assertTrue(
            procurementRepository.authoriseAndIssuePurchaseOrder(
                purchaseOrderId = poId,
                comments = "Authorised for issue to Gauteng Valves",
                actor = deptManager
            ) is ProcurementMutationResult.Success
        )

        var poSummary = procurementRepository.observePurchaseOrderDetail(poId).first()!!
        assertEquals(PurchaseOrderStatus.ORDERED, poSummary.poStatus)
        val poLineId = poSummary.items.first().poItemId

        // 6. Partial Goods Receipt: 7 received (6 accepted, 1 damaged), 3 missing
        // Only the 6 ACCEPTED units must enter Batch 14 Inventory!
        assertTrue(
            procurementRepository.recordGoodsReceipt(
                purchaseOrderId = poId,
                deliveryNoteReference = "DN-1001",
                receivedDateEpochDay = LocalDate.now().toEpochDay(),
                overallCondition = "PARTIAL_WITH_DAMAGE",
                notes = "6 units accepted into bin; 1 damaged housing rejected; 3 backordered.",
                evidenceFileName = "dn_1001.jpg",
                evidenceRelativePath = "procurement_documents/dn_1001.jpg",
                evidenceMimeType = "image/jpeg",
                evidenceSizeBytes = 1234L,
                lineInputs = listOf(
                    GoodsReceiptLineInput(
                        purchaseOrderItemId = poLineId,
                        receivedQuantity = 7.0,
                        acceptedQuantity = 6.0,
                        damagedQuantity = 1.0,
                        missingQuantity = 3.0,
                        notes = "1 valve cracked in transit"
                    )
                ),
                actor = storesOfficer
            ) is ProcurementMutationResult.Success
        )

        poSummary = procurementRepository.observePurchaseOrderDetail(poId).first()!!
        assertEquals(PurchaseOrderStatus.PARTIALLY_DELIVERED, poSummary.poStatus)
        assertEquals(6.0, poSummary.totalAcceptedUnits, 0.001)
        assertEquals(FinanceHandoffStatus.READY_FOR_PREP, poSummary.financeHandoffStatus)

        // Verify Inventory increased by +6.0 ONLY (not 7, not 10) and recorded RECEIPT movement
        val afterPartialInv = inventoryRepository.observeItemDetail(targetInvItem.itemId).first()!!
        assertEquals(initialQtyOnHand + 6.0, afterPartialInv.item.quantityOnHand, 0.001)
        assertTrue(
            afterPartialInv.recentMovements.any {
                it.movementType == StockMovementType.RECEIPT && kotlin.math.abs(it.quantity - 6.0) < 0.001
            }
        )

        // 7. Second Goods Receipt completes remaining 4 accepted units
        assertTrue(
            procurementRepository.recordGoodsReceipt(
                purchaseOrderId = poId,
                deliveryNoteReference = "DN-1002",
                receivedDateEpochDay = LocalDate.now().toEpochDay(),
                overallCondition = "GOOD",
                notes = "Balance 4 units delivered in good order.",
                evidenceFileName = null,
                evidenceRelativePath = null,
                evidenceMimeType = null,
                evidenceSizeBytes = null,
                lineInputs = listOf(
                    GoodsReceiptLineInput(
                        purchaseOrderItemId = poLineId,
                        receivedQuantity = 4.0,
                        acceptedQuantity = 4.0,
                        damagedQuantity = 0.0,
                        missingQuantity = 0.0
                    )
                ),
                actor = storesOfficer
            ) is ProcurementMutationResult.Success
        )

        poSummary = procurementRepository.observePurchaseOrderDetail(poId).first()!!
        assertEquals(PurchaseOrderStatus.COMPLETED, poSummary.poStatus)
        assertEquals(10.0, poSummary.totalAcceptedUnits, 0.001)
        reqDetail = procurementRepository.observeProcurementRequestDetail(reqId).first()!!
        assertEquals(ProcurementWorkflowStatus.COMPLETED, reqDetail.summary.workflowStatus)

        val afterFinalInv = inventoryRepository.observeItemDetail(targetInvItem.itemId).first()!!
        assertEquals(initialQtyOnHand + 10.0, afterFinalInv.item.quantityOnHand, 0.001)

        // 8. Finance Handoff rejects invoice exceeding accepted value, succeeds at valid value, logs FinanceAuditEntity
        val overInvoice = procurementRepository.preparePurchaseOrderForFinance(
            purchaseOrderId = poId,
            supplierInvoiceNumber = "INV-GV-001",
            supplierInvoiceAmountCents = 150_000L, // > 95_000 accepted value
            financeNotes = "Over-billed attempt",
            actor = financeOfficer
        )
        assertTrue(overInvoice is ProcurementMutationResult.Failure)

        val validHandoff = procurementRepository.preparePurchaseOrderForFinance(
            purchaseOrderId = poId,
            supplierInvoiceNumber = "INV-GV-001",
            supplierInvoiceAmountCents = 95_000L,
            financeNotes = "Three-way match verified against GRNs DN-1001 and DN-1002",
            actor = financeOfficer
        )
        assertTrue(validHandoff is ProcurementMutationResult.Success)
        val financeAuditId = (validHandoff as ProcurementMutationResult.Success).data
        assertTrue(financeAuditId > 0L)

        poSummary = procurementRepository.observePurchaseOrderDetail(poId).first()!!
        assertEquals(FinanceHandoffStatus.PREPARED_FOR_FINANCE, poSummary.financeHandoffStatus)
        assertEquals(financeAuditId, poSummary.financeAuditId)

        val auditLogs = database.financeDao().observeAllAuditLogs().first()
        assertTrue(
            auditLogs.any {
                it.auditId == financeAuditId &&
                    it.entityType == "PROCUREMENT_PAYABLE" &&
                    it.referenceNumber == "INV-GV-001"
            }
        )
    }
}
