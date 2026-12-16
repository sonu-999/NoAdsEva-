package com.example.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode

data class PalettePreviewInfo(
    val palette: AppColorPalette,
    val primarySwatch: Color,
    val secondarySwatch: Color,
    val tertiarySwatch: Color,
    val surfaceSwatch: Color,
)

private fun appAccentScheme(isDark: Boolean, isShieldActive: Boolean): ColorScheme {
    return if (isDark) {
        if (isShieldActive) {
            darkColorScheme(
                primary = Color(0xFF34E89E),
                onPrimary = Color(0xFF002416),
                primaryContainer = Color(0xFF073B28),
                onPrimaryContainer = Color(0xFFA6FBD2),
                secondary = Color(0xFF56D8E8),
                onSecondary = Color(0xFF002328),
                secondaryContainer = Color(0xFF0C3640),
                onSecondaryContainer = Color(0xFFB3F2FA),
                tertiary = Color(0xFF8FB8FF),
                onTertiary = Color(0xFF062148),
                tertiaryContainer = Color(0xFF15325B),
                onTertiaryContainer = Color(0xFFD6E4FF),
                error = Color(0xFFFF6B7A),
                onError = Color(0xFF42000B),
                errorContainer = Color(0xFF5C111E),
                onErrorContainer = Color(0xFFFFDADF),
                background = Color(0xFF0B1117),
                onBackground = Color(0xFFEAF2F8),
                surface = Color(0xFF0B1117),
                onSurface = Color(0xFFEAF2F8),
                surfaceVariant = Color(0xFF23303D),
                onSurfaceVariant = Color(0xFFAAB8C5),
                outline = Color(0xFF6B7B8A),
                outlineVariant = Color(0xFF23303D),
                surfaceContainerLowest = Color(0xFF070B10),
                surfaceContainerLow = Color(0xFF101822),
                surfaceContainer = Color(0xFF151F2B),
                surfaceContainerHigh = Color(0xFF1D2836),
                surfaceContainerHighest = Color(0xFF253243),
            )
        } else {
            darkColorScheme(
                primary = Color(0xFF66C7FF),
                onPrimary = Color(0xFF002337),
                primaryContainer = Color(0xFF0D3550),
                onPrimaryContainer = Color(0xFFC9EAFF),
                secondary = Color(0xFF7BE3CF),
                onSecondary = Color(0xFF002620),
                secondaryContainer = Color(0xFF123934),
                onSecondaryContainer = Color(0xFFB9F6EA),
                tertiary = Color(0xFFAAB2FF),
                onTertiary = Color(0xFF161D59),
                tertiaryContainer = Color(0xFF262E6B),
                onTertiaryContainer = Color(0xFFE0E2FF),
                error = Color(0xFFFF7A88),
                onError = Color(0xFF42000D),
                errorContainer = Color(0xFF5A1420),
                onErrorContainer = Color(0xFFFFDADF),
                background = Color(0xFF0C1118),
                onBackground = Color(0xFFE8EFF7),
                surface = Color(0xFF0C1118),
                onSurface = Color(0xFFE8EFF7),
                surfaceVariant = Color(0xFF25303F),
                onSurfaceVariant = Color(0xFFA7B5C6),
                outline = Color(0xFF6B798B),
                outlineVariant = Color(0xFF25303F),
                surfaceContainerLowest = Color(0xFF070B11),
                surfaceContainerLow = Color(0xFF111824),
                surfaceContainer = Color(0xFF17202F),
                surfaceContainerHigh = Color(0xFF1E293B),
                surfaceContainerHighest = Color(0xFF27344A),
            )
        }
    } else {
        if (isShieldActive) {
            lightColorScheme(
                primary = Color(0xFF007B55),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFC2FBE0),
                onPrimaryContainer = Color(0xFF002114),
                secondary = Color(0xFF006D7E),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFC2F0F8),
                onSecondaryContainer = Color(0xFF002026),
                tertiary = Color(0xFF2F5CA8),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFD9E6FF),
                onTertiaryContainer = Color(0xFF061B42),
                error = Color(0xFFC62839),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFFFDAD9),
                onErrorContainer = Color(0xFF410006),
                background = Color(0xFFF6FAFD),
                onBackground = Color(0xFF121A22),
                surface = Color(0xFFF6FAFD),
                onSurface = Color(0xFF121A22),
                surfaceVariant = Color(0xFFDEE7F0),
                onSurfaceVariant = Color(0xFF455362),
                outline = Color(0xFF728191),
                outlineVariant = Color(0xFFC7D3DF),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF0F6FB),
                surfaceContainer = Color(0xFFE9F0F7),
                surfaceContainerHigh = Color(0xFFE1EAF3),
                surfaceContainerHighest = Color(0xFFD8E3EE),
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0B69A3),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFCBE8FF),
                onPrimaryContainer = Color(0xFF001E33),
                secondary = Color(0xFF137368),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFC6F4EC),
                onSecondaryContainer = Color(0xFF00201C),
                tertiary = Color(0xFF4D58B8),
                onTertiary = Color(0xFFFFFFFF),
                tertiaryContainer = Color(0xFFE0E3FF),
                onTertiaryContainer = Color(0xFF0F164E),
                error = Color(0xFFC62839),
                onError = Color(0xFFFFFFFF),
                errorContainer = Color(0xFFFFDAD9),
                onErrorContainer = Color(0xFF410006),
                background = Color(0xFFF6F9FC),
                onBackground = Color(0xFF131A24),
                surface = Color(0xFFF6F9FC),
                onSurface = Color(0xFF131A24),
                surfaceVariant = Color(0xFFE0E8F2),
                onSurfaceVariant = Color(0xFF475464),
                outline = Color(0xFF748192),
                outlineVariant = Color(0xFFC8D3E0),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF1F5FA),
                surfaceContainer = Color(0xFFEAF0F6),
                surfaceContainerHigh = Color(0xFFE2E9F2),
                surfaceContainerHighest = Color(0xFFD9E2EE),
            )
        }
    }
}

