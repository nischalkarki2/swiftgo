package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GridDensity
import com.example.model.LauncherPreferences
import com.example.model.PageTransitionEffect
import com.example.model.WallpaperPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.swiftGoDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "swiftgo_launcher_prefs"
)

class LauncherPreferencesRepository(private val context: Context) {

    private object Keys {
        val DOCK_APP_IDS = stringPreferencesKey("dock_app_ids")
        val HOME_APP_IDS = stringPreferencesKey("home_app_ids")
        val RECENT_APP_IDS = stringPreferencesKey("recent_app_ids")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val TRANSITION_EFFECT = stringPreferencesKey("transition_effect")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val DOCK_SEEDED = booleanPreferencesKey("dock_seeded")
    }

    val preferencesFlow: Flow<LauncherPreferences> = context.swiftGoDataStore.data.map { prefs ->
        val wallpaper = prefs[Keys.WALLPAPER_PRESET]?.let { name ->
            WallpaperPreset.entries.firstOrNull { it.name == name }
        } ?: WallpaperPreset.AURORA

        val transition = prefs[Keys.TRANSITION_EFFECT]?.let { name ->
            PageTransitionEffect.entries.firstOrNull { it.name == name }
        } ?: PageTransitionEffect.DEPTH

        val gridDensity = if (prefs[Keys.GRID_COLUMNS] == 5) {
            GridDensity.COMPACT
        } else {
            GridDensity.COMFORT
        }

        LauncherPreferences(
            dockAppIds = decodeIdList(prefs[Keys.DOCK_APP_IDS]),
            homeAppIds = decodeIdList(prefs[Keys.HOME_APP_IDS]),
            recentAppIds = decodeIdList(prefs[Keys.RECENT_APP_IDS]),
            wallpaperPreset = wallpaper,
            transitionEffect = transition,
            gridDensity = gridDensity,
            showLabels = prefs[Keys.SHOW_LABELS] ?: true,
            dockSeeded = prefs[Keys.DOCK_SEEDED] ?: false
        )
    }

    suspend fun seedInitialLayoutIfNeeded(
        dockIds: List<String>,
        homeIds: List<String>
    ) {
        context.swiftGoDataStore.edit { prefs ->
            if (prefs[Keys.DOCK_SEEDED] != true) {
                prefs[Keys.DOCK_APP_IDS] = encodeIdList(dockIds.take(MAX_DOCK_APPS))
                prefs[Keys.HOME_APP_IDS] = encodeIdList(homeIds.take(MAX_HOME_APPS))
                prefs[Keys.DOCK_SEEDED] = true
            }
        }
    }

    suspend fun toggleHomePin(appId: String) {
        context.swiftGoDataStore.edit { prefs ->
            val current = decodeIdList(prefs[Keys.HOME_APP_IDS]).toMutableList()
            if (current.contains(appId)) {
                current.remove(appId)
            } else if (current.size < MAX_HOME_APPS) {
                current.add(appId)
            }
            prefs[Keys.HOME_APP_IDS] = encodeIdList(current)
        }
    }

    suspend fun toggleDockPin(appId: String) {
        context.swiftGoDataStore.edit { prefs ->
            val current = decodeIdList(prefs[Keys.DOCK_APP_IDS]).toMutableList()
            if (current.contains(appId)) {
                current.remove(appId)
            } else {
                if (current.size >= MAX_DOCK_APPS) {
                    current.removeAt(current.lastIndex)
                }
                current.add(appId)
            }
            prefs[Keys.DOCK_APP_IDS] = encodeIdList(current)
        }
    }

    suspend fun recordRecentLaunch(appId: String) {
        context.swiftGoDataStore.edit { prefs ->
            val current = decodeIdList(prefs[Keys.RECENT_APP_IDS]).toMutableList()
            current.remove(appId)
            current.add(0, appId)
            prefs[Keys.RECENT_APP_IDS] = encodeIdList(current.take(MAX_RECENT_APPS))
        }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.swiftGoDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PRESET] = preset.name
        }
    }

    suspend fun setTransitionEffect(effect: PageTransitionEffect) {
        context.swiftGoDataStore.edit { prefs ->
            prefs[Keys.TRANSITION_EFFECT] = effect.name
        }
    }

    suspend fun setGridDensity(density: GridDensity) {
        context.swiftGoDataStore.edit { prefs ->
            prefs[Keys.GRID_COLUMNS] = density.columns
        }
    }

    suspend fun setShowLabels(show: Boolean) {
        context.swiftGoDataStore.edit { prefs ->
            prefs[Keys.SHOW_LABELS] = show
        }
    }

    private fun decodeIdList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(SEPARATOR).filter { it.isNotBlank() }
    }

    private fun encodeIdList(ids: List<String>): String = ids.joinToString(SEPARATOR)

    companion object {
        private const val SEPARATOR = "\n"
        const val MAX_DOCK_APPS = 5
        const val MAX_HOME_APPS = 30
        const val MAX_RECENT_APPS = 4
    }
}
