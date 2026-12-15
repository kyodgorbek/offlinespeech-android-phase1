package com.yodgorbek.offlinespeech.presentation.dictation

import com.yodgorbek.offlinespeech.domain.transcription.Transcriber

/**
 * Stand-in until the Whisper engine is added (Phase 2). It does not transcribe anything,
 * and it never sends audio anywhere. It reports that no engine is installed.
 */
class UnavailableTranscriber : Transcriber {

    override suspend fun transcribe(samples: FloatArray): String =
        throw IllegalStateException(NOT_INSTALLED)

    override fun release() = Unit

    companion object {
        const val NOT_INSTALLED = "No speech engine is installed yet. Recording works, transcription is not available."
    }
}
