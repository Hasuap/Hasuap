package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class AppThemePalette(val key: String) {
    JADE("jade"),
    AMOLED("amoled"),
    COBALT("cobalt"),
    AMBER("amber"),
    VIOLET("violet"),
    SAKURA("sakura");

    companion object {
        fun fromKey(raw: String?): AppThemePalette =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: JADE
    }
}

data class ThemePaletteSpec(
    val lightScheme: ColorScheme,
    val darkScheme: ColorScheme,
    val lightSemantic: SemanticColors,
    val darkSemantic: SemanticColors
)

internal val JadeLightColorScheme = lightColorScheme(
    primary = md_theme_light_primary,
    onPrimary = md_theme_light_onPrimary,
    primaryContainer = md_theme_light_primaryContainer,
    onPrimaryContainer = md_theme_light_onPrimaryContainer,
    secondary = md_theme_light_secondary,
    onSecondary = md_theme_light_onSecondary,
    secondaryContainer = md_theme_light_secondaryContainer,
    onSecondaryContainer = md_theme_light_onSecondaryContainer,
    tertiary = md_theme_light_tertiary,
    onTertiary = md_theme_light_onTertiary,
    tertiaryContainer = md_theme_light_tertiaryContainer,
    onTertiaryContainer = md_theme_light_onTertiaryContainer,
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = md_theme_light_background,
    onBackground = md_theme_light_onBackground,
    surface = md_theme_light_surface,
    onSurface = md_theme_light_onSurface,
    surfaceVariant = md_theme_light_surfaceVariant,
    onSurfaceVariant = md_theme_light_onSurfaceVariant,
    outline = md_theme_light_outline,
    outlineVariant = md_theme_light_outlineVariant,
    surfaceContainerLowest = md_theme_light_surfaceContainerLowest,
    surfaceContainerLow = md_theme_light_surfaceContainerLow,
    surfaceContainer = md_theme_light_surfaceContainer,
    surfaceContainerHigh = md_theme_light_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_light_surfaceContainerHighest
)

internal val JadeDarkColorScheme = darkColorScheme(
    primary = md_theme_dark_primary,
    onPrimary = md_theme_dark_onPrimary,
    primaryContainer = md_theme_dark_primaryContainer,
    onPrimaryContainer = md_theme_dark_onPrimaryContainer,
    secondary = md_theme_dark_secondary,
    onSecondary = md_theme_dark_onSecondary,
    secondaryContainer = md_theme_dark_secondaryContainer,
    onSecondaryContainer = md_theme_dark_onSecondaryContainer,
    tertiary = md_theme_dark_tertiary,
    onTertiary = md_theme_dark_onTertiary,
    tertiaryContainer = md_theme_dark_tertiaryContainer,
    onTertiaryContainer = md_theme_dark_onTertiaryContainer,
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = md_theme_dark_background,
    onBackground = md_theme_dark_onBackground,
    surface = md_theme_dark_surface,
    onSurface = md_theme_dark_onSurface,
    surfaceVariant = md_theme_dark_surfaceVariant,
    onSurfaceVariant = md_theme_dark_onSurfaceVariant,
    outline = md_theme_dark_outline,
    outlineVariant = md_theme_dark_outlineVariant,
    surfaceContainerLowest = md_theme_dark_surfaceContainerLowest,
    surfaceContainerLow = md_theme_dark_surfaceContainerLow,
    surfaceContainer = md_theme_dark_surfaceContainer,
    surfaceContainerHigh = md_theme_dark_surfaceContainerHigh,
    surfaceContainerHighest = md_theme_dark_surfaceContainerHighest
)

private val AmoledLightColorScheme = lightColorScheme(
    primary = Color(0xFF0061A4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD1E4FF),
    onPrimaryContainer = Color(0xFF001D36),
    secondary = Color(0xFF0B6B5A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFA2F2DC),
    onSecondaryContainer = Color(0xFF00201A),
    tertiary = Color(0xFF4F5A92),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDDE1FF),
    onTertiaryContainer = Color(0xFF09164B),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFF4F7FB),
    onBackground = Color(0xFF151C24),
    surface = Color(0xFFF4F7FB),
    onSurface = Color(0xFF151C24),
    surfaceVariant = Color(0xFFDDE3EE),
    onSurfaceVariant = Color(0xFF414853),
    outline = Color(0xFF717884),
    outlineVariant = Color(0xFFC1C7D4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF2F8),
    surfaceContainer = Color(0xFFE7ECF4),
    surfaceContainerHigh = Color(0xFFE0E6EF),
    surfaceContainerHighest = Color(0xFFD9E0EA)
)

