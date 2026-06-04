package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.geometry.Offset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumScreen(
    onNavigate: (Screen) -> Unit
) {
    val context = LocalContext.current
    var voiceCloningPercentage by remember { mutableStateOf(0f) }
    var activeVoiceCloningState by remember { mutableStateOf(false) }
    var activeAvatarPreset by remember { mutableStateOf("Cyber Lotus") }

    // Simulates voice printing progress in real-time
    LaunchedEffect(activeVoiceCloningState) {
        if (activeVoiceCloningState) {
            voiceCloningPercentage = 0f
            while (voiceCloningPercentage < 1f) {
                kotlinx.coroutines.delay(100)
                voiceCloningPercentage += 0.05f
            }
            activeVoiceCloningState = false
            Toast.makeText(context, "Voice Printed Successfully! Voice cloning sync established.", Toast.LENGTH_LONG).show()
        }
    }

    val avatars = listOf("Cyber Lotus", "Chibi Pilot", "Galactic Tutor", "Grotesk Space Core")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ATIKA PRO SUITE", fontSize = 16.sp, fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { onNavigate(Screen.DASHBOARD) }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Dashboard", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF020205))
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Background cosmic gradients (Immersive UI: top right purple, bottom left cyan)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                // Purple ambient glow - top right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(canvasWidth * 0.85f, canvasHeight * 0.15f),
                        radius = canvasWidth * 0.8f
                    )
                )
                // Cyan ambient glow - bottom left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0891B2).copy(alpha = 0.20f), Color.Transparent),
                        center = Offset(canvasWidth * 0.15f, canvasHeight * 0.85f),
                        radius = canvasWidth * 0.8f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- PRO BANNER ---
            GlassmorphicCard(
                cornerRadius = 16.dp,
                glowingBrush = Brush.linearGradient(colors = listOf(Color(0xFFBD00FF), Color(0xFF00F0FF))),
                backgroundAlpha = 0.5f,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                ), CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Stars, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "ATIKA PRO UNLOCKED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F0FF),
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = "Accessing Supercomputing Nodes",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- VOICE CLONING SUITE ---
            Text(
                text = "BIOMETRIC SPEECH VOICE CLONER",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            GlassmorphicCard(
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Acoustic Clone Matrix",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Record a short 5-second acoustic print of your natural vocal voice. Atika will instantly synthesize response dialogues in your native accent.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                    lineHeight = 18.sp
                )

                if (voiceCloningPercentage > 0f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (voiceCloningPercentage >= 1f) "Voice Cloned ✔" else "Analyzing voice prints...",
                            fontSize = 12.sp,
                            color = Color(0xFF0DF5E3),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${(voiceCloningPercentage * 100).toInt()}%",
                            fontSize = 12.sp,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = voiceCloningPercentage.coerceIn(0f, 1f),
                        color = Color(0xFF0DF5E3),
                        trackColor = Color.DarkGray,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Button(
                    onClick = { activeVoiceCloningState = true },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1435)),
                    border = BorderStroke(1.dp, Color(0xFF00F0FF).copy(0.4f))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.SettingsVoice, contentDescription = null, tint = Color(0xFF00F0FF))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (voiceCloningPercentage >= 1f) "RE-GENERATE VOICE PRINT" else "INITIALIZE CLONER SPEECH",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- AI AVATARS SELECTOR ---
            Text(
                text = "NEURAL RESPONDENT AVATAR PRESSETS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                avatars.forEach { name ->
                    val isSelected = activeAvatarPreset == name
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFFBD00FF).copy(0.25f) else Color(0xFF0E0C22))
                            .border(1.dp, if (isSelected) Color(0xFFBD00FF) else Color.DarkGray, RoundedCornerShape(12.dp))
                            .clickable {
                                activeAvatarPreset = name
                                Toast.makeText(context, "Atika visualizer preset bound to: $name", Toast.LENGTH_SHORT).show()
                            }
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = when (name) {
                                    "Cyber Lotus" -> Icons.Default.AutoAwesome
                                    "Chibi Pilot" -> Icons.Default.FlightTakeoff
                                    "Galactic Tutor" -> Icons.Default.School
                                    else -> Icons.Default.RocketLaunch
                                },
                                contentDescription = null,
                                tint = if (isSelected) Color(0xFF00F0FF) else Color.Gray,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // --- PREMIUM APP BUILDER & STUDIO AUTOMATION ---
            Text(
                text = "PREMIUM ADVANCED AUTOMATION STUDIOS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            GlassmorphicCard(
                cornerRadius = 14.dp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Memory, contentDescription = null, tint = Color(0xFF0DF5E3), modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = "App & Web Compilation Core", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Text(
                    text = "Generate compilable Android application packages or static HTML components natively by conversing in natural language. Powered by Gemini context frames.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 18.sp
                )
            }
        }
    }
}
}
