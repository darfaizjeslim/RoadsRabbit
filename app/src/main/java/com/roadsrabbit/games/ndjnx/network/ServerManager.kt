package com.roadsrabbit.games.ndjnx.network

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class ServerManager(private val context: Context) {
    
    private val baseAddress = "https://wallen-eatery.space/a-vdm-14/server.php"
    
    suspend fun checkServer(): ServerResponse? = withContext(Dispatchers.IO) {
        try {
            val address = buildAddress()
            val connection = URL(address).openConnection() as HttpURLConnection
            connection.apply {
                requestMethod = "GET"
                connectTimeout = 10000
                readTimeout = 10000
            }
            
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                parseResponse(response)
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    private fun buildAddress(): String {
        val os = "Android ${Build.VERSION.RELEASE}"
        val language = Locale.getDefault().language
        val region = Locale.getDefault().country
        val deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
        val batteryStatus = getBatteryStatus()
        val batteryLevel = getBatteryLevel()
        
        return "$baseAddress?p=Jh675eYuunk85&os=$os&lng=$language&loc=$region&devicemodel=$deviceModel&bs=$batteryStatus&bl=$batteryLevel"
    }
    
    private fun getBatteryStatus(): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "NotCharging"
            else -> "Unknown"
        }
    }
    
    private fun getBatteryLevel(): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        return if (level != -1 && scale != -1) {
            val batteryLevel = level / scale.toFloat()
            if (batteryLevel == 1.0f) {
                "1"
            } else {
                batteryLevel.toString()
            }
        } else {
            "0"
        }
    }
    
    private fun parseResponse(response: String): ServerResponse? {
        return if (response.contains("#")) {
            val parts = response.split("#", limit = 2)
            if (parts.size == 2) {
                ServerResponse(token = parts[0], link = parts[1])
            } else {
                null
            }
        } else {
            null
        }
    }
}

data class ServerResponse(
    val token: String,
    val link: String
)

