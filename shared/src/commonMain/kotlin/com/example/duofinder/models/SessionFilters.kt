package com.example.duofinder.models

/** Search and selected criteria are combined, never applied as alternatives. */
fun List<GroupRequest>.filterSessions(
    searchText: String = "",
    game: String? = null,
    platform: String? = null
): List<GroupRequest> {
    val query = searchText.trim()
    return filter { request ->
        (request.gameName.contains(query, ignoreCase = true) ||
            request.platform.contains(query, ignoreCase = true) ||
            request.playerName.contains(query, ignoreCase = true)) &&
            (game == null || request.gameName.equals(game, ignoreCase = true)) &&
            (platform == null || request.platform.equals(platform, ignoreCase = true))
    }
}
