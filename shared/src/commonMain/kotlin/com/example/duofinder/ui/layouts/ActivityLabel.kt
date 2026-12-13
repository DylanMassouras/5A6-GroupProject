package com.example.duofinder.ui.layouts

import com.example.duofinder.navigation.AppRoute

/** Short, privacy-conscious description of what the user is doing, shown to their friends. */
internal fun activityFor(route: AppRoute): String = when (route) {
    is AppRoute.GameBrowserScreen -> "Browsing games"
    is AppRoute.PlayerSearchScreen -> "Looking for a session"
    is AppRoute.CreateSession -> "Creating a session"
    is AppRoute.RequestDetails -> "Viewing a session"
    is AppRoute.Lobby -> "Hosting a lobby"
    is AppRoute.FindOthers -> "Finding players"
    is AppRoute.UserProfile -> "Viewing a profile"
    is AppRoute.ChatsScreen -> "Checking chats"
    is AppRoute.GroupChat -> "Chatting in a group"
    is AppRoute.UserCenterScreen -> "Managing their profile"
    is AppRoute.Notifications -> "Checking notifications"
    else -> "Online"
}
