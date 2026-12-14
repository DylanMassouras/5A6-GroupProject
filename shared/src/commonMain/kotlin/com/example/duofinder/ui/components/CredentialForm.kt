package com.example.duofinder.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.duofinder.models.RegistrationPasswordMinimum
import com.example.duofinder.models.validateLogin
import com.example.duofinder.models.validateRegistration
import com.example.duofinder.viewmodels.AccountState

/**
 * Shares validation and submission between login and registration. Passwords stay in memory
 * only.
 */
@Composable
fun CredentialForm(registering: Boolean, onSwitch: () -> Unit, onBack: () -> Unit,
                           state: AccountState, onChangeEmail: () -> Unit = {}, onSubmit: (String, String, String) -> Unit) {
    var email by rememberSaveable(registering) { mutableStateOf(state.confirmationEmail.orEmpty()) }
    // Credentials must not be serialized into saved UI state or profile records.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val errors = if (registering) validateRegistration(email, password, confirmation)
    else validateLogin(email, password)

    fun submit() {
        if (state.busy || state.initializing) return
        attemptedSubmit = true
        focus.clearFocus()
        if (errors.isValid) onSubmit(email.trim(), password, confirmation)
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .wrapContentWidth().widthIn(max = 480.dp).fillMaxWidth()
            .verticalScroll(rememberScrollState()).padding(16.dp)
            .background(MaterialTheme.colorScheme.surfaceContainerLow, MaterialTheme.shapes.large)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Brand()
        if (registering && state.confirmationEmail != null) {
            androidx.compose.runtime.LaunchedEffect(state.confirmationEmail) {
                password = ""
                confirmation = ""
                attemptedSubmit = false
                focus.clearFocus()
            }
            Text("Check your email", style = MaterialTheme.typography.headlineSmall)
            Text(state.message ?: "Confirm your email before logging in.")
            Button(onClick = onSwitch, enabled = !state.busy, modifier = Modifier.fillMaxWidth()) {
                Text("Go to log in")
            }
            TextButton(onClick = onChangeEmail, enabled = !state.busy) { Text("Change email address") }
            return@Column
        }
        Text(if (registering) "Create an account" else "Welcome back",
            style = MaterialTheme.typography.headlineSmall)
        if (registering) Text("You may need to confirm your email before logging in.")
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            isError = attemptedSubmit && errors.email != null,
            supportingText = if (attemptedSubmit && errors.email != null) {
                { Text(errors.email) }
            } else null,
            modifier = Modifier.fillMaxWidth()
        )
        CredentialPasswordField(
            label = "Password", value = password,
            onChange = { password = it },
            error = if (attemptedSubmit) errors.password else null,
            hint = if (registering) "At least $RegistrationPasswordMinimum characters" else null,
            imeAction = if (registering) ImeAction.Next else ImeAction.Done,
            onDone = ::submit
        )
        if (registering) {
            CredentialPasswordField(
                label = "Confirm password", value = confirmation,
                onChange = { confirmation = it },
                error = if (attemptedSubmit) errors.confirmation else null,
                imeAction = ImeAction.Done, onDone = ::submit
            )
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.message?.let {
            Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(
            onClick = ::submit, enabled = !state.busy && !state.initializing,
            modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small,
            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                containerColor = com.example.duofinder.ui.theme.Violet, contentColor = androidx.compose.ui.graphics.Color.White
            )
        ) {
            Text(if (state.busy) "Please wait…" else if (registering) "Create account" else "Log in")
        }
        TextButton(onClick = onSwitch, enabled = !state.busy) {
            Text(if (registering) "Already have an account? Log in" else "Need an account? Register")
        }
        TextButton(onClick = onBack) { Text("Back to app") }
    }
}
