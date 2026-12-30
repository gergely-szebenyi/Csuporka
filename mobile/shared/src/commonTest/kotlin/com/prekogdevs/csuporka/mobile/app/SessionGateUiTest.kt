package com.prekogdevs.csuporka.mobile.app

import androidx.compose.material3.Text
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.hasSize
import assertk.assertions.isEmpty
import com.prekogdevs.csuporka.mobile.auth.AuthRepository
import com.prekogdevs.csuporka.mobile.auth.FakeAuthRepository
import com.prekogdevs.csuporka.mobile.auth.FakeProviderSignIn
import com.prekogdevs.csuporka.mobile.auth.ProviderSignIn
import com.prekogdevs.csuporka.mobile.auth.SessionState
import com.prekogdevs.csuporka.mobile.notifications.notificationAccess
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

@OptIn(ExperimentalTestApi::class)
class SessionGateUiTest {

    private val auth = FakeAuthRepository(SessionState.RESTORING)
    private val google = "Folytatás Google-fiókkal"

    @AfterTest
    fun tearDown() = stopKoin()

    @Test
    fun whileRestoring_neitherSideIsShown() = runComposeUiTest {
        setContent { SessionGate(auth, signedOut = { Text("out") }, signedIn = { Text("in") }) }
        onNodeWithText("out").assertDoesNotExist()
        onNodeWithText("in").assertDoesNotExist()
        auth.session.value = SessionState.SIGNED_IN
        onNodeWithText("in").assertExists()
        onNodeWithText("out").assertDoesNotExist()
    }

    private class Probe(private val cleared: MutableList<Probe>) : ViewModel() {
        override fun onCleared() {
            cleared += this
        }
    }

    @Test
    fun eachSession_hasItsOwnViewModels() = runComposeUiTest {
        val created = mutableListOf<Probe>()
        val cleared = mutableListOf<Probe>()
        auth.session.value = SessionState.SIGNED_IN
        setContent {
            SessionGate(auth, signedOut = { Text("out") }, signedIn = {
                viewModel { Probe(cleared).also { created += it } }
                Text("in")
            })
        }
        onNodeWithText("in").assertExists()
        assertThat(cleared).isEmpty()
        auth.session.value = SessionState.SIGNED_OUT
        onNodeWithText("out").assertExists()
        assertThat(cleared).containsExactly(created.single())
        auth.session.value = SessionState.SIGNED_IN
        onNodeWithText("in").assertExists()
        assertThat(created).hasSize(2)
        assertThat(cleared).hasSize(1)
    }

    @Test
    fun app_asksForASignIn_andStartsOnThePlannerAfterEachOne() = runComposeUiTest {
        startKoin {
            modules(appModules + notificationAccess() + module { single<ProviderSignIn> { FakeProviderSignIn() } })
        }
        setContent { App() }
        onNodeWithText("Profil").assertDoesNotExist()
        signIn()

        tab(TopLevelTab.PROFILE).performClick()
        onNodeWithText("Kijelentkezés").performScrollTo().performClick()

        onNodeWithText("Profil").assertDoesNotExist()
        signIn()
    }

    @Test
    fun app_withASession_showsNoSignIn() = runComposeUiTest {
        auth.session.value = SessionState.SIGNED_IN
        startKoin { modules(appModules + notificationAccess() + module { single<AuthRepository> { auth } }) }
        setContent { App() }
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
        onNodeWithText(google).assertDoesNotExist()
    }

    private fun ComposeUiTest.signIn() {
        onNodeWithText(google).performScrollTo().performClick()
        tab(TopLevelTab.PLANNER).assertIsSelected()
        firstScreen(TopLevelTab.PLANNER).assertIsDisplayed()
    }
}
