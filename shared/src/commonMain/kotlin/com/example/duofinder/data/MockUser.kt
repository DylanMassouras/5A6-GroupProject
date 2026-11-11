package com.example.duofinder.data

import com.example.duofinder.models.Game
import com.example.duofinder.models.User

data class UserProfileData(
    val username: String = "john finder",
    val mbti: String = "INTJ",
    val interests: List<Game> = provideGamesRandom(3),
    val friends: List<User> = listOf(User("bob", "123", "123"),
        User("ken", "123", "123"),
        User("fifi", "123", "123"),
        )
)