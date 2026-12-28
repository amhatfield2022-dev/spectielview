package com.spectrix.spectielview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.spectrix.spectielview.data.SettingsStore
import com.spectrix.spectielview.livekit.CallEngine
import com.spectrix.spectielview.screens.CallScreen
import com.spectrix.spectielview.screens.CallsScreen
import com.spectrix.spectielview.screens.ContactsScreen
import com.spectrix.spectielview.screens.PermissionsScreen
import com.spectrix.spectielview.screens.SettingsScreen
import com.spectrix.spectielview.shared.SpectielViewTheme
import kotlinx.coroutines.launch

private enum class Tab { Contacts, Calls, Settings }
private enum class Route { Contacts, Permissions, Call }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore(this)
        val permissionsStore = com.spectrix.spectielview.data.PermissionsStore(this)
        setContent {
            SpectielViewTheme {
                SpectielApp(store = store, permissionsStore = permissionsStore, onPrepareEngine = { CallEngine.prepareRoom(this) })
            }
        }
    }
}

/**
 * Launch path audit: the app opens straight to Route.Contacts with Tab.Contacts —
 * the Contacts screen — with no tap, login, or server needed.
 *
 * Flow: Contacts -> tap Muse -> Permissions -> Call Muse -> Call screen.
 * Share Screen on the call screen opens the share-confirmation card.
 */
@Composable
private fun SpectielApp(store: SettingsStore, permissionsStore: com.spectrix.spectielview.data.PermissionsStore, onPrepareEngine: () -> Any?) {
    var tab by remember { mutableStateOf(Tab.Contacts) }
    var route by remember { mutableStateOf(Route.Contacts) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Box(modifier = Modifier.fillMaxSize()) {
        when (route) {
            Route.Contacts -> Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = tab == Tab.Contacts,
                            onClick = { tab = Tab.Contacts },
                            icon = { Icon(Icons.Filled.People, contentDescription = "Contacts") },
                            label = { Text("Contacts") }
                        )
                        NavigationBarItem(
                            selected = tab == Tab.Calls,
                            onClick = { tab = Tab.Calls },
                            icon = { Icon(Icons.Filled.Call, contentDescription = "Calls") },
                            label = { Text("Calls") }
                        )
                        NavigationBarItem(
                            selected = tab == Tab.Settings,
                            onClick = { tab = Tab.Settings },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") }
                        )
                    }
                },
                snackbarHost = { SnackbarHost(snackbar) }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    when (tab) {
                        Tab.Contacts -> ContactsScreen(
                            onOpenMuse = { route = Route.Permissions },
                            onUnavailableCall = {
                                scope.launch {
                                    snackbar.showSnackbar("Not connected to a server yet — add one in Settings")
                                }
                            }
                        )
                        Tab.Calls -> CallsScreen()
                        Tab.Settings -> SettingsScreen(store)
                    }
                }
            }
            Route.Permissions -> PermissionsScreen(
                store = permissionsStore,
                onBack = { route = Route.Contacts },
                onCallMuse = {
                    // If a server is configured, warm up the LiveKit engine (no connect in M1).
                    if (store.isConfigured()) {
                        val room = onPrepareEngine()
                        CallEngine.release(room as? io.livekit.android.room.Room)
                    }
                    route = Route.Call
                }
            )
            Route.Call -> CallScreen(
                serverConfigured = store.isConfigured(),
                onEnd = { route = Route.Contacts }
            )
        }
    }
}
