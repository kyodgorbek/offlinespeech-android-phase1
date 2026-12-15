package com.yodgorbek.offlinespeech.presentation.mvi

/** Result of reducing one intent: the new immutable state plus any one-time effects. */
data class Reduction<S, E>(
    val state: S,
    val effects: List<E> = emptyList(),
)
