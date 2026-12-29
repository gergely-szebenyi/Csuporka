package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.csuporkaShadow
import org.jetbrains.compose.resources.painterResource

/** Sizes Figma draws without a variable: the minimum heights and the warn icon. */
private val SingleMinHeight = 48.dp
private val MultilineMinHeight = 92.dp
private val ErrorIconSize = 15.dp

/**
 * A labeled text input with the hand-drawn corners 10/13/10/12 (Figma "Field").
 *
 * The [label] sits above the input. The input edits [state], the text the feature holds, and
 * shows [placeholder] while it is empty. Focus gives it the ink border and the honey shadow.
 * When [isError] is set, the border turns rust and [errorMessage], if given, appears below with
 * the warn icon. An optional [hint] sits below everything. [multiline] gives the 92-point tall
 * input that wraps. A [labelNote], such as "(nem kötelező)", follows the label in a lighter look.
 *
 * Screen readers reach the label and the error message through the input itself, so the texts
 * drawn above and below it are hidden from them.
 */
@Composable
internal fun AppTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    hint: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    multiline: Boolean = false,
    labelNote: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val spacing = CsuporkaTheme.spacing
    val radius = CsuporkaTheme.radius
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(
        topStart = radius.sm,
        topEnd = radius.mdAlt,
        bottomEnd = radius.sm,
        bottomStart = radius.md,
    )
    val borderColor = when {
        isError -> colors.rust
        focused -> colors.onSurface
        else -> colors.outline
    }
    val shownError = errorMessage?.takeIf { isError }
    val lineLimits = if (multiline) TextFieldLineLimits.MultiLine() else TextFieldLineLimits.SingleLine

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.space6),
    ) {
        Text(
            text = fieldLabel(label, labelNote),
            style = typography.labelDefault,
            color = colors.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().semantics { hideFromAccessibility() },
        )
        BasicTextField(
            state = state,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (multiline) MultilineMinHeight else SingleMinHeight)
                .semantics {
                    contentDescription = label
                    if (shownError != null) error(shownError)
                },
            textStyle = (if (multiline) typography.bodyRegular else typography.bodyItem)
                .copy(color = colors.onSurface),
            keyboardOptions = keyboardOptions,
            lineLimits = lineLimits,
            cursorBrush = SolidColor(colors.honey),
            interactionSource = interactionSource,
            decorator = OutlinedTextFieldDefaults.decorator(
                state = state,
                enabled = true,
                lineLimits = lineLimits,
                outputTransformation = null,
                interactionSource = interactionSource,
                isError = isError,
                placeholder = placeholder?.let {
                    { Text(text = it, style = typography.bodyRegular, color = colors.onSurfaceFaint) }
                },
                contentPadding = PaddingValues(horizontal = spacing.space14, vertical = spacing.space12),
                container = {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .then(
                                if (focused && !isError) {
                                    Modifier.csuporkaShadow(CsuporkaTheme.shadows.buttonHoney, shape)
                                } else {
                                    Modifier
                                },
                            )
                            .background(colors.textFieldContainer, shape)
                            .border(CsuporkaTheme.strokes.default, borderColor, shape),
                    )
                },
            ),
        )
        if (shownError != null) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.space4),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics { hideFromAccessibility() },
            ) {
                Icon(
                    painter = painterResource(CsuporkaIcons.warn),
                    contentDescription = null,
                    tint = colors.rust,
                    modifier = Modifier.size(ErrorIconSize),
                )
                Text(text = shownError, style = typography.labelSmall, color = colors.rust)
            }
        }
        if (hint != null) {
            Text(
                text = hint,
                style = typography.bodyCaption,
                color = colors.onSurfaceFaint,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** A field's [label] with an optional lighter [note] after it, for a text in the `labelDefault` style. */
@Composable
internal fun fieldLabel(label: String, note: String? = null): AnnotatedString {
    val noteStyle = SpanStyle(color = CsuporkaTheme.colors.onSurfaceFaint, fontWeight = FontWeight.SemiBold)
    return buildAnnotatedString {
        append(label)
        if (note != null) withStyle(noteStyle) { append(" $note") }
    }
}

private const val SampleLabel = "Háztartás neve"
private const val SampleValue = "Teszt család"
private const val SampleError = "Add meg a recept nevét."
private const val SampleHint = "A tagok ezt látják majd a profiljukban."

@Composable
private fun FieldSamples(multiline: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space20)) {
        AppTextField(state = rememberTextFieldState(SampleValue), label = SampleLabel, multiline = multiline)
        AppTextField(
            state = rememberTextFieldState(),
            label = SampleLabel,
            placeholder = SampleValue,
            multiline = multiline,
        )
        AppTextField(
            state = rememberTextFieldState(),
            label = SampleLabel,
            isError = true,
            errorMessage = SampleError,
            multiline = multiline,
        )
        AppTextField(
            state = rememberTextFieldState(SampleValue),
            label = SampleLabel,
            hint = SampleHint,
            multiline = multiline,
        )
    }
}

@Preview(name = "Field, single, light")
@Composable
private fun FieldSingleLightPreview() {
    CsuporkaPreview(darkTheme = false) { FieldSamples(multiline = false) }
}

@Preview(name = "Field, single, dark")
@Composable
private fun FieldSingleDarkPreview() {
    CsuporkaPreview(darkTheme = true) { FieldSamples(multiline = false) }
}

@Preview(name = "Field, multiline, light")
@Composable
private fun FieldMultilineLightPreview() {
    CsuporkaPreview(darkTheme = false) { FieldSamples(multiline = true) }
}

@Preview(name = "Field, multiline, dark")
@Composable
private fun FieldMultilineDarkPreview() {
    CsuporkaPreview(darkTheme = true) { FieldSamples(multiline = true) }
}
