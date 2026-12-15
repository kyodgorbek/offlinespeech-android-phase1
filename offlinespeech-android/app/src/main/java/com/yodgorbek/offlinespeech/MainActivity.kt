package com.yodgorbek.offlinespeech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.yodgorbek.offlinespeech.presentation.navigation.AppNavHost
import com.yodgorbek.offlinespeech.presentation.theme.OfflineSpeechTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OfflineSpeechTheme {
                AppNavHost()
            }
        }
    }
}