private val CatppuccinDarkScheme = darkColorScheme(
    primary = Color(0xFFCBA6F7),
    onPrimary = Color(0xFF231338),
    primaryContainer = Color(0xFF3B285A),
    onPrimaryContainer = Color(0xFFEEDDFF),
    secondary = Color(0xFF94E2D5),
    onSecondary = Color(0xFF0B2924),
    secondaryContainer = Color(0xFF1C3E3A),
    onSecondaryContainer = Color(0xFFC8F7EE),
    tertiary = Color(0xFF89B4FA),
    onTertiary = Color(0xFF0E2142),
    tertiaryContainer = Color(0xFF20365F),
    onTertiaryContainer = Color(0xFFD6E5FF),
    error = Color(0xFFF38BA8),
    onError = Color(0xFF3E0E1D),
    errorContainer = Color(0xFF5A1D30),
    onErrorContainer = Color(0xFFFFD9E3),
    background = Color(0xFF181825),
    onBackground = Color(0xFFCDD6F4),
    surface = Color(0xFF181825),
    onSurface = Color(0xFFCDD6F4),
    surfaceVariant = Color(0xFF313244),
    onSurfaceVariant = Color(0xFFA6ADC8),
    outline = Color(0xFF6C7086),
    outlineVariant = Color(0xFF313244),
    surfaceContainerLowest = Color(0xFF11111B),
    surfaceContainerLow = Color(0xFF1E1E2E),
    surfaceContainer = Color(0xFF242436),
    surfaceContainerHigh = Color(0xFF2B2C40),
    surfaceContainerHighest = Color(0xFF35364C),
)

