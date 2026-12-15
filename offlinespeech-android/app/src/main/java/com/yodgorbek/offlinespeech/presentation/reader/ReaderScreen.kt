package com.yodgorbek.offlinespeech.presentation.reader

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

@Composable
fun ReaderScreen(
    onNavigateToDictation: () -> Unit,
    viewModel: ReaderViewModel = koinViewModel(),
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pastedText by remember { mutableStateOf("") }

    val openTextFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
                viewModel.importText(title = uri.lastPathSegment ?: "Document", text = text)
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ReaderEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.text)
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
            Text(if (uiState.hasDocument) uiState.title else "No document loaded")
            Text("Progress: ${uiState.progressPercent}%")
            Text("Speech rate: ${"%.2f".format(uiState.speechRate)}x")

            OutlinedTextField(
                value = pastedText,
                onValueChange = { pastedText = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Paste text") },
            )
            Button(
                onClick = { viewModel.importText(title = "Pasted text", text = pastedText) },
                enabled = pastedText.isNotBlank(),
            ) {
                Text("Import pasted text")
            }
            Button(onClick = { openTextFile.launch(arrayOf("text/plain")) }) {
                Text("Import .txt file")
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.play() }, enabled = !uiState.isPlaying) { Text("Play") }
                Button(onClick = { viewModel.pause() }, enabled = uiState.isPlaying) { Text("Pause") }
                Button(onClick = { viewModel.stop() }) { Text("Stop") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { viewModel.setRate(uiState.speechRate - 0.25f) }) { Text("Slower") }
                Button(onClick = { viewModel.setRate(uiState.speechRate + 0.25f) }) { Text("Faster") }
            }

            Button(onClick = onNavigateToDictation) {
                Text("Go to Dictation")
            }
        }
    }
}
