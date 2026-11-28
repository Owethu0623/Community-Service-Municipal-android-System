package com.municipal.msmp.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CitizenDashboardModelsTest {

    @Test
    fun extractCitizenInitials_returnsTwoUppercaseInitials_fromFirstAndLastName() {
        assertEquals("LD", extractCitizenInitials("Lerato", "Dlamini", "Lerato Dlamini"))
        assertEquals("TN", extractCitizenInitials("  thabo ", " nkosi ", ""))
    }

    @Test
    fun extractCitizenInitials_fallsBackToFullNameParts_whenFirstOrLastMissing() {
        assertEquals("AM", extractCitizenInitials("", "", "Amina Mokoena"))
        assertEquals("SI", extractCitizenInitials("", "", "Sipho"))
        assertEquals("CT", extractCitizenInitials("", "", ""))
    }

    @Test
    fun allEightServiceShortcuts_areDefinedDistinctly() {
        val ids = CitizenServiceShortcutId.entries
        assertEquals(8, ids.size)
        assertTrue(ids.contains(CitizenServiceShortcutId.REPORT_MAINTENANCE))
        assertTrue(ids.contains(CitizenServiceShortcutId.TRACK_SERVICE_REQUEST))
        assertTrue(ids.contains(CitizenServiceShortcutId.BOOK_FACILITY))
        assertTrue(ids.contains(CitizenServiceShortcutId.SUBMIT_COMPLAINT))
        assertTrue(ids.contains(CitizenServiceShortcutId.APPLY_MUNICIPAL_JOB))
        assertTrue(ids.contains(CitizenServiceShortcutId.VIEW_MUNICIPAL_PROJECTS))
        assertTrue(ids.contains(CitizenServiceShortcutId.VIEW_PUBLIC_ANNOUNCEMENTS))
        assertTrue(ids.contains(CitizenServiceShortcutId.VIEW_MY_DOCUMENTS))
    }
}
