package com.yodgorbek.offlinespeech.data.speech

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.yodgorbek.offlinespeech.domain.speech.SpeechEngine

/**
 * [SpeechEngine] backed by Android's TextToSpeech. Runs entirely on the device.
 * All calls and callbacks are delivered on the main thread.
 */
class AndroidSpeechEngine(context: Context) : SpeechEngine {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val doneCallbacks = mutableMapOf<String, () -> Unit>()
    private var sequence = 0L
    private var isReady = false
    private var rate = 1f
    private var pendingStart: (() -> Unit)? = null
    private lateinit var tts: TextToSpeech

    private val listener = object : UtteranceProgressListener() {
        override fun onStart(utteranceId: String?) = Unit

        override fun onDone(utteranceId: String?) = complete(utteranceId)

        override fun onError(utteranceId: String?) = complete(utteranceId)
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status -> onInit(status) }
    }

    private fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        tts.setOnUtteranceProgressListener(listener)
        tts.setSpeechRate(rate)
        isReady = true
        pendingStart?.invoke()
        pendingStart = null
    }

    private fun complete(utteranceId: String?) {
        mainHandler.post {
            utteranceId?.let { doneCallbacks.remove(it) }?.invoke()
        }
    }


    override fun speak(text: String, onDone: () -> Unit) {
        val start: () -> Unit = {
            // Each utterance gets a unique id, so a late callback from an earlier utterance cannot
            // trigger the callback of a newer one.
            sequence += 1
            val utteranceId = "utterance-$sequence"
            doneCallbacks.clear()
            doneCallbacks[utteranceId] = onDone
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            Unit
        }

        if (isReady) {
            start()
        } else {
            pendingStart = start
        }
    }


    override fun stop() {
        pendingStart = null
        doneCallbacks.clear()
        if (isReady) tts.stop()
    }

    override fun setSpeechRate(rate: Float) {
        this.rate = rate
        if (isReady) tts.setSpeechRate(rate)
    }

    override fun shutdown() {
        isReady = false
        tts.shutdown()
    }
}
