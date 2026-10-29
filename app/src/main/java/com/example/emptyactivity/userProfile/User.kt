package com.example.emptyactivity.userProfile

class User(var userName: String, var password: String, var email: String) {
    var friends: MutableList<User> = mutableListOf()
    var groups: MutableList<UserGroup> = mutableListOf()
    var platforms: MutableList<GamingPlatform> = mutableListOf()
    var games: MutableList<Game> = mutableListOf()
    var blockedUsers: MutableList<User> = mutableListOf()

    // check for user existence in user base before any user operation


}