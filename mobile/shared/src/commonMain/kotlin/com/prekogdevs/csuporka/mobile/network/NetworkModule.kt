package com.prekogdevs.csuporka.mobile.network

import com.prekogdevs.csuporka.mobile.config.buildLocalHost
import org.koin.dsl.module

val networkModule = module {
    single { createHttpClient(createHttpEngine()) }
    single { ApiClient(httpClient = get(), baseUrl = baseUrl(environment = get(), localHost = buildLocalHost)) }
}
