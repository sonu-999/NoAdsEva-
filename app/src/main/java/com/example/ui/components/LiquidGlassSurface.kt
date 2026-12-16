package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RenderEffect as ComposeRenderEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalLiquidGlassStyle

@RequiresApi(Build.VERSION_CODES.S)
private object Api31GlassRenderEffect {
    fun createBlur(radiusPx: Float): ComposeRenderEffect =
        AndroidRenderEffect.createBlurEffect(
            radiusPx,
            radiusPx,
            Shader.TileMode.CLAMP,
        ).asComposeRenderEffect()
}

/**
 * Spatial optical glass container inspired by Auris & liquid glass surfaces.
 *
 * Uses Android 12+ RenderEffect.createBlurEffect on an isolated backdrop refraction layer
 * (so foreground text/icons remain razor sharp), a low-tint optical fill, and a 1.dp
 * directional specular gradient border (brighter top-left highlight tapering toward bottom-right).
 * Automatically falls back to a crisp lightweight translucent surface on API < 31 or when
 * Reduced Motion / Performance mode is active.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    tintColor: Color? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    accentGlowColor: Color? = null,
    blurIntensity: Float? = null,
    tintIntensity: Float? = null,
    borderWidth: Dp = 1.dp,
    elevated: Boolean = false,
    contentAlignment: Alignment = Alignment.TopStart,
    onClick: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val style = LocalLiquidGlassStyle.current
    val effectiveBlur = (blurIntensity ?: style.blurIntensity).coerceIn(0f, 1f)
    val effectiveTint = (tintIntensity ?: style.tintIntensity).coerceIn(0f, 1f)
    val density = LocalDensity.current

    val blurRadiusPx = remember(effectiveBlur, style.reducedMotion, density) {
        if (style.reducedMotion || effectiveBlur <= 0.02f) {
            0f
        } else {
            with(density) { (4f + effectiveBlur * 20f).dp.toPx() }
        }
    }

    val resolvedInteractionSource = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by resolvedInteractionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && pressed && !style.reducedMotion) 0.976f else 1f,
        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.spatialFast(),
        label = "liquid_glass_press",
    )

    val baseFill = tintColor ?: if (elevated) style.glassFillElevated else style.glassFillBase
    val fillAlpha = when {
        style.isAmoled -> 0.42f + effectiveTint * 0.36f
        style.resolvedIsDark -> 0.48f + effectiveTint * 0.34f
        else -> 0.56f + effectiveTint * 0.30f
    }

    val topSheenColor = if (style.resolvedIsDark) {
        Color.White.copy(alpha = 0.07f + effectiveTint * 0.05f)
    } else {
        Color.White.copy(alpha = 0.48f + effectiveTint * 0.24f)
    }

    val specularBrush = remember(
        style.specularTopLeft,
        style.specularMid,
        style.specularBottomRight,
        accentGlowColor,
    ) {
        val midColor = accentGlowColor?.copy(alpha = 0.24f) ?: style.specularMid
        Brush.linearGradient(
            0.0f to style.specularTopLeft,
            0.42f to midColor,
            1.0f to style.specularBottomRight,
        )
    }

    val interactiveModifier = if (onClick != null) {
        Modifier
            .scale(pressScale)
            .clip(shape)
            .clickable(
                interactionSource = resolvedInteractionSource,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            )
    } else {
        Modifier.clip(shape)
    }

    Box(
        modifier = modifier
            .then(interactiveModifier)
            .border(width = borderWidth, brush = specularBrush, shape = shape),
        propagateMinConstraints = true,
    ) {
        // Layer 1: Optical refraction & blur backdrop (never blurs child text or icons)
        Box(
            modifier = Modifier
                .matchParentSize()
                .graphicsLayer {
                    clip = true
                    this.shape = shape
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && blurRadiusPx > 0.5f) {
                        renderEffect = Api31GlassRenderEffect.createBlur(blurRadiusPx)
                    }
                }
                .drawBehind {
                    drawRect(color = baseFill.copy(alpha = fillAlpha))

                    if (accentGlowColor != null) {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accentGlowColor.copy(alpha = if (style.resolvedIsDark) 0.28f else 0.16f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.18f),
                                radius = size.maxDimension * 0.95f,
                            ),
                        )
                    }

                    // Diagonal top-left specular optical sheen
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                topSheenColor,
                                Color.Transparent,
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.72f, size.height * 0.65f),
                        ),
                    )
                },
        )

        // Layer 2: Crisp unblurred foreground content
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Box(
                contentAlignment = contentAlignment,
                propagateMinConstraints = true,
                content = content,
            )
        }
    }
}

/**
 * Lightweight hairline specular border for dense scrolling lists (logs, filter sources, rules)
 * keeping 60/120fps scrolling completely free of per-row RenderEffect overhead.
 */