private val CatppuccinLightScheme = lightColorScheme(
    primary = Color(0xFF8839EF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFECDCFF),
    onPrimaryContainer = Color(0xFF2C0060),
    secondary = Color(0xFF179299),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC5F4F7),
    onSecondaryContainer = Color(0xFF002022),
    tertiary = Color(0xFF1E66F5),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD8E4FF),
    onTertiaryContainer = Color(0xFF001A4D),
    error = Color(0xFFD20F39),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFD9DF),
    onErrorContainer = Color(0xFF41000F),
    background = Color(0xFFEFF1F5),
    onBackground = Color(0xFF4C4F69),
    surface = Color(0xFFEFF1F5),
    onSurface = Color(0xFF4C4F69),
    surfaceVariant = Color(0xFFDCE0E8),
    onSurfaceVariant = Color(0xFF5C5F77),
    outline = Color(0xFF8C8FA1),
    outlineVariant = Color(0xFFCCD0DA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F7FA),
    surfaceContainer = Color(0xFFE6E9EF),
    surfaceContainerHigh = Color(0xFFDCE0E8),
    surfaceContainerHighest = Color(0xFFD2D6E0),
)

private val TokyoNightDarkScheme = darkColorScheme(
    primary = Color(0xFF7AA2F7),
    onPrimary = Color(0xFF091B42),
    primaryContainer = Color(0xFF1B2E5C),
    onPrimaryContainer = Color(0xFFD4E2FF),
    secondary = Color(0xFF7DCFFF),
    onSecondary = Color(0xFF002438),
    secondaryContainer = Color(0xFF133852),
    onSecondaryContainer = Color(0xFFC8ECFF),
    tertiary = Color(0xFFBB9AF7),
    onTertiary = Color(0xFF24114A),
    tertiaryContainer = Color(0xFF392368),
    onTertiaryContainer = Color(0xFFEBDDFF),
    error = Color(0xFFF7768E),
    onError = Color(0xFF410816),
    errorContainer = Color(0xFF5D1628),
    onErrorContainer = Color(0xFFFFD8E0),
    background = Color(0xFF16161E),
    onBackground = Color(0xFFC0CAF5),
    surface = Color(0xFF16161E),
    onSurface = Color(0xFFC0CAF5),
    surfaceVariant = Color(0xFF292E42),
    onSurfaceVariant = Color(0xFF9AA5CE),
    outline = Color(0xFF565F89),
    outlineVariant = Color(0xFF292E42),
    surfaceContainerLowest = Color(0xFF101017),
    surfaceContainerLow = Color(0xFF1A1B26),
    surfaceContainer = Color(0xFF1F2335),
    surfaceContainerHigh = Color(0xFF262B40),
    surfaceContainerHighest = Color(0xFF2F354D),
)

private val TokyoNightLightScheme = lightColorScheme(
    primary = Color(0xFF2E7DE9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF001B47),
    secondary = Color(0xFF007197),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC4ECFF),
    onSecondaryContainer = Color(0xFF001F2B),
    tertiary = Color(0xFF7847BD),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFECDCFF),
    onTertiaryContainer = Color(0xFF250059),
    error = Color(0xFFF52A65),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFD9E1),
    onErrorContainer = Color(0xFF400014),
    background = Color(0xFFE9EBF2),
    onBackground = Color(0xFF283047),
    surface = Color(0xFFE9EBF2),
    onSurface = Color(0xFF283047),
    surfaceVariant = Color(0xFFD7DBE8),
    onSurfaceVariant = Color(0xFF4C5570),
    outline = Color(0xFF7D859F),
    outlineVariant = Color(0xFFC5CAD9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F4F9),
    surfaceContainer = Color(0xFFE2E5EE),
    surfaceContainerHigh = Color(0xFFD8DCE7),
    surfaceContainerHighest = Color(0xFFCDD2DF),
)

