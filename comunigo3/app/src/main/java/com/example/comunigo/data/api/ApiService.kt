package com.example.comunigo.data.api

import com.google.gson.annotations.SerializedName
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

import retrofit2.http.GET
import retrofit2.http.Header
import com.google.gson.JsonObject

import retrofit2.http.PUT
import retrofit2.http.DELETE

import com.example.comunigo.data.model.FriendResponse
import com.example.comunigo.data.model.AddFriendRequest
import com.example.comunigo.data.model.UpdateFriendRequest
import com.example.comunigo.data.model.PaymentDto
import com.example.comunigo.data.model.RouteEntity
import com.example.comunigo.data.model.RouteMetadata
import com.example.comunigo.data.model.PhraseResponse
import com.example.comunigo.data.model.SinglePhraseResponse
import com.example.comunigo.data.model.PhraseRequest

interface ApiService {


    // --- RECURSO: AUTENTICACIÓN ---

    @Headers("Content-Type: application/json")
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @Headers("Content-Type: application/json")
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>

    @Headers("Content-Type: application/json")
    @POST("auth/google")
    suspend fun loginWithGoogle(@Body request: GoogleLoginRequest): Response<LoginResponse>

    // --- RECURSO: PERFIL ---

    @GET("profile")
    suspend fun getProfile(): Response<JsonObject>

    @Headers("Content-Type: application/json")
    @PUT("profile")
    suspend fun updateProfile(
        @Body request: ProfileUpdateRequest
    ): Response<JsonObject>


    // --- RECURSO: MULTIMEDIA (AVATAR) ---

    @Multipart
    @POST("profile/avatar")
    suspend fun uploadAvatar(
        @Part image: MultipartBody.Part
    ): Response<AvatarUpdateResponse>

    @DELETE("profile")
    suspend fun deleteProfile(): Response<GenericApiResponse>


    // --- RECURSO: PAGOS ---

    @Headers("Content-Type: application/json")
    @POST("payments")
    suspend fun processPayment(@Body request: PaymentRequest): Response<PaymentResponse>

    @GET("payments/history")
    suspend fun getPaymentsHistory(): Response<List<PaymentDto>>


    // --- RECURSO: EMERGENCIA / SOS ---

    @Headers("Content-Type: application/json")
    @POST("sos/trigger")
    suspend fun triggerSos(@Body request: SosTriggerRequest): Response<SosTriggerResponse>


    // --- RECURSO: CHAT IA ---

    @Headers("Content-Type: application/json")
    @POST("chat")
    suspend fun processChat(@Body request: ChatProcessRequest): Response<ChatProcessResponse>

    @Headers("Content-Type: application/json")
    @POST("chat/action")
    suspend fun processAiAction(@Body request: ChatActionRequest): Response<ChatActionResponse>

    // --- RECURSO: AMIGOS (CONTACTOS) ---

    @GET("friends")
    suspend fun getFriends(): Response<List<FriendResponse>>

    @Headers("Content-Type: application/json")
    @POST("friends")
    suspend fun addFriend(@Body request: AddFriendRequest): Response<GenericApiResponse>

    @Headers("Content-Type: application/json")
    @PUT("friends/{id}")
    suspend fun updateFriend(
        @Path("id") friendId: Int, 
        @Body request: UpdateFriendRequest
    ): Response<GenericApiResponse>

    @DELETE("friends/{id}")
    suspend fun deleteFriend(
        @Path("id") friendId: Int
    ): Response<GenericApiResponse>

    // --- RECURSO: MAPS / RUTAS ---
    @Headers("Content-Type: application/json")
    @POST("routes")
    suspend fun saveRoute(@Body metadata: RouteMetadata): Response<RouteEntity>

    @GET("routes")
    suspend fun getRoutes(): Response<List<RouteEntity>>

    // ==========================================
    // Phrases / AAC
    // ==========================================
    @GET("phrases")
    suspend fun getPhrases(): Response<PhraseResponse>

    @POST("phrases")
    suspend fun savePhrase(@Body request: PhraseRequest): Response<SinglePhraseResponse>

    @PUT("phrases/{id}")
    suspend fun updatePhrase(@Path("id") id: Int, @Body request: PhraseRequest): Response<GenericApiResponse>

    @DELETE("phrases/{id}")
    suspend fun deletePhrase(@Path("id") id: Int): Response<GenericApiResponse>
}

// Request and Response DTO Models

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val pass: String
)

data class GoogleLoginRequest(
    @SerializedName("id_token") val idToken: String
)

data class LoginResponse(
    @SerializedName("token") val token: String,
    @SerializedName("user") val user: UserInfo
) {
    data class UserInfo(
        @SerializedName("user_id") val userId: String?,
        @SerializedName("sub") val sub: String?,
        @SerializedName("email") val email: String?,
        @SerializedName("name") val name: String?,
        @SerializedName("phone") val phone: String?,
        @SerializedName("language") val language: String?,
        @SerializedName("firebase_token") val firebaseToken: String?
    )
}

data class RegisterRequest(
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("password") val pass: String,
    @SerializedName("phone") val phone: String
)

data class RegisterResponse(
    @SerializedName("message") val message: String?,
    @SerializedName("user_id") val userId: String?
)

data class UploadResponse(
    @SerializedName("url") val url: String
)

data class PaymentRequest(
    @SerializedName("amount") val amount: Double,
    @SerializedName("currency") val currency: String,
    @SerializedName("payment_method") val method: String,
    @SerializedName("target_user_id") val targetUserId: String,
    @SerializedName("direction") val direction: String
)

data class PaymentResponse(
    @SerializedName("payment_id") val paymentId: String,
    @SerializedName("status") val status: String
)

data class SosTriggerRequest(
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double
)

data class SosTriggerResponse(
    @SerializedName("message") val message: String
)

data class ChatProcessRequest(
    @SerializedName("message") val message: String
)

data class ChatProcessResponse(
    @SerializedName("reply") val reply: String
)

data class ChatActionRequest(
    @SerializedName("text") val text: String
)

data class ChatActionResponse(
    @SerializedName("action") val action: String,
    @SerializedName("message") val message: String? = null,
    @SerializedName("target") val target: String? = null,
    @SerializedName("sub_action") val subAction: String? = null,
    @SerializedName("fields") val fields: Map<String, String>? = null
)

data class ProfileUpdateRequest(
    @SerializedName("name") val name: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("language") val language: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("emergency_contact_name") val emergencyContactName: String? = null,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String? = null,
    @SerializedName("blood_type") val bloodType: String? = null,
    @SerializedName("disability") val disability: String? = null,
    @SerializedName("disability_level") val disabilityLevel: String? = null,
    @SerializedName("firebase_token") val firebaseToken: String? = null
)

data class ProfileUpdateResponse(
    @SerializedName("name") val name: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("language") val language: String,
    @SerializedName("address") val address: String? = null,
    @SerializedName("emergency_contact_name") val emergencyContactName: String? = null,
    @SerializedName("emergency_contact_phone") val emergencyContactPhone: String? = null,
    @SerializedName("blood_type") val bloodType: String? = null,
    @SerializedName("disability") val disability: String? = null,
    @SerializedName("disability_level") val disabilityLevel: String? = null,
    @SerializedName("updated_at") val updatedAt: String?
)

data class AvatarUpdateResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: AvatarData
) {
    data class AvatarData(
        @SerializedName("profile_image_url") val url: String
    )
}

data class GenericApiResponse(
    @SerializedName("status") val status: String,
    @SerializedName("message") val message: String,
    @SerializedName("code") val code: String? = null
)
