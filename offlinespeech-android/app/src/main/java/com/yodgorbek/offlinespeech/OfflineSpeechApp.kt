package com.yodgorbek.offlinespeech

import android.app.Application
import com.yodgorbek.offlinespeech.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class OfflineSpeechApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@OfflineSpeechApp)
            modules(appModule)
        }
    }
}
