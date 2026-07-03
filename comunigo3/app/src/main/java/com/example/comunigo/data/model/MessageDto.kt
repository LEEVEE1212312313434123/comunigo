package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representa un mensaje de chat entre usuarios.
 */
data class MessageDto(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("senderId")
    val senderId: String = "",

    @SerializedName("receiverId")
    val receiverId: String = "",

    @SerializedName("content")
    val content: String = "",

    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
