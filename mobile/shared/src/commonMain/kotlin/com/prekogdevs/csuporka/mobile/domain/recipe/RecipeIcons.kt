package com.prekogdevs.csuporka.mobile.domain.recipe

import com.prekogdevs.csuporka.mobile.designsystem.icon.CsuporkaIcons
import org.jetbrains.compose.resources.DrawableResource

/** The category's ink drawing. The UI draws it with `painterResource(category.icon)`. */
internal val Category.icon: DrawableResource
    get() = when (this) {
        Category.VEGETABLE_STEW -> CsuporkaIcons.Category.fozelek
        Category.MEAT -> CsuporkaIcons.Category.hus
        Category.FISH -> CsuporkaIcons.Category.hal
        Category.RICE -> CsuporkaIcons.Category.rizs
        Category.POTATO -> CsuporkaIcons.Category.krumpli
        Category.PASTA -> CsuporkaIcons.Category.teszta
    }
