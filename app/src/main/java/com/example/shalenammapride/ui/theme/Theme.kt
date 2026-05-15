package com.example.shalenammapride.ui.theme

import android.content.Context
import androidx.compose.runtime.mutableStateOf

object ThemeManager {

    val isDarkMode = mutableStateOf(false)

    // 🔥 TOGGLE THEME (MAIN FIX)
    fun toggle(context: Context) {
        isDarkMode.value = !isDarkMode.value

        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("darkMode", isDarkMode.value).apply()
    }

    // 🔥 SET THEME (optional use)
    fun set(context: Context, isDark: Boolean) {
        isDarkMode.value = isDark

        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("darkMode", isDark).apply()
    }

    // 🔥 LOAD SAVED THEME
    fun load(context: Context) {
        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        isDarkMode.value = prefs.getBoolean("darkMode", false)
    }
}