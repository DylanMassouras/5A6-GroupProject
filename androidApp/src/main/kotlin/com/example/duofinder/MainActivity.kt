package com.example.duofinder

import android.content.Intent
import android.os.Bundle
import com.example.duofinder.navigation.ExternalUriHandler
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val incomingUri = intent?.data?.toString()
        intent?.data?.toString()?.let(ExternalUriHandler::onNewUri)

        setContent {
            App(incomingUri = incomingUri)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        intent.data?.toString()?.let(ExternalUriHandler::onNewUri)
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
