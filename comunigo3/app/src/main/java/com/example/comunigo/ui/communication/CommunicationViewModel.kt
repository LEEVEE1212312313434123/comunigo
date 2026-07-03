package com.example.comunigo.ui.communication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.model.PhraseEntity
import com.example.comunigo.repository.CommunicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CommunicationState {
    object Idle : CommunicationState()
    object Loading : CommunicationState()
    data class Loaded(val phrases: List<PhraseEntity>) : CommunicationState()
    data class Error(val message: String) : CommunicationState()
}

class CommunicationViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CommunicationRepository(application)
    
    private val api: ApiService by lazy {
        ApiClient.getClient(application).create(ApiService::class.java)
    }

    private val _state = MutableStateFlow<CommunicationState>(CommunicationState.Idle)
    val state: StateFlow<CommunicationState> = _state.asStateFlow()

    private val _language = MutableStateFlow("es")
    val language: StateFlow<String> = _language.asStateFlow()

    private var allPhrases = listOf<PhraseEntity>()

    init {
        fetchUserLanguage()
    }

    private fun fetchUserLanguage() {
        viewModelScope.launch {
            try {
                val response = api.getProfile()
                if (response.isSuccessful) {
                    val lang = response.body()?.getAsJsonObject("data")?.get("language")?.asString
                    if (!lang.isNullOrEmpty()) {
                        _language.value = lang
                    }
                }
            } catch (e: Exception) {
                // Ignore and use default
            }
        }
    }

    fun loadPhrases() {
        _state.value = CommunicationState.Loading
        viewModelScope.launch {
            repository.loadPhrases().onSuccess { phrases ->
                allPhrases = phrases.sortedBy { it.metadata.position }
                applyFilters()
            }.onFailure { err ->
                _state.value = CommunicationState.Error(err.message ?: "Error al cargar frases")
            }
        }
    }

    fun savePhrase(text: String) {
        _state.value = CommunicationState.Loading
        viewModelScope.launch {
            // New phrase will have position = current size
            repository.savePhrase(text, false, allPhrases.size).onSuccess {
                loadPhrases() // Reload to get assigned ID and new list
            }.onFailure { err ->
                _state.value = CommunicationState.Error(err.message ?: "Error al guardar frase")
            }
        }
    }

    fun toggleFavorite(phrase: PhraseEntity) {
        viewModelScope.launch {
            val isFav = !phrase.metadata.is_favorite
            repository.updatePhrase(phrase.id, phrase.metadata.text, isFav, phrase.metadata.position).onSuccess {
                loadPhrases()
            }
        }
    }

    fun deletePhrase(phrase: PhraseEntity) {
        _state.value = CommunicationState.Loading
        viewModelScope.launch {
            repository.deletePhrase(phrase.id).onSuccess {
                loadPhrases()
            }.onFailure { err ->
                _state.value = CommunicationState.Error(err.message ?: "Error al eliminar frase")
            }
        }
    }

    fun updatePositions(reorderedList: List<PhraseEntity>) {
        // We only call API for items whose position changed
        viewModelScope.launch {
            reorderedList.forEachIndexed { index, phrase ->
                if (phrase.metadata.position != index) {
                    repository.updatePhrase(phrase.id, phrase.metadata.text, phrase.metadata.is_favorite, index)
                }
            }
            allPhrases = reorderedList.mapIndexed { index, phrase ->
                phrase.copy(metadata = phrase.metadata.copy(position = index))
            }
            _state.value = CommunicationState.Loaded(allPhrases)
        }
    }

    private var currentQuery = ""
    private var isFavOnly = false

    fun search(query: String) {
        currentQuery = query
        applyFilters()
    }

    fun setFavOnly(favOnly: Boolean) {
        isFavOnly = favOnly
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = allPhrases

        if (isFavOnly) {
            filtered = filtered.filter { it.metadata.is_favorite }
        }

        if (currentQuery.isNotBlank()) {
            filtered = filtered.filter { it.metadata.text.contains(currentQuery, ignoreCase = true) }
        }

        _state.value = CommunicationState.Loaded(filtered)
    }
}
