package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** Figma "Empty State": 26 above the picture, 10 between the parts (no tokens). */
private val EmptyStateTopPadding = 26.dp
private val EmptyStateGap = 10.dp

/** The illustration's size in Figma "Empty State" (Figma: "resize 100–120 at use"). */
private val EmptyStateIllustrationSize = 110.dp

/**
 * An empty state (Figma "Empty State"): an [illustration] from `CsuporkaIcons.Illustration`, the
 * [title], the [body] and an optional button, Honey unless [actionVariant] says otherwise. The
 * button is shown when [actionText] is given; [actionIcon] goes before its text. It carries the
 * [startInset] itself, so give it the full screen width.
 */
@Composable
internal fun AppEmptyState(
    illustration: DrawableResource,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    actionIcon: DrawableResource? = null,
    actionVariant: ButtonVariant = ButtonVariant.Honey,
    onActionClick: () -> Unit = {},
    startInset: Dp = CsuporkaTheme.layout.contentInset,
) {
    val spacing = CsuporkaTheme.spacing
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = startInset,
                end = CsuporkaTheme.layout.screenEdge,
                top = EmptyStateTopPadding,
            ),
        verticalArrangement = Arrangement.spacedBy(EmptyStateGap),
    ) {
        Image(
            painter = painterResource(illustration),
            contentDescription = null,
            modifier = Modifier.padding(bottom = spacing.space4).size(EmptyStateIllustrationSize),
        )
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = typography.displaySheet,
            color = colors.onSurface,
        )
        Text(text = body, style = typography.bodyRegular, color = colors.onSurfaceVariant)
        if (actionText != null) {
            AppButton(
                text = actionText,
                onClick = onActionClick,
                modifier = Modifier.padding(top = spacing.space8),
                variant = actionVariant,
                icon = actionIcon,
            )
        }
    }
}

@Composable
private fun EmptyStateSample(withAction: Boolean) {
    AppEmptyState(
        illustration = CsuporkaIcons.Illustration.pot,
        title = "Még nincsenek receptek",
        body = "Írd be a család kedvenceit, vagy ments el egy linket egy receptoldalról.",
        actionText = if (withAction) "Első recept hozzáadása" else null,
        actionIcon = CsuporkaIcons.plus,
    )
}

@Preview(name = "Empty State, light", widthDp = 393)
@Composable
private fun EmptyStateLightPreview() {
    CsuporkaPreview(darkTheme = false) { EmptyStateSample(withAction = true) }
}

@Preview(name = "Empty State, dark", widthDp = 393)
@Composable
private fun EmptyStateDarkPreview() {
    CsuporkaPreview(darkTheme = true) { EmptyStateSample(withAction = true) }
}

@Preview(name = "Empty State, no button", widthDp = 393)
@Composable
private fun EmptyStateNoButtonPreview() {
    CsuporkaPreview(darkTheme = false) { EmptyStateSample(withAction = false) }
}
