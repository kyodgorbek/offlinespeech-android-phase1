package com.yodgorbek.offlinespeech.presentation.reader

sealed interface ReaderIntent {
    data class ImportText(val title: String, val text: String) : ReaderIntent
    data object PlayClicked : ReaderIntent
    data object PauseClicked : ReaderIntent
    data object StopClicked : ReaderIntent
    data class ChunkFinished(val index: Int) : ReaderIntent
    data class RateChanged(val rate: Float) : ReaderIntent
}
