package com.spectrix.spectielview.data

import android.content.Context

/**
 * Local-only settings (SharedPreferences). Holds the LiveKit server URL and
 * access token the user types in Settings. Nothing leaves the device; the M1
 * skeleton never requires a server to be configured.
 */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("spectielview_settings", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString(KEY_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_URL, value.trim()).apply()

    var token: String
        get() = prefs.getString(KEY_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_TOKEN, value.trim()).apply()

    fun isConfigured(): Boolean = serverUrl.isNotBlank() && token.isNotBlank()

    private companion object {
        const val KEY_URL = "livekit_url"
        const val KEY_TOKEN = "livekit_token"
    }
}
