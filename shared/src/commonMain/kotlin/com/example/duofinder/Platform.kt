package com.example.duofinder

/** Exposes the host platform name to shared Kotlin code. */
interface Platform {
    val name: String
}

/** Returns the platform descriptor for this build target. */
expect fun getPlatform(): Platform
