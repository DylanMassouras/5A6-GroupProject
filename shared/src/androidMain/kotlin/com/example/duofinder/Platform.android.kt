package com.example.duofinder

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

/** Returns the platform descriptor for this build target. */
actual fun getPlatform(): Platform = AndroidPlatform()
