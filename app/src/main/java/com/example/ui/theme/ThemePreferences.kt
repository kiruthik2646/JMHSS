package com.example.ui.theme

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "jmhss_theme_prefs")

enum class ThemeMode(val label: String, val description: String) {
  SYSTEM("System", "Match device display setting"),
  LIGHT("Blue & White", "Modern bright school portal theme"),
  DARK("Dark Mode", "Midnight navy low-light theme")
}

class ThemePreferenceManager(private val context: Context) {
  private val themeKey = stringPreferencesKey("theme_mode")

  val themeModeFlow: Flow<ThemeMode> = context.themeDataStore.data.map { prefs ->
    val saved = prefs[themeKey] ?: ThemeMode.SYSTEM.name
    try {
      ThemeMode.valueOf(saved)
    } catch (_: Exception) {
      ThemeMode.SYSTEM
    }
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.themeDataStore.edit { prefs ->
      prefs[themeKey] = mode.name
    }
  }
}
