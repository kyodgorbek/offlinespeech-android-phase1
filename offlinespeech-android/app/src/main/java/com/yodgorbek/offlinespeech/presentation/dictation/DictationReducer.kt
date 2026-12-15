package com.yodgorbek.offlinespeech.presentation.dictation

import com.yodgorbek.offlinespeech.presentation.mvi.Reducer
import com.yodgorbek.offlinespeech.presentation.mvi.Reduction

object DictationReducer : Reducer<DictationUiState, DictationIntent, DictationEffect> {
    const val DICTATION_NOT_IMPLEMENTED = "Offline dictation is not implemented yet (Phase 2)."

    override fun reduce(
        state: DictationUiState,
        intent: DictationIntent,
    ): Reduction<DictationUiState, DictationEffect> =
        when (intent) {
            DictationIntent.StartDictationClicked ->
                Reduction(state, listOf(DictationEffect.ShowMessage(DICTATION_NOT_IMPLEMENTED)))
        }
}
