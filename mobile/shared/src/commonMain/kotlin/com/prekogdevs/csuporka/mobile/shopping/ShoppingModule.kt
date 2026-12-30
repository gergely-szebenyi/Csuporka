package com.prekogdevs.csuporka.mobile.shopping

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val shoppingModule = module {
    single<ShoppingListRepository> { InMemoryShoppingListRepository(plans = get(), recipes = get()) }
    viewModelOf(::ShoppingListViewModel)
}
