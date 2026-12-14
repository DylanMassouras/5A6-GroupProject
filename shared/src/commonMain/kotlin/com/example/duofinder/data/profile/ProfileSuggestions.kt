package com.example.duofinder.data.profile

import com.example.duofinder.data.UserProfileData
import com.example.duofinder.data.createSampleGames
import com.example.duofinder.models.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.functions.functions
import io.ktor.client.statement.bodyAsText
import io.ktor.http.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.*

internal enum class IntroTone { Friendly, Playful, Relaxed, Competitive }
internal enum class IntroSource { Local, Gemini, Fallback }
internal data class IntroPreview(val text: String, val source: IntroSource)

// Restrict the payload to predefined choices. Custom names and free text stay on the device.
/** Selects preset games and structured profile choices for a remote introduction suggestion. */
internal fun introductionRequest(
    profile: UserProfileData, goal: DuoGoal, chat: TeamChat, tone: IntroTone
): JsonObject? {
    val catalog = ProfileGames + createSampleGames().map { it.name }
    val games = profile.interests.map { it.name }.filter { it in catalog }.distinct().take(2)
    if (games.isEmpty()) return null
    return buildJsonObject {
        putJsonArray("games") { games.forEach { add(it) } }
        if (profile.platform in ProfilePlatforms && profile.platform != "Other") put("platform", profile.platform)
        if (profile.playStyle in ProfilePlayStyles) put("style", profile.playStyle)
        if (profile.skillLevel in ProfileSkillLevels) put("skill", profile.skillLevel)
        put("goal", goal.label)
        put("chat", chat.label)
        put("tone", tone.name)
    }
}

/** Uses the local suggestion when a remote rewrite is unavailable or unsuitable. */
internal suspend fun generateIntroduction(
    local: String,
    request: JsonObject?,
    enabled: Boolean,
    invoke: suspend (JsonObject) -> String
): IntroPreview {
    if (!enabled || request == null) return IntroPreview(local, IntroSource.Local)
    val text = try {
        withTimeoutOrNull(10_000) { invoke(request).trim() }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
    return if (text.isNullOrBlank() || introductionError(text) != null || text.any { it.isISOControl() }) {
        IntroPreview(local, IntroSource.Fallback)
    } else IntroPreview(text, IntroSource.Gemini)
}

internal suspend fun SupabaseClient.requestIntroduction(request: JsonObject): String {
    checkNotNull(auth.currentUserOrNull())
    val response = functions.invoke(
        function = "profile-intro",
        body = request,
        headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())
    )
    check(response.status.isSuccess())
    val text = Json.parseToJsonElement(response.bodyAsText()).jsonObject.getValue("introduction").jsonPrimitive
    check(text.isString)
    return text.content
}
