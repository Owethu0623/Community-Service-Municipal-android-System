package com.municipal.msmp.domain.model

import com.municipal.msmp.core.storage.AttachmentStorageManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationDocumentModelsTest {

    private fun testUser(
        userId: Long,
        vararg roles: UserRoleType
    ): AuthenticatedUser {
        val roleList = roles.toList()
        return AuthenticatedUser(
            userId = userId,
            email = "user$userId@msmp.local",
            firstName = "Test",
            lastName = "User$userId",
            fullName = "Test User$userId",
            phoneNumber = "082000000$userId",
            nationalIdNumber = null,
            accountStatus = AccountStatus.ACTIVE,
            roles = roleList,
            primaryRole = roleList.first(),
            createdAtEpochMillis = 1_700_000_000_000L
        )
    }

    @Test
    fun notificationCategoriesAndDocumentCategories_coverAllRequiredDomainScopes() {
        assertEquals(
            setOf(
                "MAINTENANCE",
                "ASSIGNMENTS",
                "VERIFICATION",
                "BOOKINGS",
                "INVOICES",
                "PAYMENTS",
                "RECRUITMENT",
                "COMPLAINTS",
                "PROCUREMENT",
                "PROJECTS",
                "COMPLIANCE"
            ),
            NotificationCategory.entries.map { it.code }.toSet()
        )
        assertEquals(
            setOf(
                "IDENTITY",
                "RECRUITMENT",
                "CONTRACTS",
                "INVOICES",
                "PAYMENT_EVIDENCE",
                "MAINTENANCE",
                "BOOKINGS",
                "PROCUREMENT",
                "COMPLIANCE",
                "PROJECTS"
            ),
            DocumentCategoryCode.entries.map { it.code }.toSet()
        )
    }

    @Test
    fun documentAccessPolicy_enforcesConfidentialityAndRoleRestrictions() {
        val ownerCitizen = testUser(10L, UserRoleType.CITIZEN)
        val otherCitizen = testUser(11L, UserRoleType.CITIZEN)
        val hrOfficer = testUser(20L, UserRoleType.HR_OFFICER)
        val adminOfficer = testUser(21L, UserRoleType.ADMINISTRATOR)
        val bookingOfficer = testUser(22L, UserRoleType.BOOKING_OFFICER)

        // Owner confidential document: ONLY owner unless explicitly granted
        assertTrue(
            DocumentAccessPolicy.canViewDocument(
                actingUser = ownerCitizen,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                categoryAllowedRoles = setOf(UserRoleType.HR_OFFICER),
                activeGrants = emptyList()
            )
        )
        assertFalse(
            DocumentAccessPolicy.canViewDocument(
                actingUser = otherCitizen,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                categoryAllowedRoles = setOf(UserRoleType.HR_OFFICER),
                activeGrants = emptyList()
            )
        )
        assertFalse(
            DocumentAccessPolicy.canViewDocument(
                actingUser = adminOfficer,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                categoryAllowedRoles = setOf(UserRoleType.HR_OFFICER),
                activeGrants = emptyList()
            )
        )

        // Role-restricted recruitment document: HR allowed, unrelated Booking Officer blocked
        assertTrue(
            DocumentAccessPolicy.canViewDocument(
                actingUser = hrOfficer,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
                categoryAllowedRoles = DocumentCategoryCode.RECRUITMENT.allowedStaffRoles,
                activeGrants = emptyList()
            )
        )
        assertFalse(
            DocumentAccessPolicy.canViewDocument(
                actingUser = bookingOfficer,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
                categoryAllowedRoles = DocumentCategoryCode.RECRUITMENT.allowedStaffRoles,
                activeGrants = emptyList()
            )
        )

        // Internal staff document: staff allowed, citizens/candidates blocked
        assertTrue(
            DocumentAccessPolicy.canViewDocument(
                actingUser = bookingOfficer,
                ownerUserId = 20L,
                confidentiality = DocumentConfidentialityLevel.INTERNAL_STAFF,
                categoryAllowedRoles = emptySet(),
                activeGrants = emptyList()
            )
        )
        assertFalse(
            DocumentAccessPolicy.canViewDocument(
                actingUser = ownerCitizen,
                ownerUserId = 20L,
                confidentiality = DocumentConfidentialityLevel.INTERNAL_STAFF,
                categoryAllowedRoles = emptySet(),
                activeGrants = emptyList()
            )
        )
    }

    @Test
    fun documentAccessPolicy_enforcesExplicitGrantsAndUploadValidation() {
        val owner = testUser(10L, UserRoleType.CITIZEN)
        val grantee = testUser(30L, UserRoleType.FINANCE_OFFICER)
        val viewOnlyGrant = DocumentAccessGrantSummary(
            accessId = 1L,
            documentId = 50L,
            granteeUserId = 30L,
            granteeRole = null,
            accessLevel = DocumentAccessLevel.VIEW,
            grantedByUserId = 10L,
            notes = null,
            isActive = true,
            grantedAtEpochMillis = 1_700_000_000_000L
        )
        val uploadGrant = viewOnlyGrant.copy(accessLevel = DocumentAccessLevel.UPLOAD_VERSION)
        val manageGrant = viewOnlyGrant.copy(accessLevel = DocumentAccessLevel.MANAGE_ACCESS)

        assertTrue(
            DocumentAccessPolicy.canViewDocument(
                actingUser = grantee,
                ownerUserId = 10L,
                confidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
                categoryAllowedRoles = emptySet(),
                activeGrants = listOf(viewOnlyGrant)
            )
        )
        assertFalse(DocumentAccessPolicy.canUploadNewVersion(grantee, 10L, listOf(viewOnlyGrant)))
        assertFalse(DocumentAccessPolicy.canManageAccess(grantee, 10L, listOf(uploadGrant)))
        assertTrue(DocumentAccessPolicy.canUploadNewVersion(grantee, 10L, listOf(uploadGrant)))
        assertTrue(DocumentAccessPolicy.canManageAccess(grantee, 10L, listOf(manageGrant)))

        val contractsCategory = DocumentCategorySummary(
            categoryId = 3L,
            categoryCode = DocumentCategoryCode.CONTRACTS,
            displayName = "Contracts",
            description = "Municipal contracts",
            defaultConfidentiality = DocumentConfidentialityLevel.ROLE_RESTRICTED,
            allowedRoles = DocumentCategoryCode.CONTRACTS.allowedStaffRoles,
            citizenUploadAllowed = false
        )
        val identityCategory = DocumentCategorySummary(
            categoryId = 1L,
            categoryCode = DocumentCategoryCode.IDENTITY,
            displayName = "Identity",
            description = "Identity",
            defaultConfidentiality = DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY,
            allowedRoles = DocumentCategoryCode.IDENTITY.allowedStaffRoles,
            citizenUploadAllowed = true
        )

        assertTrue(
            DocumentAccessPolicy.validateUploadPermission(
                owner,
                contractsCategory,
                DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY
            ) != null
        )
        assertTrue(
            DocumentAccessPolicy.validateUploadPermission(
                owner,
                identityCategory,
                DocumentConfidentialityLevel.INTERNAL_STAFF
            ) != null
        )
        assertNull(
            DocumentAccessPolicy.validateUploadPermission(
                owner,
                identityCategory,
                DocumentConfidentialityLevel.CONFIDENTIAL_OWNER_ONLY
            )
        )
    }

    @Test
    fun attachmentStorageValidation_rejectsUnsupportedTypesAndOversizedFiles() {
        assertEquals(
            "application/pdf",
            AttachmentStorageManager.resolveSupportedDocumentMimeType("application/pdf", "id_copy.pdf")
        )
        assertEquals(
            "image/jpeg",
            AttachmentStorageManager.resolveSupportedDocumentMimeType(null, "receipt.jpg")
        )
        assertNull(
            AttachmentStorageManager.resolveSupportedDocumentMimeType("application/x-msdownload", "payload.exe")
        )
        assertTrue(
            AttachmentStorageManager.isValidManagedDocumentMetadata("application/pdf", 1024L)
        )
        assertFalse(
            AttachmentStorageManager.isValidManagedDocumentMetadata("application/pdf", 0L)
        )
        assertFalse(
            AttachmentStorageManager.isValidManagedDocumentMetadata(
                "application/pdf",
                AttachmentStorageManager.MAX_DOCUMENT_CENTRE_SIZE_BYTES + 1L
            )
        )
        assertFalse(
            AttachmentStorageManager.isValidManagedDocumentMetadata("application/zip", 2048L)
        )
    }
}
