package com.prekogdevs.csuporka.mobile.config

import org.koin.dsl.module

val configModule = module {
    single<Environment> { buildEnvironment }
}