private val NordDarkScheme = darkColorScheme(
    primary = Color(0xFF88C0D0),
    onPrimary = Color(0xFF08232B),
    primaryContainer = Color(0xFF1E3E4A),
    onPrimaryContainer = Color(0xFFC9EEF8),
    secondary = Color(0xFF81A1C1),
    onSecondary = Color(0xFF0D2033),
    secondaryContainer = Color(0xFF243952),
    onSecondaryContainer = Color(0xFFD2E5F8),
    tertiary = Color(0xFFA3BE8C),
    onTertiary = Color(0xFF14240B),
    tertiaryContainer = Color(0xFF293F1E),
    onTertiaryContainer = Color(0xFFDDF0CC),
    error = Color(0xFFBF616A),
    onError = Color(0xFF330A0F),
    errorContainer = Color(0xFF521A20),
    onErrorContainer = Color(0xFFFFDAD9),
    background = Color(0xFF242933),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF242933),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF3B4252),
    onSurfaceVariant = Color(0xFFD8DEE9),
    outline = Color(0xFF6D778B),
    outlineVariant = Color(0xFF3B4252),
    surfaceContainerLowest = Color(0xFF1B1F27),
    surfaceContainerLow = Color(0xFF292F3B),
    surfaceContainer = Color(0xFF2E3440),
    surfaceContainerHigh = Color(0xFF363E4C),
    surfaceContainerHighest = Color(0xFF404859),
)

private val NordLightScheme = lightColorScheme(
    primary = Color(0xFF4C7A96),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCEEAF8),
    onPrimaryContainer = Color(0xFF08202D),
    secondary = Color(0xFF5E81AC),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD5E4F7),
    onSecondaryContainer = Color(0xFF0F2036),
    tertiary = Color(0xFF5E8C56),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD7EED2),
    onTertiaryContainer = Color(0xFF0F260C),
    error = Color(0xFFBF616A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDADE),
    onErrorContainer = Color(0xFF3F0911),
    background = Color(0xFFECEFF4),
    onBackground = Color(0xFF2E3440),
    surface = Color(0xFFECEFF4),
    onSurface = Color(0xFF2E3440),
    surfaceVariant = Color(0xFFD8DEE9),
    onSurfaceVariant = Color(0xFF434C5E),
    outline = Color(0xFF7B859A),
    outlineVariant = Color(0xFFC5CCD9),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F7FA),
    surfaceContainer = Color(0xFFE5E9F0),
    surfaceContainerHigh = Color(0xFFDCE1EA),
    surfaceContainerHighest = Color(0xFFD3D9E4),
)

private val DraculaDarkScheme = darkColorScheme(
    primary = Color(0xFFBD93F9),
    onPrimary = Color(0xFF210E40),
    primaryContainer = Color(0xFF3B2266),
    onPrimaryContainer = Color(0xFFEBDDFF),
    secondary = Color(0xFF8BE9FD),
    onSecondary = Color(0xFF00242D),
    secondaryContainer = Color(0xFF143C48),
    onSecondaryContainer = Color(0xFFC8F6FF),
    tertiary = Color(0xFFFF79C6),
    onTertiary = Color(0xFF3D0628),
    tertiaryContainer = Color(0xFF5A1640),
    onTertiaryContainer = Color(0xFFFFD8EC),
    error = Color(0xFFFF5555),
    onError = Color(0xFF420004),
    errorContainer = Color(0xFF631116),
    onErrorContainer = Color(0xFFFFDAD8),
    background = Color(0xFF1E2029),
    onBackground = Color(0xFFF8F8F2),
    surface = Color(0xFF1E2029),
    onSurface = Color(0xFFF8F8F2),
    surfaceVariant = Color(0xFF343746),
    onSurfaceVariant = Color(0xFFBFBFCA),
    outline = Color(0xFF6272A4),
    outlineVariant = Color(0xFF343746),
    surfaceContainerLowest = Color(0xFF16171E),
    surfaceContainerLow = Color(0xFF242632),
    surfaceContainer = Color(0xFF282A36),
    surfaceContainerHigh = Color(0xFF313443),
    surfaceContainerHighest = Color(0xFF3B3E4F),
)

private val DraculaLightScheme = lightColorScheme(
    primary = Color(0xFF7C3AED),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEBDDFF),
    onPrimaryContainer = Color(0xFF280066),
    secondary = Color(0xFF0891B2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC6F3FF),
    onSecondaryContainer = Color(0xFF002029),
    tertiary = Color(0xFFDB2777),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFD8E8),
    onTertiaryContainer = Color(0xFF3F001D),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD8),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F7FC),
    onBackground = Color(0xFF1F1E2B),
    surface = Color(0xFFF8F7FC),
    onSurface = Color(0xFF1F1E2B),
    surfaceVariant = Color(0xFFE7E4F2),
    onSurfaceVariant = Color(0xFF4D4A61),
    outline = Color(0xFF7D7894),
    outlineVariant = Color(0xFFD0CBE0),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF3F1FA),
    surfaceContainer = Color(0xFFECE9F5),
    surfaceContainerHigh = Color(0xFFE4E0F0),
    surfaceContainerHighest = Color(0xFFDBD6EA),
)

