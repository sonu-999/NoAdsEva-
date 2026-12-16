package com.example.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Material 3 Expressive Shape & Physics-Based Motion system.
 * Uses expressive spring physics (spatial overshoot + crisp critically damped effects).
 */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

object ExpressiveMotion {
    fun <T> spatialFast(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.72f,
        stiffness = 700f,
    )

    fun <T> spatialDefault(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = 420f,
    )

    fun <T> spatialSlow(): FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.84f,
        stiffness = 220f,
    )

    fun <T> effectsDefault(): FiniteAnimationSpec<T> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 500f,
    )

    fun screenEnter(forward: Boolean = true, reducedMotion: Boolean = false): EnterTransition {
        if (reducedMotion) return fadeIn(animationSpec = tween(90))
        val offsetSpec = spatialDefault<IntOffset>()
        val floatSpec = spatialDefault<Float>()
        val direction = if (forward) 1 else -1
        return slideInHorizontally(animationSpec = offsetSpec) { fullWidth ->
            direction * (fullWidth / 8)
        } + fadeIn(animationSpec = tween(220)) + scaleIn(
            initialScale = 0.96f,
            animationSpec = floatSpec,
        )
    }

    fun screenExit(forward: Boolean = true, reducedMotion: Boolean = false): ExitTransition {
        if (reducedMotion) return fadeOut(animationSpec = tween(70))
        val offsetSpec = spatialDefault<IntOffset>()
        val floatSpec = spatialDefault<Float>()
        val direction = if (forward) -1 else 1
        return slideOutHorizontally(animationSpec = offsetSpec) { fullWidth ->
            direction * (fullWidth / 10)
        } + fadeOut(animationSpec = tween(160)) + scaleOut(
            targetScale = 0.97f,
            animationSpec = floatSpec,
        )
    }
}
