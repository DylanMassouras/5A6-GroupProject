package com.example.duofinder.data.availability

import com.example.duofinder.BuildKonfig
import com.example.duofinder.scheduling.AvailabilityWindow
import com.example.duofinder.scheduling.SuggestedSlot
import com.example.duofinder.scheduling.label
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class AvailabilityRow(
    @SerialName("user_id") val userId: String,
    @SerialName("day_of_week") val dayOfWeek: Int,
    @SerialName("start_minute") val startMinute: Int,
    @SerialName("end_minute") val endMinute: Int
) {
    fun toWindow() = AvailabilityWindow(userId, dayOfWeek, startMinute, endMinute)
}

interface AvailabilityRepository {
    suspend fun myAvailability(): Result<List<AvailabilityWindow>>

    /** Replaces the caller's weekly availability. */
    suspend fun saveMyAvailability(windows: List<AvailabilityWindow>): Result<Unit>

    /** Availability submitted by the group's owner and members. */
    suspend fun groupAvailability(groupId: String): Result<List<AvailabilityWindow>>
}

class AvailabilityRepositorySupabase(
    private val supabase: SupabaseClient
) : AvailabilityRepository {
    override suspend fun myAvailability(): Result<List<AvailabilityWindow>> = call { me ->
        supabase.from("user_availability").select { filter { eq("user_id", me) } }
            .decodeList<AvailabilityRow>().map { it.toWindow() }
    }

    override suspend fun saveMyAvailability(windows: List<AvailabilityWindow>): Result<Unit> = call { me ->
        supabase.from("user_availability").delete { filter { eq("user_id", me) } }
        if (windows.isNotEmpty()) {
            supabase.from("user_availability").insert(
                windows.map { AvailabilityRow(me, it.dayOfWeek, it.startMinute, it.endMinute) }
            )
        }
        Unit
    }

    override suspend fun groupAvailability(groupId: String): Result<List<AvailabilityWindow>> = call {
        supabase.postgrest.rpc(
            "group_availability",
            buildJsonObject { put("p_group_id", groupId) }
        ).decodeList<AvailabilityRow>().map { it.toWindow() }
    }

    private suspend fun <T> call(operation: suspend (String) -> T): Result<T> = try {
        supabase.auth.awaitInitialization()
        val user = checkNotNull(supabase.auth.currentUserOrNull()) { "Sign in first." }
        Result.success(operation(user.id))
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}

/** Words the group's best time slots as a short proposal. */
interface SchedulingAssistant {
    suspend fun propose(groupName: String, slots: List<SuggestedSlot>, names: Map<String, String>): Result<String>
}

/**
 * Asks Gemini (through the `schedule-assistant` Supabase edge function, so the API key never
 * ships in the app) to word the proposal.
 */
class GeminiSchedulingAssistant(
    private val supabase: SupabaseClient
) : SchedulingAssistant {
    private val http by lazy { HttpClient() }

    override suspend fun propose(
        groupName: String,
        slots: List<SuggestedSlot>,
        names: Map<String, String>
    ): Result<String> = try {
        val token = checkNotNull(supabase.auth.currentAccessTokenOrNull()) { "Sign in first." }
        val body = buildJsonObject {
            put("groupName", groupName)
            put("slots", buildJsonArray {
                slots.forEach { slot ->
                    add(buildJsonObject {
                        put("when", slot.label())
                        put("everyone", slot.everyone)
                        put("players", slot.userIds.joinToString { names[it] ?: "Player" })
                    })
                }
            })
        }
        val response = http.post(
            "${BuildKonfig.SUPABASE_URL.trimEnd('/')}/functions/v1/schedule-assistant"
        ) {
            header("Authorization", "Bearer $token")
            header("apikey", BuildKonfig.SUPABASE_PUBLISHABLE_KEY)
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }
        check(response.status.isSuccess()) { "Assistant unavailable (${response.status.value})." }
        val text = ((Json.parseToJsonElement(response.bodyAsText()) as JsonObject)["message"] as? JsonPrimitive)?.content
        Result.success(checkNotNull(text?.takeIf { it.isNotBlank() }) { "Assistant returned nothing." })
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
