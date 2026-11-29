package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Batch 20 pure-JVM verification of the centralised [MsmpAccessControl] permission matrix,
 * role separation-of-duties boundaries, and inactive-account enforcement across all 16 roles.
 */
class Batch20RoleAccessMatrixTest {

    private fun userWithRole(
        userId: Long = 10L,
        role: UserRoleType,
        status: AccountStatus = AccountStatus.ACTIVE
    ): AuthenticatedUser = AuthenticatedUser(
        userId = userId,
        email = "${role.roleCode.lowercase()}@msmp.gov",
        firstName = "Test",
        lastName = role.displayName,
        fullName = "Test ${role.displayName}",
        phoneNumber = "0110000000",
        nationalIdNumber = null,
        accountStatus = status,
        roles = listOf(role),
        primaryRole = role,
        createdAtEpochMillis = 1_700_000_000_000L
    )

    @Test
    fun allSixteenRoles_areRegisteredAndSeparatedFromPublicRoles() {
        assertEquals(16, UserRoleType.entries.size)
        assertFalse(MsmpAccessControl.PRIVILEGED_STAFF_ROLES.contains(UserRoleType.CITIZEN))
        assertFalse(MsmpAccessControl.PRIVILEGED_STAFF_ROLES.contains(UserRoleType.CANDIDATE))
        assertEquals(14, MsmpAccessControl.PRIVILEGED_STAFF_ROLES.size)
    }

    @Test
    fun citizenAndCandidate_areDeniedAllInternalOperationalAndAdminPermissions() {
        val restrictedPermissions = listOf(
            SystemAdminPermissionCodes.DASHBOARD_SYSTEM_ADMIN_VIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_CONFIG_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW,
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_REPORTS_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            "MAINTENANCE_ADMIN_REVIEW",
            "FACILITY_BOOKING_REVIEW",
            "PROCUREMENT_APPROVE_AND_AWARD"
        )

        listOf(UserRoleType.CITIZEN, UserRoleType.CANDIDATE).forEach { publicRole ->
            val actor = userWithRole(role = publicRole)
            restrictedPermissions.forEach { perm ->
                assertFalse(
                    "Expected $publicRole to be denied $perm",
                    MsmpAccessControl.hasPermission(actor, perm)
                )
            }
            assertFalse(MsmpAccessControl.canViewSystemAdminDashboard(actor))
            assertFalse(MsmpAccessControl.canViewAuditAndSecurityLogs(actor))
            assertNotNull(MsmpAccessControl.validateRoleAssignment(actor, actor.userId, UserRoleType.ADMINISTRATOR))
        }
    }

    @Test
    fun technician_cannotAdministerFinanceOrHrOrSystemAdmin() {
        val technician = userWithRole(role = UserRoleType.TECHNICIAN)
        assertTrue(MsmpAccessControl.hasPermission(technician, "MAINTENANCE_TECH_EXECUTE"))
        assertTrue(MsmpAccessControl.hasPermission(technician, "FIELD_WORK_EXECUTE"))

        listOf(
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_PAYMENT_RECORD",
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_REFUND_MANAGE",
            "FINANCE_REPORTS_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE
        ).forEach { forbidden ->
            assertFalse("Technician must not hold $forbidden", MsmpAccessControl.hasPermission(technician, forbidden))
        }
    }

    @Test
    fun bookingOfficer_cannotVerifyPaymentsOrManageInvoicesOrHr() {
        val bookingOfficer = userWithRole(role = UserRoleType.BOOKING_OFFICER)
        assertTrue(MsmpAccessControl.hasPermission(bookingOfficer, "FACILITY_BOOKING_REVIEW"))
        assertTrue(MsmpAccessControl.hasPermission(bookingOfficer, "FACILITY_ADMIN_MANAGE"))

        listOf(
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_PAYMENT_RECORD",
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_REFUND_MANAGE",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE"
        ).forEach { forbidden ->
            assertFalse("Booking Officer must not hold $forbidden", MsmpAccessControl.hasPermission(bookingOfficer, forbidden))
        }
    }

