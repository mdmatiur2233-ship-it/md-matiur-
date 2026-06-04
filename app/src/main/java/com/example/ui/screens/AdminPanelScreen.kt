package com.example.ui.screens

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onNavigate: (Screen) -> Unit
) {
    var queryMultiplier by remember { mutableStateOf(1f) }
    var activeUsersCount by remember { mutableStateOf(445) }
    var clusterHealthHealthy by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ADMIN ANALYTIC CONTROL", fontSize = 16.sp, fontWeight = FontWeight.Black) },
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

            // --- SYSTEM HEALTH ALERT ROW ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (clusterHealthHealthy) Color(0x3300FF87) else Color(0x33FF416C))
                    .border(1.dp, if (clusterHealthHealthy) Color(0xFF00FF87) else Color(0xFFFF416C), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .background(if (clusterHealthHealthy) Color(0xFF00FF87) else Color(0xFFFF416C), CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (clusterHealthHealthy) "ATIKA NODES OPERATING OPTIMALLY" else "STRETCHED Latency Node",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Global cluster capacity is operating at 99.4% uptime. Average resolving latency: 840ms.",
                        fontSize = 11.sp,
                        color = Color.LightGray
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- DEEP CANVAS ANALYTIC CHART ---
            Text(
                text = "NEURAL TRAFFIC LATENCY MATRIX (24H)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Gray,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            GlassmorphicCard(
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Draw a beautiful custom grid and glowing linear trend line inside Canvas
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    val width = size.width
                    val height = size.height

                    // Draw Horizontal grid lines
                    val divisions = 4
                    for (i in 0..divisions) {
                        val y = (height / divisions) * i
                        drawLine(
                            color = Color.DarkGray.copy(alpha = 0.4f),
                            start = Offset(0f, y),
                            end = Offset(width, y),
                            strokeWidth = 1f
                        )
                    }

                    // Data coordinates representing queries load curve
                    val coordinatePoints = listOf(
                        Offset(width * 0.05f, height * 0.85f),
                        Offset(width * 0.2f, height * 0.75f),
                        Offset(width * 0.35f, height * 0.45f * queryMultiplier),
                        Offset(width * 0.5f, height * 0.65f),
                        Offset(width * 0.65f, height * 0.35f * queryMultiplier),
                        Offset(width * 0.8f, height * 0.15f),
                        Offset(width * 0.95f, height * 0.25f)
                    )

                    // Draw line trend path dynamically.
                    for (i in 0 until coordinatePoints.size - 1) {
                        drawLine(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                            ),
                            start = coordinatePoints[i],
                            end = coordinatePoints[i + 1],
                            strokeWidth = 6f
                        )
                        // Glowing dots
                        drawCircle(
                            color = Color(0xFF00F0FF),
                            center = coordinatePoints[i],
                            radius = 6f
                        )
                    }
                    drawCircle(
                        color = Color(0xFFBD00FF),
                        center = coordinatePoints.last(),
                        radius = 8f
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("00:00 UTC", fontSize = 10.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    Text("08:00 UTC", fontSize = 10.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                    Text("16:00 UTC", fontSize = 10.sp, color = Color.Gray, fontFamily = FontFamily.Monospace)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- STATS NUMBERS ROW ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    StatMetricBox(title = "RESOLVING TIME", metric = "820ms", desc = "Average delay ratio", color = Color(0xFF00F0FF))
                }
                Box(modifier = Modifier.weight(1f)) {
                    StatMetricBox(title = "ACTIVE USERS", metric = "$activeUsersCount", desc = "Connected socket hubs", color = Color(0xFFBD00FF))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- DATABASE SECURITY CONTROLS ---
            Text(
                text = "DATABASE CLUSTER MANAGEMENT",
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
                Text(
                    text = "Cluster Scaling Controls",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Intermittently tune Atika GPT virtual nodes to increase computational threshold or secure user storage.",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Control Toggles
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Simulate High traffic load", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Simulates elevated traffic volume", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = queryMultiplier < 1f,
                        onCheckedChange = {
                            queryMultiplier = if (it) 0.5f else 1f
                            activeUsersCount = if (it) 1240 else 445
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00F0FF))
                    )
                }

                Divider(color = Color.DarkGray, modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Active Cluster Health State", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Forces offline simulated fallbacks", fontSize = 11.sp, color = Color.Gray)
                    }
                    Switch(
                        checked = clusterHealthHealthy,
                        onCheckedChange = { clusterHealthHealthy = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00F0FF))
                    )
                }
            }
        }
    }
}
}

@Composable
fun StatMetricBox(
    title: String,
    metric: String,
    desc: String,
    color: Color
) {
    GlassmorphicCard(
        cornerRadius = 14.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(text = title, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = metric, fontSize = 24.sp, fontWeight = FontWeight.Black, color = color)
            Text(text = desc, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))
        }
    }
}
