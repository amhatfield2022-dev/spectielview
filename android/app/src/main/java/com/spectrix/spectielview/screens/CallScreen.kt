package com.spectrix.spectielview.screens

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
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.StopScreenShare
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam as VideoIcon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.spectrix.spectielview.ui.AmberWarn
import com.spectrix.spectielview.ui.Cyan
import com.spectrix.spectielview.ui.CyanPale
import com.spectrix.spectielview.ui.DangerRed
import com.spectrix.spectielview.ui.GlassCard
import com.spectrix.spectielview.ui.Ink
import com.spectrix.spectielview.ui.InkSoft
import com.spectrix.spectielview.ui.MuseOrb
import com.spectrix.spectielview.ui.PresenceGreen
import kotlinx.coroutines.delay

private enum class ShareState { NotSharing, Sharing, Paused }

/**
 * Call screen shell — matches the approved Call preview. All local UI state:
 * no media flows in the M1 skeleton. When no LiveKit server is configured the
 * screen says so in plain words ("Not connected to a server yet") instead of
 * pretending a real call is live.
 */
@Composable
fun CallScreen(serverConfigured: Boolean, onEnd: () -> Unit) {
    var elapsed by remember { mutableIntStateOf(0) }
    var micOn by remember { mutableStateOf(true) }
    var camOn by remember { mutableStateOf(false) }
    var shareState by remember { mutableStateOf(ShareState.NotSharing) }
    var showShareCard by remember { mutableStateOf(false) }
    var frozen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            elapsed++
        }
    }
    val timer = "%02d:%02d".format(elapsed / 60, elapsed % 60)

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
                        .background(if (serverConfigured) CyanPale else Color(0xFFFEF3C7))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Visibility, contentDescription = null,
                        tint = if (serverConfigured) Cyan else AmberWarn, modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            if (serverConfigured) "On a call with Muse" else "Not connected to a server yet",
                            color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp
                        )
                        Text(
                            if (serverConfigured) "Your screen is not being shared"
                            else "Add a server in Settings to start a real call",
                            color = InkSoft, fontSize = 13.sp
                        )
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
                    .background((if (serverConfigured) PresenceGreen else AmberWarn).copy(alpha = 0.15f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    if (serverConfigured) "● Connected" else "● Not connected",
                    fontSize = 13.sp,
                    color = if (serverConfigured) Color(0xFF15803D) else AmberWarn,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        // Live caption card (shell: shows the state of the conversation in plain words)
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("LIVE CAPTION", fontSize = 11.sp, color = InkSoft, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    when {
                        !serverConfigured -> "This is a preview of the call screen. Connect a server in Settings to start a real call."
                        shareState == ShareState.Sharing -> "\"I can see your screen. Tell me what you'd like help with.\""
                        shareState == ShareState.Paused -> "\"Sharing is paused — I can't see your screen right now.\""
                        frozen -> "\"That's a clear freeze frame — I can read the details.\""
                        else -> "\"I'm here. Tap Share Screen when you're ready and I'll guide you by what's on it.\""
                    },
                    fontSize = 16.sp, color = Ink
                )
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
            ) { micOn = !micOn }
            CallControl(
                icon = if (camOn) VideoIcon else Icons.Filled.VideocamOff,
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
            ) { onEnd() }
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

/** The approved share-confirmation card: four plain-words lines, Start / Not now. */
@Composable
private fun ShareConfirmCard(onDismiss: () -> Unit, onStart: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(76.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color.White, Color(0xFFBDE7F7)))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Visibility, contentDescription = null, tint = Cyan, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(14.dp))
                Text("Share your screen", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink, textAlign = TextAlign.Center)
                Text("with Muse?", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Cyan, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Let Muse see what you're seeing so it can help you, right here in this call.",
                    fontSize = 14.sp, color = InkSoft, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                ShareLine(Icons.Filled.Visibility, "Muse will see everything on this screen")
                ShareLine(Icons.Filled.VerifiedUser, "Banking and password screens stay hidden")
                ShareLine(VideoIcon, "Nothing is recorded")
                ShareLine(Icons.Filled.Schedule, "Sharing stops when the call ends")
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Icon(Icons.Filled.ScreenShare, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Start sharing", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Not now", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                }
                Spacer(Modifier.height(10.dp))
                Text("You can stop sharing at any time", fontSize = 12.sp, color = InkSoft)
            }
        }
    }
}

@Composable
private fun ShareLine(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(CyanPale),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Text(text, fontSize = 15.sp, color = Ink, fontWeight = FontWeight.Medium)
    }
}
