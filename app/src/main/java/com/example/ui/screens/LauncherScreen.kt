package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.example.R
import com.example.model.AppEntry
import com.example.model.GridDensity
import com.example.model.PageTransitionEffect
import com.example.model.WallpaperPreset
import com.example.ui.components.AppActionSheet
import com.example.ui.components.AppDrawerSheet
import com.example.ui.components.AppIconTile
import com.example.ui.components.DockBar
import com.example.ui.components.HomeClockHero
import com.example.ui.components.LauncherSettingsSheet
import com.example.ui.components.WallpaperBackdrop
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DockGlassFill
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MutedSlateText
import com.example.viewmodel.LauncherUiState
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherScreen(
    uiState: LauncherUiState,
    iconRevision: Int,
    getCachedIcon: (String) -> ImageBitmap?,
    onLoadIcon: suspend (AppEntry) -> ImageBitmap?,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
    onCloseDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onCloseSettings: () -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit,
    onDismissAppMenu: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleHomePin: (AppEntry) -> Unit,
    onToggleDockPin: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onSelectTransition: (PageTransitionEffect) -> Unit,
    onSelectGridDensity: (GridDensity) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenSystemSettings: () -> Unit
) {
    val prefs = uiState.preferences
    val columns = prefs.gridDensity.columns
    val page0Capacity = columns * 2
    val extraPageCapacity = columns * 4

    val pages = remember(uiState.homeApps, columns) {
        buildHomePages(
            apps = uiState.homeApps,
            page0Capacity = page0Capacity,
            extraPageCapacity = extraPageCapacity
        )
    }

    val pagerState = rememberPagerState(pageCount = { pages.size })
    val coroutineScope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // Standard launcher Back behavior: dismiss overlays/drawer or jump back to Page 0
    BackHandler(
        enabled = uiState.selectedAppForMenu != null ||
            uiState.isSettingsOpen ||
            uiState.isDrawerOpen ||
            pagerState.currentPage > 0
    ) {
        when {
            uiState.selectedAppForMenu != null -> onDismissAppMenu()
            uiState.isSettingsOpen -> onCloseSettings()
            uiState.isDrawerOpen -> onCloseDrawer()
            pagerState.currentPage > 0 -> {
                coroutineScope.launch {
                    pagerState.animateScrollToPage(0)
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .testTag("launcher_root")
    ) {
        WallpaperBackdrop(preset = prefs.wallpaperPreset)

        // Home Workspace + Dock
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .pointerInput(Unit) {
                    var totalVerticalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalVerticalDrag = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            totalVerticalDrag += dragAmount
                            if (totalVerticalDrag < -52f) {
                                onOpenDrawer()
                            }
                        }
                    )
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onOpenSettings()
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                beyondViewportPageCount = 1,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) { pageIndex ->
                val pageOffset = (pagerState.currentPage - pageIndex) +
                    pagerState.currentPageOffsetFraction
                val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            when (prefs.transitionEffect) {
                                PageTransitionEffect.SLIDE -> Unit
                                PageTransitionEffect.DEPTH -> {
                                    val scale = lerp(0.90f, 1f, 1f - absOffset)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = lerp(0.45f, 1f, 1f - absOffset)
                                }
                                PageTransitionEffect.FADE -> {
                                    alpha = 1f - absOffset
                                }
                            }
                        }
                ) {
                    val pageApps = pages[pageIndex]
                    if (pageIndex == 0) {
                        HomePrimaryPage(
                            uiState = uiState,
                            pageApps = pageApps,
                            columns = columns,
                            iconRevision = iconRevision,
                            getCachedIcon = getCachedIcon,
                            onLoadIcon = onLoadIcon,
                            onLaunchApp = onLaunchApp,
                            onOpenAppMenu = onOpenAppMenu,
                            onSearchClick = onOpenDrawer,
                            onSettingsClick = onOpenSettings
                        )
                    } else {
                        HomeSecondaryPage(
                            pageApps = pageApps,
                            columns = columns,
                            showLabels = prefs.showLabels,
                            iconRevision = iconRevision,
                            getCachedIcon = getCachedIcon,
                            onLoadIcon = onLoadIcon,
                            onLaunchApp = onLaunchApp,
                            onOpenAppMenu = onOpenAppMenu
                        )
                    }
                }
            }

            // Page indicator dots
            if (pages.size > 1) {
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(pages.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 18.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) ElectricCyan else Color.White.copy(alpha = 0.36f)
                                )
                        )
                    }
                }
            }

            DockBar(
                dockApps = uiState.dockApps,
                iconRevision = iconRevision,
                getCachedIcon = getCachedIcon,
                onLoadIcon = onLoadIcon,
                onAppClick = onLaunchApp,
                onAppLongClick = onOpenAppMenu,
                onOpenDrawer = onOpenDrawer
            )
        }

        // Smooth Spring App Drawer Overlay
        AnimatedVisibility(
            visible = uiState.isDrawerOpen,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.88f,
                    stiffness = Spring.StiffnessMedium
                ),
                initialOffsetY = { it / 2 }
            ) + fadeIn(),
            exit = slideOutVertically(
                animationSpec = spring(
                    dampingRatio = 0.92f,
                    stiffness = Spring.StiffnessMedium
                ),
                targetOffsetY = { it / 2 }
            ) + fadeOut()
        ) {
            AppDrawerSheet(
                filteredApps = uiState.filteredApps,
                recentApps = uiState.recentApps,
                searchQuery = uiState.searchQuery,
                gridDensity = prefs.gridDensity,
                showLabels = prefs.showLabels,
                iconRevision = iconRevision,
                getCachedIcon = getCachedIcon,
                onLoadIcon = onLoadIcon,
                onSearchQueryChange = onSearchQueryChange,
                onAppClick = onLaunchApp,
                onAppLongClick = onOpenAppMenu,
                onRefreshApps = onRefreshApps,
                onClose = onCloseDrawer
            )
        }

        // App Context Action Bottom Sheet
        val selectedApp = uiState.selectedAppForMenu
        if (selectedApp != null) {
            AppActionSheet(
                app = selectedApp,
                icon = getCachedIcon(selectedApp.id),
                isPinnedToHome = prefs.homeAppIds.contains(selectedApp.id),
                isPinnedToDock = prefs.dockAppIds.contains(selectedApp.id),
                onToggleHomePin = { onToggleHomePin(selectedApp) },
                onToggleDockPin = { onToggleDockPin(selectedApp) },
                onOpenAppInfo = { onOpenAppInfo(selectedApp) },
                onUninstall = { onUninstallApp(selectedApp) },
                onDismiss = onDismissAppMenu
            )
        }

        // Launcher Settings Sheet
        if (uiState.isSettingsOpen) {
            LauncherSettingsSheet(
                preferences = prefs,
                isDefaultLauncher = uiState.isDefaultLauncher,
                onSelectWallpaper = onSelectWallpaper,
                onSelectTransition = onSelectTransition,
                onSelectGridDensity = onSelectGridDensity,
                onToggleShowLabels = onToggleShowLabels,
                onSetDefaultHome = onSetDefaultHome,
                onOpenSystemSettings = onOpenSystemSettings,
                onDismiss = onCloseSettings
            )
        }
    }
}

