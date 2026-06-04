package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.geometry.Offset

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun VoiceAssistantScreen(
    speechIsListening: Boolean,
    assistantIsSpeaking: Boolean,
    activeTranscription: String,
    onStartSpeech: () -> Unit,
    onStopSpeech: () -> Unit,
    onNavigate: (Screen) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition()

    // Pulse animation for mic background ring glow
    val ringPulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseOutQuad),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Breathing glow animation
    val breathingAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        )
    )

    Scaffold(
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

            // Header back navigate bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .clickable { 
                        onStopSpeech()
                        onNavigate(Screen.DASHBOARD) 
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF00F0FF),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "DISCONNECT VOCAL COHORT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00F0FF),
                    letterSpacing = 1.sp
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))

                // State indicator banners
                Text(
                    text = if (assistantIsSpeaking) "SPEAKING STATE" else if (speechIsListening) "LISTENING NODE" else "MUTE NODE STAND-BY",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFBD00FF),
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (assistantIsSpeaking) "Atika is speaking" else if (speechIsListening) "Atika is listening..." else "Press mic to speak with Atika",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(48.dp))

                // --- MIC PULSE HOVER VIEW (Immersive state-driven Core Orb) ---
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
                    // State-driven outer glowing pulse
                    val orbColors = if (speechIsListening) {
                        listOf(Color(0xFF00F0FF).copy(0.18f), Color.Transparent)
                    } else if (assistantIsSpeaking) {
                        listOf(Color(0xFFBD00FF).copy(0.18f), Color.Transparent)
                    } else {
                        listOf(Color(0xFF1D4ED8).copy(0.12f), Color.Transparent)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(if (speechIsListening || assistantIsSpeaking) ringPulseScale else 1.0f)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(colors = orbColors))
                    )

                    // Secondary ambient orbit ring
                    Box(
                        modifier = Modifier
                            .size(170.dp)
                            .border(1.5.dp, Color.White.copy(0.12f), CircleShape)
                    )

                    // Inner glowing circle button trigger (State-driven Core Orb)
                    val orbButtonBrush = if (speechIsListening) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF00F0FF), Color(0xFF0D9488)) // Cyan to Teal
                        )
                    } else if (assistantIsSpeaking) {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFBD00FF), Color(0xFFFF007A)) // Royal Purple to Pink-red
                        )
                    } else {
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF3B82F6), Color(0xFF1E1B4B)) // Celestial Blue to Deep Indigo
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(orbButtonBrush)
                            .clickable {
                                if (speechIsListening) {
                                    onStopSpeech()
                                } else {
                                    onStartSpeech()
                                }
                            }
                            .border(1.dp, Color.White.copy(0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        // Core Icon inside Glowing Orb
                        Icon(
                            imageVector = if (speechIsListening) Icons.Default.Pause else Icons.Default.Mic,
                            contentDescription = "Speak Mic Toggle",
                            tint = Color.White,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // --- SPEECH VOICE WAVE ANIMATION ---
                Column(
                    modifier = Modifier.height(54.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (speechIsListening || assistantIsSpeaking) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Render staggered pulsing lines mimicking high-frequency audio spectrum curves
                            for (i in 0..11) {
                                val animDelay = (i * 100)
                                val scaleAnim by infiniteTransition.animateFloat(
                                    initialValue = 0.2f,
                                    targetValue = 1f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(600, delayMillis = animDelay, easing = EaseInOutBack),
                                        repeatMode = RepeatMode.Reverse
                                    )
                                )
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(44.dp * scaleAnim)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                            )
                                        )
                                )
                            }
                        }
                    } else {
                        Divider(
                            color = Color.DarkGray,
                            thickness = 2.dp,
                            modifier = Modifier.width(180.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(48.dp))

                // Real-time voice translation text presentation log
                GlassmorphicCard(
                    cornerRadius = 14.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "VOICE TRANSCRIPTION UNIT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = activeTranscription.ifEmpty { "“Say: 'Hey Atika, explain quantum entanglement simply'”" },
                        fontSize = 14.sp,
                        fontStyle = if (activeTranscription.isEmpty()) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                        color = if (activeTranscription.isEmpty()) Color.Gray else Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Text(
                    text = "Acoustic Node: Hey Atika hotword active offline",
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
            }
        }
    }
}
