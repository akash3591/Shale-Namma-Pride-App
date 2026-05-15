package com.example.shalenammapride

import android.content.Context
import androidx.compose.runtime.mutableStateOf

object ThemeManager {
    val isDark = mutableStateOf(false)

    fun load(context: Context) {
        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        isDark.value = prefs.getBoolean("dark", false)
    }

    fun save(context: Context, value: Boolean) {
        val prefs = context.getSharedPreferences("app", Context.MODE_PRIVATE)
        prefs.edit().putBoolean("dark", value).apply()
        isDark.value = value
    }
}