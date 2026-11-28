package com.municipal.msmp.domain

import com.municipal.msmp.core.util.ValidationUtils
import com.municipal.msmp.data.repository.FacilityBookingRepositoryImpl
import com.municipal.msmp.domain.model.BookingApplicationStatus
import com.municipal.msmp.domain.model.BookingConfirmationStatus
import com.municipal.msmp.domain.model.BookingPaymentStatus
import com.municipal.msmp.domain.model.FacilityAvailabilityStatus
import com.municipal.msmp.domain.model.FacilityCategory
import com.municipal.msmp.domain.model.FacilityDetail
import com.municipal.msmp.domain.model.FacilityRate
import com.municipal.msmp.domain.model.RateType
import com.municipal.msmp.domain.model.formatCurrencyCents
import com.municipal.msmp.domain.model.formatTimeMinutes
import com.municipal.msmp.domain.model.slotsOverlap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FacilityBookingModelsTest {

    @Test
    fun bookingReferenceFormatter_followsMunicipalStandard() {
        assertEquals("FB-2026-00001", FacilityBookingRepositoryImpl.formatBookingReference(2026, 1L))
        assertEquals("FB-2026-00142", FacilityBookingRepositoryImpl.formatBookingReference(2026, 142L))
    }

    @Test
    fun slotsOverlap_accuratelyDetectsAdjacentVsOverlappingRanges() {
        assertFalse(slotsOverlap(540, 600, 600, 660)) // 09:00-10:00 and 10:00-11:00
        assertFalse(slotsOverlap(600, 660, 540, 600))
        assertTrue(slotsOverlap(540, 660, 600, 720))  // 09:00-11:00 and 10:00-12:00
        assertTrue(slotsOverlap(540, 720, 600, 660))  // contained
    }

    @Test
    fun validationUtils_enforcesBookingFieldRules() {
        assertNotNull(ValidationUtils.validateEventType("ab"))
        assertNull(ValidationUtils.validateEventType("Community Meeting"))

        assertNotNull(ValidationUtils.validateEventDescription("Short"))
        assertNull(ValidationUtils.validateEventDescription("Annual neighborhood safety forum and ward briefing."))

        assertNotNull(ValidationUtils.validateEstimatedAttendees(0, 200))
        assertNotNull(ValidationUtils.validateEstimatedAttendees(250, 200))
        assertNull(ValidationUtils.validateEstimatedAttendees(150, 200))

        assertNotNull(ValidationUtils.validateBookingTimeRange(600, 600))
        assertNotNull(ValidationUtils.validateBookingTimeRange(600, 630)) // under 1 hour
        assertNull(ValidationUtils.validateBookingTimeRange(600, 720))

        assertNotNull(ValidationUtils.validateRejectionReason("No"))
        assertNull(ValidationUtils.validateRejectionReason("Facility reserved for municipal emergency drill."))
    }

    @Test
    fun separatedBookingStatuses_remainDistinctWorkflowDomains() {
        assertTrue(BookingApplicationStatus.APPROVED != BookingApplicationStatus.REJECTED)
        assertEquals("NOT_INVOICED", BookingPaymentStatus.NOT_INVOICED.code)
        assertEquals("PROOF_UPLOADED_UNVERIFIED", BookingPaymentStatus.PROOF_UPLOADED_UNVERIFIED.code)
        assertEquals("NOT_CONFIRMED", BookingConfirmationStatus.NOT_CONFIRMED.code)
        assertFalse(BookingApplicationStatus.REJECTED.allowsCitizenDocumentUpload)
        assertTrue(BookingApplicationStatus.APPROVED.allowsCitizenCancellationOrChange)
    }

    @Test
    fun feeCalculation_usesHourlyAndCapsAtFullDayWhenEightPlusHours() {
        val facility = FacilityDetail(
            facilityId = 1L,
            facilityCode = "FAC-TEST",
            category = FacilityCategory(1L, "HALLS", "Community Halls", "Desc", "HALL", 1, true, true),
            name = "Test Hall",
            description = "Test Description",
            physicalAddress = "1 Civic Road",
            suburbOrArea = "Central",
            municipalWard = "Ward 1",
            capacity = 200,
            features = listOf("Stage"),
            featuresSummary = "Stage",
            availabilityStatus = FacilityAvailabilityStatus.AVAILABLE,
            isActive = true,
            isDemonstrationData = true,
            images = emptyList(),
            operatingHours = emptyList(),
            activeClosures = emptyList(),
            rates = listOf(
                FacilityRate(1L, "Hourly", RateType.HOURLY, 50_000L, "ZAR", null, true, true),
                FacilityRate(2L, "Full Day", RateType.FULL_DAY, 300_000L, "ZAR", null, true, true)
            ),
            requirements = emptyList()
        )
        assertEquals(150_000L, FacilityBookingRepositoryImpl.calculateEstimatedFeeCents(facility, 9 * 60, 12 * 60))
        assertEquals(300_000L, FacilityBookingRepositoryImpl.calculateEstimatedFeeCents(facility, 8 * 60, 17 * 60))
        assertEquals("09:00", formatTimeMinutes(9 * 60))
        assertEquals("R 1,500.00", formatCurrencyCents(150_000L))
    }
}
