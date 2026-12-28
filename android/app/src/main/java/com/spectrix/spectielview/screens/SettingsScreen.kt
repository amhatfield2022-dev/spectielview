package com.spectrix.spectielview.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spectrix.spectielview.data.SettingsStore
import com.spectrix.spectielview.shared.Cyan
import com.spectrix.spectielview.shared.GlassCard
import com.spectrix.spectielview.shared.Ink
import com.spectrix.spectielview.shared.InkSoft
import com.spectrix.spectielview.shared.PresenceGreen

/**
 * Settings — includes the LiveKit server entry (URL + token, saved locally).
 * The app never requires a server: with none saved, every screen still works
 * and call screens show "Not connected to a server yet".
 */
@Composable
fun SettingsScreen(store: SettingsStore) {
    var url by remember { mutableStateOf(store.serverUrl) }
    var token by remember { mutableStateOf(store.token) }
    var savedTick by remember { mutableStateOf(false) }
    // About shows the version the package actually carries — never hardcoded.
    val context = androidx.compose.ui.platform.LocalContext.current
    val realVersion = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        } catch (e: Exception) {
            null
        }
    } ?: "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBFE), Color(0xFFEAF6FC))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        Text("Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("Call server (LiveKit)", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "SpectielView joins a LiveKit server for real calls. You don't need one yet — " +
                        "every screen works without it, and calls will simply say \"Not connected to a server yet\".",
                    fontSize = 14.sp, color = InkSoft
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it; savedTick = false },
                    label = { Text("Server URL") },
                    placeholder = { Text("wss://your-server.livekit.cloud") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it; savedTick = false },
                    label = { Text("Access token") },
                    placeholder = { Text("Paste a room token") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        store.serverUrl = url
                        store.token = token
                        savedTick = true
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Save server settings", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                val configured = store.isConfigured()
                Text(
                    when {
                        savedTick && configured -> "Saved. A server is set — calls now connect for real."
                        savedTick -> "Saved. No server set yet, so calls stay in preview."
                        configured -> "A server is saved on this device."
                        else -> "No server saved yet."
                    },
                    fontSize = 13.sp,
                    color = if (configured) Color(0xFF15803D) else InkSoft
                )
                if (configured) {
                    Text("● Server configured", fontSize = 13.sp, color = PresenceGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("About", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                Spacer(Modifier.height(6.dp))
                Text("SpectielView by Spectrix", fontSize = 14.sp, color = Ink)
                Text("Version $realVersion", fontSize = 13.sp, color = InkSoft)
                Text("Created by Aaron Hatfield (Airen). Clean-room design.", fontSize = 13.sp, color = InkSoft)
            }
        }
    }
}

/** Calls tab placeholder — no call history in the skeleton. */
@Composable
fun CallsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBFE), Color(0xFFEAF6FC))))
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        Text("Calls", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("No calls yet", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                Text("Calls you make will show up here.", fontSize = 14.sp, color = InkSoft)
            }
        }
    }
}
