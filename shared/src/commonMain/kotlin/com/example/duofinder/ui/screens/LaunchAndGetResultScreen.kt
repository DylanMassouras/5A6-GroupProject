package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.duofinder.rememberExternalAppLauncher

/** Demonstrates opening an external app and displaying the result returned to DuoFinder. */
@Composable
fun LaunchAndGetResultScreen(
    uri: String = "duofinder://login"
) {
    var resultText by remember { mutableStateOf("No result received yet") }
    val launchAppForResult = rememberExternalAppLauncher { returnedData ->
        resultText = returnedData
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Button(onClick = {
            launchAppForResult(uri)
        }) {
            Text("Launch Contact & Get Result")
        }
        Card {
            Text(
                text = "Result: $resultText",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
