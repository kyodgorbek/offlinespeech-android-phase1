package com.yodgorbek.offlinespeech.presentation.dictation

import com.yodgorbek.offlinespeech.presentation.mvi.MviViewModel

class DictationViewModel : MviViewModel<DictationUiState, DictationIntent, DictationEffect>(
    initialState = DictationUiState(),
    reducer = DictationReducer,
)
