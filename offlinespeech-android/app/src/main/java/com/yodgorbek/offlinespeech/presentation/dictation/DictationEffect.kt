package com.yodgorbek.offlinespeech.presentation.dictation

sealed interface DictationEffect {
    data class ShowMessage(val text: String) : DictationEffect
}
