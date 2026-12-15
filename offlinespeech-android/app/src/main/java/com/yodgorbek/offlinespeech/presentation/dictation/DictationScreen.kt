package com.yodgorbek.offlinespeech.presentation.dictation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun DictationScreen(
    onNavigateBack: () -> Unit,
    viewModel: DictationViewModel = koinViewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val requestMicrophone = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) viewModel.startRecording() else viewModel.permissionDenied()
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is DictationEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
            }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Dictation", style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)

            Text(
                when {
                    uiState.isRecording -> "Recording… ${"%.1f".format(uiState.recordedSeconds)} s"
                    uiState.isTranscribing -> "Transcribing on this device…"
                    uiState.transcript.isNotEmpty() -> "Transcript ready"
                    else -> "Tap start, speak, then tap stop."
                },
            )

            if (uiState.isRecording) {
                Button(
                    onClick = { viewModel.stopRecording() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Stop recording")
                }
            } else {
                Button(
                    onClick = { requestMicrophone.launch(Manifest.permission.RECORD_AUDIO) },
                    enabled = !uiState.isBusy,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Start recording")
                }
            }

            uiState.error?.let { Text("Error: $it") }

            if (uiState.transcript.isNotEmpty()) {
                Text(uiState.transcript)
            }

            OutlinedButton(onClick = onNavigateBack) {
                Text("Back to reader")
            }
        }
    }
}
