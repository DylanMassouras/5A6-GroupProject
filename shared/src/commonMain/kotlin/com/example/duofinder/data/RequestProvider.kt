package com.example.duofinder.data

import androidx.compose.runtime.mutableStateListOf
import com.example.duofinder.model.GroupRequest
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Owns the observable request list shared by the screens. Mutations trigger Compose
 * updates. Sample requests are protected from removal; new requests stay in memory.
 */
class RequestProvider {
    private val items = mutableStateListOf<GroupRequest>().apply {
        addAll(createSampleRequests())
    }

    val requests: List<GroupRequest>
        get() = items

    fun addRequest(
        gameName: String,
        playerName: String,
        platform: String,
        description: String,
        imageUrl: String
    ): GroupRequest {
        val nextId = (items.maxOfOrNull { it.id } ?: 0) + 1

        val request = GroupRequest(
            id = nextId,
            gameName = gameName,
            playerName = playerName,
            platform = platform,
            description = description,
            imageUrl = imageUrl,
            isUserCreated = true
        )

        items.add(request)
        return request
    }

    fun removeRequest(id: Int) {
        items.removeAll { it.id == id && it.isUserCreated }
    }

    fun findRequest(id: Int): GroupRequest? =
        items.firstOrNull { it.id == id }
}

val LocalRequestProvider = staticCompositionLocalOf<RequestProvider> {
    error("RequestProvider was not supplied")
}

