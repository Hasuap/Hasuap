package com.example.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val NewYearBulbColors = listOf(
    Color(0xFFFF4D5E), // Ruby Crimson
    Color(0xFFFFD166), // Warm Champagne Gold
    Color(0xFF2EE59D), // Pine Emerald
    Color(0xFF63E6FF)  // Ice Cyan
)

internal val NewYearGold = Color(0xFFFFD166)
internal val NewYearFrost = Color(0xFFBAE6FD)

private data class SnowflakeSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speedCycles: Int,
    val radiusDp: Float,
    val alpha: Float,
    val swayAmpDp: Float,
    val swayCycles: Int,
    val phaseRad: Float,
    val isCrystal: Boolean,
    val scrollFactor: Float
)

internal fun computeSnowflakeWrappedY(
    yOffset: Float,
    snowCycle: Float,
    speedCycles: Int,
    scrollOffsetPx: Float,
    wrapHeightPx: Float,
    scrollFactor: Float = 1f,
    topMarginPx: Float = 16f
): Pair<Float, Float> {
    if (wrapHeightPx <= 0f) return 0f to 0f
    val raw = yOffset * wrapHeightPx +
        snowCycle * speedCycles * wrapHeightPx -
        scrollOffsetPx * scrollFactor
    val wrapped = ((raw % wrapHeightPx) + wrapHeightPx) % wrapHeightPx
    val progress = wrapped / wrapHeightPx
    return (-topMarginPx + wrapped) to progress
}

/**
 * Ambient winter shimmer + drifting snowfall rendered on the background layer behind the main
 * Scaffold, scrolling smoothly with vertical page scroll while cards stay unobstructed in front.
 */
@Composable
fun NewYearBackdropAura(
    isDark: Boolean,
    primaryColor: Color,
    scrollOffsetPx: () -> Float = { 0f },
    modifier: Modifier = Modifier
) {
    val snowflakes = remember {
        List(36) { idx ->
            val f1 = ((idx * 37 + 13) % 97) / 97f
            val f2 = ((idx * 53 + 29) % 89) / 89f
            val f3 = ((idx * 71 + 19) % 79) / 79f
            SnowflakeSeed(
                xFraction = 0.03f + 0.94f * f1,
                yOffset = f2,
                speedCycles = 1 + (idx % 3),
                radiusDp = 1.7f + 2.5f * f3,
                alpha = 0.45f + 0.45f * f2,
                swayAmpDp = 6f + 12f * f3,
                swayCycles = 1 + (idx % 2),
                phaseRad = (f1 * 2f * PI).toFloat(),
                isCrystal = idx % 4 == 0,
                scrollFactor = 0.92f + 0.08f * (idx % 3)
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "newYearBackdrop")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraShimmer"
    )
    // Linear 0..1 continuous cycle; integer multiples (speedCycles, swayCycles) wrap seamlessly at 1.0f
    val snowCycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowCycle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Top-left crisp frost glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(
                        Color(0x2E67E8F9),
                        primaryColor.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                } else {
                    listOf(
                        Color(0x3893C5FD),
                        primaryColor.copy(alpha = 0.09f),
                        Color.Transparent
                    )
                },
                center = Offset(w * 0.14f, h * 0.08f),
                radius = w * (0.52f + 0.06f * shimmer)
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.14f, h * 0.08f)
        )

        // Top-right warm champagne candle glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0x29FBBF24), Color(0x14EF4444), Color.Transparent)
                } else {
                    listOf(Color(0x33FDE68A), Color(0x14FCA5A5), Color.Transparent)
                },
                center = Offset(w * 0.88f, h * 0.11f),
                radius = w * (0.48f + 0.06f * (1f - shimmer))
            ),
            radius = w * 0.56f,
            center = Offset(w * 0.88f, h * 0.11f)
        )

        val currentScrollPx = scrollOffsetPx()
        val wrapHeightPx = h + 32f

        // Background snowfall across all themes (behind cards & controls), scrolling with page scroll
        snowflakes.forEach { flake ->
            val (y, progress) = computeSnowflakeWrappedY(
                yOffset = flake.yOffset,
                snowCycle = snowCycle,
                speedCycles = flake.speedCycles,
                scrollOffsetPx = currentScrollPx,
                wrapHeightPx = wrapHeightPx,
                scrollFactor = flake.scrollFactor,
                topMarginPx = 16f
            )
            val swayAngle = snowCycle * flake.swayCycles * 2f * PI.toFloat() + flake.phaseRad
            val x = (flake.xFraction * w + sin(swayAngle) * flake.swayAmpDp.dp.toPx())
                .coerceIn(4f, w - 4f)
            val radiusPx = flake.radiusDp.dp.toPx()

            val fadeEdge = when {
                progress < 0.06f -> progress / 0.06f
                progress > 0.90f -> (1f - progress) / 0.10f
                else -> 1f
            }.coerceIn(0f, 1f)
            val effAlpha = flake.alpha * fadeEdge

            if (flake.isCrystal) {
                drawSnowflakeCrystal(
                    center = Offset(x, y),
                    radius = radiusPx * 1.45f,
                    alpha = effAlpha,
                    rotationRad = swayAngle * 0.45f,
                    isDark = isDark
                )
            } else {
                drawSnowOrb(
                    center = Offset(x, y),
                    radius = radiusPx,
                    alpha = effAlpha,
                    isDark = isDark
                )
            }
        }
    }
}

