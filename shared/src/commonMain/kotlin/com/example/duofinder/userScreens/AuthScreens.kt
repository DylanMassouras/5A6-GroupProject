package com.example.duofinder.userScreens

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

@Composable
fun LoginScreen(onRegister: () -> Unit, onBack: () -> Unit) {
    CredentialForm(registering = false, onSwitch = onRegister, onBack = onBack)
}

@Composable
fun RegistrationScreen(onLogin: () -> Unit, onBack: () -> Unit) {
    CredentialForm(registering = true, onSwitch = onLogin, onBack = onBack)
}

@Composable
private fun CredentialForm(registering: Boolean, onSwitch: () -> Unit, onBack: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    // Credentials must not be serialized into saved UI state or profile records.
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }
    var serviceMessage by remember { mutableStateOf<String?>(null) }
    val focus = LocalFocusManager.current
    val errors = if (registering) validateRegistration(email, password, confirmation)
        else validateLogin(email, password)

    fun submit() {
        attemptedSubmit = true
        focus.clearFocus()
        serviceMessage = if (errors.isValid)
            "The account service is not connected yet. No account was created and you are not signed in."
        else null
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding()
            .verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(if (registering) "Create an account" else "Log in",
            style = MaterialTheme.typography.headlineSmall)
        Text("Account access is not available yet. You can check the form, but it will not create an account or sign you in.",
            style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; serviceMessage = null },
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
            onChange = { password = it; serviceMessage = null },
            error = if (attemptedSubmit) errors.password else null,
            hint = if (registering) "At least $RegistrationPasswordMinimum characters" else null,
            imeAction = if (registering) ImeAction.Next else ImeAction.Done,
            onDone = ::submit
        )
        if (registering) {
            CredentialPasswordField(
                label = "Confirm password", value = confirmation,
                onChange = { confirmation = it; serviceMessage = null },
                error = if (attemptedSubmit) errors.confirmation else null,
                imeAction = ImeAction.Done, onDone = ::submit
            )
        }
        serviceMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Button(onClick = ::submit, modifier = Modifier.fillMaxWidth()) {
            Text(if (registering) "Create account" else "Log in")
        }
        TextButton(onClick = onSwitch) {
            Text(if (registering) "Already have an account? Log in" else "Need an account? Register")
        }
        TextButton(onClick = onBack) { Text("Back to app") }
    }
}

@Composable
private fun CredentialPasswordField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    error: String?,
    hint: String? = null,
    imeAction: ImeAction,
    onDone: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        trailingIcon = {
            TextButton(onClick = { visible = !visible }) {
                Text(if (visible) "Hide" else "Show")
            }
        },
        isError = error != null,
        supportingText = (error ?: hint)?.let { message -> { Text(message) } },
        modifier = Modifier.fillMaxWidth()
    )
}
