package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode

@Composable
fun ShieldAwayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    surfaceMode: SurfaceMode = if (darkTheme) SurfaceMode.PURE_BLACK_AMOLED else SurfaceMode.FROST_WHITE,
    colorPalette: AppColorPalette = if (dynamicColor) AppColorPalette.MATERIAL_YOU else AppColorPalette.DYNAMIC_ACCENT,
    isShieldActive: Boolean = false,
    glassBlurIntensity: Float = 0.72f,
    glassTintIntensity: Float = 0.50f,
    amoledAmbientGlow: Boolean = true,
    reducedMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val resolvedIsDark = when (surfaceMode) {
        SurfaceMode.PURE_BLACK_AMOLED -> true
        SurfaceMode.DEEP_SLATE_DARK -> true
        SurfaceMode.FROST_WHITE -> false
        SurfaceMode.SYSTEM_ADAPTIVE -> systemDark
    }

    val colorScheme = resolveColorScheme(
        context = context,
        palette = colorPalette,
        surfaceMode = surfaceMode,
        resolvedIsDark = resolvedIsDark,
        isShieldActive = isShieldActive,
    )

    val semanticColors = resolveSemanticColors(
        palette = colorPalette,
        isDark = resolvedIsDark,
    )

    val glassStyle = buildLiquidGlassStyle(
        colorScheme = colorScheme,
        surfaceMode = surfaceMode,
        colorPalette = colorPalette,
        resolvedIsDark = resolvedIsDark,
        blurIntensity = glassBlurIntensity,
        tintIntensity = glassTintIntensity,
        amoledAmbientGlow = amoledAmbientGlow,
        reducedMotion = reducedMotion,
        isShieldActive = isShieldActive,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !resolvedIsDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !resolvedIsDark
            }
        }
    }

    CompositionLocalProvider(
        LocalShieldSemanticColors provides semanticColors,
        LocalLiquidGlassStyle provides glassStyle,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = ExpressiveShapes,
            content = content,
        )
    }
}
