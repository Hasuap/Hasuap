package com.example.ui.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated ambient refractive mesh backdrop used when the Liquid Glass theme is active.
 * Designed to sit behind a transparent Scaffold so frosted cards refract drifting aurora light.
 */
@Composable
fun LiquidGlassBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "liquidGlassMesh")
    val driftPrimary by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftPrimary"
    )
    val driftSecondary by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 19000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftSecondary"
    )
    val driftAccent by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 23000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftAccent"
    )

    val baseBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF040915),
                Color(0xFF09162D),
                Color(0xFF060F22)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE7F2FF),
                Color(0xFFDCEBFF),
                Color(0xFFE9F2FE)
            )
        )
    }

    Canvas(
        modifier = modifier.background(baseBrush)
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Top-left cyan/sky liquid orb
        val orb1Center = Offset(
            x = w * (0.14f + 0.16f * driftPrimary),
            y = h * (0.12f + 0.08f * driftSecondary)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0x6E22D3EE), Color(0x280284C7), Color.Transparent)
                } else {
                    listOf(Color(0x5C38BDF8), Color(0x227DD3FC), Color.Transparent)
                },
                center = orb1Center,
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = orb1Center
        )

        // Mid-right cobalt/iris refractive orb
        val orb2Center = Offset(
            x = w * (0.88f - 0.16f * driftSecondary),
            y = h * (0.40f + 0.12f * driftAccent)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0x667C3AED), Color(0x262563EB), Color.Transparent)
                } else {
                    listOf(Color(0x4F818CF8), Color(0x1E60A5FA), Color.Transparent)
                },
                center = orb2Center,
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = orb2Center
        )

        // Bottom glacial aqua / emerald-mint caustic orb
        val orb3Center = Offset(
            x = w * (0.28f + 0.24f * driftAccent),
            y = h * (0.84f - 0.09f * driftPrimary)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0x5A14B8A6), Color(0x220EA5E9), Color.Transparent)
                } else {
                    listOf(Color(0x4D2DD4BF), Color(0x1A38BDF8), Color.Transparent)
                },
                center = orb3Center,
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = orb3Center
        )

        // Upper-center prism highlight beam for glass luminosity
        val beamCenter = Offset(
            x = w * (0.55f - 0.12f * driftPrimary),
            y = h * 0.22f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0x2A93C5FD), Color.Transparent)
                } else {
                    listOf(Color(0x66FFFFFF), Color.Transparent)
                },
                center = beamCenter,
                radius = w * 0.54f
            ),
            radius = w * 0.54f,
            center = beamCenter
        )
    }
}

/**
 * Refractive specular border for frosted glass cards and chrome when Liquid Glass is active.
 * Returns null in standard themes so existing flat M3 elevation stays clean.
 */
@Composable
fun liquidGlassBorder(
    width: Dp = 1.dp,
    highlighted: Boolean = false
): BorderStroke? {
    val semantic = LocalSemanticColors.current
    if (!semantic.isLiquidGlass && !semantic.isNewYear) return null
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    if (!semantic.isLiquidGlass && semantic.isNewYear) {
        val frostAlpha = if (semantic.isDark) 0.30f else 0.42f
        val goldAlpha = if (semantic.isDark) 0.28f else 0.36f
        return BorderStroke(
            width = if (highlighted) 1.5.dp else 0.9.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    NewYearFrost.copy(alpha = frostAlpha),
                    Color.White.copy(alpha = if (semantic.isDark) 0.22f else 0.72f),
                    NewYearGold.copy(alpha = goldAlpha)
                )
            )
        )
    }
    if (highlighted) {
        return BorderStroke(
            width = 1.8.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (semantic.isDark) 0.72f else 0.96f),
                    if (semantic.isNewYear) NewYearGold else primary,
                    tertiary.copy(alpha = 0.85f)
                )
            )
        )
    }
    val highlightAlpha = if (semantic.isDark) 0.34f else 0.92f
    val midAlpha = if (semantic.isDark) 0.18f else 0.32f
    val rimAlpha = if (semantic.isDark) 0.26f else 0.34f
    return BorderStroke(
        width = width,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = highlightAlpha),
                (if (semantic.isNewYear) NewYearFrost else primary).copy(alpha = midAlpha),
                (if (semantic.isNewYear) NewYearGold else tertiary).copy(alpha = rimAlpha)
            )
        )
    )
}

@Composable
fun glassCardColors(
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow
) = CardDefaults.cardColors(containerColor = containerColor)

@Composable
fun Modifier.liquidGlassSheen(shape: Shape): Modifier {
    val semantic = LocalSemanticColors.current
    if (!semantic.isLiquidGlass) return this
    val topAlpha = if (semantic.isDark) 0.11f else 0.42f
    val midAlpha = if (semantic.isDark) 0.03f else 0.12f
    return this.background(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topAlpha),
                Color.White.copy(alpha = midAlpha),
                Color.Transparent
            )
        ),
        shape = shape
    )
}

@Composable
fun liquidGlassChromeColor(fallback: Color): Color {
    val semantic = LocalSemanticColors.current
    if (!semantic.isLiquidGlass) return fallback
    return if (semantic.isDark) {
        Color(0xB8091529)
    } else {
        Color(0xCCEEF6FF)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun liquidGlassTopBarColors(): TopAppBarColors {
    val semantic = LocalSemanticColors.current
    val scrolledColor = when {
        semantic.isLiquidGlass -> liquidGlassChromeColor(MaterialTheme.colorScheme.surface)
        semantic.isNewYear -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.86f)
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    return TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = scrolledColor,
        titleContentColor = MaterialTheme.colorScheme.onBackground,
        navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
        actionIconContentColor = MaterialTheme.colorScheme.onBackground
    )
}
