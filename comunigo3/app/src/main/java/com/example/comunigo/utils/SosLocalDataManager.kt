package com.example.comunigo.utils

import android.content.Context
import com.example.comunigo.data.model.SosAlert
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class SosLocalDataManager(context: Context) {
    private val prefs = context.getSharedPreferences("comunigo_sos_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val SOS_LIST_KEY = "sos_alerts_list"

    fun saveSosAlert(alert: SosAlert) {
        val currentList = getRecentSosAlerts().toMutableList()
        currentList.add(alert)
        saveList(currentList)
    }

    fun getRecentSosAlerts(): List<SosAlert> {
        val json = prefs.getString(SOS_LIST_KEY, null)
        val list: List<SosAlert> = if (json != null) {
            val type = object : TypeToken<List<SosAlert>>() {}.type
            gson.fromJson(json, type)
        } else {
            emptyList()
        }

        // Filter out alerts older than 24 hours
        val currentTime = System.currentTimeMillis()
        val twentyFourHoursMs = 24 * 60 * 60 * 1000L
        
        val validList = list.filter { alert ->
            (currentTime - alert.timestampMs) < twentyFourHoursMs
        }

        // If list size changed (some expired), save it back
        if (validList.size != list.size) {
            saveList(validList)
        }

        return validList.sortedByDescending { it.timestampMs } // Newest first
    }

    fun getAlertByTimestamp(timestamp: String): SosAlert? {
        return getRecentSosAlerts().find { it.timestamp == timestamp }
    }

    private fun saveList(list: List<SosAlert>) {
        val json = gson.toJson(list)
        prefs.edit().putString(SOS_LIST_KEY, json).apply()
    }
}
