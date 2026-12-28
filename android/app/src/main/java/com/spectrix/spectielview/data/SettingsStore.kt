package com.spectrix.spectielview.data

import android.content.Context

/**
 * Server settings persistence — the only place the LiveKit server URL and
 * token are saved/loaded (AGENTS.md rule 3). Keys are the registered ones:
 * `server_url`, `server_token`. Nothing leaves the device; the M1 skeleton
 * never requires a server to be configured.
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
        const val KEY_URL = "server_url"
        const val KEY_TOKEN = "server_token"
    }
}
