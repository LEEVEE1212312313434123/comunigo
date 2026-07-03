package com.example.comunigo.ui.chat

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.model.ChatDto
import com.example.comunigo.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChatRepository(application)

    val messages: StateFlow<List<ChatDto>> = repository.messages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        repository.startListening(
            onError = { e ->
                _error.value = e.message ?: "Error al sincronizar historial"
            }
        )
    }

    /**
     * Envía el mensaje del usuario al backend PHP que procesa la respuesta con OpenAI.
     */
    fun sendMessage(content: String) {
        if (content.isBlank()) return

        viewModelScope.launch {
            _error.value = null
            val userMsg = ChatDto(role = "user", content = content)
            try {
                // 1. Guardar mensaje de usuario localmente
                repository.addLocalMessage(userMsg)
                _isLoading.value = true

                // 2. Consultar al backend
                val result = repository.askAi(content)
                result.onSuccess { reply ->
                    val assistantMsg = ChatDto(role = "assistant", content = reply)
                    // 3. Guardar respuesta del asistente localmente
                    repository.addLocalMessage(assistantMsg)
                }.onFailure { e ->
                    _error.value = e.message ?: "Error al obtener respuesta de IA"
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al enviar mensaje"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
    
    fun deleteMessage(message: ChatDto) {
        repository.deleteLocalMessage(message)
    }

    fun clearHistory() {
        repository.clearHistory()
    }

    override fun onCleared() {
        super.onCleared()
        repository.stopListening()
    }
}
