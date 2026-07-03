package com.example.comunigo.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

/**
 * Retrofit interface for the OpenAI Chat Completion API.
 */
interface ChatService {
    @Headers("Content-Type: application/json")
    @POST("v1/chat/completions")
    suspend fun sendChat(@Body request: ChatRequest): Response<ChatResponse>
}

// Request/Response models for the OpenAI endpoint

data class ChatRequest(
    val model: String = "gpt-3.5-turbo",
    val messages: List<ChatMessage>
)

data class ChatMessage(
    val role: String,
    val content: String
)

data class ChatResponse(
    val choices: List<Choice>
) {
    data class Choice(val message: ChatMessage)
}
