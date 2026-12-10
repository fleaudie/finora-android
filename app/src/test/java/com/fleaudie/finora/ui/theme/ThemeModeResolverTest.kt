package com.fleaudie.finora.ui.theme

import com.fleaudie.finora.core.model.ThemeMode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeResolverTest {
    @Test
    fun `system theme follows light system appearance`() {
        assertFalse(
            resolveDarkTheme(
                themeMode = ThemeMode.SYSTEM,
                isSystemDark = false,
            ),
        )
    }

    @Test
    fun `system theme follows dark system appearance`() {
        assertTrue(
            resolveDarkTheme(
                themeMode = ThemeMode.SYSTEM,
                isSystemDark = true,
            ),
        )
    }

    @Test
    fun `light theme remains light when system is light`() {
        assertFalse(
            resolveDarkTheme(
                themeMode = ThemeMode.LIGHT,
                isSystemDark = false,
            ),
        )
    }

    @Test
    fun `light theme overrides dark system appearance`() {
        assertFalse(
            resolveDarkTheme(
                themeMode = ThemeMode.LIGHT,
                isSystemDark = true,
            ),
        )
    }

    @Test
    fun `dark theme overrides light system appearance`() {
        assertTrue(
            resolveDarkTheme(
                themeMode = ThemeMode.DARK,
                isSystemDark = false,
            ),
        )
    }

    @Test
    fun `dark theme remains dark when system is dark`() {
        assertTrue(
            resolveDarkTheme(
                themeMode = ThemeMode.DARK,
                isSystemDark = true,
            ),
        )
    }
}
