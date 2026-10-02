package com.example.emptyactivity.userProfile

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Stateless input text field demonstrating unidirectional data flow (state hoisting).
 *
 * @param inputString The current text value passed down from parent state.
 * @param labelInput Label displayed inside the TextField container.
 * @param changeFunction Lambda callback executed when the text changes to update parent state.
 * @param modifier Layout modifier passed from the caller (e.g., Modifier.weight(1f)).
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputInfo(
    inputString: String,
    labelInput: String,
    changeFunction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    TextField(
        value = inputString,
        onValueChange = changeFunction,
        label = { Text(labelInput) },
        modifier = modifier,
    )
}
