package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppBackTopBar
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEndNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppListRow
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoadFailed
import com.prekogdevs.csuporka.mobile.designsystem.component.AppLoading
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPage
import com.prekogdevs.csuporka.mobile.designsystem.component.AppPageTitle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppToastHost
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.component.PageTitleSize
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.profile.EventEffect
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.notifications_blocked
import com.prekogdevs.csuporka.mobile.resources.notifications_body
import com.prekogdevs.csuporka.mobile.resources.notifications_end_note
import com.prekogdevs.csuporka.mobile.resources.notifications_every_day
import com.prekogdevs.csuporka.mobile.resources.notifications_load_failed
import com.prekogdevs.csuporka.mobile.resources.notifications_loading
import com.prekogdevs.csuporka.mobile.resources.notifications_open_settings
import com.prekogdevs.csuporka.mobile.resources.notifications_reminder
import com.prekogdevs.csuporka.mobile.resources.notifications_save_failed
import com.prekogdevs.csuporka.mobile.resources.notifications_time
import com.prekogdevs.csuporka.mobile.resources.notifications_title
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** The time as the app writes it, such as 8:35. */
internal fun LocalTime.asClock(): String = "$hour:${minute.toString().padStart(2, '0')}"

@Composable
internal fun NotificationSettingsRoot(
    onBackClick: () -> Unit,
    onSaved: () -> Unit = {},
    viewModel: NotificationSettingsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val access = koinInject<NotificationAccessSource>().remember()
    val toasts = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    EventEffect(viewModel.events) { event ->
        when (event) {
            NotificationSettingsEvent.Saved -> onSaved()
            NotificationSettingsEvent.SaveFailed -> scope.launch {
                toasts.currentSnackbarData?.dismiss()
                toasts.showSnackbar(getString(Res.string.notifications_save_failed))
            }
        }
    }
    LaunchedEffect(viewModel) { viewModel.onAction(NotificationSettingsAction.OnShow) }
    NotificationSettingsScreen(state, viewModel::onAction, access, onBackClick, toasts)
}

/** Turns the reminder on and off and sets its time (Figma 7.2, 7.3 and 7.4). */
@Composable
internal fun NotificationSettingsScreen(
    state: NotificationSettingsState,
    onAction: (NotificationSettingsAction) -> Unit,
    access: NotificationAccess,
    onBackClick: () -> Unit,
    toasts: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(Modifier.fillMaxSize()) {
        AppPage(topBar = { AppBackTopBar(onBackClick = onBackClick) }) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(bottom = CsuporkaTheme.spacing.space24),
            ) {
                AppPageTitle(
                    title = stringResource(Res.string.notifications_title),
                    size = PageTitleSize.Title,
                    subtitle = stringResource(Res.string.notifications_body),
                )
                when {
                    state.settings != null -> Settings(state.settings, onAction, access)
                    state.error != null -> AppLoadFailed(
                        title = stringResource(Res.string.notifications_load_failed),
                        error = state.error,
                        onRetryClick = { onAction(NotificationSettingsAction.OnRetryClick) },
                    )
                    else -> AppLoading(caption = stringResource(Res.string.notifications_loading))
                }
            }
        }
        AppToastHost(
            hostState = toasts,
            modifier = Modifier.align(Alignment.BottomCenter),
            bottomOffset = CsuporkaTheme.spacing.space12,
        )
    }
    if (state.isTimeSheetOpen && state.settings != null) {
        ReminderTimeSheet(
            time = state.settings.time,
            onSave = { onAction(NotificationSettingsAction.OnTimeSave(it)) },
            onDismiss = { onAction(NotificationSettingsAction.OnTimeDismiss) },
        )
    }
}

@Composable
private fun Settings(
    settings: NotificationSettings,
    onAction: (NotificationSettingsAction) -> Unit,
    access: NotificationAccess,
) {
    val spacing = CsuporkaTheme.spacing
    val isBlocked = access.permission == NotificationPermission.BLOCKED
    // Without the permission no reminder comes, whatever is saved.
    val isOn = settings.isEnabled && when (access.permission) {
        NotificationPermission.UNKNOWN, NotificationPermission.ALLOWED -> true
        NotificationPermission.CAN_ASK, NotificationPermission.BLOCKED -> false
    }
    if (isBlocked) {
        AppNote(
            text = stringResource(Res.string.notifications_blocked),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = CsuporkaTheme.layout.pageEdge, top = spacing.space14, end = CsuporkaTheme.layout.pageEdge),
            tone = NoteTone.Rust,
            actionText = stringResource(Res.string.notifications_open_settings),
            onActionClick = access::openSettings,
        )
    }
    AppListRow(
        title = stringResource(Res.string.notifications_reminder),
        icon = CsuporkaIcons.bell,
        checked = isOn,
        onCheckedChange = { turnOn ->
            if (turnOn && access.permission == NotificationPermission.CAN_ASK) {
                access.ask { answer ->
                    if (answer == NotificationPermission.ALLOWED) {
                        onAction(NotificationSettingsAction.OnEnabledChange(true))
                    }
                }
            } else {
                onAction(NotificationSettingsAction.OnEnabledChange(turnOn))
            }
        },
        modifier = Modifier.padding(top = spacing.space14),
        enabled = !isBlocked,
    )
    AppListRow(
        title = stringResource(Res.string.notifications_time),
        icon = CsuporkaIcons.clock,
        onClick = { onAction(NotificationSettingsAction.OnTimeClick) },
        subtitle = stringResource(Res.string.notifications_every_day),
        value = settings.time.asClock(),
        isValueLarge = true,
        enabled = isOn,
    )
    AppEndNote(stringResource(Res.string.notifications_end_note), Modifier.padding(top = spacing.space4))
}

private class PreviewAccess(override val permission: NotificationPermission) : NotificationAccess {
    override val isExplained = true
    override fun markExplained() = Unit
    override fun ask(onAnswer: (NotificationPermission) -> Unit) = Unit
    override fun openSettings() = Unit
}

@Composable
private fun SettingsPreview(state: NotificationSettingsState, permission: NotificationPermission, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(500.dp)) {
            NotificationSettingsScreen(state, onAction = {}, access = PreviewAccess(permission), onBackClick = {})
        }
    }
}

private val previewState = NotificationSettingsState(NotificationSettings())

@Preview(name = "Notifications, light")
@Composable
private fun SettingsLightPreview() = SettingsPreview(previewState, NotificationPermission.ALLOWED, darkTheme = false)

@Preview(name = "Notifications, dark")
@Composable
private fun SettingsDarkPreview() = SettingsPreview(previewState, NotificationPermission.ALLOWED, darkTheme = true)

@Preview(name = "Notifications, blocked, light")
@Composable
private fun BlockedLightPreview() = SettingsPreview(previewState, NotificationPermission.BLOCKED, darkTheme = false)

@Preview(name = "Notifications, blocked, dark")
@Composable
private fun BlockedDarkPreview() = SettingsPreview(previewState, NotificationPermission.BLOCKED, darkTheme = true)

@Preview(name = "Notifications, failed, light")
@Composable
private fun SettingsFailedPreview() =
    SettingsPreview(NotificationSettingsState(error = DataError.Timeout), NotificationPermission.ALLOWED, darkTheme = false)
