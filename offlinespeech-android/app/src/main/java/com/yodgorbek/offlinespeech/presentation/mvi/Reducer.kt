package com.yodgorbek.offlinespeech.presentation.mvi

/** Pure function from (current state, intent) to the next state. No side effects. */
fun interface Reducer<S, I, E> {
    fun reduce(state: S, intent: I): Reduction<S, E>
}
