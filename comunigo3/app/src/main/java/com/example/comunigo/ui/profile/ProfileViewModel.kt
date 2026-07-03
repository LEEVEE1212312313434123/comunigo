package com.example.comunigo.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.api.ProfileUpdateRequest
import com.example.comunigo.data.model.ProfileResponse
import com.example.comunigo.utils.TokenManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

sealed class ProfileState {
    object Idle : ProfileState()
    object Loading : ProfileState()
    data class Success(val profile: ProfileResponse) : ProfileState()
    data class UpdateSuccess(val message: String) : ProfileState()
    data class Error(val message: String) : ProfileState()
}

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val apiService = ApiClient.getClient(application).create(ApiService::class.java)
    private val tokenManager = TokenManager(application)

    private val _profileState = MutableStateFlow<ProfileState>(ProfileState.Idle)
    val profileState: StateFlow<ProfileState> = _profileState

    fun loadProfile() {
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            _profileState.value = ProfileState.Error("No token found")
            return
        }

        _profileState.value = ProfileState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.getProfile()
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body != null) {
                        try {
                            val dataObj = if (body.has("data") && body.get("data").isJsonObject) body.getAsJsonObject("data") else body
                            val profile = ProfileResponse(
                                id = if (dataObj.has("id") && !dataObj.get("id").isJsonNull) dataObj.get("id").asString else "",
                                name = if (dataObj.has("name") && !dataObj.get("name").isJsonNull) dataObj.get("name").asString else "",
                                email = if (dataObj.has("email") && !dataObj.get("email").isJsonNull) dataObj.get("email").asString else "",
                                phone = if (dataObj.has("phone") && !dataObj.get("phone").isJsonNull) dataObj.get("phone").asString else "",
                                language = if (dataObj.has("language") && !dataObj.get("language").isJsonNull) dataObj.get("language").asString else "es",
                                profileImageUrl = if (dataObj.has("profile_image_url") && !dataObj.get("profile_image_url").isJsonNull) dataObj.get("profile_image_url").asString else null,
                                address = if (dataObj.has("address") && !dataObj.get("address").isJsonNull) dataObj.get("address").asString else null,
                                emergencyContactName = if (dataObj.has("emergency_contact_name") && !dataObj.get("emergency_contact_name").isJsonNull) dataObj.get("emergency_contact_name").asString else null,
                                emergencyContactPhone = if (dataObj.has("emergency_contact_phone") && !dataObj.get("emergency_contact_phone").isJsonNull) dataObj.get("emergency_contact_phone").asString else null,
                                bloodType = if (dataObj.has("blood_type") && !dataObj.get("blood_type").isJsonNull) dataObj.get("blood_type").asString else null,
                                disability = if (dataObj.has("disability") && !dataObj.get("disability").isJsonNull) dataObj.get("disability").asString else null,
                                disabilityLevel = if (dataObj.has("disability_level") && !dataObj.get("disability_level").isJsonNull) dataObj.get("disability_level").asString else null,
                                createdAt = if (dataObj.has("created_at") && !dataObj.get("created_at").isJsonNull) dataObj.get("created_at").asString else null
                            )
                            _profileState.value = ProfileState.Success(profile)
                        } catch (e: Exception) {
                            _profileState.value = ProfileState.Error("Error al procesar datos: ${e.message}")
                        }
                    } else {
                        _profileState.value = ProfileState.Error("Respuesta vacía del servidor")
                    }
                } else if (response.code() == 401) {
                    _profileState.value = ProfileState.Error("401 Unauthorized: Invalid Token")
                } else {
                    _profileState.value = ProfileState.Error("Error: ${response.code()}")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun updateProfile(
        name: String, 
        phone: String, 
        language: String, 
        address: String? = null,
        emergencyContactName: String? = null,
        emergencyContactPhone: String? = null,
        bloodType: String? = null,
        disability: String? = null,
        disabilityLevel: String? = null
    ) {
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            _profileState.value = ProfileState.Error("No token found")
            return
        }

        _profileState.value = ProfileState.Loading
        viewModelScope.launch {
            try {
                val request = ProfileUpdateRequest(
                    name = name, 
                    phone = phone, 
                    language = language,
                    address = address,
                    emergencyContactName = emergencyContactName,
                    emergencyContactPhone = emergencyContactPhone,
                    bloodType = bloodType,
                    disability = disability,
                    disabilityLevel = disabilityLevel
                )
                val response = apiService.updateProfile(request)
                if (response.isSuccessful) {
                    _profileState.value = ProfileState.UpdateSuccess("Perfil actualizado con éxito")
                    loadProfile() // Recargar para obtener el estado actual
                } else if (response.code() == 401) {
                    _profileState.value = ProfileState.Error("401 Unauthorized: Invalid Token")
                } else {
                    _profileState.value = ProfileState.Error("Error al actualizar: ${response.code()}")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun uploadProfilePicture(imagePart: MultipartBody.Part) {
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            _profileState.value = ProfileState.Error("No token found")
            return
        }

        _profileState.value = ProfileState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.uploadAvatar(imagePart)
                if (response.isSuccessful) {
                    _profileState.value = ProfileState.UpdateSuccess("Foto subida con éxito")
                    loadProfile() // Recargar perfil para ver la nueva foto
                } else if (response.code() == 401) {
                    _profileState.value = ProfileState.Error("401 Unauthorized: Invalid Token")
                } else {
                    _profileState.value = ProfileState.Error("Error al subir foto: ${response.code()}")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Error desconocido")
            }
        }
    }

    fun deleteProfile() {
        val token = tokenManager.getToken()
        if (token.isNullOrEmpty()) {
            _profileState.value = ProfileState.Error("No token found")
            return
        }

        _profileState.value = ProfileState.Loading
        viewModelScope.launch {
            try {
                val response = apiService.deleteProfile()
                if (response.isSuccessful) {
                    tokenManager.clearSession()
                    _profileState.value = ProfileState.UpdateSuccess("Cuenta eliminada permanentemente")
                } else {
                    _profileState.value = ProfileState.Error("Error al eliminar cuenta: ${response.code()}")
                }
            } catch (e: Exception) {
                _profileState.value = ProfileState.Error(e.message ?: "Error desconocido")
            }
        }
    }
}
