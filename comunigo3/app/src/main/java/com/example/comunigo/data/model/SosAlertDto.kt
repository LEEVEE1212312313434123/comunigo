package com.example.comunigo.data.model

import java.util.UUID

data class SosAlertDto(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "sent"
)
