package com.example.duofinder

/** Builds the sample greeting using the current platform name. */
class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello(platform.name)
    }
}
