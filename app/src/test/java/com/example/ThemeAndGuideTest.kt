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
    fun `settings guide search filters by category and keywords`() {
        val ru = SettingsGuideCatalog.entries(AppLanguage.RU)
        val en = SettingsGuideCatalog.entries(AppLanguage.EN)

        val ruAmoled = SettingsGuideCatalog.filter(ru, null, "amoled")
        assertEquals(1, ruAmoled.size)
        assertEquals(SettingsSection.APPEARANCE, ruAmoled.first().targetSection)

        val ruRoot = SettingsGuideCatalog.filter(ru, SettingsGuideCategory.STEALTH, "root iptables")
        assertEquals(1, ruRoot.size)
        assertEquals("stealth_root_tools", ruRoot.first().id)

        val enStrategy = SettingsGuideCatalog.filter(en, SettingsGuideCategory.AUTO_SELECT, "download throughput")
        assertEquals(1, enStrategy.size)
        assertEquals("autoselect_strategy", enStrategy.first().id)
    }
}
