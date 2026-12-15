package com.yodgorbek.offlinespeech.presentation.reader

import com.yodgorbek.offlinespeech.domain.speech.SpeechEngine
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

/** Records calls instead of speaking, so the ViewModel can be tested without Android. */
private class FakeSpeechEngine : SpeechEngine {
    val spoken = mutableListOf<String>()
    var stopCount = 0
    var lastRate: Float? = null
    private var lastOnDone: (() -> Unit)? = null

    override fun speak(text: String, onDone: () -> Unit) {
        spoken += text
        lastOnDone = onDone
    }

    override fun stop() {
        stopCount += 1
        lastOnDone = null
    }

    override fun setSpeechRate(rate: Float) {
        lastRate = rate
    }

    override fun shutdown() = Unit

    fun completeCurrent() {
        lastOnDone?.invoke()
    }
}

class ReaderViewModelTest {

    @Test
    fun play_speaksFirstChunk() {
        val engine = FakeSpeechEngine()
        val viewModel = ReaderViewModel(engine)

        viewModel.importText("doc", "Hello world.")
        viewModel.play()

        assertEquals(listOf("Hello world."), engine.spoken)
    }

    @Test
    fun chunkCompletion_speaksNextChunk() {
        val engine = FakeSpeechEngine()
        val viewModel = ReaderViewModel(engine)
        val first = "a".repeat(2000) + "."
        val second = "b".repeat(2000) + "."

        viewModel.importText("doc", "$first $second")
        viewModel.play()
        engine.completeCurrent()

        assertEquals(2, engine.spoken.size)
        assertEquals(second, engine.spoken[1])
    }

    @Test
    fun pause_stopsEngine_andStopsPlayback() {
        val engine = FakeSpeechEngine()
        val viewModel = ReaderViewModel(engine)
        viewModel.importText("doc", "Hello world.")
        viewModel.play()

        viewModel.pause()

        assertEquals(1, engine.stopCount)
        assertFalse(viewModel.state.value.isPlaying)
    }

    @Test
    fun setRate_forwardsClampedRateToEngine() {
        val engine = FakeSpeechEngine()
        val viewModel = ReaderViewModel(engine)

        viewModel.setRate(10f)

        assertEquals(ReaderReducer.MAX_RATE, engine.lastRate)
    }
}
