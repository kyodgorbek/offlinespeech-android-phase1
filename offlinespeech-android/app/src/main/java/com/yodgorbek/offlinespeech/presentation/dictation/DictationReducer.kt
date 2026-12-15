package com.yodgorbek.offlinespeech.presentation.dictation

import com.yodgorbek.offlinespeech.presentation.mvi.Reducer
import com.yodgorbek.offlinespeech.presentation.mvi.Reduction

object DictationReducer : Reducer<DictationUiState, DictationIntent, DictationEffect> {

    override fun reduce(
        state: DictationUiState,
        intent: DictationIntent,
    ): Reduction<DictationUiState, DictationEffect> =
        when (intent) {
            DictationIntent.RecordingStarted ->
                Reduction(state.copy(isRecording = true, recordedSeconds = 0f, transcript = "", error = null))

            is DictationIntent.RecordingStopped ->
                Reduction(
                    state.copy(isRecording = false, isTranscribing = true, recordedSeconds = intent.seconds),
                )

            is DictationIntent.TranscriptReady ->
                Reduction(state.copy(isTranscribing = false, transcript = intent.text))

            is DictationIntent.DictationFailed ->
                Reduction(
                    state.copy(isRecording = false, isTranscribing = false, error = intent.message),
                    listOf(DictationEffect.ShowMessage(intent.message)),
                )
        }
}