/**
 * Slim top non-touch-blocking animated fairy-light garland pinned at the top edge,
 * originating inside the status bar and draping softly below it.
 */
@Composable
fun NewYearOverlayLayer(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "newYearGarland")
    val cycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "garlandCycle"
    )
    val density = LocalDensity.current
    val statusTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val totalHeightDp = with(density) { statusTopPx.toDp() } + 16.dp

    Canvas(
        modifier = modifier.height(totalHeightDp.coerceAtLeast(28.dp))
    ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val topOffsetPx = if (statusTopPx > 0f) {
            (statusTopPx * 0.14f).coerceAtLeast(2.dp.toPx())
        } else {
            2.dp.toPx()
        }
        val sagMaxPx = (h - topOffsetPx - 7.dp.toPx()).coerceAtLeast(10.dp.toPx())

        drawFestiveGarland(
            width = w,
            sagMaxPx = sagMaxPx,
            topOffsetPx = topOffsetPx,
            bulbCount = 11,
            cycle = cycle,
            isDark = isDark
        )
    }
}

/**
 * Compact animated winter miniature used inside the Appearance settings toggle card.
 */
@Composable
fun NewYearMiniPreview(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "newYearMiniPreview")
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "miniCycle"
    )
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawFestiveGarland(
            width = w,
            sagMaxPx = 9.dp.toPx(),
            topOffsetPx = 2.dp.toPx(),
            bulbCount = 6,
            cycle = cycle,
            isDark = isDark,
            compact = true
        )

        val dots = listOf(0.16f to 0.15f, 0.36f to 0.52f, 0.58f to 0.28f, 0.78f to 0.72f, 0.89f to 0.40f)
        dots.forEachIndexed { idx, (xf, yo) ->
            val p = (yo + cycle * (1 + (idx % 2))) % 1f
            val y = 8.dp.toPx() + p * (h - 10.dp.toPx())
            val x = w * xf + sin(cycle * 2f * PI.toFloat() + idx) * 3.dp.toPx()
            val r = (1.6f + (idx % 2) * 0.9f).dp.toPx()
            if (idx % 2 == 0) {
                drawSnowflakeCrystal(
                    center = Offset(x, y),
                    radius = r * 1.35f,
                    alpha = 0.85f,
                    rotationRad = cycle * 2f * PI.toFloat(),
                    isDark = isDark
                )
            } else {
                drawSnowOrb(center = Offset(x, y), radius = r, alpha = 0.8f, isDark = isDark)
            }
        }
    }
}

