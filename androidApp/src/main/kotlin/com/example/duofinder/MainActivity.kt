package com.example.duofinder

import android.os.Bundle
import android.content.Intent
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
        intent?.data?.toString()?.let(ExternalUriHandler::onNewUri)

        setContent {
            App()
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
