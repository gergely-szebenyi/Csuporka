package com.prekogdevs.csuporka.mobile.android

import android.app.Application
import com.prekogdevs.csuporka.mobile.app.initKoin
import org.koin.android.ext.koin.androidContext

class CsuporkaApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initKoin {
            androidContext(this@CsuporkaApplication)
        }
    }
}
