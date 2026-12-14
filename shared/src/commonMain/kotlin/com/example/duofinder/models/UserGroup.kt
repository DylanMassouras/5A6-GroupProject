package com.example.duofinder.models


/** In-memory collection of players, separate from groups persisted by the group repository. */
class UserGroup(val groupSize: Int){
    var groupMembers = mutableListOf<User>()

    var groupName = ""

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
