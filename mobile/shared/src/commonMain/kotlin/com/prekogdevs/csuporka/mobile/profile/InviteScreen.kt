package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.invite_body
import com.prekogdevs.csuporka.mobile.resources.invite_load_failed
import com.prekogdevs.csuporka.mobile.resources.invite_loading
import com.prekogdevs.csuporka.mobile.resources.invite_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Figma 6.4: the note starts at the margin line, 34 under the title. */
private val NoteTop = 34.dp

@Composable
internal fun InviteRoot(onBackClick: () -> Unit, viewModel: InviteViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    InviteScreen(state, viewModel::onAction, onBackClick)
}

/** Shows the household's invite, which another phone reads (Figma 6.4). */
@Composable
internal fun InviteScreen(state: InviteState, onAction: (InviteAction) -> Unit, onBackClick: () -> Unit) {
    AppPage(topBar = { AppBackTopBar(onBackClick = onBackClick) }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            AppPageTitle(
                title = stringResource(Res.string.invite_title),
                size = PageTitleSize.Title,
                subtitle = stringResource(Res.string.invite_body),
            )
            when {
                state.invite != null -> Box(
                    modifier = Modifier.fillMaxWidth().padding(
                        start = CsuporkaTheme.layout.marginColumn,
                        top = NoteTop,
                        end = CsuporkaTheme.layout.screenEdge,
                        bottom = CsuporkaTheme.spacing.space32,
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    QrNote(qrText = state.invite.code.toQrText(), caption = state.invite.householdName)
                }
                state.error == null -> AppLoading(caption = stringResource(Res.string.invite_loading))
                else -> AppLoadFailed(
                    title = stringResource(Res.string.invite_load_failed),
                    error = state.error,
                    onRetryClick = { onAction(InviteAction.OnRetryClick) },
                )
            }
        }
    }
}

@Composable
private fun InvitePreview(darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(640.dp)) {
            InviteScreen(InviteState(Invite(InviteCode("abc123"), "Teszt család")), onAction = {}, onBackClick = {})
        }
    }
}

@Preview(name = "Invite, light")
@Composable
private fun InviteLightPreview() = InvitePreview(darkTheme = false)

@Preview(name = "Invite, dark")
@Composable
private fun InviteDarkPreview() = InvitePreview(darkTheme = true)
