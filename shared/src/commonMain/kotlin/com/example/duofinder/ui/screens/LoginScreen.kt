package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.duofinder.models.*
import com.example.duofinder.ui.components.CredentialForm
import com.example.duofinder.viewmodels.AccountState

/** Uses the shared credentials form in sign-in mode. */
@Composable
fun LoginScreen(onRegister: () -> Unit, onBack: () -> Unit, state: AccountState,
                onSubmit: (String, String, String) -> Unit) {
    CredentialForm(registering = false, onSwitch = onRegister, onBack = onBack, state = state, onSubmit = onSubmit)
}
