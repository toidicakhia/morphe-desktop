/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-desktop
 */

package app.morphe.gui.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember

object Defaults {
    /** Duration used for screen exit transitions. */
    const val ANIMATION_DURATION = 220
    /** Duration used for screen-level enter transitions (navigation push). */
    const val SCREEN_ENTER_DURATION = 320
    /** Initial/target scale for screen enter/exit scale animation. */
    const val DIALOG_SCALE = 0.92f
}

/** True when animations should be cut back app-wide, from the Motion setting or the OS. */
val LocalReducedMotion = compositionLocalOf { false }

/** Returns [spec], or an instant [snap] when reduced motion is active. */
@Composable
fun <T> motionSpec(spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> =
    if (LocalReducedMotion.current) snap() else spec

/** Returns [full], or [EnterTransition.None] when reduced motion is active. */
@Composable
fun motionEnter(full: EnterTransition): EnterTransition =
    if (LocalReducedMotion.current) EnterTransition.None else full

/** Returns [full], or [ExitTransition.None] when reduced motion is active. */
@Composable
fun motionExit(full: ExitTransition): ExitTransition =
    if (LocalReducedMotion.current) ExitTransition.None else full

/** Returns [full], or an instant swap when [reduced] motion is active. */
fun motionContentTransform(reduced: Boolean, full: ContentTransform): ContentTransform =
    if (reduced) EnterTransition.None togetherWith ExitTransition.None else full

/** Returns [value], or the last non-null value it held so exiting content stays visible while animating out. */
@Composable
fun <T : Any> rememberLatest(value: T?): T? {
    val latest = remember { LatestHolder<T>() }
    if (value != null) latest.value = value
    return value ?: latest.value
}

private class LatestHolder<T : Any> {
    var value: T? = null
}

/** Canonical motion tokens and animation specs. */
object MorpheMotion {
    const val DURATION_FAST = 120
    const val DURATION_MEDIUM = 180

    fun <T> fastTween(easing: Easing = FastOutSlowInEasing): TweenSpec<T> =
        tween(durationMillis = DURATION_FAST, easing = easing)

    fun <T> mediumTween(easing: Easing = FastOutSlowInEasing): TweenSpec<T> =
        tween(durationMillis = DURATION_MEDIUM, easing = easing)

    const val DURATION_REVEAL = 420
    const val DURATION_REVEAL_SHORT = 350
    const val REVEAL_STAGGER = 30

    /** A long, decelerating ease for content that unfolds, like a list opening under its header. */
    val RevealEasing: Easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

    fun <T> revealTween(durationMillis: Int = DURATION_REVEAL, delayMillis: Int = 0): TweenSpec<T> =
        tween(durationMillis = durationMillis, delayMillis = delayMillis, easing = RevealEasing)
}

/** Screen transition animations for navigation and content. */
object Animations {
    private const val REDUCED_FADE_DURATION = 100

    private fun <T> defaultTween(
        duration: Int = Defaults.ANIMATION_DURATION,
        easing: Easing = LinearOutSlowInEasing
    ) = tween<T>(duration, easing = easing)

    private fun reducedFadeIn() = fadeIn(tween<Float>(REDUCED_FADE_DURATION, easing = LinearOutSlowInEasing))

    private fun reducedFadeOut() = fadeOut(tween<Float>(REDUCED_FADE_DURATION, easing = LinearEasing))

    fun fadeOut(reduced: Boolean = false): ExitTransition =
        if (reduced) reducedFadeOut()
        else androidx.compose.animation.fadeOut(animationSpec = defaultTween())

    fun screenEnter(reduced: Boolean = false): EnterTransition =
        if (reduced) reducedFadeIn()
        else fadeIn(defaultTween(Defaults.SCREEN_ENTER_DURATION)) +
            scaleIn(
                initialScale = Defaults.DIALOG_SCALE,
                animationSpec = defaultTween(Defaults.SCREEN_ENTER_DURATION, FastOutSlowInEasing)
            )

    fun screenExit(reduced: Boolean = false): ExitTransition =
        if (reduced) reducedFadeOut()
        else androidx.compose.animation.fadeOut(animationSpec = defaultTween()) + scaleOut(
            targetScale = Defaults.DIALOG_SCALE,
            animationSpec = defaultTween()
        )

    // Vertical slide transitions
    fun pushEnter(reduced: Boolean = false): EnterTransition =
        if (reduced) reducedFadeIn()
        else slideInVertically(
            animationSpec = defaultTween(Defaults.SCREEN_ENTER_DURATION, FastOutSlowInEasing)
        ) { it } + fadeIn(defaultTween(Defaults.SCREEN_ENTER_DURATION))

    fun pushExit(reduced: Boolean = false): ExitTransition =
        if (reduced) reducedFadeOut()
        else slideOutVertically(
            animationSpec = defaultTween(Defaults.SCREEN_ENTER_DURATION, FastOutSlowInEasing)
        ) { it } + androidx.compose.animation.fadeOut(tween(Defaults.SCREEN_ENTER_DURATION, easing = LinearEasing))
}
