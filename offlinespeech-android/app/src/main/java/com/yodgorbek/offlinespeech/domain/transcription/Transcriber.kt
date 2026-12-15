package com.yodgorbek.offlinespeech.domain.transcription

/**
 * On-device speech-to-text. Implementations must never send audio off the device.
 * [transcribe] takes 16 kHz mono PCM samples in the range -1.0 to 1.0.
 */
interface Transcriber {
    suspend fun transcribe(samples: FloatArray): String
    fun release()
}
