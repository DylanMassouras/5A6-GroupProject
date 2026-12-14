package com.example.duofinder

import androidx.compose.runtime.Composable
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.ui.theme.DuoFinderTheme

/** Applies the shared theme before opening the initial route or an incoming deep link. */
@Composable
fun App(
    incomingUri: String? = null,
    initialRoute: AppRoute = AppRoute.GameBrowserScreen
) {
    DuoFinderTheme {
        MainApp(incomingUri = incomingUri, initialRoute = initialRoute)
    }
}
