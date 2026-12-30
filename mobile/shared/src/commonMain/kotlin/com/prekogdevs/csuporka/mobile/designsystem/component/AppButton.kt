package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaColors
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaShadow
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaShadows
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.material3.Button

/** The variants of Figma's Button. Disabled is not a variant here: it is `enabled = false` (D21). */
internal enum class ButtonVariant { Primary, Secondary, Honey, Danger, Text, TextDanger, Google, Apple }

/** Default is 48 high (the touch target), Small is 40. */
internal enum class ButtonSize { Default, Small }

/** Sizes Figma draws without a variable: the Small height, the icon sizes, the text underline. */
private val SmallHeight = 40.dp
private val DefaultIconSize = 20.dp
private val SmallIconSize = 18.dp
private val UnderlineOffset = 11.dp
private val UnderlineThickness = 2.dp
private const val LoadingAlpha = 0.85f
private const val LoadingRoundMillis = 1_000

/**
 * The design system's button (Figma "Button"), with the hand-drawn corners 12/14/12/15.
 *
 * A disabled button of any [variant] takes the look of the Figma Disabled variant in its own
 * [size], cannot be tapped and is announced as disabled (D21).
 * While [isLoading] it shows a ring in place of its [icon] and cannot be tapped (Figma 1.2); a
 * feature may also just disable the button while a request runs (D20). An optional [icon] sits before the
 * text, tinted like the text, except the Google logo, which keeps its own colors.
 */
@Composable
internal fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Primary,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    icon: DrawableResource? = null,
    isLoading: Boolean = false,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val look = buttonLook(variant, enabled, colors, CsuporkaTheme.shadows)
    val shape = RoundedCornerShape(
        topStart = radius.md,
        topEnd = radius.lg,
        bottomEnd = radius.md,
        bottomStart = radius.lgAlt,
    )
    val isTextLink = enabled && (variant == ButtonVariant.Text || variant == ButtonVariant.TextDanger)
    val horizontalPadding = when {
        isTextLink -> spacing.space8
        size == ButtonSize.Default -> spacing.space20
        else -> spacing.space14
    }
    val height = if (size == ButtonSize.Default) CsuporkaTheme.layout.touchTarget else SmallHeight
    val border = if (look.hasBorder) BorderStroke(CsuporkaTheme.strokes.default, colors.onSurface) else null

    // The 48-point touch slot is taken here, outside the drawn button, so that the shadow and the
    // underline follow the drawn shape of the 40-point Small button and not the slot.
    Box(
        modifier = modifier.minimumInteractiveComponentSize(),
        contentAlignment = Alignment.Center,
        propagateMinConstraints = true,
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Button(
                onClick = { if (!isLoading) onClick() },
                modifier = Modifier
                    .then(if (isLoading) Modifier.alpha(LoadingAlpha).semantics { disabled() } else Modifier)
                    .then(if (look.shadow != null) Modifier.csuporkaShadow(look.shadow, shape) else Modifier)
                    .then(if (look.underline != null) Modifier.underline(look.underline, inset = spacing.space8) else Modifier)
                    .heightIn(min = height),
                enabled = enabled,
                shape = shape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = look.container,
                    contentColor = look.content,
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.onSurfaceFaint,
                ),
                elevation = null,
                border = border,
                contentPadding = PaddingValues(horizontal = horizontalPadding),
            ) {
                if (isLoading) {
                    LoadingRing(Modifier.size(if (size == ButtonSize.Default) DefaultIconSize else SmallIconSize))
                    Spacer(Modifier.width(spacing.space8))
                } else if (icon != null) {
                    val keepsOwnColors = enabled && variant == ButtonVariant.Google
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(if (size == ButtonSize.Default) DefaultIconSize else SmallIconSize),
                        tint = if (keepsOwnColors) Color.Unspecified else LocalContentColor.current,
                    )
                    Spacer(Modifier.width(spacing.space8))
                }
                Text(text = text, style = CsuporkaTheme.typography.displayButtonSmall)
            }
        }
    }
}

/** Icon/spinner in the text's color. It turns, except under reduced motion. */
@Composable
private fun LoadingRing(modifier: Modifier) {
    val angle = if (CsuporkaTheme.reducedMotion) {
        null
    } else {
        rememberInfiniteTransition(label = "loading").animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(durationMillis = LoadingRoundMillis, easing = LinearEasing)),
            label = "angle",
        )
    }
    Icon(
        painter = painterResource(CsuporkaIcons.spinner),
        contentDescription = null,
        modifier = modifier.graphicsLayer { rotationZ = angle?.value ?: 0f },
    )
}

