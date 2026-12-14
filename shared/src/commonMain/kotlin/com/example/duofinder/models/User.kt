package com.example.duofinder.models

/** Player data used by the friends and group UI. Use the account repository for authentication. */
class User(
    var userName: String,
    var password: String,
    var email: String,
    val id: String? = null,
    val friendshipId: String? = null,
    val avatarUrl: String? = null
) {
    var friends: MutableList<User> = mutableListOf()
    var groups: MutableList<UserGroup> = mutableListOf()
    var platforms: MutableList<GamingPlatform> = mutableListOf()
    var games: MutableList<Game> = mutableListOf()
    var blockedUsers: MutableList<User> = mutableListOf()
}