private fun DrawScope.drawFestiveGarland(
    width: Float,
    sagMaxPx: Float,
    topOffsetPx: Float,
    bulbCount: Int,
    cycle: Float,
    isDark: Boolean,
    compact: Boolean = false
) {
    val cordColor = if (isDark) {
        Color(0xFF2B4C3F).copy(alpha = 0.85f)
    } else {
        Color(0xFF1F4E3D).copy(alpha = 0.72f)
    }
    val segments = bulbCount * 4
    val cordPath = Path()
    for (i in 0..segments) {
        val t = i / segments.toFloat()
        val x = t * width
        val y = topOffsetPx + sagProfile(t, bulbCount) * sagMaxPx
        if (i == 0) cordPath.moveTo(x, y) else cordPath.lineTo(x, y)
    }
    drawPath(
        path = cordPath,
        color = cordColor,
        style = Stroke(width = (if (compact) 1.1.dp else 1.4.dp).toPx(), cap = StrokeCap.Round)
    )

    val step = 1f / (bulbCount + 1)
    for (i in 1..bulbCount) {
        val t = i * step
        val anchorX = t * width
        val anchorY = topOffsetPx + sagProfile(t, bulbCount) * sagMaxPx
        val bulbColor = NewYearBulbColors[(i - 1) % NewYearBulbColors.size]
        // Twinkle phase staggered cleanly per bulb
        val twinklePhase = cycle * 6f * PI.toFloat() + i * 1.35f
        val brightness = 0.58f + 0.42f * ((sin(twinklePhase) + 1f) * 0.5f)
        val bulbRadius = (if (compact) 2.3.dp else 3.0.dp).toPx()
        val dropLen = (if (compact) 2.2.dp else 3.2.dp).toPx()
        val bulbCenter = Offset(anchorX, anchorY + dropLen + bulbRadius * 0.55f)

        // Small socket cap
        drawLine(
            color = cordColor,
            start = Offset(anchorX, anchorY),
            end = Offset(anchorX, anchorY + dropLen),
            strokeWidth = (if (compact) 1.0.dp else 1.25.dp).toPx()
        )
        // Outer luminous halo
        val haloRadius = bulbRadius * (if (isDark) 4.4f else 3.6f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    bulbColor.copy(alpha = (if (isDark) 0.52f else 0.42f) * brightness),
                    bulbColor.copy(alpha = 0.10f * brightness),
                    Color.Transparent
                ),
                center = bulbCenter,
                radius = haloRadius
            ),
            radius = haloRadius,
            center = bulbCenter
        )
        // Bulb glass body + specular white core
        drawCircle(
            color = bulbColor.copy(alpha = 0.78f + 0.22f * brightness),
            radius = bulbRadius,
            center = bulbCenter
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.75f * brightness),
            radius = bulbRadius * 0.42f,
            center = Offset(bulbCenter.x - bulbRadius * 0.2f, bulbCenter.y - bulbRadius * 0.22f)
        )
    }
}

private fun sagProfile(t: Float, bulbCount: Int): Float {
    // Smooth scalloped arches pinned at topOffsetPx (inside the status bar) draping gently downward
    val swagCount = if (bulbCount <= 6) 2f else 3f
    val local = (t * swagCount) % 1f
    return sin(local * PI.toFloat()).coerceAtLeast(0f)
}

private fun DrawScope.drawSnowOrb(
    center: Offset,
    radius: Float,
    alpha: Float,
    isDark: Boolean
) {
    if (!isDark) {
        // Subtle cool glacier rim ensures crisp visibility over light/paper surfaces
        drawCircle(
            color = Color(0xFF60A5FA).copy(alpha = alpha * 0.38f),
            radius = radius * 1.3f,
            center = center
        )
    }
    drawCircle(
        color = (if (isDark) NewYearFrost else Color.White).copy(alpha = alpha * 0.55f),
        radius = radius * 1.15f,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = alpha),
        radius = radius * 0.75f,
        center = center
    )
}

private fun DrawScope.drawSnowflakeCrystal(
    center: Offset,
    radius: Float,
    alpha: Float,
    rotationRad: Float,
    isDark: Boolean
) {
    val lineColor = if (isDark) {
        Color.White.copy(alpha = alpha * 0.92f)
    } else {
        Color(0xFF2563EB).copy(alpha = alpha * 0.62f)
    }
    val strokeW = (radius * 0.24f).coerceAtLeast(1.1f)
    for (arm in 0 until 3) {
        val angle = rotationRad + arm * (PI.toFloat() / 3f)
        val dx = cos(angle) * radius
        val dy = sin(angle) * radius
        drawLine(
            color = lineColor,
            start = Offset(center.x - dx, center.y - dy),
            end = Offset(center.x + dx, center.y + dy),
            strokeWidth = strokeW,
            cap = StrokeCap.Round
        )
    }
    drawCircle(
        color = Color.White.copy(alpha = alpha),
        radius = radius * 0.28f,
        center = center
    )
}
