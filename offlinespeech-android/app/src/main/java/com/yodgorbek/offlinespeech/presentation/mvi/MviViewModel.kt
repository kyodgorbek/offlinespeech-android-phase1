package com.yodgorbek.offlinespeech.presentation.mvi

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Base ViewModel for MVI screens.
 * - [state] is a StateFlow of immutable UI state.
 * - [effects] is a SharedFlow for one-time events (messages, navigation).
 */
abstract class MviViewModel<S, I, E>(
    initialState: S,
    private val reducer: Reducer<S, I, E>,
) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<E>(extraBufferCapacity = EFFECT_BUFFER)
    val effects: SharedFlow<E> = _effects.asSharedFlow()

    fun dispatch(intent: I) {
        val result = reducer.reduce(_state.value, intent)
        _state.value = result.state
        result.effects.forEach { _effects.tryEmit(it) }
    }

    private companion object {
        const val EFFECT_BUFFER = 64
    }
}
