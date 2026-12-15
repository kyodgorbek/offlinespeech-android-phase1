package com.yodgorbek.offlinespeech.presentation.reader

import com.yodgorbek.offlinespeech.domain.text.TextChunker
import com.yodgorbek.offlinespeech.presentation.mvi.Reducer
import com.yodgorbek.offlinespeech.presentation.mvi.Reduction

object ReaderReducer : Reducer<ReaderUiState, ReaderIntent, ReaderEffect> {
    const val NO_TEXT_MESSAGE = "No readable text found."
    const val IMPORT_FIRST_MESSAGE = "Import a document first."
    const val FINISHED_MESSAGE = "Finished reading."
    const val MIN_RATE = 0.5f
    const val MAX_RATE = 2f

    override fun reduce(state: ReaderUiState, intent: ReaderIntent): Reduction<ReaderUiState, ReaderEffect> =
        when (intent) {
            is ReaderIntent.ImportText -> reduceImport(state, intent)
            ReaderIntent.PlayClicked -> reducePlay(state)
            ReaderIntent.PauseClicked -> Reduction(state.copy(isPlaying = false))
            ReaderIntent.StopClicked -> Reduction(state.copy(isPlaying = false, currentChunk = 0))
            is ReaderIntent.ChunkFinished -> reduceChunkFinished(state, intent.index)
            is ReaderIntent.RateChanged ->
                Reduction(state.copy(speechRate = intent.rate.coerceIn(MIN_RATE, MAX_RATE)))
        }

    private fun reduceImport(state: ReaderUiState, intent: ReaderIntent.ImportText): Reduction<ReaderUiState, ReaderEffect> {
        val chunks = TextChunker.chunk(intent.text)
        val next = state.copy(title = intent.title, chunks = chunks, currentChunk = 0, isPlaying = false)
        return if (chunks.isEmpty()) {
            Reduction(next, listOf(ReaderEffect.ShowMessage(NO_TEXT_MESSAGE)))
        } else {
            Reduction(next)
        }
    }

    private fun reducePlay(state: ReaderUiState): Reduction<ReaderUiState, ReaderEffect> =
        if (!state.hasDocument) {
            Reduction(state, listOf(ReaderEffect.ShowMessage(IMPORT_FIRST_MESSAGE)))
        } else {
            Reduction(state.copy(isPlaying = true))
        }

    private fun reduceChunkFinished(state: ReaderUiState, index: Int): Reduction<ReaderUiState, ReaderEffect> {
        // Ignore callbacks for chunks that are no longer current (for example after pause or stop).
        if (!state.isPlaying || index != state.currentChunk) return Reduction(state)

        val next = state.currentChunk + 1
        return if (next < state.chunks.size) {
            Reduction(state.copy(currentChunk = next))
        } else {
            Reduction(
                state.copy(isPlaying = false, currentChunk = 0),
                listOf(ReaderEffect.ShowMessage(FINISHED_MESSAGE)),
            )
        }
    }
}
