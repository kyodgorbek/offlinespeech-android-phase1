package com.yodgorbek.offlinespeech.presentation.reader

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReaderReducerTest {

    private val loaded = ReaderUiState(title = "doc", chunks = listOf("one", "two", "three"))

    @Test
    fun importText_createsChunksAndResetsPosition() {
        val result = ReaderReducer.reduce(
            ReaderUiState(currentChunk = 4, isPlaying = true),
            ReaderIntent.ImportText("doc", "Hello world."),
        )

        assertEquals(listOf("Hello world."), result.state.chunks)
        assertEquals(0, result.state.currentChunk)
        assertFalse(result.state.isPlaying)
        assertTrue(result.effects.isEmpty())
    }

    @Test
    fun importEmptyText_emitsMessage() {
        val result = ReaderReducer.reduce(ReaderUiState(), ReaderIntent.ImportText("doc", "  "))

        assertEquals(listOf(ReaderEffect.ShowMessage(ReaderReducer.NO_TEXT_MESSAGE)), result.effects)
    }

    @Test
    fun play_withoutDocument_doesNotPlay() {
        val result = ReaderReducer.reduce(ReaderUiState(), ReaderIntent.PlayClicked)

        assertFalse(result.state.isPlaying)
        assertEquals(listOf(ReaderEffect.ShowMessage(ReaderReducer.IMPORT_FIRST_MESSAGE)), result.effects)
    }

    @Test
    fun chunkFinished_advancesToNextChunk() {
        val playing = loaded.copy(isPlaying = true)

        val result = ReaderReducer.reduce(playing, ReaderIntent.ChunkFinished(0))

        assertEquals(1, result.state.currentChunk)
        assertTrue(result.state.isPlaying)
    }

    @Test
    fun chunkFinished_onLastChunk_stopsAndEmitsFinishedMessage() {
        val atEnd = loaded.copy(currentChunk = 2, isPlaying = true)

        val result = ReaderReducer.reduce(atEnd, ReaderIntent.ChunkFinished(2))

        assertFalse(result.state.isPlaying)
        assertEquals(0, result.state.currentChunk)
        assertEquals(listOf(ReaderEffect.ShowMessage(ReaderReducer.FINISHED_MESSAGE)), result.effects)
    }

    @Test
    fun chunkFinished_staleIndex_isIgnored() {
        val playing = loaded.copy(currentChunk = 1, isPlaying = true)

        val result = ReaderReducer.reduce(playing, ReaderIntent.ChunkFinished(0))

        assertEquals(1, result.state.currentChunk)
    }

    @Test
    fun chunkFinished_whilePaused_isIgnored() {
        val paused = loaded.copy(currentChunk = 0, isPlaying = false)

        val result = ReaderReducer.reduce(paused, ReaderIntent.ChunkFinished(0))

        assertEquals(0, result.state.currentChunk)
    }

    @Test
    fun rateChanged_isClampedToSupportedRange() {
        val fast = ReaderReducer.reduce(loaded, ReaderIntent.RateChanged(9f))
        val slow = ReaderReducer.reduce(loaded, ReaderIntent.RateChanged(0.1f))

        assertEquals(ReaderReducer.MAX_RATE, fast.state.speechRate)
        assertEquals(ReaderReducer.MIN_RATE, slow.state.speechRate)
    }
}
