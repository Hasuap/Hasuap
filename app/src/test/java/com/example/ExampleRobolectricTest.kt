package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.PreferencesRepository
import com.example.i18n.AppLanguage
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Hasuap", appName)
  }

  @Test
  fun `setup wizard completion and theme preferences persist via DataStore`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val repo = PreferencesRepository(context)

    val initial = repo.prefs.first()
    assertFalse(initial.setupCompleted)

    repo.setLanguage(AppLanguage.EN)
    repo.setThemeMode(ThemeMode.DARK)
    repo.setThemePalette(AppThemePalette.LIQUID_GLASS)
    repo.setNewYearTheme(true)
    repo.setSetupCompleted(true)

    val updated = repo.prefs.first()
    assertTrue(updated.setupCompleted)
    assertEquals(AppLanguage.EN, updated.language)
    assertEquals(ThemeMode.DARK, updated.themeMode)
    assertEquals(AppThemePalette.LIQUID_GLASS, updated.themePalette)
    assertTrue(updated.newYearTheme)

    repo.setSetupCompleted(false)
    assertFalse(repo.prefs.first().setupCompleted)
  }
}
