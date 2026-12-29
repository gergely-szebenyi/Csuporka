package com.prekogdevs.csuporka.backend.recipes.api

import com.prekogdevs.csuporka.backend.common.error.FieldValidationException
import com.prekogdevs.csuporka.backend.common.openapi.ApiErrors
import com.prekogdevs.csuporka.backend.common.security.CurrentUser
import com.prekogdevs.csuporka.backend.recipes.service.RecipeService
import com.prekogdevs.csuporka.contract.error.ErrorCode
import com.prekogdevs.csuporka.contract.recipe.RecipeDto
import com.prekogdevs.csuporka.contract.recipe.RecipeListDto
import com.prekogdevs.csuporka.contract.recipe.RecipePaths
import com.prekogdevs.csuporka.contract.recipe.RecipeRequestDto
import com.prekogdevs.csuporka.contract.recipe.validateRecipe
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import kotlin.uuid.Uuid

/** The recipe endpoints of the contract's [RecipePaths], always on the caller's household. */
@RestController
class RecipeController(
    private val recipes: RecipeService,
) {

    @GetMapping(RecipePaths.RECIPES)
    fun listRecipes(@AuthenticationPrincipal currentUser: CurrentUser): RecipeListDto =
        RecipeListDto(recipes.list(currentUser.householdId).map { it.toDto() })

    @GetMapping(RecipePaths.RECIPE)
    @ApiErrors(ErrorCode.NOT_FOUND)
    fun getRecipe(
        @AuthenticationPrincipal currentUser: CurrentUser,
        @PathVariable recipeId: Uuid,
    ): RecipeDto = recipes.get(recipeId, currentUser.householdId).toDto()

    @PostMapping(RecipePaths.RECIPES)
    @ApiErrors(ErrorCode.VALIDATION_FAILED)
    @ResponseStatus(HttpStatus.CREATED)
    fun createRecipe(
        @AuthenticationPrincipal currentUser: CurrentUser,
        @RequestBody request: RecipeRequestDto,
    ): RecipeDto {
        requireValid(request)
        return recipes.create(
            householdId = currentUser.householdId,
            name = request.name,
            description = request.description,
            ingredients = request.ingredients.toDomain(),
            categories = request.categories.toSet(),
        ).toDto()
    }

    @PutMapping(RecipePaths.RECIPE)
    @ApiErrors(ErrorCode.VALIDATION_FAILED, ErrorCode.NOT_FOUND)
    fun updateRecipe(
        @AuthenticationPrincipal currentUser: CurrentUser,
        @PathVariable recipeId: Uuid,
        @RequestBody request: RecipeRequestDto,
    ): RecipeDto {
        requireValid(request)
        return recipes.update(
            id = recipeId,
            householdId = currentUser.householdId,
            name = request.name,
            description = request.description,
            ingredients = request.ingredients.toDomain(),
            categories = request.categories.toSet(),
        ).toDto()
    }

    @DeleteMapping(RecipePaths.RECIPE)
    @ApiErrors(ErrorCode.NOT_FOUND)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteRecipe(
        @AuthenticationPrincipal currentUser: CurrentUser,
        @PathVariable recipeId: Uuid,
    ) = recipes.delete(recipeId, currentUser.householdId)

    private fun requireValid(request: RecipeRequestDto) {
        val fieldErrors = validateRecipe(request)
        if (fieldErrors.isNotEmpty()) throw FieldValidationException(fieldErrors)
    }
}
