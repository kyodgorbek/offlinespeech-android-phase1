package com.yodgorbek.offlinespeech.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.yodgorbek.offlinespeech.presentation.dictation.DictationScreen
import com.yodgorbek.offlinespeech.presentation.reader.ReaderScreen

private const val READER_ROUTE = "reader"
private const val DICTATION_ROUTE = "dictation"

@Composable
fun AppNavHost() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = READER_ROUTE) {
        composable(READER_ROUTE) {
            ReaderScreen(onNavigateToDictation = { navController.navigate(DICTATION_ROUTE) })
        }
        composable(DICTATION_ROUTE) {
            DictationScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
