package com.yodgorbek.offlinespeech.presentation.dictation

import androidx.lifecycle.viewModelScope
import com.yodgorbek.offlinespeech.domain.audio.AudioRecorder
import com.yodgorbek.offlinespeech.domain.transcription.Transcriber
import com.yodgorbek.offlinespeech.presentation.mvi.MviViewModel
import kotlinx.coroutines.launch

/**
 * Dictation logic: record from the microphone, then transcribe on the device.
 * UNVERIFIED: authored only; not compiled or run on a device.
 */
class DictationViewModel(
    private val recorder: AudioRecorder,
    private val transcriber: Transcriber,
) : MviViewModel<DictationUiState, DictationIntent, DictationEffect>(
    initialState = DictationUiState(),
    reducer = DictationReducer,
) {

    fun startRecording() {
        if (state.value.isBusy) return
        try {
            recorder.start()
            dispatch(DictationIntent.RecordingStarted)
        } catch (e: IllegalStateException) {
            dispatch(DictationIntent.DictationFailed(e.message ?: MICROPHONE_ERROR))
        }
    }

    fun stopRecording() {
        if (!state.value.isRecording) return
        val samples = recorder.stop()
        dispatch(DictationIntent.RecordingStopped(samples.size.toFloat() / AudioRecorder.SAMPLE_RATE_HZ))
        viewModelScope.launch {
            try {
                dispatch(DictationIntent.TranscriptReady(transcriber.transcribe(samples)))
            } catch (e: IllegalStateException) {
                dispatch(DictationIntent.DictationFailed(e.message ?: TRANSCRIBE_ERROR))
            }
        }
    }

    fun permissionDenied() {
        dispatch(DictationIntent.DictationFailed(PERMISSION_DENIED))
    }

    override fun onCleared() {
        recorder.cancel()
        transcriber.release()
        super.onCleared()
    }

    companion object {
        const val PERMISSION_DENIED = "Microphone permission is needed to dictate."
        const val MICROPHONE_ERROR = "Could not start the microphone."
        const val TRANSCRIBE_ERROR = "Could not transcribe the recording."
    }
}
