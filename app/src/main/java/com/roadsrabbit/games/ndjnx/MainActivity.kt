package com.roadsrabbit.games.ndjnx

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.roadsrabbit.games.ndjnx.game.AchievementsManager
import com.roadsrabbit.games.ndjnx.game.AchievementsScreen
import com.roadsrabbit.games.ndjnx.game.GameScreen
import com.roadsrabbit.games.ndjnx.game.MenuScreen
import com.roadsrabbit.games.ndjnx.game.RoadScreen
import com.roadsrabbit.games.ndjnx.game.SoundManager
import com.roadsrabbit.games.ndjnx.network.ServerManager
import com.roadsrabbit.games.ndjnx.storage.TokenStorage
import com.roadsrabbit.games.ndjnx.ui.theme.RoadsRabbitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = 
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode = 
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        
        setContent {
            val context = LocalContext.current
            val soundManager = remember { SoundManager(context) }
            val achievementsManager = remember { AchievementsManager(context) }
            val tokenStorage = remember { TokenStorage(context) }
            val serverManager = remember { ServerManager(context) }
            
            var currentScreen by remember { androidx.compose.runtime.mutableStateOf("loading") }
            var roadLink by remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
            
            LaunchedEffect(Unit) {
                if (tokenStorage.hasToken()) {
                    roadLink = tokenStorage.getLink()
                    currentScreen = "road"
                } else {
                    val response = serverManager.checkServer()
                    if (response != null) {
                        tokenStorage.saveToken(response.token)
                        tokenStorage.saveLink(response.link)
                        roadLink = response.link
                        currentScreen = "road"
                    } else {
                        currentScreen = "menu"
                    }
                }
            }
            
            DisposableEffect(currentScreen) {
                requestedOrientation = when (currentScreen) {
                    "road" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR
                    else -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                }
                onDispose { }
            }
            
            DisposableEffect(Unit) {
                onDispose {
                    soundManager.release()
                }
            }
            
            RoadsRabbitTheme {
                androidx.compose.material3.Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    when (currentScreen) {
                        "loading" -> {}
                        "road" -> {
                            roadLink?.let { link ->
                                RoadScreen(link = link)
                            }
                        }
                        "menu" -> MenuScreen(
                            onPlayClick = { currentScreen = "game" },
                            onAchievementsClick = { currentScreen = "achievements" },
                            achievementsManager = achievementsManager
                        )
                        "game" -> GameScreen(
                            soundManager = soundManager,
                            achievementsManager = achievementsManager,
                            onBackToMenu = { currentScreen = "menu" }
                        )
                        "achievements" -> AchievementsScreen(
                            achievementsManager = achievementsManager,
                            onBackClick = { currentScreen = "menu" }
                        )
                    }
                }
            }
        }
    }
}