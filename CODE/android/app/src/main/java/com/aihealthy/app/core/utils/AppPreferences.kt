package com.aihealthy.app.core.utils

import android.content.Context

/**
 * Lightweight device-level UI preferences (zero external dependencies).
 *
 * IMPORTANT: Do NOT store authentication tokens, passwords, or sensitive health data here.
 * JWT/Refresh tokens must live in encrypted Android Keystore-backed storage once /api/v1 is connected.
 */
class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var hasCompletedOnboarding: Boolean
        get() = prefs.getBoolean(KEY_HAS_COMPLETED_ONBOARDING, false)
        set(value) {
            prefs.edit().putBoolean(KEY_HAS_COMPLETED_ONBOARDING, value).apply()
        }

    companion object {
        private const val PREFS_NAME = "ai_healthy_device_prefs"
        private const val KEY_HAS_COMPLETED_ONBOARDING = "has_completed_onboarding"
    }
}
