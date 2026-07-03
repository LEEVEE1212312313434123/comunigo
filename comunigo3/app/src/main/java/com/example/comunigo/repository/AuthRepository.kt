package com.example.comunigo.repository

import android.content.Context
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.LoginRequest
import com.example.comunigo.data.api.RegisterRequest
import com.example.comunigo.data.model.UserDto
import com.example.comunigo.utils.TokenManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository(private val context: Context) {
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val apiService: ApiService = ApiClient.getClient(context).create(ApiService::class.java)
    private val tokenManager = TokenManager(context)

    /**
     * Inicia sesión llamando al backend y guarda el token JWT obtenido.
     */
    suspend fun login(email: String, password: String): Result<UserDto> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val userId = (body.user.userId ?: body.user.sub).takeUnless { it.isNullOrEmpty() } ?: java.util.UUID.randomUUID().toString()
                    
                    // Guardar Token JWT e ID de usuario de forma segura
                    tokenManager.saveToken(body.token)
                    tokenManager.saveUserId(userId)
                    
                    val userDto = UserDto(
                        id = userId,
                        email = body.user.email ?: "",
                        displayName = body.user.name ?: "",
                        phone = body.user.phone ?: "",
                        language = body.user.language ?: "es",
                        firebaseToken = body.user.firebaseToken
                    )
                    Result.success(userDto)
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor backend."))
                }
            } else {
                Result.failure(Exception("Error de autenticación backend: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Registra un nuevo usuario en el backend.
     */
    suspend fun register(email: String, password: String, name: String, phone: String): Result<UserDto> {
        return try {
            val response = apiService.register(RegisterRequest(name, email, password, phone))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val userId = body.userId.takeUnless { it.isNullOrEmpty() } ?: java.util.UUID.randomUUID().toString()
                    val userDto = UserDto(
                        id = userId,
                        email = email,
                        displayName = name,
                        phone = phone,
                        language = "es",
                        firebaseToken = null
                    )
                    Result.success(userDto)
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor backend al registrar."))
                }
            } else {
                Result.failure(Exception("Error de registro backend: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Inicia sesión en Firebase Auth utilizando la credencial de Google (Mantenido para integración externa).
     */
    suspend fun loginWithGoogle(idToken: String): Result<UserDto> {
        return try {
            // 1. Iniciar sesión en Firebase (para mantener compatibilidad con otras funciones)
            val credential = com.google.firebase.auth.GoogleAuthProvider.getCredential(idToken, null)
            firebaseAuth.signInWithCredential(credential).await()
            
            // 2. Llamar al backend para validar, registrar si es nuevo y obtener el JWT
            val response = apiService.loginWithGoogle(com.example.comunigo.data.api.GoogleLoginRequest(idToken))
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val userId = (body.user.userId ?: body.user.sub).takeUnless { it.isNullOrEmpty() } ?: java.util.UUID.randomUUID().toString()
                    
                    // Guardar Token JWT e ID de usuario de forma segura
                    tokenManager.saveToken(body.token)
                    tokenManager.saveUserId(userId)
                    
                    val userDto = UserDto(
                        id = userId,
                        email = body.user.email ?: "",
                        displayName = body.user.name ?: "",
                        phone = body.user.phone ?: "",
                        language = body.user.language ?: "es",
                        firebaseToken = body.user.firebaseToken
                    )
                    Result.success(userDto)
                } else {
                    Result.failure(Exception("Respuesta vacía del servidor backend."))
                }
            } else {
                Result.failure(Exception("Error de autenticación de Google en el backend: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Cierra la sesión activa borrando el token almacenado.
     */
    fun logout() {
        tokenManager.clearSession()
        firebaseAuth.signOut()
    }

    /**
     * Obtiene el usuario actual recuperando la sesión activa del TokenManager.
     */
    fun getCurrentUser(): UserDto? {
        val token = tokenManager.getToken()
        val userId = tokenManager.getUserId()
        if (token.isNullOrEmpty() || userId.isNullOrEmpty()) return null
        
        return UserDto(
            id = userId,
            email = "",
            displayName = "Usuario Autenticado",
            phone = "",
            language = "es",
            firebaseToken = null
        )
    }
}
