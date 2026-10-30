package com.example.emptyactivity.userProfile

class UserBase {
    // keeps track of users in app
    // NOTE: make this more sophisticated, this is coco-nuts
    var users: MutableList<User> = mutableListOf()

    fun findUser(searchUserName: String): User? {
        for (user in users) {
            if (user.userName == searchUserName) {
                return user
            }
        }
        return null
    }

    fun addUser(newUser: User): Boolean {
        val foundUser = findUser(newUser.userName)
        if (foundUser == null) {
            users.add(newUser)
            return true
        }
        return false
    }

    fun deleteUser(userName: String): Boolean {
        val foundUser = findUser(userName)
        if (foundUser != null) {
            users.remove(foundUser)
            return true
        }
        return false
    }
}
