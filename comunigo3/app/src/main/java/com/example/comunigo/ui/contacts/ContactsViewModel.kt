package com.example.comunigo.ui.contacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.model.FriendResponse
import com.example.comunigo.data.model.UpdateFriendRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import android.content.Context

sealed class ContactsState {
    object Loading : ContactsState()
    data class Success(val contacts: List<FriendResponse>) : ContactsState()
    data class Error(val message: String) : ContactsState()
}

class ContactsViewModel : ViewModel() {
    private val _state = MutableStateFlow<ContactsState>(ContactsState.Loading)
    val state: StateFlow<ContactsState> = _state.asStateFlow()

    fun fetchContacts(context: Context) {
        _state.value = ContactsState.Loading
        viewModelScope.launch {
            try {
                val api = ApiClient.getClient(context).create(ApiService::class.java)
                val response = api.getFriends()
                if (response.isSuccessful) {
                    _state.value = ContactsState.Success(response.body() ?: emptyList())
                } else {
                    _state.value = ContactsState.Error("Error fetching contacts")
                }
            } catch (e: Exception) {
                _state.value = ContactsState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun updateContactStatus(context: Context, contactId: Int, isFavorite: Boolean, isSos: Boolean) {
        viewModelScope.launch {
            try {
                val api = ApiClient.getClient(context).create(ApiService::class.java)
                val request = UpdateFriendRequest(isFavorite = isFavorite, isSosContact = isSos)
                val response = api.updateFriend(contactId, request)
                if (response.isSuccessful) {
                    // Refetch contacts after update
                    fetchContacts(context)
                }
            } catch (e: Exception) {
                // handle silently or expose error
            }
        }
    }

    fun deleteContact(context: Context, contactId: Int) {
        viewModelScope.launch {
            try {
                val api = ApiClient.getClient(context).create(ApiService::class.java)
                val response = api.deleteFriend(contactId)
                if (response.isSuccessful) {
                    fetchContacts(context)
                }
            } catch (e: Exception) {
                // handle silently or expose error
            }
        }
    }
}
