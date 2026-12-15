package com.yodgorbek.offlinespeech.domain.text

/**
 * Splits document text into chunks no longer than [maxLength] characters, so each chunk can be
 * sent to the text-to-speech engine as one utterance. Splits at sentence boundaries when possible,
 * and hard-splits sentences that are longer than [maxLength].
 */
object TextChunker {

    const val DEFAULT_MAX_LENGTH = 3000

    private val sentenceBoundary = Regex("(?<=[.!?])\\s+")

    fun chunk(text: String, maxLength: Int = DEFAULT_MAX_LENGTH): List<String> {
        require(maxLength > 0) { "maxLength must be positive" }
        val sentences = text.trim().split(sentenceBoundary).filter { it.isNotBlank() }
        val chunks = mutableListOf<String>()
        val current = StringBuilder()

        for (sentence in sentences) {
            for (piece in sentence.chunked(maxLength)) {
                if (current.isNotEmpty() && current.length + 1 + piece.length > maxLength) {
                    chunks += current.toString()
                    current.clear()
                }
                if (current.isNotEmpty()) current.append(' ')
                current.append(piece)
            }
        }
        if (current.isNotEmpty()) chunks += current.toString()
        return chunks
    }
}
