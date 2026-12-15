package com.yodgorbek.offlinespeech.presentation.dictation

sealed interface DictationIntent {
    data object RecordingStarted : DictationIntent
    data class RecordingStopped(val seconds: Float) : DictationIntent
    data class TranscriptReady(val text: String) : DictationIntent
    data class DictationFailed(val message: String) : DictationIntent
}
