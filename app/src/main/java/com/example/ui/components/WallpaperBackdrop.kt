package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.model.WallpaperPreset
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MidnightSlate
import com.example.ui.theme.MintEmerald

@Composable
fun WallpaperBackdrop(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = preset,
        animationSpec = tween(durationMillis = 240),
        label = "wallpaper_crossfade",
        modifier = modifier.fillMaxSize()
    ) { activePreset ->
        when (activePreset) {
            WallpaperPreset.AURORA -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.18f))
                    )
                }
            }

            WallpaperPreset.DUSK -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_dusk),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.16f))
                    )
                }
            }

            WallpaperPreset.OLED_CARBON -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF05070C))
                        .drawBehind {
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        ElectricCyan.copy(alpha = 0.16f),
                                        MintEmerald.copy(alpha = 0.06f),
                                        MidnightSlate.copy(alpha = 0f)
                                    ),
                                    center = Offset(size.width * 0.8f, size.height * 0.18f),
                                    radius = size.maxDimension * 0.55f
                                )
                            )
                        }
                )
            }
        }
    }
}
