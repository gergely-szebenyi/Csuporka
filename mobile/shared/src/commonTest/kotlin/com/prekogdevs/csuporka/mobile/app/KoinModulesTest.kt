package com.prekogdevs.csuporka.mobile.app

import com.prekogdevs.csuporka.mobile.config.Environment
import com.prekogdevs.csuporka.mobile.network.ApiClient
import com.prekogdevs.csuporka.mobile.recipes.InMemoryRecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.RecipeDetailAction
import com.prekogdevs.csuporka.mobile.recipes.RecipeDetailViewModel
import com.prekogdevs.csuporka.mobile.recipes.RecipeFormViewModel
import com.prekogdevs.csuporka.mobile.recipes.RecipeListViewModel
import com.prekogdevs.csuporka.mobile.recipes.RecipeRepository
import com.prekogdevs.csuporka.mobile.recipes.sampleRecipes
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf

class KoinModulesTest {

    @AfterTest
    fun tearDown() {
        stopKoin()
    }

    @Test
    fun environmentIsLocalInABuildWithoutTheProperty() {
        val koin = startKoin { modules(appModules) }.koin

        val environment = koin.get<Environment>()

        assertEquals(
            Environment.LOCAL,
            environment,
            "The tests expect a build without csuporka.environment, but this build belongs to $environment.",
        )
    }

    @Test
    fun apiClientCallsTheBackendOfTheBuildsEnvironment() {
        val koin = startKoin { modules(appModules) }.koin

        val apiClient = koin.get<ApiClient>()

        assertTrue(apiClient.baseUrl.startsWith("http://"), apiClient.baseUrl)
        assertTrue(apiClient.baseUrl.endsWith(":8080"), apiClient.baseUrl)
    }

    @Test
    fun recipeRepositoryIsTheOneInMemory() {
        val koin = startKoin { modules(appModules) }.koin

        assertIs<InMemoryRecipeRepository>(koin.get<RecipeRepository>())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun recipeViewModelsResolve_andTheDetailsGetTheRecipesId() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val koin = startKoin { modules(appModules) }.koin
            val recipe = sampleRecipes.last()

            assertNotNull(koin.get<RecipeListViewModel>())
            val details = koin.get<RecipeDetailViewModel> { parametersOf(recipe.id) }

            details.onAction(RecipeDetailAction.OnShow)
            assertEquals(recipe, details.state.value.recipe)
            val form = koin.get<RecipeFormViewModel> { parametersOf(recipe.id) }
            assertEquals(recipe.name, form.state.value.fields?.name?.text?.toString())
            val newForm = koin.get<RecipeFormViewModel> { parametersOf(null) }
            assertEquals("", newForm.state.value.fields?.name?.text?.toString())
        } finally {
            Dispatchers.resetMain()
        }
    }
}
