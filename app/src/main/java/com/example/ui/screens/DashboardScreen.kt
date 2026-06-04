package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.UserProfile
import com.example.ui.components.GlassmorphicCard
import androidx.compose.ui.geometry.Offset

data class QuickMenuAction(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val target: Screen,
    val toolName: String? = null
)

@Composable
fun DashboardScreen(
    user: UserProfile?,
    onNavigate: (Screen) -> Unit,
    onSelectTool: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    val activeUser = user ?: UserProfile(
        fullName = "Guest Explorer",
        email = "guest@atikagpt.com",
        subscription = "Atika Pro Unlimited",
        usageCount = 0,
        maxUsage = 999999
    )

    val menuItems = listOf(
        QuickMenuAction(
            title = "Launch Chat",
            description = "Converse with Atika 2.5",
            icon = Icons.Default.ChatBubbleOutline,
            target = Screen.MAIN_CHAT
        ),
        QuickMenuAction(
            title = "Coding Studio",
            description = "Generate & debug code",
            icon = Icons.Default.Code,
            target = Screen.AI_TOOLS,
            toolName = "AI Coding Assistant"
        ),
        QuickMenuAction(
            title = "Image Generator",
            description = "Realistic text to art presets",
            icon = Icons.Default.Image,
            target = Screen.AI_TOOLS,
            toolName = "AI Image Generator"
        ),
        QuickMenuAction(
            title = "Vocal Assistant",
            description = "Hey Atika wake controls",
            icon = Icons.Default.Mic,
            target = Screen.VOICE_ASSISTANT
        ),
        QuickMenuAction(
            title = "Premium Hub",
            description = "Cloned speech, studio automation",
            icon = Icons.Default.Stars,
            target = Screen.PREMIUM_HUB
        ),
        QuickMenuAction(
            title = "Admin Controls",
            description = "Database and cluster analytics",
            icon = Icons.Default.AdminPanelSettings,
            target = Screen.ADMIN_PANEL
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Spacer(modifier = Modifier.height(16.dp))

            // --- HEADER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "WELCOME BACK, PILOT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F0FF),
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = activeUser.fullName,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                // Log out action trigger
                IconButton(
                    onClick = onLogoutClick,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFF1E1435), CircleShape)
                        .border(1.dp, Color(0xFF00F0FF).copy(0.3f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Log Out",
                        tint = Color(0xFF00F0FF)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- USER STATUS & LIMITS BAR ---
            GlassmorphicCard(
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFFBD00FF).copy(0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.OfflineBolt,
                                contentDescription = null,
                                tint = Color(0xFFBD00FF)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Active Node Plan",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = activeUser.subscription,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF00F0FF).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFF00F0FF), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "SYNCED",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F0FF)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Progress ratio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Cluster Credits Usage", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        text = "Unlimited Queries (∞)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F0FF)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = 1.0f,
                    color = Color(0xFF00F0FF),
                    trackColor = Color.DarkGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- SYSTEM ECOSYSTEM INTERACTIVE GRID ---
            Text(
                text = "SYSTEM ECOSYSTEM NODES",
                fontSize = 12.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Let's lay this out custom-ly in rows to bypass any Grid scrolling layout locks
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                for (i in menuItems.indices step 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val item1 = menuItems[i]
                        Box(modifier = Modifier.weight(1f)) {
                            DashboardActionCard(item = item1) {
                                if (item1.toolName != null) {
                                    onSelectTool(item1.toolName)
                                }
                                onNavigate(item1.target)
                            }
                        }

                        if (i + 1 < menuItems.size) {
                            val item2 = menuItems[i + 1]
                            Box(modifier = Modifier.weight(1f)) {
                                DashboardActionCard(item = item2) {
                                    if (item2.toolName != null) {
                                        onSelectTool(item2.toolName)
                                    }
                                    onNavigate(item2.target)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- QUICK NOTIFICATIONS PANEL ---
            GlassmorphicCard(
                cornerRadius = 14.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = null,
                        tint = Color(0xFF0DF5E3),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ATIKA BROADCAST SYSTEM",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0DF5E3),
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Atika speech cloned models upgraded dynamically globally near you! Voice responses operate at lower latency.",
                            fontSize = 12.sp,
                            color = Color.LightGray,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
}

@Composable
fun DashboardActionCard(
    item: QuickMenuAction,
    onClick: () -> Unit
) {
    GlassmorphicCard(
        cornerRadius = 16.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Color(0x3300F0FF), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = Color(0xFF00F0FF),
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Column {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = Color.Gray,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}
