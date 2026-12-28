package com.spectrix.spectielview.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.spectrix.spectielview.shared.Cyan
import com.spectrix.spectielview.shared.CyanPale
import com.spectrix.spectielview.shared.GlassCard
import com.spectrix.spectielview.shared.Ink
import com.spectrix.spectielview.shared.InkSoft

/** The approved share-confirmation card: four plain-words lines, Start / Not now. */
@Composable
fun ShareConfirmCard(onDismiss: () -> Unit, onStart: () -> Unit) {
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
                ShareLine(Icons.Filled.Videocam, "Nothing is recorded")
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
