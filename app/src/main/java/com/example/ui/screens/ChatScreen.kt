package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ChatConversation
import com.example.data.database.ChatMessage
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.geometry.Offset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    conversations: List<ChatConversation>,
    activeId: String?,
    messages: List<ChatMessage>,
    isThinking: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSelectConversation: (String) -> Unit,
    onStartNewChat: () -> Unit,
    onDeleteConversation: (String) -> Unit,
    onTogglePin: (ChatConversation) -> Unit,
    onSendMessage: (String, String, Bitmap?) -> Unit,
    onLikeDislike: (String, Int, Int) -> Unit,
    onReadMessage: (String) -> Unit,
    onNavigate: (Screen) -> Unit,
    isAutoTtsEnabled: Boolean = true,
    onToggleAutoTts: () -> Unit = {},
    assistantIsSpeaking: Boolean = false,
    onStopSpeaking: () -> Unit = {}
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    var textInput by remember { mutableStateOf("") }
    var selectedImageMode by remember { mutableStateOf<Bitmap?>(null) }
    var activeSidebarOpen by remember { mutableStateOf(false) }

    // Scroll to latest message on active list update
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                    ), CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("A", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("ATIKA GPT", fontSize = 16.sp, fontWeight = FontWeight.Black)
                            Text("Assistant Node Stable", fontSize = 10.sp, color = Color(0xFF00F0FF))
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { activeSidebarOpen = !activeSidebarOpen }) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Menu Sidebar",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    // Modern interactive TTS status controller
                    val ttsTint = if (assistantIsSpeaking) Color(0xFFBD00FF) else if (isAutoTtsEnabled) Color(0xFF00F0FF) else Color.Gray
                    IconButton(
                        onClick = {
                            if (assistantIsSpeaking) {
                                onStopSpeaking()
                            } else {
                                onToggleAutoTts()
                                val msg = if (!isAutoTtsEnabled) "Auto Read-Aloud Enabled" else "Auto Read-Aloud Muted"
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (assistantIsSpeaking) Icons.Default.VolumeUp else if (isAutoTtsEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Toggle TTS",
                            tint = ttsTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(onClick = { onNavigate(Screen.DASHBOARD) }) {
                        Icon(Icons.Default.Dashboard, contentDescription = "Dashboard", tint = Color.Gray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF020205)
                )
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

            // Main viewport splits with sidebar overlay
            Row(modifier = Modifier.fillMaxSize()) {
                
                // --- SIDEBAR (Persistent/Collapsible) ---
                AnimatedVisibility(
                    visible = activeSidebarOpen,
                    enter = slideInHorizontally() + fadeIn(),
                    exit = slideOutHorizontally() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF0E0C22))
                            .border(1.dp, Color.DarkGray.copy(alpha = 0.3f))
                            .padding(16.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Search Box
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text("Search sessions...", fontSize = 12.sp, color = Color.Gray) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.LightGray,
                                    focusedBorderColor = Color(0xFF00F0FF)
                                )
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Start New session button
                            Button(
                                onClick = {
                                    onStartNewChat()
                                    activeSidebarOpen = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E1435))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AddComment, contentDescription = null, tint = Color(0xFF00F0FF))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("New Dialogue Unit", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Dialogue Logs",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray,
                                letterSpacing = 1.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Chat scroll lists
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(conversations) { session ->
                                    val isSelected = session.id == activeId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) Color(0xFF1A173A) else Color.Transparent
                                            )
                                            .clickable {
                                                onSelectConversation(session.id)
                                                activeSidebarOpen = false
                                            }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (session.isPinned) Icons.Default.PushPin else Icons.Default.ChatBubbleOutline,
                                                contentDescription = null,
                                                tint = if (session.isPinned) Color(0xFF00F0FF) else Color.Gray,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = session.title,
                                                fontSize = 13.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }

                                        Row {
                                            // Pin Toggle
                                            IconButton(
                                                onClick = { onTogglePin(session) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PushPin,
                                                    contentDescription = "Pin Node",
                                                    tint = if (session.isPinned) Color(0xFF00F0FF) else Color.DarkGray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }

                                            // Delete Dialogue Unit
                                            IconButton(
                                                onClick = { onDeleteConversation(session.id) },
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete Node",
                                                    tint = Color.DarkGray,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // --- MAIN DIALOGUE INTERFACE VIEWPORT ---
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    if (activeId == null) {
                        // Dialog start placeholder
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Forum,
                                    contentDescription = null,
                                    tint = Color(0xFFBD00FF).copy(0.4f),
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Atika Neural Cluster Stand-by",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Access the sidebar menu to launch a new conversation unit",
                                    fontSize = 12.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    } else {
                        // Messages lists
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(vertical = 16.dp)
                        ) {
                            items(messages) { payload ->
                                val isMe = payload.sender == "user"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                ) {
                                    if (!isMe) {
                                        // Atika Avatar
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                                    ), CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "A",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }

                                    Column(
                                        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
                                        modifier = Modifier.weight(1f, fill = false)
                                    ) {
                                        // Text Bubble
                                        Box(
                                            modifier = Modifier
                                                .clip(
                                                    RoundedCornerShape(
                                                        topStart = 16.dp,
                                                        topEnd = 16.dp,
                                                        bottomStart = if (isMe) 16.dp else 2.dp,
                                                        bottomEnd = if (isMe) 2.dp else 16.dp
                                                    )
                                                )
                                                .background(
                                                    if (isMe) Color(0xFF1E1435) else Color(0xFF0E0C22)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (isMe) Color(0xFFBD00FF).copy(0.3f) else Color(0xFF00F0FF).copy(0.15f),
                                                    RoundedCornerShape(
                                                        topStart = 16.dp,
                                                        topEnd = 16.dp,
                                                        bottomStart = if (isMe) 16.dp else 2.dp,
                                                        bottomEnd = if (isMe) 2.dp else 16.dp
                                                    )
                                                )
                                                .padding(14.dp)
                                        ) {
                                            Column {
                                                // Local Attached image preview simulator
                                                if (payload.imageUri != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth(0.6f)
                                                            .height(110.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color.DarkGray)
                                                            .border(1.dp, Color(0xFF00F0FF), RoundedCornerShape(8.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                            Icon(
                                                                imageVector = Icons.Default.Image,
                                                                contentDescription = null,
                                                                tint = Color(0xFF00F0FF)
                                                            )
                                                            Text("Attached Spectrum Image", fontSize = 10.sp, color = Color.White)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(10.dp))
                                                }

                                                // Format text with customized Markdown highlights
                                                MarkdownHighlightText(text = payload.message)
                                            }
                                        }

                                        // Reaction actions footer bar (Not displayed on user bubbles to prevent clutter)
                                        if (!isMe) {
                                            Row(
                                                modifier = Modifier.padding(top = 4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                // Copy Action
                                                IconButton(
                                                    onClick = {
                                                        clipboardManager.setText(AnnotatedString(payload.message))
                                                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                                    },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = Color.Gray, modifier = Modifier.size(13.dp))
                                                }

                                                // Speech synthesis reading action trigger
                                                IconButton(
                                                    onClick = { onReadMessage(payload.message) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(Icons.Default.VolumeUp, contentDescription = "Read out loud", tint = Color.Gray, modifier = Modifier.size(13.dp))
                                                }

                                                // Like message toggle
                                                IconButton(
                                                    onClick = { onLikeDislike(payload.id, payload.likedState, 1) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (payload.likedState == 1) Icons.Default.ThumbUp else Icons.Outlined.ThumbUp,
                                                        contentDescription = "Like",
                                                        tint = if (payload.likedState == 1) Color(0xFF0DF5E3) else Color.Gray,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }

                                                // Dislike toggle
                                                IconButton(
                                                    onClick = { onLikeDislike(payload.id, payload.likedState, 2) },
                                                    modifier = Modifier.size(24.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = if (payload.likedState == 2) Icons.Default.ThumbDown else Icons.Outlined.ThumbDown,
                                                        contentDescription = "Dislike",
                                                        tint = if (payload.likedState == 2) Color(0xFFFF416C) else Color.Gray,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (isMe) {
                                        Spacer(modifier = Modifier.width(10.dp))
                                        // User Avatar
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(Color(0xFFBD00FF), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Me",
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Atika Thinking animation
                            if (isThinking) {
                                item {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .background(Color(0xFF00F0FF).copy(0.3f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("A", fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        
                                        // Animated pulsing dot
                                        Card(
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E0C22)),
                                            modifier = Modifier.border(1.dp, Color(0xFF00F0FF).copy(0.2f), RoundedCornerShape(14.dp))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Resolving queries...",
                                                    fontSize = 12.sp,
                                                    color = Color(0xFF00F0FF),
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                LinearProgressIndicator(
                                                    color = Color(0xFF00F0FF),
                                                    trackColor = Color.Transparent,
                                                    modifier = Modifier.width(36.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Real-time voice/speech active soundwaves block
                            if (assistantIsSpeaking) {
                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp, start = 42.dp),
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VolumeUp,
                                            contentDescription = null,
                                            tint = Color(0xFFBD00FF),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Speaking...",
                                            fontSize = 11.sp,
                                            color = Color.LightGray.copy(0.7f),
                                            modifier = Modifier.padding(end = 10.dp)
                                        )
                                        
                                        // Compact active spectrum lines
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            for (i in 0..4) {
                                                val infiniteTransition = rememberInfiniteTransition()
                                                val scaleAnim by infiniteTransition.animateFloat(
                                                    initialValue = 0.2f,
                                                    targetValue = 1f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(350, delayMillis = i * 70),
                                                        repeatMode = RepeatMode.Reverse
                                                    )
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .width(2.5.dp)
                                                        .height(14.dp * scaleAnim)
                                                        .clip(RoundedCornerShape(1.dp))
                                                        .background(
                                                            Brush.verticalGradient(
                                                                listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                                            )
                                                        )
                                                )
                                            }
                                        }
                                        
                                        Spacer(modifier = Modifier.width(14.dp))
                                        
                                        // Stop speech action clicker
                                        Text(
                                            text = "Stop",
                                            fontSize = 11.sp,
                                            color = Color(0xFF00F0FF),
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .clickable { onStopSpeaking() }
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Local Attachment banner if checked/active
                        if (selectedImageMode != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B0A18))
                                    .border(1.dp, Color(0xFFBD00FF), RoundedCornerShape(0.dp))
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Attachment, contentDescription = null, tint = Color(0xFF00F0FF))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Image Spectrogram Attached ✔", fontSize = 12.sp, color = Color.White)
                                }
                                IconButton(onClick = { selectedImageMode = null }) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Gray)
                                }
                            }
                        }

                        // Floating chat inputs panel
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF070512))
                                .padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                // Image upload attach trigger simulator
                                IconButton(
                                    onClick = {
                                        // create simple miniature bitmap as mock spectra
                                        selectedImageMode = Bitmap.createBitmap(12, 12, Bitmap.Config.ARGB_8888)
                                        Toast.makeText(context, "Local image attached. Ask Atika to describe!", Toast.LENGTH_LONG).show()
                                    },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.AttachFile, contentDescription = "Attach spectra file", tint = Color(0xFF00F0FF))
                                }

                                // Interactive Text entry box
                                OutlinedTextField(
                                    value = textInput,
                                    onValueChange = { textInput = it },
                                    placeholder = { Text("Consult Atika GPT...", fontSize = 13.sp) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.LightGray,
                                        focusedBorderColor = Color(0xFFBD00FF)
                                    )
                                )

                                // Vocal Mic entry shortcut trigger
                                IconButton(
                                    onClick = { onNavigate(Screen.VOICE_ASSISTANT) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Mic, contentDescription = "Voice assistant", tint = Color(0xFF00F0FF))
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Send Submit button
                                FloatingActionButton(
                                    onClick = {
                                        if (textInput.trim().isNotEmpty() || selectedImageMode != null) {
                                            onSendMessage(textInput, activeId, selectedImageMode)
                                            textInput = ""
                                            selectedImageMode = null
                                        }
                                    },
                                    containerColor = Color(0xFFBD00FF),
                                    shape = CircleShape,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = "Transmit", tint = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dedicated visual scanner rendering code snippets block or headers.
 */
@Composable
fun MarkdownHighlightText(text: String) {
    val lines = text.split("\n")
    var insideCodeSpan = false
    val codeBlockBuilder = StringBuilder()

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            if (line.startsWith("```")) {
                if (insideCodeSpan) {
                    // render code block
                    CodeSegmentBox(codeBlockBuilder.toString())
                    codeBlockBuilder.setLength(0) // flush
                    insideCodeSpan = false
                } else {
                    insideCodeSpan = true
                }
            } else if (insideCodeSpan) {
                codeBlockBuilder.append(line).append("\n")
            } else {
                // Check simple formatting tags
                when {
                    line.startsWith("### ") -> {
                        Text(
                            text = line.substring(4),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00F0FF),
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }
                    line.startsWith("## ") -> {
                        Text(
                            text = line.substring(3),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF00F0FF),
                            modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                        )
                    }
                    line.startsWith("# ") -> {
                        Text(
                            text = line.substring(2),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFBD00FF),
                            modifier = Modifier.padding(top = 12.dp, bottom = 6.dp)
                        )
                    }
                    line.startsWith("* ") -> {
                        Row(modifier = Modifier.padding(vertical = 2.dp)) {
                            Text(text = "• ", fontWeight = FontWeight.Bold, color = Color(0xFF00F0FF), fontSize = 14.sp)
                            Text(text = line.substring(2), color = Color.White, fontSize = 14.sp)
                        }
                    }
                    else -> {
                        // Regular paragraph text
                        Text(
                            text = line,
                            fontSize = 14.sp,
                            color = Color.White,
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }
        
        // Backup block boundary error fix fallback
        if (insideCodeSpan && codeBlockBuilder.isNotEmpty()) {
            CodeSegmentBox(codeBlockBuilder.toString())
        }
    }
}

@Composable
fun CodeSegmentBox(content: String) {
    val clip = LocalClipboardManager.current
    val context = LocalContext.current
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF070512))
            .border(1.dp, Color(0xFF00F0FF).copy(0.2f), RoundedCornerShape(8.dp))
    ) {
        Column {
            // Code header tab bar with COPY trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0E0C22))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("KOTLIN COMPILE PREVIEW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Cyan)
                IconButton(
                    onClick = {
                        clip.setText(AnnotatedString(content))
                        Toast.makeText(context, "Snippet copied", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Copy code",
                        tint = Color.Cyan,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            // Scrollable text content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(12.dp)
            ) {
                Text(
                    text = content.trim(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = Color(0xFF00FF87), // beautiful terminal green code highlighting
                    lineHeight = 16.sp,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}
