package com.municipal.msmp.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SystemAdminModelsTest {

    private fun actorWith(
        userId: Long = 10L,
        role: UserRoleType = UserRoleType.SYSTEM_ADMINISTRATOR,
        roles: List<UserRoleType> = listOf(role),
        status: AccountStatus = AccountStatus.ACTIVE
    ): AuthenticatedUser = AuthenticatedUser(
        userId = userId,
        email = "${role.roleCode.lowercase()}@msmp.local",
        firstName = "Test",
        lastName = role.displayName,
        fullName = "Test ${role.displayName}",
        phoneNumber = "+27 82 000 0000",
        nationalIdNumber = null,
        accountStatus = status,
        roles = roles,
        primaryRole = role,
        createdAtEpochMillis = 1_700_000_000_000L
    )

    @Test
    fun allSixteenRoles_haveSeededDefaultPermissionsIncludingIdentitySelfView() {
        UserRoleType.entries.forEach { role ->
            val codes = MsmpAccessControl.defaultPermissionCodesForRole(role)
            assertTrue("Expected IDENTITY_SELF_VIEW for $role", codes.contains("IDENTITY_SELF_VIEW"))
            assertTrue("Expected non-empty permissions for $role", codes.isNotEmpty())
        }
    }

    @Test
    fun systemAdministrator_hasPlatformPermissions_and_lacksBusinessApprovalPermissions() {
        val sysAdmin = actorWith(role = UserRoleType.SYSTEM_ADMINISTRATOR)

        assertTrue(MsmpAccessControl.hasPermission(sysAdmin, SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE))
        assertTrue(MsmpAccessControl.hasPermission(sysAdmin, SystemAdminPermissionCodes.SYS_ADMIN_ROLES_MANAGE))
        assertTrue(MsmpAccessControl.hasPermission(sysAdmin, SystemAdminPermissionCodes.SYS_ADMIN_CONFIG_MANAGE))
        assertTrue(MsmpAccessControl.hasPermission(sysAdmin, SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW))
        assertTrue(MsmpAccessControl.hasPermission(sysAdmin, SystemAdminPermissionCodes.SYS_ADMIN_BACKUP_EXPORT))

        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "FINANCE_PAYMENT_VERIFY"))
        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "PROCUREMENT_APPROVE_AND_AWARD"))
        assertFalse(MsmpAccessControl.hasPermission(sysAdmin, "COMPLIANCE_REGISTER_MANAGE"))
    }

    @Test
    fun auditor_hasReadOnlyAuditAndSecurityPermissions_and_cannotMutateUsersConfigOrBackups() {
        val auditor = actorWith(role = UserRoleType.AUDITOR)

        assertTrue(MsmpAccessControl.canViewAuditAndSecurityLogs(auditor))
        assertTrue(MsmpAccessControl.canReviewSecurityEvents(auditor))
        assertTrue(MsmpAccessControl.hasPermission(auditor, SystemAdminPermissionCodes.SYS_ADMIN_AUDIT_VIEW))
        assertTrue(MsmpAccessControl.hasPermission(auditor, SystemAdminPermissionCodes.SYS_ADMIN_SECURITY_REVIEW))

        assertFalse(MsmpAccessControl.canManageUsers(auditor))
        assertFalse(MsmpAccessControl.canManageRoles(auditor))
        assertFalse(MsmpAccessControl.canManageSystemConfiguration(auditor))
        assertFalse(MsmpAccessControl.canExportSystemBackup(auditor))
    }

    @Test
    fun citizenAndInactiveAccounts_areDeniedAllAdminCapabilitiesAndSelfPrivilegeGrant() {
        val citizen = actorWith(userId = 25L, role = UserRoleType.CITIZEN)
        val deactivatedAdmin = actorWith(
            userId = 26L,
            role = UserRoleType.SYSTEM_ADMINISTRATOR,
            status = AccountStatus.DEACTIVATED
        )

        assertFalse(MsmpAccessControl.canManageUsers(citizen))
        assertFalse(MsmpAccessControl.canViewAuditAndSecurityLogs(citizen))
        assertFalse(MsmpAccessControl.canManageUsers(deactivatedAdmin))
        assertFalse(MsmpAccessControl.hasPermission(deactivatedAdmin, SystemAdminPermissionCodes.SYS_ADMIN_USERS_MANAGE))

        val citizenEscalation = MsmpAccessControl.validateRoleAssignment(
            actor = citizen,
            targetUserId = citizen.userId,
            roleToAssign = UserRoleType.SYSTEM_ADMINISTRATOR
        )
        assertNotNull(citizenEscalation)

        val selfAssignment = MsmpAccessControl.validateRoleAssignment(
            actor = actorWith(userId = 10L, role = UserRoleType.SYSTEM_ADMINISTRATOR),
            targetUserId = 10L,
            roleToAssign = UserRoleType.FINANCE_OFFICER
        )
        assertNotNull(selfAssignment)
    }

    @Test
    fun statusChangeAndSettingValidators_enforceSecurityBounds() {
        val sysAdmin = actorWith(userId = 1L, role = UserRoleType.SYSTEM_ADMINISTRATOR)

        assertNotNull(
            MsmpAccessControl.validateStatusChange(
                actor = sysAdmin,
                targetUserId = 1L,
                newStatus = AccountStatus.DEACTIVATED,
                reason = "Attempt self lock"
            )
        )
        assertNotNull(
            MsmpAccessControl.validateStatusChange(
                actor = sysAdmin,
                targetUserId = 2L,
                newStatus = AccountStatus.SUSPENDED,
                reason = "no"
            )
        )
        assertNull(
            MsmpAccessControl.validateStatusChange(
                actor = sysAdmin,
                targetUserId = 2L,
                newStatus = AccountStatus.SUSPENDED,
                reason = "Temporary suspension pending HR verification"
            )
        )

        assertNotNull(
            MsmpAccessControl.validateSettingUpdate(
                valueType = SystemSettingValueType.INTEGER,
                settingKey = "AUTH_MAX_FAILED_ATTEMPTS",
                newValue = "1"
            )
        )
        assertNull(
            MsmpAccessControl.validateSettingUpdate(
                valueType = SystemSettingValueType.INTEGER,
                settingKey = "AUTH_MAX_FAILED_ATTEMPTS",
                newValue = "5"
            )
        )
        assertNotNull(
            MsmpAccessControl.validateSettingUpdate(
                valueType = SystemSettingValueType.CSV,
                settingKey = "DOCUMENT_ALLOWED_EXTENSIONS",
                newValue = "pdf,../exe"
            )
        )
        assertNull(
            MsmpAccessControl.validateSettingUpdate(
                valueType = SystemSettingValueType.CSV,
                settingKey = "DOCUMENT_ALLOWED_EXTENSIONS",
                newValue = "pdf,jpg,png"
            )
        )
    }
}
