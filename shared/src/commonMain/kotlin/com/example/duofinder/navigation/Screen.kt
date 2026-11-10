package com.example.duofinder.navigation

import com.example.duofinder.models.GroupRequest

/**
 * Defines the available destinations. RequestDetails carries the complete selected
 * request, while the other destinations appear in the shared sidebar.
 */
sealed class Screen(val title: String) {
    data object Home : Screen("Home")
    data class RequestDetails(val request: GroupRequest) : Screen("Request Details")
    data object FindPlayers : Screen("Find Players")
    data object Profile : Screen("Profile")
    data object About : Screen("About")
}
