package com.roadsrabbit.games.ndjnx.game

import android.content.Context
import android.content.SharedPreferences

class AchievementsManager(context: Context) {
    private val prefs: SharedPreferences = 
        context.getSharedPreferences("game_prefs", Context.MODE_PRIVATE)
    
    var highScore: Int
        get() = prefs.getInt("high_score", 0)
        set(value) = prefs.edit().putInt("high_score", value).apply()
    
    var totalCarrots: Int
        get() = prefs.getInt("total_carrots", 0)
        set(value) = prefs.edit().putInt("total_carrots", value).apply()
    
    var gamesPlayed: Int
        get() = prefs.getInt("games_played", 0)
        set(value) = prefs.edit().putInt("games_played", value).apply()
    
    var totalDistance: Int
        get() = prefs.getInt("total_distance", 0)
        set(value) = prefs.edit().putInt("total_distance", value).apply()
    
    fun updateStats(score: Int, carrots: Int, distance: Float) {
        if (score > highScore) {
            highScore = score
        }
        totalCarrots += carrots
        gamesPlayed += 1
        totalDistance += distance.toInt()
    }
    
    fun resetAll() {
        prefs.edit().clear().apply()
    }
}

