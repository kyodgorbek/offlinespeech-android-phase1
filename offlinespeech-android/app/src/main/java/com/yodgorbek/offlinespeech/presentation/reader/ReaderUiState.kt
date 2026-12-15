package com.yodgorbek.offlinespeech.presentation.reader

data class ReaderUiState(
    val title: String = "",
    val chunks: List<String> = emptyList(),
    val currentChunk: Int = 0,
    val isPlaying: Boolean = false,
    val speechRate: Float = 1f,
) {
    val hasDocument: Boolean
        get() = chunks.isNotEmpty()

    val progressPercent: Int
        get() = if (chunks.isEmpty()) 0 else currentChunk * 100 / chunks.size
}
