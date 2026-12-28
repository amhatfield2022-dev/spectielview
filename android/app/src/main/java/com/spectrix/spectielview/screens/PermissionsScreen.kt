package com.spectrix.spectielview.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spectrix.spectielview.shared.Cyan
import com.spectrix.spectielview.shared.CyanPale
import com.spectrix.spectielview.shared.GlassCard
import com.spectrix.spectielview.shared.Ink
import com.spectrix.spectielview.shared.InkSoft
import com.spectrix.spectielview.shared.MuseOrb
import com.spectrix.spectielview.shared.PresenceGreen
import com.spectrix.spectielview.shared.TypeBadge

/**
 * Muse's AI contact / permission card — matches the approved preview.
 * Defaults: See my screen ON, Speak ON, Remember OFF, Use my tools OFF,
 * Sharing sessions = "Ask me every time". All local UI state in M1.
 */
@Composable
fun PermissionsScreen(store: com.spectrix.spectielview.data.PermissionsStore, onBack: () -> Unit, onCallMuse: () -> Unit) {
    var seeScreen by remember { mutableStateOf(store.seeScreen) }
    var speak by remember { mutableStateOf(store.speak) }
    var rememberSeen by remember { mutableStateOf(store.remember) }
    var useTools by remember { mutableStateOf(store.useTools) }
    var sessionChoice by remember { mutableStateOf(store.sharingMode) } // 0 = ask every time

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBFE), Color(0xFFEAF6FC))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 12.dp, bottom = 24.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Ink)
            }
            Spacer(Modifier.weight(1f))
            Text("SpectielView", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(48.dp))
        }

        Spacer(Modifier.height(8.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            MuseOrb(120.dp, showPresence = true)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Muse", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink,
            modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TypeBadge("AI contact", Cyan)
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(PresenceGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text("● Available", fontSize = 12.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Controls how Muse can help during calls.", fontSize = 14.sp, color = InkSoft,
            modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Spacer(Modifier.height(18.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("What Muse can do", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.weight(1f))
                    Text("Permissions", fontSize = 13.sp, color = Cyan)
                }
                Spacer(Modifier.height(8.dp))
                PermissionToggle(Icons.Filled.Monitor, "See my screen when I share it", "Only when you tap Share screen", seeScreen) { seeScreen = it; store.seeScreen = it }
                PermissionToggle(Icons.Filled.Mic, "Speak during calls", "Muse can talk and respond out loud", speak) { speak = it; store.speak = it }
                PermissionToggle(Icons.Filled.Visibility, "Remember what it sees", "Save details from shared screen for later", rememberSeen) { rememberSeen = it; store.remember = it }
                PermissionToggle(Icons.Filled.Tune, "Use my tools", "Let Muse open apps and take actions for you", useTools) { useTools = it; store.useTools = it }
            }
        }

        Spacer(Modifier.height(14.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Cyan, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sharing sessions", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
                }
                Spacer(Modifier.height(10.dp))
                SessionOption(
                    title = "Ask me every time",
                    subtitle = "I'll ask before Muse can see your screen",
                    selected = sessionChoice == 0
                ) { sessionChoice = 0; store.sharingMode = 0 }
                SessionOption(
                    title = "Allow for this call only",
                    subtitle = "No need to ask again during this call",
                    selected = sessionChoice == 1
                ) { sessionChoice = 1; store.sharingMode = 1 }
                SessionOption(
                    title = "Don't allow",
                    subtitle = "Muse won't see your screen",
                    selected = sessionChoice == 2
                ) { sessionChoice = 2; store.sharingMode = 2 }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(CyanPale).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = Cyan, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Screen sharing stops when the call ends", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        Text("You can change this anytime.", fontSize = 13.sp, color = InkSoft)
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        Text(
            "Your screen is never shared without your tap.", fontSize = 13.sp, color = InkSoft,
            modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Button(
            onClick = onCallMuse,
            shape = RoundedCornerShape(50),
            colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text("Call Muse", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PermissionToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
                .background(if (checked) CyanPale else Color(0xFFEFF3F5)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (checked) Cyan else InkSoft, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(subtitle, fontSize = 13.sp, color = InkSoft)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = Cyan, checkedThumbColor = Color.White)
        )
    }
}

@Composable
private fun SessionOption(title: String, subtitle: String, selected: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) CyanPale else Color.Transparent)
            .clickable { onSelect() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onSelect)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
            Text(subtitle, fontSize = 13.sp, color = InkSoft)
        }
        if (selected) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Cyan)
        }
    }
}
