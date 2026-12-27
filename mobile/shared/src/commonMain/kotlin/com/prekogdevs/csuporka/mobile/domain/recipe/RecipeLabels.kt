package com.prekogdevs.csuporka.mobile.domain.recipe

import com.prekogdevs.csuporka.mobile.resources.Res
import com.prekogdevs.csuporka.mobile.resources.category_fish
import com.prekogdevs.csuporka.mobile.resources.category_meat
import com.prekogdevs.csuporka.mobile.resources.category_pasta
import com.prekogdevs.csuporka.mobile.resources.category_potato
import com.prekogdevs.csuporka.mobile.resources.category_rice
import com.prekogdevs.csuporka.mobile.resources.category_vegetable_stew
import com.prekogdevs.csuporka.mobile.resources.unit_coffee_spoon
import com.prekogdevs.csuporka.mobile.resources.unit_decagram
import com.prekogdevs.csuporka.mobile.resources.unit_deciliter
import com.prekogdevs.csuporka.mobile.resources.unit_gram
import com.prekogdevs.csuporka.mobile.resources.unit_kilogram
import com.prekogdevs.csuporka.mobile.resources.unit_liter
import com.prekogdevs.csuporka.mobile.resources.unit_milliliter
import com.prekogdevs.csuporka.mobile.resources.unit_pinch
import com.prekogdevs.csuporka.mobile.resources.unit_piece
import com.prekogdevs.csuporka.mobile.resources.unit_tablespoon
import com.prekogdevs.csuporka.mobile.resources.unit_teaspoon
import org.jetbrains.compose.resources.StringResource

/** The category's Hungarian label, such as Főzelék. The UI shows it with `stringResource(category.label)`. */
val Category.label: StringResource
    get() = when (this) {
        Category.VEGETABLE_STEW -> Res.string.category_vegetable_stew
        Category.MEAT -> Res.string.category_meat
        Category.FISH -> Res.string.category_fish
        Category.RICE -> Res.string.category_rice
        Category.POTATO -> Res.string.category_potato
        Category.PASTA -> Res.string.category_pasta
    }

/** The unit's Hungarian label, such as dkg. The UI shows it with `stringResource(unit.label)`. */
val MeasurementUnit.label: StringResource
    get() = when (this) {
        MeasurementUnit.GRAM -> Res.string.unit_gram
        MeasurementUnit.DECAGRAM -> Res.string.unit_decagram
        MeasurementUnit.KILOGRAM -> Res.string.unit_kilogram
        MeasurementUnit.MILLILITER -> Res.string.unit_milliliter
        MeasurementUnit.DECILITER -> Res.string.unit_deciliter
        MeasurementUnit.LITER -> Res.string.unit_liter
        MeasurementUnit.PIECE -> Res.string.unit_piece
        MeasurementUnit.TABLESPOON -> Res.string.unit_tablespoon
        MeasurementUnit.TEASPOON -> Res.string.unit_teaspoon
        MeasurementUnit.COFFEE_SPOON -> Res.string.unit_coffee_spoon
        MeasurementUnit.PINCH -> Res.string.unit_pinch
    }
