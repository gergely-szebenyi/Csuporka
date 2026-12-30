package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

/** The Figma List Row tones: Danger draws the title and the icon in rust. */
internal enum class ListRowTone { Default, Danger }

/** Figma "List Row": at least 54 high, the 22 icon at 30 in the margin, an 18 chevron (no tokens). */
private val ListRowMinHeight = 54.dp
private val ListRowIconStart = 30.dp
private val ListRowIconSize = 22.dp
private val ListRowChevronSize = 18.dp
private val ListRowTextGap = 1.dp
private const val DisabledRowAlpha = 0.45f

/**
 * A settings or menu row (Figma "List Row") that opens something: the [icon] in the margin, the
 * [title] with an optional [subtitle], an optional [value] and the chevron. The whole row is one
 * button. [isValueLarge] writes the value as the row's main content. A disabled row is pale.
 */
@Composable
internal fun AppListRow(
    title: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    showChevron: Boolean = true,
    tone: ListRowTone = ListRowTone.Default,
    isValueLarge: Boolean = false,
    enabled: Boolean = true,
) {
    ListRowLayout(
        title = title,
        icon = icon,
        subtitle = subtitle,
        tone = tone,
        modifier = modifier.alpha(if (enabled) 1f else DisabledRowAlpha),
        interaction = Modifier.clickable(
            interactionSource = null,
            indication = ripple(),
            enabled = enabled,
            onClick = onClick,
        ),
    ) {
        if (value != null) ListRowValue(value, isValueLarge)
        if (showChevron) {
            Icon(
                painter = painterResource(CsuporkaIcons.chev),
                contentDescription = null,
                tint = CsuporkaTheme.colors.onSurfaceVariant,
                modifier = Modifier.size(ListRowChevronSize),
            )
        }
    }
}

/**
 * A settings row with a toggle (Figma "List Row" with Show Toggle). The whole row is one switch
 * that screen readers announce with the [title] and its state (D34). In a disabled row only the toggle is pale.
 */
@Composable
internal fun AppListRow(
    title: String,
    icon: DrawableResource,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    tone: ListRowTone = ListRowTone.Default,
    enabled: Boolean = true,
) {
    ListRowLayout(
        title = title,
        icon = icon,
        subtitle = subtitle,
        tone = tone,
        modifier = modifier,
        interaction = Modifier.toggleable(
            value = checked,
            enabled = enabled,
            role = Role.Switch,
            interactionSource = null,
            indication = ripple(),
            onValueChange = onCheckedChange,
        ),
    ) {
        ToggleTrack(checked, Modifier.alpha(if (enabled) 1f else DisabledAlpha))
    }
}

@Composable
private fun ListRowLayout(
    title: String,
    icon: DrawableResource,
    subtitle: String?,
    tone: ListRowTone,
    modifier: Modifier,
    interaction: Modifier,
    trailing: @Composable RowScope.() -> Unit,
) {
    val colors = CsuporkaTheme.colors
    val layout = CsuporkaTheme.layout
    val accent = if (tone == ListRowTone.Danger) colors.rust else colors.onSurface
    val line = colors.outlineVariant
    val lineWidth = CsuporkaTheme.strokes.line
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = CsuporkaTheme.spacing.space16)
            .then(interaction)
            .drawBehind { drawBottomLine(line, lineWidth) }
            .heightIn(min = ListRowMinHeight)
            .padding(start = ListRowIconStart),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(ListRowIconSize),
        )
        Spacer(Modifier.width(layout.contentInset - ListRowIconStart - ListRowIconSize))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(ListRowTextGap)) {
            Text(text = title, style = CsuporkaTheme.typography.bodyStrongSmall, color = accent)
            if (subtitle != null) {
                Text(text = subtitle, style = CsuporkaTheme.typography.bodyCaption, color = colors.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(CsuporkaTheme.spacing.space12))
        Row(
            horizontalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space4),
            verticalAlignment = Alignment.CenterVertically,
            content = trailing,
        )
    }
}

@Composable
private fun ListRowValue(value: String, isLarge: Boolean) {
    Text(
        text = value,
        style = if (isLarge) CsuporkaTheme.typography.displayNote else CsuporkaTheme.typography.labelChip,
        color = if (isLarge) CsuporkaTheme.colors.onSurface else CsuporkaTheme.colors.onSurfaceVariant,
        maxLines = 1,
    )
}

@Composable
private fun ListRowSamples() {
    Column(Modifier.width(393.dp)) {
        AppListRow(title = "Receptek", icon = CsuporkaIcons.book, value = "14", onClick = {})
        AppListRow(title = "Receptek", icon = CsuporkaIcons.book, value = "14", onClick = {}, tone = ListRowTone.Danger)
        AppListRow(title = "Értesítések", icon = CsuporkaIcons.bell, subtitle = "Minden nap", checked = true, onCheckedChange = {})
        AppListRow(title = "Értesítések", icon = CsuporkaIcons.bell, checked = false, onCheckedChange = {})
        AppListRow(title = "Kijelentkezés", icon = CsuporkaIcons.out, onClick = {}, showChevron = false, tone = ListRowTone.Danger)
    }
}

@Preview(name = "List Row, light")
@Composable
private fun ListRowLightPreview() {
    CsuporkaPreview(darkTheme = false) { ListRowSamples() }
}

@Preview(name = "List Row, dark")
@Composable
private fun ListRowDarkPreview() {
    CsuporkaPreview(darkTheme = true) { ListRowSamples() }
}
