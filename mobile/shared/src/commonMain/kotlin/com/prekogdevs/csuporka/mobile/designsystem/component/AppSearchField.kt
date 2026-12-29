package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.painterResource

/** The search icon, which Figma draws at 19 points without a variable. */
private val SearchIconSize = 19.dp

/**
 * The pill-shaped search input with the search icon (Figma "Search Field"): 44 points tall, and
 * taller when a large system text size wraps the [placeholder].
 *
 * It edits [state], the query the feature holds, and shows [placeholder] while it is empty.
 * Figma draws no focus look for it, so focus changes only the cursor. Screen readers announce
 * [placeholder] as the input's name.
 */
@Composable
internal fun AppSearchField(
    state: TextFieldState,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val spacing = CsuporkaTheme.spacing
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(CsuporkaTheme.radius.xl)
    val textStart = spacing.space14 + SearchIconSize + spacing.space8

    BasicTextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CsuporkaTheme.layout.iconButton)
            .semantics { contentDescription = placeholder },
        textStyle = typography.bodyItem.copy(color = colors.onSurface),
        lineLimits = TextFieldLineLimits.SingleLine,
        cursorBrush = SolidColor(colors.honey),
        interactionSource = interactionSource,
        decorator = OutlinedTextFieldDefaults.decorator(
            state = state,
            enabled = true,
            lineLimits = TextFieldLineLimits.SingleLine,
            outputTransformation = null,
            interactionSource = interactionSource,
            placeholder = { Text(text = placeholder, style = typography.bodyItem, color = colors.onSurfaceFaint) },
            contentPadding = PaddingValues(start = textStart, end = spacing.space14),
            container = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.textFieldContainer, shape)
                        .border(CsuporkaTheme.strokes.default, colors.outline, shape),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Icon(
                        painter = painterResource(CsuporkaIcons.search),
                        contentDescription = null,
                        tint = colors.onSurfaceFaint,
                        modifier = Modifier.padding(start = spacing.space14).size(SearchIconSize),
                    )
                }
            },
        ),
    )
}

@Composable
private fun SearchFieldSamples() {
    Column(verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space20)) {
        AppSearchField(state = rememberTextFieldState(), placeholder = "Keresés a receptek között")
        AppSearchField(state = rememberTextFieldState("Paprikás"), placeholder = "Keresés a receptek között")
    }
}

@Preview(name = "Search Field, light")
@Composable
private fun SearchFieldLightPreview() {
    CsuporkaPreview(darkTheme = false) { SearchFieldSamples() }
}

@Preview(name = "Search Field, dark")
@Composable
private fun SearchFieldDarkPreview() {
    CsuporkaPreview(darkTheme = true) { SearchFieldSamples() }
}
