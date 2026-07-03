package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object que representa el contenido extraído de un código QR.
 */
data class QrPayloadDto(
    @SerializedName("type")
    val type: String = "payment", // "payment" or "profile"

    @SerializedName("name")
    val name: String = "",

    @SerializedName("phone")
    val phone: String = "",
    
    @SerializedName("userId")
    val userId: String = "",

    @SerializedName("email")
    val email: String = "",

    @SerializedName("unitId")
    val unitId: String = "",
    
    @SerializedName("routeId")
    val routeId: String = "",
    
    @SerializedName("amount")
    val amount: Double = 0.0,
    
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)
