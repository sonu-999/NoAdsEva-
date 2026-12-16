package com.example

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode
import com.example.ui.theme.buildLiquidGlassStyle
import com.example.ui.theme.resolveSemanticColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePalettesTest {

    @Test
    fun `semantic colors resolve for all open source palettes`() {
        for (palette in AppColorPalette.entries) {
            val dark = resolveSemanticColors(palette = palette, isDark = true)
            val light = resolveSemanticColors(palette = palette, isDark = false)
            assertTrue(dark.protectedAccent != Color.Unspecified)
            assertTrue(light.blockedAccent != Color.Unspecified)
        }
    }

    @Test
    fun `liquid glass style reflects amoled and reduced motion flags`() {
        val base = darkColorScheme()
        val amoledStyle = buildLiquidGlassStyle(
            colorScheme = base,
            surfaceMode = SurfaceMode.PURE_BLACK_AMOLED,
            colorPalette = AppColorPalette.CATPPUCCIN,
            resolvedIsDark = true,
            blurIntensity = 0.8f,
            tintIntensity = 0.6f,
            amoledAmbientGlow = true,
            reducedMotion = false,
            isShieldActive = true,
        )
        assertTrue(amoledStyle.isAmoled)
        assertTrue(amoledStyle.amoledAmbientGlow)
        assertFalse(amoledStyle.reducedMotion)
        assertEquals(0.8f, amoledStyle.blurIntensity, 0.001f)
        assertEquals(0.6f, amoledStyle.tintIntensity, 0.001f)

        val perfStyle = buildLiquidGlassStyle(
            colorScheme = base,
            surfaceMode = SurfaceMode.FROST_WHITE,
            colorPalette = AppColorPalette.NORD,
            resolvedIsDark = false,
            blurIntensity = 1.5f,
            tintIntensity = -0.5f,
            amoledAmbientGlow = false,
            reducedMotion = true,
            isShieldActive = false,
        )
        assertFalse(perfStyle.isAmoled)
        assertTrue(perfStyle.reducedMotion)
        assertEquals(1.0f, perfStyle.blurIntensity, 0.001f)
        assertEquals(0.0f, perfStyle.tintIntensity, 0.001f)
    }
}
