package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class AppEntry(
    val id: String,
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean
)

enum class WallpaperPreset(val title: String) {
    AURORA("Aurora Silk"),
    DUSK("Warm Dusk"),
    OLED_CARBON("OLED Carbon")
}

enum class PageTransitionEffect(val title: String) {
    SLIDE("Smooth Slide"),
    DEPTH("Depth Scale"),
    FADE("Soft Fade")
}

enum class GridDensity(val columns: Int, val title: String) {
    COMFORT(4, "4 × 5 Comfort"),
    COMPACT(5, "5 × 5 Compact")
}

@Immutable
data class LauncherPreferences(
    val dockAppIds: List<String> = emptyList(),
    val homeAppIds: List<String> = emptyList(),
    val recentAppIds: List<String> = emptyList(),
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.AURORA,
    val transitionEffect: PageTransitionEffect = PageTransitionEffect.DEPTH,
    val gridDensity: GridDensity = GridDensity.COMFORT,
    val showLabels: Boolean = true,
    val dockSeeded: Boolean = false
)