@Composable
private fun HomePrimaryPage(
    uiState: LauncherUiState,
    pageApps: List<AppEntry>,
    columns: Int,
    iconRevision: Int,
    getCachedIcon: (String) -> ImageBitmap?,
    onLoadIcon: suspend (AppEntry) -> ImageBitmap?,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        HomeClockHero(
            status = uiState.systemStatus,
            onSearchClick = onSearchClick,
            onSettingsClick = onSettingsClick
        )

        if (pageApps.isEmpty() && !uiState.isLoading) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(DockGlassFill)
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_home_page_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.empty_home_page_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlateText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            AppRowsGrid(
                apps = pageApps,
                columns = columns,
                showLabels = uiState.preferences.showLabels,
                iconRevision = iconRevision,
                getCachedIcon = getCachedIcon,
                onLoadIcon = onLoadIcon,
                onLaunchApp = onLaunchApp,
                onOpenAppMenu = onOpenAppMenu,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun HomeSecondaryPage(
    pageApps: List<AppEntry>,
    columns: Int,
    showLabels: Boolean,
    iconRevision: Int,
    getCachedIcon: (String) -> ImageBitmap?,
    onLoadIcon: suspend (AppEntry) -> ImageBitmap?,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AppRowsGrid(
            apps = pageApps,
            columns = columns,
            showLabels = showLabels,
            iconRevision = iconRevision,
            getCachedIcon = getCachedIcon,
            onLoadIcon = onLoadIcon,
            onLaunchApp = onLaunchApp,
            onOpenAppMenu = onOpenAppMenu,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AppRowsGrid(
    apps: List<AppEntry>,
    columns: Int,
    showLabels: Boolean,
    iconRevision: Int,
    getCachedIcon: (String) -> ImageBitmap?,
    onLoadIcon: suspend (AppEntry) -> ImageBitmap?,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppMenu: (AppEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = remember(apps, columns) { apps.chunked(columns) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEach { rowApps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (colIndex in 0 until columns) {
                    val app = rowApps.getOrNull(colIndex)
                    if (app != null) {
                        AppIconTile(
                            entry = app,
                            cachedIcon = getCachedIcon(app.id),
                            iconRevision = iconRevision,
                            onLoadIcon = onLoadIcon,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onOpenAppMenu(app) },
                            iconSize = if (columns >= 5) 48.dp else 54.dp,
                            showLabel = showLabels,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun buildHomePages(
    apps: List<AppEntry>,
    page0Capacity: Int,
    extraPageCapacity: Int
): List<List<AppEntry>> {
    if (apps.isEmpty()) return listOf(emptyList())
    val firstPage = apps.take(page0Capacity)
    val remaining = apps.drop(page0Capacity)
    if (remaining.isEmpty()) return listOf(firstPage)
    return listOf(firstPage) + remaining.chunked(extraPageCapacity)
}
