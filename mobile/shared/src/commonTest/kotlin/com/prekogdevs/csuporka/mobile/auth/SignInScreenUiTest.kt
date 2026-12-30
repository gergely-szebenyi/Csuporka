package com.prekogdevs.csuporka.mobile.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isLessThanOrEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SignInScreenUiTest {

    private var state by mutableStateOf(SignInState())
    private val tapped = mutableListOf<SignInProvider>()

    private val google = "Folytatás Google-fiókkal"
    private val apple = "Folytatás Apple-fiókkal"
    private val failure = "A bejelentkezés nem sikerült. Ellenőrizd az internetkapcsolatot, és próbáld újra."
    private val tagline = "Heti menü az egész háztartásnak."

    @Test
    fun eachProvider_hasAButton() = runComposeUiTest {
        show()
        onNodeWithText(google).performScrollTo().performClick()
        onNodeWithText(apple).performScrollTo().performClick()
        assertThat(tapped).containsExactly(SignInProvider.GOOGLE, SignInProvider.APPLE)
    }

    @Test
    fun aProviderThatIsNotOffered_hasNone() = runComposeUiTest {
        show(providers = listOf(SignInProvider.GOOGLE))
        onNodeWithText(google).assertExists()
        onNodeWithText(apple).assertDoesNotExist()
    }

    @Test
    fun whileItRuns_noButtonWorks() = runComposeUiTest {
        // The ring turns for ever, so the clock must not wait for it to end.
        mainClock.autoAdvance = false
        state = SignInState(running = SignInProvider.GOOGLE)
        show()
        mainClock.advanceTimeBy(100)
        onNodeWithText(google).assertDoesNotExist()
        onNodeWithText("Bejelentkezés…").assertIsNotEnabled().performClick()
        onNodeWithText(apple).assertIsNotEnabled().performClick()
        assertThat(tapped).isEmpty()
    }

    @Test
    fun aFailure_doesNotMoveTheRest() = runComposeUiTest {
        show(width = 393, height = 800)
        val before = onNodeWithText(tagline).getUnclippedBoundsInRoot()
        onNodeWithText(failure).assertDoesNotExist()
        state = SignInState(hasFailed = true)
        onNodeWithText(failure).assertExists()
        assertThat(onNodeWithText(tagline).getUnclippedBoundsInRoot()).isEqualTo(before)
    }

    @Test
    fun largeTextOnASmallPhone_canBeScrolled() = runComposeUiTest {
        state = SignInState(hasFailed = true)
        show(width = 320, height = 640, fontScale = 2f)
        listOf(tagline, failure, google, apple).zipWithNext().forEach { (upper, lower) ->
            assertThat(onNodeWithText(upper).getUnclippedBoundsInRoot().bottom)
                .isLessThanOrEqualTo(onNodeWithText(lower).getUnclippedBoundsInRoot().top)
        }
        onNodeWithText(apple).performScrollTo().assertIsDisplayed().performClick()
        assertThat(tapped).containsExactly(SignInProvider.APPLE)
    }

    private fun ComposeUiTest.show(
        providers: List<SignInProvider> = SignInProvider.entries,
        width: Int = 320,
        height: Int = 600,
        fontScale: Float = 1f,
    ) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
            CsuporkaTheme(darkTheme = false) {
                Box(Modifier.requiredSize(width.dp, height.dp)) { SignInScreen(state, providers, tapped::add) }
            }
        }
    }
}
