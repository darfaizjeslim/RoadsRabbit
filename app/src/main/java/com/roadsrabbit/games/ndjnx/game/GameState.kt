package com.roadsrabbit.games.ndjnx.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class GameState {
    var isRunning by mutableStateOf(false)
    var isGameOver by mutableStateOf(false)
    var score by mutableStateOf(0)
    var carrots by mutableStateOf(0)
    var distance by mutableStateOf(0f)
    var speed by mutableStateOf(6f)
    
    var rabbit by mutableStateOf<Rabbit?>(null)
    var cars by mutableStateOf<List<Car>>(emptyList())
    var carrotsList by mutableStateOf<List<Carrot>>(emptyList())
    var roadOffset by mutableStateOf(0f)
    
    companion object {
        const val LANE_WIDTH = 120f
        const val JUMP_HEIGHT = 150f
        const val JUMP_SPEED = 15f
        const val SLIDE_DURATION = 30
        const val MAX_SPEED = 12f
        const val SPEED_INCREASE_RATE = 0.008f
    }
    
    fun reset() {
        isRunning = false
        isGameOver = false
        score = 0
        carrots = 0
        distance = 0f
        speed = 6f
        cars = emptyList()
        carrotsList = emptyList()
        roadOffset = 0f
    }
    
    fun start() {
        isRunning = true
        isGameOver = false
    }
    
    fun gameOver() {
        isRunning = false
        isGameOver = true
    }
}

