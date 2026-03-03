package org.example.project

import android.app.Application
import org.example.project.di.DependencyInjection
import org.koin.android.ext.koin.androidContext

class MainApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DependencyInjection.start {
            androidContext(this@MainApp)
        }
    }
}
