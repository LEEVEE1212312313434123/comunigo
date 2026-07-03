package com.example.comunigo.repository

import android.content.Context
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.model.PhraseEntity
import com.example.comunigo.data.model.PhraseRequest

class CommunicationRepository(private val context: Context) {
    private val api: ApiService by lazy {
        ApiClient.getClient(context).create(ApiService::class.java)
    }

    suspend fun loadPhrases(): Result<List<PhraseEntity>> {
        return try {
            val response = api.getPhrases()
            if (response.isSuccessful) {
                val phrases = response.body()?.data ?: emptyList()
                Result.success(phrases)
            } else {
                Result.failure(Exception("Error fetching phrases: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun savePhrase(text: String, isFavorite: Boolean = false, position: Int = 0): Result<PhraseEntity> {
        return try {
            val request = PhraseRequest(text, isFavorite, position)
            val response = api.savePhrase(request)
            if (response.isSuccessful && response.body()?.data != null) {
                Result.success(response.body()!!.data!!)
            } else {
                Result.failure(Exception("Error saving phrase: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updatePhrase(id: Int, text: String, isFavorite: Boolean, position: Int): Result<Boolean> {
        return try {
            val request = PhraseRequest(text, isFavorite, position)
            val response = api.updatePhrase(id, request)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error updating phrase"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePhrase(id: Int): Result<Boolean> {
        return try {
            val response = api.deletePhrase(id)
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                Result.failure(Exception("Error deleting phrase"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
