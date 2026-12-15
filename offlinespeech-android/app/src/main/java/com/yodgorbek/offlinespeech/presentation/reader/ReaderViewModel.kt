package com.yodgorbek.offlinespeech.presentation.reader

import com.yodgorbek.offlinespeech.domain.speech.SpeechEngine
import com.yodgorbek.offlinespeech.presentation.mvi.MviViewModel

/**
 * Reader screen logic. The reducer owns the playback state; this class only drives the speech engine
 * to match that state.
 *
 * Pause does not keep the position inside a chunk. Resuming restarts the current chunk.
 */
class ReaderViewModel(
    private val speechEngine: SpeechEngine,
) : MviViewModel<ReaderUiState, ReaderIntent, ReaderEffect>(
    initialState = ReaderUiState(),
    reducer = ReaderReducer,
) {

    fun importText(title: String, text: String) {
        speechEngine.stop()
        dispatch(ReaderIntent.ImportText(title, text))
    }

    fun play() {
        dispatch(ReaderIntent.PlayClicked)
        speakCurrentChunk()
    }

    fun pause() {
        dispatch(ReaderIntent.PauseClicked)
        speechEngine.stop()
    }

    fun stop() {
        dispatch(ReaderIntent.StopClicked)
        speechEngine.stop()
    }

    fun setRate(rate: Float) {
        dispatch(ReaderIntent.RateChanged(rate))
        speechEngine.setSpeechRate(state.value.speechRate)
    }

    private fun speakCurrentChunk() {
        val current = state.value
        if (!current.isPlaying || current.currentChunk >= current.chunks.size) return

        val index = current.currentChunk
        speechEngine.speak(current.chunks[index]) {
            // Ignore completions that no longer match the current chunk (for example after pause).
            val latest = state.value
            if (latest.isPlaying && latest.currentChunk == index) {
                dispatch(ReaderIntent.ChunkFinished(index))
                speakCurrentChunk()
            }
        }
    }
}
