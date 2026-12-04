package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Expressive Fallback Palette (Emerald Shield & Teal)
val LightPrimary = Color(0xFF006B58)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightPrimaryContainer = Color(0xFF79F8D8)
val LightOnPrimaryContainer = Color(0xFF002019)
val LightSecondary = Color(0xFF4A635C)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightSecondaryContainer = Color(0xFFCDE8DF)
val LightOnSecondaryContainer = Color(0xFF07201A)
val LightTertiary = Color(0xFF426278)
val LightOnTertiary = Color(0xFFFFFFFF)
val LightTertiaryContainer = Color(0xFFC7E7FF)
val LightOnTertiaryContainer = Color(0xFF001E2E)
val LightError = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF410002)
val LightBackground = Color(0xFFF5FBF7)
val LightOnBackground = Color(0xFF171D1B)
val LightSurface = Color(0xFFF5FBF7)
val LightOnSurface = Color(0xFF171D1B)
val LightSurfaceVariant = Color(0xFFDBE5DF)
val LightOnSurfaceVariant = Color(0xFF3F4945)
val LightOutline = Color(0xFF6F7975)
val LightOutlineVariant = Color(0xFFBFC9C3)
val LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val LightSurfaceContainerLow = Color(0xFFEFF5F1)
val LightSurfaceContainer = Color(0xFFE9EFEB)
val LightSurfaceContainerHigh = Color(0xFFE3EAE5)
val LightSurfaceContainerHighest = Color(0xFFDDE4E0)

// Dark Expressive Fallback Palette
val DarkPrimary = Color(0xFF5ADBBC)
val DarkOnPrimary = Color(0xFF00382D)
val DarkPrimaryContainer = Color(0xFF005142)
val DarkOnPrimaryContainer = Color(0xFF79F8D8)
val DarkSecondary = Color(0xFFB1CCC3)
val DarkOnSecondary = Color(0xFF1D352E)
val DarkSecondaryContainer = Color(0xFF334B45)
val DarkOnSecondaryContainer = Color(0xFFCDE8DF)
val DarkTertiary = Color(0xFFA9CBE4)
val DarkOnTertiary = Color(0xFF0F3447)
val DarkTertiaryContainer = Color(0xFF294A5F)
val DarkOnTertiaryContainer = Color(0xFFC7E7FF)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000A)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkBackground = Color(0xFF0E1513)
val DarkOnBackground = Color(0xFFDDE4E0)
val DarkSurface = Color(0xFF0E1513)
val DarkOnSurface = Color(0xFFDDE4E0)
val DarkSurfaceVariant = Color(0xFF3F4945)
val DarkOnSurfaceVariant = Color(0xFFBFC9C3)
val DarkOutline = Color(0xFF89938E)
val DarkOutlineVariant = Color(0xFF3F4945)
val DarkSurfaceContainerLowest = Color(0xFF090F0E)
val DarkSurfaceContainerLow = Color(0xFF171D1B)
val DarkSurfaceContainer = Color(0xFF1B211F)
val DarkSurfaceContainerHigh = Color(0xFF252B29)
val DarkSurfaceContainerHighest = Color(0xFF303634)

@Immutable
data class ShieldSemanticColors(
    val protectedAccent: Color,
    val protectedContainer: Color,
    val blockedAccent: Color,
    val blockedContainer: Color,
    val trackerAccent: Color,
    val trackerContainer: Color,
    val socialAccent: Color,
    val malwareAccent: Color,
    val telemetryAccent: Color,
    val allowedAccent: Color,
)

val LightShieldSemanticColors = ShieldSemanticColors(
    protectedAccent = Color(0xFF00875A),
    protectedContainer = Color(0xFFD3F9E6),
    blockedAccent = Color(0xFFD93848),
    blockedContainer = Color(0xFFFFE1E4),
    trackerAccent = Color(0xFFD97706),
    trackerContainer = Color(0xFFFEF3C7),
    socialAccent = Color(0xFF7C3AED),
    malwareAccent = Color(0xFFDC2626),
    telemetryAccent = Color(0xFF0284C7),
    allowedAccent = Color(0xFF0D9488),
)

val DarkShieldSemanticColors = ShieldSemanticColors(
    protectedAccent = Color(0xFF4ADE80),
    protectedContainer = Color(0xFF0F3D2A),
    blockedAccent = Color(0xFFFF6B7A),
    blockedContainer = Color(0xFF4C141C),
    trackerAccent = Color(0xFFFBBF24),
    trackerContainer = Color(0xFF452A08),
    socialAccent = Color(0xFFA78BFA),
    malwareAccent = Color(0xFFF87171),
    telemetryAccent = Color(0xFF38BDF8),
    allowedAccent = Color(0xFF2DD4BF),
)

val LocalShieldSemanticColors = staticCompositionLocalOf { LightShieldSemanticColors }
