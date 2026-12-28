package com.spectrix.spectielview.data

import android.content.Context

/**
 * Muse's permission choices — saved/loaded only here (AGENTS.md rule 3).
 * Registered keys: `perm_see_screen`, `perm_speak`, `perm_remember`,
 * `perm_tools`, `sharing_mode` (0 = ask every time, 1 = this call only,
 * 2 = don't allow). Defaults match the approved Permissions preview.
 */
class PermissionsStore(context: Context) {
    private val prefs = context.getSharedPreferences("spectielview_permissions", Context.MODE_PRIVATE)

    var seeScreen: Boolean
        get() = prefs.getBoolean("perm_see_screen", true)
        set(value) = prefs.edit().putBoolean("perm_see_screen", value).apply()

    var speak: Boolean
        get() = prefs.getBoolean("perm_speak", true)
        set(value) = prefs.edit().putBoolean("perm_speak", value).apply()

    var remember: Boolean
        get() = prefs.getBoolean("perm_remember", false)
        set(value) = prefs.edit().putBoolean("perm_remember", value).apply()

    var useTools: Boolean
        get() = prefs.getBoolean("perm_tools", false)
        set(value) = prefs.edit().putBoolean("perm_tools", value).apply()

    var sharingMode: Int
        get() = prefs.getInt("sharing_mode", 0)
        set(value) = prefs.edit().putInt("sharing_mode", value).apply()
}
