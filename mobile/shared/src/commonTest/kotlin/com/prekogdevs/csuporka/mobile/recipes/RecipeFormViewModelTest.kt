package com.prekogdevs.csuporka.mobile.recipes

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNotNull
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.result.DataError
import com.prekogdevs.csuporka.mobile.domain.result.Result
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RecipeFormViewModelTest {

    private val saved = recipe(name = "Lencsefőzelék", description = "Régi")
    private val repository = FakeRecipeRepository().apply { recipe = Result.Success(saved) }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun newRecipe() = RecipeFormViewModel(recipeId = null, repository)
    private fun editing() = RecipeFormViewModel(saved.id, repository)
    private val RecipeFormViewModel.fields get() = checkNotNull(state.value.fields)

    private fun TestScope.eventsOf(viewModel: RecipeFormViewModel): List<RecipeFormEvent> {
        val events = mutableListOf<RecipeFormEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.events.toList(events) }
        return events
    }

    @Test
    fun newRecipe_startsEmpty_andIsCreated() = runTest {
        val viewModel = newRecipe()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Bableves")

        viewModel.onAction(RecipeFormAction.OnSaveClick)

        assertThat(repository.created).containsExactly(RecipeDraft("Bableves", "", emptyList(), emptySet()))
        assertThat(repository.updated).isEmpty()
        assertThat(events).containsExactly(RecipeFormEvent.Closed)
    }

    @Test
    fun existingRecipe_isLoaded_andUpdated() = runTest {
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        val viewModel = editing()
        assertThat(viewModel.state.value).isEqualTo(RecipeFormState())
        hold.complete(Unit)
        val events = eventsOf(viewModel)
        assertThat(viewModel.fields.name.text.toString()).isEqualTo("Lencsefőzelék")

        viewModel.fields.name.type("Lencse")
        viewModel.onAction(RecipeFormAction.OnSaveClick)

        assertThat(repository.updated)
            .containsExactly(saved.id to RecipeDraft("Lencse", "Régi", emptyList(), emptySet()))
        assertThat(repository.created).isEmpty()
        assertThat(events).containsExactly(RecipeFormEvent.Closed)
    }

    @Test
    fun failedLoad_canBeTriedAgain() {
        repository.recipe = Result.Error(DataError.Timeout)
        val viewModel = editing()
        assertThat(viewModel.state.value).isEqualTo(RecipeFormState(loadError = DataError.Timeout))

        repository.recipe = Result.Success(saved)
        viewModel.onAction(RecipeFormAction.OnRetryClick)

        assertThat(viewModel.state.value.loadError).isNull()
        assertThat(viewModel.state.value.fields).isNotNull()
    }

    @Test
    fun formWithAProblem_isNotSaved_andSaysWhereTheProblemIs() = runTest {
        val viewModel = newRecipe()
        val events = eventsOf(viewModel)
        assertThat(viewModel.state.value.showsProblems).isFalse()

        viewModel.onAction(RecipeFormAction.OnSaveClick)

        assertThat(repository.created).isEmpty()
        assertThat(viewModel.state.value.showsProblems).isTrue()
        assertThat(viewModel.state.value.isSaving).isFalse()
        assertThat(events).containsExactly(RecipeFormEvent.ProblemFound(ProblemPlace.Name))
    }

    @Test
    fun twoTaps_saveOnce() = runTest {
        val viewModel = newRecipe()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Bableves")
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold

        viewModel.onAction(RecipeFormAction.OnSaveClick)
        viewModel.onAction(RecipeFormAction.OnSaveClick)
        assertThat(viewModel.state.value.isSaving).isTrue()
        hold.complete(Unit)
        viewModel.onAction(RecipeFormAction.OnSaveClick)

        assertThat(repository.created.size).isEqualTo(1)
        assertThat(events).containsExactly(RecipeFormEvent.Closed)
    }

    @Test
    fun failedSave_keepsTheForm_andTheNextTryClearsTheMessage() = runTest {
        for (error in listOf(DataError.NoConnection, DataError.NotFound)) {
            val viewModel = editing()
            val events = eventsOf(viewModel)
            viewModel.fields.name.type("Lencse")
            repository.saving = Result.Error(error)

            viewModel.onAction(RecipeFormAction.OnSaveClick)

            assertThat(viewModel.state.value.saveError).isEqualTo(error)
            assertThat(viewModel.state.value.isSaving).isFalse()
            assertThat(viewModel.fields.name.text.toString()).isEqualTo("Lencse")
            assertThat(events).containsExactly(RecipeFormEvent.SaveFailed)

            repository.saving = Result.Success(Unit)
            viewModel.onAction(RecipeFormAction.OnSaveClick)
            assertThat(viewModel.state.value.saveError).isNull()
        }
    }

    @Test
    fun unchangedForm_closesAtOnce() = runTest {
        val viewModel = editing()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeFormAction.OnCloseClick)

        assertThat(events).containsExactly(RecipeFormEvent.Closed)
        assertThat(viewModel.state.value.isDiscardDialogOpen).isFalse()
    }

    @Test
    fun formThatFailedToLoad_closesAtOnce() = runTest {
        repository.recipe = Result.Error(DataError.NotFound)
        val viewModel = editing()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeFormAction.OnCloseClick)

        assertThat(events).containsExactly(RecipeFormEvent.Closed)
    }

    @Test
    fun changedForm_asksFirst() = runTest {
        val viewModel = newRecipe()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Bab")

        viewModel.onAction(RecipeFormAction.OnCloseClick)
        assertThat(viewModel.state.value.isDiscardDialogOpen).isTrue()
        viewModel.onAction(RecipeFormAction.OnDiscardCancel)
        assertThat(viewModel.state.value.isDiscardDialogOpen).isFalse()
        assertThat(events).isEmpty()

        viewModel.onAction(RecipeFormAction.OnCloseClick)
        viewModel.onAction(RecipeFormAction.OnDiscardConfirm)
        assertThat(events).containsExactly(RecipeFormEvent.Closed)
        assertThat(repository.created).isEmpty()
    }
}
