package com.example.duofinder.data.game

import com.example.duofinder.models.Game
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** Calls the search-games Edge Function so the RAWG key stays on the server. */
class GameRepositorySupabase(
    private val supabase: SupabaseClient
) : GameRepository {

    override suspend fun searchGames(
        query: String
    ): Result<List<Game>> {
        val searchText = query.trim()

        if (searchText.isBlank()) {
            return Result.success(emptyList())
        }

        return try {
            val response = supabase.functions.invoke(
                function = "search-games",
                body = buildJsonObject {
                    put("query", searchText)
                },
                headers = Headers.build {
                    append(HttpHeaders.ContentType, "application/json")
                }
            )

            if (!response.status.isSuccess()) {
                return Result.failure(
                    IllegalStateException(
                        "Could not search games. Please try again."
                    )
                )
            }

            val results = response.body<List<GameSearchResult>>()
            val games = mutableListOf<Game>()

            for (result in results.take(10)) {
                games.add(result.toGame())
            }

            Result.success(games)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
