package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.component.AppListRow
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.recipes_title
import com.prekogdevs.csuporka.mobile.resources.tab_profile
import org.jetbrains.compose.resources.stringResource

/**
 * Stands in for the Profil tab until `app-household-ui` replaces it. The row "Receptek" is the way
 * to the recipe collection until then. It draws no background of its own: the paper that `App()`
 * draws under the whole window shows through.
 */
@Composable
fun ProfilePlaceholderScreen(onOpenRecipes: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(Res.string.tab_profile),
            style = CsuporkaTheme.typography.displayTitle,
            color = CsuporkaTheme.colors.onSurface,
        )
        // As tall as the space above, so the label stays in the middle.
        Box(Modifier.weight(1f).padding(top = CsuporkaTheme.spacing.space20)) {
            AppListRow(
                title = stringResource(Res.string.recipes_title),
                icon = CsuporkaIcons.book,
                onClick = onOpenRecipes,
            )
        }
    }
}
