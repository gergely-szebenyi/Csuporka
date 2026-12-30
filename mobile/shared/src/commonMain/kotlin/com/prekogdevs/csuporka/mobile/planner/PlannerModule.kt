package com.prekogdevs.csuporka.mobile.planner

import kotlin.time.Clock
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val plannerModule = module {
    single<PlanRepository> { InMemoryPlanRepository(recipes = get(), clock = Clock.System) }
    viewModelOf(::PlannerViewModel)
}
