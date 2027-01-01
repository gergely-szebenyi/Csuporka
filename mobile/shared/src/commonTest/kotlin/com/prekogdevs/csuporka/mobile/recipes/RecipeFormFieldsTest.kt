package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.containsOnly
import assertk.assertions.hasSize
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import kotlin.test.Test

class RecipeFormFieldsTest {

    private val lentils = IngredientLine("500", MeasurementUnit.GRAM, "Lencse")
    private val onion = IngredientLine("2", MeasurementUnit.PIECE, "Vöröshagyma")
    private val bayLeaf = IngredientLine("3", MeasurementUnit.PIECE, "Babérlevél")

    @Test
    fun newForm_isEmptyWithOneLine() {
        val form = RecipeFormFields()

        assertThat(form.lines).hasSize(1)
        assertThat(form.toDraft()).isEqualTo(RecipeDraft("", "", emptyList(), emptySet()))
        assertThat(form.hasChanged).isFalse()
    }

    @Test
    fun existingRecipe_comesBackUnchanged() {
        val recipe = recipe("Lencsefőzelék", "Első sor\nMásodik", listOf(lentils, onion), setOf(Category.MEAT))

        val form = RecipeFormFields(recipe)

        assertThat(form.toDraft())
            .isEqualTo(RecipeDraft(recipe.name, recipe.description, recipe.ingredients, recipe.categories))
        assertThat(form.hasChanged).isFalse()
        assertThat(form.problems()).isEqualTo(RecipeFormProblems())
    }

    @Test
    fun spacesAroundTheTexts_areRemoved() {
        val form = RecipeFormFields()
        form.name.type(" Bableves ")
        form.description.type("\n Első\n\nMásodik \n")
        form.lines.single().fill(" 1/2 ", MeasurementUnit.LITER, " Tej ")

        assertThat(form.toDraft()).isEqualTo(
            RecipeDraft(
                name = "Bableves",
                description = "Első\n\nMásodik",
                ingredients = listOf(IngredientLine("1/2", MeasurementUnit.LITER, "Tej")),
                categories = emptySet(),
            ),
        )
    }

    @Test
    fun missingName_isAProblem_alsoWhenItIsOnlySpaces() {
        val form = RecipeFormFields()
        assertThat(form.problems().name).isEqualTo(TextProblem.Missing)

        form.name.type("   ")
        assertThat(form.problems().first).isEqualTo(ProblemPlace.Name)

        form.name.type("Bableves")
        assertThat(form.problems().first).isNull()
    }

    @Test
    fun emptyLines_areLeftOut_andTheOthersKeepTheirOrder() {
        val form = RecipeFormFields(recipe(ingredients = listOf(lentils, onion, bayLeaf)))
        with(form.lines[1]) {
            quantity.type("")
            unit = null
            name.type(" ")
        }

        assertThat(form.problems().first).isNull()
        assertThat(form.toDraft().ingredients).containsExactly(lentils, bayLeaf)
    }

    @Test
    fun startedLine_namesItsMissingCells() {
        val form = RecipeFormFields(recipe(ingredients = listOf(lentils)))
        val line = form.addLine()
        line.quantity.type("1")
        line.name.type("Só")
        assertThat(form.problems().lines[line.key]).isEqualTo(LineProblem.Incomplete(setOf(LineCell.UNIT)))
        assertThat(form.problems().first).isEqualTo(ProblemPlace.Line(line.key))

        line.quantity.type("")
        assertThat(form.problems().lines[line.key])
            .isEqualTo(LineProblem.Incomplete(setOf(LineCell.QUANTITY, LineCell.UNIT)))
    }

    @Test
    fun aLineWithoutItsQuantityOrName_isNotComplete() {
        val form = RecipeFormFields()
        val line = form.lines.single()
        for ((quantity, name, missing) in listOf(
            Triple(" ", "Só", LineCell.QUANTITY),
            Triple("1", " ", LineCell.NAME),
        )) {
            line.fill(quantity, MeasurementUnit.GRAM, name)

            assertThat(line.toIngredientLine()).isNull()
            assertThat(form.problems().lines.getValue(line.key).cells).containsOnly(missing)
        }
    }

    @Test
    fun everyLine_hasItsOwnKey() {
        val form = RecipeFormFields(recipe(ingredients = listOf(lentils, onion)))
        repeat(2) { form.addLine() }

        assertThat(form.lines.map { it.key }.toSet()).hasSize(4)
    }

