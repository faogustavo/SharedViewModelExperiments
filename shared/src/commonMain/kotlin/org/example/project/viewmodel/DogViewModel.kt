package org.example.project.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.example.project.api.DogApi

class DogViewModel(
    private val api: DogApi,
) : ViewModel() {
    private val _state = MutableStateFlow<State>(State.Loading)
    val state = _state.asStateFlow()

    fun fetchBreeds() {
        _state.value = State.Loading
        viewModelScope.launch {
            try {
                val breeds = api.listAll()
                _state.value = State.Success(breeds.message.keys.toList())
            } catch (e: Throwable) {
                _state.value = State.Error
            }
        }
    }

    sealed class State {
        data object Loading : State()

        data class Success(
            val data: List<String>,
        ) : State()

        data object Error : State()
    }
}
