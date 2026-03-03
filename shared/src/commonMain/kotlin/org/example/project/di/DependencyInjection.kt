package org.example.project.di

import co.touchlab.skie.configuration.annotations.DefaultArgumentInterop
import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration

object DependencyInjection {
    @DefaultArgumentInterop.Enabled
    fun start(appDeclaration: KoinAppDeclaration = {}) {
        startKoin {
            modules(apiModule, viewModelModule)
            appDeclaration()
        }
    }
}
