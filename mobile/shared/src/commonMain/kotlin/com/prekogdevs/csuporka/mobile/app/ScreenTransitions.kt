package com.prekogdevs.csuporka.mobile.app

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

private const val FadeMillis = 75

/**
 * How one screen gives way to another: the old one fades out, and only then does the new one fade in.
 * The screens have no background of their own, so they must never be drawn on top of each other, as in
 * the library's own transitions.
 */
internal class ScreenTransitions(reducedMotion: Boolean) {

    val enter: EnterTransition = fadeIn(
        if (reducedMotion) snap() else tween(FadeMillis, delayMillis = FadeMillis, easing = LinearEasing),
    )

    val exit: ExitTransition = fadeOut(
        if (reducedMotion) snap() else tween(FadeMillis, easing = LinearEasing),
    )
}
