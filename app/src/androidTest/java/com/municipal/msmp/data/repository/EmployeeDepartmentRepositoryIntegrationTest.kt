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
import com.municipal.msmp.domain.model.AddEmployeeCertificationInput
import com.municipal.msmp.domain.model.AddEmployeeQualificationInput
import com.municipal.msmp.domain.model.AddEmployeeSkillInput
import com.municipal.msmp.domain.model.AssignReportingRelationshipInput
import com.municipal.msmp.domain.model.CertificationStatus
import com.municipal.msmp.domain.model.DemoProvisionResult
import com.municipal.msmp.domain.model.EmployeeEmploymentStatus
import com.municipal.msmp.domain.model.EmploymentType
import com.municipal.msmp.domain.model.MaintenancePriority
import com.municipal.msmp.domain.model.MaintenanceSubmissionResult
import com.municipal.msmp.domain.model.OrganisationActionResult
import com.municipal.msmp.domain.model.RecordTransferOrPromotionInput
import com.municipal.msmp.domain.model.RegistrationResult
import com.municipal.msmp.domain.model.ReportingRelationshipType
import com.municipal.msmp.domain.model.ReviewDecision
import com.municipal.msmp.domain.model.SkillProficiencyLevel
import com.municipal.msmp.domain.model.SubmitMaintenanceRequestInput
import com.municipal.msmp.domain.model.TransferActionType
import com.municipal.msmp.domain.model.UpsertDepartmentInput
import com.municipal.msmp.domain.model.UpsertEmployeeInput
import com.municipal.msmp.domain.model.UserRoleType
import com.municipal.msmp.domain.model.WorkflowActionResult
import java.time.LocalDate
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
class EmployeeDepartmentRepositoryIntegrationTest {

