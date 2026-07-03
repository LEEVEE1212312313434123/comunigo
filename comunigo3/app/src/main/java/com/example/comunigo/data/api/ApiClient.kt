package com.example.comunigo.data.api

import android.content.Context
import com.example.comunigo.utils.TokenManager
import com.example.comunigo.utils.AppLogger
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private val BASE_URL = NetworkConfig.getBaseUrl()

    private fun getOkHttpClient(context: Context): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Interceptor para inyectar el Token JWT en los headers de forma segura
        val authInterceptor = Interceptor { chain ->
            val tokenManager = TokenManager(context)
            val token = tokenManager.getToken()
            
            val requestBuilder = chain.request().newBuilder()
            requestBuilder.addHeader("ngrok-skip-browser-warning", "true")
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        val responseValidatorInterceptor = Interceptor { chain ->
            val request = chain.request()
            AppLogger.log("--> ${request.method} ${request.url}")
            val response = try {
                chain.proceed(request)
            } catch (e: Exception) {
                AppLogger.log("<-- ERROR: ${e.message}")
                throw e
            }
            
            AppLogger.log("<-- ${response.code} ${request.url}")
            val body = response.body
            if (body != null) {
                val contentType = body.contentType()
                if (contentType != null && contentType.subtype == "html") {
                    val errMsg = "Error del Servidor: Se recibió HTML en lugar de JSON. Verifica la ruta."
                    AppLogger.log(errMsg)
                    throw java.io.IOException(errMsg)
                }
                
                val source = body.source()
                source.request(Long.MAX_VALUE)
                val buffer = source.buffer
                val bodyText = buffer.clone().readString(Charsets.UTF_8).trim()
                if (response.code >= 400) {
                    try {
                        val jsonObject = org.json.JSONObject(bodyText)
                        AppLogger.log("Backend Error Details:\n${jsonObject.toString(2)}")
                    } catch (e: Exception) {
                        AppLogger.log("Response Body (Error): $bodyText")
                    }
                }
                if (bodyText.startsWith("<") || bodyText.startsWith("Deprecated:") || bodyText.contains("Fatal error") || bodyText.contains("Warning:")) {
                    val errMsg = "Respuesta corrupta del servidor (posible log o advertencia PHP)."
                    AppLogger.log(errMsg)
                    throw java.io.IOException(errMsg)
                }
            }
            response
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(responseValidatorInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    // Inicializamos Retrofit proveyendo el context para acceder al TokenManager
    fun getClient(context: Context): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(getOkHttpClient(context))
            .addConverterFactory(GsonConverterFactory.create()) // Gson para serialización/deserialización
            .build()
    }

    /**
     * Provee una instancia de Retrofit configurada con la API Key de OpenAI.
     */
    fun getOpenAiClient(apiKey: String): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val authInterceptor = Interceptor { chain ->
            val request = chain.request().newBuilder()
                .addHeader("Authorization", "Bearer $apiKey")
                .build()
            chain.proceed(request)
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl("https://api.openai.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
