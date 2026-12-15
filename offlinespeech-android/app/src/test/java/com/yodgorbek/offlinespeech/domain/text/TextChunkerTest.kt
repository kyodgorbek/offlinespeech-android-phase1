package com.yodgorbek.offlinespeech.domain.text

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TextChunkerTest {

    @Test
    fun blankText_producesNoChunks() {
        assertEquals(emptyList<String>(), TextChunker.chunk("   "))
    }

    @Test
    fun shortText_isOneChunk() {
        assertEquals(listOf("Hello world."), TextChunker.chunk("Hello world."))
    }

    @Test
    fun sentences_arePackedWithoutExceedingMaxLength() {
        val sentence = "a".repeat(39) + "."
        val text = listOf(sentence, sentence, sentence).joinToString(" ")

        val chunks = TextChunker.chunk(text, maxLength = 100)

        assertTrue(chunks.all { it.length <= 100 })
        assertEquals(2, chunks.size)
    }

    @Test
    fun longSentence_isHardSplitIntoPiecesOfMaxLength() {
        val text = "x".repeat(250)

        val chunks = TextChunker.chunk(text, maxLength = 100)

        assertEquals(listOf(100, 100, 50), chunks.map { it.length })
    }
}
