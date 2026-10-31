package com.example.duofinder

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform