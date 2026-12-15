package com.yodgorbek.offlinespeech.domain.speech

/**
 * Text-to-speech abstraction used by the reader. The Android implementation lives in the data layer.
 * [speak] replaces any utterance that is already playing.
 */
interface SpeechEngine {
    fun speak(text: String, onDone: () -> Unit)
    fun stop()
    fun setSpeechRate(rate: Float)
    fun shutdown()
}
