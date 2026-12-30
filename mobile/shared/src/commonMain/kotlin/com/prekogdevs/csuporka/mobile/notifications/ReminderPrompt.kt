package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppEmptyState
import com.prekogdevs.csuporka.mobile.designsystem.component.AppMarginLine
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.reminder_prompt_body
import com.prekogdevs.csuporka.mobile.resources.reminder_prompt_not_now
import com.prekogdevs.csuporka.mobile.resources.reminder_prompt_title
import com.prekogdevs.csuporka.mobile.resources.reminder_prompt_turn_on
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

/** Figma 7.1: the space above the picture, above the buttons and above the margin line. */
private val PictureTop = 84.dp
private val ButtonsTop = 30.dp
private val MarginLineTop = 240.dp
private val PromptMaxWidth = 600.dp

/**
 * Explains the reminder before the system asks about it, and shows [content] afterwards. When the
 * user has answered on this device, or the system has nothing to ask, [content] comes at once.
 */
@Composable
internal fun ReminderPrompt(viewModel: ReminderViewModel = koinViewModel(), content: @Composable () -> Unit) {
    val access = koinInject<NotificationAccessSource>().remember()
    // Once shown, the content stays, whatever happens to the permission.
    var isPassed by rememberSaveable { mutableStateOf(false) }
    val hasNothingToAsk = when (access.permission) {
        NotificationPermission.UNKNOWN, NotificationPermission.CAN_ASK -> false
        NotificationPermission.ALLOWED, NotificationPermission.BLOCKED -> true
    }
    val showsContent = isPassed || access.isExplained || hasNothingToAsk
    LaunchedEffect(showsContent) { if (showsContent) isPassed = true }
    when {
        showsContent -> content()
        access.permission == NotificationPermission.CAN_ASK -> ReminderPromptScreen(
            onTurnOnClick = { access.ask { access.markExplained() } },
            onNotNowClick = {
                viewModel.onNotNow()
                access.markExplained()
            },
        )
    }
}

/** What the reminder is and the two answers (Figma 7.1). */
@Composable
internal fun ReminderPromptScreen(onTurnOnClick: () -> Unit, onNotNowClick: () -> Unit) {
    val spacing = CsuporkaTheme.spacing
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)),
        contentAlignment = Alignment.TopCenter,
    ) {
        val minHeight = maxHeight
        Box(
            Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = PromptMaxWidth)
                .fillMaxWidth()
                .heightIn(min = minHeight),
        ) {
            Box(Modifier.matchParentSize()) {
                AppMarginLine(Modifier.padding(start = CsuporkaTheme.layout.marginLine, top = MarginLineTop))
            }
            Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))) {
                AppEmptyState(
                    illustration = CsuporkaIcons.Illustration.bell,
                    title = stringResource(Res.string.reminder_prompt_title),
                    body = stringResource(Res.string.reminder_prompt_body),
                    modifier = Modifier.padding(top = PictureTop),
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(
                        start = CsuporkaTheme.layout.contentInset,
                        top = ButtonsTop,
                        end = CsuporkaTheme.layout.screenEdge,
                        bottom = spacing.space24,
                    ),
                    verticalArrangement = Arrangement.spacedBy(spacing.space12),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AppButton(
                        text = stringResource(Res.string.reminder_prompt_turn_on),
                        onClick = onTurnOnClick,
                        modifier = Modifier.fillMaxWidth(),
                        variant = ButtonVariant.Honey,
                    )
                    AppButton(
                        text = stringResource(Res.string.reminder_prompt_not_now),
                        onClick = onNotNowClick,
                        variant = ButtonVariant.Text,
                    )
                }
            }
        }
    }
}

@Composable
private fun PromptPreview(darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(700.dp)) { ReminderPromptScreen(onTurnOnClick = {}, onNotNowClick = {}) }
    }
}

@Preview(name = "Reminder explained, light")
@Composable
private fun PromptLightPreview() = PromptPreview(darkTheme = false)

@Preview(name = "Reminder explained, dark")
@Composable
private fun PromptDarkPreview() = PromptPreview(darkTheme = true)
