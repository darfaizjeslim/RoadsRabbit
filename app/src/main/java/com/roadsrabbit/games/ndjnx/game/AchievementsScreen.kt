package com.roadsrabbit.games.ndjnx.game

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AchievementsScreen(
    achievementsManager: AchievementsManager,
    onBackClick: () -> Unit
) {
    BackHandler {
        onBackClick()
    }
    
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Achievements",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold
                )
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            AchievementItem("High Score", achievementsManager.highScore.toString())
            AchievementItem("Total Carrots", achievementsManager.totalCarrots.toString())
            AchievementItem("Games Played", achievementsManager.gamesPlayed.toString())
            AchievementItem("Total Distance", "${achievementsManager.totalDistance}m")
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .width(200.dp)
                    .height(60.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF5722)
                )
            ) {
                Text("Back", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AchievementItem(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(0.8f),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = TextStyle(
                color = Color.White,
                fontSize = 24.sp
            )
        )
        Text(
            text = value,
            style = TextStyle(
                color = Color(0xFFFFEB3B),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        )
    }
}

