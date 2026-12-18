package com.activity.butabu.objects

import android.content.Context

object GameProperties {

    var roundTotal = 4
    var roundCurrent = 1
    var passCount = 3
    var time = 60
    var warningSound = false
    var language = "Azərbaycan dili"

    fun reset() {
        roundCurrent = 1
    }

    fun loadSettings(context: Context) {
        val sharedPreferences = context.getSharedPreferences("Settings", Context.MODE_PRIVATE)
        time = sharedPreferences.getInt("time", 60).coerceAtLeast(5)
        passCount = sharedPreferences.getInt("passCount", 3).coerceAtLeast(0)
        warningSound = sharedPreferences.getBoolean("warningSound", false)
        language = sharedPreferences.getString("language", "Azərbaycan dili")
            ?.ifBlank { "Azərbaycan dili" } ?: "Azərbaycan dili"
        roundTotal = sharedPreferences.getInt("roundCount", 4).coerceAtLeast(1)
        Team1.name = sharedPreferences.getString("team1", "Komanda 1")
            ?.ifBlank { "Komanda 1" } ?: "Komanda 1"
        Team2.name = sharedPreferences.getString("team2", "Komanda 2")
            ?.ifBlank { "Komanda 2" } ?: "Komanda 2"
    }
}