/** What a variant draws when enabled; a disabled button has only the Disabled colors. */
private class ButtonLook(
    val container: Color,
    val content: Color,
    val shadow: CsuporkaShadow? = null,
    val hasBorder: Boolean = false,
    val underline: Color? = null,
)

private fun buttonLook(
    variant: ButtonVariant,
    enabled: Boolean,
    colors: CsuporkaColors,
    shadows: CsuporkaShadows,
): ButtonLook {
    if (!enabled) return ButtonLook(container = colors.surfaceVariant, content = colors.onSurfaceFaint)
    return when (variant) {
        ButtonVariant.Primary -> ButtonLook(colors.primary, colors.onPrimary, shadows.button)
        ButtonVariant.Secondary -> ButtonLook(colors.background, colors.onSurface, shadows.buttonHoney, hasBorder = true)
        ButtonVariant.Honey -> ButtonLook(colors.honey, colors.onHoney, shadows.button)
        ButtonVariant.Danger -> ButtonLook(colors.rust, colors.onRust, shadows.button)
        ButtonVariant.Text -> ButtonLook(Color.Transparent, colors.onSurface, underline = colors.honey)
        ButtonVariant.TextDanger -> ButtonLook(Color.Transparent, colors.rust, underline = colors.rust)
        ButtonVariant.Google ->
            ButtonLook(colors.googleButton, colors.onGoogleButton, shadows.buttonHoney, hasBorder = true)
        ButtonVariant.Apple -> ButtonLook(colors.appleButton, colors.onAppleButton, shadows.buttonHoney)
    }
}

/** The text buttons' line under the content: 2 high, 11 below the middle, inside the [inset] padding. */
private fun Modifier.underline(color: Color, inset: Dp): Modifier = drawBehind {
    val insetPx = inset.toPx()
    val thickness = UnderlineThickness.toPx()
    val top = size.height / 2 + UnderlineOffset.toPx() - thickness / 2
    drawRect(color, topLeft = Offset(insetPx, top), size = Size(size.width - 2 * insetPx, thickness))
}

@Composable
private fun ButtonSamples(size: ButtonSize, enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space12)) {
        ButtonVariant.entries.forEach { variant ->
            AppButton(
                text = variant.name,
                onClick = {},
                variant = variant,
                size = size,
                enabled = enabled,
                icon = when (variant) {
                    ButtonVariant.Google -> CsuporkaIcons.google
                    ButtonVariant.Apple -> CsuporkaIcons.apple
                    else -> null
                },
            )
        }
        AppButton(text = "Hozzáadás", onClick = {}, size = size, enabled = enabled, icon = CsuporkaIcons.plus)
    }
}

@Preview(name = "Button, Default, light")
@Composable
private fun ButtonDefaultLightPreview() {
    CsuporkaPreview(darkTheme = false) { ButtonSamples(ButtonSize.Default, enabled = true) }
}

@Preview(name = "Button, Default, dark")
@Composable
private fun ButtonDefaultDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ButtonSamples(ButtonSize.Default, enabled = true) }
}

@Preview(name = "Button, Small, light")
@Composable
private fun ButtonSmallLightPreview() {
    CsuporkaPreview(darkTheme = false) { ButtonSamples(ButtonSize.Small, enabled = true) }
}

@Preview(name = "Button, Small, dark")
@Composable
private fun ButtonSmallDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ButtonSamples(ButtonSize.Small, enabled = true) }
}

@Preview(name = "Button, disabled, light")
@Composable
private fun ButtonDisabledLightPreview() {
    CsuporkaPreview(darkTheme = false) { ButtonSamples(ButtonSize.Default, enabled = false) }
}

@Preview(name = "Button, disabled, dark")
@Composable
private fun ButtonDisabledDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ButtonSamples(ButtonSize.Default, enabled = false) }
}

@Preview(name = "Button, Small, disabled, light")
@Composable
private fun ButtonSmallDisabledLightPreview() {
    CsuporkaPreview(darkTheme = false) { ButtonSamples(ButtonSize.Small, enabled = false) }
}

@Preview(name = "Button, Small, disabled, dark")
@Composable
private fun ButtonSmallDisabledDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ButtonSamples(ButtonSize.Small, enabled = false) }
}
