package com.example.duofinder.data.group

interface GroupRepository {
    suspend fun listGroups(): Result<List<SavedGroup>>

    /** Groups the current user was added to by someone else, newest first. */
    suspend fun listMyMemberships(): Result<List<GroupMember>>

    suspend fun findGroup(
        groupId: String
    ): Result<SavedGroup?>

    suspend fun createGroup(
        name: String,
        description: String = ""
    ): Result<SavedGroup>

    suspend fun updateGroup(
        groupId: String,
        name: String,
        description: String
    ): Result<SavedGroup>

    suspend fun deleteGroup(
        groupId: String
    ): Result<Unit>

    suspend fun listMembers(
        groupId: String
    ): Result<List<GroupMember>>

    suspend fun addMember(
        groupId: String,
        userId: String
    ): Result<GroupMember>

    suspend fun removeMember(
        groupId: String,
        userId: String
    ): Result<Unit>

    suspend fun leaveGroup(
        groupId: String
    ): Result<Unit>
}
