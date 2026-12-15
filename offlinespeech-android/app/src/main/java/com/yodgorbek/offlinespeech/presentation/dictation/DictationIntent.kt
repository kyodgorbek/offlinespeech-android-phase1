package com.yodgorbek.offlinespeech.presentation.dictation

sealed interface DictationIntent {
    data object StartDictationClicked : DictationIntent
}
