package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.tab_profile
import org.jetbrains.compose.resources.stringResource

/**
 * Stands in for the Profil tab until its feature chunk replaces it. It draws no background of
 * its own: the paper that `App()` draws under the whole window shows through.
 */
@Composable
fun ProfilePlaceholderScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(Res.string.tab_profile),
            style = CsuporkaTheme.typography.displayTitle,
            color = CsuporkaTheme.colors.onSurface,
        )
    }
}
