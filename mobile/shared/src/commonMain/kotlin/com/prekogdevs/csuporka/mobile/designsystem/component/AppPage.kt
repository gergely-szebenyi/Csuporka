package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** The widest a page gets (Figma's tablet frames, "600 Pane"). */
private val PageMaxWidth = 600.dp

/**
 * The frame of a screen: the [topBar], if it has one, and below it the [content]. The bar stays in
 * place while the content scrolls. In a wide window the page is 600 wide and centered.
 *
 * It draws no background and takes no insets: `App()` draws it, and `AppNavigation` pads
 * the screens.
 */
@Composable
internal fun AppPage(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = PageMaxWidth).fillMaxSize()) {
            topBar()
            Box(Modifier.weight(1f).fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
private fun PageSample() {
    AppPage(
        topBar = { AppBackTopBar(onBackClick = {}) },
        modifier = Modifier.width(393.dp).height(300.dp),
    ) {
        AppPageTitle(title = "Receptek", subtitle = "14 recept a háztartásban")
    }
}

@Preview(name = "Page, light")
@Composable
private fun PageLightPreview() {
    CsuporkaPreview(darkTheme = false) { PageSample() }
}

@Preview(name = "Page, dark")
@Composable
private fun PageDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PageSample() }
}
