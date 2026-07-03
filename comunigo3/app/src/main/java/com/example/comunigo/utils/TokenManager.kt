package com.example.comunigo.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenManager(context: Context) {

    private val prefs: SharedPreferences

    init {
        // Configuramos la llave maestra para encriptación AES256_GCM (Recomendado por Android)
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        // Inicializamos EncryptedSharedPreferences para almacenar la sesión de forma completamente segura
        prefs = EncryptedSharedPreferences.create(
            context,
            "comunigo_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    companion object {
        private const val JWT_TOKEN_KEY = "jwt_token_key"
        private const val USER_ID_KEY = "user_id_key"
    }

    /**
     * Guarda el token JWT tras un login exitoso.
     */
    fun saveToken(token: String) {
        prefs.edit().putString(JWT_TOKEN_KEY, token).apply()
    }

    /**
     * Recupera el token JWT. Retorna null si no hay sesión.
     */
    fun getToken(): String? {
        return prefs.getString(JWT_TOKEN_KEY, null)
    }

    /**
     * Guarda el ID del usuario autenticado.
     */
    fun saveUserId(userId: String) {
        prefs.edit().putString(USER_ID_KEY, userId).apply()
    }

    /**
     * Recupera el ID del usuario autenticado.
     */
    fun getUserId(): String? {
        return prefs.getString(USER_ID_KEY, null)
    }

    /**
     * Limpia la sesión completa (para el Logout).
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
