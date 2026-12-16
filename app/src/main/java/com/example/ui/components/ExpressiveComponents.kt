package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ExpressiveMotion
import com.example.ui.theme.LocalLiquidGlassStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive organic shape-morphing loading indicator.
 * Smoothly morphs lobes between a 6-lobe flower, 4-lobe clover, and 8-lobe star while rotating.
 */
@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
) {
    val glassStyle = LocalLiquidGlassStyle.current
    val angle: Float
    val morph: Float
    if (glassStyle.reducedMotion) {
        angle = 0f
        morph = 0.45f
    } else {
        val transition = rememberInfiniteTransition(label = "expressive_loader")
        angle = transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "rotation",
        ).value
        morph = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "morph",
        ).value
    }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Loading" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            drawCircle(color = containerColor, radius = this.size.minDimension / 2f)
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = this.size.minDimension * 0.30f
            val amp = baseR * (0.14f + 0.14f * morph)
            val lobes = 6
            val steps = 72
            val path = Path()
            val rotRad = angle * (PI / 180.0)

            for (i in 0..steps) {
                val theta = (i.toDouble() / steps) * 2.0 * PI
                val r = baseR + amp * cos(lobes * theta + morph * PI).toFloat()
                val x = cx + r * cos(theta + rotRad).toFloat()
                val y = cy + r * sin(theta + rotRad).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path = path, color = color)
        }
    }
}

data class SplitActionOption(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * Material 3 Expressive Split Button combining a primary pill action and a linked menu trigger.
 */
@Composable
fun ExpressiveSplitButton(
    primaryLabel: String,
    primaryIcon: ImageVector,
    onPrimaryClick: () -> Unit,
    options: List<SplitActionOption>,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    testTagPrefix: String = "split_button",
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        LiquidGlassSurface(
            shape = CircleShape,
            tintColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            accentGlowColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
            elevated = true,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.height(48.dp),
            ) {
                FilledTonalButton(
                    onClick = onPrimaryClick,
                    enabled = enabled,
                    shape = RoundedCornerShape(
                        topStart = 24.dp,
                        bottomStart = 24.dp,
                        topEnd = 6.dp,
                        bottomEnd = 6.dp,
                    ),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(start = 16.dp, end = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_primary"),
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                VerticalDivider(
                    modifier = Modifier.height(26.dp),
                    thickness = 1.dp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.22f),
                )

                FilledTonalButton(
                    onClick = { expanded = true },
                    enabled = enabled,
                    shape = RoundedCornerShape(
                        topStart = 6.dp,
                        bottomStart = 6.dp,
                        topEnd = 24.dp,
                        bottomEnd = 24.dp,
                    ),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("${testTagPrefix}_menu"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "More options",
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = MaterialTheme.shapes.medium,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label, style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(option.icon, contentDescription = null) },
                    onClick = {
                        expanded = false
                        option.onClick()
                    },
                )
            }
        }
    }
}

/**
 * Interactive Expressive Card with spring press bounce.
 */
@Composable
fun ExpressiveInteractiveCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    accentGlowColor: Color? = null,
    shape: Shape = MaterialTheme.shapes.large,
    tonalElevation: Dp = 1.dp,
    useLiquidGlass: Boolean = true,
    content: @Composable () -> Unit,
) {
    val glassStyle = LocalLiquidGlassStyle.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !glassStyle.reducedMotion) 0.975f else 1f,
        animationSpec = if (glassStyle.reducedMotion) tween(0) else ExpressiveMotion.spatialFast(),
        label = "card_press_scale",
    )

    if (useLiquidGlass) {
        LiquidGlassSurface(
            modifier = modifier.scale(scale),
            shape = shape,
            tintColor = containerColor,
            contentColor = contentColor,
            accentGlowColor = accentGlowColor,
            onClick = onClick,
            interactionSource = interactionSource,
        ) {
            content()
        }
    } else {
        Surface(
            onClick = onClick,
            interactionSource = interactionSource,
            shape = shape,
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = tonalElevation,
            modifier = modifier
                .scale(scale)
                .liquidGlassBorder(shape = shape),
            content = content,
        )
    }
}

/**
 * Vertical sliding counter text for real-time numbers.
 */
@Composable
fun AnimatedCounterText(
    count: Long,
    style: TextStyle,
    color: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier,
    suffix: String = "",
) {
    val glassStyle = LocalLiquidGlassStyle.current
    val formatted = remember(count, suffix) {
        val numStr = String.format("%,d", count)
        if (suffix.isEmpty()) numStr else "$numStr$suffix"
    }
    if (glassStyle.reducedMotion) {
        Text(
            text = formatted,
            style = style,
            color = color,
            maxLines = 1,
            modifier = modifier,
        )
    } else {
        AnimatedContent(
            targetState = formatted,
            transitionSpec = {
                (slideInVertically(ExpressiveMotion.spatialFast()) { -it / 3 } + fadeIn()) togetherWith
                    (slideOutVertically(ExpressiveMotion.spatialFast()) { it / 3 } + fadeOut())
            },
            label = "counter_anim",
            modifier = modifier,
        ) { value ->
            Text(text = value, style = style, color = color, maxLines = 1)
        }
    }
}

@Composable
fun CategoryBadgePill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}
