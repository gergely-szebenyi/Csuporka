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
import com.prekogdevs.csuporka.mobile.domain.result.FieldError
import com.prekogdevs.csuporka.mobile.domain.result.FieldErrorCode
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
        assertThat(viewModel.state.value.loadError).isEqualTo(DataError.Timeout)

        repository.recipe = Result.Success(saved)
        viewModel.onAction(RecipeFormAction.OnRetryClick)

        assertThat(viewModel.state.value.loadError).isNull()
        assertThat(viewModel.state.value.fields).isNotNull()
    }

    @Test
    fun beforeTheRecipeIsLoaded_savingDoesNothing() = runTest {
        repository.hold = CompletableDeferred()
        val viewModel = editing()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeFormAction.OnSaveClick)

        assertThat(viewModel.state.value).isEqualTo(RecipeFormState())
        assertThat(repository.updated).isEmpty()
        assertThat(events).isEmpty()
    }

    @Test
    fun existingRecipe_isSavingUntilTheAnswer() = runTest {
        val viewModel = editing()
        val events = eventsOf(viewModel)
        val hold = CompletableDeferred<Unit>().also { repository.hold = it }
        repository.saving = Result.Error(DataError.Timeout)

        viewModel.onAction(RecipeFormAction.OnSaveClick)
        assertThat(viewModel.state.value.isSaving).isTrue()
        assertThat(events).isEmpty()

        hold.complete(Unit)
        assertThat(viewModel.state.value.saveError).isEqualTo(DataError.Timeout)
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
        val unknownField = DataError.Validation(listOf(FieldError("unknown", FieldErrorCode.REQUIRED, min = null, max = null)))
        for (error in listOf(DataError.NoConnection, DataError.NotFound, unknownField)) {
            val viewModel = editing()
            val events = eventsOf(viewModel)
            viewModel.fields.name.type("Lencse")
            repository.saving = Result.Error(error)

            viewModel.onAction(RecipeFormAction.OnSaveClick)

            assertThat(viewModel.state.value.saveError).isEqualTo(error)
            assertThat(viewModel.state.value.isSaving).isFalse()
            assertThat(viewModel.fields.name.text.toString()).isEqualTo("Lencse")
            assertThat(events).containsExactly(RecipeFormEvent.Failed)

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

    @Test
    fun problemInTheFoldedDescription_unfoldsIt() = runTest {
        val tooLong = "a".repeat(100_000)
        for ((name, place) in listOf("" to ProblemPlace.Name, "Bableves" to ProblemPlace.Description)) {
            repository.recipe = Result.Success(recipe(name = name, description = tooLong))
            val viewModel = editing()
            val events = eventsOf(viewModel)
            assertThat(viewModel.state.value.isDescriptionOpen).isFalse()

            viewModel.onAction(RecipeFormAction.OnSaveClick)

            assertThat(viewModel.state.value.isDescriptionOpen).isTrue()
            assertThat(events).containsExactly(RecipeFormEvent.ProblemFound(place))
        }
    }

    @Test
    fun problemElsewhere_leavesTheDescriptionFolded() {
        val viewModel = newRecipe()

        viewModel.onAction(RecipeFormAction.OnSaveClick)
        assertThat(viewModel.state.value.isDescriptionOpen).isFalse()

        viewModel.onAction(RecipeFormAction.OnDescriptionClick)
        assertThat(viewModel.state.value.isDescriptionOpen).isTrue()
    }

    @Test
    fun cancelledDelete_keepsTheChanges_andDeletesNothing() = runTest {
        val viewModel = editing()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Lencse")
        viewModel.onAction(RecipeFormAction.OnDeleteClick)
        assertThat(viewModel.state.value.isDeleteDialogOpen).isTrue()
        assertThat(viewModel.state.value.savedName).isEqualTo("Lencsefőzelék")

        viewModel.onAction(RecipeFormAction.OnDeleteCancel)

        assertThat(viewModel.state.value.isDeleteDialogOpen).isFalse()
        assertThat(viewModel.fields.name.text.toString()).isEqualTo("Lencse")
        assertThat(repository.deletedIds).isEmpty()
        assertThat(events).isEmpty()
    }

    @Test
    fun confirmedDelete_runsOnce_andNothingIsSavedMeanwhile() = runTest {
        val viewModel = editing()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Lencse")
        val hold = CompletableDeferred<Unit>()
        repository.hold = hold
        viewModel.onAction(RecipeFormAction.OnDeleteClick)

        viewModel.onAction(RecipeFormAction.OnDeleteConfirm)
        viewModel.onAction(RecipeFormAction.OnDeleteConfirm)
        viewModel.onAction(RecipeFormAction.OnSaveClick)
        viewModel.onAction(RecipeFormAction.OnDeleteClick)
        assertThat(viewModel.state.value.isDeleting).isTrue()
        assertThat(viewModel.state.value.isDeleteDialogOpen).isFalse()
        assertThat(events).isEmpty()
        hold.complete(Unit)

        assertThat(repository.deletedIds).containsExactly(saved.id)
        assertThat(repository.updated).isEmpty()
        assertThat(events).containsExactly(RecipeFormEvent.Deleted)
    }

    @Test
    fun failedDelete_keepsTheForm_andTheNextTryClearsTheMessage() = runTest {
        repository.deletion = Result.Error(DataError.NoConnection)
        val viewModel = editing()
        val events = eventsOf(viewModel)
        viewModel.fields.name.type("Lencse")

        viewModel.onAction(RecipeFormAction.OnDeleteConfirm)

        assertThat(viewModel.state.value.hasDeleteFailed).isTrue()
        assertThat(viewModel.state.value.isDeleting).isFalse()
        assertThat(viewModel.fields.name.text.toString()).isEqualTo("Lencse")
        assertThat(events).containsExactly(RecipeFormEvent.Failed)

        viewModel.onAction(RecipeFormAction.OnSaveClick)
        assertThat(viewModel.state.value.hasDeleteFailed).isFalse()
    }

    @Test
    fun recipeAlreadyGone_countsAsDeleted() = runTest {
        repository.deletion = Result.Error(DataError.NotFound)
        val viewModel = editing()
        val events = eventsOf(viewModel)

        viewModel.onAction(RecipeFormAction.OnDeleteConfirm)

        assertThat(events).containsExactly(RecipeFormEvent.Deleted)
        assertThat(viewModel.state.value.hasDeleteFailed).isFalse()
    }
}
