package com.prekogdevs.csuporka.mobile.recipes

import com.prekogdevs.csuporka.mobile.domain.recipe.Category
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.FISH
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.MEAT
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.PASTA
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.POTATO
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.RICE
import com.prekogdevs.csuporka.mobile.domain.recipe.Category.VEGETABLE_STEW
import com.prekogdevs.csuporka.mobile.domain.recipe.IngredientLine
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.DECAGRAM
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.DECILITER
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.GRAM
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.KILOGRAM
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.LITER
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.PIECE
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.PINCH
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.TABLESPOON
import com.prekogdevs.csuporka.mobile.domain.recipe.MeasurementUnit.TEASPOON
import com.prekogdevs.csuporka.mobile.domain.recipe.Recipe
import com.prekogdevs.csuporka.mobile.domain.recipe.RecipeId
import kotlin.uuid.Uuid

/**
 * The 14 recipes of the Figma recipe collection (4.1), in the backend's Hungarian order. They stand
 * for what a household typed in, so their text is data and not a string resource.
 * `app-recipes-connect` deletes them.
 */
internal val sampleRecipes: List<Recipe> = listOf(
    sample(
        number = 1,
        name = "Bableves",
        categories = setOf(VEGETABLE_STEW, MEAT),
        description = "A babot előző este áztasd be. A füstölt húst a babbal együtt főzd puhára.",
        ingredients = listOf(
            line("400", GRAM, "Szárazbab"),
            line("50", DECAGRAM, "Füstölt csülök"),
            line("2", PIECE, "Sárgarépa"),
            line("1", PIECE, "Petrezselyemgyökér"),
            line("1", TABLESPOON, "Pirospaprika"),
        ),
    ),
    sample(
        number = 2,
        name = "Brassói aprópecsenye",
        categories = setOf(MEAT, POTATO),
        description = "A krumplit külön süsd ropogósra, és csak a végén forgasd össze a hússal.",
        ingredients = listOf(
            line("60", DECAGRAM, "Sertéscomb"),
            line("1", KILOGRAM, "Burgonya"),
            line("4", PIECE, "Fokhagymagerezd"),
            line("1", TEASPOON, "Majoránna"),
        ),
    ),
    sample(
        number = 3,
        name = "Gombapaprikás galuskával",
        categories = setOf(PASTA),
        ingredients = listOf(
            line("50", DECAGRAM, "Csiperkegomba"),
            line("1", PIECE, "Vöröshagyma"),
            line("2", DECILITER, "Tejföl"),
            line("30", DECAGRAM, "Liszt"),
            line("2", PIECE, "Tojás"),
        ),
    ),
    sample(
        number = 4,
        name = "Gulyásleves",
        categories = setOf(MEAT, POTATO),
        description = "Lassú tűzön, legalább két órán át főzd.\n" +
            "A krumplit csak az utolsó fél órában tedd bele.",
        ingredients = listOf(
            line("60", DECAGRAM, "Marhalábszár"),
            line("50", DECAGRAM, "Burgonya"),
            line("2", PIECE, "Vöröshagyma"),
            line("1-2", PIECE, "Paprika"),
            line("2", TABLESPOON, "Pirospaprika"),
            line("1", TEASPOON, "Őrölt kömény"),
        ),
    ),
    sample(
        number = 5,
        name = "Lecsó kolbásszal",
        categories = setOf(VEGETABLE_STEW),
        ingredients = listOf(
            line("1", KILOGRAM, "Paprika"),
            line("50", DECAGRAM, "Paradicsom"),
            line("2", PIECE, "Vöröshagyma"),
            line("1", PIECE, "Kolbász"),
        ),
    ),
    sample(
        number = 6,
        name = "Lencsefőzelék fasírttal",
        categories = setOf(VEGETABLE_STEW, MEAT),
        description = "A lencsét előző este áztasd be. Babérlevéllel főzd puhára, rántással sűrítsd, a végén egy kevés ecet.",
        ingredients = listOf(
            line("500", GRAM, "Lencse"),
            line("2", PIECE, "Vöröshagyma"),
            line("3", PIECE, "Babérlevél"),
            line("500", GRAM, "Darált sertéshús"),
            line("1", PIECE, "Zsemle"),
            line("1", PIECE, "Tojás"),
        ),
    ),
    sample(
        number = 7,
        name = "Paprikás csirke nokedlivel",
        categories = setOf(MEAT, PASTA),
        description = "A tejfölt egy kanál liszttel keverd el, és úgy add a szafthoz.",
        ingredients = listOf(
            line("1", KILOGRAM, "Csirkecomb"),
            line("2", TABLESPOON, "Pirospaprika"),
            line("400", GRAM, "Tejföl"),
            line("300", GRAM, "Liszt"),
        ),
    ),
    sample(
        number = 8,
        name = "Rakott krumpli",
        categories = setOf(POTATO),
        ingredients = listOf(
            line("1,5", KILOGRAM, "Burgonya"),
            line("6", PIECE, "Tojás"),
            line("1", PIECE, "Kolbász"),
            line("400", GRAM, "Tejföl"),
        ),
    ),
    sample(
        number = 9,
        name = "Rántott hal krumplipürével",
        categories = setOf(FISH, POTATO),
        description = "Anya receptje, panírmorzsa helyett pankóval. A pürébe egy kanál tejföl is mehet.\n" +
            "streetkitchen.hu/rantott-hal",
    ),
    sample(
        number = 10,
        name = "Rizibizi csirkemellel",
        categories = setOf(RICE),
        ingredients = listOf(
            line("30", DECAGRAM, "Rizs"),
            line("20", DECAGRAM, "Zöldborsó"),
            line("50", DECAGRAM, "Csirkemell"),
            line("1/2", TEASPOON, "Fehérbors"),
        ),
    ),
    sample(
        number = 11,
        name = "Sajtos tészta",
        categories = setOf(PASTA),
        ingredients = listOf(
            line("50", DECAGRAM, "Spagetti"),
            line("20", DECAGRAM, "Trappista sajt"),
            line("2", DECILITER, "Tejföl"),
            line("1", PINCH, "Só"),
        ),
    ),
    sample(
        number = 12,
        name = "Spenótfőzelék tükörtojással",
        categories = setOf(VEGETABLE_STEW),
        description = "A fokhagymát csak a végén add hozzá.",
        ingredients = listOf(
            line("60", DECAGRAM, "Spenót"),
            line("3", DECILITER, "Tej"),
            line("2", TABLESPOON, "Liszt"),
            line("4", PIECE, "Tojás"),
        ),
    ),
    sample(
        number = 13,
        name = "Tejfölös hal",
        categories = setOf(FISH),
        description = "Az alapötlet innen van: https://streetkitchen.hu/tejfolos-hal, de kapor nélkül is finom.",
        ingredients = listOf(
            line("80", DECAGRAM, "Harcsafilé"),
            line("3", DECILITER, "Tejföl"),
            line("1", PIECE, "Citrom"),
        ),
    ),
    sample(
        number = 14,
        name = "Töltött paprika",
        categories = setOf(MEAT, RICE),
        ingredients = listOf(
            line("8", PIECE, "Paprika"),
            line("50", DECAGRAM, "Darált sertéshús"),
            line("10", DECAGRAM, "Rizs"),
            line("1", LITER, "Paradicsomlé"),
        ),
    ),
)

private fun sample(
    number: Int,
    name: String,
    categories: Set<Category>,
    description: String = "",
    ingredients: List<IngredientLine> = emptyList(),
) = Recipe(
    id = RecipeId(Uuid.parse("00000000-0000-4000-8000-${number.toString().padStart(12, '0')}")),
    name = name,
    description = description,
    ingredients = ingredients,
    categories = categories,
)

private fun line(quantity: String, unit: MeasurementUnit, name: String) = IngredientLine(quantity, unit, name)
