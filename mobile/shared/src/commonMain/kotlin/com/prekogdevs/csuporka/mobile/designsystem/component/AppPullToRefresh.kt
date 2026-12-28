package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.designsystem_refreshing
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** The refresh icon's size in Figma "Pull to Refresh" (22, no token). */
private val RefreshIconSize = 22.dp

/**
 * Pull to refresh (D26): the Material 3 gesture and threshold, with the Figma "Pull to Refresh"
 * indicator. Pulling slides the indicator in from above and pushes [content] down by its height,
 * as Figma shows it in the flow above the rows. Past the threshold, letting go calls [onRefresh];
 * the indicator then stays, still, until the feature sets [isRefreshing] back to false.
 *
 * Put it around the part of the screen that moves, with a scrollable [content].
 */
@Composable
internal fun AppPullToRefresh(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    val indicatorHeight = remember { mutableIntStateOf(0) }
    val progress = { state.distanceFraction.coerceIn(0f, 1f) }
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.clipToBounds(),
        state = state,
        indicator = {
            RefreshIndicator(
                state = state,
                isRefreshing = isRefreshing,
                progress = progress,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .onSizeChanged { indicatorHeight.intValue = it.height },
            )
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(0, (progress() * indicatorHeight.intValue).toInt()) },
            content = content,
        )
    }
}

@Composable
private fun RefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val isPulled by remember(state) { derivedStateOf { state.distanceFraction > 0f } }
    if (!isRefreshing && !isPulled) return
    val colors = CsuporkaTheme.colors
    val spacing = CsuporkaTheme.spacing
    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = (progress() - 1f) * size.height }
            .padding(top = spacing.space10, bottom = spacing.space10),
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(CsuporkaIcons.refresh),
            contentDescription = null,
            tint = colors.honeyText,
            modifier = Modifier.size(RefreshIconSize),
        )
        Text(
            text = stringResource(Res.string.designsystem_refreshing),
            style = CsuporkaTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
        )
    }
}

@Composable
private fun PullToRefreshSample() {
    AppPullToRefresh(isRefreshing = true, onRefresh = {}, modifier = Modifier.size(width = 361.dp, height = 220.dp)) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space12),
        ) {
            AppNote(text = "Csütörtökre már van recept.")
            AppNote(text = "Pénteken még nincs recept.", tone = NoteTone.Rust)
        }
    }
}

@Preview(name = "Pull to Refresh, refreshing, light", widthDp = 393)
@Composable
private fun PullToRefreshLightPreview() {
    CsuporkaPreview(darkTheme = false) { PullToRefreshSample() }
}

@Preview(name = "Pull to Refresh, refreshing, dark", widthDp = 393)
@Composable
private fun PullToRefreshDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PullToRefreshSample() }
}
