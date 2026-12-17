package com.example

import androidx.compose.ui.graphics.Color
import com.example.i18n.AppLanguage
import com.example.ui.SettingsGuideCatalog
import com.example.ui.SettingsGuideCategory
import com.example.ui.SettingsSection
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.spec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeAndGuideTest {

    @Test
    fun `theme palettes have unique keys and round-trip via fromKey`() {
        val keys = AppThemePalette.entries.map { it.key }
        assertEquals(keys.size, keys.toSet().size)
        AppThemePalette.entries.forEach { palette ->
            assertEquals(palette, AppThemePalette.fromKey(palette.key))
            assertEquals(palette, AppThemePalette.fromKey(palette.key.uppercase()))
        }
        assertEquals(AppThemePalette.JADE, AppThemePalette.fromKey(null))
        assertEquals(AppThemePalette.JADE, AppThemePalette.fromKey("unknown_palette"))
    }

    @Test
    fun `amoled palette dark scheme uses true black surfaces and distinct primaries across themes`() {
        val amoledSpec = AppThemePalette.AMOLED.spec()
        assertEquals(Color.Black, amoledSpec.darkScheme.background)
        assertEquals(Color.Black, amoledSpec.darkScheme.surface)
        assertEquals(Color.Black, amoledSpec.darkScheme.surfaceContainerLowest)

        val lightPrimaries = AppThemePalette.entries.map { it.spec().lightScheme.primary }.toSet()
        val darkPrimaries = AppThemePalette.entries.map { it.spec().darkScheme.primary }.toSet()
        assertEquals(AppThemePalette.entries.size, lightPrimaries.size)
        assertEquals(AppThemePalette.entries.size, darkPrimaries.size)
        AppThemePalette.entries.forEach { palette ->
            val spec = palette.spec()
            assertNotEquals(spec.lightScheme.background, spec.darkScheme.background)
        }
    }

    @Test
    fun `settings guide covers all categories in RU and EN without blank fields`() {
        AppLanguage.entries.forEach { lang ->
            val entries = SettingsGuideCatalog.entries(lang)
            assertTrue("Expected guide entries for $lang", entries.size >= 15)
            assertEquals(entries.size, entries.map { it.id }.toSet().size)

            val coveredCategories = entries.map { it.category }.toSet()
            assertEquals(SettingsGuideCategory.entries.toSet(), coveredCategories)

            entries.forEach { entry ->
                assertFalse("Title blank for ${entry.id}", entry.title.isBlank())
                assertFalse("Summary blank for ${entry.id}", entry.summary.isBlank())
                assertFalse("Recommendation blank for ${entry.id}", entry.recommendation.isBlank())
                assertFalse("Default blank for ${entry.id}", entry.defaultValue.isBlank())
                assertNotEquals(SettingsSection.GUIDE, entry.targetSection)
                assertNotEquals(SettingsSection.MAIN, entry.targetSection)
            }
        }
    }

    @Test
    fun `liquid glass palette enables glass semantics and translucent containers`() {
        val glassSpec = AppThemePalette.LIQUID_GLASS.spec()
        assertTrue(glassSpec.lightSemantic.isLiquidGlass)
        assertFalse(glassSpec.lightSemantic.isDark)
        assertTrue(glassSpec.darkSemantic.isLiquidGlass)
        assertTrue(glassSpec.darkSemantic.isDark)

        assertTrue(glassSpec.lightScheme.surfaceContainerLow.alpha < 1f)
        assertTrue(glassSpec.darkScheme.surfaceContainerLow.alpha < 1f)
        assertTrue(glassSpec.lightScheme.surfaceContainerLowest.alpha < 1f)
        assertTrue(glassSpec.darkScheme.surfaceContainerLowest.alpha < 1f)

        AppThemePalette.entries
            .filter { it != AppThemePalette.LIQUID_GLASS }
            .forEach { other ->
                val spec = other.spec()
                assertFalse("${other.name} lightSemantic should not be liquid glass", spec.lightSemantic.isLiquidGlass)
                assertFalse("${other.name} darkSemantic should not be liquid glass", spec.darkSemantic.isLiquidGlass)
            }
    }

    @Test
    fun `settings guide search filters by category and keywords`() {
        val ru = SettingsGuideCatalog.entries(AppLanguage.RU)
        val en = SettingsGuideCatalog.entries(AppLanguage.EN)

        val ruAmoled = SettingsGuideCatalog.filter(ru, null, "amoled")
        assertEquals(1, ruAmoled.size)
        assertEquals(SettingsSection.APPEARANCE, ruAmoled.first().targetSection)

        val ruGlass = SettingsGuideCatalog.filter(ru, SettingsGuideCategory.APPEARANCE, "жидкое стекло")
        assertEquals(1, ruGlass.size)
        assertEquals("appearance_themes_lang", ruGlass.first().id)

        val ruRoot = SettingsGuideCatalog.filter(ru, SettingsGuideCategory.STEALTH, "root iptables")
        assertEquals(1, ruRoot.size)
        assertEquals("stealth_root_tools", ruRoot.first().id)

        val enStrategy = SettingsGuideCatalog.filter(en, SettingsGuideCategory.AUTO_SELECT, "download throughput")
        assertEquals(1, enStrategy.size)
        assertEquals("autoselect_strategy", enStrategy.first().id)

        val ruNewYear = SettingsGuideCatalog.filter(ru, SettingsGuideCategory.APPEARANCE, "новый год снег")
        assertEquals(1, ruNewYear.size)
        assertEquals("appearance_new_year", ruNewYear.first().id)

        val enNewYear = SettingsGuideCatalog.filter(en, SettingsGuideCategory.APPEARANCE, "new year snowfall")
        assertEquals(1, enNewYear.size)
        assertEquals("appearance_new_year", enNewYear.first().id)
    }

    @Test
    fun `new year layer composes orthogonally over every theme palette and defaults off`() {
        val defaultPrefs = com.example.data.LocalAppPrefs()
        assertFalse(defaultPrefs.newYearTheme)

        AppThemePalette.entries.forEach { palette ->
            val spec = palette.spec()
            val lightLayered = spec.lightSemantic.copy(isNewYear = true)
            val darkLayered = spec.darkSemantic.copy(isNewYear = true)

            assertTrue(lightLayered.isNewYear)
            assertTrue(darkLayered.isNewYear)
            assertEquals(palette == AppThemePalette.LIQUID_GLASS, lightLayered.isLiquidGlass)
            assertEquals(palette == AppThemePalette.LIQUID_GLASS, darkLayered.isLiquidGlass)
            assertFalse(lightLayered.isDark)
            assertTrue(darkLayered.isDark)
        }
    }

    @Test
    fun `all light and dark theme palettes preserve high text contrast`() {
        fun compositeOver(fg: Color, bg: Color): Color {
            val a = fg.alpha
            return Color(
                red = fg.red * a + bg.red * (1f - a),
                green = fg.green * a + bg.green * (1f - a),
                blue = fg.blue * a + bg.blue * (1f - a),
                alpha = 1f
            )
        }
        fun relLum(c: Color): Double {
            fun ch(v: Float): Double {
                val d = v.toDouble()
                return if (d <= 0.03928) d / 12.92 else Math.pow((d + 0.055) / 1.055, 2.4)
            }
            return 0.2126 * ch(c.red) + 0.7152 * ch(c.green) + 0.0722 * ch(c.blue)
        }
        fun contrast(fg: Color, bg: Color): Double {
            val opaqueBg = Color(bg.red, bg.green, bg.blue, 1f)
            val l1 = relLum(compositeOver(fg, opaqueBg))
            val l2 = relLum(opaqueBg)
            return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
        }

        AppThemePalette.entries.forEach { palette ->
            val spec = palette.spec()
            listOf(spec.lightScheme to "light", spec.darkScheme to "dark").forEach { (scheme, mode) ->
                val bg = Color(scheme.background.red, scheme.background.green, scheme.background.blue, 1f)
                val cardBg = compositeOver(scheme.surfaceContainerLow, bg)
                val primaryCtrBg = compositeOver(scheme.primaryContainer, cardBg)
                val secondaryCtrBg = compositeOver(scheme.secondaryContainer, cardBg)

                assertTrue("${palette.name} $mode onBackground contrast", contrast(scheme.onBackground, bg) >= 7.0)
                assertTrue("${palette.name} $mode onSurface vs surfaceContainerLow contrast", contrast(scheme.onSurface, cardBg) >= 7.0)
                assertTrue("${palette.name} $mode onSurfaceVariant vs surfaceContainerLow contrast", contrast(scheme.onSurfaceVariant, cardBg) >= 4.5)
                assertTrue("${palette.name} $mode onPrimaryContainer contrast", contrast(scheme.onPrimaryContainer, primaryCtrBg) >= 4.5)
                assertTrue("${palette.name} $mode onSecondaryContainer contrast", contrast(scheme.onSecondaryContainer, secondaryCtrBg) >= 4.5)
            }
        }
    }
}
