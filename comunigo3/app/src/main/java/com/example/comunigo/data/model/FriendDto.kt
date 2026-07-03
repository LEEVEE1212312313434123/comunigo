package com.example.comunigo.data.model

import com.google.gson.annotations.SerializedName

data class FriendResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("alias_name") val aliasName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("friend_user_id") val friendUserId: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("is_favorite") val isFavorite: Boolean,
    @SerializedName("is_sos_contact") val isSosContact: Boolean,
    @SerializedName("created_at") val createdAt: String?
)

data class AddFriendRequest(
    @SerializedName("alias_name") val aliasName: String,
    @SerializedName("phone") val phone: String,
    @SerializedName("friend_user_id") val friendUserId: String?,
    @SerializedName("email") val email: String?,
    @SerializedName("is_favorite") val isFavorite: Boolean = false,
    @SerializedName("is_sos_contact") val isSosContact: Boolean = false
)

data class UpdateFriendRequest(
    @SerializedName("is_favorite") val isFavorite: Boolean? = null,
    @SerializedName("is_sos_contact") val isSosContact: Boolean? = null,
    @SerializedName("alias_name") val aliasName: String? = null
)
