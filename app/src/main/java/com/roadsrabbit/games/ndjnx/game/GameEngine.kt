package com.roadsrabbit.games.ndjnx.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.random.Random

class GameEngine(
    private val gameState: GameState,
    private val screenWidth: Float,
    private val screenHeight: Float,
    private val onSoundEffect: (SoundEffect) -> Unit
) {
    private var frameCount = 0
    private var slideFrames = 0
    
    val lanesCount = 5
    val laneWidth = screenWidth / lanesCount
    val lanePositions = List(lanesCount) { i -> 
        laneWidth * i + laneWidth / 2
    }
    
    init {
        initializeGame()
    }
    
    private fun initializeGame() {
        val startLane = lanesCount / 2
        val rabbitSize = Size(180f, 180f)
        gameState.rabbit = Rabbit(
            position = Offset(lanePositions[startLane] - rabbitSize.width / 2, screenHeight - 280f),
            lane = startLane,
            targetX = lanePositions[startLane] - rabbitSize.width / 2
        )
    }
    
    fun update() {
        if (!gameState.isRunning || gameState.isGameOver) return
        
        frameCount++
        
        if (gameState.speed < GameState.MAX_SPEED) {
            gameState.speed += GameState.SPEED_INCREASE_RATE
        }
        
        gameState.distance += gameState.speed
        gameState.score = (gameState.distance / 10).toInt()
        
        gameState.roadOffset = (gameState.roadOffset + gameState.speed) % 120f
        
        updateRabbit()
        updateCars()
        updateCarrots()
        spawnObjects()
        checkCollisions()
    }
    
    private fun updateRabbit() {
        val rabbit = gameState.rabbit ?: return
        
        val currentX = rabbit.position.x
        val targetX = lanePositions[rabbit.lane] - rabbit.size.width / 2
        val moveSpeed = 30f
        
        val newX = when {
            currentX < targetX -> minOf(currentX + moveSpeed, targetX)
            currentX > targetX -> maxOf(currentX - moveSpeed, targetX)
            else -> currentX
        }
        
        gameState.rabbit = rabbit.copy(
            position = Offset(newX, rabbit.position.y),
            targetX = targetX
        )
    }
    
    private fun updateCars() {
        val updatedCars = gameState.cars.map { car ->
            car.copy(
                position = Offset(
                    car.position.x,
                    car.position.y + gameState.speed + car.speed
                )
            )
        }.filter { it.position.y <= screenHeight + 100 }
        
        gameState.cars = updatedCars
    }
    
    private fun updateCarrots() {
        val updatedCarrots = gameState.carrotsList.map { carrot ->
            carrot.copy(
                position = Offset(
                    carrot.position.x,
                    carrot.position.y + gameState.speed
                )
            )
        }.filter { !it.collected && it.position.y <= screenHeight + 100 }
        
        gameState.carrotsList = updatedCarrots
    }
    
    private fun spawnObjects() {
        if (frameCount % 70 == 0 && Random.nextFloat() > 0.3f) {
            val lane = Random.nextInt(lanesCount)
            val carSize = Size(157.5f, 150f)
            val car = Car(
                position = Offset(lanePositions[lane] - carSize.width / 2, -150f),
                lane = lane,
                speed = Random.nextFloat() * 2f + 1f
            )
            gameState.cars = gameState.cars + car
        }
        
        if (frameCount % 50 == 0 && Random.nextFloat() > 0.4f) {
            val lane = Random.nextInt(lanesCount)
            val carrotSize = Size(90f, 135f)
            val carrot = Carrot(
                position = Offset(lanePositions[lane] - carrotSize.width / 2, -100f),
                lane = lane
            )
            gameState.carrotsList = gameState.carrotsList + carrot
        }
    }
    
    private fun checkCollisions() {
        val rabbit = gameState.rabbit ?: return
        val rabbitBounds = getRabbitBounds(rabbit)
        
        for (car in gameState.cars) {
            if (rabbitBounds.overlaps(car.getBounds())) {
                gameState.gameOver()
                onSoundEffect(SoundEffect.CRASH)
                return
            }
        }
        
        val updatedCarrots = gameState.carrotsList.map { carrot ->
            if (!carrot.collected && rabbitBounds.overlaps(carrot.getBounds())) {
                gameState.carrots += 1
                onSoundEffect(SoundEffect.COLLECT)
                carrot.copy(collected = true)
            } else {
                carrot
            }
        }
        gameState.carrotsList = updatedCarrots
    }
    
    private fun getRabbitBounds(rabbit: Rabbit): androidx.compose.ui.geometry.Rect {
        return androidx.compose.ui.geometry.Rect(
            offset = rabbit.position,
            size = rabbit.size
        )
    }
    
    fun moveLeft() {
        val rabbit = gameState.rabbit ?: return
        if (rabbit.lane > 0) {
            gameState.rabbit = rabbit.copy(lane = rabbit.lane - 1)
            onSoundEffect(SoundEffect.SWIPE)
        }
    }
    
    fun moveRight() {
        val rabbit = gameState.rabbit ?: return
        if (rabbit.lane < lanesCount - 1) {
            gameState.rabbit = rabbit.copy(lane = rabbit.lane + 1)
            onSoundEffect(SoundEffect.SWIPE)
        }
    }
    
}

enum class SoundEffect {
    JUMP, SLIDE, SWIPE, COLLECT, CRASH
}

