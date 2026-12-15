package com.yodgorbek.offlinespeech.data.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.yodgorbek.offlinespeech.domain.audio.AudioRecorder

/**
 * [AudioRecorder] backed by [AudioRecord], 16-bit mono PCM at 16 kHz.
 * The caller must hold RECORD_AUDIO before calling [start].
 * UNVERIFIED: authored only; not run on a device.
 */
class AndroidAudioRecorder : AudioRecorder {

    private val lock = Any()
    private val captured = mutableListOf<Short>()
    private var record: AudioRecord? = null
    private var thread: Thread? = null

    @SuppressLint("MissingPermission")
    override fun start() {
        synchronized(lock) {
            check(record == null) { "Recorder is already running" }
            val minBuffer = AudioRecord.getMinBufferSize(
                AudioRecorder.SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            )
            check(minBuffer > 0) { "Microphone format is not supported on this device" }

            val audio = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                AudioRecorder.SAMPLE_RATE_HZ,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer * 2,
            )
            captured.clear()
            audio.startRecording()
            record = audio
            thread = Thread(
                {
                    val buffer = ShortArray(minBuffer)
                    while (audio.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        val read = audio.read(buffer, 0, buffer.size)
                        if (read > 0) synchronized(lock) { for (i in 0 until read) captured.add(buffer[i]) }
                    }
                },
                "audio-capture",
            ).also { it.start() }
        }
    }

    override fun stop(): FloatArray = finish(keep = true)

    override fun cancel() {
        finish(keep = false)
    }

    private fun finish(keep: Boolean): FloatArray {
        val audio: AudioRecord
        val worker: Thread?
        synchronized(lock) {
            audio = record ?: return FloatArray(0)
            worker = thread
            record = null
            thread = null
        }
        audio.stop()
        worker?.join()
        audio.release()

        return synchronized(lock) {
            val result = if (keep) FloatArray(captured.size) { captured[it] / PCM_SCALE } else FloatArray(0)
            captured.clear()
            result
        }
    }

    private companion object {
        const val PCM_SCALE = 32_768f
    }
}
