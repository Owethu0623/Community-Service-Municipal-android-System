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

    fun validateEventType(eventType: String): String? {
        val trimmed = eventType.trim()
        return when {
            trimmed.isEmpty() -> "Event type is required."
            trimmed.length < 3 -> "Event type must be at least 3 characters."
            trimmed.length > 80 -> "Event type cannot exceed 80 characters."
            else -> null
        }
    }

    fun validateEventDescription(description: String): String? {
        val trimmed = description.trim()
        return when {
            trimmed.isEmpty() -> "Event description or purpose is required."
            trimmed.length < 10 -> "Please provide at least 10 characters describing the event purpose."
            trimmed.length > 1500 -> "Event description cannot exceed 1,500 characters."
            else -> null
        }
    }

    fun validateEstimatedAttendees(attendees: Int?, facilityCapacity: Int): String? {
        return when {
            attendees == null || attendees <= 0 -> "Estimated attendees must be at least 1."
            attendees > facilityCapacity ->
                "Estimated attendees ($attendees) exceeds facility capacity ($facilityCapacity)."
            else -> null
        }
    }

    fun validateBookingTimeRange(startMinutes: Int, endMinutes: Int): String? {
        return when {
            startMinutes < 0 || endMinutes > 1440 -> "Booking times must fall within a valid 24-hour day."
            startMinutes >= endMinutes -> "End time must be after start time."
            (endMinutes - startMinutes) < 60 -> "Minimum booking duration is 1 hour."
            else -> null
        }
    }

    fun validateRejectionReason(reason: String): String? {
        val trimmed = reason.trim()
        return when {
            trimmed.isEmpty() -> "A reason is required when rejecting an application."
            trimmed.length < 10 -> "Please provide a clear explanation of at least 10 characters."
            else -> null
        }
    }

    fun validateVacancyTitle(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Job title is required."
            trimmed.length < 3 -> "Job title must be at least 3 characters."
            trimmed.length > 120 -> "Job title cannot exceed 120 characters."
            else -> null
        }
    }

    fun validateVacancyDescription(description: String): String? {
        val trimmed = description.trim()
        return when {
            trimmed.isEmpty() -> "Role description is required."
            trimmed.length < 20 -> "Role description must be at least 20 characters."
            trimmed.length > 3000 -> "Role description cannot exceed 3,000 characters."
            else -> null
        }
    }

    fun validateVacancyDates(openingDateEpochDay: Long, closingDateEpochDay: Long): String? {
        return when {
            openingDateEpochDay <= 0L || closingDateEpochDay <= 0L -> "Opening and closing dates are required."
            closingDateEpochDay < openingDateEpochDay -> "Closing date cannot be earlier than opening date."
            else -> null
        }
    }

    fun validateSalaryRange(minCents: Long?, maxCents: Long?): String? {
        if (minCents == null && maxCents == null) return null
        if (minCents != null && minCents < 0L) return "Minimum salary cannot be negative."
        if (maxCents != null && maxCents < 0L) return "Maximum salary cannot be negative."
        if (minCents != null && maxCents != null && minCents > maxCents) {
            return "Maximum salary must be greater than or equal to minimum salary."
        }
        return null
    }

    fun validateMotivationSummary(motivation: String): String? {
        val trimmed = motivation.trim()
        return when {
            trimmed.isEmpty() -> "Motivation statement is required."
            trimmed.length < 25 -> "Motivation statement must be at least 25 characters."
            trimmed.length > 3000 -> "Motivation statement cannot exceed 3,000 characters."
            else -> null
        }
    }

    fun validateEvaluationScore(score: Int?, label: String): String? {
        return when {
            score == null -> "$label score is required."
            score !in 0..100 -> "$label score must be between 0 and 100."
            else -> null
        }
    }

    fun validateDecisionNotes(notes: String, label: String = "Decision notes"): String? {
        val trimmed = notes.trim()
        return when {
            trimmed.isEmpty() -> "$label are required."
            trimmed.length < 5 -> "$label must be at least 5 characters."
            else -> null
        }
    }

    fun validateDepartmentCode(code: String): String? {
        val trimmed = code.trim().uppercase()
        return when {
            trimmed.isEmpty() -> "Department code is required."
            !Regex("^[A-Z0-9_]{2,32}$").matches(trimmed) ->
                "Department code must be 2–32 uppercase letters, digits, or underscores."
            else -> null
        }
    }

    fun validateDepartmentName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Department name is required."
            trimmed.length < 2 -> "Department name must be at least 2 characters."
            trimmed.length > 80 -> "Department name cannot exceed 80 characters."
            else -> null
        }
    }

    fun validateEmployeeNumber(employeeNumber: String): String? {
        val trimmed = employeeNumber.trim().uppercase()
        return when {
            trimmed.isEmpty() -> "Employee number is required."
            !Regex("^[A-Z0-9-]{3,24}$").matches(trimmed) ->
                "Employee number must be 3–24 uppercase letters, numbers, or hyphens."
            else -> null
        }
    }

    fun validateJobTitle(jobTitle: String): String? {
        val trimmed = jobTitle.trim()
        return when {
            trimmed.isEmpty() -> "Job title is required."
            trimmed.length < 2 -> "Job title must be at least 2 characters."
            trimmed.length > 100 -> "Job title cannot exceed 100 characters."
            else -> null
        }
    }

    fun validateTransferReason(reason: String): String? {
        val trimmed = reason.trim()
        return when {
            trimmed.isEmpty() -> "Reason for transfer or promotion is required."
            trimmed.length < 5 -> "Please enter at least 5 characters explaining the change."
            else -> null
        }
    }

    fun validateInvoiceTitle(title: String): String? {
        val trimmed = title.trim()
        return when {
            trimmed.isEmpty() -> "Invoice title is required."
            trimmed.length < 4 -> "Invoice title must be at least 4 characters."
            trimmed.length > 140 -> "Invoice title cannot exceed 140 characters."
            else -> null
        }
    }

    fun validatePaymentReference(reference: String): String? {
        val trimmed = reference.trim()
        return when {
            trimmed.isEmpty() -> "Payment reference is required."
            trimmed.length < 4 -> "Payment reference must be at least 4 characters."
            trimmed.length > 64 -> "Payment reference cannot exceed 64 characters."
            !Regex("^[A-Za-z0-9._/-]{4,64}$").matches(trimmed) ->
                "Payment reference may only contain letters, digits, hyphens, slashes, dots, or underscores."
            else -> null
        }
    }

    fun validateFinanceReason(reason: String, label: String = "Reason"): String? {
        val trimmed = reason.trim()
        return when {
            trimmed.isEmpty() -> "$label is required."
            trimmed.length < 5 -> "$label must be at least 5 characters."
            trimmed.length > 500 -> "$label cannot exceed 500 characters."
            else -> null
        }
    }
}


