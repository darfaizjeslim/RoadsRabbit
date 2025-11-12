package com.roadsrabbit.games.ndjnx.game

import android.view.MotionEvent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roadsrabbit.games.ndjnx.R
import kotlinx.coroutines.delay
import kotlin.math.abs

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun GameScreen(
    soundManager: SoundManager,
    achievementsManager: AchievementsManager,
    onBackToMenu: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val density = LocalDensity.current
    
    val screenWidth = with(density) { configuration.screenWidthDp.dp.toPx() }
    val screenHeight = with(density) { configuration.screenHeightDp.dp.toPx() }
    
    val carImage = ImageBitmap.imageResource(R.drawable.car_new)
    val rabbitImage = ImageBitmap.imageResource(R.drawable.rabbit)
    val carrotImage = ImageBitmap.imageResource(R.drawable.carrot)
    
    val gameState = remember { GameState() }
    val gameEngine = remember(screenWidth, screenHeight) {
        GameEngine(
            gameState = gameState,
            screenWidth = screenWidth,
            screenHeight = screenHeight,
            onSoundEffect = { effect ->
                soundManager.playSound(effect)
            }
        )
    }
    
    var touchStartY by remember { mutableStateOf(0f) }
    var touchStartX by remember { mutableStateOf(0f) }
    
    BackHandler {
        if (gameState.isGameOver) {
            achievementsManager.updateStats(
                gameState.score,
                gameState.carrots,
                gameState.distance
            )
        }
        onBackToMenu()
    }
    
    LaunchedEffect(gameState.isRunning) {
        if (gameState.isRunning) {
            while (gameState.isRunning && !gameState.isGameOver) {
                gameEngine.update()
                delay(16)
            }
        }
    }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInteropFilter { event ->
                    when (event.action) {
                        MotionEvent.ACTION_DOWN -> {
                            touchStartX = event.x
                            touchStartY = event.y
                            true
                        }
                        MotionEvent.ACTION_UP -> {
                            if (gameState.isRunning) {
                                if (event.x < screenWidth / 2) {
                                    gameEngine.moveLeft()
                                } else {
                                    gameEngine.moveRight()
                                }
                            }
                            true
                        }
                        else -> false
                    }
                }
        ) {
            drawGame(gameState, screenWidth, screenHeight, carImage, rabbitImage, carrotImage)
        }
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Score: ${gameState.score}",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "🥕 ${gameState.carrots}",
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        
        if (!gameState.isRunning && !gameState.isGameOver) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Roads Rabbit",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Tap left side - move left\nTap right side - move right",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 18.sp
                        )
                    )
                    Button(onClick = { gameState.start() }) {
                        Text("Start Game", fontSize = 24.sp)
                    }
                }
            }
        }
        
        if (gameState.isGameOver) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Game Over!",
                        style = TextStyle(
                            color = Color.Red,
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Score: ${gameState.score}",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 32.sp
                        )
                    )
                    Text(
                        text = "Carrots: ${gameState.carrots}",
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 24.sp
                        )
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                achievementsManager.updateStats(
                                    gameState.score,
                                    gameState.carrots,
                                    gameState.distance
                                )
                                gameState.reset()
                                gameState.start()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            )
                        ) {
                            Text("Play Again", fontSize = 20.sp)
                        }
                        Button(
                            onClick = {
                                achievementsManager.updateStats(
                                    gameState.score,
                                    gameState.carrots,
                                    gameState.distance
                                )
                                onBackToMenu()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFF5722)
                            )
                        ) {
                            Text("Menu", fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawGame(
    gameState: GameState,
    screenWidth: Float,
    screenHeight: Float,
    carImage: ImageBitmap,
    rabbitImage: ImageBitmap,
    carrotImage: ImageBitmap
) {
    drawRect(
        color = Color(0xFF3D3D3D),
        topLeft = Offset(0f, 0f),
        size = Size(screenWidth, screenHeight)
    )
    
    drawRoadLines(gameState.roadOffset, screenWidth, screenHeight)
    
    for (carrot in gameState.carrotsList) {
        if (!carrot.collected) {
            drawCarrot(carrot, carrotImage)
        }
    }
    
    for (car in gameState.cars) {
        drawCar(car, carImage)
    }
    
    gameState.rabbit?.let { rabbit ->
        drawRabbit(rabbit, rabbitImage)
    }
}

private fun DrawScope.drawRoadLines(offset: Float, screenWidth: Float, screenHeight: Float) {
    val lanesCount = 5
    val laneWidth = screenWidth / lanesCount
    val dashHeight = 40f
    val gapHeight = 20f
    val segmentHeight = dashHeight + gapHeight
    
    for (lane in 1 until lanesCount) {
        val x = laneWidth * lane
        var y = offset - segmentHeight
        
        while (y < screenHeight + segmentHeight) {
            drawRect(
                color = Color.White,
                topLeft = Offset(x - 3f, y),
                size = Size(6f, dashHeight)
            )
            y += segmentHeight
        }
    }
}

private fun DrawScope.drawRabbit(rabbit: Rabbit, rabbitImage: ImageBitmap) {
    drawImage(
        image = rabbitImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(rabbit.position.x.toInt(), rabbit.position.y.toInt()),
        dstSize = androidx.compose.ui.unit.IntSize(rabbit.size.width.toInt(), rabbit.size.height.toInt())
    )
}

private fun DrawScope.drawCar(car: Car, carImage: ImageBitmap) {
    drawImage(
        image = carImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(car.position.x.toInt(), car.position.y.toInt()),
        dstSize = androidx.compose.ui.unit.IntSize(car.size.width.toInt(), car.size.height.toInt())
    )
}

private fun DrawScope.drawCarrot(carrot: Carrot, carrotImage: ImageBitmap) {
    drawImage(
        image = carrotImage,
        dstOffset = androidx.compose.ui.unit.IntOffset(carrot.position.x.toInt(), carrot.position.y.toInt()),
        dstSize = androidx.compose.ui.unit.IntSize(carrot.size.width.toInt(), carrot.size.height.toInt())
    )
}

