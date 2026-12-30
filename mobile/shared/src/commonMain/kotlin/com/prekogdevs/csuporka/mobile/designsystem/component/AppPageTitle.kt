package com.prekogdevs.csuporka.mobile.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.designsystem.theme.LocalSizeVariant
import com.prekogdevs.csuporka.mobile.designsystem.theme.SizeVariant

/** The two title sizes of Figma's Page Title: Hero on the main tabs, Title on sub-pages. */
internal enum class PageTitleSize { Hero, Title }

/**
 * A screen's title block (Figma "Page Title"): an optional [date] above the [title] and an
 * optional [subtitle] below it. On a small phone the title takes the Compact size of the same
 * [size] (D10). The title wraps when it is long. It stands [startInset] from the start edge.
 */
@Composable
internal fun AppPageTitle(
    title: String,
    modifier: Modifier = Modifier,
    size: PageTitleSize = PageTitleSize.Hero,
    date: String? = null,
    subtitle: String? = null,
    startInset: Dp = CsuporkaTheme.layout.contentInset,
) {
    val colors = CsuporkaTheme.colors
    val typography = CsuporkaTheme.typography
    val spacing = CsuporkaTheme.spacing
    val compact = CsuporkaTheme.sizeVariant == SizeVariant.Small
    val titleStyle = when (size) {
        PageTitleSize.Hero -> if (compact) typography.displayHeroCompact else typography.displayHero
        PageTitleSize.Title -> if (compact) typography.displayTitleCompact else typography.displayTitle
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startInset, top = spacing.space20, end = spacing.space20),
        verticalArrangement = Arrangement.spacedBy(spacing.space2),
    ) {
        if (date != null) {
            Text(text = date, style = typography.labelChip, color = colors.onSurfaceVariant)
        }
        Text(text = title, style = titleStyle, color = colors.onSurface)
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = typography.bodyRegular,
                color = colors.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(top = spacing.space6),
            )
        }
    }
}

@Composable
private fun PageTitleSamples() {
    Column(Modifier.width(393.dp)) {
        AppPageTitle(title = "Ez a hét", date = "Szombat, december 5.")
        AppPageTitle(title = "Receptek", size = PageTitleSize.Title, subtitle = "14 recept a háztartásban")
        AppPageTitle(title = "Rakott krumpli kolbásszal és tejföllel, ahogy nagymama csinálta", size = PageTitleSize.Title)
    }
}

@Composable
private fun CompactPageTitleSamples() {
    CompositionLocalProvider(LocalSizeVariant provides SizeVariant.Small) {
        Column(Modifier.width(360.dp)) {
            AppPageTitle(title = "Ez a hét", date = "Szombat, december 5.")
            AppPageTitle(title = "Receptek", size = PageTitleSize.Title)
        }
    }
}

@Preview(name = "Page Title, light")
@Composable
private fun PageTitleLightPreview() {
    CsuporkaPreview(darkTheme = false) { PageTitleSamples() }
}

@Preview(name = "Page Title, dark")
@Composable
private fun PageTitleDarkPreview() {
    CsuporkaPreview(darkTheme = true) { PageTitleSamples() }
}

@Preview(name = "Page Title, small phone, light")
@Composable
private fun PageTitleCompactLightPreview() {
    CsuporkaPreview(darkTheme = false) { CompactPageTitleSamples() }
}

@Preview(name = "Page Title, small phone, dark")
@Composable
private fun PageTitleCompactDarkPreview() {
    CsuporkaPreview(darkTheme = true) { CompactPageTitleSamples() }
}
