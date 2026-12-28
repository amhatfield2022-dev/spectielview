package com.spectrix.spectielview.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.StopScreenShare
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.spectrix.spectielview.data.SettingsStore
import com.spectrix.spectielview.livekit.CallPhase
import com.spectrix.spectielview.livekit.CallSession
import com.spectrix.spectielview.shared.AmberWarn
import com.spectrix.spectielview.shared.Cyan
import com.spectrix.spectielview.shared.CyanPale
import com.spectrix.spectielview.shared.DangerRed
import com.spectrix.spectielview.shared.GlassCard
import com.spectrix.spectielview.shared.Ink
import com.spectrix.spectielview.shared.InkSoft
import com.spectrix.spectielview.shared.MuseOrb
import com.spectrix.spectielview.shared.PresenceGreen
import kotlinx.coroutines.delay

private enum class ShareState { NotSharing, Sharing, Paused }

/**
 * Call screen — matches the approved Call preview.
 *
 * With a server saved in Settings this is a REAL call: entering the screen
 * asks for the microphone permission, then CallSession connects to LiveKit
 * and publishes the mic. The chip, timer and Mic button are driven by the
 * real connection state; a failed connect lands in a plain-words Broken
 * state with a way back — never a crash or a silent hang.
 *
 * With no server saved, behaviour is exactly the M1 preview: local UI state
 * only, and the screen says "Not connected to a server yet".
 *
 * Share Screen keeps its M1 local confirmation/banner behaviour (the real
 * screen track is M2).
 */
