package org.example.project.di

import org.example.project.viewmodel.DogViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val viewModelModule =
    module {
        viewModel { DogViewModel(get()) }
    }
