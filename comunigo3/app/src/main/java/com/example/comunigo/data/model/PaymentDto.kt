package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Representa una transacción de pago registrada en el historial del usuario.
 */
data class PaymentDto(
    @SerializedName("id")
    val id: String = "",

    @SerializedName("sender_user_id")
    val senderUserId: String = "",

    @SerializedName("receiver_user_id")
    val receiverUserId: String = "",

    @SerializedName("amount")
    val amount: Double = 0.0,

    @SerializedName("payment_method")
    val paymentMethod: String = "",

    @SerializedName("status")
    val status: String = "completed",

    @SerializedName("created_at")
    val createdAt: String? = null
)
