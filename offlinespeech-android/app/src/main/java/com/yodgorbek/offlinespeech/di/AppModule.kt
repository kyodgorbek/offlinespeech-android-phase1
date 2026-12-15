package com.yodgorbek.offlinespeech.di

import com.yodgorbek.offlinespeech.data.audio.AndroidAudioRecorder
import com.yodgorbek.offlinespeech.data.speech.AndroidSpeechEngine
import com.yodgorbek.offlinespeech.domain.audio.AudioRecorder
import com.yodgorbek.offlinespeech.domain.speech.SpeechEngine
import com.yodgorbek.offlinespeech.domain.transcription.Transcriber
import com.yodgorbek.offlinespeech.presentation.dictation.DictationViewModel
import com.yodgorbek.offlinespeech.presentation.dictation.UnavailableTranscriber
import com.yodgorbek.offlinespeech.presentation.reader.ReaderViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/** Single Koin module for the whole app. Room and DataStore bindings are added later. */
val appModule = module {
    single<SpeechEngine> { AndroidSpeechEngine(androidContext()) }
    viewModel { ReaderViewModel(get()) }
    factory<AudioRecorder> { AndroidAudioRecorder() }
    single<Transcriber> { UnavailableTranscriber() }
    viewModel { DictationViewModel(get(), get()) }
}
