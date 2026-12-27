package com.prekogdevs.csuporka.mobile.domain.recipe

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.prekogdevs.csuporka.contract.recipe.IngredientLineDto
import com.prekogdevs.csuporka.contract.recipe.RecipeRequestDto
import kotlin.test.Test
import com.prekogdevs.csuporka.contract.recipe.Category as ContractCategory
import com.prekogdevs.csuporka.contract.recipe.MeasurementUnit as ContractMeasurementUnit

class RecipeMappingTest {

    @Test
    fun categoryNames_matchTheContractInTheSameOrder() {
        assertThat(Category.entries.map { it.name })
            .isEqualTo(ContractCategory.entries.map { it.name })
    }

    @Test
    fun measurementUnitNames_matchTheContractInTheSameOrder() {
        assertThat(MeasurementUnit.entries.map { it.name })
            .isEqualTo(ContractMeasurementUnit.entries.map { it.name })
    }

    @Test
    fun everyCategory_mapsToTheContractConstantOfTheSameNameAndBack() {
        Category.entries.forEach { category ->
            assertThat(category.toContract().name).isEqualTo(category.name)
            assertThat(category.toContract().toDomain()).isEqualTo(category)
        }
        ContractCategory.entries.forEach { category ->
            assertThat(category.toDomain().toContract()).isEqualTo(category)
        }
    }

    @Test
    fun everyMeasurementUnit_mapsToTheContractConstantOfTheSameNameAndBack() {
        MeasurementUnit.entries.forEach { unit ->
            assertThat(unit.toContract().name).isEqualTo(unit.name)
            assertThat(unit.toContract().toDomain()).isEqualTo(unit)
        }
        ContractMeasurementUnit.entries.forEach { unit ->
            assertThat(unit.toDomain().toContract()).isEqualTo(unit)
        }
    }

    @Test
    fun toRequestDto_copiesTheFieldsUnchanged() {
        val draft = RecipeDraft(
            name = " Lencsefőzelék ",
            description = "Áztasd be előző este.",
            ingredients = listOf(
                IngredientLine(quantity = "50", unit = MeasurementUnit.DECAGRAM, name = "lencse"),
                IngredientLine(quantity = "1", unit = MeasurementUnit.PINCH, name = "só"),
            ),
            categories = setOf(Category.VEGETABLE_STEW),
        )

        assertThat(draft.toRequestDto()).isEqualTo(
            RecipeRequestDto(
                name = " Lencsefőzelék ",
                description = "Áztasd be előző este.",
                ingredients = listOf(
                    IngredientLineDto(quantity = "50", unit = ContractMeasurementUnit.DECAGRAM, name = "lencse"),
                    IngredientLineDto(quantity = "1", unit = ContractMeasurementUnit.PINCH, name = "só"),
                ),
                categories = listOf(ContractCategory.VEGETABLE_STEW),
            ),
        )
    }

    @Test
    fun categoriesChosenInAnotherOrder_areListedAndSentInEnumOrder() {
        val draft = RecipeDraft(
            name = "Rakott tészta",
            description = "",
            ingredients = emptyList(),
            categories = linkedSetOf(Category.PASTA, Category.VEGETABLE_STEW),
        )

        assertThat(draft.categories.sorted()).containsExactly(Category.VEGETABLE_STEW, Category.PASTA)
        assertThat(draft.toRequestDto().categories)
            .containsExactly(ContractCategory.VEGETABLE_STEW, ContractCategory.PASTA)
    }
}
