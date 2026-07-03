package com.example.comunigo.repository

import android.content.Context
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.SosTriggerRequest
import com.example.comunigo.data.model.SosAlertDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SosRepository(private val context: Context) {
    private val _alerts = MutableStateFlow<List<SosAlertDto>>(emptyList())
    val alerts: StateFlow<List<SosAlertDto>> get() = _alerts

    suspend fun sendSos(alert: SosAlertDto): Result<SosAlertDto> {
        return try {
            val apiService = ApiClient.getClient(context).create(ApiService::class.java)
            val request = SosTriggerRequest(latitude = alert.latitude, longitude = alert.longitude)
            val response = apiService.triggerSos(request)
            
            if (response.isSuccessful) {
                val updated = _alerts.value + alert
                _alerts.value = updated
                Result.success(alert)
            } else {
                Result.failure(Exception("Error al enviar SOS: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAlerts(): Result<List<SosAlertDto>> {
        return Result.success(_alerts.value)
    }
}
