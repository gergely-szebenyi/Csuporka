package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_back
import com.prekogdevs.csuporka.mobile.resources.designsystem_close
import org.jetbrains.compose.resources.stringResource

/**
 * The top bar of a sub-page (Figma "Top Bar", Type=Back): the back arrow, announced as "Vissza",
 * goes one level up and loses nothing. An optional [action] sits on the right, and an optional
 * [middle], such as a search field, fills the room between them.
 */
@Composable
internal fun AppBackTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    middle: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    TopBarLayout(CsuporkaTheme.spacing.space8, action = action, modifier = modifier, middle = middle) {
        AppIconButton(
            icon = CsuporkaIcons.back,
            contentDescription = stringResource(Res.string.designsystem_back),
            onClick = onBackClick,
        )
    }
}

/**
 * The top bar of a task such as editing (Figma "Top Bar", Type=Close): the X, announced as
 * "Bezárás", cancels the task. The actions, such as saving, sit on the right as [action].
 */
@Composable
internal fun AppCloseTopBar(
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    TopBarLayout(startPadding = CsuporkaTheme.spacing.space8, action = action, modifier = modifier) {
        AppIconButton(
            icon = CsuporkaIcons.close,
            contentDescription = stringResource(Res.string.designsystem_close),
            onClick = onCloseClick,
        )
    }
}

/** Figma's top bar frame: padding 8 20 0 and the given start, at least 44 high, ends apart. */
@Composable
private fun TopBarLayout(
    startPadding: Dp,
    action: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    middle: (@Composable () -> Unit)? = null,
    leading: @Composable () -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CsuporkaTheme.layout.iconButton)
            .padding(start = startPadding, top = spacing.space8, end = spacing.space20),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        if (middle != null) Box(Modifier.weight(1f)) { middle() }
        action?.invoke()
    }
}

@Composable
private fun TopBarSamples() {
    Column(Modifier.width(393.dp)) {
        AppBackTopBar(onBackClick = {})
        AppBackTopBar(
            onBackClick = {},
            action = { AppIconButton(icon = CsuporkaIcons.pen, contentDescription = "Szerkesztés", onClick = {}) },
        )
        AppBackTopBar(
            onBackClick = {},
            middle = { AppSearchField(state = rememberTextFieldState(), placeholder = "Keresés a receptek között") },
            action = { AppIconButton(icon = CsuporkaIcons.close, contentDescription = "Keresés bezárása", onClick = {}) },
        )
        AppCloseTopBar(
            onCloseClick = {},
            action = { AppIconButton(icon = CsuporkaIcons.check, contentDescription = "Mentés", onClick = {}) },
        )
    }
}

@Preview(name = "Top Bar, light")
@Composable
private fun TopBarLightPreview() {
    CsuporkaPreview(darkTheme = false) { TopBarSamples() }
}

@Preview(name = "Top Bar, dark")
@Composable
private fun TopBarDarkPreview() {
    CsuporkaPreview(darkTheme = true) { TopBarSamples() }
}
