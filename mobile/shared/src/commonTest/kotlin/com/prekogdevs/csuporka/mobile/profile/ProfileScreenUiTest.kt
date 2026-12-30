package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.user.Profile
import com.prekogdevs.csuporka.mobile.domain.user.SignInProvider
import com.prekogdevs.csuporka.mobile.notifications.NotificationSettings
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ProfileScreenUiTest {

    private var state by mutableStateOf(ProfileState())
    private val actions = mutableListOf<ProfileAction>()
    private val opened = mutableListOf<String>()

    private val personal = ProfileContent(testProfile, personalHousehold, recipeCount = 14, reminder = NotificationSettings())
    private val shared = personal.copy(household = sharedHousehold)

    @Test
    fun onTheirOwn_theUserCanCreateOrJoinButNotInvite() = runComposeUiTest {
        show(ProfileState(personal))

        onNodeWithText("Teszt Elek").assertIsDisplayed()
        onNodeWithText("teszt.elek@example.com").assertIsDisplayed()
        onNodeWithText("Google-fiók").assertIsDisplayed()
        onNodeWithText("Meghívás QR-kóddal").assertDoesNotExist()
        onNodeWithText("Háztartás létrehozása").performScrollTo().performClick()
        onNodeWithText("Csatlakozás QR-kóddal").performScrollTo().performClick()
        onNodeWithText("14", substring = true).assertDoesNotExist()
        onNodeWithText("Receptek").performScrollTo().performClick()

        assertThat(opened).containsExactly("create", "scan", "recipes")
    }

    @Test
    fun member_seesTheOthersAndCanOnlyInvite() = runComposeUiTest {
        show(ProfileState(shared))

        onNodeWithText("Teszt család").assertIsDisplayed()
        onNodeWithText("3 tag").assertIsDisplayed()
        listOf("Teszt Elek", "Teszt Anna", "Teszt Márk").forEach { onNodeWithContentDescription(it).assertExists() }
        onNodeWithText("Háztartás létrehozása").assertDoesNotExist()
        onNodeWithText("Csatlakozás QR-kóddal").assertDoesNotExist()
        onNodeWithText("Meghívás QR-kóddal").performScrollTo().performClick()

        assertThat(opened).containsExactly("invite")
    }

    @Test
    fun missingName_isNamed_andAMissingAddressIsLeftOut() = runComposeUiTest {
        show(ProfileState(personal.copy(profile = Profile(null, null, SignInProvider.APPLE))))

        onNodeWithText("Névtelen felhasználó").assertIsDisplayed()
        onNodeWithText("Apple-fiók").assertIsDisplayed()
        onNodeWithText("@", substring = true).assertDoesNotExist()
    }

    @Test
    fun failedLoad_canBeRetried_andAFailedRefreshKeepsTheProfile() = runComposeUiTest {
        show(ProfileState())
        onNodeWithText("Betöltjük a profilodat…").assertIsDisplayed()

        state = ProfileState(error = DataError.NoConnection)
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()
        assertThat(actions).containsExactly(ProfileAction.OnRetryClick)

        state = ProfileState(personal, error = DataError.Timeout)
        onNodeWithText("Teszt Elek").assertIsDisplayed()
        onNodeWithText("Nem sikerült frissíteni a profilt", substring = true).assertExists()
    }

    @Test
    fun deleting_isConfirmedFirst_andSaysWhatIsLost() = runComposeUiTest {
        show(ProfileState(personal))
        onNodeWithText("Fiók törlése").performScrollTo().performClick()
        assertThat(actions).containsExactly(ProfileAction.OnDeleteClick)
        actions.clear()

        state = state.copy(isDeleteDialogOpen = true)
        onNodeWithText("A fiókod, a recepteid, a terved és a bevásárlólistád végleg törlődik.").assertIsDisplayed()
        state = state.copy(content = shared)
        onNodeWithText("A közös háztartás receptjei a többi tagnál megmaradnak.", substring = true).assertIsDisplayed()
        onNodeWithText("Mégse").performClick()

        assertThat(actions).containsExactly(ProfileAction.OnDeleteDismiss)
    }

    @Test
    fun joining_isConfirmedFirst_andSaysWhatHappens() = runComposeUiTest {
        val invitation = Invitation(InviteCode("abc123"), invitedHousehold)
        show(ProfileState(personal, invitation = invitation))

        onNodeWithText("Csatlakozol a Teszt család háztartáshoz?").assertExists()
        onNodeWithContentDescription("Teszt Anna").assertExists()
        onNodeWithText("A 14 recepted", substring = true).assertExists()
        onNodeWithText("Háztartásból kilépni később nem lehet.").assertExists()
        onNodeWithText("Mégse").performScrollTo().performClick()
        onNodeWithText("Csatlakozás").performScrollTo().performClick()
        assertThat(actions).containsExactly(ProfileAction.OnJoinDismiss, ProfileAction.OnJoinConfirm)

        state = state.copy(invitation = invitation.copy(isJoining = true))
        onNodeWithText("Csatlakozás").assertIsNotEnabled()
        state = state.copy(content = personal.copy(recipeCount = 0), invitation = invitation.copy(error = DataError.Timeout))
        onNodeWithText("Nem sikerült csatlakozni. Próbáld újra.").assertExists()
        onNodeWithText("A terved és a bevásárlólistád átkerül", substring = true).assertExists()
    }

    private fun ComposeUiTest.show(first: ProfileState) {
        state = first
        setContent {
            CsuporkaTheme(darkTheme = false) {
                ProfileScreen(
                    state = state,
                    onAction = { actions += it },
                    onOpenRecipes = { opened += "recipes" },
                    onOpenNotifications = { opened += "notifications" },
                    onCreateHousehold = { opened += "create" },
                    onScanInvite = { opened += "scan" },
                    onInvite = { opened += "invite" },
                )
            }
        }
    }
}
