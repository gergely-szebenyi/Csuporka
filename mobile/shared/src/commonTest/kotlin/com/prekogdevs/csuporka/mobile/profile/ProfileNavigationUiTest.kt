package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.navigation.NavHostController
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.ShellContent
import com.prekogdevs.csuporka.mobile.app.TopLevelTab
import com.prekogdevs.csuporka.mobile.app.appModules
import com.prekogdevs.csuporka.mobile.app.firstScreen
import com.prekogdevs.csuporka.mobile.app.tab
import com.prekogdevs.csuporka.mobile.auth.AuthRepository
import com.prekogdevs.csuporka.mobile.auth.FakeAuthRepository
import com.prekogdevs.csuporka.mobile.auth.SessionState
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import com.prekogdevs.csuporka.mobile.pressBelowField
import kotlin.test.AfterTest
import kotlin.test.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/** Uses the profile in the shell, with the app's own Koin modules. */
@OptIn(ExperimentalTestApi::class)
class ProfileNavigationUiTest {

    private lateinit var navController: NavHostController

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun newHousehold_isShownInTheProfile_andItsInviteOpens() = runComposeUiTest {
        startKoin { modules(appModules) }
        showProfileTab()

        onNodeWithText("Háztartás létrehozása").performScrollTo().performClick()
        onNode(hasSetTextAction()).performTextInput("Teszt család")
        onNodeWithText("Létrehozás").pressBelowField()
        // The name alone would not do: until the form closes, its field has the same text.
        waitUntilExactlyOneExists(hasText("Meghívás QR-kóddal"), timeoutMillis = 5_000)
        onNodeWithText("Teszt család").assertIsDisplayed()
        onNodeWithText("Meghívás QR-kóddal").performScrollTo().performClick()
        onNodeWithContentDescription("Meghívó QR-kód: Teszt család").assertExists()
        onNodeWithContentDescription("Vissza").performClick()

        firstScreen(TopLevelTab.PROFILE).assertExists()
    }

    @Test
    fun scannedInvite_isConfirmed_andTheProfileShowsTheJoinedHousehold() = runComposeUiTest {
        startKoin { modules(appModules) }
        showProfileTab()

        // What the scanner leaves behind; the camera itself cannot be tested here.
        runOnIdle { navController.leaveInvite(InviteCode("abc123")) }
        onNodeWithText("Csatlakozol a Teszt család háztartáshoz?").assertExists()
        onNodeWithText("Csatlakozás").performScrollTo().performClick()

        onNodeWithText("Csatlakozol a Teszt család háztartáshoz?").assertDoesNotExist()
        onNodeWithText("3 tag").assertExists()
    }

    @Test
    fun deletedAccount_endsTheSession() = runComposeUiTest {
        val auth = FakeAuthRepository()
        startKoin { modules(appModules + module { single<AuthRepository> { auth } }) }
        showProfileTab()

        confirmDeletion()

        waitForIdle()
        assertThat(auth.session.value).isEqualTo(SessionState.SIGNED_OUT)
    }

    @Test
    fun failedDeletion_staysWithAToast() = runComposeUiTest {
        val account = FakeAccountRepository().apply { change = Result.Error(DataError.NoConnection) }
        startKoin { modules(appModules + module { single<ProfileRepository> { account } }) }
        showProfileTab()

        confirmDeletion()

        onNodeWithText("Nem sikerült törölni a fiókodat. Próbáld újra.").assertIsDisplayed()
        tab(TopLevelTab.PROFILE).assertIsSelected()
    }

    private fun ComposeUiTest.confirmDeletion() {
        onNodeWithText("Fiók törlése").performScrollTo().performClick()
        onNodeWithText("Törlöd a fiókodat?").assertIsDisplayed()
        // The dialog's button; the row behind the dialog has the same text.
        onNode(hasText("Fiók törlése") and hasAnyAncestor(isDialog()))
            .performClick()
    }

    private fun ComposeUiTest.showProfileTab() {
        setContent { ShellContent(widthDp = NARROW_WIDTH_DP, onNavController = { navController = it }) }
        tab(TopLevelTab.PROFILE).performClick()
        firstScreen(TopLevelTab.PROFILE).assertIsDisplayed()
    }
}
