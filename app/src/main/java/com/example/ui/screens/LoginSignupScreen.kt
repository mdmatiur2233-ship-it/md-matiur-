package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Screen
import com.example.ui.components.GlassmorphicCard

@Composable
fun LoginSignupScreen(
    currentScreen: Screen,
    onNavigate: (Screen) -> Unit,
    onLoginSuccess: (String, String) -> Unit
) {
    val isLoginMode = currentScreen == Screen.LOGIN

    // Form inputs state
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    
    // UI Helpers
    var rememberMe by remember { mutableStateOf(true) }
    var passwordVisible by remember { mutableStateOf(false) }
    var showOtpDialog by remember { mutableStateOf(false) }
    var otpValue by remember { mutableStateOf("") }
    var photoPathStr by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            // Background cosmic gradients (Immersive UI: top right purple, bottom left cyan)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                // Purple ambient glow - top right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF8B5CF6).copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(canvasWidth * 0.85f, canvasHeight * 0.15f),
                        radius = canvasWidth * 0.8f
                    )
                )
                // Cyan ambient glow - bottom left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFF0891B2).copy(alpha = 0.20f), Color.Transparent),
                        center = androidx.compose.ui.geometry.Offset(canvasWidth * 0.15f, canvasHeight * 0.85f),
                        radius = canvasWidth * 0.8f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(max = 440.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Back to home trigger
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .clickable { onNavigate(Screen.HOME) },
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
                        text = "BACK TO HOME",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF00F0FF),
                        letterSpacing = 1.sp
                    )
                }

                // Core Glass Card encompassing login forms
                GlassmorphicCard(
                    cornerRadius = 24.dp,
                    backgroundAlpha = 0.45f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isLoginMode) "AUTHENTICATE GATEWAY" else "REVOLUTIONARY ENTRANCE",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = if (isLoginMode) "Access ATIKA GPT futuristic AI nodes" else "Generate secure credentials to lock cloud back-up synchronization",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 24.dp)
                    )

                    if (!isLoginMode) {
                        // Profile photo simulator
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .clickable {
                                    photoPathStr = "avatar_cyber_default"
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (photoPathStr == null) {
                                            Color(0xFF16142A)
                                        } else {
                                            Color(0xFF00F0FF).copy(0.2f)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (photoPathStr == null) Color.Gray else Color(0xFF00F0FF),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Upload Avatar",
                                    tint = if (photoPathStr == null) Color.Gray else Color(0xFF00F0FF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text(
                                    text = if (photoPathStr == null) "Upload Avatar" else "Avatar Synced ✔",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = if (photoPathStr == null) "Click to attach profile icon" else "Cyber avatar loaded successfully",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        // Full Name Input
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = Color(0xFF00F0FF)
                            )
                        )
                    }

                    // Email Input
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Gateway") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFF00F0FF)
                        )
                    )

                    // Password Input
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Access Key (Password)") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFF00F0FF)
                        )
                    )

                    if (!isLoginMode) {
                        // Confirm Password Input
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Access Key") },
                            leadingIcon = { Icon(Icons.Default.LockReset, contentDescription = null) },
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.LightGray,
                                focusedBorderColor = Color(0xFF00F0FF)
                            )
                        )
                    } else {
                        // Remember me & Forgot Password Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = rememberMe,
                                    onCheckedChange = { rememberMe = it },
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF00F0FF))
                                )
                                Text(text = "Keep Connected", fontSize = 12.sp, color = Color.White)
                            }
                            Text(
                                text = "Forgot Pass?",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF00F0FF),
                                modifier = Modifier
                                    .padding(vertical = 12.dp)
                                    .clickable {
                                        validationError = "OTP password override sequence triggered! Code sent."
                                        showOtpDialog = true
                                    }
                            )
                        }
                    }

                    // Validation Error presentation block
                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            color = Color(0xFFFF416C),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp)
                        )
                    }

                    // Main Submit Action Button with gradient background
                    Button(
                        onClick = {
                            validationError = null
                            if (email.isEmpty() || password.isEmpty()) {
                                validationError = "All access fields must be completed."
                                return@Button
                            }
                            if (!isLoginMode) {
                                if (fullName.isEmpty()) {
                                    validationError = "Full Name is required."
                                    return@Button
                                }
                                if (password != confirmPassword) {
                                    validationError = "Credentials mismatch. Confirm passwords."
                                    return@Button
                                }
                                // Request signup OTP
                                showOtpDialog = true
                            } else {
                                // Login Success directly
                                onLoginSuccess(email, "Atika User")
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(top = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF00F0FF), Color(0xFFBD00FF))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isLoginMode) "INITIALIZE ACCESS" else "VALIDATE PROTOCOL",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Floating horizontal dividers matching ChatGPT layouts
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Divider(modifier = Modifier.weight(1f), color = Color.DarkGray)
                        Text(
                            text = "SYNC WITH SECURITY",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(horizontal = 12.dp),
                            letterSpacing = 1.sp
                        )
                        Divider(modifier = Modifier.weight(1f), color = Color.DarkGray)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Custom Google Authenticator Sign In block
                    OutlinedButton(
                        onClick = {
                            onLoginSuccess("collaborator@google.com", "Google Collaborator")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        border = BorderStroke(1.dp, Color.DarkGray)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GTranslate,
                                contentDescription = "Google Icon",
                                tint = Color(0xFF00F0FF),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Sign-in with Google Ecosystem",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Form toggling trigger down at footer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isLoginMode) "New member of Atika?" else "Already active companion?",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isLoginMode) "Sync account structure" else "Authenticate Gateway",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00F0FF),
                            modifier = Modifier.clickable {
                                validationError = null
                                if (isLoginMode) onNavigate(Screen.SIGNUP) else onNavigate(Screen.LOGIN)
                            }
                        )
                    }
                }
            }
        }
    }

    // OTP verification simulated dialog box
    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            containerColor = Color(0xFF0B0A18),
            title = {
                Text(
                    text = "QUANTUM OTP VALIDATION",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF00F0FF)
                )
            },
            text = {
                Column {
                    Text(
                        text = "A critical access validation code has been projected safely. Enter standard OTP '8888' to confirm identity sync:",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = otpValue,
                        onValueChange = { otpValue = it },
                        placeholder = { Text("Code") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.LightGray,
                            focusedBorderColor = Color(0xFF00F0FF)
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (otpValue == "8888") {
                            showOtpDialog = false
                            onLoginSuccess(
                                email.ifEmpty { "newuser@atikagpt.com" },
                                fullName.ifEmpty { "Atika Pilot" }
                            )
                        } else {
                            validationError = "Security check failed. Try Code: '8888'"
                            showOtpDialog = false
                        }
                    }
                ) {
                    Text("VALIDATE CODE", fontWeight = FontWeight.Bold, color = Color(0xFFBD00FF))
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("ABORT", color = Color.Gray)
                }
            }
        )
    }
}
