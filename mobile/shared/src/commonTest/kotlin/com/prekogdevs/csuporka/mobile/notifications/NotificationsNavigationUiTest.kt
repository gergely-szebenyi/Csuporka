package com.prekogdevs.csuporka.mobile.notifications

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.navigation.NavHostController
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.app.App
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.SUB_SCREEN_TEXT
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.firstScreen
import com.prekogdevs.csuporka.mobile.app.openSubScreen
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.auth.AuthRepository
import com.prekogdevs.csuporka.mobile.auth.FakeAuthRepository
import com.prekogdevs.csuporka.mobile.auth.SessionState
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** Uses the explanation, the settings and the taps on reminders in the app, with its own Koin modules. */
@OptIn(ExperimentalTestApi::class)
class NotificationsNavigationUiTest {

    private val access = FakeNotificationAccess(NotificationPermission.CAN_ASK)
    private val auth = FakeAuthRepository()
    private val repository = FakeNotificationRepository()
    private val push = PushMessages()
    private lateinit var navController: NavHostController

    private val question = "Szóljunk, ha üres napok vannak?"

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun notNow_asksNothing_turnsTheReminderOff_andDoesNotComeAgain() = runComposeUiTest {
        showApp()
        onNodeWithText(question).assertIsDisplayed()
        onNodeWithText("Tervező").assertDoesNotExist()
        onNodeWithText("Most nem").performScrollTo().performClick()

        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        assertThat(access.asked).isEqualTo(0)
        assertThat(repository.settings).isEqualTo(Result.Success(NotificationSettings(isEnabled = false)))

        auth.session.value = SessionState.SIGNED_OUT
        waitForIdle()
        auth.session.value = SessionState.SIGNED_IN
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        onNodeWithText(question).assertDoesNotExist()
    }

    @Test
    fun turnOn_opensTheSystemsQuestion_andTheAppGoesOnAfterARefusal() = runComposeUiTest {
        access.answer = NotificationPermission.BLOCKED
        showApp()
        onNodeWithText("Értesítések bekapcsolása").performScrollTo().performClick()
        assertThat(access.asked).isEqualTo(1)
        assertThat(access.isExplained).isTrue()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()

        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Értesítések").performScrollTo().performClick()
        onNodeWithText("Beállítások megnyitása").assertIsDisplayed()
    }

    @Test
    fun nothingToAsk_noExplanation() = runComposeUiTest {
        access.permission = NotificationPermission.ALLOWED
        showApp()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        assertThat(access.isExplained).isFalse()
    }

    @Test
    fun beforeThePhoneHasTold_nothingIsShown() = runComposeUiTest {
        access.permission = NotificationPermission.UNKNOWN
        showApp()
        onNodeWithText(question).assertDoesNotExist()
        onNodeWithText("Tervező").assertDoesNotExist()
        access.permission = NotificationPermission.CAN_ASK
        onNodeWithText(question).assertIsDisplayed()
    }

    @Test
    fun profile_showsTheReminder_andFollowsTheSettings() = runComposeUiTest {
        access.permission = NotificationPermission.ALLOWED
        showApp()
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("10:00").performScrollTo().assertIsDisplayed()
        onNodeWithText("Értesítések").performScrollTo().performClick()
        onNodeWithText("Emlékeztető üres napokra").performClick()
        onNodeWithContentDescription("Vissza").performClick()
        onNodeWithText("Kikapcsolva").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun failedSave_putsTheSwitchBack_andSaysSo() = runComposeUiTest {
        access.permission = NotificationPermission.ALLOWED
        repository.settings = Result.Success(NotificationSettings(isEnabled = false))
        repository.saveAnswer = Result.Error(DataError.NoConnection)
        showApp()
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Értesítések").performScrollTo().performClick()
        onNodeWithText("Emlékeztető üres napokra").performClick()
        onNodeWithText("Nem sikerült menteni. Próbáld újra.").assertIsDisplayed()
        onNodeWithText("Emlékeztető üres napokra").assertIsOff()
    }

    @Test
    fun tap_opensThePlanner_andTheOtherTabKeepsItsScreen() = runComposeUiTest {
        showShell()
        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Értesítések").performScrollTo().performClick()
        onNodeWithText("Emlékeztető üres napokra").assertIsDisplayed()

        push.onTap()
        waitForIdle()
        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()

        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Emlékeztető üres napokra").assertIsDisplayed()
    }

    @Test
    fun tap_closesWhatIsOpenInThePlanner_alsoFromAnotherTab() = runComposeUiTest {
        showShell()
        openSubScreen { navController }
        push.onTap()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()

        openSubScreen { navController }
        tab(TopLevelTab.SHOPPING).performClick()
        push.onTap()
        waitForIdle()
        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        onNodeWithText(SUB_SCREEN_TEXT).assertDoesNotExist()
    }

    @Test
    fun tapWithoutASession_waitsForTheSignIn() = runComposeUiTest {
        access.permission = NotificationPermission.ALLOWED
        auth.session.value = SessionState.SIGNED_OUT
        push.onTap()
        showApp()
        onNodeWithText("Folytatás Google-fiókkal").assertExists()
        auth.session.value = SessionState.SIGNED_IN
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }

    private fun start() = startKoin {
        modules(
            appModules + notificationAccess(access) + module {
                single<AuthRepository> { auth }
                single<NotificationRepository> { repository }
                single { push }
            },
        )
    }

    private fun ComposeUiTest.showApp() {
        start()
        setContent { App() }
    }

    private fun ComposeUiTest.showShell() {
        start()
        setContent { ShellContent(NARROW_WIDTH_DP, onNavController = { navController = it }) }
    }
}
