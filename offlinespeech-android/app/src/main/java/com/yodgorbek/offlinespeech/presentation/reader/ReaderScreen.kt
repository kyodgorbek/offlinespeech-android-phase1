package com.yodgorbek.offlinespeech.presentation.reader

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel

private val BackgroundTop = Color(0xFF3A2F5C)
private val BackgroundBottom = Color(0xFF0E0C16)
private val Accent = Color(0xFF1DB954)
private val MutedText = Color(0xFFB3B3B3)
private val SpeedSteps = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)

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

    Scaffold(
        containerColor = BackgroundBottom,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(BackgroundTop, BackgroundBottom)))
                .padding(innerPadding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "NOW READING",
                style = MaterialTheme.typography.labelMedium,
                color = MutedText,
            )

            Artwork(title = if (uiState.hasDocument) uiState.title else "OfflineSpeech")

            TrackInfo(
                title = if (uiState.hasDocument) uiState.title else "No document loaded",
                subtitle = if (uiState.hasDocument) "Offline text-to-speech" else "Import text below to begin",
            )

            ProgressSection(
                currentChunk = uiState.currentChunk,
                totalChunks = uiState.chunks.size,
            )

            PlayerControls(
                isPlaying = uiState.isPlaying,
                hasDocument = uiState.hasDocument,
                speechRate = uiState.speechRate,
                onPlay = viewModel::play,
                onPause = viewModel::pause,
                onStop = viewModel::stop,
                onCycleSpeed = { viewModel.setRate(nextSpeed(uiState.speechRate)) },
            )

            LibrarySection(
                pastedText = pastedText,
                onPastedTextChange = { pastedText = it },
                onUsePastedText = { viewModel.importText(title = "Pasted text", text = pastedText) },
                onOpenTextFile = { openTextFile.launch(arrayOf("text/plain")) },
            )

            TextButton(onClick = onNavigateToDictation) {
                Text("Dictation", color = MutedText)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun Artwork(title: String) {
    Box(
        modifier = Modifier
            .size(260.dp)
            .background(
                Brush.linearGradient(listOf(Color(0xFF7B5CFF), Color(0xFF1DB954))),
                RoundedCornerShape(12.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title.take(1).uppercase(),
            fontSize = 120.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
    }
}

@Composable
private fun TrackInfo(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProgressSection(currentChunk: Int, totalChunks: Int) {
    val fraction = if (totalChunks == 0) 0f else currentChunk.toFloat() / totalChunks
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(4.dp),
            color = Color.White,
            trackColor = Color(0xFF535353),
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = if (totalChunks == 0) "" else "Part ${currentChunk + 1}",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
            Text(
                text = if (totalChunks == 0) "" else "of $totalChunks",
                style = MaterialTheme.typography.bodySmall,
                color = MutedText,
            )
        }
    }
}

@Composable
private fun PlayerControls(
    isPlaying: Boolean,
    hasDocument: Boolean,
    speechRate: Float,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onCycleSpeed: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        OutlinedButton(
            onClick = onCycleSpeed,
            enabled = hasDocument,
            shape = RoundedCornerShape(50),
        ) {
            Text("${"%.2f".format(speechRate).trimEnd('0').trimEnd('.')}x", color = Color.White)
        }

        Button(
            onClick = if (isPlaying) onPause else onPlay,
            enabled = hasDocument,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black),
            modifier = Modifier.size(72.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            Text(
                text = if (isPlaying) "II" else "▶",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
        }

        TextButton(onClick = onStop, enabled = hasDocument) {
            Text("Stop", color = if (hasDocument) Color.White else MutedText)
        }
    }
}

@Composable
private fun LibrarySection(
    pastedText: String,
    onPastedTextChange: (String) -> Unit,
    onUsePastedText: () -> Unit,
    onOpenTextFile: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Add text", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        OutlinedTextField(
            value = pastedText,
            onValueChange = onPastedTextChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            label = { Text("Paste text to read") },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color.White,
                unfocusedBorderColor = MutedText,
                focusedLabelColor = Color.White,
                unfocusedLabelColor = MutedText,
                cursorColor = Accent,
            ),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onUsePastedText,
                enabled = pastedText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color.Black),
            ) {
                Text("Use pasted text")
            }
            OutlinedButton(onClick = onOpenTextFile) {
                Text("Open .txt file", color = Color.White)
            }
        }
    }
}

private fun nextSpeed(current: Float): Float =
    SpeedSteps.firstOrNull { it > current + 0.001f } ?: SpeedSteps.first()