    @Test
    fun financeOfficer_cannotAccessHrEmployeeOrRecruitmentManagement() {
        val financeOfficer = userWithRole(role = UserRoleType.FINANCE_OFFICER)
        assertTrue(MsmpAccessControl.hasPermission(financeOfficer, "FINANCE_INVOICE_MANAGE"))
        assertTrue(MsmpAccessControl.hasPermission(financeOfficer, "FINANCE_PAYMENT_VERIFY"))
        assertTrue(MsmpAccessControl.hasPermission(financeOfficer, "FINANCE_REPORTS_VIEW"))

        listOf(
            "DASHBOARD_HR_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE
        ).forEach { forbidden ->
            assertFalse("Finance Officer must not hold HR/Admin $forbidden", MsmpAccessControl.hasPermission(financeOfficer, forbidden))
        }
    }

    @Test
    fun auditor_hasReadOnlyVisibilityAcrossReportsAndAuditLogsWithoutWriteAuthority() {
        val auditor = userWithRole(role = UserRoleType.AUDITOR)
        listOf(
            SystemAdminPermissionCodes.DASHBOARD_AUDIT_VIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW,
            SystemAdminPermissionCodes.SYS_ADMIN_SECURITY_REVIEW,
            "FINANCE_REPORTS_VIEW",
            "GIS_REPORTS_VIEW",
            "FLEET_REPORTS_VIEW",
            "INVENTORY_VIEW",
            "PROCUREMENT_SENSITIVE_VIEW"
        ).forEach { expected ->
            assertTrue("Auditor should hold read-only $expected", MsmpAccessControl.hasPermission(auditor, expected))
        }
        assertTrue(MsmpAccessControl.canViewAuditAndSecurityLogs(auditor))
        assertFalse(MsmpAccessControl.canManageUsers(auditor))
        assertFalse(MsmpAccessControl.canManageRoles(auditor))
        assertFalse(MsmpAccessControl.canManageSystemConfiguration(auditor))
        assertFalse(MsmpAccessControl.canExportSystemBackup(auditor))

        listOf(
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_REFUND_MANAGE",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "FACILITY_BOOKING_REVIEW",
            "MAINTENANCE_ADMIN_REVIEW",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE
        ).forEach { writePerm ->
            assertFalse("Auditor must remain read-only and never hold $writePerm", MsmpAccessControl.hasPermission(auditor, writePerm))
        }
    }

