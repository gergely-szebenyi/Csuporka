package com.prekogdevs.csuporka.mobile.recipes

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeDraft
import com.prekogdevs.csuporka.mobile.domain.recipe.validate
import com.prekogdevs.csuporka.mobile.domain.result.FieldError
import com.prekogdevs.csuporka.mobile.domain.result.FieldErrorCode
import com.prekogdevs.csuporka.mobile.domain.result.Result

/**
 * Everything typed and chosen in the recipe form, starting from [recipe] or from nothing. The form
 * always starts with at least one ingredient line, which may be empty.
 */
@Stable
internal class RecipeFormFields(recipe: Recipe? = null) {

    val name = TextFieldState(recipe?.name.orEmpty())
    val description = TextFieldState(recipe?.description.orEmpty())

    private val _lines = mutableStateListOf<IngredientFields>()
    val lines: List<IngredientFields> get() = _lines

    var categories: Set<Category> by mutableStateOf(recipe?.categories.orEmpty())
        private set

    private var nextKey = 0

    init {
        recipe?.ingredients?.forEach { _lines += IngredientFields(nextKey++, it) }
        if (_lines.isEmpty()) addLine()
    }

    private val initial = content()

    /** Whether saving would store something else than what the form started with. */
    val hasChanged: Boolean get() = content() != initial

    /** Adds an empty line at the end, and returns it. */
    fun addLine(): IngredientFields = IngredientFields(nextKey++).also { _lines += it }

    fun removeLine(line: IngredientFields) {
        _lines -= line
    }

    /** Chooses the [category], or clears it when it is chosen. */
    fun toggle(category: Category) {
        categories = if (category in categories) categories - category else categories + category
    }

    /** What saving would store. Only for a form without [problems]: an incomplete line is left out. */
    fun toDraft(): RecipeDraft = RecipeDraft(
        name = name.trimmed,
        description = description.trimmed,
        ingredients = lines.mapNotNull { it.toIngredientLine() },
        categories = categories,
    )

    /**
     * Every reason why the form cannot be saved. The field rules are the contract's; only an
     * incomplete line is found here, because a line without a unit does not fit in a [RecipeDraft].
     */
    fun problems(): RecipeFormProblems {
        val errors = when (val result = toDraft().validate()) {
            is Result.Success -> emptyList()
            is Result.Error -> result.error.fieldErrors
        }
        val completeLines = lines.filter { it.toIngredientLine() != null }
        val lineProblems = buildMap {
            lines.forEach { line -> line.missingCells()?.let { put(line.key, it) } }
            errors.forEach { error ->
                val (index, cell) = LinePath.matchEntire(error.field)?.destructured ?: return@forEach
                val key = completeLines[index.toInt()].key
                if (key !in this) error.max?.let { put(key, LineProblem.TooLong(LineCell.of(cell), it)) }
            }
        }
        return RecipeFormProblems(
            name = errors.problemOf("name"),
            description = errors.problemOf("description"),
            lines = lineProblems,
            firstLine = lines.firstOrNull { it.key in lineProblems }?.key,
        )
    }

    private fun content() = Content(
        name = name.trimmed,
        description = description.trimmed,
        lines = lines.filterNot { it.isEmpty }.map { Triple(it.quantity.trimmed, it.unit, it.name.trimmed) },
        categories = categories,
    )

    private data class Content(
        val name: String,
        val description: String,
        val lines: List<Triple<String, MeasurementUnit?, String>>,
        val categories: Set<Category>,
    )

    private companion object {
        /** The contract's path of a line's cell, such as `ingredients[2].name`. */
        val LinePath = Regex("""ingredients\[(\d+)]\.(\w+)""")
    }
}

/** One ingredient line of the form. The [key] stays the same while other lines come and go. */
@Stable
internal class IngredientFields(val key: Int, line: IngredientLine? = null) {

    val quantity = TextFieldState(line?.quantity.orEmpty())
    var unit: MeasurementUnit? by mutableStateOf(line?.unit)
    val name = TextFieldState(line?.name.orEmpty())

    val isEmpty: Boolean get() = quantity.text.isBlank() && unit == null && name.text.isBlank()

    /** The line, or `null` while any of its cells is empty. */
    fun toIngredientLine(): IngredientLine? {
        val unit = unit ?: return null
        if (quantity.text.isBlank() || name.text.isBlank()) return null
        return IngredientLine(quantity.trimmed, unit, name.trimmed)
    }

    /** The empty cells of a started line; `null` when the line is complete or not started. */
    fun missingCells(): LineProblem.Incomplete? {
        if (isEmpty || toIngredientLine() != null) return null
        return LineProblem.Incomplete(
            buildSet {
                if (quantity.text.isBlank()) add(LineCell.QUANTITY)
                if (unit == null) add(LineCell.UNIT)
                if (name.text.isBlank()) add(LineCell.NAME)
            },
        )
    }
}

/**
 * @property lines the problem of each line that has one, by the line's key.
 * @property firstLine the key of the first line with a problem.
 */
internal data class RecipeFormProblems(
    val name: TextProblem? = null,
    val description: TextProblem? = null,
    val lines: Map<Int, LineProblem> = emptyMap(),
    val firstLine: Int? = null,
) {
    /** The topmost place with a problem; `null` when the form can be saved. */
    val first: ProblemPlace?
        get() = when {
            name != null -> ProblemPlace.Name
            firstLine != null -> ProblemPlace.Line(firstLine)
            description != null -> ProblemPlace.Description
            else -> null
        }
}

internal sealed interface TextProblem {
    data object Missing : TextProblem
    data class TooLong(val max: Int) : TextProblem
}

internal enum class LineCell {
    QUANTITY, UNIT, NAME;

    companion object {
        /** The cell that the contract calls [field]. */
        fun of(field: String): LineCell = entries.first { it.name.equals(field, ignoreCase = true) }
    }
}

internal sealed interface LineProblem {
    /** The cells to mark in red. */
    val cells: Set<LineCell>

    data class Incomplete(override val cells: Set<LineCell>) : LineProblem
    data class TooLong(val cell: LineCell, val max: Int) : LineProblem {
        override val cells: Set<LineCell> get() = setOf(cell)
    }
}

internal sealed interface ProblemPlace {
    data object Name : ProblemPlace
    data object Description : ProblemPlace
    data class Line(val key: Int) : ProblemPlace
}

private val TextFieldState.trimmed: String get() = text.toString().trim()

private fun List<FieldError>.problemOf(field: String): TextProblem? {
    val error = firstOrNull { it.field == field } ?: return null
    val max = error.max
    return if (error.code == FieldErrorCode.TOO_LONG && max != null) TextProblem.TooLong(max) else TextProblem.Missing
}
