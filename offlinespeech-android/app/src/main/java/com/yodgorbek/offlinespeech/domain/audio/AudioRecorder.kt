package com.yodgorbek.offlinespeech.domain.audio

/**
 * Records microphone audio on the device. Audio is held in memory and never sent off the device.
 * Implementations must not be started without the RECORD_AUDIO permission granted.
 */
interface AudioRecorder {
    /** Starts recording at [SAMPLE_RATE_HZ], mono. */
    fun start()

    /** Stops recording and returns the captured samples in the range -1.0 to 1.0. */
    fun stop(): FloatArray

    /** Stops recording and discards any captured audio. */
    fun cancel()

    companion object {
        const val SAMPLE_RATE_HZ = 16_000
    }
}
