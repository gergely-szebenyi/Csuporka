package com.prekogdevs.csuporka.mobile.planner

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.contains
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.mobile.app.NARROW_WIDTH_DP
import com.prekogdevs.csuporka.mobile.app.WithWindowWidth
import com.prekogdevs.csuporka.mobile.designsystem.theme.CsuporkaTheme
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeSummary
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import kotlin.test.Test
import kotlin.uuid.Uuid
import kotlinx.datetime.LocalDate

@OptIn(ExperimentalTestApi::class)
class PlannerScreenUiTest {

    private var state by mutableStateOf(PlannerState())
    private val actions = mutableListOf<PlannerAction>()
    private val opened = mutableListOf<RecipeId>()

    private val lentils = recipe(1, "Lencsefőzelék fasírttal", Category.VEGETABLE_STEW)
    private val potatoes = recipe(2, "Rakott krumpli", Category.POTATO)

    @Test
    fun week_hasSevenDaysFromToday_andTheEndNote() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY)))

        onNodeWithText("Szombat, december 5.").assertIsDisplayed()
        listOf(
            "Szombat, december 5. nincs recept",
            "Vasárnap, december 6. nincs recept",
            "Hétfő, december 7. nincs recept",
            "Kedd, december 8. nincs recept",
            "Szerda, december 9. nincs recept",
            "Csütörtök, december 10. nincs recept",
            "Péntek, december 11. nincs recept",
        ).forEach { day(it).assertIsDisplayed() }
        scrollTo("egy hétre előre lehet tervezni")
        onNodeWithContentDescription("december 12", substring = true).assertDoesNotExist()
    }

    @Test
    fun plannedDay_isOneButton_andOpensItsRecipe() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY, SATURDAY to lentils, LocalDate(2026, 12, 10) to potatoes)))

        val row = day("Csütörtök, december 10. Rakott krumpli").assertHasClickAction()
        assertThat(row.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Role)).isEqualTo(Role.Button)
        row.performClick()
        day("Szombat, december 5. Lencsefőzelék fasírttal").performClick()

        assertThat(opened).containsExactly(potatoes.id, lentils.id)
    }

    @Test
    fun emptyDay_isNotAButton() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY)))

        day("Szombat, december 5. nincs recept").assertHasNoClickAction()
        day("Vasárnap, december 6. nincs recept").assertHasNoClickAction()
    }

    @Test
    fun nextWeek_isSeparatedBeforeItsMonday() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY)))

        val weekBreak = scrollTo("dec. 7–13.").fetchSemanticsNode()
        assertThat(weekBreak.config.getOrNull(SemanticsProperties.Text)?.map { it.text }.orEmpty()).contains("Jövő hét")
        day("Hétfő, december 7. nincs recept").assertIsDisplayed()
        val monday = onNodeWithContentDescription("Hétfő, december 7. nincs recept").fetchSemanticsNode().positionInRoot.y
        val rule = onNodeWithText("dec. 7–13.").fetchSemanticsNode().positionInRoot.y
        assertThat(rule < monday).isEqualTo(true)
    }

    @Test
    fun nextWeek_acrossNewYear_namesBothMonths() = runComposeUiTest {
        show(PlannerState(plan(LocalDate(2026, 12, 26))))

        scrollTo("dec. 28. – jan. 3.").assertIsDisplayed()
        day("Péntek, január 1. nincs recept").assertIsDisplayed()
    }

    @Test
    fun weekFromMonday_isNotSeparated() = runComposeUiTest {
        show(PlannerState(plan(LocalDate(2026, 12, 7))))

        day("Vasárnap, december 13. nincs recept").assertIsDisplayed()
        onNodeWithText("Jövő hét").assertDoesNotExist()
    }

    @Test
    fun variety_saysForEachCategoryWhetherItIsPlanned() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY, SATURDAY to lentils)))
        category("Főzelék", "van a tervben").assertIsDisplayed()
        category("Rizs", "hiányzik").assertIsDisplayed()

        state = PlannerState(plan(SATURDAY))
        category("Rizs", "még nincs terv").assertIsDisplayed()
    }

    @Test
    fun beforeTheFirstPlan_theTitleHasNoDate() = runComposeUiTest {
        show(PlannerState())

        onNodeWithText("Ez a hét").assertIsDisplayed()
        onNodeWithText("Betöltjük a hetet…").assertIsDisplayed()
        onNodeWithText("Változatosság").assertDoesNotExist()
    }

    @Test
    fun failedFirstLoad_canBeRetried() = runComposeUiTest {
        show(PlannerState(error = DataError.NoConnection))

        onNodeWithText("Most nem érjük el a heti tervet").assertIsDisplayed()
        onNodeWithText("nincs internetkapcsolat", substring = true).assertExists()
        onNodeWithText("Újrapróbálás").performScrollTo().performClick()

        assertThat(actions).containsExactly(PlannerAction.OnRetryClick)
    }

    @Test
    fun failedRefresh_keepsTheWeek_withAMessage() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY), error = DataError.Server))

        onNodeWithText("Nem sikerült frissíteni a hetet, lehet, hogy közben változott.").assertIsDisplayed()
        day("Vasárnap, december 6. nincs recept").assertIsDisplayed()
    }

    @Test
    fun pullingDown_refreshes() = runComposeUiTest {
        show(PlannerState(plan(SATURDAY)))

        onNode(hasScrollToNodeAction()).performTouchInput { swipeDown() }

        runOnIdle { assertThat(actions).containsExactly(PlannerAction.OnRefresh) }
    }

    private val goulash = recipe(3, "Gulyásleves", Category.MEAT)
    private val november28 = LocalDate(2026, 11, 28)
    private val withPast = PlannerState(
        plan = plan(SATURDAY, SATURDAY to lentils),
        past = plan(SATURDAY, november28 to goulash).entries,
        pastFrom = november28,
    )

    @Test
    fun earlier_asksForOlderDays_andTheyAppearBelowIt() = runComposeUiTest {
        showInPhone(PlannerState(plan(SATURDAY, SATURDAY to lentils)))
        onNodeWithContentDescription("korábbi napok").assertIsDisplayed().performClick()
        runOnIdle { assertThat(actions).containsExactly(PlannerAction.OnEarlierClick) }

        state = state.copy(isLoadingPast = true)
        onNodeWithText("Betöltjük a korábbi napokat…").assertIsDisplayed()
        onNodeWithContentDescription("korábbi napok").assertDoesNotExist()

        state = withPast
        onNodeWithContentDescription("korábbi napok").assertIsDisplayed()
        onNodeWithContentDescription("Szombat, november 28. Gulyásleves").assertIsDisplayed()
        onNodeWithText("Korábbi napok").assertIsDisplayed()
        onNodeWithText("nov. 28. – dec. 4.").assertIsDisplayed()
        category("Hús", "van a tervben").assertIsDisplayed()
        category("Főzelék", "hiányzik").assertIsDisplayed()
    }

    @Test
    fun failedEarlier_saysSo_andCanBeTriedAgain() = runComposeUiTest {
        showInPhone(PlannerState(plan(SATURDAY), hasPastFailed = true))
        onNodeWithText("Nem sikerült betölteni a korábbi napokat.").assertIsDisplayed()
        onNodeWithContentDescription("korábbi napok").performClick()
        runOnIdle { assertThat(actions).containsExactly(PlannerAction.OnEarlierClick) }
    }

    @Test
    fun pastDays_canBeOpened_andAnEmptyOneInvitesToNothing() = runComposeUiTest {
        showInPhone(withPast)
        day("Kedd, december 1. nem volt tervezve").assertHasNoClickAction()
        day("Szombat, november 28. Gulyásleves").performClick()
        runOnIdle { assertThat(opened).containsExactly(goulash.id) }
    }

    @Test
    fun header_staysAndFollowsTheDays_thereAndBack() = runComposeUiTest {
        showInPhone(withPast.copy(past = emptyList(), pastFrom = null))
        onNodeWithText("Szombat, december 5.").assertIsDisplayed()
        state = withPast
        val list = onNode(hasScrollToNodeAction())
        // The items are the hint, seven past days, this week and the end note.
        list.performScrollToIndex(15)
        onNodeWithText("Szombat, december 5.").assertIsDisplayed()
        category("Főzelék", "van a tervben").assertIsDisplayed()

        list.performScrollToIndex(1)
        onNodeWithText("Korábbi napok").assertIsDisplayed()
        onNodeWithText("Szombat, december 5.").assertDoesNotExist()
    }

    @Test
    fun header_settlesOnThisWeek_atTheEndOfTheList_onScreensOfAnyHeight() = runComposeUiTest {
        var height by mutableStateOf(600.dp)
        showInPhone(withPast.copy(past = emptyList(), pastFrom = null)) { height }
        onNodeWithText("Szombat, december 5.").assertIsDisplayed()
        // The earlier days load below the header of this week, as in the app.
        state = withPast
        // On a higher box nearly the whole list fits, so scrolling to its start is also its end.
        for (step in 0..10) {
            height = 600.dp + 50.dp * step
            onNode(hasScrollToNodeAction()).performScrollToIndex(1)
            // A box higher than the device's screen has its header outside it.
            onNodeWithText("Korábbi napok").assertExists("At $height.")
            onNode(hasScrollToNodeAction()).performScrollToIndex(15)
            onNodeWithText("Szombat, december 5.").assertExists("At $height.")
        }
    }

    @Test
    fun withTheLargestText_theHeaderScrollsAway() = runComposeUiTest {
        showInPhone(withPast, fontScale = 2f)
        onNodeWithText("Változatosság").assertIsDisplayed()
        onNode(hasScrollToNodeAction()).performScrollToIndex(6)
        onNodeWithText("Változatosság").assertDoesNotExist()
    }

    /** In the window of a usual phone, whatever device runs the test. */
    private fun ComposeUiTest.showInPhone(
        initial: PlannerState,
        fontScale: Float = 1f,
        height: () -> Dp = { 800.dp },
    ) {
        state = initial
        setContent {
            WithWindowWidth(NARROW_WIDTH_DP) {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                    CsuporkaTheme(darkTheme = false) {
                        Box(Modifier.requiredSize(NARROW_WIDTH_DP.dp, height())) {
                            PlannerScreen(state, onAction = { actions += it }, onRecipeClick = { opened += it })
                        }
                    }
                }
            }
        }
    }

    private fun ComposeUiTest.show(initial: PlannerState) {
        state = initial
        setContent {
            CsuporkaTheme(darkTheme = false) {
                PlannerScreen(state, onAction = { actions += it }, onRecipeClick = { opened += it })
            }
        }
    }

    /** The row with this description, scrolled into view. */
    private fun ComposeUiTest.day(description: String): SemanticsNodeInteraction {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasContentDescription(description))
        return onNodeWithContentDescription(description)
    }

    private fun ComposeUiTest.scrollTo(text: String): SemanticsNodeInteraction {
        onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        return onNodeWithText(text)
    }

    private fun ComposeUiTest.category(label: String, state: String) =
        onNode(hasContentDescription(label) and hasStateDescription(state))

    private fun recipe(number: Int, name: String, category: Category) =
        RecipeSummary(RecipeId(Uuid.fromLongs(0, number.toLong())), name, setOf(category))
}
