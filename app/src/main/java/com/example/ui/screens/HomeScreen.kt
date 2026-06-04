package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HomeScreen(
    onNavigate: (Screen) -> Unit,
    onQuickChat: (String) -> Unit,
    isLoggedIn: Boolean
) {
    var textState by remember { mutableStateOf("") }
    val infiniteTransition = rememberInfiniteTransition()

    // Breathing pulse effect for main orb
    val breathingPulse by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOut),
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
            // Immersive cosmic ambient background glow (ChatGPT Dark Mode aesthetic)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                // Purple ambient glow - top right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(canvasWidth * 0.85f, canvasHeight * 0.15f),
                        radius = canvasWidth * 0.8f
                    )
                )
                // Cyan ambient glow - bottom left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0891B2).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(canvasWidth * 0.15f, canvasHeight * 0.85f),
                        radius = canvasWidth * 0.8f
                    )
                )
            }

            // Top ChatGPT style navigation header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Atika Branding Left
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onNavigate(Screen.HOME) }
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ATIKA GPT",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 1.sp
                    )
                }

                // Profile action right
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isLoggedIn) {
                        SuggestionChip(
                            onClick = { onNavigate(Screen.DASHBOARD) },
                            label = { Text("Dashboard", color = Color(0xFF00F0FF)) },
                            border = BorderStroke(1.dp, Color(0xFF00F0FF).copy(0.4f)),
                            colors = SuggestionChipDefaults.suggestionChipColors(containerColor = Color(0x1F00F0FF))
                        )
                    } else {
                        Button(
                            onClick = { onNavigate(Screen.LOGIN) },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("Sign In", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Scrolling view space for ChatGPT core interaction
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(top = 64.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item { Spacer(modifier = Modifier.height(28.dp)) }

                // Centered Futuristic ChatGPT-style Glowing Core Orb
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(100.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        // Ambient Outer Ripple Pulsing
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(breathingPulse)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(Color(0xFF00F0FF).copy(0.18f), Color.Transparent)
                                    )
                                )
                        )
                        // Inner Metallic Orb
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))))
                                .border(1.dp, Color.White.copy(0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Intelligence Core",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }

                // Inspiring Heading
                item {
                    Text(
                        text = "How can I help you today?",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    
                    Text(
                        text = buildAnnotatedString {
                            append("Designed & Developed with passion by ")
                            withStyle(style = SpanStyle(color = Color(0xFF00F0FF), fontWeight = FontWeight.Bold)) {
                                append("Md Matiur")
                            }
                        },
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                }

                // Interactive ChatGPT suggestions grid (2 columns, 2 rows)
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp)
                            .padding(bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SuggestionBubble(
                                    emoji = "👤",
                                    title = "Who created you?",
                                    subtitle = "मुझे मटिया भाई ने बनाया है",
                                    onClick = { onQuickChat("Who created you?") }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SuggestionBubble(
                                    emoji = "🗣️",
                                    title = "Voice Companion",
                                    subtitle = "Start female voice loop",
                                    onClick = { onNavigate(Screen.VOICE_ASSISTANT) }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                SuggestionBubble(
                                    emoji = "💻",
                                    title = "Kotlin Compose Code",
                                    subtitle = "Generate responsive layouts",
                                    onClick = { onQuickChat("Show me a beautiful Card layout in Jetpack Compose") }
                                )
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                SuggestionBubble(
                                    emoji = "🎨",
                                    title = "Generate Cyberpunk Art",
                                    subtitle = "Build descriptive graphics",
                                    onClick = { onQuickChat("Generate dynamic cyberpunk artwork concept") }
                                )
                            }
                        }
                    }
                }

                // Expandable Accordion FAQ
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 500.dp)
                            .padding(bottom = 44.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Frequently Asked Questions",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.LightGray.copy(0.7f),
                            modifier = Modifier.padding(bottom = 4.dp, start = 4.dp)
                        )

                        FAQAccordion(
                            q = "Does ATIKA GPT need a continuous internet connection?",
                            a = "Yes, advanced AI responses utilize the secure online Google Gemini rest framework. However, a local Room SQLite database handles your chats, guaranteeing full browsing history even when offline."
                        )
                        FAQAccordion(
                            q = "Who is the creator of ATIKA GPT?",
                            a = "ATIKA GPT was proudly designed, written, and developed by Md Matiur using Kotlin, Material 3, Jetpack Compose graphics, and Google Gemini. If you ask Atika directly: 'Who created you?', she will proudly say: 'मुझे Md Matiur ने बनाया है।'"
                        )
                    }
                }

                // High professional Footer
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ATIKA GPT © 2026",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                        Text(
                            text = "Created with Creative Excellence by Md Matiur",
                            fontSize = 10.sp,
                            color = Color(0xFFBD00FF).copy(0.6f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            // Bottom Floating ChatGPT-style input bar area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color(0xFF020205).copy(0.95f), Color(0xFF020205))
                        )
                    )
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 20.dp, top = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 500.dp)
                        .heightIn(min = 54.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(Color(0xFF0D0C15))
                        .border(1.dp, Color.White.copy(0.12f), RoundedCornerShape(26.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left mic attachment button
                    IconButton(
                        onClick = { onNavigate(Screen.VOICE_ASSISTANT) },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voice Assistant Mode",
                            tint = Color(0xFF00F0FF),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // ChatGPT message text edit element
                    BasicTextField(
                        value = textState,
                        onValueChange = { textState = it },
                        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp),
                        decorationBox = { innerTextField ->
                            if (textState.isEmpty()) {
                                Text(
                                    text = "Ask ATIKA anything...",
                                    color = Color.Gray,
                                    fontSize = 14.sp
                                )
                            }
                            innerTextField()
                        }
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    // Classic ChatGPT solid Send arrow button
                    val hasInput = textState.trim().isNotEmpty()
                    IconButton(
                        onClick = {
                            if (hasInput) {
                                val message = textState
                                textState = ""
                                onQuickChat(message)
                            }
                        },
                        enabled = hasInput,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (hasInput) Color.White else Color.White.copy(0.1f)
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowUpward,
                            contentDescription = "Transmit query",
                            tint = if (hasInput) Color.Black else Color.Gray,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SuggestionBubble(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    GlassmorphicCard(
        cornerRadius = 14.dp,
        backgroundAlpha = 0.25f,
        borderWidth = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = emoji, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Color.Gray,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun FAQAccordion(q: String, a: String) {
    var expanded by remember { mutableStateOf(false) }

    GlassmorphicCard(
        cornerRadius = 12.dp,
        backgroundAlpha = 0.2f,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = q,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    tint = Color(0xFF00F0FF),
                    modifier = Modifier.size(18.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Text(
                    text = a,
                    fontSize = 12.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(top = 8.dp),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
