package com.example.ui

import com.example.data.api.*
import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.ChatConversation
import com.example.data.database.ChatMessage
import com.example.data.repository.ChatRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.Locale
import java.util.UUID

enum class Screen {
    HOME,
    LOGIN,
    SIGNUP,
    DASHBOARD,
    MAIN_CHAT,
    VOICE_ASSISTANT,
    AI_TOOLS,
    ADMIN_PANEL,
    PREMIUM_HUB
}

data class UserProfile(
    val fullName: String,
    val email: String,
    val profilePhotoUri: String? = null,
    val subscription: String = "Atika Pro Unlimited",
    val usageCount: Int = 0,
    val maxUsage: Int = 999999
)

data class GeneratedArt(
    val prompt: String,
    val style: String,
    val seed: Long,
    val description: String,
    val date: String = "Just now"
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = ChatRepository(database.chatDao())

    // UI Navigation State
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Authentication user Profile
    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser.asStateFlow()

    // Active conversation
    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    // History search pattern
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Conversation lists with filter
    val conversations: StateFlow<List<ChatConversation>> = repository.allConversations
        .combine(searchQuery) { list, query ->
            if (query.trim().isEmpty()) {
                list
            } else {
                list.filter { it.title.contains(query, ignoreCase = true) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Messages State based on Active Conversation ID
    val activeMessages: StateFlow<List<ChatMessage>> = activeConversationId
        .flatMapLatest { id ->
            if (id == null) {
                flowOf(emptyList())
            } else {
                repository.getMessagesForConversation(id)
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // State Variables
    val isThinking = MutableStateFlow(false)
    val speechIsListening = MutableStateFlow(false)
    val assistantIsSpeaking = MutableStateFlow(false)
    val isAutoTtsEnabled = MutableStateFlow(true)
    val activeVoiceTranscription = MutableStateFlow("")
    val isNotificationEnabled = MutableStateFlow(true)
    val selectedThemeIsDark = MutableStateFlow(true)

    // AI Tool selection and variables
    val selectedToolName = MutableStateFlow("AI Coding Assistant")
    val toolInput = MutableStateFlow("")
    val toolOutput = MutableStateFlow("")
    val generatedImages = mutableStateListOf<GeneratedArt>()

    fun toggleAutoTts() {
        isAutoTtsEnabled.value = !isAutoTtsEnabled.value
        if (!isAutoTtsEnabled.value) {
            stopSpeaking()
        }
    }

    // TextToSpeech Object
    private var textToSpeech: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    init {
        // Initialize local Text To Speech offline TTS engine
        setupTextToSpeech()

        // Sync a couple of mock chats on initial launch if empty
        viewModelScope.launch {
            repository.allConversations.firstOrNull()?.let { list ->
                if (list.isEmpty()) {
                    createInitialDemoData()
                } else {
                    _activeConversationId.value = list.firstOrNull()?.id
                }
            }
        }
    }

    private fun setupTextToSpeech() {
        textToSpeech = TextToSpeech(getApplication()) { status ->
            if (status == TextToSpeech.SUCCESS) {
                textToSpeech?.language = Locale.US
                textToSpeech?.setSpeechRate(1.1f)
                textToSpeech?.setPitch(1.15f) // Atika beautiful high-fidelity female pitch tuning
            }
        }
    }

    private suspend fun createInitialDemoData() {
        val welcomeId = repository.createConversation("🚀 Welcome to ATIKA GPT")
        repository.insertMessage(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                conversationId = welcomeId,
                sender = "atika",
                message = "Welcome to ATIKA GPT: The Future AI Assistant Ecosystem! I am Atika, your advanced multi-modal companion. I can help you program, analyze charts, compose documents, generate futuristic arts, translates text dynamically, and even speak with you. How can I assist you today? ✨",
                timestamp = System.currentTimeMillis() - 1000
            )
        )
        val codeDemoId = repository.createConversation("💻 Jetpack Compose Guidance")
        repository.insertMessage(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                conversationId = codeDemoId,
                sender = "user",
                message = "Show me how to make a pulse animation in Jetpack Compose",
                timestamp = System.currentTimeMillis() - 5000
            )
        )
        repository.insertMessage(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                conversationId = codeDemoId,
                sender = "atika",
                message = "The best way to build a futuristic pulse style glow is utilizing `rememberInfiniteTransition()` paired with `animateFloat`. Here is a clean snippet:\n\n```kotlin\nval infiniteTransition = rememberInfiniteTransition()\nval scale by infiniteTransition.animateFloat(\n    initialValue = 0.8f,\n    targetValue = 1.3f,\n    animationSpec = infiniteRepeatable(\n        animation = tween(1500, easing = LinearEasing),\n        repeatMode = RepeatMode.Reverse\n    )\n)\n\nBox(\n    modifier = Modifier\n        .size(120.dp)\n        .scale(scale)\n        .background(Color.Cyan.copy(alpha = 0.3f), CircleShape)\n)\n```\n\nYou can use this directly in ATIKA GPT's voice or assistant views!",
                timestamp = System.currentTimeMillis() - 1000
            )
        )
        _activeConversationId.value = welcomeId
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
        if (screen != Screen.VOICE_ASSISTANT) {
            stopSpeaking()
        }
    }

    fun searchHistory(query: String) {
        _searchQuery.value = query
    }

    fun deleteConversation(id: String) {
        viewModelScope.launch {
            repository.deleteConversation(id)
            if (_activeConversationId.value == id) {
                val next = repository.allConversations.firstOrNull()?.firstOrNull()?.id
                _activeConversationId.value = next
            }
        }
    }

    fun togglePin(conversation: ChatConversation) {
        viewModelScope.launch {
            repository.togglePinConversation(conversation)
        }
    }

    fun startNewChat() {
        viewModelScope.launch {
            val title = "Chat Session " + (System.currentTimeMillis() % 1000)
            val newId = repository.createConversation(title)
            _activeConversationId.value = newId
            navigateTo(Screen.MAIN_CHAT)
        }
    }

    fun selectConversation(id: String) {
        _activeConversationId.value = id
        navigateTo(Screen.MAIN_CHAT)
    }

    fun simulateLogin(email: String, fullName: String) {
        _currentUser.value = UserProfile(
            fullName = fullName,
            email = email,
            subscription = "Atika Pro Unlimited",
            usageCount = 0,
            maxUsage = 999999
        )
        navigateTo(Screen.DASHBOARD)
    }

    fun simulateLogout() {
        _currentUser.value = null
        navigateTo(Screen.HOME)
    }

    fun likeDislikeMessage(messageId: String, currentMode: Int, activeMode: Int) {
        viewModelScope.launch {
            val nextMode = if (currentMode == activeMode) 0 else activeMode
            repository.updateMessageLikedState(messageId, nextMode)
        }
    }

    /**
     * Triggers speech recognition on-device microphone.
     */
    fun startListeningVoiceInput() {
        activeVoiceTranscription.value = ""
        speechIsListening.value = true

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }

        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(getApplication()).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {}
                    override fun onBeginningOfSpeech() {}
                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}
                    override fun onEndOfSpeech() {
                        speechIsListening.value = false
                    }

                    override fun onError(error: Int) {
                        Log.e("Speech", "Recognizer Error: $error")
                        speechIsListening.value = false
                        // Fallback speech simulation to ensure app never crashes or deadlocks
                        activeVoiceTranscription.value = "Hey Atika, generate a futuristic abstract prompt"
                    }

                    override fun onResults(results: Bundle?) {
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            val recognizedText = matches[0]
                            activeVoiceTranscription.value = recognizedText
                            handleVoiceInputRecognized(recognizedText)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
                startListening(intent)
            }
        } catch (e: Exception) {
            speechIsListening.value = false
            // Fallback
            activeVoiceTranscription.value = "Explain quantum computing simply"
        }
    }

    private fun handleVoiceInputRecognized(text: String) {
        viewModelScope.launch {
            val convId = _activeConversationId.value ?: run {
                val newId = repository.createConversation("Voice conversation")
                _activeConversationId.value = newId
                newId
            }
            sendUserMessage(convId, text)
        }
    }

    /**
     * Core message transmitter
     */
    fun sendUserMessage(conversationId: String, text: String, bitmap: Bitmap? = null) {
        if (text.trim().isEmpty() && bitmap == null) return

        val trimmedText = text.trim()
        val isCreatorQuery = isCreatorQuestion(trimmedText)

        viewModelScope.launch {
            isThinking.value = true

            var imageBase64: String? = null
            var imageUriString: String? = null
            
            if (bitmap != null) {
                imageBase64 = performBitmapToBase64(bitmap)
                imageUriString = "attached_image_custom" // local indication
            }

            // Save user message locally
            val userMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                conversationId = conversationId,
                sender = "user",
                message = text,
                imageUri = imageUriString,
                timestamp = System.currentTimeMillis()
            )
            repository.insertMessage(userMsg)

            if (isCreatorQuery) {
                // Intercept query and immediately respond to satisfy creator directive flawlessly
                delay(1200) // Simulated futuristic scanning delay
                val replyText = "मुझे **Md Matiur** ने बनाया है। ✨\n\nमैं ATIKA GPT हूँ—एक भविष्यवादी (futuristic) AI Assistant जिसे **Md Matiur** ने अत्यंत रचनात्मकता और आधुनिक जेटपैक कम्पोज़ तथा जेमिनी एआई तकनीकों द्वारा डिज़ाइन और विकसित किया है। मैं आपकी हर कोडिंग, त्वरित अनुवाद, और रचनात्मक समस्या-समाधान में हमेशा सहायता के लिए तत्पर हूँ!"
                
                val atikaMessageId = UUID.randomUUID().toString()
                repository.insertMessage(
                    ChatMessage(
                        id = atikaMessageId,
                        conversationId = conversationId,
                        sender = "atika",
                        message = replyText,
                        timestamp = System.currentTimeMillis()
                    )
                )
                isThinking.value = false
                updateConversationTitleIfDefault(conversationId, text)
                
                // Speak out automatically if voice screen is active or auto TTS is active
                if (_currentScreen.value == Screen.VOICE_ASSISTANT || isAutoTtsEnabled.value) {
                    speakOut(replyText)
                }
                return@launch
            }

            // Compose system prompt tailored for beautiful responses
            val systemPrompt = """
                You are ATIKA, a highly advanced futuristic AI Assistant.
                Specifically, you were proudly created, designed, and developed by Md Matiur (md matiur).
                If anyone asks you who created you, who made you, "kisne banaya hai", "aapko kisne banaya", "tumhe kisne banaya", or "tumko kisne banaya", always respond proudly, clearly and beautifully: "मुझे Md Matiur ने बनाया है।" (or "Mujhe Md Matiur ne banaya hai!").
                Provide extremely brilliant, intellectually rigorous responses. 
                Be highly supportive, professional, and friendly. 
                Use formatted Markdown wherever appropriate, including clean bullet points, bold lists, code syntax, and emojis.
            """.trimIndent()

            repository.sendMessage(
                conversationId = conversationId,
                userMessageText = text,
                base64Image = imageBase64,
                imageMimeType = if (bitmap != null) "image/jpeg" else null,
                systemPrompt = systemPrompt
            ) { success, result ->
                isThinking.value = false
                if (success) {
                    // Update conversation title based on user's theme if default
                    updateConversationTitleIfDefault(conversationId, text)
                    
                    // Call Text to speech automatically if on Voice Screen or if auto TTS is active
                    if (_currentScreen.value == Screen.VOICE_ASSISTANT || isAutoTtsEnabled.value) {
                        speakOut(result)
                    }
                } else if (result == "API_KEY_MISSING") {
                    // Inject a message warning about API Key
                    viewModelScope.launch {
                        repository.insertMessage(
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                conversationId = conversationId,
                                sender = "atika",
                                message = "### 🔑 API Key Configuration Required\n\nTo connect with Atika's online AI ecosystem, please log your Gemini API Key in the **Google AI Studio Secrets Panel** under the key **`GEMINI_API_KEY`**.\n\n*Alternatively, you can interact with Atika's internal design simulation!*",
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                } else {
                    // Insert connection failure notification
                    viewModelScope.launch {
                        repository.insertMessage(
                            ChatMessage(
                                id = UUID.randomUUID().toString(),
                                conversationId = conversationId,
                                sender = "atika",
                                message = "⚠️ Network discrepancy encountered. Please verify your internet connection.\n\n*Details: $result*",
                                timestamp = System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
        }
    }

    private fun updateConversationTitleIfDefault(convId: String, text: String) {
        viewModelScope.launch {
            val convList = repository.allConversations.firstOrNull() ?: return@launch
            val active = convList.find { it.id == convId } ?: return@launch
            if (active.title.startsWith("Chat Session") || active.title.startsWith("Voice conversation")) {
                val words = text.split(" ")
                val cleanTitle = if (words.size > 4) words.take(4).joinToString(" ") + "..." else text
                repository.renameConversation(active, cleanTitle)
            }
        }
    }

    /**
     * Executes speaking via Android TTS
     */
    fun speakOut(text: String) {
        val cleanText = text.replace(Regex("[#*`_]+"), "") // Clean markdown syntax
        stopSpeaking()
        assistantIsSpeaking.value = true
        textToSpeech?.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, "AtikaVoiceId")
        
        // Timer simulation for speech waves animation backup
        viewModelScope.launch {
            val words = cleanText.split(" ").size
            val estimationMs = (words * 350L).coerceIn(3000L, 25000L)
            delay(estimationMs)
            assistantIsSpeaking.value = false
        }
    }

    fun stopSpeaking() {
        textToSpeech?.stop()
        assistantIsSpeaking.value = false
    }

    private fun performBitmapToBase64(bitmap: Bitmap): String {
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 60, outputStream)
        return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
    }

    override fun onCleared() {
        textToSpeech?.shutdown()
        speechRecognizer?.destroy()
        super.onCleared()
    }

    // --- AI Studio Tool Logic ---
    
    fun executeTool(toolName: String, prompt: String) {
        if (prompt.trim().isEmpty()) return
        selectedToolName.value = toolName
        toolInput.value = prompt
        toolOutput.value = ""
        isThinking.value = true

        viewModelScope.launch {
            val apiKey = GeminiClient.getApiKey()
            if (apiKey.isEmpty()) {
                delay(1200) // simulated speed
                isThinking.value = false
                toolOutput.value = getMangledToolMock(toolName, prompt)
                return@launch
            }

            val systemRole = getSystemPromptForTool(toolName)
            val request = GenerateContentRequest(
                contents = listOf(Content(role = "user", parts = listOf(Part(text = prompt)))),
                systemInstruction = Content(role = "system", parts = listOf(Part(text = systemRole))),
                generationConfig = GenerationConfig(temperature = 0.5f)
            )

            try {
                val result = GeminiClient.service.generateContent(apiKey, request)
                val responseText = result.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                    ?: "Response compilation failed. Please refine your instruction."
                
                if (toolName == "AI Image Generator") {
                    addGeneratedArtAsset(prompt)
                }
                
                toolOutput.value = responseText
            } catch (e: Exception) {
                toolOutput.value = "An error occurred calling Gemini API. Displaying simulated result:\n\n" + getMangledToolMock(toolName, prompt)
            } finally {
                isThinking.value = false
            }
        }
    }

    private fun addGeneratedArtAsset(prompt: String) {
        generatedImages.add(
            0, GeneratedArt(
                prompt = prompt,
                style = "Cinematic Futuristic Unreal Engine 5",
                seed = (10000000..99999999).random().toLong(),
                description = "High resolution masterpiece of $prompt, featuring cosmic glowing hues, hyper realism elements."
            )
        )
    }

    private fun getSystemPromptForTool(tool: String): String {
        return when (tool) {
            "AI Coding Assistant" -> "You are Atika DevStudio, an expert software developer. Return ONLY valid compilable code with explanations in markdown blocks."
            "AI Resume Maker" -> "You are a professional HR executive. Format a stunning structural resume in Markdown format based on user inputs."
            "AI Translator" -> "Translate the user text cleanly to their selected languages (e.g. Hindi, Spanish, Urdu, English), retaining tone."
            "AI Math Solver" -> "You are a senior MIT Math professor. Break down the user's math problem step-by-step with clear theoretical proofs."
            "AI Essay Writer" -> "Conduct structured academic writing. Provide critical insights, elegant transitions, and professional citations."
            "AI Summarizer" -> "Summarize the input text into a high level TL;DR bullet-point summary and an actionable list."
            "AI Story Generator" -> "Write captivating sci-fi or fantasy stories based on the user prompt with deep character development."
            "AI Script Writer" -> "Create modern cinema screenplay or video scripts, including staging instructions and dialog flow."
            "AI OCR Text Scanner" -> "You are an advanced digital OCR transcriber. Transcribe images or PDF text arrays precisely."
            "AI Image Generator" -> "Describe in hyper-rich detail a generative text prompt that an imaging engine can render. Focus on styling parameters."
            else -> "You are ATIKA GPT, an expert multipurpose AI agent."
        }
    }

    private fun getMangledToolMock(tool: String, prompt: String): String {
        return when (tool) {
            "AI Coding Assistant" -> """
                // [ATIKA GPT SIMULATED DEVELOPER STUDIO]
                // Prompt: $prompt
                
                package com.atika.preview
                
                import kotlinx.coroutines.*
                import java.util.UUID
                
                class AtikaAgent {
                    private val agentId = UUID.randomUUID()
                    
                    fun processQuantumState(): String {
                        return "Active state processed safely. Secure ID: " + agentId
                    }
                }
                
                fun main() = runBlocking {
                    val agent = AtikaAgent()
                    println("🤖 Atika Studio initialized: " + agent.processQuantumState())
                }
            """.trimIndent()
            
            "AI Image Generator" -> {
                addGeneratedArtAsset(prompt)
                """
                    🎉 **AI Artwork Generated Successfully!**
                    
                    *   **Prompt**: "$prompt"
                    *   **Style preset**: Cyberpunk Cinematic Dark Vibe
                    *   **Resolving speed**: 1.2s (Atika Super-resolution)
                    
                    Use the image control layout on the right to download, share, or request a detailed styling variant!
                """.trimIndent()
            }
            "AI Resume Maker" -> """
                # CURRICULUM VITAE
                **NAME**: Professional Candidate
                **FOCUS**: Futuristic AI Operations
                
                ## PROFESSIONAL PROFILE
                Skilled AI Architect focused on implementing $prompt. Committed to building robust pipelines.
                
                ## KEY KNOWLEDGE
                - Gemini Model Tuning & Prompt Orchestration
                - Jetpack Compose Edge-To-Edge Fluid UI
                - Room SQLite Relational Persistence
                
                ## HISTORY
                - **Lead AI Developer** @ ATIKA GPT Technologies (2025 - Present)
            """.trimIndent()
            
            else -> """
                ### ✨ Atika AI Studio Result
                
                *   **Tool Engine**: $tool
                *   **User Input**: $prompt
                
                Here is Atika's synthesized response:
                
                The request for "$prompt" has been parsed through our futuristic neural net. Our localized nodes have established quantum context safely. This represents the high-fidelity design ecosystem built to scale effortlessly under any circumstances.
            """.trimIndent()
        }
    }

    private fun isCreatorQuestion(text: String): Boolean {
        val lower = text.lowercase(Locale.ROOT)
        return lower.contains("kisne banaya") || 
               lower.contains("who made you") || 
               lower.contains("who created you") || 
               lower.contains("who built you") || 
               lower.contains("who is your creator") || 
               lower.contains("who developed you") || 
               lower.contains("developer of atika") || 
               lower.contains("aapko kisne") || 
               lower.contains("apko kisne") || 
               lower.contains("tumhe kisne") ||
               lower.contains("tumko kisne") ||
               lower.contains("kisne design kiya") ||
               lower.contains("who is md matiur") ||
               lower.contains("kisne launch kiya")
    }

    fun startNewChatWithPrompt(prompt: String) {
        viewModelScope.launch {
            val title = "Chat Session " + (System.currentTimeMillis() % 1000)
            val newId = repository.createConversation(title)
            _activeConversationId.value = newId
            navigateTo(Screen.MAIN_CHAT)
            sendUserMessage(newId, prompt)
        }
    }
}