    private lateinit var context: Context
    private lateinit var database: MsmpDatabase
    private lateinit var authRepository: LocalDemoAuthRepository
    private lateinit var employeeDeptRepo: EmployeeDepartmentRepositoryImpl
    private lateinit var citizenMaintenanceRepo: MaintenanceRepositoryImpl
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
        employeeDeptRepo = EmployeeDepartmentRepositoryImpl(
            database = database,
            seeder = seeder
        )
        val storageManager = AttachmentStorageManager(context)
        citizenMaintenanceRepo = MaintenanceRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = storageManager
        )
        workflowRepo = MaintenanceWorkflowRepositoryImpl(
            database = database,
            seeder = seeder,
            attachmentStorageManager = storageManager
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun migration6To7_preservesExistingEmployeeProfilesAndSkillsAndCreatesBatch8Tables() {
        val dbName = "msmp_migration_6_7_test.db"
        context.deleteDatabase(dbName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(6) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `users` (`userId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `full_name` TEXT NOT NULL, `first_name` TEXT NOT NULL DEFAULT '', `last_name` TEXT NOT NULL DEFAULT '', `email` TEXT NOT NULL, `phone_number` TEXT NOT NULL DEFAULT '', `password_hash` TEXT NOT NULL, `is_active` INTEGER NOT NULL, `account_status` TEXT NOT NULL DEFAULT 'ACTIVE', `failed_login_attempts` INTEGER NOT NULL DEFAULT 0, `locked_until_epoch_millis` INTEGER, `last_login_at_epoch_millis` INTEGER, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `departments` (`departmentId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `department_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `maintenance_categories` (`categoryId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `category_code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `sub_types_summary` TEXT NOT NULL, `icon_key` TEXT NOT NULL, `display_order` INTEGER NOT NULL DEFAULT 0, `is_active` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `employee_profiles` (`employeeProfileId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `userId` INTEGER NOT NULL, `employee_number` TEXT NOT NULL, `department_id` INTEGER, `job_title` TEXT NOT NULL, `employment_status` TEXT NOT NULL DEFAULT 'ACTIVE', `is_field_available` INTEGER NOT NULL DEFAULT 1, `created_at_epoch_millis` INTEGER NOT NULL, `updated_at_epoch_millis` INTEGER NOT NULL, FOREIGN KEY(`userId`) REFERENCES `users`(`userId`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`department_id`) REFERENCES `departments`(`departmentId`) ON UPDATE NO ACTION ON DELETE SET NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `employee_skills` (`employeeSkillId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `employee_profile_id` INTEGER NOT NULL, `skill_code` TEXT NOT NULL, `skill_name` TEXT NOT NULL, `category_id` INTEGER, `proficiency_level` TEXT NOT NULL DEFAULT 'INTERMEDIATE', `verified_at_epoch_millis` INTEGER NOT NULL, FOREIGN KEY(`employee_profile_id`) REFERENCES `employee_profiles`(`employeeProfileId`) ON UPDATE NO ACTION ON DELETE CASCADE, FOREIGN KEY(`category_id`) REFERENCES `maintenance_categories`(`categoryId`) ON UPDATE NO ACTION ON DELETE SET NULL)"
                        )

                        db.execSQL(
                            "INSERT INTO `users` (`userId`, `full_name`, `first_name`, `last_name`, `email`, `phone_number`, `password_hash`, `is_active`, `account_status`, `failed_login_attempts`, `created_at_epoch_millis`) VALUES (10, 'Sipho Nkosi', 'Sipho', 'Nkosi', 'sipho@msmp.gov', '0112223333', 'hash', 1, 'ACTIVE', 0, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `departments` (`departmentId`, `department_code`, `name`, `description`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'ELECTRICITY', 'Electricity', 'Power grid maintenance', 1, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `maintenance_categories` (`categoryId`, `category_code`, `name`, `description`, `sub_types_summary`, `icon_key`, `display_order`, `is_active`, `created_at_epoch_millis`) VALUES (1, 'ELECTRICITY', 'Electricity', 'Faults', 'Lights', 'ELECTRICITY', 1, 1, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `employee_profiles` (`employeeProfileId`, `userId`, `employee_number`, `department_id`, `job_title`, `employment_status`, `is_field_available`, `created_at_epoch_millis`, `updated_at_epoch_millis`) VALUES (5, 10, 'EMP-00005', 1, 'Electrical Artisan', 'ACTIVE', 1, 1700000000000, 1700000000000)"
                        )
                        db.execSQL(
                            "INSERT INTO `employee_skills` (`employeeSkillId`, `employee_profile_id`, `skill_code`, `skill_name`, `category_id`, `proficiency_level`, `verified_at_epoch_millis`) VALUES (7, 5, 'MAINT_ELECTRICITY', 'Electricity', 1, 'SENIOR', 1700000000000)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )

        val db = helper.writableDatabase
        MsmpDatabaseMigrations.MIGRATION_6_7.migrate(db)

        // Existing profile preserved and backfilled from users
        db.query("SELECT `employee_number`, `full_name`, `email`, `userId` FROM `employee_profiles` WHERE `employeeProfileId` = 5").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("EMP-00005", c.getString(0))
            assertEquals("Sipho Nkosi", c.getString(1))
            assertEquals("sipho@msmp.gov", c.getString(2))
            assertEquals(10L, c.getLong(3))
        }

        // Existing employee_skills preserved after table rebuild
        db.query("SELECT `skill_code`, `category_id` FROM `employee_skills` WHERE `employeeSkillId` = 7").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("MAINT_ELECTRICITY", c.getString(0))
            assertEquals(1L, c.getLong(1))
        }

        // All 6 new Batch 8 tables created
        val expectedNewTables = listOf(
            "job_titles",
            "employee_employment_history",
            "employee_qualifications",
            "employee_certifications",
            "employee_transfers",
            "reporting_relationships"
        )
        expectedNewTables.forEach { table ->
            db.query("SELECT name FROM sqlite_master WHERE type='table' AND name=?", arrayOf(table)).use { c ->
                assertTrue("Expected table $table created in MIGRATION_6_7", c.moveToFirst())
            }
        }

        db.close()
        helper.close()
        context.deleteDatabase(dbName)
    }

    @Test
    fun seeder_seedsAll12RequiredDepartmentsAndDemoHierarchy() = runBlocking {
        val departments = employeeDeptRepo.observeAllDepartments().first()
        val codes = departments.map { it.departmentCode }.toSet()

        val requiredCodes = setOf(
            "ADMINISTRATION",
            "HR",
            "FINANCE",
            "ROADS_TRANSPORT",
            "WATER_SANITATION",
            "ELECTRICITY",
            "WASTE_MANAGEMENT",
            "COMMUNITY_SERVICES",
            "INFRASTRUCTURE",
            "PLANNING",
            "PROCUREMENT",
            "IT"
        )
        assertTrue(codes.containsAll(requiredCodes))

        val hierarchy = employeeDeptRepo.observeOrganisationHierarchy().first()
        assertTrue(hierarchy.any { it.manager != null && it.reportingLinks.isNotEmpty() })
        val employees = employeeDeptRepo.observeAllEmployees().first()
        assertTrue(employees.any { it.isDemonstrationData && it.userId == null })
    }

    @Test
    fun departmentManagement_enforcesAdminRbac_andSupportsCreateEditActivateDeactivate() = runBlocking {
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Nomsa", "Khumalo", "hr8@msmp.gov", "0117000001", "HrPass8!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val admin = (authRepository.provisionLocalDemoAccount(
            "Thabo", "Maseko", "admin8@msmp.gov", "0117000002", "AdminPass8!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        // HR Officer cannot create or deactivate departments (Admin/SysAdmin only)
        val deniedCreate = employeeDeptRepo.createOrUpdateDepartment(
            actorUserId = hrOfficer.userId,
            input = UpsertDepartmentInput(
                departmentCode = "PARKS_REC",
                name = "Parks and Recreation",
                description = "Municipal parks management"
            )
        )
        assertTrue(deniedCreate is OrganisationActionResult.Failure)

        // Administrator creates a new department
        val createResult = employeeDeptRepo.createOrUpdateDepartment(
            actorUserId = admin.userId,
            input = UpsertDepartmentInput(
                departmentCode = "PARKS_REC",
                name = "Parks and Recreation",
                description = "Municipal parks, greenbelts, and public gardens.",
                officeLocation = "Botanical Depot",
                contactEmail = "parks@msmp.local"
            )
        ) as OrganisationActionResult.Success
        val createdId = createResult.recordId!!

        // Edit department details
        val editResult = employeeDeptRepo.createOrUpdateDepartment(
            actorUserId = admin.userId,
            input = UpsertDepartmentInput(
                departmentId = createdId,
                departmentCode = "PARKS_REC",
                name = "Parks & Urban Forestry",
                description = "Municipal parks, greenbelts, and urban tree care.",
                officeLocation = "Botanical Depot Wing 2",
                contactEmail = "forestry@msmp.local"
            )
        )
        assertTrue(editResult is OrganisationActionResult.Success)

        // Deactivate & reactivate
        assertTrue(
            employeeDeptRepo.setDepartmentActiveStatus(admin.userId, createdId, false) is OrganisationActionResult.Success
        )
        val afterDeactivate = employeeDeptRepo.observeAllDepartments().first().first { it.departmentId == createdId }
        assertFalse(afterDeactivate.isActive)
        assertEquals("Parks & Urban Forestry", afterDeactivate.name)

        assertTrue(
            employeeDeptRepo.setDepartmentActiveStatus(admin.userId, createdId, true) is OrganisationActionResult.Success
        )
        val afterReactivate = employeeDeptRepo.observeAllDepartments().first().first { it.departmentId == createdId }
        assertTrue(afterReactivate.isActive)
    }

    @Test
    fun employeeRegistration_enforcesUniqueEmployeeNumber_andEmployeeAdminRbac() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Lebo", "Dube", "lebo@citizen.org", "0825551111", null, "CitizenPass8!"
        ) as RegistrationResult.Success).user

        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Lindiwe", "Ndlovu", "hr.emp@msmp.gov", "0117000010", "HrPass88!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val departments = employeeDeptRepo.observeAllDepartments().first()
        val financeDept = departments.first { it.departmentCode == "FINANCE" }

        // Citizen cannot register employees
        val citizenAttempt = employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = citizen.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-UNAUTH-01",
                firstName = "Fake",
                lastName = "Staff",
                email = "fake@msmp.gov",
                phoneNumber = "0110009999",
                departmentId = financeDept.departmentId,
                jobTitle = "Clerk",
                startDateEpochDay = LocalDate.now().toEpochDay(),
                workLocation = "Civic Centre"
            )
        )
        assertTrue(citizenAttempt is OrganisationActionResult.Failure)

        // HR Officer registers employee
        val created = employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-FIN-101",
                firstName = "Karabo",
                lastName = "Moloi",
                email = "karabo.moloi@msmp.local",
                phoneNumber = "0117000101",
                departmentId = financeDept.departmentId,
                jobTitle = "Municipal Revenue Accountant",
                employmentType = EmploymentType.FULL_TIME,
                startDateEpochDay = LocalDate.now().toEpochDay(),
                employmentStatus = EmployeeEmploymentStatus.ACTIVE,
                workLocation = "Civic Centre · Finance Block"
            )
        ) as OrganisationActionResult.Success

        // Duplicate employee number must be rejected
        val duplicateAttempt = employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "emp-fin-101",
                firstName = "Other",
                lastName = "Person",
                email = "other@msmp.local",
                phoneNumber = "0117000102",
                departmentId = financeDept.departmentId,
                jobTitle = "Finance Intern",
                startDateEpochDay = LocalDate.now().toEpochDay(),
                workLocation = "Civic Centre"
            )
        )
        assertTrue(duplicateAttempt is OrganisationActionResult.Failure)

        val detail = employeeDeptRepo.observeEmployeeDetail(created.recordId!!).first()
        assertNotNull(detail)
        assertEquals("EMP-FIN-101", detail?.summary?.employeeNumber)
        assertTrue(detail?.employmentHistory?.any { it.eventType == "APPOINTED" } == true)
    }

    @Test
    fun employeeAccountLinking_forbidsSelfPrivilegeEscalation_andPreservesRoles() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Palesa", "Mokoena", "palesa@citizen.org", "0825552222", null, "CitizenPass9!"
        ) as RegistrationResult.Success).user

        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Zanele", "Sibiya", "hr.sec@msmp.gov", "0117000020", "HrPassSec1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeOfficer = (authRepository.provisionLocalDemoAccount(
            "Dumisani", "Radebe", "fin.sec@msmp.gov", "0117000021", "FinPassSec1!",
            UserRoleType.FINANCE_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val financeDept = employeeDeptRepo.observeAllDepartments().first().first { it.departmentCode == "FINANCE" }
        val profileCreated = employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-FIN-202",
                firstName = "Dumisani",
                lastName = "Radebe",
                email = "dumisani@msmp.local",
                phoneNumber = "0117000202",
                departmentId = financeDept.departmentId,
                jobTitle = "Senior Budget Analyst",
                startDateEpochDay = LocalDate.now().toEpochDay(),
                workLocation = "Civic Centre"
            )
        ) as OrganisationActionResult.Success
        val profileId = profileCreated.recordId!!

        // Cannot link a CITIZEN account to an employee profile
        val citizenLinkAttempt = employeeDeptRepo.linkEmployeeToUserAccount(
            actorUserId = hrOfficer.userId,
            employeeProfileId = profileId,
            targetUserId = citizen.userId
        )
        assertTrue(citizenLinkAttempt is OrganisationActionResult.Failure)

        // Cannot self-grant privileged roles
        val selfPrivilegeAttempt = employeeDeptRepo.attemptSelfPrivilegeGrant(
            actorUserId = hrOfficer.userId,
            targetUserId = hrOfficer.userId,
            requestedRole = UserRoleType.SYSTEM_ADMINISTRATOR
        )
        assertTrue(selfPrivilegeAttempt is OrganisationActionResult.Failure)

        // Linking a valid Finance Officer account succeeds without elevating roles
        val unlinkedFinanceProfile = database.employeeProfileDao().getByUserId(financeOfficer.userId)!!
        database.employeeProfileDao().updateUserAccountLink(unlinkedFinanceProfile.employeeProfileId, null, System.currentTimeMillis())

        val validLink = employeeDeptRepo.linkEmployeeToUserAccount(
            actorUserId = hrOfficer.userId,
            employeeProfileId = profileId,
            targetUserId = financeOfficer.userId
        )
        assertTrue(validLink is OrganisationActionResult.Success)

        val linkedUserRoles = database.userDao().getUserWithRolesById(financeOfficer.userId)!!.roles.map { it.roleCode }
        assertEquals(listOf(UserRoleType.FINANCE_OFFICER.code), linkedUserRoles)
    }

    @Test
    fun transfersAndStatusChanges_recordAuditHistory_andPreserveBatch5TechnicianAssignments() = runBlocking {
        val citizen = (authRepository.registerCitizen(
            "Bongani", "Zulu", "bongani@citizen.org", "0825553333", null, "CitizenPass10!"
        ) as RegistrationResult.Success).user

        val admin = (authRepository.provisionLocalDemoAccount(
            "Mpho", "Tau", "admin.b5@msmp.gov", "0117000030", "AdminB5Pass1!",
            UserRoleType.ADMINISTRATOR, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val tech = (authRepository.provisionLocalDemoAccount(
            "Jabulani", "Mthembu", "tech.b5@msmp.gov", "0117000031", "TechB5Pass1!",
            UserRoleType.TECHNICIAN, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val categories = citizenMaintenanceRepo.getActiveCategories()
        val waterCat = categories.first { it.code == "WATER_SERVICES" }
        val elecCat = categories.first { it.code == "ELECTRICITY" }

        val submission = citizenMaintenanceRepo.submitMaintenanceRequest(
            SubmitMaintenanceRequestInput(
                citizenUserId = citizen.userId,
                categoryId = waterCat.categoryId,
                title = "Burst municipal water pipe",
                description = "Main feed line leaking heavily across roadway.",
                streetName = "12 Oak Avenue",
                suburbOrArea = "Central Ward",
                municipalWard = "Ward 2",
                locationDescription = "Corner Oak Ave and Main",
                additionalInstructions = null,
                latitude = null,
                longitude = null,
                attachments = emptyList()
            )
        ) as MaintenanceSubmissionResult.Success

        assertTrue(
            workflowRepo.reviewRequest(
                adminUserId = admin.userId,
                requestId = submission.requestId,
                decision = ReviewDecision.APPROVE,
                priority = MaintenancePriority.HIGH,
                citizenExplanation = "Approved for dispatch",
                internalNotes = "Urgent",
                duplicateOfRequestId = null
            ) is WorkflowActionResult.Success
        )

        val departments = employeeDeptRepo.observeAllDepartments().first()
        val waterDept = departments.first { it.departmentCode == "WATER_SANITATION" }
        val infraDept = departments.first { it.departmentCode == "INFRASTRUCTURE" }

        assertTrue(
            workflowRepo.assignDepartment(
                adminUserId = admin.userId,
                requestId = submission.requestId,
                departmentId = waterDept.departmentId,
                notes = "Route to Water"
            ) is WorkflowActionResult.Success
        )

        assertTrue(
            workflowRepo.assignTechnician(
                actorUserId = admin.userId,
                requestId = submission.requestId,
                technicianUserId = tech.userId,
                assignmentNotes = "Primary technician"
            ) is WorkflowActionResult.Success
        )

        val techProfile = database.employeeProfileDao().getByUserId(tech.userId)!!

        // Add Batch 8 skill linked to Electricity maintenance category -> Batch 5 observeTechnicians sees it
        val addSkillResult = employeeDeptRepo.addEmployeeSkill(
            actorUserId = admin.userId,
            input = AddEmployeeSkillInput(
                employeeProfileId = techProfile.employeeProfileId,
                skillCode = "MAINT_ELECTRICITY",
                skillName = "Electricity",
                categoryId = elecCat.categoryId,
                proficiencyLevel = SkillProficiencyLevel.CERTIFIED
            )
        )
        assertTrue(addSkillResult is OrganisationActionResult.Success)

        // Add qualification and certification
        assertTrue(
            employeeDeptRepo.addEmployeeQualification(
                actorUserId = admin.userId,
                input = AddEmployeeQualificationInput(
                    employeeProfileId = techProfile.employeeProfileId,
                    qualificationTitle = "National Trade Test: Plumbing & Pipefitting",
                    institutionName = "Tshwane Technical College",
                    nqfOrLevel = "NQF Level 4",
                    fieldOfStudy = "Civil Artisanship",
                    completionYear = "2020",
                    isVerified = true
                )
            ) is OrganisationActionResult.Success
        )
        assertTrue(
            employeeDeptRepo.addEmployeeCertification(
                actorUserId = admin.userId,
                input = AddEmployeeCertificationInput(
                    employeeProfileId = techProfile.employeeProfileId,
                    certificationName = "Confined Space Safety Permit",
                    issuingAuthority = "Department of Labour",
                    certificateNumber = "CS-8841",
                    issuedDateEpochDay = LocalDate.now().toEpochDay(),
                    status = CertificationStatus.ACTIVE
                )
            ) is OrganisationActionResult.Success
        )

        // Transfer technician to Infrastructure while preserving active Batch 5 assignment
        val transferResult = employeeDeptRepo.recordTransferOrPromotion(
            actorUserId = admin.userId,
            input = RecordTransferOrPromotionInput(
                employeeProfileId = techProfile.employeeProfileId,
                actionType = TransferActionType.TRANSFER_AND_PROMOTION,
                toDepartmentId = infraDept.departmentId,
                toJobTitle = "Senior Infrastructure Technician",
                toWorkLocation = "Technical Directorate Depot",
                effectiveDateEpochDay = LocalDate.now().toEpochDay(),
                reason = "Promoted into rapid infrastructure response unit."
            )
        )
        assertTrue(transferResult is OrganisationActionResult.Success)

        val operationalReq = workflowRepo.observeRequestDetail(submission.requestId).first()!!
        assertEquals(tech.userId, operationalReq.activeAssignment?.technicianUserId)

        val techSummaryInBatch5 = workflowRepo.observeTechnicians().first().first { it.userId == tech.userId }
        assertEquals(infraDept.departmentId, techSummaryInBatch5.departmentId)
        assertTrue(techSummaryInBatch5.matchesCategory(elecCat.categoryId))
        assertTrue(techSummaryInBatch5.isEligibleForAssignment)

        // Setting status to ON_LEAVE updates eligibility in Batch 5
        assertTrue(
            employeeDeptRepo.updateEmployeeStatus(
                actorUserId = admin.userId,
                employeeProfileId = techProfile.employeeProfileId,
                newStatus = EmployeeEmploymentStatus.ON_LEAVE,
                isFieldAvailable = true,
                reason = "Approved annual leave"
            ) is OrganisationActionResult.Success
        )
        val afterLeaveBatch5 = workflowRepo.observeTechnicians().first().first { it.userId == tech.userId }
        assertFalse(afterLeaveBatch5.isEligibleForAssignment)
    }

    @Test
    fun supervisorAssignment_buildsHierarchy_andRejectsCircularReporting() = runBlocking {
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Tshepo", "Mahlangu", "hr.hier@msmp.gov", "0117000040", "HrHier1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val itDept = employeeDeptRepo.observeAllDepartments().first().first { it.departmentCode == "IT" }

        val empAId = (employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-IT-901",
                firstName = "Alice",
                lastName = "Nkomo",
                email = "alice@msmp.local",
                phoneNumber = "0117000901",
                departmentId = itDept.departmentId,
                jobTitle = "Systems Manager",
                startDateEpochDay = LocalDate.now().toEpochDay(),
                workLocation = "Digital Hub"
            )
        ) as OrganisationActionResult.Success).recordId!!

        val empBId = (employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-IT-902",
                firstName = "Brian",
                lastName = "Khumalo",
                email = "brian@msmp.local",
                phoneNumber = "0117000902",
                departmentId = itDept.departmentId,
                jobTitle = "Network Specialist",
                startDateEpochDay = LocalDate.now().toEpochDay(),
                workLocation = "Digital Hub"
            )
        ) as OrganisationActionResult.Success).recordId!!

        // Assign A as supervisor of B
        val assignOk = employeeDeptRepo.assignSupervisor(
            actorUserId = hrOfficer.userId,
            input = AssignReportingRelationshipInput(
                employeeProfileId = empBId,
                supervisorEmployeeProfileId = empAId,
                departmentId = itDept.departmentId,
                relationshipType = ReportingRelationshipType.DIRECT,
                effectiveDateEpochDay = LocalDate.now().toEpochDay(),
                notes = "Primary reporting line"
            )
        )
        assertTrue(assignOk is OrganisationActionResult.Success)

        // Assigning B as supervisor of A must be rejected (cycle)
        val cycleAttempt = employeeDeptRepo.assignSupervisor(
            actorUserId = hrOfficer.userId,
            input = AssignReportingRelationshipInput(
                employeeProfileId = empAId,
                supervisorEmployeeProfileId = empBId,
                departmentId = itDept.departmentId,
                relationshipType = ReportingRelationshipType.DIRECT,
                effectiveDateEpochDay = LocalDate.now().toEpochDay()
            )
        )
        assertTrue(cycleAttempt is OrganisationActionResult.Failure)

        val detailA = employeeDeptRepo.observeEmployeeDetail(empAId).first()!!
        assertEquals(1, detailA.directReports.size)
        assertEquals("EMP-IT-902", detailA.directReports.first().employeeNumber)
    }

    @Test
    fun employeeCertifications_enforceDateOrderValidation_andPersistExpiryDates(): Unit = runBlocking {
        val hrOfficer = (authRepository.provisionLocalDemoAccount(
            "Palesa", "Dlamini", "hr.cert@msmp.gov", "0117000055", "HrCert1!",
            UserRoleType.HR_OFFICER, AccountStatus.ACTIVE
        ) as DemoProvisionResult.Success).user

        val elecDept = employeeDeptRepo.observeAllDepartments().first().first { it.departmentCode == "ELECTRICITY" }
        val today = LocalDate.now().toEpochDay()

        val empId = (employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-EL-777",
                firstName = "Mandla",
                lastName = "Zulu",
                email = "mandla.zulu@msmp.local",
                phoneNumber = "0117000777",
                departmentId = elecDept.departmentId,
                jobTitle = "Electrical Technician",
                startDateEpochDay = today - 100L,
                workLocation = "Substation North"
            )
        ) as OrganisationActionResult.Success).recordId!!

        // Duplicate person email must fail even with a distinct employee number
        val dupEmailRes = employeeDeptRepo.registerOrUpdateEmployee(
            actorUserId = hrOfficer.userId,
            input = UpsertEmployeeInput(
                employeeNumber = "EMP-EL-778",
                firstName = "Mandla",
                lastName = "Zulu",
                email = "mandla.zulu@msmp.local",
                phoneNumber = "0117000778",
                departmentId = elecDept.departmentId,
                jobTitle = "Electrical Technician",
                startDateEpochDay = today,
                workLocation = "Substation North"
            )
        )
        assertTrue(dupEmailRes is OrganisationActionResult.Failure)

        // Expiry date earlier than issued date must be rejected
        val invalidCertRes = employeeDeptRepo.addEmployeeCertification(
            actorUserId = hrOfficer.userId,
            input = AddEmployeeCertificationInput(
                employeeProfileId = empId,
                certificationName = "High Voltage Switching",
                issuingAuthority = "ESKOM Academy",
                certificateNumber = "HV-2026-1",
                issuedDateEpochDay = today,
                expiryDateEpochDay = today - 10L,
                status = CertificationStatus.ACTIVE
            )
        )
        assertTrue(invalidCertRes is OrganisationActionResult.Failure)

        val validCertRes = employeeDeptRepo.addEmployeeCertification(
            actorUserId = hrOfficer.userId,
            input = AddEmployeeCertificationInput(
                employeeProfileId = empId,
                certificationName = "High Voltage Switching",
                issuingAuthority = "ESKOM Academy",
                certificateNumber = "HV-2026-1",
                issuedDateEpochDay = today - 30L,
                expiryDateEpochDay = today + 20L,
                status = CertificationStatus.ACTIVE
            )
        )
        assertTrue(validCertRes is OrganisationActionResult.Success)

        val reloaded = employeeDeptRepo.observeEmployeeDetail(empId).first()!!
        assertEquals(1, reloaded.certifications.size)
        val cert = reloaded.certifications.first()
        assertEquals(today + 20L, cert.expiryDateEpochDay)
        assertEquals(today - 30L, cert.issuedDateEpochDay)
    }
}
