package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore by preferencesDataStore(name = "magiccut_studio_prefs")

data class StudioUserPreferences(
    val isDarkTheme: Boolean = true,
    val creatorDisplayName: String = "Studio Creator",
    val defaultAspectRatioName: String = "RATIO_16_9",
    val defaultFps: Int = 30,
    val favoriteToolIds: Set<String> = emptySet(),
    val recentToolIds: List<String> = emptyList()
)

class StudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val CREATOR_NAME = stringPreferencesKey("creator_display_name")
        val DEFAULT_ASPECT = stringPreferencesKey("default_aspect_ratio")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val FAVORITE_TOOLS = stringSetPreferencesKey("favorite_tool_ids")
        val RECENT_TOOLS_CSV = stringPreferencesKey("recent_tool_ids_csv")
    }

    val preferences: Flow<StudioUserPreferences> = context.studioDataStore.data.map { prefs ->
        val recentRaw = prefs[Keys.RECENT_TOOLS_CSV].orEmpty()
        StudioUserPreferences(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            creatorDisplayName = prefs[Keys.CREATOR_NAME]?.takeIf { it.isNotBlank() } ?: "Studio Creator",
            defaultAspectRatioName = prefs[Keys.DEFAULT_ASPECT] ?: "RATIO_16_9",
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
            favoriteToolIds = prefs[Keys.FAVORITE_TOOLS] ?: emptySet(),
            recentToolIds = if (recentRaw.isBlank()) emptyList() else recentRaw.split(",").filter { it.isNotBlank() }
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.studioDataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setCreatorDisplayName(name: String) {
        context.studioDataStore.edit { it[Keys.CREATOR_NAME] = name.trim().ifBlank { "Studio Creator" } }
    }

    suspend fun setDefaultExportConfig(aspectRatioName: String, fps: Int) {
        context.studioDataStore.edit {
            it[Keys.DEFAULT_ASPECT] = aspectRatioName
            it[Keys.DEFAULT_FPS] = fps.coerceIn(24, 60)
        }
    }

    suspend fun toggleFavoriteTool(toolId: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_TOOLS]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(toolId)) current.remove(toolId)
            prefs[Keys.FAVORITE_TOOLS] = current
        }
    }

    suspend fun recordRecentTool(toolId: String) {
        context.studioDataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT_TOOLS_CSV].orEmpty()
                .split(",")
                .filter { it.isNotBlank() && it != toolId }
            val updated = (listOf(toolId) + existing).take(30)
            prefs[Keys.RECENT_TOOLS_CSV] = updated.joinToString(",")
        }
    }
}
