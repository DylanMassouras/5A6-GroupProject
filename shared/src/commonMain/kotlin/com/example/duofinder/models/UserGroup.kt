package com.example.duofinder.models


class UserGroup(val groupSize: Int){
    var groupMembers = mutableListOf<User>(User("bob", "123", "123"),
        User("ken", "123", "123"))

    var groupName = "Team 7"

    fun add(member: User){
        if(groupMembers.size > this.groupSize || groupMembers.contains(member)) {
            // create error box
            return
        }
        else{
            groupMembers.add(member)
        }
    }

    fun remove(member: User){
        if(groupMembers.isEmpty() || !groupMembers.contains(member)) {
            // create error box
            return
        }
        else{
            groupMembers.remove(member)
        }
    }
    fun nameGroup(name: String){
        groupName = name
    }
    fun list() : List<User>{
        return groupMembers
    }
}