    @Test
    fun systemAdministrator_managesSecurityWithoutBusinessApprovalsOrSelfModification() {
        val sysAdmin = userWithRole(userId = 1L, role = UserRoleType.SYSTEM_ADMINISTRATOR)
        assertTrue(MsmpAccessControl.canViewSystemAdminDashboard(sysAdmin))
        assertTrue(MsmpAccessControl.canManageUsers(sysAdmin))
        assertTrue(MsmpAccessControl.canManageRoles(sysAdmin))
        assertTrue(MsmpAccessControl.canManageSystemConfiguration(sysAdmin))
        assertTrue(MsmpAccessControl.canExportSystemBackup(sysAdmin))

        // Excluded from business approvals
        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "FINANCE_PAYMENT_VERIFY"))
        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "PROCUREMENT_APPROVE_AND_AWARD"))
        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "MAINTENANCE_ADMIN_REVIEW"))

        // Separation of duties on own account
        assertNotNull(MsmpAccessControl.validateRoleAssignment(sysAdmin, 1L, UserRoleType.FINANCE_OFFICER))
        assertNull(MsmpAccessControl.validateRoleAssignment(sysAdmin, 2L, UserRoleType.FINANCE_OFFICER))
        assertNotNull(MsmpAccessControl.validateStatusChange(sysAdmin, 1L, AccountStatus.DEACTIVATED, "Self deactivation attempt"))
        assertNull(MsmpAccessControl.validateStatusChange(sysAdmin, 2L, AccountStatus.DEACTIVATED, "Employee exited municipality"))
    }

    @Test
    fun inactiveOrSuspendedAccounts_areDeniedPermissionsEvenWithPrivilegedRoles() {
        listOf(AccountStatus.SUSPENDED, AccountStatus.DEACTIVATED, AccountStatus.LOCKED).forEach { blockedStatus ->
            val inactiveFinance = userWithRole(role = UserRoleType.FINANCE_OFFICER, status = blockedStatus)
            val inactiveSysAdmin = userWithRole(role = UserRoleType.SYSTEM_ADMINISTRATOR, status = blockedStatus)

            assertFalse(MsmpAccessControl.hasPermission(inactiveFinance, "FINANCE_PAYMENT_VERIFY"))
            assertFalse(MsmpAccessControl.hasPermission(inactiveFinance, "FINANCE_REPORTS_VIEW"))
            assertFalse(MsmpAccessControl.canManageUsers(inactiveSysAdmin))
            assertFalse(MsmpAccessControl.canViewAuditAndSecurityLogs(inactiveSysAdmin))
        }
    }

    @Test
    fun hrOfficer_holdsHrAndEmployeePermissions_andIsDeniedFinanceProcurementMaintenanceAndDepartmentAdmin() {
        val hrOfficer = userWithRole(role = UserRoleType.HR_OFFICER)
        listOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_HR_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            "ORG_HIERARCHY_VIEW",
            "WORKFORCE_SCHEDULE_MANAGE",
            "WORKFORCE_ATTENDANCE_RECORD"
        ).forEach { expected ->
            assertTrue("Expected HR_OFFICER to hold $expected", MsmpAccessControl.hasPermission(hrOfficer, expected))
        }

        listOf(
            "FINANCE_INVOICE_MANAGE",
            "FINANCE_PAYMENT_RECORD",
            "FINANCE_PAYMENT_VERIFY",
            "FINANCE_REFUND_MANAGE",
            "FINANCE_REPORTS_VIEW",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "MAINTENANCE_ADMIN_REVIEW",
            "MAINTENANCE_SUPERVISOR_VERIFY",
            "ORG_DEPARTMENT_MANAGE",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE,
            SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE
        ).forEach { forbidden ->
            assertFalse("HR_OFFICER must not hold $forbidden", MsmpAccessControl.hasPermission(hrOfficer, forbidden))
        }
        assertFalse(ProcurementPolicy.canAwardRequest(hrOfficer.roleCodes, hrOfficer.userId, 999L))

        val suspendedHr = userWithRole(role = UserRoleType.HR_OFFICER, status = AccountStatus.SUSPENDED)
        assertFalse(MsmpAccessControl.hasPermission(suspendedHr, "HR_VACANCY_MANAGE"))
        assertFalse(MsmpAccessControl.hasPermission(suspendedHr, "HR_RECRUITMENT_REVIEW"))
        assertFalse(MsmpAccessControl.hasPermission(suspendedHr, "ORG_EMPLOYEE_MANAGE"))
    }

    @Test
    fun candidate_holdsApplicantAndSelfWorkspacePermissionsOnly_andIsDeniedWhenInactive() {
        val candidate = userWithRole(role = UserRoleType.CANDIDATE)
        listOf(
            "IDENTITY_SELF_VIEW",
            "DASHBOARD_CANDIDATE_VIEW",
            "HR_APPLICATION_SUBMIT",
            "NOTIFICATIONS_INBOX_VIEW",
            "DOCUMENT_CENTRE_VIEW",
            "DOCUMENT_CENTRE_UPLOAD",
            "DOCUMENT_ACCESS_MANAGE"
        ).forEach { expected ->
            assertTrue("Expected CANDIDATE to hold $expected", MsmpAccessControl.hasPermission(candidate, expected))
        }

        listOf(
            "DASHBOARD_HR_VIEW",
            "DASHBOARD_CITIZEN_VIEW",
            "DASHBOARD_FINANCE_VIEW",
            "HR_VACANCY_MANAGE",
            "HR_RECRUITMENT_REVIEW",
            "ORG_EMPLOYEE_MANAGE",
            "FINANCE_PAYMENT_VERIFY",
            "PROCUREMENT_APPROVE_AND_AWARD",
            "MAINTENANCE_SUPERVISOR_VERIFY",
            SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE
        ).forEach { forbidden ->
            assertFalse("CANDIDATE must not hold $forbidden", MsmpAccessControl.hasPermission(candidate, forbidden))
        }

        listOf(AccountStatus.SUSPENDED, AccountStatus.DEACTIVATED, AccountStatus.LOCKED).forEach { blockedStatus ->
            val blockedCandidate = userWithRole(role = UserRoleType.CANDIDATE, status = blockedStatus)
            assertFalse(MsmpAccessControl.hasPermission(blockedCandidate, "DASHBOARD_CANDIDATE_VIEW"))
            assertFalse(MsmpAccessControl.hasPermission(blockedCandidate, "HR_APPLICATION_SUBMIT"))
            assertFalse(MsmpAccessControl.hasPermission(blockedCandidate, "NOTIFICATIONS_INBOX_VIEW"))
        }
    }
}
