package com.example.duofinder.navigation

import com.example.duofinder.models.GroupRequest

// Membership, not a pending request, grants access to the lobby screen.
internal fun GroupRequest.sessionDestination(viewer: String?): AppRoute =
    if (viewer != null && (viewer == hostId || viewer in memberIds)) AppRoute.Lobby(id)
    else AppRoute.RequestDetails(id)

internal fun AppRoute.bottomTab(): AppRoute = when (this) {
    AppRoute.CreateSession, is AppRoute.Lobby, is AppRoute.RequestDetails -> AppRoute.PlayerSearchScreen
    AppRoute.FindOthers -> AppRoute.UserCenterScreen(1)
    is AppRoute.GroupChat, AppRoute.ChatsScreen -> AppRoute.UserCenterScreen(2)
    is AppRoute.UserCenterScreen -> if (initialTab == 3) AppRoute.UserCenterScreen() else this
    else -> this
}
