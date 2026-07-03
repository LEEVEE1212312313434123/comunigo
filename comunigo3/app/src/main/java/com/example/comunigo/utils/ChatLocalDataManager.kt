package com.example.comunigo.utils

import android.content.Context
import com.example.comunigo.data.model.ChatDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChatLocalDataManager(context: Context) {
    private val prefs = context.getSharedPreferences("comunigo_chat_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val CHAT_LIST_KEY = "chat_history_list"

    fun saveMessage(message: ChatDto) {
        val currentList = getMessages().toMutableList()
        currentList.add(message)
        saveList(currentList)
    }

    fun getMessages(): List<ChatDto> {
        val json = prefs.getString(CHAT_LIST_KEY, null)
        return if (json != null) {
            val type = object : TypeToken<List<ChatDto>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }
    }
    
    fun deleteMessage(message: ChatDto) {
        val currentList = getMessages().toMutableList()
        currentList.removeAll { it.timestamp == message.timestamp && it.content == message.content }
        saveList(currentList)
    }

    fun clearHistory() {
        prefs.edit().remove(CHAT_LIST_KEY).apply()
    }

    private fun saveList(list: List<ChatDto>) {
        val json = gson.toJson(list)
        prefs.edit().putString(CHAT_LIST_KEY, json).apply()
    }
}
