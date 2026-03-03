package org.example.project.di

import co.touchlab.kermit.Logger
import org.example.project.api.DogApi
import org.koin.dsl.module

val apiModule =
    module {
        factory { DogApi(Logger.withTag("DogApi")) }
    }
