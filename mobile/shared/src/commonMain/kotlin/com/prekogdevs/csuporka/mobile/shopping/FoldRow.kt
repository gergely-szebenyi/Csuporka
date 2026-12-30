package com.prekogdevs.csuporka.mobile.shopping

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NameWithValue
import com.prekogdevs.csuporka.mobile.designsystem.component.drawBottomLine
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.painterResource

/** Figma "Fold Row": the chevron before the title is 18 (no token). */
private val ChevronSize = 18.dp
private const val DOWN = 90f

/**
 * The title of a part of the list that a tap opens and folds (Figma "Fold Row"). The chevron points
 * down while it [isOpen]. It keeps the page's edges itself.
 */
@Composable
internal fun FoldRow(
    title: String,
    value: String?,
    isOpen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = null, indication = ripple(), role = Role.Button, onClick = onClick)
            // Screen readers say from these whether the part is open.
            .semantics {
                val toggle = {
                    onClick()
                    true
                }
                if (isOpen) collapse(action = toggle) else expand(action = toggle)
            }
            .padding(horizontal = CsuporkaTheme.layout.pageEdge)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .heightIn(min = CsuporkaTheme.layout.touchTarget)
            .padding(vertical = spacing.space4),
        horizontalArrangement = Arrangement.spacedBy(spacing.space8),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(CsuporkaIcons.chev),
            contentDescription = null,
            modifier = Modifier.size(ChevronSize).rotate(if (isOpen) DOWN else 0f),
            tint = colors.onSurface,
        )
        NameWithValue(
            gap = spacing.space8,
            modifier = Modifier.weight(1f),
            name = { Text(text = title, style = CsuporkaTheme.typography.bodyStrongSmall, color = colors.onSurface) },
            value = {
                if (value != null) {
                    Text(text = value, style = CsuporkaTheme.typography.labelDefault, color = colors.onSurfaceVariant)
                }
            },
        )
    }
}

@Composable
private fun FoldRowSamples() {
    Column(Modifier.width(324.dp)) {
        FoldRow(title = "Kipipálva", value = "3", isOpen = true, onClick = {})
        FoldRow(title = "Paprikás csirke nokedlivel", value = "1/4 megvan", isOpen = false, onClick = {})
        FoldRow(title = "Rántott hal krumplipürével", value = "link", isOpen = false, onClick = {})
        FoldRow(title = "Palacsinta", value = null, isOpen = false, onClick = {})
    }
}

@Preview(name = "Fold rows, light")
@Composable
private fun FoldRowsLightPreview() = CsuporkaPreview(darkTheme = false) { FoldRowSamples() }

@Preview(name = "Fold rows, dark")
@Composable
private fun FoldRowsDarkPreview() = CsuporkaPreview(darkTheme = true) { FoldRowSamples() }
