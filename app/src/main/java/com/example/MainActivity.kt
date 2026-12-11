package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.LauncherScreen
import com.example.ui.theme.SwiftGoTheme
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val iconRevision by viewModel.iconRevision.collectAsStateWithLifecycle()

            SwiftGoTheme {
                LauncherScreen(
                    uiState = uiState,
                    iconRevision = iconRevision,
                    getCachedIcon = viewModel::getCachedIcon,
                    onLoadIcon = viewModel::ensureIconLoaded,
                    onLaunchApp = viewModel::launchApp,
                    onOpenDrawer = viewModel::openDrawer,
                    onCloseDrawer = viewModel::closeDrawer,
                    onOpenSettings = viewModel::openSettings,
                    onCloseSettings = viewModel::closeSettings,
                    onOpenAppMenu = viewModel::openAppMenu,
                    onDismissAppMenu = viewModel::dismissAppMenu,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onRefreshApps = viewModel::refreshInstalledApps,
                    onToggleHomePin = viewModel::toggleHomePin,
                    onToggleDockPin = viewModel::toggleDockPin,
                    onOpenAppInfo = viewModel::openAppInfo,
                    onUninstallApp = viewModel::uninstallApp,
                    onSelectWallpaper = viewModel::setWallpaperPreset,
                    onSelectTransition = viewModel::setTransitionEffect,
                    onSelectGridDensity = viewModel::setGridDensity,
                    onToggleShowLabels = viewModel::setShowLabels,
                    onSetDefaultHome = viewModel::openHomeSettings,
                    onOpenSystemSettings = viewModel::openSystemSettings
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultLauncherState()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing Home button while in drawer or settings returns cleanly to workspace
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            viewModel.closeDrawer()
            viewModel.closeSettings()
            viewModel.dismissAppMenu()
        }
    }
}
