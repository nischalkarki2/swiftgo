package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GridDensity
import com.example.model.LauncherPreferences
import com.example.model.PageTransitionEffect
import com.example.model.WallpaperPreset
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DeepNavy
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElevatedSlate
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MintEmerald
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.SlateSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSettingsSheet(
    preferences: LauncherPreferences,
    isDefaultLauncher: Boolean,
    onSelectWallpaper: (WallpaperPreset) -> Unit,
    onSelectTransition: (PageTransitionEffect) -> Unit,
    onSelectGridDensity: (GridDensity) -> Unit,
    onToggleShowLabels: (Boolean) -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepNavy,
        contentColor = CrispWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp)
                .testTag("launcher_settings_sheet")
        ) {
            Text(
                text = stringResource(R.string.launcher_settings),
                style = MaterialTheme.typography.titleLarge,
                color = CrispWhite
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Default Home Launcher Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isDefaultLauncher) MintEmerald.copy(alpha = 0.14f)
                        else ElectricCyan.copy(alpha = 0.16f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isDefaultLauncher) MintEmerald.copy(alpha = 0.5f)
                        else ElectricCyan.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(onClick = onSetDefaultHome)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("set_default_home_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                    contentDescription = null,
                    tint = if (isDefaultLauncher) MintEmerald else ElectricCyan,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isDefaultLauncher) {
                            "SwiftGo is your Default Home"
                        } else {
                            stringResource(R.string.set_default_home)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = stringResource(R.string.set_default_home_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlateText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Wallpaper Selection
            Text(
                text = stringResource(R.string.wallpaper_title),
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WallpaperPreset.entries.forEach { preset ->
                    val selected = preferences.wallpaperPreset == preset
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) ElectricCyan else GlassBorder,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectWallpaper(preset) }
                            .padding(6.dp)
                            .testTag("wallpaper_${preset.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF05070C))
                        ) {
                            when (preset) {
                                WallpaperPreset.AURORA -> Image(
                                    painter = painterResource(id = R.drawable.img_wallpaper_aurora),
                                    contentDescription = preset.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                WallpaperPreset.DUSK -> Image(
                                    painter = painterResource(id = R.drawable.img_wallpaper_dusk),
                                    contentDescription = preset.title,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                WallpaperPreset.OLED_CARBON -> Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF05070C))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = preset.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) ElectricCyan else CrispWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Page Transition Effect
            Text(
                text = stringResource(R.string.transition_title),
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PageTransitionEffect.entries.forEach { effect ->
                    val selected = preferences.transitionEffect == effect
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectTransition(effect) },
                        label = {
                            Text(
                                text = effect.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = MidnightSlate,
                            containerColor = SlateSurface,
                            labelColor = CrispWhite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = ElectricCyan
                        ),
                        modifier = Modifier.testTag("transition_${effect.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Grid Density
            Text(
                text = stringResource(R.string.grid_title),
                style = MaterialTheme.typography.titleMedium,
                color = CrispWhite
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GridDensity.entries.forEach { density ->
                    val selected = preferences.gridDensity == density
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectGridDensity(density) },
                        label = {
                            Text(
                                text = density.title,
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MintEmerald,
                            selectedLabelColor = MidnightSlate,
                            containerColor = SlateSurface,
                            labelColor = CrispWhite
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = GlassBorder,
                            selectedBorderColor = MintEmerald
                        ),
                        modifier = Modifier.testTag("grid_${density.columns}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Show Labels Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ElevatedSlate.copy(alpha = 0.6f))
                    .clickable { onToggleShowLabels(!preferences.showLabels) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("toggle_labels_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.show_labels_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = CrispWhite
                    )
                    Text(
                        text = stringResource(R.string.show_labels_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlateText
                    )
                }
                Switch(
                    checked = preferences.showLabels,
                    onCheckedChange = onToggleShowLabels,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MidnightSlate,
                        checkedTrackColor = ElectricCyan
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Open Android System Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateSurface)
                    .clickable(onClick = onOpenSystemSettings)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("open_system_settings_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = MutedSlateText,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Android System Settings",
                    style = MaterialTheme.typography.titleMedium,
                    color = CrispWhite
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
