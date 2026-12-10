package com.fleaudie.finora.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class ApplicationSettingsTest {
    @Test
    fun `default settings use system theme`() {
        val settings = ApplicationSettings()

        assertEquals(ThemeMode.SYSTEM, settings.themeMode)
    }

    @Test
    fun `settings support light theme`() {
        val settings = ApplicationSettings(themeMode = ThemeMode.LIGHT)

        assertEquals(ThemeMode.LIGHT, settings.themeMode)
    }

    @Test
    fun `settings support dark theme`() {
        val settings = ApplicationSettings(themeMode = ThemeMode.DARK)

        assertEquals(ThemeMode.DARK, settings.themeMode)
    }
}
