package com.prekogdevs.csuporka.mobile.profile

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.binds
import org.koin.dsl.module

internal val profileModule = module {
    single { InMemoryAccountRepository() } binds arrayOf(ProfileRepository::class, HouseholdRepository::class)
    viewModelOf(::ProfileViewModel)
    viewModelOf(::CreateHouseholdViewModel)
    viewModelOf(::InviteViewModel)
    viewModelOf(::ScannerViewModel)
}