private val GruvboxDarkScheme = darkColorScheme(
    primary = Color(0xFFFABD2F),
    onPrimary = Color(0xFF291D00),
    primaryContainer = Color(0xFF4B3706),
    onPrimaryContainer = Color(0xFFFFE7AD),
    secondary = Color(0xFF8EC07C),
    onSecondary = Color(0xFF0E230B),
    secondaryContainer = Color(0xFF243B1E),
    onSecondaryContainer = Color(0xFFD3F1C7),
    tertiary = Color(0xFFFE8019),
    onTertiary = Color(0xFF331500),
    tertiaryContainer = Color(0xFF562906),
    onTertiaryContainer = Color(0xFFFFDCC2),
    error = Color(0xFFFB4934),
    onError = Color(0xFF3E0500),
    errorContainer = Color(0xFF5F140C),
    onErrorContainer = Color(0xFFFFDAD4),
    background = Color(0xFF1D2021),
    onBackground = Color(0xFFEBDBB2),
    surface = Color(0xFF1D2021),
    onSurface = Color(0xFFEBDBB2),
    surfaceVariant = Color(0xFF3C3836),
    onSurfaceVariant = Color(0xFFBDAE93),
    outline = Color(0xFF7C6F64),
    outlineVariant = Color(0xFF3C3836),
    surfaceContainerLowest = Color(0xFF141617),
    surfaceContainerLow = Color(0xFF242424),
    surfaceContainer = Color(0xFF282828),
    surfaceContainerHigh = Color(0xFF32302F),
    surfaceContainerHighest = Color(0xFF3C3836),
)

private val GruvboxLightScheme = lightColorScheme(
    primary = Color(0xFFB57614),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFE5B8),
    onPrimaryContainer = Color(0xFF2C1900),
    secondary = Color(0xFF427B58),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCBEFD8),
    onSecondaryContainer = Color(0xFF082213),
    tertiary = Color(0xFFAF3A03),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDBC9),
    onTertiaryContainer = Color(0xFF340C00),
    error = Color(0xFF9D0006),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF3F0001),
    background = Color(0xFFFBF1C7),
    onBackground = Color(0xFF3C3836),
    surface = Color(0xFFFBF1C7),
    onSurface = Color(0xFF3C3836),
    surfaceVariant = Color(0xFFEBDBB2),
    onSurfaceVariant = Color(0xFF504945),
    outline = Color(0xFF7C6F64),
    outlineVariant = Color(0xFFD5C4A1),
    surfaceContainerLowest = Color(0xFFFFFBE8),
    surfaceContainerLow = Color(0xFFF9EFC2),
    surfaceContainer = Color(0xFFF2E5BC),
    surfaceContainerHigh = Color(0xFFEBDBB2),
    surfaceContainerHighest = Color(0xFFE2D0A4),
)

fun resolveColorScheme(
    context: Context,
    palette: AppColorPalette,
    surfaceMode: SurfaceMode,
    resolvedIsDark: Boolean,
    isShieldActive: Boolean,
): ColorScheme {
    val baseScheme = when (palette) {
        AppColorPalette.DYNAMIC_ACCENT -> appAccentScheme(resolvedIsDark, isShieldActive)
        AppColorPalette.MATERIAL_YOU -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (resolvedIsDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                appAccentScheme(resolvedIsDark, isShieldActive)
            }
        }
        AppColorPalette.CATPPUCCIN -> if (resolvedIsDark) CatppuccinDarkScheme else CatppuccinLightScheme
        AppColorPalette.TOKYO_NIGHT -> if (resolvedIsDark) TokyoNightDarkScheme else TokyoNightLightScheme
        AppColorPalette.NORD -> if (resolvedIsDark) NordDarkScheme else NordLightScheme
        AppColorPalette.DRACULA -> if (resolvedIsDark) DraculaDarkScheme else DraculaLightScheme
        AppColorPalette.GRUVBOX -> if (resolvedIsDark) GruvboxDarkScheme else GruvboxLightScheme
    }

    return applySurfaceMode(baseScheme, surfaceMode, resolvedIsDark)
}

