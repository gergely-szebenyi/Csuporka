package com.prekogdevs.csuporka.mobile.notifications

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val notificationsModule = module {
    includes(notificationAccessModule)
    single { PushMessages() }
    single<NotificationRepository> { InMemoryNotificationRepository() }
    viewModelOf(::ReminderViewModel)
    viewModelOf(::NotificationSettingsViewModel)
}
