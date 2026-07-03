package com.example.comunigo.data.model

data class SosAlert(
    val senderName: String,
    val senderPhone: String,
    val senderEmail: String? = null,
    val latitude: Double,
    val longitude: Double,
    val timestamp: String,
    val timestampMs: Long = System.currentTimeMillis() // Used for the 24h expiration
)
