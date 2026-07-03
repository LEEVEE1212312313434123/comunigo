package com.example.comunigo.repository

import android.content.Context
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.PaymentRequest
import com.example.comunigo.data.model.PaymentDto
import java.util.UUID

class PaymentRepository(private val context: Context) {

    // Historial local temporal (en producción esto vendrá del backend/Firestore)
    private val localHistory = mutableListOf<PaymentDto>()

    /**
     * Procesa y registra un nuevo pago.
     */
    suspend fun processPayment(targetUserId: String, amount: Double, method: String, direction: String): Result<Boolean> {
        return try {
            val apiService = ApiClient.getClient(context).create(ApiService::class.java)
            val request = PaymentRequest(
                amount = amount,
                currency = "PEN",
                method = method,
                targetUserId = targetUserId,
                direction = direction
            )
            val response = apiService.processPayment(request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val errorBodyString = response.errorBody()?.string()
                var errorMessage = "Error en el pago: ${response.code()}"
                try {
                    if (!errorBodyString.isNullOrEmpty()) {
                        val jsonObject = org.json.JSONObject(errorBodyString)
                        if (jsonObject.has("error")) {
                            errorMessage = jsonObject.getString("error")
                        }
                    }
                } catch (e: Exception) {
                    // Ignore JSON parsing errors
                }
                Result.failure(Exception(errorMessage))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Obtiene el historial de pagos del usuario.
     */
    suspend fun getPaymentHistory(): Result<List<PaymentDto>> {
        return try {
            val apiService = ApiClient.getClient(context).create(ApiService::class.java)
            val response = apiService.getPaymentsHistory()
            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error al cargar historial: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
