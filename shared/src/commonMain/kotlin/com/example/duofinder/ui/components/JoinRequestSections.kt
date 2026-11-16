package com.example.duofinder.ui.components

import androidx.compose.runtime.Composable
import com.example.duofinder.viewmodels.JoinRequestState

@Composable
fun JoinRequestSection(
    sessionId: String,
    signedIn: Boolean,
    state: JoinRequestState,
    onLoad: () -> Unit,
    onRequest: (String) -> Unit,
    onCancel: (String) -> Unit,
    onReturn: () -> Unit
) {
    ComingSoonScreen(onReturn)
}

@Composable
fun HostRequestsSection(
    sessionId: String,
    state: JoinRequestState,
    onLoad: (String) -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
    onReturn: () -> Unit
) {
    ComingSoonScreen(onReturn)
}
