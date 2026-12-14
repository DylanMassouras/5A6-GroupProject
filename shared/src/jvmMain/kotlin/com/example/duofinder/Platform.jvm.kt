package com.example.duofinder

class JVMPlatform: Platform {
    override val name: String = "Java ${System.getProperty("java.version")}"
}

/** Returns the platform descriptor for this build target. */
actual fun getPlatform(): Platform = JVMPlatform()
