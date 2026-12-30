package com.prekogdevs.csuporka.mobile.profile

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.household.InviteCode
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import kotlin.test.Test

/** The new household, the invite and the scanner. */
@OptIn(ExperimentalTestApi::class)
class HouseholdScreensUiTest {

    @Test
    fun newHousehold_needsANameOfAtMost50Characters() = runComposeUiTest {
        var state by mutableStateOf(CreateHouseholdState())
        val actions = mutableListOf<CreateHouseholdAction>()
        setContent {
            CsuporkaTheme(darkTheme = false) { CreateHouseholdScreen(state, { actions += it }, onBackClick = {}) }
        }
        val create = onNodeWithText("Létrehozás")
        create.assertIsNotEnabled()
        val field = onNode(hasSetTextAction())
        field.performTextInput("a".repeat(51))
        create.assertIsNotEnabled()
        onNodeWithText("Legfeljebb 50 karakter lehet.").assertExists()

        field.performTextReplacement("Teszt család ")
        create.assertIsEnabled().performScrollTo().performClick()
        assertThat(actions).containsExactly(CreateHouseholdAction.OnCreateClick("Teszt család"))

        state = CreateHouseholdState(isCreating = true)
        create.assertIsNotEnabled()
        state = CreateHouseholdState(error = DataError.Timeout)
        onNodeWithText("Nem sikerült létrehozni a háztartást. Próbáld újra.").assertExists()
        onNode(hasSetTextAction() and hasText("Teszt család ")).assertExists()
    }

    @Test
    fun invite_showsTheCodeWithTheHouseholdsName() = runComposeUiTest {
        var state by mutableStateOf(InviteState())
        val actions = mutableListOf<InviteAction>()
        setContent {
            CsuporkaTheme(darkTheme = false) { InviteScreen(state, { actions += it }, onBackClick = {}) }
        }
        onNodeWithText("Betöltjük a meghívót…").assertExists()

        state = InviteState(error = DataError.NoConnection)
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()
        assertThat(actions).containsExactly(InviteAction.OnRetryClick)

        state = InviteState(Invite(InviteCode("abc123"), "Teszt család"))
        onNodeWithContentDescription("Meghívó QR-kód: Teszt család").assertExists()
        onNodeWithText("Teszt család").assertExists()
    }

    @Test
    fun scanner_showsTheCameraOnlyWithThePermission() = runComposeUiTest {
        val access = FakeCameraAccess()
        showScanner(access)
        onNodeWithText(CAMERA).assertDoesNotExist()
        onNodeWithText("Engedélyezd a kamerát").assertDoesNotExist()

        access.permission = CameraPermission.DENIED
        onNodeWithText("Engedélyezd a kamerát").assertExists()
        onNodeWithText("Beállítások megnyitása").performScrollTo().performClick()
        assertThat(access.openedSettings).isEqualTo(1)

        access.permission = CameraPermission.GRANTED
        onNodeWithText(CAMERA).assertExists()
        onNodeWithText("Olvasd be a meghívót").assertExists()
    }

    @Test
    fun scanner_saysWhatIsWrongWithACode_andGoesOn() = runComposeUiTest {
        problem = ScanProblem.NOT_AN_INVITE
        showScanner(FakeCameraAccess(CameraPermission.GRANTED))

        onNodeWithText("Ez nem Csuporka-meghívó.").assertExists()
        problem = ScanProblem.UNKNOWN_INVITE
        onNodeWithText("Ez a meghívó nem érvényes. Kérj egy újat.").assertExists()
        onNodeWithText(CAMERA).assertExists()
    }

    @Test
    fun scannerWithoutACamera_saysSo_andCanBeClosed() = runComposeUiTest {
        hasCameraFailed = true
        showScanner(FakeCameraAccess(CameraPermission.GRANTED))

        onNodeWithText("Nem sikerült elindítani a kamerát.").assertIsDisplayed()
        onNodeWithContentDescription("Bezárás").performClick()
        assertThat(closed).isEqualTo(1)
    }

    private var problem by mutableStateOf<ScanProblem?>(null)
    private var hasCameraFailed = false
    private var closed = 0

    private fun ComposeUiTest.showScanner(access: CameraAccess) {
        setContent {
            CsuporkaTheme(darkTheme = false) {
                ScannerScreen(problem, access, hasCameraFailed, onClose = { closed++ }) { Text(CAMERA) }
            }
        }
    }

    private class FakeCameraAccess(first: CameraPermission = CameraPermission.ASKING) : CameraAccess {
        override var permission by mutableStateOf(first)
        var openedSettings = 0

        override fun openSettings() {
            openedSettings++
        }
    }

    private companion object {
        const val CAMERA = "Camera picture"
    }
}