    @Test
    fun textsAtTheirLimit_areFine_andOneMoreCharacterIsNot() {
        val form = RecipeFormFields()
        form.name.type("a".repeat(100))
        form.description.type("a".repeat(5000))
        val line = form.lines.single()
        line.fill("1".repeat(20), MeasurementUnit.GRAM, "a".repeat(100))
        assertThat(form.problems()).isEqualTo(RecipeFormProblems())

        form.name.type("a".repeat(101))
        form.description.type("a".repeat(5001))
        line.quantity.type("1".repeat(21))
        assertThat(form.problems()).isEqualTo(
            RecipeFormProblems(
                name = TextProblem.TooLong(100),
                description = TextProblem.TooLong(5000),
                lines = mapOf(line.key to LineProblem.TooLong(LineCell.QUANTITY, 20)),
                firstLine = line.key,
            ),
        )

        assertThat(form.problems().lines.getValue(line.key).cells).containsOnly(LineCell.QUANTITY)

        line.quantity.type("1")
        line.name.type("a".repeat(101))
        assertThat(form.problems().lines[line.key]).isEqualTo(LineProblem.TooLong(LineCell.NAME, 100))
    }

    @Test
    fun tooLongText_isFoundInItsOwnLine_behindEmptyAndIncompleteOnes() {
        val form = RecipeFormFields(recipe(name = "Bableves"))
        val incomplete = form.addLine().apply { quantity.type("1") }
        form.addLine().fill("1", MeasurementUnit.GRAM, "Só")
        val tooLong = form.addLine().apply { fill("1".repeat(21), MeasurementUnit.GRAM, "Bors") }

        val problems = form.problems()

        assertThat(problems.lines).isEqualTo(
            mapOf(
                incomplete.key to LineProblem.Incomplete(setOf(LineCell.UNIT, LineCell.NAME)),
                tooLong.key to LineProblem.TooLong(LineCell.QUANTITY, 20),
            ),
        )
        assertThat(problems.firstLine).isEqualTo(incomplete.key)
    }

    @Test
    fun removingALine_keepsTheOthers() {
        val form = RecipeFormFields(recipe(ingredients = listOf(lentils, onion, bayLeaf)))
        val keys = form.lines.map { it.key }

        form.removeLine(form.lines[1])

        assertThat(form.toDraft().ingredients).containsExactly(lentils, bayLeaf)
        assertThat(form.lines.map { it.key }).containsExactly(keys[0], keys[2])
        assertThat(form.addLine().key in keys).isFalse()
    }

    @Test
    fun categories_areChosenAndCleared() {
        val form = RecipeFormFields()
        form.toggle(Category.MEAT)
        form.toggle(Category.FISH)
        form.toggle(Category.MEAT)

        assertThat(form.toDraft().categories).isEqualTo(setOf(Category.FISH))
    }

    @Test
    fun hasChanged_onlyWhenSomethingElseWouldBeSaved() {
        val form = RecipeFormFields(recipe(name = "Bableves", ingredients = listOf(lentils)))

        form.addLine()
        form.name.type("Bableves ")
        assertThat(form.hasChanged).isFalse()

        form.name.type("Bablevese")
        assertThat(form.hasChanged).isTrue()

        form.name.type("Bableves")
        assertThat(form.hasChanged).isFalse()

        form.lines[0].unit = MeasurementUnit.DECAGRAM
        assertThat(form.hasChanged).isTrue()
    }

    @Test
    fun firstProblem_isTheTopmostOne() {
        val form = RecipeFormFields(recipe(name = "", description = "a".repeat(100_000)))
        val line = form.lines.single().apply { name.type("Tej") }

        assertThat(form.problems().first).isEqualTo(ProblemPlace.Name)
        form.name.type("Tejbegríz")
        assertThat(form.problems().first).isEqualTo(ProblemPlace.Line(line.key))
        form.removeLine(line)
        assertThat(form.problems().first).isEqualTo(ProblemPlace.Description)
    }
}

internal fun TextFieldState.type(text: String) = setTextAndPlaceCursorAtEnd(text)

private fun IngredientFields.fill(quantity: String, unit: MeasurementUnit, name: String) {
    this.quantity.type(quantity)
    this.unit = unit
    this.name.type(name)
}
