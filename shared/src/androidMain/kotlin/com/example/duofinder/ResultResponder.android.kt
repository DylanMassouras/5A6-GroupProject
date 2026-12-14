package com.example.duofinder

import android.app.Activity
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/** Creates the platform callback used to return a game selection to the launcher. */
@Composable
actual fun rememberResultResponder(launcher: Launcher): (String) -> Unit {
    val activity = LocalContext.current as? Activity
    return { result ->
        activity?.setResult(Activity.RESULT_OK, Intent().putExtra("resultData", result))
        activity?.finish()
    }
}
