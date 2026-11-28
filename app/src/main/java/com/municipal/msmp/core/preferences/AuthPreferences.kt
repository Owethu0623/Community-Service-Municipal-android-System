package com.municipal.msmp.core.preferences

import android.content.Context
import android.content.SharedPreferences

/**
 * Stores non-sensitive sign-in convenience preferences (Remember Me flag, remembered email,
 * and opaque local session token when Remember Me is enabled).
 * Passwords or password hashes are strictly excluded from SharedPreferences.
 */
class AuthPreferences(context: Context) {

    private val preferences: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun isRememberMeEnabled(): Boolean =
        preferences.getBoolean(KEY_REMEMBER_ME, false)

    fun getRememberedEmail(): String =
        if (isRememberMeEnabled()) {
            preferences.getString(KEY_REMEMBERED_EMAIL, "").orEmpty()
        } else {
            ""
        }

    fun getRememberedSessionToken(): String? =
        if (isRememberMeEnabled()) {
            preferences.getString(KEY_SESSION_TOKEN, null)
        } else {
            null
        }

    fun saveRememberMe(enabled: Boolean, email: String, sessionToken: String?) {
        preferences.edit().apply {
            putBoolean(KEY_REMEMBER_ME, enabled)
            if (enabled) {
                putString(KEY_REMEMBERED_EMAIL, email.trim())
                if (!sessionToken.isNullOrBlank()) {
                    putString(KEY_SESSION_TOKEN, sessionToken)
                }
            } else {
                remove(KEY_REMEMBERED_EMAIL)
                remove(KEY_SESSION_TOKEN)
            }
            apply()
        }
    }

    fun clearActiveSessionToken() {
        preferences.edit()
            .remove(KEY_SESSION_TOKEN)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "msmp_auth_preferences"
        const val KEY_REMEMBER_ME = "remember_me_enabled"
        const val KEY_REMEMBERED_EMAIL = "remembered_email"
        const val KEY_SESSION_TOKEN = "active_session_token"
    }
}
