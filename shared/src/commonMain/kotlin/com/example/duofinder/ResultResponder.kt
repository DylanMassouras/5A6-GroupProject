package com.example.duofinder

import androidx.compose.runtime.Composable

@Composable
expect fun rememberResultResponder(): (String) -> Unit
