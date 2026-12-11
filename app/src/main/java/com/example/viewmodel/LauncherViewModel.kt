package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.LauncherPreferencesRepository
import com.example.data.SystemStatus
import com.example.data.SystemStatusMonitor
import com.example.model.AppEntry
import com.example.model.GridDensity
import com.example.model.LauncherPreferences
import com.example.model.PageTransitionEffect
import com.example.model.WallpaperPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppEntry> = emptyList(),
    val filteredApps: List<AppEntry> = emptyList(),
    val dockApps: List<AppEntry> = emptyList(),
    val homeApps: List<AppEntry> = emptyList(),
    val recentApps: List<AppEntry> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val systemStatus: SystemStatus = SystemStatus(),
    val searchQuery: String = "",
    val isDrawerOpen: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val selectedAppForMenu: AppEntry? = null,
    val isDefaultLauncher: Boolean = false
)

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application)
    private val prefsRepository = LauncherPreferencesRepository(application)
    private val statusMonitor = SystemStatusMonitor(application)

    private val installedAppsFlow = MutableStateFlow<List<AppEntry>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val isDrawerOpenFlow = MutableStateFlow(false)
    private val isSettingsOpenFlow = MutableStateFlow(false)
    private val selectedAppFlow = MutableStateFlow<AppEntry?>(null)
    private val isDefaultLauncherFlow = MutableStateFlow(false)

    private val iconVersionFlow = MutableStateFlow(0)

    val uiState: StateFlow<LauncherUiState> = combine(
        isLoadingFlow,
        installedAppsFlow,
        prefsRepository.preferencesFlow,
        statusMonitor.observeStatus(),
        searchQueryFlow,
        isDrawerOpenFlow,
        isSettingsOpenFlow,
        selectedAppFlow,
        isDefaultLauncherFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val isLoading = values[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val allApps = values[1] as List<AppEntry>
        val prefs = values[2] as LauncherPreferences
        val status = values[3] as SystemStatus
        val query = values[4] as String
        val drawerOpen = values[5] as Boolean
        val settingsOpen = values[6] as Boolean
        val selectedApp = values[7] as AppEntry?
        val isDefault = values[8] as Boolean

        val appMap = allApps.associateBy { it.id }
        val dockApps = prefs.dockAppIds.mapNotNull { appMap[it] }
        val homeApps = prefs.homeAppIds.mapNotNull { appMap[it] }
        val recentApps = prefs.recentAppIds.mapNotNull { appMap[it] }

        val trimmedQuery = query.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            allApps
        } else {
            allApps.filter { app ->
                app.label.contains(trimmedQuery, ignoreCase = true)
            }
        }

        LauncherUiState(
            isLoading = isLoading,
            allApps = allApps,
            filteredApps = filtered,
            dockApps = dockApps,
            homeApps = homeApps,
            recentApps = recentApps,
            preferences = prefs,
            systemStatus = status,
            searchQuery = query,
            isDrawerOpen = drawerOpen,
            isSettingsOpen = settingsOpen,
            selectedAppForMenu = selectedApp,
            isDefaultLauncher = isDefault
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState()
    )

    val iconRevision: StateFlow<Int> = iconVersionFlow

    init {
        refreshInstalledApps()
        refreshDefaultLauncherState()
        viewModelScope.launch {
            appRepository.observePackageChanges().collect {
                refreshInstalledApps()
            }
        }
    }

    fun getCachedIcon(appId: String): ImageBitmap? = appRepository.getCachedIcon(appId)

    suspend fun ensureIconLoaded(entry: AppEntry): ImageBitmap? {
        val loaded = appRepository.loadIcon(entry)
        if (loaded != null) {
            iconVersionFlow.value = iconVersionFlow.value + 1
        }
        return loaded
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = appRepository.loadInstalledApps()
            installedAppsFlow.value = apps
            isLoadingFlow.value = false

            seedInitialAppsIfFirstRun(apps)

            // Pre-warm icons sequentially on IO so Redmi A3 avoids frame spikes
            launch(Dispatchers.IO) {
                var count = 0
                for (app in apps) {
                    appRepository.loadIcon(app)
                    count++
                    if (count % 8 == 0) {
                        iconVersionFlow.value = iconVersionFlow.value + 1
                    }
                }
                iconVersionFlow.value = iconVersionFlow.value + 1
            }
        }
    }

    fun refreshDefaultLauncherState() {
        isDefaultLauncherFlow.value = appRepository.isDefaultLauncher()
    }

    private suspend fun seedInitialAppsIfFirstRun(apps: List<AppEntry>) {
        if (apps.isEmpty()) return

        fun findMatch(keywords: List<String>, excludeIds: Set<String>): AppEntry? {
            return apps.firstOrNull { app ->
                app.id !in excludeIds && keywords.any { kw ->
                    app.packageName.contains(kw, ignoreCase = true) ||
                        app.label.contains(kw, ignoreCase = true)
                }
            }
        }

        val usedIds = mutableSetOf<String>()
        val dockSeeds = mutableListOf<AppEntry>()

        val dockCategories = listOf(
            listOf("dialer", "telecom", "phone"),
            listOf("messaging", "mms", "sms", "messages"),
            listOf("chrome", "browser", "webview"),
            listOf("camera"),
            listOf("settings")
        )
        for (keywords in dockCategories) {
            findMatch(keywords, usedIds)?.let { match ->
                dockSeeds.add(match)
                usedIds.add(match.id)
            }
        }
        for (app in apps) {
            if (dockSeeds.size >= 4) break
            if (app.id !in usedIds) {
                dockSeeds.add(app)
                usedIds.add(app.id)
            }
        }

        val homeSeeds = mutableListOf<AppEntry>()
        val preferredHomeKeywords = listOf(
            listOf("vending", "play store"),
            listOf("photos", "gallery"),
            listOf("clock", "deskclock"),
            listOf("calculator"),
            listOf("files", "documentsui"),
            listOf("contacts"),
            listOf("calendar"),
            listOf("maps"),
            listOf("youtube"),
            listOf("gmail", "mail"),
            listOf("music", "audio"),
            listOf("drive")
        )
        for (keywords in preferredHomeKeywords) {
            if (homeSeeds.size >= 12) break
            findMatch(keywords, usedIds)?.let { match ->
                homeSeeds.add(match)
                usedIds.add(match.id)
            }
        }
        for (app in apps) {
            if (homeSeeds.size >= 12) break
            if (app.id !in usedIds) {
                homeSeeds.add(app)
                usedIds.add(app.id)
            }
        }

        prefsRepository.seedInitialLayoutIfNeeded(
            dockIds = dockSeeds.map { it.id },
            homeIds = homeSeeds.map { it.id }
        )
    }

    fun launchApp(entry: AppEntry) {
        if (appRepository.launchApp(entry)) {
            viewModelScope.launch {
                prefsRepository.recordRecentLaunch(entry.id)
            }
            isDrawerOpenFlow.value = false
            searchQueryFlow.value = ""
            selectedAppFlow.value = null
        }
    }

    fun openDrawer() {
        isSettingsOpenFlow.value = false
        selectedAppFlow.value = null
        isDrawerOpenFlow.value = true
    }

    fun closeDrawer() {
        isDrawerOpenFlow.value = false
        searchQueryFlow.value = ""
    }

    fun openSettings() {
        refreshDefaultLauncherState()
        selectedAppFlow.value = null
        isSettingsOpenFlow.value = true
    }

    fun closeSettings() {
        isSettingsOpenFlow.value = false
    }

    fun openAppMenu(entry: AppEntry) {
        selectedAppFlow.value = entry
    }

    fun dismissAppMenu() {
        selectedAppFlow.value = null
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun toggleHomePin(entry: AppEntry) {
        viewModelScope.launch {
            prefsRepository.toggleHomePin(entry.id)
        }
        selectedAppFlow.value = null
    }

    fun toggleDockPin(entry: AppEntry) {
        viewModelScope.launch {
            prefsRepository.toggleDockPin(entry.id)
        }
        selectedAppFlow.value = null
    }

    fun openAppInfo(entry: AppEntry) {
        selectedAppFlow.value = null
        appRepository.openAppInfo(entry.packageName)
    }

    fun uninstallApp(entry: AppEntry) {
        selectedAppFlow.value = null
        appRepository.uninstallApp(entry.packageName)
    }

    fun openHomeSettings() {
        appRepository.openHomeSettings()
    }

    fun openSystemSettings() {
        appRepository.openSystemSettings()
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch {
            prefsRepository.setWallpaperPreset(preset)
        }
    }

    fun setTransitionEffect(effect: PageTransitionEffect) {
        viewModelScope.launch {
            prefsRepository.setTransitionEffect(effect)
        }
    }

    fun setGridDensity(density: GridDensity) {
        viewModelScope.launch {
            prefsRepository.setGridDensity(density)
        }
    }

    fun setShowLabels(show: Boolean) {
        viewModelScope.launch {
            prefsRepository.setShowLabels(show)
        }
    }
}
