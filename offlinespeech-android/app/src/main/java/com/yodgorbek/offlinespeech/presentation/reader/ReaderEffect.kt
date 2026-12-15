package com.yodgorbek.offlinespeech.presentation.reader

sealed interface ReaderEffect {
    data class ShowMessage(val text: String) : ReaderEffect
}
