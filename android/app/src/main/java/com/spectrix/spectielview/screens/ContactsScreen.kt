package com.spectrix.spectielview.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Monitor
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spectrix.spectielview.R
import com.spectrix.spectielview.shared.CallPill
import com.spectrix.spectielview.shared.GlassCard
import com.spectrix.spectielview.shared.InfoChip
import com.spectrix.spectielview.shared.Ink
import com.spectrix.spectielview.shared.InkSoft
import com.spectrix.spectielview.shared.MuseOrb
import com.spectrix.spectielview.shared.PresenceGreen
import com.spectrix.spectielview.shared.TypeBadge

/**
 * Contacts — the app's home screen and launch destination.
 * Matches the approved Contacts preview: eye-mark header, "visible as" card,
 * Muse (AI) first, then Wife (Human), Living Room PC (Device), Family Room.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactsScreen(
    onOpenMuse: () -> Unit,
    onUnavailableCall: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFF4FBFE), Color(0xFFEAF6FC))))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        // Header: eye mark + SpectielView
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.eye_mark),
                contentDescription = "SpectielView",
                modifier = Modifier.size(52.dp).clip(androidx.compose.foundation.shape.RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Text("SpectielView", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Filled.Notifications, contentDescription = "Notifications", tint = Ink, modifier = Modifier.size(26.dp))
        }

        Spacer(Modifier.height(16.dp))

        // You are visible as Airen
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF7ED3F7), Color(0xFF0E7FB8)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("You are visible as", fontSize = 14.sp, color = InkSoft)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PresenceDot()
                        Spacer(Modifier.width(6.dp))
                        Text("Airen", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                    }
                }
            }
        }

        Spacer(Modifier.height(22.dp))
        Text("Contacts", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("4 people & devices", fontSize = 14.sp, color = InkSoft)
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = "",
            onValueChange = {},
            readOnly = true,
            placeholder = { Text("Search contacts...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = InkSoft) },
            shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        // Muse — AI contact; the whole card (and its Call pill) opens the permission screen.
        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onOpenMuse() }) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MuseOrb(56.dp, showPresence = true)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Muse", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Spacer(Modifier.width(8.dp))
                        TypeBadge("AI")
                    }
                    Spacer(Modifier.height(6.dp))
                    // FlowRow: if the chips don't fit beside the Call pill they
                    // move down as whole chips — never squeezed letter-by-letter.
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        InfoChip("Voice", Icons.Filled.Mic)
                        InfoChip("Can see screen", Icons.Filled.Visibility, tinted = true)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PresenceDot()
                        Spacer(Modifier.width(6.dp))
                        Text(com.spectrix.spectielview.data.Contacts.muse.status, fontSize = 13.sp, color = InkSoft)
                    }
                }
                CallPill(onClick = onOpenMuse)
            }
        }

        Spacer(Modifier.height(12.dp))
        ContactRow(
            icon = Icons.Filled.Person,
            name = com.spectrix.spectielview.data.Contacts.others[0].name,
            badge = "Human",
            chips = listOf("Voice" to Icons.Filled.Mic, "Video" to Icons.Filled.Videocam),
            status = com.spectrix.spectielview.data.Contacts.others[0].status,
            online = com.spectrix.spectielview.data.Contacts.others[0].online,
            onCall = onUnavailableCall
        )
        Spacer(Modifier.height(12.dp))
        ContactRow(
            icon = Icons.Filled.Monitor,
            name = com.spectrix.spectielview.data.Contacts.others[1].name,
            badge = "Device",
            chips = emptyList(),
            status = com.spectrix.spectielview.data.Contacts.others[1].status,
            online = com.spectrix.spectielview.data.Contacts.others[1].online,
            onCall = onUnavailableCall
        )
        Spacer(Modifier.height(12.dp))
        ContactRow(
            icon = Icons.Filled.Home,
            name = com.spectrix.spectielview.data.Contacts.others[2].name,
            badge = "Room",
            chips = emptyList(),
            status = com.spectrix.spectielview.data.Contacts.others[2].status,
            online = com.spectrix.spectielview.data.Contacts.others[2].online,
            onCall = onUnavailableCall
        )

        Spacer(Modifier.height(18.dp))
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = null, tint = com.spectrix.spectielview.shared.Cyan)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("Visible to your contacts", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                    Text("You appear as Airen with screen sharing on", fontSize = 13.sp, color = InkSoft)
                }
            }
        }
    }
}

@Composable
private fun PresenceDot() {
    Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(PresenceGreen))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactRow(
    icon: ImageVector,
    name: String,
    badge: String,
    chips: List<Pair<String, ImageVector>>,
    status: String,
    online: Boolean,
    onCall: () -> Unit
) {
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color.White, Color(0xFFD9F2FC)))),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = name, tint = com.spectrix.spectielview.shared.Cyan, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                    Spacer(Modifier.width(8.dp))
                    TypeBadge(badge)
                }
                if (chips.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chips.forEach { (label, chipIcon) -> InfoChip(label, chipIcon) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (online) {
                        PresenceDot()
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(status, fontSize = 13.sp, color = InkSoft)
                }
            }
            CallPill(onClick = onCall)
        }
    }
}
