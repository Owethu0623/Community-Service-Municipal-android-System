package com.municipal.msmp.domain

import com.municipal.msmp.core.storage.AttachmentStorageManager
import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.repository.MaintenanceRepositoryImpl
import com.municipal.msmp.domain.model.MaintenanceRequestFilter
import com.municipal.msmp.domain.model.MaintenanceRequestStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MaintenanceModelsTest {

    @Test
    fun allSixteenWorkflowStatuses_haveNonEmptyDescriptionsAndFilterBuckets() {
        assertEquals(16, MaintenanceRequestStatus.entries.size)
        MaintenanceRequestStatus.entries.forEach { status ->
            assertTrue(status.citizenLabel.isNotBlank())
            assertTrue(status.citizenDescription.isNotBlank())
            assertNotNull(status.filterBucket)
            assertFalse(status.filterBucket == MaintenanceRequestFilter.ALL)
        }
    }

    @Test
    fun editAndCancellationRules_matchLifecycleBoundaries() {
        assertTrue(MaintenanceRequestStatus.SUBMITTED.isCitizenEditable)
        assertTrue(MaintenanceRequestStatus.INFORMATION_REQUIRED.isCitizenEditable)
        assertFalse(MaintenanceRequestStatus.IN_PROGRESS.isCitizenEditable)
        assertFalse(MaintenanceRequestStatus.COMPLETED.isCitizenEditable)

        assertTrue(MaintenanceRequestStatus.SUBMITTED.isDirectCancelEligible)
        assertTrue(MaintenanceRequestStatus.UNDER_REVIEW.isDirectCancelEligible)
        assertTrue(MaintenanceRequestStatus.PLANNING.isDirectCancelEligible)

        assertFalse(MaintenanceRequestStatus.ASSIGNED.isDirectCancelEligible)
        assertTrue(MaintenanceRequestStatus.ASSIGNED.isPostAssignmentCancellationRequestEligible)
        assertTrue(MaintenanceRequestStatus.IN_PROGRESS.isPostAssignmentCancellationRequestEligible)

        assertFalse(MaintenanceRequestStatus.COMPLETED.isDirectCancelEligible)
        assertFalse(MaintenanceRequestStatus.COMPLETED.isPostAssignmentCancellationRequestEligible)
    }

    @Test
    fun requestValidationAndAttachmentChecks_enforceConstraints() {
        assertNotNull(ValidationUtils.validateRequestTitle("Bad"))
        assertNull(ValidationUtils.validateRequestTitle("Burst water main on Elm Street"))

        assertNotNull(ValidationUtils.validateRequestDescription("Too short"))
        assertNull(
            ValidationUtils.validateRequestDescription(
                "Water is leaking continuously from the municipal valve outside number 14."
            )
        )

        assertNotNull(ValidationUtils.validateStreetName("1"))
        assertNull(ValidationUtils.validateStreetName("14 Oak Avenue"))

        assertTrue(AttachmentStorageManager.isValidAttachmentMetadata("image/jpeg", 1024L * 500L))
        assertTrue(AttachmentStorageManager.isValidAttachmentMetadata("image/png", 1024L * 1024L))
        assertFalse(AttachmentStorageManager.isValidAttachmentMetadata("application/pdf", 1024L))
        assertFalse(
            AttachmentStorageManager.isValidAttachmentMetadata(
                "image/jpeg",
                AttachmentStorageManager.MAX_ATTACHMENT_SIZE_BYTES + 1L
            )
        )

        assertEquals(
            "MSR-2026-00001",
            MaintenanceRepositoryImpl.formatRequestReference(2026, 1L)
        )
    }
}
