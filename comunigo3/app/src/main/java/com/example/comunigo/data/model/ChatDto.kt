package com.example.comunigo.data.model

import java.util.Date

/**
 * DTO for a single chat message exchanged with the OpenAI API.
 * @param role "user" or "assistant"
 * @param content The text content of the message.
 * @param timestamp Unix epoch millis when the message was created.
 */
 data class ChatDto(
    val role: String,
    val content: String,
    val timestamp: Long = Date().time
 )