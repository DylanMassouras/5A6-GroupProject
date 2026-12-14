package com.example.duofinder.data.report

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

enum class ReportCategory(val code: String, val label: String) {
    Harassment("harassment_toxicity", "Harassment / Toxicity"),
    Cheating("cheating", "Cheating"),
    InappropriateContent("inappropriate_content", "Inappropriate content")
}

/** Submits a report about another player independently of the block action. */
interface ReportRepository {
    suspend fun reportUser(
        userId: String,
        category: ReportCategory,
        description: String
    ): Result<Unit>
}

class ReportRepositorySupabase(
    private val supabase: SupabaseClient
) : ReportRepository {
    override suspend fun reportUser(
        userId: String,
        category: ReportCategory,
        description: String
    ): Result<Unit> = try {
        supabase.auth.awaitInitialization()
        checkNotNull(supabase.auth.currentUserOrNull()) { "Sign in before reporting a user." }
        supabase.postgrest.rpc(
            function = "report_user",
            parameters = buildJsonObject {
                put("p_user_id", userId)
                put("p_category", category.code)
                put("p_description", description.trim())
            }
        )
        Result.success(Unit)
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
