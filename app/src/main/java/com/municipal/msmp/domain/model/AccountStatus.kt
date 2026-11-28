package com.municipal.msmp.domain.model

/**
 * Account lifecycle statuses enforced during authentication and session restoration.
 */
enum class AccountStatus(
    val code: String,
    val displayName: String
) {
    ACTIVE("ACTIVE", "Active"),
    SUSPENDED("SUSPENDED", "Suspended"),
    DEACTIVATED("DEACTIVATED", "Deactivated"),
    LOCKED("LOCKED", "Locked");

    companion object {
        fun fromCode(code: String): AccountStatus =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ACTIVE
    }
}
