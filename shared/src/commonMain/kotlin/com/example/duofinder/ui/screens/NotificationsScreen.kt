package com.example.duofinder.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.duofinder.di.AppModule
import com.example.duofinder.ui.components.NotificationCard
import com.example.duofinder.ui.components.SectionTitle
import com.example.duofinder.viewmodels.NotificationsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun NotificationsScreen(
    currentUserId: String?,
    onFriendsChanged: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (currentUserId == null) {
        Text("Log in to see your notifications.", modifier.padding(16.dp))
        return
    }
    val model = viewModel(key = "notifications-$currentUserId") {
        NotificationsViewModel(
            AppModule.joinRequestRepository, AppModule.friendshipRepository, AppModule.groupRepository,
            AppModule.sessionRepository, AppModule.profileRepository, currentUserId, onFriendsChanged
        )
    }
    val state by model.state.collectAsState()
    val busy = state.busyId != null

    LaunchedEffect(model) {
        model.refresh()

        while (isActive) {
            delay(5_000)

            val currentState = model.state.value

            if (!currentState.loading && currentState.busyId == null) {
                model.refresh()
            }
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Notifications (${state.count})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            TextButton(onClick = model::refresh, enabled = !state.loading) { Text("Refresh") }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (state.loading && state.count == 0) CircularProgressIndicator()
        if (!state.loading && state.count == 0 && state.error == null) {
            Text("You're all caught up.", color = MaterialTheme.colorScheme.outline)
        }

        if (state.joinRequests.isNotEmpty()) SectionTitle("Session join requests")
        state.joinRequests.forEach { item ->
            NotificationCard("${item.requesterName} wants to join ${item.sessionTitle}") {
                Button(onClick = { model.answerJoin(item.request.id, true) }, enabled = !busy) { Text("Accept") }
                TextButton(onClick = { model.answerJoin(item.request.id, false) }, enabled = !busy) { Text("Decline") }
            }
        }

        if (state.friendRequests.isNotEmpty()) SectionTitle("Friend requests")
        state.friendRequests.forEach { item ->
            NotificationCard("${item.requesterName} sent you a friend request") {
                Button(onClick = { model.answerFriend(item.friendship.id, true) }, enabled = !busy) { Text("Accept") }
                TextButton(onClick = { model.answerFriend(item.friendship.id, false) }, enabled = !busy) { Text("Decline") }
            }
        }

        if (state.groupAdds.isNotEmpty()) SectionTitle("Groups")
        state.groupAdds.forEach { item ->
            NotificationCard("${item.ownerName} added you to the group \"${item.groupName}\"") {}
        }
    }
}




