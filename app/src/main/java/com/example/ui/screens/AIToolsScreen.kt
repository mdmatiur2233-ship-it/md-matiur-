package com.example.ui.screens

import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GeneratedArt
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.geometry.Offset

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AIToolsScreen(
    selectedTool: String,
    onSelectTool: (String) -> Unit,
    toolInput: String,
    onToolInputChanged: (String) -> Unit,
    toolOutput: String,
    isThinking: Boolean,
    generatedImages: List<GeneratedArt>,
    onExecuteTool: (String, String) -> Unit,
    onNavigate: (Screen) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val toolsList = listOf(
        "AI Coding Assistant",
        "AI Image Generator",
        "AI Text Writer",
        "AI Story Generator",
        "AI Essay Writer",
        "AI Homework Helper",
        "AI Math Solver",
        "AI Translator",
        "AI Resume Maker",
        "AI Script Writer",
        "AI Blog Generator",
        "AI Social Media Caption Generator",
        "AI Notes Maker",
        "AI Email Writer"
    )

    // Preloaded prompt seeds to help first launch
    val promptPresets = when (selectedTool) {
        "AI Coding Assistant" -> listOf("Compose simple HTTP client in Kotlin", "Jetpack compose animation timeline", "Room database table migration")
        "AI Image Generator" -> listOf("A stunning cinematic cyberpunk lotus blooming", "Chibi anime pilot on a red asteroid", "Google space laboratories in 8k")
        "AI Resume Maker" -> listOf("Mobile Developer resume template", "Generative AI Architect profile summary")
        "AI Translator" -> listOf("Translate to Hindi: 'Welcome to Atika Assistant Portal'", "Translate to Urdu: 'Let us build a magnificent galaxy'")
        "AI Math Solver" -> listOf("Derive Euler's formula step by step", "Expand Fourier transforms on discrete grids")
        else -> listOf("Draft an actionable overview of quantum mechanics", "Synthesize a futuristic screen script")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ATIKA TOOLS PLAYGROUND", fontSize = 16.sp, fontWeight = FontWeight.Black) },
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
                    .verticalScroll(rememberScrollState())
            ) {
            Spacer(modifier = Modifier.height(16.dp))

            // --- HORIZONTAL TOOLS HUB SELECTOR ---
            Text(
                text = "SELECT ADVANCED SYNTHESIS NODE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(toolsList) { name ->
                    val isSelected = name == selectedTool
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) Color(0xFFBD00FF) else Color(0xFF0E0C22)
                            )
                            .border(1.dp, if (isSelected) Color(0xFF00F0FF) else Color.DarkGray, RoundedCornerShape(12.dp))
                            .clickable { onSelectTool(name) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- INPUT PANEL ---
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                GlassmorphicCard(
                    cornerRadius = 16.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = selectedTool.uppercase(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF00F0FF)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = toolInput,
                        onValueChange = onToolInputChanged,
                        placeholder = { Text("Compose instruction parameters...", fontSize = 13.sp) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFFBD00FF)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Preset tags row
                    Text(text = "SUGGESTED PRESSETS", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        promptPresets.forEach { tip ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF00F0FF).copy(0.12f))
                                    .border(1.dp, Color(0xFF00F0FF).copy(0.4f), RoundedCornerShape(8.dp))
                                    .clickable { onToolInputChanged(tip) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = tip, fontSize = 11.sp, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Execute Button
                    Button(
                        onClick = { onExecuteTool(selectedTool, toolInput) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBD00FF))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.FlashOn, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("EXECUTE SYNTHESIS PROCESS", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- OUTPUT GALLERY OR MARKDOWN RENDERER ---
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                if (isThinking) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF00F0FF))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Atika is processing node matrix...", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                } else if (selectedTool == "AI Image Generator") {
                    
                    // Renderer for generated images array
                    Text(
                        text = "ARTWORKS SPECTROGRAM PREVIEWS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    if (generatedImages.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF0E0C22))
                                .border(1.dp, Color.DarkGray, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No arts rendered yet. Run prompt to start compilation", fontSize = 12.sp, color = Color.Gray)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            generatedImages.forEach { art ->
                                GlassmorphicCard(
                                    cornerRadius = 14.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(Color(0xFFBD00FF).copy(0.4f), Color(0xFF01020F))
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.Wallpaper, contentDescription = null, tint = Color(0xFF00F0FF), modifier = Modifier.size(54.dp))
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Text(
                                                text = "[ATIKA RENDERED PRESSET ART]",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF00F0FF)
                                            )
                                            Text(
                                                text = "SEED: ${art.seed}",
                                                fontSize = 10.sp,
                                                fontFamily = FontFamily.Monospace,
                                                color = Color.Gray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(text = "“${art.prompt}”", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    Text(text = art.description, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Controls row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        // Save Action
                                        TextButton(onClick = {
                                            Toast.makeText(context, "Hyper scale HD image download started...", Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("DOWNLOAD", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0DF5E3))
                                        }

                                        // Share Action
                                        IconButton(onClick = {
                                            val shareIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, "Look at this artistic prompt I constructed with Atika GPT: '${art.prompt}'!")
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Art Segment"))
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.Gray)
                                        }
                                    }
                                }
                            }
                        }
                    }

                } else if (toolOutput.isNotEmpty()) {
                    // Regular text result formatting box
                    GlassmorphicCard(
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "SYNTHESIZED RESPONSE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00F0FF))
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(toolOutput))
                                Toast.makeText(context, "Synthesizer reply copied", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy text", tint = Color.Gray, modifier = Modifier.size(18.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        MarkdownHighlightText(text = toolOutput)
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
}
