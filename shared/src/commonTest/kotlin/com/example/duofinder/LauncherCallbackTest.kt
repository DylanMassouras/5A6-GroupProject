package com.example.duofinder

import kotlin.test.Test
import kotlin.test.assertEquals

class LauncherCallbackTest {
    @Test fun steamReturnsToTheLocalLauncherWithoutCopyingItsPageOrQuery() {
        assertEquals("http://localhost:8082/#/callback?result=",
            Launcher.STEAM.webCallbackPrefix("http://localhost:8082/"))
        assertEquals("http://127.0.0.1:9001/#/callback?result=",
            Launcher.STEAM.webCallbackPrefix("http://127.0.0.1:9001/play?title=Portal"))
    }

    @Test fun steamKeepsTheExistingFallbackWhenNoLocalLauncherIsKnown() {
        for (source in listOf("", "http://localhost:8080/", "http://localhost:8083/",
            "http://localhost:99999/", "https://example.org/")) {
            assertEquals("http://localhost:8081/#/callback?result=", Launcher.STEAM.webCallbackPrefix(source))
        }
    }

    @Test fun discordKeepsItsOwnCallback() {
        assertEquals("http://localhost:8081/#/callback?result=",
            Launcher.DISCORD.webCallbackPrefix("http://localhost:8082/"))
    }
}
