package com.example.comunigo.repository

import com.example.comunigo.data.model.ChatDto
import com.example.comunigo.data.api.ApiClient
import android.content.Context
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.ChatProcessRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChatRepository(private val context: Context) {
    private val localDataManager = com.example.comunigo.utils.ChatLocalDataManager(context)
    private val _messages = MutableStateFlow<List<ChatDto>>(localDataManager.getMessages())
    val messages: StateFlow<List<ChatDto>> get() = _messages.asStateFlow()

    private val api: ApiService by lazy {
        ApiClient.getClient(context).create(ApiService::class.java)
    }

    /**
     * Envía el mensaje del usuario al backend PHP que procesa la respuesta con OpenAI.
     */
    suspend fun askAi(userMessage: String): Result<String> {
        return try {
            val request = ChatProcessRequest(message = userMessage)
            val response = api.processChat(request)
            if (response.isSuccessful) {
                val reply = response.body()?.reply ?: "Sin respuesta."
                Result.success(reply)
            } else {
                Result.failure(Exception("Error de API: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /** Add a message to the local state */
    fun addLocalMessage(message: ChatDto) {
        localDataManager.saveMessage(message)
        _messages.value = localDataManager.getMessages()
    }

    /** Delete a message from the local state */
    fun deleteLocalMessage(message: ChatDto) {
        localDataManager.deleteMessage(message)
        _messages.value = localDataManager.getMessages()
    }

    /** Clears the local chat history */
    fun clearHistory() {
        localDataManager.clearHistory()
        _messages.value = emptyList()
    }

    /** Mock listener for compatibility if needed, though no longer relies on Firestore */
    fun startListening(onError: (Exception) -> Unit = {}) {
        // No-op for local memory cache
    }

    fun stopListening() {
        // No-op
    }
}
