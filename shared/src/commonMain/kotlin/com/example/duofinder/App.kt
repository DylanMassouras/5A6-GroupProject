package com.example.duofinder

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.example.duofinder.ui.components.DuoMark
import androidx.compose.runtime.remember
import com.example.duofinder.navigation.AppRoute
import com.example.duofinder.ui.theme.DuoFinderTheme

/** Applies the shared theme before opening the initial route or an incoming deep link. */
@Composable
fun App(
    incomingUri: String? = null,
    initialRoute: AppRoute = AppRoute.GameBrowserScreen
) {
    DuoFinderTheme {
        val shown = rememberSaveable { mutableStateOf(false) }
        Box(Modifier.fillMaxSize()) {
            MainApp(incomingUri = incomingUri, initialRoute = initialRoute)
            if (!shown.value) {
                val progress = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    progress.animateTo(1f, tween(850, easing = LinearEasing))
                    shown.value = true
                }
                Surface(Modifier.fillMaxSize().graphicsLayer {
                    alpha = ((1f - progress.value) / 0.2f).coerceIn(0f, 1f)
                }) {
                    Box(contentAlignment = Alignment.Center) {
                        DuoMark(Modifier.size(116.dp), progress.value)
                    }
                }
            }
        }
    }
}
