package com.municipal.msmp.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun isValidEmail_acceptsStandardFormatsAndRejectsInvalid() {
        assertTrue(ValidationUtils.isValidEmail("citizen@municipality.gov"))
        assertTrue(ValidationUtils.isValidEmail("staff.member+ops@city.org.za"))
        assertFalse(ValidationUtils.isValidEmail("missing-at-symbol"))
        assertFalse(ValidationUtils.isValidEmail("user@domain"))
        assertFalse(ValidationUtils.isValidEmail(""))
    }

    @Test
    fun isValidPhoneNumber_acceptsValidAndRejectsInvalid() {
        assertTrue(ValidationUtils.isValidPhoneNumber("+27 82 555 0148"))
        assertTrue(ValidationUtils.isValidPhoneNumber("0825550148"))
        assertFalse(ValidationUtils.isValidPhoneNumber("123"))
        assertFalse(ValidationUtils.isValidPhoneNumber("abc-def-ghij"))
    }

    @Test
    fun isValidOptionalNationalId_allowsBlankOrValidAlphanumeric() {
        assertTrue(ValidationUtils.isValidOptionalNationalId(""))
        assertTrue(ValidationUtils.isValidOptionalNationalId("9001015009087"))
        assertFalse(ValidationUtils.isValidOptionalNationalId("12"))
    }

    @Test
    fun validatePassword_enforcesMinimumLength() {
        assertNotNull(ValidationUtils.validatePassword(""))
        assertNotNull(ValidationUtils.validatePassword("short"))
        assertNull(ValidationUtils.validatePassword("LongEnough1"))
    }
}
