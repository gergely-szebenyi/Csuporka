package com.prekogdevs.csuporka.mobile.designsystem.theme

import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

/** The iOS Reduce Motion accessibility setting. */
internal actual fun isReducedMotionEnabled(): Boolean = UIAccessibilityIsReduceMotionEnabled()