private val AmoledDarkColorScheme = darkColorScheme(
    primary = Color(0xFF5EC2FF),
    onPrimary = Color(0xFF00324E),
    primaryContainer = Color(0xFF00496F),
    onPrimaryContainer = Color(0xFFCDE9FF),
    secondary = Color(0xFF5CE1B8),
    onSecondary = Color(0xFF00382B),
    secondaryContainer = Color(0xFF00513F),
    onSecondaryContainer = Color(0xFFB5F8DF),
    tertiary = Color(0xFFAAB8FF),
    onTertiary = Color(0xFF162463),
    tertiaryContainer = Color(0xFF2D3C7C),
    onTertiaryContainer = Color(0xFFDDE1FF),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF000000),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF000000),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF1E242E),
    onSurfaceVariant = Color(0xFFBAC2CF),
    outline = Color(0xFF7C8594),
    outlineVariant = Color(0xFF262D38),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF090C11),
    surfaceContainer = Color(0xFF10151C),
    surfaceContainerHigh = Color(0xFF171E28),
    surfaceContainerHighest = Color(0xFF1F2835)
)

private val CobaltLightColorScheme = lightColorScheme(
    primary = Color(0xFF1D5CD6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD9E2FF),
    onPrimaryContainer = Color(0xFF001849),
    secondary = Color(0xFF3E5F8A),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD3E4FF),
    onSecondaryContainer = Color(0xFF001C3A),
    tertiary = Color(0xFF0E7490),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCFFAFE),
    onTertiaryContainer = Color(0xFF002029),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFF3F6FD),
    onBackground = Color(0xFF171B26),
    surface = Color(0xFFF3F6FD),
    onSurface = Color(0xFF171B26),
    surfaceVariant = Color(0xFFDFE3F0),
    onSurfaceVariant = Color(0xFF434756),
    outline = Color(0xFF737788),
    outlineVariant = Color(0xFFC3C7D8),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEDF1FA),
    surfaceContainer = Color(0xFFE6EBF6),
    surfaceContainerHigh = Color(0xFFDFE5F2),
    surfaceContainerHighest = Color(0xFFD8DFEE)
)

private val CobaltDarkColorScheme = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF002C71),
    primaryContainer = Color(0xFF00419F),
    onPrimaryContainer = Color(0xFFD9E2FF),
    secondary = Color(0xFFA7C8FF),
    onSecondary = Color(0xFF08315A),
    secondaryContainer = Color(0xFF244771),
    onSecondaryContainer = Color(0xFFD3E4FF),
    tertiary = Color(0xFF67D4EE),
    onTertiary = Color(0xFF003642),
    tertiaryContainer = Color(0xFF004E5F),
    onTertiaryContainer = Color(0xFFCFFAFE),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF0C121D),
    onBackground = Color(0xFFE2E6F2),
    surface = Color(0xFF0C121D),
    onSurface = Color(0xFFE2E6F2),
    surfaceVariant = Color(0xFF394256),
    onSurfaceVariant = Color(0xFFC0C6D9),
    outline = Color(0xFF8990A4),
    outlineVariant = Color(0xFF394256),
    surfaceContainerLowest = Color(0xFF070B13),
    surfaceContainerLow = Color(0xFF121927),
    surfaceContainer = Color(0xFF172031),
    surfaceContainerHigh = Color(0xFF202A3E),
    surfaceContainerHighest = Color(0xFF2A354D)
)

