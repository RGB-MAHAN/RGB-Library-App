package com.rgblibrary.app.core.design

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rgblibrary.app.core.theme.RgbTheme

/**
 * Drifting RGB radial ambient backdrop matching the web studio feel.
 * Automatically becomes static when reducedMotion is enabled.
 */
@Composable
fun AmbientBackdrop(
    isPlaying: Boolean = false,
    reducedMotion: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = RgbTheme.colors
    val drift = if (!reducedMotion) {
        val transition = rememberInfiniteTransition(label = "rgbBackdropDrift")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "driftFactor",
        )
        value
    } else {
        0.5f
    }

    val rAlpha = if (colors.isDark) (if (isPlaying) 0.24f else 0.16f) else (if (isPlaying) 0.14f else 0.09f)
    val gAlpha = if (colors.isDark) (if (isPlaying) 0.19f else 0.12f) else (if (isPlaying) 0.12f else 0.08f)
    val bAlpha = if (colors.isDark) (if (isPlaying) 0.25f else 0.16f) else (if (isPlaying) 0.14f else 0.09f)
    val dotColor = if (colors.isDark) Color.White.copy(alpha = 0.045f) else Color.Black.copy(alpha = 0.04f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bg),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val maxDim = maxOf(w, h)

            // Red channel pool
            val redCenter = Offset(w * (0.08f + drift * 0.14f), h * (0.05f + drift * 0.08f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.rgbR.copy(alpha = rAlpha), Color.Transparent),
                    center = redCenter,
                    radius = maxDim * 0.56f,
                ),
                center = redCenter,
                radius = maxDim * 0.56f,
            )

            // Green channel pool
            val greenCenter = Offset(w * (0.94f - drift * 0.12f), h * (0.42f - drift * 0.08f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.rgbG.copy(alpha = gAlpha), Color.Transparent),
                    center = greenCenter,
                    radius = maxDim * 0.52f,
                ),
                center = greenCenter,
                radius = maxDim * 0.52f,
            )

            // Blue channel pool
            val blueCenter = Offset(w * (0.28f + drift * 0.18f), h * (0.94f - drift * 0.10f))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.rgbB.copy(alpha = bAlpha), Color.Transparent),
                    center = blueCenter,
                    radius = maxDim * 0.58f,
                ),
                center = blueCenter,
                radius = maxDim * 0.58f,
            )

            // Subtle architectural dot grid
            val step = 28.dp.toPx()
            val dotRadius = 1.dp.toPx()
            var y = step / 2f
            while (y < h) {
                var x = step / 2f
                while (x < w) {
                    drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
    }
}
