package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.ChatViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    
    private val viewModel: ChatViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-edge safe bleed
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val currentUser by viewModel.currentUser.collectAsState()
                val activeId by viewModel.activeConversationId.collectAsState()
                
                val conversations by viewModel.conversations.collectAsState()
                val messages by viewModel.activeMessages.collectAsState()
                
                val isThinking by viewModel.isThinking.collectAsState()
                val speechIsListening by viewModel.speechIsListening.collectAsState()
                val assistantIsSpeaking by viewModel.assistantIsSpeaking.collectAsState()
                
                val activeTranscription by viewModel.activeVoiceTranscription.collectAsState()
                val searchQuery by viewModel.searchQuery.collectAsState()
                
                val selectedTool by viewModel.selectedToolName.collectAsState()
                val toolInput by viewModel.toolInput.collectAsState()
                val toolOutput by viewModel.toolOutput.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    // Navigation routing controller
                    when (currentScreen) {
                        Screen.HOME -> {
                            HomeScreen(
                                onNavigate = { viewModel.navigateTo(it) },
                                onQuickChat = { prompt ->
                                    if (currentUser == null) {
                                        viewModel.simulateLogin("guest@atika.ai", "Guest Pilot")
                                    }
                                    viewModel.startNewChatWithPrompt(prompt)
                                },
                                isLoggedIn = currentUser != null
                            )
                        }
                        Screen.LOGIN, Screen.SIGNUP -> {
                            LoginSignupScreen(
                                currentScreen = currentScreen,
                                onNavigate = { viewModel.navigateTo(it) },
                                onLoginSuccess = { email, name ->
                                    viewModel.simulateLogin(email, name)
                                }
                            )
                        }
                        Screen.DASHBOARD -> {
                            DashboardScreen(
                                user = currentUser,
                                onNavigate = { viewModel.navigateTo(it) },
                                onSelectTool = { viewModel.selectedToolName.value = it },
                                onLogoutClick = { viewModel.simulateLogout() }
                            )
                        }
                        Screen.MAIN_CHAT -> {
                            val isAutoTts by viewModel.isAutoTtsEnabled.collectAsState()
                            val assistantIsSpeaking by viewModel.assistantIsSpeaking.collectAsState()
                            ChatScreen(
                                conversations = conversations,
                                activeId = activeId,
                                messages = messages,
                                isThinking = isThinking,
                                searchQuery = searchQuery,
                                onSearchQueryChange = { viewModel.searchHistory(it) },
                                onSelectConversation = { viewModel.selectConversation(it) },
                                onStartNewChat = { viewModel.startNewChat() },
                                onDeleteConversation = { viewModel.deleteConversation(it) },
                                onTogglePin = { viewModel.togglePin(it) },
                                onSendMessage = { text, id, bitmap ->
                                    if (id != null) {
                                        viewModel.sendUserMessage(id, text, bitmap)
                                    }
                                },
                                onLikeDislike = { id, current, target ->
                                    viewModel.likeDislikeMessage(id, current, target)
                                },
                                onReadMessage = { viewModel.speakOut(it) },
                                onNavigate = { viewModel.navigateTo(it) },
                                isAutoTtsEnabled = isAutoTts,
                                onToggleAutoTts = { viewModel.toggleAutoTts() },
                                assistantIsSpeaking = assistantIsSpeaking,
                                onStopSpeaking = { viewModel.stopSpeaking() }
                            )
                        }
                        Screen.VOICE_ASSISTANT -> {
                            VoiceAssistantScreen(
                                speechIsListening = speechIsListening,
                                assistantIsSpeaking = assistantIsSpeaking,
                                activeTranscription = activeTranscription,
                                onStartSpeech = { viewModel.startListeningVoiceInput() },
                                onStopSpeech = { viewModel.stopSpeaking() },
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                        Screen.AI_TOOLS -> {
                            AIToolsScreen(
                                selectedTool = selectedTool,
                                onSelectTool = { viewModel.selectedToolName.value = it },
                                toolInput = toolInput,
                                onToolInputChanged = { viewModel.toolInput.value = it },
                                toolOutput = toolOutput,
                                isThinking = isThinking,
                                generatedImages = viewModel.generatedImages,
                                onExecuteTool = { tool, prompt ->
                                    viewModel.executeTool(tool, prompt)
                                },
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                        Screen.ADMIN_PANEL -> {
                            AdminPanelScreen(
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                        Screen.PREMIUM_HUB -> {
                            PremiumScreen(
                                onNavigate = { viewModel.navigateTo(it) }
                            )
                        }
                    }
                }
            }
        }
    }
}