fun Modifier.liquidGlassBorder(
    shape: Shape,
    borderWidth: Dp = 1.dp,
): Modifier = composed {
    val style = LocalLiquidGlassStyle.current
    val brush = remember(style.specularTopLeft, style.specularBottomRight, style.subtleDividerBorder) {
        Brush.linearGradient(
            0.0f to style.specularTopLeft.copy(alpha = style.specularTopLeft.alpha * 0.6f),
            0.5f to style.subtleDividerBorder,
            1.0f to style.specularBottomRight,
        )
    }
    this.border(width = borderWidth, brush = brush, shape = shape)
}

/**
 * Full-screen atmospheric backdrop behind the app scaffold.
 * Renders pitch-black #000000 in Pure Black AMOLED mode with optional subtle radial glows,
 * or rich atmospheric gradients in Frost White / Deep Slate Dark modes.
 */
@Composable
fun AmbientGlassBackdrop(
    modifier: Modifier = Modifier,
) {
    val style = LocalLiquidGlassStyle.current
    val colorScheme = MaterialTheme.colorScheme

    val primaryGlow by animateColorAsState(
        targetValue = style.ambientGlowPrimary,
        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.effectsDefault(),
        label = "backdrop_primary_glow",
    )
    val secondaryGlow by animateColorAsState(
        targetValue = style.ambientGlowSecondary,
        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.effectsDefault(),
        label = "backdrop_secondary_glow",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = colorScheme.background)

        val shouldDrawGlow = if (style.isAmoled) {
            style.amoledAmbientGlow
        } else {
            true
        }

        if (shouldDrawGlow) {
            val primaryAlpha = when {
                style.isAmoled -> if (style.isShieldActive) 0.16f else 0.10f
                style.resolvedIsDark -> if (style.isShieldActive) 0.19f else 0.12f
                else -> if (style.isShieldActive) 0.14f else 0.09f
            }
            val secondaryAlpha = when {
                style.isAmoled -> 0.09f
                style.resolvedIsDark -> 0.12f
                else -> 0.09f
            }

            // Top orbital glow behind Hero Shield Card
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        primaryGlow.copy(alpha = primaryAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = size.width * 0.85f,
                ),
                center = Offset(size.width * 0.5f, size.height * 0.16f),
                radius = size.width * 0.85f,
            )

            // Subtle lower-right refraction glow near floating navigation pill
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryGlow.copy(alpha = secondaryAlpha),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.82f, size.height * 0.88f),
                    radius = size.width * 0.65f,
                ),
                center = Offset(size.width * 0.82f, size.height * 0.88f),
                radius = size.width * 0.65f,
            )
        }
    }
}

data class GlassNavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

/**
 * Floating Liquid Glass navigation pill for compact screens.
 */
@Composable
fun LiquidGlassNavigationBar(
    destinations: List<GlassNavDestination>,
    currentRoute: String,
    onNavigate: (GlassNavDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalLiquidGlassStyle.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassSurface(
            shape = CircleShape,
            elevated = true,
            accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                destinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = if (style.isAmoled) 0.72f else 0.85f,
                            )
                        } else {
                            Color.Transparent
                        },
                        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.spatialFast(),
                        label = "nav_pill_${dest.route}",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.effectsDefault(),
                        label = "nav_content_${dest.route}",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onNavigate(dest) },
                            )
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("nav_tab_${dest.route}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Floating Liquid Glass navigation rail for tablets / medium-expanded widths.
 */
@Composable
fun LiquidGlassNavigationRail(
    destinations: List<GlassNavDestination>,
    currentRoute: String,
    onNavigate: (GlassNavDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalLiquidGlassStyle.current

    Box(
        modifier = modifier
            .fillMaxHeight()
            .padding(start = 12.dp, top = 16.dp, bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(30.dp),
            elevated = true,
            accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            modifier = Modifier.fillMaxHeight(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                destinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(
                                alpha = if (style.isAmoled) 0.72f else 0.85f,
                            )
                        } else {
                            Color.Transparent
                        },
                        animationSpec = if (style.reducedMotion) tween(0) else ExpressiveMotion.spatialFast(),
                        label = "rail_pill_${dest.route}",
                    )
                    val contentColor = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .width(68.dp)
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(pillColor)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onNavigate(dest) },
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("nav_rail_${dest.route}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                contentDescription = dest.label,
                                tint = contentColor,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = dest.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
