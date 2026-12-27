package com.prekogdevs.csuporka.mobile.designsystem.theme

import android.animation.ValueAnimator

/** Animations are off when the animator duration scale is 0. */
internal actual fun isReducedMotionEnabled(): Boolean = !ValueAnimator.areAnimatorsEnabled()
