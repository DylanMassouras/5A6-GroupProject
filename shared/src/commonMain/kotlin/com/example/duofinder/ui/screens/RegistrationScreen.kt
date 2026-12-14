package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.duofinder.models.*
import com.example.duofinder.ui.components.CredentialForm
import com.example.duofinder.viewmodels.AccountState

/** Enables password confirmation and registration validation in the credentials form. */
@Composable
fun RegistrationScreen(onLogin: () -> Unit, onBack: () -> Unit, state: AccountState,
                       onChangeEmail: () -> Unit, onSubmit: (String, String, String) -> Unit) {
    CredentialForm(registering = true, onSwitch = onLogin, onBack = onBack, state = state, onChangeEmail = onChangeEmail, onSubmit = onSubmit)
}
