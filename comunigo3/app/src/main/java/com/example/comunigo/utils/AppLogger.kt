package com.example.comunigo.utils

object AppLogger {
    private val logs = mutableListOf<String>()

    fun log(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        val logMsg = "[$timestamp] $message\n"
        logs.add(0, logMsg)
        if (logs.size > 200) {
            logs.removeAt(logs.size - 1)
        }
    }

    fun getLogs(): String {
        return logs.joinToString("\n")
    }
    
    fun clear() {
        logs.clear()
    }
}
