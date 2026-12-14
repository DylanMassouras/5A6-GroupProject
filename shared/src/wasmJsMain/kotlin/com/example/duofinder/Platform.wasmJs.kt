package com.example.duofinder

class WasmPlatform: Platform {
    override val name: String = "Web with Kotlin/Wasm"
}

/** Returns the platform descriptor for this build target. */
actual fun getPlatform(): Platform = WasmPlatform()
