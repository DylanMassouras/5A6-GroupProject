package com.example.duofinder

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable

/** Opens an external URI through the host platform. Result support depends on the platform. */
@Composable
actual fun rememberExternalAppLauncher(
    onResult: ((String) -> Unit)?
): (uriString: String) -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { activityResult ->
        if (activityResult.resultCode == Activity.RESULT_OK) {
            val data = activityResult.data?.getStringExtra("resultData") ?: "Empty result"
            onResult?.invoke(data)
        } else {
            onResult?.invoke("Action canceled or no result returned")
        }
    }

    return { uriString ->
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uriString))
            launcher.launch(intent)
        } catch (e: Exception) {
            onResult?.invoke("Failed to launch URI: ${e.message}")
        }
    }
}
