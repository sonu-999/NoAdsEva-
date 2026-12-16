package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode

@Immutable
data class LiquidGlassStyle(
    val surfaceMode: SurfaceMode = SurfaceMode.PURE_BLACK_AMOLED,
    val colorPalette: AppColorPalette = AppColorPalette.DYNAMIC_ACCENT,
    val resolvedIsDark: Boolean = true,
    val isAmoled: Boolean = true,
    val blurIntensity: Float = 0.72f,
    val tintIntensity: Float = 0.50f,
    val amoledAmbientGlow: Boolean = true,
    val reducedMotion: Boolean = false,
    val isShieldActive: Boolean = false,
    val glassFillBase: Color = Color(0xFF10131C),
    val glassFillElevated: Color = Color(0xFF161A26),
    val specularTopLeft: Color = Color.White.copy(alpha = 0.24f),
    val specularMid: Color = Color.White.copy(alpha = 0.09f),
    val specularBottomRight: Color = Color.White.copy(alpha = 0.03f),
    val ambientGlowPrimary: Color = Color(0xFF34E89E),
    val ambientGlowSecondary: Color = Color(0xFF56D8E8),
    val subtleDividerBorder: Color = Color.White.copy(alpha = 0.08f),
)

val LocalLiquidGlassStyle = staticCompositionLocalOf { LiquidGlassStyle() }

fun buildLiquidGlassStyle(
    colorScheme: ColorScheme,
    surfaceMode: SurfaceMode,
    colorPalette: AppColorPalette,
    resolvedIsDark: Boolean,
    blurIntensity: Float,
    tintIntensity: Float,
    amoledAmbientGlow: Boolean,
    reducedMotion: Boolean,
    isShieldActive: Boolean,
): LiquidGlassStyle {
    val isAmoled = surfaceMode == SurfaceMode.PURE_BLACK_AMOLED

    val glassFillBase = when {
        isAmoled -> Color(0xFF0D0F16)
        resolvedIsDark -> colorScheme.surfaceContainerHigh
        else -> Color(0xFFFFFFFF)
    }

    val glassFillElevated = when {
        isAmoled -> Color(0xFF141824)
        resolvedIsDark -> colorScheme.surfaceContainerHighest
        else -> Color(0xFFFFFFFF)
    }

    val specularTopLeft = when {
        isAmoled -> Color.White.copy(alpha = 0.24f)
        resolvedIsDark -> Color.White.copy(alpha = 0.22f)
        else -> Color.White.copy(alpha = 0.92f)
    }

    val specularMid = when {
        isAmoled -> colorScheme.primary.copy(alpha = 0.16f)
        resolvedIsDark -> colorScheme.primary.copy(alpha = 0.14f)
        else -> colorScheme.primary.copy(alpha = 0.16f)
    }

    val specularBottomRight = when {
        isAmoled -> Color.White.copy(alpha = 0.04f)
        resolvedIsDark -> Color.White.copy(alpha = 0.05f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.35f)
    }

    val subtleDividerBorder = when {
        isAmoled -> Color.White.copy(alpha = 0.09f)
        resolvedIsDark -> Color.White.copy(alpha = 0.08f)
        else -> colorScheme.outlineVariant.copy(alpha = 0.42f)
    }

    return LiquidGlassStyle(
        surfaceMode = surfaceMode,
        colorPalette = colorPalette,
        resolvedIsDark = resolvedIsDark,
        isAmoled = isAmoled,
        blurIntensity = blurIntensity.coerceIn(0f, 1f),
        tintIntensity = tintIntensity.coerceIn(0f, 1f),
        amoledAmbientGlow = amoledAmbientGlow,
        reducedMotion = reducedMotion,
        isShieldActive = isShieldActive,
        glassFillBase = glassFillBase,
        glassFillElevated = glassFillElevated,
        specularTopLeft = specularTopLeft,
        specularMid = specularMid,
        specularBottomRight = specularBottomRight,
        ambientGlowPrimary = colorScheme.primary,
        ambientGlowSecondary = colorScheme.secondary,
        subtleDividerBorder = subtleDividerBorder,
    )
}
