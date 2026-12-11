package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.GridDensity
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DrawerGlassFill
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.SlateSurface
import kotlinx.coroutines.launch

@Composable
fun AppDrawerSheet(
    filteredApps: List<AppEntry>,
    recentApps: List<AppEntry>,
    searchQuery: String,
    gridDensity: GridDensity,
    showLabels: Boolean,
    iconRevision: Int,
    getCachedIcon: (String) -> ImageBitmap?,
    onLoadIcon: suspend (AppEntry) -> ImageBitmap?,
    onSearchQueryChange: (String) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onRefreshApps: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    val letterIndexMap by remember(filteredApps) {
        derivedStateOf {
            val map = linkedMapOf<Char, Int>()
            filteredApps.forEachIndexed { index, app ->
                val ch = app.label.firstOrNull()?.uppercaseChar() ?: '#'
                val key = if (ch in 'A'..'Z') ch else '#'
                if (!map.containsKey(key)) {
                    map[key] = index
                }
            }
            map
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DrawerGlassFill)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .testTag("app_drawer_sheet")
    ) {
        // Drag handle + close header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { totalDrag = 0f },
                        onVerticalDrag = { _, dragAmount ->
                            totalDrag += dragAmount
                            if (totalDrag > 72f) {
                                keyboardController?.hide()
                                onClose()
                            }
                        }
                    )
                }
                .padding(top = 8.dp, bottom = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${stringResource(R.string.all_apps)} (${filteredApps.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefreshApps,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("refresh_apps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = stringResource(R.string.refresh_apps_cd),
                            tint = MutedSlateText
                        )
                    }
                    IconButton(
                        onClick = {
                            keyboardController?.hide()
                            onClose()
                        },
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("close_drawer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Close app drawer",
                            tint = CrispWhite
                        )
                    }
                }
            }
        }

        // Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(SlateSurface)
                .border(1.dp, GlassBorder, RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_apps_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MutedSlateText
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = CrispWhite),
                    cursorBrush = SolidColor(ElectricCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            filteredApps.firstOrNull()?.let { topMatch ->
                                keyboardController?.hide()
                                onAppClick(topMatch)
                            }
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_search_input")
                )
            }
            if (searchQuery.isNotEmpty()) {
                IconButton(
                    onClick = { onSearchQueryChange("") },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("clear_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.clear_search),
                        tint = MutedSlateText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Recent / Quick Access Row
        if (searchQuery.isBlank() && recentApps.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.recent_apps),
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlateText,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = recentApps,
                    key = { "recent_${it.id}" }
                ) { app ->
                    AppIconTile(
                        entry = app,
                        cachedIcon = getCachedIcon(app.id),
                        iconRevision = iconRevision,
                        onLoadIcon = onLoadIcon,
                        onClick = {
                            keyboardController?.hide()
                            onAppClick(app)
                        },
                        onLongClick = { onAppLongClick(app) },
                        iconSize = 46.dp,
                        showLabel = showLabels,
                        modifier = Modifier.width(72.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        // Main App Grid + A-Z Quick Jump Strip
        if (filteredApps.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MutedSlateText,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.no_apps_found),
                        style = MaterialTheme.typography.titleMedium,
                        color = MutedSlateText
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 4.dp)
            ) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(gridDensity.columns),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = if (searchQuery.isBlank() && letterIndexMap.size > 4) 4.dp else 12.dp,
                        top = 6.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    items(
                        items = filteredApps,
                        key = { it.id },
                        contentType = { "drawer_app_item" }
                    ) { app ->
                        AppIconTile(
                            entry = app,
                            cachedIcon = getCachedIcon(app.id),
                            iconRevision = iconRevision,
                            onLoadIcon = onLoadIcon,
                            onClick = {
                                keyboardController?.hide()
                                onAppClick(app)
                            },
                            onLongClick = { onAppLongClick(app) },
                            iconSize = if (gridDensity == GridDensity.COMPACT) 46.dp else 52.dp,
                            showLabel = showLabels
                        )
                    }
                }

                if (searchQuery.isBlank() && letterIndexMap.size > 4) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(end = 6.dp, top = 8.dp, bottom = 16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(vertical = 6.dp, horizontal = 3.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        letterIndexMap.forEach { (letter, index) ->
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        coroutineScope.launch {
                                            gridState.scrollToItem(index)
                                        }
                                    }
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = letter.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
