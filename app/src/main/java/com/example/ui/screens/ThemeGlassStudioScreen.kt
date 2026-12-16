package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.preferences.ShieldSettings
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode
import com.example.ui.components.CategoryBadgePill
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.liquidGlassBorder
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.palettePreviewInfo
import kotlin.math.roundToInt

@Composable
fun ThemeGlassStudioScreen(
    settings: ShieldSettings,
    isShieldActive: Boolean,
    onSetSurfaceMode: (SurfaceMode) -> Unit,
    onSetColorPalette: (AppColorPalette) -> Unit,
    onSetGlassBlurIntensity: (Float) -> Unit,
    onSetGlassTintIntensity: (Float) -> Unit,
    onSetAmoledAmbientGlow: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("theme_glass_studio_screen"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    elevated = true,
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(48.dp),
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("studio_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Shield",
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Theme & Glass Studio",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    Text(
                        text = "Optical Liquid Glass, Pure AMOLED & Open-Source Themes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Live Glass Preview Card
        item {
            LiveGlassPreviewBanner(
                settings = settings,
                isShieldActive = isShieldActive,
            )
        }

        // Surface Modes (Pure Black AMOLED, Frost White, Deep Slate Dark, System Adaptive)
        item {
            SurfaceModeSection(
                selectedMode = settings.surfaceMode,
                onSelectMode = onSetSurfaceMode,
            )
        }

        // Open-Source Color Palettes
        item {
            ColorPaletteSection(
                selectedPalette = settings.colorPalette,
                isShieldActive = isShieldActive,
                onSelectPalette = onSetColorPalette,
            )
        }

        // Glass Blur & Tint Optics + AMOLED Glow + Reduced Motion
        item {
            GlassOpticsAndPerformanceSection(
                settings = settings,
                onSetGlassBlurIntensity = onSetGlassBlurIntensity,
                onSetGlassTintIntensity = onSetGlassTintIntensity,
                onSetAmoledAmbientGlow = onSetAmoledAmbientGlow,
                onSetReducedMotion = onSetReducedMotion,
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
fun LiveGlassPreviewBanner(
    settings: ShieldSettings,
    isShieldActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val style = LocalLiquidGlassStyle.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                if (style.isAmoled) Color.Black else MaterialTheme.colorScheme.surfaceContainerLowest,
            )
            .liquidGlassBorder(MaterialTheme.shapes.extraLarge),
    ) {
        // Vibrant optical source behind the glass preview so refraction is unmistakable
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.52f), Color.Transparent),
                    center = Offset(size.width * 0.24f, size.height * 0.35f),
                    radius = size.width * 0.45f,
                ),
                center = Offset(size.width * 0.24f, size.height * 0.35f),
                radius = size.width * 0.45f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(secondary.copy(alpha = 0.44f), Color.Transparent),
                    center = Offset(size.width * 0.78f, size.height * 0.65f),
                    radius = size.width * 0.42f,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.65f),
                radius = size.width * 0.42f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiary.copy(alpha = 0.30f), Color.Transparent),
                    center = Offset(size.width * 0.55f, size.height * 0.2f),
                    radius = size.width * 0.32f,
                ),
                center = Offset(size.width * 0.55f, size.height * 0.2f),
                radius = size.width * 0.32f,
            )
        }

        LiquidGlassSurface(
            shape = MaterialTheme.shapes.large,
            elevated = true,
            accentGlowColor = primary,
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "${settings.surfaceMode.label} • ${settings.colorPalette.label}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (settings.reducedMotion) {
                            "Performance Mode • Crisp translucent glass"
                        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            "RenderEffect blur ${(settings.glassBlurIntensity * 100).roundToInt()}% • Tint ${(settings.glassTintIntensity * 100).roundToInt()}%"
                        } else {
                            "Translucent glass fallback • Tint ${(settings.glassTintIntensity * 100).roundToInt()}%"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CategoryBadgePill(
                            label = if (isShieldActive) "Shield Active" else "Standby",
                            containerColor = primary.copy(alpha = 0.18f),
                            contentColor = primary,
                        )
                        if (settings.surfaceMode == SurfaceMode.PURE_BLACK_AMOLED) {
                            CategoryBadgePill(
                                label = "#000000",
                                containerColor = Color.White.copy(alpha = 0.12f),
                                contentColor = Color.White,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SurfaceModeSection(
    selectedMode: SurfaceMode,
    onSelectMode: (SurfaceMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Contrast,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Surface Mode",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        val modes = SurfaceMode.entries
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            modes.chunked(2).forEach { rowModes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowModes.forEach { mode ->
                        val selected = selectedMode == mode
                        SurfaceModeCard(
                            mode = mode,
                            selected = selected,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("surface_mode_${mode.name.lowercase()}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurfaceModeCard(
    mode: SurfaceMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val swatchColor = when (mode) {
        SurfaceMode.PURE_BLACK_AMOLED -> Color(0xFF000000)
        SurfaceMode.FROST_WHITE -> Color(0xFFF6FAFE)
        SurfaceMode.DEEP_SLATE_DARK -> Color(0xFF101826)
        SurfaceMode.SYSTEM_ADAPTIVE -> MaterialTheme.colorScheme.surfaceContainerHighest
    }

    LiquidGlassSurface(
        shape = MaterialTheme.shapes.medium,
        tintColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f) else null,
        accentGlowColor = if (selected) MaterialTheme.colorScheme.primary else null,
        borderWidth = if (selected) 1.5.dp else 1.dp,
        onClick = onClick,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                            shape = CircleShape,
                        ),
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = mode.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ColorPaletteSection(
    selectedPalette: AppColorPalette,
    isShieldActive: Boolean,
    onSelectPalette: (AppColorPalette) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val style = LocalLiquidGlassStyle.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Open-Source Color Palettes",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AppColorPalette.entries.forEach { palette ->
                val selected = selectedPalette == palette
                val preview = remember(palette, style.resolvedIsDark, isShieldActive) {
                    palettePreviewInfo(
                        palette = palette,
                        isDark = style.resolvedIsDark,
                        isShieldActive = isShieldActive,
                        context = context,
                    )
                }

                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .liquidGlassBorder(
                            shape = MaterialTheme.shapes.medium,
                            borderWidth = if (selected) 1.5.dp else 1.dp,
                        )
                        .clickable { onSelectPalette(palette) }
                        .testTag("palette_option_${palette.name.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                            listOf(
                                preview.primarySwatch,
                                preview.secondarySwatch,
                                preview.tertiarySwatch,
                            ).forEach { swatch ->
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(swatch)
                                        .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
                                )
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = palette.label,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = if (palette == AppColorPalette.MATERIAL_YOU && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                                    "Uses adaptive accent fallback on Android < 12"
                                } else {
                                    palette.subtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected palette",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassOpticsAndPerformanceSection(
    settings: ShieldSettings,
    onSetGlassBlurIntensity: (Float) -> Unit,
    onSetGlassTintIntensity: (Float) -> Unit,
    onSetAmoledAmbientGlow: (Boolean) -> Unit,
    onSetReducedMotion: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        shape = MaterialTheme.shapes.large,
        elevated = false,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.BlurOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Liquid Glass Optics & Performance",
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            // Glass Blur Intensity
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.BlurOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Glass Blur Intensity", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = if (settings.reducedMotion) {
                            "Off (Reduced Motion)"
                        } else {
                            "${(settings.glassBlurIntensity * 100).roundToInt()}%"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = settings.glassBlurIntensity,
                    onValueChange = onSetGlassBlurIntensity,
                    enabled = !settings.reducedMotion,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("glass_blur_slider"),
                )
            }

            // Glass Tint Intensity
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Opacity,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Glass Tint Opacity", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        text = "${(settings.glassTintIntensity * 100).roundToInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Slider(
                    value = settings.glassTintIntensity,
                    onValueChange = onSetGlassTintIntensity,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.testTag("glass_tint_slider"),
                )
            }

            // AMOLED Ambient Glow Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("AMOLED Ambient Glow", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Subtle radial refraction behind floating glass on #000000",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = settings.amoledAmbientGlow,
                    onCheckedChange = onSetAmoledAmbientGlow,
                    modifier = Modifier.testTag("amoled_ambient_glow_switch"),
                )
            }

            // Reduced Motion / Performance Mode Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Reduced Motion & Performance", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Disables RenderEffect blur & continuous orb motion on older devices",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = settings.reducedMotion,
                    onCheckedChange = onSetReducedMotion,
                    modifier = Modifier.testTag("reduced_motion_switch"),
                )
            }
        }
    }
}
