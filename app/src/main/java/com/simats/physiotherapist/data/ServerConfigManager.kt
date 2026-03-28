package com.simats.physiotherapist.data

import android.content.Context
import android.content.SharedPreferences

class ServerConfigManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("server_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IP = "server_ip"
        private const val KEY_PORT = "server_port"
        
        // Default values from original Config
        private const val DEFAULT_IP = "sari-boastful-superlaboriously.ngrok-free.dev"
        private const val DEFAULT_PORT = ""
    }

    var ip: String
        get() = prefs.getString(KEY_IP, DEFAULT_IP) ?: DEFAULT_IP
        set(value) = prefs.edit().putString(KEY_IP, value).apply()

    var port: String
        get() = prefs.getString(KEY_PORT, DEFAULT_PORT) ?: DEFAULT_PORT
        set(value) = prefs.edit().putString(KEY_PORT, value).apply()

    val baseUrl: String
        get() {
            val scheme = if (ip.contains("ngrok")) "https" else "http"
            return if (port.isNotBlank()) {
                "$scheme://$ip:$port/"
            } else {
                "$scheme://$ip/"
            }
        }
}
