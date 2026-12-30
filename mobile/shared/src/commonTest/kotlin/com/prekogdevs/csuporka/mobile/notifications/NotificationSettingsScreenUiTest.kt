package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import kotlin.test.Test
import kotlinx.datetime.LocalTime

@OptIn(ExperimentalTestApi::class)
class NotificationSettingsScreenUiTest {

    private var state by mutableStateOf(NotificationSettingsState(NotificationSettings()))
    private val access = FakeNotificationAccess()
    private val actions = mutableListOf<NotificationSettingsAction>()

    private val reminder = "Emlékeztető üres napokra"
    private val time = "Időpont"

    @Test
    fun allowed_bothRowsWork() = runComposeUiTest {
        show()
        onNodeWithText(reminder).assertIsOn().performClick()
        onNodeWithText("10:00").assertIsDisplayed()
        onNodeWithText(time).performClick()
        assertThat(actions).containsExactly(
            NotificationSettingsAction.OnEnabledChange(false),
            NotificationSettingsAction.OnTimeClick,
        )
    }

    @Test
    fun turnedOff_theTimeCannotBeChanged() = runComposeUiTest {
        state = NotificationSettingsState(NotificationSettings(isEnabled = false))
        show()
        onNodeWithText(reminder).assertIsOff().assertIsEnabled()
        onNodeWithText(time).assertIsNotEnabled()
    }

    @Test
    fun blocked_onlyThePhonesSettingsHelp_andAllowingThemIsNoticed() = runComposeUiTest {
        access.permission = NotificationPermission.BLOCKED
        show()
        onNodeWithText(reminder).assertIsOff().assertIsNotEnabled()
        onNodeWithText(time).assertIsNotEnabled()
        onNodeWithText("Beállítások megnyitása").performClick()
        assertThat(access.openedSettings).isEqualTo(1)

        access.permission = NotificationPermission.ALLOWED
        onNodeWithText("Beállítások megnyitása").assertDoesNotExist()
        onNodeWithText(reminder).assertIsOn().assertIsEnabled()
    }

    @Test
    fun withoutAPermission_turningOnAsksTheSystemFirst() = runComposeUiTest {
        state = NotificationSettingsState(NotificationSettings(isEnabled = false))
        access.permission = NotificationPermission.CAN_ASK
        show()
        onNodeWithText(reminder).assertIsOff().performClick()
        assertThat(access.asked).isEqualTo(1)
        assertThat(actions).containsExactly(NotificationSettingsAction.OnEnabledChange(true))
    }

    @Test
    fun refusedInTheSystemsWindow_nothingIsTurnedOn() = runComposeUiTest {
        access.permission = NotificationPermission.CAN_ASK
        access.answer = NotificationPermission.BLOCKED
        show()
        onNodeWithText(reminder).performClick()
        assertThat(actions).isEmpty()
        onNodeWithText("Beállítások megnyitása").assertIsDisplayed()
    }

    @Test
    fun failedLoad_canBeTriedAgain() = runComposeUiTest {
        state = NotificationSettingsState(error = DataError.NoConnection)
        show()
        onNodeWithText("Most nem érjük el a beállításokat").assertExists()
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()
        assertThat(actions).containsExactly(NotificationSettingsAction.OnRetryClick)
    }

    @Test
    fun wheel_savesWhatIsInTheMiddle() = runComposeUiTest {
        showSheet(LocalTime(10, 0))
        onNodeWithContentDescription("Óra").assertValue("10")
        // The number right below the middle.
        onNodeWithContentDescription("Óra").performTouchInput { click(center.copy(y = center.y + height / 5f)) }
        onNodeWithContentDescription("Óra").assertValue("11")
        onNodeWithContentDescription("Perc").performSemanticsAction(SemanticsActions.SetProgress) { setProgress -> assertThat(setProgress(7f)).isTrue() }
        onNodeWithContentDescription("Perc").assertValue("35")
        onNodeWithText("Mentés").performScrollTo().performClick()
        assertThat(actions).containsExactly(NotificationSettingsAction.OnTimeSave(LocalTime(11, 35)))
    }

    @Test
    fun wheel_goesRound() = runComposeUiTest {
        showSheet(LocalTime(23, 55))
        listOf("Óra", "Perc").forEach { column ->
            onNodeWithContentDescription(column).performTouchInput { click(center.copy(y = center.y + height / 5f)) }
            onNodeWithContentDescription(column).assertValue("0")
        }
        onNodeWithText("Mentés").performScrollTo().performClick()
        assertThat(actions).containsExactly(NotificationSettingsAction.OnTimeSave(LocalTime(0, 0)))
    }

    @Test
    fun wheel_stopsOnANumberAfterADrag() = runComposeUiTest {
        showSheet(LocalTime(10, 0))
        onNodeWithContentDescription("Óra").performTouchInput {
            // Two and a bit rows, slowly.
            swipeUp(startY = center.y, endY = center.y - height * 0.44f, durationMillis = 1500)
        }
        waitForIdle()
        onNodeWithContentDescription("Óra").assert(!SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "10"))
        onNodeWithText("Mentés").performScrollTo().performClick()
        val saved = actions.filterIsInstance<NotificationSettingsAction.OnTimeSave>().single().time
        onNodeWithContentDescription("Óra").assertValue(saved.hour.toString())
    }

    @Test
    fun onASmallPhoneWithTheLargestText_everythingCanBeReached() = runComposeUiTest {
        access.permission = NotificationPermission.BLOCKED
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                CsuporkaTheme(darkTheme = false) { Box(Modifier.requiredSize(320.dp, 640.dp)) { Screen() } }
            }
        }
        onNodeWithText("Beállítások megnyitása").performScrollTo().assertIsDisplayed()
        onNodeWithText("csak akkor jön, ha tényleg van üres nap").performScrollTo().assertIsDisplayed()
    }

    private fun SemanticsNodeInteraction.assertValue(value: String) =
        assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, value))

    private fun ComposeUiTest.showSheet(start: LocalTime) {
        state = NotificationSettingsState(NotificationSettings(time = start), isTimeSheetOpen = true)
        show()
    }

    private fun ComposeUiTest.show() = setContent { CsuporkaTheme(darkTheme = false) { Screen() } }

    @Composable
    private fun Screen() = NotificationSettingsScreen(state, { actions += it }, access, onBackClick = {})
}
