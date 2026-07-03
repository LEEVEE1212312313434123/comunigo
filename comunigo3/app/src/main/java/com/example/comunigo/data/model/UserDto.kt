package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

/**
 * Data Transfer Object (DTO) para representar la información del usuario en sincronía con la BD real de Hostinger.
 */
data class UserDto(
    @SerializedName("id")
    val id: String = "",
    
    @SerializedName("email")
    val email: String = "",
    
    @SerializedName("displayName")
    val displayName: String = "",
    
    @SerializedName("phone")
    val phone: String = "",
    
    @SerializedName("language")
    val language: String = "es",
    
    @SerializedName("firebase_token")
    val firebaseToken: String? = null
)

data class ProfileResponse(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("language") val language: String?,
    @SerializedName("profile_image_url") val profileImageUrl: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("emergency_contact_name") val emergencyContactName: String?,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String?,
    @SerializedName("blood_type") val bloodType: String?,
    @SerializedName("disability") val disability: String?,
    @SerializedName("disability_level") val disabilityLevel: String?,
    @SerializedName("created_at") val createdAt: String?
)
