package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * The top bar of the main tabs (Figma "Top Bar", Type=Brand): the wordmark, and an optional
 * [action] on the right, such as an [AppIconButton] or a Small [AppButton].
 */
@Composable
internal fun AppBrandTopBar(
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    TopBarLayout(startPadding = CsuporkaTheme.spacing.space18, action = action, modifier = modifier) {
        Image(painter = painterResource(CsuporkaIcons.wordmark), contentDescription = null)
    }
}

/**
 * The top bar of a sub-page (Figma "Top Bar", Type=Back): the back arrow, announced as "Vissza",
 * goes one level up and loses nothing. An optional [action] sits on the right.
 */
@Composable
internal fun AppBackTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    TopBarLayout(startPadding = CsuporkaTheme.spacing.space8, action = action, modifier = modifier) {
        AppIconButton(
            icon = CsuporkaIcons.back,
            contentDescription = stringResource(Res.string.designsystem_back),
            onClick = onBackClick,
        )
    }
}

/**
 * The top bar of a task such as editing (Figma "Top Bar", Type=Close): the X, announced as
 * "Bezárás", cancels the task. The save action usually sits on the right as [action].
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
        action?.invoke()
    }
}

@Composable
private fun TopBarSamples() {
    Column(Modifier.width(393.dp)) {
        AppBrandTopBar()
        AppBrandTopBar(action = { AppIconButton(icon = CsuporkaIcons.bell, contentDescription = "Értesítések", onClick = {}) })
        AppBackTopBar(onBackClick = {})
        AppBackTopBar(
            onBackClick = {},
            action = { AppIconButton(icon = CsuporkaIcons.pen, contentDescription = "Szerkesztés", onClick = {}) },
        )
        AppCloseTopBar(
            onCloseClick = {},
            action = { AppButton(text = "Mentés", onClick = {}, size = ButtonSize.Small) },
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
