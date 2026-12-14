package com.example.duofinder.data.group

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Handles saved groups and their membership records, independently of temporary session rosters. */
class GroupRepositorySupabase(
    private val supabase: SupabaseClient
) : GroupRepository {

    override suspend fun listGroups(): Result<List<SavedGroup>> =
        databaseResult {
            supabase.from("groups").select {
                order("created_at", Order.DESCENDING)
            }.decodeList<SavedGroup>()
        }

    override suspend fun listMyMemberships(): Result<List<GroupMember>> =
        databaseResult { currentUserId ->
            supabase.from("group_members").select {
                filter {
                    eq("user_id", currentUserId)
                }
                order("joined_at", Order.DESCENDING)
            }.decodeList<GroupMember>()
        }

    override suspend fun findGroup(
        groupId: String
    ): Result<SavedGroup?> = databaseResult {
        supabase.from("groups").select {
            filter {
                eq("id", groupId)
            }
        }.decodeSingleOrNull<SavedGroup>()
    }

    override suspend fun createGroup(
        name: String,
        description: String
    ): Result<SavedGroup> = databaseResult { currentUserId ->
        val values = buildJsonObject {
            put("owner_id", currentUserId)
            put("name", name.trim())
            put("description", description.trim())
        }

        supabase.from("groups").insert(values) {
            select()
        }.decodeSingle<SavedGroup>()
    }

    override suspend fun updateGroup(
        groupId: String,
        name: String,
        description: String
    ): Result<SavedGroup> = databaseResult { currentUserId ->
        supabase.from("groups").update({
            set("name", name.trim())
            set("description", description.trim())
        }) {
            filter {
                eq("id", groupId)
                eq("owner_id", currentUserId)
            }
            select()
        }.decodeSingle<SavedGroup>()
    }

    override suspend fun deleteGroup(
        groupId: String
    ): Result<Unit> = databaseResult<Unit> { currentUserId ->
        supabase.from("groups").delete {
            filter {
                eq("id", groupId)
                eq("owner_id", currentUserId)
            }
            select()
        }.decodeSingle<SavedGroup>()
    }

    override suspend fun listMembers(
        groupId: String
    ): Result<List<GroupMember>> = databaseResult {
        supabase.from("group_members").select {
            filter {
                eq("group_id", groupId)
            }
            order("joined_at", Order.ASCENDING)
        }.decodeList<GroupMember>()
    }

    override suspend fun addMember(
        groupId: String,
        userId: String
    ): Result<GroupMember> = databaseResult {
        val parameters = buildJsonObject {
            put("p_group_id", groupId)
            put("p_user_id", userId)
        }

        supabase.postgrest.rpc(
            function = "add_group_member",
            parameters = parameters
        ).decodeSingle<GroupMember>()
    }

    override suspend fun removeMember(
        groupId: String,
        userId: String
    ): Result<Unit> = databaseResult {
        removeMembership(groupId, userId)
    }

    override suspend fun leaveGroup(
        groupId: String
    ): Result<Unit> = databaseResult { currentUserId ->
        removeMembership(groupId, currentUserId)
    }

    private suspend fun removeMembership(
        groupId: String,
        userId: String
    ) {
        val parameters = buildJsonObject {
            put("p_group_id", groupId)
            put("p_user_id", userId)
        }

        supabase.postgrest.rpc(
            function = "remove_group_member",
            parameters = parameters
        )
    }

    private suspend fun <T> databaseResult(
        operation: suspend (currentUserId: String) -> T
    ): Result<T> {
        return try {
            supabase.auth.awaitInitialization()

            val user = checkNotNull(
                supabase.auth.currentUserOrNull()
            ) {
                "Sign in before accessing groups."
            }

            Result.success(operation(user.id))
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
