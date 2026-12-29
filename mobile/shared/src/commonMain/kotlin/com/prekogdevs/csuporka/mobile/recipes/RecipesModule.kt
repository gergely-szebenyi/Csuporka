package com.prekogdevs.csuporka.mobile.recipes

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val recipesModule = module {
    single<RecipeRepository> { InMemoryRecipeRepository() }
    viewModelOf(::RecipeListViewModel)
    viewModel { parameters -> RecipeDetailViewModel(recipeId = parameters.get(), repository = get()) }
    viewModel { parameters -> RecipeFormViewModel(recipeId = parameters.getOrNull(), repository = get()) }
}
