package com.example.data.repository

import com.example.data.api.*
import com.example.data.database.ChatDao
import com.example.data.database.ChatConversation
import com.example.data.database.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.UUID

class ChatRepository(private val chatDao: ChatDao) {

    val allConversations: Flow<List<ChatConversation>> = chatDao.getAllConversations()

    fun getMessagesForConversation(conversationId: String): Flow<List<ChatMessage>> {
        return chatDao.getMessagesForConversation(conversationId)
    }

    suspend fun createConversation(title: String): String = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        chatDao.insertConversation(ChatConversation(id = id, title = title))
        id
    }

    suspend fun insertMessage(message: ChatMessage) = withContext(Dispatchers.IO) {
        chatDao.insertMessage(message)
    }

    suspend fun deleteConversation(id: String) = withContext(Dispatchers.IO) {
        chatDao.deleteConversationById(id)
    }

    suspend fun togglePinConversation(conversation: ChatConversation) = withContext(Dispatchers.IO) {
        chatDao.updateConversation(conversation.copy(isPinned = !conversation.isPinned))
    }

    suspend fun renameConversation(conversation: ChatConversation, newTitle: String) = withContext(Dispatchers.IO) {
        chatDao.updateConversation(conversation.copy(title = newTitle))
    }

    suspend fun updateMessageLikedState(messageId: String, likedState: Int) = withContext(Dispatchers.IO) {
        chatDao.updateMessageLikedState(messageId, likedState)
    }

    /**
     * Sends message to standard Gemini API beta. Maps previous conversation history.
     */
    suspend fun sendMessage(
        conversationId: String,
        userMessageText: String,
        imageUri: String? = null,
        base64Image: String? = null,
        imageMimeType: String? = null,
        systemPrompt: String? = null,
        onResponse: suspend (Boolean, String) -> Unit // isSuccess, text
    ) = withContext(Dispatchers.IO) {
        val apiKey = GeminiClient.getApiKey()
        if (apiKey.isEmpty()) {
            onResponse(false, "API_KEY_MISSING")
            return@withContext
        }

        // 1. Fetch previous messages for context
        val previousMessages = chatDao.getMessagesForConversation(conversationId).firstOrNull()?.takeLast(16) ?: emptyList()

        // 2. Map history to Gemini Api Content structures
        val contentList = mutableListOf<Content>()
        
        previousMessages.forEach { msg ->
            if (msg.message != "API_KEY_MISSING") {
                val roleName = if (msg.sender == "user") "user" else "model"
                contentList.add(Content(role = roleName, parts = listOf(Part(text = msg.message))))
            }
        }

        // Add current User message
        val currentParts = mutableListOf<Part>()
        currentParts.add(Part(text = userMessageText))
        if (base64Image != null && imageMimeType != null) {
            currentParts.add(Part(inlineData = InlineData(mimeType = imageMimeType, data = base64Image)))
        }
        contentList.add(Content(role = "user", parts = currentParts))

        // Create System Instruction
        val systemInstructionContent = systemPrompt?.let {
            Content(role = "system", parts = listOf(Part(text = it)))
        }

        val request = GenerateContentRequest(
            contents = contentList,
            systemInstruction = systemInstructionContent,
            generationConfig = GenerationConfig(temperature = 0.7f)
        )

        try {
            val response = GeminiClient.service.generateContent(apiKey, request)
            val replyText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I apologize, but I received an empty response. Please try again."
            
            // Save Atika reply
            val atikaMessageId = UUID.randomUUID().toString()
            chatDao.insertMessage(
                ChatMessage(
                    id = atikaMessageId,
                    conversationId = conversationId,
                    sender = "atika",
                    message = replyText,
                    timestamp = System.currentTimeMillis()
                )
            )
            onResponse(true, replyText)
        } catch (e: Exception) {
            onResponse(false, e.localizedMessage ?: "An unknown connection error occurred. Make sure your internet is stable.")
        }
    }
}
