package com.spectrix.spectielview.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** White glass card with a pale cyan border, as in the approved previews. */
@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, GlassBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) { content() }
}

/** Small pill chip, e.g. "Voice", "Can see screen". */
@Composable
fun InfoChip(text: String, icon: ImageVector? = null, tinted: Boolean = false) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (tinted) CyanPale else Color.White)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
        }
        // One line, never wrapped: a squeezed chip must overflow as a unit,
        // not stack its letters vertically (v2 phone screenshots).
        Text(text, fontSize = 13.sp, color = Ink, fontWeight = FontWeight.Medium,
            maxLines = 1, softWrap = false)
    }
}

/** Type badge: AI / Human / Device / Room. */
@Composable
fun TypeBadge(text: String, color: Color = Cyan) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold,
            maxLines = 1, softWrap = false)
    }
}

/** The cyan gradient Call pill used on every contact row. */
@Composable
fun CallPill(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Cyan, contentColor = Color.White),
        modifier = Modifier.height(48.dp)
    ) {
        Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Call", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}


/** Muse's glass orb avatar: pale glass disc, cyan sparkle, optional presence dot. */
@Composable
fun MuseOrb(size: androidx.compose.ui.unit.Dp, showPresence: Boolean = false) {
    Box(modifier = Modifier.size(size)) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White, Color(0xFFD9F2FC), Color(0xFFBDE7F7))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.AutoAwesome,
                contentDescription = "Muse",
                tint = Cyan,
                modifier = Modifier.size(size * 0.45f)
            )
        }
        if (showPresence) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(size * 0.24f)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(PresenceGreen)
            )
        }
    }
}
