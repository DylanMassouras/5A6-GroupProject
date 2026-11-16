package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.*
import com.example.duofinder.ui.components.CredentialForm
import com.example.duofinder.ui.components.CredentialPasswordField
import com.example.duofinder.viewmodels.AccountState

@Composable
fun LoginScreen(onRegister: () -> Unit, onBack: () -> Unit, state: AccountState,
                onSubmit: (String, String, String) -> Unit) {
    CredentialForm(registering = false, onSwitch = onRegister, onBack = onBack, state = state, onSubmit = onSubmit)
}

@Composable
fun RegistrationScreen(onLogin: () -> Unit, onBack: () -> Unit, state: AccountState,
                       onSubmit: (String, String, String) -> Unit) {
    CredentialForm(registering = true, onSwitch = onLogin, onBack = onBack, state = state, onSubmit = onSubmit)
}




