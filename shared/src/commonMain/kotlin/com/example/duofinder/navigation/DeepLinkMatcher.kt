package com.example.duofinder.navigation

/**
 * Interface for deep link matching against incoming URI strings.
 */
interface DeepLinkMatcher<out T : AppRoute> {
    /**
     * Matches the given [uriString] against the deep link pattern.
     * Returns the matched [AppRoute] instance, or `null` if no match is found.
     */
    fun match(uriString: String): T?
}

/**
 * Pattern-based matcher for URI deep links in DuoFinder.
 *
 * Supports both custom scheme (e.g., `duofinder://...`) and web domains (e.g., `https://duofinder.example.com/...`),
 * as well as template parameters like `{requestId}` in paths and query string fallbacks.
 *
 * @param pattern The URI pattern to match against (e.g. `"duofinder://requests/{requestId}"`).
 * @param transform Lambda mapping parameter names & values to an [AppRoute] instance.
 */
class UriPatternMatcher<out T : AppRoute>(
    val pattern: String,
    private val transform: (params: Map<String, String>) -> T
) : DeepLinkMatcher<T> {

    private val paramNames = mutableListOf<String>()
    private val regex: Regex

    init {
        val paramRegex = Regex("\\{([^}]+)\\}")
        var tempPattern = pattern

        paramRegex.findAll(pattern).forEachIndexed { index, match ->
            val name = match.groupValues[1]
            paramNames.add(name)
            tempPattern = tempPattern.replace("{$name}", "\u0000PARAM_${index}\u0000")
        }

        // Escape regex special characters
        val metaChars = setOf('.', '\\', '+', '*', '?', '^', '$', '(', ')', '[', ']', '{', '}', '|')
        val sb = StringBuilder()
        for (char in tempPattern) {
            if (char in metaChars) {
                sb.append('\\')
            }
            sb.append(char)
        }
        var escaped = sb.toString()

        // Replace parameter placeholders with capturing group
        paramNames.indices.forEach { index ->
            escaped = escaped.replace("\u0000PARAM_${index}\u0000", "([^/?#]+)")
        }

        // Allow optional trailing slash and optional query string
        val regexPattern = "^$escaped/?(?:\\?.*)?$"
        regex = Regex(regexPattern, RegexOption.IGNORE_CASE)
    }

    override fun match(uriString: String): T? {
        val trimmed = uriString.trim()
        if (trimmed.isBlank()) return null

        val matchResult = regex.matchEntire(trimmed) ?: return null

        val params = mutableMapOf<String, String>()

        // 1. Extract path parameters
        paramNames.forEachIndexed { index, name ->
            val value = matchResult.groupValues.getOrNull(index + 1)
            if (!value.isNullOrEmpty()) {
                params[name] = value
            }
        }

        // 2. Extract query parameters as fallback / additional params
        val queryParams = parseQueryParams(trimmed)
        queryParams.forEach { (key, value) ->
            if (!params.containsKey(key)) {
                params[key] = value
            }
        }

        return try {
            transform(params)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseQueryParams(uriString: String): Map<String, String> {
        val queryIndex = uriString.indexOf('?')
        if (queryIndex == -1) return emptyMap()
        val queryString = uriString.substring(queryIndex + 1).takeWhile { it != '#' }
        if (queryString.isBlank()) return emptyMap()

        return queryString.split('&')
            .mapNotNull { param ->
                val parts = param.split('=', limit = 2)
                if (parts.isNotEmpty() && parts[0].isNotBlank()) {
                    val key = parts[0]
                    val value = if (parts.size > 1) parts[1] else ""
                    key to value
                } else null
            }
            .toMap()
    }
}

/**
 * List of registered URI deep link matchers for all DuoFinder routes.
 */
val duoFinderDeepLinkMatchers: List<DeepLinkMatcher<AppRoute>> = listOf(
    // AppRoute.Login
    UriPatternMatcher("duofinder://login") { AppRoute.Login },
    UriPatternMatcher("https://duofinder.example.com/login") { AppRoute.Login },

    // AppRoute.Register
    UriPatternMatcher("duofinder://register") { AppRoute.Register },
    UriPatternMatcher("https://duofinder.example.com/register") { AppRoute.Register },

    // AppRoute.GameBrowserScreen
    UriPatternMatcher("duofinder://games") { AppRoute.GameBrowserScreen },
    UriPatternMatcher("https://duofinder.example.com/games") { AppRoute.GameBrowserScreen },

    // AppRoute.PlayerSearchScreen
    UriPatternMatcher("duofinder://sessions") { AppRoute.PlayerSearchScreen },
    UriPatternMatcher("https://duofinder.example.com/sessions") { AppRoute.PlayerSearchScreen },

    // AppRoute.Notifications
    UriPatternMatcher("duofinder://notifications") { AppRoute.Notifications },
    UriPatternMatcher("https://duofinder.example.com/notifications") { AppRoute.Notifications },

    // AppRoute.FindOthers
    UriPatternMatcher("duofinder://find-others") { AppRoute.FindOthers },
    UriPatternMatcher("https://duofinder.example.com/find-others") { AppRoute.FindOthers },

    // AppRoute.CreateSession
    UriPatternMatcher("duofinder://create-session") { AppRoute.CreateSession },
    UriPatternMatcher("https://duofinder.example.com/create-session") { AppRoute.CreateSession },

    // AppRoute.RequestDetails (path & query parameter support)
    UriPatternMatcher("duofinder://requests/{requestId}") { params ->
        val reqId = params["requestId"] ?: throw IllegalArgumentException("Missing requestId")
        AppRoute.RequestDetails(reqId)
    },
    UriPatternMatcher("https://duofinder.example.com/requests/{requestId}") { params ->
        val reqId = params["requestId"] ?: throw IllegalArgumentException("Missing requestId")
        AppRoute.RequestDetails(reqId)
    },
    UriPatternMatcher("duofinder://requests") { params ->
        val reqId = params["requestId"] ?: throw IllegalArgumentException("Missing requestId")
        AppRoute.RequestDetails(reqId)
    },
    UriPatternMatcher("https://duofinder.example.com/requests") { params ->
        val reqId = params["requestId"] ?: throw IllegalArgumentException("Missing requestId")
        AppRoute.RequestDetails(reqId)
    },

    // AppRoute.UserCenterScreen (Profile, Friends, Groups)
    UriPatternMatcher("duofinder://profile") { AppRoute.UserCenterScreen(0) },
    UriPatternMatcher("https://duofinder.example.com/profile") { AppRoute.UserCenterScreen(0) },
    UriPatternMatcher("duofinder://friends") { AppRoute.UserCenterScreen(1) },
    UriPatternMatcher("https://duofinder.example.com/friends") { AppRoute.UserCenterScreen(1) },
    UriPatternMatcher("duofinder://groups") { AppRoute.UserCenterScreen(2) },
    UriPatternMatcher("https://duofinder.example.com/groups") { AppRoute.UserCenterScreen(2) }
)

/**
 * Top-level function to match an incoming deep link URI string against all registered [duoFinderDeepLinkMatchers].
 *
 * @param uriString The incoming URI string (e.g. `"duofinder://requests/req_123"`).
 * @return The matched [AppRoute], or `null` if no matcher matches the URI string.
 */
fun matchDeepLink(uriString: String?): AppRoute? {
    if (uriString.isNullOrBlank()) return null
    for (matcher in duoFinderDeepLinkMatchers) {
        val result = matcher.match(uriString)
        if (result != null) return result
    }
    return null
}