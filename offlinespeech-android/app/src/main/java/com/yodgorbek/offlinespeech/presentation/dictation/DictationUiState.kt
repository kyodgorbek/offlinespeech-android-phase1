package com.yodgorbek.offlinespeech.presentation.dictation

data class DictationUiState(
    val isRecording: Boolean = false,
    val isTranscribing: Boolean = false,
    val recordedSeconds: Float = 0f,
    val transcript: String = "",
    val error: String? = null,
) {
    val isBusy: Boolean
        get() = isRecording || isTranscribing
}
