package com.municipal.msmp.core.util

/**
 * Shared input validation helpers for registration, authentication, profile, and password recovery.
 */
object ValidationUtils {

    private val EMAIL_REGEX = Regex(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    )

    private val PHONE_ALLOWED_REGEX = Regex("^[+]?[0-9\\s()-]{7,20}$")
    private val NATIONAL_ID_REGEX = Regex("^[A-Za-z0-9-]{6,20}$")

    fun isValidEmail(email: String): Boolean =
        EMAIL_REGEX.matches(email.trim())

    fun isValidPhoneNumber(phone: String): Boolean {
        val trimmed = phone.trim()
        if (!PHONE_ALLOWED_REGEX.matches(trimmed)) return false
        val digitCount = trimmed.count { it.isDigit() }
        return digitCount in 7..15
    }

    fun isValidOptionalNationalId(nationalId: String): Boolean {
        val trimmed = nationalId.trim()
        return trimmed.isEmpty() || NATIONAL_ID_REGEX.matches(trimmed)
    }

    fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Password is required."
            password.length < 8 -> "Password must be at least 8 characters long."
            else -> null
        }
    }

    /**
     * Retained for Batch 1 compatibility callers.
     */
    fun validateDemoPassword(password: String): String? = validatePassword(password)

    fun validateRequestTitle(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Request title is required."
            trimmed.length < 5 -> "Request title must be at least 5 characters."
            trimmed.length > 100 -> "Request title cannot exceed 100 characters."
            else -> null
        }
    }

    fun validateRequestDescription(description: String): String? {
        val trimmed = description.trim()
        return when {
            trimmed.isEmpty() -> "Problem description is required."
            trimmed.length < 15 -> "Please provide at least 15 characters describing the problem."
            trimmed.length > 1500 -> "Problem description cannot exceed 1,500 characters."
            else -> null
        }
    }

    fun validateStreetName(street: String): String? {
        val trimmed = street.trim()
        return when {
            trimmed.isEmpty() -> "Street name or nearest road is required."
            trimmed.length < 3 -> "Enter a valid street name or road identifier."
            else -> null
        }
    }

    fun validateSuburbOrArea(suburb: String): String? {
        val trimmed = suburb.trim()
        return when {
            trimmed.isEmpty() -> "Suburb or area is required."
            trimmed.length < 2 -> "Enter a valid suburb or area name."
            else -> null
        }
    }

    fun validateLocationDescription(locationDescription: String): String? {
        val trimmed = locationDescription.trim()
        return when {
            trimmed.isEmpty() -> "Location description is required."
            trimmed.length < 5 -> "Provide at least 5 characters describing the exact spot."
            else -> null
        }
    }
}

