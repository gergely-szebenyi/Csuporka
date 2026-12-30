package com.prekogdevs.csuporka.mobile.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prekogdevs.csuporka.mobile.designsystem.component.AppButton
import com.prekogdevs.csuporka.mobile.designsystem.component.AppNote
import com.prekogdevs.csuporka.mobile.designsystem.component.ButtonVariant
import com.prekogdevs.csuporka.mobile.designsystem.component.CsuporkaPreview
import com.prekogdevs.csuporka.mobile.designsystem.component.NoteTone
import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.sign_in_app_name
import com.prekogdevs.csuporka.mobile.resources.sign_in_apple
import com.prekogdevs.csuporka.mobile.resources.sign_in_failed
import com.prekogdevs.csuporka.mobile.resources.sign_in_google
import com.prekogdevs.csuporka.mobile.resources.sign_in_privacy
import com.prekogdevs.csuporka.mobile.resources.sign_in_running
import com.prekogdevs.csuporka.mobile.resources.sign_in_tagline
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

/** Sizes Figma draws without a variable (1.1 to 1.3, and "Login" on the tablet). */
private val LogoSize = 108.dp
private val TaglineWidth = 280.dp
private val BottomPadding = 30.dp
private val WideBottomPadding = 120.dp
private val WideWidth = 440.dp
private val WideFrom = 600.dp

@Composable
internal fun SignInRoot(viewModel: SignInViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val window = rememberSignInWindow()
    SignInScreen(
        state = state,
        providers = offeredProviders,
        onProviderClick = { viewModel.onAction(SignInAction.OnProviderClick(it, window)) },
    )
}

/** The logo and a button for each of the [providers] (Figma 1.1, 1.2 and 1.3). */
@Composable
internal fun SignInScreen(
    state: SignInState,
    providers: List<SignInProvider>,
    onProviderClick: (SignInProvider) -> Unit,
) {
    val isWide = LocalWindowInfo.current.containerDpSize.width >= WideFrom
    val bottom = if (isWide) WideBottomPadding else BottomPadding
    BoxWithConstraints(
        // Figma measures the bottom padding from the window's edge, not from the system bar.
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing.union(WindowInsets(bottom = bottom))),
        contentAlignment = Alignment.TopCenter,
    ) {
        SignInLayout(
            minHeight = maxHeight,
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = WideWidth)
                .fillMaxWidth()
                .padding(horizontal = CsuporkaTheme.spacing.space28),
            hero = { Hero() },
            message = { if (state.hasFailed) SignInFailed() },
            footer = { Footer(state.running, providers, onProviderClick) },
        )
    }
}

/**
 * The [footer] at the bottom and the [hero] in the middle of the space above it. The [message] lies
 * right above the footer. It moves the hero only when it would touch it, so the logo does not jump.
 * Content that is higher than [minHeight] makes the layout higher.
 */
@Composable
private fun SignInLayout(
    minHeight: Dp,
    hero: @Composable () -> Unit,
    message: @Composable () -> Unit,
    footer: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    Layout(contents = listOf(hero, message, footer), modifier = modifier) { (heroes, messages, footers), constraints ->
        val loose = constraints.copy(minHeight = 0)
        val heroPart = heroes.map { it.measure(loose) }
        val messagePart = messages.map { it.measure(loose) }
        val footerPart = footers.map { it.measure(loose) }
        val heroHeight = heroPart.sumOf { it.height }
        val messageHeight = messagePart.sumOf { it.height }
        val footerHeight = footerPart.sumOf { it.height }

        val height = maxOf(minHeight.roundToPx(), heroHeight + messageHeight + footerHeight)
        val footerTop = height - footerHeight
        val messageTop = footerTop - messageHeight
        val heroTop = minOf((footerTop - heroHeight) / 2, messageTop - heroHeight)
        layout(constraints.maxWidth, height) {
            heroPart.forEach { it.placeRelative(0, heroTop) }
            messagePart.forEach { it.placeRelative(0, messageTop) }
            footerPart.forEach { it.placeRelative(0, footerTop) }
        }
    }
}

@Composable
private fun Hero() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(CsuporkaTheme.spacing.space10),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(painterResource(CsuporkaIcons.logoPot), contentDescription = null, modifier = Modifier.size(LogoSize))
        Image(painterResource(CsuporkaIcons.wordmarkLarge), contentDescription = stringResource(Res.string.sign_in_app_name))
        Text(
            text = stringResource(Res.string.sign_in_tagline),
            modifier = Modifier.widthIn(max = TaglineWidth),
            style = CsuporkaTheme.typography.bodyStrong,
            color = CsuporkaTheme.colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SignInFailed() {
    AppNote(
        text = stringResource(Res.string.sign_in_failed),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = CsuporkaTheme.spacing.space14)
            .semantics { liveRegion = LiveRegionMode.Polite },
        tone = NoteTone.Rust,
    )
}

@Composable
private fun Footer(
    running: SignInProvider?,
    providers: List<SignInProvider>,
    onProviderClick: (SignInProvider) -> Unit,
) {
    val spacing = CsuporkaTheme.spacing
    Column(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.space12)) {
            providers.forEach { provider ->
                val isRunning = provider == running
                AppButton(
                    text = stringResource(if (isRunning) Res.string.sign_in_running else provider.label),
                    onClick = { onProviderClick(provider) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = when (provider) {
                        SignInProvider.GOOGLE -> ButtonVariant.Google
                        SignInProvider.APPLE -> ButtonVariant.Apple
                    },
                    enabled = running == null || isRunning,
                    icon = when (provider) {
                        SignInProvider.GOOGLE -> CsuporkaIcons.google
                        SignInProvider.APPLE -> CsuporkaIcons.apple
                    },
                    isLoading = isRunning,
                )
            }
        }
        // A link once the notice has an address (D9).
        Text(
            text = stringResource(Res.string.sign_in_privacy),
            modifier = Modifier.fillMaxWidth().padding(top = spacing.space16),
            style = CsuporkaTheme.typography.bodyCaption,
            color = CsuporkaTheme.colors.onSurfaceFaint,
            textAlign = TextAlign.Center,
        )
    }
}

private val SignInProvider.label
    get() = when (this) {
        SignInProvider.GOOGLE -> Res.string.sign_in_google
        SignInProvider.APPLE -> Res.string.sign_in_apple
    }

@Composable
private fun SignInPreview(state: SignInState, darkTheme: Boolean) {
    CsuporkaPreview(darkTheme = darkTheme) {
        Box(Modifier.width(393.dp).height(800.dp)) {
            SignInScreen(state, SignInProvider.entries, onProviderClick = {})
        }
    }
}

@Preview(name = "Sign-in, light")
@Composable
private fun LightPreview() = SignInPreview(SignInState(), darkTheme = false)

@Preview(name = "Sign-in, dark")
@Composable
private fun DarkPreview() = SignInPreview(SignInState(), darkTheme = true)

@Preview(name = "Sign-in, running, light")
@Composable
private fun RunningLightPreview() = SignInPreview(SignInState(running = SignInProvider.GOOGLE), darkTheme = false)

@Preview(name = "Sign-in, running, dark")
@Composable
private fun RunningDarkPreview() = SignInPreview(SignInState(running = SignInProvider.GOOGLE), darkTheme = true)

@Preview(name = "Sign-in, failed, light")
@Composable
private fun FailedLightPreview() = SignInPreview(SignInState(hasFailed = true), darkTheme = false)

@Preview(name = "Sign-in, failed, dark")
@Composable
private fun FailedDarkPreview() = SignInPreview(SignInState(hasFailed = true), darkTheme = true)
