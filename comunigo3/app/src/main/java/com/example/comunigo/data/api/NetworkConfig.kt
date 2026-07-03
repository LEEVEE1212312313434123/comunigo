package com.example.comunigo.data.api

object NetworkConfig {
    private const val BASE_URL = "https://implement-ninetieth-vascular.ngrok-free.dev/public/api/"

    /**
     * Retorna la URL base correspondiente (Ngrok).
     */
    fun getBaseUrl(): String = BASE_URL
}