private fun applySurfaceMode(
    base: ColorScheme,
    surfaceMode: SurfaceMode,
    resolvedIsDark: Boolean,
): ColorScheme {
    return when (surfaceMode) {
        SurfaceMode.PURE_BLACK_AMOLED -> base.copy(
            background = Color(0xFF000000),
            onBackground = Color(0xFFF4F6FB),
            surface = Color(0xFF000000),
            onSurface = Color(0xFFF4F6FB),
            surfaceVariant = Color(0xFF14161D),
            onSurfaceVariant = Color(0xFFA8B1C2),
            outline = Color(0xFF5E6678),
            outlineVariant = Color(0xFF232632),
            surfaceContainerLowest = Color(0xFF000000),
            surfaceContainerLow = Color(0xFF06070A),
            surfaceContainer = Color(0xFF0B0C11),
            surfaceContainerHigh = Color(0xFF12141B),
            surfaceContainerHighest = Color(0xFF1B1D26),
        )
        SurfaceMode.FROST_WHITE -> {
            if (!resolvedIsDark) {
                base.copy(
                    background = Color(0xFFF6FAFE),
                    surface = Color(0xFFF6FAFE),
                    surfaceContainerLowest = Color(0xFFFFFFFF),
                    surfaceContainerLow = Color(0xFFF1F6FB),
                    surfaceContainer = Color(0xFFE9F0F8),
                    surfaceContainerHigh = Color(0xFFE0E9F4),
                    surfaceContainerHighest = Color(0xFFD6E2F0),
                )
            } else {
                base
            }
        }
        SurfaceMode.DEEP_SLATE_DARK -> base.copy(
            background = Color(0xFF0B1018),
            onBackground = Color(0xFFEAF0F8),
            surface = Color(0xFF0B1018),
            onSurface = Color(0xFFEAF0F8),
            surfaceVariant = Color(0xFF1E2838),
            onSurfaceVariant = Color(0xFFAAB6C9),
            outlineVariant = Color(0xFF253144),
            surfaceContainerLowest = Color(0xFF070B11),
            surfaceContainerLow = Color(0xFF111824),
            surfaceContainer = Color(0xFF172030),
            surfaceContainerHigh = Color(0xFF1F2B3E),
            surfaceContainerHighest = Color(0xFF28364D),
        )
        SurfaceMode.SYSTEM_ADAPTIVE -> base
    }
}