private val AmberLightColorScheme = lightColorScheme(
    primary = Color(0xFFB45E08),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDFC2),
    onPrimaryContainer = Color(0xFF371800),
    secondary = Color(0xFF7B5733),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDCBE),
    onSecondaryContainer = Color(0xFF2D1600),
    tertiary = Color(0xFF5B6329),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDFE8A0),
    onTertiaryContainer = Color(0xFF191E00),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFFDF7F1),
    onBackground = Color(0xFF221A13),
    surface = Color(0xFFFDF7F1),
    onSurface = Color(0xFF221A13),
    surfaceVariant = Color(0xFFF1E0D1),
    onSurfaceVariant = Color(0xFF51443A),
    outline = Color(0xFF837468),
    outlineVariant = Color(0xFFD5C4B6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F0E8),
    surfaceContainer = Color(0xFFF2EAE0),
    surfaceContainerHigh = Color(0xFFECE2D8),
    surfaceContainerHighest = Color(0xFFE6DCD0)
)

private val AmberDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFBA5A),
    onPrimary = Color(0xFF4A2500),
    primaryContainer = Color(0xFF6A3800),
    onPrimaryContainer = Color(0xFFFFDFC2),
    secondary = Color(0xFFECBE91),
    onSecondary = Color(0xFF472A0B),
    secondaryContainer = Color(0xFF60401F),
    onSecondaryContainer = Color(0xFFFFDCBE),
    tertiary = Color(0xFFC3CC87),
    onTertiary = Color(0xFF2D3300),
    tertiaryContainer = Color(0xFF434B14),
    onTertiaryContainer = Color(0xFFDFE8A0),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF16110B),
    onBackground = Color(0xFFEFE0D4),
    surface = Color(0xFF16110B),
    onSurface = Color(0xFFEFE0D4),
    surfaceVariant = Color(0xFF51443A),
    onSurfaceVariant = Color(0xFFD5C4B6),
    outline = Color(0xFF9E8E81),
    outlineVariant = Color(0xFF51443A),
    surfaceContainerLowest = Color(0xFF100C07),
    surfaceContainerLow = Color(0xFF1E1710),
    surfaceContainer = Color(0xFF241C14),
    surfaceContainerHigh = Color(0xFF2F251C),
    surfaceContainerHighest = Color(0xFF3A2F24)
)

private val VioletLightColorScheme = lightColorScheme(
    primary = Color(0xFF6B3FD4),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF22005D),
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8DEF8),
    onSecondaryContainer = Color(0xFF1E192B),
    tertiary = Color(0xFF006A6A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF6FF7F7),
    onTertiaryContainer = Color(0xFF002020),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFF7F4FC),
    onBackground = Color(0xFF1C1B22),
    surface = Color(0xFFF7F4FC),
    onSurface = Color(0xFF1C1B22),
    surfaceVariant = Color(0xFFE7E0EE),
    onSurfaceVariant = Color(0xFF49454F),
    outline = Color(0xFF7A757F),
    outlineVariant = Color(0xFFCAC4D0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1ECF8),
    surfaceContainer = Color(0xFFEBE5F3),
    surfaceContainerHigh = Color(0xFFE5DFEE),
    surfaceContainerHighest = Color(0xFFDFD8E8)
)

private val VioletDarkColorScheme = darkColorScheme(
    primary = Color(0xFFCEBDFF),
    onPrimary = Color(0xFF380C93),
    primaryContainer = Color(0xFF5124B8),
    onPrimaryContainer = Color(0xFFE9DDFF),
    secondary = Color(0xFFCBC2DB),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFF4CDADA),
    onTertiary = Color(0xFF003737),
    tertiaryContainer = Color(0xFF004F4F),
    onTertiaryContainer = Color(0xFF6FF7F7),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF120E1B),
    onBackground = Color(0xFFE6E1ED),
    surface = Color(0xFF120E1B),
    onSurface = Color(0xFFE6E1ED),
    surfaceVariant = Color(0xFF494456),
    onSurfaceVariant = Color(0xFFCBC3D6),
    outline = Color(0xFF948DA0),
    outlineVariant = Color(0xFF494456),
    surfaceContainerLowest = Color(0xFF0C0913),
    surfaceContainerLow = Color(0xFF1A1426),
    surfaceContainer = Color(0xFF201A2E),
    surfaceContainerHigh = Color(0xFF2B233B),
    surfaceContainerHighest = Color(0xFF362D48)
)

