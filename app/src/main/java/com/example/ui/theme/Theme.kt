package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(raw: String?): ThemeMode =
            entries.firstOrNull { it.key == raw } ?: SYSTEM
    }
}

@Immutable
data class SemanticColors(
    val pingFast: Color,
    val pingMedium: Color,
    val pingSlow: Color,
    val isDark: Boolean,
    val isLiquidGlass: Boolean = false,
    val isNewYear: Boolean = false
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(PingFastLight, PingMediumLight, PingSlowLight, false, false, false)
}

val HasuapShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HasuapTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    themePalette: AppThemePalette = AppThemePalette.JADE,
    dynamicColor: Boolean = true,
    newYearTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val paletteSpec = themePalette.spec()
    val context = LocalContext.current
    val useDynamic = dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic -> {
            runCatching {
                if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }.getOrElse {
                if (useDark) paletteSpec.darkScheme else paletteSpec.lightScheme
            }
        }
        useDark -> paletteSpec.darkScheme
        else -> paletteSpec.lightScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        LaunchedEffect(view, useDark) {
            val window = (view.context as? Activity)?.window ?: return@LaunchedEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            val wantLight = !useDark
            if (insetsController.isAppearanceLightStatusBars != wantLight) {
                insetsController.isAppearanceLightStatusBars = wantLight
            }
            if (insetsController.isAppearanceLightNavigationBars != wantLight) {
                insetsController.isAppearanceLightNavigationBars = wantLight
            }
        }
    }

    val baseSemantic = if (useDark) paletteSpec.darkSemantic else paletteSpec.lightSemantic
    val semantic = baseSemantic.copy(
        isLiquidGlass = baseSemantic.isLiquidGlass && !useDynamic,
        isNewYear = newYearTheme
    )

    CompositionLocalProvider(LocalSemanticColors provides semantic) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HasuapTypography,
            shapes = HasuapShapes
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                content = content
            )
        }
    }
}
