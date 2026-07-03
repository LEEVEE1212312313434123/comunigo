package com.example.comunigo.data.model

data class PhraseEntity(
    val id: Int,
    val owner_user_id: String,
    val entity_type: String,
    val metadata: PhraseMetadata,
    val created_at: String
)

data class PhraseMetadata(
    val text: String,
    val is_favorite: Boolean,
    val position: Int
)

data class PhraseRequest(
    val text: String,
    val is_favorite: Boolean = false,
    val position: Int = 0
)

data class PhraseResponse(
    val status: String,
    val message: String?,
    val data: List<PhraseEntity>?
)

data class SinglePhraseResponse(
    val status: String,
    val message: String?,
    val data: PhraseEntity?
)