private val SakuraLightColorScheme = lightColorScheme(
    primary = Color(0xFFB4285A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFD9E3),
    onPrimaryContainer = Color(0xFF3E001A),
    secondary = Color(0xFF755660),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFD9E3),
    onSecondaryContainer = Color(0xFF2B151D),
    tertiary = Color(0xFF7B5633),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF2C1600),
    error = md_theme_light_error,
    onError = md_theme_light_onError,
    errorContainer = md_theme_light_errorContainer,
    onErrorContainer = md_theme_light_onErrorContainer,
    background = Color(0xFFFDF5F7),
    onBackground = Color(0xFF22191C),
    surface = Color(0xFFFDF5F7),
    onSurface = Color(0xFF22191C),
    surfaceVariant = Color(0xFFF2DDE2),
    onSurfaceVariant = Color(0xFF514347),
    outline = Color(0xFF837377),
    outlineVariant = Color(0xFFD6C2C7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8EDF0),
    surfaceContainer = Color(0xFFF3E7EA),
    surfaceContainerHigh = Color(0xFFEDE0E4),
    surfaceContainerHighest = Color(0xFFE7DADD)
)

private val SakuraDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF9EC0),
    onPrimary = Color(0xFF63002B),
    primaryContainer = Color(0xFF8E0F42),
    onPrimaryContainer = Color(0xFFFFD9E3),
    secondary = Color(0xFFE4BDC8),
    onSecondary = Color(0xFF422932),
    secondaryContainer = Color(0xFF5B3F48),
    onSecondaryContainer = Color(0xFFFFD9E3),
    tertiary = Color(0xFFECBE91),
    onTertiary = Color(0xFF462A0A),
    tertiaryContainer = Color(0xFF60401E),
    onTertiaryContainer = Color(0xFFFFDCBE),
    error = md_theme_dark_error,
    onError = md_theme_dark_onError,
    errorContainer = md_theme_dark_errorContainer,
    onErrorContainer = md_theme_dark_onErrorContainer,
    background = Color(0xFF190E13),
    onBackground = Color(0xFFEFDFE3),
    surface = Color(0xFF190E13),
    onSurface = Color(0xFFEFDFE3),
    surfaceVariant = Color(0xFF514347),
    onSurfaceVariant = Color(0xFFD6C2C7),
    outline = Color(0xFF9F8C91),
    outlineVariant = Color(0xFF514347),
    surfaceContainerLowest = Color(0xFF12090D),
    surfaceContainerLow = Color(0xFF22151B),
    surfaceContainer = Color(0xFF281A21),
    surfaceContainerHigh = Color(0xFF33232B),
    surfaceContainerHighest = Color(0xFF3E2D36)
)

private val DefaultLightSemantic = SemanticColors(PingFastLight, PingMediumLight, PingSlowLight, false)
private val DefaultDarkSemantic = SemanticColors(PingFastDark, PingMediumDark, PingSlowDark, true)

fun AppThemePalette.spec(): ThemePaletteSpec = when (this) {
    AppThemePalette.JADE -> ThemePaletteSpec(
        lightScheme = JadeLightColorScheme,
        darkScheme = JadeDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = DefaultDarkSemantic
    )
    AppThemePalette.AMOLED -> ThemePaletteSpec(
        lightScheme = AmoledLightColorScheme,
        darkScheme = AmoledDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = SemanticColors(Color(0xFF5CE1B8), PingMediumDark, PingSlowDark, true)
    )
    AppThemePalette.COBALT -> ThemePaletteSpec(
        lightScheme = CobaltLightColorScheme,
        darkScheme = CobaltDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = DefaultDarkSemantic
    )
    AppThemePalette.AMBER -> ThemePaletteSpec(
        lightScheme = AmberLightColorScheme,
        darkScheme = AmberDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = DefaultDarkSemantic
    )
    AppThemePalette.VIOLET -> ThemePaletteSpec(
        lightScheme = VioletLightColorScheme,
        darkScheme = VioletDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = DefaultDarkSemantic
    )
    AppThemePalette.SAKURA -> ThemePaletteSpec(
        lightScheme = SakuraLightColorScheme,
        darkScheme = SakuraDarkColorScheme,
        lightSemantic = DefaultLightSemantic,
        darkSemantic = DefaultDarkSemantic
    )
}
