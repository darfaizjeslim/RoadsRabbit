package com.roadsrabbit.games.ndjnx.storage

import android.content.Context

class TokenStorage(context: Context) {
    private val prefs = context.getSharedPreferences("road_rabbit_prefs", Context.MODE_PRIVATE)
    
    fun saveToken(token: String) {
        prefs.edit().putString("token", token).apply()
    }
    
    fun getToken(): String? {
        return prefs.getString("token", null)
    }
    
    fun saveLink(link: String) {
        prefs.edit().putString("link", link).apply()
    }
    
    fun getLink(): String? {
        return prefs.getString("link", null)
    }
    
    fun hasToken(): Boolean {
        return !getToken().isNullOrEmpty()
    }
    
    fun clear() {
        prefs.edit().clear().apply()
    }
}