fun resolveSemanticColors(
    palette: AppColorPalette,
    isDark: Boolean,
): ShieldSemanticColors {
    val base = if (isDark) DarkShieldSemanticColors else LightShieldSemanticColors
    return when (palette) {
        AppColorPalette.CATPPUCCIN -> if (isDark) {
            base.copy(
                protectedAccent = Color(0xFFA6E3A1),
                protectedContainer = Color(0xFF163324),
                blockedAccent = Color(0xFFF38BA8),
                blockedContainer = Color(0xFF421828),
                trackerAccent = Color(0xFFFAB387),
                trackerContainer = Color(0xFF3E2614),
                socialAccent = Color(0xFFCBA6F7),
                malwareAccent = Color(0xFFEBA0AC),
                telemetryAccent = Color(0xFF89DCEB),
                allowedAccent = Color(0xFF94E2D5),
            )
        } else {
            base.copy(
                protectedAccent = Color(0xFF40A02B),
                blockedAccent = Color(0xFFD20F39),
                trackerAccent = Color(0xFFDF8E1D),
                socialAccent = Color(0xFF8839EF),
                telemetryAccent = Color(0xFF04A5E5),
                allowedAccent = Color(0xFF179299),
            )
        }
        AppColorPalette.TOKYO_NIGHT -> if (isDark) {
            base.copy(
                protectedAccent = Color(0xFF9ECE6A),
                protectedContainer = Color(0xFF18301D),
                blockedAccent = Color(0xFFF7768E),
                blockedContainer = Color(0xFF431624),
                trackerAccent = Color(0xFFE0AF68),
                trackerContainer = Color(0xFF3D2A13),
                socialAccent = Color(0xFFBB9AF7),
                malwareAccent = Color(0xFFFF5370),
                telemetryAccent = Color(0xFF7DCFFF),
                allowedAccent = Color(0xFF73DACA),
            )
        } else base
        AppColorPalette.NORD -> if (isDark) {
            base.copy(
                protectedAccent = Color(0xFFA3BE8C),
                protectedContainer = Color(0xFF1E3220),
                blockedAccent = Color(0xFFBF616A),
                blockedContainer = Color(0xFF3E191E),
                trackerAccent = Color(0xFFEBCB8B),
                trackerContainer = Color(0xFF3C3119),
                socialAccent = Color(0xFFB48EAD),
                malwareAccent = Color(0xFFD08770),
                telemetryAccent = Color(0xFF88C0D0),
                allowedAccent = Color(0xFF8FBCBB),
            )
        } else base
        AppColorPalette.DRACULA -> if (isDark) {
            base.copy(
                protectedAccent = Color(0xFF50FA7B),
                protectedContainer = Color(0xFF103821),
                blockedAccent = Color(0xFFFF5555),
                blockedContainer = Color(0xFF481318),
                trackerAccent = Color(0xFFFFB86C),
                trackerContainer = Color(0xFF422811),
                socialAccent = Color(0xFFFF79C6),
                malwareAccent = Color(0xFFFF6E6E),
                telemetryAccent = Color(0xFF8BE9FD),
                allowedAccent = Color(0xFF50FA7B),
            )
        } else base
        AppColorPalette.GRUVBOX -> if (isDark) {
            base.copy(
                protectedAccent = Color(0xFFB8BB26),
                protectedContainer = Color(0xFF282E12),
                blockedAccent = Color(0xFFFB4934),
                blockedContainer = Color(0xFF461510),
                trackerAccent = Color(0xFFFABD2F),
                trackerContainer = Color(0xFF3F2E0B),
                socialAccent = Color(0xFFD3869B),
                malwareAccent = Color(0xFFFE8019),
                telemetryAccent = Color(0xFF83A598),
                allowedAccent = Color(0xFF8EC07C),
            )
        } else base
        AppColorPalette.DYNAMIC_ACCENT, AppColorPalette.MATERIAL_YOU -> base
    }
}

fun palettePreviewInfo(
    palette: AppColorPalette,
    isDark: Boolean,
    isShieldActive: Boolean,
    context: Context,
): PalettePreviewInfo {
    val scheme = when (palette) {
        AppColorPalette.DYNAMIC_ACCENT -> appAccentScheme(isDark, isShieldActive)
        AppColorPalette.MATERIAL_YOU -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            appAccentScheme(isDark, isShieldActive)
        }
        AppColorPalette.CATPPUCCIN -> if (isDark) CatppuccinDarkScheme else CatppuccinLightScheme
        AppColorPalette.TOKYO_NIGHT -> if (isDark) TokyoNightDarkScheme else TokyoNightLightScheme
        AppColorPalette.NORD -> if (isDark) NordDarkScheme else NordLightScheme
        AppColorPalette.DRACULA -> if (isDark) DraculaDarkScheme else DraculaLightScheme
        AppColorPalette.GRUVBOX -> if (isDark) GruvboxDarkScheme else GruvboxLightScheme
    }
    return PalettePreviewInfo(
        palette = palette,
        primarySwatch = scheme.primary,
        secondarySwatch = scheme.secondary,
        tertiarySwatch = scheme.tertiary,
        surfaceSwatch = scheme.surfaceContainerHigh,
    )
}