@Composable
fun CallScreen(store: SettingsStore, onEnd: () -> Unit) {
    val context = LocalContext.current
    val serverConfigured = remember { store.isConfigured() }
    val serverUrl = remember { store.serverUrl }
    val serverToken = remember { store.token }

    val session = remember { CallSession(context) }
    val phase by session.phase.collectAsState()
    val liveMicOn by session.micEnabled.collectAsState()
    val failureReason by session.failureReason.collectAsState()

    var permissionDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDenied = false
            session.start(serverUrl, serverToken)
        } else {
            permissionDenied = true
        }
    }

    fun startWithPermission() {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            permissionDenied = false
            session.start(serverUrl, serverToken)
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(Unit) {
        if (serverConfigured) startWithPermission()
    }
    DisposableEffect(Unit) {
        onDispose { session.end() }
    }

    var elapsed by remember { mutableIntStateOf(0) }
    var previewMicOn by remember { mutableStateOf(true) }
    var camOn by remember { mutableStateOf(false) }
    var shareState by remember { mutableStateOf(ShareState.NotSharing) }
    var showShareCard by remember { mutableStateOf(false) }
    var frozen by remember { mutableStateOf(false) }

    LaunchedEffect(serverConfigured, phase) {
        if (!serverConfigured) {
            // M1 preview behaviour: the timer simply counts up.
            while (true) {
                delay(1000)
                elapsed++
            }
        } else if (phase == CallPhase.Connected) {
            // Real timer: counts from the actual moment of connection.
            while (true) {
                elapsed = ((SystemClock.elapsedRealtime() - session.connectedAtMillis) / 1000).toInt()
                delay(250)
            }
        }
    }
    val timer = "%02d:%02d".format(elapsed / 60, elapsed % 60)
    val micOn = if (serverConfigured) liveMicOn else previewMicOn
    val connected = serverConfigured && phase == CallPhase.Connected
    val connecting = serverConfigured && !permissionDenied &&
        (phase == CallPhase.Connecting || phase == CallPhase.Idle)
    val broken = serverConfigured && phase == CallPhase.Failed

    fun endCall() {
        session.end()
        onEnd()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBFE), Color(0xFFEAF6FC))))
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 20.dp)
    ) {
        // Top banner: sharing state (approved look) or plain-words connection state.
        when (shareState) {
            ShareState.Sharing, ShareState.Paused -> {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(Cyan).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (shareState == ShareState.Sharing) "Sharing your screen" else "Sharing paused",
                            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Text("You're sharing with Muse", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    }
                    Button(
                        onClick = {
                            shareState = if (shareState == ShareState.Sharing) ShareState.Paused else ShareState.Sharing
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ink)
                    ) {
                        Icon(
                            if (shareState == ShareState.Sharing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null, modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (shareState == ShareState.Sharing) "Pause" else "Resume", fontWeight = FontWeight.Bold)
                    }
                }
            }
            ShareState.NotSharing -> {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(
                            when {
                                broken -> Color(0xFFFEE2E2)
                                !serverConfigured || permissionDenied -> Color(0xFFFEF3C7)
                                else -> CyanPale
                            }
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Visibility, contentDescription = null,
                        tint = if (connected) Cyan else AmberWarn, modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            when {
                                broken -> "Call didn't connect"
                                permissionDenied -> "Microphone permission needed"
                                !serverConfigured -> "Not connected to a server yet"
                                connecting -> "Connecting…"
                                else -> "On a call with Muse"
                            },
                            color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Text(
                            when {
                                broken -> failureReason
                                    ?: "Something went wrong while connecting."
                                permissionDenied ->
                                    "SpectielView needs the microphone to make a call. Tap Try again and allow it."
                                !serverConfigured -> "Add a server in Settings to start a real call"
                                connecting -> "Joining the call server…"
                                else -> "Your screen is not being shared"
                            },
                            color = InkSoft, fontSize = 13.sp
                        )
                    }
                    if (permissionDenied) {
                        Button(
                            onClick = { startWithPermission() },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White)
                        ) { Text("Try again", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            MuseOrb(170.dp)
        }
        Spacer(Modifier.height(16.dp))
        Text("Muse", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Text("AI contact", fontSize = 15.sp, color = InkSoft,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(timer, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, color = Ink,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.clip(RoundedCornerShape(50))
                    .background(
                        (when {
                            connected -> PresenceGreen
                            broken -> DangerRed
                            else -> AmberWarn
                        }).copy(alpha = 0.15f)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    when {
                        connected -> "● Connected"
                        connecting -> "● Connecting…"
                        else -> "● Not connected"
                    },
                    fontSize = 13.sp,
                    color = when {
                        connected -> Color(0xFF15803D)
                        broken -> DangerRed
                        else -> AmberWarn
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        // Live caption card (shows the state of the conversation in plain words)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("LIVE CAPTION", fontSize = 11.sp, color = InkSoft, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        broken -> failureReason
                            ?: "The call couldn't connect. You can try again or go back to Contacts."
                        permissionDenied ->
                            "The microphone is off for SpectielView, so the call can't start. Tap Try again above and allow the microphone."
                        !serverConfigured -> "This is a preview of the call screen. Connect a server in Settings to start a real call."
                        connecting -> "Connecting to the call server…"
                        shareState == ShareState.Sharing -> "\"I can see your screen. Tell me what you'd like help with.\""
                        shareState == ShareState.Paused -> "\"Sharing is paused — I can't see your screen right now.\""
                        frozen -> "\"That's a clear freeze frame — I can read the details.\""
                        else -> "\"I'm here. Tap Share Screen when you're ready and I'll guide you by what's on it.\""
                    },
                    fontSize = 16.sp, color = Ink
                )
            }
        }

        if (broken) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { startWithPermission() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Try again", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                Button(
                    onClick = { endCall() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Ink),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Back to Contacts", fontSize = 15.sp, fontWeight = FontWeight.Bold) }
            }
        }

        if (shareState != ShareState.NotSharing) {
            Spacer(Modifier.height(12.dp))
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Monitor, contentDescription = null, tint = Cyan)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Screen shared", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text(
                            if (shareState == ShareState.Paused) "Paused" else "This device's screen",
                            fontSize = 13.sp, color = InkSoft
                        )
                    }
                    Box(modifier = Modifier.size(9.dp).clip(CircleShape)
                        .background(if (shareState == ShareState.Paused) AmberWarn else PresenceGreen))
                }
            }
        }

        Spacer(Modifier.weight(1f))

        // Big reachable controls, as approved.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            CallControl(
                icon = if (micOn) Icons.Filled.Mic else Icons.Filled.MicOff,
                label = "Mic", active = micOn
            ) {
                if (serverConfigured) session.setMic(!liveMicOn) else previewMicOn = !previewMicOn
            }
            CallControl(
                icon = if (camOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                label = "Camera", active = camOn
            ) { camOn = !camOn }
            CallControl(
                icon = if (shareState == ShareState.NotSharing) Icons.Filled.ScreenShare else Icons.Filled.StopScreenShare,
                label = "Share Screen", active = shareState != ShareState.NotSharing, primary = true
            ) {
                if (shareState == ShareState.NotSharing) showShareCard = true
                else shareState = ShareState.NotSharing
            }
            CallControl(
                icon = Icons.Filled.AcUnit,
                label = "Freeze Frame", active = frozen
            ) { if (shareState == ShareState.Sharing) frozen = !frozen }
            CallControl(
                icon = Icons.Filled.CallEnd,
                label = "End", active = false, danger = true
            ) { endCall() }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Lock, contentDescription = null, tint = InkSoft, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                if (shareState == ShareState.NotSharing) "Nothing is being shared right now"
                else "AI is viewing your shared screen",
                fontSize = 12.sp, color = InkSoft
            )
        }
    }

    if (showShareCard) {
        ShareConfirmCard(
            onDismiss = { showShareCard = false },
            onStart = {
                showShareCard = false
                shareState = ShareState.Sharing
                frozen = false
            }
        )
    }
}

@Composable
private fun CallControl(
    icon: ImageVector,
    label: String,
    active: Boolean,
    primary: Boolean = false,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    danger -> DangerRed
                    primary -> Cyan
                    active -> CyanPale
                    else -> Color.White
                },
                contentColor = when {
                    danger || primary -> Color.White
                    active -> Cyan
                    else -> Ink
                }
            ),
            modifier = Modifier.size(58.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 11.sp, color = if (primary) Cyan else Ink, fontWeight = FontWeight.Medium)
    }
}
